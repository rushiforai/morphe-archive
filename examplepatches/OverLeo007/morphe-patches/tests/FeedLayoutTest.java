package local.ozon;

import java.util.ArrayList;
import java.nio.charset.StandardCharsets;

public final class FeedLayoutTest {
    // Lowercase letters are distinct products. Uppercase and '_' are adapter item types.
    private static void verify(String input, String expected) {
        ArrayList<Object> items = new ArrayList<>();
        byte[] kinds = input.getBytes(StandardCharsets.US_ASCII);
        for (int i = 0; i < kinds.length; i++) {
            items.add(input.charAt(i));
            if (Character.isLowerCase(kinds[i])) kinds[i] = 'T';
        }
        FeedLayout.compact(items, kinds);
        StringBuilder result = new StringBuilder();
        for (Object item : items) result.append(item);
        if (!result.toString().equals(expected)) {
            throw new AssertionError(input + " became " + result + " instead of " + expected);
        }
    }

    public static void main(String[] args) {
        verify("", "");
        verify("N", "N");
        verify("NabISSIc_def", "Nabcdef");
        verify("Nabc_ISSIdeISSIf_ISFSIgh", "NabcdefISFSIgh");
        verify("Nabc_ISFSIdef", "NabISFSIcdef");
        verify("Nabc_ISFSIdef_ISFSIgh", "NabISFSIcdefISFSIgh");
        verify("NabSBcdAefISSI", "NabcdAef");
        verify("Na_Abcd", "NAabcd");
        verify("NabISSIc_", "Nabc");
        verify("Na_b_c_d_", "Nabcd");
        verify("NabISFSIcd", "NabISFSIcd");
        verify("NabISSIXcd", "NabISSIXcd");
        verify("NabSBcdCC", "NabSBcdCC");
        verify("abSBcdISSIe_f", "abSBcdISSIe_f");
        verify("NISFSIabSBcdISFSI", "NISFSIabcdISFSI");
    }
}
