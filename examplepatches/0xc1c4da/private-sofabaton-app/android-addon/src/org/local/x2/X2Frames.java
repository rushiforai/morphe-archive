package org.local.x2;

import java.util.List;

/** Narrow corrections to the stock 60-byte-name encoders, never to the live transport. */
public final class X2Frames {
    private X2Frames() {}

    private static void checksum(byte[] bytes, int first, int end) {
        int sum = 0;
        for (int i=first; i<end; i++) sum += bytes[i] & 255;
        bytes[end] = (byte)sum;
    }

    /** Same 210-byte body layout as ll0.Oooo000 / yy.Oooo0OO, distinct edit opcodes. */
    public static List<byte[]> edit(List<byte[]> frames, boolean activity) {
        Snapshot.require(frames.size()==1);
        byte[] frame = frames.get(0);
        Snapshot.require(frame.length==218 && frame[3]==(activity ? 55 : 7)
                && frame[4]==1 && frame[6]==1 && frame[7]==1 && frame[9]==1);
        frame[3] = (byte)(activity ? 56 : 8);
        // ActivitySets writes an import-only flag, absent in the native edit command.
        if (activity) frame[7+149+4] = 0;
        checksum(frame,7,216);
        checksum(frame,0,217);
        return frames;
    }

    /** InputGets reads 71 numeric-key bytes which InputSets otherwise zeroes. */
    public static List<byte[]> input(List<byte[]> frames, String digits) {
        Snapshot.require(digits.length()==142 && !frames.isEmpty());
        byte[] first = frames.get(0);
        int menus = first[12] & 255;
        byte[] body = new byte[116+menus*48];
        int pos = 0;
        for (byte[] frame : frames) {
            Snapshot.require(frame[3]==70 && frame.length>8 && frame.length<=255);
            System.arraycopy(frame,7,body,pos,frame.length-8);
            pos += frame.length-8;
        }
        Snapshot.require(pos==body.length);
        for (int i=0; i<71; i++)
            body[44+menus*48+i] = (byte)Integer.parseInt(digits.substring(i*2,i*2+2),16);
        checksum(body,0,body.length-1);
        pos = 0;
        for (byte[] frame : frames) {
            System.arraycopy(body,pos,frame,7,frame.length-8);
            checksum(frame,0,frame.length-1);
            pos += frame.length-8;
        }
        return frames;
    }
}
