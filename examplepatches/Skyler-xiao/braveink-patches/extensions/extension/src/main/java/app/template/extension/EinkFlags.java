package app.template.extension;

/**
 * Haengt E-Ink-freundliche Chromium-Schalter an die Kommandozeile an.
 * Wird am Anfang von org.chromium.base.CommandLine.init(String[]) aufgerufen.
 */
@SuppressWarnings("unused")
public class EinkFlags {

    // Alle Schalter wurden in libchrome.so (Brave 1.101.67) nachgewiesen. Davor: Name im Menue "E-Ink".
    private static final String[][] FLAGS = {
            {"smooth", "--disable-smooth-scrolling"},     // kein weiches Scrollen -> weniger Zwischenbilder
            {"motion", "--force-prefers-reduced-motion"}, // Webseiten schalten CSS-Animationen ab
            {"pull", "--disable-pull-to-refresh-effect"}, // kein Zieh-Effekt
            {"text", "--disable-lcd-text"},               // Graustufen-Antialiasing statt Subpixel-Farben
    };

    /** Haengt einen Schalter an; Nebenprozesse erben ihn vom Hauptprozess. */
    private static String[] with(String[] args, String flag) {
        String[] base = args == null || args.length == 0 ? new String[] {""} : args; // [0] = argv[0]
        String[] result = java.util.Arrays.copyOf(base, base.length + 1);
        result[base.length] = flag;
        return result;
    }

    public static String[] withEinkFlags(String[] args) {
        if (!EinkConfig.mainProcess()) return args;
        for (String[] f : FLAGS) if (EinkConfig.part("scroll", f[0])) args = with(args, f[1]);
        return args;
    }

    private static final String NEW_TAB = "chrome-native://newtab/";

    private static final String BRAVE_SEARCH = "https://search.brave.com/";

    /**
     * Ersetzt den Neuer-Tab-Bildschirm: durch die eigene Startseite (Patch "newtab") oder,
     * wenn keine eigene gesetzt ist, durch Brave Search (Patch "search").
     */
    public static String homepageForNewTab(String url) {
        if (!NEW_TAB.equals(url)) return url;
        boolean search = EinkConfig.installed("search") && EinkConfig.on("search");
        boolean own = EinkConfig.installed("newtab") && EinkConfig.on("newtab");
        if (!search && !own) return url;
        String home = ownHomepage();
        if (home != null) return home;
        return search ? BRAVE_SEARCH : url;
    }

    /**
     * Die in Brave eingestellte eigene Startseite, sonst null.
     * Liest die Chromium-Einstellungen direkt (gleiche SharedPreferences wie die App).
     */
    private static String ownHomepage() {
        try {
            Class<?> thread = Class.forName("android.app.ActivityThread");
            android.app.Application app =
                    (android.app.Application) thread.getMethod("currentApplication").invoke(null);
            if (app == null) return null;
            android.content.SharedPreferences prefs =
                    android.preference.PreferenceManager.getDefaultSharedPreferences(app);
            if (!prefs.getBoolean("homepage", true)) return null;
            if (prefs.getBoolean("Chrome.Homepage.UseNTP", false)) return null;
            if (prefs.getBoolean("homepage_partner_enabled", true)) return null;

            String custom = prefs.getString("Chrome.Homepage.CustomGurl", "");
            if (custom == null || custom.isEmpty()) {
                custom = prefs.getString("homepage_custom_uri", "");
            }
            if (custom == null || custom.isEmpty()) return null;
            // Serialisiertes GURL: "<len>\0" + "1\0valid\0parsed\0spec" -> die Adresse steht hinten.
            int cut = custom.lastIndexOf('\0');
            String spec = cut >= 0 ? custom.substring(cut + 1) : custom;
            if (spec.startsWith("https://") || spec.startsWith("http://")) return spec;
        } catch (Throwable ignored) {
            // Im Zweifel nichts aendern.
        }
        return null;
    }

    // Zuletzt vom System gemeldete Ausrichtung (0 = noch nie gedreht).
    private static volatile int seenOrientation;

    public static void sawOrientation(android.content.res.Configuration config) {
        seenOrientation = config.orientation;
    }

    /** Die Ressourcen hinken beim Drehen hinterher: Die gemeldete Ausrichtung geht vor. */
    public static int orientation(int fromResources) {
        return seenOrientation != 0 && EinkConfig.on("rotation") ? seenOrientation : fromResources;
    }

    /** Seitenfarbe (theme-color) ignorieren: 0 = keine Farbe. */
    public static int themeColor(int color) { return EinkConfig.on("theme") ? 0 : color; }

