package dev.whoisfadi.glasskey;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;

import java.util.Map;
import java.util.WeakHashMap;

final class Glass {
    private static final int BLUR_DP = 40;
    private static final int KEY_RADIUS_DP = 12;
    private static final Map<View, Boolean> DONE = new WeakHashMap<>();
    private static final Map<View, Boolean> ROOTS = new WeakHashMap<>();

    static void apply(InputMethodService ims, View input) {
        if (input == null) return;
        Context c = ims;
        float d = c.getResources().getDisplayMetrics().density;
        boolean dark = (c.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;

        // 1) Window: translucent glass panel + live background blur.
        Window w = ims.getWindow() != null ? ims.getWindow().getWindow() : null;
        if (w != null) {
            w.setBackgroundDrawable(panel(dark, d));
            if (Build.VERSION.SDK_INT >= 31) {
                w.setBackgroundBlurRadius((int) (BLUR_DP * d));
                android.view.WindowManager.LayoutParams lp = w.getAttributes();
                lp.setBlurBehindRadius((int) (20 * d));
                w.setAttributes(lp);
                w.addFlags(android.view.WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
            }
        }

        // 2) Views: clear opaque backgrounds, turn key-like views into glass keys.
        input.setBackgroundColor(Color.TRANSPARENT);
        final Drawable.ConstantState keyState = key(dark, d).getConstantState();
        final int[] rootSize = new int[]{input.getWidth(), input.getHeight()};
        walk(input, keyState, rootSize);

        if (ROOTS.containsKey(input)) return;
        ROOTS.put(input, Boolean.TRUE);
        input.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override public void onGlobalLayout() {
                rootSize[0] = input.getWidth();
                rootSize[1] = input.getHeight();
                walk(input, keyState, rootSize);
            }
        });
    }

    private static void walk(View v, Drawable.ConstantState key, int[] root) {
        if (v == null) return;
        boolean isGroup = v instanceof ViewGroup;
        if (!DONE.containsKey(v)) {
            Drawable bg = v.getBackground();
            if (bg != null) {
                boolean small = root[0] > 0 && v.getWidth() > 0
                        && v.getWidth() < root[0] / 3 && v.getHeight() < root[1] / 2;
                if (!isGroup && small && (v.isClickable() || v.hasOnClickListeners())) {
                    v.setBackground(key.newDrawable());
                } else if (bg instanceof ColorDrawable) {
                    v.setBackgroundColor(Color.TRANSPARENT);
                }
            }
            DONE.put(v, Boolean.TRUE);
        }
        if (isGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) walk(g.getChildAt(i), key, root);
        }
    }

    static Drawable panel(boolean dark, float d) {
        GradientDrawable fill = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                dark ? new int[]{0x66303030, 0x99181818} : new int[]{0x66FFFFFF, 0x44FFFFFF});
        GradientDrawable edge = new GradientDrawable();
        edge.setColor(Color.TRANSPARENT);
        edge.setStroke(Math.max(1, (int) d), 0x55FFFFFF);
        return new LayerDrawable(new Drawable[]{fill, edge});
    }

    static GradientDrawable key(boolean dark, float d) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                dark ? new int[]{0x66FFFFFF, 0x33FFFFFF} : new int[]{0x99FFFFFF, 0x55FFFFFF});
        g.setCornerRadius(KEY_RADIUS_DP * d);
        g.setStroke(Math.max(1, (int) d), 0x66FFFFFF);
        return g;
    }

    /** Glass panel + live blur for a window we own (the GlassKey keyboard). */
    static void window(Window w, boolean dark, float d) {
        w.setFormat(android.graphics.PixelFormat.TRANSLUCENT);
        w.setBackgroundDrawable(panel(dark, d));
        if (Build.VERSION.SDK_INT >= 31) {
            w.setBackgroundBlurRadius((int) (BLUR_DP * d));
            android.view.WindowManager.LayoutParams lp = w.getAttributes();
            lp.setBlurBehindRadius((int) (20 * d));
            w.setAttributes(lp);
            w.addFlags(android.view.WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
        }
    }

    private Glass() {}
}
