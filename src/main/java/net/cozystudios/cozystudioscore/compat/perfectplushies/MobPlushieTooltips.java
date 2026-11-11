package net.cozystudios.cozystudioscore.compat.perfectplushies;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

public final class MobPlushieTooltips {

    private MobPlushieTooltips() {}

    public static void registerClient() {
        if (!FabricLoader.getInstance().isModLoaded("phomesteadplushies")) return;

        ItemTooltipCallback.EVENT.register((stack, context, lines) -> {
            Item item = stack.getItem();
            Identifier id = Registries.ITEM.getId(item);
            if (id == null || !"phomesteadplushies".equals(id.getNamespace())) return;
            String path = id.getPath();
            if (path.startsWith("homestead_player_")) return;
            String key = "plushie.description." + path;
            String resolved = Text.translatable(key).getString();
            if (resolved.equals(key)) return;
            int insert = 1;
            for (String line : resolved.split("\n")) {
                lines.add(insert++, Text.literal(line).formatted(Formatting.AQUA));
            }
        });
    }
}
