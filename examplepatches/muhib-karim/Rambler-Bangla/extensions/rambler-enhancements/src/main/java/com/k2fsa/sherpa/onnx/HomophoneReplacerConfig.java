package com.k2fsa.sherpa.onnx;

public final class HomophoneReplacerConfig {
    private String dictDir = "";
    private String lexicon = "";
    private String ruleFsts = "";

    public HomophoneReplacerConfig() {}

    public HomophoneReplacerConfig(String dictDir, String lexicon, String ruleFsts) {
        this.dictDir = dictDir == null ? "" : dictDir;
        this.lexicon = lexicon == null ? "" : lexicon;
        this.ruleFsts = ruleFsts == null ? "" : ruleFsts;
    }

    public String getDictDir() { return dictDir; }
    public void setDictDir(String v) { this.dictDir = v == null ? "" : v; }
    public String getLexicon() { return lexicon; }
    public void setLexicon(String v) { this.lexicon = v == null ? "" : v; }
    public String getRuleFsts() { return ruleFsts; }
    public void setRuleFsts(String v) { this.ruleFsts = v == null ? "" : v; }
}
