package com.vodafone.selfservis.core.model.general;

public final class DetailedPackageInfo {
    public static final String PACKAGE_TYPE_PACKAGE = "PACKAGE";
    public static final String TRAFFIC_TYPE_DATA = "DATA";
    public static final String TRAFFIC_TYPE_SMS = "SMS";
    public static final String TRAFFIC_TYPE_VOICE = "VOICE";

    public Amount getCredit() { throw new RuntimeException(); }
    public Amount getInitialCredit() { throw new RuntimeException(); }
    public String getDescription() { throw new RuntimeException(); }
    public String getEndDate() { throw new RuntimeException(); }
    public String getPackageType() { throw new RuntimeException(); }
    public String getProductId() { throw new RuntimeException(); }
    public String getTrafficType() { throw new RuntimeException(); }
    public String getTrafficDirectionCode() { throw new RuntimeException(); }
    public String getTrafficDirection() { throw new RuntimeException(); }
    public boolean isUnlimited() { throw new RuntimeException(); }
}
