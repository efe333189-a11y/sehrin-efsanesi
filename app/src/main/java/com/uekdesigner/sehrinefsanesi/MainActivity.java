package com.uekdesigner.sehrinefsanesi;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.DisplayCutout;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.ConsumeParams;
import com.android.billingclient.api.PendingPurchasesParams;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.PurchasesUpdatedListener;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.android.billingclient.api.QueryPurchasesParams;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Şehrin Efsanesi · UEK Designer
 * Oyun assets/index.html içinde; bu sınıf onu tam ekran WebView'da açar ve
 * oyuna "UEK" adında bir köprü verir: sürüm, Google Play satın alma, e-posta, bağlantı açma.
 */
public class MainActivity extends Activity implements PurchasesUpdatedListener {

    private WebView web;
    private FrameLayout kok;
    private final Handler ui = new Handler(Looper.getMainLooper());

    // ---- Google Play Faturalandırma ----
    private BillingClient fatura;
    private boolean faturaHazir = false, faturaBaglaniyor = false;
    private final List<Runnable> bekleyen = new ArrayList<>();
    private final Map<String, ProductDetails> urunler = new HashMap<>();

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle durum) {
        super.onCreate(durum);
        Window w = getWindow();
        w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams lp = w.getAttributes();
            lp.layoutInDisplayCutoutMode = Build.VERSION.SDK_INT >= 30 ? 3 /* ALWAYS */ : 1 /* SHORT_EDGES */;
            w.setAttributes(lp);
        }
        if (Build.VERSION.SDK_INT >= 30) Yeni.kenardanKenara(w);

        kok = new FrameLayout(this);
        kok.setBackgroundColor(Color.BLACK);
        web = new WebView(this);
        web.setBackgroundColor(Color.BLACK);
        kok.addView(web, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(kok);

        // Çentik / kamera deliği: oyun alanı bu boşlukların dışında kalsın (tuşlar çentiğin altına girmesin)
        kok.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets ins) {
                int[] p = new int[4];
                if (Build.VERSION.SDK_INT >= 30) p = Yeni.centik(ins);
                else if (Build.VERSION.SDK_INT >= 28) p = Eski28.centik(ins);
                v.setPadding(p[0], p[1], p[2], p[3]);
                return ins;
            }
        });
        tamEkran();

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(true);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        s.setTextZoom(100); // telefonun yazı boyutu ayarı oyunun düzenini bozmasın
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        web.setVerticalScrollBarEnabled(false);
        web.setHorizontalScrollBarEnabled(false);
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        web.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        web.addJavascriptInterface(new Kopru(), "UEK");
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @SuppressWarnings("deprecation")
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, String url) {
                return disariAc(url);
            }

            @TargetApi(24)
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                return disariAc(r.getUrl().toString());
            }
        });

        if (durum != null) web.restoreState(durum);
        if (web.getUrl() == null) web.loadUrl("file:///android_asset/index.html");

        if (Build.VERSION.SDK_INT >= 33) Yeni33.geriKaydet(this);
    }

    // ---------- Tam ekran ----------
    private void tamEkran() {
        if (Build.VERSION.SDK_INT >= 30) {
            Yeni.cubuklariGizle(getWindow());
        } else {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean odak) {
        super.onWindowFocusChanged(odak);
        if (odak) tamEkran();
    }

    // ---------- Geri tuşu: önce oyundaki açık pencereyi kapatır, ana ekrandaysa oyunu arka plana alır ----------
    void geri() {
        if (web == null) {
            moveTaskToBack(true);
            return;
        }
        web.evaluateJavascript("(function(){try{return window.geriTus?geriTus():0}catch(e){return 0}})()",
                v -> {
                    if (!"1".equals(v)) moveTaskToBack(true);
                });
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() {
        geri();
    }

    // ---------- Yaşam döngüsü ----------
    @Override
    protected void onPause() {
        if (web != null) {
            web.evaluateJavascript("try{window.persist&&persist()}catch(e){}", null);
            web.onPause();
        }
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (web != null) web.onResume();
        tamEkran();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        if (web != null) web.saveState(out);
    }

    @Override
    protected void onDestroy() {
        if (fatura != null) fatura.endConnection();
        if (web != null) {
            web.removeJavascriptInterface("UEK");
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }

    // ---------- Yardımcılar ----------
    private boolean disariAc(String url) {
        if (url == null || url.startsWith("file:") || url.startsWith("about:") || url.startsWith("data:")) return false;
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (Exception e) {
            toast("Bağlantı açılamadı");
        }
        return true;
    }

    private void js(final String kod) {
        ui.post(() -> {
            if (web != null) web.evaluateJavascript(kod, null);
        });
    }

    private void toast(String m) {
        js("window.toast&&toast(" + JSONObject.quote(m) + ")");
    }

    private void iapHata(String m) {
        js("window.iapHata&&iapHata(" + JSONObject.quote(m) + ")");
    }

    private String surum() {
        try {
            PackageInfo p = getPackageManager().getPackageInfo(getPackageName(), 0);
            long kod = Build.VERSION.SDK_INT >= 28 ? p.getLongVersionCode() : p.versionCode;
            return p.versionName + " (" + kod + ")";
        } catch (Exception e) {
            return "6.2";
        }
    }

    // ---------- Google Play Faturalandırma ----------
    private void faturaHazirla(Runnable is) {
        if (fatura == null) {
            fatura = BillingClient.newBuilder(this)
                    .setListener(this)
                    .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
                    .build();
        }
        if (faturaHazir && fatura.isReady()) {
            is.run();
            return;
        }
        bekleyen.add(is);
        if (faturaBaglaniyor) return;
        faturaBaglaniyor = true;
        fatura.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingSetupFinished(BillingResult r) {
                ui.post(() -> {
                    faturaBaglaniyor = false;
                    faturaHazir = r.getResponseCode() == BillingClient.BillingResponseCode.OK;
                    List<Runnable> l = new ArrayList<>(bekleyen);
                    bekleyen.clear();
                    if (faturaHazir) {
                        for (Runnable x : l) x.run();
                    } else {
                        js("window.iapUrunler&&iapUrunler('[]'," + r.getResponseCode() + "," + JSONObject.quote(r.getDebugMessage()) + ")");
                    }
                });
            }

            @Override
            public void onBillingServiceDisconnected() {
                ui.post(() -> {
                    faturaHazir = false;
                    faturaBaglaniyor = false;
                });
            }
        });
    }

    private void urunleriSorgula(List<String> idler) {
        List<QueryProductDetailsParams.Product> liste = new ArrayList<>();
        for (String id : idler) {
            liste.add(QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(id)
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build());
        }
        if (liste.isEmpty()) return;
        fatura.queryProductDetailsAsync(
                QueryProductDetailsParams.newBuilder().setProductList(liste).build(),
                (sonuc, detay) -> {
                    JSONArray a = new JSONArray();
                    if (sonuc.getResponseCode() == BillingClient.BillingResponseCode.OK && detay != null) {
                        for (ProductDetails pd : detay.getProductDetailsList()) {
                            urunler.put(pd.getProductId(), pd);
                            try {
                                ProductDetails.OneTimePurchaseOfferDetails o = pd.getOneTimePurchaseOfferDetails();
                                JSONObject j = new JSONObject();
                                j.put("id", pd.getProductId());
                                j.put("fp", o != null ? o.getFormattedPrice() : "");
                                a.put(j);
                            } catch (Exception ignored) {
                            }
                        }
                    }
                    js("window.iapUrunler&&iapUrunler(" + JSONObject.quote(a.toString()) + "," + sonuc.getResponseCode() + "," + JSONObject.quote(sonuc.getDebugMessage()) + ")");
                });
    }

    private void satinAl(String id) {
        ProductDetails pd = urunler.get(id);
        if (pd == null) {
            iapHata("Ürün bulunamadı · mağazayı kapatıp tekrar aç");
            return;
        }
        BillingFlowParams p = BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(Collections.singletonList(
                        BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(pd).build()))
                .build();
        BillingResult r = fatura.launchBillingFlow(this, p);
        if (r.getResponseCode() != BillingClient.BillingResponseCode.OK) {
            iapHata("Satın alma başlatılamadı (" + r.getResponseCode() + ")");
        }
    }

    @Override
    public void onPurchasesUpdated(BillingResult r, List<Purchase> liste) {
        int k = r.getResponseCode();
        if (k == BillingClient.BillingResponseCode.OK && liste != null) {
            for (Purchase p : liste) isle(p);
        } else if (k == BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED) {
            faturaHazirla(this::senkron);
        } else if (k != BillingClient.BillingResponseCode.USER_CANCELED) {
            iapHata("Satın alma tamamlanamadı (" + k + ")");
        }
    }

    private void isle(Purchase p) {
        if (p.getPurchaseState() == Purchase.PurchaseState.PURCHASED) {
            for (String id : p.getProducts()) {
                js("window.iapTeslim&&iapTeslim(" + JSONObject.quote(id) + "," + JSONObject.quote(p.getPurchaseToken()) + ")");
            }
        } else if (p.getPurchaseState() == Purchase.PurchaseState.PENDING) {
            iapHata("Ödemen onay bekliyor · onaylanınca paran otomatik eklenecek");
        }
    }

    private void senkron() {
        fatura.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build(),
                (r, liste) -> {
                    if (r.getResponseCode() == BillingClient.BillingResponseCode.OK && liste != null) {
                        for (Purchase p : liste) isle(p);
                    }
                });
    }

    private void tuket(String jeton) {
        fatura.consumeAsync(ConsumeParams.newBuilder().setPurchaseToken(jeton).build(), (r, j) -> {
        });
    }

    // ---------- Oyuna açılan köprü (JavaScript: window.UEK) ----------
    private class Kopru {
        @JavascriptInterface
        public String surum() {
            return MainActivity.this.surum();
        }

        @JavascriptInterface
        public void iapList(String json) {
            final List<String> idler = new ArrayList<>();
            try {
                JSONArray a = new JSONArray(json);
                for (int i = 0; i < a.length(); i++) idler.add(a.getString(i));
            } catch (Exception ignored) {
            }
            ui.post(() -> faturaHazirla(() -> urunleriSorgula(idler)));
        }

        @JavascriptInterface
        public void iapBuy(final String id) {
            ui.post(() -> faturaHazirla(() -> satinAl(id)));
        }

        @JavascriptInterface
        public void iapConsume(final String jeton) {
            ui.post(() -> faturaHazirla(() -> tuket(jeton)));
        }

        @JavascriptInterface
        public void iapSync() {
            ui.post(() -> faturaHazirla(MainActivity.this::senkron));
        }

        @JavascriptInterface
        public void mail(final String kime, final String konu, final String metin) {
            ui.post(() -> {
                try {
                    Uri u = Uri.parse("mailto:" + kime + "?subject=" + Uri.encode(konu) + "&body=" + Uri.encode(metin));
                    Intent i = new Intent(Intent.ACTION_SENDTO, u);
                    i.putExtra(Intent.EXTRA_EMAIL, new String[]{kime});
                    i.putExtra(Intent.EXTRA_SUBJECT, konu);
                    i.putExtra(Intent.EXTRA_TEXT, metin);
                    startActivity(Intent.createChooser(i, "Şikayeti gönder"));
                } catch (Exception e) {
                    toast("📧 E-posta uygulaması bulunamadı · " + kime);
                }
            });
        }

        // Ekran yönü: "dik" (giriş ekranı) ya da "yatay" (oyun)
        @JavascriptInterface
        public void yon(final String y) {
            ui.post(() -> MainActivity.this.setRequestedOrientation("dik".equals(y)
                    ? ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
                    : ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE));
        }

        @JavascriptInterface
        public void ac(final String url) {
            ui.post(() -> disariAc(url));
        }
    }

    // ---------- Sürüme özel kodlar (eski telefonlarda yüklenmesinler diye ayrı sınıflarda) ----------
    @TargetApi(30)
    private static class Yeni {
        static void kenardanKenara(Window w) {
            w.setDecorFitsSystemWindows(false);
        }

        static void cubuklariGizle(Window w) {
            WindowInsetsController c = w.getInsetsController();
            if (c != null) {
                c.hide(WindowInsets.Type.systemBars());
                c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        }

        static int[] centik(WindowInsets ins) {
            android.graphics.Insets c = ins.getInsets(WindowInsets.Type.displayCutout());
            return new int[]{c.left, c.top, c.right, c.bottom};
        }
    }

    @TargetApi(28)
    private static class Eski28 {
        static int[] centik(WindowInsets ins) {
            DisplayCutout c = ins.getDisplayCutout();
            if (c == null) return new int[4];
            return new int[]{c.getSafeInsetLeft(), c.getSafeInsetTop(), c.getSafeInsetRight(), c.getSafeInsetBottom()};
        }
    }

    @TargetApi(33)
    private static class Yeni33 {
        static void geriKaydet(final MainActivity a) {
            a.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                    new OnBackInvokedCallback() {
                        @Override
                        public void onBackInvoked() {
                            a.geri();
                        }
                    });
        }
    }
}