    /** Schwarzer 1,5-dp-Rahmen um die Adressleiste (wie im Bigme-Browser). */
    public static void addBorder(android.graphics.drawable.GradientDrawable drawable) {
        if (!EinkConfig.on("border")) return;
        try {
            float density = android.content.res.Resources.getSystem().getDisplayMetrics().density;
            // Dunkle Leiste (dunkles Design, privater Tab): weisser Rahmen, sonst schwarz.
            android.content.res.ColorStateList fill = drawable.getColor();
            int c = fill == null ? android.graphics.Color.WHITE : fill.getDefaultColor();
            boolean dark = android.graphics.Color.alpha(c) > 127 && android.graphics.Color.luminance(c) < 0.18f;
            drawable.setStroke(Math.max(2, Math.round(1.5f * density)),
                    dark ? android.graphics.Color.WHITE : android.graphics.Color.BLACK);
        } catch (Throwable ignored) {
            // Optik ist nicht kritisch.
        }
    }

    // ---------------------------------------------------------------------------------------
    // Lautstaerketasten: kurz = seitenweise blaettern, "Lauter" lang halten = Kontrast-Schalter
    // ---------------------------------------------------------------------------------------
    private static boolean longPressSeen;

    public static android.view.KeyEvent pageKeys(android.view.KeyEvent event) {
        if (!EinkConfig.on("keys")) return event;
        try {
            int code = event.getKeyCode();
            int mapped;
            if (code == android.view.KeyEvent.KEYCODE_VOLUME_DOWN) {
                mapped = android.view.KeyEvent.KEYCODE_PAGE_DOWN;
            } else if (code == android.view.KeyEvent.KEYCODE_VOLUME_UP) {
                mapped = android.view.KeyEvent.KEYCODE_PAGE_UP;
            } else {
                return event;
            }
            if (EinkConfig.on("keys.swap", false)) {
                mapped = mapped == android.view.KeyEvent.KEYCODE_PAGE_DOWN
                        ? android.view.KeyEvent.KEYCODE_PAGE_UP : android.view.KeyEvent.KEYCODE_PAGE_DOWN;
            }
            if (event.getAction() == android.view.KeyEvent.ACTION_DOWN) {
                if (event.getRepeatCount() >= 1 && !longPressSeen) {
                    longPressSeen = true;
                    if (code == android.view.KeyEvent.KEYCODE_VOLUME_UP && EinkConfig.on("keys.long")) toggleContrast();
                }
                return keyEvent(event, android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_UNKNOWN);
            }
            // ACTION_UP: kurzer Druck -> blaettern (als DOWN weitergeben, Chromium reagiert auf DOWN)
            if (longPressSeen) {
                longPressSeen = false;
                return keyEvent(event, android.view.KeyEvent.ACTION_UP, android.view.KeyEvent.KEYCODE_UNKNOWN);
            }
            return keyEvent(event, android.view.KeyEvent.ACTION_DOWN, mapped);
        } catch (Throwable ignored) {
            return event;
        }
    }

    private static android.view.KeyEvent keyEvent(android.view.KeyEvent e, int action, int code) {
        return new android.view.KeyEvent(e.getDownTime(), e.getEventTime(), action, code, 0,
                e.getMetaState(), e.getDeviceId(), e.getScanCode(), e.getFlags(), e.getSource());
    }

    // ---------------------------------------------------------------------------------------
    // Kontrast-Skript: wird nach jedem Seitenladen eingespielt
    // ---------------------------------------------------------------------------------------
    private static final java.util.WeakHashMap<Object, Boolean> CONTENTS = new java.util.WeakHashMap<>();
    private static java.lang.reflect.Field proxyField;
    private static java.lang.ref.WeakReference<Object> lastContents;

    /** Merkt sich jede WebContents, sobald ein Beobachter angehaengt wird. */
    public static void register(Object webContents) {
        if (webContents == null) return;
        synchronized (CONTENTS) {
            CONTENTS.put(webContents, Boolean.TRUE);
        }
    }

    /** Wird aus WebContentsObserverProxy.didStopLoading aufgerufen. */
    // Welche Seiten-Patches eingebaut sind (gesetzt beim Start ueber den CommandLine-Hook).
    private static volatile boolean contrastInstalled, stillInstalled;

    public static String[] installContrast(String[] args) {
        contrastInstalled = true;
        return args;
    }

    /** Webseiten stillhalten: GIFs per Chromium-Schalter, der Rest per Skript. */
    public static String[] installStillPages(String[] args) {
        stillInstalled = true;
        if (!EinkConfig.mainProcess() || !EinkConfig.part("still", "gif")) return args;
        return with(args, "--blink-settings=imageAnimationPolicy=2");
    }

