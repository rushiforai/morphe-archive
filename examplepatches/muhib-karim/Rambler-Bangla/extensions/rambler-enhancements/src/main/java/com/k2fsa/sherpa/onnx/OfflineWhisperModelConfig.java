package com.k2fsa.sherpa.onnx;

public final class OfflineWhisperModelConfig {
    private String encoder = "";
    private String decoder = "";
    private String language = "";
    private String task = "transcribe";
    private int tailPaddings = -1;
    private boolean enableTokenTimestamps = false;
    private boolean enableSegmentTimestamps = false;

    public OfflineWhisperModelConfig() {}

    public String getEncoder() { return encoder; }
    public void setEncoder(String v) { this.encoder = v == null ? "" : v; }
    public String getDecoder() { return decoder; }
    public void setDecoder(String v) { this.decoder = v == null ? "" : v; }
    public String getLanguage() { return language; }
    public void setLanguage(String v) { this.language = v == null ? "" : v; }
    public String getTask() { return task; }
    public void setTask(String v) { this.task = v == null ? "transcribe" : v; }
    public int getTailPaddings() { return tailPaddings; }
    public void setTailPaddings(int v) { this.tailPaddings = v; }
    public boolean getEnableTokenTimestamps() { return enableTokenTimestamps; }
    public void setEnableTokenTimestamps(boolean v) { this.enableTokenTimestamps = v; }
    public boolean getEnableSegmentTimestamps() { return enableSegmentTimestamps; }
    public void setEnableSegmentTimestamps(boolean v) { this.enableSegmentTimestamps = v; }
}
