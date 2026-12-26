package com.google.android.libraries.inputmethod.metadata;

import java.util.List;

/** Minimal unit-test stub matching Gboard's ActionDef fields ({@code c} action enum, {@code d} key datas). */
public final class ActionDef {
    public final Object c;
    public final List<Object> d;

    public ActionDef(List<Object> keyDatas) {
        this(null, keyDatas);
    }

    public ActionDef(Object action, List<Object> keyDatas) {
        this.c = action;
        this.d = keyDatas;
    }
}