    /** Dokument angelegt, noch nichts gezeichnet: Skript wartet bis kurz vor dem ersten Bild. */
    public static void onDocumentStart(Object proxy) { onPage(proxy, true, false); }

    /** HTML vollstaendig (Bilder laden evtl. noch). */
    public static void onDocumentReady(Object proxy) { onPage(proxy, false, false); }

    /** Alles geladen. */
    public static void onPageLoaded(Object proxy) { onPage(proxy, false, true); }

    /** Tab wird sichtbar: Der Kontrast-Schalter soll auf ihn wirken, und sein Zustand muss zum Schalter passen. */
    public static void onVisibility(Object proxy, int visibility) {
        if (visibility != 2) return; // 2 = sichtbar
        try {
            Object target = find(proxy);
            if (target == null) return;
            boolean loaded;
            synchronized (LAST_STOP) { loaded = LAST_STOP.containsKey(target); }
            lastContents = new java.lang.ref.WeakReference<>(target);
            if (loaded) applyTo(target, false);
        } catch (Throwable ignored) {
            // Nicht kritisch.
        }
    }

    /** Die WebContents, zu der dieser Beobachter-Proxy gehoert. */
    private static Object find(Object proxy) throws Exception {
        Object target = null;
        synchronized (CONTENTS) {
            for (Object wc : CONTENTS.keySet()) {
                if (wc == null) continue;
                if (proxyField == null) {
                    for (java.lang.reflect.Field f : wc.getClass().getDeclaredFields()) {
                        if (f.getType().getName().equals(
                                "org.chromium.content.browser.webcontents.WebContentsObserverProxy")) {
                            f.setAccessible(true);
                            proxyField = f;
                            break;
                        }
                    }
                }
                if (proxyField != null && proxyField.get(wc) == proxy) {
                    target = wc;
                    break;
                }
            }
        }
        return target;
    }

    private static void onPage(Object proxy, boolean early, boolean throttle) {
        try {
            Object target = find(proxy);
            if (target == null) return;
            lastContents = new java.lang.ref.WeakReference<>(target);
            if (throttle) { // je Tab, gegen Endlosschleifen (das Skript selbst kann ein Ladeereignis ausloesen)
                long now = android.os.SystemClock.uptimeMillis();
                synchronized (LAST_STOP) {
                    Long last = LAST_STOP.put(target, now);
                    if (last != null && now - last < 600) {
                        LAST_STOP.put(target, last);
                        return;
                    }
                }
            }
            applyTo(target, early);
        } catch (Throwable ignored) {
            // Seite bleibt unveraendert.
        }
    }

    private static final java.util.WeakHashMap<Object, Long> LAST_STOP = new java.util.WeakHashMap<>();

    /** Fuehrt das Skript als javascript:-Adresse ueber den Navigations-Controller aus. */
    private static void applyTo(Object webContents, boolean early) throws Exception {
        String js = (stillInstalled ? stillScript() : "")
                + (contrastInstalled ? contrastScript(isEnabled(), early) : "");
        if (js.isEmpty()) return;
        js = GUARD_SCRIPT + js;

        Object nav = null;
        for (java.lang.reflect.Method m : webContents.getClass().getMethods()) {
            if (m.getParameterTypes().length == 0 && m.getReturnType().getName()
                    .equals("org.chromium.content_public.browser.NavigationController")) {
                nav = m.invoke(webContents);
                break;
            }
        }
        if (nav == null) return;
        Class<?> paramsClass = Class.forName("org.chromium.content_public.browser.LoadUrlParams");
        String url = "javascript:" + java.net.URLEncoder.encode(js, "UTF-8").replace("+", "%20");
        Object params;
        try {
            params = paramsClass.getConstructor(int.class, String.class).newInstance(0, url);
        } catch (NoSuchMethodException e) {
            params = paramsClass.getConstructor(String.class).newInstance(url);
        }
        for (java.lang.reflect.Method m : nav.getClass().getMethods()) {
            Class<?>[] types = m.getParameterTypes();
            if (types.length == 1 && types[0] == paramsClass) {
                m.invoke(nav, params);
                return;
            }
        }
    }

    private static android.content.SharedPreferences prefs() throws Exception {
        android.app.Application app = (android.app.Application) Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication").invoke(null);
        return app.getSharedPreferences("eink_patches", android.content.Context.MODE_PRIVATE);
    }

    private static boolean isEnabled() {
        boolean preset = true;
        try {
            preset = prefs().getBoolean("contrast", true); // Speicherort vor dem Menue "E-Ink"
        } catch (Throwable ignored) {
            // Vorgabe: an
        }
        return EinkConfig.on("contrast", preset);
    }

