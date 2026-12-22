package dev.appsurvival;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class GuardRulesTimingTest {
    private static final long NOW = 1_766_412_000_000L;
    private static final long MINUTE = 60_000L;

    @Test
    public void keepsAContextStartedWithinThirtyMinutes() {
        boolean fresh = GuardRules.isContextFresh(NOW - 30 * MINUTE, NOW);

        assertTrue(fresh);
    }

    @Test
    public void dropsAContextOlderThanThirtyMinutes() {
        boolean fresh = GuardRules.isContextFresh(NOW - 30 * MINUTE - 1, NOW);

        assertFalse(fresh);
    }

    @Test
    public void dropsAContextStartedInTheFuture() {
        boolean fresh = GuardRules.isContextFresh(NOW + 1, NOW);

        assertFalse(fresh);
    }

    @Test
    public void dropsAContextThatWasNeverStarted() {
        boolean fresh = GuardRules.isContextFresh(0L, NOW);

        assertFalse(fresh);
    }

    @Test
    public void recreatesTheScreenOnTheSecondRendererLoss() {
        boolean recreate = GuardRules.shouldRecreate(2);

        assertTrue(recreate);
    }

    @Test
    public void givesUpOnTheThirdRendererLossWithoutAPageLoad() {
        boolean recreate = GuardRules.shouldRecreate(3);

        assertFalse(recreate);
    }

    @Test
    public void treatsTheScreenAsOpenWhenItHasNotClosedYet() {
        boolean open = GuardRules.wasOpenAt(NOW - MINUTE, NOW - 2 * MINUTE, NOW);

        assertTrue(open);
    }

    @Test
    public void treatsTheScreenAsOpenWhenItClosedAfterTheExit() {
        boolean open = GuardRules.wasOpenAt(NOW - MINUTE, NOW + MINUTE, NOW);

        assertTrue(open);
    }

    @Test
    public void treatsTheScreenAsClosedWhenItClosedBeforeTheExit() {
        boolean open = GuardRules.wasOpenAt(NOW - 2 * MINUTE, NOW - MINUTE, NOW);

        assertFalse(open);
    }

    @Test
    public void treatsTheScreenAsClosedWhenItOpenedAfterTheExit() {
        boolean open = GuardRules.wasOpenAt(NOW + MINUTE, 0L, NOW);

        assertFalse(open);
    }
}
