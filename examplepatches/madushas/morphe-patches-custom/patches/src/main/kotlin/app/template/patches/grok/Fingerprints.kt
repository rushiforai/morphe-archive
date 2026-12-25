package app.template.patches.grok

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

/**
 * Exact method shape used by one Grok release. R8 renamed almost every obfuscated
 * owner and moved continuation/credential types between 1.2.60 and 1.2.66, so each
 * anchor lists both shapes explicitly instead of relying on an owner name that
 * happens to survive in one release (several old owner names are still present in
 * 1.2.66 as unrelated decoy classes).
 */
internal data class GrokMethodShape(
    val owner: String,
    val name: String,
    val returnType: String,
    val parameters: List<String>,
) {
    fun matches(classDef: ClassDef, method: Method): Boolean =
        classDef.type == owner &&
            method.name == name &&
            method.returnType == returnType &&
            method.parameterTypes.map { it.toString() } == parameters

    companion object {
        fun of(owner: String, name: String, returnType: String, vararg parameters: String) =
            GrokMethodShape(owner, name, returnType, parameters.toList())
    }
}

private fun grokFingerprint(vararg shapes: GrokMethodShape): Fingerprint =
    if (shapes.size == 1) {
        val shape = shapes[0]
        Fingerprint(
            definingClass = shape.owner,
            name = shape.name,
            returnType = shape.returnType,
            parameters = shape.parameters,
        )
    } else {
        Fingerprint(
            custom = { method, classDef ->
                shapes.any { it.matches(classDef, method) }
            },
        )
    }

