package com.vodafone.selfservis.core.model.general;

public final class Amount {
    public String stringValue;
    public String unit;
    public String value;

    public float getValue() { throw new RuntimeException(); }
    public boolean isUnlimited() { throw new RuntimeException(); }
}
