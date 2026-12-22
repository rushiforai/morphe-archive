package com.waze.gw;

import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.SurfaceTexture;
import android.opengl.*;
import android.os.Handler;
import android.view.Surface;
import java.nio.*;
import static android.opengl.EGL14.*;
import static android.opengl.GLES20.*;
import static android.opengl.GLES11Ext.GL_TEXTURE_EXTERNAL_OES;
import static com.waze.gw.SatelliteGrid.SIDE;

/** All calls run on one EGL thread. The Waze frame never leaves GPU memory. */
final class SatelliteGL {
    private static final String VERT =
        "attribute vec2 pos; uniform mat4 image; varying vec2 uv; varying vec2 screen;"+
        "void main(){gl_Position=vec4(pos,0.,1.);vec2 p=pos*.5+.5;"+
        "uv=(image*vec4(p,0.,1.)).xy; screen=vec2(p.x,1.-p.y);}";
    // Derive coverage from Waze's resolved colour. Partial pixels already contain the
    // old ground fill, so replacing them outright leaves a bright/dark fringe.
    private static final String FRAG = """
        #extension GL_OES_EGL_image_external : require
        precision highp float;
        varying vec2 uv;
        varying vec2 screen;
        uniform samplerExternalOES frame;
        uniform sampler2D atlas;
        uniform mat3 geo;
        uniform vec2 origin;
        uniform vec4 stepUV;
        uniform int enabled;
        uniform float halfTexel;
        const float side=ATLAS_SIDE.0;

        float largest(vec3 c) { return max(max(c.r,c.g),c.b); }
        float matchColor(vec3 p,vec3 rgb) {
            return 1.-smoothstep(1.5,3.5,largest(abs(p-rgb)));
        }
        vec2 ground(vec3 p) {
            float day=max(matchColor(p,vec3(247,248,245)),matchColor(p,vec3(242,242,237)));
            // Parks fade into the surrounding ground when zooming out.
            vec3 park=vec3(163,226,178);
            float fade=clamp((p.r-park.r)/81.,0.,.80);
            vec3 tint=mix(park,vec3(244,245,241),fade);
            day=max(day,1.-smoothstep(3.,6.,largest(abs(p-tint))));
            float night=max(matchColor(p,vec3(39,46,58)),matchColor(p,vec3(43,58,77)));
            night=max(night,max(matchColor(p,vec3(0)),matchColor(p,vec3(5,8,11))));
            night=max(night,max(matchColor(p,vec3(8,39,26)),matchColor(p,vec3(37,105,80))));
            return vec2(day,night);
        }
        vec3 sampleFrame(vec2 offset) { return texture2D(frame,uv+offset).rgb*255.; }

        void main() {
            if (enabled==2) { gl_FragColor=texture2D(atlas,screen); return; }
            vec3 base=texture2D(frame,uv).rgb;
            gl_FragColor=vec4(base,1.);
            if (enabled==0) return;
            vec3 p=base*255.;
            vec3 background=p;
            vec2 mask=ground(p);
            float coverage=1.;
            float soften=0.;
            if (mask.x+mask.y<.99) {
                // Resolve across the stronger gradient, never along the road.
                vec3 l=sampleFrame(-stepUV.xy), r=sampleFrame(stepUV.xy);
                vec3 u=sampleFrame(-stepUV.zw), d=sampleFrame(stepUV.zw);
                float dx=dot(l-r,l-r), dy=dot(u-d,u-d);
                float contrast=max(dx,dy);
                if (contrast>144.) {
                    vec3 a=dx>dy?l:u, b=dx>dy?r:d;
                    vec2 ma=ground(a), mb=ground(b);
                    bool ga=ma.x+ma.y>.99, gb=mb.x+mb.y>.99;
                    if (ga!=gb) {
                        vec3 bg=ga?a:b, fg=ga?b:a;
                        float t=clamp(dot(p-fg,bg-fg)/contrast,0.,1.);
                        // Reject junctions, lettering and icons with an unrelated third colour.
                        if (largest(abs(p-mix(fg,bg,t)))<4.) {
                            mask=ga?ma:mb;
                            background=bg;
                            coverage=t;
                            // Give hard diagonal grey/blue road edges a small subpixel blend.
                            if (fg.b>=fg.r && fg.b-fg.r<72. && fg.r>12. && fg.b<225.)
                                soften=.14*clamp(min(dx,dy)/contrast,0.,1.)*(1.-t);
                        }
                    }
                }
            }
            float day=mask.x, night=mask.y;
            if ((day+night)*(coverage+soften)<.005) return;
            vec3 t=geo*vec3(screen,1.);
            if (t.z<=0.) return;
            vec2 q=t.xy/t.z;
            vec2 local=clamp(fract(q),halfTexel,1.-halfTexel);
            vec2 coord=(mod(floor(q)+origin,side)+local)/side;
            vec4 photo=texture2D(atlas,coord);
            photo.rgb+=.32*day*photo.rgb*(1.-photo.rgb);
            vec3 bg=background/255.;
            vec3 replacement=mix(bg,photo.rgb,.96*day+.49*night);
            vec3 edge=coverage*(replacement-bg)+soften*(replacement-base);
            gl_FragColor=vec4(base+photo.a*edge,1.);
        }
        """.replace("ATLAS_SIDE",Integer.toString(SIDE));

