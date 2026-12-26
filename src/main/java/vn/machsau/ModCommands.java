package vn.machsau;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class ModCommands {
    private static final int MAX_LUCK_LEVEL = 20;
    private static final int MAX_REBIRTHS = 10;

    static void init() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> dispatcher.register(
                Commands.literal("machsau")
                        .executes(ctx -> info(ctx.getSource()))
                        .then(Commands.literal("sotay").executes(ctx -> index(ctx.getSource())))
                        .then(Commands.literal("ban")
                                .executes(ctx -> sell(ctx.getSource(), false))
                                .then(Commands.literal("tatca").executes(ctx -> sell(ctx.getSource(), true))))
                        .then(Commands.literal("nangcap").executes(ctx -> upgrade(ctx.getSource())))
                        .then(Commands.literal("luanhoi")
                                .executes(ctx -> rebirth(ctx.getSource(), false))
                                .then(Commands.literal("xacnhan").executes(ctx -> rebirth(ctx.getSource(), true))))
                        .then(Commands.literal("mo")
                                .then(Commands.literal("ve").executes(ctx -> mineHome(ctx.getSource())))
                                .then(Commands.literal("tao")
                                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                                        .executes(ctx -> mineCreate(ctx.getSource(), 30))
                                        .then(Commands.argument("phut", IntegerArgumentType.integer(1, 180))
                                                .executes(ctx -> mineCreate(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "phut")))))
                                .then(Commands.literal("reset")
                                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                                        .executes(ctx -> mineReset(ctx.getSource())))
                                .then(Commands.literal("xoa")
                                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                                        .executes(ctx -> mineDelete(ctx.getSource()))))
                        .then(Commands.literal("thu")
                                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                                .executes(ctx -> test(ctx.getSource(), 3))
                                .then(Commands.argument("bac", IntegerArgumentType.integer(1, 4))
                                        .executes(ctx -> test(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "bac")))))));
    }

    private static int info(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerData data = MachSau.data(player);
        say(player, "=== Mạch Sâu ===", ChatFormatting.AQUA);
        say(player, "Xu: " + MachSau.number(data.coins()) + " | May mắn cấp " + data.luckLevel()
                + " | Luân hồi " + data.rebirths(), ChatFormatting.WHITE);
        say(player, "Tổng may mắn với đồ đang cầm: x" + Mining.luck(player, player.getMainHandItem()), ChatFormatting.WHITE);
        say(player, "/machsau sotay | ban | ban tatca | nangcap | luanhoi | mo | thu", ChatFormatting.GRAY);
        return 1;
    }

    private static int index(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerData data = MachSau.data(player);
        say(player, "=== Sổ Tay Quặng ===", ChatFormatting.AQUA);
        for (Ore ore : Ore.values()) {
            int count = data.found().getOrDefault(ore.id, 0);
            Component name = count > 0
                    ? Component.translatable("item.machsau." + ore.id).withStyle(ore.color)
                    : Component.literal("???").withStyle(ChatFormatting.DARK_GRAY);
            String places = String.join(", ", ore.zones.stream().map(zone -> zone.title).toList());
            player.displayClientMessage(Component.empty().append(name)
                    .append(" 1/" + MachSau.number(ore.oneIn) + " - đã đào: " + count + " - " + places), false);
        }
        return 1;
    }

    private static int sell(CommandSourceStack source, boolean all) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        long total = 0;
        if (all) {
            for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
                ItemStack stack = player.getInventory().getItem(slot);
                long worth = worth(stack);
                if (worth > 0) {
                    total += worth;
                    player.getInventory().setItem(slot, ItemStack.EMPTY);
                }
            }
        } else {
            ItemStack held = player.getMainHandItem();
            total = worth(held);
            if (total > 0) held.setCount(0);
        }

        if (total == 0) {
            say(player, all ? "Không có quặng nào để bán." : "Hãy cầm quặng cần bán, hoặc dùng /machsau ban tatca", ChatFormatting.RED);
            return 0;
        }
        PlayerData data = MachSau.data(player);
        player.setAttached(MachSau.DATA, data.withCoins(data.coins() + total));
        say(player, "Đã bán được " + MachSau.number(total) + " xu.", ChatFormatting.GOLD);
        return 1;
    }

    private static long worth(ItemStack stack) {
        for (Ore ore : Ore.values()) {
            if (stack.is(ModContent.ORES.get(ore))) return ore.value * stack.getCount();
        }
        return 0;
    }

    private static int upgrade(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerData data = MachSau.data(player);
        if (data.luckLevel() >= MAX_LUCK_LEVEL) {
            say(player, "May mắn đã đạt cấp tối đa. Thử /machsau luanhoi", ChatFormatting.YELLOW);
            return 0;
        }
        long cost = 100L << data.luckLevel();
        if (data.coins() < cost) {
            say(player, "Cần " + MachSau.number(cost) + " xu.", ChatFormatting.RED);
            return 0;
        }
        player.setAttached(MachSau.DATA, data.upgraded(cost));
        say(player, "May mắn lên cấp " + (data.luckLevel() + 1) + "!", ChatFormatting.GREEN);
        return 1;
    }

    private static int rebirth(CommandSourceStack source, boolean confirmed) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerData data = MachSau.data(player);
        if (data.rebirths() >= MAX_REBIRTHS) {
            say(player, "Bạn đã đạt số lần luân hồi tối đa.", ChatFormatting.YELLOW);
            return 0;
        }
        long cost = 50_000L;
        for (int i = 0; i < data.rebirths(); i++) cost *= 5;
        if (data.coins() < cost) {
            say(player, "Luân hồi cần " + MachSau.number(cost) + " xu.", ChatFormatting.RED);
            return 0;
        }
        if (!confirmed) {
            say(player, "Luân hồi sẽ xóa TOÀN BỘ xu và cấp may mắn, đổi lại thêm +50% may mắn vĩnh viễn.", ChatFormatting.YELLOW);
            say(player, "Gõ /machsau luanhoi xacnhan để đồng ý.", ChatFormatting.YELLOW);
            return 1;
        }
        player.setAttached(MachSau.DATA, data.reborn());
        say(player, "Bạn đã luân hồi lần thứ " + (data.rebirths() + 1) + "!", ChatFormatting.LIGHT_PURPLE);
        return 1;
    }

    private static int mineCreate(CommandSourceStack source, int minutes) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel level = (ServerLevel) player.level();
        if (level.dimension() != Level.OVERWORLD) {
            say(player, "Chỉ tạo được mỏ ở Overworld.", ChatFormatting.RED);
            return 0;
        }
        String error = Mine.create(level, player.blockPosition(), minutes);
        if (error != null) {
            say(player, error, ChatFormatting.RED);
            return 0;
        }
        say(player, "Đã tạo mỏ ngay dưới chân bạn, sụp sau mỗi " + minutes + " phút.", ChatFormatting.GREEN);
        return 1;
    }

    private static int mineReset(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        boolean done = Mine.reset(((ServerLevel) player.level()).getServer());
        say(player, done ? "Đã tái tạo mỏ." : "Chưa có mỏ nào.", done ? ChatFormatting.GREEN : ChatFormatting.RED);
        return done ? 1 : 0;
    }

    private static int mineDelete(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Mine.delete(((ServerLevel) player.level()).getServer().overworld());
        say(player, "Đã tắt đồng hồ mỏ (các khối đá vẫn còn).", ChatFormatting.GREEN);
        return 1;
    }

    private static int mineHome(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel level = (ServerLevel) player.level();
        Optional<WorldData.MineArea> mine = MachSau.world(level).mine();
        if (level.dimension() != Level.OVERWORLD || mine.isEmpty()) {
            say(player, "Hãy đứng ở Overworld và cần có mỏ (/machsau mo tao).", ChatFormatting.RED);
            return 0;
        }
        Mine.toTop(player, mine.get());
        return 1;
    }

    /** Đặt một Hạch Quặng trước mặt để xem thử hiệu ứng. */
    private static int test(CommandSourceStack source, int tier) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel level = (ServerLevel) player.level();
        List<Ore> choices = Arrays.stream(Ore.values()).filter(ore -> ore.tier() == tier).toList();
        Vec3 look = player.getLookAngle();
        double length = Math.sqrt(look.x * look.x + look.z * look.z);
        double dx = length < 0.01 ? 0 : look.x / length;
        double dz = length < 0.01 ? 1 : look.z / length;
        BlockPos spot = BlockPos.containing(player.getX() + dx * 6, player.getY(), player.getZ() + dz * 6);
        if (choices.isEmpty() || level.getBlockEntity(spot) != null) {
            say(player, "Không đặt được ở đây, hãy quay sang hướng khác.", ChatFormatting.RED);
            return 0;
        }
        Cores.place(level, player, spot, choices.get(level.getRandom().nextInt(choices.size())));
        return 1;
    }

    private static void say(ServerPlayer player, String text, ChatFormatting color) {
        player.displayClientMessage(Component.literal(text).withStyle(color), false);
    }
}
