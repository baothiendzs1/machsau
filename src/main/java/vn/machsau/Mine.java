package vn.machsau;

import java.util.Locale;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Khu Mỏ: khối đá lớn tự "sụp" và tái tạo theo đồng hồ đếm ngược. */
final class Mine {
    private static final int SIZE = 17;
    private static final int DEPTH = 30;

    private static ServerBossEvent bar;
    private static int remaining = -1; // giây

    /** Trả về null nếu thành công, ngược lại là thông báo lỗi. */
    static String create(ServerLevel level, BlockPos feet, int minutes) {
        BlockPos min = feet.offset(-SIZE / 2, -DEPTH, -SIZE / 2);
        if (min.getY() <= level.getMinY()) {
            return "Hãy đứng cao hơn (ít nhất Y = " + (level.getMinY() + DEPTH + 1) + ").";
        }
        for (BlockPos p : BlockPos.betweenClosed(min, min.offset(SIZE - 1, DEPTH - 1, SIZE - 1))) {
            if (level.getBlockEntity(p) != null) return "Khu này có rương hoặc khối chứa đồ, hãy chọn chỗ khác.";
        }
        WorldData.MineArea area = new WorldData.MineArea(min, SIZE, DEPTH, minutes);
        fill(level, area);
        level.setAttached(MachSau.WORLD, MachSau.world(level).withMine(Optional.of(area)));
        remaining = minutes * 60;
        return null;
    }

    static boolean reset(MinecraftServer server) {
        ServerLevel level = server.overworld();
        Optional<WorldData.MineArea> mine = MachSau.world(level).mine();
        if (mine.isEmpty()) return false;
        WorldData.MineArea area = mine.get();
        for (ServerPlayer player : level.players()) {
            if (area.contains(player.blockPosition()) || area.contains(player.blockPosition().above())) {
                toTop(player, area);
            }
        }
        fill(level, area);
        remaining = area.minutes() * 60;
        return true;
    }

    static void toTop(ServerPlayer player, WorldData.MineArea area) {
        player.teleportTo(area.min().getX() + area.size() / 2 + 0.5, area.top() + 1,
                area.min().getZ() + area.size() / 2 + 0.5);
    }

    static void delete(ServerLevel level) {
        level.setAttached(MachSau.WORLD, MachSau.world(level).withMine(Optional.empty()));
        hideBar();
    }

    private static void fill(ServerLevel level, WorldData.MineArea area) {
        RandomSource random = level.getRandom();
        BlockPos max = area.min().offset(area.size() - 1, area.depth() - 1, area.size() - 1);
        for (BlockPos p : BlockPos.betweenClosed(area.min(), max)) {
            if (level.getBlockEntity(p) != null) continue; // không xóa rương người chơi đặt
            int below = area.top() - p.getY();
            int roll = random.nextInt(10);
            Block block;
            if (below < area.depth() / 3) {
                block = roll == 0 ? Blocks.ANDESITE : roll == 1 ? Blocks.DIORITE : Blocks.STONE;
            } else if (below < area.depth() * 2 / 3) {
                block = roll < 3 ? Blocks.TUFF : roll < 5 ? Blocks.ANDESITE : Blocks.STONE;
            } else {
                block = roll < 3 ? Blocks.TUFF : Blocks.DEEPSLATE;
            }
            level.setBlock(p, block.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    static void tick(MinecraftServer server) {
        if (server.getTickCount() % 20 != 0) return;
        ServerLevel level = server.overworld();
        Optional<WorldData.MineArea> mine = MachSau.world(level).mine();
        if (mine.isEmpty()) {
            hideBar();
            return;
        }
        WorldData.MineArea area = mine.get();
        if (remaining < 0) remaining = area.minutes() * 60;
        remaining--;
        if (remaining <= 0) {
            reset(server);
            server.getPlayerList().broadcastSystemMessage(
                    Component.literal("⛏ Mỏ đã sụp và tái tạo!").withStyle(ChatFormatting.GOLD), false);
        }

        if (bar == null) {
            bar = new ServerBossEvent(Component.empty(), BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.PROGRESS);
        }
        bar.setName(Component.literal(String.format(Locale.ROOT, "⛏ Mỏ sụp sau %02d:%02d", remaining / 60, remaining % 60)));
        bar.setProgress(Math.max(0.0F, Math.min(1.0F, remaining / (area.minutes() * 60.0F))));
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.level() == level && near(area, player.blockPosition())) bar.addPlayer(player);
            else bar.removePlayer(player);
        }
        if (remaining == 60 || remaining == 10) {
            for (ServerPlayer player : bar.getPlayers()) {
                player.displayClientMessage(Component.literal("Mỏ sẽ sụp sau " + remaining + " giây!")
                        .withStyle(ChatFormatting.RED), false);
            }
        }
    }

    private static boolean near(WorldData.MineArea area, BlockPos p) {
        BlockPos min = area.min();
        return p.getX() >= min.getX() - 8 && p.getX() < min.getX() + area.size() + 8
                && p.getZ() >= min.getZ() - 8 && p.getZ() < min.getZ() + area.size() + 8
                && p.getY() >= min.getY() - 5 && p.getY() <= area.top() + 12;
    }

    private static void hideBar() {
        if (bar != null) bar.removeAllPlayers();
        clear();
    }

    static void clear() {
        bar = null;
        remaining = -1;
    }
}
