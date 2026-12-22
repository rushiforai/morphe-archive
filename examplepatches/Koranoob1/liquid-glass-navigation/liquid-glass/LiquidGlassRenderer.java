/*
 * Lens SDF, circular refraction and spectral weights adapted from AndroidLiquidGlass 2.0.2
 * Copyright 2025 Kyant. Apache-2.0; see liquid-glass/LICENSE-APACHE-2.0.
 * Blur/effect reuse and subtle noise/tint inspired by Haze 2.2.0
 * Copyright 2026 Christopher Banes and the Haze project contributors, Apache-2.0.
 * Modified for Android Views and Morphe; not the original Compose library.
 */
package app.morphe.extension.shared.ui.glass;

import android.graphics.Canvas;
import android.graphics.RecordingCanvas;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Path;
import android.graphics.Shader;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.SurfaceView;
import android.view.TextureView;
import java.util.ArrayList;
import java.util.List;
import androidx.annotation.RequiresApi;

/** Original experimental renderer. Samples the native glass or safe, overlapping sibling content. */
@RequiresApi(33)
final class LiquidGlassRenderer {
    // Adapted from Kyant's RoundedRectRefraction[WithDispersion]ShaderString.
    private static final String SHADER = """
        uniform shader content;
        uniform float4 capsule;
        uniform float radius;
        uniform float2 size;
        uniform float refractionHeight;
        uniform float refractionAmount;
        uniform float chromaticAberration;
        uniform float edgeLight;
        uniform float darkTheme;
        uniform float tintStrength;
        uniform float magnification;
        uniform float frost;
        uniform float frostLevel;
        uniform float outline;
        uniform float sheen;
        uniform float dim;
        float2 safeNormalize(float2 v) {
            return v / max(length(v), 0.0001);
        }
        float sdRoundedRect(float2 coord, float2 halfSize, float radius) {
            float2 cornerCoord = abs(coord) - (halfSize - float2(radius));
            return length(max(cornerCoord, 0.0)) - radius
                   + min(max(cornerCoord.x, cornerCoord.y), 0.0);
        }
        float2 gradSdRoundedRect(float2 coord, float2 halfSize, float radius) {
            float2 cornerCoord = abs(coord) - (halfSize - float2(radius));
            if (cornerCoord.x >= 0.0 || cornerCoord.y >= 0.0) {
                return sign(coord) * safeNormalize(max(cornerCoord, 0.0));
            }
            float gradX = step(cornerCoord.y, cornerCoord.x);
            return sign(coord) * float2(gradX, 1.0 - gradX);
        }
        float circleMap(float x) {
            return 1.0 - sqrt(max(0.0, 1.0 - x*x));
        }
        half4 sampleContent(float2 p) {
            return content.eval(clamp(p, float2(0.5), max(float2(0.5),size-0.5)));
        }
        half4 main(float2 coord) {
            float2 halfSize = (capsule.zw - capsule.xy) * 0.5;
            float2 centeredCoord = coord - (capsule.xy + capsule.zw)*0.5;
            float sd = sdRoundedRect(centeredCoord, halfSize, radius);
            // The final Canvas already clips to this shape. Retain a 2px AA guard,
            // but avoid sampling/lighting the invisible padded RenderNode region.
            if (sd > 2.0) return half4(0.0);
            float depth = max(0.0,-sd);
            float rimWidth = max(1.0,refractionHeight*0.18);
            // Interior pixels do not need SDF normals or optical lighting.
            bool optical = (refractionHeight > 0.01 && -sd < refractionHeight)
                    || (edgeLight > 0.0 && depth < rimWidth);
            float2 normal = float2(0.0);
            if (optical) normal = gradSdRoundedRect(centeredCoord,halfSize,radius);
            float2 refractedCoord = coord - centeredCoord * magnification;
            float2 dispersion = float2(0.0);
            if (refractionHeight > 0.01 && -sd < refractionHeight) {
                float d = circleMap(clamp(1.0+min(sd,0.0)/refractionHeight,0.0,1.0)) * -refractionAmount;
                refractedCoord += d*normal;
                if (chromaticAberration > 0.001) {
                    dispersion = normal*d*chromaticAberration *
                        centeredCoord.x*centeredCoord.y/max(1.0,halfSize.x*halfSize.y);
                }
            }
            // One sample for the resting bar; two extra channel samples only during a press.
            half4 color = sampleContent(refractedCoord);
            if (chromaticAberration > 0.001 && -sd < refractionHeight) {
                color.r = min(sampleContent(refractedCoord+dispersion).r,color.a);
                color.b = min(sampleContent(refractedCoord-dispersion).b,color.a);
            }
            if (edgeLight > 0.0 && depth < rimWidth) {
                float rim = 1.0-smoothstep(0.0,rimWidth,depth);
                float directional = max(0.0,dot(normal,float2(-0.6,-0.8)));
                float opposite = max(0.0,dot(normal,float2(0.6,0.8)));
                float spec = edgeLight*rim*(0.68*directional+0.32*opposite);
                color.rgb = mix(color.rgb,half3(color.a),half(spec));
            }
            // Preserve dark or light icons against opposite-brightness images.
            // Operate on premultiplied RGB and bound all channels, including after specular lighting.
            // A player surface or transient empty native display list can leave holes.
            // Composite only the missing alpha with a theme-matched safety tint; valid
            // opaque content retains the original optical path and sample count.
            half missing = half(1.0) - color.a;
            half support = missing * half(0.66);
            half base = darkTheme > 0.5 ? half(0.065) : half(0.96);
            color.rgb += half3(base * support);
            color.a += support;
            half a = color.a;
            if (darkTheme > 0.5) {
                half peak = max(color.r,max(color.g,color.b));
                color.rgb *= min(half(1.0), half(0.53+(0.25-tintStrength)*0.26)*a/max(peak,half(0.001)));
            } else {
                half low = min(color.r,min(color.g,color.b));
                half lift = max(half(0.0),half(0.57+(tintStrength-0.25)*0.20)*a-low);
                color.rgb = min(color.rgb+lift,half3(a));
            }
            // V12.21: even grey frosted body (iOS-style). Desaturate, then pull toward one
            // grey level so the bar reads the same over any content.
            if (frost > 0.001) {
                half luma = dot(color.rgb, half3(0.299,0.587,0.114));
                half3 grey = half3(mix(luma, half(frostLevel)*a, half(0.8)));
                color.rgb = mix(color.rgb, grey, half(frost));
            }
            // V12.22: darkened clear glass (reference photos): content keeps its colour and shape.
            if (dim > 0.001) color.rgb *= half(1.0 - dim);
            // V12.21.2: soft light sheen in the upper part, so the grey reads as glass, not plastic.
            if (sheen > 0.001) {
                float hgt = max(1.0, capsule.w - capsule.y);
                half glow = half(sheen * (1.0 - smoothstep(0.0, 0.55*hgt, coord.y - capsule.y)));
                color.rgb = min(color.rgb + half3(glow*a), half3(a));
            }
            // V12.21: thin dark outer outline; the specular rim stays just inside it.
            if (outline > 0.001) {
                float ow = max(1.0, outline);
                half edge = half(1.0 - smoothstep(0.35*ow, ow, depth));
                color.rgb *= half(1.0) - half(darkTheme > 0.5 ? 0.75 : 0.30)*edge;
            }
            return color;
        }
        """;
    private final float blurDp, bend, shine, tint;
    private final int quality;
    LiquidGlassRenderer(float blurDp, float bend, float shine, float tint, int quality) {
        this.quality = quality;
        this.blurDp = blurDp;
        this.bend = bend;
        this.shine = shine;
        this.tint = tint;
    }
    private final RuntimeShader shader = new RuntimeShader(SHADER);
    private final RenderNode node = new RenderNode("LiquidGlassNavigation");
    private final RenderNode capture = new RenderNode("LiquidGlassSource");
    private int captureW, captureH;
    private long lastScan = -10000L, rawRetryAfter;
    private final RectF lastScanCapsule = new RectF();
    private final Rect lastScanBounds = new Rect();
    private int lastScanX, lastScanY;
    private final List<View> sourceParents = new ArrayList<>();
    private boolean sourceWasRaw, rawReported;
    private final Rect coverage = new Rect();
    private RenderNode selectionNode;
    private RuntimeShader selectionShader;
    private final Rect selectionCrop = new Rect();
    private final Rect previousCrop = new Rect();
    private final Path selectionClip = new Path();
    private final RectF previousSelection = new RectF();
    private float previousSelectionRadius = -1;
    private float selectionDensity = -1f;
    private boolean nativeDirty = true;
    private long lastNativeRecord = -10000L;
    private Drawable lastNativeBackground;
    private final Rect lastNativeBounds = new Rect();
    private final RectF lastNativeCapsule = new RectF();
    void invalidateNative() { nativeDirty = true; }
    void onAppBackgroundChanged() {
        nativeDirty = true;
        ready = false;
        lastScan = -10000L;
        lastRawRecord = -10000L;
        sources.clear();
        sourceParents.clear();
        // The same-sized player transition may replace the underlying view tree.
        // Force a fresh source recording without rebuilding the shader or motion state.
        sourceWasRaw = false;
        lastNativeBackground = null;
    }
    private boolean ready, reported;
    boolean isReady() { return ready; }

