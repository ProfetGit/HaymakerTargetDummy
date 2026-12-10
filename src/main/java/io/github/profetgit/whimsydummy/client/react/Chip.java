package io.github.profetgit.whimsydummy.client.react;

import java.util.Random;
import java.util.function.DoubleBinaryOperator;
import net.minecraft.world.phys.Vec3;

/** One piece of straw knocked loose. Its whole flight follows from the numbers it starts with. */
public final class Chip {
    /** Size in model pixels; the long side is {@code length}. */
    public final int width, depth, length;
    /** Which part of the straw texture it wears, in pixels. */
    public final int u, v;
    /** Where one sample of the flight is: blocks from the dummy's feet in world axes, radians, and size 0..1. */
    public record At(double x, double y, double z, float yaw, float pitch, float roll, float scale) {}

    private Vec3 from, velocity;
    private double gravity = 9, drag = 1, bounce, rock, rockPeriod = 0.8, life = 1.5, spin = 12;
    private double phase;
    private float yaw;
    private double firstLanding, secondLanding;
    private Vec3 bounceFrom, bounceVelocity;
    /** The ground's height under a spot, from the dummy's feet; null where it is level with them. */
    private DoubleBinaryOperator ground;

    private Chip(int width, int depth, int length, Random random) {
        this.width = width;
        this.depth = depth;
        this.length = length;
        this.u = random.nextInt(16 - 2 * (width + depth) + 1);
        this.v = random.nextInt(16 - length - depth + 1);
        this.yaw = (float) (random.nextDouble() * Math.PI * 2);
        this.phase = random.nextDouble() * Math.PI * 2;
    }

    static Chip of(int width, int depth, int length, Vec3 from, Vec3 velocity, Random random) {
        Chip chip = new Chip(width, depth, length, random);
        chip.from = from;
        chip.velocity = velocity;
        return chip;
    }

    /** {@code gravity} in blocks/s², {@code drag} per second; their ratio is the fastest it falls. */
    Chip fall(double gravity, double drag, double life) {
        this.gravity = gravity;
        this.drag = drag;
        this.life = life;
        return this;
    }

    /** Sways like a falling leaf. */
    Chip rock(double blocks, double period) {
        this.rock = blocks;
        this.rockPeriod = period;
        this.spin = 0;
        return this;
    }

    Chip spin(double radiansPerSecond) {
        this.spin = radiansPerSecond;
        return this;
    }

    Chip bounce(double kept) {
        this.bounce = kept;
        return this;
    }

    /** Lands it on the world as it is, however far down that is. */
    Chip over(DoubleBinaryOperator ground) {
        this.ground = ground;
        bounceFrom = null;
        return settle();
    }

    /** Call once, after the settings. */
    Chip settle() {
        firstLanding = landing(from, velocity);
        if (bounce > 0 && firstLanding < life) {
            double fade = Math.exp(-drag * firstLanding);
            Vec3 down = flight(from, velocity, firstLanding);
            double fall = -gravity / drag + (velocity.y + gravity / drag) * fade;
            bounceFrom = new Vec3(down.x, floor(down.x, down.z) + 0.001, down.z);
            bounceVelocity = new Vec3(velocity.x * fade * 0.5, -fall * bounce, velocity.z * fade * 0.5);
            secondLanding = landing(bounceFrom, bounceVelocity);
        }
        return this;
    }

    private Vec3 flight(Vec3 p, Vec3 speed, double t) {
        double carried = (1 - Math.exp(-drag * t)) / drag, terminal = gravity / drag;
        return new Vec3(p.x + speed.x * carried, p.y - terminal * t + (speed.y + terminal) * carried, p.z + speed.z * carried);
    }

    /** The plinth's top where it is under the chip, else the ground; half a pixel of straw above either. */
    private double floor(double x, double z) {
        double y = ground == null ? 0 : ground.applyAsDouble(x, z);
        boolean plinth = y > -0.05 && Math.abs(x) <= 5 / 16.0 && Math.abs(z) <= 5 / 16.0;
        return y + (plinth ? 2.5 / 16 : 0.5 / 16);
    }

    private double landing(Vec3 p, Vec3 speed) {
        for (double t = 0.01; t < life; t += 0.01) {
            Vec3 at = flight(p, speed, t);
            if (at.y <= floor(at.x, at.z)) return t;
        }
        return life;
    }

    boolean over(double t) {
        return t >= life;
    }

    At at(double t) {
        boolean bounced = bounceFrom != null && t > firstLanding;
        double since = bounced ? Math.min(t - firstLanding, secondLanding) : Math.min(t, firstLanding);
        Vec3 p = flight(bounced ? bounceFrom : from, bounced ? bounceVelocity : velocity, since);
        double airborne = bounced ? secondLanding - since : firstLanding - since;
        double moving = Math.min(t, bounce > 0 && bounceFrom != null ? firstLanding + secondLanding : firstLanding);
        double sway = rock * Math.sin(2 * Math.PI * moving / rockPeriod + phase) - rock * Math.sin(phase);
        double ease = Math.min(1, airborne * 4);
        float roll = (float) (rock > 0 ? 0.7 * ease * Math.cos(2 * Math.PI * moving / rockPeriod + phase) : 0);
        // counted back from the landing, so it always comes to rest lying flat
        float pitch = (float) (Math.PI / 2 + (rock > 0 ? 0 : spin * airborne));
        float scale = (float) Math.clamp((life - t) / 0.3, 0, 1);
        double y = Math.max(p.y, floor(p.x, p.z));
        return new At(p.x + sway * Math.cos(yaw), y, p.z + sway * Math.sin(yaw), yaw, pitch, roll, scale);
    }
}
