package dev.appsurvival;

import android.Manifest;
import android.app.ActivityManager;
import android.app.ApplicationExitInfo;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.os.Build;
import android.util.Log;
import android.webkit.WebView;

import androidx.core.content.ContextCompat;

import com.getcapacitor.BridgeWebViewClient;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.annotation.Permission;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@CapacitorPlugin(
        name = "AppSurvival",
        permissions = @Permission(strings = { Manifest.permission.POST_NOTIFICATIONS }, alias = "notifications")
)
public class AppSurvivalPlugin extends Plugin {
    private static final int MAX_EXITS = 20;

    private SurvivalStore store;
    private PendingCallCarryOver carryOver;
    private volatile boolean rendererRecoveryActive;

    @Override
    public void load() {
        store = new SurvivalStore(getContext());
        carryOver = PendingCallCarryOver.install(getActivity().getApplication());
        RendererRecovery.DialogTexts texts = new RendererRecovery.DialogTexts(
                getConfig().getString("reopenTitle", "The app needs to reopen"),
                getConfig().getString("reopenMessage", "The screen stopped working. Your data saved on this device is kept."),
                getConfig().getString("reopenButton", "Reopen"));
        RendererRecovery recovery = new RendererRecovery(getActivity(), store, texts);
        bridge.executeOnMainThread(() -> {
            bridge.addWebViewListener(recovery);
            rendererRecoveryActive = isBridgeWebViewClient();
            if (!rendererRecoveryActive) {
                Log.w("AppSurvival", "the WebView client is not a BridgeWebViewClient, so renderer recovery is off");
            }
        });
    }

    private boolean isBridgeWebViewClient() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return true;
        }
        return bridge.getWebView().getWebViewClient() instanceof BridgeWebViewClient;
    }

    @PluginMethod
    public void begin(PluginCall call) {
        JSObject context = call.getObject("context");
        String token = UUID.randomUUID().toString();
        store.begin(token, context == null ? null : context.toString(), System.currentTimeMillis());
        JSObject notification = call.getObject("notification", new JSObject());
        Intent intent = new Intent(getContext(), GuardService.class)
                .putExtra(GuardService.EXTRA_TITLE, notification.getString("title"))
                .putExtra(GuardService.EXTRA_TEXT, notification.getString("text"))
                .putExtra(GuardService.EXTRA_CHANNEL_NAME, notification.getString("channelName"))
                .putExtra(GuardService.EXTRA_ICON, configuredIcon());
        boolean guarded;
        try {
            ContextCompat.startForegroundService(getContext(), intent);
            guarded = true;
        } catch (RuntimeException error) {
            guarded = false;
        }
        JSObject result = new JSObject();
        result.put("guarded", guarded);
        result.put("token", token);
        call.resolve(result);
    }

    @PluginMethod
    public void end(PluginCall call) {
        if (!GuardRules.shouldEnd(store.currentToken(), call.getString("token"))) {
            call.resolve();
            return;
        }
        getContext().stopService(new Intent(getContext(), GuardService.class));
        store.end(System.currentTimeMillis());
        carryOver.clear();
        call.resolve();
    }

    @PluginMethod
    public void takeContext(PluginCall call) {
        String json = store.takeContext(System.currentTimeMillis());
        JSObject result = new JSObject();
        try {
            result.put("context", json == null ? JSONObject.NULL : new JSObject(json));
        } catch (JSONException error) {
            result.put("context", JSONObject.NULL);
        }
        call.resolve(result);
    }

    @PluginMethod
    public void getStatus(PluginCall call) {
        JSObject result = new JSObject();
        result.put("guarded", GuardService.isRunning());
        result.put("carryOver", carryOver.hasPending());
        result.put("rendererRecoveryActive", rendererRecoveryActive);
        result.put("rendererRecoveries", GuardRules.lossesInWindow(store.recoveryTimes(), System.currentTimeMillis()));
        call.resolve(result);
    }

    @PluginMethod
    public void getUnreportedExits(PluginCall call) {
        Context context = getContext();
        long since = store.lastReportedAt();
        if (since == 0L) {
            since = System.currentTimeMillis();
            store.acknowledge(since);
        }
        long until = since;
        JSArray exits = new JSArray();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
            List<ApplicationExitInfo> infos = manager == null
                    ? Collections.emptyList()
                    : manager.getHistoricalProcessExitReasons(context.getPackageName(), 0, MAX_EXITS);
            for (ApplicationExitInfo info : infos) {
                if (!context.getPackageName().equals(info.getProcessName()) || info.getTimestamp() <= since) {
                    continue;
                }
                exits.put(processExit(info));
                until = Math.max(until, info.getTimestamp());
            }
        }
        JSONArray losses = store.rendererLosses();
        for (int index = 0; index < losses.length(); index++) {
            JSONObject loss = losses.optJSONObject(index);
            if (loss == null || loss.optLong("timestamp") <= since) {
                continue;
            }
            exits.put(rendererLoss(loss));
            until = Math.max(until, loss.optLong("timestamp"));
        }
        JSObject result = new JSObject();
        result.put("exits", exits);
        result.put("until", until);
        result.put("appVersion", appVersion(context));
        result.put("device", device());
        call.resolve(result);
    }

    @PluginMethod
    public void acknowledgeExits(PluginCall call) {
        Long until = call.getLong("until");
        if (until == null) {
            call.reject("until is required");
            return;
        }
        store.acknowledge(until);
        call.resolve();
    }

    private int configuredIcon() {
        String name = getConfig().getString("notificationIcon", null);
        if (name == null || name.isEmpty()) {
            return 0;
        }
        return getContext().getResources().getIdentifier(name, "drawable", getContext().getPackageName());
    }

    private JSObject processExit(ApplicationExitInfo info) {
        JSObject exit = new JSObject();
        exit.put("kind", "processExit");
        exit.put("timestamp", info.getTimestamp());
        exit.put("reason", GuardRules.reasonName(info.getReason()));
        if (info.getDescription() != null) {
            exit.put("description", info.getDescription());
        }
        exit.put("importance", info.getImportance());
        exit.put("pssKb", info.getPss());
        exit.put("rssKb", info.getRss());
        exit.put("externalScreenOpen", store.isOpen(info.getTimestamp()));
        return exit;
    }

    private static JSObject rendererLoss(JSONObject loss) {
        JSObject exit = new JSObject();
        exit.put("kind", "rendererLoss");
        exit.put("timestamp", loss.optLong("timestamp"));
        exit.put("reason", loss.optBoolean("crashed") ? "RENDERER_CRASHED" : "RENDERER_KILLED");
        exit.put("externalScreenOpen", loss.optBoolean("open"));
        return exit;
    }

    private static String appVersion(Context context) {
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            return info.versionName == null ? "unknown" : info.versionName;
        } catch (Exception ignored) {
            return "unknown";
        }
    }

    private static JSObject device() {
        JSObject device = new JSObject();
        device.put("manufacturer", Build.MANUFACTURER);
        device.put("model", Build.MODEL);
        device.put("androidSdk", Build.VERSION.SDK_INT);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            PackageInfo webView = WebView.getCurrentWebViewPackage();
            if (webView != null) {
                device.put("webView", webView.packageName + " " + webView.versionName);
            }
        }
        return device;
    }
}
