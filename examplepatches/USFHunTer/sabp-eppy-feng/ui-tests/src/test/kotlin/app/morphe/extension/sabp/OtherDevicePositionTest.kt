package app.morphe.extension.sabp

import ak.alizandro.smartaudiobookplayer.BookDataBackup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.InvalidClassException
import java.io.ObjectOutputStream

/** Other devices' positions: naming this device, reading the book folder's position files, and choosing one to offer. */
class OtherDevicePositionTest {
    private fun bytes(o: Any) = ByteArrayOutputStream().also { ObjectOutputStream(it).use { s -> s.writeObject(o) } }.toByteArray()

    private fun there(file: String, sec: Int, at: Long) = OtherDevicePosition(file, sec, at)

    @Test
    fun readsSabpsBackup() {
        val p = OtherDevicePosition.parse(ByteArrayInputStream(bytes(BookDataBackup("Part 2.m4b", 3725, 1_700_000_000_000L))))!!
        assertEquals("Part 2.m4b", p.fileName)
        assertEquals(3725, p.seconds)
        assertEquals(1_700_000_000_000L, p.lastPlayed)
    }

    @Test
    fun noFileNameMeansNothingToOffer() {
        assertNull(OtherDevicePosition.parse(ByteArrayInputStream(bytes(BookDataBackup(null, 10, 5L)))))
    }

    @Test
    fun refusesAnythingButSabpsClassesAndPlainValues() {
        try {
            OtherDevicePosition.parse(ByteArrayInputStream(bytes(java.util.HashMap<String, String>())))
            throw AssertionError("a HashMap was deserialised")
        } catch (e: InvalidClassException) {
            // expected
        }
        assertTrue(OtherDevicePosition.allowed("ak.alizandro.smartaudiobookplayer.EqualizerLevels"))
        assertTrue(OtherDevicePosition.allowed("[S"))
        assertFalse(OtherDevicePosition.allowed("java.util.HashMap"))
        assertFalse(OtherDevicePosition.allowed("[Ljava.lang.Object;"))
    }

    @Test
    fun offersOnlyTheOtherDevicesPositionElsewhere() {
        val saved = 1_000L // this device's last save of the file
        fun cmp(t: OtherDevicePosition?, savedHere: Long? = saved) = OtherDevicePosition.compare("a.mp3", 100, savedHere, t)
        assertEquals("written here", OtherDevicePosition.MINE, cmp(there("a.mp3", 900, saved)))
        assertEquals("within 30 s", OtherDevicePosition.SAME_PLACE, cmp(there("a.mp3", 130, 2_000)))
        assertEquals("31 s on", OtherDevicePosition.OFFER, cmp(there("a.mp3", 131, 2_000)))
        assertEquals("31 s back", OtherDevicePosition.OFFER, cmp(there("a.mp3", 69, 2_000)))
        assertEquals("another file", OtherDevicePosition.OFFER, cmp(there("b.mp3", 100, 2_000)))
        // The other device's clock may be behind: who wrote it decides, not which stamp is bigger.
        assertEquals("other device, earlier clock", OtherDevicePosition.OFFER, cmp(there("a.mp3", 900, 500)))
        assertEquals("no save recorded yet: the place decides", OtherDevicePosition.OFFER, cmp(there("a.mp3", 900, 500), null))
        assertEquals("no file", OtherDevicePosition.NONE, cmp(null))
    }

    private fun dev(device: String?, at: Long, name: String? = null, mine: Boolean = false) =
        OtherDevicePosition("a.mp3", 20, at, device, name, mine)

    @Test
    fun readsADevicesPositionFile() {
        fun json(s: String, mine: Boolean = false) = OtherDevicePosition.parseJson(ByteArrayInputStream(s.toByteArray()), mine)
        val pc = json("""{"v":1,"file":"Part 2.m4b","seconds":3725,"lastPlayed":1700000000000,"device":"PC"}""")!!
        assertEquals("Part 2.m4b", pc.fileName)
        assertEquals(3725, pc.seconds)
        assertEquals(1_700_000_000_000L, pc.lastPlayed)
        assertEquals("PC", pc.device)
        assertNull(pc.name)
        assertEquals("The PC", pc.label())
        assertEquals("PC", pc.fullName())
        assertEquals("no device: the PC's", "PC", json("""{"v":1,"file":"a.mp3","seconds":1,"lastPlayed":5}""")!!.device)
        val phone = json("""{"v":1,"file":"a.mp3","seconds":7,"lastPlayed":5,"device":"phone","name":"Pixel 8"}""")!!
        assertEquals("phone", phone.device)
        assertEquals("Pixel 8", phone.name)
        assertFalse(phone.mine)
        assertEquals("The phone", phone.label())
        assertEquals("Phone (Pixel 8)", phone.fullName())
        assertTrue("this device's own file", json("""{"v":1,"file":"a.mp3","seconds":7,"lastPlayed":5,"device":"phone"}""", true)!!.mine)
        assertEquals("Tablet (Galaxy Tab A9)", dev("tablet", 5, "Galaxy Tab A9").fullName())
        assertEquals("Tablet", dev("tablet", 5).fullName())
        assertEquals("SABP's file", "Another device", there("a.mp3", 1, 5).label())
        assertEquals("Another device", there("a.mp3", 1, 5).fullName())
        assertNull("unknown version", json("""{"v":2,"file":"a.mp3","seconds":1,"lastPlayed":5}"""))
        assertNull("no file", json("""{"v":1,"seconds":1,"lastPlayed":5}"""))
        try {
            json("{")
            throw AssertionError("half a file was read")
        } catch (e: org.json.JSONException) {
            // expected: the caller logs it and leaves the file out
        }
    }

