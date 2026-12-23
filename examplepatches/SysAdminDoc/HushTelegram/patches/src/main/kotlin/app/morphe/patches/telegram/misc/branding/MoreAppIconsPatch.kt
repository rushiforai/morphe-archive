/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.branding

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.telegramExtensionPatch
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.classDefsMentioning
import app.morphe.patches.telegram.misc.maps.ANDROID_NAMESPACE
import app.morphe.patches.telegram.misc.maps.readResourceXml
import app.morphe.util.names.TelegramNames
import app.morphe.util.names.addInstructions
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.File

private const val PATCH = "More app icons"
internal const val APP_ICONS = "$EXTENSION_PACKAGE/misc/AppIcons;"
internal const val APP_ICONS_HOOK = "$APP_ICONS->withOurs([Ljava/lang/Object;Ljava/lang/String;)[Ljava/lang/Object;"

/** The H and plane alone, which every color tints and Android 13's themed icons use as it is. */
internal const val ICON_SHAPE = "hush_icon_shape"
private const val ENUM = "Ljava/lang/Enum;"
private const val STRING = "Ljava/lang/String;"

/** What Telegram makes each icon from: constant, position, launcher entry, background, foreground, name, Premium. */
internal val ICON_PARAMETERS = listOf(STRING, "I", STRING, "I", "I", "I", "Z")

/**
 * The icons this adds, each called what Telegram calls the color, so the picker shows it in whatever
 * language Telegram is in. AppIcons.java builds the same launcher entry and picture names from [color].
 */
internal enum class AddedIcon(val color: String, val background: String, val glyph: String, val telegramName: String = "Color$color") {
    RED("Red", "#FFE53935", "#FFFFFFFF"),
    ORANGE("Orange", "#FFF57C00", "#FFFFFFFF"),
    YELLOW("Yellow", "#FFFFC928", "#FF1F1A00"),
    GREEN("Green", "#FF2E9E4F", "#FFFFFFFF"),
    CYAN("Cyan", "#FF0097A7", "#FFFFFFFF"),
    BLUE("Blue", "#FF1E6FE0", "#FFFFFFFF"),
    VIOLET("Violet", "#FF7048D8", "#FFFFFFFF"),
    PINK("Pink", "#FFE0407B", "#FFFFFFFF"),
    WHITE("White", "#FFFFFFFF", ICON_BACKGROUND),
    BLACK("Black", "#FF000000", "#FFFFFFFF", "Black"),
    ;

    val picture = "hush_icon_${color.lowercase()}"
    val entry = "org.telegram.messenger.Hush${color}Icon"
}

/** The launcher entries and pictures go in last, and only when the icon list took the icons. */
private var requested = false

private fun refuse(why: String): Nothing = throw PatchException("$PATCH: $why. Nothing was changed.")

private fun requireShape(valid: Boolean, why: String) {
    if (!valid) refuse(why)
}

private val moreAppIconsResourcePatch = resourcePatch {
    execute {
        requested = false
        // On a read-only copy, so a manifest this can't add to is refused before the code changes.
        readResourceXml(this["AndroidManifest.xml"], PATCH).addIconEntries()
        val res = get("res", false)
        requireShape(res.isDirectory, "Telegram's resources weren't decoded")
        // Patcher 2.0 decodes only the files a patch asks for, and an undecoded file doesn't exist yet.
        val paths = addedIconFiles().keys
        paths.forEach { decode("res/$it") }
        paths.firstOrNull { res.resolve(it).exists() }?.let { refuse("this Telegram already has $it") }
    }
    finalize {
        if (!requested) return@finalize
        requested = false
        writeIconFiles(get("res", false))
        document("AndroidManifest.xml").use { it.addIconEntries() }
    }
}

@Suppress("unused")
val moreAppIconsPatch = bytecodePatch(
    name = PATCH,
    description = "Adds HushTelegram's icon in ten colors to Telegram's own App Icon picker, under Chat Settings, with a " +
        "themed version on Android 13 and up. Telegram's icons stay as they are. It isn't selected by default, since it " +
        "has Morphe rebuild Telegram's resources. Turn on Expert mode in Morphe Manager to pick it. Before you patch " +
        "again without it, go back to one of Telegram's icons, or the app has no home screen icon until it next starts.",
    default = false,
) {
    category("Theme")
    compatibleWith(*AppCompatibilities.telegram())
    dependsOn(telegramExtensionPatch, moreAppIconsResourcePatch)
    execute {
        addAppIcons(resolveIconList())
        requested = true
    }
}

