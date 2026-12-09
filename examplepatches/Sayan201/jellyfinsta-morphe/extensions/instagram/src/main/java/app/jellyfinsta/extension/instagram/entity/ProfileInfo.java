/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.extension.instagram.entity;

public class ProfileInfo extends Entity {
    public ProfileInfo(Object obj) {
        super(obj);
    }

    private Entity getProfileRelatedDetails() throws Exception {
        return super.getFieldAsEntity("fieldName");
    }

    public boolean isSelfProfile() throws Exception {
        Entity profileRelatedDetails = getProfileRelatedDetails();
        return Boolean.TRUE.equals(profileRelatedDetails.getField("fieldName"));
    }
}
