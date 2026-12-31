package app.lensenhanced;
import static org.junit.Assert.*;
import android.graphics.*;
import com.google.zxing.*;
import com.google.zxing.common.BitMatrix;
import java.io.*;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class PixelsTest {
    @Test public void cropDoesNotBleedOutsideSelection() throws Exception {
        Bitmap b = Bitmap.createBitmap(120, 80, Bitmap.Config.ARGB_8888);
        b.eraseColor(Color.RED);
        Canvas c = new Canvas(b);
        Paint p = new Paint();
        p.setColor(Color.BLUE);
        c.drawRect(30, 0, 90, 80, p);
        Bitmap clean = Pixels.crop(b, new Rect(30, 0, 90, 80), 40);
        assertEquals(30, clean.getWidth());
        assertEquals(40, clean.getHeight());
        assertEquals(Color.BLUE, clean.getPixel(0, 0));
        assertEquals(Color.BLUE, clean.getPixel(29, 39));
        assertThrows(IOException.class, () -> Pixels.crop(b, new Rect(-1, 0, 1, 1), 16));
    }
    @Test public void sourceMetadataAndTransparentPixelsRemoved() throws Exception {
        Bitmap b = Bitmap.createBitmap(125, 80, Bitmap.Config.ARGB_8888);
        Bitmap flat = Pixels.crop(b, new Rect(0, 0, 125, 80), 800);
        assertEquals(Color.WHITE, flat.getPixel(0, 0));
        byte[] base = Pixels.jpeg(flat, 85);
        ByteArrayOutputStream tagged = new ByteArrayOutputStream();
        tagged.write(base, 0, 2);
        for (int marker : new int[]{0xe1, 0xe2, 0xed, 0xfe}) {
            byte[] metadata = "Exif\0\0GPS-device-thumbnail-655".getBytes(StandardCharsets.US_ASCII);
            tagged.write(new byte[]{-1, (byte) marker, 0, (byte)(metadata.length + 2)});
            tagged.write(metadata);
        }
        tagged.write(base, 2, base.length - 2);
        byte[] input = tagged.toByteArray();
        assertArrayEquals(base, Pixels.withoutMetadata(input));
        Bitmap decoded = Pixels.decode(input);
        byte[] encoded = Pixels.jpeg(Pixels.crop(decoded, new Rect(0, 0, 100, 65), 1024), 80);
        assertFalse(new String(encoded, StandardCharsets.ISO_8859_1).contains("GPS-device"));
        assertEquals(100, Pixels.decode(encoded).getWidth());
    }
    @Test public void badImageAndQualityRejected() {
        assertThrows(IOException.class, () -> Pixels.decode(new byte[]{1,2,3}));
        assertThrows(IOException.class, () -> Pixels.withoutMetadata(new byte[]{-1,-40,-1,-31,0,7}));
        assertThrows(IOException.class, () -> Pixels.jpeg(null, 99));
    }
    @Test public void offlineQrAndBarcode() throws Exception {
        for (BarcodeFormat format : new BarcodeFormat[]{BarcodeFormat.QR_CODE, BarcodeFormat.CODE_128}) {
            BitMatrix matrix = new MultiFormatWriter().encode("local42", format, 360, 360);
            Bitmap b = Bitmap.createBitmap(360, 360, Bitmap.Config.ARGB_8888);
            for (int y=0; y<360; y++) for (int x=0; x<360; x++)
                b.setPixel(x,y,matrix.get(x,y) ? Color.BLACK : Color.WHITE);
            assertEquals("local42", Pixels.scan(b));
        }
    }
    @Test public void bingFormIsMultipart() throws Exception {
        Providers bing = Providers.forChoice(Choice.BING);
        String wire = new String(bing.body(new byte[]{1,2,3}), StandardCharsets.US_ASCII);
        assertTrue(wire.contains("name=\"imageBin\"\r\n\r\nAQID\r\n"));
        assertTrue(wire.contains("name=\"cbir\"\r\n\r\nsbi\r\n"));
        assertTrue(wire.endsWith("--" + bing.contentType().split("=")[1] + "--\r\n"));
    }
}
