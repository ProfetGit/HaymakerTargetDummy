package io.github.profetgit.whimsydummy.client.react;

import net.minecraft.world.phys.Vec3;

/**
 * Everything a reaction is made from; the same hit gives the same motion.
 *
 * @param x        push direction in the model's axes, with {@code z}; unit length
 * @param side     how far off the post's axis the blow ran, -1 to 1; its sign is the way the sack twists
 * @param strength 1 for an ordinary hit
 * @param at       where it landed, from the dummy's feet in world axes
 * @param push     push direction in world axes
 */
public record Impact(double x, double z, boolean head, double side, double strength, boolean crit, long seed, Vec3 at,
                     Vec3 push) {
    /**
     * A velocity leaving the struck spot: {@code out} straight off the surface, {@code across} along it, {@code up}.
     * Straw thrown this way never flies back through the sack.
     */
    Vec3 away(double out, double across, double up) {
        Vec3 normal = new Vec3(at.x, 0, at.z);
        normal = normal.lengthSqr() < 1.0E-4 ? push.scale(-1) : normal.normalize();
        return new Vec3(normal.x * out - normal.z * across, up, normal.z * out + normal.x * across);
    }

    /** +1 or -1, for the choices a centre hit has to make. */
    double hand() {
        if (Math.abs(side) > 0.1) return Math.signum(side);
        return (seed & 1) == 0 ? 1 : -1;
    }
}
