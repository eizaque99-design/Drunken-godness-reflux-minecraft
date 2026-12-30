package com.dgr.client;

import java.util.ArrayList;
import java.util.List;

/** Geometria suave da personagem. Java puro. Cada vertice: x,y,z, nx,ny,nz. Frente = +Z. */
public class Mesh {
    public static class Tri {
        public final float[][] v;
        public final int cor;
        Tri(float[][] v, int cor) { this.v = v; this.cor = cor; }
    }

    static final int PELE = 0xF6D3C0, CABELO = 0xC9D6E8, CABELO2 = 0x8FA6C9, COLETE = 0x1F6F78,
            CAMISA = 0xF2EFE6, CALCA = 0x2B2E45, BOTA = 0x6B3F2A, OURO = 0xE0B04A;

    /** s = -1 ou 1 (lado). Quadril em y=.87 */
    public static List<Tri> perna(int s) {
        List<Tri> m = new ArrayList<>();
        tubo(m, CALCA, s * .085f, .86f, 0, .082f, s * .09f, .46f, 0, .058f);
        tubo(m, CALCA, s * .09f, .46f, 0, .058f, s * .095f, .14f, 0, .048f);
        tubo(m, BOTA, s * .095f, .20f, 0, .060f, s * .095f, .05f, 0, .062f);
        bola(m, BOTA, s * .095f, .05f, .035f, .066f, .05f, .11f);
        return m;
    }

    /** Ombro em y=1.35 */
    public static List<Tri> braco(int s) {
        List<Tri> m = new ArrayList<>();
        tubo(m, CAMISA, s * .165f, 1.35f, 0, .055f, s * .23f, 1.10f, 0, .046f);
        bola(m, CAMISA, s * .165f, 1.35f, 0, .062f, .06f, .06f);
        bola(m, CAMISA, s * .23f, 1.10f, 0, .052f, .035f, .052f);
        tubo(m, PELE, s * .23f, 1.10f, 0, .034f, s * .25f, .86f, .03f, .026f);
        bola(m, PELE, s * .253f, .825f, .035f, .032f, .045f, .028f);
        return m;
    }

    public static List<Tri> tronco() {
        List<Tri> m = new ArrayList<>();
        bola(m, CALCA, 0, .87f, 0, .165f, .09f, .11f);
        tubo(m, COLETE, 0, .90f, 0, .130f, 0, 1.12f, 0, .120f);
        tubo(m, COLETE, 0, 1.12f, 0, .120f, 0, 1.32f, 0, .160f);
        bola(m, COLETE, 0, 1.32f, 0, .162f, .09f, .112f);
        bola(m, CAMISA, 0, 1.30f, .085f, .065f, .12f, .045f);
        bola(m, OURO, 0, .93f, .128f, .035f, .025f, .012f);
        for (int i = 0; i < 3; i++) bola(m, OURO, .055f, 1.02f + i * .065f, .122f, .011f, .011f, .008f);
        tubo(m, PELE, 0, 1.36f, 0, .040f, 0, 1.47f, 0, .036f);
        bola(m, OURO, -.03f, 1.39f, .082f, .032f, .022f, .014f);
        bola(m, OURO, .03f, 1.39f, .082f, .032f, .022f, .014f);
        bola(m, OURO, 0, 1.39f, .09f, .014f, .016f, .012f);
        return m;
    }

    public static List<Tri> cabeca() {
        List<Tri> m = new ArrayList<>();
        bola(m, PELE, 0, 1.60f, 0, .140f, .150f, .135f);
        // cabelo curto: nuca, topo, laterais assimetricas e franja de lado
        bola(m, CABELO, 0, 1.63f, -.045f, .172f, .165f, .140f);
        bola(m, CABELO, 0, 1.715f, -.005f, .158f, .072f, .150f);
        tubo(m, CABELO, -.140f, 1.66f, .02f, .050f, -.165f, 1.43f, .05f, .012f);
        tubo(m, CABELO2, -.125f, 1.62f, -.04f, .060f, -.150f, 1.45f, -.02f, .015f);
        tubo(m, CABELO, .140f, 1.66f, 0, .045f, .155f, 1.53f, .04f, .010f);
        tubo(m, CABELO, .06f, 1.755f, .09f, .045f, -.115f, 1.645f, .135f, .006f);
        tubo(m, CABELO2, .07f, 1.750f, .095f, .032f, -.03f, 1.665f, .148f, .004f);
        tubo(m, CABELO, .07f, 1.750f, .09f, .035f, .130f, 1.655f, .105f, .006f);
        // aureola partida, flutuando
        for (int i = 0; i < 20; i++) {
            if (i == 3 || i == 4) continue;
            double a = i * Math.PI / 10, b = (i + 1) * Math.PI / 10;
            tubo(m, OURO, (float) Math.cos(a) * .12f, 1.86f, (float) Math.sin(a) * .12f, .011f,
                    (float) Math.cos(b) * .12f, 1.86f, (float) Math.sin(b) * .12f, .011f);
        }
        return m;
    }

