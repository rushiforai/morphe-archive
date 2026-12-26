package app.patchlab.music.aidj;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Rich, persona-aware, segment-rotating local radio script engine for PatchLab AI DJ v4.0.
 * - 160+ natural, distinct ES & EN lines across 6 DJ personas and 13 rotating radio segments.
 * - Zero cliché spam, zero hardcoded listener-name prefixing, zero back-to-back repeats.
 * - Uses ONLY real metadata (artist, title, album, duration, streak, weekday/time, prev/next tracks).
 */
public final class DjScriptBank {

    public enum Segment {
        SESSION_OPEN("Apertura", "Open"),
        TRACK_HANDOFF("Transición", "Handoff"),
        PRE_TRANSITION_TEASE("Adelanto", "Next tease"),
        MID_SONG_PULSE("Pulso", "Mid-song pulse"),
        SAME_ARTIST_STREAK("Doble de artista", "Artist streak"),
        VIBE_CONTRAST("Giro de vibra", "Vibe shift"),
        ALBUM_NOD("Álbum", "Album nod"),
        DAY_TIME_CHECK("Momento del día", "Time check"),
        PLAYFUL_ASIDE("Chispa", "Playful aside"),
        LISTENER_QUESTION("Pregunta", "Question"),
        SESSION_MILESTONE("Racha", "Milestone"),
        DURATION_NOTE("Duración", "Track pace"),
        QUIET_BREATHE("Respiro", "Quiet pause");

        public final String labelEs;
        public final String labelEn;

        Segment(String labelEs, String labelEn) {
            this.labelEs = labelEs;
            this.labelEn = labelEn;
        }

        public String label() {
            return DjI18n.t(labelEs, labelEn);
        }
    }

    public static final class GeneratedScript {
        public final String text;
        public final Segment segment;
        public final boolean usedListenerName;

        public GeneratedScript(String text, Segment segment, boolean usedListenerName) {
            this.text = text;
            this.segment = segment;
            this.usedListenerName = usedListenerName;
        }
    }

    private static final Random RNG = new Random();

    private DjScriptBank() {}

    /**
     * Selects the next radio segment archetype, rotating away from recently used segments
     * and leaning into real musical context (same-artist streaks, album metadata, milestones,
     * duration shifts, language flips, and day/time context).
     */
    public static Segment chooseNextSegment(
            DjContextEngine.ContextSnapshot snap,
            String trigger,
            DjSettings.HostPersona persona,
            int humorLevel,
            boolean showSegments,
            List<String> recentSegments,
            DjContextEngine.TrackInfo upcomingOverride
    ) {
        if ("session_start".equals(trigger)) {
            return Segment.SESSION_OPEN;
        }
        if ("pre_transition_intro".equals(trigger) || "prefetch_next".equals(trigger)) {
            DjContextEngine.TrackInfo up = upcomingOverride != null ? upcomingOverride
                    : (snap != null ? snap.next : null);
            if (up != null && up.isValid()) {
                return Segment.PRE_TRANSITION_TEASE;
            }
        }
        if ("mid_song_ambient".equals(trigger)) {
            if (!showSegments) return Segment.MID_SONG_PULSE;
            List<Segment> midPool = new ArrayList<>();
            midPool.add(Segment.MID_SONG_PULSE);
            if (persona == DjSettings.HostPersona.MINIMAL || persona == DjSettings.HostPersona.LATE_NIGHT) {
                midPool.add(Segment.QUIET_BREATHE);
            }
            if (DjSettings.isAllowLocalTime()) {
                midPool.add(Segment.DAY_TIME_CHECK);
            }
            if (humorLevel >= 35 || persona == DjSettings.HostPersona.WITTY) {
                midPool.add(Segment.PLAYFUL_ASIDE);
            }
            midPool.add(Segment.LISTENER_QUESTION);
            if (snap != null && snap.current != null && hasDistinctAlbum(snap.current)) {
                midPool.add(Segment.ALBUM_NOD);
            }
            if (snap != null && snap.current != null && (snap.current.durationMs >= 290_000L
                    || (snap.current.durationMs > 0L && snap.current.durationMs <= 165_000L))) {
                midPool.add(Segment.DURATION_NOTE);
            }
            return pickFreshSegment(midPool, recentSegments);
        }

        if (!showSegments) {
            return Segment.TRACK_HANDOFF;
        }

        List<Segment> candidates = new ArrayList<>();
        DjContextEngine.TrackInfo cur = snap != null ? snap.current : null;
        DjContextEngine.TrackInfo prev = snap != null ? snap.previous : null;

        // Strong context-driven segments get priority when real metadata supports them
        if (cur != null && prev != null && sameArtist(prev, cur)) {
            candidates.add(Segment.SAME_ARTIST_STREAK);
            candidates.add(Segment.SAME_ARTIST_STREAK);
        }
        if (cur != null && prev != null && hasNotableContrast(prev, cur)) {
            candidates.add(Segment.VIBE_CONTRAST);
            candidates.add(Segment.VIBE_CONTRAST);
        }
        if (snap != null && snap.tracksPlayedInSession >= 5 && snap.tracksPlayedInSession % 5 == 0) {
            candidates.add(Segment.SESSION_MILESTONE);
            candidates.add(Segment.SESSION_MILESTONE);
        }
        if (cur != null && hasDistinctAlbum(cur)) {
            candidates.add(Segment.ALBUM_NOD);
        }
        if (cur != null && (cur.durationMs >= 290_000L
                || (cur.durationMs > 0L && cur.durationMs <= 165_000L))) {
            candidates.add(Segment.DURATION_NOTE);
        }

        candidates.add(Segment.TRACK_HANDOFF);
        if (DjSettings.isAllowLocalTime()) {
            candidates.add(Segment.DAY_TIME_CHECK);
        }
        if (humorLevel >= 30 || persona == DjSettings.HostPersona.WITTY) {
            candidates.add(Segment.PLAYFUL_ASIDE);
            if (persona == DjSettings.HostPersona.WITTY) candidates.add(Segment.PLAYFUL_ASIDE);
        }
        if (persona != DjSettings.HostPersona.MINIMAL) {
            candidates.add(Segment.LISTENER_QUESTION);
        }
        if (persona == DjSettings.HostPersona.MINIMAL || persona == DjSettings.HostPersona.LATE_NIGHT) {
            candidates.add(Segment.QUIET_BREATHE);
        }
        return pickFreshSegment(candidates, recentSegments);
    }

