package app.template.patches.sofascore.spoiler

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

// Sofascore's push receiver: FCMListenerService keeps its name (it is a manifest service) and the
// method is the FirebaseMessagingService override, so both names are stable. It parses the data
// key "notification" (JSON) and posts the notification, the widget refresh and the TTS readout.
internal object FcmMessageReceivedFingerprint : Fingerprint(
    definingClass = "Lcom/sofascore/results/firebase/push/FCMListenerService;",
    name = "onMessageReceived",
    returnType = "V",
    parameters = listOf("Lcom/google/firebase/messaging/RemoteMessage;"),
)

// The Compose match row model (26.11.09: ji7): toString is generated from the data class, so its
// constant starts with the class's source name. Its only constructor is the hook site; the model's
// field types (RowText, EventTeamLine) are read from that constructor, never named here.
internal object EventRowModelToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string("EventRowModel(eventId=", StringComparisonType.STARTS_WITH)),
)

// The match page header's base class (26.11.09: gr1, a FrameLayout with one subclass per sport
// family): its Kotlin property setter setResultView keeps its name, and the class declares the
// abstract setEvent(Event) every header implements. The result view holds the score.
internal object MatchHeaderResultViewSetterFingerprint : Fingerprint(
    name = "setResultView",
    returnType = "V",
    parameters = listOf("Landroid/view/ViewGroup;"),
    custom = { _, classDef ->
        classDef.superclass == "Landroid/widget/FrameLayout;" && classDef.methods.any {
            it.name == "setEvent" && it.returnType == "V" && AccessFlags.ABSTRACT.isSet(it.accessFlags) &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Lcom/sofascore/model/mvvm/model/Event;")
        } && classDef.methods.any { it.name == "getResultView" && it.returnType == "Landroid/view/ViewGroup;" && it.parameterTypes.isEmpty() }
    },
)

// The Details tab's period points graph (26.11.09: szo.l(Event, List)V): it groups the kept
// EventGraphPoint model by period and reads each period's score by name. Model calls only.
internal object PeriodPointsGraphFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lcom/sofascore/model/mvvm/model/Event;", "Ljava/util/List;"),
    filters = listOf(
        methodCall(definingClass = "Lcom/sofascore/model/newNetwork/EventGraphPoint;", name = "getPeriod"),
        methodCall(name = "getScoreByPeriodName"),
        methodCall(definingClass = "Lcom/sofascore/model/newNetwork/EventGraphPoint;", name = "getSequence"),
    ),
)

// The match page's tab builder (26.11.09: g55.a(Object)Object, the EventHeadData observer of
// EventActivity): it splits the kept EventHeadData model into the Event and its EventHeadFlags,
// filters the tab enum by the flags and hands the tab list to the pager adapter. The AI tab's
// preference keys make it unique. 26.12.07: a case of the R8-merged observer pl4.onChanged(Object)V,
// so the return type is left open (Object until 26.11.30, void since).
internal object MatchTabBuilderFingerprint : Fingerprint(
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("DEV_MODE_SHORTEN_AI_RELEVANCE", "PREF_AI_TAB_OPEN_COUNT"),
    filters = listOf(
        methodCall(definingClass = "Lcom/sofascore/model/mvvm/model/EventHeadData;", name = "component1"),
        methodCall(definingClass = "Lcom/sofascore/model/mvvm/model/EventHeadData;", name = "component2"),
    ),
)

// The mapper that builds EventRowModel from an Event (26.11.30: ct7.a(Context, mu1, ht7, fn3,
// Integer)et7). The old (I, I, Object) -> Object shape is gone; the Event now comes from the
// mu1.f() call. The three kept model calls make it unique; the custom block keeps the shape.
internal object EventRowModelMapperFingerprint : Fingerprint(
    filters = listOf(
        methodCall(definingClass = "Lcom/sofascore/model/mvvm/model/Event;", name = "getHomeTeamSeed\$default"),
        methodCall(definingClass = "Lcom/sofascore/model/mvvm/model/Event;", name = "getStreamContentGeoRestrictions"),
        methodCall(definingClass = "Lcom/sofascore/model/mvvm/model/FootballEvent;", name = "isVarInProgress\$default"),
    ),
    custom = { method, _ ->
        method.parameterTypes.size == 5 &&
            method.parameterTypes.first().toString() == "Landroid/content/Context;" &&
            method.parameterTypes.last().toString() == "Ljava/lang/Integer;"
    },
)
