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
import com.banzaicraft.anchor.data.HubAnchorData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.world.level.Level;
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

    /**
     * Ставит игроку точку респавна на якорь, как только корабль прогрузится.
     * Sable создаёт tracking point респавна только для загруженного sub-level,
     * поэтому после телепорта на далёкий корабль ждём загрузки (до 10 секунд).
     */
    public static void scheduleRespawnSetup(ServerPlayer player, ResourceKey<Level> dimension, BlockPos anchorPos, float yaw) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        scheduleRespawnSetup(server, player.getUUID(), dimension, anchorPos, yaw, 20);
    }

    private static void scheduleRespawnSetup(MinecraftServer server, UUID playerId, ResourceKey<Level> dimension,
                                             BlockPos anchorPos, float yaw, int attemptsLeft) {
        server.tell(new TickTask(10, () -> {
            ServerPlayer player = server.getPlayerList().getPlayer(playerId);
            if (player == null) {
                return;
            }
            if (!(player.level() instanceof ServerLevel playerLevel) || !playerLevel.dimension().equals(dimension)) {
                return; // игрок уже не в том измерении — не ставим респавн по «сырым» координатам плота
            }
            ServerLevel level = server.getLevel(dimension);
            if (level == null) {
                return;
            }

            HubAnchorData data = HubAnchorData.get(level);
            if (!data.hasAnchor() || !dimension.equals(data.dimension()) || !anchorPos.equals(data.position())) {
                return; // якорь уже другой или сброшен
            }

            if (Sable.HELPER.getContaining(level, anchorPos) == null) {
                if (attemptsLeft > 0) {
                    scheduleRespawnSetup(server, playerId, dimension, anchorPos, yaw, attemptsLeft - 1);
                }
                return;
            }

            // Корабль загружен — Sable перехватит вызов и создаст точку респавна на корабле.
            player.setRespawnPosition(dimension, anchorPos, yaw, true, true);
        }));
    }
}
