// From Piracola/Pixiv-Patched v1.9.4 (https://github.com/Piracola/Pixiv-Patched), GPL-3.0.
// Modified for SledgeSune patches since 2026-12-25.
package app.sledgesune.extension.pixiv.downloader

import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

internal object DownloadResolver {

    private const val PXIMG_ORIGIN = "https://i.pximg.net"
    private const val UGOIRA_ARCHIVE_DIR = "/img-zip-ugoira/img/"

    private val IMAGE_PATH = Regex(
        "^https?://([^/]+)/(?:[^/]+/)*img-(?:original|master)/img/(.+)/([^/]+)$",
        RegexOption.IGNORE_CASE
    )
    private val ARCHIVE_PATH = Regex(
        "^https?://([^/]+)/(?:[^/]+/)*img-zip-ugoira/(.+)/([^/]+)$",
        RegexOption.IGNORE_CASE
    )
    private val HOST = Regex("^https?://([^/]+)", RegexOption.IGNORE_CASE)
    private val ILLUST_FILE = Regex(
        "^(\\d+)(?:-[0-9a-z]+)?_p(\\d+)(?=$|[-_])",
        RegexOption.IGNORE_CASE
    )
    private val UGOIRA_STILL_FILE = Regex(
        "^(\\d+)(?:-[0-9a-z]+)?_ugoira\\d*(?=$|[-_])",
        RegexOption.IGNORE_CASE
    )
    private val UGOIRA_ARCHIVE_FILE = Regex(
        "^(\\d+)(?:-[0-9a-z]+)?_ugoira[^/]*$",
        RegexOption.IGNORE_CASE
    )
    private val UGOIRA_SIZE = Regex("_ugoira(\\d+)x(\\d+)", RegexOption.IGNORE_CASE)
    private val SAMPLE_SUFFIX = Regex(
        "_(?:master1200|square1200|thumb|small|medium|large)$",
        RegexOption.IGNORE_CASE
    )

    private enum class Kind { ILLUST, UGOIRA_STILL, UGOIRA_ARCHIVE }

    private data class ParsedImage(
        val kind: Kind,
        val id: String,
        val pageIndex: Int?,
        val uploadPath: String,
        val host: String,
        val originalUrl: String,
        val area: Int = 0
    )

    private data class ApiPage(
        val original: String?,
        val large: String?,
        val square: String?
    )

    /**
     * Parses Pixiv's own `/v1/illust/detail` JSON. The filenames are kept verbatim: Pixiv appends
     * edit revisions to them (`{id}-{hash}_p{page}`), and this path never has to understand them.
     */
    fun resolveApiDetail(body: String, expectedId: Long? = null): WorkDownload? {
        val illust = runCatching { JSONObject(body).optJSONObject("illust") }.getOrNull() ?: return null
        val id = illust.optLong("id", 0L)
        if (id <= 0L) return null
        if (expectedId != null && expectedId > 0L && id != expectedId) return null

        val metadata = WorkMetadata(
            id = id.toString(),
            title = jsonString(illust, "title") ?: "pixiv",
            artist = illust.optJSONObject("user")?.let { jsonString(it, "name") } ?: "artist"
        )

        val entries = apiPages(illust)
        val rawUrls = ArrayList<String>(entries.size * 3 + 8)
        entries.forEach { page ->
            listOf(page.original, page.large, page.square).forEach { if (!it.isNullOrBlank()) rawUrls.add(it) }
        }
        illust.optJSONObject("image_urls")?.let { addImageUrls(it, rawUrls) }
        illust.optJSONObject("meta_single_page")?.let {
            jsonString(it, "original_image_url")?.let(rawUrls::add)
        }

        resolveAnimation(metadata, rawUrls.mapNotNull(::parsePximgUrl))?.let { (workId, archiveUrl) ->
            return WorkDownload(metadata.copy(id = workId), emptyList(), archiveUrl)
        }

        if (entries.isEmpty()) return null
        val pages = ArrayList<PageItem>(entries.size)
        for ((index, page) in entries.withIndex()) {
            val original = toOriginalUrl(page.original) ?: toOriginalUrl(page.large) ?: return null
            val thumbnail = cleanUrl(page.square) ?: squarePreviewUrl(original)
            pages.add(PageItem(pageIndex = index, originalUrl = original, thumbnailUrl = thumbnail))
        }
        val declaredPages = illust.optInt("page_count", 0)
        return WorkDownload(metadata, pages, isComplete = declaredPages <= 0 || pages.size == declaredPages)
    }

