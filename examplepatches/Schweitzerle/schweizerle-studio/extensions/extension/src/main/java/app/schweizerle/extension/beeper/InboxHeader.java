package app.schweizerle.extension.beeper;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.RuntimeShader;

/** One continuous sheet of coloured light from the system inset into the first rows. */
public final class InboxHeader {
    // Two satin folds. A trace of noise hides the steps between colours.
    private static final String SOURCE =
            "uniform float2 size; uniform float reveal; uniform float dark; uniform float plain; uniform float level;\n"
            + "layout(color) uniform half4 base; layout(color) uniform half4 warm;\n"
            + "layout(color) uniform half4 cool;\n"
            + "half4 main(float2 p) {\n"
            + "  float2 uv = p/size; float x = uv.x; float y = uv.y;\n"
            + "  float arc = .48 - .34*smoothstep(.04,1.,x) + .048*sin(5.1*x);\n"
            + "  float d = y - arc; float f = y - .085 - .23*(1.-x)*(1.-x);\n"
            + "  float ridge = (1.-smoothstep(.0,.13,abs(d)))*smoothstep(-.012,.002,d);\n"
            + "  float fold = (1.-smoothstep(.0,.22,abs(f)))*(1.-smoothstep(-.016,.005,f));\n"
            + "  float glint = (1.-smoothstep(.0,.006,abs(d)))*smoothstep(.24,.91,x);\n"
            + "  float sweep = (1.-smoothstep(0.,.26,abs(x+.24*y-1.95*reveal+.42)));\n"
            + "  float3 dust = fract(p.xyx*.1031); dust += dot(dust,dust.yzx+33.33);\n"
            + "  float grain = fract((dust.x+dust.y)*dust.z)-.5;\n"
            + "  float3 pigment = mix(warm.rgb,cool.rgb,smoothstep(.04,.95,x+.22*d));\n"
            + "  float t = .16+.22*(1.-smoothstep(.0,.61,abs(d+.14)))+.21*ridge+.19*fold;\n"
            + "  t += .29*glint+.16*sweep+.022*grain;\n"
            + "  float cloud = length((uv-float2(.12,.22))*float2(1.13,1.52));\n"
            + "  float mist = .24+.32*(1.-smoothstep(.0,.94,cloud))+.19*x+.018*grain;\n"
            + "  t = mix(t,mist,plain);\n"
            + "  float3 rgb = mix(base.rgb,pigment,t*mix(.69,.85,dark));\n"
            + "  float a = (1.-smoothstep(.06,1.,y+.12*sin(x*5.)*y*(1.-y)))*(.91-.17*reveal);\n"
            + "  a = min(1.,a*level); return half4(rgb*a,a);\n"
            + "}";
    private final Paint paint = new Paint(Paint.DITHER_FLAG);
    private final RectF bar = new RectF();
    private RuntimeShader shader;
    private int lastAccent, lastBase, lastLeft, lastRight;
    private final float[] hsv = new float[3];
    private float lastW, lastH;

    public void draw(Canvas c, float width, float inset, float dp, int base, int accent,
                     String mode, float progress, int left, int right, float strength, float reach) {
        if (width <= 0 || dp <= 0 || Surfaces.BARS_CLEAR.equals(mode)) return;
        // The studio omits the status and filter areas and uses a compact toolbar.
        float height = inset + (inset > 0 ? 64 : 49)*dp;
        bar.set(0,0,width,height);
        boolean wave = Surfaces.BARS_FADE.equals(mode);
        boolean contact = Surfaces.BARS_CONTACT.equals(mode);
        if (!c.isHardwareAccelerated() || (!wave && !contact && !Surfaces.BARS_MIST.equals(mode))) {
            InboxSurface.header(c,bar,inset,dp,base,accent,mode);
        } else {
            float extent = height + (inset > 0 ? 56+200*reach : 50+120*reach)*dp;
            light(c,width,extent,base,accent,contact ? left : 0,contact ? right : 0,
                    progress,strength,wave);
        }
    }

    private void light(Canvas c,float width,float extent,int base,int accent,int left,int right,
                       float progress,float strength,boolean wave) {
        if (shader == null) {
            shader = new RuntimeShader(SOURCE);
            paint.setShader(shader);
        }
        if (lastLeft != left || lastRight != right || lastBase != base || lastAccent != accent || width != lastW || extent != lastH) {
            lastBase = base;
            lastAccent = accent;
            lastW = width;
            lastH = extent;
            lastLeft = left;
            lastRight = right;
            Color.colorToHSV(accent == 0 ? 0xff80b5ed : accent,hsv);
            hsv[1] = Math.max(.39f, hsv[1]);
            int warm = Color.HSVToColor(hsv);
            hsv[0] = (hsv[0]+302)%360;
            hsv[1] = Math.max(.54f, hsv[1]);
            shader.setColorUniform("warm", left == 0 ? warm : RowGlass.onPaper(left, base));
            shader.setColorUniform("cool", right == 0 ? Color.HSVToColor(hsv) : RowGlass.onPaper(right, base));
            shader.setColorUniform("base",base);
            shader.setFloatUniform("dark",Color.luminance(base)<.42f ? 1f : 0f);
            shader.setFloatUniform("size",width,extent);
        }
        shader.setFloatUniform("level",strength/.75f);
        shader.setFloatUniform("plain",wave ? 0f : 1f);
        shader.setFloatUniform("reveal",progress);
        c.drawRect(0,0,width,extent,paint);
    }
}