    @Test
    fun picksTheMostRecentlyPlayedOtherDevice() {
        val saved = 1_000L // this device's last save of the book
        fun pick(vararg p: OtherDevicePosition) = OtherDevicePosition.pick(p.toList(), saved)
        fun cmp(p: OtherDevicePosition?, savedHere: Long? = saved) = OtherDevicePosition.compare("a.mp3", 500, savedHere, p)
        val mine = dev("phone", 9_000, "Pixel 8", mine = true)
        assertEquals("PC newer than the tablet", "PC", pick(dev("tablet", 3_000), dev("PC", 4_000))!!.device)
        assertEquals("tablet newer than the PC", "tablet", pick(dev("tablet", 5_000), dev("PC", 4_000))!!.device)
        assertEquals("never this device's own file, even the newest", "tablet", pick(mine, dev("tablet", 3_000))!!.device)
        assertEquals("only this device's own file", OtherDevicePosition.MINE, cmp(pick(mine)))
        assertEquals("its own file even with no save recorded", OtherDevicePosition.MINE, cmp(mine, null))
        assertEquals("played before this device saved", OtherDevicePosition.MINE, cmp(pick(dev("tablet", 900))))
        assertEquals("played when this device saved", OtherDevicePosition.MINE, cmp(dev("tablet", saved)))
        assertEquals("played since", OtherDevicePosition.OFFER, cmp(dev("tablet", 1_001)))
        assertEquals("no save recorded yet: the place decides", OtherDevicePosition.OFFER, cmp(dev("tablet", 900), null))
        assertNull("nothing", OtherDevicePosition.pick(emptyList(), saved))
    }

    @Test
    fun sabpCountsOnlyWhileNewerThanEveryPhoneOrTabletFile() {
        val saved = 1_000L
        fun pick(vararg p: OtherDevicePosition) = OtherDevicePosition.pick(p.toList(), saved)
        val sabp = there("a.mp3", 50, 3_000)
        val olderEppy = pick(sabp, dev("tablet", 2_000))!!
        assertNull("written by a device on an older eppy", olderEppy.device)
        assertEquals("Another device", olderEppy.label())
        assertEquals("the same save: the tablet's own file names it", "tablet", pick(sabp, dev("tablet", 3_000))!!.device)
        assertEquals("the tablet played since", "tablet", pick(sabp, dev("tablet", 4_000))!!.device)
        assertFalse("older than the tablet's file", OtherDevicePosition.counts(sabp, listOf(sabp, dev("tablet", 4_000)), saved))
        assertFalse("as old as this device's own file", OtherDevicePosition.counts(sabp, listOf(sabp, dev("phone", 3_000, mine = true)), saved))
        assertTrue("the PC's file doesn't stop it counting", OtherDevicePosition.counts(sabp, listOf(sabp, dev("PC", 9_000)), saved))
        val ownSave = there("a.mp3", 50, saved)
        assertFalse("written by this device", OtherDevicePosition.counts(ownSave, listOf(ownSave), saved))
        assertEquals(OtherDevicePosition.MINE, OtherDevicePosition.compare("a.mp3", 500, saved, pick(ownSave)))
    }

    @Test
    fun namesThisDevice() {
        assertEquals("phone", OtherDevicePosition.kind(599))
        assertEquals("tablet", OtherDevicePosition.kind(600))
        assertEquals("position.phone-pixel-8.json", OtherDevicePosition.fileName("phone", "Pixel 8"))
        assertEquals("position.tablet-galaxy-tab-a9.json", OtherDevicePosition.fileName("tablet", "Galaxy Tab A9+"))
        assertEquals("position.phone-sam-s-pixel-8.json", OtherDevicePosition.fileName("phone", "Sam's Pixel / 8 ★"))
        assertEquals("nothing left of the name", "position.phone.json", OtherDevicePosition.fileName("phone", "★★"))
        assertEquals("no name", "position.tablet.json", OtherDevicePosition.fileName("tablet", null))
    }

    @Test
    fun writesThePcsKeysPlusName() {
        val o = org.json.JSONObject(OtherDevicePosition.json("a.mp3", 42, 5_000L, "phone", "Pixel 8"))
        assertEquals(1, o.getInt("v"))
        assertEquals("a.mp3", o.getString("file"))
        assertEquals(42, o.getInt("seconds"))
        assertEquals(5_000L, o.getLong("lastPlayed"))
        assertEquals("phone", o.getString("device"))
        assertEquals("Pixel 8", o.getString("name"))
    }
}
