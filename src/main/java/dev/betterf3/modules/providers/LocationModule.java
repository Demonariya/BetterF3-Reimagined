package dev.betterf3.modules.providers;

import dev.betterf3.configuration.HudSide;
import dev.betterf3.modules.BaseModule;
import dev.betterf3.utilities.FormatUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

public final class LocationModule extends BaseModule {
    public LocationModule() {
        super("location", "Location", HudSide.LEFT, 150);
    }

    @Override
    protected void defineLines() {
        registerLine("dimension", "Dimension", true);
        registerLine("biome", "Biome", false);
        registerLine("block_pos", "Block Position", false);
        registerLine("current_chunk", "Current Chunk", false);
        registerLine("chunk_coords", "Chunk Coords", false);
        registerLine("light", "Light", false);
        registerLine("local_difficulty", "Local Difficulty", false);
        registerLine("height", "Heightmaps", false);
        registerLine("velocity", "Velocity", false);
    }

    @Override
    protected void collectData(Minecraft client) {
        if (client.level == null) {
            return;
        }
        Entity camera = client.getCameraEntity();
        if (camera == null) {
            return;
        }
        BlockPos pos = camera.blockPosition();
        ChunkPos chunkPos = ChunkPos.containing(pos);

        setLineValue("dimension", client.level.dimension().identifier().toString());

        Holder<Biome> biomeHolder = client.level.getBiome(pos);
        String biomeName = biomeHolder.unwrapKey()
                .map(ResourceKey::identifier)
                .map(Object::toString)
                .orElse("unknown");
        setLineValue("biome", biomeName);

        setLineValue("block_pos", pos.getX() + ", " + pos.getY() + ", " + pos.getZ());
        setLineValue("current_chunk", chunkPos.x() + ", " + chunkPos.z());
        setLineValue("chunk_coords", "Chunk X=" + chunkPos.x() + " Y=" + (pos.getY() >> 4) + " Z=" + chunkPos.z());

        int sky = client.level.getBrightness(LightLayer.SKY, pos);
        int block = client.level.getBrightness(LightLayer.BLOCK, pos);
        int max = client.level.getRawBrightness(pos, 0);
        setLineValue("light", max + " (" + sky + " sky, " + block + " block)");

        long day = client.level.getOverworldClockTime() / 24000L;
        if (client.hasSingleplayerServer() && client.getSingleplayerServer() != null) {
            ServerLevel serverLevel = client.getSingleplayerServer().getLevel(client.level.dimension());
            if (serverLevel != null) {
                DifficultyInstance diff = serverLevel.getCurrentDifficultyAt(pos);
                setLineValue("local_difficulty",
                        FormatUtils.formatDouble(diff.getEffectiveDifficulty(), 2)
                                + " (clamped " + FormatUtils.formatDouble(diff.getSpecialMultiplier(), 2)
                                + ", day " + day + ")");
            } else {
                setLineValue("local_difficulty",
                        client.level.getDifficulty().getDisplayName().getString() + " (day " + day + ")");
            }
        } else {
            setLineValue("local_difficulty",
                    client.level.getDifficulty().getDisplayName().getString() + " (remote, day " + day + ")");
        }

        int surfaceY = client.level.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ());
        int motionBlockingY = client.level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ());
        setLineValue("height", "Y=" + pos.getY() + " | Surface=" + surfaceY + " | Motion-Blocking=" + motionBlockingY);

        Vec3 vel = camera.getDeltaMovement();
        setLineValue("velocity",
                FormatUtils.formatDouble(vel.x, 3) + ", "
                        + FormatUtils.formatDouble(vel.y, 3) + ", "
                        + FormatUtils.formatDouble(vel.z, 3) + " b/t");
    }
}
