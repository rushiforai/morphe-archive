package app.morphe.patches.lawnchair.discover

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.toInstructions
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal const val POPUP_CONTAINER_TYPE = "Lcom/android/launcher3/popup/PopupContainerWithArrow;"
internal const val BUBBLE_TEXT_VIEW_TYPE = "Lcom/android/launcher3/BubbleTextView;"
internal const val APP_DATABASE_TYPE = "Lapp/lawnchair/data/AppDatabase;"
internal const val ROOM_DB_HELPER_TYPE = "Lapp/morphe/extension/lawnchair/LawnchairRoomDb;"
internal const val SQLITE_DB_TYPE = "Landroid/database/sqlite/SQLiteDatabase;"

private const val CONFIGURE_FOR_LAUNCHER_SIG =
    "$POPUP_CONTAINER_TYPE->configureForLauncher(Lcom/android/launcher3/Launcher;Lcom/android/launcher3/model/data/ItemInfo;)V"
private const val POPULATE_AND_SHOW_ROWS_SIG =
    "$POPUP_CONTAINER_TYPE->populateAndShowRows($BUBBLE_TEXT_VIEW_TYPE" + "ILjava/util/List;)V"

private const val MAIN_THREAD_OBJECT_MARKER = "main.thread.object"
private const val CONNECTION_MANAGER_MARKER = "connectionManager"
private const val INTERNAL_TRACKER_MARKER = "internalTracker"
private const val TRACKER_REFRESH_MARKER = "Room Invalidation Tracker Refresh"

private data class RoomBridge(
    val appDbType: String,
    val instanceFieldName: String,
    val instanceFieldType: String,
    val singletonGetMethodName: String,
    val connectionManagerField: FieldReference,
    val openHelperField: FieldReference,
    val openHelperInterfaceType: String,
    val writableDbMethodName: String,
    val writableDbReturnType: String,
    val sqliteWrapperType: String,
    val sqliteDbFieldName: String,
    val trackerGetter: MethodReference,
    val trackerRefreshMethod: MethodReference,
)

/**
 * Idempotently wires `LawnchairRoomDb.getRoomDatabase(Context)` and
 * `LawnchairRoomDb.notifyRoomInvalidated(Context)` to Lawnchair 16's R8-compiled Room
 * database connection and invalidation tracker.
 */
internal fun ensureLawnchairRoomBridge() {
    val helperClass = mutableClassDefBy(ROOM_DB_HELPER_TYPE)
    val getRoomDbMethod = helperClass.methods.firstOrNull {
        it.name == "getRoomDatabase" &&
            it.parameterTypes == listOf("Landroid/content/Context;") &&
            it.returnType == SQLITE_DB_TYPE
    } ?: throw PatchException("Missing getRoomDatabase(Context) on $ROOM_DB_HELPER_TYPE")

    // Skip if already wired by another patch in the same run.
    val alreadyWired = getRoomDbMethod.instructions.any {
        it.opcode == Opcode.SGET_OBJECT &&
            ((it as? ReferenceInstruction)?.reference as? FieldReference)?.definingClass == APP_DATABASE_TYPE
    }
    if (alreadyWired) return

    val bridge = resolveRoomBridge()

    val helperCast = if (bridge.openHelperField.type != bridge.openHelperInterfaceType) {
        "check-cast v0, ${bridge.openHelperInterfaceType}"
    } else {
        null
    }
    val openHelperInvoke = if (classDefByOrNull(bridge.openHelperInterfaceType)?.let {
            (it.accessFlags and AccessFlags.INTERFACE.value) != 0
        } == true
    ) {
        "invoke-interface {v0}, ${bridge.openHelperInterfaceType}->${bridge.writableDbMethodName}()${bridge.writableDbReturnType}"
    } else {
        "invoke-virtual {v0}, ${bridge.openHelperInterfaceType}->${bridge.writableDbMethodName}()${bridge.writableDbReturnType}"
    }
    val getRoomDbSmali = buildList {
        add("sget-object v0, ${bridge.appDbType}->${bridge.instanceFieldName}:${bridge.instanceFieldType}")
        add("invoke-virtual {v0, p0}, ${bridge.instanceFieldType}->${bridge.singletonGetMethodName}(Landroid/content/Context;)Ljava/lang/Object;")
        add("move-result-object v0")
        add("check-cast v0, ${bridge.appDbType}")
        add("iget-object v0, v0, ${bridge.connectionManagerField.definingClass}->${bridge.connectionManagerField.name}:${bridge.connectionManagerField.type}")
        add("if-nez v0, :have_cm")
        add(":return_null")
        add("const/4 v0, 0x0")
        add("return-object v0")
        add(":have_cm")
        add("iget-object v0, v0, ${bridge.openHelperField.definingClass}->${bridge.openHelperField.name}:${bridge.openHelperField.type}")
        add("if-eqz v0, :return_null")
        if (helperCast != null) add(helperCast)
        add(openHelperInvoke)
        add("move-result-object v0")
        add("if-eqz v0, :return_null")
        add("iget-object v0, v0, ${bridge.sqliteWrapperType}->${bridge.sqliteDbFieldName}:$SQLITE_DB_TYPE")
        add("return-object v0")
    }.joinToString("\n")
    replaceMethodBody(helperClass, getRoomDbMethod, registerCount = 2, smali = getRoomDbSmali)

    val notifyMethod = helperClass.methods.firstOrNull {
        it.name == "notifyRoomInvalidated" &&
            it.parameterTypes == listOf("Landroid/content/Context;") &&
            it.returnType == "V"
    } ?: throw PatchException("Missing notifyRoomInvalidated(Context) on $ROOM_DB_HELPER_TYPE")

    val notifySmali = """
        sget-object v0, ${bridge.appDbType}->${bridge.instanceFieldName}:${bridge.instanceFieldType}
        invoke-virtual {v0, p0}, ${bridge.instanceFieldType}->${bridge.singletonGetMethodName}(Landroid/content/Context;)Ljava/lang/Object;
        move-result-object v0
        check-cast v0, ${bridge.appDbType}
        invoke-virtual {v0}, ${bridge.trackerGetter.definingClass}->${bridge.trackerGetter.name}()${bridge.trackerGetter.returnType}
        move-result-object v0
        if-eqz v0, :done
        invoke-virtual {v0}, ${bridge.trackerRefreshMethod.definingClass}->${bridge.trackerRefreshMethod.name}()V
        :done
        return-void
    """.trimIndent()
    replaceMethodBody(helperClass, notifyMethod, registerCount = 2, smali = notifySmali)
}

