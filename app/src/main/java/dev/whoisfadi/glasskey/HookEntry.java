package dev.whoisfadi.glasskey;

import android.inputmethodservice.InputMethodService;
import android.util.Log;
import android.view.View;

import java.lang.reflect.Method;

import io.github.libxposed.api.XposedModule;

public class HookEntry extends XposedModule {
    static final String TAG = "GlassKey";
    static final String TARGET = "com.samsung.android.honeyboard";

    @Override
    public void onModuleLoaded(ModuleLoadedParam param) {
        Log.i(TAG, "module loaded in " + param.getProcessName());
    }

    @Override
    public void onPackageReady(PackageReadyParam param) {
        Log.i(TAG, "package ready: " + param.getPackageName());
        if ("dev.whoisfadi.glasskey".equals(param.getPackageName())) {
            try {
                Class<?> c = param.getClassLoader().loadClass("dev.whoisfadi.glasskey.ModuleStatus");
                hook(c.getDeclaredMethod("isActive")).intercept(chain -> Boolean.TRUE);
            } catch (Throwable t) {
                Log.e(TAG, "status hook failed", t);
            }
            return;
        }
        if (!TARGET.equals(param.getPackageName())) return;
        try {
            Method shown = InputMethodService.class.getDeclaredMethod("onWindowShown");
            hook(shown).intercept(chain -> {
                Object result = chain.proceed();
                try {
                    InputMethodService ims = (InputMethodService) chain.getThisObject();
                    Log.i(TAG, "onWindowShown");
                    if (ims.getWindow() != null && ims.getWindow().getWindow() != null) {
                        Glass.apply(ims, ims.getWindow().getWindow().getDecorView());
                    }
                } catch (Throwable t) {
                    Log.e(TAG, "shown apply failed", t);
                }
                return result;
            });
        } catch (Throwable t) {
            Log.e(TAG, "hook onWindowShown failed", t);
        }
        try {
            // setInputView is final in the framework, so Samsung cannot override it.
            Method m = InputMethodService.class.getDeclaredMethod("setInputView", View.class);
            hook(m).intercept(chain -> {
                Object result = chain.proceed();
                try {
                    Log.i(TAG, "setInputView");
                    Glass.apply((InputMethodService) chain.getThisObject(), (View) chain.getArg(0));
                } catch (Throwable t) {
                    Log.e(TAG, "apply failed", t);
                }
                return result;
            });
            Log.i(TAG, "hooked " + TARGET);
        } catch (Throwable t) {
            Log.e(TAG, "hook failed", t);
        }
    }
}
