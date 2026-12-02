package top.niunaijun.blackbox.core;

import android.content.pm.PackageManager;

import java.util.LinkedHashSet;
import java.util.Set;

import top.niunaijun.blackbox.BlackBoxCore;
import top.niunaijun.blackbox.entity.pm.InstallResult;

/**
 * Bridges Google components already installed on the host device into one
 * BlackBox virtual user. Proprietary Google APKs are not bundled or downloaded.
 */
public class GmsCore {
    private static final String TAG = "GmsCore";

    private static final LinkedHashSet<String> GOOGLE_APP = new LinkedHashSet<>();
    private static final LinkedHashSet<String> GOOGLE_SERVICE = new LinkedHashSet<>();
    public static final String GMS_PKG = "com.google.android.gms";
    public static final String GSF_PKG = "com.google.android.gsf";
    public static final String VENDING_PKG = "com.android.vending";

    static {
        // Keep the installation order deterministic: Play services, framework,
        // then Play Store and optional Google applications.
        GOOGLE_SERVICE.add(GMS_PKG);
        GOOGLE_SERVICE.add(GSF_PKG);
        GOOGLE_SERVICE.add("com.google.android.gsf.login");
        GOOGLE_SERVICE.add("com.google.android.backuptransport");
        GOOGLE_SERVICE.add("com.google.android.backup");
        GOOGLE_SERVICE.add("com.google.android.configupdater");
        GOOGLE_SERVICE.add("com.google.android.syncadapters.contacts");
        GOOGLE_SERVICE.add("com.google.android.feedback");
        GOOGLE_SERVICE.add("com.google.android.onetimeinitializer");
        GOOGLE_SERVICE.add("com.google.android.partnersetup");
        GOOGLE_SERVICE.add("com.google.android.setupwizard");
        GOOGLE_SERVICE.add("com.google.android.syncadapters.calendar");

        GOOGLE_APP.add(VENDING_PKG);
        GOOGLE_APP.add("com.google.android.play.games");
        GOOGLE_APP.add("com.google.android.wearable.app");
        GOOGLE_APP.add("com.google.android.wearable.app.cn");
    }

    public static boolean isGoogleService(String packageName) {
        return GOOGLE_SERVICE.contains(packageName);
    }

    public static boolean isGoogleAppOrService(String str) {
        return GOOGLE_APP.contains(str) || GOOGLE_SERVICE.contains(str);
    }

    private static boolean isHostPackageAvailable(String packageName) {
        try {
            BlackBoxCore.getContext().getPackageManager().getApplicationInfo(packageName, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    private static InstallResult installPackages(Set<String> list, int userId) {
        BlackBoxCore blackBoxCore = BlackBoxCore.get();
        for (String packageName : list) {
            if (blackBoxCore.isInstalled(packageName, userId)) {
                continue;
            }
            if (!isHostPackageAvailable(packageName)) {
                // Optional companion apps may not exist on every device.
                if (GMS_PKG.equals(packageName) || GSF_PKG.equals(packageName)
                        || VENDING_PKG.equals(packageName)) {
                    return new InstallResult().installError(packageName,
                            "Thiếu thành phần Google bắt buộc trên điện thoại: " + packageName);
                }
                continue;
            }
            InstallResult installResult = blackBoxCore.installPackageAsUser(packageName, userId);
            if (!installResult.success) {
                return installResult;
            }
        }
        return new InstallResult();
    }

    private static void uninstallPackages(Set<String> list, int userId) {
        BlackBoxCore blackBoxCore = BlackBoxCore.get();
        for (String packageName : list) {
            blackBoxCore.uninstallPackageAsUser(packageName, userId);
        }
    }

    public static InstallResult installGApps(int userId) {
        // Fail clearly instead of reporting success when the host has no GMS.
        String[] requiredPackages = {GMS_PKG, GSF_PKG, VENDING_PKG};
        for (String packageName : requiredPackages) {
            if (!isHostPackageAvailable(packageName)) {
                return new InstallResult().installError(packageName,
                        "Điện thoại chưa có đầy đủ Google Play Services, Google Services Framework và CH Play. "
                                + "Sang Rề Clone không tự phân phối các APK Google độc quyền.");
            }
        }

        LinkedHashSet<String> googleApps = new LinkedHashSet<>();
        googleApps.addAll(GOOGLE_SERVICE);
        googleApps.addAll(GOOGLE_APP);

        InstallResult installResult = installPackages(googleApps, userId);
        if (!installResult.success) {
            uninstallGApps(userId);
            return installResult;
        }
        return installResult;
    }

    public static void uninstallGApps(int userId) {
        uninstallPackages(GOOGLE_SERVICE, userId);
        uninstallPackages(GOOGLE_APP, userId);
    }

    public static void remove(String packageName) {
        GOOGLE_SERVICE.remove(packageName);
        GOOGLE_APP.remove(packageName);
    }

    public static boolean isSupportGms() {
        return isHostPackageAvailable(GMS_PKG)
                && isHostPackageAvailable(GSF_PKG)
                && isHostPackageAvailable(VENDING_PKG);
    }

    public static boolean isInstalledGoogleService(int userId) {
        return BlackBoxCore.get().isInstalled(GMS_PKG, userId)
                && BlackBoxCore.get().isInstalled(GSF_PKG, userId)
                && BlackBoxCore.get().isInstalled(VENDING_PKG, userId);
    }
}