    private EGLDisplay display=EGL_NO_DISPLAY;
    private EGLContext context=EGL_NO_CONTEXT;
    private EGLSurface window=EGL_NO_SURFACE;
    private SurfaceTexture frames;
    private Surface input;
    private final int[] textures=new int[3], dimension=new int[1];
    private final float[] st=new float[16], m=new float[9], column=new float[9];
    private final Matrix matrix=new Matrix();
    private final float[] unit={0,0,1,0,1,1,0,1};
    private boolean ready, projected;
    private int image, geo, origin, enabled, stepUV;
    private int pixels,width,height;
    private SatelliteCarBadge carBadge;

    int tilePixels() { return pixels; }

    Surface open(Surface output, Handler handler, Runnable callback,boolean memoryConstrained) {
        display=eglGetDisplay(EGL_DEFAULT_DISPLAY);
        check(display!=EGL_NO_DISPLAY && eglInitialize(display,null,0,null,0));
        EGLConfig[] config=new EGLConfig[1];
        check(eglChooseConfig(display,new int[]{EGL_RED_SIZE,8,EGL_GREEN_SIZE,8,EGL_BLUE_SIZE,8,
                EGL_ALPHA_SIZE,8,EGL_RENDERABLE_TYPE,EGL_OPENGL_ES2_BIT,EGL_SURFACE_TYPE,EGL_WINDOW_BIT,
                EGL_NONE},0,config,0,1,dimension,0) && dimension[0]>0);
        context=eglCreateContext(display,config[0],EGL_NO_CONTEXT,new int[]{EGL_CONTEXT_CLIENT_VERSION,2,EGL_NONE},0);
        check(context!=EGL_NO_CONTEXT);
        window=eglCreateWindowSurface(display,config[0],output,new int[]{EGL_NONE},0);
        check(window!=EGL_NO_SURFACE && eglMakeCurrent(display,window,window,context));
        int prog=glCreateProgram();
        attach(prog,GL_VERTEX_SHADER,VERT);
        attach(prog,GL_FRAGMENT_SHADER,FRAG);
        glBindAttribLocation(prog,0,"pos");
        glLinkProgram(prog);
        glGetProgramiv(prog,GL_LINK_STATUS,dimension,0);
        check(dimension[0]!=0);
        glUseProgram(prog);
        image=glGetUniformLocation(prog,"image");
        geo=glGetUniformLocation(prog,"geo");
        stepUV=glGetUniformLocation(prog,"stepUV");
        origin=glGetUniformLocation(prog,"origin");
        enabled=glGetUniformLocation(prog,"enabled");
        glUniform1i(glGetUniformLocation(prog,"frame"),0);
        glUniform1i(glGetUniformLocation(prog,"atlas"),1);
        FloatBuffer buf=ByteBuffer.allocateDirect(32).order(ByteOrder.nativeOrder()).asFloatBuffer();
        buf.put(new float[]{-1,-1,1,-1,-1,1,1,1}).position(0);
        int[] vbo=new int[1];
        glGenBuffers(1,vbo,0);
        glBindBuffer(GL_ARRAY_BUFFER,vbo[0]);
        glBufferData(GL_ARRAY_BUFFER,32,buf,GL_STATIC_DRAW);
        glVertexAttribPointer(0,2,GL_FLOAT,false,0,0);
        glEnableVertexAttribArray(0);
        glGenTextures(3,textures,0);
        bind(GL_TEXTURE0,GL_TEXTURE_EXTERNAL_OES,textures[0]);
        bind(GL_TEXTURE1,GL_TEXTURE_2D,textures[1]);
        glGetIntegerv(GL_MAX_TEXTURE_SIZE,dimension,0);
        pixels=SatelliteGrid.tilePixels(dimension[0],memoryConstrained);
        int[] fbo=new int[1];
        glGenFramebuffers(1,fbo,0);
        glBindFramebuffer(GL_FRAMEBUFFER,fbo[0]);
        if (!allocateAtlas()) {
            check(pixels==SatelliteGrid.HD);
            pixels=SatelliteGrid.STANDARD;
            check(allocateAtlas());
        }
        // Stay inside the tile at both resolutions when GL_LINEAR samples its boundary.
        glUniform1f(glGetUniformLocation(prog,"halfTexel"),.5f/pixels);
        glClearColor(0,0,0,0);
        glClear(GL_COLOR_BUFFER_BIT);
        glBindFramebuffer(GL_FRAMEBUFFER,0);
        glDeleteFramebuffers(1,fbo,0);
        check(glGetError()==GL_NO_ERROR);
        glActiveTexture(GL_TEXTURE0);
        frames=new SurfaceTexture(textures[0]);
        resize(size(EGL_WIDTH),size(EGL_HEIGHT));
        frames.setOnFrameAvailableListener(ignored->callback.run(),handler);
        input=new Surface(frames);
        return input;
    }