    static void bola(List<Tri> m, int cor, float cx, float cy, float cz, float rx, float ry, float rz) {
        int aneis = 12, lados = 18;
        float[][][] g = new float[aneis + 1][lados + 1][];
        for (int i = 0; i <= aneis; i++) {
            double t = Math.PI * i / aneis;
            for (int j = 0; j <= lados; j++) {
                double p = 2 * Math.PI * j / lados;
                float x = (float) (Math.sin(t) * Math.cos(p)), y = (float) Math.cos(t),
                        z = (float) (Math.sin(t) * Math.sin(p));
                g[i][j] = vert(cx + x * rx, cy + y * ry, cz + z * rz, x / rx, y / ry, z / rz);
            }
        }
        grade(m, cor, g);
    }

    static void tubo(List<Tri> m, int cor, float ax, float ay, float az, float ra,
                     float bx, float by, float bz, float rb) {
        int lados = 14;
        float[] d = norm(bx - ax, by - ay, bz - az);
        float[] u = Math.abs(d[1]) < .9f ? norm(-d[2], 0, d[0]) : norm(0, d[2], -d[1]);
        float[] w = {d[1] * u[2] - d[2] * u[1], d[2] * u[0] - d[0] * u[2], d[0] * u[1] - d[1] * u[0]};
        float[][][] g = new float[2][lados + 1][];
        for (int j = 0; j <= lados; j++) {
            double p = 2 * Math.PI * j / lados;
            float c = (float) Math.cos(p), s = (float) Math.sin(p);
            float nx = u[0] * c + w[0] * s, ny = u[1] * c + w[1] * s, nz = u[2] * c + w[2] * s;
            g[0][j] = vert(ax + nx * ra, ay + ny * ra, az + nz * ra, nx, ny, nz);
            g[1][j] = vert(bx + nx * rb, by + ny * rb, bz + nz * rb, nx, ny, nz);
        }
        grade(m, cor, g);
    }

    private static void grade(List<Tri> m, int cor, float[][][] g) {
        for (int i = 0; i + 1 < g.length; i++) {
            for (int j = 0; j + 1 < g[i].length; j++) {
                add(m, cor, g[i][j], g[i + 1][j], g[i + 1][j + 1]);
                add(m, cor, g[i][j], g[i + 1][j + 1], g[i][j + 1]);
            }
        }
    }

    /** Garante ordem anti-horaria vista de fora (necessario pro contorno). */
    private static void add(List<Tri> m, int cor, float[] a, float[] b, float[] c) {
        float x1 = b[0] - a[0], y1 = b[1] - a[1], z1 = b[2] - a[2];
        float x2 = c[0] - a[0], y2 = c[1] - a[1], z2 = c[2] - a[2];
        float fx = y1 * z2 - z1 * y2, fy = z1 * x2 - x1 * z2, fz = x1 * y2 - y1 * x2;
        float dot = fx * (a[3] + b[3] + c[3]) + fy * (a[4] + b[4] + c[4]) + fz * (a[5] + b[5] + c[5]);
        m.add(new Tri(dot >= 0 ? new float[][]{a, b, c} : new float[][]{a, c, b}, cor));
    }

    private static float[] vert(float x, float y, float z, float nx, float ny, float nz) {
        float[] n = norm(nx, ny, nz);
        return new float[]{x, y, z, n[0], n[1], n[2]};
    }

    private static float[] norm(float x, float y, float z) {
        float l = (float) Math.sqrt(x * x + y * y + z * z);
        return new float[]{x / l, y / l, z / l};
    }
}
