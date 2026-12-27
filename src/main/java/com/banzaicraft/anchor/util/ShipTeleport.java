package com.banzaicraft.anchor.util;

import com.banzaicraft.anchor.data.HubAnchorData;
import com.banzaicraft.anchor.fx.TeleportFx;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.mixinterface.player_freezing.PlayerFreezeExtension;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.joml.Vector3d;

/**
 * Перенос игрока на корабль, где стоит Якорь корабля.
 */
public final class ShipTeleport {

    private ShipTeleport() {
    }

    /**
     * @return true, если перенос получился (якорь найден и находится на корабле).
     */
    public static boolean teleportToAnchor(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel currentLevel)) {
            return false;
        }

        HubAnchorData data = HubAnchorData.get(currentLevel);
        if (!data.hasAnchor()) {
            return false;
        }

        ServerLevel anchorLevel = currentLevel.getServer().getLevel(data.dimension());
        BlockPos anchorPos = data.position();
        if (anchorLevel == null || anchorPos == null) {
            return false;
        }

        // Блок якоря лежит внутри корабля (sub-level) — Sable скажет, какой это корабль.
        SubLevel subLevel = Sable.HELPER.getContaining(anchorLevel, anchorPos);
        if (subLevel == null) {
            return false;
        }

        // Локальная точка на корабле — блок над якорем (крышка, чтобы не спавниться в твёрдом блоке).
        Vector3d local = new Vector3d(anchorPos.getX() + 0.5, anchorPos.getY() + 1.0, anchorPos.getZ() + 0.5);
        // Где эта точка сейчас в мире (с учётом того, что корабль уплыл/повернулся).
        Vector3d world = subLevel.logicalPose().transformPosition(local, new Vector3d());

        // Частицы и звук на месте, откуда уходим.
        TeleportFx.departure(player);

        player.teleportTo(anchorLevel, world.x, world.y, world.z, player.getYRot(), player.getXRot());

        // Примораживаем игрока к кораблю, чтобы его не оторвало от палубы, если корабль движется.
        if (player instanceof PlayerFreezeExtension freeze) {
            freeze.sable$freezeTo(subLevel.getUniqueId(), local);
        }

        // Частицы и звук на месте прибытия.
        TeleportFx.arrival(player, anchorLevel, world);
        return true;
    }
}
