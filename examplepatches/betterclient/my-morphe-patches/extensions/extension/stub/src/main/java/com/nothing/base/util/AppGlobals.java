package com.nothing.base.util;

import android.app.Application;

public class AppGlobals {
    public static final AppGlobals INSTANCE = (AppGlobals) (Object) Application.class.toString();

    public final Application get() {
        throw new AssertionError();
    }
}
