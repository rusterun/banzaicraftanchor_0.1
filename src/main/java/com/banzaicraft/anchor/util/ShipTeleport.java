package com.banzaicraft.anchor.util;

import com.banzaicraft.anchor.BanzaiCraftAnchorMod;
import com.banzaicraft.anchor.data.HubAnchorData;
import com.banzaicraft.anchor.fx.TeleportFx;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.mixinterface.player_freezing.PlayerFreezeExtension;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.ryanhcode.sable.sublevel.tracking_points.SubLevelTrackingPointSavedData;
import dev.ryanhcode.sable.sublevel.tracking_points.TrackingPoint;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import com.banzaicraft.anchor.data.PersonalAnchorData;
import java.util.UUID;

/**
 * Перенос игрока на корабль, где стоит Якорь корабля.
 */
public final class ShipTeleport {

    private ShipTeleport() {
    }

    /**
     * @return true, если перенос получился (якорь найден и жив).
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

        UUID trackingPointId = data.trackingPoint();
        if (trackingPointId == null) {
            // Якорь поставлен ещё в 0.1 (без точки Sable): создаём её, если корабль сейчас загружен.
            trackingPointId = createTrackingPoint(anchorLevel, anchorPos);
            if (trackingPointId == null) {
                return false;
            }
            data.setAnchor(anchorLevel.dimension(), anchorPos, trackingPointId);
        }

        TrackingPoint point = SubLevelTrackingPointSavedData.getOrLoad(anchorLevel).getTrackingPoint(trackingPointId);
        if (point == null || !point.inSubLevel()) {
            // Корабль с якорем разобран — якоря больше нет.
            data.clear();
            return false;
        }

        return teleportToTrackingPoint(player, anchorLevel, trackingPointId);
    }

    /** Создаёт точку Sable на блоке над якорем. null — если корабль не загружен. */
    public static UUID createTrackingPoint(ServerLevel level, BlockPos anchorPos) {
        SubLevel subLevel = Sable.HELPER.getContaining(level, anchorPos);
        if (!(subLevel instanceof ServerSubLevel serverSubLevel)) {
            return null;
        }
        Vec3 local = new Vec3(anchorPos.getX() + 0.5, anchorPos.getY() + 1.0, anchorPos.getZ() + 0.5);
        return SubLevelTrackingPointSavedData.getOrLoad(level).generateTrackingPoint(local, serverSubLevel);
    }

    /**
     * Телепорт по точке Sable — тем же путём, что респавн на кровать корабля:
     * позиция берётся из сохранённой позы корабля (работает и для непрогруженного),
     * а игрок примораживается к кораблю и встаёт на палубу, как только sub-level прогрузится.
     */
    public static boolean teleportToTrackingPoint(ServerPlayer player, ServerLevel anchorLevel, UUID trackingPointId) {
        SubLevelTrackingPointSavedData points = SubLevelTrackingPointSavedData.getOrLoad(anchorLevel);
        SubLevelTrackingPointSavedData.TakenLoginPoint target = points.take(trackingPointId, false);
        if (target == null) {
            BanzaiCraftAnchorMod.LOGGER.warn("Anchor tracking point {} in {} could not be resolved",
                    trackingPointId, anchorLevel.dimension().location());
            return false;
        }

        Vector3dc position = target.position();
        Vector3d world = new Vector3d(position.x(), position.y(), position.z());

        // Частицы и звук на месте, откуда уходим.
        TeleportFx.departure(player);

        player.teleportTo(anchorLevel, world.x, world.y, world.z, player.getYRot(), player.getXRot());

        // Если корабль не загружен — Sable сам доставит игрока на палубу, когда прогрузится чанк с ним
        // (sable$kick в тике ServerPlayer). Если загружен — сразу цепляемся к кораблю.
        if (target.subLevelId() != null && target.localAnchor() != null && player instanceof PlayerFreezeExtension freeze) {
            freeze.sable$freezeTo(target.subLevelId(), target.localAnchor());
        }

        TeleportFx.arrival(player, anchorLevel, world);
        return true;
    }
    /**
     * Телепорт на персональный якорь игрока ownerId (та же логика точек Sable, работает и для непрогруженного корабля).
     */
    public static boolean teleportToPersonalAnchor(ServerPlayer player, UUID ownerId) {
        if (!(player.level() instanceof ServerLevel currentLevel)) {
            return false;
        }
        PersonalAnchorData data = PersonalAnchorData.get(currentLevel);
        PersonalAnchorData.Entry entry = data.get(ownerId);
        if (entry == null || entry.trackingPoint() == null) {
            return false;
        }
        ServerLevel anchorLevel = currentLevel.getServer().getLevel(entry.dimension());
        if (anchorLevel == null) {
            return false;
        }
        TrackingPoint point = SubLevelTrackingPointSavedData.getOrLoad(anchorLevel).getTrackingPoint(entry.trackingPoint());
        if (point == null || !point.inSubLevel()) {
            // Корабль с якорем разобран — запись больше не действительна.
            data.remove(ownerId);
            return false;
        }
        return teleportToTrackingPoint(player, anchorLevel, entry.trackingPoint());
    }
}