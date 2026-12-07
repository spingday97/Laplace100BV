package com.spingday97.laplace_100bv;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

public class AssistantSheet {
    public interface Host {
        void addPacks(int count, String mode);
        void addSpecificPack(String packId, int count);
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

    public static void show(Context ctx, Host host, int packs, int chests, boolean hasSave, boolean autoOpen, boolean fastMode, boolean muted, boolean skipPopup, List<String> packIds, List<String> packLabels) {
        Dialog dlg = new Dialog(ctx);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        int p = dp(ctx, 16);
        root.setPadding(p, p, p, p);
        root.setBackground(roundBox(ctx, 0xFF16161E, 16));

        TextView title = new TextView(ctx);
        title.setText("🎴 100BV 助手");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(17);
        root.addView(title);

        TextView sub = new TextView(ctx);
        sub.setText("库存卡包: " + packs + " · 宝箱: " + chests + (hasSave ? "" : " · 未检测到存档"));
        sub.setTextColor(0xFFA1A1AA);
        sub.setTextSize(12);
        LinearLayout.LayoutParams lpSub = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpSub.topMargin = dp(ctx, 4);
        lpSub.bottomMargin = dp(ctx, 12);
        root.addView(sub, lpSub);

        LinearLayout box1 = new LinearLayout(ctx);
        box1.setOrientation(LinearLayout.VERTICAL);
        box1.setPadding(dp(ctx, 12), dp(ctx, 12), dp(ctx, 12), dp(ctx, 12));
        box1.setBackground(roundBox(ctx, 0xFF1F1F2B, 12));

        LinearLayout rowMain = new LinearLayout(ctx);
        rowMain.setOrientation(LinearLayout.HORIZONTAL);
        TextView btnRand = pillBtn(ctx, "🎲 随机添加 (10~25包)", 0x28FB7299, 0xFFFB7299, 0xFFFB7299);
        btnRand.setOnClickListener(v -> { dlg.dismiss(); host.addPacks(10 + (int)(Math.random() * 16), "mix"); });
        TextView btnSpec = pillBtn(ctx, "🎯 指定卡包添加", 0x28F59E0B, 0xFFF59E0B, 0xFFFBBF24);
        btnSpec.setOnClickListener(v -> { dlg.dismiss(); showSpecificPackDialog(ctx, host, packIds, packLabels); });
        LinearLayout.LayoutParams lpHalf1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        LinearLayout.LayoutParams lpHalf2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lpHalf2.leftMargin = dp(ctx, 8);
        rowMain.addView(btnRand, lpHalf1);
        rowMain.addView(btnSpec, lpHalf2);
        box1.addView(rowMain);

        LinearLayout rowQuick = new LinearLayout(ctx);
        rowQuick.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lpRq = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpRq.topMargin = dp(ctx, 8);
        String[] qTexts = new String[]{"+10", "+50", "+100", "✨ 金包+5"};
        int[] qCounts = new int[]{10, 50, 100, 5};
        String[] qModes = new String[]{"mix", "mix", "mix", "gold"};
        for (int i = 0; i < 4; i++) {
            final int c = qCounts[i];
            final String m = qModes[i];
            TextView b = pillBtn(ctx, qTexts[i], i == 3 ? 0x28F59E0B : 0x283B82F6, i == 3 ? 0xFFF59E0B : 0xFF3B82F6, i == 3 ? 0xFFFBBF24 : 0xFF60A5FA);
            b.setOnClickListener(v -> { dlg.dismiss(); host.addPacks(c, m); });
            LinearLayout.LayoutParams lpB = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) lpB.leftMargin = dp(ctx, 6);
            rowQuick.addView(b, lpB);
        }
        box1.addView(rowQuick, lpRq);
        root.addView(box1);

        LinearLayout box2 = new LinearLayout(ctx);
        box2.setOrientation(LinearLayout.VERTICAL);
        box2.setPadding(dp(ctx, 12), dp(ctx, 12), dp(ctx, 12), dp(ctx, 12));
        box2.setBackground(roundBox(ctx, 0xFF1F1F2B, 12));
        LinearLayout.LayoutParams lpBox2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpBox2.topMargin = dp(ctx, 10);

