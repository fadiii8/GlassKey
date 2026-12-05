package dev.whoisfadi.glasskey;

import android.inputmethodservice.InputMethodService;
import android.util.Log;
import android.view.View;

import java.lang.reflect.Method;

import io.github.libxposed.api.XposedModule;

/** LSPosed entry point. Hooks are deliberately scoped to Samsung Honeyboard. */
public class HookEntry extends XposedModule {
    static final String TAG = "GlassKey";
    static final String TARGET = "com.samsung.android.honeyboard";

    @Override
    public void onModuleLoaded(ModuleLoadedParam param) {
        Log.i(TAG, "GlassKey loaded; process=" + param.getProcessName());
    }

    @Override
    public void onPackageReady(PackageReadyParam param) {
        final String packageName = param.getPackageName();
        if ("dev.whoisfadi.glasskey".equals(packageName)) {
            try {
                Class<?> status = param.getClassLoader().loadClass(
                        "dev.whoisfadi.glasskey.ModuleStatus");
                hook(status.getDeclaredMethod("isActive"))
                        .intercept(chain -> Boolean.TRUE);
            } catch (Throwable t) {
                Log.e(TAG, "Could not expose module status", t);
            }
            return;
        }
        if (!TARGET.equals(packageName)) return;

        hookServiceMethod("onWindowShown");
        hookServiceMethod("onStartInputView", android.view.inputmethod.EditorInfo.class,
                boolean.class);
        hookSetInputView();
        Log.i(TAG, "Samsung Honeyboard hooks installed");
    }

    private void hookServiceMethod(String name, Class<?>... args) {
        try {
            Method method = InputMethodService.class.getDeclaredMethod(name, args);
            hook(method).intercept(chain -> {
                Object result = chain.proceed();
                scheduleApply((InputMethodService) chain.getThisObject());
                return result;
            });
            Log.i(TAG, "Hooked InputMethodService." + name);
        } catch (Throwable t) {
            Log.e(TAG, "Unable to hook " + name, t);
        }
    }

    private void hookSetInputView() {
        try {
            Method method = InputMethodService.class.getDeclaredMethod("setInputView", View.class);
            hook(method).intercept(chain -> {
                Object result = chain.proceed();
                scheduleApply((InputMethodService) chain.getThisObject());
                return result;
            });
            Log.i(TAG, "Hooked InputMethodService.setInputView");
        } catch (Throwable t) {
            Log.e(TAG, "Unable to hook setInputView", t);
        }
    }

    private void scheduleApply(InputMethodService service) {
        try {
            View target = service.getWindow() != null && service.getWindow().getWindow() != null
                    ? service.getWindow().getWindow().getDecorView() : null;
            if (target == null) return;
            target.post(() -> {
                try {
                    View root = service.getWindow() != null && service.getWindow().getWindow() != null
                            ? service.getWindow().getWindow().getDecorView() : target;
                    Glass.apply(service, root);
                } catch (Throwable t) {
                    Log.e(TAG, "Could not apply glass after layout", t);
                }
            });
        } catch (Throwable t) {
            Log.e(TAG, "Could not schedule glass application", t);
        }
    }
}
