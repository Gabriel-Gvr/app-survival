package dev.appsurvival;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class SurvivalStoreContextTest {
    private static final long NOW = 1_766_412_000_000L;
    private static final long MINUTE = 60_000L;
    private static final String CONTEXT = "{\"field\":\"photo\"}";

    private SurvivalStore store;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        context.getSharedPreferences("app_survival", Context.MODE_PRIVATE).edit().clear().commit();
        store = new SurvivalStore(context);
    }

    @Test
    public void handsBackTheContextSavedWhenTheGuardBegan() {
        store.begin("guard-1", CONTEXT, NOW);

        String context = store.takeContext(NOW + MINUTE);

        assertEquals(CONTEXT, context);
    }

    @Test
    public void handsTheContextBackOnlyOnce() {
        store.begin("guard-1", CONTEXT, NOW);
        store.takeContext(NOW + MINUTE);

        String context = store.takeContext(NOW + MINUTE);

        assertNull(context);
    }

    @Test
    public void dropsAContextOlderThanThirtyMinutes() {
        store.begin("guard-1", CONTEXT, NOW);

        String context = store.takeContext(NOW + 31 * MINUTE);

        assertNull(context);
    }

    @Test
    public void forgetsTheContextWhenTheGuardEnds() {
        store.begin("guard-1", CONTEXT, NOW);
        store.end(NOW + MINUTE);

        String context = store.takeContext(NOW + MINUTE);

        assertNull(context);
    }

    @Test
    public void remembersTheTokenOfTheCurrentGuard() {
        store.begin("guard-2", CONTEXT, NOW);

        String token = store.currentToken();

        assertEquals("guard-2", token);
    }

    @Test
    public void treatsTheScreenAsOpenWhileTheGuardIsOn() {
        store.begin("guard-1", CONTEXT, NOW);

        boolean open = store.isOpen(NOW + MINUTE);

        assertTrue(open);
    }

    @Test
    public void treatsTheScreenAsClosedAfterTheGuardEnds() {
        store.begin("guard-1", CONTEXT, NOW);
        store.end(NOW + MINUTE);

        boolean open = store.isOpen(NOW + 2 * MINUTE);

        assertFalse(open);
    }
}
