package dev.whoisfadi.glasskey;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class GlassIME extends InputMethodService {
    private static final String R1 = "qwertyuiop", R2 = "asdfghjkl", R3 = "zxcvbnm", NUM = "1234567890";
    private static final String S1 = "1234567890", S2 = "@#$%&-+()/", S3 = "*\"':;!?";

    private static final Map<String, String> ALT = new HashMap<>();
    static {
        ALT.put("a", "\u00e0\u00e1\u00e2\u00e4\u00e6\u00e3\u00e5\u0101");
        ALT.put("e", "\u00e8\u00e9\u00ea\u00eb\u0113\u0117\u0119");
        ALT.put("i", "\u00ee\u00ef\u00ed\u012b\u012f\u00ec");
        ALT.put("o", "\u00f4\u00f6\u00f2\u00f3\u0153\u00f8\u014d\u00f5");
        ALT.put("u", "\u00fb\u00fc\u00f9\u00fa\u016b");
        ALT.put("c", "\u00e7\u0107\u010d");
        ALT.put("n", "\u00f1\u0144");
        ALT.put("s", "\u015b\u0161\u00df");
        ALT.put("y", "\u00ff\u00fd");
        ALT.put("z", "\u017e\u017a\u017c");
        ALT.put("l", "\u0142");
        ALT.put(".", "\u2026?!,:;");
        ALT.put(",", "'\"-");
        ALT.put("-", "\u2013\u2014\u2022");
        ALT.put("0", "\u00b0");
        ALT.put("?", "\u00bf");
        ALT.put("!", "\u00a1");
    }

    private static final Set<String> WORDS = new LinkedHashSet<>(Arrays.asList((
            "the be to of and a in that have it for not on with he as you do at this but his by from they we say her she or an will my one all "
            + "would there their what so up out if about who get which go me when make can like time no just him know take people into year your "
            + "good some could them see other than then now look only come its over think also back after use two how our work first well way even "
            + "new want because any these give day most is are was were been has had did said got going really thanks thank please hello okay yes "
            + "sorry love today tomorrow tonight morning night friend home phone message call send help need where here why great nice happy "
            + "beautiful always never maybe already again still something everything nothing someone anything better best later little right "
            + "tell ask feel try leave put mean keep let begin seem talk turn start might show hear play run move live believe bring happen write "
            + "provide sit stand lose pay meet include continue set learn change lead understand watch follow stop create speak read allow add "
            + "spend grow open walk win offer remember consider appear buy wait serve die send expect build stay fall cut reach kill remain").split(" ")));
    private static final String[] CATS = {
        "\uD83D\uDE00 \uD83D\uDE03 \uD83D\uDE04 \uD83D\uDE01 \uD83D\uDE06 \uD83D\uDE05 \uD83D\uDE02 \uD83E\uDD23 \uD83D\uDE0A \uD83D\uDE07 \uD83D\uDE42 \uD83D\uDE09 \uD83D\uDE0C \uD83D\uDE0D \uD83E\uDD70 \uD83D\uDE18 \uD83D\uDE17 \uD83D\uDE0B \uD83D\uDE1B \uD83D\uDE1C \uD83E\uDD2A \uD83D\uDE0E \uD83E\uDD29 \uD83E\uDD73 \uD83D\uDE0F \uD83D\uDE12 \uD83D\uDE1E \uD83D\uDE14 \uD83D\uDE1F \uD83D\uDE15 \uD83D\uDE41 \uD83D\uDE23 \uD83D\uDE16 \uD83D\uDE2B \uD83D\uDE29 \uD83E\uDD7A \uD83D\uDE22 \uD83D\uDE2D \uD83D\uDE24 \uD83D\uDE20 \uD83D\uDE21 \uD83E\uDD2C \uD83E\uDD2F \uD83D\uDE33 \uD83E\uDD75 \uD83E\uDD76 \uD83D\uDE31 \uD83D\uDE28 \uD83D\uDE30 \uD83E\uDD17 \uD83E\uDD14 \uD83E\uDD2D \uD83E\uDD2B \uD83D\uDE36 \uD83D\uDE10 \uD83D\uDE11 \uD83D\uDE2C \uD83D\uDE44 \uD83D\uDE2F \uD83D\uDE34 \uD83E\uDD24 \uD83D\uDE37 \uD83E\uDD12 \uD83E\uDD22 \uD83E\uDD2E \uD83E\uDD74 \uD83D\uDE35 \uD83E\uDD20 \uD83D\uDE08 \uD83D\uDC7F \uD83D\uDC80 \uD83D\uDC7B \uD83D\uDC7D \uD83E\uDD16 \uD83D\uDCA9",
        "\uD83D\uDC4D \uD83D\uDC4E \uD83D\uDC4C \uD83E\uDD1E \uD83E\uDD1F \uD83E\uDD18 \uD83E\uDD19 \uD83D\uDC48 \uD83D\uDC49 \uD83D\uDC46 \uD83D\uDC47 \uD83E\uDD1A \uD83D\uDD90 \uD83D\uDD96 \uD83D\uDC4B \uD83E\uDD1D \uD83D\uDE4F \uD83D\uDCAA \uD83D\uDC4F \uD83D\uDE4C \uD83D\uDC50 \uD83E\uDD32 \uD83D\uDC40 \uD83D\uDC45 \uD83D\uDC44 \uD83E\uDDE0 \uD83D\uDC76 \uD83D\uDC66 \uD83D\uDC67 \uD83D\uDC68 \uD83D\uDC69 \uD83E\uDDD4 \uD83D\uDC74 \uD83D\uDC75 \uD83D\uDC6E \uD83D\uDC82 \uD83E\uDDB8 \uD83E\uDDD9",
        "\u2764 \uD83E\uDDE1 \uD83D\uDC9B \uD83D\uDC9A \uD83D\uDC99 \uD83D\uDC9C \uD83D\uDDA4 \uD83E\uDD0D \uD83E\uDD0E \uD83D\uDC94 \uD83D\uDC95 \uD83D\uDC9E \uD83D\uDC93 \uD83D\uDC97 \uD83D\uDC96 \uD83D\uDC98 \uD83D\uDC9D \u2728 \u2B50 \uD83C\uDF1F \uD83D\uDCAB \uD83D\uDD25 \uD83D\uDCA5 \uD83D\uDCAF \u2705 \u274C \u2753 \u2757 \u26A1 \uD83C\uDF89 \uD83C\uDF8A \uD83C\uDF81 \uD83C\uDFC6 \uD83D\uDC51 \uD83D\uDC8E",
        "\uD83D\uDC36 \uD83D\uDC31 \uD83D\uDC2D \uD83D\uDC39 \uD83D\uDC30 \uD83E\uDD8A \uD83D\uDC3B \uD83D\uDC3C \uD83D\uDC28 \uD83D\uDC2F \uD83E\uDD81 \uD83D\uDC2E \uD83D\uDC37 \uD83D\uDC38 \uD83D\uDC35 \uD83D\uDE48 \uD83D\uDE49 \uD83D\uDE4A \uD83D\uDC14 \uD83D\uDC27 \uD83D\uDC26 \uD83E\uDD86 \uD83E\uDD85 \uD83E\uDD89 \uD83D\uDC3A \uD83D\uDC34 \uD83E\uDD84 \uD83D\uDC1D \uD83E\uDD8B \uD83D\uDC0C \uD83D\uDC1E \uD83D\uDC22 \uD83D\uDC0D \uD83D\uDC19 \uD83E\uDD80 \uD83D\uDC20 \uD83D\uDC2C \uD83D\uDC33 \uD83E\uDD88 \uD83C\uDF38 \uD83C\uDF39 \uD83C\uDF3B \uD83C\uDF32",
        "\uD83C\uDF4E \uD83C\uDF4A \uD83C\uDF4B \uD83C\uDF4C \uD83C\uDF49 \uD83C\uDF47 \uD83C\uDF53 \uD83C\uDF52 \uD83C\uDF51 \uD83E\uDD6D \uD83C\uDF4D \uD83E\uDD65 \uD83E\uDD5D \uD83C\uDF45 \uD83E\uDD51 \uD83C\uDF46 \uD83E\uDD54 \uD83E\uDD55 \uD83C\uDF3D \uD83C\uDF5E \uD83E\uDDC0 \uD83C\uDF57 \uD83C\uDF56 \uD83C\uDF54 \uD83C\uDF5F \uD83C\uDF55 \uD83C\uDF2D \uD83C\uDF2E \uD83C\uDF7F \uD83C\uDF69 \uD83C\uDF6A \uD83C\uDF82 \uD83C\uDF70 \uD83C\uDF6B \uD83C\uDF6C \uD83C\uDF6D \u2615 \uD83C\uDF75 \uD83E\uDD64 \uD83C\uDF7A \uD83C\uDF77",
        "\u26BD \uD83C\uDFC0 \uD83C\uDFC8 \u26BE \uD83C\uDFBE \uD83C\uDFD0 \uD83C\uDFD3 \uD83C\uDFB1 \uD83E\uDD4A \uD83C\uDFAE \uD83C\uDFAF \uD83C\uDFB2 \uD83C\uDFA7 \uD83C\uDFA4 \uD83C\uDFB8 \uD83C\uDFB9 \uD83D\uDE97 \uD83D\uDE95 \uD83D\uDE8C \uD83C\uDFCD \uD83D\uDEB2 \u2708 \uD83D\uDE80 \uD83D\uDE81 \u26F5 \uD83D\uDEA2 \uD83C\uDFE0 \uD83C\uDFDD \uD83C\uDF0D \uD83C\uDF19 \u2600 \u2601 \u26C4 \uD83C\uDF08 \uD83D\uDCF1 \uD83D\uDCBB \uD83D\uDCF7 \uD83D\uDD11 \uD83D\uDCA1 \uD83D\uDCCC"
    };
    private static final String[] TAB = {"\uD83D\uDE00", "\uD83D\uDC4D", "\u2764", "\uD83D\uDC36", "\uD83C\uDF54", "\u26BD"};

    private final Handler h = new Handler(Looper.getMainLooper());
    private final List<TextView> letters = new ArrayList<>();
    private final TextView[] sugg = new TextView[3];
    private List<String> user = new ArrayList<>();
    private SharedPreferences sp;
    private LinearLayout root;
    private TextView shiftKey;
    private PopupWindow pop;
    private Runnable rep;
    private boolean symbols, emoji, secure;
    private int shift, emojiCat;
    private long lastSpace;
    private float d;

    private int p(int dp) { return Math.round(dp * d); }

    private float tintF() { return Math.max(0.3f, sp.getInt("tint", 60) / 60f); }

    private static int col(int alpha, int rgb, float f) {
        int a = Math.max(0, Math.min(255, Math.round(alpha * f)));
        return (a << 24) | (rgb & 0xFFFFFF);
    }

    @Override
    public View onCreateInputView() {
        d = getResources().getDisplayMetrics().density;
        sp = getSharedPreferences("gk", MODE_PRIVATE);
        user = new ArrayList<>(sp.getStringSet("user", new HashSet<String>()));
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(p(6), p(4), p(6), p(8));
        root.setOnApplyWindowInsetsListener((v, ins) -> {
            int b = ins.getInsets(WindowInsets.Type.navigationBars()).bottom;
            v.setPadding(p(6), p(4), p(6), p(8) + b);
            return ins;
        });
        build();
        applyWindow();
        return root;
    }

    @Override
    public void onWindowShown() {
        super.onWindowShown();
        if (sp != null) applyWindow();
    }

    @Override
    public boolean onEvaluateFullscreenMode() { return false; }

    @Override
    public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        if (root == null) return;
        int cls = info.inputType & InputType.TYPE_MASK_CLASS;
        int var = info.inputType & InputType.TYPE_MASK_VARIATION;
        symbols = cls == InputType.TYPE_CLASS_NUMBER || cls == InputType.TYPE_CLASS_PHONE;
        secure = (cls == InputType.TYPE_CLASS_TEXT && (var == InputType.TYPE_TEXT_VARIATION_PASSWORD
                || var == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                || var == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD))
                || (cls == InputType.TYPE_CLASS_NUMBER && var == InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        emoji = false;
        InputConnection ic = getCurrentInputConnection();
        shift = (ic != null && info.inputType != 0 && ic.getCursorCapsMode(info.inputType) != 0) ? 1 : 0;
        user = new ArrayList<>(sp.getStringSet("user", new HashSet<String>()));
        applyWindow();
        build();
    }

    @Override
    public void onFinishInputView(boolean finishingInput) {
        super.onFinishInputView(finishingInput);
        dismissPop();
    }

    // ---------- window: dark smoky glass + live blur ----------
    private void applyWindow() {
        try {
            Window w = getWindow() != null ? getWindow().getWindow() : null;
            if (w == null) return;
            boolean blurOk = true;
            if (Build.VERSION.SDK_INT >= 31) {
                WindowManager wm = getSystemService(WindowManager.class);
                blurOk = wm != null && wm.isCrossWindowBlurEnabled();
            }
            float f = blurOk ? tintF() : 1f;
            GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{col(blurOk ? 0x38 : 0xEE, 0x24211E, f), col(blurOk ? 0x66 : 0xF4, 0x12100E, f)});
            g.setStroke(Math.max(1, Math.round(d * 0.8f)), col(0x33, 0xFFFFFF, 1f));
            w.setFormat(PixelFormat.TRANSLUCENT);
            w.setBackgroundDrawable(g);
            int blur = Math.round(sp.getInt("blur", 80) * d);
            if (Build.VERSION.SDK_INT >= 31 && blur > 0) {
                w.setBackgroundBlurRadius(blur);
                WindowManager.LayoutParams lp = w.getAttributes();
                lp.setBlurBehindRadius(blur);
                w.setAttributes(lp);
                w.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
            }
        } catch (Throwable ignored) { }
    }

    // ---------- drawing ----------
    private GradientDrawable keyBg(int kind) {
        float f = tintF();
        int top, bot;
        switch (kind) {
            case 1: top = col(0x55, 0xA79E91, f); bot = col(0x40, 0x8A8175, f); break;
            case 2: top = col(0xE6, 0x4A5E9E, 1f); bot = col(0xE6, 0x2F3E73, 1f); break;
            case 3: top = col(0x6E, 0xD9D1C4, f); bot = col(0x55, 0xB0A798, f); break;
            default: top = col(0x66, 0xCFC6B8, f); bot = col(0x4D, 0xA89F91, f); break;
        }
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{top, bot});
        g.setCornerRadius(p(14));
        g.setStroke(Math.max(1, Math.round(d * 0.8f)), col(0x44, 0xFFFFFF, Math.min(1f, f)));
        return g;
    }

    private GradientDrawable popBg() {
        GradientDrawable g = new GradientDrawable();
        g.setColor(0xF02A2723);
        g.setCornerRadius(p(14));
        g.setStroke(Math.max(1, Math.round(d * 0.8f)), 0x55FFFFFF);
        return g;
    }

    private TextView key(String label, float weight, int kind, int sp) {
        TextView t = new TextView(this);
        t.setText(label);
        t.setGravity(Gravity.CENTER);
        t.setTextSize(sp);
        t.setTextColor(0xFFF4EFE6);
        t.setShadowLayer(2f, 0f, 1f, 0x66000000);
        t.setBackground(keyBg(kind));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, weight);
        lp.setMargins(p(3), p(3), p(3), p(3));
        t.setLayoutParams(lp);
        return t;
    }

    private TextView circle(String label) {
        TextView t = new TextView(this);
        t.setText(label);
        t.setGravity(Gravity.CENTER);
        t.setTextSize(17);
        t.setTextColor(0xFF3B352B);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(0xE6EADFC8);
        t.setBackground(g);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(p(36), p(36));
        lp.setMargins(p(6), p(4), p(6), p(4));
        t.setLayoutParams(lp);
        return t;
    }

    private LinearLayout newRow(int heightDp) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setLayoutParams(new LinearLayout.LayoutParams(-1, p(heightDp)));
        return r;
    }

    private View spacer(float w) {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(0, -1, w));
        return v;
    }

    // ---------- layout ----------
    private void build() {
        dismissPop();
        root.removeAllViews();
        letters.clear();
        shiftKey = null;
        for (int i = 0; i < 3; i++) sugg[i] = null;

        if (emoji) {
            root.addView(emojiTabs());
            root.addView(emojiGrid());
            LinearLayout b = newRow(50);
            TextView abc = key("ABC", 1.6f, 1, 15);
            tap(abc, () -> { emoji = false; h.post(this::build); }, false);
            TextView sp2 = key("GlassKey", 5f, 3, 12);
            tap(sp2, this::space, false);
            TextView del = key("\u232B", 1.6f, 1, 20);
            tap(del, this::backspace, true);
            b.addView(abc);
            b.addView(sp2);
            b.addView(del);
            root.addView(b);
            return;
        }

        root.addView(toolbar());
        if (sp.getBoolean("numrow", false) && !symbols) root.addView(keyRow(NUM, 0f, false));
        root.addView(keyRow(symbols ? S1 : R1, 0f, !symbols));
        root.addView(keyRow(symbols ? S2 : R2, symbols ? 0f : 0.5f, !symbols));

        LinearLayout r3 = newRow(50);
        if (!symbols) {
            shiftKey = key(shift == 2 ? "\u21EA" : "\u21E7", 1.5f, 1, 20);
            if (shift > 0) shiftKey.setTextColor(0xFF9DC1FF);
            tap(shiftKey, () -> { shift = (shift + 1) % 3; refreshShift(); }, false);
            r3.addView(shiftKey);
        }
        addChars(r3, symbols ? S3 : R3, !symbols);
        TextView del = key("\u232B", 1.5f, 1, 20);
        tap(del, this::backspace, true);
        r3.addView(del);
        root.addView(r3);

        LinearLayout r4 = newRow(50);
        TextView mode = key(symbols ? "ABC" : "?123", 1.6f, 1, 15);
        tap(mode, () -> { symbols = !symbols; h.post(this::build); }, false);
        r4.addView(mode);
        addChars(r4, ",", false);
        TextView space = key("GlassKey", 5f, 3, 12);
        tap(space, this::space, false);
        r4.addView(space);
        addChars(r4, ".", false);
        TextView act = key(actionLabel(), 1.7f, 2, 15);
        tap(act, this::enter, false);
        r4.addView(act);
        root.addView(r4);
        updateSuggestions();
    }

    private LinearLayout toolbar() {
        LinearLayout bar = newRow(44);
        TextView em = circle("\uD83D\uDE00");
        em.setOnClickListener(v -> { emoji = true; h.post(this::build); });
        bar.addView(em);
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            TextView s = new TextView(this);
            s.setGravity(Gravity.CENTER);
            s.setTextSize(16);
            s.setTextColor(0xFFF4EFE6);
            s.setSingleLine(true);
            s.setEllipsize(TextUtils.TruncateAt.END);
            s.setLayoutParams(new LinearLayout.LayoutParams(0, -1, 1f));
            s.setOnClickListener(v -> pick(idx));
            sugg[i] = s;
            bar.addView(s);
        }
        TextView gear = circle("\u2699");
        gear.setOnClickListener(v -> {
            Intent i = new Intent(this, MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        });
        bar.addView(gear);
        return bar;
    }

    private LinearLayout keyRow(String chars, float pad, boolean letter) {
        LinearLayout r = newRow(50);
        if (pad > 0) r.addView(spacer(pad));
        addChars(r, chars, letter);
        if (pad > 0) r.addView(spacer(pad));
        return r;
    }

    private void addChars(LinearLayout r, String chars, boolean letter) {
        for (int i = 0; i < chars.length(); i++) {
            String base = String.valueOf(chars.charAt(i));
            TextView k = key(letter && shift > 0 ? base.toUpperCase(Locale.ROOT) : base, 1f, 0, 21);
            if (letter) {
                k.setTag(base);
                letters.add(k);
            }
            k.setOnTouchListener(new CharTouch(base, letter));
            r.addView(k);
        }
    }

    private void refreshShift() {
        for (TextView t : letters) {
            String b = (String) t.getTag();
            t.setText(shift > 0 ? b.toUpperCase(Locale.ROOT) : b);
        }
        if (shiftKey != null) {
            shiftKey.setText(shift == 2 ? "\u21EA" : "\u21E7");
            shiftKey.setTextColor(shift > 0 ? 0xFF9DC1FF : 0xFFF4EFE6);
        }
    }

    // ---------- emoji ----------
    private LinearLayout emojiTabs() {
        LinearLayout bar = newRow(44);
        for (int i = 0; i < TAB.length; i++) {
            final int idx = i;
            TextView t = new TextView(this);
            t.setText(TAB[i]);
            t.setGravity(Gravity.CENTER);
            t.setTextSize(20);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1f);
            lp.setMargins(p(3), p(4), p(3), p(4));
            t.setLayoutParams(lp);
            if (i == emojiCat) t.setBackground(keyBg(3));
            t.setOnClickListener(v -> { emojiCat = idx; h.post(this::build); });
            bar.addView(t);
        }
        return bar;
    }

    private ScrollView emojiGrid() {
        ScrollView sv = new ScrollView(this);
        sv.setLayoutParams(new LinearLayout.LayoutParams(-1, p(150)));
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        String[] list = CATS[emojiCat].split(" ");
        LinearLayout row = null;
        for (int i = 0; i < list.length; i++) {
            if (i % 8 == 0) {
                row = new LinearLayout(this);
                row.setLayoutParams(new LinearLayout.LayoutParams(-1, p(46)));
                col.addView(row);
            }
            final String e = list[i];
            TextView t = new TextView(this);
            t.setText(e);
            t.setGravity(Gravity.CENTER);
            t.setTextSize(24);
            t.setLayoutParams(new LinearLayout.LayoutParams(0, -1, 1f));
            t.setOnClickListener(v -> {
                haptic(v);
                InputConnection ic = getCurrentInputConnection();
                if (ic != null) ic.commitText(e, 1);
            });
            row.addView(t);
        }
        sv.addView(col);
        return sv;
    }

    // ---------- touch ----------
    private void haptic(View v) {
        if (sp.getBoolean("haptic", true)) v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
    }

    private void tap(View v, Runnable r, boolean repeat) {
        v.setOnTouchListener((x, e) -> {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    x.setAlpha(0.55f);
                    haptic(x);
                    r.run();
                    if (repeat) {
                        rep = () -> { r.run(); h.postDelayed(rep, 50); };
                        h.postDelayed(rep, 400);
                    }
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    x.setAlpha(1f);
                    if (rep != null) h.removeCallbacks(rep);
                    break;
                default:
                    break;
            }
            return true;
        });
    }

    private void dismissPop() {
        if (pop != null) {
            try { pop.dismiss(); } catch (Throwable ignored) { }
            pop = null;
        }
    }

    private void preview(View v, String text) {
        TextView b = new TextView(this);
        b.setText(text);
        b.setGravity(Gravity.CENTER);
        b.setTextSize(28);
        b.setTextColor(0xFFF4EFE6);
        b.setBackground(popBg());
        int w = Math.max(v.getWidth() + p(8), p(48)), hh = p(60);
        PopupWindow pw = new PopupWindow(b, w, hh);
        pw.setTouchable(false);
        pw.setClippingEnabled(false);
        try {
            pw.showAsDropDown(v, (v.getWidth() - w) / 2, -(v.getHeight() + hh));
            pop = pw;
        } catch (Throwable ignored) { }
    }

    private class CharTouch implements View.OnTouchListener {
        private final String base;
        private final boolean letter;
        private String[] alts;
        private LinearLayout altRow;
        private int sel = -1, itemW, popLeft;
        private boolean longShown;
        private Runnable lpr;

        CharTouch(String base, boolean letter) {
            this.base = base;
            this.letter = letter;
        }

        private String label(View v) { return ((TextView) v).getText().toString(); }

        private void cancelLong() { if (lpr != null) h.removeCallbacks(lpr); }

        @Override
        public boolean onTouch(View v, MotionEvent e) {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN: {
                    v.setAlpha(0.6f);
                    haptic(v);
                    longShown = false;
                    sel = -1;
                    dismissPop();
                    preview(v, label(v));
                    String a = ALT.get(base);
                    if (a != null) {
                        boolean up = letter && shift > 0;
                        alts = new String[a.length()];
                        for (int i = 0; i < alts.length; i++) {
                            String s = String.valueOf(a.charAt(i));
                            alts[i] = up ? s.toUpperCase(Locale.ROOT) : s;
                        }
                        lpr = () -> showAlts(v);
                        h.postDelayed(lpr, 380);
                    } else {
                        alts = null;
                    }
                    return true;
                }
                case MotionEvent.ACTION_MOVE:
                    if (longShown && alts != null) {
                        int i = (int) ((e.getRawX() - popLeft) / itemW);
                        sel = Math.max(0, Math.min(alts.length - 1, i));
                        highlight();
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    v.setAlpha(1f);
                    cancelLong();
                    dismissPop();
                    if (longShown && alts != null && sel >= 0) typeText(alts[sel]);
                    else typeText(label(v));
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    v.setAlpha(1f);
                    cancelLong();
                    dismissPop();
                    return true;
                default:
                    return true;
            }
        }

        private void showAlts(View v) {
            longShown = true;
            dismissPop();
            itemW = p(40);
            int hh = p(56);
            LinearLayout row = new LinearLayout(GlassIME.this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setBackground(popBg());
            row.setPadding(p(4), p(4), p(4), p(4));
            for (String s : alts) {
                TextView t = new TextView(GlassIME.this);
                t.setText(s);
                t.setGravity(Gravity.CENTER);
                t.setTextSize(22);
                t.setTextColor(0xFFF4EFE6);
                t.setLayoutParams(new LinearLayout.LayoutParams(itemW, -1));
                row.addView(t);
            }
            altRow = row;
            int[] loc = new int[2];
            v.getLocationOnScreen(loc);
            int sw = getResources().getDisplayMetrics().widthPixels;
            int total = itemW * alts.length + p(8);
            int left = Math.max(p(4), Math.min(sw - total - p(4), loc[0] + v.getWidth() / 2 - total / 2));
            PopupWindow pw = new PopupWindow(row, total, hh);
            pw.setTouchable(false);
            pw.setClippingEnabled(false);
            try {
                pw.showAsDropDown(v, left - loc[0], -(v.getHeight() + hh));
                pop = pw;
            } catch (Throwable ignored) { }
            popLeft = left + p(4);
        }

        private void highlight() {
            if (altRow == null) return;
            for (int i = 0; i < altRow.getChildCount(); i++) {
                altRow.getChildAt(i).setBackground(i == sel ? keyBg(2) : null);
            }
        }
    }

    // ---------- text ----------
    private void typeText(String s) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        ic.commitText(s, 1);
        lastSpace = 0;
        if (shift == 1) { shift = 0; refreshShift(); }
        autoCaps();
        updateSuggestions();
    }

    private void autoCaps() {
        InputConnection ic = getCurrentInputConnection();
        EditorInfo ei = getCurrentInputEditorInfo();
        if (ic == null || ei == null || shift != 0 || symbols) return;
        if (ei.inputType != 0 && ic.getCursorCapsMode(ei.inputType) != 0) {
            shift = 1;
            refreshShift();
        }
    }

    private void space() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        long now = SystemClock.uptimeMillis();
        CharSequence b = ic.getTextBeforeCursor(2, 0);
        if (now - lastSpace < 450 && b != null && b.length() == 2 && b.charAt(1) == ' '
                && Character.isLetterOrDigit(b.charAt(0))) {
            ic.deleteSurroundingText(1, 0);
            ic.commitText(". ", 1);
            lastSpace = 0;
        } else {
            learn(ic);
            ic.commitText(" ", 1);
            lastSpace = now;
        }
        autoCaps();
        updateSuggestions();
    }

    private void backspace() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        CharSequence sel = ic.getSelectedText(0);
        if (sel != null && sel.length() > 0) ic.commitText("", 1);
        else ic.deleteSurroundingText(1, 0);
        updateSuggestions();
    }

    private void enter() {
        InputConnection ic = getCurrentInputConnection();
        EditorInfo ei = getCurrentInputEditorInfo();
        if (ic == null) return;
        learn(ic);
        int a = ei != null ? ei.imeOptions & EditorInfo.IME_MASK_ACTION : 0;
        if (ei != null && (ei.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) == 0
                && a != EditorInfo.IME_ACTION_NONE && a != EditorInfo.IME_ACTION_UNSPECIFIED) {
            ic.performEditorAction(a);
        } else {
            ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
            ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER));
        }
    }

    private String actionLabel() {
        EditorInfo ei = getCurrentInputEditorInfo();
        if (ei == null || (ei.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0) return "\u21B5";
        switch (ei.imeOptions & EditorInfo.IME_MASK_ACTION) {
            case EditorInfo.IME_ACTION_SEARCH: return "Search";
            case EditorInfo.IME_ACTION_GO: return "Go";
            case EditorInfo.IME_ACTION_SEND: return "Send";
            case EditorInfo.IME_ACTION_NEXT: return "Next";
            case EditorInfo.IME_ACTION_DONE: return "Done";
            default: return "\u21B5";
        }
    }

    // ---------- suggestions ----------
    private String currentWord(InputConnection ic) {
        CharSequence b = ic.getTextBeforeCursor(24, 0);
        if (b == null) return "";
        int i = b.length();
        while (i > 0 && (Character.isLetter(b.charAt(i - 1)) || b.charAt(i - 1) == '\'')) i--;
        return b.subSequence(i, b.length()).toString();
    }

    private void learn(InputConnection ic) {
        if (secure) return;
        String w = currentWord(ic).toLowerCase(Locale.ROOT);
        if (w.length() < 3 || WORDS.contains(w) || user.contains(w) || user.size() >= 800) return;
        user.add(w);
        sp.edit().putStringSet("user", new HashSet<>(user)).apply();
    }

    private void updateSuggestions() {
        if (sugg[0] == null || emoji) return;
        InputConnection ic = getCurrentInputConnection();
        String w = (ic == null || secure) ? "" : currentWord(ic);
        String lw = w.toLowerCase(Locale.ROOT);
        List<String> m = new ArrayList<>();
        if (!secure) {
            if (lw.isEmpty()) {
                m.add("I");
                m.add("The");
                m.add("And");
            } else {
                for (String s : user) {
                    if (s.startsWith(lw) && !s.equals(lw) && m.size() < 2) m.add(s);
                }
                for (String s : WORDS) {
                    if (s.startsWith(lw) && !s.equals(lw) && !m.contains(s) && m.size() < 2) m.add(s);
                }
            }
        }
        String[] out = new String[3];
        if (lw.isEmpty()) {
            for (int i = 0; i < 3; i++) out[i] = i < m.size() ? m.get(i) : "";
        } else {
            out[0] = m.size() > 0 ? m.get(0) : "";
            out[1] = w;
            out[2] = m.size() > 1 ? m.get(1) : "";
            if (Character.isUpperCase(w.charAt(0))) {
                for (int i = 0; i < 3; i += 2) {
                    if (!out[i].isEmpty()) out[i] = Character.toUpperCase(out[i].charAt(0)) + out[i].substring(1);
                }
            }
        }
        for (int i = 0; i < 3; i++) {
            sugg[i].setText(out[i]);
            sugg[i].setTag(out[i]);
        }
    }

    private void pick(int i) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null || sugg[i] == null) return;
        String c = (String) sugg[i].getTag();
        if (c == null || c.isEmpty()) return;
        String w = currentWord(ic);
        if (!w.isEmpty()) ic.deleteSurroundingText(w.length(), 0);
        ic.commitText(c + " ", 1);
        lastSpace = SystemClock.uptimeMillis();
        autoCaps();
        updateSuggestions();
    }
}
