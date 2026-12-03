package top.niunaijun.blackbox.core;

import android.util.Log;

import top.niunaijun.blackbox.BlackBoxCore;
import top.niunaijun.blackbox.app.BActivityThread;

/**
 * Created by Milk on 4/30/21.
 */
public class CrashHandler implements Thread.UncaughtExceptionHandler {
    private static final String TAG = "BlackBoxGuestCrash";
    private Thread.UncaughtExceptionHandler mDefaultHandler;

    public static void create() {
        new CrashHandler();
    }

    public CrashHandler() {
        mDefaultHandler = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(this);
    }

    @Override
    public void uncaughtException(Thread t, Throwable e) {
        Log.e(TAG, "Unhandled exception in virtual app process. thread="
                + (t == null ? "unknown" : t.getName())
                + ", guestPackage=" + BActivityThread.getAppPackageName()
                + ", guestProcess=" + BActivityThread.getAppProcessName()
                + ", userId=" + BActivityThread.getUserId(), e);
        if (BlackBoxCore.get().getExceptionHandler() != null) {
            BlackBoxCore.get().getExceptionHandler().uncaughtException(t, e);
        }
        if (mDefaultHandler != null) {
            mDefaultHandler.uncaughtException(t, e);
        }
    }
}
