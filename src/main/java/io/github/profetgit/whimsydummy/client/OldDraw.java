package io.github.profetgit.whimsydummy.client;

//? if >=1.21 && <26.1 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.texture.OverlayTexture;

// the calls that differ between 1.21.1 and 1.20.1
final class OldDraw {
    static void vertex(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, float z, float u, float v, int light,
        float nx, float ny, float nz) {
        buffer.addVertex(pose, x, y, z).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
            .setNormal(pose, nx, ny, nz);
    }

    static void model(Model model, PoseStack pose, VertexConsumer buffer, int light) {
        model.renderToBuffer(pose, buffer, light, OverlayTexture.NO_OVERLAY);
    }
}
*///?} else if <1.21 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.texture.OverlayTexture;

final class OldDraw {
    static void vertex(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, float z, float u, float v, int light,
        float nx, float ny, float nz) {
        buffer.vertex(pose.pose(), x, y, z).color(-1).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light)
            .normal(pose.normal(), nx, ny, nz).endVertex();
    }

    static void model(Model model, PoseStack pose, VertexConsumer buffer, int light) {
        model.renderToBuffer(pose, buffer, light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
    }
}
*///?}
