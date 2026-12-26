// From Piracola/Pixiv-Patched v1.9.4 (https://github.com/Piracola/Pixiv-Patched), GPL-3.0.
// Modified for SledgeSune patches since 2026-12-25.
package app.sledgesune.extension.pixiv.downloader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DownloadResolverTest {

    private val metadata = WorkMetadata("153434155", "Rabbit legs", "HumanitY")

    @Test
    fun hashSuffixedIllustUrlIsAccepted() {
        val download = DownloadResolver.resolveUrls(
            metadata,
            listOf(
                "https://i.pximg.net/c/540x540_70/img-master/img/2026/12/19/21/00/33/" +
                    "153434155-5654ec199ab603c11b3d8a7299ebdb2a_p0_master1200.jpg"
            )
        )
        assertNotNull(download)
        val page = download!!.pages.single()
        assertEquals(0, page.pageIndex)
        assertEquals(
            "https://i.pximg.net/img-original/img/2026/12/19/21/00/33/" +
                "153434155-5654ec199ab603c11b3d8a7299ebdb2a_p0.jpg",
            page.originalUrl
        )
        assertEquals(
            "https://i.pximg.net/c/360x360_70/img-master/img/2026/12/19/21/00/33/" +
                "153434155-5654ec199ab603c11b3d8a7299ebdb2a_p0_square1200.jpg",
            page.thumbnailUrl
        )
    }

    @Test
    fun legacyFilenameWithoutRevisionStillWorks() {
        val download = DownloadResolver.resolveUrls(
            metadata.copy(id = "153434212"),
            listOf(
                "https://i.pximg.net/c/540x540_70/img-master/img/2026/12/19/19/20/00/" +
                    "153434212_p0_master1200.jpg"
            )
        )
        assertEquals(
            "https://i.pximg.net/img-original/img/2026/12/19/19/20/00/153434212_p0.jpg",
            download!!.pages.single().originalUrl
        )
    }

    @Test
    fun everyRevisedPageIsKeptAndSorted() {
        val base = "https://i.pximg.net/c/540x540_70/img-master/img/2026/12/19/21/00/25/"
        val download = DownloadResolver.resolveUrls(
            metadata.copy(id = "153434107"),
            listOf(
                base + "153434107-845036ed5e5164c8756c7aa9adfd727a_p2_master1200.jpg",
                base + "153434107-845036ed5e5164c8756c7aa9adfd727a_p0_master1200.jpg",
                base + "153434107-845036ed5e5164c8756c7aa9adfd727a_p1_master1200.jpg",
                base + "153434999-deadbeef_p0_master1200.jpg"
            )
        )
        assertNotNull(download)
        assertEquals("153434107", download!!.metadata.id)
        assertEquals(listOf(0, 1, 2), download.pages.map { it.pageIndex })
        assertTrue(download.pages.all { it.originalUrl.contains("-845036ed5e5164c8756c7aa9adfd727a_") })
        assertTrue(download.isComplete)
    }

    @Test
    fun pagesWithAGapStayVisibleButAreMarkedIncomplete() {
        val base = "https://i.pximg.net/img-original/img/2026/12/19/21/00/25/"
        val download = DownloadResolver.resolveUrls(
            metadata.copy(id = "153434107"),
            listOf(
                base + "153434107-845036_p0.jpg",
                base + "153434107-845036_p2.jpg"
            )
        )
        assertNotNull(download)
        assertEquals("153434107", download!!.metadata.id)
        assertEquals(listOf(0, 2), download.pages.map { it.pageIndex })
        assertFalse(download.isComplete)
    }

    @Test
    fun truncatedWalkMarksEvenContiguousPagesIncomplete() {
        val base = "https://i.pximg.net/img-original/img/2026/12/19/21/00/25/"
        val download = DownloadResolver.resolveUrls(
            metadata.copy(id = "153434107"),
            listOf(base + "153434107-845036_p0.jpg", base + "153434107-845036_p1.jpg"),
            walkTruncated = true
        )
        assertEquals(listOf(0, 1), download!!.pages.map { it.pageIndex })
        assertFalse(download.isComplete)
    }

    @Test
    fun foreignUgoiraStillDoesNotReplaceTheOwnersIllustPages() {
        val download = DownloadResolver.resolveUrls(
            metadata,
            listOf(
                "https://i.pximg.net/img-original/img/2026/12/19/21/00/33/" +
                    "153434155-5654ec_p0.jpg",
                "https://i.pximg.net/c/540x540_70/img-master/img/2026/12/13/01/32/26/" +
                    "153434381-abc123_ugoira0_master1200.jpg"
            )
        )
        assertNotNull(download)
        assertNull(download!!.archiveUrl)
        assertEquals("153434155", download.metadata.id)
        assertEquals(listOf(0), download.pages.map { it.pageIndex })
    }

    @Test
    fun foreignUgoiraIsNeverReturnedAsTheCurrentWorksArchive() {
        assertNull(
            DownloadResolver.resolveUrls(
                metadata,
                listOf(
                    "https://i.pximg.net/c/540x540_70/img-master/img/2026/12/13/01/32/26/" +
                        "153434381-abc123_ugoira0_master1200.jpg"
                )
            )
        )
        assertNull(
            DownloadResolver.resolveUrls(
                metadata,
                listOf("https://i.pximg.net/img-zip-ugoira/img/2026/12/13/01/32/26/153434381_ugoira600x600.zip")
            )
        )
    }

    @Test
    fun ambiguousFallbackDoesNotChooseTheWrongWork() {
        val base = "https://i.pximg.net/img-original/img/2026/12/19/21/00/25/"
        val download = DownloadResolver.resolveUrls(
            metadata.copy(id = "pixiv"),
            listOf(base + "111111_p0.jpg", base + "222222_p0.jpg")
        )
        assertNull(download)
    }

    @Test
    fun hashSuffixedArchiveUrlIsRecognised() {
        val download = DownloadResolver.resolveUrls(
            metadata.copy(id = "153434381"),
            listOf("https://i.pximg.net/img-zip-ugoira/img/2026/12/13/01/32/26/153434381-abc123_ugoira600x600.zip")
        )
        assertEquals(
            "https://i.pximg.net/img-zip-ugoira/img/2026/12/13/01/32/26/153434381-abc123_ugoira600x600.zip",
            download!!.archiveUrl
        )
        assertTrue(download.pages.isEmpty())
    }

    @Test
    fun hashSuffixedUgoiraPosterStillDerivesTheOwnersArchive() {
        val download = DownloadResolver.resolveUrls(
            metadata.copy(id = "153434381"),
            listOf(
                "https://i.pximg.net/c/540x540_70/img-master/img/2026/12/13/01/32/26/" +
                    "153434999-deadbeef_ugoira0_master1200.jpg",
                "https://i.pximg.net/c/540x540_70/img-master/img/2026/12/13/01/32/26/" +
                    "153434381-abc123_ugoira0_master1200.jpg"
            )
        )
        assertEquals(
            "https://i.pximg.net/img-zip-ugoira/img/2026/12/13/01/32/26/153434381_ugoira600x600.zip",
            download!!.archiveUrl
        )
    }

    @Test
    fun detailResponseKeepsHashSuffixedFilenamesVerbatim() {
        val body = """{
            "illust": {
                "id": 153434107,
                "title": "Rabbit legs",
                "page_count": 3,
                "user": {"name": "HumanitY"},
                "meta_pages": [
                    {"image_urls": {"square_medium": "https://i.pximg.net/c/540x540_10_webp/img-master/img/2026/12/19/21/00/25/153434107-845036_p0_square1200.jpg", "original": "https://i.pximg.net/img-original/img/2026/12/19/21/00/25/153434107-845036_p0.jpg"}},
                    {"image_urls": {"original": "https://i.pximg.net/img-original/img/2026/12/19/21/00/25/153434107-845036_p1.jpg"}},
                    {"image_urls": {"original": "https://i.pximg.net/img-original/img/2026/12/19/21/00/25/153434107-845036_p2.jpg"}}
                ]
            }
        }""".trimIndent()
        val download = DownloadResolver.resolveApiDetail(body, 153434107L)!!
        assertEquals("153434107", download.metadata.id)
        assertEquals("Rabbit legs", download.metadata.title)
        assertEquals("HumanitY", download.metadata.artist)
        assertEquals(listOf(0, 1, 2), download.pages.map { it.pageIndex })
        assertTrue(download.isComplete)
        assertEquals(
            "https://i.pximg.net/img-original/img/2026/12/19/21/00/25/153434107-845036_p1.jpg",
            download.pages[1].originalUrl
        )
        assertEquals(
            "https://i.pximg.net/c/540x540_10_webp/img-master/img/2026/12/19/21/00/25/153434107-845036_p0_square1200.jpg",
            download.pages[0].thumbnailUrl
        )
    }

    @Test
    fun detailResponseSupportsSinglePageAndMissingOriginalVariant() {
        val body = """{
            "illust": {
                "id": 153434200,
                "title": "one page",
                "user": {"name": "artist"},
                "meta_pages": [],
                "meta_single_page": {},
                "image_urls": {"large": "https://i.pximg.net/c/600x1200_90_webp/img-master/img/2026/12/19/20/00/00/153434200-cafe_p0_master1200.jpg"}
            }
        }""".trimIndent()
        val download = DownloadResolver.resolveApiDetail(body)!!
        assertEquals(1, download.pages.size)
        assertEquals(
            "https://i.pximg.net/img-original/img/2026/12/19/20/00/00/153434200-cafe_p0.jpg",
            download.pages.single().originalUrl
        )
    }

    @Test
    fun detailResponseDerivesUgoiraArchive() {
        val body = """{
            "illust": {
                "id": 153434381,
                "title": "animation",
                "type": "ugoira",
                "user": {"name": "artist"},
                "meta_pages": [],
                "meta_single_page": {"original_image_url": "https://i.pximg.net/img-original/img/2026/12/13/01/32/26/153434381-abc123_ugoira0.jpg"},
                "image_urls": {"large": "https://i.pximg.net/c/600x1200_90_webp/img-master/img/2026/12/13/01/32/26/153434381-abc123_ugoira0_master1200.jpg"}
            }
        }""".trimIndent()
        val download = DownloadResolver.resolveApiDetail(body)!!
        assertTrue(download.pages.isEmpty())
        assertEquals(
            "https://i.pximg.net/img-zip-ugoira/img/2026/12/13/01/32/26/153434381_ugoira600x600.zip",
            download.archiveUrl
        )
    }

    @Test
    fun detailResponseFlagsAMissingDeclaredPage() {
        val body = """{
            "illust": {
                "id": 153434200,
                "page_count": 3,
                "meta_pages": [
                    {"image_urls": {"original": "https://i.pximg.net/img-original/img/2026/12/19/20/00/00/153434200_p0.jpg"}},
                    {"image_urls": {"original": "https://i.pximg.net/img-original/img/2026/12/19/20/00/00/153434200_p1.jpg"}}
                ]
            }
        }""".trimIndent()
        val download = DownloadResolver.resolveApiDetail(body)!!
        assertEquals(2, download.pages.size)
        assertFalse(download.isComplete)
    }

    @Test
    fun detailResponseRejectsWrongWorkAndBrokenJson() {
        assertNull(DownloadResolver.resolveApiDetail("not json"))
        val body = """{"illust":{"id":123,"meta_pages":[{"image_urls":{"original":"https://i.pximg.net/img-original/img/a/123_p0.jpg"}}]}}"""
        assertNull(DownloadResolver.resolveApiDetail(body, 999L))
        assertNull(DownloadResolver.resolveApiDetail("""{"illust":{"id":123,"meta_pages":[{}]}}"""))
    }
}
