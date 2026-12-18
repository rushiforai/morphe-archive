package com.k2fsa.sherpa.onnx;

public final class OfflineModelConfig {
    private OfflineTransducerModelConfig transducer = new OfflineTransducerModelConfig();
    private OfflineParaformerModelConfig paraformer = new OfflineParaformerModelConfig();
    private OfflineWhisperModelConfig whisper = new OfflineWhisperModelConfig();
    private OfflineFireRedAsrModelConfig fireRedAsr = new OfflineFireRedAsrModelConfig();
    private OfflineMoonshineModelConfig moonshine = new OfflineMoonshineModelConfig();
    private OfflineNemoEncDecCtcModelConfig nemo = new OfflineNemoEncDecCtcModelConfig();
    private OfflineSenseVoiceModelConfig senseVoice = new OfflineSenseVoiceModelConfig();
    private OfflineDolphinModelConfig dolphin = new OfflineDolphinModelConfig();
    private OfflineZipformerCtcModelConfig zipformerCtc = new OfflineZipformerCtcModelConfig();
    private OfflineWenetCtcModelConfig wenetCtc = new OfflineWenetCtcModelConfig();
    private OfflineOmnilingualAsrCtcModelConfig omnilingual = new OfflineOmnilingualAsrCtcModelConfig();
    private OfflineMedAsrCtcModelConfig medasr = new OfflineMedAsrCtcModelConfig();
    private OfflineFunAsrNanoModelConfig funasrNano = new OfflineFunAsrNanoModelConfig();
    private OfflineQwen3AsrModelConfig qwen3Asr = new OfflineQwen3AsrModelConfig();
    private OfflineFireRedAsrCtcModelConfig fireRedAsrCtc = new OfflineFireRedAsrCtcModelConfig();
    private OfflineCanaryModelConfig canary = new OfflineCanaryModelConfig();
    private OfflineCohereTranscribeModelConfig cohereTranscribe = new OfflineCohereTranscribeModelConfig();
    private String teleSpeech = "";
    private int numThreads = 1;
    private boolean debug = false;
    private String provider = "cpu";
    private String modelType = "";
    private String tokens = "";
    private String modelingUnit = "cjkchar";
    private String bpeVocab = "";

    public OfflineModelConfig() {}

    public OfflineTransducerModelConfig getTransducer() { return transducer; }
    public void setTransducer(OfflineTransducerModelConfig v) { this.transducer = v == null ? new OfflineTransducerModelConfig() : v; }
    public OfflineParaformerModelConfig getParaformer() { return paraformer; }
    public void setParaformer(OfflineParaformerModelConfig v) { this.paraformer = v == null ? new OfflineParaformerModelConfig() : v; }
    public OfflineWhisperModelConfig getWhisper() { return whisper; }
    public void setWhisper(OfflineWhisperModelConfig v) { this.whisper = v == null ? new OfflineWhisperModelConfig() : v; }
    public OfflineFireRedAsrModelConfig getFireRedAsr() { return fireRedAsr; }
    public void setFireRedAsr(OfflineFireRedAsrModelConfig v) { this.fireRedAsr = v == null ? new OfflineFireRedAsrModelConfig() : v; }
    public OfflineMoonshineModelConfig getMoonshine() { return moonshine; }
    public void setMoonshine(OfflineMoonshineModelConfig v) { this.moonshine = v == null ? new OfflineMoonshineModelConfig() : v; }
    public OfflineNemoEncDecCtcModelConfig getNemo() { return nemo; }
    public void setNemo(OfflineNemoEncDecCtcModelConfig v) { this.nemo = v == null ? new OfflineNemoEncDecCtcModelConfig() : v; }
    public OfflineSenseVoiceModelConfig getSenseVoice() { return senseVoice; }
    public void setSenseVoice(OfflineSenseVoiceModelConfig v) { this.senseVoice = v == null ? new OfflineSenseVoiceModelConfig() : v; }
    public OfflineDolphinModelConfig getDolphin() { return dolphin; }
    public void setDolphin(OfflineDolphinModelConfig v) { this.dolphin = v == null ? new OfflineDolphinModelConfig() : v; }
    public OfflineZipformerCtcModelConfig getZipformerCtc() { return zipformerCtc; }
    public void setZipformerCtc(OfflineZipformerCtcModelConfig v) { this.zipformerCtc = v == null ? new OfflineZipformerCtcModelConfig() : v; }
    public OfflineWenetCtcModelConfig getWenetCtc() { return wenetCtc; }
    public void setWenetCtc(OfflineWenetCtcModelConfig v) { this.wenetCtc = v == null ? new OfflineWenetCtcModelConfig() : v; }
    public OfflineOmnilingualAsrCtcModelConfig getOmnilingual() { return omnilingual; }
    public void setOmnilingual(OfflineOmnilingualAsrCtcModelConfig v) { this.omnilingual = v == null ? new OfflineOmnilingualAsrCtcModelConfig() : v; }
    public OfflineMedAsrCtcModelConfig getMedasr() { return medasr; }
    public void setMedasr(OfflineMedAsrCtcModelConfig v) { this.medasr = v == null ? new OfflineMedAsrCtcModelConfig() : v; }
    public OfflineFunAsrNanoModelConfig getFunasrNano() { return funasrNano; }
    public void setFunasrNano(OfflineFunAsrNanoModelConfig v) { this.funasrNano = v == null ? new OfflineFunAsrNanoModelConfig() : v; }
    public OfflineQwen3AsrModelConfig getQwen3Asr() { return qwen3Asr; }
    public void setQwen3Asr(OfflineQwen3AsrModelConfig v) { this.qwen3Asr = v == null ? new OfflineQwen3AsrModelConfig() : v; }
    public OfflineFireRedAsrCtcModelConfig getFireRedAsrCtc() { return fireRedAsrCtc; }
    public void setFireRedAsrCtc(OfflineFireRedAsrCtcModelConfig v) { this.fireRedAsrCtc = v == null ? new OfflineFireRedAsrCtcModelConfig() : v; }
    public OfflineCanaryModelConfig getCanary() { return canary; }
    public void setCanary(OfflineCanaryModelConfig v) { this.canary = v == null ? new OfflineCanaryModelConfig() : v; }
    public OfflineCohereTranscribeModelConfig getCohereTranscribe() { return cohereTranscribe; }
    public void setCohereTranscribe(OfflineCohereTranscribeModelConfig v) { this.cohereTranscribe = v == null ? new OfflineCohereTranscribeModelConfig() : v; }
    public String getTeleSpeech() { return teleSpeech; }
    public void setTeleSpeech(String v) { this.teleSpeech = v == null ? "" : v; }
    public int getNumThreads() { return numThreads; }
    public void setNumThreads(int v) { this.numThreads = v; }
    public boolean getDebug() { return debug; }
    public void setDebug(boolean v) { this.debug = v; }
    public String getProvider() { return provider; }
    public void setProvider(String v) { this.provider = v == null ? "cpu" : v; }
    public String getModelType() { return modelType; }
    public void setModelType(String v) { this.modelType = v == null ? "" : v; }
    public String getTokens() { return tokens; }
    public void setTokens(String v) { this.tokens = v == null ? "" : v; }
    public String getModelingUnit() { return modelingUnit; }
    public void setModelingUnit(String v) { this.modelingUnit = v == null ? "cjkchar" : v; }
    public String getBpeVocab() { return bpeVocab; }
    public void setBpeVocab(String v) { this.bpeVocab = v == null ? "" : v; }
}
