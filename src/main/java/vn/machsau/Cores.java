package vn.machsau;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Hạch Quặng: quặng quý ẩn sau đá, tìm ra thì hiện hiệu ứng rồi mới nhận. */
final class Cores {
    private static final int MAX_PENDING = 3;
    private static final String[] HINTS = {
            "Vách đá trước mặt bỗng ấm lên lạ thường...",
            "Có tiếng ngân khe khẽ vọng ra từ lòng đất...",
            "Mạch đá rung theo một nhịp tim không phải của bạn..."
    };

    private record Key(ResourceKey<Level> dimension, BlockPos pos) {}

    private static final Map<Key, Show> SHOWS = new HashMap<>();

    static void init() {
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> {
            if (!(world instanceof ServerLevel level) || !state.is(ModContent.CORE)) return true;
            Optional<WorldData.Core> core = MachSau.world(level).coreAt(pos);
            if (core.isEmpty() || core.get().owner().equals(player.getUUID())) return true;
            if (player instanceof ServerPlayer other) {
                other.displayClientMessage(Component.literal("Hạch này thuộc về người khác.").withStyle(ChatFormatting.RED), true);
            }
            return false;
        });
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (!(world instanceof ServerLevel level) || !(player instanceof ServerPlayer owner)) return;
            if (!state.is(ModContent.CORE)) return;
            Optional<WorldData.Core> core = MachSau.world(level).coreAt(pos);
            if (core.isPresent()) finish(level, owner, core.get());
        });
    }

    static void hide(ServerLevel level, ServerPlayer player, BlockPos from, Ore ore) {
        long pending = MachSau.world(level).cores().stream()
                .filter(core -> core.owner().equals(player.getUUID()))
                .count();
        BlockPos spot = pending < MAX_PENDING ? findSpot(level, player, from) : null;
        if (spot == null) {
            Rewards.grant(level, player, ore);
            return;
        }
        place(level, player, spot, ore);
        String hint = HINTS[level.getRandom().nextInt(HINTS.length)];
        player.displayClientMessage(Component.literal(hint).withStyle(ore.color), false);
    }

    static void place(ServerLevel level, ServerPlayer owner, BlockPos spot, Ore ore) {
        level.setBlockAndUpdate(spot, ModContent.CORE.defaultBlockState());
        level.setAttached(MachSau.WORLD, MachSau.world(level)
                .with(new WorldData.Core(spot.immutable(), ore.id, owner.getUUID())));
        level.playSound(null, spot, SoundEvents.WARDEN_HEARTBEAT, SoundSource.BLOCKS, 2.0F, 0.8F);
    }

    /** Tìm một khối đá kín cách vài ô theo hướng đang nhìn. */
    private static BlockPos findSpot(ServerLevel level, ServerPlayer player, BlockPos from) {
        Vec3 look = player.getLookAngle();
        RandomSource random = level.getRandom();
        for (int attempt = 0; attempt < 80; attempt++) {
            double reach = 4 + random.nextInt(3);
            BlockPos spot = BlockPos.containing(
                    from.getX() + 0.5 + look.x * reach + random.nextInt(3) - 1,
                    from.getY() + 0.5 + look.y * reach * 0.5 + (attempt < 40 ? 0 : random.nextInt(3) - 1),
                    from.getZ() + 0.5 + look.z * reach + random.nextInt(3) - 1);
            if (!level.isLoaded(spot) || !Mining.isStone(level.getBlockState(spot))) continue;
            if (!level.mayInteract(player, spot)) continue;
            if (attempt >= 60 || !isExposed(level, spot)) return spot;
        }
        return null;
    }

    private static boolean isExposed(ServerLevel level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            if (level.getBlockState(pos.relative(direction)).isAir()) return true;
        }
        return false;
    }

    static void tick(MinecraftServer server) {
        int now = server.getTickCount();
        for (ServerLevel level : server.getAllLevels()) {
            for (WorldData.Core core : MachSau.world(level).cores()) {
                if (!level.isLoaded(core.pos())) continue;
                Key key = new Key(level.dimension(), core.pos());
                ServerPlayer owner = server.getPlayerList().getPlayer(core.owner());
                if (owner == null || owner.level() != level) {
                    Show stopped = SHOWS.remove(key);
                    if (stopped != null) stopped.end(owner);
                    continue;
                }
                if (!level.getBlockState(core.pos()).is(ModContent.CORE)) {
                    finish(level, owner, core);
                    continue;
                }
                Show show = SHOWS.get(key);
                if (show != null) {
                    if (show.tick(owner)) finish(level, owner, core);
                } else if (now % 10 == 0) {
                    search(level, owner, core, now);
                }
            }
        }
        if (SHOWS.isEmpty() && now % 200 == 100) Show.cleanup(server);
    }

    private static void search(ServerLevel level, ServerPlayer owner, WorldData.Core core, int now) {
        BlockPos pos = core.pos();
        Ore ore = Ore.byId(core.ore());
        if (ore == null) return;
        double distance = Math.sqrt(owner.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5));
        boolean busy = SHOWS.values().stream().anyMatch(show -> show.owner.equals(owner.getUUID()));

        if (!busy && (distance <= 3.0 || (distance <= 9.0 && isExposed(level, pos)))) {
            Show show = new Show(level, pos, ore, owner.getUUID());
            SHOWS.put(new Key(level.dimension(), pos), show);
            show.start(owner);
        } else if (!busy && distance <= 32 && now % 40 == 0) {
            float pitch = (float) Math.max(0.6, 1.6 - distance / 24);
            level.playSound(null, pos, SoundEvents.WARDEN_HEARTBEAT, SoundSource.BLOCKS, 2.0F, pitch);
            owner.displayClientMessage(Component.literal("◆ Nhịp đập lạ cách bạn " + Math.round(distance) + " khối")
                    .withStyle(ore.color), true);
        }
    }

    private static void finish(ServerLevel level, ServerPlayer owner, WorldData.Core core) {
        level.setAttached(MachSau.WORLD, MachSau.world(level).without(core.pos()));
        Show show = SHOWS.remove(new Key(level.dimension(), core.pos()));
        if (show != null) show.end(owner);
        if (level.getBlockState(core.pos()).is(ModContent.CORE)) level.removeBlock(core.pos(), false);
        Ore ore = Ore.byId(core.ore());
        if (ore == null) return;
        Show.burst(level, core.pos(), ore);
        Rewards.grant(level, owner, ore);
    }

    static void clear() {
        SHOWS.clear();
    }
}
