package com.sevtinge.hyperceiler.module.hook.systemframework;

import com.sevtinge.hyperceiler.module.base.BaseHook;

public class AllowDisableProtectedPackage extends BaseHook {
    @Override
    public void init() throws NoSuchMethodException {
        findAndHookMethod("com.android.server.pm.ProtectedPackages", "isPackageStateProtected",
                int.class, String.class, new MethodHook() {
                    @Override
                    protected void before(MethodHookParam param) {
                        for (StackTraceElement element : Thread.currentThread().getStackTrace()) {
                            if ("com.android.server.pm.PackageManagerService".equals(element.getClassName())
                                    && "setEnabledSettings".equals(element.getMethodName())) {
                                param.setResult(false);
                                return;
                            }
                        }
                    }
                });
    }
}
