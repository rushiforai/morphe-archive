import android.graphics.Bitmap;

/** Named as in 26.49, for NativeCameraUiTest: makes a picture of a bitmap. */
public class bfry {
    public static class Picture extends bifc {
        public final Bitmap bitmap;
        Picture(Bitmap bitmap) { this.bitmap = bitmap; }
    }

    public static bifc be(Bitmap bitmap) { return new Picture(bitmap); }
}
