package io.github.profetgit.whimsydummy.client.react;

import java.util.Arrays;

/**
 * How far a dummy is from standing still, one number per channel. Angles are degrees, lengths model pixels, directions
 * the model's own (+x its left, +z its back). A "tilt" tips the top of the part toward that direction.
 */
public final class DummyPose {
    public static final int LEAN_X = 0, LEAN_Z = 1, SPIN = 2, HOP = 3, BODY_X = 4, BODY_Z = 5, SCALE_X = 6, SCALE_Y = 7,
        SCALE_Z = 8, HEAD_X = 9, HEAD_Z = 10, HEAD_TURN = 11, HEAD_UP = 12, LEFT_LIFT = 13, LEFT_BACK = 14, LEFT_ROLL = 15,
        RIGHT_LIFT = 16, RIGHT_BACK = 17, RIGHT_ROLL = 18, TUFT_X = 19, TUFT_Z = 20, TUFT_TURN = 21, DIZZY = 22;
    private static final int SIZE = 23;

    public final float[] v = new float[SIZE];

    public void clear() {
        Arrays.fill(v, 0);
    }

    public void set(DummyPose other) {
        System.arraycopy(other.v, 0, v, 0, SIZE);
    }

    public void put(int channel, double value) {
        v[channel] = (float) value;
    }

    public void add(int channel, double value) {
        v[channel] += (float) value;
    }

    public float get(int channel) {
        return v[channel];
    }
}
