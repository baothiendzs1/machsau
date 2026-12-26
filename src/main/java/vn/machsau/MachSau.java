package vn.machsau;

import java.util.Locale;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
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

    @Override
    public void onInitialize() {
        ModContent.init();
        Mining.init();
        ModCommands.init();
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
