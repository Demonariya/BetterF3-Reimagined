package dev.betterf3.core;

import dev.betterf3.configuration.BetterF3Config;
import dev.betterf3.configuration.ConfigManager;
import dev.betterf3.configuration.gui.BetterF3ConfigScreen;
import dev.betterf3.modules.ModuleRegistry;
import dev.betterf3.rendering.BetterF3Renderer;
import dev.betterf3.rendering.HudAnimationController;
import dev.betterf3.utilities.PerformanceTracker;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class BetterF3Client implements ClientModInitializer {
    private static BetterF3Client instance;

    private ConfigManager configManager;
    private ModuleRegistry moduleRegistry;
    private PerformanceTracker performanceTracker;
    private DebugHudState hudState;
    private HudAnimationController animationController;
    private BetterF3Renderer renderer;

    public static BetterF3Client getInstance() {
        return instance;
    }

    @Override
    public void onInitializeClient() {
        instance = this;
        BetterF3Constants.LOGGER.info("Initializing {} v{} for Minecraft {}",
                BetterF3Constants.MOD_NAME,
                BetterF3Constants.MOD_VERSION,
                BetterF3Constants.MINECRAFT_VERSION);

        this.performanceTracker = new PerformanceTracker(120);
        this.hudState = new DebugHudState();
        this.moduleRegistry = new ModuleRegistry();
        this.configManager = new ConfigManager(BetterF3Constants.CONFIG_PATH);

        BetterF3Config config = this.configManager.load();
        this.moduleRegistry.registerBuiltinFactories();
        this.moduleRegistry.applyConfig(config);

        this.animationController = new HudAnimationController(this.hudState);
        this.renderer = new BetterF3Renderer(this.moduleRegistry, this.animationController, this.hudState, this.performanceTracker);

        BetterF3Constants.LOGGER.info("{} initialized with {} left and {} right modules.",
                BetterF3Constants.MOD_NAME,
                this.moduleRegistry.getLeftModules().size(),
                this.moduleRegistry.getRightModules().size());
    }

    public BetterF3Config getConfig() {
        return this.configManager.getConfig();
    }

    public ConfigManager getConfigManager() {
        return this.configManager;
    }

    public ModuleRegistry getModuleRegistry() {
        return this.moduleRegistry;
    }

    public PerformanceTracker getPerformanceTracker() {
        return this.performanceTracker;
    }

    public DebugHudState getHudState() {
        return this.hudState;
    }

    public BetterF3Renderer getRenderer() {
        return this.renderer;
    }

    public void saveConfig() {
        this.moduleRegistry.writeToConfig(this.configManager.getConfig());
        this.configManager.save();
        this.hudState.markDirty();
    }

    public void resetConfig() {
        BetterF3Config defaults = BetterF3Config.createDefault();
        this.configManager.setConfig(defaults);
        this.moduleRegistry.resetToDefaults(defaults);
        this.configManager.save();
        this.hudState.markDirty();
    }

    public void openConfigScreen(Screen parent) {
        Minecraft.getInstance().gui.setScreen(new BetterF3ConfigScreen(parent, this));
    }

    public void onWorldDisconnect() {
        this.hudState.resetOnDisconnect(this.moduleRegistry, this.performanceTracker);
    }
}
