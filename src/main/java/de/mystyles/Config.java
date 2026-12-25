package de.mystyles;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;

public class Config {
    public boolean enabled = true, dropGuard = true, totemParticles = true;
    public boolean ping = true, clock = false, summary = true, embers = true;
    public java.util.Set<String> counted = new java.util.LinkedHashSet<>(java.util.List.of("minecraft:totem_of_undying", "minecraft:golden_apple", "minecraft:ender_pearl"));
    public float handX = 0f, handY = 0f, loot = 1f;
    public java.util.Set<String> locked = new java.util.HashSet<>();
    public float totemHand = 0.6f, totemPop = 0.5f, shield = 1f, items = 1f, hudScale = 1f;
    public boolean hud = true, fps = true, coords = true, armor = true, totemCount = true, noFire = false, zoom = true;
    public int color = 0, corner = 0;

    public static Config I = new Config();
    private static Path path() { return FabricLoader.getInstance().getConfigDir().resolve("drachen.json"); }

    public static void load() {
        try {
            Config c = new Gson().fromJson(Files.readString(path()), Config.class);
            if (c != null) I = c;
        } catch (Exception ignored) { }
    }
    public static void save() {
        try { Files.writeString(path(), new Gson().toJson(I)); } catch (Exception ignored) { }
    }
}
