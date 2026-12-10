package io.github.profetgit.whimsydummy.client.react;

import java.util.List;
import java.util.Random;
import net.minecraft.sounds.SoundEvent;

/** One way of taking a hit. Times are seconds since the hit. */
interface ReactionStyle {
    interface Sounds {
        void play(SoundEvent sound, float volume, float pitch);
    }

    double duration(Impact hit);

    /** Fills {@code out}, which arrives cleared. */
    void pose(Impact hit, double t, DummyPose out);

    List<Chip> chips(Impact hit, Random random);

    void sounds(Impact hit, Sounds sounds);
}
