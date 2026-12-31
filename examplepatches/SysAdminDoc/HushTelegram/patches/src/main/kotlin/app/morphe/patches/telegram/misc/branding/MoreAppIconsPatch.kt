/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.branding

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.telegramExtensionPatch
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.classDefsMentioning
import app.morphe.patches.telegram.misc.maps.ANDROID_NAMESPACE
import app.morphe.patches.telegram.misc.maps.readResourceXml
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.namedRegisters
import app.morphe.util.names.TelegramNames
import app.morphe.util.names.addInstructions
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.File

private const val PATCH = "More app icons"
internal const val APP_ICONS = "$EXTENSION_PACKAGE/misc/AppIcons;"
internal const val APP_ICONS_HOOK = "$APP_ICONS->withOurs([Ljava/lang/Object;Ljava/lang/String;)[Ljava/lang/Object;"
internal const val APP_ICONS_TITLE = "$APP_ICONS->title(ILjava/lang/String;)Ljava/lang/String;"

/** The H and plane alone, which every color tints and Android 13's themed icons use as it is. */
internal const val ICON_SHAPE = "hush_icon_shape"
private const val ENUM = "Ljava/lang/Enum;"
private const val STRING = "Ljava/lang/String;"
private const val ICON_TITLE_OWNER = "Lorg/telegram/messenger/LocaleController;"

/** What Telegram makes each icon from: constant, position, launcher entry, background, foreground, name, Premium. */
internal val ICON_PARAMETERS = listOf(STRING, "I", STRING, "I", "I", "I", "Z")

/** Where the name sits among [ICON_PARAMETERS]. */
private const val TITLE_PARAMETER = 5

/**
 * What Telegram's list, the launcher entry and the pictures all call an added icon. AppIcons.java
 * builds the constant, entry and picture names from [key] the same way, so the three always agree.
 */
internal sealed interface ListedIcon {
    val key: String
    val picture: String get() = "hush_icon_${key.lowercase()}"
    val entry: String get() = "org.telegram.messenger.Hush${key}Icon"
}

/**
 * The icons this adds, each called what Telegram calls the color, so the picker shows it in whatever
 * language Telegram is in. AppIcons.java builds the same launcher entry and picture names from [color].
 */
internal enum class AddedIcon(val color: String, val background: String, val glyph: String, val telegramName: String = "Color$color") : ListedIcon {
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

    override val key get() = color
}

/**
 * Telegram's own white paper plane on six more backgrounds (#188), each a gradient from [start] at
 * the bottom (or bottom left, at 45 degrees) to [end], the way Telegram draws its own icons'.
 *
 * <p>None of them is a color Telegram offers. Its free icons are Default and Vintage (light blue) and
 * Aqua (blue into green); Premium (pink into violet, with a star), Turbo (violet into cyan) and Nox
 * (the plane on a near black slate, #142133) come with Telegram Premium, and so does any gold or
 * black icon, so this adds no black, dark, gold or violet one. Navy stays a saturated blue, far from
 * Nox's slate, and Plus Messenger's free teal and dark ones are left out too.
 *
 * <p>Telegram has no name for these colors, so the extension names them, in the language Telegram
 * shows, from [title]: a number no resource has, which LocaleController hands the extension.
 */
internal enum class PlaneIcon(val color: String, val start: String, val end: String, val angle: Int = 90) : ListedIcon {
    NAVY("Navy", "#FF0B2A6F", "#FF1F4FB8"),
    SILVER("Silver", "#FF6F7A86", "#FFB4BEC8"),
    CRIMSON("Crimson", "#FFA50E2D", "#FFE0405A"),
    FOREST("Forest", "#FF146B34", "#FF39A85A"),
    EMBER("Ember", "#FFD9382E", "#FFF98F3A", 45),
    MOCHA("Mocha", "#FF4A3328", "#FF8C6A58"),
    ;

    override val key get() = "Plane$color"

    /** AppIcons.title answers -1 with Navy's name, -2 with Silver's, and on down the list. */
    val title get() = -(ordinal + 1)
}

/** Every icon this adds, in the order the picker shows them. */
internal val LISTED_ICONS: List<ListedIcon> get() = AddedIcon.entries + PlaneIcon.entries

/** Telegram's white plane, the picture its own blue icon and Nox draw over their colors. */
private const val TELEGRAM_PLANE = "icon_foreground_sa"

/** Plus Messenger's own icon is another picture, and it keeps Telegram's plane for its Nox. */
private const val PLUS_PLANE = "icon_2_foreground_sa"

/** The plane's shape alone, which Telegram's icon gives Android 13's themed icons. */
internal const val THEMED_PLANE = "icon_plane"

/** The mipmap that holds Telegram's plane in the app with this [packageName]. */
internal fun telegramPlane(packageName: String) = if (packageName == AppCompatibilities.PLUS_PACKAGE) PLUS_PLANE else TELEGRAM_PLANE

/** The launcher entries and pictures go in last, and only when the icon list took the icons. */
internal var requested = false

