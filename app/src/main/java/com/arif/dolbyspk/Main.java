package com.arif.dolbyspk;

import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/** Makes SoundAlive believe wired headphones are connected. Only framework methods are hooked. */
public class Main implements IXposedHookLoadPackage {
    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!"com.sec.android.app.soundalive".equals(lpparam.packageName)) return;

        hook(AudioDeviceInfo.class, "getType", new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                if ((Integer) param.getResult() == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER) {
                    log("getType speaker -> headphones");
                    param.setResult(AudioDeviceInfo.TYPE_WIRED_HEADPHONES);
                }
            }
        });
        hook(AudioManager.class, "isWiredHeadsetOn", new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                log("isWiredHeadsetOn -> true");
                param.setResult(true);
            }
        });
        hook(AudioManager.class, "getDevicesForStream", int.class, new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                log("getDevicesForStream was " + param.getResult());
                // 0x2 = speaker, 0x8 = wired headphone
                if ((Integer) param.getResult() == 0x2) param.setResult(0x8);
            }
        });
        // Samsung-only method. 4 means wired headphones/headset under either numbering.
        try {
            int n = XposedBridge.hookAllMethods(AudioManager.class, "semGetCurrentDeviceType",
                    new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    log("semGetCurrentDeviceType was " + param.getResult());
                    if (Integer.valueOf(2).equals(param.getResult())) param.setResult(4);
                }
            }).size();
            log("semGetCurrentDeviceType methods: " + n);
        } catch (Throwable t) {
            log("sem: " + t);
        }
        log("v5 hooks installed");
    }

    private static void hook(Class<?> c, String name, Object... typesAndCallback) {
        try {
            XposedHelpers.findAndHookMethod(c, name, typesAndCallback);
        } catch (Throwable t) {
            log(name + ": " + t);
        }
    }

    private static void log(String s) {
        XposedBridge.log("DolbySpk: " + s);
    }
}
