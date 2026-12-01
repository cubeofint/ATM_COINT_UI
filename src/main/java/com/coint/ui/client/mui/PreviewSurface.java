package com.coint.ui.client.mui;

import com.coint.ui.integration.CosmeticPreview;
import com.mojang.blaze3d.systems.RenderSystem;
import icyllis.modernui.core.Context;
import icyllis.modernui.mc.MinecraftSurfaceView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;

/**
 * Live 3/4 player preview inside the ModernUI view tree.
 * ModernUI translates/scissors this surface for us, the drawing happens in GUI units.
 */
public final class PreviewSurface extends MinecraftSurfaceView {
    private int surfaceW = 1;
    private int surfaceH = 1;
    public PreviewSurface(Context context) {
        super(context);
        setRenderer(new Renderer() {
            @Override
            public void onSurfaceChanged(int width, int height) {
                surfaceW = Math.max(1, width);
                surfaceH = Math.max(1, height);
            }

            @Override
            public void onDraw(GuiGraphics graphics, int mouseX, int mouseY, float partialTick,
                               double guiScale, float alpha) {
                renderPlayer(graphics, guiScale, alpha);
            }
        });
    }

    private void renderPlayer(GuiGraphics g, double guiScale, float alpha) {
        LivingEntity player = Minecraft.getInstance().player;
        if (player == null) return;

        float gs = guiScale <= 0D ? 1F : (float) guiScale;
        float w = surfaceW / gs;
        float h = surfaceH / gs;

        // Vanilla draws the model upward from (cx, feet): height ~= 1.8 * model.
        int cx = Math.round(w * 0.5F);
        int feet = Math.round(h * 0.95F);
        int model = Math.max(16, Math.round(Math.min(w / 2.1F, h / 2.05F)));

        Object snapshot = CosmeticPreview.begin(player.getUUID());
        try {
            // Surfaces are composited with the view alpha; a stale near-zero alpha made the
            // preview invisible. A preview is static content, so draw it fully opaque.
            RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
            // Three-quarter pose; the entity is drawn locally so ModernUI's surface scissor
            // stays authoritative.
            PlayerPreview.render(g, player, w, h, -20F, 1F);
        } catch (Throwable error) {
            com.coint.ui.CointUiMod.LOGGER.warn("[UI] player preview failed", error);
        } finally {
            CosmeticPreview.end(player.getUUID(), snapshot);
            RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        }
    }
}
