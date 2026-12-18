package org.aureolaos.launcher;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.GLUtils;
import android.os.SystemClock;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Random;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/** Fondo de pantalla (con fundido) y nieve, dibujados por la GPU detras del WebView. */
class Fondo extends GLSurfaceView implements GLSurfaceView.Renderer {
    private static final int[] COPOS = {0, 70, 180}; // por capa
    private static final long FUNDIDO_MS = 1600;
    private volatile int nieve = 0;
    private volatile String nombre;
    // Solo se tocan desde el hilo GL
    private int progFoto, progNieve, texA, texB;
    private long inicioFundido, inicioA, inicioB;
    private boolean zoom;
    /** Se llama una vez, cuando ya hay una foto en pantalla. */
    volatile Runnable alPintar;

    /** Zoom lento sobre cada foto (salvapantallas). */
    void conZoom() { zoom = true; }
    private FloatBuffer quad, copos;

    Fondo(Context c) {
        super(c);
        setEGLContextClientVersion(2);
        setEGLConfigChooser(8, 8, 8, 0, 0, 0);
        setPreserveEGLContextOnPause(true);
        setRenderer(this);
        setRenderMode(RENDERMODE_WHEN_DIRTY);
    }

    /** Carpeta de fotos elegida en Ajustes. */
    static String carpeta(Context c) {
        return c.getSharedPreferences("aureola", Context.MODE_PRIVATE).getString("carpeta", "/sdcard/Pictures/FondosAureola");
    }

    static boolean esFoto(String n) { return n.toLowerCase().matches(".*\\.(jpe?g|png)"); }

    /** Las fotos de la carpeta elegida; si no hay ninguna, las incluidas en la app. */
    static String lista(Context c) {
        org.json.JSONArray out = new org.json.JSONArray();
        String[] fs = new java.io.File(carpeta(c)).list();
        if (fs != null) for (String n : fs) if (esFoto(n)) out.put(n);
        if (out.length() == 0) try {
            for (String n : c.getAssets().list("fondos")) out.put("asset:" + n);
        } catch (java.io.IOException ex) { }
        return out.toString();
    }

    /** Foto del usuario, o una de las incluidas en la app ("asset:..."). */
    static Bitmap leer(Context c, String n, BitmapFactory.Options op) {
        if (!n.startsWith("asset:")) return BitmapFactory.decodeFile(carpeta(c) + "/" + n, op);
        try (java.io.InputStream in = c.getAssets().open("fondos/" + n.substring(6))) {
            return BitmapFactory.decodeStream(in, null, op);
        } catch (java.io.IOException ex) { return null; }
    }

    void poner(final String n) {
                if (n == null || n.contains("/")) return;
        nombre = n;
        new Thread(() -> {
            Bitmap leido = leer(getContext(), n, null);
            final Bitmap b = leido;
            if (b == null) return;
            queueEvent(() -> {
                if (n.equals(nombre)) {
                    if (texB != 0) GLES20.glDeleteTextures(1, new int[]{texB}, 0);
                    texB = texA;
                    texA = textura(b);
                    inicioB = inicioA;
                    inicioA = SystemClock.uptimeMillis();
                    inicioFundido = SystemClock.uptimeMillis();
                }
                b.recycle();
            });
            requestRender();
        }).start();
    }

    // La nieve va a 30 fps (cae ~1 px por fotograma) para dejar GPU libre a los menus.
    private boolean visible = true;
    private final Runnable pulso = new Runnable() {
        @Override public void run() {
            if (!visible || (nieve == 0 && !zoom)) return;
            requestRender();
            postDelayed(this, 33);
        }
    };

    private void arrancaPulso() {
        post(() -> { removeCallbacks(pulso); pulso.run(); });
    }

    void nevar(int nivel) {
        nieve = Math.max(0, Math.min(2, nivel));
        requestRender();
        arrancaPulso();
    }

    @Override public void onResume() { super.onResume(); visible = true; arrancaPulso(); }
    @Override public void onPause() { visible = false; removeCallbacks(pulso); super.onPause(); }