/** Telegram's list of icons: its class, the field that holds them all, and Telegram's name for each added color. */
internal class IconList(val host: ClassDef, val field: String, val titles: Map<AddedIcon, Int>) {
    val type: String get() = host.type
    val all get() = "$type->$field:[$type"
}

/** The enum behind Telegram's App Icon picker, found by the launcher entries it names. */
internal fun BytecodePatchContext.resolveIconList(): IconList {
    val names = listOf(DEFAULT_ICON, "org.telegram.messenger.VintageIcon").map { it.substringAfterLast('.') }
    val lists = classDefsMentioning(Mention.allOf(names.map(Mention::string))).filter { cls ->
        cls.superclass == ENUM && cls.methods.any { it.name == "<clinit>" && it.strings().containsAll(names) }
    }
    requireShape(lists.size == 1, "Telegram's list of app icons is missing or ambiguous")
    val list = lists.single()
    val fields = list.staticFields.filter { it.type == "[${list.type}" }
    requireShape(fields.size == 1, "Telegram's app icons are no longer kept in one list")
    requireShape(list.maker() != null, "Telegram makes an app icon from other parts")
    val start = list.methods.single { it.name == "<clinit>" }
    requireShape(start.listWrite(fields.single()) != null, "Telegram fills its list of app icons another way")
    val table = TelegramNames.of(this)
    val titles = AddedIcon.entries.associateWith {
        table.resourceId("string", it.telegramName) ?: refuse("Telegram no longer names the color ${it.color}")
    }
    return IconList(list, fields.single().name, titles)
}

private fun Method.strings(): Set<String> = implementation?.instructions?.mapNotNull {
    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
}?.toSet() ?: emptySet()

private fun ClassDef.maker(): Method? = methods.singleOrNull { method ->
    method.name == "<init>" && method.parameterTypes.map { it.toString() } == ICON_PARAMETERS
}

/** Where the class puts its finished list in [field], when that's the last thing it does before it returns. */
internal fun Method.listWrite(field: Field): Int? {
    val code = implementation?.instructions?.toList() ?: return null
    val writes = code.indices.filter { index ->
        code[index].opcode == Opcode.SPUT_OBJECT &&
            ((code[index] as ReferenceInstruction).reference as FieldReference).let { it.definingClass == definingClass && it.name == field.name && it.type == field.type }
    }
    val returns = code.indices.filter { code[it].opcode == Opcode.RETURN_VOID }
    return writes.singleOrNull()?.takeIf { returns == listOf(it + 1) && implementation!!.registerCount >= 2 }
}

/**
 * Hands Telegram's finished list to the extension and keeps the one that comes back. The list is
 * done by then, so the two registers this borrows hold nothing anyone reads again.
 */
internal fun BytecodePatchContext.addAppIcons(icons: IconList) {
    val list = tgMutableClassDefBy(icons.host)
    val maker = list.maker()!!
    // The extension's stub makes the added icons, and Telegram keeps its enum's constructor to itself.
    list.accessFlags = list.accessFlags or AccessFlags.PUBLIC.value
    list.methods.single { it.toString() == maker.toString() }.apply {
        accessFlags = accessFlags and (AccessFlags.PRIVATE.value or AccessFlags.PROTECTED.value).inv() or AccessFlags.PUBLIC.value
    }
    writeStub(APP_ICONS, "icon", 14, """
        move-object v1, p0
        move v2, p1
        move-object v3, p2
        move v4, p3
        move v5, p4
        move v6, p5
        const/4 v7, 0x0
        new-instance v0, ${icons.type}
        invoke-direct/range { v0 .. v7 }, ${icons.type}-><init>(${ICON_PARAMETERS.joinToString("")})V
        return-object v0
    """)
    val start = list.methods.single { it.name == "<clinit>" }
    val end = start.listWrite(list.staticFields.single { it.type == "[${icons.type}" })!! + 1
    start.addInstructions(end, """
        sget-object v0, ${icons.all}
        const-string v1, "${icons.titles.entries.joinToString(";") { (icon, title) -> "${icon.color}:$title" }}"
        invoke-static { v0, v1 }, $APP_ICONS_HOOK
        move-result-object v0
        check-cast v0, [${icons.type}
        sput-object v0, ${icons.all}
    """)
}

