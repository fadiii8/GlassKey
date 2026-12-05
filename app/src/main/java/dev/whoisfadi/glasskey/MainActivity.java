package dev.whoisfadi.glasskey;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int BG = 0xFF0B0B0D;
    private static final int CARD = 0xFF17171B;
    private static final int ACCENT = 0xFF91BFFF;
    private static final int TXT = 0xFFECECEF;
    private static final int SUB = 0xFF9A9AA3;
    private static final int OK = 0xFF5BD68A;
    private float density;
    private TextView moduleStatus, targetStatus;

    private int dp(float value) { return Math.round(value * density); }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        density = getResources().getDisplayMetrics().density;

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(BG);
        page.setPadding(dp(20), dp(28), dp(20), dp(20));

        ScrollView scroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView logo = text("◈", 54, ACCENT, true);
        logo.setGravity(Gravity.CENTER);
        content.addView(logo, new LinearLayout.LayoutParams(-1, dp(76)));
        content.addView(text("GlassKey", 30, TXT, true));
        TextView subtitle = text("Liquid glass for Samsung Keyboard", 14, SUB, false);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, dp(6), 0, dp(22));
        content.addView(subtitle);

        LinearLayout status = card("Module status", "LSPosed activation");
        moduleStatus = text("Checking module…", 14, SUB, true);
        status.addView(moduleStatus);
        status.addView(button("Open LSPosed", this::openLsposed));
        content.addView(status);

        LinearLayout target = card("Target", "Samsung Keyboard / Honeyboard");
        targetStatus = text("Checking package…", 14, SUB, true);
        target.addView(targetStatus);
        target.addView(button("Open keyboard settings", () ->
                startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))));
        content.addView(target);

        LinearLayout setup = card("Quick setup", "Enable the live glass effect");
        setup.addView(text("1. Enable GlassKey in LSPosed.\n"
                + "2. Open Module Scope and select Samsung Keyboard (Honeyboard).\n"
                + "3. Apply the scope, then restart Samsung Keyboard or reboot.\n"
                + "4. Open any text field and check the keyboard background.",
                14, SUB, false));
        content.addView(setup);

        LinearLayout note = card("Compatibility", "About live blur");
        note.addView(text("The effect uses Android's system cross-window blur. "
                + "It requires Android 12+ and device support; Samsung may disable "
                + "cross-window blur in some power or display modes. If unavailable, "
                + "GlassKey keeps a translucent glass tint instead.", 13, SUB, false));
        content.addView(note);

        TextView footer = text("Developed by @whoisfadi", 13, SUB, false);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(24), 0, dp(4));
        content.addView(footer);
        TextView telegram = text("Telegram  @idk_base", 13, ACCENT, true);
        telegram.setGravity(Gravity.CENTER);
        telegram.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_VIEW,
                Uri.parse("https://t.me/idk_base"))));
        content.addView(telegram);

        scroll.addView(content);
        page.addView(scroll, new LinearLayout.LayoutParams(-1, -1));
        setContentView(page);
    }

    @Override protected void onResume() {
        super.onResume();
        boolean active = ModuleStatus.isActive();
        moduleStatus.setText(active ? "✓ Module loaded in GlassKey" :
                "Not detected — enable GlassKey in LSPosed");
        moduleStatus.setTextColor(active ? OK : 0xFFFFB86B);
        boolean installed;
        try {
            getPackageManager().getPackageInfo("com.samsung.android.honeyboard", 0);
            installed = true;
        } catch (PackageManager.NameNotFoundException e) {
            installed = false;
        }
        targetStatus.setText(installed ? "✓ Samsung Keyboard package found" :
                "Samsung Honeyboard package not found on this device");
        targetStatus.setTextColor(installed ? OK : 0xFFFFB86B);
    }

    private void openLsposed() {
        try {
            Intent launch = getPackageManager().getLaunchIntentForPackage("org.lsposed.manager");
            if (launch != null) startActivity(launch);
            else Toast.makeText(this, "Open LSPosed from its notification", Toast.LENGTH_LONG).show();
        } catch (Throwable t) {
            Toast.makeText(this, "Open LSPosed from its notification", Toast.LENGTH_LONG).show();
        }
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private Button button(String label, Runnable action) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(BG);
        button.setAllCaps(false);
        button.setOnClickListener(v -> action.run());
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(ACCENT);
        bg.setCornerRadius(dp(24));
        button.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(50));
        lp.topMargin = dp(12);
        button.setLayoutParams(lp);
        return button;
    }

    private LinearLayout card(String eyebrow, String heading) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(16), dp(18), dp(16));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(CARD);
        bg.setCornerRadius(dp(20));
        bg.setStroke(dp(1), 0x22FFFFFF);
        card.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(10);
        card.setLayoutParams(lp);
        card.addView(text(eyebrow, 12, ACCENT, true));
        TextView title = text(heading, 18, TXT, true);
        title.setPadding(0, dp(4), 0, dp(10));
        card.addView(title);
        return card;
    }
}
