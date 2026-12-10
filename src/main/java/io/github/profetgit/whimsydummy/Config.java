package io.github.profetgit.whimsydummy;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;

/** `config/whimsy_dummy.json`, re-read when the file changes (PRD §5.8). Unknown keys are kept. */
public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve(WhimsyDummy.ID + ".json");

    /** Client option: the face every dummy is drawn with, one of {@link #EYES}. */
    public String eyes = "cross";
    /** Client option: how every dummy takes a hit, one of {@link #REACTIONS}. */
    public String reaction = "actions";
    /** Server rule: vanilla's 10-tick window in which a weaker second hit does nothing. */
    public boolean iframes = false;
    /** Feel numbers (see {@link Tune}); missing keys take the defaults. */
    public Map<String, Double> tune = new LinkedHashMap<>(Tune.DEFAULTS);

    public static final java.util.List<String> EYES = java.util.List.of("cross", "x", "lids");
    public static final java.util.List<String> REACTIONS = java.util.List.of("storybook", "cartoon", "actions");

    private static volatile Config current = new Config();
    private static long stamp = -1;
    private static int poll;

    public static Config get() {
        return current;
    }

    public static synchronized void load() {
        JsonObject raw = read();
        Config c;
        try {
            c = GSON.fromJson(raw, Config.class);
        } catch (RuntimeException e) {
            WhimsyDummy.LOG.warn("Whimsy Dummy: config has a bad value, using defaults ({})", e.toString());
            c = new Config();
        }
        if (c.eyes == null || !EYES.contains(c.eyes)) c.eyes = "cross";
        if (c.reaction == null || !REACTIONS.contains(c.reaction)) c.reaction = "actions";
        if (c.tune == null) c.tune = new LinkedHashMap<>();
        for (var e : Tune.DEFAULTS.entrySet()) c.tune.putIfAbsent(e.getKey(), e.getValue());
        current = c;
        write(c, raw);
    }

    /** False when there is no such key. */
    public static synchronized boolean set(String key, double value) {
        if (key.equals("iframes")) current.iframes = value != 0;
        else if (Tune.DEFAULTS.containsKey(key)) current.tune.put(key, value);
        else return false;
        write(current, read());
        return true;
    }

    public static synchronized void save() {
        write(current, read());
    }

    public static String describe() {
        return "iframes=" + (current.iframes ? 1 : 0) + " " + current.tune;
    }

    private static JsonObject read() {
        try {
            if (Files.exists(FILE)) {
                JsonElement e = JsonParser.parseString(Files.readString(FILE));
                if (e.isJsonObject()) return e.getAsJsonObject();
            }
        } catch (IOException | RuntimeException e) {
            WhimsyDummy.LOG.warn("Whimsy Dummy: config unreadable, using defaults ({})", e.toString());
        }
        return new JsonObject();
    }

    private static void write(Config c, JsonObject raw) {
        JsonObject merged = GSON.toJsonTree(c).getAsJsonObject();
        for (String k : raw.keySet()) if (!merged.has(k)) merged.add(k, raw.get(k));
        try {
            Files.createDirectories(FILE.getParent());
            String text = GSON.toJson(merged);
            if (!Files.exists(FILE) || !Files.readString(FILE).equals(text)) Files.writeString(FILE, text);
            stamp = Files.getLastModifiedTime(FILE).toMillis();
        } catch (IOException e) {
            WhimsyDummy.LOG.warn("Whimsy Dummy: could not write the config ({})", e.toString());
        }
    }

    /** Every 40 ticks (server and client both call it): reload when the file's modification time changed. */
    public static synchronized void pollReload() {
        if (++poll < 40) return;
        poll = 0;
        try {
            if (Files.exists(FILE) && Files.getLastModifiedTime(FILE).toMillis() != stamp) load();
        } catch (IOException ignored) {
        }
    }
}
