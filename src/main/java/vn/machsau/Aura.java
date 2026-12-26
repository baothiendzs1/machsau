package vn.machsau;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** Tia lửa vàng quanh tay khi cầm Cuốc Nhật Thực. */
final class Aura {
    static void tick(MinecraftServer server) {
        int now = server.getTickCount();
        if (now % 4 != 0) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!player.getMainHandItem().is(ModContent.CUOC_NHAT_THUC)) continue;
            ServerLevel level = (ServerLevel) player.level();
            double yaw = Math.toRadians(player.getYRot());
            Vec3 right = new Vec3(-Math.cos(yaw), 0, -Math.sin(yaw));
            Vec3 hand = player.getEyePosition()
                    .add(player.getLookAngle().scale(0.8))
                    .add(right.scale(0.5))
                    .add(0, -0.45, 0);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, hand.x, hand.y, hand.z, 1, 0.12, 0.12, 0.12, 0);
            if (now % 8 == 0) {
                level.sendParticles(new DustParticleOptions(0xFFB020, 0.6F), hand.x, hand.y, hand.z, 2, 0.15, 0.15, 0.15, 0);
            }
        }
    }
}
