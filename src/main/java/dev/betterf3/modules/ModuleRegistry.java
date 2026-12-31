package dev.betterf3.modules;

import dev.betterf3.configuration.BetterF3Config;
import dev.betterf3.configuration.HudSide;
import dev.betterf3.configuration.ModuleConfig;
import dev.betterf3.modules.providers.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Central registry managing module factories and active left/right HUD layouts.
 */
public final class ModuleRegistry {
    private final Map<String, Supplier<DebugModule>> factories = new LinkedHashMap<>();
    private final List<DebugModule> leftModules = new ArrayList<>();
    private final List<DebugModule> rightModules = new ArrayList<>();

    public void registerBuiltinFactories() {
        register("minecraft", MinecraftModule::new);
        register("fps", FpsModule::new);
        register("graphics", GraphicsModule::new);
        register("server", ServerModule::new);
        register("coordinates", CoordinatesModule::new);
        register("location", LocationModule::new);
        register("chunks", ChunksModule::new);
        register("entity", EntityModule::new);
        register("sound", SoundModule::new);
        register("system", SystemModule::new);
        register("target", TargetModule::new);
        register("misc", MiscModule::new);
        register(SpacerModule.ID, () -> new SpacerModule(nextInstanceId(SpacerModule.ID), HudSide.LEFT));
    }

    public void register(String id, Supplier<DebugModule> factory) {
        this.factories.put(id, factory);
    }

    public List<String> getAvailableModuleIds() {
        return new ArrayList<>(this.factories.keySet());
    }

    public List<DebugModule> getLeftModules() {
        return this.leftModules;
    }

    public List<DebugModule> getRightModules() {
        return this.rightModules;
    }

    public List<DebugModule> getModulesForSide(HudSide side) {
        return side == HudSide.LEFT ? this.leftModules : this.rightModules;
    }

    public List<DebugModule> getAllActiveModules() {
        List<DebugModule> all = new ArrayList<>(this.leftModules.size() + this.rightModules.size());
        all.addAll(this.leftModules);
        all.addAll(this.rightModules);
        return Collections.unmodifiableList(all);
    }

    public DebugModule createModuleInstance(String id, HudSide side) {
        Supplier<DebugModule> factory = this.factories.get(id);
        if (factory == null) {
            return null;
        }
        DebugModule module = factory.get();
        ModuleConfig cfg = module.getConfig();
        String newInstanceId = nextInstanceId(id);
        ModuleConfig assigned = cfg.copyWithInstanceId(newInstanceId);
        assigned.setSide(side);
        module.applyConfig(assigned);
        return module;
    }

    public DebugModule addModule(String id, HudSide side) {
        DebugModule module = createModuleInstance(id, side);
        if (module != null) {
            getModulesForSide(side).add(module);
        }
        return module;
    }

    public DebugModule duplicateModule(DebugModule source) {
        if (source == null || !source.supportsDuplication()) {
            return null;
        }
        DebugModule copy = createModuleInstance(source.getId(), source.getConfig().getSide());
        if (copy == null) {
            return null;
        }
        ModuleConfig copiedCfg = source.getConfig().copyWithInstanceId(nextInstanceId(source.getId()));
        copy.applyConfig(copiedCfg);
        List<DebugModule> list = getModulesForSide(copiedCfg.getSide());
        int idx = list.indexOf(source);
        if (idx >= 0) {
            list.add(idx + 1, copy);
        } else {
            list.add(copy);
        }
        return copy;
    }

    public void removeModule(DebugModule module) {
        this.leftModules.remove(module);
        this.rightModules.remove(module);
    }

    public void moveModuleSide(DebugModule module, HudSide targetSide) {
        if (module == null || targetSide == null) {
            return;
        }
        this.leftModules.remove(module);
        this.rightModules.remove(module);
        module.getConfig().setSide(targetSide);
        getModulesForSide(targetSide).add(module);
        module.invalidateCache();
    }

    public void reorderModule(HudSide side, int fromIndex, int toIndex) {
        List<DebugModule> list = getModulesForSide(side);
        if (fromIndex < 0 || fromIndex >= list.size() || toIndex < 0 || toIndex >= list.size() || fromIndex == toIndex) {
            return;
        }
        DebugModule moved = list.remove(fromIndex);
        list.add(toIndex, moved);
    }

    public void applyConfig(BetterF3Config config) {
        this.leftModules.clear();
        this.rightModules.clear();
        for (ModuleConfig mc : config.leftModules) {
            DebugModule m = instantiateFromConfig(mc, HudSide.LEFT);
            if (m != null) {
                this.leftModules.add(m);
            }
        }
        for (ModuleConfig mc : config.rightModules) {
            DebugModule m = instantiateFromConfig(mc, HudSide.RIGHT);
            if (m != null) {
                this.rightModules.add(m);
            }
        }
    }

    private DebugModule instantiateFromConfig(ModuleConfig mc, HudSide fallbackSide) {
        Supplier<DebugModule> factory = this.factories.get(mc.getId());
        if (factory == null) {
            return null;
        }
        mc.setSide(fallbackSide);
        DebugModule module = factory.get();
        module.applyConfig(mc);
        return module;
    }

    public void writeToConfig(BetterF3Config config) {
        config.leftModules.clear();
        for (DebugModule m : this.leftModules) {
            config.leftModules.add(m.serializeConfig());
        }
        config.rightModules.clear();
        for (DebugModule m : this.rightModules) {
            config.rightModules.add(m.serializeConfig());
        }
    }

    public void resetToDefaults(BetterF3Config defaults) {
        applyConfig(defaults);
    }

    public void clearAllCaches() {
        for (DebugModule m : this.leftModules) {
            m.invalidateCache();
        }
        for (DebugModule m : this.rightModules) {
            m.invalidateCache();
        }
    }

    private static String nextInstanceId(String baseId) {
        return baseId + "_" + UUID.randomUUID().toString().substring(0, 6);
    }
}
