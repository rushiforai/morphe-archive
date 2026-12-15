package app.template.extension.zalo.document;

import static org.junit.Assert.assertEquals;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public class DocumentTypesTest {
    @Test
    public void kindByExtension() {
        assertEquals(DocumentTypes.PDF, DocumentTypes.kind("Hợp đồng.PDF"));
        assertEquals(DocumentTypes.HTML, DocumentTypes.kind("page.htm"));
        assertEquals(DocumentTypes.TEXT, DocumentTypes.kind("notes.tar.log"));
        assertEquals(DocumentTypes.NONE, DocumentTypes.kind("report.docx"));
        assertEquals(DocumentTypes.NONE, DocumentTypes.kind("README"));
        assertEquals(DocumentTypes.NONE, DocumentTypes.kind("trailing."));
        assertEquals(DocumentTypes.NONE, DocumentTypes.kind(null));
    }

    @Test
    public void decodeHonoursByteOrderMarks() {
        byte[] utf8 = "﻿xin chào".getBytes(StandardCharsets.UTF_8);
        assertEquals("xin chào", DocumentTypes.decode(utf8, utf8.length, false));
        byte[] le = concat(new byte[] { (byte) 0xFF, (byte) 0xFE }, "chào".getBytes(StandardCharsets.UTF_16LE));
        assertEquals("chào", DocumentTypes.decode(le, le.length, false));
        byte[] be = concat(new byte[] { (byte) 0xFE, (byte) 0xFF }, "chào".getBytes(StandardCharsets.UTF_16BE));
        assertEquals("chào", DocumentTypes.decode(be, be.length, false));
        byte[] plain = "abc".getBytes(StandardCharsets.UTF_8);
        assertEquals("ab", DocumentTypes.decode(plain, 2, false));
    }

    @Test
    public void htmlUsesDeclaredCharset() throws Exception {
        String page = "<meta http-equiv=\"Content-Type\"; content = \"text/html; charset=Windows-1258\" ><p>phân tích, Đơn</p>";
        byte[] bytes = page.getBytes("windows-1258");
        assertEquals(page, DocumentTypes.decode(bytes, bytes.length, true));
        byte[] unknown = "<meta charset=\"nope-42\">chào".getBytes(StandardCharsets.UTF_8);
        assertEquals("<meta charset=\"nope-42\">chào", DocumentTypes.decode(unknown, unknown.length, true));
    }

    @Test
    public void titleDropsStoredHashPrefix() {
        assertEquals("50-Result.htm", DocumentTypes.title("e3b5b0215d8e1120561b03643b55f3b5_50-Result.htm"));
        assertEquals("System Design.pdf", DocumentTypes.title("76954838834a8894ef3323d29c139d52_System Design.pdf"));
        assertEquals("plain_name.pdf", DocumentTypes.title("plain_name.pdf"));
    }

    @Test
    public void chunksSplitAtLineBreaks() {
        assertEquals(Arrays.asList("aa", "bb"), DocumentTypes.chunks("aa\nbb", 4));
        assertEquals(Arrays.asList("abcd", "ef"), DocumentTypes.chunks("abcdef", 4));
        assertEquals(Arrays.asList(""), DocumentTypes.chunks("", 4));
        List<String> rows = DocumentTypes.chunks("a\n\nb", 2);
        assertEquals("a\n\nb", String.join("\n", rows));
    }

    private static byte[] concat(byte[] a, byte[] b) {
        byte[] out = Arrays.copyOf(a, a.length + b.length);
        System.arraycopy(b, 0, out, a.length, b.length);
        return out;
    }
}
