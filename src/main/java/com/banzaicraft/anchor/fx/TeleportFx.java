package com.banzaicraft.anchor.fx;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;

/**
 * Частицы и звуки переноса на корабль.
 */
public final class TeleportFx {

    private TeleportFx() {
    }

    /** Хлопок в точке, откуда игрок исчезает. */
    public static void departure(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = player.position();

        // Вихрь портала вокруг игрока.
        level.sendParticles(ParticleTypes.PORTAL, pos.x, pos.y + 0.9, pos.z, 60, 0.4, 0.6, 0.4, 0.8);
        // Пыльное облачко у ног, чтобы «хлопок» читался.
        level.sendParticles(ParticleTypes.CLOUD, pos.x, pos.y + 0.2, pos.z, 10, 0.35, 0.15, 0.35, 0.02);

        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.7F, 1.3F);
    }

    /** Появление игрока на корабле. */
    public static void arrival(ServerPlayer player, ServerLevel level, Vector3d dest) {
        double x = dest.x;
        double y = dest.y;
        double z = dest.z;

        // Обратный вихрь портала — игрок «собирается» из частиц.
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, x, y + 0.9, z, 50, 0.35, 0.6, 0.35, 0.6);
        // Искры, уходящие вверх.
        level.sendParticles(ParticleTypes.END_ROD, x, y + 0.3, z, 24, 0.25, 0.4, 0.25, 0.02);
        // Кольцо холодного пламени у ног — в цвет якоря.
        for (int i = 0; i < 16; i++) {
            double angle = (Math.PI * 2.0 / 16.0) * i;
            double px = x + Math.cos(angle) * 0.9;
            double pz = z + Math.sin(angle) * 0.9;
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, px, y + 0.05, pz, 1, 0.0, 0.05, 0.0, 0.01);
        }

        // Колокольчик якоря — слышно всем рядом с местом прибытия.
        level.playSound(null, x, y, z, SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, SoundSource.PLAYERS, 0.8F, 1.2F);
        // Мягкий «поп» лично игроку — слышно, даже если вокруг тишина.
        player.playNotifySound(SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 0.6F, 1.0F);
    }
}
