package vn.machsau;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

public final class ModContent {
    public static final Map<Ore, Item> ORES = new EnumMap<>(Ore.class);
    public static Item CUOC_DOM_DOM;
    public static Item CUOC_TRIEU_DANG;
    public static Item CUOC_SAO_ROI;
    public static Item CUOC_NHAT_THUC;
    public static Block CORE;

    static void init() {
        for (Ore ore : Ore.values()) {
            Item.Properties props = new Item.Properties()
                    .rarity(ore.rarity)
                    .component(DataComponents.LORE, new ItemLore(List.of(
                            line("Độ hiếm: 1/" + MachSau.number(ore.oneIn), ChatFormatting.GRAY),
                            line("Giá bán: " + MachSau.number(ore.value) + " xu", ChatFormatting.GOLD))));
            if (ore.oneIn >= 10_000) props.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
            ORES.put(ore, register(ore.id, props));
        }

        CUOC_DOM_DOM = register("cuoc_dom_dom", pickaxe(ToolMaterial.IRON, "May mắn x2"));
        CUOC_TRIEU_DANG = register("cuoc_trieu_dang", pickaxe(ToolMaterial.DIAMOND, "May mắn x5, đào 3x3 (giữ Shift để đào 1 khối)"));
        CUOC_SAO_ROI = register("cuoc_sao_roi", pickaxe(ToolMaterial.NETHERITE, "May mắn x15, đào 3x3 (giữ Shift để đào 1 khối)"));

        CUOC_NHAT_THUC = register("cuoc_nhat_thuc", pickaxe(ToolMaterial.NETHERITE, "May mắn x40, đào 3x3x2 (giữ Shift để đào 1 khối)"));

        // Vật phẩm chỉ dùng để dựng hiệu ứng, không có trong tab sáng tạo
        register("fx_khung", new Item.Properties());
        register("fx_manh", new Item.Properties());

        ResourceKey<Block> coreKey = ResourceKey.create(Registries.BLOCK, MachSau.id("hach_quang"));
        CORE = Registry.register(BuiltInRegistries.BLOCK, coreKey, new Block(BlockBehaviour.Properties.of()
                .setId(coreKey)
                .strength(2.0F, 3_600_000.0F)
                .lightLevel(state -> 12)
                .sound(SoundType.AMETHYST)
                .pushReaction(PushReaction.BLOCK)
                .noLootTable()));

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, MachSau.id("tab"), FabricItemGroup.builder()
                .title(Component.translatable("itemGroup.machsau"))
                .icon(() -> new ItemStack(CUOC_NHAT_THUC))
                .displayItems((params, output) -> {
                    output.accept(CUOC_DOM_DOM);
                    output.accept(CUOC_TRIEU_DANG);
                    output.accept(CUOC_SAO_ROI);
                    output.accept(CUOC_NHAT_THUC);
                    for (Item item : ORES.values()) output.accept(item);
                })
                .build());
    }

    private static Component line(String text, ChatFormatting color) {
        return Component.literal(text).withStyle(color);
    }

    private static Item.Properties pickaxe(ToolMaterial material, String lore) {
        return new Item.Properties()
                .pickaxe(material, 1.0F, -2.8F)
                .component(DataComponents.LORE, new ItemLore(List.of(line(lore, ChatFormatting.AQUA))));
    }

    private static Item register(String name, Item.Properties props) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, MachSau.id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, new Item(props.setId(key)));
    }
}
