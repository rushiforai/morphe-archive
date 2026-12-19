package com.waze.jni.protos.copilot.data;
public class CarRenderingInfo extends com.google.w.du {
    public static native Builder newBuilder();
    public static class Builder extends com.google.w.dm {
        public native Builder setCarName(String name);
        public native Builder setModelFileName(String path);
        public native Builder setNormalTextureFilePath(String path);
        public native Builder setShareTextureFilePath(String path);
        public native Builder setTaxiTextureFilePath(String path);
        public native Builder setScale(float scale);
        public native Builder setLightingInfo(LightingRenderingInfo lighting);
    }
}
