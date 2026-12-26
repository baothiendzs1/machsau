package vn.machsau;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.item.ItemStack;

/** Trao quặng và hiển thị thông báo. */
final class Rewards {
    private record Banner(ServerBossEvent bar, int until) {}

    private static final List<Banner> BANNERS = new ArrayList<>();

    static void grant(ServerLevel level, ServerPlayer player, Ore ore) {
        ItemStack stack = new ItemStack(ModContent.ORES.get(ore));
        if (!player.getInventory().add(stack)) player.drop(stack, false);

        PlayerData data = MachSau.data(player);
        boolean first = !data.found().containsKey(ore.id);
        player.setAttached(MachSau.DATA, data.withFound(ore.id));

        Component name = Component.translatable("item.machsau." + ore.id).withStyle(ore.color);
        String odds = "1/" + MachSau.number(ore.oneIn);

        if (ore.tier() == 0) {
            player.displayClientMessage(Component.literal("+ ").append(name).append(" (" + odds + ")"), true);
            level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.0F);
        } else {
            Zone zone = Zone.of(level, player.blockPosition());
            level.getServer().getPlayerList().broadcastSystemMessage(Component.literal("⛏ ")
                    .append(player.getDisplayName()).append(" đào được ").append(name)
                    .append(" (" + odds + ") tại " + zone.title + "!"), false);
            banner(level.getServer(), player, ore, name, odds);
        }

        if (ore.tier() >= 3) {
            player.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(odds)));
            player.connection.send(new ClientboundSetTitleTextPacket(name));
            level.playSound(null, player.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0F, 1.0F);
        }

        if (first) {
            player.displayClientMessage(Component.literal("Mới! Đã ghi vào Sổ Tay: ")
                    .withStyle(ChatFormatting.GREEN).append(name), false);
        }
    }

    private static void banner(MinecraftServer server, ServerPlayer player, Ore ore, Component name, String odds) {
        BossEvent.BossBarColor color = switch (ore.tier()) {
            case 1 -> BossEvent.BossBarColor.BLUE;
            case 2 -> BossEvent.BossBarColor.PURPLE;
            case 3 -> BossEvent.BossBarColor.YELLOW;
            default -> BossEvent.BossBarColor.RED;
        };
        Component text = Component.literal("◆ PHÁT HIỆN " + ore.tierName() + " ◆ " + odds + " — ")
                .withStyle(ore.color).append(name);
        ServerBossEvent bar = new ServerBossEvent(text, color, BossEvent.BossBarOverlay.PROGRESS);
        bar.addPlayer(player);
        BANNERS.add(new Banner(bar, server.getTickCount() + 140));
    }

    static void tick(MinecraftServer server) {
        Iterator<Banner> it = BANNERS.iterator();
        while (it.hasNext()) {
            Banner banner = it.next();
            if (server.getTickCount() >= banner.until()) {
                banner.bar().removeAllPlayers();
                it.remove();
            }
        }
    }

    static void clear() {
        BANNERS.clear();
    }
}
