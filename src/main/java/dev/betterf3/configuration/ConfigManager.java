package dev.betterf3.configuration;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import dev.betterf3.core.BetterF3Constants;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private final Path configPath;
    private BetterF3Config config;

    public ConfigManager(Path configPath) {
        this.configPath = configPath;
        this.config = BetterF3Config.createDefault();
    }

    public BetterF3Config getConfig() {
        return this.config;
    }

    public void setConfig(BetterF3Config config) {
        this.config = config == null ? BetterF3Config.createDefault() : config;
    }

    public BetterF3Config load() {
        if (!Files.exists(this.configPath)) {
            this.config = BetterF3Config.createDefault();
            save();
            return this.config;
        }
        try (Reader reader = Files.newBufferedReader(this.configPath, StandardCharsets.UTF_8)) {
            JsonElement element = JsonParser.parseReader(reader);
            if (element != null && element.isJsonObject()) {
                this.config = BetterF3Config.fromJson(element.getAsJsonObject());
            } else {
                BetterF3Constants.LOGGER.warn("Invalid config root in {}; using defaults.", this.configPath);
                this.config = BetterF3Config.createDefault();
                save();
            }
        } catch (Exception ex) {
            BetterF3Constants.LOGGER.warn("Failed to load config from {}; using defaults.", this.configPath, ex);
            this.config = BetterF3Config.createDefault();
        }
        return this.config;
    }

    public void save() {
        try {
            Path parent = this.configPath.getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }
            try (Writer writer = Files.newBufferedWriter(this.configPath, StandardCharsets.UTF_8)) {
                GSON.toJson(this.config.toJson(), writer);
            }
        } catch (IOException ex) {
            BetterF3Constants.LOGGER.warn("Failed to save config to {}.", this.configPath, ex);
        }
    }
}