        LinearLayout rowAuto = new LinearLayout(ctx);
        rowAuto.setOrientation(LinearLayout.HORIZONTAL);
        TextView bAuto = pillBtn(ctx, "⚡ 自动拆包: " + (autoOpen ? "开" : "关"), autoOpen ? 0x2822C55E : 0x20FFFFFF, autoOpen ? 0xFF22C55E : 0x40FFFFFF, autoOpen ? 0xFF4ADE80 : 0xFFE4E4E7);
        bAuto.setOnClickListener(v -> { dlg.dismiss(); host.setAutoOpen(!autoOpen, fastMode); });
        TextView bFast = pillBtn(ctx, "🚀 极速: " + (fastMode ? "开" : "关"), fastMode ? 0x2822C55E : 0x20FFFFFF, fastMode ? 0xFF22C55E : 0x40FFFFFF, fastMode ? 0xFF4ADE80 : 0xFFE4E4E7);
        bFast.setOnClickListener(v -> { dlg.dismiss(); host.setAutoOpen(autoOpen, !fastMode); });
        rowAuto.addView(bAuto, lpHalf1);
        rowAuto.addView(bFast, lpHalf2);
        box2.addView(rowAuto);

        LinearLayout rowOpt = new LinearLayout(ctx);
        rowOpt.setOrientation(LinearLayout.HORIZONTAL);
        TextView bMute = pillBtn(ctx, "🔇 静音: " + (muted ? "开" : "关"), muted ? 0x2822C55E : 0x20FFFFFF, muted ? 0xFF22C55E : 0x40FFFFFF, muted ? 0xFF4ADE80 : 0xFFE4E4E7);
        bMute.setOnClickListener(v -> { dlg.dismiss(); host.setMuted(!muted); });
        TextView bSkip = pillBtn(ctx, "🛡️ 屏蔽弹窗: " + (skipPopup ? "开" : "关"), skipPopup ? 0x2822C55E : 0x20FFFFFF, skipPopup ? 0xFF22C55E : 0x40FFFFFF, skipPopup ? 0xFF4ADE80 : 0xFFE4E4E7);
        bSkip.setOnClickListener(v -> { dlg.dismiss(); host.setAutoSkipPopup(!skipPopup); });
        rowOpt.addView(bMute, lpHalf1);
        rowOpt.addView(bSkip, lpHalf2);
        box2.addView(rowOpt, lpRq);
        root.addView(box2, lpBox2);

        LinearLayout box3 = new LinearLayout(ctx);
        box3.setOrientation(LinearLayout.VERTICAL);
        box3.setPadding(dp(ctx, 12), dp(ctx, 12), dp(ctx, 12), dp(ctx, 12));
        box3.setBackground(roundBox(ctx, 0xFF1F1F2B, 12));
        LinearLayout rowSave = new LinearLayout(ctx);
        rowSave.setOrientation(LinearLayout.HORIZONTAL);
        TextView bExp = pillBtn(ctx, "📤 导出存档", 0x20FFFFFF, 0x40FFFFFF, 0xFFE4E4E7);
        bExp.setOnClickListener(v -> { dlg.dismiss(); host.exportSave(); });
        TextView bImp = pillBtn(ctx, "📥 导入存档", 0x20FFFFFF, 0x40FFFFFF, 0xFFE4E4E7);
        bImp.setOnClickListener(v -> { dlg.dismiss(); host.importSave(); });
        rowSave.addView(bExp, lpHalf1);
        rowSave.addView(bImp, lpHalf2);
        box3.addView(rowSave);

        LinearLayout rowSnap = new LinearLayout(ctx);
        rowSnap.setOrientation(LinearLayout.HORIZONTAL);
        for (int s = 1; s <= 3; s++) {
            final int slot = s;
            TextView bS = pillBtn(ctx, "💾 存" + s, 0x20FFFFFF, 0x40FFFFFF, 0xFFE4E4E7);
            bS.setOnClickListener(v -> { dlg.dismiss(); host.saveSnapshot(slot); });
            TextView bR = pillBtn(ctx, "📂 读" + s, 0x20FFFFFF, 0x40FFFFFF, 0xFFE4E4E7);
            bR.setOnClickListener(v -> { dlg.dismiss(); host.restoreSnapshot(slot); });
            LinearLayout.LayoutParams lpS = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (s > 1) lpS.leftMargin = dp(ctx, 4);
            rowSnap.addView(bS, lpS);
            LinearLayout.LayoutParams lpR = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lpR.leftMargin = dp(ctx, 4);
            rowSnap.addView(bR, lpR);
        }
        box3.addView(rowSnap, lpRq);
        root.addView(box3, lpBox2);

