package app.template.patches.orca

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

private const val BUILDERS = "Lexpo/modules/notifications/notifications/presentation/builders"
private const val EXPO_BUILDER = "$BUILDERS/ExpoNotificationBuilder;"
private const val BASE_BUILDER = "$BUILDERS/BaseNotificationBuilder;"
private const val CONTENT = "Lexpo/modules/notifications/notifications/interfaces/INotificationContent;"
private const val BITMAP = "Landroid/graphics/Bitmap;"
private const val JSON = "Lorg/json/JSONObject;"
private const val AVATARS = "Lapp/fontism/extension/orca/OrcaNotificationAvatars;"

/**
 * Expo asks getLargeIcon() for every notification without an image URL, background pushes
 * included. The wrapper hands the runtime the content (a remote push keeps its FCM data there)
 * and its parsed body, asks for the bot's picture first and falls back to the manifest icon
 * Expo would use. Expo keeps these names (they are its public API).
 */
internal val orcaNotificationAvatarHook = bytecodePatch {
    extendWith("extensions/orca.mpe")
    execute {
        if (classDefByOrNull(EXPO_BUILDER) == null) throw PatchException("Orca Expo notification builder not found")
        val builder = mutableClassDefBy(EXPO_BUILDER)
        val original = builder.methods.singleOrNull {
            it.name == "getLargeIcon" && it.parameterTypes.isEmpty() && it.returnType == BITMAP
        } ?: throw PatchException("Orca notification large icon method not found")
        val base = classDefByOrNull(BASE_BUILDER)
            ?: throw PatchException("Orca base notification builder not found")
        if (base.methods.none { it.name == "getNotificationContent" && it.returnType == CONTENT } ||
            base.methods.none { it.name == "getContext" && it.parameterTypes.isEmpty() }
        ) throw PatchException("Unsupported Orca notification builder")
        val preserved = "morpheOriginal_getLargeIcon"
        if (builder.methods.any { it.name == preserved }) throw PatchException("Orca notification icon already patched")

        val saved = MutableMethod(original).apply { name = preserved }
        val wrapper = MutableMethod(ImmutableMethod(
            builder.type, original.name, emptyList(), BITMAP, original.accessFlags,
            emptySet(), emptySet(), ImmutableMethodImplementation(4, emptyList(), emptyList(), emptyList()),
        ))
        wrapper.addInstructions(0, """
            invoke-virtual {p0}, $BASE_BUILDER->getContext()Landroid/content/Context;
            move-result-object v0
            invoke-virtual {p0}, $BASE_BUILDER->getNotificationContent()$CONTENT
            move-result-object v1
            invoke-interface {v1}, $CONTENT->getBody()$JSON
            move-result-object v2
            invoke-static {v0, v1, v2}, $AVATARS->largeIcon(Landroid/content/Context;Ljava/lang/Object;$JSON)$BITMAP
            move-result-object v0
            if-nez v0, :morphe_avatar
            invoke-virtual {p0}, $EXPO_BUILDER->$preserved()$BITMAP
            move-result-object v0
            :morphe_avatar
            return-object v0
        """)
        builder.methods.remove(original)
        builder.methods.add(saved)
        builder.methods.add(wrapper)
    }
}
