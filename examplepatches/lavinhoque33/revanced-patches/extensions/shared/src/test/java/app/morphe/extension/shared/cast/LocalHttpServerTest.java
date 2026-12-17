/*
 * Copyright 2026 lavin33.
 * Licensed under GPLv3.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.cast;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.junit.Test;

public class LocalHttpServerTest {
    private static final String ROOT = "/cast-token/";

    @Test
    public void matchingRoutePreservesByteRangeAndStripsQuery() throws IOException {
        LocalHttpServer.Request request = read("GET /cast-token/video2/source?cache=1 HTTP/1.1\r\n"
                + "rAnGe: bytes=1024-2047\r\n\r\n");

        assertEquals(new LocalHttpServer.Request("GET", "video2/source", "bytes=1024-2047"), request);
    }

    @Test
    public void onlyAnOriginFormRequestBelowTheExactTokenReachesTheHandler() throws IOException {
        assertNull(read("GET /cast-token-other/video2/source HTTP/1.1\r\n\r\n"));
        assertNull(read("GET http://receiver/cast-token/video2/source HTTP/1.1\r\n\r\n"));
        assertNull(read("POST /cast-token/video2/source HTTP/1.1\r\n\r\n"));
    }

    @Test
    public void incompleteOversizedAndAmbiguousHeadersAreNotServed() {
        String requestLine = "GET /cast-token/video2/source HTTP/1.1\r\n";
        assertThrows(IOException.class, () -> read(requestLine + "Range: bytes=0-10\r\n"));
        assertThrows(IOException.class, () -> read(requestLine + "User-Agent: " + "x".repeat(8192) + "\r\n\r\n"));
        assertThrows(IOException.class, () -> read(requestLine + "Header: value\r\n".repeat(100) + "\r\n"));
        assertThrows(IOException.class,
                () -> read(requestLine + "Range: bytes=0-10\r\nrange: bytes=20-30\r\n\r\n"));
    }

    private static LocalHttpServer.Request read(String request) throws IOException {
        return LocalHttpServer.readRequest(new ByteArrayInputStream(request.getBytes(StandardCharsets.US_ASCII)), ROOT);
    }
}