        LinearLayout rowNav = new LinearLayout(ctx);
        rowNav.setOrientation(LinearLayout.HORIZONTAL);
        TextView bRel = pillBtn(ctx, "🔄 刷新页面", 0x20FFFFFF, 0x40FFFFFF, 0xFFE4E4E7);
        bRel.setOnClickListener(v -> { dlg.dismiss(); host.reloadPage(); });
        TextView bHome = pillBtn(ctx, "🏠 返回首页", 0x20FFFFFF, 0x40FFFFFF, 0xFFE4E4E7);
        bHome.setOnClickListener(v -> { dlg.dismiss(); host.goHome(); });
        rowNav.addView(bRel, lpHalf1);
        rowNav.addView(bHome, lpHalf2);
        root.addView(rowNav, lpBox2);

        dlg.setContentView(root);
        Window w = dlg.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            w.setGravity(Gravity.BOTTOM);
        }
        dlg.show();
    }

    private static void showSpecificPackDialog(Context ctx, Host host, List<String> packIds, List<String> packLabels) {
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        int p = dp(ctx, 16);
        box.setPadding(p, p, p, p);
        List<String> ids = packIds != null ? packIds : new ArrayList<>();
        List<String> labels = new ArrayList<>();
        if (packLabels != null) labels.addAll(packLabels);
        labels.add("✏️ 手动输入 packId...");
        Spinner sp = new Spinner(ctx);
        sp.setAdapter(new ArrayAdapter<>(ctx, android.R.layout.simple_spinner_dropdown_item, labels));
        box.addView(sp);
        EditText etId = new EditText(ctx);
        etId.setHint("输入 packId，例如 basic:1");
        etId.setSingleLine(true);
        etId.setVisibility(ids.isEmpty() ? View.VISIBLE : View.GONE);
        LinearLayout.LayoutParams lpEt = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpEt.topMargin = dp(ctx, 8);
        box.addView(etId, lpEt);
        sp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                etId.setVisibility(pos == labels.size() - 1 ? View.VISIBLE : View.GONE);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
        EditText etCount = new EditText(ctx);
        etCount.setInputType(InputType.TYPE_CLASS_NUMBER);
        etCount.setText("100");
        etCount.setSingleLine(true);
        LinearLayout.LayoutParams lpCnt = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpCnt.topMargin = dp(ctx, 8);
        box.addView(etCount, lpCnt);
        LinearLayout rowQuick = new LinearLayout(ctx);
        rowQuick.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lpRow = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpRow.topMargin = dp(ctx, 8);
        int[] quickNums = new int[]{10, 50, 100, 500};
        for (int i = 0; i < quickNums.length; i++) {
            final int q = quickNums[i];
            TextView b = pillBtn(ctx, String.valueOf(q), 0x283B82F6, 0xFF3B82F6, 0xFF60A5FA);
            b.setOnClickListener(v -> etCount.setText(String.valueOf(q)));
            LinearLayout.LayoutParams lpB = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) lpB.leftMargin = dp(ctx, 6);
            rowQuick.addView(b, lpB);
        }
        box.addView(rowQuick, lpRow);
        new AlertDialog.Builder(ctx).setTitle("🎯 指定卡包添加").setView(box).setNegativeButton("取消", null).setPositiveButton("确定", (d, w) -> {
            int pos = sp.getSelectedItemPosition();
            String pid = (pos >= 0 && pos < ids.size()) ? ids.get(pos) : etId.getText().toString().trim();
            if (pid.isEmpty()) { Toast.makeText(ctx, "packId 不能为空", Toast.LENGTH_SHORT).show(); return; }
            int cnt = 0;
            try { cnt = Integer.parseInt(etCount.getText().toString().trim()); } catch (Exception ignored) {}
            if (cnt < 1 || cnt > 99999) { Toast.makeText(ctx, "数量需在 1~99999 之间", Toast.LENGTH_SHORT).show(); return; }
            host.addSpecificPack(pid, cnt);
        }).show();
    }

    private static int dp(Context ctx, int v) {
        return Math.round(v * ctx.getResources().getDisplayMetrics().density);
    }

    private static GradientDrawable roundBox(Context ctx, int color, int radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(dp(ctx, radiusDp));
        return gd;
    }

    private static TextView pillBtn(Context ctx, String text, int bgColor, int strokeColor, int textColor) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(textColor);
        tv.setTextSize(12);
        tv.setGravity(Gravity.CENTER);
        int px = dp(ctx, 8);
        int py = dp(ctx, 10);
        tv.setPadding(px, py, px, py);
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(bgColor);
        gd.setCornerRadius(dp(ctx, 8));
        gd.setStroke(dp(ctx, 1), strokeColor);
        tv.setBackground(gd);
        return tv;
    }
}