    // V10.5: a frame drawn while the bar is fully off-screen (e.g. while the miniplayer
    // slides in) cannot see any raw source, and the native app background can have empty
    // bounds at that moment. The app then slides the bar in by translation only, so that
    // frame would be shown until something else invalidates the bar. Remember it and let
    // the existing pre-draw hook request a redraw once the bar is visible again.
    // At most two redraw requests per stale episode, so a persistently degraded state can
    // never turn the pre-draw hook into a frame loop. A clean frame resets the episode.
    private boolean staleOffscreen, frameStale;
    private int staleRetries;
    boolean needsVisibleRedraw(View target) {
        if (!staleOffscreen || staleRetries >= 2) return false;
        if (!target.isShown() || !target.getGlobalVisibleRect(targetVisible)) return false;
        staleOffscreen = false;
        staleRetries++;
        return true;
    }
    private boolean rawSources;
    // V12.22.4: a playing feed video (SurfaceView/TextureView) is never captured, so the raw
    // copy shows the still thumbnail left below it. With the clear V12.22 glass that reads as
    // a wrong picture inside the bar and lens. While such a surface is under the bar, blur
    // more so only its colours remain. Updated at discovery cadence only.
    private static final float SURFACE_BLUR_DP = 14f;
    private boolean surfaceUnderBar, blurSurface, selectionSurface;
    private final Rect surfaceRect = new Rect();
    private float density = 1f, cachedDensity = -1f, previousProgress = -1f;
    private RenderEffect cachedBlur;
    private boolean lastDark, selectionDark;
    private long lastRawRecord = Long.MIN_VALUE;
    private int lastRawX, lastRawY;
    private final RectF rawBounds = new RectF();
    void reset() { ready = false; }
    private final RectF lastCapsule = new RectF();
    private int lastWidth, lastHeight;
    private float lastRadius = -1;