    private int textura(Bitmap b) {
        int[] t = new int[1];
        GLES20.glGenTextures(1, t, 0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, t[0]);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, b, 0);
        return t[0];
    }

    private static int programa(String vs, String fs) {
        int p = GLES20.glCreateProgram();
        String[] src = {vs, fs};
        int[] tipo = {GLES20.GL_VERTEX_SHADER, GLES20.GL_FRAGMENT_SHADER};
        for (int i = 0; i < 2; i++) {
            int s = GLES20.glCreateShader(tipo[i]);
            GLES20.glShaderSource(s, src[i]);
            GLES20.glCompileShader(s);
            GLES20.glAttachShader(p, s);
        }
        GLES20.glBindAttribLocation(p, 0, "a");
        GLES20.glLinkProgram(p);
        return p;
    }

    private static FloatBuffer buffer(float[] v) {
        FloatBuffer f = ByteBuffer.allocateDirect(v.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        f.put(v).position(0);
        return f;
    }

    @Override public void onSurfaceCreated(GL10 g, EGLConfig cfg) {
        texA = texB = 0;
        progFoto = programa(
            "attribute vec2 a; uniform float z; varying vec2 uv; void main(){ uv = vec2(a.x*.5, -a.y*.5)/z + .5; gl_Position = vec4(a,0.,1.); }",
            "precision mediump float; varying vec2 uv; uniform sampler2D t; uniform float alfa;"
            + "void main(){ gl_FragColor = vec4(texture2D(t, uv).rgb, alfa); }");
        progNieve = programa(
            "attribute vec4 a; uniform float t, vel, rmin, rvar; varying float r;"
            + "void main(){ r = rmin + a.w*rvar;"
            + " float y = mod(a.y*1100. + t*vel, 1100.) - 10.;"
            + " float x = a.x*1920. + sin(t*.55 + a.z*6.283)*22.;"
            + " gl_Position = vec4(x/960.-1., 1.-y/540., 0., 1.); gl_PointSize = r*2.+2.; }",
            "precision mediump float; varying float r; uniform float alfa;"
            + "void main(){ float d = length(gl_PointCoord-.5)*(r*2.+2.);"
            + " gl_FragColor = vec4(1.,1.,1., alfa*(1.-smoothstep(r-.8, r+.8, d))); }");
        quad = buffer(new float[]{-1, -1, 1, -1, -1, 1, 1, 1});
        float[] p = new float[COPOS[2] * 2 * 4];
        Random rnd = new Random();
        for (int i = 0; i < p.length; i++) p[i] = rnd.nextFloat();
        copos = buffer(p);
        final String n = nombre;
        if (n != null) post(() -> poner(n));
    }

    @Override public void onSurfaceChanged(GL10 g, int w, int h) { GLES20.glViewport(0, 0, w, h); }

    private void foto(int tex, float alfa) {
        long desde = SystemClock.uptimeMillis() - (tex == texA ? inicioA : inicioB);
        GLES20.glUniform1f(GLES20.glGetUniformLocation(progFoto, "z"), zoom ? 1f + .12f * Math.min(1f, desde / 15000f) : 1f);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, tex);
        GLES20.glUniform1f(GLES20.glGetUniformLocation(progFoto, "alfa"), alfa);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
    }

    private void capa(int desde, int n, float vel, float rmin, float rvar, float alfa) {
        GLES20.glUniform1f(GLES20.glGetUniformLocation(progNieve, "vel"), vel);
        GLES20.glUniform1f(GLES20.glGetUniformLocation(progNieve, "rmin"), rmin);
        GLES20.glUniform1f(GLES20.glGetUniformLocation(progNieve, "rvar"), rvar);
        GLES20.glUniform1f(GLES20.glGetUniformLocation(progNieve, "alfa"), alfa);
        GLES20.glDrawArrays(GLES20.GL_POINTS, desde, n);
    }

    @Override public void onDrawFrame(GL10 g) {
        GLES20.glClearColor(.024f, .063f, .122f, 1f);
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
        float k = Math.min(1f, (SystemClock.uptimeMillis() - inicioFundido) / (float) FUNDIDO_MS);
        GLES20.glUseProgram(progFoto);
        GLES20.glEnableVertexAttribArray(0);
        GLES20.glVertexAttribPointer(0, 2, GLES20.GL_FLOAT, false, 0, quad);
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
        if (k < 1f) {
            GLES20.glEnable(GLES20.GL_BLEND);
            if (texB != 0) foto(texB, 1f);
            if (texA != 0) foto(texA, k * k * (3 - 2 * k));
        } else {
            GLES20.glDisable(GLES20.GL_BLEND);
            if (texA != 0) foto(texA, 1f);
            if (texB != 0) { GLES20.glDeleteTextures(1, new int[]{texB}, 0); texB = 0; }
        }
        int n = COPOS[nieve];
        if (n > 0) {
            GLES20.glEnable(GLES20.GL_BLEND);
            GLES20.glUseProgram(progNieve);
            GLES20.glVertexAttribPointer(0, 4, GLES20.GL_FLOAT, false, 0, copos);
            float t = (SystemClock.uptimeMillis() % 3600000L) / 1000f;
            GLES20.glUniform1f(GLES20.glGetUniformLocation(progNieve, "t"), t);
            capa(0, n, 23.5f, 1.4f, 1.4f, .45f);
            capa(COPOS[2], n, 37f, 2.2f, 2.2f, .7f);
        }
        if (k < 1f) requestRender();
        final Runnable listo = alPintar;
        if (listo != null && texA != 0) { alPintar = null; listo.run(); }
    }
}
