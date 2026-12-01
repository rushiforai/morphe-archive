package app.patchlab.extension.bale;

/** Masks your own phone number where Bale displays it, keeping the last two digits. */
public final class BalePhone {
    private static final int VISIBLE_DIGITS = 2;

    private BalePhone() {
    }

    public static String mask(String phone) {
        if (phone == null) return null;
        int digits = 0;
        for (int index = 0; index < phone.length(); index++) {
            if (Character.isDigit(phone.charAt(index))) digits++;
        }
        StringBuilder masked = new StringBuilder(phone.length());
        int seen = 0;
        for (int index = 0; index < phone.length(); index++) {
            char character = phone.charAt(index);
            if (Character.isDigit(character)) {
                seen++;
                masked.append(seen > digits - VISIBLE_DIGITS ? character : '•');
            } else {
                masked.append(character);
            }
        }
        return masked.toString();
    }
}
