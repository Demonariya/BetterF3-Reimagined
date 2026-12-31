package dev.betterf3.modules.providers;

import dev.betterf3.compatibility.CompatHelper;
import dev.betterf3.configuration.HudSide;
import dev.betterf3.modules.BaseModule;
import net.minecraft.SharedConstants;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.Minecraft;

public final class MinecraftModule extends BaseModule {
    public MinecraftModule() {
        super("minecraft", "Minecraft", HudSide.LEFT, 1000);
    }

    @Override
    protected void defineLines() {
        registerLine("version", "Minecraft", true);
        registerLine("game_version", "Launched Version", true);
        registerLine("brand", "Client Brand", true);
        registerLine("loader", "Mod Loader", true);
        registerLine("mods", "Active Mods", true);
    }

    @Override
    protected void collectData(Minecraft client) {
        setLineValue("version", SharedConstants.getCurrentVersion().name());
        setLineValue("game_version", client.getLaunchedVersion());
        setLineValue("brand", ClientBrandRetriever.getClientModName());
        setLineValue("loader", "Fabric Loader " + CompatHelper.getFabricLoaderVersion());
        setLineValue("mods", CompatHelper.getLoadedModCount() + " loaded");
    }
}
