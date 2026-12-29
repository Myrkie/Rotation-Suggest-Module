package com.myrkur

import android.util.Log
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage
import java.util.Collections
import java.util.WeakHashMap

class RotationSuggestHook : IXposedHookLoadPackage {

    companion object {
        private const val TAG = "RotationSuggest"

        private val installedLoaders = Collections.synchronizedSet(Collections.newSetFromMap(WeakHashMap<ClassLoader, Boolean>()))
    }

    override fun handleLoadPackage(
        lpparam: XC_LoadPackage.LoadPackageParam
    ) {
        if (lpparam.packageName != "com.android.systemui") return
        if (lpparam.processName != "com.android.systemui") return

        val loader = lpparam.classLoader

        try {
            XposedHelpers.findClass("com.android.systemui.navigationbar.RotationButtonController", loader)
        } catch (t: Throwable) {
            XposedBridge.log("$TAG: Not a valid SystemUI classloader: ${t.message}")
            return
        }

        synchronized(installedLoaders) {
            if (!installedLoaders.add(loader)) {
                XposedBridge.log("$TAG: Hooks already installed for this classloader")
                return
            }
        }

        XposedBridge.log("$TAG: Confirmed SystemUI classloader")
        XposedBridge.log("$TAG: Starting hooks")

        for (hook in SystemUiHookRegistry.HookRegistry.allHooks()) {
            try {
                Log.d(TAG, "Applying ${hook.hookName}")

                XposedBridge.log(
                    "$TAG: Applying ${hook.hookName} to " +
                            "${hook.className}#${hook.methodName}"
                )

                hook.apply(loader)

                XposedBridge.log("$TAG: Successfully installed ${hook.hookName}")
            } catch (t: Throwable) {
                Log.e(TAG, "Failed to apply ${hook.hookName}", t)
                XposedBridge.log("$TAG: Failed to apply ${hook.hookName}")
                XposedBridge.log(t)
            }
        }
    }
}