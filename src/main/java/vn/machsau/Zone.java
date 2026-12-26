package vn.machsau;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

public enum Zone {
    REU("Tầng Rêu"),
    DA_LANH("Tầng Đá Lạnh"),
    VUC_TOI("Tầng Vực Tối"),
    THAN_HONG("Tầng Than Hồng"),
    HU_KHONG("Tầng Hư Không");

    public final String title;

    Zone(String title) {
        this.title = title;
    }

    public static Zone of(ServerLevel level, BlockPos pos) {
        if (level.dimension() == Level.NETHER) return THAN_HONG;
        if (level.dimension() == Level.END) return HU_KHONG;
        int y = pos.getY();
        return y >= 32 ? REU : y >= 0 ? DA_LANH : VUC_TOI;
    }
}
