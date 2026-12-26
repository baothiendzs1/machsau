package vn.machsau;

import static vn.machsau.Zone.*;

import java.util.EnumSet;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.Rarity;

/** Thêm quặng mới tại đây. GIỮ thứ tự từ phổ biến đến hiếm nhất. */
public enum Ore {
    SUONG_NGOC("suong_ngoc", 25, 5, Rarity.COMMON, ChatFormatting.WHITE, EnumSet.of(REU, DA_LANH, VUC_TOI)),
    DONG_DOM_DOM("dong_dom_dom", 80, 15, Rarity.COMMON, ChatFormatting.YELLOW, EnumSet.of(REU, DA_LANH, VUC_TOI)),
    LAM_TRIEU("lam_trieu", 400, 80, Rarity.UNCOMMON, ChatFormatting.AQUA, EnumSet.of(DA_LANH, VUC_TOI)),
    HUYET_LUU("huyet_luu", 2_000, 400, Rarity.UNCOMMON, ChatFormatting.RED, EnumSet.of(DA_LANH, VUC_TOI)),
    TRO_PHUONG("tro_phuong", 3_000, 600, Rarity.UNCOMMON, ChatFormatting.GOLD, EnumSet.of(THAN_HONG)),
    TRANG_KHUYET("trang_khuyet", 10_000, 2_000, Rarity.RARE, ChatFormatting.BLUE, EnumSet.of(VUC_TOI)),
    MANH_HU_KHONG("manh_hu_khong", 15_000, 3_500, Rarity.RARE, ChatFormatting.DARK_PURPLE, EnumSet.of(HU_KHONG)),
    TIM_DUNG_NHAM("tim_dung_nham", 40_000, 9_000, Rarity.RARE, ChatFormatting.DARK_RED, EnumSet.of(THAN_HONG)),
    LOI_SAO_ROI("loi_sao_roi", 250_000, 60_000, Rarity.EPIC, ChatFormatting.LIGHT_PURPLE, EnumSet.of(VUC_TOI, THAN_HONG, HU_KHONG)),
    GIOT_THOI_GIAN("giot_thoi_gian", 5_000_000, 1_500_000, Rarity.EPIC, ChatFormatting.GREEN, EnumSet.allOf(Zone.class)),
    VONG_AM("vong_am_khoi_nguyen", 1_000_000_000, 500_000_000, Rarity.EPIC, ChatFormatting.DARK_AQUA, EnumSet.allOf(Zone.class));

    public final String id;
    public final int oneIn;
    public final long value;
    public final Rarity rarity;
    public final ChatFormatting color;
    public final EnumSet<Zone> zones;

    Ore(String id, int oneIn, long value, Rarity rarity, ChatFormatting color, EnumSet<Zone> zones) {
        this.id = id;
        this.oneIn = oneIn;
        this.value = value;
        this.rarity = rarity;
        this.color = color;
        this.zones = zones;
    }
}
