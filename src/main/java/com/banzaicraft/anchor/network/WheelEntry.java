package com.banzaicraft.anchor.network;

import java.util.UUID;

/** Сектор колеса: владелец (HUB_ID для общего хаба) и отображаемое имя. */
public record WheelEntry(UUID owner, String name) {

    public static final UUID HUB_ID = new UUID(0L, 0L);

    public static WheelEntry hub() {
        return new WheelEntry(HUB_ID, "");
    }

    public boolean isHub() {
        return HUB_ID.equals(this.owner);
    }
}