package com.spingday97.laplace_100bv;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;

public class AssistantSheet {
    public interface Host {
        void addPacks(int count, String mode);
        void setAutoOpen(boolean enabled, boolean fast);
        void setMuted(boolean muted);
        void setAutoSkipPopup(boolean enabled);
        void exportSave();
        void importSave();
        void saveSnapshot(int slot);
        void restoreSnapshot(int slot);
        void reloadPage();
        void goHome();
    }

    private static int dp(Context c, int v) { return Math.round(v * c.getResources().getDisplayMetrics().density); }

    private static GradientDrawable roundBox(int fill, int stroke, int rad) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill); d.setCornerRadius(rad);
        if (stroke != 0) d.setStroke(2, stroke);
        return d;
    }

    private static TextView pillBtn(Context c, String text, int fill, int stroke, int txtColor, View.OnClickListener onClick) {
        TextView tv = new TextView(c);
        tv.setText(text); tv.setTextColor(txtColor); tv.setTextSize(13);
        tv.setGravity(Gravity.CENTER); tv.setPadding(dp(c, 12), dp(c, 10), dp(c, 12), dp(c, 10));
        tv.setBackground(roundBox(fill, stroke, dp(c, 14)));
        tv.setOnClickListener(onClick);
        return tv;
    }

    public static void show(Context ctx, Host host, int packs, int chests, boolean hasSave, boolean autoOpen, boolean fastMode, boolean muted, boolean skipPopup) {
        Dialog dlg = new Dialog(ctx);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(ctx, 18), dp(ctx, 12), dp(ctx, 18), dp(ctx, 22));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#F0151824"));
        bg.setCornerRadii(new float[]{dp(ctx, 24), dp(ctx, 24), dp(ctx, 24), dp(ctx, 24), 0, 0, 0, 0});
        bg.setStroke(2, Color.parseColor("#44FB7299"));
        root.setBackground(bg);

        View handle = new View(ctx);
        handle.setBackground(roundBox(Color.parseColor("#55FFFFFF"), 0, dp(ctx, 3)));
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(dp(ctx, 40), dp(ctx, 4));
        hlp.gravity = Gravity.CENTER_HORIZONTAL; hlp.bottomMargin = dp(ctx, 12);
        root.addView(handle, hlp);

        LinearLayout header = new LinearLayout(ctx);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new TextView(ctx);
        title.setText("100B VTubers 助手 ★"); title.setTextColor(Color.WHITE); title.setTextSize(17);
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView badge = new TextView(ctx);
        badge.setText(hasSave ? "● 存档已同步" : "○ 等待加载");
        badge.setTextColor(hasSave ? Color.parseColor("#4ADE80") : Color.parseColor("#94A3B8"));
        badge.setTextSize(11); badge.setPadding(dp(ctx, 8), dp(ctx, 3), dp(ctx, 8), dp(ctx, 3));
        badge.setBackground(roundBox(Color.parseColor("#224ADE80"), Color.parseColor("#554ADE80"), dp(ctx, 10)));
        header.addView(badge);
        TextView close = new TextView(ctx);
        close.setText(" ✕ "); close.setTextColor(Color.parseColor("#CBD5E1")); close.setTextSize(16);
        close.setOnClickListener(v -> dlg.dismiss());
        header.addView(close);
        root.addView(header);

        TextView stats = new TextView(ctx);
        stats.setText("卡包库存: " + packs + "    |    宝箱: " + chests + "    |    自动拆包: " + (autoOpen ? (fastMode ? "极速" : "标准") : "关闭"));
        stats.setTextColor(Color.parseColor("#CBD5E1")); stats.setTextSize(12); stats.setGravity(Gravity.CENTER);
        stats.setPadding(0, dp(ctx, 10), 0, dp(ctx, 12));
        root.addView(stats);

        LinearLayout box1 = new LinearLayout(ctx);
        box1.setOrientation(LinearLayout.VERTICAL); box1.setPadding(dp(ctx, 12), dp(ctx, 12), dp(ctx, 12), dp(ctx, 12));
        box1.setBackground(roundBox(Color.parseColor("#1B1F30"), Color.parseColor("#44FB7299"), dp(ctx, 16)));
        LinearLayout rowMain = new LinearLayout(ctx);
        rowMain.addView(pillBtn(ctx, "🎲 随机添加 (10~25包)", Color.parseColor("#28FB7299"), Color.parseColor("#FB7299"), Color.WHITE, v -> {
            dlg.dismiss(); host.addPacks(10 + (int)(Math.random() * 16), "mix");
        }), new LinearLayout.LayoutParams(0, -2, 1.2f));
        View sp = new View(ctx); rowMain.addView(sp, new LinearLayout.LayoutParams(dp(ctx, 8), 1));
        rowMain.addView(pillBtn(ctx, "✏️ 自定义数量", Color.parseColor("#28F59E0B"), Color.parseColor("#F59E0B"), Color.parseColor("#FDE68A"), v -> {
            dlg.dismiss(); showCustomDialog(ctx, host);
        }), new LinearLayout.LayoutParams(0, -2, 1f));
        box1.addView(rowMain);

        LinearLayout rowQuick = new LinearLayout(ctx);
        LinearLayout.LayoutParams rqlp = new LinearLayout.LayoutParams(-1, -2); rqlp.topMargin = dp(ctx, 8);
        int[] counts = {10, 50, 100, 5};
        String[] labels = {"+10", "+50", "+100", "✨ 金包+5"};
        for (int i = 0; i < 4; i++) {
            final int cnt = counts[i]; final String mode = (i == 3) ? "gold" : "mix";
            int sc = (i == 3) ? Color.parseColor("#F59E0B") : Color.parseColor("#475569");
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, -2, 1f);
            if (i > 0) blp.leftMargin = dp(ctx, 6);
            rowQuick.addView(pillBtn(ctx, labels[i], Color.parseColor("#252A3E"), sc, Color.WHITE, v -> { dlg.dismiss(); host.addPacks(cnt, mode); }), blp);
        }
        box1.addView(rowQuick, rqlp);
        LinearLayout rowReal = new LinearLayout(ctx);
        LinearLayout.LayoutParams rrlp = new LinearLayout.LayoutParams(-1, -2); rrlp.topMargin = dp(ctx, 8);
        rowReal.addView(pillBtn(ctx, "🎬 真实主播包 +100", Color.parseColor("#1D4ED8"), Color.parseColor("#60A5FA"), Color.WHITE, v -> { dlg.dismiss(); host.addPacks(100, "real"); }), new LinearLayout.LayoutParams(-1, -2));
        box1.addView(rowReal, rrlp);
        root.addView(box1);

        LinearLayout box2 = new LinearLayout(ctx);
        box2.setOrientation(LinearLayout.VERTICAL); box2.setPadding(dp(ctx, 12), dp(ctx, 12), dp(ctx, 12), dp(ctx, 12));
        box2.setBackground(roundBox(Color.parseColor("#1B1F30"), Color.parseColor("#33FFFFFF"), dp(ctx, 16)));
        LinearLayout.LayoutParams b2lp = new LinearLayout.LayoutParams(-1, -2); b2lp.topMargin = dp(ctx, 10);
        LinearLayout rAuto = new LinearLayout(ctx); rAuto.setGravity(Gravity.CENTER_VERTICAL);
        rAuto.addView(pillBtn(ctx, autoOpen ? "⏸ 停止自动拆包" : "⚡ 开启自动拆包", autoOpen ? Color.parseColor("#44FB7299") : Color.parseColor("#252A3E"), Color.parseColor("#FB7299"), Color.WHITE, v -> {
            dlg.dismiss(); host.setAutoOpen(!autoOpen, fastMode);
        }), new LinearLayout.LayoutParams(0, -2, 1.3f));
        View sp2 = new View(ctx); rAuto.addView(sp2, new LinearLayout.LayoutParams(dp(ctx, 6), 1));
        rAuto.addView(pillBtn(ctx, "标准", !fastMode ? Color.parseColor("#3B82F6") : Color.parseColor("#252A3E"), 0, Color.WHITE, v -> { dlg.dismiss(); host.setAutoOpen(true, false); }), new LinearLayout.LayoutParams(0, -2, 0.7f));
        View sp3 = new View(ctx); rAuto.addView(sp3, new LinearLayout.LayoutParams(dp(ctx, 6), 1));
        rAuto.addView(pillBtn(ctx, "极速", fastMode ? Color.parseColor("#FB7299") : Color.parseColor("#252A3E"), 0, Color.WHITE, v -> { dlg.dismiss(); host.setAutoOpen(true, true); }), new LinearLayout.LayoutParams(0, -2, 0.7f));
        box2.addView(rAuto);

        LinearLayout rTog = new LinearLayout(ctx);
        LinearLayout.LayoutParams rtlp = new LinearLayout.LayoutParams(-1, -2); rtlp.topMargin = dp(ctx, 8);
        rTog.addView(pillBtn(ctx, muted ? "🔊 已静音(点此恢复)" : "🔇 页面静音", muted ? Color.parseColor("#33EF4444") : Color.parseColor("#252A3E"), 0, Color.WHITE, v -> { dlg.dismiss(); host.setMuted(!muted); }), new LinearLayout.LayoutParams(0, -2, 1f));
        View sp4 = new View(ctx); rTog.addView(sp4, new LinearLayout.LayoutParams(dp(ctx, 8), 1));
        rTog.addView(pillBtn(ctx, skipPopup ? "🚫 屏蔽弹窗: 开" : "💬 屏蔽弹窗: 关", skipPopup ? Color.parseColor("#334ADE80") : Color.parseColor("#252A3E"), 0, Color.WHITE, v -> { dlg.dismiss(); host.setAutoSkipPopup(!skipPopup); }), new LinearLayout.LayoutParams(0, -2, 1f));
        box2.addView(rTog, rtlp);
        root.addView(box2, b2lp);

        LinearLayout g1 = new LinearLayout(ctx);
        LinearLayout.LayoutParams g1lp = new LinearLayout.LayoutParams(-1, -2); g1lp.topMargin = dp(ctx, 10);
        g1.addView(pillBtn(ctx, "💾 本地快照", Color.parseColor("#252A3E"), Color.parseColor("#475569"), Color.WHITE, v -> { dlg.dismiss(); showSnapshotDialog(ctx, host); }), new LinearLayout.LayoutParams(0, -2, 1f));
        View sp5 = new View(ctx); g1.addView(sp5, new LinearLayout.LayoutParams(dp(ctx, 8), 1));
        g1.addView(pillBtn(ctx, "📤 导出/恢复", Color.parseColor("#252A3E"), Color.parseColor("#475569"), Color.WHITE, v -> {
            dlg.dismiss();
            new AlertDialog.Builder(ctx).setTitle("剪贴板存档").setItems(new String[]{"导出存档到剪贴板", "从剪贴板恢复存档"}, (d, w) -> { if (w == 0) host.exportSave(); else host.importSave(); }).show();
        }), new LinearLayout.LayoutParams(0, -2, 1f));
        root.addView(g1, g1lp);

        LinearLayout g2 = new LinearLayout(ctx);
        LinearLayout.LayoutParams g2lp = new LinearLayout.LayoutParams(-1, -2); g2lp.topMargin = dp(ctx, 8);
        g2.addView(pillBtn(ctx, "🔄 刷新页面", Color.parseColor("#252A3E"), 0, Color.WHITE, v -> { dlg.dismiss(); host.reloadPage(); }), new LinearLayout.LayoutParams(0, -2, 1f));
        View sp6 = new View(ctx); g2.addView(sp6, new LinearLayout.LayoutParams(dp(ctx, 8), 1));
        g2.addView(pillBtn(ctx, "🏠 回到主页", Color.parseColor("#252A3E"), 0, Color.WHITE, v -> { dlg.dismiss(); host.goHome(); }), new LinearLayout.LayoutParams(0, -2, 1f));
        root.addView(g2, g2lp);

        dlg.setContentView(root);
        if (dlg.getWindow() != null) {
            dlg.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dlg.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dlg.getWindow().setGravity(Gravity.BOTTOM);
        }
        dlg.show();
    }

    private static void showCustomDialog(Context ctx, Host host) {
        LinearLayout box = new LinearLayout(ctx); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(ctx, 20), dp(ctx, 12), dp(ctx, 20), 0);
        EditText et = new EditText(ctx); et.setInputType(InputType.TYPE_CLASS_NUMBER); et.setText("10");
        Spinner sp = new Spinner(ctx);
        sp.setAdapter(new ArrayAdapter<>(ctx, android.R.layout.simple_spinner_dropdown_item, new String[]{"随机混合 (推荐)", "仅加基础包", "仅加黄金真实主播包"}));
        box.addView(et); box.addView(sp);
        new AlertDialog.Builder(ctx).setTitle("自定义添加卡包").setView(box)
            .setPositiveButton("确定", (d, w) -> {
                try {
                    int cnt = Math.max(1, Math.min(9999, Integer.parseInt(et.getText().toString().trim())));
                    int pos = sp.getSelectedItemPosition();
                    host.addPacks(cnt, pos == 1 ? "basic" : (pos == 2 ? "real" : (pos == 3 ? "gold" : "mix")));
                } catch (Exception ignored) {}
            }).setNegativeButton("取消", null).show();
    }

    private static void showSnapshotDialog(Context ctx, Host host) {
        SharedPreferences sp = ctx.getSharedPreferences("laplace_snapshots", Context.MODE_PRIVATE);
        String[] items = new String[6];
        for (int i = 0; i < 3; i++) {
            String ts = sp.getString("slot_ts_" + i, "空");
            items[i * 2] = "💾 保存到槽位 " + (i + 1) + " (" + ts + ")";
            items[i * 2 + 1] = "⏪ 从槽位 " + (i + 1) + " 恢复";
        }
        new AlertDialog.Builder(ctx).setTitle("本地存档快照 (3 槽位)").setItems(items, (d, w) -> {
            int slot = w / 2;
            if (w % 2 == 0) host.saveSnapshot(slot); else host.restoreSnapshot(slot);
        }).show();
    }
}
