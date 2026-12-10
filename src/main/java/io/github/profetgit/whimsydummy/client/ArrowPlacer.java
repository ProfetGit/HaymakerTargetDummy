package io.github.profetgit.whimsydummy.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.profetgit.whimsydummy.entity.StuckArrow;
import java.util.List;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Puts an arrow's flight line onto the model as it stands at rest: which part it hit, and where on it. */
public final class ArrowPlacer {
    /**
     * @param path part names from the model's root
     * @param at   where it is stuck, in that part's space (blocks)
     * @param dir  the way it points, in that part's space
     * @param miss blocks by which the flight line passed the model; 0 when it ran into it
     */
    public record Placement(List<String> path, Vector3f at, Vector3f dir, float miss) {}

    private static final float REACH = 3;

    private ArrowPlacer() {}

    static Placement place(ModelPart rest, StuckArrow arrow) {
        // the renderer turns the model half round z and drops it 1.501 blocks; this is the way back
        Vec3 p = arrow.point(), d = arrow.dir();
        Vector3f point = new Vector3f((float) -p.x, (float) (1.501 - p.y), (float) p.z);
        Vector3f dir = new Vector3f((float) -d.x, (float) -d.y, (float) d.z).normalize();
        Vector3f from = new Vector3f(dir).mul(-REACH).add(point);

        Best hit = new Best(), near = new Best();
        rest.visit(new PoseStack(), (pose, path, index, cube) -> {
            if (path.contains("straw_")) return;
            Matrix4f inverse = new Matrix4f(pose.pose()).invert();
            Vector3f o = inverse.transformPosition(new Vector3f(from));
            Vector3f way = inverse.transformDirection(new Vector3f(dir)).normalize();
            Vector3f min = new Vector3f(cube.minX, cube.minY, cube.minZ).div(16);
            Vector3f max = new Vector3f(cube.maxX, cube.maxY, cube.maxZ).div(16);
            float enter = enter(o, way, min, max);
            if (enter < hit.distance) {
                hit.take(enter, path, new Vector3f(way).mul(enter).add(o), way);
                return;
            }
            // closest pair of the line and the box: project from one onto the other until they settle
            Vector3f onBox = new Vector3f(min).add(max).mul(0.5F), onLine = new Vector3f();
            for (int i = 0; i < 24; i++) {
                float t = Math.clamp(new Vector3f(onBox).sub(o).dot(way), 0, REACH * 2);
                onLine.set(way).mul(t).add(o);
                onBox.set(onLine).max(min).min(max);
            }
            float miss = onBox.distance(onLine);
            if (miss < near.distance) {
                Vector3f in = new Vector3f(onBox).sub(onLine);
                if (in.lengthSquared() > 1.0E-8F) in.normalize();
                near.take(miss, path, new Vector3f(onBox), in.add(way).normalize());
            }
        });
        Best best = hit.distance < Float.MAX_VALUE ? hit : near;
        return new Placement(List.of(best.path.substring(1).split("/")), best.at, best.dir, hit == best ? 0 : best.distance);
    }

    private static final class Best {
        float distance = Float.MAX_VALUE;
        String path;
        Vector3f at, dir;

        void take(float distance, String path, Vector3f at, Vector3f dir) {
            this.distance = distance;
            this.path = path;
            this.at = at;
            this.dir = dir;
        }
    }

    /** Distance along the ray to where it enters the box, or MAX_VALUE. */
    private static float enter(Vector3f o, Vector3f way, Vector3f min, Vector3f max) {
        float near = 0, far = REACH * 2;
        for (int axis = 0; axis < 3; axis++) {
            float a = (min.get(axis) - o.get(axis)) / way.get(axis), b = (max.get(axis) - o.get(axis)) / way.get(axis);
            near = Math.max(near, Math.min(a, b));
            far = Math.min(far, Math.max(a, b));
        }
        return near <= far ? near : Float.MAX_VALUE;
    }
}
