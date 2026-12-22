package dev.appsurvival;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.getcapacitor.BridgeActivity;

final class PendingCallCarryOver implements Application.ActivityLifecycleCallbacks {
    private static final String PLUGIN_ID = "capacitorLastActivityPluginId";
    private static final String METHOD = "capacitorLastActivityPluginMethod";
    private static final String OPTIONS = "capacitorLastPluginCallOptions";
    private static final String BUNDLE = "capacitorLastPluginCallBundle";
    private static PendingCallCarryOver instance;

    private Bundle pending;

    static synchronized PendingCallCarryOver install(Application application) {
        if (instance == null) {
            instance = new PendingCallCarryOver();
            application.registerActivityLifecycleCallbacks(instance);
        }
        return instance;
    }

    synchronized boolean hasPending() {
        return pending != null;
    }

    synchronized void clear() {
        pending = null;
    }

    @Override
    public synchronized void onActivityPostCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
        if (!(activity instanceof BridgeActivity) || savedInstanceState == null) {
            return;
        }
        if (savedInstanceState.getString(PLUGIN_ID) == null) {
            return;
        }
        Bundle copy = new Bundle();
        copy.putString(PLUGIN_ID, savedInstanceState.getString(PLUGIN_ID));
        copy.putString(METHOD, savedInstanceState.getString(METHOD));
        copy.putString(OPTIONS, savedInstanceState.getString(OPTIONS));
        copy.putBundle(BUNDLE, savedInstanceState.getBundle(BUNDLE));
        pending = copy;
        Log.i("AppSurvival", "carrying over pending call " + copy.getString(PLUGIN_ID) + "." + copy.getString(METHOD));
    }

    @Override
    public synchronized void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {
        if (!(activity instanceof BridgeActivity) || pending == null) {
            return;
        }
        outState.putAll(pending);
        Log.i("AppSurvival", "pending call written to the saved state");
    }

    @Override
    public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
    }

    @Override
    public void onActivityStarted(@NonNull Activity activity) {
    }

    @Override
    public void onActivityResumed(@NonNull Activity activity) {
    }

    @Override
    public void onActivityPaused(@NonNull Activity activity) {
    }

    @Override
    public void onActivityStopped(@NonNull Activity activity) {
    }

    @Override
    public void onActivityDestroyed(@NonNull Activity activity) {
    }
}
