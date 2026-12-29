package com.arif.dolbyspk;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class Main implements IXposedHookLoadPackage {
    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!"com.android.settings".equals(lpparam.packageName)) return;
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
            XposedBridge.log("DolbySpk: hook installed");
        } catch (Throwable t) {
            XposedBridge.log("DolbySpk: " + t);
        }
    }
}