/**
 * Hooks `PopupContainerWithArrow.showForIcon()` by replacing the current `populateAndShowRows()`
 * call in-place and re-emitting it right after [appendMethodSig], so existing branch targets
 * (e.g. the ATLEAST_BAKLAVA Private Space check) and stacked shortcut patches both execute cleanly.
 */
internal fun hookPopupShowForIconShortcut(appendMethodSig: String) {
    val popupClass = mutableClassDefBy(POPUP_CONTAINER_TYPE)
    val showForIcon = popupClass.methods.firstOrNull { m ->
        m.name == "showForIcon" &&
            m.parameterTypes == listOf(BUBBLE_TEXT_VIEW_TYPE) &&
            m.returnType == POPUP_CONTAINER_TYPE
    } ?: throw PatchException("Could not find showForIcon($BUBBLE_TEXT_VIEW_TYPE) on $POPUP_CONTAINER_TYPE")

    val insns = showForIcon.instructions
    val configureIdx = insns.indexOfFirst { it.invokeRefOrNull() == CONFIGURE_FOR_LAUNCHER_SIG }
    if (configureIdx < 0) {
        throw PatchException("Missing configureForLauncher() in PopupContainerWithArrow.showForIcon()")
    }
    val configureRegs = extractInvokeRegs(insns[configureIdx])
    if (configureRegs.size < 3) {
        throw PatchException("Unexpected configureForLauncher() register count: ${configureRegs.size}")
    }
    val launcherReg = configureRegs[1]
    val itemInfoReg = configureRegs[2]

    val populateIdx = (configureIdx + 1 until insns.size).firstOrNull {
        insns[it].invokeRefOrNull() == POPULATE_AND_SHOW_ROWS_SIG
    } ?: throw PatchException("Missing populateAndShowRows() in PopupContainerWithArrow.showForIcon()")
    val populateRegs = extractInvokeRegs(insns[populateIdx])
    if (populateRegs.size < 4) {
        throw PatchException("Unexpected populateAndShowRows() register count: ${populateRegs.size}")
    }
    val popupReg = populateRegs[0]
    val iconReg = populateRegs[1]
    val countReg = populateRegs[2]
    val listReg = populateRegs[3]

    if (popupReg > 15 || launcherReg > 15 || itemInfoReg > 15 || iconReg > 15 || countReg > 15 || listReg > 15) {
        throw PatchException(
            "Unexpected high register in showForIcon() " +
                "(popup=v$popupReg, launcher=v$launcherReg, item=v$itemInfoReg, " +
                "icon=v$iconReg, count=v$countReg, list=v$listReg)",
        )
    }

    showForIcon.replaceInstruction(
        populateIdx,
        "invoke-static {v$launcherReg, v$itemInfoReg, v$iconReg, v$listReg}, $appendMethodSig",
    )
    showForIcon.addInstructions(
        populateIdx + 1,
        """
            move-result-object v$listReg
            invoke-virtual {v$popupReg, v$iconReg, v$countReg, v$listReg}, $POPULATE_AND_SHOW_ROWS_SIG
        """.trimIndent(),
    )
}