    /**
     * Generates a fresh, persona-styled, anti-repetition-checked local script.
     */
    public static GeneratedScript generate(
            DjContextEngine.ContextSnapshot snap,
            String trigger,
            DjContextEngine.TrackInfo upcomingOverride,
            List<String> recentScripts,
            List<String> dislikedScripts,
            List<String> recentSegments,
            boolean allowListenerName,
            String listenerName,
            DjSettings.HostPersona persona,
            DjSettings.Mood mood,
            int energyLevel,
            int humorLevel,
            boolean showSegments
    ) {
        return generate(
                snap, trigger, upcomingOverride, recentScripts, dislikedScripts, recentSegments,
                allowListenerName, listenerName, persona, mood, energyLevel, humorLevel, showSegments,
                Calendar.getInstance()
        );
    }

    public static GeneratedScript generate(
            DjContextEngine.ContextSnapshot snap,
            String trigger,
            DjContextEngine.TrackInfo upcomingOverride,
            List<String> recentScripts,
            List<String> dislikedScripts,
            List<String> recentSegments,
            boolean allowListenerName,
            String listenerName,
            DjSettings.HostPersona persona,
            DjSettings.Mood mood,
            int energyLevel,
            int humorLevel,
            boolean showSegments,
            Calendar nowCal
    ) {
        boolean english = snap != null && "en".equalsIgnoreCase(snap.resolvedLang);
        DjSettings.HostPersona effPersona = persona != null ? persona : DjSettings.HostPersona.NATURAL;
        Segment primarySeg = chooseNextSegment(snap, trigger, effPersona, humorLevel, showSegments, recentSegments, upcomingOverride);

        DjContextEngine.TrackInfo cur = snap != null ? snap.current : null;
        DjContextEngine.TrackInfo prev = snap != null ? snap.previous : null;
        DjContextEngine.TrackInfo next = upcomingOverride != null ? upcomingOverride
                : (snap != null ? snap.next : null);

        String title = cur != null && cur.isValid() ? DjBrainContract.cleanTrackTitleForSpeech(cur.title) : "";
        String artist = cur != null && !cur.artist.isEmpty() ? DjBrainContract.cleanArtistForSpeech(cur.artist) : "";
        String album = cur != null && hasDistinctAlbum(cur) ? DjBrainContract.cleanTrackTitleForSpeech(cur.album) : "";
        String prevTitle = prev != null && prev.isValid() ? DjBrainContract.cleanTrackTitleForSpeech(prev.title) : "";
        String prevArtist = prev != null && !prev.artist.isEmpty() ? DjBrainContract.cleanArtistForSpeech(prev.artist) : "";
        String nextTitle = next != null && next.isValid() ? DjBrainContract.cleanTrackTitleForSpeech(next.title) : "";
        String nextArtist = next != null && !next.artist.isEmpty() ? DjBrainContract.cleanArtistForSpeech(next.artist) : "";
        long durMs = cur != null ? cur.durationMs : 0L;
        int tracksCount = snap != null ? Math.max(1, snap.tracksPlayedInSession) : 1;

        List<String> combinedAvoid = new ArrayList<>();
        if (recentScripts != null) combinedAvoid.addAll(recentScripts);
        if (dislikedScripts != null) combinedAvoid.addAll(dislikedScripts);

        // Try primary segment first, then rotate through complementary segments so we ALWAYS find a fresh line
        List<Segment> fallbackOrder = new ArrayList<>();
        fallbackOrder.add(primarySeg);
        Segment[] backups = new Segment[] {
                Segment.TRACK_HANDOFF, Segment.PLAYFUL_ASIDE, Segment.LISTENER_QUESTION,
                Segment.DAY_TIME_CHECK, Segment.MID_SONG_PULSE, Segment.QUIET_BREATHE,
                Segment.DURATION_NOTE, Segment.ALBUM_NOD
        };
        for (Segment b : backups) {
            if (b != primarySeg) fallbackOrder.add(b);
        }

        // Only weave listener name naturally into ~45% of eligible rare turns, never forced!
        String safeName = (allowListenerName && listenerName != null) ? listenerName.trim() : "";
        boolean tryWeaveName = !safeName.isEmpty() && RNG.nextInt(100) < 45;

        String bestFallback = "";
        Segment bestSeg = primarySeg;
        double lowestScore = Double.MAX_VALUE;

        for (Segment seg : fallbackOrder) {
            List<String> pool = buildCandidatesFor(
                    seg, english, effPersona, mood, energyLevel,
                    title, artist, album, prevTitle, prevArtist, nextTitle, nextArtist,
                    durMs, tracksCount, nowCal
            );
            shuffle(pool);
            for (String candidate : pool) {
                if (candidate == null || candidate.trim().isEmpty()) continue;
                String cleaned = candidate.trim();
                SemanticRepetitionDetector.Evaluation ev =
                        SemanticRepetitionDetector.evaluate(cleaned, combinedAvoid, 0.50, 0.42);
                if (ev.accepted && !isDislikedMatch(cleaned, dislikedScripts) && !sharesRecentOpener(cleaned, recentScripts, 6)) {
                    boolean usedName = false;
                    if (tryWeaveName && seg != Segment.QUIET_BREATHE) {
                        String woven = weaveNameNaturally(cleaned, safeName);
                        if (!woven.equals(cleaned)) {
                            cleaned = woven;
                            usedName = true;
                        }
                    }
                    return new GeneratedScript(cleaned, seg, usedName);
                }
                double score = ev.maxCosine + ev.maxBigramJaccard + (isDislikedMatch(cleaned, dislikedScripts) ? 5.0 : 0.0);
                if (score < lowestScore) {
                    lowestScore = score;
                    bestFallback = cleaned;
                    bestSeg = seg;
                }
            }
        }

        if (bestFallback.isEmpty()) {
            bestFallback = english
                    ? "Let's ride the next minute of this track."
                    : "Dejemos respirar un rato esta canción.";
        }
        return new GeneratedScript(bestFallback, bestSeg, false);
    }