    static boolean contrastOn() { return isEnabled(); }

    /** Kontrast-Einstellung sofort auf die zuletzt gezeigte Seite anwenden. */
    static void refreshPage() {
        try {
            Object wc = lastContents == null ? null : lastContents.get();
            if (wc != null) applyTo(wc, false);
        } catch (Throwable ignored) {
            // Greift dann beim naechsten Laden.
        }
    }

    private static void toggleContrast() {
        if (!contrastInstalled) return;
        try {
            boolean now = !isEnabled();
            EinkConfig.set("contrast", now);
            android.app.Application app = (android.app.Application) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            android.widget.Toast.makeText(app, now ? EinkConfig.tr("E-Ink contrast: ON", "E-Ink-Kontrast: AN")
                            : EinkConfig.tr("E-Ink contrast: OFF", "E-Ink-Kontrast: AUS"),
                    android.widget.Toast.LENGTH_SHORT).show();
            refreshPage();
        } catch (Throwable ignored) {
            // Schalter ist nicht kritisch.
        }
    }

    // WICHTIG: Chromium wertet jede eingespielte javascript:-Adresse als Nutzergeste. Ohne Schutz duerfte die Seite danach
    // einige Sekunden lang Pop-ups oeffnen und Ton abspielen. Deshalb hier selbst pruefen, ob es eine ECHTE Eingabe
    // gab (isTrusted), mit denselben Regeln wie Chromium: Pop-up max. 5 s danach, Ton nach irgendeiner Eingabe.
    private static final String GUARD_SCRIPT = "(function(){var K='__einkInput';if(window[K])return;var last=0,ctx=[];"
            + "var recent=function(){return last>0&&performance.now()-last<5000;};"
            + "Object.defineProperty(window,K,{value:recent});"
            + "['pointerdown','pointerup','touchend','mousedown','click','keydown'].forEach(function(n){window.addEventListener(n,function(e){"
            + "if(!e.isTrusted)return;last=performance.now();ctx.splice(0).forEach(function(c){c.resume();});},true);});"
            + "var open=window.open;window.open=function(){return recent()?open.apply(window,arguments):null;};"
            + "window.addEventListener('click',function(e){if(e.isTrusted||recent())return;var a=e.target&&e.target.closest&&e.target.closest('a[target],area[target]');"
            + "if(a&&!/^_(self|top|parent)$/i.test(a.target))e.preventDefault();},true);"
            + "document.addEventListener('play',function(e){var m=e.target;if(m&&m.pause&&!m.muted&&m.volume>0&&!last)m.pause();},true);"
            + "var A=window.AudioContext;if(A)window.AudioContext=class AudioContext extends A{constructor(o){super(o);if(!last){this.suspend();ctx.push(this);}}};"
            + "})();";

    // Haelt Webseiten ruhig, ohne sie kaputtzumachen: Animationen und Uebergaenge springen in einem Schritt ans Ziel
    // und laufen nur einmal; die Dauer bleibt, damit animationend/transitionend wie erwartet kommen.
    // Stumme Videos, die ohne Tippen loslaufen, werden angehalten.
    private static String stillScript() {
        boolean css = EinkConfig.part("still", "css"), video = EinkConfig.part("still", "video");
        return (css ? STILL_CSS : "") + (video ? STILL_VIDEO : "");
    }

    private static final String STILL_CSS = "(function(){var ID='eink-still-style';if(document.getElementById(ID))return;"
            + "var s=document.createElement('style');s.id=ID;s.textContent='*,*::before,*::after{animation-timing-function:step-start!important;"
            + "animation-iteration-count:1!important;transition-timing-function:step-start!important;scroll-behavior:auto!important}';"
            + "(document.head||document.documentElement).appendChild(s);})();";

    private static final String STILL_VIDEO = "(function(){if(window.__einkStill)return;Object.defineProperty(window,'__einkStill',{value:1});"
            + "var stop=function(v){if(v.muted&&!v.paused&&!(window.__einkInput&&window.__einkInput()))v.pause();};"
            + "document.addEventListener('play',function(e){if(e.target&&e.target.pause)stop(e.target);},true);"
            + "document.querySelectorAll('video').forEach(stop);})();";

