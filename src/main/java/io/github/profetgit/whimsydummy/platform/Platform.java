package io.github.profetgit.whimsydummy.platform;

import io.github.profetgit.whimsydummy.entity.Dummy;
import io.github.profetgit.whimsydummy.net.EditPayload;
import io.github.profetgit.whimsydummy.net.HitPayload;
import java.nio.file.Path;

// What the shared code needs from the mod loader; each entry class sets it before anything else
public interface Platform {
    Path configDir();

    void sendHit(Dummy dummy, HitPayload hit);

    void sendEdit(EditPayload edit);

    static Platform get() {
        return Holder.current;
    }

    static void set(Platform platform) {
        Holder.current = platform;
    }

    final class Holder {
        private static volatile Platform current;

        private Holder() {
        }
    }
}
