package com.coint.ui.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Blits a Java2D toast texture 1:1.
 *
 * <p>1.21 hardcodes a 256x256 texture size in the short {@code GuiGraphics.blit} overload, which
 * stretched every toast texture (they are baked at the physical panel size). The long overload
 * takes the real texture size, and the pose scales it back to GUI units.</p>
 */
final class ToastBlit {

    private ToastBlit() {}

    static void draw(GuiGraphics g, ResourceLocation texture, int x, int y, int w, int h) {
        int tw = Math.max(1, w);
        int th = Math.max(1, h);
        if (Minecraft.getInstance().getTextureManager().getTexture(texture) instanceof DynamicTexture dynamic) {
            NativeImage pixels = dynamic.getPixels();
            tw = Math.max(1, pixels.getWidth());
            th = Math.max(1, pixels.getHeight());
        }
        g.pose().pushPose();
        g.pose().translate(x, y, 0F);
        g.pose().scale(w / (float) tw, h / (float) th, 1F);
        g.blit(texture, 0, 0, 0F, 0F, tw, th, tw, th);
        g.pose().popPose();
    }
}