    private final int[] targetLocation = new int[2];
    // V10.6: while the floating miniplayer is shown, YouTube reports the PivotBar laid out
    // about one bar height below the window (window y ~= bottom), with no translation of
    // its own, yet the bar is still drawn at its resting position. Sampling at the reported
    // position reads below the screen (transparent => safety tint => dark bar). When the bar
    // is not moved by itself and is displaced down by at most its own height, sample at the
    // last fully visible resting position instead. Real hides (own translationY) are untouched.
    private int restX, restY = Integer.MIN_VALUE, restW, restH;
    private boolean displaced, displacedLogged;
    private void resolveTargetLocation(View target) {
        target.getLocationInWindow(targetLocation);
        final int w = target.getWidth(), h = target.getHeight();
        final int windowH = target.getRootView().getHeight();
        final boolean ownMove = Math.abs(target.getTranslationY()) > 0.5f
                || Math.abs(target.getTranslationX()) > 0.5f;
        displaced = false;
        if (ownMove || h <= 0 || windowH <= 0) return;
        if (targetLocation[1] >= 0 && targetLocation[1] + h <= windowH) {
            restX = targetLocation[0]; restY = targetLocation[1]; restW = w; restH = h;
            return;
        }
        final int drop = targetLocation[1] - restY;
        if (restY != Integer.MIN_VALUE && restW == w && restH == h && restX == targetLocation[0]
                && targetLocation[1] + h > windowH && drop > 0 && drop <= h + 2) {
            displaced = true;
            targetLocation[1] = restY;
            if (!displacedLogged) {
                displacedLogged = true;
                android.util.Log.i("LiquidGlassNavigation", "v10.6 displaced PivotBar sampled at resting position; reportedY="
                        + (restY + drop) + " restY=" + restY + " window=" + windowH);
            }
        }
    }
    /** Visible rect of the bar in window coordinates, honouring a displaced resting position. */
    private boolean targetRect(View target) {
        if (displaced) {
            targetVisible.set(targetLocation[0], targetLocation[1],
                    targetLocation[0] + target.getWidth(), targetLocation[1] + target.getHeight());
            return true;
        }
        return target.getGlobalVisibleRect(targetVisible);
    }
    private final int[] sourceLocation = new int[2];
    private final Rect visible = new Rect();
    private final Rect targetVisible = new Rect();
    private final List<View> sources = new ArrayList<>();

