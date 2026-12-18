package org.aureolaos.launcher;

import android.content.Context;
import android.graphics.Color;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import org.json.JSONArray;
import java.io.File;

/** Contenido de un salvapantallas: fondo/nieve en OpenGL y textos en un WebView transparente. */
class Escena {
    final FrameLayout vista;
    private final Fondo gl;
    private final WebView web;

    Escena(Context c) {
        vista = new FrameLayout(c);
        gl = new Fondo(c);
        gl.conZoom();
        web = new WebView(c);
        web.setBackgroundColor(Color.TRANSPARENT);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) { return true; }
        });
        web.addJavascriptInterface(new Puente(), "S");
        web.setFocusable(false);
        vista.addView(gl);
        vista.addView(web);
        web.loadUrl("file:///android_asset/salva.html");
    }

    void cerrar() {
        gl.onPause();
        vista.removeAllViews();
        web.destroy();
    }

    class Puente {
        @JavascriptInterface public void fondo(String n) { gl.poner(n); }
        @JavascriptInterface public void nieve(int nivel) { gl.nevar(nivel); }
        @JavascriptInterface public String fondos() { return Fondo.lista(vista.getContext()); }
    }
}
