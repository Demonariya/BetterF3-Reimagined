package dev.betterf3.modules.providers;

import dev.betterf3.configuration.HudSide;
import dev.betterf3.core.BetterF3Constants;
import dev.betterf3.modules.BaseModule;
import net.minecraft.client.Minecraft;

public final class MiscModule extends BaseModule {
    public MiscModule() {
        super("misc", "Miscellaneous", HudSide.LEFT, 1000);
    }

    @Override
    protected void defineLines() {
        registerLine("mod_version", "BetterF3", true);
        registerLine("help", "Help", true);
        registerLine("shortcuts", "Shortcuts", true);
        registerLine("reduced", "Reduced Debug", true);
    }

    @Override
    protected void collectData(Minecraft client) {
        setLineValue("mod_version", BetterF3Constants.MOD_NAME + " v" + BetterF3Constants.MOD_VERSION);
        setLineValue("help", "F3 + M = Config GUI | F3 + Q = Vanilla Help");
        setLineValue("shortcuts", "F3+A Chunks | F3+B Hitboxes | F3+G Borders | F3+T Reload");
        boolean reduced = client.showOnlyReducedInfo();
        setLineValue("reduced", reduced ? "Enabled" : "Disabled");
    }
}
