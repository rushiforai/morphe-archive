package app.patchlab.music.aidj;

/**
 * Translates explicit quick-feedback actions into temporary session adjustments,
 * permanent listening profile updates, or explicit exclusions without overreacting
 * to a single ambiguous signal.
 */
public final class FeedbackLearningEngine {

    public enum Action {
        MORE_LIKE_THIS("Más música como esta", "More music like this"),
        SOMETHING_DIFFERENT("Algo diferente", "Something different"),
        NEW_MUSIC("Música nueva", "New music"),
        MORE_ENERGY("Más energía", "More energy"),
        LESS_ENERGY("Menos energía", "Less energy"),
        CHANGE_MOOD("Cambiar ambiente / género", "Change mood / genre"),
        AVOID_ARTIST("Evitar este artista", "Avoid this artist"),
        DONT_RECOMMEND_TRACK("No recomendar esta canción", "Don't recommend this track"),
        SKIP_INTERVENTION("Saltar intervención", "Skip remark"),
        SPEAK_LESS("Hablar menos", "Speak less"),
        SPEAK_MORE("Hablar más", "Speak more"),
        MUTE_DJ("Silenciar DJ", "Mute DJ"),
        RESET_SESSION("Reiniciar sesión", "Reset session");

        public final String labelEs;
        public final String labelEn;
        Action(String labelEs, String labelEn) { this.labelEs = labelEs; this.labelEn = labelEn; }
        public String label() { return DjI18n.t(labelEs, labelEn); }
    }

    private final ListeningProfileEngine profile;
    private final DjMemoryEngine memory;
    private volatile String sessionSteeringHint = "";
    private volatile int sessionEnergyDelta = 0;

    public FeedbackLearningEngine(ListeningProfileEngine profile, DjMemoryEngine memory) {
        this.profile = profile;
        this.memory = memory;
    }

    public String getSessionSteeringHint() { return sessionSteeringHint; }
    public int getSessionEnergyDelta() { return sessionEnergyDelta; }

    public void resetSessionFeedback() {
        sessionSteeringHint = "";
        sessionEnergyDelta = 0;
    }

