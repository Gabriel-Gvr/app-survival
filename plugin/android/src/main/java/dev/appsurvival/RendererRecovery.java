package dev.appsurvival;

import android.app.Activity;
import android.os.Build;
import android.util.Log;
import android.view.ViewGroup;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebView;

import com.getcapacitor.WebViewListener;

final class RendererRecovery extends WebViewListener {
    private final Activity activity;
    private final SurvivalStore store;
    private boolean handled;

    RendererRecovery(Activity activity, SurvivalStore store) {
        this.activity = activity;
        this.store = store;
    }

    @Override
    public void onPageLoaded(WebView webView) {
        store.resetRecoveries();
    }

    @Override
    public boolean onRenderProcessGone(WebView webView, RenderProcessGoneDetail detail) {
        if (handled) {
            return true;
        }
        handled = true;
        boolean crashed = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && detail.didCrash();
        store.recordRendererLoss(System.currentTimeMillis(), crashed);
        int attempts = store.incrementRecoveries();
        Log.w("AppSurvival", "renderer gone; crashed=" + crashed + ", attempt=" + attempts);
        if (!GuardRules.shouldRecreate(attempts)) {
            return false;
        }
        if (webView.getParent() instanceof ViewGroup) {
            ((ViewGroup) webView.getParent()).removeView(webView);
        }
        activity.runOnUiThread(activity::recreate);
        return true;
    }
}