    /**
     * Returns a compact director brief for the LLM Brain explaining what angle/segment to use this turn.
     */
    public static String segmentDirectiveForLlm(Segment segment, boolean spanish) {
        if (segment == null) segment = Segment.TRACK_HANDOFF;
        switch (segment) {
            case SESSION_OPEN:
                return spanish
                        ? "Ángulo de este turno (APERTURA): Arranca la sesión con una frase fresca y distinta a cualquier bienvenida radial típica. Prohibido decir 'ya estamos al aire' o 'en cabina'."
                        : "Turn angle (OPEN): Start the session with a fresh, unscripted opening. Avoid 'we are live' or 'in the booth'.";
            case SAME_ARTIST_STREAK:
                return spanish
                        ? "Ángulo de este turno (DOBLE DE ARTISTA): Destaca que repite el mismo artista en la mezcla como un guiño cómplice (solo usando los nombres reales de current_track y previous_track)."
                        : "Turn angle (ARTIST STREAK): Playfully note that the same artist came up back-to-back using only real track metadata.";
            case VIBE_CONTRAST:
                return spanish
                        ? "Ángulo de este turno (GIRO DE VIBRA): Comenta el cambio de ritmo, duración o idioma entre previous_track y current_track."
                        : "Turn angle (VIBE SHIFT): Riff briefly on the mood, length, or language shift from previous_track to current_track.";
            case ALBUM_NOD:
                return spanish
                        ? "Ángulo de este turno (ÁLBUM): Menciona de pasada el álbum real de current_track (sin inventar datos ni fechas que no estén en el JSON)."
                        : "Turn angle (ALBUM NOD): Casually nod to current_track's real album name without inventing years or trivia.";
            case DAY_TIME_CHECK:
                return spanish
                        ? "Ángulo de este turno (MOMENTO DEL DÍA): Conecta la canción con weekday_and_time (ej. ritmo de viernes, calma de domingo o madrugada) de forma natural y breve."
                        : "Turn angle (TIME CHECK): Tie the track briefly to weekday_and_time in a grounded, casual way.";
            case PLAYFUL_ASIDE:
                return spanish
                        ? "Ángulo de este turno (CHISPA / HUMOR LIGERO): Suelta un comentario ingenioso, cotidiano o irónico suave sobre cómo pega este tema, sin chistes malos ni exagerar."
                        : "Turn angle (PLAYFUL ASIDE): Drop a light, witty, relatable aside about the moment or track without cheesy jokes.";
            case LISTENER_QUESTION:
                return spanish
                        ? "Ángulo de este turno (PREGUNTA RETÓRICA): Cierra con una pregunta ligera y cómplice que invite a pensar o sonreír (sin sonar a encuesta ni forzar respuesta)."
                        : "Turn angle (RHETORICAL QUESTION): End with a light, conversational question that fits the vibe.";
            case SESSION_MILESTONE:
                return spanish
                        ? "Ángulo de este turno (RACHA): Celebra brevemente la racha real de canciones que van en la sesión (tracks_played_in_session)."
                        : "Turn angle (MILESTONE): Briefly acknowledge the real session track count.";
            case DURATION_NOTE:
                return spanish
                        ? "Ángulo de este turno (DURACIÓN): Comenta de forma divertida si es un tema cortito y al grano o uno largo para perderse un rato, usando duration_sec."
                        : "Turn angle (TRACK LENGTH): Playfully nod to whether this track is a quick punch or a long slow burn, using duration_sec.";
            case PRE_TRANSITION_TEASE:
                return spanish
                        ? "Ángulo de este turno (ADELANTO): Crea expectativa breve por upcoming_user_queue_track sin anunciar como robot 'a continuación viene'."
                        : "Turn angle (TEASE): Tease upcoming_user_queue_track naturally without robotic 'coming up next' phrasing.";
            case QUIET_BREATHE:
                return spanish
                        ? "Ángulo de este turno (RESPIRO): Máximo 1 frase muy corta y calmada que acompañe sin estorbar."
                        : "Turn angle (QUIET PAUSE): One ultra-short, calm sentence that barely disturbs the song.";
            case MID_SONG_PULSE:
                return spanish
                        ? "Ángulo de este turno (PULSO A MEDIO TEMA): Comenta una sensación puntual de este instante de la canción en una sola frase natural."
                        : "Turn angle (MID-SONG PULSE): React briefly to the current moment of the song in one natural sentence.";
            case TRACK_HANDOFF:
            default:
                return spanish
                        ? "Ángulo de este turno (TRANSICIÓN): Enlaza con naturalidad la vibra entre previous_track y current_track como un amigo cambiando de canción."
                        : "Turn angle (HANDOFF): Bridge previous_track into current_track naturally like a friend on aux.";
        }
    }

    public static String describeWeekdayAndTime(Calendar cal, boolean spanish) {
        if (cal == null) cal = Calendar.getInstance();
        int dow = cal.get(Calendar.DAY_OF_WEEK);
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        String day;
        String part;
        if (spanish) {
            switch (dow) {
                case Calendar.MONDAY: day = "lunes"; break;
                case Calendar.TUESDAY: day = "martes"; break;
                case Calendar.WEDNESDAY: day = "miércoles"; break;
                case Calendar.THURSDAY: day = "jueves"; break;
                case Calendar.FRIDAY: day = "viernes"; break;
                case Calendar.SATURDAY: day = "sábado"; break;
                default: day = "domingo"; break;
            }
            if (hour >= 5 && hour < 12) part = "por la mañana";
            else if (hour >= 12 && hour < 18) part = "por la tarde";
            else if (hour >= 18 && hour < 22) part = "al caer la noche";
            else part = "de madrugada";
            return day + " " + part;
        }
        switch (dow) {
            case Calendar.MONDAY: day = "Monday"; break;
            case Calendar.TUESDAY: day = "Tuesday"; break;
            case Calendar.WEDNESDAY: day = "Wednesday"; break;
            case Calendar.THURSDAY: day = "Thursday"; break;
            case Calendar.FRIDAY: day = "Friday"; break;
            case Calendar.SATURDAY: day = "Saturday"; break;
            default: day = "Sunday"; break;
        }
        if (hour >= 5 && hour < 12) part = "morning";
        else if (hour >= 12 && hour < 18) part = "afternoon";
        else if (hour >= 18 && hour < 22) part = "evening";
        else part = "late night";
        return day + " " + part;
    }

