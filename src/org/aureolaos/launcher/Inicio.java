package org.aureolaos.launcher;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Base64;
import android.view.KeyEvent;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebResourceRequest;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.List;

public class Inicio extends Activity {
    private WebView web;
    private Fondo gl;
    private Carga carga;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        WebView.setWebContentsDebuggingEnabled(false);
        web = new WebView(this);
        web.setBackgroundColor(Color.TRANSPARENT);
        gl = new Fondo(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        web.setWebViewClient(new WebViewClient() {
            // Solo sus propias páginas (hace falta para recargar al cambiar de idioma)
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                return !r.getUrl().toString().startsWith("file:///android_asset/");
            }
        });
        web.addJavascriptInterface(new Puente(), "Tele");
        android.widget.FrameLayout capas = new android.widget.FrameLayout(this);
        capas.addView(gl);
        capas.addView(web);
        carga = new Carga(this);
        capas.addView(carga);
        gl.alPintar = () -> runOnUiThread(carga::fondoListo);
        setContentView(capas);
        web.loadUrl("file:///android_asset/index.html");
        web.requestFocus();

        // Al poner o quitar un USB hay que volver a leer las fotos: sin esto el fondo se queda parado.
        android.content.IntentFilter discos = new android.content.IntentFilter(Intent.ACTION_MEDIA_MOUNTED);
        discos.addAction(Intent.ACTION_MEDIA_UNMOUNTED);
        discos.addAction(Intent.ACTION_MEDIA_EJECT);
        discos.addAction(Intent.ACTION_MEDIA_BAD_REMOVAL);
        discos.addAction(Intent.ACTION_MEDIA_REMOVED);
        discos.addDataScheme("file");
        registerReceiver(cambioDisco, discos);
    }

    private final android.content.BroadcastReceiver cambioDisco = new android.content.BroadcastReceiver() {
        @Override public void onReceive(android.content.Context c, Intent i) {
            // Un momento de margen: el aviso puede llegar antes de que la carpeta desaparezca.
            web.postDelayed(() -> js("window.alPermiso&&alPermiso()"), 1500);
        }
    };

    @Override protected void onDestroy() {
        unregisterReceiver(cambioDisco);
        super.onDestroy();
    }

    private void js(String code) { web.evaluateJavascript(code, null); }

    /** Fotos y copia de seguridad necesitan el almacenamiento: se pide al usarlos, no al arrancar. */
    private void pidePermiso() {
        runOnUiThread(() -> {
            if (checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE) != android.content.pm.PackageManager.PERMISSION_GRANTED)
                requestPermissions(new String[]{android.Manifest.permission.READ_EXTERNAL_STORAGE,
                        android.Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
        });
    }

    @Override public void onRequestPermissionsResult(int codigo, String[] permisos, int[] concedido) {
        js("window.alPermiso&&alPermiso()");
    }

    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); js("window.alInicio&&alInicio()"); }
    @Override protected void onResume() { super.onResume(); gl.onResume(); web.onResume(); js("window.alVolver&&alVolver()"); }
    @Override protected void onPause() { super.onPause(); gl.onPause(); web.onPause(); }

    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.KEYCODE_BACK) {
            if (e.getAction() == KeyEvent.ACTION_UP) js("window.atras&&atras()");
            return true;
        }
        return super.dispatchKeyEvent(e);
    }

    class Puente {
        /** La interfaz ya esta pintada. Sin fotos de fondo no hay que esperar a ninguna. */
        @JavascriptInterface public void listo(final boolean hayFondos) {
            runOnUiThread(() -> { if (!hayFondos) carga.fondoListo(); carga.interfazLista(); });
        }

        @JavascriptInterface public String fondos() { return Fondo.lista(Inicio.this); }

        /** Tono (0-359) del color con mas presencia en el fondo, ponderado por saturacion. */
        @JavascriptInterface public int tono(String nombre) {
            if (nombre == null || nombre.contains("/")) return 212;
            android.graphics.BitmapFactory.Options op = new android.graphics.BitmapFactory.Options();
            op.inSampleSize = 16;
            Bitmap bm = Fondo.leer(Inicio.this, nombre, op);
            if (bm == null) return 212;
            double[] peso = new double[36];
            float[] hsv = new float[3];
            for (int y = 0; y < bm.getHeight(); y++) for (int x = 0; x < bm.getWidth(); x++) {
                Color.colorToHSV(bm.getPixel(x, y), hsv);
                if (hsv[1] < .18f || hsv[2] < .15f) continue;
                peso[((int) hsv[0] / 10) % 36] += hsv[1] * hsv[1] * hsv[2];
            }
            bm.recycle();
            int mejor = -1; double max = 1;
            for (int i = 0; i < 36; i++) {
                double v = peso[i] + .5 * (peso[(i + 35) % 36] + peso[(i + 1) % 36]);
                if (v > max) { max = v; mejor = i; }
            }
            return mejor < 0 ? 212 : mejor * 10 + 5;
        }

        /** Barato: cambia solo si se instala, quita o actualiza una app. */
        @JavascriptInterface public void fondo(String n) {
            gl.poner(n);
            Volumen.prefs(Inicio.this).edit().putString("fondo", n).apply();
        }
        @JavascriptInterface public void nieve(int nivel) { gl.nevar(nivel); }

        @JavascriptInterface public String firmaApps() {
            StringBuilder sb = new StringBuilder();
            PackageManager pm = getPackageManager();
            for (ResolveInfo r : pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER), 0)) try {
                sb.append(r.activityInfo.packageName).append('@').append(pm.getPackageInfo(r.activityInfo.packageName, 0).lastUpdateTime).append(';');
            } catch (Exception ex) { }
            return sb.toString();
        }

        @JavascriptInterface public String apps() {
            long t0 = android.os.SystemClock.elapsedRealtime();
            File cache = new File(getCacheDir(), "apps.cache");
            String firma = firmaApps();
            try {
                String c = new String(java.nio.file.Files.readAllBytes(cache.toPath()), "UTF-8");
                int corte = c.indexOf('\n');
                if (corte > 0 && c.substring(0, corte).equals(firma)) {
                    String json = c.substring(corte + 1);
                    new JSONArray(json);
                    android.util.Log.i("Aureola OS", "apps de cache en " + (android.os.SystemClock.elapsedRealtime() - t0) + " ms");
                    return json;
                }
            } catch (Exception ex) { }
            JSONArray out = new JSONArray();
            PackageManager pm = getPackageManager();
            Intent q = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
            List<ResolveInfo> l = pm.queryIntentActivities(q, 0);
            for (ResolveInfo r : l) try {
                if (r.activityInfo.packageName.equals(getPackageName())) continue;
                Drawable d = r.activityInfo.loadBanner(pm);
                boolean banner = d != null;
                if (d == null) d = r.loadIcon(pm);
                int w = banner ? 320 : 144, h = banner ? 180 : 144;
                Bitmap bm = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
                d.setBounds(0, 0, w, h);
                d.draw(new Canvas(bm));
                ByteArrayOutputStream o = new ByteArrayOutputStream();
                bm.compress(Bitmap.CompressFormat.PNG, 100, o);
                bm.recycle();
                out.put(new JSONObject()
                    .put("id", r.activityInfo.packageName + "/" + r.activityInfo.name)
                    .put("nombre", r.loadLabel(pm).toString())
                    .put("banner", banner)
                    .put("img", "data:image/png;base64," + Base64.encodeToString(o.toByteArray(), Base64.NO_WRAP)));
            } catch (Exception ex) { }
            String json = out.toString();
            try (java.io.FileOutputStream o = new java.io.FileOutputStream(cache)) {
                o.write((firma + "\n" + json).getBytes("UTF-8"));
            } catch (Exception ex) { }
            android.util.Log.i("Aureola OS", "apps generadas en " + (android.os.SystemClock.elapsedRealtime() - t0) + " ms");
            return json;
        }

        @JavascriptInterface public boolean abrir(String id) {
            try {
                ComponentName c = ComponentName.unflattenFromString(id);
                startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
                    .setComponent(c).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED));
                return true;
            } catch (Exception ex) { return false; }
        }

        private File copia() { return new File("/sdcard/Download/aureola-ajustes.json"); }

        @JavascriptInterface public boolean guardarCopia(String json) {
            pidePermiso();
            try (java.io.FileOutputStream o = new java.io.FileOutputStream(copia())) {
                o.write(json.getBytes("UTF-8"));
                return true;
            } catch (Exception ex) { return false; }
        }

        @JavascriptInterface public String leerCopia() {
            pidePermiso();
            try { return new String(java.nio.file.Files.readAllBytes(copia().toPath()), "UTF-8"); }
            catch (Exception ex) { return ""; }
        }

        /** Carpetas para elegir fotos. ruta "" = las unidades (memoria interna y USB). Solo dentro de /storage. */
        @JavascriptInterface public String carpetas(String ruta) {
            pidePermiso();
            JSONObject o = new JSONObject();
            try {
                File interna = android.os.Environment.getExternalStorageDirectory();
                JSONArray sub = new JSONArray();
                File d = ruta == null || ruta.isEmpty() ? null : new File(ruta).getCanonicalFile();
                if (d != null && !d.getPath().startsWith("/storage/")) d = null;
                if (d == null) {
                    sub.put(entrada(interna, "Memoria interna"));
                    File[] otras = new File("/storage").listFiles();
                    if (otras != null) for (File f : otras)
                        if (!f.getName().equals("emulated") && !f.getName().equals("self") && f.canRead()) sub.put(entrada(f, "USB " + f.getName()));
                } else {
                    File[] hijos = d.listFiles(f -> f.isDirectory() && !f.getName().startsWith("."));
                    if (hijos != null) {
                        java.util.Arrays.sort(hijos, (a, b) -> a.getName().compareToIgnoreCase(b.getName()));
                        for (File f : hijos) sub.put(entrada(f, f.getName()));
                    }
                    File padre = d.getParentFile();
                    boolean raiz = d.equals(interna.getCanonicalFile()) || "/storage".equals(padre.getPath());
                    o.put("ruta", d.getPath()).put("nombre", d.getName()).put("padre", raiz ? "" : padre.getPath()).put("fotos", fotos(d));
                }
                o.put("sub", sub);
            } catch (Exception ex) { android.util.Log.w("Aureola", "carpetas", ex); }
            return o.toString();
        }

        private int fotos(File d) {
            String[] fs = d.list();
            int n = 0;
            if (fs != null) for (String f : fs) if (Fondo.esFoto(f)) n++;
            return n;
        }

        private JSONObject entrada(File f, String nombre) throws org.json.JSONException {
            return new JSONObject().put("ruta", f.getPath()).put("nombre", nombre).put("fotos", fotos(f));
        }

        /** "" vuelve a la carpeta por defecto. */
        @JavascriptInterface public void ponerCarpeta(String ruta) {
            android.content.SharedPreferences.Editor e = getSharedPreferences("aureola", MODE_PRIVATE).edit();
            if (ruta == null || ruta.isEmpty()) e.remove("carpeta");
            else if (ruta.startsWith("/storage/") && !ruta.contains("..")) e.putString("carpeta", ruta);
            e.apply();
        }

        /** Abre el teclado de la tele sobre el campo de texto enfocado. */
        @JavascriptInterface public void teclado() {
            web.post(() -> {
                web.requestFocus();
                ((android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE))
                    .showSoftInput(web, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
            });
        }

        @JavascriptInterface public void probarSalva() {
            startActivity(new Intent(Inicio.this, Prueba.class));
        }

        @JavascriptInterface public int minutosSalva() {
            return Settings.System.getInt(getContentResolver(), Settings.System.SCREEN_OFF_TIMEOUT, 300000) / 60000;
        }

        @JavascriptInterface public boolean ponerMinutosSalva(int min) {
            if (min != 2 && min != 5 && min != 10 && min != 15 && min != 30) return false;
            try { return Settings.System.putInt(getContentResolver(), Settings.System.SCREEN_OFF_TIMEOUT, min * 60000); }
            catch (Exception ex) { return false; }
        }

        @JavascriptInterface public String centro() {
            JSONObject o = new JSONObject();
            try {
                android.media.AudioManager au = (android.media.AudioManager) getSystemService(AUDIO_SERVICE);
                o.put("vol", au.getStreamVolume(android.media.AudioManager.STREAM_MUSIC));
                o.put("volMax", au.getStreamMaxVolume(android.media.AudioManager.STREAM_MUSIC));
                android.net.ConnectivityManager cm = (android.net.ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
                android.net.Network red = cm.getActiveNetwork();
                android.net.NetworkCapabilities nc = red == null ? null : cm.getNetworkCapabilities(red);
                String tipo = "Sin red";
                String ip = "";
                if (nc != null) {
                    tipo = nc.hasTransport(android.net.NetworkCapabilities.TRANSPORT_ETHERNET) ? "Cable"
                         : nc.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI) ? "Wifi" : "Otra";
                    android.net.LinkProperties lp = cm.getLinkProperties(red);
                    if (lp != null) for (android.net.LinkAddress la : lp.getLinkAddresses())
                        if (la.getAddress() instanceof java.net.Inet4Address) { ip = la.getAddress().getHostAddress(); break; }
                }
                o.put("red", tipo).put("ip", ip);
                o.put("internet", nc != null && nc.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_VALIDATED));
                android.os.StatFs fs = new android.os.StatFs("/data");
                o.put("discoTotal", fs.getTotalBytes()).put("discoLibre", fs.getAvailableBytes());
                android.app.ActivityManager.MemoryInfo mi = new android.app.ActivityManager.MemoryInfo();
                ((android.app.ActivityManager) getSystemService(ACTIVITY_SERVICE)).getMemoryInfo(mi);
                o.put("ramTotal", mi.totalMem).put("ramLibre", mi.availMem);
                o.put("modelo", android.os.Build.MODEL).put("android", android.os.Build.VERSION.RELEASE);
                o.put("min", android.os.SystemClock.elapsedRealtime() / 60000);
                JSONArray apps = new JSONArray();
                PackageManager pm = getPackageManager();
                for (ResolveInfo r : pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER), 0)) {
                    if (r.activityInfo.packageName.equals(getPackageName())) continue;
                    apps.put(new JSONObject().put("id", r.activityInfo.packageName + "/" + r.activityInfo.name).put("nombre", r.loadLabel(pm).toString()));
                }
                o.put("apps", apps);
                JSONArray ent = new JSONArray();
                android.media.tv.TvInputManager tm = (android.media.tv.TvInputManager) getSystemService(TV_INPUT_SERVICE);
                if (tm != null) {
                    java.util.List<android.media.tv.TvInputInfo> lista = new java.util.ArrayList<>(tm.getTvInputList());
                    lista.sort((x, y) -> x.getId().compareTo(y.getId()));
                    for (android.media.tv.TvInputInfo ti : lista)
                        if (ti.isPassthroughInput())
                            ent.put(new JSONObject().put("id", ti.getId()).put("nombre", String.valueOf(ti.loadLabel(Inicio.this))));
                }
                ent.put(new JSONObject().put("id", "tdt").put("nombre", "TDT"));
                o.put("entradas", ent);
            } catch (Exception ex) { android.util.Log.w("Aureola OS", "centro", ex); }
            return o.toString();
        }

        @JavascriptInterface public void volumen(int v) {
            android.media.AudioManager au = (android.media.AudioManager) getSystemService(AUDIO_SERVICE);
            int max = au.getStreamMaxVolume(android.media.AudioManager.STREAM_MUSIC);
            au.setStreamVolume(android.media.AudioManager.STREAM_MUSIC, Math.max(0, Math.min(max, v)), 0);
        }

        @JavascriptInterface public boolean abrirSistema(String clave) {
            Intent i;
            switch (String.valueOf(clave)) {
                case "imagen": i = new Intent("com.mitv.settings.PICTURE_SETTINGS"); break;
                case "temporizador": i = new Intent().setComponent(new ComponentName("com.android.tv.settings", "com.android.tv.settings.partnercustomizer.timer.TimerActivity")); break;
                case "red": i = new Intent(Settings.ACTION_WIFI_SETTINGS); break;
                case "almacenamiento": i = new Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS); break;
                case "bluetooth": i = new Intent("com.google.android.intent.action.CONNECT_INPUT"); break;
                case "android": i = new Intent(Settings.ACTION_SETTINGS); break;
                default: return false;
            }
            try { startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK)); return true; }
            catch (Exception ex) { return false; }
        }

        @JavascriptInterface public boolean entrada(String id) {
            try {
                Intent i;
                if ("tdt".equals(id)) i = getPackageManager().getLeanbackLaunchIntentForPackage("com.mediatek.wwtv.tvcenter");
                else {
                    android.media.tv.TvInputManager tm = (android.media.tv.TvInputManager) getSystemService(TV_INPUT_SERVICE);
                    android.media.tv.TvInputInfo ti = tm.getTvInputInfo(id);
                    if (ti == null || !ti.isPassthroughInput()) return false;
                    i = new Intent(Intent.ACTION_VIEW, android.media.tv.TvContract.buildChannelUriForPassthroughInput(id));
                }
                startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                return true;
            } catch (Exception ex) { return false; }
        }

        @JavascriptInterface public void infoApp(String id) {
            ComponentName c = ComponentName.unflattenFromString(String.valueOf(id));
            if (c == null) return;
            startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                android.net.Uri.fromParts("package", c.getPackageName(), null)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        }

        @JavascriptInterface public boolean volumenPropio() {
            return Volumen.prefs(Inicio.this).getBoolean("activo", true);
        }

        @JavascriptInterface public void ponerVolumenPropio(boolean si) {
            Volumen.prefs(Inicio.this).edit().putBoolean("activo", si).apply();
        }

        @JavascriptInterface public String volCfg() {
            android.content.SharedPreferences p = Volumen.prefs(Inicio.this);
            try {
                return new JSONObject().put("estilo", p.getString("estilo", "Arco")).put("union", p.getString("union", "Fundida"))
                    .put("lado", p.getString("lado", "Derecha")).put("dy", p.getInt("dy", 0)).put("margen", p.getInt("margen", 0))
                    .put("estilos", new JSONArray(Volumen.ESTILOS)).put("uniones", new JSONArray(Volumen.UNIONES)).toString();
            } catch (Exception ex) { return "{}"; }
        }

        @JavascriptInterface public void ponerVol(String clave, String valor) {
            String[] validos = "estilo".equals(clave) ? Volumen.ESTILOS : "union".equals(clave) ? Volumen.UNIONES : new String[0];
            if (java.util.Arrays.asList(validos).contains(valor))
                Volumen.prefs(Inicio.this).edit().putString(clave, valor).apply();
        }

        @JavascriptInterface public void lado(String valor) {
            if (java.util.Arrays.asList("Derecha", "Izquierda", "Arriba", "Abajo").contains(valor))
                Volumen.prefs(Inicio.this).edit().putString("lado", valor).apply();
        }

        /** Subir/bajar la barra (dy) o separarla del borde (margen), en pasos. (0, 0) restablece. */
        @JavascriptInterface public void ajustarVolumen(int pasoY, int pasoMargen) {
            android.content.SharedPreferences p = Volumen.prefs(Inicio.this);
            boolean cero = pasoY == 0 && pasoMargen == 0;
            int dy = cero ? 0 : Math.max(-300, Math.min(300, p.getInt("dy", 0) + 20 * pasoY));
            int m = cero ? 0 : Math.max(0, Math.min(200, p.getInt("margen", 0) + 20 * pasoMargen));
            p.edit().putInt("dy", dy).putInt("margen", m).apply();
        }

        /** Colores del tema para la barra; "" vuelve a los de siempre. */
        @JavascriptInterface public void temaVolumen(String acento, String fondo, String texto) {
            android.content.SharedPreferences.Editor e = Volumen.prefs(Inicio.this).edit();
            String[] claves = {"tac", "tfondo", "ttexto"}, valores = {acento, fondo, texto};
            for (int i = 0; i < 3; i++)
                e.putInt(claves[i], valores[i] != null && valores[i].matches("#[0-9a-fA-F]{6}") ? Color.parseColor(valores[i]) : 0);
            e.apply();
        }

        @JavascriptInterface public boolean probarVolumen() { return Volumen.probar(); }

        @JavascriptInterface public void acento(int tono) {
            Volumen.prefs(Inicio.this).edit().putInt("tono", tono).apply();
        }

        @JavascriptInterface public String imagen() {
            JSONObject o = new JSONObject();
            try {
                for (String k : new String[]{"mode", "backlight", "contrast", "saturation", "sharpness", "color_temperature"})
                    o.put(k, Settings.Global.getInt(getContentResolver(), "picture_" + k, 0));
            } catch (Exception ex) { }
            return o.toString();
        }

        /** Unico uso de WRITE_SECURE_SETTINGS: lista cerrada de claves y rangos de imagen. */
        @JavascriptInterface public boolean ponerImagen(String clave, int v) {
            boolean ok;
            switch (String.valueOf(clave)) {
                case "mode": ok = v == 0 || v == 2 || v == 3 || v == 7 || v == 9; break;
                case "color_temperature": ok = v >= 1 && v <= 3; break;
                case "sharpness": ok = v >= 0 && v <= 20; break;
                case "backlight": case "contrast": case "saturation": ok = v >= 0 && v <= 100; break;
                default: ok = false;
            }
            if (!ok) return false;
            try { return Settings.Global.putInt(getContentResolver(), "picture_" + clave, v); }
            catch (Exception ex) { return false; }
        }

        @JavascriptInterface public void ajustesAndroid() {
            startActivity(new Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        }
    }
}
