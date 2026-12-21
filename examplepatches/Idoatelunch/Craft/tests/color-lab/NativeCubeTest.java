package dev.filmcraft.extension.neofilm;

import java.nio.ByteBuffer;

public class NativeCubeTest {
    public static class Cube {
        final float[] values, min, max;
        final ByteBuffer gpu;
        public Cube(int dimension, float[] min, float[] max, float[] values, ByteBuffer gpu) {
            this.values = values;
            this.min = min;
            this.max = max;
            this.gpu = gpu;
        }
    }

    private static int interpolate(float[] rgba, int rgb, int channel) {
        float sum = 0;
        for (int corner = 0; corner < 8; corner++) {
            float weight = 1;
            int index = 0;
            int stride = 1;
            for (int axis = 0; axis < 3; axis++) {
                float coord = ((rgb >> (16 - 8 * axis)) & 255) * (16f / 255f);
                int low = (int) coord;
                int side = (corner >> axis) & 1;
                float fraction = coord - low;
                weight *= side == 0 ? 1 - fraction : fraction;
                index += Math.min(16, low + side) * stride;
                stride *= 17;
            }
            sum += weight * rgba[index * 4 + channel];
        }
        return Math.round(sum * 255);
    }

    private static int compareOriginal(Cube cube, ColorLab.Settings settings) {
        var image = new android.graphics.Bitmap(160, 160, 0, true, true, android.graphics.Bitmap.Config.ARGB_8888);
        for (int i = 0; i < image.pixels.length; i++) image.pixels[i] = 0xff000000 | ((int) (i * 2654435761L) & 0xffffff);
        int[] input = image.pixels.clone();
        ColorLab.apply(image, settings);
        int maxError = 0;
        for (int i = 0; i < input.length; i++) {
            for (int channel = 0; channel < 3; channel++) {
                int target = (image.pixels[i] >> (16 - 8 * channel)) & 255;
                maxError = Math.max(maxError, Math.abs(target - interpolate(cube.values, input[i], channel)));
            }
        }
        return maxError;
    }

    public static void main(String[] args) throws Exception {
        for (ColorLab.Look look : ColorLab.Look.values()) {
            var settings = new ColorLab.Settings(look, 85, -20, 10);
            Cube cube = (Cube) ColorLabCatalog.buildCube(Cube.class, settings);
            int[] expected = ColorLab.sampleCube(settings, 17);
            assert cube.values.length == expected.length * 4;
            for (int i = 0; i < expected.length; i++) {
                for (int c = 0; c < 3; c++) {
                    float cpu = cube.values[i * 4 + c];
                    assert Math.round(cpu * 255) == ((expected[i] >> (16 - c * 8)) & 255);
                    assert Math.abs(Float.float16ToFloat(cube.gpu.getShort()) - cpu) < .00025;
                }
                assert cube.gpu.getShort() == 0x3c00;
            }
            assert !cube.gpu.hasRemaining();
            int error = compareOriginal(cube, settings);
            System.out.println(look.label + " maximum channel error: " + error + "/255");
            assert error <= 5;
            assert cube.max[2] == 1 && cube.min[0] == 0;
        }
        System.out.println("Native CPU and half-float GPU cube payload checks passed.");
    }
}