    boolean draw(Canvas canvas, Drawable background, View target, Rect bounds, RectF capsule, float radius, boolean dark, boolean moving, boolean rapid) {
        ready = false;
        if (GlassBackdrop.isRecording()) return false;
        frameStale = false;
        final int w=bounds.width(), h=bounds.height();
        if(w<=0||h<=0) return false;
        final long now=SystemClock.uptimeMillis();
        density=target.getResources().getDisplayMetrics().density;
        final boolean preferRaw=quality>0 || background==null;
        final long normalInterval=quality==2?17L:quality==1?34L:67L;
        // Avoid coinciding expensive raw hierarchy recordings with spring frames.
        // Geometry changes still force immediate recording; normal cadence resumes at rest.
        final long interval=moving?Math.max(rapid?50L:34L,normalInterval):normalInterval;
        if(preferRaw) resolveTargetLocation(target);
        final boolean geometryChanged=lastRawX!=targetLocation[0]||lastRawY!=targetLocation[1]
                || !rawBounds.equals(capsule)||captureW!=w||captureH!=h;
        boolean raw=false;
        boolean rescanned=false;
        if(preferRaw && now>=rawRetryAfter) {
            // Discover topology less often than we record content. Scrolling still
            // updates at the original quality interval. Geometry or invalid cached
            // sources force immediate rediscovery.
            final long scanInterval=quality==2?85L:quality==1?120L:180L;
            boolean scanGeometry=lastScanX!=targetLocation[0]||lastScanY!=targetLocation[1]
                    ||!lastScanCapsule.equals(capsule)||!lastScanBounds.equals(bounds);
            if(scanGeometry||now-lastScan>=scanInterval
                    ||(!sources.isEmpty()&&(now-lastRawRecord>=interval)
                    && !cachedSourcesValid(target))) {
                lastScan=now;
                lastScanX=targetLocation[0];lastScanY=targetLocation[1];
                lastScanCapsule.set(capsule);lastScanBounds.set(bounds);
                collectSources(target);
                rescanned=true;
            }
            raw=!sources.isEmpty();
        } else {sources.clear();sourceParents.clear();lastScan=-10000L;}
        final boolean refreshRaw=raw && (!sourceWasRaw||!capture.hasDisplayList()
                ||geometryChanged||rescanned||now-lastRawRecord>=interval);
        if(refreshRaw) {
            RecordingCanvas cc=capture.beginRecording(w,h);
            boolean success=false;
            try {
                cc.translate(-bounds.left,-bounds.top);
                // Restrict raw view traversal/draw to the same finite source bounds
                // as the RenderNode. Keep all pixels available to lens/blur sampling.
                cc.clipRect(bounds);
                for(View source:sources) {
                    source.getLocationInWindow(sourceLocation);
                    int save=cc.save();
                    try {
                        cc.translate(sourceLocation[0]-targetLocation[0],sourceLocation[1]-targetLocation[1]);
                        cc.translate(-source.getScrollX(),-source.getScrollY());
                        GlassBackdrop.drawWithoutSurfaceViews(cc,source);
                    } finally { cc.restoreToCount(save); }
                }
                success=true;
            } catch(RuntimeException|LinkageError ex) {
                rawRetryAfter=now+5000L;
                android.util.Log.w("LiquidGlassNavigation","Raw capture unavailable; using native backdrop",ex);
            } finally {capture.endRecording();}
            if(success) {
                lastRawRecord=now; lastRawX=targetLocation[0];lastRawY=targetLocation[1];
                rawBounds.set(capsule);
            } else {raw=false;sources.clear();sourceParents.clear();lastScan=-10000L;nativeDirty=true;}
        }
        if(!raw) {
            if(background==null) return false;
            // An empty-bounds native background draws nothing; recording it would replace the
            // last valid backdrop with transparency (shader safety tint => dark, opaque bar).
            final boolean emptyNative=background.getBounds().isEmpty();
            if(emptyNative) { staleOffscreen=true; frameStale=true; }
            boolean refreshNative=sourceWasRaw||nativeDirty||lastNativeBackground!=background
                    ||!capture.hasDisplayList()||captureW!=w||captureH!=h
                    ||!lastNativeBounds.equals(bounds)||!lastNativeCapsule.equals(capsule)
                    ||now-lastNativeRecord>=16L;
            if(refreshNative && emptyNative && capture.hasDisplayList()
                    && captureW==w && captureH==h) {
                // Keep the previous backdrop; retry native recording on the next frame.
                nativeDirty=true;
            } else if(refreshNative) {
                RecordingCanvas cc=capture.beginRecording(w,h);
                try {
                    nativeDirty=false;cc.translate(-bounds.left,-bounds.top);background.draw(cc);
                } finally {capture.endRecording();}
                lastNativeRecord=now;lastNativeBackground=background;
                lastNativeBounds.set(bounds);lastNativeCapsule.set(capsule);
            }
        } else {lastNativeBackground=null;nativeDirty=true;}
        sourceWasRaw=raw;
        if(captureW!=w||captureH!=h||!node.hasDisplayList()) {
            capture.setPosition(0,0,w,h);
            node.setPosition(0,0,w,h);
            RecordingCanvas cc=node.beginRecording(w,h);
            try {cc.drawRenderNode(capture);} finally {node.endRecording();}
            captureW=w;captureH=h;
        }
        final float l=capsule.left-bounds.left,t=capsule.top-bounds.top;
        final float rr=capsule.right-bounds.left,b=capsule.bottom-bounds.top;
        final boolean surfaceBlur=raw&&surfaceUnderBar;
        if(w!=lastWidth||h!=lastHeight||radius!=lastRadius||rawSources!=raw
                ||blurSurface!=surfaceBlur
                ||cachedDensity!=density||lastDark!=dark
                ||lastCapsule.left!=l||lastCapsule.top!=t||lastCapsule.right!=rr||lastCapsule.bottom!=b) {
            shader.setFloatUniform("size",(float)w,(float)h);
            shader.setFloatUniform("capsule",l,t,rr,b);
            shader.setFloatUniform("radius",Math.max(1f,Math.min(radius,Math.min(rr-l,b-t)/2)));
            shader.setFloatUniform("refractionHeight",Math.min(22f*density*bend,(b-t)*0.49f));
            // V12.20: stronger edge refraction. A larger pull than the band width makes the
            // outer few dp show content from deeper inside, flipped, like a thick glass rim.
            // Same sample count; only the displacement changes.
            shader.setFloatUniform("refractionAmount",Math.min(42f*density*bend,(b-t)*1.0f));
            shader.setFloatUniform("chromaticAberration",quality==2&&bend>0f?0.10f:0f);
            shader.setFloatUniform("edgeLight",Math.min(0.48f,0.25f*shine));
            shader.setFloatUniform("tintStrength",tint);
            shader.setFloatUniform("darkTheme",dark?1f:0f);
            shader.setFloatUniform("magnification",0f);
            // V12.21: frosted grey body + dark outline (reference: iOS YouTube bar).
            // V12.21.1: more neutral and darker grey (user feedback: body followed content colour).
            // V12.22: the reference bar is darkened clear glass, not grey frost: over white it is
            // grey, over a face it is a darker face. No grey mix; dim instead; light blur.
            shader.setFloatUniform("frost",dark?0f:0.12f);
            shader.setFloatUniform("frostLevel",dark?0.27f:0.80f);
            shader.setFloatUniform("sheen",dark?0.03f:0.02f);
            shader.setFloatUniform("dim",dark?0.15f:0f);
            shader.setFloatUniform("outline",2.0f*density);
            RenderEffect effect=RenderEffect.createRuntimeShaderEffect(shader,"content");
            float blurDpActual=raw?blurDp*(quality==2?0.45f:quality==1?0.62f:1f):Math.max(0f,blurDp-2.8f);
            // V12.22: light blur floor on the raw path (reference: shapes stay readable).
            if(raw) blurDpActual=Math.max(blurDpActual,3f);
            if(surfaceBlur) blurDpActual=Math.max(blurDpActual,SURFACE_BLUR_DP);
            if(blurDpActual>0.01f) {
                if(cachedBlur==null||cachedDensity!=density||rawSources!=raw||blurSurface!=surfaceBlur) {
                    float blur=Math.max(0.5f,blurDpActual*density);
                    cachedBlur=RenderEffect.createBlurEffect(blur,blur,Shader.TileMode.CLAMP);
                }
                effect=RenderEffect.createChainEffect(effect,cachedBlur);
            }
            node.setRenderEffect(effect);
            rawSources=raw;blurSurface=surfaceBlur;cachedDensity=density;lastDark=dark;
            lastWidth=w;lastHeight=h;lastRadius=radius;lastCapsule.set(l,t,rr,b);
        }
        int save=canvas.save();
        try {canvas.translate(bounds.left,bounds.top);canvas.drawRenderNode(node);}
        finally {canvas.restoreToCount(save);}
        ready=true;
        if(!frameStale) { staleOffscreen=false; staleRetries=0; }
        if(!reported||rawReported!=raw) {
            rawReported=raw;reported=true;
            android.util.Log.i("LiquidGlassNavigation","v10.3 renderer active; source="+(raw?"raw":"native")+"; quality="+quality);
        }
        return true;
    }