    private static List<String> buildCandidatesFor(
            Segment seg,
            boolean en,
            DjSettings.HostPersona persona,
            DjSettings.Mood mood,
            int energy,
            String title,
            String artist,
            String album,
            String prevTitle,
            String prevArtist,
            String nextTitle,
            String nextArtist,
            long durMs,
            int tracksCount,
            Calendar cal
    ) {
        List<String> out = new ArrayList<>();
        boolean calm = mood == DjSettings.Mood.RELAX || mood == DjSettings.Mood.NIGHT
                || mood == DjSettings.Mood.FOCUS || energy <= 36
                || persona == DjSettings.HostPersona.LATE_NIGHT || persona == DjSettings.HostPersona.MINIMAL;
        boolean hasArtist = !artist.isEmpty();
        boolean hasTitle = !title.isEmpty();
        boolean hasPrevArtist = !prevArtist.isEmpty();
        boolean hasNext = !nextTitle.isEmpty();
        boolean hasNextArtist = !nextArtist.isEmpty();

        if (en) {
            addEnglishCandidates(out, seg, persona, calm, title, artist, album,
                    prevTitle, prevArtist, nextTitle, nextArtist,
                    hasTitle, hasArtist, hasPrevArtist, hasNext, hasNextArtist, durMs, tracksCount, cal);
        } else {
            addSpanishCandidates(out, seg, persona, calm, title, artist, album,
                    prevTitle, prevArtist, nextTitle, nextArtist,
                    hasTitle, hasArtist, hasPrevArtist, hasNext, hasNextArtist, durMs, tracksCount, cal);
        }
        return out;
    }

