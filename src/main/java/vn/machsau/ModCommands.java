package vn.machsau;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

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
                                .then(Commands.literal("xacnhan").executes(ctx -> rebirth(ctx.getSource(), true))))));
    }

    private static int info(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerData data = MachSau.data(player);
        say(player, "=== Mạch Sâu ===", ChatFormatting.AQUA);
        say(player, "Xu: " + MachSau.number(data.coins()) + " | May mắn cấp " + data.luckLevel()
                + " | Luân hồi " + data.rebirths(), ChatFormatting.WHITE);
        say(player, "Tổng may mắn với đồ đang cầm: x" + Mining.luck(player, player.getMainHandItem()), ChatFormatting.WHITE);
        say(player, "/machsau sotay | ban | ban tatca | nangcap | luanhoi", ChatFormatting.GRAY);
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

    private static void say(ServerPlayer player, String text, ChatFormatting color) {
        player.displayClientMessage(Component.literal(text).withStyle(color), false);
    }
}
