package io.github.profetgit.whimsydummy.client.react;

/**
 * Keyframes (seconds, value) joined by smooth cubics that stop flat at every turning point and at both ends, so a curve
 * never overshoots its keys.
 */
final class Curve {
    private final double[] t, v, m;

    private Curve(double[] t, double[] v) {
        this.t = t;
        this.v = v;
        this.m = new double[t.length];
        for (int i = 1; i < t.length - 1; i++) {
            double before = (v[i] - v[i - 1]) / (t[i] - t[i - 1]), after = (v[i + 1] - v[i]) / (t[i + 1] - t[i]);
            if (before * after <= 0) continue;
            double slope = (v[i + 1] - v[i - 1]) / (t[i + 1] - t[i - 1]);
            m[i] = Math.signum(slope) * Math.min(Math.abs(slope), 3 * Math.min(Math.abs(before), Math.abs(after)));
        }
    }

    static Curve of(double... keys) {
        double[] t = new double[keys.length / 2], v = new double[keys.length / 2];
        for (int i = 0; i < t.length; i++) {
            t[i] = keys[i * 2];
            v[i] = keys[i * 2 + 1];
        }
        return new Curve(t, v);
    }

    /** Leaves the first key at full speed, for a hit that has no time to ease in. */
    Curve snap() {
        m[0] = 1.5 * (v[1] - v[0]) / (t[1] - t[0]);
        return this;
    }

    double at(double time) {
        if (time <= t[0]) return v[0];
        int last = t.length - 1;
        if (time >= t[last]) return v[last];
        int i = 0;
        while (time > t[i + 1]) i++;
        double h = t[i + 1] - t[i], s = (time - t[i]) / h, s2 = s * s, s3 = s2 * s;
        return (2 * s3 - 3 * s2 + 1) * v[i] + (s3 - 2 * s2 + s) * h * m[i] + (-2 * s3 + 3 * s2) * v[i + 1]
            + (s3 - s2) * h * m[i + 1];
    }

    /** 0 below {@code from}, 1 above {@code to}, with no corner at either. */
    static double smooth(double from, double to, double x) {
        double s = Math.clamp((x - from) / (to - from), 0, 1);
        return s * s * s * (s * (6 * s - 15) + 10);
    }
}
