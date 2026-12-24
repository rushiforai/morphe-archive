/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */


package app.morphe.extension.instagram.entity;

import app.morphe.extension.crimera.PikoUtils;

public class DeveloperOptionsItem {

    private long mobileConfigSpecifier;
    private String universalName;
    private String paramName;
    private String universalId;
    private String paramId;

    // This class is instantiated for every single MobileConfig flag check hooked by HookFlags
    // (every feature-flag/A-B-test read anywhere in the app), so Class.forName is cached here -
    // the class name is fixed, so re-resolving it fresh on every check is pure waste.
    private static volatile Class<?> universalIdHelperClassCache;

    public DeveloperOptionsItem(long mobileConfigSpecifier, String universalName, String paramName) {
        this.mobileConfigSpecifier = mobileConfigSpecifier;
        this.universalName = universalName;
        this.paramName = paramName;

        this.universalId = this.getUniversalId(mobileConfigSpecifier);
        this.paramId = this.getParamId(mobileConfigSpecifier);
    }

    public DeveloperOptionsItem(long mobileConfigSpecifier) {
        this.mobileConfigSpecifier = mobileConfigSpecifier;
        this.universalName = "";
        this.paramName = "";

        this.universalId = this.getUniversalId(mobileConfigSpecifier);
        this.paramId = this.getParamId(mobileConfigSpecifier);
    }

    // Patched at build time by developerOptionsEntity (changeFirstString replaces the first
    // string literal in getUniversalIdHelperClass with the APK's actual helper class).
    private static final String[] UNIVERSAL_ID_HELPER_FALLBACKS = {"X.07z5", "X.0B3D"};

    private Class<?> getUniversalIdHelperClass() throws Exception {
        Class<?> cached = universalIdHelperClassCache;
        if (cached != null) return cached;

        String primary = "X.07z5";
        try {
            Class<?> resolved = Class.forName(primary);
            universalIdHelperClassCache = resolved;
            return resolved;
        } catch (ClassNotFoundException ignored) {
            // Fall through to known names.
        }

        for (String name : UNIVERSAL_ID_HELPER_FALLBACKS) {
            if (name.equals(primary)) continue;
            try {
                Class<?> resolved = Class.forName(name);
                universalIdHelperClassCache = resolved;
                return resolved;
            } catch (ClassNotFoundException ignored) {
                // Try the next known name for this Instagram version.
            }
        }
        throw new ClassNotFoundException(primary);
    }

    public String getUniversalId(long mobileConfigSpecifier) {
        // Direct-id form (bit 62 set): the universe id sits at bits 28..47, no table lookup.
        // This matches Instagram's own extractor (LX/02ih.A00 / LX/07z9.A00 on 458).
        if (((mobileConfigSpecifier >>> 62) & 1L) == 1L) {
            return String.valueOf((mobileConfigSpecifier >>> 28) & 0xFFFFFL);
        }
        try {
            Class<?> universalIdHelperClass = this.getUniversalIdHelperClass();
            int universalId = (int) new Entity().getMethod(universalIdHelperClass, "A00", new Class[]{long.class}, mobileConfigSpecifier);
            return String.valueOf(universalId);
        } catch (Exception e){
            // Never let logging break flag decoding (e.g. off-device, where PikoUtils
            // static init touches Android classes that may not exist).
            try { PikoUtils.logger(e); } catch (Throwable ignored) {}
        }
        return "0";
    }

    public String getParamId(long mobileConfigSpecifier) {
        try{
            long shifted = mobileConfigSpecifier >>> 16;
            boolean flag = ((mobileConfigSpecifier >>> 62) & 1L) == 1L;
            // Same field split as Instagram's LX/07z9.A00: 12-bit param in the direct-id form,
            // 16-bit param in the table-indexed form.
            Object paramId = flag ? (shifted & 0xfff) : (shifted & 0xffff);
            return String.valueOf(paramId);
        } catch (Exception e){
            PikoUtils.logger(e);
        }
        return "0";
    }

    public long getMobileConfigSpecifier() {
        return mobileConfigSpecifier;
    }

    public void setMobileConfigSpecifier(long mobileConfigSpecifier) {
        this.mobileConfigSpecifier = mobileConfigSpecifier;
    }

    public String getUniversalName() {
        return universalName;
    }

    public void setUniversalName(String universalName) {
        this.universalName = universalName;
    }

    public String getParamName() {
        return paramName;
    }

    public void setParamName(String paramName) {
        this.paramName = paramName;
    }

    public String getUniversalId() {
        return universalId;
    }

    public void setUniversalId(String universalId) {
        this.universalId = universalId;
    }

    public String getParamId() {
        return paramId;
    }

    public void setParamId(String paramId) {
        this.paramId = paramId;
    }

    public String getConfigId(){
        return this.getUniversalId() + "::" + this.getParamId();
    }

    @java.lang.Override
    public java.lang.String toString() {
        return "DeveloperOptionsItem{" +
                "mobileConfigSpecifier=" + mobileConfigSpecifier +
                ", universalName='" + universalName + '\'' +
                ", paramName='" + paramName + '\'' +
                ", universalId='" + universalId + '\'' +
                ", paramId='" + paramId + '\'' +
                '}';
    }
}
