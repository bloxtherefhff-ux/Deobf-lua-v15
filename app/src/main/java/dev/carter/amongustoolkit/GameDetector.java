package dev.carter.amongustoolkit;
import android.content.Context;
public final class GameDetector {
    private static final String PACKAGE_NAME = "com.innersloth.spacemafia";
    private GameDetector() {}
    public static boolean isInstalled(Context context) {
        try { context.getPackageManager().getPackageInfo(PACKAGE_NAME, 0); return true; }
        catch (Exception ignored) { return false; }
    }
}