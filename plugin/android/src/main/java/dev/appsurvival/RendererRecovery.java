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
        if (!GuardRules.shouldRecreate(lossTimes, now)) {
            return false;
        }
        if (webView.getParent() instanceof ViewGroup) {
            ((ViewGroup) webView.getParent()).removeView(webView);
        }
        activity.runOnUiThread(activity::recreate);
        return true;
    }
}
