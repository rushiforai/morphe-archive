package app.godusopp.extension.netflix.household;

import android.util.Log;

import java.util.Locale;

/**
 * Runtime filter used by SuppressHouseholdPromptPatch for Netflix Mobile
 * (com.netflix.mediaclient).
 *
 * Inspects CLCS Screen/Pair objects and Legacy UmaAlert/JSON payloads via
 * their String representations and drops Household / Misdetection / MHU /
 * Travel / Extra Member prompts while keeping unrelated interstitials,
 * parental PIN prompts, promos, and genuine playback errors intact.
 */
public final class HouseholdSuppression {
    private static final String TAG = "GodUsoppNetflixHH";

    private static final String[] HOUSEHOLD_MARKERS = {
        "household",
        "multihousehold",
        "misdetection",
        "mhu_",
        "mhu-",
        "mhu:",
        "=mhu",
        "\"mhu",
        "mhunudge",
        "mhuupdate",
        "mhuverify",
        "mhumanage",
        "mhulocation",
        "mhuchallenge",
        "mhuresend",
        "mhudevice",
        "mhuextra",
        "mhugen",
        "mhuget",
        "mhuip",
        "mhukids",
        "mhulogout",
        "mhumobile",
        "mhuprofile",
        "mhurendezvous",
        "mhureplace",
        "mhushow",
        "mhusign",
        "mhutravel",
        "mhucreate",
        "mhuadd",
        "mhuconfirm",
        "mhuresolution",
        "mhuauto",
        "mhuborrower",
        "mhuactivate",
        "mhutroubleshoot",
        "verifytravel",
        "verify_travel",
        "travelwithnetflix",
        "temporaryaccess",
        "temporary_access",
        "temp_access",
        "extramember",
        "extra_member",
        "accountsharing",
        "account_sharing",
        "confirmistb",
        "confirm_istb",
        "confirmedistb",
        "confirmed_istb",
        "set_household",
        "update_household",
    };

    private HouseholdSuppression() {}

    /**
     * Returns true if {@code obj} represents a Household / Misdetection /
     * Travel / MHU interstitial, Pair, UmaAlert, or Legacy UMA JSON payload.
     */
    public static boolean shouldSuppress(Object obj) {
        if (obj == null) {
            return false;
        }
        try {
            String desc = String.valueOf(obj);
            if (desc.isEmpty()) {
                return false;
            }
            String lower = desc.toLowerCase(Locale.ROOT);
            String matched = findMatchedMarker(lower);
            if (matched != null) {
                String preview = desc.length() > 220 ? desc.substring(0, 220) + "..." : desc;
                Log.i(TAG, "Suppressed household prompt [" + matched + "]: " + preview);
                return true;
            }
            String preview = desc.length() > 160 ? desc.substring(0, 160) + "..." : desc;
            Log.d(TAG, "Allowed non-household object: " + preview);
        } catch (Throwable t) {
            Log.w(TAG, "Error inspecting interstitial/UMA object", t);
        }
        return false;
    }

    /**
     * Returns {@code null} if {@code obj} should be suppressed, or {@code obj}
     * unchanged otherwise. Allows zero-extra-register smali filtering.
     */
    public static Object filterObject(Object obj) {
        return shouldSuppress(obj) ? null : obj;
    }

    private static String findMatchedMarker(String lower) {
        for (String marker : HOUSEHOLD_MARKERS) {
            if (lower.contains(marker)) {
                return marker;
            }
        }
        int idx = lower.indexOf("blockeddeviceslist=");
        if (idx >= 0) {
            String tail = lower.substring(idx + "blockeddeviceslist=".length()).trim();
            if (!tail.startsWith("null") && !tail.startsWith("[]") && tail.startsWith("[")) {
                return "blockedDevicesList";
            }
        }
        return null;
    }
}
