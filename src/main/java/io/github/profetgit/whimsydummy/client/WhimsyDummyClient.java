package io.github.profetgit.whimsydummy.client;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Client entry. */
public final class WhimsyDummyClient implements ClientModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("Whimsy Dummy");

    @Override
    public void onInitializeClient() {
        LOG.info("Whimsy Dummy client loaded");
    }
}
