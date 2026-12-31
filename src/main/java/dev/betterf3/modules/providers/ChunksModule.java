package dev.betterf3.modules.providers;

import dev.betterf3.configuration.HudSide;
import dev.betterf3.modules.BaseModule;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerLevel;

import java.util.StringJoiner;

public final class ChunksModule extends BaseModule {
    public ChunksModule() {
        super("chunks", "Chunks", HudSide.LEFT, 200);
    }

    @Override
    protected void defineLines() {
        registerLine("client_chunks", "Client Chunks", false);
        registerLine("server_chunks", "Server Chunks", false);
        registerLine("render_distance", "Render Distance", true);
        registerLine("sim_distance", "Simulation Distance", true);
        registerLine("loaded_chunks", "Loaded Chunks", false);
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
            setLineValue("loaded_chunks", String.valueOf(loaded));
            setLineValue("client_chunks", client.level.getChunkSource().gatherStats());
        } else {
            setLineValue("loaded_chunks", "0");
            setLineValue("client_chunks", "None");
        }

        if (client.hasSingleplayerServer() && client.getSingleplayerServer() != null && client.level != null) {
            ServerLevel serverLevel = client.getSingleplayerServer().getLevel(client.level.dimension());
            if (serverLevel != null) {
                setLineValue("server_chunks",
                        serverLevel.getChunkSource().getLoadedChunksCount() + " loaded ("
                                + serverLevel.getChunkSource().gatherStats() + ")");
            } else {
                setLineValue("server_chunks", "Unavailable");
            }
        } else {
            setLineValue("server_chunks", "Remote / N/A");
        }

        if (client.levelExtractor != null) {
            StringJoiner sj = new StringJoiner(", ");
            client.levelExtractor.sectionStatistics((label, unused) -> {
                if (label != null && !label.isBlank()) {
                    sj.add(label);
                }
            });
            setLineValue("chunk_stats", sj.length() > 0 ? sj.toString() : "Unavailable");
        } else {
            setLineValue("chunk_stats", "Unavailable");
        }
    }
}
