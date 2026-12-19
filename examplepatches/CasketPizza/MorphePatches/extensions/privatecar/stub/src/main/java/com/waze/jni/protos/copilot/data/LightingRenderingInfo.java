package com.waze.jni.protos.copilot.data;
public class LightingRenderingInfo extends com.google.w.du {
    public static native Builder newBuilder();
    public static class Builder extends com.google.w.dm {
        public native Builder setAmbientIntensity(float value);
        public native Builder setDiffuseIntensity(float value);
    }
}
