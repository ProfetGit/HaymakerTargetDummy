package io.github.profetgit.whimsydummy;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Feel numbers, all guesses until the feel check (PRD §5). They live in the config's "tune" object, which is re-read
 * when the file changes; `/whimsydummy tune <key> <value>` writes it.
 */
public final class Tune {
    static final Map<String, Double> DEFAULTS = new LinkedHashMap<>();

    /** Lean in degrees: base + per_damage * damage, at most cap. */
    public static final String SWAY_BASE = def("sway.base", 5);
    public static final String SWAY_PER_DAMAGE = def("sway.per_damage", 1.3);
    public static final String SWAY_CAP = def("sway.cap", 30);
    /** Seconds: lean out, one wobble, the whole reaction. */
    public static final String SWAY_RISE = def("sway.rise", 0.2);
    public static final String SWAY_PERIOD = def("sway.period", 0.4);
    public static final String SWAY_DECAY = def("sway.decay", 3.5);
    public static final String SWAY_LIFE = def("sway.life", 1.1);
    public static final String NUM_SIZE = def("num.size", 1.0);
    /** Seconds: pop in, stand still, the whole life. */
    public static final String NUM_PUNCH = def("num.punch", 0.1);
    public static final String NUM_HANG = def("num.hang", 0.4);
    public static final String NUM_LIFE = def("num.life", 1.2);
    /** Blocks: how high a number flies and how far its neighbours fan out. */
    public static final String NUM_RISE = def("num.rise", 0.9);
    public static final String NUM_SPREAD = def("num.spread", 0.6);
    /** Most numbers alive per dummy. */
    public static final String NUM_CAP = def("num.cap", 24);
    /** Size of other players' numbers. */
    public static final String NUM_OTHERS = def("num.others", 0.7);

    private Tune() {}

    private static String def(String key, double value) {
        DEFAULTS.put(key, value);
        return key;
    }

    public static double get(String key) {
        Double v = Config.get().tune.get(key);
        return v != null ? v : DEFAULTS.get(key);
    }
}
