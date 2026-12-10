package io.github.profetgit.whimsydummy;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Feel numbers, all guesses until the feel check (PRD §5). They live in the config's "tune" object, which is re-read
 * when the file changes; `/whimsydummy tune <key> <value>` writes it.
 */
public final class Tune {
    static final Map<String, Double> DEFAULTS = new LinkedHashMap<>();

    /** The damage that gives a reaction its normal size, and the most any hit can scale it. */
    public static final String REACT_FULL = def("react.full", 12);
    public static final String REACT_CAP = def("react.cap", 1.25);
    /** Seconds a stuck arrow stays, and the most one dummy holds. */
    public static final String ARROW_LIFE = def("arrow.life", 30);
    public static final String ARROW_MAX = def("arrow.max", 16);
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