    /** Independent convex lens; reuse the padded tab-sized recording and clip geometry. */
    boolean drawSelection(Canvas canvas, Rect bounds, RectF rect, float radius, float progress) {
        if (quality==0 || !ready || !canvas.isHardwareAccelerated() || GlassBackdrop.isRecording()) return false;
        final int fullW = bounds.width(), fullH = bounds.height();
        if (fullW <= 0 || fullH <= 0 || rect.isEmpty()) return false;
        if (selectionNode == null) {
            selectionNode = new RenderNode("LiquidGlassSelection");
            selectionShader = new RuntimeShader(SHADER);
        }
        progress = Math.max(0f,Math.min(1f,Math.round(progress*20f)/20f));
        // Reserve enough source pixels for maximum refraction and chromatic displacement.
        // Keep padding constant over the press animation to avoid unnecessary size changes.
        final int pad = (int)Math.ceil(24f*density*bend*1.30f + 2f);
        // Snap the recording bounds outward to an 8px grid. The lens itself
        // remains at its exact position; padding never decreases.
        selectionCrop.set(Math.floorDiv((int)Math.floor(rect.left-bounds.left)-pad,8)*8,
                Math.floorDiv((int)Math.floor(rect.top-bounds.top)-pad,8)*8,
                Math.floorDiv((int)Math.ceil(rect.right-bounds.left)+pad+7,8)*8,
                Math.floorDiv((int)Math.ceil(rect.bottom-bounds.top)+pad+7,8)*8);
        if (!selectionCrop.intersect(0,0,fullW,fullH)) return false;
        final int w=selectionCrop.width(), h=selectionCrop.height();
        final boolean cropChanged=!previousCrop.equals(selectionCrop);
        final boolean shapeChanged=!previousSelection.equals(rect)||radius!=previousSelectionRadius;
        if (cropChanged || shapeChanged
                || previousProgress != progress || selectionDark != lastDark || selectionDensity != density
                || selectionSurface != blurSurface) {
            selectionShader.setFloatUniform("size",(float)w,(float)h);
            selectionShader.setFloatUniform("capsule",
                    rect.left-bounds.left-selectionCrop.left, rect.top-bounds.top-selectionCrop.top,
                    rect.right-bounds.left-selectionCrop.left, rect.bottom-bounds.top-selectionCrop.top);
            selectionShader.setFloatUniform("radius",Math.max(1f,radius));
            selectionShader.setFloatUniform("refractionHeight",Math.min((14f+5f*progress)*density*bend,rect.height()*0.49f));
            selectionShader.setFloatUniform("refractionAmount",(13f+9f*progress)*density*bend);
            selectionShader.setFloatUniform("chromaticAberration",bend>0f?(quality==2?0.20f+0.12f*progress:0.12f*progress):0f);
            selectionShader.setFloatUniform("magnification",Math.min(0.32f,(0.16f+0.08f*progress)*bend));
            // V12.21: brighter, separate lens: lighter grey at rest, clearer when held, strong rim.
            selectionShader.setFloatUniform("edgeLight",Math.min(0.85f,(0.50f+0.15f*progress)*shine));
            selectionShader.setFloatUniform("frost",(lastDark?0.30f:0.20f)*(1f-0.7f*progress));
            selectionShader.setFloatUniform("frostLevel",lastDark?0.62f:0.95f);
            selectionShader.setFloatUniform("dim",0f);
            selectionShader.setFloatUniform("outline",0f);
            selectionShader.setFloatUniform("sheen",lastDark?0.05f:0.03f);
            // V12.22: brighter clear lens than the body (less dark-theme compression).
            // V12.22.1: -0.6 left the lens as vivid, sharp raw content next to the dimmed body
            // (looked like a sticker/glitch). Keep it lighter than the body, not unprocessed.
            selectionShader.setFloatUniform("tintStrength",lastDark?tint-0.3f:tint);
            selectionShader.setFloatUniform("darkTheme",lastDark?1f:0f);
            selectionDark=lastDark;
            selectionDensity=density;
            previousProgress=progress;
            selectionNode.setPosition(0,0,w,h);
            // V12.13: frosted at rest like the bar; the blur clears as the pill is held so
            // the press lens reads sharp (LiquidBottomTabs/YTXTube). Progress is quantised
            // to 1/20, so effects are rebuilt at most 20 times per press.
            RenderEffect selectionEffect=RenderEffect.createRuntimeShaderEffect(selectionShader,"content");
            // V12.22.1: at rest blur at least as much as the body (raw floor 3dp).
            float frost=Math.max(3f,Math.min(6f,Math.max(2f,blurDp*0.5f)))*density*(1f-progress);
            // V12.22.4: over a playing video keep the lens blurred (less while held).
            if(blurSurface) frost=Math.max(frost,SURFACE_BLUR_DP*density*(1f-0.5f*progress));
            selectionSurface=blurSurface;
            if(frost>0.5f) selectionEffect=RenderEffect.createChainEffect(selectionEffect,
                    RenderEffect.createBlurEffect(frost,frost,Shader.TileMode.CLAMP));
            selectionNode.setRenderEffect(selectionEffect);
            previousSelection.set(rect);
            previousSelectionRadius=radius;
        }
        // The nested RenderNode references the current bar display list. Re-record only
        // when its crop/translation changes, not for every press animation frame.
        if (cropChanged || !selectionNode.hasDisplayList()) {
            RecordingCanvas recording=selectionNode.beginRecording(w,h);
            try {
                recording.translate(-selectionCrop.left,-selectionCrop.top);
                recording.drawRenderNode(capture);
            } finally {
                selectionNode.endRecording();
            }
            previousCrop.set(selectionCrop);
        }
        int save=canvas.save();
        try {
            if(shapeChanged||selectionClip.isEmpty()){
                selectionClip.reset();
                selectionClip.addRoundRect(rect,radius,radius,Path.Direction.CW);
            }
            canvas.clipPath(selectionClip);
            canvas.translate(bounds.left+selectionCrop.left,bounds.top+selectionCrop.top);
            canvas.drawRenderNode(selectionNode);
        } finally {
            canvas.restoreToCount(save);
        }
        return true;
    }

