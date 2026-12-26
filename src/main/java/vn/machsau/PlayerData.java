package vn.machsau;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.Map;

/** Bất biến: mỗi lần thay đổi tạo một bản mới rồi gọi setAttached. */
public record PlayerData(Map<String, Integer> found, long coins, int luckLevel, int rebirths) {
    public static final PlayerData EMPTY = new PlayerData(Map.of(), 0L, 0, 0);

    public static final Codec<PlayerData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("found", Map.of()).forGetter(PlayerData::found),
            Codec.LONG.optionalFieldOf("coins", 0L).forGetter(PlayerData::coins),
            Codec.INT.optionalFieldOf("luck_level", 0).forGetter(PlayerData::luckLevel),
            Codec.INT.optionalFieldOf("rebirths", 0).forGetter(PlayerData::rebirths)
    ).apply(i, PlayerData::new));

    public PlayerData withFound(String oreId) {
        Map<String, Integer> copy = new HashMap<>(found);
        copy.merge(oreId, 1, Integer::sum);
        return new PlayerData(Map.copyOf(copy), coins, luckLevel, rebirths);
    }

    public PlayerData withCoins(long newCoins) {
        return new PlayerData(found, newCoins, luckLevel, rebirths);
    }

    public PlayerData upgraded(long cost) {
        return new PlayerData(found, coins - cost, luckLevel + 1, rebirths);
    }

    public PlayerData reborn() {
        return new PlayerData(found, 0L, 0, rebirths + 1);
    }

    public double bonus() {
        return (1 + 0.25 * luckLevel) * (1 + 0.5 * rebirths);
    }
}
