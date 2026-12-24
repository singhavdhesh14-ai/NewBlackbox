package top.niunaijun.blackbox.fake.service;

import android.content.Context;
import android.os.IBinder;
import android.view.inputmethod.EditorInfo;

import java.lang.reflect.Method;

import black.android.os.BRServiceManager;
import top.niunaijun.blackbox.BlackBoxCore;
import top.niunaijun.blackbox.fake.hook.BinderInvocationStub;
import top.niunaijun.blackbox.fake.hook.MethodHook;
import top.niunaijun.blackbox.fake.hook.ProxyMethod;
import top.niunaijun.blackbox.fake.hook.ScanClass;


@ScanClass(IInputMethodManagerProxy.class)
public class IInputMethodManagerProxy extends BinderInvocationStub {
    public static final String TAG = "IInputMethodManagerProxy";

    public IInputMethodManagerProxy() {
        super(BRServiceManager.get().getService(Context.INPUT_METHOD_SERVICE));
    }

    @Override
    protected Object getWho() {
        return BRServiceManager.get().getService(Context.INPUT_METHOD_SERVICE);
    }

    @Override
    protected void inject(Object baseInvocation, Object proxyInvocation) {
        replaceSystemService(Context.INPUT_METHOD_SERVICE);
    }

    @Override
    public boolean isBadEnv() {
        return false;
    }

    // The keyboard service rejects a package name that does not match the real uid
    private static void useHostPackage(Object[] args) {
        if (args == null) return;
        for (Object arg : args) {
            if (arg instanceof EditorInfo) {
                ((EditorInfo) arg).packageName = BlackBoxCore.getHostPkg();
            }
        }
    }

    @ProxyMethod("startInputOrWindowGainedFocus")
    public static class StartInputOrWindowGainedFocus extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            useHostPackage(args);
            return method.invoke(who, args);
        }
    }

    @ProxyMethod("startInputOrWindowGainedFocusAsync")
    public static class StartInputOrWindowGainedFocusAsync extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            useHostPackage(args);
            return method.invoke(who, args);
        }
    }
}
