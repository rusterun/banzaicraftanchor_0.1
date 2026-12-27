package com.banzaicraft.anchor.event;

import com.banzaicraft.anchor.command.AnchorCommand;
import com.banzaicraft.anchor.data.HubAnchorData;
import com.banzaicraft.anchor.util.AnchorRespawn;
import com.banzaicraft.anchor.util.ShipTeleport;
import dev.ryanhcode.sable.Sable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

public final class AnchorEvents {

    private AnchorEvents() {
    }

    /**
     * Авто-перенос на корабль — ТОЛЬКО для нового игрока
     * (у него ещё не задана точка возрождения).
     */
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (player.getRespawnPosition() != null) {
            return;
        }
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }

        HubAnchorData data = HubAnchorData.get(level);
        if (!data.hasAnchor()) {
            return;
        }

        ServerLevel anchorLevel = level.getServer().getLevel(data.dimension());
        BlockPos anchorPos = data.position();
        if (anchorLevel == null || anchorPos == null) {
            return;
        }
        if (Sable.HELPER.getContaining(anchorLevel, anchorPos) == null) {
            return;
        }

        // Sable запомнит точку на корабле как личную точку возрождения игрока.
        player.setRespawnPosition(anchorLevel.dimension(), anchorPos, player.getYRot(), true, true);

        if (ShipTeleport.teleportToAnchor(player)) {
            player.displayClientMessage(
                    Component.translatable("message.banzaicraftanchor.welcome"), false);
        }
    }

    /**
     * Игрок умер, а якоря уже нет (сломан / корабль разобран) —
     * сбрасываем точку возрождения, чтобы он попал на обычный спавн.
     * Приоритет LOWEST: сначала отрабатывает PlayerRevive и может отменить смерть.
     */
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.isCanceled()) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (AnchorRespawn.isRespawnValid(player)) {
            return;
        }
        player.setRespawnPosition(player.getRespawnDimension(), null, 0.0F, false, false);
        player.displayClientMessage(
                Component.translatable("message.banzaicraftanchor.anchor_lost"), false);
    }

    /**
     * Страховка: якорь пропал, пока игрок был мёртв
     * (например, корабль разобрали, пока игрок на экране смерти).
     */
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.isEndConquered()) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (AnchorRespawn.isRespawnValid(player)) {
            return;
        }
        player.setRespawnPosition(player.getRespawnDimension(), null, 0.0F, false, false);
        AnchorRespawn.sendToWorldSpawn(player);
        player.displayClientMessage(
                Component.translatable("message.banzaicraftanchor.anchor_lost"), false);
    }

    public static void onRegisterCommands(RegisterCommandsEvent event) {
        AnchorCommand.register(event.getDispatcher());
    }
}
