package dev.betterf3.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

public final class BetterF3Constants {
    public static final String MOD_ID = "betterf3";
    public static final String MOD_NAME = "BetterF3 Reimagined";
    public static final String MOD_VERSION = "1.0.0+mc26.4";
    public static final String MINECRAFT_VERSION = "26.4";
    public static final int CONFIG_VERSION = 1;
    public static final Path CONFIG_PATH = Path.of("config", "betterf3.json");
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    private BetterF3Constants() {
    }
}
