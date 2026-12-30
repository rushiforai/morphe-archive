package android.telephony;

/** Stand-in for Android's class (its method throws in unit tests): 112 and 911 are the emergency numbers. */
public class PhoneNumberUtils {
    public static boolean isEmergencyNumber(String number) {
        return "112".equals(number) || "911".equals(number);
    }
}
