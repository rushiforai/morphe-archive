package app.bensonheimer.backup

import java.io.IOException
import java.net.URI
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull

class WebDavFoldersTest {
    private val root = "https://cloud.example.org/remote.php/dav/files/anna/"
    private val current = URI.create(root + "My%20Planner/")
    private val collection = "<d:resourcetype><d:collection/></d:resourcetype>"

    private fun properties(type: String = collection, code: Int = 200) = """
        <d:propstat><d:prop>$type</d:prop><d:status>HTTP/1.1 $code Status</d:status></d:propstat>
    """

    private fun response(href: String, props: String = properties()) = """
        <d:response><d:href>$href</d:href>$props</d:response>
    """

    private fun listing(vararg entries: String) = WebDavFolders.parse(current, """
        <d:multistatus xmlns:d="DAV:" xmlns:x="urn:other">${entries.joinToString("")}</d:multistatus>
    """.trimIndent().byteInputStream())

    @Test
    fun `manual and selected paths encode each name exactly once`() {
        val path = WebDavPath(root.dropLast(1), "/My Planner/Ö + 50% #1?/", "sync + new.realm")
        assertEquals(root, path.root)
        assertEquals("My Planner/Ö + 50% #1?", path.folder)
        assertEquals(root + "My%20Planner/%C3%96%20+%2050%25%20%231%3F/sync%20+%20new.realm", path.url)
        val restored = WebDavPath.saved(root, path.url)
        assertEquals(path.folder, restored.folder)
        assertEquals(path.name, restored.name)
        assertEquals(path.url, restored.url)
        assertEquals(root + "sync.realm", WebDavPath(root, "/", WebDavPath.DEFAULT_FILE).url)
        assertEquals(root + "%2520/sync.realm", WebDavPath(root, "%20", WebDavPath.DEFAULT_FILE).url)
    }

    @Test
    fun `existing file URLs preserve custom names and establish a scoped browsing root`() {
        val url = root + "Old%20Folder/backup%2Ddb%20%2B%20work.realm"
        val path = WebDavPath.saved(null, url)
        assertEquals(root + "Old%20Folder/", path.root)
        assertEquals("", path.folder)
        assertEquals("backup-db + work.realm", path.name)
        assertEquals(url, path.url)
        assertFailsWith<IllegalArgumentException> { WebDavPath.saved(root + "other/", url) }
        assertFailsWith<IllegalArgumentException> { WebDavPath.saved(root, url + "?query") }
        assertFailsWith<IllegalArgumentException> { WebDavPath.saved(null, url + "#fragment") }
    }

    @Test
    fun `invalid servers folders and filenames cannot change the destination`() {
        for (invalid in listOf(
            "http://cloud.example.org/", "https://bad@cloud.example.org", "https://cloud.example.org:70000/",
            root + "?query", root + "#fragment", root + "a%2fb", root + "%2e.", root + "%5c", root + "%00"
        )) assertFailsWith<IllegalArgumentException>(invalid) { WebDavPath(invalid, "", "sync.realm") }
        for (path in listOf(".", "../other", "school/../other", "school//other", "a\\b", "a\nb")) {
            assertFailsWith<IllegalArgumentException>(path) { WebDavPath(root, path, "sync.realm") }
        }
        for (name in listOf("", ".", "..", "a/b", "a\\b", "\r")) {
            assertFailsWith<IllegalArgumentException>(name) { WebDavPath(root, "", name) }
        }
    }

    @Test
    fun `only direct child folders with successful resource types appear once`() {
        val path = current.rawPath
        val folders = listing(
            response(path), response("../"), response("zeta/"), response(path + "zeta/"),
            response("https://CLOUD.example.org:443" + path + "Art%20%26%20Music/"),
            response(path + "%C3%96sterreich%20+%20CH"), response("Math&amp;Science/"),
            response("sync.realm", properties("<d:resourcetype/>")),
            response("denied/", properties(code = 403) + properties("<d:displayname>ok</d:displayname>")),
            response("./Books/", properties(code = 404) + properties()),
            response("wrong/", properties("<d:resourcetype><x:collection/></d:resourcetype>")),
            response("nested/", properties("<x:a>$collection</x:a>"))
        )
        assertEquals(listOf("Art & Music", "Books", "Math&Science", "zeta", "Österreich + CH"), folders)
        assertEquals(emptyList(), listing(response(path)))
    }

    @Test
    fun `reject foreign links traversal and non-child URLs`() {
        for (href in listOf(
            "https://other.invalid" + current.rawPath + "sub/", "http://cloud.example.org" + current.rawPath + "sub/",
            "https://cloud.example.org:444" + current.rawPath + "sub/", "//cloud.example.org/sub/",
            "https://user@cloud.example.org" + current.rawPath + "sub/", "/sibling/", current.rawPath + "a/b/",
            "folder#fragment", "folder?token", "%2e./", "a%2Fb/", "%5C/", "a%00b", "bad%2", "file:sub/",
            "a/../sibling/", "../sibling/", "a//", "\\other", "a%0Ab", "%FF", "https:invalid"
        )) assertNull(WebDavPath.child(current, href), href)
    }

    @Test
    fun `listing errors leave a manually entered path unchanged`() {
        val destination = WebDavPath(root, "Math/Assignments", "sync.realm")
        for (status in listOf(301, 401, 403, 404, 405, 500)) {
            var error: String? = null
            val request = WebDavFolders(destination) { folders, reason ->
                assertNull(folders)
                error = reason
            }
            request.response(status, "Access denied".byteInputStream())
            assertFalse(error.isNullOrBlank())
            assertEquals(root + "Math/Assignments/sync.realm", destination.url)
        }
    }

    @Test
    fun `malformed unsafe and excessive listings fail closed`() {
        val entry = response("folder/")
        for (xml in listOf(
            "<html/>", "<multistatus/>", "<d:multistatus xmlns:d='DAV:'>$entry",
            "<!DOCTYPE d:multistatus [<!ENTITY x 'unsafe'>]><d:multistatus xmlns:d='DAV:'>$entry</d:multistatus>",
            "<d:multistatus xmlns:d='DAV:'>$entry" + "<n>".repeat(33) + "</n>".repeat(33) + "</d:multistatus>",
            "<d:multistatus xmlns:d='DAV:'>$entry</d:multistatus>" + " ".repeat(2 * 1024 * 1024)
        )) assertFailsWith<IOException> { WebDavFolders.parse(current, xml.byteInputStream()) }
        assertFailsWith<IOException> { listing(*(0..500).map { response("f$it/") }.toTypedArray()) }
    }
}