private fun resolveRoomBridge(): RoomBridge {
    val appDbClass = classDefByOrNull(APP_DATABASE_TYPE)
        ?: throw PatchException("Could not find $APP_DATABASE_TYPE")

    var instanceField: Field? = null
    var singletonGetMethod: Method? = null
    for (field in appDbClass.staticFields) {
        val fieldClass = classDefByOrNull(field.type) ?: continue
        val getMethod = fieldClass.methods.firstOrNull { m ->
            m.parameterTypes == listOf("Landroid/content/Context;") &&
                m.returnType == "Ljava/lang/Object;" &&
                m.hasStringLiteral(MAIN_THREAD_OBJECT_MARKER)
        }
        if (getMethod != null) {
            instanceField = field
            singletonGetMethod = getMethod
            break
        }
    }
    if (instanceField == null || singletonGetMethod == null) {
        throw PatchException("Could not find AppDatabase.INSTANCE MainThreadInitializedObject getter")
    }

    val dbHierarchy = buildHierarchy(appDbClass)
    val (connectionManagerField, openHelperField, openHelperIfaceType) =
        findConnectionManagerAndOpenHelper(dbHierarchy)
            ?: throw PatchException("Could not find Room connectionManager/SupportSQLiteOpenHelper on $APP_DATABASE_TYPE hierarchy")
    val openHelperIface = classDefByOrNull(openHelperIfaceType)
        ?: throw PatchException("Could not find SupportSQLiteOpenHelper interface $openHelperIfaceType")
    val writableDbMethod = openHelperIface.methods.firstOrNull { m ->
        m.parameterTypes.isEmpty() &&
            m.name != "getDatabaseName" &&
            m.name != "close" &&
            m.returnType.startsWith("L") &&
            m.returnType != "Ljava/lang/String;"
    } ?: throw PatchException("Could not find getWritableDatabase() on $openHelperIfaceType")

    val (sqliteWrapperType, sqliteDbFieldName) = findSqliteDbField(writableDbMethod.returnType)
        ?: throw PatchException("Could not find SQLiteDatabase field for ${writableDbMethod.returnType}")

    val trackerGetter = findTrackerGetter(dbHierarchy)
        ?: throw PatchException("Could not find Room internalTracker getter on $APP_DATABASE_TYPE hierarchy")
    val trackerClass = classDefByOrNull(trackerGetter.returnType)
        ?: throw PatchException("Could not find InvalidationTracker class ${trackerGetter.returnType}")
    val refreshMethod = trackerClass.methods.firstOrNull { m ->
        m.parameterTypes.isEmpty() && m.returnType == "V" && m.hasStringLiteral(TRACKER_REFRESH_MARKER)
    } ?: throw PatchException("Could not find refreshVersionsAsync()V on ${trackerClass.type}")

    return RoomBridge(
        appDbType = APP_DATABASE_TYPE,
        instanceFieldName = instanceField.name,
        instanceFieldType = instanceField.type,
        singletonGetMethodName = singletonGetMethod.name,
        connectionManagerField = connectionManagerField,
        openHelperField = openHelperField,
        openHelperInterfaceType = openHelperIfaceType,
        writableDbMethodName = writableDbMethod.name,
        writableDbReturnType = writableDbMethod.returnType,
        sqliteWrapperType = sqliteWrapperType,
        sqliteDbFieldName = sqliteDbFieldName,
        trackerGetter = trackerGetter,
        trackerRefreshMethod = refreshMethod,
    )
}

private fun buildHierarchy(start: ClassDef): List<ClassDef> {
    val result = mutableListOf<ClassDef>()
    var cur: ClassDef? = start
    while (cur != null && cur.type != "Ljava/lang/Object;") {
        result.add(cur)
        cur = cur.superclass?.let { classDefByOrNull(it) }
    }
    return result
}

