package org.aureolaos.launcher;

import android.accessibilityservice.AccessibilityService;
import android.content.*;
import android.graphics.*;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.view.*;
import android.view.accessibility.AccessibilityEvent;

/**
 * Indicador de volumen de Aureola OS. Escucha el aviso de "ha cambiado el volumen" y se dibuja encima
 * de la pildora de Xiaomi (x 1800-1880, y 274-806): todos los disenos deben tapar esa zona entera.
 * Es un servicio de accesibilidad solo por la capa de dibujo: no recibe teclas, eventos ni pantalla.
 */
public class Volumen extends AccessibilityService {
    static final String[] ESTILOS = {"Arco", "Marea", "Ecualizador", "Cortina", "Tarjeta", "Aurora", "Gota", "Luna", "VHS"};
    static final String[] UNIONES = {"Redonda", "Fundida", "Amplia", "Chaflán", "Neón", "Escarcha", "Resplandor", "Sombra", "Contorno", "Espejo", "Recta"};
    private static Volumen vivo;
    private final Handler h = new Handler(Looper.getMainLooper());
    private Vista v;
    private AudioManager audio;
    // Capa a pantalla completa solo para las uniones que salen del borde derecho; se quita al esconderse.
    private Marco marco;
    private void quitarMarco() {
        if (marco == null) return;
        try { ((WindowManager) getSystemService(WINDOW_SERVICE)).removeView(marco); } catch (Exception e) { }
        marco = null;
    }
    private void ponerMarco(String union, int valor, int tono) {
        boolean suelta = v == null || !v.lado.equals("Derecha") || v.margen > 0;
        if (suelta || (!union.equals("Contorno") && !union.equals("Espejo"))) { quitarMarco(); return; }
        try {
            if (marco == null) {
                marco = new Marco(this);
                WindowManager.LayoutParams p = new WindowManager.LayoutParams(1920, 1080,
                    WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
                    PixelFormat.TRANSLUCENT);
                p.gravity = Gravity.LEFT | Gravity.TOP;
                p.windowAnimations = 0;
                ((WindowManager) getSystemService(WINDOW_SERVICE)).addView(marco, p);
            }
            marco.union = union; marco.valor = valor; marco.tono = tono; marco.color = v.tac;
            marco.invalidate();
        } catch (Exception e) { marco = null; }
    }

    static class Marco extends View {
        String union = "Contorno";
        int valor, tono = 212, color;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Marco(Context c) { super(c); }

        @Override protected void onDraw(Canvas c) {
            int ac = (color != 0 ? color : Color.HSVToColor(new float[]{tono, .62f, 1f})) & 0x00ffffff;
            float k = valor / 100f;
            if (k <= 0) return;
            int[] anchos = {44, 26, 14, 6}, alfas = {26, 48, 95, 255};
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
            Path luz = new Path();
            if (union.equals("Espejo")) {
                float medio = 500 * k;
                luz.moveTo(0, 540 - medio);
                luz.lineTo(0, 540 + medio);
            } else {
                for (int lado = 0; lado < 2; lado++) {
                    float borde = lado == 0 ? 0 : 1080;
                    Path entero = new Path();
                    entero.moveTo(1920, 540);
                    entero.lineTo(1920, borde);
                    entero.lineTo(0, borde);
                    entero.lineTo(0, 540);
                    PathMeasure m = new PathMeasure(entero, false);
                    float desde = 290;
                    m.getSegment(desde, desde + (m.getLength() - desde) * k, luz, true);
                }
            }
            for (int i = 0; i < 4; i++) {
                p.setStrokeWidth(anchos[i]);
                p.setColor(ac | (alfas[i] << 24));
                c.drawPath(luz, p);
            }
            p.setStrokeWidth(2.5f);
            p.setColor(0xccffffff);
            c.drawPath(luz, p);
        }
    }

