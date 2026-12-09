package io.github.profetgit.whimsydummy.client;

import io.github.profetgit.whimsydummy.Tune;
import io.github.profetgit.whimsydummy.entity.Dummy;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * A dummy's lean as a world-space vector in degrees (the way its top has moved): quick out, back past upright, two
 * damped wobbles. Time is the entity's own age in ticks, so it follows frames and pauses with the game.
 */
public final class Sway {
    private static final Map<Dummy, Sway> ALL = new WeakHashMap<>();

    private double fromX, fromZ, peakX, peakZ, start = -1.0E9;
    /** Where the lean was last evaluated. */
    public double x, z;

    public static Sway of(Dummy dummy) {
        return ALL.computeIfAbsent(dummy, d -> new Sway());
    }

    /** A new hit starts from wherever the dummy is right now. */
    void hit(double now, double awayX, double awayZ, float damage) {
        at(now);
        double length = Math.hypot(awayX, awayZ);
        if (length < 1.0E-4) return;
        double degrees = Math.min(Tune.get(Tune.SWAY_CAP),
            Tune.get(Tune.SWAY_BASE) + Tune.get(Tune.SWAY_PER_DAMAGE) * damage);
        this.fromX = this.x;
        this.fromZ = this.z;
        this.peakX = awayX / length * degrees;
        this.peakZ = awayZ / length * degrees;
        this.start = now;
    }

    void at(double now) {
        double t = Math.max(0, (now - this.start) / 20.0);
        double rise = Math.max(0.01, Tune.get(Tune.SWAY_RISE)), life = Tune.get(Tune.SWAY_LIFE);
        if (t < rise) {
            double k = 1 - (1 - t / rise) * (1 - t / rise);
            this.x = this.fromX + (this.peakX - this.fromX) * k;
            this.z = this.fromZ + (this.peakZ - this.fromZ) * k;
            return;
        }
        double u = t - rise;
        double fade = Math.clamp((life - t) / 0.25, 0, 1);
        double env = t >= life ? 0 : Math.exp(-Tune.get(Tune.SWAY_DECAY) * u)
            * Math.cos(2 * Math.PI * u / Math.max(0.05, Tune.get(Tune.SWAY_PERIOD))) * fade * fade * (3 - 2 * fade);
        this.x = this.peakX * env;
        this.z = this.peakZ * env;
    }
}
