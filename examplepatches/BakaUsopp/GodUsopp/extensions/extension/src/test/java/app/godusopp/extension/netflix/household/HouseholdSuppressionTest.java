package app.godusopp.extension.netflix.household;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class HouseholdSuppressionTest {

    @Test
    public void ignoresNullAndEmpty() {
        assertFalse(HouseholdSuppression.shouldSuppress(null));
        assertFalse(HouseholdSuppression.shouldSuppress(""));
        assertNull(HouseholdSuppression.filterObject(null));
    }

    @Test
    public void suppressesClcsHouseholdAndMhuScreens() {
        String clcsMhu = "Screen(serverState=server-1, componentTree=ComponentTree(root=null), "
            + "loggingViewName=mhuNudge, navigationMarker=null)";
        String clcsTravel = "Screen(serverState=s2, navigationMarker=VerifyTravelScreen)";
        String pairWrapper = "(Screen(serverState=s3, loggingViewName=householdMisdetection), true)";

        assertTrue(HouseholdSuppression.shouldSuppress(clcsMhu));
        assertTrue(HouseholdSuppression.shouldSuppress(clcsTravel));
        assertTrue(HouseholdSuppression.shouldSuppress(pairWrapper));
        assertNull(HouseholdSuppression.filterObject(clcsMhu));
        assertNull(HouseholdSuppression.filterObject(pairWrapper));
    }

    @Test
    public void suppressesLegacyUmaHouseholdAndNonEmptyBlockedDevices() {
        String umaHouseholdJson = "{\"messageName\":\"Multihousehold.Nudge\",\"flow\":\"MHU_UPDATE\"}";
        String umaToString = "UmaAlert(messageName=ConfirmIstbDevice, flow=HOLD, mode=FULL, blockedDevicesList=null)";
        String umaBlocked = "UmaAlert(messageName=GenericPrompt, blockedDevicesList=[DeviceA, DeviceB])";

        assertTrue(HouseholdSuppression.shouldSuppress(umaHouseholdJson));
        assertTrue(HouseholdSuppression.shouldSuppress(umaToString));
        assertTrue(HouseholdSuppression.shouldSuppress(umaBlocked));
    }

    @Test
    public void allowsBenignPromptsEmptyBlockedDevicesAndThrowingObjects() {
        String parentalPin = "Screen(serverState=pin, loggingViewName=pinEntry, navigationMarker=MaturityPin)";
        String promoUma = "UmaAlert(messageName=NewProfileSurvey, blockedDevicesList=[])";
        String nullBlockedUma = "UmaAlert(messageName=PlanUpgradePromo, blockedDevicesList=null)";
        String playbackError = "Screen(serverState=err, loggingViewName=PlaybackError5_10, navigationMarker=Retry)";
        Object throwingObj = new Object() {
            @Override
            public String toString() {
                throw new IllegalStateException("boom");
            }
        };

        assertFalse(HouseholdSuppression.shouldSuppress(parentalPin));
        assertFalse(HouseholdSuppression.shouldSuppress(promoUma));
        assertFalse(HouseholdSuppression.shouldSuppress(nullBlockedUma));
        assertFalse(HouseholdSuppression.shouldSuppress(playbackError));
        assertFalse(HouseholdSuppression.shouldSuppress(throwingObj));

        assertSame(parentalPin, HouseholdSuppression.filterObject(parentalPin));
        assertSame(playbackError, HouseholdSuppression.filterObject(playbackError));
        assertSame(throwingObj, HouseholdSuppression.filterObject(throwingObj));
    }
}
