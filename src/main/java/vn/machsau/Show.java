package vn.machsau;

import java.util.Locale;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.joml.Quaternionf;

/**
 * Màn trình diễn khi tìm ra Hạch Quặng: hốc đá sụp ra, quặng nổi lên,
 * các khung vuông xoay như con quay, mảnh tinh thể bay tụ về và sàn nứt sáng.
 * Vật thể 3D là item_display, điều khiển bằng lệnh.
 */
final class Show {
    private static final String FX = "machsau_fx";

    final UUID owner;
    private final ServerLevel level;
    private final BlockPos pos;
    private final Ore ore;
    private final String tag;
    private final int length;
    private final int frames;
    private final int shards;
    private int age;

    Show(ServerLevel level, BlockPos pos, Ore ore, UUID owner) {
        this.level = level;
        this.pos = pos;
        this.ore = ore;
        this.owner = owner;
        this.tag = "machsau_" + Long.toHexString(pos.asLong());
        this.length = switch (ore.tier()) {
            case 1 -> 70;
            case 2 -> 130;
            case 3 -> 220;
            default -> 300;
        };
        this.frames = Math.min(ore.tier(), 3);
        this.shards = 2 + ore.tier() * 2;
    }

    void start(ServerPlayer player) {
        carve();
        if (ore.tier() >= 2) {
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, length + 20, 0, false, false));
        }
        sound(SoundEvents.BEACON_ACTIVATE, 1.5F, 0.6F);
        if (ore.tier() >= 3) sound(SoundEvents.END_PORTAL_SPAWN, 0.5F, 1.3F);

        run(level, "kill @e[type=minecraft:item_display,tag=" + tag + "]");
        summon("ore", "machsau:" + ore.id, false);
        for (int i = 0; i < frames; i++) summon("frame" + i, "machsau:fx_khung", true);
        for (int i = 0; i < shards; i++) summon("shard" + i, "machsau:fx_manh", true);
    }

    /** Trả về true khi màn diễn kết thúc. */
    boolean tick(ServerPlayer player) {
        age++;
        double progress = (double) age / length;
        if (age % 5 == 1) animate(progress);
        if (age % 2 == 0) particles(progress);

        int beat = (int) Math.max(8, 30 - 22 * progress);
        if (age % beat == 0) sound(SoundEvents.WARDEN_HEARTBEAT, 2.0F, 1.0F);
        if (age % 12 == 0) sound(SoundEvents.AMETHYST_BLOCK_CHIME, 2.0F, (float) (0.5 + 1.4 * progress));
        return age >= length;
    }

    void end(ServerPlayer player) {
        run(level, "kill @e[type=minecraft:item_display,tag=" + tag + "]");
        if (player != null && ore.tier() >= 2) player.removeEffect(MobEffects.DARKNESS);
    }

    static void burst(ServerLevel level, BlockPos pos, Ore ore) {
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 1.9;
        double z = pos.getZ() + 0.5;
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, x, y, z, 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.END_ROD, x, y, z, 50 + ore.tier() * 40, 0.2, 0.2, 0.2, 0.25);
        level.sendParticles(new DustParticleOptions(ore.rgb, 2.5F), x, y, z, 100 + ore.tier() * 60, 1.6, 1.4, 1.6, 0);
        level.playSound(null, pos, ore.tier() >= 3 ? SoundEvents.TOTEM_USE : SoundEvents.PLAYER_LEVELUP,
                SoundSource.BLOCKS, 1.5F, 1.0F);
    }

    /** Xóa vật thể hiệu ứng còn sót lại (ví dụ game bị tắt giữa chừng). */
    static void cleanup(MinecraftServer server) {
        run(server.overworld(), "kill @e[type=minecraft:item_display,tag=" + FX + "]");
    }

    private void carve() {
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (int dy = 0; dy <= 3; dy++) {
                    if (Math.abs(dx) == 2 && Math.abs(dz) == 2) continue;
                    BlockPos target = pos.offset(dx, dy, dz);
                    if (target.equals(pos) || !Mining.isStone(level.getBlockState(target)) || touchesFluid(target)) continue;
                    level.removeBlock(target, false);
                }
            }
        }
    }

    private boolean touchesFluid(BlockPos target) {
        for (Direction direction : Direction.values()) {
            if (!level.getFluidState(target.relative(direction)).isEmpty()) return true;
        }
        return false;
    }

    private void animate(double progress) {
        float t = age * 0.05F;
        double grow = Math.min(1.0, 0.25 + progress * 3);

        move("ore", transform(new Quaternionf(), 0, Math.sin(t * 3) * 0.12, 0, 1.2 * grow));

        for (int i = 0; i < frames; i++) {
            Quaternionf spin = switch (i) {
                case 0 -> new Quaternionf().rotateY(t * 3).rotateX(0.6F);
                case 1 -> new Quaternionf().rotateZ(t * 2.2F).rotateX(1.3F);
                default -> new Quaternionf().rotateX(t * 1.7F).rotateZ(0.8F);
            };
            move("frame" + i, transform(spin, 0, 0, 0, (1.5 + i * 0.7) * grow));
        }

        double radius = 3.0 - 2.1 * progress;
        for (int i = 0; i < shards; i++) {
            float angle = (float) (i * Math.PI * 2 / shards) + t * 2;
            double height = Math.sin(t * 4 + i) * 0.45;
            move("shard" + i, transform(new Quaternionf().rotateY(-angle).rotateZ(0.5F),
                    Math.cos(angle) * radius, height, Math.sin(angle) * radius, 0.7 * grow));
        }
    }

    /** Các vết nứt phát sáng lan ra trên sàn hốc đá. */
    private void particles(double progress) {
        DustParticleOptions dust = new DustParticleOptions(ore.rgb, 1.2F);
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.05;
        double z = pos.getZ() + 0.5;
        double reach = 0.8 + 1.8 * Math.min(1.0, progress * 2);
        for (int k = 0; k < 6; k++) {
            double angle = k * Math.PI / 3 + (k % 2) * 0.35;
            for (double r = 0.7; r < reach; r += 0.35) {
                double bend = Math.sin(r * 5 + k) * 0.2;
                level.sendParticles(dust,
                        x + Math.cos(angle) * r - Math.sin(angle) * bend, y,
                        z + Math.sin(angle) * r + Math.cos(angle) * bend,
                        1, 0, 0, 0, 0);
            }
        }
        level.sendParticles(ParticleTypes.END_ROD, x, y + 0.2, z, 2, 0.9, 0.1, 0.9, 0.02);
    }

    private void summon(String part, String item, boolean tinted) {
        String components = tinted ? ",components:{\"minecraft:custom_model_data\":{colors:[" + ore.rgb + "]}}" : "";
        String billboard = tinted ? "" : ",billboard:\"vertical\"";
        run(level, String.format(Locale.ROOT,
                "summon minecraft:item_display %.3f %.3f %.3f {Tags:[\"%s\",\"%s\",\"%s_%s\"],item:{id:\"%s\",count:1%s},"
                        + "brightness:{sky:15,block:15}%s,transformation:%s}",
                pos.getX() + 0.5, pos.getY() + 1.9, pos.getZ() + 0.5,
                FX, tag, tag, part, item, components, billboard,
                transform(new Quaternionf(), 0, 0, 0, 0.01)));
    }

    private void move(String part, String transformation) {
        run(level, "data merge entity @e[type=minecraft:item_display,tag=" + tag + "_" + part
                + ",limit=1] {start_interpolation:0,interpolation_duration:5,transformation:" + transformation + "}");
    }

    private static String transform(Quaternionf q, double x, double y, double z, double scale) {
        return String.format(Locale.ROOT,
                "{left_rotation:[%.4ff,%.4ff,%.4ff,%.4ff],right_rotation:[0f,0f,0f,1f],"
                        + "translation:[%.3ff,%.3ff,%.3ff],scale:[%.3ff,%.3ff,%.3ff]}",
                q.x, q.y, q.z, q.w, x, y, z, scale, scale, scale);
    }

    private void sound(SoundEvent sound, float volume, float pitch) {
        level.playSound(null, pos, sound, SoundSource.BLOCKS, volume, pitch);
    }

    private static void run(ServerLevel level, String command) {
        MinecraftServer server = level.getServer();
        server.getCommands().performPrefixedCommand(
                server.createCommandSourceStack().withLevel(level).withSuppressedOutput(), command);
    }
}