    /**
     * Applies user feedback cleanly and returns a human-readable confirmation message.
     */
    public String apply(Action action, DjContextEngine.TrackInfo currentTrack, DjOrchestrator orchestrator) {
        if (action == null) return "";
        String artist = currentTrack != null ? currentTrack.artist : "";
        String title = currentTrack != null ? currentTrack.title : "";
        String vid = currentTrack != null ? currentTrack.mediaId : "";

        if (memory != null) memory.recordSessionFeedback(action.name() + (artist.isEmpty() ? "" : ":" + artist));

        switch (action) {
            case MORE_LIKE_THIS:
                if (profile != null && !artist.isEmpty()) profile.recordExplicitPositive(artist, title);
                sessionSteeringHint = !artist.isEmpty() ? ("more tracks similar to " + artist) : "similar vibe";
                if (orchestrator != null) orchestrator.requestReplanAsync("more_like_this");
                return DjI18n.t("Listo: priorizando más música en la línea de ", "Got it: prioritizing more tracks like ")
                        + (artist.isEmpty() ? DjI18n.t("esta pista", "this track") : artist);

            case SOMETHING_DIFFERENT:
                sessionSteeringHint = "something fresh and different from " + artist;
                if (orchestrator != null) orchestrator.requestReplanAsync("something_different");
                return DjI18n.t("Cambiando de rumbo musical en el próximo bloque", "Switching musical direction for the next block");

            case NEW_MUSIC:
                DjSettings.setMusicMode(DjSettings.MusicMode.DISCOVERY);
                sessionSteeringHint = "fresh new discoveries";
                if (orchestrator != null) orchestrator.requestReplanAsync("new_music");
                return DjI18n.t("Modo Discovery activado: priorizando música nueva", "Discovery mode on: prioritizing fresh tracks");

            case MORE_ENERGY:
                sessionEnergyDelta = Math.min(35, sessionEnergyDelta + 15);
                DjSettings.setEnergyLevel(Math.min(100, DjSettings.getEnergyLevel() + 15));
                sessionSteeringHint = "higher energy upbeat tracks";
                if (orchestrator != null) orchestrator.requestReplanAsync("more_energy");
                return DjI18n.t("Subiendo la energía de la sesión (", "Boosting session energy (") + DjSettings.getEnergyLevel() + "%)";

            case LESS_ENERGY:
                sessionEnergyDelta = Math.max(-35, sessionEnergyDelta - 15);
                DjSettings.setEnergyLevel(Math.max(10, DjSettings.getEnergyLevel() - 15));
                sessionSteeringHint = "calmer relaxed lower energy tracks";
                if (orchestrator != null) orchestrator.requestReplanAsync("less_energy");
                return DjI18n.t("Bajando la intensidad hacia un ambiente más relajado (", "Lowering energy for a calmer vibe (")
                        + DjSettings.getEnergyLevel() + "%)";

            case AVOID_ARTIST:
                if (profile != null && !artist.isEmpty()) profile.excludeArtist(artist);
                if (orchestrator != null) orchestrator.requestReplanAsync("avoid_artist");
                return artist.isEmpty()
                        ? DjI18n.t("No hay artista activo", "No active artist")
                        : (DjI18n.t("Artista excluido de recomendaciones: ", "Artist excluded from recommendations: ") + artist);

            case DONT_RECOMMEND_TRACK:
                if (profile != null && !title.isEmpty()) profile.excludeTrack(vid, title, artist);
                if (orchestrator != null) orchestrator.requestReplanAsync("avoid_track");
                return title.isEmpty()
                        ? DjI18n.t("No hay canción activa", "No active track")
                        : (DjI18n.t("No volveré a recomendar: ", "Won't recommend again: ") + title);

            case SKIP_INTERVENTION:
                if (orchestrator != null) orchestrator.cancelSpeechNow();
                return DjI18n.t("Intervención saltada; continúa la música", "Remark skipped; music continues");

            case SPEAK_LESS:
                stepFrequencyLess();
                return DjI18n.t("El DJ hablará menos (", "DJ will speak less (") + DjSettings.getFrequency().label() + ")";

            case SPEAK_MORE:
                stepFrequencyMore();
                return DjI18n.t("El DJ hablará un poco más (", "DJ will speak a bit more (") + DjSettings.getFrequency().label() + ")";

            case MUTE_DJ:
                DjSettings.setFrequency(DjSettings.Frequency.SILENT);
                if (orchestrator != null) orchestrator.cancelSpeechNow();
                return DjI18n.t("DJ silenciado (modo solo curaduría musical)", "DJ muted (music curation only)");

            case RESET_SESSION:
                resetSessionFeedback();
                if (memory != null) memory.resetSession();
                if (orchestrator != null) orchestrator.resetSession();
                return DjI18n.t("Sesión del AI DJ reiniciada", "AI DJ session reset");

            case CHANGE_MOOD:
            default:
                return DjI18n.t("Selecciona un nuevo ambiente en el menú", "Pick a new vibe in the menu");
        }
    }

    private static void stepFrequencyLess() {
        DjSettings.Frequency f = DjSettings.getFrequency();
        if (f == DjSettings.Frequency.EVERY_TRACK) DjSettings.setFrequency(DjSettings.Frequency.VERY_FREQUENT);
        else if (f == DjSettings.Frequency.VERY_FREQUENT) DjSettings.setFrequency(DjSettings.Frequency.FREQUENT);
        else if (f == DjSettings.Frequency.FREQUENT) DjSettings.setFrequency(DjSettings.Frequency.MODERATE);
        else if (f == DjSettings.Frequency.MODERATE) DjSettings.setFrequency(DjSettings.Frequency.SMART);
        else if (f == DjSettings.Frequency.SMART || f == DjSettings.Frequency.CUSTOM) DjSettings.setFrequency(DjSettings.Frequency.OCCASIONAL);
        else DjSettings.setFrequency(DjSettings.Frequency.ON_DEMAND);
    }

    private static void stepFrequencyMore() {
        DjSettings.Frequency f = DjSettings.getFrequency();
        if (f == DjSettings.Frequency.SILENT || f == DjSettings.Frequency.ON_DEMAND) DjSettings.setFrequency(DjSettings.Frequency.OCCASIONAL);
        else if (f == DjSettings.Frequency.OCCASIONAL || f == DjSettings.Frequency.VERY_OCCASIONAL) DjSettings.setFrequency(DjSettings.Frequency.SMART);
        else if (f == DjSettings.Frequency.SMART || f == DjSettings.Frequency.CUSTOM) DjSettings.setFrequency(DjSettings.Frequency.MODERATE);
        else if (f == DjSettings.Frequency.MODERATE) DjSettings.setFrequency(DjSettings.Frequency.FREQUENT);
        else if (f == DjSettings.Frequency.FREQUENT) DjSettings.setFrequency(DjSettings.Frequency.VERY_FREQUENT);
        else DjSettings.setFrequency(DjSettings.Frequency.EVERY_TRACK);
    }
}
