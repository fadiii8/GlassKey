package dev.whoisfadi.glasskey;

import android.content.res.Configuration;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.LinearLayout;
import android.widget.TextView;

public class GlassIME extends InputMethodService {
    private static final String R1 = "qwertyuiop", R2 = "asdfghjkl", R3 = "zxcvbnm";
    private static final String S1 = "1234567890", S2 = "@#$%&-+()/", S3 = "*\"':;!?";

    private final Handler h = new Handler(Looper.getMainLooper());
    private Runnable rep;
    private LinearLayout root;
    private boolean symbols, dark;
    private int shift; // 0 off, 1 once, 2 caps lock
    private float d;

    private int p(int dp) { return Math.round(dp * d); }

    @Override
    public View onCreateInputView() {
        d = getResources().getDisplayMetrics().density;
        dark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(p(4), p(8), p(4), p(8));
        build();
        glassWindow();
        return root;
    }

    @Override
    public void onWindowShown() {
        super.onWindowShown();
        glassWindow();
    }

    @Override
    public boolean onEvaluateFullscreenMode() { return false; }

    @Override
    public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        if (root == null) return;
        int cls = info.inputType & InputType.TYPE_MASK_CLASS;
        symbols = cls == InputType.TYPE_CLASS_NUMBER || cls == InputType.TYPE_CLASS_PHONE;
        InputConnection ic = getCurrentInputConnection();
        shift = (ic != null && info.inputType != 0 && ic.getCursorCapsMode(info.inputType) != 0) ? 1 : 0;
        build();
    }

    private void glassWindow() {
        try {
            Window w = getWindow() != null ? getWindow().getWindow() : null;
            if (w != null) Glass.window(w, dark, d);
        } catch (Throwable ignored) { }
    }

    private void build() {
        root.removeAllViews();
        root.addView(row(symbols ? S1 : R1, 0f));
        root.addView(row(symbols ? S2 : R2, symbols ? 0f : 0.5f));

        LinearLayout r3 = newRow();
        if (!symbols) {
            TextView sh = special(shift == 2 ? "\u21EA" : "\u21E7", 1.5f);
            if (shift > 0) sh.setTextColor(0xFF6EA8FF);
            tap(sh, () -> { shift = (shift + 1) % 3; h.post(this::build); }, false);
            r3.addView(sh);
        }
        addChars(r3, symbols ? S3 : R3);
        TextView del = special("\u232B", 1.5f);
        tap(del, this::backspace, true);
        r3.addView(del);
        root.addView(r3);

        LinearLayout r4 = newRow();
        TextView mode = special(symbols ? "ABC" : "?123", 1.6f);
        mode.setTextSize(15);
        tap(mode, () -> { symbols = !symbols; h.post(this::build); }, false);
        r4.addView(mode);
        addChars(r4, ",");
        TextView space = special("GlassKey", 5f);
        space.setTextSize(12);
        space.setAlpha(0.9f);
        tap(space, () -> commit(" "), false);
        r4.addView(space);
        addChars(r4, ".");
        TextView ent = special("\u21B5", 1.6f);
        tap(ent, this::enter, false);
        r4.addView(ent);
        root.addView(r4);
    }

    private LinearLayout row(String chars, float pad) {
        LinearLayout r = newRow();
        if (pad > 0) r.addView(spacer(pad));
        addChars(r, chars);
        if (pad > 0) r.addView(spacer(pad));
        return r;
    }

    private View spacer(float w) {
        return new View(this) {{ setLayoutParams(new LinearLayout.LayoutParams(0, -1, w)); }};
    }

    private LinearLayout newRow() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setLayoutParams(new LinearLayout.LayoutParams(-1, p(52)));
        return r;
    }

    private void addChars(LinearLayout r, String chars) {
        for (int i = 0; i < chars.length(); i++) {
            String c = String.valueOf(chars.charAt(i));
            if (!symbols && shift > 0) c = c.toUpperCase();
            final String out = c;
            TextView k = special(out, 1f);
            tap(k, () -> { commit(out); if (shift == 1) { shift = 0; h.post(this::build); } }, false);
            r.addView(k);
        }
    }

    private TextView special(String label, float weight) {
        TextView t = new TextView(this);
        t.setText(label);
        t.setGravity(Gravity.CENTER);
        t.setTextSize(20);
        t.setTextColor(dark ? 0xFFFFFFFF : 0xFF1A1A1A);
        t.setBackground(Glass.key(dark, d));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, weight);
        lp.setMargins(p(3), p(3), p(3), p(3));
        t.setLayoutParams(lp);
        return t;
    }

    private void tap(View v, Runnable r, boolean repeat) {
        v.setOnTouchListener((x, e) -> {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    x.setAlpha(0.55f);
                    x.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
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

    private void commit(String s) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.commitText(s, 1);
    }

    private void backspace() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        CharSequence sel = ic.getSelectedText(0);
        if (sel != null && sel.length() > 0) ic.commitText("", 1);
        else ic.deleteSurroundingText(1, 0);
    }

    private void enter() {
        InputConnection ic = getCurrentInputConnection();
        EditorInfo ei = getCurrentInputEditorInfo();
        if (ic == null) return;
        int a = ei != null ? ei.imeOptions & EditorInfo.IME_MASK_ACTION : 0;
        if (ei != null && (ei.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) == 0
                && a != EditorInfo.IME_ACTION_NONE && a != EditorInfo.IME_ACTION_UNSPECIFIED) {
            ic.performEditorAction(a);
        } else {
            ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
            ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER));
        }
    }
}
