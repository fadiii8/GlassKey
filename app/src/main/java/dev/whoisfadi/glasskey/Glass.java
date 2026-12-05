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
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.Executor;

/** Applies a translucent glass treatment to the Samsung IME window. */
final class Glass {
    private static final String TAG = "GlassKey";
    private static final int BLUR_DP = 48;
    private static final int BLUR_BEHIND_DP = 36;
    private static final int KEY_RADIUS_DP = 12;
    private static final Map<View, Boolean> ROOTS = new WeakHashMap<>();
    private static final Map<View, Boolean> STYLED_KEYS = new WeakHashMap<>();
    private static final Map<Window, Boolean> BLUR_LISTENERS = new WeakHashMap<>();

    static void apply(InputMethodService ims, View input) {
        if (input == null) return;
        Context context = ims;
        float density = context.getResources().getDisplayMetrics().density;
        boolean dark = (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;

        Window window = ims.getWindow() != null ? ims.getWindow().getWindow() : null;
        if (window != null) configureWindow(window, dark, density);

        Drawable.ConstantState keyState = key(dark, density).getConstantState();
        int[] rootSize = new int[]{input.getWidth(), input.getHeight()};
        input.setBackgroundColor(Color.TRANSPARENT);
        walk(input, keyState, rootSize);

        if (!ROOTS.containsKey(input)) {
            ROOTS.put(input, Boolean.TRUE);
            input.getViewTreeObserver().addOnGlobalLayoutListener(
                    new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override public void onGlobalLayout() {
                    if (!input.isAttachedToWindow()) return;
                    rootSize[0] = input.getWidth();
                    rootSize[1] = input.getHeight();
                    walk(input, keyState, rootSize);
                }
            });
        }
    }

    private static void configureWindow(Window window, boolean dark, float density) {
        window.setFormat(android.graphics.PixelFormat.TRANSLUCENT);
        window.setBackgroundDrawable(panel(dark));
        window.getDecorView().setBackgroundColor(Color.TRANSPARENT);

        if (Build.VERSION.SDK_INT < 31) {
            Log.w(TAG, "Live cross-window blur requires Android 12 or newer");
            return;
        }

        WindowManager manager = (WindowManager) window.getContext()
                .getSystemService(Context.WINDOW_SERVICE);
        boolean enabled = manager != null && manager.isCrossWindowBlurEnabled();
        applyBlurFlags(window, enabled, density);

        if (manager != null && !BLUR_LISTENERS.containsKey(window)) {
            BLUR_LISTENERS.put(window, Boolean.TRUE);
            Executor executor = command -> window.getDecorView().post(command);
            manager.addCrossWindowBlurEnabledListener(executor, isEnabled -> {
                if (!window.getDecorView().isAttachedToWindow()) return;
                applyBlurFlags(window, isEnabled, density);
                window.getDecorView().invalidate();
                Log.i(TAG, "Cross-window blur changed: " + isEnabled);
            });
        }
        Log.i(TAG, "Cross-window blur enabled=" + enabled);
    }

    private static void applyBlurFlags(Window window, boolean enabled, float density) {
        int backgroundRadius = enabled ? Math.round(BLUR_DP * density) : 0;
        int behindRadius = enabled ? Math.round(BLUR_BEHIND_DP * density) : 0;
        window.setBackgroundBlurRadius(backgroundRadius);
        WindowManager.LayoutParams params = window.getAttributes();
        params.setBlurBehindRadius(behindRadius);
        window.setAttributes(params);
        if (enabled) {
            window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
        }
    }

    private static void walk(View view, Drawable.ConstantState keyState, int[] root) {
        if (view == null) return;
        boolean group = view instanceof ViewGroup;
        Drawable background = view.getBackground();
        if (group) {
            // Large Samsung keyboard containers must stay translucent for blur to show through.
            if (background != null) view.setBackgroundColor(Color.TRANSPARENT);
        } else {
            boolean keySized = root[0] > 0 && root[1] > 0 && view.getWidth() > 0
                    && view.getWidth() < root[0] / 3 && view.getHeight() < root[1] / 2;
            boolean clickable = view.isClickable() || view.hasOnClickListeners();
            if (keySized && clickable && keyState != null && !STYLED_KEYS.containsKey(view)) {
                view.setBackground(keyState.newDrawable());
                STYLED_KEYS.put(view, Boolean.TRUE);
            } else if (background instanceof ColorDrawable) {
                view.setBackgroundColor(Color.TRANSPARENT);
            }
        }
        if (group) {
            ViewGroup container = (ViewGroup) view;
            for (int i = 0; i < container.getChildCount(); i++) {
                walk(container.getChildAt(i), keyState, root);
            }
        }
    }

    private static Drawable panel(boolean dark) {
        GradientDrawable fill = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                dark ? new int[]{0x66303030, 0x99181818}
                        : new int[]{0x66FFFFFF, 0x44FFFFFF});
        GradientDrawable edge = new GradientDrawable();
        edge.setColor(Color.TRANSPARENT);
        edge.setStroke(1, 0x55FFFFFF);
        return new LayerDrawable(new Drawable[]{fill, edge});
    }

    private static GradientDrawable key(boolean dark, float density) {
        GradientDrawable drawable = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                dark ? new int[]{0x66FFFFFF, 0x33FFFFFF}
                        : new int[]{0x99FFFFFF, 0x55FFFFFF});
        drawable.setCornerRadius(KEY_RADIUS_DP * density);
        drawable.setStroke(Math.max(1, Math.round(density)), 0x66FFFFFF);
        return drawable;
    }

    private Glass() { }
}
