package com.fotmob.models;

/** Stand-in for FotMob's model in the filter tests; the fields and getters are called like the FotMobModels keys. */
public final class League {
    public int id;
    public int parentId;
    public String rawCountryCode = "ENG";
    public String nameNoLocalization;
    public String parentName;
    public boolean female;
    public String localizedName;

    public League(int id, String name) {
        this.id = id;
        nameNoLocalization = name;
    }

    public String shownName() {
        return localizedName == null ? nameNoLocalization : localizedName;
    }

    public String shownParentName() {
        return parentName;
    }
}
