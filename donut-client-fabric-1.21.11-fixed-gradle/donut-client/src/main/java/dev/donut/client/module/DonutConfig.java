package dev.donut.client.module;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;

import java.nio.file.Files;
import java.nio.file.Path;

final class DonutConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path file() { return Minecraft.getInstance().gameDirectory.toPath().resolve("config/donut-client.json"); }

    static void load() {
        try {
            Path path = file();
            if (!Files.exists(path)) return;
            JsonObject root = GSON.fromJson(Files.readString(path), JsonObject.class);
            for (VisualModule module : ModuleManager.all()) {
                if (!root.has(module.name())) continue;
                JsonObject o = root.getAsJsonObject(module.name());
                if (o.has("enabled")) module.enabled(o.get("enabled").getAsBoolean());
                if (o.has("color")) module.color(o.get("color").getAsInt());
                if (o.has("opacity")) module.opacity(o.get("opacity").getAsFloat());
                if (o.has("lineWidth")) module.lineWidth(o.get("lineWidth").getAsFloat());
                if (o.has("range")) module.range(o.get("range").getAsInt());
                if (o.has("mode")) {
                    try { module.mode(VisualModule.Mode.valueOf(o.get("mode").getAsString())); }
                    catch (IllegalArgumentException ignored) {}
                }
                if (module instanceof BlockFinder finder && o.has("blockIds")) finder.blockIds(o.get("blockIds").getAsString());
            }
        } catch (Exception e) { System.err.println("[DONUT] Could not load config: " + e.getMessage()); }
    }

    static void save() {
        try {
            Path path = file();
            Files.createDirectories(path.getParent());
            JsonObject root = new JsonObject();
            for (VisualModule module : ModuleManager.all()) {
                JsonObject o = new JsonObject();
                o.addProperty("enabled", module.enabled());
                o.addProperty("color", module.color());
                o.addProperty("opacity", module.opacity());
                o.addProperty("lineWidth", module.lineWidth());
                o.addProperty("range", module.range());
                o.addProperty("mode", module.mode().name());
                if (module instanceof BlockFinder finder) o.addProperty("blockIds", finder.blockIds());
                root.add(module.name(), o);
            }
            Files.writeString(path, GSON.toJson(root));
        } catch (Exception e) { System.err.println("[DONUT] Could not save config: " + e.getMessage()); }
    }
}
