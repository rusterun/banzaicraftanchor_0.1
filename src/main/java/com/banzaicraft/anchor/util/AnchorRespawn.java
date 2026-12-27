package com.banzaicraft.anchor.util;

import com.banzaicraft.anchor.block.ShipAnchorBlock;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.mixinterface.respawn_point.ServerPlayerRespawnExtension;
import dev.ryanhcode.sable.sublevel.tracking_points.SubLevelTrackingPointSavedData;
import dev.ryanhcode.sable.sublevel.tracking_points.TrackingPoint;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;

/**
 * Проверяет, жива ли точка возрождения на корабле, и умеет вернуть игрока на обычный спавн.
 */
public final class AnchorRespawn {

    private AnchorRespawn() {
    }

    /**
     * true — точка возрождения в порядке или вообще не связана с кораблём.
     * false — якорь сломан или корабль разобран: точка возрождения устарела.
     */
    public static boolean isRespawnValid(ServerPlayer player) {
        if (!(player instanceof ServerPlayerRespawnExtension ext)) {
            return true;
        }
        UUID pointId = ext.sable$getRespawnPoint();
        if (pointId == null) {
            // Возрождение не на корабле (кровать, якорь возрождения, мировой спавн) — не наше дело.
            return true;
        }

        ServerLevel level = player.serverLevel();
        ServerLevel respawnLevel = level.getServer().getLevel(player.getRespawnDimension());
        if (respawnLevel == null) {
            return false;
        }

        TrackingPoint point = SubLevelTrackingPointSavedData.getOrLoad(respawnLevel).getTrackingPoint(pointId);
        if (point == null || !point.inSubLevel()) {
            // Корабль, на котором была точка возрождения, разобран или удалён.
            return false;
        }

        // Корабль загружен — проверяем, что сам блок якоря ещё на месте.
        BlockPos respawn = player.getRespawnPosition();
        if (respawn != null && Sable.HELPER.getContaining(respawnLevel, respawn) != null) {
            BlockState state = respawnLevel.getBlockState(respawn);
            Block block = state.getBlock();
            if (block instanceof BedBlock || block instanceof RespawnAnchorBlock) {
                return true;
            }
            // Спавн может стоять на самом якоре или на блоке над ним (крышка).
            BlockPos anchorPos = block instanceof ShipAnchorBlock ? respawn : respawn.below();
            return respawnLevel.getBlockState(anchorPos).getBlock() instanceof ShipAnchorBlock;
        }

        // Корабль не загружен (holding) — блок не проверить, но корабль жив.
        return true;
    }

    /** Отправляет игрока на обычный мировой спавн. */
    public static void sendToWorldSpawn(ServerPlayer player) {
        ServerLevel overworld = player.serverLevel().getServer().overworld();
        BlockPos spawn = overworld.getSharedSpawnPos();
        player.teleportTo(overworld, spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5,
                overworld.getSharedSpawnAngle(), 0.0F);
    }
}
