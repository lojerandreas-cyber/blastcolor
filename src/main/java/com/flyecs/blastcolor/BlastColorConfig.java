package com.flyecs.blastcolor;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;

/** Persistent settings, stored in config/blastcolor.json. */
public final class BlastColorConfig {
    public static boolean enabled = true;
    /** 0xRRGGBB */
    public static int rgb = 0xFF3030;
    /** 0..1, how strongly the colour is applied (1 = full multiply, 0 = no change). */
    public static float intensity = 0.85f;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private BlastColorConfig() {}

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("blastcolor.json");
    }

    public static void load() {
        Path p = path();
        if (!Files.exists(p)) {
            save();
            return;
        }
        try (Reader r = Files.newBufferedReader(p)) {
            JsonObject o = JsonParser.parseReader(r).getAsJsonObject();
            if (o.has("enabled")) enabled = o.get("enabled").getAsBoolean();
            if (o.has("color")) rgb = parseHex(o.get("color").getAsString(), rgb);
            if (o.has("intensity")) intensity = clamp01(o.get("intensity").getAsFloat());
        } catch (Exception e) {
            BlastColorClient.LOGGER.warn("Could not read blastcolor.json, using defaults", e);
        }
    }

    public static void save() {
        try {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", enabled);
            o.addProperty("color", hex());
            o.addProperty("intensity", intensity);
            Files.writeString(path(), GSON.toJson(o));
        } catch (Exception e) {
            BlastColorClient.LOGGER.warn("Could not save blastcolor.json", e);
        }
    }

    public static String hex() {
        return String.format("#%06X", rgb & 0xFFFFFF);
    }

    /** Accepts "#RRGGBB" or "RRGGBB". Returns fallback if invalid. */
    public static int parseHex(String s, int fallback) {
        if (s == null) return fallback;
        String t = s.trim();
        if (t.startsWith("#")) t = t.substring(1);
        if (t.length() != 6) return fallback;
        try {
            return Integer.parseInt(t, 16) & 0xFFFFFF;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public static float clamp01(float v) {
        return v < 0 ? 0 : Math.min(v, 1);
    }

    /**
     * Multiplies an ARGB tint (as produced by the vanilla armor renderer) with the chosen colour.
     * Multiplying keeps the original armor texture and all its details visible.
     */
    public static int applyTo(int argb) {
        int r = (rgb >> 16) & 0xFF, g = (rgb >> 8) & 0xFF, b = rgb & 0xFF;
        // blend the colour towards white by (1 - intensity) so intensity < 1 is subtler
        int fr = Math.round(255 + (r - 255) * intensity);
        int fg = Math.round(255 + (g - 255) * intensity);
        int fb = Math.round(255 + (b - 255) * intensity);
        int a = (argb >>> 24) & 0xFF;
        int or = ((argb >> 16) & 0xFF) * fr / 255;
        int og = ((argb >> 8) & 0xFF) * fg / 255;
        int ob = (argb & 0xFF) * fb / 255;
        return (a << 24) | (or << 16) | (og << 8) | ob;
    }
}
