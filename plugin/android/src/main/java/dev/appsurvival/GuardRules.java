package dev.appsurvival;

import android.content.pm.ServiceInfo;

public final class GuardRules {
    public static final int SHORT_SERVICE_MIN_SDK = 34;
    public static final long CONTEXT_MAX_AGE_MS = 30L * 60L * 1000L;
    public static final int MAX_RENDERER_RECOVERIES = 2;
    public static final long RENDERER_WINDOW_MS = 60L * 1000L;
    public static final long OWN_TIMEOUT_MS = 3L * 60L * 1000L;

    private GuardRules() {
    }

    public static int foregroundServiceType(int sdkInt) {
        return sdkInt >= SHORT_SERVICE_MIN_SDK ? ServiceInfo.FOREGROUND_SERVICE_TYPE_SHORT_SERVICE : 0;
    }

    public static long ownTimeoutMs(int sdkInt) {
        return sdkInt >= SHORT_SERVICE_MIN_SDK ? 0L : OWN_TIMEOUT_MS;
    }

    public static int notificationIcon(int configuredIcon, int appIcon) {
        return configuredIcon != 0 ? configuredIcon : appIcon;
    }

    public static boolean shouldEnd(String currentToken, String endingToken) {
        return endingToken == null || endingToken.equals(currentToken);
    }

    public static boolean isContextFresh(long startedAt, long now) {
        long age = now - startedAt;
        return startedAt > 0 && age >= 0 && age <= CONTEXT_MAX_AGE_MS;
    }

    public static boolean isInWindow(long lossTime, long now) {
        return lossTime <= now && now - lossTime <= RENDERER_WINDOW_MS;
    }

    public static int lossesInWindow(long[] lossTimes, long now) {
        int count = 0;
        for (long time : lossTimes) {
            if (isInWindow(time, now)) {
                count++;
            }
        }
        return count;
    }

    public static boolean shouldRecreate(long[] lossTimes, long now) {
        int losses = lossesInWindow(lossTimes, now);
        return losses >= 1 && losses <= MAX_RENDERER_RECOVERIES;
    }

    public static boolean wasOpenAt(long openedAt, long closedAt, long timestamp) {
        if (openedAt <= 0 || timestamp < openedAt) {
            return false;
        }
        return closedAt < openedAt || closedAt >= timestamp;
    }

    public static String reasonName(int reason) {
        switch (reason) {
            case 1:
                return "EXIT_SELF";
            case 2:
                return "SIGNALED";
            case 3:
                return "LOW_MEMORY";
            case 4:
                return "CRASH";
            case 5:
                return "CRASH_NATIVE";
            case 6:
                return "ANR";
            case 7:
                return "INITIALIZATION_FAILURE";
            case 8:
                return "PERMISSION_CHANGE";
            case 9:
                return "EXCESSIVE_RESOURCE_USAGE";
            case 10:
                return "USER_REQUESTED";
            case 11:
                return "USER_STOPPED";
            case 12:
                return "DEPENDENCY_DIED";
            case 13:
                return "OTHER";
            case 14:
                return "FREEZER";
            case 15:
                return "PACKAGE_STATE_CHANGE";
            case 16:
                return "PACKAGE_UPDATED";
            default:
                return "UNKNOWN";
        }
    }
}
