package dev.appsurvival;

import android.app.Activity;
import android.os.Build;
import android.util.Log;
import android.view.ViewGroup;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebView;

import androidx.appcompat.app.AlertDialog;

import com.getcapacitor.WebViewListener;

final class RendererRecovery extends WebViewListener {
    static final class DialogTexts {
        final String title;
        final String message;
        final String button;

        DialogTexts(String title, String message, String button) {
            this.title = title;
            this.message = message;
            this.button = button;
        }
    }

    private final Activity activity;
    private final SurvivalStore store;
    private final DialogTexts texts;
    private boolean handled;

    RendererRecovery(Activity activity, SurvivalStore store, DialogTexts texts) {
        this.activity = activity;
        this.store = store;
        this.texts = texts;
    }

    @Override
    public boolean onRenderProcessGone(WebView webView, RenderProcessGoneDetail detail) {
        if (handled) {
            return true;
        }
        handled = true;
        boolean crashed = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && detail.didCrash();
        long now = System.currentTimeMillis();
        store.recordRendererLoss(now, crashed);
        long[] lossTimes = store.addRecoveryTime(now);
        Log.w("AppSurvival", "renderer gone; crashed=" + crashed + ", lossesInLastMinute="
                + GuardRules.lossesInWindow(lossTimes, now));
        if (webView.getParent() instanceof ViewGroup) {
            ((ViewGroup) webView.getParent()).removeView(webView);
        }
        if (GuardRules.shouldRecreate(lossTimes, now)) {
            activity.runOnUiThread(activity::recreate);
        } else {
            activity.runOnUiThread(this::showReopenDialog);
        }
        return true;
    }

    private void showReopenDialog() {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        Log.w("AppSurvival", "renderer keeps dying; asking the user to reopen");
        new AlertDialog.Builder(activity)
                .setTitle(texts.title)
                .setMessage(texts.message)
                .setCancelable(false)
                .setPositiveButton(texts.button, (dialog, which) -> {
                    store.clearRecoveryTimes();
                    activity.recreate();
                })
                .show();
    }
}