    private static void addSpanishCandidates(
            List<String> out, Segment seg, DjSettings.HostPersona persona, boolean calm,
            String title, String artist, String album,
            String prevTitle, String prevArtist, String nextTitle, String nextArtist,
            boolean hasTitle, boolean hasArtist, boolean hasPrevArtist, boolean hasNext, boolean hasNextArtist,
            long durMs, int tracksCount, Calendar cal
    ) {
        int dow = cal.get(Calendar.DAY_OF_WEEK);
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        boolean weekend = (dow == Calendar.FRIDAY && hour >= 17) || dow == Calendar.SATURDAY || dow == Calendar.SUNDAY;
        boolean late = hour >= 22 || hour < 5;
        boolean morning = hour >= 5 && hour < 12;

        switch (seg) {
            case SESSION_OPEN:
                if (persona == DjSettings.HostPersona.LATE_NIGHT || (calm && late)) {
                    out.add("Baja un poco el brillo de la pantalla, que esta tanda pide oídos atentos.");
                    out.add("Noche tranquila, luces suaves y cero prisa por llegar al final de la playlist.");
                    out.add("Abrimos despacio, una canción detrás de otra para bajar revoluciones.");
                    out.add("El reloj ya no apura tanto a esta hora. Arrancamos con calma.");
                } else if (persona == DjSettings.HostPersona.CLUB_HOST) {
                    out.add("Micrófono abierto un segundo y te devuelvo el beat de inmediato.");
                    out.add("Pulso arriba desde el primer compás, que no se enfríe la mezcla.");
                    out.add("Primera parada de la tanda, vamos derecho al ritmo.");
                    out.add("Sin rodeos ni discursos largos: arrancamos fuerte.");
                } else if (persona == DjSettings.HostPersona.WITTY) {
                    out.add("Prometo hablar poco y dejar que las canciones hagan el trabajo pesado.");
                    out.add("Oficialmente interrumpo el silencio solo para darle algo de contexto al caos musical.");
                    out.add("Si algo suena raro le echamos la culpa al algoritmo; si suena brutal, fui yo.");
                    out.add("Dos botones y ya estamos listos. Que empiece el desfile de canciones.");
                } else if (persona == DjSettings.HostPersona.MINIMAL) {
                    out.add("Empieza la tanda. Disfrútala.");
                    out.add("Pongo el micrófono bajito y te dejo con la música.");
                    out.add("Casi no voy a molestar hoy. Buen viaje.");
                } else if (persona == DjSettings.HostPersona.MELOMANO) {
                    out.add("Vamos a poner atención a los detalles, desde los arreglos hasta el orden de los temas.");
                    out.add("Una buena secuencia lo cambia todo. Arrancamos la escucha.");
                    out.add("Listos para recorrer estilos, épocas y cortes que se entienden entre sí.");
                } else {
                    out.add("Qué buen rato para poner música de verdad y desconectarse un poco.");
                    out.add("Arrancamos esta tanda sin libreto, viendo hacia dónde nos lleva la cola.");
                    out.add("Primera pista servida, nos acompañamos un rato por aquí.");
                    out.add("Me sumo un segundo para abrir el hilo y ya te suelto la música.");
                }
                if (hasTitle && hasArtist) {
                    out.add("Abrimos con " + title + " de " + artist + ", buen punto de partida.");
                    out.add("Para romper el hielo nos toca " + artist + " con " + title + ".");
                }
                break;

            case SAME_ARTIST_STREAK:
                if (hasArtist && hasTitle) {
                    out.add("Doble dosis de " + artist + " sin pedir permiso. Ahora toca " + title + ".");
                    out.add("Parece que hoy mandan las ganas de escuchar a " + artist + ", seguimos con " + title + ".");
                    out.add("Dos al hilo de " + artist + ". Hay días en que no hace falta cambiar de nombre.");
                    out.add("Repetimos firma con " + artist + ", y honestamente " + title + " justifica el capricho.");
                    out.add("Bloque involuntario de " + artist + " activado: llega " + title + ".");
                } else {
                    out.add("Doble seguida del mismo artista, cuando pega un estilo no hay que forzarlo.");
                }
                break;

            case VIBE_CONTRAST:
                if (hasPrevArtist && hasArtist && hasTitle) {
                    out.add("Volantazo interesante: pasamos de " + prevArtist + " directo a " + artist + " con " + title + ".");
                    out.add("De " + prevArtist + " saltamos al universo de " + artist + ". Me gustan esos giros bruscos.");
                    out.add("Cambiamos de acera en un segundo: adiós " + prevArtist + ", entra " + title + " de " + artist + ".");
                    out.add("No le tememos al contraste aquí. Dejamos atrás a " + prevArtist + " y entramos con " + artist + ".");
                } else if (hasTitle) {
                    out.add("Giro de dirección repentino con " + title + ", ideal para despertar el oído.");
                    out.add("Cambia el paisaje sonoro de golpe y se agradece el sacudón.");
                }
                break;

            case ALBUM_NOD:
                if (hasArtist && hasTitle && !album.isEmpty()) {
                    out.add(title + " viene directo del disco " + album + ", un buen corte dentro del catálogo de " + artist + ".");
                    out.add("Sacamos " + title + " de " + album + ". Escucharla suelta deja ganas de revisitar el álbum completo.");
                    out.add("Apunta ese título: " + album + ", de donde sale esta pieza de " + artist + ".");
                    out.add("Cortecito extraído de " + album + ". Qué cohesión trae ese proyecto de " + artist + ".");
                } else if (hasArtist && hasTitle) {
                    out.add("Este corte de " + artist + ", " + title + ", suena como canción pensada para oírse de corrido.");
                    out.add("No todos los temas envejecen con el mismo carácter, y " + title + " se sostiene sola.");
                }
                break;

            case DURATION_NOTE:
                if (durMs >= 290_000L && hasTitle) {
                    long min = durMs / 60_000L;
                    long sec = (durMs % 60_000L) / 1000L;
                    String len = min + " minutos" + (sec >= 15 ? " y pico" : "");
                    out.add("Ponte cómodo: " + title + " dura " + len + ", hecha para no tener afán.");
                    out.add("Esta es de largo aliento, casi " + (min + (sec >= 40 ? 1 : 0)) + " minutos de desarrollo real.");
                    out.add("Nada de apuros con " + title + ", hoy en día pocas canciones se dan ese espacio.");
                } else if (durMs > 0L && durMs <= 165_000L && hasTitle) {
                    out.add("Directa al grano: " + title + " no llega ni a los tres minutos y pega igual.");
                    out.add("Cápsula cortita con " + title + ". Entra, hace su jugada y se va.");
                    out.add("Tema exprés que se te pasa volando antes de que alcances a cambiarla.");
                } else {
                    out.add("Duración justa para saborear el coro sin que se sienta eterna.");
                }
                break;

            case SESSION_MILESTONE:
                out.add("Ya vamos por la canción número " + tracksCount + " de esta tanda. Buena señal cuando ni miras el reloj.");
                out.add("Marca rápida: " + tracksCount + " pistas acumuladas en la sesión y la mezcla no ha flaqueado.");
                out.add("Número " + tracksCount + " en el recorrido de hoy. Esto ya va cogiendo carácter de playlist seria.");
                out.add("Ojo al dato: " + tracksCount + " canciones seguidas. Si te distraes un rato, ya casi armamos un concierto.");
                break;

            case DAY_TIME_CHECK:
                if (late) {
                    out.add("A esta hora de la madrugada las canciones suenan distintas, más honestas.");
                    out.add("Turno de desvelados. Cada acorde pesa un poquito más cuando todo afuera calla.");
                    out.add("Si todavía sigues despierto, al menos te toca buena compañía en los audífonos.");
                    out.add("Madrugada oficial: cero tráfico mental, solo bajos y melodía.");
                } else if (morning) {
                    out.add("Buena forma de ponerle banda sonora al arranque de la mañana antes de que lleguen las prisas.");
                    out.add("Entre café y primeros pendientes, un poco de ritmo ayuda a despegar.");
                    out.add("Mañana en marcha; la primera parte del día merece algo mejor que silencio.");
                    out.add("Si te cuesta arrancar hoy, deja que el compás haga el empujón inicial.");
                } else if (weekend) {
                    out.add("Con cara de fin de semana todo entra mejor, hasta las canciones que ya conocías.");
                    out.add("Aire de descanso y cero alarma mañana. Así da gusto escuchar.");
                    out.add("Esos acordes tienen pinta de plan tranquilo de fin de semana.");
                    out.add("Se nota que el calendario afloja un poco cuando suena una tanda así.");
                } else {
                    out.add("Mitad de jornada: buen instante para soltar un rato la pantalla y oír completo un tema.");
                    out.add("Entre semana también se vale regalarse unos minutos con buen audio.");
                    out.add("Pausa sonora en medio del día, que no todo sea correr.");
                    out.add("La tarde pide algo que acompañe sin saturar la cabeza.");
                }
                break;

            case PLAYFUL_ASIDE:
                if (hasArtist) {
                    out.add("Hay que admitirlo: cuando " + artist + " clava el ritmo así, uno perdona cualquier desvelo.");
                    out.add("No sé tú, pero " + artist + " tiene ese talento peligroso de hacerte mover el pie sin darte cuenta.");
                    out.add("Si hubiera examen sorpresa de buen gusto, poner a " + artist + " ya te suma puntos.");
                }
                out.add("Dato totalmente científico: las mejores decisiones se toman justo después del segundo coro.");
                out.add("Si estabas fingiendo concentración en algo serio, esta pista no va a cooperar mucho.");
                out.add("Pequeño recordatorio de hidratarse y no cantar tan fuerte si hay vecinos cerca.");
                out.add("Me encanta cuando uno jura que ya iba a cerrar la app y aparece justo esa canción.");
                out.add("El botón de repetir está ahí mirando fijamente, yo no te voy a juzgar.");
                out.add("Prometí ser un locutor serio, pero la lista está demasiado buena para contenerse.");
                break;

            case LISTENER_QUESTION:
                if (hasArtist && hasTitle) {
                    out.add("¿" + title + " te agarra más por la letra o por cómo revienta la base?");
                    out.add("Pregunta rápida: ¿con qué canción descubriste a " + artist + " la primera vez?");
                    out.add("¿Este corte de " + artist + " va mejor de día o con luces apagadas?");
                }
                out.add("¿De qué lado estás hoy: descubrir algo raro o irte a lo seguro que nunca falla?");
                out.add("¿Cuál fue la última canción que pusiste en bucle tres veces seguidas sin culpa?");
                out.add("¿Esta mezcla te pide quedarte quieto escuchando o salir a caminar un rato?");
                out.add("Si tuvieras que resumir esta semana con un solo ritmo, ¿sería más lento o más acelerado?");
                break;

            case PRE_TRANSITION_TEASE:
                if (hasNext && hasNextArtist) {
                    out.add("Ojo que atrás viene " + nextArtist + " con " + nextTitle + ", buen relevo para el oído.");
                    out.add("Cuando se apague esta, nos recibe " + nextTitle + " en la voz de " + nextArtist + ".");
                    out.add("Ya tengo en fila a " + nextArtist + ": prepara espacio para " + nextTitle + ".");
                    out.add("El cambio viene limpio hacia " + nextTitle + ", otro acierto de " + nextArtist + ".");
                    out.add("Aguanta el cierre que se asoma " + nextArtist + " con " + nextTitle + ".");
                } else if (hasNext) {
                    out.add("Lo que se viene enseguida es " + nextTitle + ", no la dejes pasar.");
                    out.add("Al terminar este compás se cuela " + nextTitle + ".");
                    out.add("Ya asoma " + nextTitle + " en la curva final de esta pista.");
                } else {
                    out.add("Cerrando este tramo para darle espacio al próximo giro.");
                }
                break;

            case QUIET_BREATHE:
                out.add("Solo un suspiro corto y te devuelvo el espacio.");
                out.add("Mejor no hablar de más encima de esto.");
                out.add("Silencio elegante después de esto. Escucha los detalles.");
                if (hasTitle) out.add(title + " se defiende sola sin que yo estorbe.");
                break;

            case MID_SONG_PULSE:
                if (hasTitle && hasArtist) {
                    out.add("Qué buen punto medio alcanza " + title + " justo aquí, " + artist + " no falla en el arreglo.");
                    out.add("Escucha cómo se sostiene esta parte de " + title + ".");
                    out.add("No sé si lo notaste, pero este tramo de " + artist + " tiene un peso delicioso.");
                } else if (hasArtist) {
                    out.add("Fíjate en la textura que maneja " + artist + " en este pedazo.");
                    out.add(artist + " sabe exactamente cuándo guardar silencio y cuándo entrar.");
                }
                out.add("Qué bien cuando una canción no quema todas sus cartas en el primer minuto.");
                out.add("Justo esa mezcla de graves y espacio hace que se sienta viva.");
                out.add("Este pasaje suena hecho para buenos audífonos.");
                out.add("Me aparto rápido para no pisarte el mejor fragmento.");
                break;

            case TRACK_HANDOFF:
            default:
                if (hasPrevArtist && hasArtist && hasTitle) {
                    out.add("Dejamos atrás a " + prevArtist + " y entramos con " + title + " de " + artist + ".");
                    out.add("Buena costura entre " + prevArtist + " y este corte de " + artist + ", " + title + ".");
                    out.add("Cierra el capítulo de " + prevArtist + "; nos toma la mano " + artist + " con " + title + ".");
                }
                if (hasArtist && hasTitle) {
                    out.add("Le toca turno a " + artist + " con " + title + ", sin tanta vuelta.");
                    out.add("Pasa al frente " + title + ", firma de " + artist + ".");
                    out.add("Nos movemos hacia " + artist + " y esa pieza llamada " + title + ".");
                    out.add("Entra en escena " + title + ", buena elección de " + artist + ".");
                    out.add("Turno fresco para " + title + " de " + artist + ".");
                    out.add("Aterriza " + artist + " con " + title + " para darle otro matiz a la lista.");
                } else if (hasTitle) {
                    out.add("Le cedemos el turno a " + title + ".");
                    out.add("Nos cambiamos a " + title + ", veamos qué nos trae.");
                } else {
                    out.add("Otro corte entra al hilo para renovar el aire.");
                }
                break;
        }
    }

