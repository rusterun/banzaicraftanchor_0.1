package com.banzaicraft.anchor.util;

import com.banzaicraft.anchor.data.HubAnchorData;
import com.banzaicraft.anchor.data.PersonalAnchorData;
import com.banzaicraft.anchor.network.WheelEntry;
import dev.ryanhcode.sable.sublevel.tracking_points.SubLevelTrackingPointSavedData;
import dev.ryanhcode.sable.sublevel.tracking_points.TrackingPoint;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Собирает список активных якорей для колеса: сначала хаб, потом персональные по нику. */
public final class AnchorWheel {

    private AnchorWheel() {
    }

    public static List<WheelEntry> collect(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        List<WheelEntry> result = new ArrayList<>();

        HubAnchorData hub = HubAnchorData.get(level);
        if (hub.hasAnchor() && hub.dimension() != null && hub.position() != null) {
            ServerLevel hubLevel = level.getServer().getLevel(hub.dimension());
            if (hubLevel != null) {
                UUID hubPoint = hub.trackingPoint();
                if (hubPoint == null) {
                    // Хаб-якорь из старых сохранений (без точки Sable): создаём, если корабль сейчас загружен.
                    hubPoint = ShipTeleport.createTrackingPoint(hubLevel, hub.position());
                    if (hubPoint != null) {
                        hub.setAnchor(hubLevel.dimension(), hub.position(), hubPoint);
                    }
                }
                if (hubPoint != null && isValid(hubLevel, hubPoint)) {
                    result.add(WheelEntry.hub());
                }
            }
        }

        PersonalAnchorData personal = PersonalAnchorData.get(level);
        List<Map.Entry<UUID, PersonalAnchorData.Entry>> entries = new ArrayList<>(personal.all().entrySet());
        entries.sort(Comparator.comparing(e -> e.getValue().ownerName(), String.CASE_INSENSITIVE_ORDER));

        List<UUID> stale = new ArrayList<>();
        for (Map.Entry<UUID, PersonalAnchorData.Entry> me : entries) {
            PersonalAnchorData.Entry entry = me.getValue();
            ServerLevel anchorLevel = level.getServer().getLevel(entry.dimension());
            if (anchorLevel == null || entry.trackingPoint() == null || !isValid(anchorLevel, entry.trackingPoint())) {
                stale.add(me.getKey());
                continue;
            }
            result.add(new WheelEntry(me.getKey(), entry.ownerName()));
        }
        for (UUID owner : stale) {
            personal.remove(owner);
        }
        return result;
    }

    private static boolean isValid(ServerLevel level, UUID trackingPoint) {
        TrackingPoint point = SubLevelTrackingPointSavedData.getOrLoad(level).getTrackingPoint(trackingPoint);
        return point != null && point.inSubLevel();
    }
}