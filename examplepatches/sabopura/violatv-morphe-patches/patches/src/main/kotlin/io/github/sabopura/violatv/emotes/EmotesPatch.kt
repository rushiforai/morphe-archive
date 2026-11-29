package io.github.sabopura.violatv.emotes

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import io.github.sabopura.violatv.TWITCH
import io.github.sabopura.violatv.hooks.Arg
import io.github.sabopura.violatv.hooks.Ext
import io.github.sabopura.violatv.hooks.Hook
import io.github.sabopura.violatv.hooks.Result
import io.github.sabopura.violatv.hooks.applyFeature
import io.github.sabopura.violatv.ledgerPatch
import io.github.sabopura.violatv.registry.Group
import io.github.sabopura.violatv.registry.Registry
import io.github.sabopura.violatv.targets.callIn
import io.github.sabopura.violatv.targets.chatHeaderView
import io.github.sabopura.violatv.targets.chatReplay
import io.github.sabopura.violatv.targets.replayChannel
import io.github.sabopura.violatv.targets.chatRow
import io.github.sabopura.violatv.targets.descriptor
import io.github.sabopura.violatv.targets.emoteInput
import io.github.sabopura.violatv.targets.emoteSuggestions
import io.github.sabopura.violatv.targets.emoteTapped
import io.github.sabopura.violatv.targets.find
import io.github.sabopura.violatv.targets.inTwitch
import io.github.sabopura.violatv.targets.makerOf
import io.github.sabopura.violatv.targets.ownedEmote
import io.github.sabopura.violatv.targets.pickerCell
import io.github.sabopura.violatv.targets.pickerNamedHeader
import io.github.sabopura.violatv.targets.pickerSet
import io.github.sabopura.violatv.targets.pickerUnlocked
import io.github.sabopura.violatv.targets.pickerView
import io.github.sabopura.violatv.targets.suggestionRow

private const val EMOTES = "Lio/github/sabopura/violatv/emotes/Emotes;"
private const val CHANNEL_INFO = "Ltv/twitch/android/models/channel/ChannelInfo;"
private const val CHANNEL_MODEL = "Ltv/twitch/android/models/channel/ChannelModel;"
private const val TUID = "Ltv/twitch/android/models/Tuid;"
private const val VIEW_DELEGATE_STATE = "Ltv/twitch/android/core/mvp/viewdelegate/ViewDelegateState;"
private const val SET_TEXT = "Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;Landroid/widget/TextView\$BufferType;)V"
private const val PICKER = "Lio/github/sabopura/violatv/emotes/Picker;"
private const val SET_LONG_CLICK = "Landroid/view/View;->setOnLongClickListener(Landroid/view/View\$OnLongClickListener;)V"
private const val STRING = "Ljava/lang/String;"
private const val INTEGER = "Ljava/lang/Integer;"
private const val LIST = "Ljava/util/List;"
private const val CONTEXT = "Landroid/content/Context;"
private const val FLOAT = "Ljava/lang/Float;"

/** The one constructor of [type] whose parameters pass [fits]. */
private fun BytecodePatchContext.constructor(type: String, fits: (List<String>) -> Boolean): Method =
    classDefBy(type).methods.singleOrNull { it.name == "<init>" && fits(it.parameterTypes.map(CharSequence::toString)) }
        ?: throw PatchException("$type has no single such constructor")

/** The one instance field of [type] that holds a [of]. */
private fun BytecodePatchContext.instanceField(type: String, of: String): Field =
    classDefBy(type).fields.singleOrNull { it.type == of && !AccessFlags.STATIC.isSet(it.accessFlags) }
        ?: throw PatchException("$type holds no single $of")

private fun calls(method: Method, call: String) =
    method.implementation?.instructions?.any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.descriptor() == call } == true