    private static void addEnglishCandidates(
            List<String> out, Segment seg, DjSettings.HostPersona persona, boolean calm,
            String title, String artist, String album,
            String prevTitle, String prevArtist, String nextTitle, String nextArtist,
            boolean hasTitle, boolean hasArtist, boolean hasPrevArtist, boolean hasNext, boolean hasNextArtist,
            long durMs, int tracksCount, Calendar cal
    ) {
        int dow = cal.get(Calendar.DAY_OF_WEEK);
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        boolean weekend = (dow == Calendar.FRIDAY && hour >= 17) || dow == Calendar.SATURDAY || dow == Calendar.SUNDAY;
        boolean late = hour >= 22 || hour < 5;
        boolean morning = hour >= 5 && hour < 12;

        switch (seg) {
            case SESSION_OPEN:
                if (persona == DjSettings.HostPersona.LATE_NIGHT || (calm && late)) {
                    out.add("Dim the screen a notch. This stretch is meant for unhurried ears.");
                    out.add("Late hours, soft edges, no rush to get through the queue.");
                    out.add("Starting quietly, letting one track hand off gently to the next.");
                } else if (persona == DjSettings.HostPersona.CLUB_HOST) {
                    out.add("Quick mic check and straight back to the beat.");
                    out.add("No long speeches tonight, just sharp pacing from bar one.");
                    out.add("Opening the floor cleanly. Let's move.");
                } else if (persona == DjSettings.HostPersona.WITTY) {
                    out.add("I promise to talk less than the average podcast host and pick better moments.");
                    out.add("If the mix hits, credit the booth. If it takes a weird detour, blame the algorithm.");
                    out.add("Quick break in the silence before the songs take over again.");
                } else if (persona == DjSettings.HostPersona.MINIMAL) {
                    out.add("Session started. Enjoy the room.");
                    out.add("Keeping my mic low so the tracks breathe.");
                } else {
                    out.add("Good time to put proper headphones on and tune out the noise for a bit.");
                    out.add("No rigid script here, just following where the queue wants to wander.");
                    out.add("Kicking things off cleanly. I'll drop in only when there's something worth saying.");
                }
                if (hasTitle && hasArtist) {
                    out.add("Opening with " + title + " by " + artist + ". Solid first swing.");
                }
                break;

            case SAME_ARTIST_STREAK:
                if (hasArtist && hasTitle) {
                    out.add("Double shot of " + artist + ". " + title + " keeps that streak rolling.");
                    out.add("Two " + artist + " cuts back to back. Sometimes staying in one lane just works.");
                    out.add("Unplanned " + artist + " block activated with " + title + ".");
                } else {
                    out.add("Back-to-back from the same artist. Zero complaints here.");
                }
                break;

            case VIBE_CONTRAST:
                if (hasPrevArtist && hasArtist && hasTitle) {
                    out.add("Hard left turn from " + prevArtist + " straight into " + artist + " with " + title + ".");
                    out.add("Love a sharp gear shift: out goes " + prevArtist + ", in walks " + artist + ".");
                    out.add("Different weather altogether going from " + prevArtist + " to " + title + ".");
                } else {
                    out.add("Nice change of scenery on the ears right here.");
                }
                break;

            case ALBUM_NOD:
                if (hasArtist && hasTitle && !album.isEmpty()) {
                    out.add(title + " pulls straight off " + album + ", a strong cut from " + artist + ".");
                    out.add("Pulled from the record " + album + ". Makes you want to spin the whole thing front to back.");
                    out.add("Off the album " + album + " by " + artist + ". Good cohesion on this one.");
                } else if (hasArtist && hasTitle) {
                    out.add(title + " sounds like a cut built for a full album listen.");
                }
                break;

            case DURATION_NOTE:
                if (durMs >= 290_000L && hasTitle) {
                    long min = durMs / 60_000L;
                    out.add("Settle in: " + title + " stretches past " + min + " minutes without rushing.");
                    out.add("A proper slow burn here. Not many songs still take their time like this.");
                } else if (durMs > 0L && durMs <= 165_000L && hasTitle) {
                    out.add("Short and sharp: " + title + " is under three minutes and wastes zero seconds.");
                    out.add("Quick sprint with " + title + ". Blink and you're on the next song.");
                } else {
                    out.add("Right-sized runtime to hit the hook without overstaying.");
                }
                break;

            case SESSION_MILESTONE:
                out.add("Track number " + tracksCount + " in this session. Good sign when you stop checking the clock.");
                out.add("Milestone check: " + tracksCount + " songs deep and the pacing still holds.");
                out.add("That makes " + tracksCount + " in a row. Almost a full setlist by now.");
                break;

            case DAY_TIME_CHECK:
                if (late) {
                    out.add("Songs hit a little more honestly after midnight.");
                    out.add("Night-owl shift. Everything outside quiets down so the mix can stretch out.");
                    out.add("Still awake? At least the soundtrack earned the hour.");
                } else if (morning) {
                    out.add("Solid way to ease into the morning before the inbox wakes up.");
                    out.add("Coffee, daylight, and a decent tempo to get moving.");
                } else if (weekend) {
                    out.add("Weekend energy makes even familiar choruses hit softer.");
                    out.add("Feels like no alarm clock tomorrow.");
                } else {
                    out.add("Mid-day reset. Nice excuse to actually listen instead of rushing.");
                    out.add("Afternoon soundtrack doing quiet heavy lifting right here.");
                }
                break;

            case PLAYFUL_ASIDE:
                if (hasArtist) {
                    out.add("Not going to lie, " + artist + " has a dangerous talent for ruining focus in a good way.");
                    out.add("If good taste had a pop quiz, queuing " + artist + " gives you bonus points.");
                }
                out.add("Quick public service announcement: drink some water before the chorus drops.");
                out.add("Funny how 'one last song' usually turns into twenty minutes.");
                out.add("The repeat button is staring right at you. Zero judgment here.");
                out.add("Tried to stay serious on mic, then this arrangement showed up.");
                break;

            case LISTENER_QUESTION:
                if (hasArtist && hasTitle) {
                    out.add("Does " + title + " pull you in more with the writing or the pocket?");
                    out.add("Which track first put " + artist + " on your radar?");
                }
                out.add("Are you in the mood for deep cuts today or reliable favorites?");
                out.add("What was the last song you looped three times without apologizing?");
                out.add("Does this mix make you want to sit still or go for a long walk?");
                break;

            case PRE_TRANSITION_TEASE:
                if (hasNext && hasNextArtist) {
                    out.add("Lining up " + nextArtist + " with " + nextTitle + " right behind this.");
                    out.add("Clean handoff ahead: " + nextTitle + " from " + nextArtist + ".");
                    out.add("Keep an ear out for " + nextArtist + " dropping " + nextTitle + " next.");
                } else if (hasNext) {
                    out.add("Wait for the tail end of this one, " + nextTitle + " slides in right after.");
                } else {
                    out.add("Wrapping this chapter to make room for what follows.");
                }
                break;

            case QUIET_BREATHE:
                out.add("Quick breath on mic, then straight back to the room.");
                out.add("No need to talk over this arrangement.");
                if (hasTitle) out.add(title + " speaks clearly enough on its own.");
                break;

            case MID_SONG_PULSE:
                if (hasTitle && hasArtist) {
                    out.add("Listen to how " + title + " opens up right here. Smart pacing from " + artist + ".");
                    out.add("That midpoint pocket in " + title + " is doing serious work.");
                } else if (hasArtist) {
                    out.add("Notice the space " + artist + " leaves between the notes here.");
                }
                out.add("Always respect a track that saves a surprise for minute two.");
                out.add("Good headphones moment right there.");
                out.add("Getting out of the way so you catch the best part.");
                break;

            case TRACK_HANDOFF:
            default:
                if (hasPrevArtist && hasArtist && hasTitle) {
                    out.add("Stepping out of " + prevArtist + " and right into " + title + " by " + artist + ".");
                    out.add("Nice bridge between " + prevArtist + " and " + artist + " here.");
                }
                if (hasArtist && hasTitle) {
                    out.add("Passing the aux to " + artist + " with " + title + ".");
                    out.add("Next up on the headphones: " + title + ", courtesy of " + artist + ".");
                    out.add("Shifting gears over to " + artist + " and " + title + ".");
                    out.add("Fresh texture from " + artist + " on " + title + ".");
                    out.add("Handing the room over to " + title + " by " + artist + ".");
                } else if (hasTitle) {
                    out.add("Switching over to " + title + ".");
                } else {
                    out.add("Another cut stepping in to refresh the mix.");
                }
                break;
        }
    }

