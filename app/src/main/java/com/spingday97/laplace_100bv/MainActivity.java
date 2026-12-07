package com.spingday97.laplace_100bv;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends Activity implements AssistantSheet.Host {
    private static final String HOME_URL = "https://" + "laplace.live/100bv";
    private WebView webView;
    private TextView fab, autoPill;
    private SharedPreferences prefs;
    private boolean autoOpen = false;
    private boolean fastMode = false;
    private boolean muted = false;
    private boolean skipPopup = true;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable autoOpenTask = new Runnable() {
        @Override
        public void run() {
            if (!autoOpen || webView == null) return;
            String js = "(() => {"
                + "for (const b of document.querySelectorAll('button')) {"
                + "  const t = (b.innerText || '').trim();"
                + "  if (t === '我知道了' || t === '关闭' || t.includes('再开')) { b.click(); return; }"
                + "}"
                + "const pack = document.querySelector('[data-pack], [class*=pack], [aria-label*=卡包]');"
                + "if (pack) pack.click();"
                + "})();";
            webView.evaluateJavascript(js, null);
            handler.postDelayed(this, fastMode ? 450 : 1200);
        }
    };

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); try {
        prefs = getSharedPreferences("laplace_prefs", MODE_PRIVATE);
        muted = prefs.getBoolean("muted", false);
        skipPopup = prefs.getBoolean("skipPopup", true);
        fastMode = prefs.getBoolean("fastMode", false);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        final FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#0F111A"));

        webView = new WebView(this);
        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setDatabaseEnabled(true);
        ws.setMediaPlaybackRequiresUserGesture(false);
        ws.setUseWideViewPort(true);
        ws.setLoadWithOverviewMode(true);
        webView.setBackgroundColor(Color.parseColor("#0F111A"));
        webView.addJavascriptInterface(new Bridge(), "AndroidBridge");
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                applyPageHelpers();
            }
        });
        root.addView(webView, new FrameLayout.LayoutParams(-1, -1));

        autoPill = createAutoPill();
        FrameLayout.LayoutParams aplp = new FrameLayout.LayoutParams(-2, -2);
        aplp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        aplp.topMargin = dp(40);
        root.addView(autoPill, aplp);

        fab = createEdgeHandle(root);
        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(-2, -2);
        flp.gravity = Gravity.END | Gravity.CENTER_VERTICAL;
        root.addView(fab, flp);

        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int top = Build.VERSION.SDK_INT >= 30 ? insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()).top : insets.getSystemWindowInsetTop();
            int bottom = Build.VERSION.SDK_INT >= 30 ? insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()).bottom : insets.getSystemWindowInsetBottom();
            webView.setPadding(0, top, 0, bottom);
            FrameLayout.LayoutParams p = (FrameLayout.LayoutParams) autoPill.getLayoutParams();
            if (p.topMargin != top + dp(8)) { p.topMargin = top + dp(8);
            autoPill.setLayoutParams(p); }
            return Build.VERSION.SDK_INT >= 30 ? WindowInsets.CONSUMED : insets.consumeSystemWindowInsets();
        });

        setContentView(root); setupImmersiveBars(root);
        webView.loadUrl(HOME_URL); } catch (Throwable t) { TextView err = new TextView(this); err.setBackgroundColor(0xFF0F111A); err.setTextColor(Color.WHITE); err.setPadding(dp(16), dp(48), dp(16), dp(16)); err.setTextSize(12f); err.setText(android.util.Log.getStackTraceString(t)); setContentView(err); }
    }

    private void setupImmersiveBars(final View root) {
        final Window w = getWindow();
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(Color.parseColor("#0F111A"));
        if (Build.VERSION.SDK_INT >= 28) { WindowManager.LayoutParams lp = w.getAttributes(); lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES; w.setAttributes(lp); } if (Build.VERSION.SDK_INT >= 30) {
            w.setDecorFitsSystemWindows(false);
            root.post(() -> { try { WindowInsetsController ctrl = w.getInsetsController();
            if (ctrl != null) ctrl.setSystemBarsAppearance(0, WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS); } catch (Throwable ignored) {} });
        } else {
            w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        }
    }

    private TextView createAutoPill() {
        TextView tv = new TextView(this);
        tv.setText("⚡ 自动拆包中 · 点击停止");
        tv.setTextColor(Color.WHITE); tv.setTextSize(11.5f);
        tv.setPadding(dp(12), dp(5), dp(12), dp(5));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#CCFB7299")); bg.setCornerRadius(dp(16));
        tv.setBackground(bg); tv.setVisibility(View.GONE);
        tv.setOnClickListener(v -> setAutoOpen(false, fastMode));
        return tv;
    }

    private TextView createEdgeHandle(final View root) {
        final TextView btn = new TextView(this);
        btn.setText("✨"); btn.setTextColor(Color.WHITE); btn.setTextSize(16);
        btn.setPadding(dp(12), dp(14), dp(12), dp(14));
        btn.setAlpha(0.76f);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#D9151824")); bg.setCornerRadius(dp(20));
        bg.setStroke(2, Color.parseColor("#AAFB7299"));
        btn.setBackground(bg); btn.setElevation(12f);
        btn.setOnTouchListener(new View.OnTouchListener() {
            float dX, dY, sX, sY;
            boolean moved = false;
            @Override
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        v.setAlpha(1f);
                        dX = v.getX() - e.getRawX(); dY = v.getY() - e.getRawY();
                        sX = e.getRawX(); sY = e.getRawY(); moved = false; return true;
                    case MotionEvent.ACTION_MOVE:
                        if (Math.abs(e.getRawX() - sX) > 10 || Math.abs(e.getRawY() - sY) > 10) moved = true;
                        v.setX(e.getRawX() + dX); v.setY(e.getRawY() + dY); return true;
                    case MotionEvent.ACTION_UP:
                        if (!moved) openAssistantSheet();
                        else {
                            float rw = root.getWidth();
                            float tx = (v.getX() + v.getWidth() / 2f < rw / 2f) ? 0f : (rw - v.getWidth());
                            v.animate().x(tx).setDuration(200).start();
                        }
                        v.postDelayed(() -> v.setAlpha(0.76f), 1500);
                        return true;
                }
                return false;
            }
        });
        return btn;
    }

    private void applyPageHelpers() {
        if (muted) webView.evaluateJavascript("document.querySelectorAll('audio,video').forEach(m => m.muted = true);", null);
        if (!skipPopup) return;
        String js = "(() => { let n=0; const t=setInterval(()=>{ n++; for(const b of document.querySelectorAll('button')){ const s=(b.innerText||'').trim(); if(s==='我知道了'||s==='关闭'){ b.click(); clearInterval(t); return; } } if(n>12) clearInterval(t); }, 500); })();";
        webView.evaluateJavascript(js, null);
    }

    private void openAssistantSheet() {
        String js = "(async () => {\n" +
        "  try {\n" +
        "    const raw = localStorage.getItem('laplace:100bv:v1');\n" +
        "    const data = raw ? JSON.parse(raw) : {};\n" +
        "    const inv = data.inventory || {};\n" +
        "    let packs = 0;\n" +
        "    for (const k in inv) packs += (Number(inv[k]) || 0);\n" +
        "    const chests = Number(data.chests || 0);\n" +
        "    if (!window.__lpCatalog) {\n" +
        "      const map = {};\n" +
        "      try {\n" +
        "        const scripts = Array.from(document.querySelectorAll('script[src*=\"/_next/static/chunks/\"]'));\n" +
        "        const urls = scripts.map(s => s.src).filter(u => u && u.startsWith(location.origin));\n" +
        "        await Promise.all(urls.map(async u => {\n" +
        "          try {\n" +
        "            const txt = await (await fetch(u)).text();\n" +
        "            const re = /([\"'])([a-zA-Z][a-zA-Z0-9_-]*:\\d+)\\1[\\s\\S]{0,160}?([\"'])([^\"'\\n]{1,30}包[^\"'\\n]{0,16})\\3|([\"'])([^\"'\\n]{1,30}包[^\"'\\n]{0,16})\\5[\\s\\S]{0,160}?([\"'])([a-zA-Z][a-zA-Z0-9_-]*:\\d+)\\7/g;\n" +
        "            let m;\n" +
        "            while ((m = re.exec(txt)) !== null) {\n" +
        "              const id = m[2] || m[8];\n" +
        "              const name = (m[4] || m[6] || '').trim();\n" +
        "              if (id && name && /[\\u4e00-\\u9fa5]/.test(name) && !map[id]) map[id] = name;\n" +
        "            }\n" +
        "          } catch (_) {}\n" +
        "        }));\n" +
        "      } catch (_) {}\n" +
        "      window.__lpCatalog = Object.keys(map).map(id => ({ id, name: map[id] }));\n" +
        "    }\n" +
        "    const nameMap = {};\n" +
        "    for (const it of (window.__lpCatalog || [])) nameMap[it.id] = it.name;\n" +
        "    const seen = new Set();\n" +
        "    const allIds = [];\n" +
        "    for (const it of (window.__lpCatalog || [])) {\n" +
        "      if (it.id && !seen.has(it.id)) { seen.add(it.id); allIds.push(it.id); }\n" +
        "    }\n" +
        "    for (const k of Object.keys(inv)) {\n" +
        "      if (k && !seen.has(k)) { seen.add(k); allIds.push(k); }\n" +
        "    }\n" +
        "    const catalog = allIds.map(id => {\n" +
        "      const cnt = Number(inv[id] || 0);\n" +
        "      const nm = nameMap[id];\n" +
        "      return { id, label: nm ? (nm + ' (' + id + ') · 库存 ' + cnt) : (id + ' · 库存 ' + cnt) };\n" +
        "    });\n" +
        "    AndroidBridge.onSheetData(JSON.stringify({ packs, chests, hasSave: !!raw, catalog }));\n" +
        "  } catch (e) {\n" +
        "    AndroidBridge.onSheetData(JSON.stringify({ packs: 0, chests: 0, hasSave: false, catalog: [] }));\n" +
        "  }\n" +
        "})();";
        webView.evaluateJavascript(js, null);
    }

    @Override
    public void addPacks(int count, String mode) {
        String js = "(async () => {"
            + "try {"
            + "  const key = 'laplace:100bv:v1';"
            + "  const raw = localStorage.getItem(key);"
            + "  if (!raw) { AndroidBridge.toast('请先进入游戏加载存档后再试'); return; }"
            + "  const data = JSON.parse(raw);"
            + "  data.inventory = data.inventory || {};"
            + "  const pool = ['basic:1', 'goldReal:1', ...Object.keys(data.inventory)];"
            + "  const unique = [...new Set(pool)];"
            + "  const n = " + count + ";"
            + "  const mode = '" + mode + "';"
            + "  if (mode === 'real') { let realId = localStorage.getItem('laplace_real_pack_id'); if (!realId) { realId = Object.keys(data.inventory).find(k => /real/i.test(k) && !/gold/i.test(k)); } if (!realId) { const scripts = Array.from(document.scripts).filter(s => s.src && s.src.includes('/_next/static/chunks/') && s.src.startsWith(location.origin)); for (const s of scripts) { try { const txt = await fetch(s.src).then(r => r.text()); let idx = 0; while ((idx = txt.indexOf('真实主播包', idx)) !== -1) { const pre = txt.slice(Math.max(0, idx - 2), idx); if (pre !== '黄金') { const win = txt.slice(Math.max(0, idx - 240), idx + 240); const matches = win.match(/[a-zA-Z][a-zA-Z0-9_-]*:\\d+/g) || []; const found = matches.find(m => m !== 'basic:1' && !/gold/i.test(m)); if (found) { realId = found; localStorage.setItem('laplace_real_pack_id', realId); break; } } idx += 5; } if (realId) break; } catch (_) {} } } if (!realId) realId = 'real:1'; data.inventory[realId] = (data.inventory[realId] || 0) + n; localStorage.setItem(key, JSON.stringify(data)); AndroidBridge.toast('已添加真实主播包 (' + realId + ') ×' + n); setTimeout(() => location.reload(), 300); return; } const added = {};"
            + "  for (let i = 0; i < n; i++) {"
            + "    const pid = mode === 'basic' ? 'basic:1' : (mode === 'gold' ? 'goldReal:1' : (Math.random() < 0.72 ? 'basic:1' : unique[Math.floor(Math.random() * unique.length)]));"
            + "    data.inventory[pid] = (data.inventory[pid] || 0) + 1;"
            + "    added[pid] = (added[pid] || 0) + 1;"
            + "  }"
            + "  let extra = '';"
            + "  if (mode === 'mix' && Math.random() < 0.5) { const c = 1 + Math.floor(Math.random() * 3); data.chests = (data.chests || 0) + c; extra = ' + 宝箱×' + c; }"
            + "  localStorage.setItem(key, JSON.stringify(data));"
            + "  AndroidBridge.toast('已添加: ' + Object.entries(added).map(e => e[0] + '×' + e[1]).join(', ') + extra);"
            + "  setTimeout(() => location.reload(), 300);"
            + "} catch (e) { AndroidBridge.toast('添加失败: ' + e); }"
            + "})();";
        webView.evaluateJavascript(js, null);
    }

    @Override
    public void addSpecificPack(String packId, int count) {
        String qId = JSONObject.quote(packId);
        String js = "(() => {\n" +
        "  try {\n" +
        "    const pid = " + qId + ";\n" +
        "    const n = " + count + ";\n" +
        "    const raw = localStorage.getItem('laplace:100bv:v1');\n" +
        "    if (!raw) { AndroidBridge.toast('请先进入游戏加载存档后再试'); return; }\n" +
        "    const data = JSON.parse(raw);\n" +
        "    data.inventory = data.inventory || {};\n" +
        "    data.inventory[pid] = (Number(data.inventory[pid]) || 0) + n;\n" +
        "    localStorage.setItem('laplace:100bv:v1', JSON.stringify(data));\n" +
        "    AndroidBridge.toast('已添加 ' + pid + ' ×' + n);\n" +
        "    setTimeout(() => location.reload(), 300);\n" +
        "  } catch (e) { AndroidBridge.toast('添加失败: ' + e); }\n" +
        "})();";
        webView.evaluateJavascript(js, null);
    }

    @Override
    public void setAutoOpen(boolean enabled, boolean fast) {
        autoOpen = enabled; fastMode = fast;
        prefs.edit().putBoolean("fastMode", fast).apply();
        handler.removeCallbacks(autoOpenTask);
        autoPill.setVisibility(autoOpen ? View.VISIBLE : View.GONE);
        if (autoOpen) handler.post(autoOpenTask);
        Toast.makeText(this, autoOpen ? (fastMode ? "已开启极速自动拆包" : "已开启标准自动拆包") : "已停止自动拆包", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void setMuted(boolean m) {
        muted = m; prefs.edit().putBoolean("muted", m).apply();
        webView.evaluateJavascript("document.querySelectorAll('audio,video').forEach(x => x.muted = " + m + ");", null);
        Toast.makeText(this, m ? "已静音" : "已取消静音", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void setAutoSkipPopup(boolean enabled) {
        skipPopup = enabled; prefs.edit().putBoolean("skipPopup", enabled).apply();
        Toast.makeText(this, enabled ? "已开启自动屏蔽开屏弹窗" : "已关闭自动屏蔽弹窗", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void saveSnapshot(int slot) {
        webView.evaluateJavascript("localStorage.getItem('laplace:100bv:v1') || ''", val -> {
            if (val != null && val.length() > 4) {
                String ts = new SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(new Date());
                getSharedPreferences("laplace_snapshots", MODE_PRIVATE).edit().putString("slot_data_" + slot, val).putString("slot_ts_" + slot, ts).apply();
                Toast.makeText(this, "已保存到快照槽位 " + (slot + 1), Toast.LENGTH_SHORT).show();
            } else Toast.makeText(this, "当前无存档可保存", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public void restoreSnapshot(int slot) {
        String val = getSharedPreferences("laplace_snapshots", MODE_PRIVATE).getString("slot_data_" + slot, "");
        if (val.length() > 4) {
            String js = "(() => { try { let d = JSON.parse(" + val + "); if (typeof d === 'string') d = JSON.parse(d); localStorage.setItem('laplace:100bv:v1', JSON.stringify(d)); location.reload(); } catch(e) { AndroidBridge.toast('快照恢复失败'); } })();";
            webView.evaluateJavascript(js, null);
        } else Toast.makeText(this, "该槽位为空", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void exportSave() {
        webView.evaluateJavascript("localStorage.getItem('laplace:100bv:v1') || ''", val -> {
            if (val != null && val.length() > 4) {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                cm.setPrimaryClip(ClipData.newPlainText("100bv_save", val));
                Toast.makeText(this, "已导出存档到剪贴板", Toast.LENGTH_SHORT).show();
            } else Toast.makeText(this, "未找到存档数据", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public void importSave() {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip().getItemCount() > 0) {
            String clip = String.valueOf(cm.getPrimaryClip().getItemAt(0).getText());
            String js = "(() => { try { let d = JSON.parse(" + clip + "); if (typeof d === 'string') d = JSON.parse(d); localStorage.setItem('laplace:100bv:v1', JSON.stringify(d)); location.reload(); } catch(e) { AndroidBridge.toast('剪贴板存档无效'); } })();";
            webView.evaluateJavascript(js, null);
        }
    }

    @Override public void reloadPage() { webView.reload(); }
    @Override public void goHome() { webView.loadUrl(HOME_URL); }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }

    private class Bridge {
        @JavascriptInterface
        public void toast(String msg) { handler.post(() -> Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show()); }
        @JavascriptInterface
        public void onSheetData(String jsonStr) {
            handler.post(() -> {
                int packs = 0, chests = 0;
                boolean hasSave = false;
                List<String> packIds = new ArrayList<>();
                List<String> packLabels = new ArrayList<>();
                try {
                    JSONObject obj = new JSONObject(jsonStr);
                    packs = obj.optInt("packs", 0);
                    chests = obj.optInt("chests", 0);
                    hasSave = obj.optBoolean("hasSave", false);
                    JSONArray cat = obj.optJSONArray("catalog");
                    if (cat != null) {
                        for (int i = 0; i < cat.length(); i++) {
                            JSONObject item = cat.optJSONObject(i);
                            if (item != null) {
                                String id = item.optString("id", "");
                                String label = item.optString("label", id);
                                if (!id.isEmpty()) {
                                    packIds.add(id);
                                    packLabels.add(label);
                                }
                            }
                        }
                    }
                } catch (Exception ignored) {}
                AssistantSheet.show(MainActivity.this, MainActivity.this, packs, chests, hasSave, autoOpen, fastMode, muted, skipPopup, packIds, packLabels);
            });
        }
    }
}
