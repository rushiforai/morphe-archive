package app.patchlab.music.aidj;

/**
 * Translates explicit quick-feedback actions into temporary session adjustments,
 * permanent listening profile updates, or explicit exclusions without overreacting
 * to a single ambiguous signal.
 */
public final class FeedbackLearningEngine {

    public enum Action {
        MORE_LIKE_THIS("Más música como esta"),
        SOMETHING_DIFFERENT("Algo diferente"),
        NEW_MUSIC("Música nueva"),
        MORE_ENERGY("Más energía"),
        LESS_ENERGY("Menos energía"),
        CHANGE_MOOD("Cambiar ambiente / género"),
        AVOID_ARTIST("Evitar este artista"),
        DONT_RECOMMEND_TRACK("No recomendar esta canción"),
        SKIP_INTERVENTION("Saltar intervención"),
        SPEAK_LESS("Hablar menos"),
        SPEAK_MORE("Hablar más"),
        MUTE_DJ("Silenciar DJ"),
        RESET_SESSION("Reiniciar sesión");

        public final String labelEs;
        Action(String labelEs) { this.labelEs = labelEs; }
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
                return "Listo: priorizando más música en la línea de " + (artist.isEmpty() ? "esta pista" : artist);

            case SOMETHING_DIFFERENT:
                sessionSteeringHint = "something fresh and different from " + artist;
                if (orchestrator != null) orchestrator.requestReplanAsync("something_different");
                return "Cambiando de rumbo musical en el próximo bloque";

            case NEW_MUSIC:
                DjSettings.setMusicMode(DjSettings.MusicMode.DISCOVERY);
                sessionSteeringHint = "fresh new discoveries";
                if (orchestrator != null) orchestrator.requestReplanAsync("new_music");
                return "Modo Discovery activado: priorizando música nueva";

            case MORE_ENERGY:
                sessionEnergyDelta = Math.min(35, sessionEnergyDelta + 15);
                DjSettings.setEnergyLevel(Math.min(100, DjSettings.getEnergyLevel() + 15));
                sessionSteeringHint = "higher energy upbeat tracks";
                if (orchestrator != null) orchestrator.requestReplanAsync("more_energy");
                return "Subiendo la energía de la sesión (" + DjSettings.getEnergyLevel() + "%)";

            case LESS_ENERGY:
                sessionEnergyDelta = Math.max(-35, sessionEnergyDelta - 15);
                DjSettings.setEnergyLevel(Math.max(10, DjSettings.getEnergyLevel() - 15));
                sessionSteeringHint = "calmer relaxed lower energy tracks";
                if (orchestrator != null) orchestrator.requestReplanAsync("less_energy");
                return "Bajando la intensidad hacia un ambiente más relajado (" + DjSettings.getEnergyLevel() + "%)";

            case AVOID_ARTIST:
                if (profile != null && !artist.isEmpty()) profile.excludeArtist(artist);
                if (orchestrator != null) orchestrator.requestReplanAsync("avoid_artist");
                return artist.isEmpty() ? "No hay artista activo" : ("Artista excluido de recomendaciones: " + artist);

            case DONT_RECOMMEND_TRACK:
                if (profile != null && !title.isEmpty()) profile.excludeTrack(vid, title, artist);
                if (orchestrator != null) orchestrator.requestReplanAsync("avoid_track");
                return title.isEmpty() ? "No hay canción activa" : ("No volveré a recomendar: " + title);

            case SKIP_INTERVENTION:
                if (orchestrator != null) orchestrator.cancelSpeechNow();
                return "Intervención saltada; continúa la música";

            case SPEAK_LESS:
                stepFrequencyLess();
                return "El DJ hablará menos (" + DjSettings.getFrequency().labelEs + ")";

            case SPEAK_MORE:
                stepFrequencyMore();
                return "El DJ hablará un poco más (" + DjSettings.getFrequency().labelEs + ")";

            case MUTE_DJ:
                DjSettings.setFrequency(DjSettings.Frequency.SILENT);
                if (orchestrator != null) orchestrator.cancelSpeechNow();
                return "DJ silenciado (modo solo curaduría musical)";

            case RESET_SESSION:
                resetSessionFeedback();
                if (memory != null) memory.resetSession();
                if (orchestrator != null) orchestrator.resetSession();
                return "Sesión del AI DJ reiniciada";

            case CHANGE_MOOD:
            default:
                return "Selecciona un nuevo ambiente en el menú";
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