    private boolean cachedSourcesValid(View target) {
        if(!targetRect(target)) return false;
        coverage.setEmpty();
        for(int i=0;i<sources.size();i++){
            View source=sources.get(i);
            if(source.getParent()!=sourceParents.get(i)||!source.isAttachedToWindow()
                    ||!source.isShown()||source.getAlpha()<=0f
                    ||!source.getGlobalVisibleRect(visible)||!visible.intersect(targetVisible)) return false;
            coverage.union(visible);
        }
        return (long)coverage.width()*coverage.height()>=Math.max(1L,
                (long)targetVisible.width()*targetVisible.height())*0.55f;
    }

    private void collectSources(View target) {
        sources.clear();
        sourceParents.clear();
        surfaceUnderBar = false;
        if (!targetRect(target)) {
            staleOffscreen = true;
            frameStale = true;
            return;
        }
        // Traverse from the outermost relevant parent to the target. Only earlier siblings
        // intersecting the target's visible area are considered; never record an ancestor.
        coverage.setEmpty();
        collectEarlierSiblings(target, 0);
        if((long)coverage.width()*coverage.height()<Math.max(1L,(long)targetVisible.width()*targetVisible.height())*0.55f) {
            sources.clear();sourceParents.clear();
        }
        for (int i = 0; i < sources.size() && !surfaceUnderBar; i++) findSurface(sources.get(i), 0);
        surfDiag(target);
    }

