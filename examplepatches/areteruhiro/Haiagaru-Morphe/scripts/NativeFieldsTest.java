package app.morphe.extension.chmate;

import java.lang.reflect.Method;
import java.lang.reflect.Field;

/** Standalone regression check for native reflection metadata reuse. */
public final class NativeFieldsTest {
    private static class Parent {
        private int value = 7;
    }

    private static class Child extends Parent {
        private String label = "ok";
    }

    private static class Board {
        private String url(int number) { return "thread/" + number; }
        private String url(String value) { return value; }
    }
    private static final class OtherBoard {
        private String url(int number) { return "other/" + number; }
    }

    public static void main(String[] args) throws Exception {
        verifyFields();
        verifyMethods();
        System.out.println("PASS native field and method metadata cache");
    }

    private static void verifyFields() throws Exception {
        Child first = new Child();
        Child second = new Child();
        Field value = NativeFields.find(Child.class, "value");
        if (value != NativeFields.find(Child.class, "value") || value.getInt(first) != 7) {
            throw new AssertionError("inherited field cache");
        }
        value.setInt(first, 9);
        if (value.getInt(second) != 7) throw new AssertionError("must not cache instance data");
        if (!"ok".equals(NativeFields.find(Child.class, "label").get(first))) throw new AssertionError("child field");
        try {
            NativeFields.find(Child.class, "missing");
            throw new AssertionError("missing field accepted");
        } catch (NoSuchFieldException expected) { }
        if (NativeFields.all(Child.class).size() != 2) throw new AssertionError("inherited field enumeration");
    }

    private static void verifyMethods() throws Exception {
        Method first = NativeFields.declaredIntMethod(Board.class, "url");
        Method again = NativeFields.declaredIntMethod(Board.class, "url");
        Method other = NativeFields.declaredIntMethod(OtherBoard.class, "url");
        if (first != again || first == other) throw new AssertionError("cache scope");
        if (!"thread/42".equals(first.invoke(new Board(), 42))) throw new AssertionError("private overload");
        if (!"other/7".equals(other.invoke(new OtherBoard(), 7))) throw new AssertionError("other class");
        try {
            NativeFields.declaredIntMethod(Board.class, "missing");
            throw new AssertionError("missing method accepted");
        } catch (NoSuchMethodException expected) { }
    }
}
