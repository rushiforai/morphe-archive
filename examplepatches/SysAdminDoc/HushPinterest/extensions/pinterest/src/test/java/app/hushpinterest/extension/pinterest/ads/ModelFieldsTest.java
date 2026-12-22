/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.util.Map;

import org.junit.Test;

public class ModelFieldsTest {
    /** Gson's SerializedName, under a made-up name the way Pinterest's build renames it. */
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @interface Lm70 {
        String value();

        String[] alternate() default {};
    }

    /** An injection qualifier: a lone String value(), the shape of Dagger's and javax's @Named. */
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @interface Named {
        String value();
    }

    /** A value() of the wrong type beside alternate(). */
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @interface Numbered {
        int value();

        String[] alternate() default {};
    }

    /** A value() beside an alternate() that isn't Gson's list of names. */
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @interface Other {
        String value();

        String alternate() default "";
    }

    static final class Model {
        @Named("injected") @Lm70("pin_id") String id;
        @Named("qualifier") String injectedOnly;
        @Lm70(value = "grid_title", alternate = {"title"}) String title;
        @Numbered(7) String numbered;
        @Other("other") String other;
        @Lm70("is_promoted") @Named("promoted") Boolean promoted;
    }

    private static Field field(String name) throws NoSuchFieldException {
        return Model.class.getDeclaredField(name);
    }

    @Test
    public void aLoneStringValueIsNotAJsonName() throws Exception {
        assertNull(ModelFields.jsonName(field("injectedOnly")));
        assertNull(ModelFields.jsonName(field("numbered")));
        assertNull(ModelFields.jsonName(field("other")));
    }

    @Test
    public void gsonsAnnotationIsFoundBesideAQualifier() throws Exception {
        assertEquals("pin_id", ModelFields.jsonName(field("id")));
        assertEquals("grid_title", ModelFields.jsonName(field("title")));
        assertEquals("is_promoted", ModelFields.jsonName(field("promoted")));
    }

    @Test
    public void aModelListsOnlyItsJsonNames() {
        Map<String, Field> fields = ModelFields.of(Model.class);
        assertEquals(3, fields.size());
        assertEquals("id", fields.get("pin_id").getName());
        assertEquals("title", fields.get("grid_title").getName());
        assertEquals("promoted", fields.get("is_promoted").getName());
        assertNull(fields.get("qualifier"));
        assertNull(fields.get("injected"));
        assertNull(fields.get("promoted"));
    }
}