/** The plane picture of the app being patched, read before anything is written. */
private var plane = TELEGRAM_PLANE

private fun refuse(why: String): Nothing = throw PatchException("$PATCH: $why. Nothing was changed.")

private fun requireShape(valid: Boolean, why: String) {
    if (!valid) refuse(why)
}

internal val moreAppIconsResourcePatch = resourcePatch {
    execute {
        requested = false
        // On a read-only copy, so a manifest this can't add to is refused before the code changes.
        val manifest = readResourceXml(this["AndroidManifest.xml"], PATCH)
        manifest.addIconEntries()
        plane = telegramPlane(manifest.documentElement.getAttribute("package"))
        // The plane icons draw Telegram's own pictures, never a copy, so both have to be there.
        for (picture in listOf("mipmap-*/$plane.*", "drawable*/$THEMED_PLANE.*")) {
            requireShape(listDecodableFiles("res/$picture").isNotEmpty(), "this Telegram has no ${picture.substringBefore('.')} picture")
        }
        val res = get("res", false)
        requireShape(res.isDirectory, "Telegram's resources weren't decoded")
        // Patcher 2.0 decodes only the files a patch asks for, and an undecoded file doesn't exist yet.
        val paths = addedIconFiles(plane).keys
        paths.forEach { decode("res/$it") }
        paths.firstOrNull { res.resolve(it).exists() }?.let { refuse("this Telegram already has $it") }
    }
    finalize {
        if (!requested) return@finalize
        requested = false
        writeIconFiles(get("res", false), plane)
        document("AndroidManifest.xml").use { it.addIconEntries() }
    }
}

@Suppress("unused")
val moreAppIconsPatch = bytecodePatch(
    name = PATCH,
    description = "Adds HushTelegram's icon in ten colors, and Telegram's own paper plane in six colors Telegram doesn't " +
        "offer, to Telegram's own App Icon picker, under Chat Settings, with a themed version on Android 13 and up. " +
        "Telegram's icons stay as they are. It isn't selected by default, since it " +
        "has Morphe rebuild Telegram's resources. Turn on Expert mode in Morphe Manager to pick it. Before you patch " +
        "again without it, go back to one of Telegram's icons, or the app has no home screen icon until it next starts.",
    default = false,
) {
    category("Theme")
    compatibleWith(*AppCompatibilities.telegram())
    dependsOn(telegramExtensionPatch, moreAppIconsResourcePatch)
    execute {
        val icons = resolveIconList()
        val names = resolveIconTitles(icons)
        addAppIcons(icons)
        nameOwnIcons(names)
        requested = true
    }
}

/**
 * Telegram's list of icons: its class, the field that holds them all, the field that holds each
 * one's name, and Telegram's name for each added color.
 */
internal class IconList(val host: ClassDef, val field: String, val titleField: String, val titles: Map<AddedIcon, Int>) {
    val type: String get() = host.type
    val all get() = "$type->$field:[$type"
    val title get() = "$type->$titleField:I"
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
    val maker = list.maker()
    requireShape(maker != null, "Telegram makes an app icon from other parts")
    val title = maker!!.titleField()
    requireShape(title != null, "Telegram keeps an app icon's name another way")
    val start = list.methods.single { it.name == "<clinit>" }
    requireShape(start.listWrite(fields.single()) != null, "Telegram fills its list of app icons another way")
    val table = TelegramNames.of(this)
    val titles = AddedIcon.entries.associateWith {
        table.resourceId("string", it.telegramName) ?: refuse("Telegram no longer names the color ${it.color}")
    }
    return IconList(list, fields.single().name, title!!, titles)
}

/** The int field the icon's constructor puts its name in, when exactly one takes it. */
private fun Method.titleField(): String? {
    val code = implementation?.instructions?.toList() ?: return null
    // What the constructor is given sits at the end of its registers, in order, none of it wide.
    val register = implementation!!.registerCount - ICON_PARAMETERS.size + TITLE_PARAMETER
    val stores = code.filter { it.opcode == Opcode.IPUT && (it as TwoRegisterInstruction).registerA == register }
    val field = (stores.singleOrNull() as? ReferenceInstruction)?.reference as? FieldReference ?: return null
    return field.name.takeIf { field.definingClass == definingClass && field.type == "I" }
}

private val ICON_TITLE_CALLS = setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)

/**
 * LocaleController's getString(int, String), the one place Telegram turns an icon's name into text:
 * every read of the name, in the picker and in the "App icon changed" note, goes straight to it.
 */
