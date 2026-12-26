package io.github.brun0carp.linkcraft;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.URL;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * LinkCraft para Android. El juego completo viaja dentro del APK y se sirve como si fuera su página web,
 * así funciona sin conexión y conserva los mundos. Con internet, busca una versión nueva y la deja lista
 * para la próxima vez que se abra.
 */
public class MainActivity extends Activity {
    static final String HOST = "brun0carp.github.io", PATH = "/minicraft/", BASE = "https://" + HOST + PATH;
    static final String CDN = "https://cdn.jsdelivr.net/npm/three@0.160.0/", THREE = CDN + "build/three.module.js";
    static final int REQ_OPEN = 1, REQ_SAVE = 2;
    static final int MIN_CHROME = 85;                 // versión mínima del motor web para el lenguaje que usa el juego

    FrameLayout root;
    WebView web;
    SharedPreferences prefs;
    ValueCallback<Uri[]> picker;
    String saveText;
    long lastBack;
    boolean ready, usingUpdate;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("app", MODE_PRIVATE);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams a = getWindow().getAttributes();
            a.layoutInDisplayCutoutMode = Build.VERSION.SDK_INT >= 30 ? WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS : WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(a);
        }
        root = new FrameLayout(this);
        setContentView(root);
        // el teclado no debe tapar el chat ni los cuadros de texto
        root.getViewTreeObserver().addOnGlobalLayoutListener(this::fitKeyboard);
        openGame();
        new Thread(this::checkUpdate, "version").start();
    }

    // ---------- Juego ----------
    void openGame() {
        ready = false;
        chooseVersion();
        try { web = new WebView(this); } catch (Throwable t) { oldEngine(); return; }      // sin WebView instalado
        web.setBackgroundColor(Color.TRANSPARENT);
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        web.setVerticalScrollBarEnabled(false);
        web.setHorizontalScrollBarEnabled(false);
        web.setHapticFeedbackEnabled(false);
        web.setOnLongClickListener(v -> !(v instanceof WebView) || ((WebView) v).getHitTestResult().getType() != WebView.HitTestResult.EDIT_TEXT_TYPE);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setTextZoom(100);                                                              // el tamaño de letra del sistema no desarma los menús
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);                   // servidores ws:// de la red local
        Matcher m = Pattern.compile("Chrome/(\\d+)").matcher(s.getUserAgentString());
        if (m.find() && Integer.parseInt(m.group(1)) < MIN_CHROME) { web.destroy(); web = null; oldEngine(); return; }
        web.addJavascriptInterface(new Bridge(), "LinkCraftApp");
        web.setWebViewClient(new Client());
        web.setWebChromeClient(new Chrome());
        root.addView(web, new FrameLayout.LayoutParams(-1, -1));
        web.requestFocus();
        web.loadUrl(BASE + invite(getIntent()));
    }

    /** Solo se aceptan los dos datos de una invitación; el resto del enlace se descarta. */
    static String invite(Intent i) {
        Uri u = i == null ? null : i.getData();
        if (u == null || !HOST.equals(u.getHost())) return "";
        String room = u.getQueryParameter("sala"), srv = u.getQueryParameter("srv");
        if (room == null) return "";
        return "?sala=" + Uri.encode(room) + (srv == null ? "" : "&srv=" + Uri.encode(srv));
    }

    @Override protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        String q = invite(i);
        if (web != null && !q.isEmpty()) { setIntent(i); web.loadUrl(BASE + q); }
    }

    /** El motor web del sistema es demasiado viejo: se explica y se ofrece actualizarlo. */
    void oldEngine() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER);
        l.setBackgroundColor(Color.rgb(16, 35, 74));
        int p = (int) (28 * getResources().getDisplayMetrics().density);
        l.setPadding(p, p, p, p);
        TextView t = new TextView(this);
        t.setText("LinkCraft necesita una versión más nueva de «Android System WebView».\n\nActualízala gratis desde Play Store y vuelve a abrir el juego.");
        t.setTextColor(Color.WHITE);
        t.setTextSize(18);
        t.setGravity(Gravity.CENTER);
        l.addView(t);
        Button b = new Button(this);
        b.setText("Actualizar WebView");
        b.setOnClickListener(v -> {
            String id = "com.google.android.webview";
            if (!open(Uri.parse("market://details?id=" + id))) open(Uri.parse("https://play.google.com/store/apps/details?id=" + id));
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.topMargin = p;
        l.addView(b, lp);
        root.removeAllViews();
        root.addView(l, new FrameLayout.LayoutParams(-1, -1));
    }

    boolean open(Uri u) {
        try { startActivity(new Intent(Intent.ACTION_VIEW, u).addCategory(Intent.CATEGORY_BROWSABLE)); return true; } catch (Exception e) { return false; }
    }

    class Client extends WebViewClient {
        @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) { return away(r.getUrl()); }
        @SuppressWarnings("deprecation") @Override public boolean shouldOverrideUrlLoading(WebView v, String url) { return away(Uri.parse(url)); }
        boolean away(Uri u) {                                                            // cualquier otra página se abre en el navegador
            if (HOST.equals(u.getHost()) && (PATH.equals(u.getPath()) || (PATH + "index.html").equals(u.getPath()))) return false;
            if ("https".equals(u.getScheme()) || "http".equals(u.getScheme())) open(u);
            return true;
        }
        @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
            try { return serve(r.getUrl()); } catch (IOException e) { return null; }
        }
        @Override public boolean onRenderProcessGone(WebView v, RenderProcessGoneDetail d) {      // si el sistema mata el motor web, se reabre en vez de cerrarse la app
            root.removeAllViews();
            if (web != null) { web.destroy(); web = null; }
            Toast.makeText(MainActivity.this, "El sistema se quedó sin memoria: LinkCraft se reinició. Prueba a bajar la calidad en Ajustes.", Toast.LENGTH_LONG).show();
            openGame();
            return true;
        }
    }

    class Chrome extends WebChromeClient {
        @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {      // importar mundos
            if (picker != null) picker.onReceiveValue(null);
            picker = cb;
            Intent i = new Intent(Intent.ACTION_GET_CONTENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
            try { startActivityForResult(Intent.createChooser(i, "Elige el archivo del mundo"), REQ_OPEN); }
            catch (ActivityNotFoundException e) { picker = null; note("No hay ninguna aplicación para elegir archivos"); return false; }
            return true;
        }
    }

    // ---------- Archivos que pide el juego ----------
    WebResourceResponse serve(Uri u) throws IOException {
        String url = u.toString(), path = u.getPath() == null ? "" : u.getPath();
        if (HOST.equals(u.getHost()) && path.startsWith(PATH)) {
            String f = path.substring(PATH.length());
            if (f.isEmpty() || f.equals("index.html")) return reply("text/html", page());
            if (f.startsWith("_app/fonts/") && !f.contains("..")) return reply("font/woff2", getAssets().open("fonts/" + f.substring(11)));
            return missing();
        }
        if (url.startsWith(CDN)) return reply("text/javascript", getAssets().open("lib/" + u.getLastPathSegment()));
        if ("fonts.googleapis.com".equals(u.getHost())) return reply("text/css", getAssets().open("fonts/fonts.css"));
        return null;
    }

    static WebResourceResponse reply(String type, InputStream in) {
        Map<String, String> h = new HashMap<>();
        h.put("Access-Control-Allow-Origin", "*");
        h.put("Cache-Control", "no-store");
        return new WebResourceResponse(type, type.startsWith("font") ? null : "utf-8", 200, "OK", h, in);
    }

    static WebResourceResponse missing() {
        return new WebResourceResponse("text/plain", "utf-8", 404, "Not Found", new HashMap<String, String>(), new ByteArrayInputStream(new byte[0]));
    }

    /** La página, con las librerías apuntando a su dirección completa: así no depende de «import maps», que faltan en motores viejos. */
    InputStream page() throws IOException {
        InputStream in = usingUpdate ? new FileInputStream(update()) : getAssets().open("index.html");
        String s = new String(readAll(in), "UTF-8");
        s = s.replace("from 'three';", "from '" + THREE + "';").replace("from 'three/addons/", "from '" + CDN + "examples/jsm/");
        return new ByteArrayInputStream(s.getBytes("UTF-8"));
    }

    static byte[] readAll(InputStream in) throws IOException {
        try {
            ByteArrayOutputStream o = new ByteArrayOutputStream(1 << 20);
            byte[] b = new byte[65536];
            for (int n; (n = in.read(b)) > 0; ) o.write(b, 0, n);
            return o.toByteArray();
        } finally { in.close(); }
    }

    // ---------- Versiones nuevas del juego ----------
    File update() { return new File(getFilesDir(), "juego.html"); }

    int appVersion() {
        try { PackageInfo i = getPackageManager().getPackageInfo(getPackageName(), 0); return i.versionCode; } catch (Exception e) { return 0; }
    }

    /** Usa la versión descargada salvo que el APK sea más nuevo o que esa versión no haya logrado arrancar dos veces. */
    void chooseVersion() {
        usingUpdate = false;
        if (!update().exists()) return;
        int fails = prefs.getInt("fallos", 0);
        if (prefs.getInt("app", 0) != appVersion() || fails >= 2) {
            update().delete();
            SharedPreferences.Editor e = prefs.edit().putInt("fallos", 0);
            if (fails >= 2) e.putString("mala", prefs.getString("etag", ""));
            e.remove("etag").commit();
            return;
        }
        prefs.edit().putInt("fallos", fails + 1).commit();
        usingUpdate = true;
    }

    void checkUpdate() {
        HttpURLConnection c = null;
        try {
            c = (HttpURLConnection) new URL(BASE + "index.html").openConnection();
            c.setConnectTimeout(10000);
            c.setReadTimeout(30000);
            c.setUseCaches(false);
            String tag = prefs.getString("etag", prefs.getString("mala", ""));
            if (!tag.isEmpty()) c.setRequestProperty("If-None-Match", tag);
            if (c.getResponseCode() != 200 || !HOST.equals(c.getURL().getHost())) return;
            byte[] b = readAll(c.getInputStream());
            String s = new String(b, "UTF-8"), etag = c.getHeaderField("ETag");
            if (etag == null) etag = "";
            if (b.length < 1000000 || !s.contains("\nboot();") || !s.trim().endsWith("</html>") || (!etag.isEmpty() && etag.equals(prefs.getString("mala", "")))) return;
            if (newer(version(s), version(new String(readAll(getAssets().open("index.html")), "UTF-8"))) < 0) return;      // nunca volver a una anterior
            byte[] cur = readAll(update().exists() ? new FileInputStream(update()) : getAssets().open("index.html"));
            if (java.util.Arrays.equals(cur, b)) { prefs.edit().putString("etag", etag).apply(); return; }
            File tmp = new File(getFilesDir(), "juego.tmp");
            FileOutputStream o = new FileOutputStream(tmp);
            try { o.write(b); o.getFD().sync(); } finally { o.close(); }
            if (!tmp.renameTo(update())) return;
            prefs.edit().putString("etag", etag).putInt("app", appVersion()).putInt("fallos", 0).commit();
            runOnUiThread(() -> js("window.LCUpdated && LCUpdated()", null));
        } catch (Exception ignored) {                                                    // sin internet: se juega con lo que hay
        } finally { if (c != null) c.disconnect(); }
    }

    static String version(String s) { Matcher m = Pattern.compile("GAME_VERSION = '([\\d.]+)'").matcher(s); return m.find() ? m.group(1) : "0"; }

    static int newer(String a, String b) {
        String[] x = a.split("\\."), y = b.split("\\.");
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            int d = (i < x.length ? Integer.parseInt(x[i]) : 0) - (i < y.length ? Integer.parseInt(y[i]) : 0);
            if (d != 0) return d;
        }
        return 0;
    }

    // ---------- Lo que el juego le pide a la app ----------
    class Bridge {
        /** Teléfonos y tabletas usan los controles táctiles aunque tengan un ratón o un lápiz conectado; Chromebooks y modo escritorio, no. */
        @JavascriptInterface public boolean touch() {
            boolean desk = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_TYPE_MASK) == Configuration.UI_MODE_TYPE_DESK;
            return getPackageManager().hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN) && !getPackageManager().hasSystemFeature("org.chromium.arc") && !desk;
        }
        @JavascriptInterface public void ready() { prefs.edit().putInt("fallos", 0).apply(); runOnUiThread(() -> { ready = true; immersive(); }); }
        @JavascriptInterface public boolean copy(String t) {
            if (t == null || t.length() > 200000) return false;                          // el portapapeles de Android no admite textos enormes
            try { ((ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("LinkCraft", t)); return true; } catch (Exception e) { return false; }
        }
        /** Dirección de este equipo en la red Wi-Fi o en su zona compartida: así dos jugadores cercanos se encuentran siempre. */
        @JavascriptInterface public String lan() {
            try {
                for (NetworkInterface n : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                    if (!n.isUp() || n.isLoopback() || !n.getName().matches("(wlan|ap|swlan|eth|softap).*")) continue;
                    for (InetAddress a : Collections.list(n.getInetAddresses())) if (a instanceof Inet4Address && a.isSiteLocalAddress()) return a.getHostAddress();
                }
            } catch (Exception ignored) { }
            return "";
        }
        /** Manda la invitación a una partida por la aplicación que elija el jugador. */
        @JavascriptInterface public void share(String text) {
            runOnUiThread(() -> { try { startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), "Invitar a un amigo")); } catch (ActivityNotFoundException e) { note("No hay ninguna aplicación para compartir"); } });
        }
        @JavascriptInterface public void saveFile(String name, String text) {
            if (Build.VERSION.SDK_INT >= 29 && toDownloads(name, text)) { runOnUiThread(() -> note("Guardado en Descargas: " + name)); return; }
            runOnUiThread(() -> {                                                        // Android 9 o anterior: se elige dónde guardarlo
                saveText = text;
                Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/json").putExtra(Intent.EXTRA_TITLE, name);
                try { startActivityForResult(i, REQ_SAVE); }
                catch (ActivityNotFoundException e) { saveText = null; note("No hay ninguna aplicación para guardar archivos"); }
            });
        }
    }

    /** Guarda en la carpeta Descargas, sin pedir permisos (Android 10 o superior). */
    boolean toDownloads(String name, String text) {
        Uri u = null;
        try {
            ContentValues v = new ContentValues();
            v.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
            v.put(MediaStore.MediaColumns.MIME_TYPE, "application/json");
            v.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
            u = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
            OutputStream o = u == null ? null : getContentResolver().openOutputStream(u);
            if (o == null) return false;
            try { o.write(text.getBytes("UTF-8")); } finally { o.close(); }
            return true;
        } catch (Exception e) {
            if (u != null) try { getContentResolver().delete(u, null, null); } catch (Exception ignored) { }
            return false;
        }
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        Uri u = res == RESULT_OK && data != null ? data.getData() : null;
        if (req == REQ_OPEN && picker != null) { picker.onReceiveValue(u == null ? null : new Uri[]{u}); picker = null; }
        if (req == REQ_SAVE) {
            String t = saveText;
            saveText = null;
            if (u == null || t == null) { note("No se guardó el archivo"); return; }
            new Thread(() -> {
                boolean ok = false;
                try { OutputStream o = getContentResolver().openOutputStream(u); if (o != null) { try { o.write(t.getBytes("UTF-8")); ok = true; } finally { o.close(); } } } catch (Exception ignored) { }
                String msg = ok ? "Archivo guardado" : "No se pudo guardar el archivo";
                runOnUiThread(() -> note(msg));
            }).start();
        }
    }

    void note(String t) { Toast.makeText(this, t, Toast.LENGTH_SHORT).show(); }
    void js(String code, ValueCallback<String> cb) { if (web != null) web.evaluateJavascript(code, cb); }

    // ---------- Pantalla, teclado y botón Atrás ----------
    void immersive() {
        View d = getWindow().getDecorView();
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController c = d.getWindowInsetsController();
            if (c != null) { c.hide(WindowInsets.Type.systemBars()); c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE); }
        } else oldImmersive(d);
    }

    @SuppressWarnings("deprecation") static void oldImmersive(View d) {
        d.setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }

    void fitKeyboard() {
        if (web == null) return;
        int over;
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsets w = root.getRootWindowInsets();
            over = w != null && w.isVisible(WindowInsets.Type.ime()) ? w.getInsets(WindowInsets.Type.ime()).bottom : 0;
        } else {
            Rect r = new Rect();
            root.getWindowVisibleDisplayFrame(r);
            int h = root.getRootView().getHeight();
            over = h - r.bottom > h * 0.18 ? Math.max(0, root.getHeight() - r.bottom) : 0;
        }
        FrameLayout.LayoutParams p = (FrameLayout.LayoutParams) web.getLayoutParams();
        if (p != null && p.bottomMargin != over) { p.bottomMargin = over; web.setLayoutParams(p); if (over == 0) immersive(); }
    }

    @Override public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); if (f) immersive(); }

    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.KEYCODE_BACK) {
            int src = e.getSource();
            if ((src & InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD || (src & InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK) return true;      // el botón B del mando ya lo lee el juego
        }
        return super.dispatchKeyEvent(e);
    }

    @SuppressWarnings("deprecation") @Override public void onBackPressed() {
        if (web == null) { super.onBackPressed(); return; }
        if (!ready) { exit(); return; }
        js("window.LCBack ? LCBack() : 'exit'", r -> { if ("\"exit\"".equals(r) || r == null || "null".equals(r)) exit(); });
    }

    void exit() {
        long t = System.currentTimeMillis();
        if (t - lastBack < 2500) finish(); else { lastBack = t; note("Pulsa Atrás otra vez para salir"); }
    }

    @Override protected void onPause() { super.onPause(); if (web != null) web.onPause(); }
    @Override protected void onResume() { super.onResume(); if (web != null) web.onResume(); immersive(); }
    @Override protected void onDestroy() { if (web != null) { root.removeView(web); web.destroy(); web = null; } super.onDestroy(); }
}
