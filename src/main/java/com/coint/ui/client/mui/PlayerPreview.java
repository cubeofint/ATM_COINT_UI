package com.coint.ui.client.mui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import com.mojang.blaze3d.platform.Lighting;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;

/**
 * Draws a living entity into a ModernUI surface.
 *
 * <p>{@code InventoryScreen.renderEntityInInventoryFollowsAngle} is not usable here: it builds a
 * scissor rectangle in absolute screen coordinates while the surface poses are local, so the
 * entity gets clipped away. This is the same vanilla render path without the scissor (ModernUI
 * already clips the surface itself).</p>
 */
public final class PlayerPreview {

    private PlayerPreview() {}

    public static void render(GuiGraphics g, LivingEntity entity, float w, float h,
                              float yawDegrees, float zoom) {
        if (entity == null) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        float model = Math.max(18F, Math.min(w / 2.1F, h / 2.05F)) * Math.max(0.2F, zoom);
        PoseStack pose = g.pose();
        pose.pushPose();

        float oldBody = entity.yBodyRot;
        float oldBodyO = entity.yBodyRotO;
        float oldYaw = entity.getYRot();
        float oldHead = entity.yHeadRot;
        float oldHeadO = entity.yHeadRotO;
        // Entity yaw 0 faces away from the camera; vanilla renders inventory entities at 180.
        float bodyYaw = 180F + yawDegrees;
        try {
            entity.yBodyRot = bodyYaw;
            entity.yBodyRotO = bodyYaw;
            entity.setYRot(bodyYaw);
            entity.yHeadRot = bodyYaw;
            entity.yHeadRotO = bodyYaw;

            pose.translate(w / 2F, h * 0.95F, 50F);
            pose.scale(model, model, -model);
            pose.mulPose(new Quaternionf().rotateZ((float) Math.PI));

            Lighting.setupForEntityInInventory();
            var dispatcher = mc.getEntityRenderDispatcher();
            dispatcher.setRenderShadow(false);
            RenderSystem.runAsFancy(() -> dispatcher.render(entity, 0.0D, 0.0D, 0.0D,
                    0.0F, 1.0F, pose, g.bufferSource(), 15728880));
            g.flush();
            dispatcher.setRenderShadow(true);
        } finally {
            entity.yBodyRot = oldBody;
            entity.yBodyRotO = oldBodyO;
            entity.setYRot(oldYaw);
            entity.yHeadRot = oldHead;
            entity.yHeadRotO = oldHeadO;
            pose.popPose();
        }
    }
}