    private final Runnable esconder = () -> {
        quitarMarco();
        if (v == null) return;
        v.visible = false;
        v.invalidate();
    };
    private final Runnable quitar = () -> {
        quitarMarco();
        if (v == null) return;
        try { ((WindowManager) getSystemService(WINDOW_SERVICE)).removeView(v); } catch (Exception e) { }
        v = null;
    };

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("volumen", MODE_PRIVATE); }

    static boolean probar() {
        final Volumen s = vivo;
        if (s == null) return false;
        s.h.post(s::mostrar);
        return true;
    }

    private final BroadcastReceiver rx = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) {
            if (i.getIntExtra("android.media.EXTRA_VOLUME_STREAM_TYPE", -1) != AudioManager.STREAM_MUSIC) return;
            if (!prefs(c).getBoolean("activo", true)) return;
            mostrar();
        }
    };

    // La ventana vive siempre, sin pintar nada: crearla al vuelo llega un fotograma tarde.
    private void preparar() {
        try {
            if (v == null) {
                String lado = prefs(this).getString("lado", "Derecha");
                boolean tumbada = lado.equals("Arriba") || lado.equals("Abajo");
                v = new Vista(this);
                v.lado = v.ventana = lado;
                WindowManager.LayoutParams p = new WindowManager.LayoutParams(tumbada ? 1920 : 720, 1080,
                    WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
                    PixelFormat.TRANSLUCENT);
                p.gravity = (lado.equals("Izquierda") || tumbada ? Gravity.LEFT : Gravity.RIGHT) | Gravity.TOP;
                p.windowAnimations = 0;
                ((WindowManager) getSystemService(WINDOW_SERVICE)).addView(v, p);
                v.visible = true;
                v.valor = 50;
                v.setAlpha(0.004f);
                h.postDelayed(() -> { if (v != null && v.getAlpha() < 1f) { v.visible = false; v.invalidate(); } }, 700);
            }
        } catch (Exception e) { v = null; }
    }

    private void mostrar() {
        try {
            if (v != null && !v.ventana.equals(prefs(this).getString("lado", "Derecha"))) quitar.run();
            preparar();
            if (v == null) return;
            long ahora = android.os.SystemClock.uptimeMillis();
            if (!v.visible || v.getAlpha() < 1f) v.tAparece = ahora;
            v.tCambio = ahora;
            v.visible = true;
            v.setAlpha(1f);
            int max = Math.max(1, audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
            v.valor = Math.round(100f * audio.getStreamVolume(AudioManager.STREAM_MUSIC) / max);
            v.mudo = audio.isStreamMute(AudioManager.STREAM_MUSIC) || v.valor == 0;
            SharedPreferences p = prefs(this);
            v.tono = p.getInt("tono", 212);
            v.lado = p.getString("lado", "Derecha");
            v.dy = p.getInt("dy", 0);
            v.margen = p.getInt("margen", 0);
            v.tac = p.getInt("tac", 0);
            v.tfondo = p.getInt("tfondo", 0);
            v.ttexto = p.getInt("ttexto", 0);
            v.estilo = p.getString("estilo", "Arco");
            v.union = p.getString("union", "Fundida");
            v.invalidate();
            ponerMarco(v.union, v.valor, v.tono);
            h.removeCallbacks(esconder);
            h.postDelayed(esconder, 3600);
        } catch (Exception e) { v = null; }
    }

    @Override protected void onServiceConnected() {
        vivo = this;
        audio = (AudioManager) getSystemService(AUDIO_SERVICE);
        IntentFilter f = new IntentFilter("android.media.VOLUME_CHANGED_ACTION");
        f.addAction("android.media.STREAM_MUTE_CHANGED_ACTION");
        f.setPriority(IntentFilter.SYSTEM_HIGH_PRIORITY);
        registerReceiver(rx, f);
        preparar();
    }

    @Override public boolean onUnbind(Intent i) {
        vivo = null;
        try { unregisterReceiver(rx); } catch (Exception e) { }
        quitar.run();
        return super.onUnbind(i);
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent e) { }
    @Override public void onInterrupt() { }

    /** Todo se dibuja en coordenadas de pantalla (1920x1080); el borde derecho es x=1920. */
    static class Vista extends View {
        int valor, tono = 212;
        boolean mudo, visible;
        long tAparece, tCambio;

        /** 1 = pegada al marco, 0 = suelta. Pegada al entrar y antes de salir, que es cuando se mueve la de Xiaomi. */
        private float pegada() {
            long t = android.os.SystemClock.uptimeMillis();
            float entra = 1f - Math.min(1f, Math.max(0f, (t - tAparece - 520) / 280f));
            float sale = Math.min(1f, Math.max(0f, (t - tCambio - 2620) / 220f));
            float x = Math.max(entra, sale);
            return x * x * (3 - 2 * x);
        }
        String estilo = "Arco", union = "Fundida";
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private Bitmap foto;
        private String fotoDe;
        private int ac;
        private static final int CL0 = Color.rgb(219, 232, 255), N0 = Color.rgb(8, 20, 44);
        private int CL = CL0, N = N0;
        // Posicion elegida en Ajustes y colores del tema (0 = los de siempre)
        String lado = "Derecha", ventana = "Derecha";
        int dy, margen, tac, tfondo, ttexto;
        private boolean espejo() { return lado.equals("Izquierda"); }
        /** El texto se vuelve a voltear para que se lea cuando la barra va a la izquierda. */
        private void dibuja(Canvas c, String s, float x, float y) {
            c.save();
            if (espejo()) c.scale(-1, 1, x, y);
            c.drawText(s, x, y, p);
            c.restore();
        }
        Vista(Context c) { super(c); }

        private void cargarFoto() {
            String n = prefs(getContext()).getString("fondo", null);
            if (n == null || n.contains("/") || n.equals(fotoDe)) return;
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inSampleSize = 16;
            Bitmap b = Fondo.leer(getContext(), n, o);
            if (b != null) { foto = b; fotoDe = n; }
        }

        private void relleno(int color) {
            p.reset(); p.setAntiAlias(true); p.setFilterBitmap(true); p.setStyle(Paint.Style.FILL); p.setColor(color);
        }
        private void trazo(int color, float ancho) {
            p.reset(); p.setAntiAlias(true); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(ancho);
            p.setStrokeCap(Paint.Cap.ROUND); p.setColor(color);
        }
        private int alfa(int color, int a) { return (color & 0x00ffffff) | (a << 24); }

        /** Cristal esmerilado simulado: opaco, con la foto del fondo desenfocada dentro. */
        private void cristal(Canvas c, Path forma) {
            relleno(N);
            c.drawPath(forma, p);
            if (foto != null && tfondo == 0) {
                c.save();
                c.clipPath(forma);
                c.drawBitmap(foto, null, new RectF(0, 0, 1920, 1080), p);
                relleno(Color.argb(168, 8, 20, 44));
                c.drawPaint(p);
                c.restore();
            }
        }

        /** Pestana pegada al borde derecho, con la union al marco elegida. */
        private Path pestana(float x, float y, float alto, float r) {
            if (margen > 0) {
                Path q = new Path();
                q.addRoundRect(new RectF(x, y, 1910, y + alto), r, r, Path.Direction.CW);
                return q;
            }
            if (union.equals("Redonda")) {
                float e = pegada(), rr = r * (1 - e);
                Path q = new Path();
                q.addRoundRect(new RectF(x, y, 1900 + 20 * e, y + alto), new float[]{r, r, rr, rr, rr, rr, r, r}, Path.Direction.CW);
                return q;
            }
            boolean chaflan = union.equals("Chaflán");
            float f = union.equals("Fundida") ? 46 : union.equals("Amplia") ? 112 : chaflan ? 58 : 0, y2 = y + alto;
            Path s = new Path();
            s.moveTo(1920, y - f);
            if (chaflan) s.lineTo(1920 - f, y); else if (f > 0) s.quadTo(1920, y, 1920 - f, y);
            s.lineTo(x + r, y);
            s.quadTo(x, y, x, y + r);
            s.lineTo(x, y2 - r);
            s.quadTo(x, y2, x + r, y2);
            s.lineTo(1920 - f, y2);
            if (chaflan) s.lineTo(1920, y2 + f); else if (f > 0) s.quadTo(1920, y2, 1920, y2 + f);
            else s.lineTo(1920, y2);
            s.close();
            return s;
        }
        /** Aro encendido con halo por fuera, igual que el foco de las apps en Aureola OS. */
        private void aro(Canvas c, Path s, int color) {
            // Un trazo por pixel, con la opacidad de cada uno calculada para que la suma
            // siga una curva gaussiana: asi no se ven escalones en el halo.
            final int alcance = 28;
            c.save();
            c.clipOutPath(s);
            for (int j = alcance; j >= 1; j--) {
                double dentro = caida(j - .5), fuera = j == alcance ? 0 : caida(j + .5);
                int a = (int) Math.round(255 * (1 - (1 - dentro) / (1 - fuera)));
                if (a <= 0) continue;
                trazo(alfa(color, a), 2 * j);
                p.setStrokeJoin(Paint.Join.ROUND);
                p.setDither(true);
                c.drawPath(s, p);
            }
            c.restore();
            trazo(color, 3);
            c.drawPath(s, p);
        }
        private static double caida(double d) { return .46 * Math.exp(-d * d / (2 * 10.0 * 10.0)); }

        private void caja(Canvas c, float x, float y, float alto, float r) {
            Path s = pestana(x, y, alto, r);
            cristal(c, s);
            aro(c, s, ac);
            centrar(c);
        }

        /** El contenido se dibuja centrado hasta x=1920; suelta, la pildora acaba en 1900. */
        private void centrar(Canvas c) {
            if (union.equals("Redonda")) c.translate(-10 * (1 - pegada()), 0);
        }

        private void barra(Canvas c, float x1, float y1, float x2, float y2, float r, int color) {
            relleno(color);
            c.drawRoundRect(new RectF(x1, y1, x2, y2), r, r, p);
        }
        private void texto(Canvas c, String t, float x, float y, float tam, int color) {
            relleno(color);
            p.setTextSize(tam); p.setTextAlign(Paint.Align.CENTER);
            dibuja(c, t, x, y);
        }
        private void altavoz(Canvas c, float cx, float y, float s) {
            c.save();
            if (espejo()) c.scale(-1, 1, cx, y);
            float x = cx - 17 * s;
            Path a = new Path();
            a.moveTo(x, y - 6 * s); a.lineTo(x + 7 * s, y - 6 * s); a.lineTo(x + 17 * s, y - 16 * s);
            a.lineTo(x + 17 * s, y + 16 * s); a.lineTo(x + 7 * s, y + 6 * s); a.lineTo(x, y + 6 * s); a.close();
            relleno(CL);
            c.drawPath(a, p);
            trazo(CL, 3.5f * s);
            if (mudo) {
                c.drawLine(x + 24 * s, y - 7 * s, x + 37 * s, y + 7 * s, p);
                c.drawLine(x + 37 * s, y - 7 * s, x + 24 * s, y + 7 * s, p);
            } else c.drawArc(new RectF(x + 11 * s, y - 12 * s, x + 35 * s, y + 12 * s), -60, 120, false, p);
            c.restore();
        }

        private int cortina() { return tfondo != 0 ? tfondo : 0xff030812; }

        /** Arriba o abajo: una barra tumbada, la misma para todos los disenos. */
        private void tumbada(Canvas c) {
            float y = lado.equals("Arriba") ? 50 + margen + dy : 920 - margen + dy;
            Path s = new Path();
            s.addRoundRect(new RectF(510, y, 1410, y + 110), 55, 55, Path.Direction.CW);
            cristal(c, s);
            aro(c, s, ac);
            altavoz(c, 582, y + 55, 1.3f);
            barra(c, 650, y + 49, 1240, y + 61, 6, alfa(CL, 40));
            if (valor > 0) barra(c, 650, y + 49, 650 + 5.9f * valor, y + 61, 6, ac);
            texto(c, String.valueOf(valor), 1325, y + 72, 50, CL);
        }

        @Override protected void onDraw(Canvas c) {
            if (!visible) return;
            cargarFoto();
            ac = tac != 0 ? tac : Color.HSVToColor(new float[]{tono, .62f, 1f});
            CL = ttexto != 0 ? ttexto : CL0;
            N = tfondo != 0 ? tfondo : N0;
            int[] pos = new int[2];
            getLocationOnScreen(pos);
            c.save();
            c.translate(-pos[0], -pos[1]);
            if (lado.equals("Arriba") || lado.equals("Abajo")) {
                tumbada(c);
                c.restore();
                return;
            }
            if (espejo()) { c.translate(1920, 0); c.scale(-1, 1); }
            if (union.equals("Sombra")) {
                relleno(Color.WHITE);
                p.setShader(new LinearGradient(1650, 0, 1920, 0, Color.argb(0, 0, 0, 0), Color.argb(215, 0, 0, 0), Shader.TileMode.CLAMP));
                c.drawRect(1650, 0, 1920, 1080, p);
            }
            if (union.equals("Neón")) {
                int[] anchos = {46, 26, 14, 7}, alfas = {28, 50, 95, 255};
                for (int i = 0; i < 4; i++) {
                    relleno(Color.WHITE);
                    int col = alfa(ac, alfas[i]);
                    p.setShader(new LinearGradient(0, 40, 0, 1040, new int[]{alfa(ac, 0), col, col, alfa(ac, 0)}, new float[]{0, .2f, .8f, 1}, Shader.TileMode.CLAMP));
                    c.drawRect(1920 - anchos[i], 40, 1920, 1040, p);
                }
                relleno(Color.WHITE);
                p.setShader(new LinearGradient(0, 120, 0, 960, new int[]{0x00ffffff, 0xddffffff, 0xddffffff, 0x00ffffff}, new float[]{0, .25f, .75f, 1}, Shader.TileMode.CLAMP));
                c.drawRect(1917, 120, 1920, 960, p);
            }
            if (union.equals("Escarcha")) {
                relleno(Color.WHITE);
                p.setShader(new LinearGradient(1790, 0, 1920, 0, 0x00dff0ff, 0x99dff0ff, Shader.TileMode.CLAMP));
                c.drawRect(1790, 0, 1920, 1080, p);
                java.util.Random az = new java.util.Random(7);
                for (int i = 0; i < 170; i++) {
                    float d = az.nextFloat();
                    float x = 1920 - d * d * 210, y = az.nextFloat() * 1080, r = 1.5f + az.nextFloat() * 4.5f * (1 - d);
                    relleno(Color.argb((int) (90 + 150 * (1 - d)), 235, 246, 255));
                    c.drawCircle(x, y, r, p);
                }
            }
            if (union.equals("Resplandor")) {
                relleno(Color.WHITE);
                p.setShader(new LinearGradient(1840, 0, 1920, 0, alfa(ac, 0), alfa(ac, 190), Shader.TileMode.CLAMP));
                c.drawRect(1840, 70, 1920, 1010, p);
                p.setShader(new LinearGradient(0, 70, 0, 1010, new int[]{alfa(ac, 0), alfa(ac, 255), alfa(ac, 255), alfa(ac, 0)}, new float[]{0, .25f, .75f, 1}, Shader.TileMode.CLAMP));
                c.drawRect(1913, 70, 1920, 1010, p);
            }
            c.translate(-margen, dy);
            String n = String.valueOf(valor);
            float k = valor / 100f;
            switch (estilo) {
                case "Marea": {
                    Path s = pestana(1770, 250, 580, 64);
                    cristal(c, s);
                    float y = 806 - 556 * k;
                    Path ola = new Path();
                    ola.moveTo(1770, y);
                    double t = System.currentTimeMillis() / 450.0;
                    for (int i = 0; i <= 150; i += 10) ola.lineTo(1770 + i, y + (float) Math.sin(i / 22.0 + t) * 8);
                    ola.lineTo(1920, 880); ola.lineTo(1770, 880); ola.close();
                    c.save(); c.clipPath(s);
                    relleno(Color.WHITE);
                    p.setShader(new LinearGradient(0, y, 0, 830, ac, Color.rgb(26, 60, 150), Shader.TileMode.CLAMP));
                    c.drawPath(ola, p);
                    c.restore();
                    aro(c, s, ac);
                    centrar(c);
                    altavoz(c, 1845, 314, 1.25f);
                    texto(c, n, 1845, 794, 48, CL);
                    postInvalidateDelayed(40);
                    break;
                }
                case "Ecualizador": {
                    caja(c, 1768, 240, 600, 38);
                    for (int i = 0; i < 18; i++) {
                        boolean on = i < Math.round(k * 18);
                        float w = 50 + i * 3.4f, y = 716 - i * 22;
                        barra(c, 1844 - w / 2, y, 1844 + w / 2, y + 13, 6.5f,
                            on ? Color.HSVToColor(new float[]{(tono + i * 4) % 360, .62f, 1f}) : alfa(CL, 26));
                    }
                    altavoz(c, 1844, 296, 1.2f);
                    texto(c, n, 1844, 810, 46, CL);
                    break;
                }
                case "Cortina": {
                    // Sin cantos: se funde hacia la izquierda, arriba y abajo. Opaca solo donde esta la de Xiaomi.
                    int capa = c.saveLayer(1400, 0, 1920, 1080, null);
                    relleno(Color.WHITE);
                    p.setShader(new LinearGradient(1400, 0, 1920, 0,
                        new int[]{alfa(cortina(), 0), alfa(cortina(), 0x70), alfa(cortina(), 0xd8), alfa(cortina(), 0xff), alfa(cortina(), 0xff)},
                        new float[]{0f, .42f, .68f, .755f, 1f}, Shader.TileMode.CLAMP));
                    c.drawRect(1400, 0, 1920, 1080, p);
                    relleno(Color.WHITE);
                    p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
                    p.setShader(new LinearGradient(0, 0, 0, 1080,
                        new int[]{0x00000000, 0xff000000, 0xff000000, 0x00000000},
                        new float[]{.02f, .245f, .755f, .98f}, Shader.TileMode.CLAMP));
                    c.drawRect(1400, 0, 1920, 1080, p);
                    p.setXfermode(null);
                    c.restoreToCount(capa);
                    barra(c, 1843, 330, 1847, 730, 2, alfa(CL, 40));
                    barra(c, 1836, 730 - 400 * k, 1854, 730, 9, alfa(ac, 55));
                    barra(c, 1841, 730 - 400 * k, 1849, 730, 4, ac);
                    altavoz(c, 1845, 296, 1.15f);
                    relleno(CL);
                    p.setTypeface(Typeface.create("sans-serif-thin", Typeface.NORMAL));
                    p.setTextSize(190); p.setTextAlign(Paint.Align.CENTER);
                    dibuja(c, n, 1640, 590);
                    texto(c, "V O L U M E N", 1640, 650, 28, alfa(CL, 150));
                    break;
                }
                case "Tarjeta": {
                    caja(c, 1640, 246, 588, 44);
                    altavoz(c, 1780, 326, 1.6f);
                    texto(c, n, 1780, 500, 150, CL);
                    texto(c, "Volumen", 1780, 555, 26, alfa(CL, 165));
                    barra(c, 1682, 648, 1878, 660, 6, alfa(CL, 34));
                    if (valor > 0) barra(c, 1682, 648, 1682 + 196 * k, 660, 6, ac);
                    break;
                }
                case "Aurora": {
                    caja(c, 1782, 250, 580, 69);
                    float y = 780 - 480 * k;
                    barra(c, 1836, 300, 1864, 780, 14, alfa(CL, 20));
                    if (valor > 0) {
                        relleno(Color.WHITE);
                        p.setShader(new LinearGradient(0, y, 0, y + 480, new int[]{Color.rgb(95, 224, 176), Color.rgb(94, 162, 255), Color.rgb(183, 140, 255)}, null, Shader.TileMode.CLAMP));
                        c.drawRoundRect(new RectF(1836, y, 1864, 780), 14, 14, p);
                    }
                    float cy = Math.min(y, 750);
                    relleno(alfa(CL, 50)); c.drawCircle(1850, cy, 40, p);
                    relleno(Color.WHITE); c.drawCircle(1850, cy, 31, p);
                    texto(c, n, 1850, cy + 10, 28, N);
                    break;
                }
                case "Gota": {
                    Path s = new Path();
                    if (union.equals("Redonda") || margen > 0) s = pestana(1762, 230, 620, 70);
                    else {
                    s.moveTo(1920, 150);
                    s.cubicTo(1920, 255, 1762, 195, 1762, 335);
                    s.lineTo(1762, 745);
                    s.cubicTo(1762, 885, 1920, 825, 1920, 930);
                    s.close();
                    }
                    cristal(c, s);
                    aro(c, s, ac);
                    centrar(c);
                    altavoz(c, 1842, 330, 1.25f);
                    barra(c, 1836, 392, 1848, 692, 6, alfa(CL, 30));
                    float y = 692 - 300 * k;
                    if (valor > 0) barra(c, 1836, y, 1848, 692, 6, ac);
                    relleno(alfa(ac, 60)); c.drawCircle(1842, y, 34, p);
                    relleno(Color.WHITE); c.drawCircle(1842, y, 21, p);
                    texto(c, n, 1842, 768, 46, CL);
                    break;
                }
                case "Luna": {
                    caja(c, 1726, 240, 600, 76);
                    int[][] est = {{1770, 470}, {1876, 520}, {1800, 590}, {1860, 640}, {1762, 690}, {1888, 420}, {1826, 530}};
                    for (int i = 0; i < est.length; i++) {
                        relleno(alfa(CL, i < k * est.length ? 210 : 40));
                        c.drawCircle(est[i][0], est[i][1], 3.5f + i % 3, p);
                    }
                    float cx = 1823, cy = 352, r = 68;
                    relleno(alfa(CL, 28)); c.drawCircle(cx, cy, r, p);
                    if (valor > 0) {
                        Path luz = new Path();
                        luz.addCircle(cx, cy, r, Path.Direction.CW);
                        Path sombra = new Path();
                        sombra.addCircle(cx - 2.15f * r * k, cy, r, Path.Direction.CW);
                        luz.op(sombra, Path.Op.DIFFERENCE);
                        relleno(ttexto != 0 ? CL : Color.rgb(240, 246, 255)); c.drawPath(luz, p);
                    }
                    texto(c, n, 1823, 796, 64, CL);
                    break;
                }
                case "VHS": {
                    Path s = pestana(1748, 246, 588, 20);
                    relleno(tfondo != 0 ? N : Color.rgb(5, 7, 12)); c.drawPath(s, p);
                    aro(c, s, tac != 0 ? ac : Color.rgb(110, 255, 150));
                    centrar(c);
                    int verde = tac != 0 ? ac : Color.rgb(110, 255, 150);
                    Typeface mono = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD);
                    relleno(verde); p.setTypeface(mono); p.setTextSize(44); p.setTextAlign(Paint.Align.CENTER);
                    dibuja(c, mudo ? "MUTE" : "VOL", 1834, 318);
                    for (int i = 0; i < 16; i++) {
                        boolean on = i < Math.round(k * 16);
                        barra(c, 1784, 702 - i * 22, 1884, 716 - i * 22, 1, on ? verde : alfa(verde, 28));
                    }
                    relleno(verde); p.setTypeface(mono); p.setTextSize(58); p.setTextAlign(Paint.Align.CENTER);
                    dibuja(c, (valor < 10 ? "0" : "") + n, 1834, 796);
                    break;
                }
                default: { // Arco
                    Path s = new Path();
                    s.addCircle(1920, 540, 310, Path.Direction.CW);
                    if (margen == 0 && (union.equals("Amplia") || union.equals("Chaflán"))) {
                        boolean recto = union.equals("Chaflán");
                        float e = recto ? 385 : 430;
                        Path f = new Path();
                        f.moveTo(1920, 540 - e);
                        if (recto) f.lineTo(1735, 291); else f.quadTo(1920, 215, 1735, 291);
                        f.lineTo(1920, 400); f.close();
                        f.moveTo(1920, 540 + e);
                        if (recto) f.lineTo(1735, 789); else f.quadTo(1920, 865, 1735, 789);
                        f.lineTo(1920, 680); f.close();
                        s.op(f, Path.Op.UNION);
                    }
                    if (margen == 0 && union.equals("Fundida")) {
                        Path f = new Path();
                        f.moveTo(1920, 170); f.quadTo(1920, 236, 1835, 246); f.lineTo(1920, 300); f.close();
                        f.moveTo(1920, 910); f.quadTo(1920, 844, 1835, 834); f.lineTo(1920, 780); f.close();
                        s.op(f, Path.Op.UNION);
                    }
                    if (margen > 0) { // separada del borde: pieza suelta, sin puntas de union
                        Path corte = new Path();
                        corte.addRect(0, 0, 1910, 1080, Path.Direction.CW);
                        s.op(corte, Path.Op.INTERSECT);
                    }
                    cristal(c, s);
                    aro(c, s, ac);
                    RectF o = new RectF(1670, 290, 2170, 790);
                    trazo(alfa(CL, 32), 12);
                    c.drawArc(o, 118, 124, false, p);
                    if (valor > 0) {
                        trazo(alfa(ac, 55), 28); c.drawArc(o, 118, 124 * k, false, p);
                        trazo(ac, 12); c.drawArc(o, 118, 124 * k, false, p);
                    }
                    double g = Math.toRadians(118 + 124 * k);
                    relleno(Color.WHITE);
                    c.drawCircle(1920 + 250 * (float) Math.cos(g), 540 + 250 * (float) Math.sin(g), 21, p);
                    altavoz(c, 1800, 452, 1.3f);
                    relleno(CL);
                    p.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
                    p.setTextSize(104); p.setTextAlign(Paint.Align.CENTER);
                    dibuja(c, n, 1800, 572);
                }
            }
            c.restore();
            if (union.equals("Redonda")) postInvalidateDelayed(30);
        }
    }
}
