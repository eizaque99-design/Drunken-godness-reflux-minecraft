package com.dgr.client;

import com.dgr.EntityPortal;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderPortal extends Render<EntityPortal> {
    public RenderPortal(RenderManager manager) {
        super(manager);
    }

    @Override
    public void doRender(EntityPortal e, double x, double y, double z, float yaw, float parcial) {
        float t = e.ticksExisted + parcial;
        float abre = Math.max(0F, Math.min(1F, Math.min(t / 15F, (EntityPortal.DURACAO - t) / 15F)));
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y + 1.65, z);
        GlStateManager.rotate(-e.rotationYaw, 0, 1, 0);
        GlStateManager.scale(abre, abre, 1);
        GlStateManager.disableLighting();
        GlStateManager.disableTexture2D();
        GlStateManager.disableCull();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);
        // aneis opacos, um pouquinho um na frente do outro
        disco(1.00F, 0x7FE8E0, 0.000F, t);
        disco(0.92F, 0x1F6F78, 0.002F, -t);
        disco(0.72F, 0x12343F, 0.004F, t * 1.5F);
        disco(0.45F, 0x081218, 0.006F, -t * 2F);
        GlStateManager.enableCull();
        GlStateManager.enableTexture2D();
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
    }

    private void disco(float tam, int cor, float afasta, float fase) {
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder b = tess.getBuffer();
        int r = cor >> 16 & 255, g = cor >> 8 & 255, bl = cor & 255;
        int lados = 48;
        // frente e verso
        for (int face = -1; face <= 1; face += 2) {
            b.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);
            b.pos(0, 0, afasta * face).color(r, g, bl, 255).endVertex();
            for (int i = 0; i <= lados; i++) {
                double a = Math.PI * 2 * i / lados;
                double onda = 1 + 0.05 * Math.sin(a * 6 + fase * 0.25);
                b.pos(Math.cos(a) * 0.85 * tam * onda, Math.sin(a) * 1.65 * tam * onda, afasta * face)
                        .color(r, g, bl, 255).endVertex();
            }
            tess.draw();
        }
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityPortal e) {
        return null;
    }
}
