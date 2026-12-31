package dev.betterf3.modules.providers;

import dev.betterf3.configuration.HudSide;
import dev.betterf3.modules.BaseModule;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerLevel;

public final class ChunksModule extends BaseModule {
    public ChunksModule() {
        super("chunks", "Chunks", HudSide.LEFT, 200);
    }

    @Override
    protected void defineLines() {
        registerLine("client_chunks", "Client Chunks Loaded", false);
        registerLine("server_chunks", "Server Chunks Loaded", false);
        registerLine("render_distance", "Render Distance", true);
        registerLine("sim_distance", "Simulation Distance", true);
        registerLine("chunk_stats", "Chunk Sections", false);
    }

    @Override
    protected void collectData(Minecraft client) {
        int renderDist = client.options.renderDistance().get();
        int simDist = client.options.simulationDistance().get();
        setLineValue("render_distance", renderDist + " chunks");
        setLineValue("sim_distance", simDist + " chunks");

        if (client.level != null) {
            int loaded = client.level.getChunkSource().getLoadedChunksCount();
            String stats = client.level.getChunkSource().gatherStats();
            if (stats != null && !stats.isBlank() && !stats.equals(String.valueOf(loaded))) {
                setLineValue("client_chunks", loaded + " (" + stats + ")");
            } else {
                setLineValue("client_chunks", String.valueOf(loaded));
            }
        } else {
            setLineValue("client_chunks", "None");
        }

        if (client.hasSingleplayerServer() && client.getSingleplayerServer() != null && client.level != null) {
            ServerLevel serverLevel = client.getSingleplayerServer().getLevel(client.level.dimension());
            if (serverLevel != null) {
                int sLoaded = serverLevel.getChunkSource().getLoadedChunksCount();
                String sStats = serverLevel.getChunkSource().gatherStats();
                if (sStats != null && !sStats.isBlank() && !sStats.equals(String.valueOf(sLoaded))) {
                    setLineValue("server_chunks", sLoaded + " (" + sStats + ")");
                } else {
                    setLineValue("server_chunks", String.valueOf(sLoaded));
                }
            } else {
                setLineValue("server_chunks", "Unavailable");
            }
        } else {
            setLineValue("server_chunks", "Remote / Server-only");
        }

        // LevelExtractor#sectionStatistics(BiConsumer<String, Consumer<DebugFact>>) in Minecraft 26.4
        // emits group labels paired with DebugFact consumers rather than formatted strings.
        // Do not display raw group labels ("Chunk Sections, View Distance, Cull Type") as fake values.
        setLineValue("chunk_stats", "Unavailable (26.4 DebugFact API)");
    }
}
