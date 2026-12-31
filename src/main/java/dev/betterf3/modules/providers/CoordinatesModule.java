package dev.betterf3.modules.providers;

import dev.betterf3.configuration.HudSide;
import dev.betterf3.modules.BaseModule;
import dev.betterf3.utilities.FormatUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;

public final class CoordinatesModule extends BaseModule {
    public CoordinatesModule() {
        super("coordinates", "Coordinates", HudSide.LEFT, 50);
    }

    @Override
    protected void defineLines() {
        registerLine("xyz", "XYZ", false);
        registerLine("block", "Block", false);
        registerLine("chunk", "Chunk", false);
        registerLine("region", "Region", false);
        registerLine("facing", "Facing", true);
        registerLine("horizontal_dir", "Direction", true);
        registerLine("rotation", "Rotation", true);
        registerLine("server_pos", "Server Pos", false);
    }

    @Override
    protected void collectData(Minecraft client) {
        Entity camera = client.getCameraEntity();
        if (camera == null) {
            return;
        }
        double x = camera.getX();
        double y = camera.getY();
        double z = camera.getZ();
        setLineValue("xyz", FormatUtils.formatCoord(x) + " / " + FormatUtils.formatCoord(y) + " / " + FormatUtils.formatCoord(z));

        BlockPos pos = camera.blockPosition();
        setLineValue("block", pos.getX() + " " + pos.getY() + " " + pos.getZ());

        ChunkPos chunkPos = ChunkPos.containing(pos);
        setLineValue("chunk",
                (pos.getX() & 15) + " " + (pos.getY() & 15) + " " + (pos.getZ() & 15)
                        + " in " + chunkPos.x() + " " + (pos.getY() >> 4) + " " + chunkPos.z());

        int regionX = chunkPos.x() >> 5;
        int regionZ = chunkPos.z() >> 5;
        setLineValue("region", "r." + regionX + "." + regionZ + ".mca");

        Direction facing = camera.getDirection();
        setLineValue("facing", facing.getName() + " (" + FormatUtils.directionAxisHint(facing) + ")");
        setLineValue("horizontal_dir", facing.getAxis().isHorizontal() ? facing.getName().toUpperCase() : "N/A");

        float yaw = Mth.wrapDegrees(camera.getYRot());
        float pitch = Mth.wrapDegrees(camera.getXRot());
        setLineValue("rotation", "Yaw " + FormatUtils.formatAngle(yaw) + " / Pitch " + FormatUtils.formatAngle(pitch));

        if (client.hasSingleplayerServer() && client.getSingleplayerServer() != null && client.player != null) {
            ServerPlayer sp = client.getSingleplayerServer().getPlayerList().getPlayer(client.player.getUUID());
            if (sp != null) {
                setLineValue("server_pos",
                        FormatUtils.formatCoord(sp.getX()) + " / "
                                + FormatUtils.formatCoord(sp.getY()) + " / "
                                + FormatUtils.formatCoord(sp.getZ()));
            } else {
                setLineValue("server_pos", "");
            }
        } else {
            setLineValue("server_pos", "");
        }
    }
}
