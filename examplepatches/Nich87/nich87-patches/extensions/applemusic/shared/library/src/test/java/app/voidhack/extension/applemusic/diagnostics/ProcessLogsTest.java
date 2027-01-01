package app.voidhack.extension.applemusic.diagnostics;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import org.junit.Test;

import static org.junit.Assert.*;

public class ProcessLogsTest {
    @Test public void capsInputAndRejectsBinaryTraces() throws Exception {
        assertEquals(128, ProcessLogs.read(new ByteArrayInputStream(new byte[8000]), 128).length);
        byte[] text = "ANR\ntoken=PRIVATEVALUE".getBytes(StandardCharsets.UTF_8);
        assertTrue(ProcessLogs.trace(text, true).contains("omitted"));
        assertTrue(ProcessLogs.trace(new byte[]{10, 0, 17, 33}, false).contains("omitted"));
        assertTrue(ProcessLogs.trace(new byte[]{(byte) 0xff}, false).contains("omitted"));
        assertTrue(ProcessLogs.trace(text, false).contains("ANR"));
        assertFalse(ProcessLogs.trace(text, false).contains("PRIVATEVALUE"));
    }

    @Test public void onlyOwnThreadtimeRecordsAndNoConsole() {
        String prefix = "12-23 12:34:56.789  ";
        String result = ProcessLogs.ownLines(prefix + "123  456 D Example: ok token=PRIVATEVALUE\n"
                + prefix + "1234  123 W Example: PRIVATEVALUE\n"
                + prefix + "123  456 I VoidhackReplay25: JS [LOG] PRIVATEVALUE\n"
                + "malformed PRIVATEVALUE", 123);
        assertTrue(result.contains("ok"));
        assertFalse(result.contains("PRIVATEVALUE"));
    }
}
