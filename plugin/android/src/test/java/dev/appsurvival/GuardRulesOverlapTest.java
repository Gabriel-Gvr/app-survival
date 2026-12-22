package dev.appsurvival;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class GuardRulesOverlapTest {
    @Test
    public void endsTheGuardThatIsStillTheCurrentOne() {
        boolean end = GuardRules.shouldEnd("guard-2", "guard-2");

        assertTrue(end);
    }

    @Test
    public void keepsTheGuardWhenAnOlderOneFinishesLate() {
        boolean end = GuardRules.shouldEnd("guard-2", "guard-1");

        assertFalse(end);
    }

    @Test
    public void endsAnyGuardWhenTheCallerGivesNoToken() {
        boolean end = GuardRules.shouldEnd("guard-2", null);

        assertTrue(end);
    }

    @Test
    public void ignoresALateEndWhenNoGuardIsOn() {
        boolean end = GuardRules.shouldEnd(null, "guard-1");

        assertFalse(end);
    }
}