    // TEMP SURF_DIAG (V12.22.5): why V12.22.4 does not see the feed video. At most once per
    // 2s, walk the window for SurfaceView/TextureView and log only when the summary changes;
    // at most 20 lines per process. No pixel reads, no extra frames. Remove after diagnosis.
    private static int surfDiagLines;
    private long surfDiagAt = Long.MIN_VALUE;
    private String surfDiagLast;
    private final List<View> surfDiagFound = new ArrayList<>();
    private int surfDiagVisited;
    private void surfDiag(View target) {
        if (surfDiagLines >= 20) return;
        final long now = SystemClock.uptimeMillis();
        if (now - surfDiagAt < 2000L) return;
        surfDiagAt = now;
        try {
            surfDiagFound.clear(); surfDiagVisited = 0;
            surfDiagWalk(target.getRootView(), 0);
            int hit = 0;
            final StringBuilder d = new StringBuilder();
            for (int i = 0; i < surfDiagFound.size() && i < 4; i++) {
                View v = surfDiagFound.get(i);
                Rect r = new Rect();
                boolean vis = v.getGlobalVisibleRect(r);
                boolean meets = vis && Rect.intersects(r, targetVisible);
                if (meets) hit++;
                d.append(" s").append(i).append('=').append(v.getClass().getName())
                        .append(vis ? r.toShortString() : "[novis]")
                        .append(" shown=").append(v.isShown()).append(" a=").append(v.getAlpha())
                        .append(" meets=").append(meets).append(" up=[");
                View c = v;
                for (int k = 0; k < 8 && c.getParent() instanceof View p; k++) {
                    c = p;
                    if (k > 0) d.append(',');
                    d.append(c.getClass().getSimpleName());
                    int id = c.getId();
                    if (id != View.NO_ID) {
                        try { d.append('@').append(c.getResources().getResourceEntryName(id)); }
                        catch (RuntimeException ignored) { }
                    }
                    if (sources.contains(c)) d.append("*SRC");
                    if (c == target.getParent()) d.append("*BARPARENT");
                }
                d.append(']');
            }
            final StringBuilder src = new StringBuilder();
            for (int i = 0; i < sources.size() && i < 4; i++) {
                if (i > 0) src.append(',');
                src.append(sources.get(i).getClass().getSimpleName());
            }
            final String sig = surfaceUnderBar + "/" + sources.size() + "/" + surfDiagFound.size() + "/" + hit;
            if (sig.equals(surfDiagLast)) return;
            surfDiagLast = sig;
            surfDiagLines++;
            android.util.Log.i("LiquidGlassNavigation", "SURF_DIAG under=" + surfaceUnderBar
                    + " n=" + sources.size() + " src=[" + src + "] bar=" + targetVisible.toShortString()
                    + " surfaces=" + surfDiagFound.size() + " meets=" + hit + " visited=" + surfDiagVisited + d);
        } catch (RuntimeException ex) {
            surfDiagLines = 20;
        }
    }
    private void surfDiagWalk(View v, int depth) {
        if (depth > 40 || surfDiagVisited > 4000 || surfDiagFound.size() >= 8) return;
        surfDiagVisited++;
        if (v instanceof SurfaceView || v instanceof TextureView) { surfDiagFound.add(v); return; }
        if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) surfDiagWalk(g.getChildAt(i), depth + 1);
    }

    // Only descends into children whose visible area meets the bar; depth bounded.
    private void findSurface(View view, int depth) {
        if (surfaceUnderBar || depth > 10 || !(view instanceof ViewGroup group)) return;
        for (int i = 0; i < group.getChildCount() && !surfaceUnderBar; i++) {
            View child = group.getChildAt(i);
            if (!child.isShown() || child.getAlpha() <= 0f
                    || !child.getGlobalVisibleRect(surfaceRect)
                    || !Rect.intersects(surfaceRect, targetVisible)) continue;
            if (child instanceof SurfaceView || child instanceof TextureView) surfaceUnderBar = true;
            else findSurface(child, depth + 1);
        }
    }

    private void collectEarlierSiblings(View branch, int depth) {
        if (depth >= 12 || !(branch.getParent() instanceof ViewGroup group)) return;
        collectEarlierSiblings(group, depth + 1);
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child == branch) break;
            if (sources.size() >= 12) break;
            if ((child instanceof SurfaceView || child instanceof TextureView)
                    && child.isShown() && child.getGlobalVisibleRect(surfaceRect)
                    && Rect.intersects(surfaceRect, targetVisible)) surfaceUnderBar = true;
            if (child instanceof SurfaceView || child instanceof TextureView
                    || !child.isShown() || child.getAlpha() <= 0
                    || child.getZ() > branch.getZ()
                    || !child.getGlobalVisibleRect(visible)
                    || !Rect.intersects(visible, targetVisible)) continue;
            sources.add(child);
            sourceParents.add(group);
            if(visible.intersect(targetVisible)) coverage.union(visible);
        }
    }
}
