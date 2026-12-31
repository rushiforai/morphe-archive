// Converted from Lucide 1.96.0 by tools/design/generate.mjs. ISC and MIT.
// Copyright (c) 2026 Lucide Icons and Contributors. Copyright (c) 2013-present Cole Bemis.
// See licenses/Lucide-ISC-Feather-MIT.txt for full notices.
package app.lensenhanced;

import android.graphics.Path;

final class LucidePaths {
    static void append(Path p, ReviewIcon.Symbol symbol) {
        switch (symbol) {
            case CLOSE:
                p.moveTo(18f, 6f);
                p.lineTo(6f, 18f);
                p.moveTo(6f, 6f);
                p.lineTo(18f, 18f);
                break;
            case SETTINGS:
                p.moveTo(9.671f, 4.136f);
                p.cubicTo(9.7852f, 2.9348f, 10.7939f, 2.0174f, 12.0005f, 2.0174f);
                p.cubicTo(13.2071f, 2.0174f, 14.2158f, 2.9348f, 14.33f, 4.136f);
                p.cubicTo(14.3972f, 4.8959f, 14.8307f, 5.5754f, 15.4915f, 5.9567f);
                p.cubicTo(16.1523f, 6.3379f, 16.9574f, 6.3731f, 17.649f, 6.051f);
                p.cubicTo(18.7452f, 5.5533f, 20.0402f, 5.9686f, 20.6425f, 7.0111f);
                p.cubicTo(21.2448f, 8.0536f, 20.9577f, 9.3829f, 19.979f, 10.084f);
                p.cubicTo(19.3547f, 10.522f, 18.983f, 11.2369f, 18.983f, 11.9995f);
                p.cubicTo(18.983f, 12.7621f, 19.3547f, 13.477f, 19.979f, 13.915f);
                p.cubicTo(20.9577f, 14.6161f, 21.2448f, 15.9454f, 20.6425f, 16.9879f);
                p.cubicTo(20.0402f, 18.0304f, 18.7452f, 18.4457f, 17.649f, 17.948f);
                p.cubicTo(16.9574f, 17.6259f, 16.1523f, 17.6611f, 15.4915f, 18.0423f);
                p.cubicTo(14.8307f, 18.4236f, 14.3972f, 19.1031f, 14.33f, 19.863f);
                p.cubicTo(14.2158f, 21.0642f, 13.2071f, 21.9816f, 12.0005f, 21.9816f);
                p.cubicTo(10.7939f, 21.9816f, 9.7852f, 21.0642f, 9.671f, 19.863f);
                p.cubicTo(9.6039f, 19.1028f, 9.1703f, 18.423f, 8.5092f, 18.0417f);
                p.cubicTo(7.8481f, 17.6604f, 7.0427f, 17.6254f, 6.351f, 17.948f);
                p.cubicTo(5.2548f, 18.4457f, 3.9598f, 18.0304f, 3.3575f, 16.9879f);
                p.cubicTo(2.7552f, 15.9454f, 3.0423f, 14.6161f, 4.021f, 13.915f);
                p.cubicTo(4.6453f, 13.477f, 5.017f, 12.7621f, 5.017f, 11.9995f);
                p.cubicTo(5.017f, 11.2369f, 4.6453f, 10.522f, 4.021f, 10.084f);
                p.cubicTo(3.0437f, 9.3826f, 2.7574f, 8.0544f, 3.359f, 7.0127f);
                p.cubicTo(3.9606f, 5.971f, 5.254f, 5.5551f, 6.35f, 6.051f);
                p.cubicTo(7.0416f, 6.3731f, 7.8467f, 6.3379f, 8.5075f, 5.9567f);
                p.cubicTo(9.1683f, 5.5754f, 9.6018f, 4.8959f, 9.669f, 4.136f);
                p.addCircle(12f, 12f, 3f, Path.Direction.CW);
                break;
            case PHOTO:
                p.addRoundRect(3f, 3f, 21f, 21f, 2f, 2f, Path.Direction.CW);
                p.addCircle(9f, 9f, 2f, Path.Direction.CW);
                p.moveTo(21f, 15f);
                p.lineTo(17.914f, 11.914f);
                p.cubicTo(17.133f, 11.1332f, 15.867f, 11.1332f, 15.086f, 11.914f);
                p.lineTo(6f, 21f);
                break;
            case ROTATE:
                p.moveTo(21f, 12f);
                p.cubicTo(21f, 16.9706f, 16.9706f, 21f, 12f, 21f);
                p.cubicTo(7.0294f, 21f, 3f, 16.9706f, 3f, 12f);
                p.cubicTo(3f, 7.0294f, 7.0294f, 3f, 12f, 3f);
                p.cubicTo(14.52f, 3f, 16.93f, 4f, 18.74f, 5.74f);
                p.lineTo(21f, 8f);
                p.moveTo(21f, 3f);
                p.lineTo(21f, 8f);
                p.lineTo(16f, 8f);
                break;
            case SEARCH:
                p.moveTo(21f, 21f);
                p.lineTo(16.66f, 16.66f);
                p.addCircle(11f, 11f, 8f, Path.Direction.CW);
                break;
            case DOWN:
                p.moveTo(6f, 9f);
                p.lineTo(12f, 15f);
                p.lineTo(18f, 9f);
                break;
            case GLOBE:
                p.addCircle(12f, 12f, 10f, Path.Direction.CW);
                p.moveTo(12f, 2f);
                p.cubicTo(6.6667f, 7.6f, 6.6667f, 16.4f, 12f, 22f);
                p.cubicTo(17.3333f, 16.4f, 17.3333f, 7.6f, 12f, 2f);
                p.moveTo(2f, 12f);
                p.lineTo(22f, 12f);
                break;
            case CAMERA:
                p.moveTo(13.997f, 4f);
                p.cubicTo(14.732f, 4f, 15.4079f, 4.4032f, 15.757f, 5.05f);
                p.lineTo(16.243f, 5.95f);
                p.cubicTo(16.5921f, 6.5968f, 17.268f, 7f, 18.003f, 7f);
                p.lineTo(20f, 7f);
                p.cubicTo(21.1046f, 7f, 22f, 7.8954f, 22f, 9f);
                p.lineTo(22f, 18f);
                p.cubicTo(22f, 19.1046f, 21.1046f, 20f, 20f, 20f);
                p.lineTo(4f, 20f);
                p.cubicTo(2.8954f, 20f, 2f, 19.1046f, 2f, 18f);
                p.lineTo(2f, 9f);
                p.cubicTo(2f, 7.8954f, 2.8954f, 7f, 4f, 7f);
                p.lineTo(5.997f, 7f);
                p.cubicTo(6.7313f, 7f, 7.4065f, 6.5977f, 7.756f, 5.952f);
                p.lineTo(8.245f, 5.048f);
                p.cubicTo(8.5945f, 4.4023f, 9.2697f, 4f, 10.004f, 4f);
                p.close();
                p.addCircle(12f, 13f, 3f, Path.Direction.CW);
                break;
            case CODE:
                p.addRoundRect(3f, 3f, 8f, 8f, 1f, 1f, Path.Direction.CW);
                p.addRoundRect(16f, 3f, 21f, 8f, 1f, 1f, Path.Direction.CW);
                p.addRoundRect(3f, 16f, 8f, 21f, 1f, 1f, Path.Direction.CW);
                p.moveTo(21f, 16f);
                p.lineTo(18f, 16f);
                p.cubicTo(16.8954f, 16f, 16f, 16.8954f, 16f, 18f);
                p.lineTo(16f, 21f);
                p.moveTo(21f, 21f);
                p.lineTo(21f, 21.01f);
                p.moveTo(12f, 7f);
                p.lineTo(12f, 10f);
                p.cubicTo(12f, 11.1046f, 11.1046f, 12f, 10f, 12f);
                p.lineTo(7f, 12f);
                p.moveTo(3f, 12f);
                p.lineTo(3.01f, 12f);
                p.moveTo(12f, 3f);
                p.lineTo(12.01f, 3f);
                p.moveTo(12f, 16f);
                p.lineTo(12f, 16.01f);
                p.moveTo(16f, 12f);
                p.lineTo(17f, 12f);
                p.moveTo(21f, 12f);
                p.lineTo(21f, 12.01f);
                p.moveTo(12f, 21f);
                p.lineTo(12f, 20f);
                break;
            case FLASH:
                p.moveTo(15.914f, 4f);
                p.cubicTo(16.147f, 3.3396f, 15.8922f, 2.6059f, 15.2999f, 2.2322f);
                p.cubicTo(14.7077f, 1.8586f, 13.9357f, 1.9444f, 13.44f, 2.439f);
                p.lineTo(4.44f, 11.439f);
                p.cubicTo(4.0108f, 11.8679f, 3.8823f, 12.5131f, 4.1143f, 13.0737f);
                p.cubicTo(4.3464f, 13.6343f, 4.8933f, 13.9999f, 5.5f, 14f);
                p.lineTo(9.502f, 14f);
                p.cubicTo(9.6641f, 14.0002f, 9.816f, 14.079f, 9.9096f, 14.2113f);
                p.cubicTo(10.0032f, 14.3436f, 10.0268f, 14.5131f, 9.973f, 14.666f);
                p.lineTo(8.086f, 20f);
                p.cubicTo(7.8529f, 20.6606f, 8.108f, 21.3946f, 8.7007f, 21.7681f);
                p.cubicTo(9.2933f, 22.1417f, 10.0656f, 22.0553f, 10.561f, 21.56f);
                p.lineTo(19.561f, 12.56f);
                p.cubicTo(19.9896f, 12.1309f, 20.1176f, 11.4859f, 19.8854f, 10.9257f);
                p.cubicTo(19.6532f, 10.3654f, 19.1065f, 10.0001f, 18.5f, 10f);
                p.lineTo(14.503f, 10f);
                p.cubicTo(14.3405f, 10.0002f, 14.188f, 9.9215f, 14.0941f, 9.7888f);
                p.cubicTo(14.0003f, 9.6562f, 13.9767f, 9.4862f, 14.031f, 9.333f);
                p.close();
                break;
            case FLASH_OFF:
                p.moveTo(10.768f, 5.111f);
                p.lineTo(13.44f, 2.44f);
                p.cubicTo(13.9357f, 1.9454f, 14.7077f, 1.8596f, 15.2999f, 2.2332f);
                p.cubicTo(15.8922f, 2.6069f, 16.147f, 3.3406f, 15.914f, 4.001f);
                p.lineTo(14.281f, 8.626f);
                p.moveTo(18.889f, 13.232f);
                p.lineTo(19.561f, 12.56f);
                p.cubicTo(19.9896f, 12.1309f, 20.1176f, 11.4859f, 19.8854f, 10.9257f);
                p.cubicTo(19.6532f, 10.3654f, 19.1065f, 10.0001f, 18.5f, 10f);
                p.lineTo(15.656f, 10f);
                p.moveTo(2f, 2f);
                p.lineTo(22f, 22f);
                p.moveTo(7.94f, 7.94f);
                p.lineTo(4.44f, 11.439f);
                p.cubicTo(4.0108f, 11.8679f, 3.8823f, 12.5131f, 4.1143f, 13.0737f);
                p.cubicTo(4.3464f, 13.6343f, 4.8933f, 13.9999f, 5.5f, 14f);
                p.lineTo(9.502f, 14f);
                p.cubicTo(9.6641f, 14.0002f, 9.816f, 14.079f, 9.9096f, 14.2113f);
                p.cubicTo(10.0032f, 14.3436f, 10.0268f, 14.5131f, 9.973f, 14.666f);
                p.lineTo(8.086f, 20f);
                p.cubicTo(7.8529f, 20.6606f, 8.108f, 21.3946f, 8.7007f, 21.7681f);
                p.cubicTo(9.2933f, 22.1417f, 10.0656f, 22.0553f, 10.561f, 21.56f);
                p.lineTo(16.061f, 16.06f);
                break;
            case THEME:
                p.addCircle(12f, 12f, 10f, Path.Direction.CW);
                p.moveTo(12f, 18f);
                p.cubicTo(15.3137f, 18f, 18f, 15.3137f, 18f, 12f);
                p.cubicTo(18f, 8.6863f, 15.3137f, 6f, 12f, 6f);
                p.close();
                break;
            case ACCENT:
                p.moveTo(12f, 22f);
                p.cubicTo(6.4772f, 22f, 2f, 17.5228f, 2f, 12f);
                p.cubicTo(2f, 6.4772f, 6.4772f, 2f, 12f, 2f);
                p.cubicTo(17.5228f, 2f, 22f, 6.0294f, 22f, 11f);
                p.cubicTo(22f, 13.7614f, 19.7614f, 16f, 17f, 16f);
                p.lineTo(14.75f, 16f);
                p.cubicTo(14.0871f, 16f, 13.4812f, 16.3745f, 13.1848f, 16.9674f);
                p.cubicTo(12.8883f, 17.5602f, 12.9523f, 18.2697f, 13.35f, 18.8f);
                p.lineTo(13.65f, 19.2f);
                p.cubicTo(14.0477f, 19.7303f, 14.1117f, 20.4398f, 13.8152f, 21.0326f);
                p.cubicTo(13.5188f, 21.6255f, 12.9129f, 22f, 12.25f, 22f);
                p.close();
                p.addCircle(13.5f, 6.5f, 0.5f, Path.Direction.CW);
                p.addCircle(17.5f, 10.5f, 0.5f, Path.Direction.CW);
                p.addCircle(6.5f, 12.5f, 0.5f, Path.Direction.CW);
                p.addCircle(8.5f, 7.5f, 0.5f, Path.Direction.CW);
                break;
            case SIZE:
                p.moveTo(12f, 3f);
                p.lineTo(5f, 3f);
                p.cubicTo(3.8954f, 3f, 3f, 3.8954f, 3f, 5f);
                p.lineTo(3f, 19f);
                p.cubicTo(3f, 20.1046f, 3.8954f, 21f, 5f, 21f);
                p.lineTo(19f, 21f);
                p.cubicTo(20.1046f, 21f, 21f, 20.1046f, 21f, 19f);
                p.lineTo(21f, 12f);
                p.moveTo(14f, 15f);
                p.lineTo(9f, 15f);
                p.lineTo(9f, 10f);
                p.moveTo(16f, 3f);
                p.lineTo(21f, 3f);
                p.lineTo(21f, 8f);
                p.moveTo(21f, 3f);
                p.lineTo(9f, 15f);
                break;
            case QUALITY:
                p.moveTo(10f, 5f);
                p.lineTo(3f, 5f);
                p.moveTo(12f, 19f);
                p.lineTo(3f, 19f);
                p.moveTo(14f, 3f);
                p.lineTo(14f, 7f);
                p.moveTo(16f, 17f);
                p.lineTo(16f, 21f);
                p.moveTo(21f, 12f);
                p.lineTo(12f, 12f);
                p.moveTo(21f, 19f);
                p.lineTo(16f, 19f);
                p.moveTo(21f, 5f);
                p.lineTo(14f, 5f);
                p.moveTo(8f, 10f);
                p.lineTo(8f, 14f);
                p.moveTo(8f, 12f);
                p.lineTo(3f, 12f);
                break;
            case RESET:
                p.moveTo(3f, 12f);
                p.cubicTo(3f, 16.9706f, 7.0294f, 21f, 12f, 21f);
                p.cubicTo(16.9706f, 21f, 21f, 16.9706f, 21f, 12f);
                p.cubicTo(21f, 7.0294f, 16.9706f, 3f, 12f, 3f);
                p.cubicTo(9.484f, 3.0095f, 7.069f, 3.9912f, 5.26f, 5.74f);
                p.lineTo(3f, 8f);
                p.moveTo(3f, 3f);
                p.lineTo(3f, 8f);
                p.lineTo(8f, 8f);
                break;
            case FULL:
                p.moveTo(8f, 3f);
                p.lineTo(5f, 3f);
                p.cubicTo(3.8954f, 3f, 3f, 3.8954f, 3f, 5f);
                p.lineTo(3f, 8f);
                p.moveTo(21f, 8f);
                p.lineTo(21f, 5f);
                p.cubicTo(21f, 3.8954f, 20.1046f, 3f, 19f, 3f);
                p.lineTo(16f, 3f);
                p.moveTo(3f, 16f);
                p.lineTo(3f, 19f);
                p.cubicTo(3f, 20.1046f, 3.8954f, 21f, 5f, 21f);
                p.lineTo(8f, 21f);
                p.moveTo(16f, 21f);
                p.lineTo(19f, 21f);
                p.cubicTo(20.1046f, 21f, 21f, 20.1046f, 21f, 19f);
                p.lineTo(21f, 16f);
                break;
            case SQUARE:
                p.moveTo(6f, 2f);
                p.lineTo(6f, 16f);
                p.cubicTo(6f, 17.1046f, 6.8954f, 18f, 8f, 18f);
                p.lineTo(22f, 18f);
                p.moveTo(18f, 22f);
                p.lineTo(18f, 8f);
                p.cubicTo(18f, 6.8954f, 17.1046f, 6f, 16f, 6f);
                p.lineTo(2f, 6f);
                break;
            case CHECK:
                p.moveTo(20f, 6f);
                p.lineTo(9f, 17f);
                p.lineTo(4f, 12f);
                break;
            case NEXT:
                p.moveTo(9f, 18f);
                p.lineTo(15f, 12f);
                p.lineTo(9f, 6f);
                break;
            case SYSTEM:
                p.addRoundRect(2f, 3f, 22f, 17f, 2f, 2f, Path.Direction.CW);
                p.moveTo(8f, 21f);
                p.lineTo(16f, 21f);
                p.moveTo(12f, 17f);
                p.lineTo(12f, 21f);
                break;
            case LIGHT:
                p.addCircle(12f, 12f, 4f, Path.Direction.CW);
                p.moveTo(12f, 2f);
                p.lineTo(12f, 4f);
                p.moveTo(12f, 20f);
                p.lineTo(12f, 22f);
                p.moveTo(4.93f, 4.93f);
                p.lineTo(6.34f, 6.34f);
                p.moveTo(17.66f, 17.66f);
                p.lineTo(19.07f, 19.07f);
                p.moveTo(2f, 12f);
                p.lineTo(4f, 12f);
                p.moveTo(20f, 12f);
                p.lineTo(22f, 12f);
                p.moveTo(6.34f, 17.66f);
                p.lineTo(4.93f, 19.07f);
                p.moveTo(19.07f, 4.93f);
                p.lineTo(17.66f, 6.34f);
                break;
            case DARK:
                p.moveTo(20.985f, 12.486f);
                p.cubicTo(20.7239f, 17.3235f, 16.6804f, 21.0863f, 11.8366f, 20.9994f);
                p.cubicTo(6.9929f, 20.9125f, 3.087f, 17.007f, 2.9996f, 12.1633f);
                p.cubicTo(2.9121f, 7.3195f, 6.6745f, 3.2757f, 11.512f, 3.014f);
                p.cubicTo(11.917f, 2.992f, 12.129f, 3.474f, 11.914f, 3.817f);
                p.cubicTo(10.4332f, 6.1863f, 10.7837f, 9.2641f, 12.7593f, 11.2397f);
                p.cubicTo(14.7349f, 13.2153f, 17.8127f, 13.5658f, 20.182f, 12.085f);
                p.cubicTo(20.526f, 11.87f, 21.007f, 12.081f, 20.985f, 12.486f);
                break;
            case BLACK:
                p.addCircle(12f, 12f, 10f, Path.Direction.CW);
                break;
        }
    }
}