// Verified against Grok 1.2.60-release.01 (11260201) and 1.2.66-release.00 (11266200).
// GrokAnalyticsImpl: old Lm/d1; -> new Lo/c1; (methods renamed in the new release).
internal val grokAnalyticsEvent = grokFingerprint(
    GrokMethodShape.of(
        "Lm/d1;", "b", "V",
        "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/List;",
    ),
    GrokMethodShape.of(
        "Lo/c1;", "c", "V",
        "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/List;",
    ),
    GrokMethodShape.of("Lo/k1;", "c", "V", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/List;"),
)
internal val grokAnalyticsUserProperties = grokFingerprint(
    GrokMethodShape.of("Lm/d1;", "c", "V", "Z"),
    GrokMethodShape.of("Lo/c1;", "f", "V", "Z"),
    GrokMethodShape.of("Lo/k1;", "e", "V", "Z"),
)
internal val grokAnalyticsTrackEvent = grokFingerprint(
    GrokMethodShape.of(
        "Lm/d1;", "f", "V",
        "Lm/h0;", "Ljava/util/Map;", "Ljava/lang/Double;",
    ),
    GrokMethodShape.of(
        "Lo/c1;", "n", "V",
        "Lo/i0;", "Ljava/util/Map;", "Ljava/lang/Double;",
    ),
    GrokMethodShape.of("Lo/k1;", "n", "V", "Lo/o0;", "Ljava/util/Map;", "Ljava/lang/Double;"),
)
internal val grokAnalyticsTrackEventWithName = grokFingerprint(
    GrokMethodShape.of(
        "Lm/d1;", "g", "V",
        "Ljava/lang/Double;", "Ljava/lang/String;", "Ljava/util/Map;",
    ),
    GrokMethodShape.of(
        "Lo/c1;", "i", "V",
        "Ljava/lang/Double;", "Ljava/lang/String;", "Ljava/util/Map;",
    ),
    GrokMethodShape.of("Lo/k1;", "h", "V", "Ljava/lang/Double;", "Ljava/lang/String;", "Ljava/util/Map;"),
)
internal val grokAnalyticsTrack = grokFingerprint(
    GrokMethodShape.of("Lm/d1;", "i", "V", "Lm/h0;", "Ljava/util/Map;"),
    GrokMethodShape.of("Lo/c1;", "h", "V", "Lo/i0;", "Ljava/util/Map;"),
    GrokMethodShape.of("Lo/k1;", "g", "V", "Lo/o0;", "Ljava/util/Map;"),
)
internal val grokAnalyticsTrackList = grokFingerprint(
    GrokMethodShape.of(
        "Lm/d1;", "j", "V",
        "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/List;",
    ),
    GrokMethodShape.of(
        "Lo/c1;", "l", "V",
        "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/List;",
    ),
    GrokMethodShape.of("Lo/k1;", "k", "V", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/List;"),
)
internal val grokAnalyticsAsyncEvent = grokFingerprint(
    GrokMethodShape.of(
        "Lm/d1;", "l", "Ljava/lang/Object;",
        "Ljava/lang/String;", "Ljava/lang/String;", "Lop0/a;",
    ),
    GrokMethodShape.of(
        "Lo/c1;", "j", "Ljava/lang/Object;",
        "Ljava/lang/String;", "Ljava/lang/String;", "Loq0/a;",
    ),
    GrokMethodShape.of("Lo/k1;", "i", "Ljava/lang/Object;", "Ljava/lang/String;", "Ljava/lang/String;", "Lqr0/a;"),
)
internal val grokAnalyticsEnabled = grokFingerprint(
    GrokMethodShape.of("Lm/d1;", "m", "V", "Z"),
    GrokMethodShape.of("Lo/c1;", "m", "V", "Z"),
    GrokMethodShape.of("Lo/k1;", "l", "V", "Z"),
)
internal val grokAnalyticsFlush = grokFingerprint(
    GrokMethodShape.of("Lm/d1;", "e", "Ljava/lang/Object;", "Lop0/a;"),
    GrokMethodShape.of("Lo/c1;", "e", "Ljava/lang/Object;", "Loq0/a;"),
    GrokMethodShape.of("Lo/k1;", "m", "Ljava/lang/Object;", "Lqr0/a;"),
)
internal val grokAnalyticsIdentify = grokFingerprint(
    GrokMethodShape.of(
        "Lm/d1;", "p", "Ljava/lang/Object;", "Lve0/v;", "Lop0/a;",
    ),
    GrokMethodShape.of(
        "Lo/c1;", "p", "Ljava/lang/Object;", "Ljf0/x;", "Loq0/a;",
    ),
    GrokMethodShape.of("Lo/k1;", "p", "Ljava/lang/Object;", "Ljg0/v;", "Lsr0/c;"),
)
internal val grokAnalyticsRegister = grokFingerprint(
    GrokMethodShape.of("Lm/d1;", "r", "V", "Lve0/v;"),
    GrokMethodShape.of("Lo/c1;", "r", "V", "Ljf0/x;"),
    GrokMethodShape.of("Lo/k1;", "r", "V", "Ljg0/v;"),
)
internal val grokAnalyticsInit = grokFingerprint(
    GrokMethodShape.of(
        "Lm/d1;", "w", "Ljava/lang/Object;",
        "Lve0/v;", "Lz6/p;", "Lqp0/c;",
    ),
    GrokMethodShape.of(
        "Lo/c1;", "w", "Ljava/lang/Object;",
        "Ljf0/x;", "Le7/r;", "Lqq0/c;",
    ),
    GrokMethodShape.of("Lo/k1;", "w", "Ljava/lang/Object;", "Ljg0/v;", "Le8/r;", "Lsr0/c;"),
)
internal val grokAnalyticsEventDouble = grokFingerprint(
    GrokMethodShape.of(
        "Lm/d1;", "x", "V",
        "Ljava/lang/Double;", "Ljava/lang/String;", "Ljava/util/Map;",
    ),
    GrokMethodShape.of(
        "Lo/c1;", "x", "V",
        "Ljava/lang/Double;", "Ljava/lang/String;", "Ljava/util/Map;",
    ),
    GrokMethodShape.of("Lo/k1;", "x", "V", "Ljava/lang/Double;", "Ljava/lang/String;", "Ljava/util/Map;"),
)
internal val grokAnalyticsEventVoice = grokFingerprint(
    GrokMethodShape.of(
        "Lm/d1;", "y", "V",
        "Lve0/v;", "Ljava/lang/String;", "Ljava/util/Map;", "Ljava/lang/Double;",
    ),
    GrokMethodShape.of(
        "Lo/c1;", "y", "V",
        "Ljf0/x;", "Ljava/lang/String;", "Ljava/util/Map;", "Ljava/lang/Double;",
    ),
    GrokMethodShape.of("Lo/k1;", "y", "V", "Ljg0/v;", "Ljava/lang/String;", "Ljava/util/Map;", "Ljava/lang/Double;"),
)

// Mixpanel API: old Lve0/v; -> new Ljf0/x; (same method names/descriptors).
internal val mixpanelTrack = grokFingerprint(
    GrokMethodShape.of(
        "Lve0/v;", "m", "V",
        "Ljava/lang/String;", "Lorg/json/JSONObject;",
    ),
    GrokMethodShape.of(
        "Ljf0/x;", "m", "V",
        "Ljava/lang/String;", "Lorg/json/JSONObject;",
    ),
    GrokMethodShape.of("Ljg0/v;", "m", "V", "Ljava/lang/String;", "Lorg/json/JSONObject;"),
)
internal val mixpanelTrackAutomatic = grokFingerprint(
    GrokMethodShape.of(
        "Lve0/v;", "n", "V",
        "Ljava/lang/String;", "Lorg/json/JSONObject;", "Z",
    ),
    GrokMethodShape.of(
        "Ljf0/x;", "n", "V",
        "Ljava/lang/String;", "Lorg/json/JSONObject;", "Z",
    ),
    GrokMethodShape.of("Ljg0/v;", "n", "V", "Ljava/lang/String;", "Lorg/json/JSONObject;", "Z"),
)
internal val mixpanelFlush = grokFingerprint(
    GrokMethodShape.of("Lve0/v;", "c", "V"),
    GrokMethodShape.of("Ljf0/x;", "c", "V"),
    GrokMethodShape.of("Ljg0/v;", "c", "V"),
)
internal val mixpanelSuperProperties = grokFingerprint(
    GrokMethodShape.of("Lve0/v;", "i", "V", "Lorg/json/JSONObject;"),
    GrokMethodShape.of("Ljf0/x;", "i", "V", "Lorg/json/JSONObject;"),
    GrokMethodShape.of("Ljg0/v;", "i", "V", "Lorg/json/JSONObject;"),
)
internal val mixpanelSuperPropertiesUpdate = grokFingerprint(
    GrokMethodShape.of("Lve0/v;", "k", "V", "Lorg/json/JSONObject;"),
    GrokMethodShape.of("Ljf0/x;", "k", "V", "Lorg/json/JSONObject;"),
    GrokMethodShape.of("Ljg0/v;", "k", "V", "Lorg/json/JSONObject;"),
)

// Session replay lifecycle: old Lwe0/c; -> new Lkf0/c; with the AndroidX
// lifecycle argument renamed d0 -> c0.
internal val sessionReplayStart = grokFingerprint(
    GrokMethodShape.of(
        "Lwe0/c;", "onStart", "V", "Landroidx/lifecycle/d0;",
    ),
    GrokMethodShape.of(
        "Lkf0/c;", "onStart", "V", "Landroidx/lifecycle/c0;",
    ),
    GrokMethodShape.of("Lkg0/c;", "onStart", "V", "Landroidx/lifecycle/d0;"),
)

/**
 * Session-replay recording gate. In 1.2.60 this matched the replay event collector
 * `Lwe0/i;->emit(Object, op0/a;)Object`; 1.2.66 replaced it with the manager's
 * start-recording entry `Lkf0/g;->e(D)V`, which `Lkf0/c.onStart` calls once the
 * sampling check passes. The guard clears whichever shape is present (Unit for the
 * 1.2.60 emit, void for the 1.2.66 entry).
 */
internal val sessionReplayEvent = grokFingerprint(
    GrokMethodShape.of(
        "Lwe0/i;", "emit", "Ljava/lang/Object;", "Ljava/lang/Object;", "Lop0/a;",
    ),
    GrokMethodShape.of("Lkf0/g;", "e", "V", "D"),
    GrokMethodShape.of("Lkg0/g;", "e", "V", "D"),
)

// Castle event queue writer: old Lqf0/c; a(Event)V -> new Lfg0/c; l(Event)V.
internal val castleEventQueue = grokFingerprint(
    GrokMethodShape.of(
        "Lqf0/c;", "a", "V", "Lio/castle/events/Event;",
    ),
    GrokMethodShape.of(
        "Lfg0/c;", "l", "V", "Lio/castle/events/Event;",
    ),
    GrokMethodShape.of("Lfh0/c;", "l", "V", "Lio/castle/events/Event;"),
)

// Google Sign-In login component: old Lc0/t; k1()V / Y(vr/t)V ->
// new Le0/y; o1()V / l0(ks/t)V. The old Lc0/t; owner still exists in 1.2.66
// as an unrelated coroutine class, so the exact method shape is required.
internal val grokGoogleSignInButton = grokFingerprint(
    GrokMethodShape.of("Lc0/t;", "k1", "V"),
    GrokMethodShape.of("Le0/y;", "o1", "V"),
    GrokMethodShape.of("Le0/y;", "A", "V"),
)
internal val grokGoogleSignInStart = grokFingerprint(
    GrokMethodShape.of("Lc0/t;", "Y", "V", "Lvr/t;"),
    GrokMethodShape.of("Le0/y;", "l0", "V", "Lks/t;"),
    GrokMethodShape.of("Le0/y;", "q", "V", "Llt/s;"),
)
internal val grokMainActivityOnCreate = grokFingerprint(
    GrokMethodShape.of(
        "Lai/x/grok/main/GrokActivity;", "onCreate", "V", "Landroid/os/Bundle;",
    ),
    GrokMethodShape.of(
        "Lai/x/grok/main/GrokActivity;", "onCreate", "V", "Landroid/os/Bundle;",
    ),
)
internal val grokApplicationOnCreate = grokFingerprint(
    GrokMethodShape.of("Lai/x/grok/GrokApplication;", "onCreate", "V"),
    GrokMethodShape.of("Lai/x/grok/GrokApplication;", "onCreate", "V"),
)
// Shared boolean flag dispatcher: old Ln/k;b -> new Lp/k;b. Old Ln/k; remains
// in 1.2.66 as an unrelated value class.
internal val grokBooleanFlagReader = grokFingerprint(
    GrokMethodShape.of(
        "Ln/k;", "b", "Z",
        "Ljava/lang/String;", "Ljava/lang/String;", "Z",
    ),
    GrokMethodShape.of(
        "Lp/k;", "b", "Z",
        "Ljava/lang/String;", "Ljava/lang/String;", "Z",
    ),
)

/**
 * Grok's app-open paywall coroutine: the single decision point that either opens
 * the campaign paywall ("Opening the app-open paywall of campaign ...") or skips
 * it ("Skipped the app-open paywall ..."). The method's own shown path returns
 * null, so an early null return is type-safe for its caller. 1.2.60 anchored
 * Lbh0/n0;u; 1.2.66 moved it to Lci0/k;u with renamed coroutine/text types.
 */
internal val grokAppOpenPaywall = grokFingerprint(
    GrokMethodShape.of(
        "Lbh0/n0;", "u", "Ljava/lang/Object;",
        "Z", "Lkotlin/text/k;", "Lqp0/c;",
    ),
    GrokMethodShape.of(
        "Lci0/k;", "u", "Ljava/lang/Object;",
        "Z", "Lkotlin/text/l;", "Lqq0/c;",
    ),
    GrokMethodShape.of("Lcom/google/firebase/messaging/u;", "u", "Ljava/lang/Object;", "Z", "Lkotlin/text/l;", "Lsr0/c;"),
)

/**
 * Grok's own shortcut publisher (the caller of ShortcutManager
 * .setDynamicShortcuts): it replaces the whole dynamic-shortcut list with
 * Grok's own entries, which wipes the Morphe settings shortcut published at
 * application start. 1.2.60 anchored Lyq/c;n; 1.2.66 moved it to Lnr/c;n.
 * Old Lyq/c; remains in 1.2.66 as an unrelated float-pair class.
 */
internal val grokShortcutPublisher = grokFingerprint(
    GrokMethodShape.of(
        "Lyq/c;", "n", "V",
        "Landroid/content/Context;", "Ljava/util/List;",
    ),
    GrokMethodShape.of(
        "Lnr/c;", "n", "V",
        "Landroid/content/Context;", "Ljava/util/List;",
    ),
    GrokMethodShape.of("Lns/c;", "n", "V", "Landroid/content/Context;", "Ljava/util/List;"),
)
