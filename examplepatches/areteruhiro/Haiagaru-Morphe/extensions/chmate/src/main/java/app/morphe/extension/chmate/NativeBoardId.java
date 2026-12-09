package app.morphe.extension.chmate;

/** Fast path for the ASCII form encoding used by most saved board IDs. */
public final class NativeBoardId {
    private NativeBoardId() {}

    public static String decodeAscii(String value) {
        if (value == null) return null;
        int percent = value.indexOf('%');
        if (percent < 0) return value.replace('+', ' ');

        char[] result = value.toCharArray();
        int length = value.length();
        int write = 0;
        for (int read = 0; read < length; read++) {
            char c = value.charAt(read);
            if (c == '%') {
                if (read + 2 >= length) return null;
                int high = hex(value.charAt(read + 1));
                int low = hex(value.charAt(read + 2));
                if (high < 0 || high >= 8 || low < 0) return null;
                c = (char) (high * 16 + low);
                read += 2;
            } else if (c == '+') {
                c = ' ';
            }
            result[write++] = c;
        }
        return new String(result, 0, write);
    }

    private static int hex(char c) {
        if (c >= '0' && c <= '9') return c - '0';
        char lower = (char) (c | 0x20);
        return lower >= 'a' && lower <= 'f' ? lower - 'a' + 10 : -1;
    }
}
