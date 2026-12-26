package vn.machsau;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;

public record WorldData(List<Core> cores, Optional<MineArea> mine) {

    public record Core(BlockPos pos, String ore, UUID owner) {
        static final Codec<Core> CODEC = RecordCodecBuilder.create(i -> i.group(
                BlockPos.CODEC.fieldOf("pos").forGetter(Core::pos),
                Codec.STRING.fieldOf("ore").forGetter(Core::ore),
                UUIDUtil.CODEC.fieldOf("owner").forGetter(Core::owner)
        ).apply(i, Core::new));
    }

    public record MineArea(BlockPos min, int size, int depth, int minutes) {
        static final Codec<MineArea> CODEC = RecordCodecBuilder.create(i -> i.group(
                BlockPos.CODEC.fieldOf("min").forGetter(MineArea::min),
                Codec.INT.fieldOf("size").forGetter(MineArea::size),
                Codec.INT.fieldOf("depth").forGetter(MineArea::depth),
                Codec.INT.fieldOf("minutes").forGetter(MineArea::minutes)
        ).apply(i, MineArea::new));

        int top() {
            return min.getY() + depth - 1;
        }

        boolean contains(BlockPos p) {
            return p.getX() >= min.getX() && p.getX() < min.getX() + size
                    && p.getZ() >= min.getZ() && p.getZ() < min.getZ() + size
                    && p.getY() >= min.getY() && p.getY() <= top();
        }
    }

    public static final WorldData EMPTY = new WorldData(List.of(), Optional.empty());

    public static final Codec<WorldData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Core.CODEC.listOf().optionalFieldOf("cores", List.of()).forGetter(WorldData::cores),
            MineArea.CODEC.optionalFieldOf("mine").forGetter(WorldData::mine)
    ).apply(i, WorldData::new));

    Optional<Core> coreAt(BlockPos pos) {
        return cores.stream().filter(core -> core.pos().equals(pos)).findFirst();
    }

    WorldData with(Core core) {
        List<Core> copy = new ArrayList<>(without(core.pos()).cores());
        copy.add(core);
        return new WorldData(List.copyOf(copy), mine);
    }

    WorldData without(BlockPos pos) {
        return new WorldData(cores.stream().filter(core -> !core.pos().equals(pos)).toList(), mine);
    }

    WorldData withMine(Optional<MineArea> newMine) {
        return new WorldData(cores, newMine);
    }
}