private fun findConnectionManagerAndOpenHelper(
    hierarchy: List<ClassDef>,
): Triple<FieldReference, FieldReference, String>? {
    val seen = mutableSetOf<String>()
    for (cls in hierarchy) {
        for (m in cls.methods) {
            if (!m.hasStringLiteral(CONNECTION_MANAGER_MARKER)) continue
            val insns = m.implementation?.instructions ?: continue
            for (insn in insns) {
                if (insn.opcode != Opcode.IGET_OBJECT) continue
                val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                if (ref.definingClass != cls.type) continue
                if (!seen.add(ref.toString())) continue
                val candidateClass = classDefByOrNull(ref.type) ?: continue
                val openHelper = findOpenHelperField(candidateClass) ?: continue
                return Triple(ref, openHelper.first, openHelper.second)
            }
        }
    }
    return null
}

private fun findTrackerGetter(hierarchy: List<ClassDef>): MethodReference? {
    for (cls in hierarchy) {
        for (m in cls.methods) {
            if (m.parameterTypes.isEmpty() &&
                m.returnType.startsWith("L") &&
                m.hasStringLiteral(INTERNAL_TRACKER_MARKER)
            ) {
                return m
            }
        }
    }
    return null
}

private fun findOpenHelperField(connMgrClass: ClassDef): Pair<FieldReference, String>? {
    for (m in connMgrClass.methods) {
        val insns = m.implementation?.instructions?.toList() ?: continue
        val walCallIdx = insns.indexOfFirst { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@indexOfFirst false
            ref.name == "setWriteAheadLoggingEnabled" && ref.parameterTypes == listOf("Z")
        }
        if (walCallIdx < 0) continue

        val walInsn = insns[walCallIdx]
        val walRef = (walInsn as ReferenceInstruction).reference as MethodReference
        val helperIfaceType = walRef.definingClass

        val receiverReg = extractInvokeRegs(walInsn).firstOrNull() ?: continue
        for (idx in walCallIdx - 1 downTo 0) {
            val insn = insns[idx]
            if (insn.opcode == Opcode.IPUT_OBJECT && insn is TwoRegisterInstruction && insn.registerA == receiverReg) {
                val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                if (ref.definingClass == connMgrClass.type) {
                    return ref to helperIfaceType
                }
            }
        }
    }
    return null
}

private fun findSqliteDbField(dbType: String): Pair<String, String>? {
    val target = classDefByOrNull(dbType) ?: return null
    val dbField = target.instanceFields.firstOrNull { it.type == SQLITE_DB_TYPE } ?: return null
    return target.type to dbField.name
}

internal fun replaceMethodBody(
    owner: MutableClass,
    original: MutableMethod,
    registerCount: Int,
    smali: String,
) {
    val replacement = ImmutableMethod(
        original.definingClass,
        original.name,
        original.parameterTypes.map { ImmutableMethodParameter(it.toString(), emptySet(), null) },
        original.returnType,
        original.accessFlags,
        original.annotations,
        emptySet(),
        MutableMethodImplementation(registerCount),
    ).toMutable()
    replacement.implementation!!.addInstructions(0, smali.toInstructions(replacement))
    owner.methods.remove(original)
    owner.methods.add(replacement)
}

internal fun extractInvokeRegs(insn: Instruction): List<Int> = when (insn) {
    is FiveRegisterInstruction -> listOf(
        insn.registerC,
        insn.registerD,
        insn.registerE,
        insn.registerF,
        insn.registerG,
    ).take(insn.registerCount)
    is RegisterRangeInstruction -> (0 until insn.registerCount).map { insn.startRegister + it }
    else -> throw PatchException("Unexpected invoke instruction format: ${insn.opcode}")
}

internal fun Method.hasStringLiteral(value: String): Boolean =
    implementation?.instructions?.any { insn ->
        (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
            ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == value
    } == true

internal fun Instruction.invokeRefOrNull(): String? {
    if (opcode != Opcode.INVOKE_DIRECT &&
        opcode != Opcode.INVOKE_DIRECT_RANGE &&
        opcode != Opcode.INVOKE_VIRTUAL &&
        opcode != Opcode.INVOKE_VIRTUAL_RANGE &&
        opcode != Opcode.INVOKE_STATIC &&
        opcode != Opcode.INVOKE_STATIC_RANGE
    ) {
        return null
    }
    return ((this as? ReferenceInstruction)?.reference as? MethodReference)?.toString()
}
