package com.magycal.ottmodels.core;

import java.util.HashMap;

public class MGOTTCoreContent {
    public enum ActionType {
        detail, epg, link, live, search, shorts, unknown, vod;
        public String getValue() { return name(); }
    }
    public enum ContentType {
        movie, series, episode, shorts, catchup, unknown;
        public String getValue() { return name(); }
    }
    public enum ImageType {
        background, poster, qrcode, thumbnail, landscape, highlight, highlight_slim, logo, unknown;
        public String getValue() { return name(); }
    }
    public MGOTTCoreContent() {}
    public MGOTTCoreContent(String id, String title) {}
    public ActionType getActionType() { return null; }
    public String getActionValue() { return null; }
    public ContentType getContentType() { return null; }
    public HashMap getExtraParameters() { return null; }
    public String getId() { return null; }
    public String getMediaId() { return null; }
    public String getTitle() { return null; }
    public int getDuration() { return 0; }
    public boolean isPremium() { return false; }
    public HashMap<ImageType, String> getImages() { return null; }
    public void setId(String value) {}
    public void setTitle(String value) {}
    public void setShortDescription(String value) {}
    public void setDuration(int value) {}
    public void setMediaId(String value) {}
    public void setAction(String value) {}
    public void setActionValue(String value) {}
    public void setContent(String value) {}
    public void setPremium(boolean value) {}
    public void setImages(HashMap<ImageType, String> value) {}
    public void setExtraParameters(HashMap<String, Object> value) {}
    public void setUserContent(MGOTTCoreUserContent value) {}
}
