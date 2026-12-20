package com.sarp.tiktokliquidglass

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import org.json.JSONObject
import java.util.concurrent.Executors

/**
 * MergenV2 Cloud Sync & Community Preset Hub client.
 * Zero-dependency REST integration talking directly to `users/{uid}/mergen_configs/tiktok_v2`
 * and `mergen_presets/{code}` using [MergenCoreAuth]'s authenticated HTTP helpers.
 */
object MergenCloudSync {

    private const val TAG = "TikTokLiquidGlass"
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val CODE_REGEX = Regex("^[A-Z0-9]{6}$")

    fun normalizePresetCode(raw: String): String =
        raw.trim()
            .uppercase()
            .replace(Regex("^MRG[-_:\\s]*"), "")
            .replace(Regex("[^A-Z0-9]"), "")
            .take(6)

    fun isValidPresetCode(code: String): Boolean = CODE_REGEX.matches(code)

    fun pushConfigAsync(context: Context, callback: (Boolean, String) -> Unit) {
        val appCtx = context.applicationContext
        executor.execute {
            val res = pushConfigBlocking(appCtx)
            mainHandler.post { callback(res.first, res.second) }
        }
    }

    fun pullConfigAsync(
        context: Context,
        force: Boolean = true,
        callback: (Boolean, String) -> Unit
    ) {
        val appCtx = context.applicationContext
        executor.execute {
            val res = pullConfigBlocking(appCtx, force)
            mainHandler.post { callback(res.first, res.second) }
        }
    }

    fun pullIfNewerAsync(context: Context) {
        val appCtx = context.applicationContext
        if (!MergenCoreAuth.isAuthenticated(appCtx)) return
        executor.execute {
            try {
                pullConfigBlocking(appCtx, force = false)
            } catch (t: Throwable) {
                Log.w(TAG, "Silent cloud config pull failed", t)
            }
        }
    }

    fun importPresetByCodeAsync(
        context: Context,
        rawCode: String,
        callback: (Boolean, String) -> Unit
    ) {
        val appCtx = context.applicationContext
        val code = normalizePresetCode(rawCode)
        if (!isValidPresetCode(code)) {
            mainHandler.post {
                callback(
                    false,
                    MergenStrings.t(
                        appCtx,
                        "Geçersiz kod. 6 haneli harf/rakam girin (ör. A7K92M).",
                        "Invalid code. Enter a 6-character alphanumeric code."
                    )
                )
            }
            return
        }

        executor.execute {
            val (httpCode, doc) = MergenCoreAuth.firestoreGetBlocking("mergen_presets/$code")
            if (httpCode == 404 || doc == null) {
                mainHandler.post {
                    callback(
                        false,
                        MergenStrings.t(
                            appCtx,
                            "$code kodlu preset bulunamadı.",
                            "Preset $code was not found."
                        )
                    )
                }
                return@execute
            }
            if (httpCode !in 200..299) {
                mainHandler.post {
                    callback(
                        false,
                        MergenStrings.t(
                            appCtx,
                            "Preset indirilemedi (HTTP $httpCode).",
                            "Failed to download preset (HTTP $httpCode)."
                        )
                    )
                }
                return@execute
            }

            val cfg = doc.optJSONObject("config")
            if (cfg == null) {
                mainHandler.post {
                    callback(
                        false,
                        MergenStrings.t(
                            appCtx,
                            "Preset yapılandırması bozuk.",
                            "Preset payload is malformed."
                        )
                    )
                }
                return@execute
            }

            mainHandler.post {
                MergenPrefs.applyConfigJson(appCtx, cfg, notify = true)
                MergenPrefs.setLastPresetCode(appCtx, code)
                LiquidGlassController.refreshAllTrackedActivities()
                val title = doc.optString("title", code).ifBlank { code }
                val author = doc.optString("authorHandle", "").trim()
                val msg = if (author.isNotBlank()) {
                    MergenStrings.t(
                        appCtx,
                        "Preset uygulandı: $title (@$author)",
                        "Applied preset: $title (@$author)"
                    )
                } else {
                    MergenStrings.t(appCtx, "Preset uygulandı: $title", "Applied preset: $title")
                }
                callback(true, msg)
            }
        }
    }

    private fun pushConfigBlocking(context: Context): Pair<Boolean, String> {
        val session = MergenCoreAuth.refreshSessionIfNeededBlocking(context)
            ?: return false to MergenStrings.t(
                context,
                "Bulut senkronizasyonu için önce MergenCore ile giriş yapın.",
                "Sign in with MergenCore first to push cloud config."
            )

        val payload = MergenPrefs.exportConfigJson(context)
        val updatedAt = payload.optString("updatedAt")
        val code = MergenCoreAuth.firestorePatchBlocking(
            documentPath = "users/${session.uid}/mergen_configs/tiktok_v2",
            data = payload,
            bearerToken = session.idToken
        )
        return if (code in 200..299) {
            if (updatedAt.isNotBlank()) {
                MergenPrefs.setCloudUpdatedAt(context, updatedAt)
            }
            true to MergenStrings.t(
                context,
                "Ayarlar MergenCore bulutuna kaydedildi.",
                "Settings synced to MergenCore cloud."
            )
        } else {
            false to MergenStrings.t(
                context,
                "Bulut kaydı başarısız (HTTP $code).",
                "Cloud sync push failed (HTTP $code)."
            )
        }
    }

    private fun pullConfigBlocking(context: Context, force: Boolean): Pair<Boolean, String> {
        val session = MergenCoreAuth.refreshSessionIfNeededBlocking(context)
            ?: return false to MergenStrings.t(
                context,
                "Bulut verisi çekmek için MergenCore oturumu gerekli.",
                "MergenCore sign-in required to pull cloud config."
            )

        val (httpCode, doc) = MergenCoreAuth.firestoreGetBlocking(
            documentPath = "users/${session.uid}/mergen_configs/tiktok_v2",
            bearerToken = session.idToken
        )
        if (httpCode == 404 || doc == null) {
            return false to MergenStrings.t(
                context,
                "Bulutta henüz kayıtlı Mergen Studio yedeği yok.",
                "No Mergen Studio backup saved in cloud yet."
            )
        }
        if (httpCode !in 200..299) {
            return false to MergenStrings.t(
                context,
                "Bulut verisi okunamadı (HTTP $httpCode).",
                "Failed to fetch cloud config (HTTP $httpCode)."
            )
        }

        val remoteUpdatedAt = doc.optString("updatedAt", "")
        val localUpdatedAt = MergenPrefs.getCloudUpdatedAt(context)
        if (!force && remoteUpdatedAt.isNotBlank() && remoteUpdatedAt <= localUpdatedAt) {
            return true to MergenStrings.t(context, "Ayarlar zaten güncel.", "Config already up to date.")
        }

        mainHandler.post {
            MergenPrefs.applyConfigJson(context, doc, notify = true)
            if (remoteUpdatedAt.isNotBlank()) {
                MergenPrefs.setCloudUpdatedAt(context, remoteUpdatedAt)
            }
            LiquidGlassController.refreshAllTrackedActivities()
        }
        return true to MergenStrings.t(
            context,
            "Mergen Studio bulut ayarları cihaza uygulandı.",
            "Applied Mergen Studio cloud settings."
        )
    }
}
