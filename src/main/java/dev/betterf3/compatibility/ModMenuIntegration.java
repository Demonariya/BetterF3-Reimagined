package dev.betterf3.compatibility;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.betterf3.core.BetterF3Client;

/**
 * Optional Mod Menu integration. Only loaded if Mod Menu is installed.
 */
public final class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> {
            BetterF3Client mod = BetterF3Client.getInstance();
            if (mod == null) {
                return null;
            }
            return new dev.betterf3.configuration.gui.BetterF3ConfigScreen(parent, mod);
        };
    }
}