    /**
     * Fallback for a work whose detail response was not observed. Only URL values are inspected, and
     * the filename parser accepts both `{id}_p{n}` and `{id}-{hash}_p{n}` (plus unknown suffixes).
     */
    fun resolveUrls(metadata: WorkMetadata, urls: Collection<String>, walkTruncated: Boolean = false): WorkDownload? {
        val parsed = urls.mapNotNull(::parsePximgUrl)
        resolveAnimation(metadata, parsed)?.let { (workId, archiveUrl) ->
            return WorkDownload(metadata.copy(id = workId), emptyList(), archiveUrl)
        }

        val images = parsed.filter { it.kind == Kind.ILLUST && it.pageIndex != null }
        if (images.isEmpty()) return null
        val byId = images.groupBy { it.id }
        val own = metadata.id.takeIf { it != "pixiv" }?.let(byId::get)
        val chosen = when {
            own != null -> own
            byId.size == 1 -> byId.values.first()
            else -> {
                val most = byId.values.maxOf { it.size }
                val winners = byId.values.filter { it.size == most }
                if (winners.size != 1) return null
                winners.first()
            }
        }
        val pageByIndex = sortedMapOf<Int, ParsedImage>()
        for (image in chosen) pageByIndex.putIfAbsent(image.pageIndex!!, image)
        if (pageByIndex.isEmpty()) return null
        val id = chosen.first().id
        val pages = pageByIndex.map { (index, image) ->
            PageItem(index, image.originalUrl, squarePreviewUrl(image.originalUrl))
        }
        val contiguous = pageByIndex.firstKey() == 0 && pageByIndex.size == pageByIndex.lastKey() + 1
        return WorkDownload(metadata.copy(id = id), pages, isComplete = !walkTruncated && contiguous)
    }

    private fun apiPages(illust: JSONObject): List<ApiPage> {
        val pages = ArrayList<ApiPage>()
        val metaPages = illust.optJSONArray("meta_pages")
        if (metaPages != null) {
            for (index in 0 until metaPages.length()) {
                val page = metaPages.optJSONObject(index) ?: continue
                val urls = page.optJSONObject("image_urls") ?: continue
                pages.add(
                    ApiPage(
                        original = jsonString(urls, "original"),
                        large = jsonString(urls, "large"),
                        square = jsonString(urls, "square_medium")
                    )
                )
            }
        }
        if (pages.isNotEmpty()) return pages

        val main = illust.optJSONObject("image_urls")
        val single = illust.optJSONObject("meta_single_page")
        val original = single?.let { jsonString(it, "original_image_url") }
        val large = main?.let { jsonString(it, "large") }
        if (original != null || large != null) {
            pages.add(
                ApiPage(
                    original = original,
                    large = large,
                    square = main?.let { jsonString(it, "square_medium") }
                )
            )
        }
        return pages
    }

    private fun addImageUrls(urls: JSONObject, out: MutableList<String>) {
        for (key in listOf("square_medium", "medium", "large")) {
            jsonString(urls, key)?.let(out::add)
        }
    }

    private fun resolveAnimation(
        metadata: WorkMetadata,
        parsed: List<ParsedImage>
    ): Pair<String, String>? {
        val archives = parsed.filter { it.kind == Kind.UGOIRA_ARCHIVE && it.id == metadata.id }
        archives.maxByOrNull { it.area }?.let { return it.id to it.originalUrl }

        val still = parsed
            .filter { it.kind == Kind.UGOIRA_STILL && it.id == metadata.id }
            .distinctBy { it.id to it.uploadPath }
            .firstOrNull() ?: return null
        val archiveUrl = "https://${still.host}$UGOIRA_ARCHIVE_DIR${still.uploadPath}/${still.id}_ugoira600x600.zip"
        return still.id to archiveUrl
    }

