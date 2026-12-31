package dev.betterf3.modules.providers;

import dev.betterf3.configuration.HudSide;
import dev.betterf3.modules.BaseModule;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;

public final class EntityModule extends BaseModule {
    public EntityModule() {
        super("entity", "Entities", HudSide.LEFT, 150);
    }

    @Override
    protected void defineLines() {
        registerLine("total", "Total Entities", false);
        registerLine("rendered", "Rendered", false);
        registerLine("players", "Players", false);
        registerLine("targeted_type", "Targeted Entity", false);
        registerLine("particles", "Particles", false);
    }

    @Override
    protected void collectData(Minecraft client) {
        if (client.level == null) {
            setLineValue("total", "0");
            setLineValue("players", "0");
            setLineValue("rendered", "");
            setLineValue("targeted_type", "None");
            return;
        }
        setLineValue("total", String.valueOf(client.level.getEntityCount()));
        setLineValue("players", String.valueOf(client.level.players().size()));

        if (client.levelExtractor != null) {
            String entityStats = client.levelExtractor.entityStatistics();
            setLineValue("rendered", entityStats != null ? entityStats : "Unavailable");
        } else {
            setLineValue("rendered", "Unavailable");
        }

        if (client.particleEngine != null) {
            setLineValue("particles", client.particleEngine.countParticles());
        } else {
            setLineValue("particles", "");
        }

        Entity target = client.crosshairPickEntity;
        if (target != null) {
            setLineValue("targeted_type", BuiltInRegistries.ENTITY_TYPE.getKey(target.getType()).toString());
        } else {
            setLineValue("targeted_type", "None");
        }
    }
}