@Suppress("unused")
val emotesPatch = bytecodePatch(name = Group.EMOTES.patchName, description = Group.EMOTES.description) {
    compatibleWith(TWITCH)
    dependsOn(ledgerPatch)

    execute {
        applyFeature(Registry.thirdPartyEmotes) {
            // The chat header shows the channel it belongs to: its render reads the channel (ChannelInfo, whose
            // name R8 keeps) from one of its states.
            val header = find(chatHeaderView).method.definingClass
            val render = mutableClassDefBy(header).methods.singleOrNull {
                it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(VIEW_DELEGATE_STATE)
            } ?: throw PatchException("the chat header has no single render")
            val channel = render.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                .firstOrNull { it.type == CHANNEL_INFO } ?: throw PatchException("the chat header's render reads no channel")
            // Each kind of chat row sets its message's text in its bind of (row, Z).
            val rowType = find(chatRow).method.definingClass
            val binds = Fingerprint(custom = { method, _ ->
                inTwitch(method.definingClass) && method.returnType == "V" &&
                    method.parameterTypes.map(CharSequence::toString) == listOf(rowType, "Z") &&
                    method.implementation?.instructions?.any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.descriptor() == SET_TEXT } == true
            }).matchAllOrNull().orEmpty()
            if (binds.isEmpty()) throw PatchException("no bind sets a chat message's text")
            bridge(Ext(EMOTES, "channelInfo"), "${channel.definingClass}->${channel.name}:$CHANNEL_INFO")
            bridge(Ext(EMOTES, "tuidOf"), "$CHANNEL_INFO->getTuid()$TUID")
            bridge(Ext(EMOTES, "spadeId"), "$TUID->toSpadeLong()J")
            hook(render, Hook.SkipIf(Ext(EMOTES, "header"), listOf(Arg.Param(0)), Result.Void))
            for (bind in binds) hook(bind.method, Hook.ReplaceCalls(SET_TEXT, Ext(EMOTES, "text")))

            // A video's chat replay is told its channel (ChannelModel) as it connects. Its row's bind sets the row's
            // text, then hands it to one static (Context, Spanned, TextView)List call that loads Twitch's emotes into it.
            bridge(Ext(EMOTES, "channelTuid"), "$CHANNEL_MODEL->getTuid()$TUID")
            hook(find(replayChannel).method, Hook.SkipIf(Ext(EMOTES, "video"), listOf(Arg.Param(1)), Result.Void))
            val replayBind = chatReplay().bind
            val images = callIn(replayBind, listOf("Landroid/content/Context;", "Landroid/text/Spanned;", "Landroid/widget/TextView;"), "Ljava/util/List;")
            bridge(Ext(EMOTES, "twitchImages"), images)
            hook(replayBind, Hook.ReplaceCalls(images, Ext(EMOTES, "replayText")))

            // The emote picker and the suggestions, built from Twitch's own models (R8 renames them; their
            // toStrings name them). A cell is (id, the emote a tap gives, asset type, descriptor icon, width, padding).
            val cell = find(pickerCell).method.definingClass
            val cellInit = constructor(cell) { it.size == 6 && it[0] == STRING && it[4] == "I" && it[5] == INTEGER }
            val (tappedType, assetType, descriptorType) = cellInit.parameterTypes.drop(1).take(3).map(CharSequence::toString)
            val set = find(pickerSet).method.definingClass
            val setInit = constructor(set) { it.size == 2 && it[1] == LIST }
            val headerType = setInit.parameterTypes[0].toString()
            val named = find(pickerNamedHeader).method.definingClass
            val namedInit = constructor(named) { it == listOf(STRING, STRING, STRING, "Z") }
            val unlocked = find(pickerUnlocked).method.definingClass
            if (classDefBy(unlocked).superclass != tappedType) throw PatchException("a usable emote is not what a cell's tap gives")
            val unlockedInit = constructor(unlocked) { it.size == 4 && it[3] == LIST }
            val (emoteType, inputType) = unlockedInit.parameterTypes.take(2).map(CharSequence::toString)
            val input = find(emoteInput).method.definingClass
            if (input != inputType) throw PatchException("a usable emote holds no message input")
            val inputInit = constructor(input) { it == listOf(STRING, STRING, "Z") }
            val owned = find(ownedEmote).method.definingClass
            if (classDefBy(owned).superclass != emoteType) throw PatchException("an emote with its channel is not an emote")
            val ownedInit = constructor(owned) { it.size == 4 && it[0] == STRING && it[1] == STRING && it[3] == assetType }
            val tapped = find(emoteTapped).method.definingClass
            val tapInit = constructor(tapped) { it == listOf(emoteType) }
            val tappedField = instanceField(tapped, emoteType)
            val width = instanceField(cell, "I")
            val padding = instanceField(cell, INTEGER)
            val setHeader = instanceField(set, headerType)
            val cells = instanceField(set, LIST)

            // A suggestion row asks for the emote's image by its id: that getter is the id, the emote's other
            // String getter its token.
            val row = find(suggestionRow).method
            val rowCalls = row.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            val image = rowCalls.singleOrNull { it.returnType == STRING && it.parameterTypes.map(CharSequence::toString) == listOf(CONTEXT, STRING, FLOAT) }
                ?: throw PatchException("a suggestion row asks for no single emote image")
            val id = rowCalls.singleOrNull { it.definingClass == emoteType && it.returnType == STRING && it.parameterTypes.isEmpty() }
                ?: throw PatchException("a suggestion row reads no single emote id")
            val token = classDefBy(emoteType).methods.singleOrNull {
                it.returnType == STRING && it.parameterTypes.isEmpty() && it.name != id.name && AccessFlags.ABSTRACT.isSet(it.accessFlags)
            } ?: throw PatchException("an emote has no single token")

            // The picker's item for a cell is made from (Context, cell, ...); its bind asks for the image and
            // sets the long press. The adapter's show(sets) makes those items.
            val item = Fingerprint(custom = { method, _ ->
                inTwitch(method.definingClass) && method.name == "<init>" && method.parameterTypes.take(2).map(CharSequence::toString) == listOf(CONTEXT, cell)
            }).matchAllOrNull().orEmpty().map { it.method.definingClass }.distinct().singleOrNull() ?: throw PatchException("no single picker item takes a cell")
            val bind = mutableClassDefBy(item).methods.singleOrNull { method ->
                method.returnType == "V" && method.parameterTypes.size == 1 && calls(method, image.descriptor()) && calls(method, SET_LONG_CLICK)
            } ?: throw PatchException("the picker item has no single bind")
            val show = Fingerprint(custom = { method, _ ->
                inTwitch(method.definingClass) && method.returnType == "V" && method.parameterTypes.map(CharSequence::toString) == listOf(LIST) &&
                    method.implementation?.instructions?.any { it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as TypeReference).type == item } == true
            }).matchAllOrNull().orEmpty().singleOrNull()?.method ?: throw PatchException("no single adapter shows the picker's sets")
            // Another emote picker shares the adapter; the chat's is the one whose presenter also holds the picker's view.
            val view = find(pickerView).method.definingClass
            val shows = Fingerprint(custom = { method, _ ->
                inTwitch(method.definingClass) && calls(method, show.descriptor()) && method.implementation!!.instructions.any {
                    val field = (it as? ReferenceInstruction)?.reference as? FieldReference
                    it.opcode == Opcode.IGET_OBJECT && field?.type == show.definingClass && classDefBy(field.definingClass).fields.any { f -> f.type == view }
                }
            }).matchAllOrNull().orEmpty()
            val presenterShows = shows.singleOrNull()?.method ?: throw PatchException("${shows.size} places show the chat picker's sets")
            // The tap handler makes the tap event and sends it to a subject, which Twitch's "Frequently Used" set listens to.
            val tapHandler = makerOf(tapped)
            val handled = tapHandler.implementation!!.instructions.toList()
            val made = handled.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.descriptor() == tapInit.descriptor() }
            val send = handled.drop(made + 1).firstNotNullOfOrNull {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf { call ->
                    call.returnType == "V" && call.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;")
                }
            } ?: throw PatchException("the picker's tap handler sends no tap event")
            val suggestions = find(emoteSuggestions).method

            bridge(Ext(PICKER, "show"), show.descriptor())
            bridge(Ext(PICKER, "twitchImage"), image.descriptor())
            bridge(Ext(PICKER, "publish"), send.descriptor())
            bridge(Ext(PICKER, "newEmote"), ownedInit.descriptor())
            bridge(Ext(PICKER, "newInput"), inputInit.descriptor())
            bridge(Ext(PICKER, "newUnlocked"), unlockedInit.descriptor())
            bridge(Ext(PICKER, "newCell"), cellInit.descriptor())
            bridge(Ext(PICKER, "newHeader"), namedInit.descriptor())
            bridge(Ext(PICKER, "newSet"), setInit.descriptor())
            bridge(Ext(PICKER, "headerOf"), "$set->${setHeader.name}:$headerType")
            bridge(Ext(PICKER, "cellsOf"), "$set->${cells.name}:$LIST")
            bridge(Ext(PICKER, "widthOf"), "$cell->${width.name}:I")
            bridge(Ext(PICKER, "paddingOf"), "$cell->${padding.name}:$INTEGER")
            bridge(Ext(PICKER, "staticAsset"), "$assetType->STATIC:$assetType")
            bridge(Ext(PICKER, "noDescriptor"), "$descriptorType->NONE:$descriptorType")
            bridge(Ext(PICKER, "tapOf"), tapInit.descriptor())
            bridge(Ext(PICKER, "tappedEmote"), "$tapped->${tappedField.name}:$emoteType")
            bridge(Ext(PICKER, "idOfEmote"), "$emoteType->${id.name}()$STRING")
            bridge(Ext(PICKER, "tokenOf"), "$emoteType->${token.name}()$STRING")
            hook(presenterShows, Hook.ReplaceCalls(show.descriptor(), Ext(PICKER, "sections")))
            hook(bind, Hook.ReplaceCalls(image.descriptor(), Ext(PICKER, "image")))
            hook(bind, Hook.ReplaceCalls(SET_LONG_CLICK, Ext(PICKER, "longPress")))
            hook(row, Hook.ReplaceCalls(image.descriptor(), Ext(PICKER, "image")))
            hook(tapHandler, Hook.ReplaceCalls(send.descriptor(), Ext(PICKER, "send")))
            hook(suggestions, Hook.ReplaceReturn(Ext(PICKER, "suggestions"), listOf(Arg.Param(0), Arg.Value)))
        }
    }
}
