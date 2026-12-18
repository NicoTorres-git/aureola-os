package org.aureolaos.launcher;

import android.service.dreams.DreamService;

public class Salvapantallas extends DreamService {
    private Escena escena;

    @Override public void onAttachedToWindow() {
        super.onAttachedToWindow();
        setInteractive(false);
        setFullscreen(true);
        setScreenBright(true);
        escena = new Escena(this);
        setContentView(escena.vista);
    }

    @Override public void onDetachedFromWindow() {
        if (escena != null) { escena.cerrar(); escena = null; }
        super.onDetachedFromWindow();
    }
}
