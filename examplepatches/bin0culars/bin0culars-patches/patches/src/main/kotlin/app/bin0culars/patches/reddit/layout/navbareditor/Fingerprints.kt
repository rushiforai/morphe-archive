package app.bin0culars.patches.reddit.layout.navbareditor

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object BottomNavScreenListBuilderFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/launch/bottomnav/BottomNavScreen;",
    returnType = "L",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(
        newInstance("Ljava/util/ArrayList;"),
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            smali = "Ljava/util/Iterator;->hasNext()Z",
        ),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            type = "Lcom/reddit/launch/bottomnav/BottomNavTab;",
        ),
    ),
)

internal object BottomNavTabFactoryConstructorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "label_games"),
    ),
)

internal object BottomNavTabFactoryListFingerprint : Fingerprint(
    classFingerprint = BottomNavTabFactoryConstructorFingerprint,
    returnType = "L",
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            smali = "Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;",
        ),
    ),
)

internal object BottomNavTabClickFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.SYNTHETIC, AccessFlags.CONSTRUCTOR),
    parameters = listOf(
        "Lcom/reddit/launch/bottomnav/BottomNavScreen;",
        "L",
        "Lcom/reddit/launch/usecase/BottomNavTabListUseCaseParams;",
    ),
)

internal object HomeTopBarAccountSlotFingerprint : Fingerprint(
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "Lcom/reddit/feedslegacy/switcher/impl/homepager/compose/HomePagerScreen;",
            type = "Lcom/reddit/session/Session;",
        ),
        methodCall(smali = "Lcom/reddit/session/Session;->isLoggedOut()Z"),
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            smali = "Lcom/reddit/ui/compose/ds/ButtonSize;->Medium:Lcom/reddit/ui/compose/ds/ButtonSize;",
        ),
        methodCall(
            opcode = Opcode.INVOKE_STATIC_RANGE,
            returnType = "V",
            parameters = listOf(
                "Lkotlin/jvm/functions/Function0;",
                "L",
                "Lkotlin/jvm/functions/Function2;",
                "Lkotlin/jvm/functions/Function2;",
                "Z",
                "Z",
                "Lkotlin/jvm/functions/Function2;",
                "Lkotlin/jvm/functions/Function2;",
                "L",
                "L",
                "Lcom/reddit/ui/compose/ds/ButtonSize;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "L",
                "I",
                "I",
                "I",
            ),
        ),
    ),
)

internal object ProfileTabAvatarIconFingerprint : Fingerprint(
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "avatar_long_click_label"),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            type = "Lcom/reddit/session/mode/common/SessionMode;",
        ),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("Lcom/reddit/session/mode/common/SessionMode;"),
            returnType = "Z",
            location = MatchAfterWithin(3),
        ),
        methodCall(
            opcode = Opcode.INVOKE_DIRECT,
            name = "<init>",
            parameters = listOf("Ljava/lang/Object;", "Z", "I"),
            location = MatchAfterWithin(5),
        ),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("I", "L", "L"),
            returnType = "Landroidx/compose/runtime/internal/a;",
            location = MatchAfterWithin(3),
        ),
    ),
)