    private static String contrastScript(boolean enabled, boolean early) {
        // Frueh (early): erst im naechsten Zeichentakt ausfuehren. Der kommt, sobald die Stylesheets da sind, aber
        // vor dem ersten sichtbaren Bild; so erscheint die Seite gleich richtig, statt spaeter umzuspringen.
        // Kurve: zieht alles ausser Weiss (hell) bzw. dem dunklen Hintergrund Richtung Schwarz, damit auch blasse
        // Schrift lesbar wird; der Kontrastwert richtet sich nach dem Seitenhintergrund (der soll weiss werden).
        // Bilder bekommen vorab die Gegenrechnung (KEEP) und sehen dadurch wie im Original aus.
        // Ausserdem: nur Elemente mit echtem url()-Hintergrund OHNE Text und grosse SVGs behalten ihr Original.
        // Links verlieren durch das Abdunkeln ihre Farbe: im Fliesstext (in p oder neben eigenem Text) unterstreichen.
        // S = Staerke der Kurve (Menue "E-Ink"); KEEP rechnet sie fuer Bilder wieder heraus.
        // Nie verschachtelt umkehren (z. B. picture > img), sonst hebt sich die Umkehrung auf.
        String s = new String[] {"1.2", "1.5", "2"}[Math.max(0, Math.min(2, EinkConfig.number("contrast.strength", 1)))];
        boolean invert = EinkConfig.on("contrast.dark"), links = EinkConfig.on("contrast.links");
        return "(function(){var S=" + s + ";var run=function(){var ID='eink-contrast-style',o=document.getElementById(ID);"
                + "document.querySelectorAll('[data-eink-inv]').forEach(function(e){e.style.removeProperty('filter');e.removeAttribute('data-eink-inv');});"
                + "document.querySelectorAll('[data-eink-link]').forEach(function(e){e.removeAttribute('data-eink-link');});"
                + "if(!" + enabled + "){if(o)o.remove();return;}"
                + "function lum(c){var m=c&&c.match(/rgba?\\(([^)]+)\\)/);if(!m)return null;var p=m[1].split(',').map(parseFloat);if(p.length>3&&p[3]<0.5)return null;return(0.299*p[0]+0.587*p[1]+0.114*p[2])/255;}"
                + "var l=null;try{if(document.body)l=lum(getComputedStyle(document.body).backgroundColor);if(l===null)l=lum(getComputedStyle(document.documentElement).backgroundColor);}catch(e){}"
                + "var dark=(l!==null&&l<0.4),d=l===null?0:(dark?l:1-l),r=0.5-S*d,c=r<0.28?1.8:Math.max(1.3,0.5/r).toFixed(2);"
                + "if(dark&&!" + invert + "){if(!o){o=document.createElement('style');o.id=ID;(document.head||document.documentElement).appendChild(o);}"
                + "o.textContent='html{filter:grayscale(1)!important}';return;}"
                + "var B=(1/S).toFixed(3),KEEP=dark?'invert(1) brightness('+B+')':'invert(1) brightness('+B+') invert(1)';"
                + "var css='html{filter:grayscale(1) '+(dark?'':'invert(1) ')+'brightness('+S+') invert(1) contrast('+c+')!important}img,video,canvas'+(dark?',iframe':'')+'{filter:'+KEEP+'!important}[data-eink-inv] :is(img,video,canvas,iframe){filter:none!important}';"
                + "var NB=':not([class*=btn i],[class*=button i],[role=button],sup *,nav *)';"
                + "if(" + links + ")css+='p a[href]'+NB+',a[data-eink-link]'+NB+'{text-decoration:underline 1px!important;text-underline-offset:0.15em!important}';"
                + "if(!o){o=document.createElement('style');o.id=ID;(document.head||document.documentElement).appendChild(o);}"
                + "if(o.textContent!==css)o.textContent=css;"
                + "try{"
                + "var mark=function(e){if(e.parentElement&&e.parentElement.closest('[data-eink-inv]'))return;e.style.setProperty('filter',KEEP,'important');e.setAttribute('data-eink-inv','1');};"
                + "document.querySelectorAll('[style*=\"background\"]').forEach(function(e){if(getComputedStyle(e).backgroundImage.indexOf('url(')>=0&&!(e.textContent||'').trim())mark(e);});"
                + "document.querySelectorAll('svg').forEach(function(e){var b=e.getBoundingClientRect();if(b.width*b.height>=14400)mark(e);});"
                + "document.querySelectorAll('a[href]').forEach(function(a){var t='';"
                + "if(a.parentElement)a.parentElement.childNodes.forEach(function(n){if(n.nodeType===3)t+=n.data;});"
                + "if(/[^\\W\\d_]{3}/.test(t))a.setAttribute('data-eink-link','1');});"
                + "}catch(e){}};"
                + (early ? "var n=0,f=function(){if(document.body)run();else if(n++<900)requestAnimationFrame(f);};requestAnimationFrame(f);"
                         : "run();")
                + "})();";
    }
}
