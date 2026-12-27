package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import java.io.File;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;

public final class Mp3Smoke {
    public static void main(String[] args) throws Exception {
        for (int channels : new int[]{1, 2}) {
            int bytes = channels * 44100 * 2;
            ByteBuffer wav = ByteBuffer.allocate(44 + bytes).order(ByteOrder.LITTLE_ENDIAN);
            wav.putInt(0x46464952).putInt(36 + bytes).putInt(0x45564157).putInt(0x20746d66)
               .putInt(16).putShort((short)1).putShort((short)channels).putInt(44100)
               .putInt(bytes).putShort((short)(channels*2)).putShort((short)16)
               .putInt(0x61746164).putInt(bytes);
            File input = File.createTempFile("silence", ".wav");
            File output = File.createTempFile("encoded", ".mp3");
            Files.write(input.toPath(), wav.array());
            Mp3StreamEncoder.encodeWavToMp3(input, output, 320, channels);
            if (output.length() < 10000) throw new AssertionError("Incomplete MP3");
            System.out.println("MP3 bytes: " + output.length());
            input.delete();
            output.delete();
        }
    }
}
