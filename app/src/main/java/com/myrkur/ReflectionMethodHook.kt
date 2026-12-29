package com.myrkur

import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedHelpers

class ReflectionMethodHook(
    val hookName: String,
    val className: String,
    val methodName: String,
    val parameterTypes: Array<Class<*>>,
    val beforeHook: ((XC_MethodHook.MethodHookParam) -> Unit)? = null,
    val afterHook: ((XC_MethodHook.MethodHookParam) -> Unit)? = null
) {

    fun apply(classLoader: ClassLoader) {
        XposedHelpers.findAndHookMethod(
            className,
            classLoader,
            methodName,
            *parameterTypes,
            object : XC_MethodHook() {

                override fun beforeHookedMethod(param: MethodHookParam) {
                    beforeHook?.invoke(param)
                }

                override fun afterHookedMethod(param: MethodHookParam) {
                    afterHook?.invoke(param)
                }
            }
        )
    }
}