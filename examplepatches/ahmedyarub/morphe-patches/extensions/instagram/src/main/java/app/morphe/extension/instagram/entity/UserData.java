/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */


package app.morphe.extension.instagram.entity;

import com.instagram.common.typedurl.ImageUrl;

/**
 * A user. Its values are read by json key ({@link Entity#byKey}): 458 inlined the user getters
 * into their callers.
 */
public class UserData extends Entity {
    private final Object obj;

    public UserData(Object obj) {
        super(obj);
        this.obj = obj;
    }

    private Object key(String jsonKey) throws Exception {
        return Entity.byKey(this.obj, jsonKey);
    }

    public Boolean isVerified() throws Exception {
        return (Boolean) this.key("is_verified");
    }

    public String getUsername() throws Exception {
        return (String) this.key("username");
    }

    public String getFullName() throws Exception {
        String name = (String) this.key("full_name");
        if(name!=null && !name.isEmpty() && name.length()>0){
            return name;
        }
        // Some users don't have fullname, but only username.
        return this.getUsername();
    }

    public String getBio() throws Exception {
        return (String) this.key("biography");
    }

    public String getProfilePictureUrl() throws Exception {
        Object profilePicObject = this.key("hd_profile_pic_url_info");
        if(profilePicObject!=null){
            Entity profilePicEntity = new Entity(profilePicObject);
            return (String) profilePicEntity.getMethod("getUrl");
        }
        return "";
    }

    public ImageUrl getLowResProfilePicture() throws Exception {
        return (ImageUrl) this.key("profile_pic_url");
    }

    /** The public permalink of this profile: what "share" and "copy link" both hand out. */
    public String getProfileLink() throws Exception {
        return "https://www.instagram.com/" + getUsername() + "/";
    }

    /** The user's id, which the model keeps under "strong_id__". */
    public String getUserId() throws Exception {
        return (String) this.key("strong_id__");
    }

}
