package com.k2fsa.sherpa.onnx;

public final class QnnConfig {
    private String backendLib = "";
    private String contextBinary = "";
    private String systemLib = "";

    public QnnConfig() {}

    public QnnConfig(String backendLib, String contextBinary, String systemLib) {
        this.backendLib = backendLib == null ? "" : backendLib;
        this.contextBinary = contextBinary == null ? "" : contextBinary;
        this.systemLib = systemLib == null ? "" : systemLib;
    }

    public String getBackendLib() { return backendLib; }
    public void setBackendLib(String v) { this.backendLib = v == null ? "" : v; }
    public String getContextBinary() { return contextBinary; }
    public void setContextBinary(String v) { this.contextBinary = v == null ? "" : v; }
    public String getSystemLib() { return systemLib; }
    public void setSystemLib(String v) { this.systemLib = v == null ? "" : v; }
}
