package dev.appsurvival;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class GuardRulesRendererTest {
    private static final long NOW = 1_766_412_000_000L;
    private static final long SECOND = 1_000L;

    @Test
    public void recreatesTheScreenOnTheFirstRendererLoss() {
        boolean recreate = GuardRules.shouldRecreate(new long[] { NOW }, NOW);

        assertTrue(recreate);
    }

    @Test
    public void recreatesTheScreenOnTheSecondLossWithinAMinute() {
        boolean recreate = GuardRules.shouldRecreate(new long[] { NOW - 30 * SECOND, NOW }, NOW);

        assertTrue(recreate);
    }

    @Test
    public void givesUpOnTheThirdLossWithinAMinute() {
        long[] losses = { NOW - 50 * SECOND, NOW - 20 * SECOND, NOW };

        boolean recreate = GuardRules.shouldRecreate(losses, NOW);

        assertFalse(recreate);
    }

    @Test
    public void recreatesAgainWhenTheEarlierLossesAreOlderThanAMinute() {
        long[] losses = { NOW - 5 * 60 * SECOND, NOW - 3 * 60 * SECOND, NOW };

        boolean recreate = GuardRules.shouldRecreate(losses, NOW);

        assertTrue(recreate);
    }

    @Test
    public void countsALossExactlyOneMinuteOldInTheWindow() {
        int losses = GuardRules.lossesInWindow(new long[] { NOW - 60 * SECOND }, NOW);

        assertEquals(1, losses);
    }

    @Test
    public void ignoresALossWithATimeInTheFuture() {
        int losses = GuardRules.lossesInWindow(new long[] { NOW + SECOND }, NOW);

        assertEquals(0, losses);
    }
}
