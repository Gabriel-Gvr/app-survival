package dev.appsurvival;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.os.Bundle;

import com.getcapacitor.BridgeActivity;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class PendingCallCarryOverTest {
    private static final String PLUGIN_ID = "capacitorLastActivityPluginId";
    private static final String METHOD = "capacitorLastActivityPluginMethod";

    private PendingCallCarryOver carryOver;
    private BridgeActivity bridgeActivity;

    @Before
    public void setUp() {
        carryOver = new PendingCallCarryOver();
        bridgeActivity = Robolectric.buildActivity(BridgeActivity.class).get();
    }

    private static Bundle restoredState() {
        Bundle state = new Bundle();
        state.putString(PLUGIN_ID, "Camera");
        state.putString(METHOD, "getPhoto");
        state.putString("capacitorLastPluginCallOptions", "{\"source\":\"CAMERA\"}");
        state.putBundle("capacitorLastPluginCallBundle", new Bundle());
        return state;
    }

    @Test
    public void writesTheRestoredPendingCallIntoTheNextSavedState() {
        carryOver.onActivityPostCreated(bridgeActivity, restoredState());
        Bundle outState = new Bundle();

        carryOver.onActivitySaveInstanceState(bridgeActivity, outState);

        assertEquals("getPhoto", outState.getString(METHOD));
    }

    @Test
    public void holdsAPendingCallAfterARestore() {
        carryOver.onActivityPostCreated(bridgeActivity, restoredState());

        boolean pending = carryOver.hasPending();

        assertTrue(pending);
    }

    @Test
    public void ignoresARestoredStateWithoutAPendingCall() {
        carryOver.onActivityPostCreated(bridgeActivity, new Bundle());

        boolean pending = carryOver.hasPending();

        assertFalse(pending);
    }

    @Test
    public void ignoresActivitiesThatAreNotTheCapacitorBridge() {
        Activity other = Robolectric.buildActivity(Activity.class).get();

        carryOver.onActivityPostCreated(other, restoredState());

        assertFalse(carryOver.hasPending());
    }

    @Test
    public void writesNothingOnceTheResultReachedTheApp() {
        carryOver.onActivityPostCreated(bridgeActivity, restoredState());
        carryOver.clear();
        Bundle outState = new Bundle();

        carryOver.onActivitySaveInstanceState(bridgeActivity, outState);

        assertNull(outState.getString(PLUGIN_ID));
    }
}
