package io.github.profetgit.whimsydummy;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Common entry. */
public final class WhimsyDummy implements ModInitializer {
    public static final String ID = "whimsy_dummy";
    public static final Logger LOG = LoggerFactory.getLogger("Whimsy Dummy");

    @Override
    public void onInitialize() {
        LOG.info("Whimsy Dummy loaded");
    }
}