    private fun parsePximgUrl(raw: String): ParsedImage? {
        val clean = cleanUrl(raw) ?: return null
        val host = hostOf(clean) ?: return null
        if (!isPximgHost(host)) return null

        ARCHIVE_PATH.matchEntire(clean)?.let { match ->
            val uploadPath = match.groupValues[2]
            val filename = match.groupValues[3]
            val stem = stemOf(filename)
            val name = UGOIRA_ARCHIVE_FILE.matchEntire(stem) ?: return null
            return ParsedImage(
                kind = Kind.UGOIRA_ARCHIVE,
                id = name.groupValues[1],
                pageIndex = null,
                uploadPath = uploadPath,
                host = host,
                originalUrl = clean,
                area = archiveArea(stem)
            )
        }

        val match = IMAGE_PATH.matchEntire(clean) ?: return null
        val uploadPath = match.groupValues[2]
        val filename = match.groupValues[3]
        val stem = stemOf(filename)
        UGOIRA_STILL_FILE.find(stem)?.let { name ->
            return ParsedImage(
                kind = Kind.UGOIRA_STILL,
                id = name.groupValues[1],
                pageIndex = null,
                uploadPath = uploadPath,
                host = host,
                originalUrl = normalizeOriginalUrl(host, uploadPath, stem, filename) ?: clean
            )
        }
        val name = ILLUST_FILE.find(stem) ?: return null
        val original = normalizeOriginalUrl(host, uploadPath, stem, filename) ?: return null
        return ParsedImage(
            kind = Kind.ILLUST,
            id = name.groupValues[1],
            pageIndex = name.groupValues[2].toIntOrNull(),
            uploadPath = uploadPath,
            host = host,
            originalUrl = original
        )
    }

    private fun normalizeOriginalUrl(host: String, uploadPath: String, stem: String, filename: String): String? {
        var base = stem
        while (true) {
            val next = base.replace(SAMPLE_SUFFIX, "")
            if (next == base) break
            base = next
        }
        if (base.isBlank()) return null
        val dot = filename.lastIndexOf('.')
        val ext = if (dot > 0) filename.substring(dot + 1).lowercase(Locale.ROOT) else "jpg"
        return "https://$host/img-original/img/$uploadPath/$base.$ext"
    }

    private fun toOriginalUrl(raw: String?): String? {
        val clean = cleanUrl(raw) ?: return null
        val host = hostOf(clean) ?: return null
        if (!isPximgHost(host)) return null
        val lower = clean.lowercase(Locale.ROOT)
        val originalMarker = "/img-original/img/"
        val masterMarker = "/img-master/img/"
        val marker = when {
            lower.contains(originalMarker) -> originalMarker
            lower.contains(masterMarker) -> masterMarker
            else -> return null
        }
        val path = clean.substring(clean.indexOf(marker, 0, ignoreCase = true) + marker.length)
        val slash = path.lastIndexOf('/')
        if (slash < 0) return null
        val filename = path.substring(slash + 1)
        val uploadPath = path.substring(0, slash)
        return normalizeOriginalUrl(host, uploadPath, stemOf(filename), filename)
    }

    private fun squarePreviewUrl(original: String): String? {
        val lower = original.lowercase(Locale.ROOT)
        val marker = "/img-original/"
        val index = lower.indexOf(marker)
        if (index < 0) return null
        val path = original.substring(index + marker.length)
        val slash = path.lastIndexOf('/')
        if (slash < 0) return null
        val name = path.substring(slash + 1)
        val dot = name.lastIndexOf('.')
        if (dot <= 0) return null
        val base = name.substring(0, dot)
        val ext = name.substring(dot)
        return "$PXIMG_ORIGIN/c/360x360_70/img-master/${path.substring(0, slash + 1)}${base}_square1200$ext"
    }

    private fun cleanUrl(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        var url = raw.trim()
        val cut = url.indexOfFirst { it == '?' || it == '#' }
        if (cut >= 0) url = url.substring(0, cut)
        return url.takeIf {
            it.startsWith("https://", ignoreCase = true) || it.startsWith("http://", ignoreCase = true)
        }
    }

    private fun hostOf(url: String): String? =
        HOST.find(url)?.groupValues?.get(1)?.lowercase(Locale.ROOT)

    private fun isPximgHost(host: String): Boolean = host == "pximg.net" || host.endsWith(".pximg.net")

    private fun stemOf(filename: String): String {
        val dot = filename.lastIndexOf('.')
        return if (dot > 0) filename.substring(0, dot) else filename
    }

    private fun archiveArea(name: String): Int {
        val size = UGOIRA_SIZE.find(name) ?: return 0
        return (size.groupValues[1].toIntOrNull() ?: 0) * (size.groupValues[2].toIntOrNull() ?: 0)
    }

    private fun jsonString(obj: JSONObject, key: String): String? =
        obj.optString(key).takeIf { it.isNotBlank() && it != "null" }
}
