package dev.appsurvival;

import static org.junit.Assert.assertEquals;

import android.content.pm.ServiceInfo;

import org.junit.Test;

public class GuardRulesNamesTest {
    @Test
    public void usesTheShortServiceTypeFromAndroid14() {
        int type = GuardRules.foregroundServiceType(34);

        assertEquals(ServiceInfo.FOREGROUND_SERVICE_TYPE_SHORT_SERVICE, type);
    }

    @Test
    public void usesNoServiceTypeBeforeAndroid14() {
        int type = GuardRules.foregroundServiceType(33);

        assertEquals(0, type);
    }

    @Test
    public void namesALowMemoryKill() {
        String name = GuardRules.reasonName(3);

        assertEquals("LOW_MEMORY", name);
    }

    @Test
    public void namesAKillBySignal() {
        String name = GuardRules.reasonName(2);

        assertEquals("SIGNALED", name);
    }

    @Test
    public void namesAnUnknownReason() {
        String name = GuardRules.reasonName(99);

        assertEquals("UNKNOWN", name);
    }
}
