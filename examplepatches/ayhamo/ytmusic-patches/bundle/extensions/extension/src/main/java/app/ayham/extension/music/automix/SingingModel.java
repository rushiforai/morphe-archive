package app.ayham.extension.music.automix;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtSession;

import java.nio.FloatBuffer;
import java.util.Collections;

/**
 * FireRedVAD's speech, singing and music model (Apache-2.0), the mix's vocal curve: how sure it is of
 * a voice, 10 ms at a time. Its input is Kaldi's fbank over 16 kHz mono (25 ms frames every 10 ms, 80 mel
 * bins), normalised with the model's own mean and scale.
 */
final class SingingModel {
    static final int RATE = 16000, MELS = 80;
    private static final int FRAME = 400, SHIFT = 160, FFT = 512;
    private static final double PRE_EMPHASIS = 0.97, LOW_HZ = 20, FLOOR = 1.1920929e-07;
    /** The curve's steps, as in every analysis saved before this model: nothing that reads the curve changed. */
    static final double FPS = 44100 / 1024.0;
    static final int CURVE = 959;

    private SingingModel() {
    }

    /** The features the model takes of [mono] (16 kHz, -1 to 1), [frames][MELS] in a row; empty under one frame. */
    static float[] features(float[] mono) {
        int frames = mono.length < FRAME ? 0 : 1 + (mono.length - FRAME) / SHIFT;
        float[] out = new float[frames * MELS];
        double[] window = new double[FRAME], re = new double[FFT], im = new double[FFT], power = new double[FFT / 2];
        for (int i = 0; i < FRAME; i++) window[i] = Math.pow(0.5 - 0.5 * Math.cos(2 * Math.PI * i / (FRAME - 1)), 0.85);
        double[][] bank = melBank();
        for (int f = 0; f < frames; f++) {
            double mean = 0;
            for (int i = 0; i < FRAME; i++) {
                re[i] = mono[f * SHIFT + i] * 32768.0;
                mean += re[i];
            }
            mean /= FRAME;
            for (int i = 0; i < FRAME; i++) re[i] -= mean;
            for (int i = FRAME - 1; i > 0; i--) re[i] = (re[i] - PRE_EMPHASIS * re[i - 1]) * window[i];
            re[0] = (re[0] - PRE_EMPHASIS * re[0]) * window[0];
            java.util.Arrays.fill(re, FRAME, FFT, 0);
            java.util.Arrays.fill(im, 0);
            EssentiaKey.fft(re, im);
            for (int k = 0; k < power.length; k++) power[k] = re[k] * re[k] + im[k] * im[k];
            for (int m = 0; m < MELS; m++) {
                double sum = 0;
                int from = (int) bank[m][0];
                for (int k = 1; k < bank[m].length; k++) sum += bank[m][k] * power[from + k - 1];
                out[f * MELS + m] = (float) ((Math.log(Math.max(sum, FLOOR)) - MEAN[m]) * SCALE[m]);
            }
        }
        return out;
    }

    private static double mel(double hz) {
        return 1127 * Math.log(1 + hz / 700);
    }

    /** Kaldi's triangles, straight-sided on the mel scale: each its first FFT bin, then its weights. */
    private static double[][] melBank() {
        double low = mel(LOW_HZ), step = (mel(RATE / 2.0) - low) / (MELS + 1);
        double[][] bank = new double[MELS][];
        for (int m = 0; m < MELS; m++) {
            double left = low + m * step, centre = left + step, right = centre + step;
            int first = -1, last = -1;
            double[] w = new double[FFT / 2];
            for (int k = 0; k < w.length; k++) {
                double at = mel(k * (double) RATE / FFT);
                if (at <= left || at >= right) continue;
                w[k] = at <= centre ? (at - left) / step : (right - at) / step;
                if (first < 0) first = k;
                last = k;
            }
            bank[m] = new double[first < 0 ? 1 : last - first + 2];
            bank[m][0] = Math.max(0, first);
            if (first >= 0) System.arraycopy(w, first, bank[m], 1, last - first + 1);
        }
        return bank;
    }

    /** The model's {speech, singing, music} of each frame. */
    static float[][] run(OrtEnvironment env, OrtSession session, float[] features) throws Exception {
        long frames = features.length / MELS;
        try (OnnxTensor in = OnnxTensor.createTensor(env, FloatBuffer.wrap(features), new long[]{1, frames, MELS});
             OrtSession.Result out = session.run(Collections.singletonMap(session.getInputNames().iterator().next(), in))) {
            return ((float[][][]) out.get(0).getValue())[0];
        }
    }

