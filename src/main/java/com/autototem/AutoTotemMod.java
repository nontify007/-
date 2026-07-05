package com.autototem;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Common entrypoint. This mod is entirely client-side, so there isn't much
 * to do here besides logging - all of the real logic lives in
 * {@link AutoTotemClient}.
 */
public class AutoTotemMod implements ModInitializer {
    public static final String MOD_ID = "autototem";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("AutoTotem loaded");
    }
}
