package org.aureolaos.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;

/** "Probar ahora" desde ajustes: el mismo salvapantallas, se cierra con cualquier boton. */
public class Prueba extends Activity {
    private Escena escena;
    // El OK que abre esta pantalla se suelta ya dentro de ella: solo cuenta una pulsacion empezada aqui.
    private boolean pulsado;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        escena = new Escena(this);
        setContentView(escena.vista);
    }

    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        if (e.getAction() == KeyEvent.ACTION_DOWN && e.getRepeatCount() == 0) pulsado = true;
        else if (e.getAction() == KeyEvent.ACTION_UP && pulsado) finish();
        return true;
    }

    @Override protected void onPause() { super.onPause(); finish(); }

    @Override protected void onDestroy() {
        if (escena != null) { escena.cerrar(); escena = null; }
        super.onDestroy();
    }
}
