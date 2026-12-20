package app.v1b3harshal.patches.imou.telemetry

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.v1b3harshal.patches.imou.shared.Constants.COMPATIBILITY_IMOU
import app.v1b3harshal.patches.imou.shared.mutableImouMethod
import app.v1b3harshal.patches.imou.shared.replaceImouBody
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

/**
 * Silences app-owned telemetry sinks and drops silent promotional pushes while
 * preserving force-popups, alerts, property pushes, alarms/rings/SOS and normal
 * FCM notifications.
 */
@Suppress("unused")
val imouTelemetryPushFilterPatch = bytecodePatch(
    name = "Block telemetry and promo pushes",
    description = "No-ops the app telemetry sinks and drops silent promotional push "
        + "messages in Imou Life 10.10.0.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_IMOU)

    execute {
        val voids = listOf(
            Triple("Lsi/f;", "a", "Lcom/mm/android/mobilecommon/jjevent/bean/AppStartupTouristBean;"),
            Triple("Lsi/f\$a;", "run", ""),
            Triple("Lsi/f\$b;", "run", ""),
            Triple("Lsi/l;", "c", "Ljava/lang/String;JJLjava/lang/Object;Ljava/lang/String;"),
            Triple("Lsi/l;", "d", "Ljava/lang/String;JJLjava/lang/String;Ljava/lang/String;"),
            Triple("Lsi/l;", "e", "Ljava/lang/String;JJLorg/json/JSONObject;Ljava/lang/String;"),
            Triple("Lsi/l;", "h", "Ljava/lang/String;Ljava/lang/String;"),
            Triple("Lsi/o;", "a", "Landroid/view/View;Ljava/lang/String;"),
        )
        for ((descriptor, name, params) in voids) {
            mutableImouMethod(descriptor, name, params, "V").replaceImouBody("return-void")
        }

        // Push arrival gate inside Eh/d$a.a(Context, Fh/a, String).
        val holder = mutableClassDefBy("LEh/d\$a;")
        val pushParam = "Lcom/lc/push/api/IPushMessage;"
        val helper = holder.addMethod(
            name = "y",
            accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
            returnType = "Z",
            parameters = listOf(pushParam),
            smali = """
                const/4 v0, 0x0

                if-nez p0, :nonnull

                return v0

                :nonnull
                invoke-interface {p0}, Lcom/lc/push/api/IPushMessage;->getNotificationForceBody()Lcom/lc/push/bean/NotificationForceBody;
                move-result-object v1
                if-eqz v1, :force_ok

                return v0

                :force_ok
                invoke-interface {p0}, Lcom/lc/push/api/IPushMessage;->showNotice()Z
                move-result v1
                if-eqz v1, :notice_ok

                return v0

                :notice_ok
                invoke-interface {p0}, Lcom/lc/push/api/IPushMessage;->msgType()Ljava/lang/String;
                move-result-object v1
                if-eqz v1, :icon

                const-string v2, "property"
                invoke-virtual {v2, v1}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
                move-result v2
                if-eqz v2, :activity

                return v0

                :activity
                const-string v2, "activityMessage"
                invoke-virtual {v2, v1}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
                move-result v2
                if-eqz v2, :coupon

                goto :drop

                :coupon
                const-string v2, "couponMessage"
                invoke-virtual {v2, v1}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
                move-result v2
                if-eqz v2, :icon

                goto :drop

                :icon
                invoke-interface {p0}, Lcom/lc/push/api/IPushMessage;->msgIconType()Ljava/lang/String;
                move-result-object v1
                if-eqz v1, :icon_named

                return v0

                :icon_named
                const-string v2, "msg_icon_ad"
                invoke-virtual {v2, v1}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
                move-result v2
                if-eqz v2, :keep

                goto :drop

                :keep
                return v0

                :drop
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )

        val arrival = mutableImouMethod(
            "LEh/d\$a;",
            "a",
            "Landroid/content/Context;LFh/a;Ljava/lang/String;",
            "V",
        )
        val notifySink = "LWh/h;->e(Lcom/lc/push/api/IPushMessage;)V"
        val notifyIndex = arrival.implementation!!.instructions.indexOfFirst { insn ->
            insn is ReferenceInstruction && insn.reference.toString() == notifySink
        }
        check(notifyIndex >= 0) { "Imou push delivery call not found" }
        arrival.addInstructionsWithLabels(
            notifyIndex,
            """
                invoke-static {p1}, LEh/d${"$"}a;->y(Lcom/lc/push/api/IPushMessage;)Z
                move-result v0
                if-eqz v0, :allow
                return-void
            """.trimIndent(),
            ExternalLabel("allow", arrival.getInstruction(notifyIndex)),
        )
        check(helper.name == "y")
    }
}
