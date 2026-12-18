package org.aureolaos.launcher;

import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;

/** Pantalla de carga: el logo apagado y dos luces, una recorre la aureola y otra la A. */
class Carga extends View {
    private static final long MINIMO_MS = 1500, MAXIMO_MS = 12000;
    // Medidas sobre assets/logo/cinta.png (641 x 558)
    private static final float ANCHO = 641, ALTO = 558, CX = 317, CY = 278, RX = 313, RY = 98, GIRO = -20.3f;
    private final Paint apagado = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint relleno = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint luz = new Paint(Paint.ANTI_ALIAS_FLAG), tapa = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path aro = new Path(), delante = new Path(), letra = new Path(), tramo = new Path();
    private final Bitmap logo;
    private final long desde = SystemClock.uptimeMillis();
    private boolean interfaz, fondo, fuera;

    Carga(Context c) {
        super(c);
        setBackgroundResource(c.getResources().getIdentifier("arranque", "drawable", c.getPackageName()));
        Bitmap b = null;
        try (java.io.InputStream in = c.getAssets().open("logo/cinta.png")) { b = BitmapFactory.decodeStream(in); }
        catch (java.io.IOException ex) { android.util.Log.w("Aureola", "logo", ex); }
        logo = b;
        ColorMatrix gris = new ColorMatrix(), oscuro = new ColorMatrix();
        gris.setSaturation(.55f);
        oscuro.setScale(.45f, .45f, .45f, 1);
        gris.postConcat(oscuro);
        apagado.setColorFilter(new ColorMatrixColorFilter(gris));
        relleno.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        for (Paint p : new Paint[]{luz, tapa}) { p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND); }
        tapa.setStrokeCap(Paint.Cap.BUTT);
        tapa.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));

        Matrix giro = new Matrix();
        giro.setRotate(GIRO, CX, CY);
        RectF ovalo = new RectF(CX - RX, CY - RY, CX + RX, CY + RY);
        aro.addOval(ovalo, Path.Direction.CW);
        aro.transform(giro);
        delante.addArc(ovalo, 0, 180);
        delante.transform(giro);
        letra.moveTo(318, 40);
        letra.cubicTo(338, 40, 350, 52, 358, 70);
        letra.lineTo(528, 468);
        letra.cubicTo(545, 508, 525, 535, 495, 527);
        letra.cubicTo(470, 520, 390, 425, 325, 420);
        letra.cubicTo(262, 420, 185, 520, 145, 527);
        letra.cubicTo(110, 532, 92, 508, 108, 468);
        letra.lineTo(278, 70);
        letra.cubicTo(286, 50, 298, 40, 318, 40);
        letra.close();
        postDelayed(this::quitar, MAXIMO_MS);
    }

    void interfazLista() { interfaz = true; probar(); }
    void fondoListo() { fondo = true; probar(); }

    private void probar() {
        if (interfaz && fondo) postDelayed(this::quitar, Math.max(0, MINIMO_MS - (SystemClock.uptimeMillis() - desde)));
    }

    private void quitar() {
        if (fuera) return;
        fuera = true;
        animate().alpha(0f).setDuration(450).withEndAction(() -> {
            if (getParent() != null) ((ViewGroup) getParent()).removeView(this);
        });
    }

    /** Luz con estela: tres tramos que comparten cabeza, sobre un camino cerrado. */
    private void estela(Canvas c, PathMeasure m, float cabeza, float[] largos) {
        float total = m.getLength();
        int[] alfa = {90, 153, 255};
        for (int i = 0; i < 3; i++) {
            float fin = (cabeza % 1f) * total, ini = fin - largos[i] * total;
            luz.setAlpha(alfa[i]);
            tramo.reset();
            if (ini < 0) { m.getSegment(total + ini, total, tramo, true); c.drawPath(tramo, luz); tramo.reset(); ini = 0; }
            m.getSegment(ini, fin, tramo, true);
            c.drawPath(tramo, luz);
        }
    }

    @Override protected void onDraw(Canvas c) {
        if (logo == null) return;
        long t = SystemClock.uptimeMillis() - desde;
        float escala = getHeight() * .42f / ALTO;
        c.save();
        c.translate((getWidth() - ANCHO * escala) / 2, (getHeight() - ALTO * escala) / 2);
        c.scale(escala, escala);
        RectF todo = new RectF(0, 0, ANCHO, ALTO);
        c.drawBitmap(logo, null, todo, apagado);

        // Aureola: la tapa la A donde pasa por encima (mitad de arriba)
        c.saveLayer(todo, null);
        luz.setStrokeWidth(78);
        estela(c, new PathMeasure(aro, false), t / 1900f + .5f, new float[]{.5f, .32f, .14f});
        c.save();
        c.rotate(GIRO, CX, CY);
        c.clipRect(CX - RX + 60, CY - RY - 80, CX + RX - 60, CY - 20);
        c.rotate(-GIRO, CX, CY);
        tapa.setStrokeWidth(66);
        c.drawPath(letra, tapa);
        c.restore();
        c.drawBitmap(logo, null, todo, relleno);
        c.restore();

        // La A: la tapa la aureola donde pasa por delante (mitad de abajo)
        c.saveLayer(todo, null);
        luz.setStrokeWidth(66);
        estela(c, new PathMeasure(letra, false), t / 2600f + .5f, new float[]{.36f, .23f, .1f});
        tapa.setStrokeWidth(72);
        c.drawPath(delante, tapa);
        c.drawBitmap(logo, null, todo, relleno);
        c.restore();

        c.restore();
        postInvalidateDelayed(33);
    }
}
