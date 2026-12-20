package app.morphe.extension.pixiv.downloader

internal data class PageItem(
    val pageIndex: Int,
    val originalUrl: String,
    val thumbnailUrl: String?,
    var isSelected: Boolean = true
)

internal data class WorkMetadata(
    val id: String,
    val title: String,
    val artist: String
)

internal data class WorkDownload(
    val metadata: WorkMetadata,
    val pages: List<PageItem>,
    val archiveUrl: String? = null,
    val isComplete: Boolean = true
)