    private boolean allocateAtlas() {
        int side=SIDE*pixels;
        glTexImage2D(GL_TEXTURE_2D,0,GL_RGBA,side,side,0,GL_RGBA,GL_UNSIGNED_BYTE,null);
        if (glGetError()!=GL_NO_ERROR) return false;
        glFramebufferTexture2D(GL_FRAMEBUFFER,GL_COLOR_ATTACHMENT0,GL_TEXTURE_2D,textures[1],0);
        return glCheckFramebufferStatus(GL_FRAMEBUFFER)==GL_FRAMEBUFFER_COMPLETE;
    }

    private static void check(boolean ok) {
        if (!ok) throw new IllegalStateException("EGL "+eglGetError()+" GL "+glGetError());
    }
    private void attach(int program,int type,String source) {
        int shader=glCreateShader(type);
        glShaderSource(shader,source);
        glCompileShader(shader);
        glGetShaderiv(shader,GL_COMPILE_STATUS,dimension,0);
        if (dimension[0]==0) throw new IllegalStateException(glGetShaderInfoLog(shader));
        glAttachShader(program,shader);
        glDeleteShader(shader);
    }
    private static void bind(int unit,int target,int id) {
        glActiveTexture(unit);
        glBindTexture(target,id);
        glTexParameteri(target,GL_TEXTURE_MIN_FILTER,GL_LINEAR);
        glTexParameteri(target,GL_TEXTURE_MAG_FILTER,GL_LINEAR);
        glTexParameteri(target,GL_TEXTURE_WRAP_S,GL_CLAMP_TO_EDGE);
        glTexParameteri(target,GL_TEXTURE_WRAP_T,GL_CLAMP_TO_EDGE);
    }
    private int size(int what) {
        check(eglQuerySurface(display,window,what,dimension,0));
        return dimension[0];
    }
    void resize(int width,int height) {
        if (width>0 && height>0) {
            this.width=width;
            this.height=height;
            frames.setDefaultBufferSize(width,height);
            if (ready) updatePixelStep();
            glViewport(0,0,width,height);
        }
    }
    void project(SatelliteGrid g) {
        projected=g!=null && matrix.setPolyToPoly(unit,0,g.corners,0,4);
        if (!projected) return;
        matrix.getValues(m);
        for(int i=0;i<9;i++) column[i]=m[i%3*3+i/3];
        glUniformMatrix3fv(geo,1,false,column,0);
        glUniform2f(origin,Math.floorMod(g.left,SIDE),Math.floorMod(g.top,SIDE));
    }
    void put(int slot,Bitmap bitmap) {
        glActiveTexture(GL_TEXTURE1);
        GLUtils.texSubImage2D(GL_TEXTURE_2D,0,(slot%SIDE)*pixels,(slot/SIDE)*pixels,bitmap);
        glActiveTexture(GL_TEXTURE0);
    }
    void carAttribution(boolean google,String credits) {
        if (width<=0 || height<=0) return;
        if (carBadge==null) carBadge=new SatelliteCarBadge();
        Bitmap image=carBadge.update(google,credits,width,height);
        if (image==null) return;
        try {
            bind(GL_TEXTURE1,GL_TEXTURE_2D,textures[2]);
            GLUtils.texImage2D(GL_TEXTURE_2D,0,image,0);
        } finally {
            glBindTexture(GL_TEXTURE_2D,textures[1]);
            glActiveTexture(GL_TEXTURE0);
            image.recycle();
        }
    }