private object MoreAppIconsFiles

/** Every file this adds, by its path under res. */
internal fun addedIconFiles(): Map<String, ByteArray> = buildMap {
    for (density in ICON_DENSITIES) {
        val path = "/hushtelegram/icon/mipmap-$density/${ICON}_monochrome.png"
        val bytes = MoreAppIconsFiles::class.java.getResourceAsStream(path)?.use { it.readBytes() }
            ?: refuse("the patch file is missing its icon picture $path")
        put("mipmap-$density/$ICON_SHAPE.png", bytes)
    }
    for (icon in AddedIcon.entries) {
        put("drawable/${icon.picture}_background.xml", xml(
            """<shape xmlns:android="$ANDROID_NAMESPACE" android:shape="rectangle">""",
            """    <solid android:color="${icon.background}" />""",
            """    <size android:width="108dp" android:height="108dp" />""",
            "</shape>",
        ))
        // The tint keeps only the picture's shape, so one picture serves every color.
        put("drawable/${icon.picture}_foreground.xml", xml(
            """<bitmap xmlns:android="$ANDROID_NAMESPACE"""",
            """    android:src="@mipmap/$ICON_SHAPE"""",
            """    android:tint="${icon.glyph}" />""",
        ))
        // Launchers older than Android 8 draw an icon as it comes, so theirs is already round.
        put("drawable/${icon.picture}.xml", xml(
            """<layer-list xmlns:android="$ANDROID_NAMESPACE">""",
            """    <item>""",
            """        <shape android:shape="oval">""",
            """            <solid android:color="${icon.background}" />""",
            """        </shape>""",
            """    </item>""",
            """    <item android:drawable="@drawable/${icon.picture}_foreground" />""",
            "</layer-list>",
        ))
        put("drawable-v26/${icon.picture}.xml", xml(
            """<adaptive-icon xmlns:android="$ANDROID_NAMESPACE">""",
            """    <background android:drawable="@drawable/${icon.picture}_background" />""",
            """    <foreground android:drawable="@drawable/${icon.picture}_foreground" />""",
            """    <monochrome android:drawable="@mipmap/$ICON_SHAPE" />""",
            "</adaptive-icon>",
        ))
    }
}

private fun xml(vararg lines: String) =
    ("""<?xml version="1.0" encoding="utf-8"?>""" + "\n" + lines.joinToString("\n") + "\n").toByteArray()

internal fun writeIconFiles(res: File) {
    for ((path, bytes) in addedIconFiles()) res.resolve(path).apply { parentFile.mkdirs() }.writeBytes(bytes)
}

/**
 * A launcher entry for each icon, copied from Telegram's default one and turned off the way Telegram
 * ships its alternates, right after the last entry there is. A copy takes the app's name, so a name
 * the icon patch gives the app shows under these too.
 */
internal fun Document.addIconEntries() {
    val (application, default) = resolveLaunchers(this)
    val aliases = getElementsByTagName("activity-alias").let { nodes -> (0 until nodes.length).map { nodes.item(it) as Element } }
    val taken = aliases.map { it.getAttribute("android:name") }.toSet()
    AddedIcon.entries.firstOrNull { it.entry in taken }?.let { refuse("this Telegram already has ${it.entry}") }
    val after = aliases.last { it.parentNode === application }.nextSibling
    for (icon in AddedIcon.entries) {
        val entry = default.cloneNode(true) as Element
        entry.setAttribute("android:name", icon.entry)
        entry.setAttribute("android:enabled", "false")
        entry.setAttribute("android:icon", "@drawable/${icon.picture}")
        entry.setAttribute("android:roundIcon", "@drawable/${icon.picture}")
        entry.removeAttribute("android:label")
        application.insertBefore(entry, after)
    }
}