internal fun BytecodePatchContext.resolveIconTitles(icons: IconList): MutableMethod {
    val lookups = mutableSetOf<String>()
    var reads = 0
    for (method in classDefsMentioning(Mention.member(icons.type, icons.titleField)).flatMap { it.methods }) {
        val code = method.implementation?.instructions?.toList() ?: continue
        for ((index, read) in code.withIndex()) {
            if (read.opcode != Opcode.IGET || ((read as ReferenceInstruction).reference as FieldReference).toString() != icons.title) continue
            reads++
            val register = (read as TwoRegisterInstruction).registerA
            val use = code.drop(index + 1).firstOrNull { register in it.namedRegisters() }
            val call = (use as? ReferenceInstruction)?.reference as? MethodReference
            if (use == null || use.opcode !in ICON_TITLE_CALLS || call == null || use.namedRegisters().firstOrNull() != register ||
                call.parameterTypes.map { it.toString() } != listOf("I", STRING) || call.returnType != STRING ||
                call.origDefiningClass != ICON_TITLE_OWNER) refuse("Telegram shows an app icon's name another way")
            lookups += call.toString()
        }
    }
    requireShape(reads > 0 && lookups.size == 1, "Telegram shows app icons' names in more ways than one, or nowhere")
    val owner = tgMutableClassDefBy(ICON_TITLE_OWNER)
    val lookup = owner.methods.filter { it.toString() == lookups.single() }
    requireShape(lookup.size == 1 && AccessFlags.STATIC.isSet(lookup.single().accessFlags) &&
        lookup.single().implementation.let { it != null && it.registerCount <= 256 }, "Telegram's string lookup changed")
    return lookup.single()
}

/**
 * Has the extension name the plane icons. Telegram never asks for a negative string, so anything
 * else goes on to Telegram's lookup as before; p1 is the key, read by nothing after the return.
 */
internal fun nameOwnIcons(lookup: MutableMethod) {
    lookup.addInstructionsAtControlFlowLabel(0, """
        if-gez p0, :hush_stock
        invoke-static/range { p0 .. p1 }, $APP_ICONS_TITLE
        move-result-object p1
        return-object p1
        :hush_stock
        nop
    """.trimIndent())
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
        const-string v1, "${iconsWithTitles(icons)}"
        invoke-static { v0, v1 }, $APP_ICONS_HOOK
        move-result-object v0
        check-cast v0, [${icons.type}
        sput-object v0, ${icons.all}
    """)
}

/** What the extension is handed: each added icon's key and its name, as in {@code Red:123;PlaneNavy:-1}. */
internal fun iconsWithTitles(icons: IconList) = (icons.titles.entries.map { (icon, title) -> icon.key to title } +
    PlaneIcon.entries.map { it.key to it.title }).joinToString(";") { (key, title) -> "$key:$title" }

private object MoreAppIconsFiles

/** Every file this adds, by its path under res, with [plane] the mipmap that holds Telegram's plane. */
internal fun addedIconFiles(plane: String): Map<String, ByteArray> = buildMap {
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
    // Telegram's own plane and its themed shape, named, so every one of these draws the app's pictures.
    for (icon in PlaneIcon.entries) {
        val gradient = """<gradient android:angle="${icon.angle}" android:startColor="${icon.start}" android:endColor="${icon.end}" />"""
        put("drawable/${icon.picture}_background.xml", xml(
            """<shape xmlns:android="$ANDROID_NAMESPACE" android:shape="rectangle">""",
            "    $gradient",
            """    <size android:width="108dp" android:height="108dp" />""",
            "</shape>",
        ))
        put("drawable/${icon.picture}_foreground.xml", xml(
            """<layer-list xmlns:android="$ANDROID_NAMESPACE">""",
            """    <item android:drawable="@mipmap/$plane" />""",
            "</layer-list>",
        ))
        put("drawable/${icon.picture}.xml", xml(
            """<layer-list xmlns:android="$ANDROID_NAMESPACE">""",
            """    <item>""",
            """        <shape android:shape="oval">""",
            "            $gradient",
            """        </shape>""",
            """    </item>""",
            """    <item android:drawable="@mipmap/$plane" />""",
            "</layer-list>",
        ))
        put("drawable-v26/${icon.picture}.xml", xml(
            """<adaptive-icon xmlns:android="$ANDROID_NAMESPACE">""",
            """    <background android:drawable="@drawable/${icon.picture}_background" />""",
            """    <foreground android:drawable="@mipmap/$plane" />""",
            """    <monochrome android:drawable="@drawable/$THEMED_PLANE" />""",
            "</adaptive-icon>",
        ))
    }
}

private fun xml(vararg lines: String) =
    ("""<?xml version="1.0" encoding="utf-8"?>""" + "\n" + lines.joinToString("\n") + "\n").toByteArray()

internal fun writeIconFiles(res: File, plane: String) {
    for ((path, bytes) in addedIconFiles(plane)) res.resolve(path).apply { parentFile.mkdirs() }.writeBytes(bytes)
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
    LISTED_ICONS.firstOrNull { it.entry in taken }?.let { refuse("this Telegram already has ${it.entry}") }
    val after = aliases.last { it.parentNode === application }.nextSibling
    for (icon in LISTED_ICONS) {
        val entry = default.cloneNode(true) as Element
        entry.setAttribute("android:name", icon.entry)
        entry.setAttribute("android:enabled", "false")
        entry.setAttribute("android:icon", "@drawable/${icon.picture}")
        entry.setAttribute("android:roundIcon", "@drawable/${icon.picture}")
        entry.removeAttribute("android:label")
        application.insertBefore(entry, after)
    }
}
