package com.dgr.client;

import com.dgr.DGR;
import com.dgr.EntityBartender;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

import java.util.List;

public class RenderBartender extends Render<EntityBartender> {
    private static final ResourceLocation ROSTO = new ResourceLocation(DGR.ID, "textures/entity/rosto.png");
    private static final ResourceLocation PISCA = new ResourceLocation(DGR.ID, "textures/entity/rosto_piscando.png");
    /** Tamanho dela. 1.55 = altura de um Enderman. */
    private static final float ESCALA = 1.55F;
    private int tronco = -1, cabeca, pernaE, pernaD, bracoE, bracoD;

    public RenderBartender(RenderManager manager) {
        super(manager);
        shadowSize = 0.6F;
    }

    @Override
    public void doRender(EntityBartender e, double x, double y, double z, float yaw, float parcial) {
        if (tronco < 0) {
            tronco = compilar(Mesh.tronco());
            pernaE = compilar(Mesh.perna(-1));
            pernaD = compilar(Mesh.perna(1));
            bracoE = compilar(Mesh.braco(-1));
            bracoD = compilar(Mesh.braco(1));
            cabeca = compilar(Mesh.cabeca());
        }
        float corpoYaw = lerpAngulo(e.prevRenderYawOffset, e.renderYawOffset, parcial);
        float olhar = lerpAngulo(e.prevRotationYawHead, e.rotationYawHead, parcial);
        float giro = MathHelper.clamp(MathHelper.wrapDegrees(olhar - corpoYaw), -55F, 55F);
        float respira = MathHelper.sin((e.ticksExisted + parcial) * 0.07F) * 0.004F;

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.rotate(-corpoYaw, 0, 1, 0);
        GlStateManager.scale(ESCALA, ESCALA, ESCALA);
        GlStateManager.disableLighting();

        GlStateManager.disableTexture2D();
        GlStateManager.callList(tronco);
        float forca = Math.min(1F, (e.prevLimbSwingAmount + (e.limbSwingAmount - e.prevLimbSwingAmount) * parcial) * 2.5F);
        float passo = MathHelper.sin((e.limbSwing - e.limbSwingAmount * (1F - parcial)) * 0.9F) * forca;
        membro(pernaE, 0.87F, passo * 28F);
        membro(pernaD, 0.87F, -passo * 28F);
        membro(bracoE, 1.35F, -passo * 35F);
        membro(bracoD, 1.35F, passo * 35F);
        GlStateManager.enableTexture2D();

        GlStateManager.translate(0, 1.45F + respira, 0);
        GlStateManager.rotate(-giro, 0, 1, 0);
        GlStateManager.translate(0, -1.45F, 0);

        GlStateManager.disableTexture2D();
        GlStateManager.callList(cabeca);
        GlStateManager.enableTexture2D();

        rosto((e.ticksExisted % 80) < 4);

        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
        super.doRender(e, x, y, z, yaw, parcial);
    }

    /** Gira um membro reto em torno do quadril ou ombro (passo de marcha). */
    private void membro(int lista, float pivo, float angulo) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(0, pivo, 0);
        GlStateManager.rotate(angulo, 1, 0, 0);
        GlStateManager.translate(0, -pivo, 0);
        GlStateManager.callList(lista);
        GlStateManager.popMatrix();
    }

    /** Rosto desenhado numa casca curva um pouco a frente da cabeca. */
    private void rosto(boolean piscando) {
        bindTexture(piscando ? PISCA : ROSTO);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GlStateManager.disableCull();
        GlStateManager.color(1, 1, 1, 1);
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuffer();
        b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        int n = 8;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                ponto(b, i, j, n);
                ponto(b, i + 1, j, n);
                ponto(b, i + 1, j + 1, n);
                ponto(b, i, j + 1, n);
            }
        }
        t.draw();
        GlStateManager.enableCull();
        GlStateManager.disableBlend();
    }

    private void ponto(BufferBuilder b, int i, int j, int n) {
        float u = i / (float) n, v = j / (float) n;
        float x = -0.135F + 0.27F * u;
        float y = 1.695F - 0.225F * v;
        float dx = x / 0.140F, dy = (y - 1.60F) / 0.150F;
        float zz = 0.135F * MathHelper.sqrt(Math.max(0F, 1F - dx * dx - dy * dy)) + 0.004F;
        b.pos(x, y, zz).tex(u, v).endVertex();
    }

    private int compilar(List<Mesh.Tri> m) {
        int lista = GlStateManager.glGenLists(1);
        GlStateManager.glNewList(lista, GL11.GL_COMPILE);
        // glCullFace direto: a lista precisa gravar o comando
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glShadeModel(GL11.GL_SMOOTH);
        GL11.glCullFace(GL11.GL_FRONT);
        desenhar(m, 0.006F);
        GL11.glCullFace(GL11.GL_BACK);
        desenhar(m, 0F);
        GL11.glShadeModel(GL11.GL_FLAT);
        GlStateManager.glEndList();
        return lista;
    }

    /** expandir > 0 desenha o contorno escuro; 0 desenha a cor com sombra em 2 tons. */
    private void desenhar(List<Mesh.Tri> m, float expandir) {
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuffer();
        b.begin(GL11.GL_TRIANGLES, DefaultVertexFormats.POSITION_COLOR);
        for (Mesh.Tri tri : m) {
            for (float[] v : tri.v) {
                int cor = tri.cor;
                float f = v[3] * 0.35F + v[4] * 0.6F + v[5] * 0.72F > 0.15F ? 1F : 0.78F;
                if (expandir > 0) {
                    cor = 0x241C28;
                    f = 1F;
                }
                b.pos(v[0] + v[3] * expandir, v[1] + v[4] * expandir, v[2] + v[5] * expandir)
                        .color((cor >> 16 & 255) / 255F * f, (cor >> 8 & 255) / 255F * f, (cor & 255) / 255F * f, 1F)
                        .endVertex();
            }
        }
        t.draw();
    }

    private static float lerpAngulo(float a, float b, float t) {
        return a + MathHelper.wrapDegrees(b - a) * t;
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityBartender e) {
        return ROSTO;
    }
}
