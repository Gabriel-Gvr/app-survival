package dev.appsurvival;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;

import org.json.JSONArray;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class SurvivalStoreLossesTest {
    private static final long NOW = 1_766_412_000_000L;
    private static final long SECOND = 1_000L;

    private SurvivalStore store;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        context.getSharedPreferences("app_survival", Context.MODE_PRIVATE).edit().clear().commit();
        store = new SurvivalStore(context);
    }

    @Test
    public void keepsOnlyTheRendererLossesOfTheLastMinute() {
        store.addRecoveryTime(NOW - 90 * SECOND);
        store.addRecoveryTime(NOW - 30 * SECOND);

        long[] times = store.addRecoveryTime(NOW);

        assertArrayEquals(new long[] { NOW - 30 * SECOND, NOW }, times);
    }

    @Test
    public void startsCountingAgainAfterTheUserReopens() {
        store.addRecoveryTime(NOW);
        store.clearRecoveryTimes();

        long[] times = store.recoveryTimes();

        assertEquals(0, times.length);
    }

    @Test
    public void keepsTheLastTwentyRendererLossesForTheReport() {
        for (int index = 0; index < 25; index++) {
            store.recordRendererLoss(NOW + index, false);
        }

        JSONArray losses = store.rendererLosses();

        assertEquals(20, losses.length());
    }

    @Test
    public void dropsTheReportedRendererLossesOnAcknowledge() {
        store.recordRendererLoss(NOW, true);
        store.recordRendererLoss(NOW + SECOND, true);
        store.acknowledge(NOW);

        JSONArray losses = store.rendererLosses();

        assertEquals(NOW + SECOND, losses.optJSONObject(0).optLong("timestamp"));
    }
}
