package dev.appsurvival;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class SurvivalStore {
    private static final String PREFS = "app_survival";
    private static final String TOKEN = "token";
    private static final String CONTEXT = "context";
    private static final String STARTED_AT = "started_at";
    private static final String OPENED_AT = "opened_at";
    private static final String CLOSED_AT = "closed_at";
    private static final String LAST_REPORTED_AT = "last_reported_at";
    private static final String RENDERER_LOSSES = "renderer_losses";
    private static final String RECOVERIES = "renderer_recovery_times";
    private static final int MAX_RENDERER_LOSSES = 20;

    private final SharedPreferences preferences;

    SurvivalStore(Context context) {
        preferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    void begin(String token, String contextJson, long now) {
        preferences.edit()
                .putString(TOKEN, token)
                .putString(CONTEXT, contextJson)
                .putLong(STARTED_AT, now)
                .putLong(OPENED_AT, now)
                .commit();
    }

    void end(long now) {
        SharedPreferences.Editor editor = preferences.edit().remove(TOKEN).remove(CONTEXT).remove(STARTED_AT);
        if (isOpen(now)) {
            editor.putLong(CLOSED_AT, now);
        }
        editor.apply();
    }

    String currentToken() {
        return preferences.getString(TOKEN, null);
    }

    String takeContext(long now) {
        String context = preferences.getString(CONTEXT, null);
        long startedAt = preferences.getLong(STARTED_AT, 0L);
        preferences.edit().remove(CONTEXT).remove(STARTED_AT).apply();
        return GuardRules.isContextFresh(startedAt, now) ? context : null;
    }

    boolean isOpen(long timestamp) {
        return GuardRules.wasOpenAt(preferences.getLong(OPENED_AT, 0L), preferences.getLong(CLOSED_AT, 0L), timestamp);
    }

    long lastReportedAt() {
        return preferences.getLong(LAST_REPORTED_AT, 0L);
    }

    void acknowledge(long until) {
        if (until <= lastReportedAt()) {
            return;
        }
        JSONArray remaining = new JSONArray();
        JSONArray losses = rendererLosses();
        for (int index = 0; index < losses.length(); index++) {
            JSONObject loss = losses.optJSONObject(index);
            if (loss != null && loss.optLong("timestamp") > until) {
                remaining.put(loss);
            }
        }
        preferences.edit().putLong(LAST_REPORTED_AT, until).putString(RENDERER_LOSSES, remaining.toString()).apply();
    }

    void recordRendererLoss(long timestamp, boolean crashed) {
        JSONArray losses = rendererLosses();
        JSONObject loss = new JSONObject();
        try {
            loss.put("timestamp", timestamp);
            loss.put("crashed", crashed);
            loss.put("open", isOpen(timestamp));
        } catch (JSONException ignored) {
            return;
        }
        losses.put(loss);
        JSONArray capped = new JSONArray();
        for (int index = Math.max(0, losses.length() - MAX_RENDERER_LOSSES); index < losses.length(); index++) {
            capped.put(losses.optJSONObject(index));
        }
        preferences.edit().putString(RENDERER_LOSSES, capped.toString()).commit();
    }

    JSONArray rendererLosses() {
        try {
            return new JSONArray(preferences.getString(RENDERER_LOSSES, "[]"));
        } catch (JSONException ignored) {
            return new JSONArray();
        }
    }

    long[] addRecoveryTime(long now) {
        JSONArray json = new JSONArray();
        for (long time : recoveryTimes()) {
            if (GuardRules.isInWindow(time, now)) {
                json.put(time);
            }
        }
        json.put(now);
        preferences.edit().putString(RECOVERIES, json.toString()).commit();
        long[] times = new long[json.length()];
        for (int index = 0; index < json.length(); index++) {
            times[index] = json.optLong(index);
        }
        return times;
    }

    void clearRecoveryTimes() {
        preferences.edit().remove(RECOVERIES).commit();
    }

    long[] recoveryTimes() {
        try {
            JSONArray json = new JSONArray(preferences.getString(RECOVERIES, "[]"));
            long[] times = new long[json.length()];
            for (int index = 0; index < json.length(); index++) {
                times[index] = json.optLong(index);
            }
            return times;
        } catch (JSONException ignored) {
            return new long[0];
        }
    }
}
