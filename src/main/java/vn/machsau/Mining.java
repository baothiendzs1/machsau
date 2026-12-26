package vn.machsau;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class Mining {
    static void init() {
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (!(world instanceof ServerLevel level) || !(player instanceof ServerPlayer miner)) return;
            if (miner.isCreative() || !isStone(state)) return;
            ItemStack tool = miner.getMainHandItem();
            if (!tool.is(ItemTags.PICKAXES)) return;

            double luck = luck(miner, tool);
            boolean wide = tool.is(ModContent.CUOC_TRIEU_DANG) || tool.is(ModContent.CUOC_SAO_ROI);
            roll(level, miner, pos, luck);
            if (wide && !miner.isShiftKeyDown()) mineAround(level, miner, pos, tool, luck);
        });
    }

    static double luck(ServerPlayer player, ItemStack tool) {
        double base = tool.is(ModContent.CUOC_SAO_ROI) ? 15
                : tool.is(ModContent.CUOC_TRIEU_DANG) ? 5
                : tool.is(ModContent.CUOC_DOM_DOM) ? 2 : 1;
        return base * MachSau.data(player).bonus();
    }

    private static boolean isStone(BlockState state) {
        return state.is(BlockTags.BASE_STONE_OVERWORLD)
                || state.is(BlockTags.BASE_STONE_NETHER)
                || state.is(Blocks.END_STONE);
    }

    private static void mineAround(ServerLevel level, ServerPlayer player, BlockPos center, ItemStack tool, double luck) {
        Direction.Axis axis = Direction.orderedByNearest(player)[0].getAxis();
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                if ((a == 0 && b == 0) || tool.isEmpty()) continue;
                BlockPos target = switch (axis) {
                    case X -> center.offset(0, a, b);
                    case Y -> center.offset(a, 0, b);
                    case Z -> center.offset(a, b, 0);
                };
                if (!isStone(level.getBlockState(target)) || !level.mayInteract(player, target)) continue;
                // destroyBlock không kích hoạt lại sự kiện trên nên không bị đệ quy
                if (level.destroyBlock(target, true, player)) {
                    tool.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
                    roll(level, player, target, luck);
                }
            }
        }
    }

    /** Xét từ quặng hiếm nhất; mỗi khối đá cho tối đa 1 quặng. */
    private static void roll(ServerLevel level, ServerPlayer player, BlockPos pos, double luck) {
        Zone zone = Zone.of(level, pos);
        Ore[] ores = Ore.values();
        for (int i = ores.length - 1; i >= 0; i--) {
            Ore ore = ores[i];
            if (ore.zones.contains(zone) && level.getRandom().nextDouble() < luck / ore.oneIn) {
                reward(level, player, ore, zone);
                return;
            }
        }
    }

    private static void reward(ServerLevel level, ServerPlayer player, Ore ore, Zone zone) {
        ItemStack stack = new ItemStack(ModContent.ORES.get(ore));
        if (!player.getInventory().add(stack)) player.drop(stack, false);

        PlayerData data = MachSau.data(player);
        boolean first = !data.found().containsKey(ore.id);
        player.setAttached(MachSau.DATA, data.withFound(ore.id));

        Component name = Component.translatable("item.machsau." + ore.id).withStyle(ore.color);
        String odds = "1/" + MachSau.number(ore.oneIn);

        if (ore.oneIn >= 2_000) {
            Component news = Component.literal("⛏ ").append(player.getDisplayName())
                    .append(" đào được ").append(name)
                    .append(" (" + odds + ") tại " + zone.title + "!");
            level.getServer().getPlayerList().broadcastSystemMessage(news, false);
            level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0F, 1.0F);
        } else {
            player.displayClientMessage(Component.literal("+ ").append(name).append(" (" + odds + ")"), true);
            level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.0F);
        }

        if (ore.oneIn >= 100_000) {
            player.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(odds)));
            player.connection.send(new ClientboundSetTitleTextPacket(name));
            level.playSound(null, player.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0F, 1.0F);
        }

        if (first) {
            player.displayClientMessage(Component.literal("Mới! Đã ghi vào Sổ Tay: ")
                    .withStyle(ChatFormatting.GREEN).append(name), false);
        }
    }
}
