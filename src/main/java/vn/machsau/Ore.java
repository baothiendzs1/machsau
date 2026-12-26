package vn.machsau;

import static vn.machsau.Zone.*;

import java.util.EnumSet;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.Rarity;

/** Thêm quặng mới tại đây. GIỮ thứ tự từ phổ biến đến hiếm nhất. */
public enum Ore {
    SUONG_NGOC("suong_ngoc", 25, 5, Rarity.COMMON, ChatFormatting.WHITE, 0xB2E2DC, EnumSet.of(REU, DA_LANH, VUC_TOI)),
    DONG_DOM_DOM("dong_dom_dom", 80, 15, Rarity.COMMON, ChatFormatting.YELLOW, 0xDEC434, EnumSet.of(REU, DA_LANH, VUC_TOI)),
    LAM_TRIEU("lam_trieu", 400, 80, Rarity.UNCOMMON, ChatFormatting.AQUA, 0x2C96D6, EnumSet.of(DA_LANH, VUC_TOI)),
    HUYET_LUU("huyet_luu", 2_000, 400, Rarity.UNCOMMON, ChatFormatting.RED, 0xE02C4C, EnumSet.of(DA_LANH, VUC_TOI)),
    TRO_PHUONG("tro_phuong", 3_000, 600, Rarity.UNCOMMON, ChatFormatting.GOLD, 0xF08024, EnumSet.of(THAN_HONG)),
    TRANG_KHUYET("trang_khuyet", 10_000, 2_000, Rarity.RARE, ChatFormatting.BLUE, 0x788CEC, EnumSet.of(VUC_TOI)),
    MANH_HU_KHONG("manh_hu_khong", 15_000, 3_500, Rarity.RARE, ChatFormatting.DARK_PURPLE, 0x9C52E6, EnumSet.of(HU_KHONG)),
    TIM_DUNG_NHAM("tim_dung_nham", 40_000, 9_000, Rarity.RARE, ChatFormatting.DARK_RED, 0xFF4A14, EnumSet.of(THAN_HONG)),
    LOI_SAO_ROI("loi_sao_roi", 250_000, 60_000, Rarity.EPIC, ChatFormatting.LIGHT_PURPLE, 0xF68CE2, EnumSet.of(VUC_TOI, THAN_HONG, HU_KHONG)),
    GIOT_THOI_GIAN("giot_thoi_gian", 5_000_000, 1_500_000, Rarity.EPIC, ChatFormatting.GREEN, 0x50D682, EnumSet.allOf(Zone.class)),
    VONG_AM("vong_am_khoi_nguyen", 1_000_000_000, 500_000_000, Rarity.EPIC, ChatFormatting.DARK_AQUA, 0x1EE6E6, EnumSet.allOf(Zone.class));

    public final String id;
    public final int oneIn;
    public final long value;
    public final Rarity rarity;
    public final ChatFormatting color;
    public final int rgb;
    public final EnumSet<Zone> zones;

    Ore(String id, int oneIn, long value, Rarity rarity, ChatFormatting color, int rgb, EnumSet<Zone> zones) {
        this.id = id;
        this.oneIn = oneIn;
        this.value = value;
        this.rarity = rarity;
        this.color = color;
        this.rgb = rgb;
        this.zones = zones;
    }

    /** 0 = thường, 1 = quý hiếm, 2 = sử thi, 3 = huyền thoại, 4 = khởi nguyên. */
    public int tier() {
        if (oneIn >= 100_000_000) return 4;
        if (oneIn >= 100_000) return 3;
        if (oneIn >= 10_000) return 2;
        return oneIn >= 2_000 ? 1 : 0;
    }

    public String tierName() {
        return switch (tier()) {
            case 4 -> "KHỞI NGUYÊN";
            case 3 -> "HUYỀN THOẠI";
            case 2 -> "SỬ THI";
            case 1 -> "QUÝ HIẾM";
            default -> "THƯỜNG";
        };
    }

    public static Ore byId(String id) {
        for (Ore ore : values()) {
            if (ore.id.equals(id)) return ore;
        }
        return null;
    }
}
