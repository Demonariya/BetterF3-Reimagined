package dev.betterf3.modules.providers;

import dev.betterf3.configuration.HudSide;
import dev.betterf3.modules.BaseModule;
import dev.betterf3.utilities.FormatUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.server.MinecraftServer;

public final class ServerModule extends BaseModule {
    public ServerModule() {
        super("server", "Server", HudSide.LEFT, 250);
    }

    @Override
    protected void defineLines() {
        registerLine("type", "Server Type", true);
        registerLine("address", "Address", true);
        registerLine("brand", "Server Brand", true);
        registerLine("tps", "Integrated MSPT/TPS", true);
        registerLine("ping", "Ping", true);
        registerLine("connection", "Connection", true);
    }

    @Override
    protected void collectData(Minecraft client) {
        if (client.hasSingleplayerServer() && client.getSingleplayerServer() != null) {
            MinecraftServer server = client.getSingleplayerServer();
            setLineValue("type", "Integrated Server");
            setLineValue("address", "localhost");
            setLineValue("brand", FormatUtils.safeString(server.getServerModName(), "vanilla"));
            float avgMspt = server.getCurrentSmoothedTickTime();
            float tps = avgMspt > 0.0F ? Math.min(20.0F, 1000.0F / avgMspt) : 20.0F;
            setLineValue("tps", FormatUtils.formatDouble(avgMspt, 1) + " ms / " + FormatUtils.formatDouble(tps, 1) + " TPS");
            setLineValue("ping", "0 ms");
            setLineValue("connection", "Local");
            return;
        }

        ServerData serverData = client.getCurrentServer();
        ClientPacketListener conn = client.getConnection();
        if (serverData != null) {
            setLineValue("type", "Remote Multiplayer");
            setLineValue("address", serverData.ip);
        } else {
            setLineValue("type", "Singleplayer / Disconnected");
            setLineValue("address", "N/A");
        }

        if (conn != null) {
            setLineValue("brand", FormatUtils.safeString(conn.serverBrand(), "unknown"));
            setLineValue("tps", "Server-only");
            int pingMs = -1;
            if (client.player != null) {
                PlayerInfo info = conn.getPlayerInfo(client.player.getUUID());
                if (info != null) {
                    pingMs = info.getLatency();
                }
            }
            setLineValue("ping", pingMs >= 0 ? (pingMs + " ms") : "N/A");
            setLineValue("connection", conn.getConnection().isConnected() ? "Connected" : "Disconnected");
        } else {
            setLineValue("brand", "N/A");
            setLineValue("tps", "N/A");
            setLineValue("ping", "N/A");
            setLineValue("connection", "Disconnected");
        }
    }
}
