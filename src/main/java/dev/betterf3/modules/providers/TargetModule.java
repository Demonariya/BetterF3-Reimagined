package dev.betterf3.modules.providers;

import dev.betterf3.configuration.HudSide;
import dev.betterf3.modules.BaseModule;
import dev.betterf3.utilities.FormatUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.List;
import java.util.StringJoiner;

public final class TargetModule extends BaseModule {
    private static final int MAX_PROPERTIES = 6;

    public TargetModule() {
        super("target", "Target", HudSide.RIGHT, 75);
    }

    @Override
    protected void defineLines() {
        registerLine("target_header", "Target", false);
        registerLine("block_id", "Block", false);
        registerLine("block_pos", "Block Coords", false);
        registerLine("block_props", "Properties", false);
        registerLine("entity_id", "Entity", false);
        registerLine("entity_pos", "Entity Coords", false);
    }

    @Override
    protected void collectData(Minecraft client) {
        if (client.level == null) {
            clearTarget();
            return;
        }
        HitResult hit = client.hitResult;
        if (hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK) {
            BlockPos pos = blockHit.getBlockPos();
            BlockState state = client.level.getBlockState(pos);
            setLineValue("target_header", "Block");
            setLineValue("block_id", BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString());
            setLineValue("block_pos", pos.getX() + ", " + pos.getY() + ", " + pos.getZ());

            List<Property.Value<?>> values = state.getValues().limit(MAX_PROPERTIES + 1).toList();
            if (!values.isEmpty()) {
                StringJoiner sj = new StringJoiner(", ");
                int limit = Math.min(values.size(), MAX_PROPERTIES);
                for (int i = 0; i < limit; i++) {
                    Property.Value<?> entry = values.get(i);
                    sj.add(entry.property().getName() + "=" + entry.value());
                }
                if (values.size() > MAX_PROPERTIES) {
                    sj.add("...");
                }
                setLineValue("block_props", sj.toString());
            } else {
                setLineValue("block_props", "none");
            }
        } else {
            setLineValue("target_header", "");
            setLineValue("block_id", "");
            setLineValue("block_pos", "");
            setLineValue("block_props", "");
        }

        Entity targetEntity = client.crosshairPickEntity;
        if (targetEntity != null) {
            setLineValue("entity_id", BuiltInRegistries.ENTITY_TYPE.getKey(targetEntity.getType()).toString());
            setLineValue("entity_pos",
                    FormatUtils.formatCoord(targetEntity.getX()) + ", "
                            + FormatUtils.formatCoord(targetEntity.getY()) + ", "
                            + FormatUtils.formatCoord(targetEntity.getZ()));
        } else {
            setLineValue("entity_id", "");
            setLineValue("entity_pos", "");
        }
    }

    private void clearTarget() {
        setLineValue("target_header", "");
        setLineValue("block_id", "");
        setLineValue("block_pos", "");
        setLineValue("block_props", "");
        setLineValue("entity_id", "");
        setLineValue("entity_pos", "");
    }
}