    private void updatePixelStep() {
        // Include SurfaceTexture cropping and Y inversion when stepping one output pixel.
        glUniform4f(stepUV,st[0]/width,st[1]/width,st[4]/height,st[5]/height);
    }

    void draw(boolean newFrame,boolean show) {
        if (newFrame) {
            frames.updateTexImage();
            frames.getTransformMatrix(st);
            glUniformMatrix4fv(image,1,false,st,0);
            updatePixelStep();
            ready=true;
        }
        if (!ready) return;
        glUniform1i(enabled,show && projected?1:0);
        glDrawArrays(GL_TRIANGLE_STRIP,0,4);
        if (show && projected && carBadge!=null) {
            glViewport(carBadge.x,carBadge.y,carBadge.width,carBadge.height);
            glActiveTexture(GL_TEXTURE1);
            glBindTexture(GL_TEXTURE_2D,textures[2]);
            glUniform1i(enabled,2);
            glEnable(GL_BLEND);
            glBlendFunc(GL_ONE,GL_ONE_MINUS_SRC_ALPHA);
            glDrawArrays(GL_TRIANGLE_STRIP,0,4);
            glDisable(GL_BLEND);
            glBindTexture(GL_TEXTURE_2D,textures[1]);
            glActiveTexture(GL_TEXTURE0);
            glViewport(0,0,width,height);
        }
        eglSwapBuffers(display,window);
    }
    void close() {
        if (frames!=null) frames.setOnFrameAvailableListener(null);
        if (input!=null) input.release();
        if (frames!=null) frames.release();
        if (display==EGL_NO_DISPLAY) return;
        eglMakeCurrent(display,EGL_NO_SURFACE,EGL_NO_SURFACE,EGL_NO_CONTEXT);
        if (window!=EGL_NO_SURFACE) eglDestroySurface(display,window);
        if (context!=EGL_NO_CONTEXT) eglDestroyContext(display,context);
        eglReleaseThread();
        eglTerminate(display);
    }
}
