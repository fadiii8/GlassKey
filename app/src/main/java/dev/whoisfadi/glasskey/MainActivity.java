package dev.whoisfadi.glasskey;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.InputMethodInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    static final int BG = 0xFF0B0B0D, CARD = 0xFF17171B, ACCENT = 0xFF6EA8FF,
            TXT = 0xFFECECEF, SUB = 0xFF9A9AA3, OK = 0xFF5BD68A, WARN = 0xFFFFB86B;
    static final String AUTHOR = "@testicleinspector_011", TG = "@idk_base";

    private float d;
    private TextView st1, st2, st3, done;
    private Button b2;

    private int p(int dp) { return Math.round(dp * d); }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        d = getResources().getDisplayMetrics().density;

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(BG);
        root.setFitsSystemWindows(true);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);

        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setGravity(Gravity.CENTER_HORIZONTAL);
        c.setPadding(p(20), p(28), p(20), p(12));

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.ic_logo);
        c.addView(logo, new LinearLayout.LayoutParams(p(110), p(110)));
        c.addView(tv("GlassKey", 30, TXT, true));
        TextView sub = tv("Live blur & liquid glass for Samsung Keyboard", 14, SUB, false);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, p(4), 0, p(14));
        c.addView(sub);

        LinearLayout card1 = card("1", "Enable GlassKey keyboard",
                "Turn on GlassKey in your keyboard list.");
        st1 = tv("", 13, WARN, true);
        card1.addView(st1);
        card1.addView(btn("Enable keyboard", () ->
                startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))));
        c.addView(card1);

        LinearLayout card2 = card("2", "Select GlassKey",
                "Choose GlassKey as your input method to start the live glass blur.");
        st2 = tv("", 13, WARN, true);
        card2.addView(st2);
        b2 = btn("Select input method", () -> {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
        });
        card2.addView(b2);
        c.addView(card2);

        EditText tryBox = new EditText(this);
        tryBox.setHint("Tap here to try GlassKey");
        tryBox.setHintTextColor(SUB);
        tryBox.setTextColor(TXT);
        tryBox.setPadding(p(16), p(14), p(16), p(14));
        GradientDrawable tb = new GradientDrawable();
        tb.setColor(CARD);
        tb.setCornerRadius(p(16));
        tb.setStroke(1, 0x22FFFFFF);
        tryBox.setBackground(tb);
        LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(-1, -2);
        tl.topMargin = p(12);
        c.addView(tryBox, tl);

        LinearLayout cs = card("Settings", "Customize", "Applies the next time the keyboard opens.");
        seek(cs, "Blur strength", "blur", 150, 80);
        seek(cs, "Glass tint", "tint", 100, 60);
        sw(cs, "Number row", "numrow", false);
        sw(cs, "Vibration", "haptic", true);
        c.addView(cs);

        LinearLayout card3 = card("Optional", "Samsung Keyboard (LSPosed)",
                "Style Samsung Keyboard instead: enable GlassKey in LSPosed, tick GlassKey and Samsung Keyboard in scope, then reboot.");
        st3 = tv("", 13, WARN, true);
        card3.addView(st3);
        card3.addView(btn("Open LSPosed", this::openLsposed));
        c.addView(card3);

        done = tv("All set. GlassKey is live in every text field.", 14, OK, true);
        done.setGravity(Gravity.CENTER);
        done.setPadding(0, p(16), 0, 0);
        c.addView(done);

        sv.addView(c, new ViewGroup.LayoutParams(-1, -2));
        page.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));

        LinearLayout foot = new LinearLayout(this);
        foot.setOrientation(LinearLayout.VERTICAL);
        foot.setGravity(Gravity.CENTER);
        foot.setPadding(0, p(8), 0, p(16));
        foot.addView(tv("Developed by " + AUTHOR, 13, SUB, false));
        TextView tg = tv("Telegram  " + TG, 13, ACCENT, true);
        tg.setPadding(0, p(4), 0, 0);
        tg.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/idk_base"))));
        foot.addView(tg);
        page.addView(foot, new LinearLayout.LayoutParams(-1, -2));
        root.addView(page, new FrameLayout.LayoutParams(-1, -1));

        // Smooth in-app splash: logo + name fade in, then fade out.
        LinearLayout splash = new LinearLayout(this);
        splash.setOrientation(LinearLayout.VERTICAL);
        splash.setGravity(Gravity.CENTER);
        splash.setBackgroundColor(BG);
        splash.setClickable(true);
        ImageView sl = new ImageView(this);
        sl.setImageResource(R.drawable.ic_logo);
        splash.addView(sl, new LinearLayout.LayoutParams(p(130), p(130)));
        splash.addView(tv("GlassKey", 26, TXT, true));
        root.addView(splash, new FrameLayout.LayoutParams(-1, -1));
        sl.setScaleX(0.8f);
        sl.setScaleY(0.8f);
        sl.animate().scaleX(1f).scaleY(1f).setDuration(700).start();
        splash.animate().setStartDelay(900).setDuration(400).alpha(0f)
                .withEndAction(() -> splash.setVisibility(View.GONE)).start();

        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        boolean enabled = false;
        if (imm != null) {
            for (InputMethodInfo i : imm.getEnabledInputMethodList()) {
                if (getPackageName().equals(i.getPackageName())) enabled = true;
            }
        }
        String ime = Settings.Secure.getString(getContentResolver(), Settings.Secure.DEFAULT_INPUT_METHOD);
        boolean sel = ime != null && ime.startsWith(getPackageName() + "/");
        boolean active = ModuleStatus.isActive();

        st1.setText(enabled ? "\u2713 Keyboard enabled" : "Not enabled yet");
        st1.setTextColor(enabled ? OK : WARN);
        st2.setText(sel ? "\u2713 GlassKey selected" : "Not selected yet");
        st2.setTextColor(sel ? OK : WARN);
        b2.setAlpha(enabled ? 1f : 0.45f);
        st3.setText(active ? "\u2713 Module active" : "Module not active");
        st3.setTextColor(active ? OK : SUB);
        done.setVisibility(enabled && sel ? View.VISIBLE : View.GONE);
    }

    private android.content.SharedPreferences prefs() {
        return getSharedPreferences("gk", MODE_PRIVATE);
    }

    private void seek(LinearLayout card, String label, String key, int max, int def) {
        TextView l = tv(label, 14, TXT, false);
        l.setPadding(0, p(12), 0, 0);
        card.addView(l);
        android.widget.SeekBar sb = new android.widget.SeekBar(this);
        sb.setMax(max);
        sb.setProgress(prefs().getInt(key, def));
        sb.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(android.widget.SeekBar s, int v, boolean u) {
                prefs().edit().putInt(key, v).apply();
            }
            @Override public void onStartTrackingTouch(android.widget.SeekBar s) { }
            @Override public void onStopTrackingTouch(android.widget.SeekBar s) { }
        });
        card.addView(sb);
    }

    private void sw(LinearLayout card, String label, String key, boolean def) {
        android.widget.Switch s = new android.widget.Switch(this);
        s.setText(label);
        s.setTextColor(TXT);
        s.setChecked(prefs().getBoolean(key, def));
        s.setPadding(0, p(12), 0, 0);
        s.setOnCheckedChangeListener((b, on) -> prefs().edit().putBoolean(key, on).apply());
        card.addView(s);
    }

    private void openLsposed() {
        try {
            Intent i = getPackageManager().getLaunchIntentForPackage("org.lsposed.manager");
            if (i != null) {
                startActivity(i);
                return;
            }
            Intent br = new Intent("android.provider.Telephony.SECRET_CODE", Uri.parse("android_secret_code://5776733"));
            br.addFlags(Intent.FLAG_RECEIVER_FOREGROUND);
            sendBroadcast(br);
        } catch (Throwable t) {
            Toast.makeText(this, "Open LSPosed from its notification", Toast.LENGTH_LONG).show();
        }
    }

    private TextView tv(String t, int sp, int color, boolean bold) {
        TextView v = new TextView(this);
        v.setText(t);
        v.setTextSize(sp);
        v.setTextColor(color);
        if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
        return v;
    }

    private Button btn(String t, Runnable r) {
        Button v = new Button(this);
        v.setText(t);
        v.setAllCaps(true);
        v.setTextSize(14);
        v.setTextColor(BG);
        v.setTypeface(Typeface.DEFAULT_BOLD);
        v.setStateListAnimator(null);
        GradientDrawable g = new GradientDrawable();
        g.setColor(ACCENT);
        g.setCornerRadius(p(28));
        v.setBackground(g);
        v.setOnClickListener(x -> r.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, p(52));
        lp.topMargin = p(14);
        v.setLayoutParams(lp);
        return v;
    }

    private LinearLayout card(String n, String title, String desc) {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(p(18), p(18), p(18), p(18));
        GradientDrawable g = new GradientDrawable();
        g.setColor(CARD);
        g.setCornerRadius(p(22));
        g.setStroke(1, 0x22FFFFFF);
        l.setBackground(g);
        l.addView(tv(n.length() > 1 ? n : "Step " + n, 12, ACCENT, true));
        TextView t = tv(title, 19, TXT, true);
        t.setPadding(0, p(2), 0, p(6));
        l.addView(t);
        l.addView(tv(desc, 14, SUB, false));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = p(12);
        l.setLayoutParams(lp);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = p(10);
        return l;
    }
}
