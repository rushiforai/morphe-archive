package e.e.a;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class UploaderOrderTest {
    public static void main(String[] args) {
        int uploader = UploaderMenu277.ID;
        check(Arrays.asList(6, 4, uploader, 9), Arrays.asList(6, uploader, 4, 9));
        check(Arrays.asList(uploader, 4, 6, 9), Arrays.asList(4, 6, uploader, 9));
        check(Arrays.asList(4, 6, uploader), Arrays.asList(4, 6, uploader));
        check(Arrays.asList(4, uploader, 9), Arrays.asList(4, uploader, 9));
        check(Arrays.asList(4, 6, 9), Arrays.asList(4, 6, 9));
        System.out.println("PASS: uploader moves immediately below video information");
    }

    private static void check(List<Integer> saved, List<Integer> expected) {
        List<Integer> actual = new ArrayList<>(saved);
        UploaderMenu277.placeInOrder(actual);
        if (!actual.equals(expected)) throw new AssertionError(actual + " expected " + expected);
    }
}
