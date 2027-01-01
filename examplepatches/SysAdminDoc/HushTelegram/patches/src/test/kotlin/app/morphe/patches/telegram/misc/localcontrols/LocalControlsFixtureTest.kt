/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.localcontrols

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.stateDigest
import app.morphe.util.names.inTelegramPackage
import app.morphe.util.names.loadsInt
import app.morphe.util.names.origRef
import app.morphe.util.names.addInstruction
import app.morphe.util.names.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.telegram.misc.commerce.COMMERCE
import app.morphe.patches.telegram.misc.commerce.hideCommercePatch
import app.morphe.patches.telegram.misc.doubletap.*
import app.morphe.patches.telegram.misc.folders.CHAT_LOCK_PROFILE
import app.morphe.patches.telegram.misc.folders.insertChatGate
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.ids.*
import app.morphe.patches.telegram.misc.numbers.isShortNumber
import app.morphe.patches.telegram.misc.paste.*
import app.morphe.util.ControlFlow
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.writesReaching
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableExceptionHandler
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableTryBlock
import org.junit.Assert.*
import org.junit.AfterClass
import org.junit.Test
import java.io.File
import java.lang.ref.SoftReference
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origType
import app.morphe.util.names.TelegramNames
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy

class LocalControlsFixtureTest {
    @Test fun `normal paste changes only the action operand before the complete stock editor`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val sites = context.resolveNormalPaste()
            val originals = sites.associate { key(it.method) to ImmutableMethod.of(it.method) }
            // The patch also hooks the entities method for Mention by ID; MentionByIdFixtureTest checks that body.
            val mention = context.resolveMentionById().method
            // And the editor's constructor for what's typed and the counters' watchers; MessageBoxFixtureTest and LengthCounterFixtureTest check those.
            val box = context.resolveMessageBox(sites.single { it.capability == "captionPlainPaste" }.method.definingClass)
            val made = context.resolveLengthCounter(box.attachMenu, box.captionView).map { it.method } + box.made
            val untouched = hostState(build, context, sites.map { it.method }.toSet() + mention + made)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { useNormalPastePatch.execute(context) })
            assertTrue("${build.name}: Mention by ID hook", mention.controlBody().any { it.controlRef() == ADD_MENTIONS })
            for (site in sites) {
                val body = site.method.controlBody()
                assertEquals(listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT), body.take(2).map { it.opcode })
                assertEquals("$NORMAL_PASTE->contextMenuAction(Landroid/view/View;I)I", body[0].controlRef())
                assertEquals(listOf(site.method.implementation!!.registerCount - 2, site.method.implementation!!.registerCount - 1), body[0].namedRegisters())
                assertEquals(listOf(site.method.implementation!!.registerCount - 1), body[1].namedRegisters())
                assertStock(build.name, originals.getValue(key(site.method)), site.method, 0, 2)
            }
            assertEquals("${build.name}: clipboard ancestors, image handling and other host methods", untouched,
                hostState(build, context, sites.map { it.method }.toSet() + mention + made))
            flags(context, PASTE_FLAGS, true)
            flags(context, ID_FLAGS + REACTION_FLAGS, false)
        }
    }

    @Test fun `double tap gates only the two reaction gestures and retains zoom and explicit menus`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val sites = context.resolveDoubleTapReactions()
            // The one field is the hidden reaction row's unread flag, handed to the row's own setter; no gesture is remembered.
            assertEquals("no gesture state", listOf("hiddenUnread"), context.tgMutableClassDefBy(DOUBLE_TAP_REACTIONS).fields.map { it.name })
            val originals = sites.associate { key(it.method) to ImmutableMethod.of(it.method) }
            val untouched = hostState(build, context, sites.map { it.method }.toSet())
            // The emoji pack line's own class is outside this slice (HideReactionsFixtureTest covers that switch),
            // so only its "not built by one class" report is expected, and only while no host loads the line's text.
            val packLineAbsent = hosts(build).none { cls -> cls.methods.any { m -> m.controlBody().any { it.controlString() == EMOJI_PACK_PLURAL } } }
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { disableDoubleTapReactionsPatch.execute(context) }.filterNot { "reaction rows switch" in it || "reaction picker switch" in it || "what TalkBack reads" in it ||
                (packLineAbsent && "the emoji pack line is no longer built by one class" in it) })
            for (site in sites) {
                val body = site.method.controlBody()
                val extra = if (site.method.origReturnType == "V") 4 else 5
                assertEquals("$DOUBLE_TAP_REACTIONS->stopReaction()Z", body[0].controlRef())
                assertEquals(listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ), body.take(3).map { it.opcode })
                assertEquals(setOf(3, extra), ControlFlow.of(site.method).normal[2].toSet())
                if (extra == 4) assertEquals(Opcode.RETURN_VOID, body[3].opcode)
                else assertEquals(listOf(Opcode.CONST_4, Opcode.RETURN), body.subList(3, 5).map { it.opcode })
                assertStock(build.name, originals.getValue(key(site.method)), site.method, 0, extra)
            }
            assertEquals("${build.name}: stock scrolling, eligibility, selection, zoom and explicit reaction sinks", untouched,
                hostState(build, context, sites.map { it.method }.toSet()))
            flags(context, REACTION_FLAGS, true)
            flags(context, PASTE_FLAGS + ID_FLAGS, false)
        }
    }

    @Test fun `the choice of chats for reactions goes in with the row and the picker`() {
        for (build in Fixtures.declaredBuilds()) {
            // This suite's slice leaves out the reaction row, so its class comes along whole here.
            val reactions = FixtureDex.classesWhere(build, { true }) { it.isRowSetter() || it.isMenuBuilder() }
            val context = PatchContexts.of(ExtensionDex.classes() + (reactions + hosts(build)).distinctBy { it.type })
            flags(context, REACTION_CHOICE_FLAGS, false)
            val warnings = PatchLogCapture.warnings { disableDoubleTapReactionsPatch.execute(context) }
            assertEquals(build.name, emptyList<String>(), warnings.filter { "reaction rows switch" in it || "without the reaction picker switch" in it || "where to hide reactions" in it })
            flags(context, REACTION_FLAGS + REACTION_CHOICE_FLAGS, true)
        }
    }

    @Test fun `profile inspection reads only proven local IDs before the stock menu visibility refresh`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val plan = context.resolveLocalIds()
            // Special contacts' two hooks go in with the IDs; SpecialContactsFixtureTest holds them to the stock code.
            val special = context.resolveSpecialContacts().first!!
            // So do member join dates', which the member list test below holds to the stock code.
            val hooked = setOf(plan.method, special.putUser, special.updates) + context.resolveMemberJoinDates().first!!.methods +
                context.resolveForwardDates().first!!.methods + context.resolveForwardCounts().first!!.method +
                // And file sizes on media, which MediaSizesFixtureTest holds to it.
                context.resolveMediaSizes().first!!.methods +
                // And Rename on this phone's, which LocalNamesFixtureTest holds to the stock code.
                context.resolveLocalNames().first!!.methods +
                // And Pack creator's, which its own test below holds to it.
                context.resolvePackCreator(plan).first!!.methods
            // The long press on the profile's name goes in as the profile's view returns.
            val (press, pressMissing) = context.resolveProfileNamePress(plan)
            assertNull("${build.name}: $pressMissing", pressMissing)
            val view = ImmutableMethod.of(press!!.method)
            val stock = ImmutableMethod.of(plan.method)
            val untouched = hostState(build, context, hooked + press.method)
            assertEquals(emptyList<String>(), idWarnings { showLocalIdsPatch.execute(context) })
            assertStock(build.name, stock, plan.method, plan.index, 5)
            assertStockAt("${build.name} profile view", view, press.method, mapOf(press.index to 5))
            val named = press.method.controlBody()
            val bind = named.indices.single { named[it].controlRef() == PROFILE_NAME_BIND }
            val pressed = named.subList(bind - 4, bind + 1)
            assertEquals(listOf(Opcode.MOVE_OBJECT_FROM16, Opcode.IGET_WIDE, Opcode.IGET_WIDE, Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC_RANGE), pressed.map { it.opcode })
            assertEquals(listOf(plan.user.toString(), plan.chat.toString(), press.name.toString()), pressed.subList(1, 4).map { it.controlRef() })
            assertEquals("${build.name}: the profile itself, then its name, user and chat", listOf(listOf(press.first, press.method.implementation!!.registerCount - 2),
                listOf(press.first + 1, press.first), listOf(press.first + 3, press.first), listOf(press.first, press.first), (press.first..press.first + 4).toList()),
                pressed.map { it.namedRegisters() })
            assertEquals("${build.name}: the view still returns right after", Opcode.RETURN_OBJECT, named.drop(bind + 1).first { it.opcode != Opcode.NOP }.opcode)
            val inserted = plan.method.controlBody().subList(plan.index, plan.index + 5)
            assertEquals(listOf(Opcode.MOVE_OBJECT_FROM16, Opcode.IGET_WIDE, Opcode.IGET_WIDE, Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC_RANGE), inserted.map { it.opcode })
            assertEquals(listOf(plan.user.toString(), plan.chat.toString(), plan.menu.toString()), inserted.subList(1, 4).map { it.controlRef() })
            assertEquals("$LOCAL_IDS->addToProfile(Landroid/view/View;JJ)V", inserted.last().controlRef())
            val add = context.tgMutableClassDefBy(LOCAL_IDS).methods.single { it.origName == "nativeAddRow" }.controlBody()
            // 13.2 inlines R, so the icon id loads as a const; the next line still pins which id.
            val icon = if (add.getOrNull(2)?.opcode == Opcode.CONST) Opcode.CONST else Opcode.SGET
            assertEquals(listOf(Opcode.CHECK_CAST, Opcode.CONST, icon, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT), add.map { it.opcode })
            assertEquals(LOCAL_ID_ROW.toLong(), (add[1] as WideLiteralInstruction).wideLiteral)
            assertEquals("Lorg/telegram/messenger/R\$drawable;->msg_copy:I", add[2].controlRef())
            assertEquals(plan.addRow.toString(), add[3].controlRef())
            val dismiss = context.tgMutableClassDefBy(LOCAL_IDS).methods.single { it.origName == "nativeDismiss" }.controlBody()
            assertEquals(listOf(Opcode.CHECK_CAST, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID), dismiss.map { it.opcode })
            assertEquals(plan.dismiss.toString(), dismiss[1].controlRef())
            assertFalse((inserted + add + dismiss).any { it.controlRef()?.contains("access_hash") == true || it.call()?.origName == "sendRequest" })
            assertEquals("${build.name}: local row leaves all server, opening and stock menu methods intact", untouched,
                hostState(build, context, hooked + press.method))
            assertEquals("$SPECIAL_CONTACTS->user(Ljava/lang/Object;Ljava/lang/Object;I)V", special.putUser.controlBody().first().controlRef())
            assertEquals("$SPECIAL_CONTACTS->updates(Ljava/lang/Object;Ljava/lang/Object;)V", special.updates.controlBody().first().controlRef())
            // The registration month asks the selected account's cache for a person, and a bot answers no.
            val person = context.tgMutableClassDefBy(REGISTRATION_DATE).methods.single { it.origName == "isPerson" }.controlBody()
            assertEquals(listOf(Opcode.SGET, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT,
                Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.IF_EQZ, Opcode.IGET_BOOLEAN, Opcode.IF_NEZ, Opcode.CONST_4,
                Opcode.RETURN, Opcode.CONST_4, Opcode.RETURN), person.map { it.opcode })
            assertEquals("$DC_ACCOUNTS->selectedAccount:I", person[0].controlRef())
            assertEquals("$DC_PEERS->getUser(Ljava/lang/Long;)$DC_USER", person[5].controlRef())
            assertEquals("$DC_USER->bot:Z", person[8].controlRef())
            flags(context, ID_FLAGS + "specialContacts" + "localNames" + "profileNamePress", true)
            flags(context, PASTE_FLAGS + REACTION_FLAGS, false)
        }
    }

    @Test fun `hidden profile pictures go in after everything else the patch puts in the same methods`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = PatchContexts.of(ExtensionDex.classes() + (hosts(build) + HiddenPhotosFixtureTest.hosts(build)).distinctBy { it.type })
            assertEquals(build.name, emptyList<String>(), PatchLogCapture.warnings { showLocalIdsPatch.execute(context) })
            flags(context, ID_FLAGS + "hiddenPhotos", true)
            // Nothing the patch put in earlier is undone by it, and every picture's read asks first.
            val profile = context.tgMutableClassDefBy(PROFILE).methods.flatMap { it.controlBody() }.mapNotNull { it.controlRef() }
            assertTrue(build.name, "$LOCAL_IDS->addToProfile(Landroid/view/View;JJ)V" in profile && HP_PHOTO_HOOK in profile && HP_FULL_PHOTO_HOOK in profile)
        }
    }

    @Test fun `profile IDs go in without the registration month when a user no longer says it's a bot`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            context.tgMutableClassDefBy(DC_USER).fields.removeAll { it.origName == "bot" }
            val warnings = idWarnings { showLocalIdsPatch.execute(context) }
            assertEquals("${build.name}: $warnings", 1, warnings.size)
            assertTrue("${build.name}: $warnings", "without registration dates" in warnings.single())
            val person = context.tgMutableClassDefBy(REGISTRATION_DATE).methods.single { it.origName == "isPerson" }.controlBody()
            assertEquals("${build.name}: the stub keeps answering no", listOf(Opcode.CONST_4, Opcode.RETURN), person.map { it.opcode })
            flags(context, ID_FLAGS - "registrationDate", true)
            flags(context, listOf("registrationDate"), false)
        }
    }

    @Test fun `the administrators list asks Telegram for a chat's admins through stubs every build verifies`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            assertEquals(build.name, emptyList<String>(), idWarnings { showLocalIdsPatch.execute(context) })
            val stubs = context.tgMutableClassDefBy(ADMIN_LIST).methods.associateBy { it.origName }
            // channels.getParticipants for the chat's input channel, with the admins filter, from the first, 200 at most.
            val request = stubs.getValue("request").controlBody()
            assertEquals(build.name, listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT,
                Opcode.NEW_INSTANCE, Opcode.INVOKE_DIRECT, Opcode.IPUT_OBJECT, Opcode.NEW_INSTANCE, Opcode.INVOKE_DIRECT, Opcode.IPUT_OBJECT,
                Opcode.CONST_4, Opcode.IPUT, Opcode.CONST_16, Opcode.IPUT, Opcode.RETURN_OBJECT), request.map { it.opcode })
            assertEquals("Lorg/telegram/messenger/MessagesController;->getInputChannel(J)$AL_INPUT_CHANNEL", request[2].controlRef())
            assertEquals(AL_REQUEST, request[4].controlRef())
            assertEquals("$AL_REQUEST->channel:$AL_INPUT_CHANNEL", request[6].controlRef())
            assertEquals(AL_ADMINS, request[7].controlRef())
            assertEquals("$AL_REQUEST->filter:$AL_FILTER", request[9].controlRef())
            assertEquals("$AL_REQUEST->offset:I", request[11].controlRef())
            assertEquals(200L, (request[12] as WideLiteralInstruction).wideLiteral)
            assertEquals("$AL_REQUEST->limit:I", request[13].controlRef())
            // Sent the way Delete account sends its request, with Telegram's own callback type.
            val send = stubs.getValue("sendRequest").controlBody()
            assertEquals("Lorg/telegram/tgnet/ConnectionsManager;->sendRequest(Lorg/telegram/tgnet/TLObject;${AL_CALLBACK}I)I",
                send.single { it.opcode == Opcode.INVOKE_VIRTUAL }.controlRef())
            assertEquals(AL_CALLBACK, stubs.getValue("requestDelegate").controlBody().first().controlRef())
            assertEquals("$AL_ERROR->text:Ljava/lang/String;", stubs.getValue("errorText").controlBody()[1].controlRef())
            // Reading the chat, its details and a user asks Telegram for nothing.
            for (read in listOf("chat", "chatFull", "user")) {
                val body = stubs.getValue(read).controlBody()
                assertTrue("${build.name} $read", body.any { it.call()?.origName == read.replaceFirstChar(Char::uppercaseChar).let { name -> "get$name" } })
                assertTrue("${build.name} $read", body.none { it.call()?.origName == "sendRequest" })
            }
            flags(context, ID_FLAGS, true)
        }
    }

    @Test fun `profile IDs go in without the administrators list when the participants request has no filter`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            context.tgMutableClassDefBy(AL_REQUEST).fields.removeAll { it.origName == "filter" }
            val warnings = idWarnings { showLocalIdsPatch.execute(context) }
            assertEquals("${build.name}: $warnings", 1, warnings.size)
            assertTrue("${build.name}: $warnings", "without the administrators list" in warnings.single())
            val stubs = context.tgMutableClassDefBy(ADMIN_LIST).methods.associateBy { it.origName }
            for (stub in listOf("chat", "chatFull", "user", "request", "requestDelegate", "errorText")) {
                assertEquals("${build.name} $stub keeps answering null", listOf(Opcode.CONST_4, Opcode.RETURN_OBJECT),
                    stubs.getValue(stub).controlBody().map { it.opcode })
            }
            flags(context, ID_FLAGS - "adminList", true)
            flags(context, listOf("adminList"), false)
        }
    }

    @Test fun `both pack sheets hand their menu, pack and holder over right before the menu opens`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val (plan, missing) = context.resolvePackCreator(context.resolveLocalIds())
            assertNull("${build.name}: $missing", missing)
            val stock = plan!!.sites.map { ImmutableMethod.of(it.method) }
            assertEquals(build.name, emptyList<String>(), idWarnings { showLocalIdsPatch.execute(context) })
            assertEquals("${build.name}: a sticker pack's sheet and an emoji pack's header", 2, plan.sites.map { it.pack.definingClass }.toSet().size)
            for ((site, old) in plan.sites.zip(stock)) {
                val case = "${build.name} ${site.pack.definingClass}"
                assertStockAt(case, old, site.method, mapOf(site.index to 3))
                val body = site.method.controlBody()
                val call = body.indices.single { body[it].controlRef() == PACK_CREATOR_HOOK }
                val hook = body.subList(call - 2, call + 1)
                assertEquals(case, listOf(Opcode.IGET_OBJECT, Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC), hook.map { it.opcode })
                assertEquals(case, listOf(site.menu.toString(), site.pack.toString()), hook.take(2).map { it.controlField()!!.toString() })
                val (menu, pack, holder) = hook.last().namedRegisters()
                assertEquals(case, listOf(listOf(menu, holder), listOf(pack, holder)), hook.take(2).map { it.namedRegisters() })
                assertEquals("$case: three registers of their own", 3, setOf(menu, pack, holder).size)
                // Telegram's own read of the menu, off the same holder, comes right after.
                assertEquals(case, site.menu.toString(), body[call + 1].controlField()!!.toString())
                assertEquals(case, holder, body[call + 1].namedRegisters()[1])
            }
            val stubs = context.tgMutableClassDefBy(PACK_CREATOR).methods.associateBy { it.origName }
            val add = stubs.getValue("addRow").controlBody()
            val icon = if (add.getOrNull(2)?.opcode == Opcode.CONST) Opcode.CONST else Opcode.SGET
            assertEquals(build.name, listOf(Opcode.CHECK_CAST, Opcode.CONST, icon, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT), add.map { it.opcode })
            assertEquals(0x48545043L, (add[1] as WideLiteralInstruction).wideLiteral)
            assertEquals("Lorg/telegram/messenger/R\$drawable;->msg_openprofile:I", add[2].controlRef())
            assertEquals(plan.ids.addRow.toString(), add[3].controlRef())
            val close = stubs.getValue("closeMenu").controlBody()
            assertEquals(build.name, listOf(Opcode.CHECK_CAST, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID), close.map { it.opcode })
            assertEquals(plan.ids.dismiss.toString(), close[1].controlRef())
            flags(context, ID_FLAGS, true)
        }
    }

    @Test fun `profile IDs go in without pack creators when a sheet no longer keeps its pack`() {
        for (build in Fixtures.declaredBuilds()) for (sheet in 0..1) {
            val context = context(build)
            val sites = context.resolvePackCreator(context.resolveLocalIds()).first!!.sites
            val stock = sites.map { ImmutableMethod.of(it.method) }
            context.tgMutableClassDefBy(sites[sheet].pack.definingClass).fields.removeAll { it.origType == PACK_TYPE }
            val warnings = idWarnings { showLocalIdsPatch.execute(context) }
            assertEquals("${build.name}: $warnings", 1, warnings.size)
            assertTrue("${build.name}: $warnings", "without sticker pack creators" in warnings.single())
            sites.zip(stock).forEach { (site, old) -> assertStockAt("${build.name}: neither sheet is touched", old, site.method, emptyMap()) }
            val stubs = context.tgMutableClassDefBy(PACK_CREATOR).methods.associateBy { it.origName }
            assertEquals(build.name, listOf(Opcode.CONST_4, Opcode.RETURN_OBJECT), stubs.getValue("addRow").controlBody().map { it.opcode })
            assertEquals(build.name, listOf(Opcode.RETURN_VOID), stubs.getValue("closeMenu").controlBody().map { it.opcode })
            flags(context, ID_FLAGS - "packCreator", true)
            flags(context, listOf("packCreator"), false)
        }
    }

    @Test fun `profile IDs go in without Special contacts when its hooks have nowhere to go`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val putUser = context.resolveSpecialContacts().first!!.putUser
            val stock = putUser.controlBody().map { it.operand() }
            context.tgMutableClassDefBy(SC_CONTROLLER).methods.removeAll { it.origName == "processUpdateArray" }
            val warnings = idWarnings { showLocalIdsPatch.execute(context) }
            // Rename on this phone hooks processUpdateArray too, so it stays out as well.
            assertEquals("${build.name}: $warnings", 2, warnings.size)
            assertTrue("${build.name}: $warnings", warnings.all { "processUpdateArray" in it })
            assertTrue("${build.name}: $warnings", warnings.any { "without Special contacts" in it } && warnings.any { "without Rename on this phone" in it })
            assertEquals("${build.name}: putUser keeps its stock code", stock, putUser.controlBody().map { it.operand() })
            flags(context, ID_FLAGS, true)
            flags(context, listOf("specialContacts", "localNames"), false)
        }
    }

    @Test fun `profile IDs go in without the name's long press when the profile's name no longer scrolls`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val create = context.tgMutableClassDefBy(PROFILE).methods.single { it.origName == "createView" }
            val body = create.controlBody()
            val scroll = body.indices.single { body[it].call()?.origName == "setScrollNonFitText" }
            create.replaceInstruction(scroll, "nop")
            val stock = ImmutableMethod.of(create)
            val (press, missing) = context.resolveProfileNamePress(context.resolveLocalIds())
            assertNull("${build.name}: $missing", press)
            val warnings = idWarnings { showLocalIdsPatch.execute(context) }
            assertEquals("${build.name}: $warnings", 1, warnings.size)
            assertTrue(warnings.single(), "goes on without copying a profile's name with a long press" in warnings.single())
            assertEquals("${build.name}: the profile's view keeps its code", stock.controlBody().map { it.operand() }, create.controlBody().map { it.operand() })
            flags(context, ID_FLAGS + "specialContacts" + "localNames", true)
            flags(context, listOf("profileNamePress"), false)
        }
    }

    @Test fun `member lists name each row's member and only the last seen line gets the date`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val local = context.resolveLocalIds().method
            val special = context.resolveSpecialContacts().first!!
            val (found, missing) = context.resolveMemberJoinDates()
            assertNull("${build.name}: $missing", missing)
            val plan = found!!
            // The Members page and the two lists on a group's profile. The invite link sheet looks members up in a loop and isn't one.
            assertEquals("${build.name}: member lists", 3, plan.binders.size)
            assertEquals("${build.name}: member rows", 2, plan.cells.size)
            // Web and Play write the time they saved a member over its date; Plus Messenger keeps the member's own, unhooked.
            assertEquals("${build.name}: the saved member list's reader is hooked", !plusMessenger(build), plan.loader != null)
            if (plan.loader == null) {
                val reader = savedReader(context)
                val body = reader.controlBody()
                assertTrue("${build.name}: nothing writes over a saved member's date", body.none { it.opcode == Opcode.IPUT && it.controlRef() == JD_CHANNEL_DATE })
                // Every column it reads a number from is one it loads, and none is column 3, cu.date.
                val flow = ControlFlow.of(reader)
                val columns = body.indices.filter { body[it].controlRef() == JD_CURSOR_INT }.flatMap { at ->
                    flow.writesReaching(at, body[at].namedRegisters()[1]).map { from ->
                        body.getOrNull(from)?.takeIf { it.opcode == Opcode.CONST_4 }?.let { (it as WideLiteralInstruction).wideLiteral } }
                }
                assertTrue("${build.name}: the saved member list's columns $columns", columns.isNotEmpty() && null !in columns && 3L !in columns)
            }
            val stock = plan.methods.associate { key(it) to ImmutableMethod.of(it) }
            val sites = plan.methods.associate { key(it) to plan.sites(it) }
            val hooked = setOf(local, special.putUser, special.updates) + plan.methods + context.resolveForwardDates().first!!.methods + context.resolveMediaSizes().first!!.methods +
                context.resolveForwardCounts().first!!.method +
                context.resolveLocalNames().first!!.methods + context.resolveProfileNamePress(context.resolveLocalIds()).first!!.method +
                context.resolvePackCreator(context.resolveLocalIds()).first!!.methods
            val untouched = hostState(build, context, hooked)
            assertEquals(emptyList<String>(), idWarnings { showLocalIdsPatch.execute(context) })
            val page = plan.binders.first()
            for (method in plan.methods) {
                val case = "${build.name}: ${key(method)}"
                val old = stock.getValue(key(method))
                val at = sites.getValue(key(method))
                val before = old.controlBody()
                val after = method.controlBody()
                val extras = when {
                    method == page -> mapOf(at.single() to 2)
                    method == plan.loader -> mapOf(at.single() to 1)
                    method in plan.binders -> at.associateWith { 1 }
                    else -> mapOf(at[0] to 1, at[1] to 2, at[2] to 2)
                }
                assertStockAt(case, old, method, extras)
                fun placed(site: Int) = site + extras.filterKeys { it < site }.values.sum()
                when {
                    method == page -> {
                        // Right after the row's member comes back from getItem(position), with the row cast before it.
                        val bound = at.single()
                        assertEquals(case, "Lorg/telegram/tgnet/TLObject;", before[bound - 2].call()?.returnType)
                        assertEquals(case, Opcode.MOVE_RESULT_OBJECT, before[bound - 1].opcode)
                        assertEquals(case, JD_MEMBER_HOOK, after[bound].controlRef())
                        assertEquals(case, before[bound - 1].namedRegisters(), after[bound].namedRegisters())
                        assertEquals(case, JD_CELL_HOOK, after[bound + 1].controlRef())
                        val cast = (bound downTo 0).first { before[it].opcode == Opcode.CHECK_CAST &&
                            (before[it] as ReferenceInstruction).reference.toString().inTelegramPackage("Lorg/telegram/ui/Cells/") }
                        assertEquals(case, listOf(before[cast].namedRegisters().first()), after[bound + 1].namedRegisters())
                        assertTrue(case, plan.cells.any { it.definingClass == (before[cast] as ReferenceInstruction).reference.toString() })
                    }
                    method == plan.loader -> {
                        // Right before the saved list writes cu.date, the time it saved the row, over the member's own date.
                        val overwrite = at.single()
                        assertTrue(case, before.any { it.controlString() == JD_SAVED_MEMBERS })
                        assertEquals(case, Opcode.IPUT, before[overwrite].opcode)
                        assertEquals(case, JD_CHANNEL_DATE, before[overwrite].controlRef())
                        val (saved, held) = before[overwrite].namedRegisters()
                        val result = (overwrite - 1 downTo 0).first { before[it].opcode.setsRegister() && before[it].namedRegisters().first() == saved }
                        assertEquals(case, Opcode.MOVE_RESULT, before[result].opcode)
                        assertEquals(case, JD_CURSOR_INT, before[result - 1].controlRef())
                        // Column 3 of the query is cu.date.
                        val column = before[result - 1].namedRegisters()[1]
                        val loaded = (result - 2 downTo 0).first { before[it].opcode.setsRegister() && before[it].namedRegisters().first() == column }
                        assertEquals(case, 3L, (before[loaded] as WideLiteralInstruction).wideLiteral)
                        assertEquals(case, JD_STORED_HOOK, after[overwrite].controlRef())
                        assertEquals(case, listOf(held), after[overwrite].namedRegisters())
                        assertEquals(case, before[overwrite].controlRef(), after[overwrite + 1].controlRef())
                        assertEquals(case, before[overwrite].namedRegisters(), after[overwrite + 1].namedRegisters())
                    }
                    method in plan.binders -> {
                        // Before the last read of the member's user ID, and before the role call on the row it binds. Web and
                        // Play read it once; Plus Messenger's profile list reads it twice, both times from the same member.
                        val (read, role) = at
                        val reads = before.indices.filter { before[it].opcode == Opcode.IGET_WIDE && before[it].controlRef() == JD_MEMBER_USER }
                        assertEquals(case, read, reads.last())
                        assertTrue(case, reads.size <= if (plusMessenger(build)) 2 else 1)
                        assertTrue(case, reads.all { before[it].namedRegisters().last() == before[read].namedRegisters().last() })
                        assertEquals(case, JD_MEMBER_HOOK, after[placed(read)].controlRef())
                        assertEquals(case, JD_MEMBER_USER, after[placed(read) + 1].controlRef())
                        assertEquals(case, listOf(before[read].namedRegisters().last()), after[placed(read)].namedRegisters())
                        assertEquals(case, JD_CELL_HOOK, after[placed(role)].controlRef())
                        assertEquals(case, JD_ROLE_PARAMETERS, after[placed(role) + 1].call()?.parameterTypes?.map { it.toString() })
                        assertEquals(case, listOf(after[placed(role) + 1].namedRegisters().first()), after[placed(role)].namedRegisters())
                        assertTrue(case, plan.cells.any { it.definingClass == after[placed(role) + 1].call()!!.definingClass })
                    }
                    else -> {
                        // The row names itself first, then each of its two last seen texts passes through the hook.
                        assertEquals(case, 0, at[0])
                        assertEquals(case, JD_UPDATING_HOOK, after[0].controlRef())
                        assertEquals(case, listOf(method.implementation!!.registerCount - 2), after[0].namedRegisters())
                        // One right after last seen is made, one right after "online" is.
                        assertEquals(case, setOf(JD_USER_STATUS, JD_ONLINE), at.drop(1).map { site ->
                            if (before[site - 2].controlRef() == JD_USER_STATUS) JD_USER_STATUS else before[site - 3].controlRef() }.toSet())
                        for (site in at.drop(1)) {
                            val text = before[site - 1].namedRegisters()
                            assertEquals(case, Opcode.MOVE_RESULT_OBJECT, before[site - 1].opcode)
                            assertEquals(case, JD_STATUS_HOOK, after[placed(site)].controlRef())
                            assertEquals(case, text, after[placed(site)].namedRegisters())
                            assertEquals(case, Opcode.MOVE_RESULT_OBJECT, after[placed(site) + 1].opcode)
                            assertEquals(case, text, after[placed(site) + 1].namedRegisters())
                        }
                    }
                }
            }
            // The date comes from the member alone: a wrapped channel member's own, then a channel or group member's, else 0.
            val date = context.tgMutableClassDefBy(JOIN_DATES).methods.single { it.origName == "participantDate" }.controlBody()
            assertEquals(listOf(Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.MOVE_OBJECT, Opcode.CHECK_CAST, Opcode.IGET_OBJECT, Opcode.IF_EQZ,
                Opcode.IGET, Opcode.IF_EQZ, Opcode.RETURN, Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.IGET, Opcode.RETURN,
                Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.IGET, Opcode.RETURN, Opcode.CONST_4, Opcode.RETURN), date.map { it.opcode })
            assertEquals(listOf("$JD_WRAPPED_PARTICIPANT->channelParticipant:$JD_CHANNEL_PARTICIPANT", "$JD_CHANNEL_PARTICIPANT->date:I",
                "$JD_CHANNEL_PARTICIPANT->date:I", JD_MEMBER_DATE), listOf(date[4], date[6], date[12], date[17]).map { it.controlRef() })
            assertFalse(date.any { it.call() != null })
            // A wrapped channel member's own record, where a date kept from the saved list is found; anything else is null.
            val inner = context.tgMutableClassDefBy(JOIN_DATES).methods.single { it.origName == "channelMember" }.controlBody()
            assertEquals(listOf(Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.IGET_OBJECT, Opcode.RETURN_OBJECT,
                Opcode.CONST_4, Opcode.RETURN_OBJECT), inner.map { it.opcode })
            assertEquals("$JD_WRAPPED_PARTICIPANT->channelParticipant:$JD_CHANNEL_PARTICIPANT", inner[3].controlRef())
            assertEquals("${build.name}: every other list, row and host method keeps its code", untouched, hostState(build, context, hooked))
            flags(context, ID_FLAGS + "specialContacts" + "localNames" + "profileNamePress", true)
        }
    }

    @Test fun `profile IDs go in without member join dates when a member list or row changed`() {
        val mutations: List<Pair<String, (BytecodePatchContext, MemberJoinDatesPlan) -> Unit>> = listOf(
            "a second Members page" to { c, p -> duplicate(c, p.binders.first()) },
            "the profile's lists read another member field" to { _, p -> p.binders.drop(1).forEach { m -> val body = m.controlBody()
                body.indices.filter { body[it].controlRef() == JD_MEMBER_USER }.forEach { at -> val r = body[at].namedRegisters()
                    m.replaceInstruction(at, "iget-wide v${r[0]}, v${r[1]}, $JD_CHAT_PARTICIPANT->inviter_id:J") } } },
            "a row's online text gone" to { _, p -> val cell = p.cells.last(); val body = cell.controlBody()
                val at = body.indexOfFirst { it.loadsInt() && it.controlRef() == JD_ONLINE }
                cell.replaceInstruction(at, "const v${body[at].namedRegisters().single()}, 0x0") },
            // Then where the time it saved a member goes can't be told. Web and Play lose the write over the member's
            // date; Plus Messenger, which never wrote it, reads that time for the member it just read back.
            "the saved member list reads the time it saved a member without writing it" to { c, p -> val loader = p.loader
                if (loader != null) {
                    val body = loader.controlBody()
                    loader.replaceInstruction(body.indexOfFirst { it.opcode == Opcode.IPUT && it.controlRef() == JD_CHANNEL_DATE }, "nop")
                } else {
                    val reader = savedReader(c); val body = reader.controlBody()
                    val member = body.indexOfFirst { it.call()?.let { m -> m.definingClass == JD_CHANNEL_PARTICIPANT && m.name == "TLdeserialize" } == true }
                    val read = (member until body.size).first { body[it].controlRef() == JD_CURSOR_INT }
                    reader.addInstruction(read, "const/4 v${body[read].namedRegisters()[1]}, 0x3")
                } },
        )
        for (build in Fixtures.declaredBuilds()) for ((name, change) in mutations) {
            val c = context(build)
            val plan = c.resolveMemberJoinDates().first!!
            change(c, plan)
            val stock = plan.methods.associate { key(it) to it.state() }
            val warnings = idWarnings { showLocalIdsPatch.execute(c) }
            assertEquals("${build.name} $name: $warnings", 1, warnings.size)
            assertTrue("${build.name} $name: $warnings", "without member join dates" in warnings.single())
            assertEquals("${build.name} $name: every member list and row keeps its code", stock, plan.methods.associate { key(it) to it.state() })
            val date = c.tgMutableClassDefBy(JOIN_DATES).methods.single { it.origName == "participantDate" }.controlBody()
            assertEquals("${build.name} $name: the stub keeps answering 0", listOf(Opcode.CONST_4, Opcode.RETURN), date.map { it.opcode })
            val inner = c.tgMutableClassDefBy(JOIN_DATES).methods.single { it.origName == "channelMember" }.controlBody()
            assertEquals("${build.name} $name: the stub keeps answering null", listOf(Opcode.CONST_4, Opcode.RETURN_OBJECT), inner.map { it.opcode })
            flags(c, ID_FLAGS - "memberJoinDates" + "specialContacts" + "localNames" + "profileNamePress", true)
            flags(c, listOf("memberJoinDates"), false)
        }
    }

    @Test fun `a forward's header and its compact header pass through the date hook and nothing else changes`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val local = context.resolveLocalIds().method
            val special = context.resolveSpecialContacts().first!!
            val joinDates = context.resolveMemberJoinDates().first!!
            val (found, missing) = context.resolveForwardDates()
            assertNull("${build.name}: $missing", missing)
            val plan = found!!
            assertEquals("${build.name}: one class draws both", plan.line.definingClass, plan.compact.definingClass)
            val stock = plan.methods.associate { key(it) to ImmutableMethod.of(it) }
            val sites = plan.methods.associate { key(it) to plan.sites(it) }
            val hooked = setOf(local, special.putUser, special.updates) + joinDates.methods + plan.methods + context.resolveLocalNames().first!!.methods + context.resolveMediaSizes().first!!.methods +
                context.resolveForwardCounts().first!!.method +
                context.resolveProfileNamePress(context.resolveLocalIds()).first!!.method + context.resolvePackCreator(context.resolveLocalIds()).first!!.methods
            val untouched = hostState(build, context, hooked)
            assertEquals(emptyList<String>(), idWarnings { showLocalIdsPatch.execute(context) })

            // The line: the message is kept where "Forwarded from" is loaded, and the text it answers goes through the hook.
            val lineCase = "${build.name}: ${key(plan.line)}"
            val lineStock = stock.getValue(key(plan.line))
            val before = lineStock.controlBody()
            val (load, returned) = sites.getValue(key(plan.line))
            assertStockAt(lineCase, lineStock, plan.line, mapOf(load to 1, returned to 2))
            assertTrue(lineCase, before[load].loadsInt() && before[load].controlRef() == FD_FORWARDED_FROM)
            assertTrue(lineCase, before.any { it.opcode == Opcode.CONST_STRING &&
                ((it as ReferenceInstruction).reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference)?.string == "PsaMessage_" })
            assertEquals(lineCase, listOf(Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT), listOf(before[returned - 1].opcode, before[returned].opcode))
            val after = plan.line.controlBody()
            val kept = after[load].namedRegisters()
            assertEquals(lineCase, Opcode.MOVE_OBJECT, after[load].opcode)
            // The message is the cell's one parameter after itself.
            assertEquals(lineCase, plan.line.implementation!!.registerCount - 1, kept[1])
            assertTrue(lineCase, kept[0] < plan.line.implementation!!.registerCount - 2)
            val text = before[returned].namedRegisters()
            assertEquals(lineCase, FD_HEADER_HOOK, after[returned + 1].controlRef())
            assertEquals(lineCase, listOf(kept[0]) + text, after[returned + 1].namedRegisters())
            assertEquals(lineCase, Opcode.MOVE_RESULT_OBJECT, after[returned + 2].opcode)
            assertEquals(lineCase, text, after[returned + 2].namedRegisters())
            // Nothing between the two writes the kept register.
            assertTrue(lineCase, (load + 1..returned).none { after[it].opcode.setsRegister() && after[it].namedRegisters().first() == kept[0] })

            // The compact header: the row's empty text slot takes the date before the row is set.
            val compactCase = "${build.name}: ${key(plan.compact)}"
            val compactStock = stock.getValue(key(plan.compact))
            val row = sites.getValue(key(plan.compact)).single()
            assertStockAt(compactCase, compactStock, plan.compact, mapOf(row to 2))
            val compactBefore = compactStock.controlBody()
            val label = compactBefore.indexOfFirst { it.loadsInt() && it.controlRef() == FD_FORWARDED_FROM }
            assertTrue(compactCase, label in 0 until row)
            val arguments = compactBefore[row].namedRegisters()
            assertEquals(compactCase, compactBefore[label + 2].namedRegisters(), listOf(arguments[1]))
            // Telegram hands the row no text for a forward.
            val nothing = (row - 1 downTo label).first { compactBefore[it].opcode.setsRegister() && compactBefore[it].namedRegisters().first() == arguments[5] }
            assertEquals(compactCase, Opcode.CONST_4, compactBefore[nothing].opcode)
            assertEquals(compactCase, 0L, (compactBefore[nothing] as WideLiteralInstruction).wideLiteral)
            val compactAfter = plan.compact.controlBody()
            assertEquals(compactCase, FD_COMPACT_HOOK, compactAfter[row].controlRef())
            assertEquals(compactCase, Opcode.MOVE_RESULT_OBJECT, compactAfter[row + 1].opcode)
            assertEquals(compactCase, listOf(arguments[5]), compactAfter[row + 1].namedRegisters())
            val message = compactAfter[row].namedRegisters().first()
            // The compact header copies its message parameter first thing, and the hook reads that copy.
            val copied = compactBefore.indexOfFirst { it.opcode == Opcode.MOVE_OBJECT_FROM16 && it.namedRegisters() ==
                listOf(message, plan.compact.implementation!!.registerCount - 1) }
            assertTrue(compactCase, copied in 0 until label)

            // The date comes from the message's forward header, else 0.
            val date = context.tgMutableClassDefBy(FORWARD_DATES).methods.single { it.origName == "sentAt" }.controlBody()
            assertEquals(listOf(Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.IGET_OBJECT, Opcode.IF_EQZ, Opcode.IGET_OBJECT,
                Opcode.IF_EQZ, Opcode.IGET, Opcode.RETURN, Opcode.CONST_4, Opcode.RETURN), date.map { it.opcode })
            assertEquals(listOf("$FD_MESSAGE->messageOwner:$FD_TL_MESSAGE", "$FD_TL_MESSAGE->fwd_from:$FD_FWD_HEADER", "$FD_FWD_HEADER->date:I"),
                listOf(date[3], date[5], date[7]).map { it.controlRef() })
            assertFalse(date.any { it.call() != null })
            assertEquals("${build.name}: every other host method keeps its code", untouched, hostState(build, context, hooked))
            flags(context, ID_FLAGS + "specialContacts" + "localNames" + "profileNamePress", true)
        }
    }

    @Test fun `a channel post's view count passes through the forward count hook before the cell keeps it`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val local = context.resolveLocalIds().method
            val special = context.resolveSpecialContacts().first!!
            val (found, missing) = context.resolveForwardCounts()
            assertNull("${build.name}: $missing", missing)
            val plan = found!!
            val case = "${build.name}: ${key(plan.method)}"
            val stock = ImmutableMethod.of(plan.method)
            val hooked = setOf(local, special.putUser, special.updates, plan.method) + context.resolveMemberJoinDates().first!!.methods +
                context.resolveForwardDates().first!!.methods + context.resolveLocalNames().first!!.methods + context.resolveMediaSizes().first!!.methods +
                context.resolveProfileNamePress(context.resolveLocalIds()).first!!.method + context.resolvePackCreator(context.resolveLocalIds()).first!!.methods
            val untouched = hostState(build, context, hooked)
            assertEquals(emptyList<String>(), idWarnings { showLocalIdsPatch.execute(context) })

            // Stock: the views are read off the message's TLRPC message, written as a short number and kept on the cell as text.
            val before = stock.controlBody()
            assertEquals(case, listOf(FD_MESSAGE), plan.method.origParameterTypes)
            val read = before.indexOfFirst { it.opcode == Opcode.IGET && it.controlRef() == FC_VIEWS }
            // The TLRPC message the views come from is the last one loaded into that register before the read, off the hooked message.
            val owner = (read - 1 downTo 0).first { before[it].opcode.setsRegister() && before[it].namedRegisters().first() == before[read].namedRegisters()[1] }
            assertEquals(case, FC_MESSAGE_OWNER, before[owner].controlRef())
            assertEquals(case, plan.message, before[owner].namedRegisters()[1])
            assertTrue(case, (read until plan.at).any { before[it].call()?.isShortNumber() == true })
            assertEquals(case, Opcode.IPUT_OBJECT, before[plan.at].opcode)
            assertEquals(case, plan.text, before[plan.at].namedRegisters()[0])
            assertEquals(case, "Ljava/lang/String;", before[plan.at].controlField()!!.type)
            assertEquals(case, plan.method.definingClass, before[plan.at].controlField()!!.definingClass)
            assertTrue(case, (owner + 1 until plan.at).none { before[it].opcode.setsRegister() && before[it].namedRegisters().first() == plan.message })

            // Patched: the hook takes the message and the text and answers the text the cell keeps; nothing else moves.
            assertStockAt(case, stock, plan.method, mapOf(plan.at to 2))
            val after = plan.method.controlBody()
            assertEquals(case, FC_VIEWS_HOOK, after[plan.at].controlRef())
            assertEquals(case, listOf(plan.message, plan.text), after[plan.at].namedRegisters())
            assertEquals(case, Opcode.MOVE_RESULT_OBJECT, after[plan.at + 1].opcode)
            assertEquals(case, listOf(plan.text), after[plan.at + 1].namedRegisters())
            assertEquals(case, Opcode.IPUT_OBJECT, after[plan.at + 2].opcode)

            // The count is the post's own, else 0, and it's written by the formatter the views use.
            val forwards = context.tgMutableClassDefBy(FORWARD_COUNTS).methods.single { it.origName == "forwards" }.controlBody()
            assertEquals(listOf(Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.IGET_OBJECT, Opcode.IF_EQZ, Opcode.IGET,
                Opcode.RETURN, Opcode.CONST_4, Opcode.RETURN), forwards.map { it.opcode })
            assertEquals(listOf(FC_MESSAGE_OWNER, FC_FORWARDS), listOf(forwards[3], forwards[5]).map { it.controlRef() })
            val count = context.tgMutableClassDefBy(FORWARD_COUNTS).methods.single { it.origName == "shortCount" }.controlBody()
            assertEquals(listOf(Opcode.CONST_4, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT), count.map { it.opcode })
            assertTrue(case, count[1].call()!!.isShortNumber())
            val types = count[1].call()!!.parameterTypes.map { it.toString() }
            // The count goes where the int is and null where the array is, whichever order this build takes them in.
            assertEquals(case, types.indexOf("I"), count[1].namedRegisters().indexOf(1))
            assertEquals(case, types.indexOf("[I"), count[1].namedRegisters().indexOf(0))
            assertEquals("${build.name}: every other host method keeps its code", untouched, hostState(build, context, hooked))
            flags(context, ID_FLAGS + "specialContacts" + "localNames" + "profileNamePress", true)
        }
    }

    @Test fun `profile IDs go in without forward dates when a Forwarded from site changed`() {
        val mutations: List<Pair<String, (BytecodePatchContext, ForwardDatesPlan) -> Unit>> = listOf(
            "a second Forwarded from line" to { c, p -> duplicate(c, p.line) },
            "a second compact header" to { c, p -> duplicate(c, p.compact) },
            "the line has no local left to keep the message in" to { _, p ->
                // Reading every local right after the label leaves none free until the line answers. Its locals are
                // the registers below this and the one message parameter.
                val load = p.line.controlBody().indexOfFirst { it.loadsInt() && it.controlRef() == FD_FORWARDED_FROM }
                for (register in 0 until p.line.implementation!!.registerCount - 2)
                    p.line.addInstruction(load + 1, "invoke-static {v$register}, Ljava/util/Objects;->hashCode(Ljava/lang/Object;)I")
            },
            "the compact row takes another label" to { _, p -> val body = p.compact.controlBody()
                val label = body.indexOfFirst { it.loadsInt() && it.controlRef() == FD_FORWARDED_FROM }
                val named = body[label + 2].namedRegisters().single()
                p.compact.replaceInstruction(label + 2, "move-result-object v${named + 1}") },
        )
        for (build in Fixtures.declaredBuilds()) for ((name, change) in mutations) {
            val c = context(build)
            val plan = c.resolveForwardDates().first!!
            change(c, plan)
            val stock = plan.methods.associate { key(it) to it.state() }
            val warnings = idWarnings { showLocalIdsPatch.execute(c) }
            assertEquals("${build.name} $name: $warnings", 1, warnings.size)
            assertTrue("${build.name} $name: $warnings", "without forward dates" in warnings.single())
            assertEquals("${build.name} $name: both sites keep their code", stock, plan.methods.associate { key(it) to it.state() })
            val date = c.tgMutableClassDefBy(FORWARD_DATES).methods.single { it.origName == "sentAt" }.controlBody()
            assertEquals("${build.name} $name: the stub keeps answering 0", listOf(Opcode.CONST_4, Opcode.RETURN), date.map { it.opcode })
            flags(c, ID_FLAGS - "forwardDates" + "specialContacts" + "localNames" + "profileNamePress", true)
            flags(c, listOf("forwardDates"), false)
        }
    }

    @Test fun `profile IDs go in without file sizes on media when the label on a picture changed`() {
        for (build in Fixtures.declaredBuilds()) {
            val c = context(build)
            val plan = c.resolveMediaSizes().first!!
            plan.overlays.replaceInstruction(plan.labelled - 1, "nop")
            val stock = plan.methods.associate { key(it) to it.state() }
            val warnings = idWarnings { showLocalIdsPatch.execute(c) }
            assertEquals("${build.name}: $warnings", 1, warnings.size)
            assertTrue("${build.name}: $warnings", "goes on without file sizes on media" in warnings.single())
            assertEquals("${build.name}: the cell keeps its code", stock, plan.methods.associate { key(it) to it.state() })
            flags(c, ID_FLAGS - "mediaSizes" + "specialContacts" + "localNames" + "profileNamePress", true)
            flags(c, listOf("mediaSizes"), false)
        }
    }

    /** Hide Premium, gifts and Stars asks before the profile's Send Gram, in the same menu builder. */
    @Test fun `profile IDs and the profile Send Gram hook share the menu builder in either order`() {
        for (build in Fixtures.declaredBuilds()) for (commerceFirst in listOf(true, false)) {
            val context = context(build)
            val builder = context.resolveLocalIds().method
            val stock = ImmutableMethod.of(builder).controlBody()
            for (patch in if (commerceFirst) listOf(hideCommercePatch, showLocalIdsPatch) else listOf(showLocalIdsPatch, hideCommercePatch)) {
                val warnings = idWarnings { patch.execute(context) }
                // Only the profile's classes are loaded, so Hide commerce reports its other places missing.
                if (patch == showLocalIdsPatch) assertEquals(emptyList<String>(), warnings)
                else assertTrue("${build.name}: $warnings", warnings.none { "commerceProfileSendGram" in it })
            }
            val after = builder.controlBody()
            // Hide commerce also asks before each Send a Gift item, which the same builder adds.
            assertEquals("${build.name}: both hooks, the gift item checks and nothing else", stock.size + 11, after.size)
            assertEquals(1, after.count { it.controlRef() == "$COMMERCE->showProfileSendGram(Z)Z" })
            assertEquals(2, after.count { it.controlRef() == "$COMMERCE->profileGiftMenuBlocked(I)Z" })
            assertEquals(1, after.count { it.controlRef() == "$LOCAL_IDS->addToProfile(Landroid/view/View;JJ)V" })
            assertEquals("${build.name}: the stock visibility refresh still ends the builder", stock.takeLast(3).map { it.opcode },
                after.takeLast(3).map { it.opcode })
            flags(context, ID_FLAGS + "specialContacts" + "localNames" + "commerceProfileSendGram" + "profileNamePress", true)
        }
    }

    /**
     * Lock picked chats puts its profile gate at the start of the onFragmentCreate the IDs are read from. Play opens
     * that method with a copy of this the IDs are bound through, and the gate goes in front of it, so the copy has to
     * be found past the gate whichever patch runs first.
     */
    @Test fun `profile IDs and the chat lock's profile gate share the profile's start in either order`() {
        for (build in Fixtures.declaredBuilds()) for (gateFirst in listOf(true, false)) {
            val context = context(build)
            val start = context.tgMutableClassDefBy(PROFILE).methods.single { it.origName == "onFragmentCreate" }
            val stock = start.controlBody().map { listOf(it.opcode, it.namedRegisters(), it.origRef()) }
            if (gateFirst) insertChatGate(start, CHAT_LOCK_PROFILE)
            val warnings = idWarnings { showLocalIdsPatch.execute(context) }
            assertEquals("${build.name} gate first $gateFirst", emptyList<String>(), warnings)
            if (!gateFirst) insertChatGate(start, CHAT_LOCK_PROFILE)
            val after = start.controlBody()
            assertEquals("${build.name}: the gate asks first", CHAT_LOCK_PROFILE, after[0].controlRef())
            assertEquals("${build.name}: the stock start after the gate", stock, after.drop(5).map { listOf(it.opcode, it.namedRegisters(), it.origRef()) })
            val builder = context.tgMutableClassDefBy(PROFILE).methods.flatMap { it.controlBody() }
            assertEquals(1, builder.count { it.controlRef() == "$LOCAL_IDS->addToProfile(Landroid/view/View;JJ)V" })
            flags(context, ID_FLAGS + "specialContacts" + "localNames" + "profileNamePress", true)
        }
    }

    @Test fun `changed editor and reaction geometry refuse without any normal or exceptional path mutation`() {
        for (build in Fixtures.declaredBuilds()) {
            val paste: List<Pair<String, (BytecodePatchContext) -> Unit>> = listOf(
                "missing HTML converter" to { c -> val site = c.resolveNormalPaste().first(); site.method.replaceInstruction(site.method.controlBody().indexOfFirst { it.call()?.origName == "getHtmlText" }, "nop") },
                "paste action moved" to { c -> c.resolveNormalPaste().first().method.replaceInstruction(0, "const v0, 0x1020031") },
                "copy dispatch removed" to { c -> val site = c.resolveNormalPaste().last(); val at = site.method.controlBody().indexOfFirst { (it as? WideLiteralInstruction)?.wideLiteral == 0x1020021L }; site.method.replaceInstruction(at, "nop") },
                "stock superclass fallback removed" to { c -> val site = c.resolveNormalPaste().last(); site.method.replaceInstruction(site.method.controlBody().size - 3, "nop") },
                "private editor action" to { c -> makePrivate(c.resolveNormalPaste().last().method) },
                "duplicate editor" to { c -> duplicateCandidate(c, c.resolveNormalPaste().first().method) },
            )
            for ((name, change) in paste) { val c = context(build); change(c); refused(build, name, c) { useNormalPastePatch.execute(c) } }
            val reactions: List<Pair<String, (BytecodePatchContext) -> Unit>> = listOf(
                "missing reaction choice" to { c -> val site = c.resolveDoubleTapReactions().last(); site.method.replaceInstruction(site.method.controlBody().indexOfFirst { it.controlRef() == DOUBLE_TAP_CHOICE }, "nop") },
                "reaction sink removed" to { c -> val site = c.resolveDoubleTapReactions().first(); site.method.replaceInstruction(site.method.controlBody().indexOfFirst { it.call()?.origParameterTypes?.take(2) == listOf("Landroid/view/View;", "Lorg/telegram/messenger/MessageObject;") }, "nop") },
                "private chat gesture" to { c -> makePrivate(c.resolveDoubleTapReactions().first().method) },
                "duplicate preview gesture" to { c -> duplicateCandidate(c, c.resolveDoubleTapReactions().last().method) },
                "missing eligibility contract" to { c -> val m = c.resolveDoubleTapReactions().first().method; val owner = c.tgMutableClassDefBy(m.definingClass); val iface = c.tgMutableClassDefBy(owner.interfaces.single()); iface.methods.removeAll { it.controlShape(listOf("Landroid/view/View;"), "Z") } },
                "native double-tap dispatch removed" to { c -> val s = c.resolveDoubleTapReactions().first(); val d = s.dispatcher!!; d.replaceInstruction(d.controlBody().indexOfFirst { it.call()?.origName == s.method.origName }, "nop") },
                "native gesture coordinates removed" to { c -> val d = c.resolveDoubleTapReactions().first().dispatcher!!; d.replaceInstruction(d.controlBody().indexOfFirst { it.controlRef() == "Landroid/view/MotionEvent;->getX()F" }, "nop") },
                "shared explicit reaction caller" to { c -> duplicate(c, c.resolveDoubleTapReactions().first().dispatcher!!, "explicitReactionFromMenu") },
            )
            for ((name, change) in reactions) { val c = context(build); change(c); refused(build, name, c) { disableDoubleTapReactionsPatch.execute(c) } }
        }
    }

    @Test fun `changed local ID binding menu access and register lifetime refuse before either bridge`() {
        for (build in Fixtures.declaredBuilds()) {
            val mutations: List<Pair<String, (BytecodePatchContext, LocalIdsPlan) -> Unit>> = listOf(
                "user argument renamed" to { c, _ -> val init = c.tgMutableClassDefBy(PROFILE).methods.single { it.origName == "onFragmentCreate" }; init.replaceInstruction(init.controlBody().indexOfFirst { it.controlString() == "user_id" }, "const-string v1, \"access_hash\"") },
                "local ID read removed" to { c, _ -> val init = c.tgMutableClassDefBy(PROFILE).methods.single { it.origName == "onFragmentCreate" }; init.replaceInstruction(init.controlBody().indexOfFirst { it.call()?.origName == "getLong" }, "nop") },
                // 13.4.6's Play build reads the arguments through an entry copy of this; the others through this.
                "overwritten ID receiver" to { c, _ -> val init = c.tgMutableClassDefBy(PROFILE).methods.single { it.origName == "onFragmentCreate" }; val body = init.controlBody(); val read = body.indexOfFirst { it.controlString() == "user_id" } - 1; init.addInstruction(read, "const/16 v${body[read].namedRegisters()[1]}, 0x0") },
                "static user ID field" to { c, p -> val f = c.tgMutableClassDefBy(PROFILE).fields.single { it.origName == p.user.origName }; f.accessFlags = f.accessFlags or AccessFlags.STATIC.value },
                "static menu field" to { c, p -> val f = c.tgMutableClassDefBy(PROFILE).fields.single { it.origName == p.menu.origName }; f.accessFlags = f.accessFlags or AccessFlags.STATIC.value },
                // The menu store right after the maker's result (13.2 makes the item through a menu helper).
                "different profile receiver" to { c, p -> val view = c.tgMutableClassDefBy(PROFILE).methods.single { it.origName == "createView" }; val body = view.controlBody(); val at = body.indices.first { body[it].opcode == Opcode.IPUT_OBJECT && body[it].controlField()?.toString() == p.menu.toString() && body[it - 1].opcode == Opcode.MOVE_RESULT_OBJECT }; val store = body[at]; view.replaceInstruction(at, "iput-object v${store.namedRegisters()[0]}, v0, ${store.controlRef()}") },
                "overwritten profile receiver alias" to { c, _ -> val view = c.tgMutableClassDefBy(PROFILE).methods.single { it.origName == "createView" }; view.replaceInstruction(3, "const/4 v1, 0x0") },
                // 13.2 declares the row factory, its row builder and the dismissal on the menu item's base class.
                "private native submenu factory" to { c, p -> makePrivate(c.tgMutableClassDefBy(p.addRow.definingClass).methods.single { it.toString() == p.addRow.toString() }) },
                "native submenu text operand changed" to { c, p -> val factory = c.tgMutableClassDefBy(p.addRow.definingClass).methods.single { it.toString() == p.addRow.toString() }; factory.replaceInstruction(7, "move-object v4, p0") },
                "native row builder requests transport" to { c, p -> val factory = c.tgMutableClassDefBy(p.addRow.definingClass).methods.single { it.toString() == p.addRow.toString() }; val core = factory.controlBody()[8].call()!!; c.tgMutableClassDefBy(core.definingClass).methods.single { it.toString() == core.toString() }.replaceInstruction(0, "invoke-static {}, Lorg/telegram/tgnet/ConnectionsManager;->getInstance(I)Lorg/telegram/tgnet/ConnectionsManager;") },
                "private menu owner" to { c, p -> val cls = c.tgMutableClassDefBy(p.menu.type); cls.accessFlags = cls.accessFlags and AccessFlags.PUBLIC.value.inv() },
                "missing dismiss bridge target" to { c, p -> c.tgMutableClassDefBy(p.dismiss.definingClass).methods.removeAll { it.toString() == p.dismiss.toString() } },
                // The popup read: first in 13.1, after the submenu overlay's early return in 13.2.
                "dismiss receiver changed" to { c, p -> val dismiss = c.tgMutableClassDefBy(p.dismiss.definingClass).methods.single { it.toString() == p.dismiss.toString() }; val at = dismiss.controlBody().indexOfFirst { it.opcode == Opcode.IGET_OBJECT }; dismiss.replaceInstruction(at, "iget-object v0, v0, " + dismiss.controlBody()[at].controlRef()) },
                "duplicate native menu builder" to { c, p -> duplicate(c, p.method) },
                "stock visibility refresh removed" to { _, p -> p.method.replaceInstruction(p.index + 1, "nop") },
                "entry profile receiver overwritten" to { _, p -> val self = p.method.implementation!!.registerCount - 2; p.method.replaceInstruction(0, "const/16 v$self, 0x0") },
                "locals live at insertion" to { _, p -> p.method.replaceInstruction(p.index, "invoke-static/range {v0 .. v15}, Lfixture/LocalIdLifetime;->consume(IIIIIIIIIIIIIIII)V") },
                "new exceptional lifetime at visibility refresh" to { c, p ->
                    val method = p.method
                    val body = method.controlBody()
                    val start = body.take(p.index).sumOf { it.codeUnits }
                    val implementation = ImmutableMethodImplementation(method.implementation!!.registerCount, body,
                        listOf(ImmutableTryBlock(start, body[p.index].codeUnits + body[p.index + 1].codeUnits,
                            listOf(ImmutableExceptionHandler("Ljava/lang/Exception;", 0)))), emptyList())
                    c.tgMutableClassDefBy(PROFILE).methods.remove(method)
                    c.tgMutableClassDefBy(PROFILE).methods.add(ImmutableMethod(method.definingClass, method.name, method.parameters,
                        method.returnType, method.accessFlags, method.annotations, method.hiddenApiRestrictions, implementation).toMutable())
                },
                // 13.2 inlines R, so there the icon is an id the build has to carry; the loop puts it back.
                "inaccessible copy icon" to { c, _ -> val names = TelegramNames.of(c)
                    if (names.isIdentity) { val f = c.tgMutableClassDefBy("Lorg/telegram/messenger/R\$drawable;").fields.single { it.origName == "msg_copy" }; f.accessFlags = f.accessFlags and AccessFlags.PUBLIC.value.inv() }
                    else assertNotNull(names.resourceIds.remove(COPY_ICON)) },
            )
            for ((name, change) in mutations) {
                val c = context(build)
                val names = TelegramNames.of(c)
                val icon = names.resourceId("drawable", "msg_copy")
                try {
                    change(c, c.resolveLocalIds()); refused(build, name, c) { showLocalIdsPatch.execute(c) }
                } finally {
                    if (icon != null) names.resourceIds[COPY_ICON] = icon
                }
            }
        }
    }

    @Test fun `missing flags and inaccessible runtime entry points refuse each family atomically`() {
        val entries = listOf(Triple(NORMAL_PASTE, listOf("contextMenuAction"), PASTE_FLAGS),
            Triple(LOCAL_IDS, listOf("addToProfile", "nativeAddRow", "nativeDismiss"), ID_FLAGS),
            Triple(DOUBLE_TAP_REACTIONS, listOf("stopReaction"), REACTION_FLAGS))
        for (build in Fixtures.declaredBuilds()) for ((runtime, names, flags) in entries) {
            fun execute(c: BytecodePatchContext) = when (runtime) {
                NORMAL_PASTE -> useNormalPastePatch.execute(c)
                LOCAL_IDS -> showLocalIdsPatch.execute(c)
                else -> disableDoubleTapReactionsPatch.execute(c)
            }
            val absent = PatchContexts.of(ExtensionDex.classes().filter { it.origType != runtime } + hosts(build))
            refused(build, "absent $runtime runtime", absent) { execute(absent) }
            for (name in names) for (mutation in 0..7) {
                val c = context(build)
                val cls = c.tgMutableClassDefBy(runtime)
                val method = cls.methods.single { it.origName == name }
                when (mutation) {
                    0 -> cls.methods.remove(method)
                    1 -> makePrivate(method)
                    2 -> method.accessFlags = method.accessFlags and AccessFlags.STATIC.value.inv()
                    3 -> method.accessFlags = method.accessFlags or AccessFlags.NATIVE.value
                    4 -> cls.accessFlags = cls.accessFlags and AccessFlags.PUBLIC.value.inv()
                    6 -> method.accessFlags = method.accessFlags or AccessFlags.ABSTRACT.value
                    5, 7 -> { cls.methods.remove(method); cls.methods.add(ImmutableMethod(method.definingClass, method.name, method.parameters,
                        method.returnType, method.accessFlags, method.annotations, method.hiddenApiRestrictions,
                        ImmutableMethodImplementation(if (mutation == 7) 0 else method.implementation!!.registerCount,
                            if (mutation == 5) emptyList() else method.controlBody(), emptyList(), emptyList())).toMutable()) }
                }
                refused(build, "$runtime $name mutation $mutation", c) { execute(c) }
            }
            for (flag in flags) {
                val c = context(build)
                c.tgMutableClassDefBy(SETTINGS_STATUS).methods.removeAll { it.origName == flag }
                refused(build, "missing $flag", c) { execute(c) }
            }
        }
    }

    private fun refused(build: File, case: String, c: BytecodePatchContext, execute: () -> Unit) {
        val before = completeState(build, c)
        assertThrows("${build.name}: $case", PatchException::class.java) { execute() }
        assertEquals("${build.name}: $case preserves methods, operands, registers, normal paths, handlers and build facts", before, completeState(build, c))
    }

    /** What the patch warned about. These classes leave out what draws a picture, so Hide profile picture's own line is dropped. */
    private fun idWarnings(execute: () -> Unit) = PatchLogCapture.warnings(execute).filterNot { it.endsWith("without $HIDE_PROFILE_PICTURE.") }

    private fun context(build: File) = PatchContexts.of(ExtensionDex.classes() + hosts(build))
    private fun completeState(build: File, c: BytecodePatchContext) = (hosts(build).map { it.type } +
        listOf(NORMAL_PASTE, LOCAL_IDS, DOUBLE_TAP_REACTIONS, SETTINGS_STATUS)).filter { c.tgClassDefByOrNull(it) != null }
        .associateWith { c.tgMutableClassDefBy(it).state() }
    private fun hostState(build: File, c: BytecodePatchContext, except: Set<Method>) = hosts(build).flatMap { c.tgMutableClassDefBy(it.type).methods }
        .filter { it !in except }.associate { key(it) to stateDigest(it.state()) }

    private fun hosts(build: File): List<ClassDef> {
        val identity = FixtureDex.inputIdentity(build)
        return HOSTS[identity]?.get() ?: loadHosts(build).also {
            check(FixtureDex.inputIdentity(build) == identity) { "${build.name} changed while reading local controls" }
            if (HOSTS.size >= 2) HOSTS.clear()
            HOSTS[identity] = SoftReference(it)
        }
    }

    private fun loadHosts(build: File): List<ClassDef> {
        val result = FixtureDex.classesWhere(build, { true }) { method ->
            method.origDefiningClass == PROFILE || method.origName == "onTextContextMenuItem" || method.origName == "onDoubleTap" ||
                method.controlBody().let { body -> body.any { it.controlRef() == DOUBLE_TAP_CHOICE } || joinDateHost(body) || body.any { it.controlString() == MS_LABEL_PAINT } ||
                    body.any { it.loadsInt() && it.controlRef() == FD_FORWARDED_FROM } }
        }.associateByTo(linkedMapOf()) { it.type }
        val profile = result.getValue(PROFILE)
        // The menu is identified by its overflow icon/store, rather than any obfuscated name.
        val create = profile.methods.single { it.origName == "createView" }.controlBody()
        val icon = create.indexOfFirst { it.controlRef() == OVERFLOW_ICON }
        // The store sits five after the icon in 13.1 and four in 13.4.
        val boundMenu = if (icon >= 0) (icon + 4..icon + 5).first { create[it].opcode == Opcode.IPUT_OBJECT }.let { create[it].controlField()!!.type } else {
            // 13.2 adds the overflow item through a helper of the menu that loads the icon itself.
            val calls = create.indices.filter { at -> create[at].opcode == Opcode.INVOKE_VIRTUAL &&
                create[at].call()?.parameterTypes?.isEmpty() == true && create.getOrNull(at + 2)?.opcode == Opcode.IPUT_OBJECT }
            val owners = FixtureDex.classes(build, calls.map { create[it].call()!!.definingClass }.toSet())
            val made = calls.single { at -> val call = create[at].call()!!
                owners[call.definingClass]?.methods?.any { it.name == call.name && it.parameterTypes.isEmpty() &&
                    it.controlBody().any { load -> load.controlRef() == OVERFLOW_ICON } } == true }
            result[create[made].call()!!.definingClass] = owners.getValue(create[made].call()!!.definingClass)
            create[made + 2].controlField()!!.type
        }
        for (host in messageBoxHosts(build) + counterHosts(build) + messageBarHosts(build)) result.putIfAbsent(host.type, host)
        // Use normal paste also reads the entities method Mention by ID hooks. LocaleController holds the
        // getString(int) wrapper whose forwarded call 13.2 inlined into the profile's Send Gram title.
        result.putAll(FixtureDex.classes(build, setOf(boundMenu, "Lorg/telegram/messenger/R\$drawable;", "Lorg/telegram/messenger/MediaDataController;",
            "Lorg/telegram/messenger/LocaleController;", LN_STORAGE, LN_CONTACTS, "Lorg/telegram/tgnet/ConnectionsManager;") + PROFILE_DC_TYPES + JD_TYPES + setOf(FD_MESSAGE, FD_TL_MESSAGE, FD_FWD_HEADER) + MS_TYPES +
            ADMIN_LIST_TYPES + setOf(PACK_TYPE, PACK_BASE, PACK_SET)))
        // Rename on this phone's mentions, with only the methods that make one: the rest of the chat
        // screen's classes would hand the other patches here places whose own classes this slice leaves out.
        for (host in mentionHosts(build)) result.putIfAbsent(host.type, ImmutableClassDef(host.type, host.accessFlags, host.superclass,
            host.interfaces, host.sourceFile, host.annotations, host.fields, host.methods.filter { mentionCalls(it).isNotEmpty() }))
        loadAncestors(build, result)
        // 13.2 declares the row factory on the menu item's superclass and takes the title as a CharSequence.
        val menuLine = generateSequence(result.getValue(boundMenu)) { menu -> menu.superclass?.let { result[it] } }.toList()
        val rows = menuLine.flatMap { it.methods }.filter { it.controlShape(listOf("I", "I", "Ljava/lang/String;"), it.returnType) ||
            it.controlShape(listOf("I", "I", "Ljava/lang/CharSequence;"), it.returnType) }
            .map { it.returnType }.filter { it.inTelegramPackage("Lorg/telegram/") }.toSet()
        result.putAll(FixtureDex.classes(build, rows))
        loadAncestors(build, result)
        for (host in packMenuHosts(build)) result.putIfAbsent(host.type, host)
        return result.values.map(ImmutableClassDef::of)
    }

    /** The two sheets that show a sticker or emoji pack and the listeners that open their menu, with only the methods Pack creator reads. */
    private fun packMenuHosts(build: File): List<ClassDef> {
        val sheets = FixtureDex.classesWhere(build, { true }) { it.buildsPackMenu() }.filter { it.packField() != null }
        val holders = sheets.map { it.type }.toSet()
        fun opens(method: Method) = method.controlBody().any { it.opcode == Opcode.IGET_OBJECT && it.controlField()?.definingClass in holders &&
            it.controlField()?.type?.inTelegramPackage("Lorg/telegram/ui/ActionBar/") == true }
        val openers = FixtureDex.classesWhere(build, { true }) { it.name == "onClick" && opens(it) }
        return (sheets + openers).distinctBy { it.type }.map { host -> ImmutableClassDef(host.type, host.accessFlags, host.superclass, host.interfaces,
            host.sourceFile, host.annotations, host.fields, host.methods.filter { it.buildsPackMenu() || opens(it) }) }
    }

    /** Member join dates' hosts: the Members page, the profile's member lists, the rows that write last seen and the saved list's reader. */
    private fun joinDateHost(body: List<Instruction>): Boolean {
        val refs = body.mapNotNullTo(HashSet()) { it.controlRef() }
        return (JD_KICKED_BY in refs && JD_MEMBER_DATE in refs) || (JD_USER_STATUS in refs && JD_ONLINE in refs) ||
            body.any { it.controlString() == JD_SAVED_MEMBERS } ||
            (JD_MEMBER_USER in refs && body.any { it.call()?.parameterTypes?.map { p -> p.toString() } == JD_ROLE_PARAMETERS })
    }

    /**
     * Plus Messenger's fixture. Its profile member list reads a member's user ID twice, and its saved
     * member list keeps each member's own join date, so that reader has no hook.
     */
    private fun plusMessenger(build: File) = build.name.startsWith("plus-")

    /** The saved member list's reader, found by its query the way the patch finds it. */
    private fun savedReader(c: BytecodePatchContext): MutableMethod {
        val found = mutableListOf<Method>()
        c.classDefForEach { cls -> if (!cls.type.startsWith("Lapp/hushtelegram/"))
            found += cls.methods.filter { m -> m.controlBody().any { it.controlString() == JD_SAVED_MEMBERS } } }
        val reader = found.single()
        return c.tgMutableClassDefBy(reader.definingClass).methods.single { it.toString() == reader.toString() }
    }

    private fun loadAncestors(build: File, result: MutableMap<String, ClassDef>) {
        while (true) {
            val ancestors = result.values.flatMap { listOfNotNull(it.superclass) + it.interfaces }.filter { it.inTelegramPackage("Lorg/telegram/") && it !in result }.toSet()
            if (ancestors.isEmpty()) break
            val found = FixtureDex.classes(build, ancestors)
            assertEquals("${build.name}: declared Telegram ancestor classes", ancestors, found.keys)
            result.putAll(found)
        }
    }

    private fun assertStock(case: String, old: Method, changed: Method, at: Int, extra: Int) {
        val before = old.controlBody()
        val after = changed.controlBody()
        assertEquals("$case: register count", old.implementation!!.registerCount, changed.implementation!!.registerCount)
        assertEquals(before.size + extra, after.size)
        val a = ControlFlow.of(old); val b = ControlFlow.of(changed)
        fun moved(index: Int) = if (index < at) index else index + extra
        fun target(index: Int) = if (index == at && at != 0) at else moved(index)
        for (i in before.indices) {
            assertEquals("$case: stock operand $i", before[i].operand(), after[moved(i)].operand())
            assertEquals("$case: stock normal path $i", a.normal[i].map(::target), b.normal[moved(i)])
            assertEquals("$case: stock exceptional path $i", a.exceptional[i].map(::moved), b.exceptional[moved(i)])
        }
    }
    /** [assertStock] for hooks at several places: [extras] says how many instructions go in front of each stock index. */
    private fun assertStockAt(case: String, old: Method, changed: Method, extras: Map<Int, Int>) {
        val before = old.controlBody()
        val after = changed.controlBody()
        assertEquals("$case: register count", old.implementation!!.registerCount, changed.implementation!!.registerCount)
        // A payload's alignment nop comes or goes with the hooks' size, so the code is compared without nops.
        val kept = before.indices.filter { before[it].opcode != Opcode.NOP }
        val real = after.indices.filter { after[it].opcode != Opcode.NOP }
        assertEquals("$case: size", kept.size + extras.values.sum(), real.size)
        val a = ControlFlow.of(old); val b = ControlFlow.of(changed)
        val rank = kept.withIndex().associate { (place, index) -> index to place }
        fun moved(index: Int) = real[rank.getValue(index) + extras.filterKeys { it <= index }.values.sum()]
        // A jump to a hooked instruction lands on its hook, which goes in under that instruction's label.
        fun target(index: Int) = moved(index) - (extras[index] ?: 0)
        fun code(next: List<Int>, body: List<Instruction>) = next.filter { body[it].opcode != Opcode.NOP }
        for (i in kept) {
            assertEquals("$case: stock operand $i", before[i].operand(), after[moved(i)].operand())
            assertEquals("$case: stock normal path $i", code(a.normal[i], before).map(::target), code(b.normal[moved(i)], after))
            assertEquals("$case: stock exceptional path $i", code(a.exceptional[i], before).map(::target), code(b.exceptional[moved(i)], after))
        }
    }
    private fun ClassDef.state() = listOf(accessFlags, superclass, interfaces.toList(), fields.map { listOf(it.name, it.type, it.accessFlags, it.initialValue) }, methods.map { key(it) to stateDigest(it.state()) })
    private fun Method.state(): List<Any?> {
        val body = controlBody(); val flow = if (body.isEmpty()) null else ControlFlow.of(this)
        return listOf(accessFlags, implementation?.registerCount, body.map { it.operand() }, body.map { listOf(it.codeUnits, (it as? OffsetInstruction)?.codeOffset) },
            flow?.normal?.toList(), flow?.exceptional?.toList(), implementation?.tryBlocks?.map { listOf(it.startCodeAddress, it.codeUnitCount, it.exceptionHandlers.map { h -> h.exceptionType to h.handlerCodeAddress }) })
    }
    private fun Instruction.operand() = listOf(opcode, namedRegisters(), origRef(),
        (this as? WideLiteralInstruction)?.wideLiteral, (this as? SwitchPayload)?.switchElements?.map { it.key })
    private fun key(m: Method) = "${m.definingClass}->${m.name}(${m.parameterTypes.joinToString("")})${m.returnType}"
    private fun duplicate(c: BytecodePatchContext, method: Method, name: String = method.name + "Duplicate") {
        c.tgMutableClassDefBy(method.definingClass).methods.add(ImmutableMethod(method.definingClass, name, method.parameters, method.returnType,
            method.accessFlags, method.annotations, method.hiddenApiRestrictions, method.implementation).toMutable())
    }
    private fun duplicateCandidate(c: BytecodePatchContext, source: Method) {
        val candidates = mutableListOf<MutableMethod>()
        c.classDefForEach { cls -> cls.methods.filter { it.origName == source.origName && it.controlShape(source.parameterTypes.map { p -> p.toString() }, source.returnType) &&
            it.origDefiningClass != source.origDefiningClass && it.controlBody().none { instruction -> instruction.controlRef() == DOUBLE_TAP_CHOICE || instruction.call()?.origName == "getHtmlText" } }
            .forEach { m -> candidates += c.tgMutableClassDefBy(cls.type).methods.single { it.toString() == m.toString() } } }
        val target = candidates.first()
        val owner = c.tgMutableClassDefBy(target.definingClass)
        owner.methods.remove(target)
        owner.methods.add(ImmutableMethod(target.definingClass, target.name, target.parameters, target.returnType,
            target.accessFlags, target.annotations, target.hiddenApiRestrictions, source.implementation).toMutable())
    }
    private fun makePrivate(m: MutableMethod) { m.accessFlags = m.accessFlags and AccessFlags.PUBLIC.value.inv() or AccessFlags.PRIVATE.value }
    private fun flags(c: BytecodePatchContext, names: List<String>, expected: Boolean) = names.forEach { name ->
        val body = c.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == name }.controlBody()
        assertEquals("$name", if (expected) 1L else 0L, (body.first() as WideLiteralInstruction).wideLiteral)
    }
    companion object {
        private val HOSTS = mutableMapOf<String, SoftReference<List<ClassDef>>>()
        private val PASTE_FLAGS = listOf("normalPaste", "composePlainPaste", "captionPlainPaste")
        private val ID_FLAGS = listOf("showLocalIds", "profileLocalIds", "registrationDate", "memberJoinDates", "forwardDates", "forwardCounts", "mediaSizes", "adminList", "packCreator")
        private val REACTION_FLAGS = listOf("disableDoubleTapReactions", "chatDoubleTapReaction", "previewDoubleTapReaction")
        private val REACTION_CHOICE_FLAGS = listOf("reactionRows", "reactionPicker", "reactionChats")
        private const val OVERFLOW_ICON = "Lorg/telegram/messenger/R\$drawable;->ic_ab_other:I"
        private const val COPY_ICON = "drawable/msg_copy"

        // These large native classes are shared only within this fixture suite. Retaining
        // both APK snapshots after it finishes starves subsequent fixture readers.
        @AfterClass @JvmStatic fun releaseFixtures() { HOSTS.clear() }
    }
}
