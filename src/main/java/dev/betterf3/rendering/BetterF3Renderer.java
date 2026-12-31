package dev.betterf3.rendering;

import dev.betterf3.configuration.BetterF3Config;
import dev.betterf3.configuration.HudSide;
import dev.betterf3.configuration.ModuleConfig;
import dev.betterf3.core.DebugHudState;
import dev.betterf3.modules.DebugModule;
import dev.betterf3.modules.ModuleRegistry;
import dev.betterf3.utilities.CachedLine;
import dev.betterf3.utilities.ColorUtils;
import dev.betterf3.utilities.PerformanceTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.joml.Matrix3x2fStack;

import java.util.List;

/**
 * Renders the modular BetterF3 Reimagined debug HUD onto Minecraft 26.4's GuiGraphicsExtractor.
 */
public final class BetterF3Renderer {
    private static final int HORIZONTAL_BG_PAD = 2;

    private final ModuleRegistry registry;
    private final HudAnimationController animationController;
    private final DebugHudState hudState;
    private final PerformanceTracker performanceTracker;

    public BetterF3Renderer(ModuleRegistry registry,
                            HudAnimationController animationController,
                            DebugHudState hudState,
                            PerformanceTracker performanceTracker) {
        this.registry = registry;
        this.animationController = animationController;
        this.hudState = hudState;
        this.performanceTracker = performanceTracker;
    }

    public void render(GuiGraphicsExtractor graphics, Minecraft client, BetterF3Config config, boolean targetVisible) {
        this.performanceTracker.recordFrame(client.getFps());
        float eased = this.animationController.updateAndGetProgress(targetVisible, config);
        if (eased <= 0.005F) {
            return;
        }

        long nowMillis = System.currentTimeMillis();
        boolean reducedDebug = config.respectReducedDebugInfo && client.showOnlyReducedInfo();
        Font font = client.font;
        int screenWidth = graphics.guiWidth();

        updateModules(this.registry.getLeftModules(), client, nowMillis, config);
        updateModules(this.registry.getRightModules(), client, nowMillis, config);

        int slideOffsetLeft = Math.round((1.0F - eased) * -180.0F);
        int slideOffsetRight = Math.round((1.0F - eased) * 180.0F);

        renderSide(graphics, font, config, HudSide.LEFT, this.registry.getLeftModules(),
                config.leftPadding + slideOffsetLeft, config.topPadding, screenWidth, reducedDebug, eased);

        renderSide(graphics, font, config, HudSide.RIGHT, this.registry.getRightModules(),
                screenWidth - config.rightPadding + slideOffsetRight, config.topPadding, screenWidth, reducedDebug, eased);

        this.hudState.clearDirty();
    }

    /**
     * Renders a scaled live preview of the HUD inside the configuration GUI.
     */
    public void renderPreview(GuiGraphicsExtractor graphics, Minecraft client, BetterF3Config config,
                              int x, int y, int width, int height) {
        graphics.enableScissor(x, y, x + width, y + height);
        graphics.fill(x, y, x + width, y + height, 0xAA10141A);
        graphics.outline(x, y, width, height, 0xFF3E4C5E);

        Matrix3x2fStack pose = graphics.pose();
        pose.pushMatrix();
        float previewScale = 0.65F;
        pose.translate(x + 4, y + 4);
        pose.scale(previewScale, previewScale);

        int virtualWidth = Math.round((width - 8) / previewScale);
        boolean reduced = config.respectReducedDebugInfo && client.showOnlyReducedInfo();
        long nowMillis = System.currentTimeMillis();
        updateModules(this.registry.getLeftModules(), client, nowMillis, config);
        updateModules(this.registry.getRightModules(), client, nowMillis, config);

        renderSide(graphics, client.font, config, HudSide.LEFT, this.registry.getLeftModules(),
                2, 2, virtualWidth, reduced, 1.0F);
        renderSide(graphics, client.font, config, HudSide.RIGHT, this.registry.getRightModules(),
                virtualWidth - 2, 2, virtualWidth, reduced, 1.0F);

        pose.popMatrix();
        graphics.disableScissor();
    }

    private void updateModules(List<DebugModule> modules, Minecraft client, long nowMillis, BetterF3Config config) {
        for (int i = 0, n = modules.size(); i < n; i++) {
            modules.get(i).updateData(client, nowMillis, config);
        }
    }

    private void renderSide(GuiGraphicsExtractor graphics, Font font, BetterF3Config globalConfig,
                            HudSide side, List<DebugModule> modules, int anchorX, int startY,
                            int maxScreenWidth, boolean reducedDebug, float alphaMultiplier) {
        int currentY = startY;
        int fontHeight = font.lineHeight;
        int maxGuiHeight = graphics.guiHeight();
        Matrix3x2fStack pose = graphics.pose();

        for (int i = 0, n = modules.size(); i < n; i++) {
            DebugModule module = modules.get(i);
            if (!module.isEnabled()) {
                continue;
            }
            ModuleConfig mc = module.getConfig();
            if (module.isSpacer()) {
                currentY += Math.max(4, mc.getExtraSpacingAfter());
                continue;
            }

            List<CachedLine> lines = module.getRenderLines(font, globalConfig, reducedDebug);
            if (lines.isEmpty()) {
                continue;
            }

            float scale = Math.clamp(globalConfig.fontScale * mc.getFontScale(), 0.5F, 2.5F);
            int lineStep = fontHeight + mc.getLineSpacing();
            boolean useBg = mc.isUseGlobalBackground() ? globalConfig.globalBackground : mc.isShowBackground();
            float baseOpacity = mc.isUseGlobalBackground() ? globalConfig.globalBackgroundOpacity : mc.getBackgroundOpacity();
            int bgColor = ColorUtils.withAlpha(globalConfig.globalBackgroundColor, baseOpacity * alphaMultiplier);
            boolean shadow = globalConfig.textShadow && mc.isTextShadow();

            pose.pushMatrix();
            pose.translate(anchorX, currentY);
            pose.scale(scale, scale);

            int localY = 0;
            for (int l = 0, ln = lines.size(); l < ln; l++) {
                CachedLine line = lines.get(l);
                int textW = line.cachedWidth();
                int drawX = (side == HudSide.LEFT) ? 0 : -textW;
                if (useBg) {
                    graphics.fill(drawX - HORIZONTAL_BG_PAD, localY - 1,
                            drawX + textW + HORIZONTAL_BG_PAD, localY + fontHeight, bgColor);
                }
                int textColor = ColorUtils.withAlpha(0xFFFFFF, alphaMultiplier);
                graphics.text(font, line.component(), drawX, localY, textColor, shadow);
                localY += lineStep;
            }

            // Optional frame-time graph beneath the FPS module
            if (globalConfig.showFpsGraph && "fps".equals(module.getId())) {
                int graphWidth = 100;
                int graphX = (side == HudSide.LEFT) ? 0 : -graphWidth;
                FrameTimeGraphRenderer.render(graphics, graphX, localY + 1, graphWidth,
                        this.performanceTracker, globalConfig.globalBackgroundColor, baseOpacity * alphaMultiplier);
                localY += FrameTimeGraphRenderer.getGraphHeight();
            }

            pose.popMatrix();

            currentY += Math.round(localY * scale) + globalConfig.moduleSpacing + mc.getExtraSpacingAfter();
            if (currentY > maxGuiHeight) {
                break;
            }
        }
    }
}