    private static Segment pickFreshSegment(List<Segment> pool, List<String> recentSegments) {
        if (pool.isEmpty()) return Segment.TRACK_HANDOFF;
        List<Segment> fresh = new ArrayList<>();
        int avoidWindow = Math.min(3, recentSegments != null ? recentSegments.size() : 0);
        for (Segment s : pool) {
            boolean usedRecently = false;
            if (recentSegments != null) {
                for (int i = recentSegments.size() - avoidWindow; i < recentSegments.size(); i++) {
                    if (s.name().equalsIgnoreCase(recentSegments.get(i))) {
                        usedRecently = true;
                        break;
                    }
                }
            }
            if (!usedRecently) fresh.add(s);
        }
        List<Segment> chosenFrom = fresh.isEmpty() ? pool : fresh;
        return chosenFrom.get(RNG.nextInt(chosenFrom.size()));
    }

    private static String weaveNameNaturally(String line, String name) {
        if (line == null || line.isEmpty() || name == null || name.isEmpty()) return line;
        if (line.toLowerCase(Locale.ROOT).contains(name.toLowerCase(Locale.ROOT))) return line;
        // Never prepend robotically at position 0 — tuck naturally before final punctuation!
        if (line.endsWith("?")) {
            return line.substring(0, line.length() - 1) + ", " + name + "?";
        }
        if (line.endsWith(".")) {
            return line.substring(0, line.length() - 1) + ", " + name + ".";
        }
        if (line.endsWith("!")) {
            return line.substring(0, line.length() - 1) + ", " + name + "!";
        }
        return line;
    }

