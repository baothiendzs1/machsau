package vn.machsau;

import java.util.Locale;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public class MachSau implements ModInitializer {
    public static final String MOD_ID = "machsau";

    /** Dữ liệu của từng người chơi, được lưu cùng thế giới và giữ lại khi chết. */
    public static final AttachmentType<PlayerData> DATA = AttachmentRegistry.create(
            id("player_data"),
            builder -> builder
                    .persistent(PlayerData.CODEC)
                    .copyOnDeath()
                    .initializer(() -> PlayerData.EMPTY));

    /** Hạch quặng đang chờ và Khu Mỏ, lưu riêng cho từng chiều không gian. */
    public static final AttachmentType<WorldData> WORLD = AttachmentRegistry.create(
            id("world_data"),
            builder -> builder
                    .persistent(WorldData.CODEC)
                    .initializer(() -> WorldData.EMPTY));

    public static WorldData world(ServerLevel level) {
        return level.getAttachedOrCreate(WORLD);
    }

    @Override
    public void onInitialize() {
        ModContent.init();
        Mining.init();
        ModCommands.init();
        Cores.init();
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            Cores.tick(server);
            Mine.tick(server);
            Rewards.tick(server);
            Aura.tick(server);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            Cores.clear();
            Mine.clear();
            Rewards.clear();
        });
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static PlayerData data(ServerPlayer player) {
        return player.getAttachedOrCreate(DATA);
    }

    /** 1000000 -> 1.000.000 */
    public static String number(long n) {
        return String.format(Locale.US, "%,d", n).replace(',', '.');
    }
}
