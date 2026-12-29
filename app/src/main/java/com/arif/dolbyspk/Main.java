package com.arif.dolbyspk;

import android.view.View;
import android.view.ViewGroup;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class Main implements IXposedHookLoadPackage {
    private static void enable(View v) {
        v.setEnabled(true);
        v.setAlpha(1f);
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) enable(g.getChildAt(i));
        }
    }

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!"com.sec.android.app.soundalive".equals(lpparam.packageName)) return;
        try {
            XposedHelpers.findAndHookMethod("androidx.preference.Preference",
                    lpparam.classLoader, "isEnabled", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    Object key = XposedHelpers.callMethod(param.thisObject, "getKey");
                    if (key != null && key.toString().toLowerCase().contains("dolby")) {
                        XposedBridge.log("DolbySpk: enable " + key);
                        param.setResult(true);
                    }
                }
            });
            XposedHelpers.findAndHookMethod("androidx.preference.Preference",
                    lpparam.classLoader, "onBindViewHolder",
                    "androidx.preference.PreferenceViewHolder", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    Object key = XposedHelpers.callMethod(param.thisObject, "getKey");
                    Object title = XposedHelpers.callMethod(param.thisObject, "getTitle");
                    XposedBridge.log("DolbySpk: bind " + key + " | " + title
                            + " | " + param.thisObject.getClass().getName());
                    if (String.valueOf(key).toLowerCase().contains("dolby")
                            || String.valueOf(title).contains("Dolby")) {
                        enable((View) XposedHelpers.getObjectField(param.args[0], "itemView"));
                    }
                }
            });
            XposedBridge.log("DolbySpk: hook installed");
        } catch (Throwable t) {
            XposedBridge.log("DolbySpk: " + t);
        }
    }
}
