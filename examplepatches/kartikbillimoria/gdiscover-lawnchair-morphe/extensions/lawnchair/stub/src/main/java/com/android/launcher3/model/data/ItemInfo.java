package com.android.launcher3.model.data;

import android.content.ComponentName;
import android.os.UserHandle;

public class ItemInfo {
    public int id;
    public int container;
    public int rank;
    public UserHandle user;
    public CharSequence title;

    public ComponentName getTargetComponent() {
        throw new UnsupportedOperationException("stub");
    }
}
