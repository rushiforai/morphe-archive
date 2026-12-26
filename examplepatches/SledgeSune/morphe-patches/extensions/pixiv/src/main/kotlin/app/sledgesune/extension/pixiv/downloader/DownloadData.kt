// From Piracola/Pixiv-Patched v1.9.4 (https://github.com/Piracola/Pixiv-Patched), GPL-3.0.
// Modified for SledgeSune patches since 2026-12-25.
package app.sledgesune.extension.pixiv.downloader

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
