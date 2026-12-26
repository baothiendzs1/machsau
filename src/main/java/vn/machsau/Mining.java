package vn.machsau;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
            boolean eclipse = tool.is(ModContent.CUOC_NHAT_THUC);
            boolean wide = eclipse || tool.is(ModContent.CUOC_TRIEU_DANG) || tool.is(ModContent.CUOC_SAO_ROI);
            roll(level, miner, pos, luck);
            if (wide && !miner.isShiftKeyDown()) mineAround(level, miner, pos, tool, luck, eclipse ? 2 : 1);
        });
    }

    static double luck(ServerPlayer player, ItemStack tool) {
        double base = tool.is(ModContent.CUOC_NHAT_THUC) ? 40
                : tool.is(ModContent.CUOC_SAO_ROI) ? 15
                : tool.is(ModContent.CUOC_TRIEU_DANG) ? 5
                : tool.is(ModContent.CUOC_DOM_DOM) ? 2 : 1;
        return base * MachSau.data(player).bonus();
    }

    static boolean isStone(BlockState state) {
        return state.is(BlockTags.BASE_STONE_OVERWORLD)
                || state.is(BlockTags.BASE_STONE_NETHER)
                || state.is(Blocks.END_STONE);
    }

    private static void mineAround(ServerLevel level, ServerPlayer player, BlockPos center, ItemStack tool,
                                   double luck, int depth) {
        Direction facing = Direction.orderedByNearest(player)[0];
        Direction.Axis axis = facing.getAxis();
        for (int d = 0; d < depth; d++) {
            BlockPos layer = center.relative(facing, d);
            for (int a = -1; a <= 1; a++) {
                for (int b = -1; b <= 1; b++) {
                    if ((d == 0 && a == 0 && b == 0) || tool.isEmpty()) continue;
                    BlockPos target = switch (axis) {
                        case X -> layer.offset(0, a, b);
                        case Y -> layer.offset(a, 0, b);
                        case Z -> layer.offset(a, b, 0);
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
    }

    /** Xét từ quặng hiếm nhất; mỗi khối đá cho tối đa 1 quặng. */
    private static void roll(ServerLevel level, ServerPlayer player, BlockPos pos, double luck) {
        Zone zone = Zone.of(level, pos);
        Ore[] ores = Ore.values();
        for (int i = ores.length - 1; i >= 0; i--) {
            Ore ore = ores[i];
            if (ore.zones.contains(zone) && level.getRandom().nextDouble() < luck / ore.oneIn) {
                // Quặng quý không vào túi ngay mà ẩn thành Hạch Quặng sau lớp đá
                if (ore.tier() >= 1) Cores.hide(level, player, pos, ore);
                else Rewards.grant(level, player, ore);
                return;
            }
        }
    }
}
