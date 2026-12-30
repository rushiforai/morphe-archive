package dev.electroundead.gboardvoice;

import org.junit.Test;
import static org.junit.Assert.*;

public class VoiceFeaturesTest {
    @Test
    public void keepsConfiguredProviderWhenEngineIsBundled() {
        assertEquals(
                VoiceSettings.PROVIDER_GIGAAM_DEV,
                VoiceFeatures.resolveEffectiveProvider(
                        VoiceSettings.PROVIDER_GIGAAM_DEV, true, true, false, false, false));
        assertEquals(
                VoiceSettings.PROVIDER_TINYASR,
                VoiceFeatures.resolveEffectiveProvider(
                        VoiceSettings.PROVIDER_TINYASR, true, true, false, false, false));
        assertEquals(
                VoiceSettings.PROVIDER_ELEVENLABS,
                VoiceFeatures.resolveEffectiveProvider(
                        VoiceSettings.PROVIDER_ELEVENLABS, true, true, true, false, false));
    }

    @Test
    public void fallsBackToTinyAsrWhenOnlyTinyAsrIsBundled() {
        assertEquals(
                VoiceSettings.PROVIDER_TINYASR,
                VoiceFeatures.resolveEffectiveProvider(
                        VoiceSettings.PROVIDER_GIGAAM_DEV, false, true, false, false, false));
    }

    @Test
    public void fallsBackToGigaAmWhenOnlyGigaAmIsBundled() {
        assertEquals(
                VoiceSettings.PROVIDER_GIGAAM_DEV,
                VoiceFeatures.resolveEffectiveProvider(
                        VoiceSettings.PROVIDER_TINYASR, true, false, false, false, false));
    }

    @Test
    public void fallsBackToConfiguredCloudOrStockInCloudOnlyBuild() {
        assertEquals(
                VoiceSettings.PROVIDER_ELEVENLABS,
                VoiceFeatures.resolveEffectiveProvider(
                        VoiceSettings.PROVIDER_GIGAAM_DEV, false, false, true, true, true));
        assertEquals(
                VoiceSettings.PROVIDER_DEEPGRAM,
                VoiceFeatures.resolveEffectiveProvider(
                        VoiceSettings.PROVIDER_GIGAAM_DEV, false, false, false, true, true));
        assertEquals(
                VoiceSettings.PROVIDER_GROQ,
                VoiceFeatures.resolveEffectiveProvider(
                        VoiceSettings.PROVIDER_GIGAAM_DEV, false, false, false, false, true));
        assertEquals(
                VoiceSettings.PROVIDER_STOCK,
                VoiceFeatures.resolveEffectiveProvider(
                        VoiceSettings.PROVIDER_GIGAAM_DEV, false, false, false, false, false));
    }
}
