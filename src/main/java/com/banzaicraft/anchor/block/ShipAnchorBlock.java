package com.banzaicraft.anchor.block;

import com.banzaicraft.anchor.data.HubAnchorData;
import dev.ryanhcode.sable.Sable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Якорь корабля. ПКМ пустой рукой — сделать его точкой возрождения (и хабом для новых игроков).
 */
public class ShipAnchorBlock extends Block {

    public ShipAnchorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.PASS;
        }

        if (Sable.HELPER.getContaining(serverLevel, pos) == null) {
            serverPlayer.displayClientMessage(
                    Component.translatable("message.banzaicraftanchor.not_on_ship").withStyle(ChatFormatting.RED),
                    true);
            return InteractionResult.CONSUME;
        }

        // Запоминаем якорь как хаб (последний поставленный побеждает).
        HubAnchorData.get(serverLevel).setAnchor(serverLevel.dimension(), pos);

        // Sable перехватывает этот вызов и вместо координат мира запоминает точку на корабле.
        // Если у тебя тут уже стоит pos.above() (правка коллизии) — оставь pos.above().
        serverPlayer.setRespawnPosition(serverLevel.dimension(), pos, serverPlayer.getYRot(), true, true);

        serverPlayer.displayClientMessage(
                Component.translatable("message.banzaicraftanchor.anchor_set").withStyle(ChatFormatting.AQUA),
                true);
        return InteractionResult.CONSUME;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level instanceof ServerLevel serverLevel) {
            HubAnchorData data = HubAnchorData.get(serverLevel);
            boolean wasAnchor = data.hasAnchor()
                    && serverLevel.dimension().equals(data.dimension())
                    && pos.equals(data.position());
            data.clearIfMatches(serverLevel.dimension(), pos);
            if (wasAnchor) {
                clearRespawns(serverLevel, pos);
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    /** Сбрасывает точки возрождения у игроков, которые возрождались на этом якоре. */
    private static void clearRespawns(ServerLevel level, BlockPos anchorPos) {
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            BlockPos respawn = player.getRespawnPosition();
            if (respawn == null || !level.dimension().equals(player.getRespawnDimension())) {
                continue;
            }
            // Спавн может стоять на самом якоре или на блоке над ним (крышка).
            if (!respawn.equals(anchorPos) && !respawn.equals(anchorPos.above())) {
                continue;
            }
            player.setRespawnPosition(level.dimension(), null, 0.0F, false, false);
            player.displayClientMessage(
                    Component.translatable("message.banzaicraftanchor.anchor_lost"), false);
        }
    }
}
