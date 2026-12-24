package app.morphe.extension.shared.patches

import android.app.NotificationChannel
import android.app.NotificationChannelGroup
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.ResourceType
import app.morphe.extension.shared.ResourceUtils

/**
 * Creates Photos' notification channels at startup. On a fresh install, Android 14+ otherwise
 * throws "invalid notification channel" from UserInitiatedBackupJobService before Photos makes
 * backup_1_progress itself.
 */
object NotificationChannelHelper {
    private const val PROGRESS_CHANNEL = "backup_1_progress"

    private enum class Group(val id: String, val nameRes: String, val fallbackName: String) {
        BACKUP("backup", "photos_notificationchannels_backup_channels_group", "Backup"),
        MEMORIES("memories", "photos_notificationchannels_new_memories_channel", "Memories"),
        ASSISTANT("assistant", "photos_notificationchannels_assistant_channels_group", "Assistant"),
        SHARING("sharing", "photos_notificationchannels_sharing_channel", "Sharing"),
    }

    private enum class Importance {
        LOW,
        DEFAULT,
        HIGH,
    }

    private data class Channel(
        val id: String,
        val nameRes: String,
        val fallbackName: String,
        val importance: Importance,
        val group: Group?,
        val showBadge: Boolean,
    )

    private val CHANNELS =
        listOf(
            Channel(
                PROGRESS_CHANNEL,
                "photos_notificationchannels_backup_progress_channel",
                "Backup",
                Importance.LOW,
                Group.BACKUP,
                false,
            ),
            Channel(
                "backup_2_suggestions",
                "photos_notificationchannels_backup_suggestions_channel",
                "Backup suggestions",
                Importance.DEFAULT,
                Group.BACKUP,
                true,
            ),
            Channel(
                "backup_3_alerts",
                "photos_notificationchannels_backup_alerts_channel",
                "Backup alerts",
                Importance.HIGH,
                Group.BACKUP,
                true,
            ),
            Channel(
                "backup_4_new_volume",
                "photos_notificationchannels_backup_new_removable_drive_channel",
                "Removable storage",
                Importance.HIGH,
                Group.BACKUP,
                true,
            ),
            Channel(
                "restore",
                "photos_notificationchannels_restore_channel",
                "Restore",
                Importance.LOW,
                null,
                false,
            ),
            Channel(
                "creations",
                "photos_notificationchannels_creations_channel",
                "Creations",
                Importance.LOW,
                Group.ASSISTANT,
                true,
            ),
            Channel(
                "sharing",
                "photos_notificationchannels_sharing_channel",
                "Sharing",
                Importance.DEFAULT,
                Group.SHARING,
                true,
            ),
            Channel(
                "other",
                "photos_notificationchannels_other_channel",
                "Other",
                Importance.LOW,
                null,
                false,
            ),
            Channel(
                "download",
                "photos_notificationchannels_download_channel",
                "Download",
                Importance.LOW,
                null,
                false,
            ),
            Channel(
                "video_boost",
                "photos_notificationchannels_video_boost_channel",
                "Video Boost",
                Importance.LOW,
                null,
                false,
            ),
            Channel(
                "free_up_space",
                "photos_notificationchannels_free_up_space_channel",
                "Free up space",
                Importance.LOW,
                null,
                false,
            ),
            Channel(
                "new_memories",
                "photos_notificationchannels_new_memories_channel",
                "Memories",
                Importance.DEFAULT,
                null,
                true,
            ),
        )

    @Volatile private var seeded = false

    @JvmStatic
    @Synchronized
    fun ensureChannels(context: Context) {
        if (seeded || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        runCatching { seeded = createChannels(context) }
            .onFailure {
                Logger.printException({ "Failed to initialize notification channels" }, it)
            }
    }

    // True once the channels exist; Photos having made the progress channel means it made all.
    @RequiresApi(Build.VERSION_CODES.O)
    private fun createChannels(context: Context): Boolean {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return false
        if (manager.getNotificationChannel(PROGRESS_CHANNEL) != null) return true
        runCatching {
                Group.entries.forEach {
                    manager.createNotificationChannelGroup(
                        NotificationChannelGroup(it.id, label(context, it.nameRes, it.fallbackName))
                    )
                }
            }
            .onFailure {
                Logger.printDebug { "Could not create notification channel groups: ${it.message}" }
            }
        CHANNELS.filter { manager.getNotificationChannel(it.id) == null }
            .forEach { channel ->
                runCatching { manager.createNotificationChannel(toPlatform(context, channel)) }
                    .onFailure {
                        Logger.printDebug {
                            "Failed to create channel ${channel.id}: ${it.message}"
                        }
                    }
            }
        Logger.printInfo { "Seeded Google Photos notification channels on fresh install" }
        return true
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun toPlatform(context: Context, channel: Channel): NotificationChannel {
        val importance =
            when (channel.importance) {
                Importance.LOW -> NotificationManager.IMPORTANCE_LOW
                Importance.DEFAULT -> NotificationManager.IMPORTANCE_DEFAULT
                Importance.HIGH -> NotificationManager.IMPORTANCE_HIGH
            }
        return NotificationChannel(
                channel.id,
                label(context, channel.nameRes, channel.fallbackName),
                importance,
            )
            .apply {
                channel.group?.let { group = it.id }
                setShowBadge(channel.showBadge)
            }
    }

    private fun label(context: Context, resName: String, fallback: String): String {
        val resolved =
            runCatching {
                    ResourceUtils.getIdentifier(context, ResourceType.STRING, resName)
                        .takeIf { it != 0 }
                        ?.let(context::getString)
                }
                .getOrNull()
        return resolved ?: fallback
    }
}
