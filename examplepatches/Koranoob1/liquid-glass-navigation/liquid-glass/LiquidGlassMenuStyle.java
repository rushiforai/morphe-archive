/*
 * Menu lens profile adapted from AndroidLiquidGlass 2.0.2:
 * Copyright 2025 Kyant, licensed under Apache-2.0.
 * Clear diffusion design informed by Haze 2.2.0:
 * Copyright 2026 Christopher Banes and the Haze project contributors.
 * See THIRD_PARTY.md and LICENSE-APACHE-2.0 for attribution and license.
 */
package app.morphe.extension.shared.patches.glassmenus;

import android.content.Context;
import android.graphics.RenderEffect;
import android.graphics.RuntimeShader;
import android.os.Build;
import android.os.PowerManager;
import androidx.annotation.RequiresApi;
import app.morphe.extension.shared.Utils;

/** Separate optional patch marker; ordinary navigation and menu behavior stay independent. */
public final class LiquidGlassMenuStyle {
    public static boolean isPatchIncluded(){return false;}

    /** Connection: what draws the glass of the menus, or null for the official glass. */
    static GlassMenusPatch.BackdropRenderer renderer(){
        return isPatchIncluded()&&Build.VERSION.SDK_INT>=33?new LiquidGlassMenuBackdrop():null;
    }

    static boolean isPowerAllowed(){
        Context context=Utils.isContextSet()?Utils.getContext():null;
        PowerManager pm=context==null?null:context.getSystemService(PowerManager.class);
        return pm==null||(!pm.isPowerSaveMode()&&pm.getCurrentThermalStatus()<PowerManager.THERMAL_STATUS_SEVERE);
    }

    @RequiresApi(33)
    static final class Optics {
        // V11.2: shallow diffusion, circular edge refraction and analytic bevel lighting.
        // V11.3: vibrancy (saturation) and edge-band chromatic dispersion, no extra pass.
        // V11.4: two-layer specular highlight (thin bright rim + soft inner glow) lit from
        // the top, brightest along the top edge and faint on the opposite edge.
        private static final String SHADER="""
            uniform shader content;
            uniform float2 size;
            uniform float2 corners;
            uniform float edge;
            uniform float strength;
            uniform float bevel;
            uniform float saturation;
            uniform float dispersion;
            uniform float rimWidth;
            half4 vibrant(half4 c){
                half l=dot(c.rgb,half3(0.2126,0.7152,0.0722));
                c.rgb=clamp(mix(half3(l),c.rgb,half(saturation)),half3(0.0),half3(c.a));
                return c;
            }
            half4 main(float2 xy){
                float2 p=xy-size*0.5;
                float r=min(p.y<0.0?corners.x:corners.y,min(size.x,size.y)*0.5);
                float2 q=abs(p)-size*0.5+r;
                float sd=length(max(q,float2(0.0)))+min(max(q.x,q.y),0.0)-r;
                if(sd>0.0)return content.eval(xy);
                // Very subtle central magnification, with the edge band handling refraction.
                float2 centerSample=xy-p*0.025;
                if(sd< -edge)return vibrant(content.eval(centerSample));
                float2 n;
                if(q.x>0.0&&q.y>0.0)n=normalize(max(q,float2(0.0)))*sign(p);
                else n=q.x>q.y?float2(sign(p.x),0.0):float2(0.0,sign(p.y));
                float t=clamp(1.0+sd/edge,0.0,1.0);
                // Kyant-inspired circular lens curve, blended with a smooth
                // shoulder to keep the transition into the center continuous.
                float circular=1.0-sqrt(max(0.0,1.0-t*t));
                float shoulder=t*t*(3.0-2.0*t);
                float bend=mix(shoulder,circular,0.55)*strength;
                float2 lo=float2(0.5),hi=max(float2(0.5),size-float2(0.5));
                float2 sampleAt=clamp(centerSample-n*bend,lo,hi);
                half4 c=content.eval(sampleAt);
                // Dispersion follows the bend, so it fades to zero at the inner band edge.
                float2 split=n*bend*dispersion;
                if(dispersion>0.0&&bend>0.5){
                    c.r=min(content.eval(clamp(sampleAt+split,lo,hi)).r,c.a);
                    c.b=min(content.eval(clamp(sampleAt-split,lo,hi)).b,c.a);
                }
                c=vibrant(c);
                // Analytic highlight: no extra backdrop sample or render pass.
                float band=1.0-smoothstep(0.0,bevel,-sd);
                float rim=1.0-smoothstep(0.0,rimWidth,-sd);
                float direction=dot(n,float2(-0.4472136,-0.8944272));
                float front=max(direction,0.0);
                float back=max(-direction,0.0);
                float f2=front*front;
                float glint=rim*(0.05+0.32*f2*front+0.12*back*back)
                        +band*(0.02+0.11*f2+0.035*back*back);
                float shade=band*(1.0-band)*0.16*back;
                c.rgb=mix(c.rgb,half3(c.a),half(glint));
                c.rgb*=half(1.0-shade);
                return c;
            }
            """;
        static RenderEffect effect(int w,int h,float top,float bottom,float density,RenderEffect blur){
            RuntimeShader shader=new RuntimeShader(SHADER);
            shader.setFloatUniform("size",(float)w,(float)h);
            shader.setFloatUniform("corners",Math.max(0f,top),Math.max(0f,bottom));
            shader.setFloatUniform("edge",Math.max(1f,Math.min(32f*density,Math.min(w,h)*0.34f)));
            shader.setFloatUniform("strength",Math.min(26f*density,Math.min(w,h)*0.22f));
            shader.setFloatUniform("bevel",Math.max(1f,Math.min(5f*density,Math.min(w,h)*0.12f)));
            shader.setFloatUniform("saturation",1.25f);
            shader.setFloatUniform("dispersion",0.10f);
            shader.setFloatUniform("rimWidth",Math.max(1f,Math.min(1.4f*density,Math.min(w,h)*0.04f)));
            RenderEffect lens=RenderEffect.createRuntimeShaderEffect(shader,"content");
            return blur==null?lens:RenderEffect.createChainEffect(lens,blur);
        }
    }
    private LiquidGlassMenuStyle(){}
}