    private static boolean sharesRecentOpener(String candidate, List<String> recent, int window) {
        if (recent == null || recent.isEmpty()) return false;
        String candNorm = SemanticRepetitionDetector.normalize(candidate);
        String[] ct = candNorm.split("\\s+");
        if (ct.length < 2) return false;
        String cand2 = ct[0] + " " + ct[1];
        int start = Math.max(0, recent.size() - window);
        for (int i = start; i < recent.size(); i++) {
            String rn = SemanticRepetitionDetector.normalize(recent.get(i));
            String[] rt = rn.split("\\s+");
            if (rt.length >= 2 && cand2.equals(rt[0] + " " + rt[1])) {
                return true;
            }
        }
        return false;
    }

    private static boolean isDislikedMatch(String candidate, List<String> disliked) {
        if (disliked == null || disliked.isEmpty()) return false;
        String norm = SemanticRepetitionDetector.normalize(candidate);
        for (String d : disliked) {
            if (d == null || d.trim().isEmpty()) continue;
            if (SemanticRepetitionDetector.normalize(d).equals(norm)) return true;
        }
        return false;
    }

    private static boolean hasDistinctAlbum(DjContextEngine.TrackInfo t) {
        if (t == null || t.album == null) return false;
        String alb = DjBrainContract.cleanTrackTitleForSpeech(t.album).trim();
        String tit = DjBrainContract.cleanTrackTitleForSpeech(t.title).trim();
        return alb.length() >= 3 && !alb.equalsIgnoreCase(tit)
                && !alb.toLowerCase(Locale.ROOT).contains("single")
                && !alb.toLowerCase(Locale.ROOT).contains("youtube");
    }

    private static boolean sameArtist(DjContextEngine.TrackInfo a, DjContextEngine.TrackInfo b) {
        if (a == null || b == null || a.artist.isEmpty() || b.artist.isEmpty()) return false;
        String a1 = DjBrainContract.cleanArtistForSpeech(a.artist).toLowerCase(Locale.ROOT);
        String b1 = DjBrainContract.cleanArtistForSpeech(b.artist).toLowerCase(Locale.ROOT);
        return !a1.isEmpty() && a1.equals(b1);
    }

    private static boolean hasNotableContrast(DjContextEngine.TrackInfo prev, DjContextEngine.TrackInfo cur) {
        if (sameArtist(prev, cur)) return false;
        boolean durJump = prev.durationMs > 0L && cur.durationMs > 0L
                && Math.abs(prev.durationMs - cur.durationMs) >= 60_000L;
        boolean langFlip = looksSpanish(prev.title) != looksSpanish(cur.title);
        return durJump || langFlip;
    }

    private static boolean looksSpanish(String text) {
        if (text == null || text.isEmpty()) return false;
        String low = text.toLowerCase(Locale.ROOT);
        if (low.contains("á") || low.contains("é") || low.contains("í") || low.contains("ó")
                || low.contains("ú") || low.contains("ñ") || low.contains("¿") || low.contains("¡")) {
            return true;
        }
        for (String p : low.replaceAll("[^a-z\\s]", " ").trim().split("\\s+")) {
            if ("el".equals(p) || "la".equals(p) || "los".equals(p) || "las".equals(p)
                    || "mi".equals(p) || "te".equals(p) || "tu".equals(p) || "amor".equals(p)
                    || "noche".equals(p) || "vida".equals(p) || "para".equals(p) || "como".equals(p)
                    || "sin".equals(p) || "con".equals(p) || "pero".equals(p) || "todo".equals(p)) {
                return true;
            }
        }
        return false;
    }

    private static void shuffle(List<String> list) {
        for (int i = list.size() - 1; i > 0; i--) {
            int j = RNG.nextInt(i + 1);
            String tmp = list.get(i);
            list.set(i, list.get(j));
            list.set(j, tmp);
        }
    }
}