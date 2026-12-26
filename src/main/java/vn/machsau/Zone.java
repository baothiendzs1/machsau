package vn.machsau;

import java.util.Optional;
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
        // Trong Khu Mỏ, tầng được tính theo độ sâu của mỏ
        Optional<WorldData.MineArea> mine = MachSau.world(level).mine();
        if (mine.isPresent() && mine.get().contains(pos)) {
            int below = mine.get().top() - pos.getY();
            int third = mine.get().depth() / 3;
            return below < third ? REU : below < third * 2 ? DA_LANH : VUC_TOI;
        }
        int y = pos.getY();
        return y >= 32 ? REU : y >= 0 ? DA_LANH : VUC_TOI;
    }
}
