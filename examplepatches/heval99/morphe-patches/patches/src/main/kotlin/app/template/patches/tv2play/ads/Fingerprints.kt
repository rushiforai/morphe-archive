package app.template.patches.tv2play.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

// TV 2's player library (dk.tv2.player.*, kept names) plays client-side Google IMA ad breaks through
// ImaAdStreamController. Its private verify(Stream, Function1) runs before every ad it would play:
// a bare Ad stream or the MediaAdStream the session opens before a programme starts. Vendor "Dai"
// (server-side IMA DAI) is rejected before any URL check, so DAI and Yospace live streams never
// pass the isBlank checks below. A blank ad URL makes verify call onAdBreakFinished(), which the
// listeners treat as a finished ad stream: the session then opens the programme's main stream.
internal object ImaAdStreamVerifyFingerprint : Fingerprint(
    definingClass = "Ldk/tv2/player/core/stream/ad/ImaAdStreamController;",
    name = "verify",
    returnType = "V",
    parameters = listOf("Ldk/tv2/player/core/stream/Stream;", "Lkotlin/jvm/functions/Function1;"),
    filters = listOf(
        methodCall(definingClass = "Lkotlin/text/StringsKt__StringsKt;", name = "isBlank"),
        methodCall(definingClass = "Ldk/tv2/player/core/stream/StreamListenersHolder;", name = "onAdBreakFinished"),
    ),
)
