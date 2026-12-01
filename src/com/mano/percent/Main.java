package com.mano.percent;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.widget.*;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#0F0A14"), CARD = Color.parseColor("#22152B"), ACC = Color.parseColor("#F472B6"),
            TXT = Color.parseColor("#FCF0F7"), SUB = Color.parseColor("#B79CAE"), GRN = Color.parseColor("#4ADE80"), AMB = Color.parseColor("#FBBF24"), DEEP = Color.parseColor("#4A1D3A");
    static final String[] TABS = {"🏷️ خصم", "📈 تغيّر %", "🧾 ضريبة", "➗ كام %"};
    int tab = 0; LinearLayout tabs, body, resBox; EditText a, b, c; TextView res1, res2, res3;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    String n(double v) { return String.format(Locale.US, "%,.2f", v).replaceAll("0+$", "").replaceAll("\\.$", ""); }
    double d(EditText e) { try { return Double.parseDouble(e.getText().toString().trim()); } catch (Exception x) { return Double.NaN; } }
    EditText field(String h) { EditText e = new EditText(this); e.setHint(h); e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_NUMBER_FLAG_SIGNED); e.setSingleLine(true); e.setTextColor(TXT); e.setHintTextColor(SUB);
        e.addTextChangedListener(new TextWatcher() { public void beforeTextChanged(CharSequence x, int i, int j, int k) {} public void onTextChanged(CharSequence x, int i, int j, int k) {} public void afterTextChanged(Editable z) { calc(); } }); return e; }

    @Override protected void onCreate(Bundle bb) {
        super.onCreate(bb);
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout r = new LinearLayout(this); r.setOrientation(LinearLayout.VERTICAL); r.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(r);
        r.addView(tv("％ النسبة والخصم", 28, ACC, true));
        r.addView(tv("خصم، زيادة ونقصان، ضريبة ١٤٪، وكام نسبة", 14, SUB, false));
        tabs = new LinearLayout(this); HorizontalScrollView hs = new HorizontalScrollView(this); hs.addView(tabs); r.addView(hs, lp(12));
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); r.addView(body, lp(10));
        setContentView(sv); render();
    }

    void render() {
        tabs.removeAllViews();
        for (int i = 0; i < 4; i++) { final int k = i; TextView t = tv(TABS[i], 14, tab == i ? Color.BLACK : TXT, true); t.setPadding(dp(14), dp(10), dp(14), dp(10)); t.setBackground(bg(tab == i ? ACC : CARD, 14)); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2); p.setMarginEnd(dp(6)); t.setOnClickListener(v -> { tab = k; render(); }); tabs.addView(t, p); }
        body.removeAllViews();
        String[][] H = {{"السعر الأصلي", "نسبة الخصم %", ""}, {"القيمة القديمة", "القيمة الجديدة", ""}, {"السعر (قبل أو بعد الضريبة)", "نسبة الضريبة % (الافتراضي 14)", ""}, {"الجزء", "الكل", ""}};
        a = field(H[tab][0]); b = field(H[tab][1]); body.addView(a); body.addView(b);
        if (tab == 2) { b.setText("14"); }
        LinearLayout s = new LinearLayout(this); s.setOrientation(LinearLayout.VERTICAL); s.setPadding(dp(16), dp(18), dp(16), dp(18)); s.setBackground(bg(DEEP, 20));
        res1 = tv("", 26, TXT, true); res2 = tv("", 14, ACC, true); res3 = tv("", 14, GRN, true); s.addView(res1); s.addView(res2, lp(6)); s.addView(res3, lp(4)); body.addView(s, lp(14));
        String note = tab == 0 ? "السعر بعد الخصم، وكام وفّرت. لخصمين متتاليين احسب الأول ثم ضع الناتج كسعر أصلي للتاني (الخصمان لا يجمعان)." : tab == 1 ? "نسبة الزيادة أو النقصان من القديم للجديد." : tab == 2 ? "ضريبة القيمة المضافة في مصر ١٤٪ (تحقق من النسبة لمنتجك؛ بعض السلع بنسب أخرى أو معفاة). يعرض السعر شامل وغير شامل." : "الجزء يمثل كام في المية من الكل.";
        body.addView(tv(note, 12, SUB, false), lp(14)); calc();
    }

    void calc() {
        if (res1 == null) return; double x = d(a), y = d(b);
        if (Double.isNaN(x) || Double.isNaN(y)) { res1.setText("اكتب الرقمين"); res2.setText(""); res3.setText(""); return; }
        if (tab == 0) { double after = x * (1 - y / 100); res1.setText(n(after) + " ج.م"); res2.setText("وفّرت " + n(x - after) + " ج.م"); res3.setText("بعد خصم " + n(y) + "%"); }
        else if (tab == 1) { if (x == 0) { res1.setText("القيمة القديمة لا تساوي صفر"); res2.setText(""); res3.setText(""); return; } double ch = (y - x) / Math.abs(x) * 100; res1.setText((ch >= 0 ? "+" : "") + n(ch) + "%"); res2.setText(ch >= 0 ? "زيادة بمقدار " + n(y - x) : "نقص بمقدار " + n(x - y)); res3.setText(""); }
        else if (tab == 2) { double add = x * (1 + y / 100), base = x / (1 + y / 100); res1.setText(n(add) + " (لو " + n(x) + " قبل الضريبة)"); res2.setText("الضريبة: " + n(add - x)); res3.setText("ولو " + n(x) + " شامل الضريبة، فالأصل " + n(base) + " والضريبة " + n(x - base)); }
        else { if (y == 0) { res1.setText("الكل لا يساوي صفر"); res2.setText(""); res3.setText(""); return; } res1.setText(n(x / y * 100) + "%"); res2.setText(n(x) + " من " + n(y)); res3.setText(""); }
    }
}