    /**
     * The curve of CURVE values, FPS a second: the higher of speech and singing, its 0.5 mapped to the
     * planner's VOCAL_SUNG (0.25). A frame stands for its middle, (i + 1.25) x 10 ms; held at both ends.
     */
    static float[] curve(float[][] probs) {
        float[] out = new float[CURVE];
        int last = probs.length - 1;
        for (int k = 0; k < CURVE; k++) {
            double at = Math.max(0, Math.min(last, k / FPS * 100 - 1.25));
            int i = Math.min(last, (int) at);
            double a = level(probs[i]), b = level(probs[Math.min(last, i + 1)]);
            out[k] = (float) (a + (b - a) * (at - i));
        }
        return out;
    }

    private static double level(float[] p) {
        double v = Math.max(p[0], p[1]);
        // (a NaN from the model reads as not sung, as the comparison below is false for it)
        if (!(v >= 0.5)) return v > 0 ? v / 2 : 0;
        return 0.25 + (v - 0.5) * 1.5;
    }

    // cmvn: the model's mean and scale per mel bin
    private static final double[] MEAN = {
            10.42295174919564, 10.862097411631494, 11.764544378124809, 12.490164701573908, 13.25983008289003,
            13.89594383242307, 14.364940238918987, 14.593948347480778, 14.749723601612253, 14.668315348346496,
            14.730796723156509, 14.775052459167833, 14.9890519821556, 15.178004932637085, 15.253520314586988,
            15.328637048782031, 15.334018588850057, 15.288641702136166, 15.4276616890477, 15.246266155846598,
            15.092573799088989, 15.290421940704482, 15.07575008669762, 15.186772872540853, 15.088673242416798,
            15.170797396442111, 15.070178088017926, 15.150795340269006, 15.108532832116397, 15.115345080167454,
            15.141279987705998, 15.131832359605129, 15.145195868641611, 15.19151892676777, 15.235478667211774,
            15.306369752614641, 15.373021476906201, 15.416394625766584, 15.459857436373436, 15.39143273165164,
            15.46357624247469, 15.399661212735632, 15.462907917820873, 15.441629120393843, 15.484969525295984,
            15.552401775001249, 15.638091925650645, 15.705489346158819, 15.767008852632651, 15.855123781367105,
            15.867269782501769, 15.891537408746947, 15.9231448295521, 15.978382613315533, 16.014801667676718,
            16.048674939996204, 16.082029914992358, 16.09680075379873, 16.093736693349236, 16.07247919506059,
            16.075509664672943, 16.02227087563821, 15.976762101902347, 15.89786454765505, 15.812741644368487,
            15.711205109067762, 15.604198886052728, 15.553519438005933, 15.51025275187747, 15.460023817226517,
            15.4156843628003, 15.37602764551613, 15.328348980305998, 15.295370796331634, 15.185470194591382,
            15.017044975516262, 14.905080029850632, 14.623806569017782, 14.138093813776406, 13.313870348004635
    };
    private static final double[] SCALE = {
            0.2494980879825924, 0.23563235243542163, 0.23145152525802104, 0.2332233926481505, 0.23182660283718737,
            0.22853356937894798, 0.2243486976577694, 0.21898920450844725, 0.21832438092730974, 0.22082592767700662,
            0.2229673556813116, 0.22288416257259386, 0.22234810686081127, 0.22100642502031184, 0.21994202276343874,
            0.22005444019015313, 0.22070092118977014, 0.22150809748461409, 0.22236667273698002, 0.22305291750035372,
            0.22335341587062665, 0.22438905727453648, 0.22547701626910854, 0.2269007560258811, 0.22823023223045188,
            0.22931472070164832, 0.23046728075908798, 0.23083553439603108, 0.23143382733873202, 0.2322065940520882,
            0.2325798897870885, 0.2336197007969686, 0.23437240620327746, 0.23508252486137127, 0.23578078965798868,
            0.235892002292441, 0.2360209777141303, 0.23663799549538955, 0.2374987640063862, 0.2379845180109627,
            0.23899377757763487, 0.239748152899516, 0.24030835895648858, 0.2409769361661754, 0.24143248909906587,
            0.24135465696291541, 0.24079937967447773, 0.24047405396120294, 0.23995525139180407, 0.23952287673801784,
            0.2394808893818449, 0.2393650908183211, 0.23929339134427347, 0.23902199338028696, 0.23857873289710127,
            0.23814701563685442, 0.23804621120577427, 0.23824193788738984, 0.2386009552212688, 0.23915406501238878,
            0.23922540730102645, 0.2393830803524144, 0.2397336021407156, 0.2396056154523928, 0.24028502694537057,
            0.2406181323375118, 0.2406792985927079, 0.24096201908324874, 0.24043605546026958, 0.24021526735270676,
            0.23972514279402155, 0.23871998076352863, 0.2374413126648784, 0.23619509194955604, 0.23337281484306663,
            0.2268023271445609, 0.2257750261856693, 0.22503847248255957, 0.2263113742246566, 0.2289949344716713
    };
}
