package com.waze.gw;

import java.nio.*;
import java.lang.reflect.Field;
import android.opengl.*;
import static android.opengl.EGL14.*;
import static android.opengl.GLES20.*;

/** Run in a separate Android app_process. Uses a local pbuffer and no API keys or map data. */
public final class SatelliteEdgeTest {
    private static String shader(String name) throws Exception {
        Field field=SatelliteGL.class.getDeclaredField(name);
        field.setAccessible(true);
        return (String)field.get(null);
    }

    static final int N=8;
    static final int ROAD=0x79838d, LIGHT=0xf7f8f5, DARK=0x05080b, PHOTO=0x406040;
    static final int[] textures=new int[2];
    static int enabled;

    private static void attach(int program,int type,String code) {
        int id=glCreateShader(type);
        glShaderSource(id,code);
        glCompileShader(id);
        int[] ok={0};
        glGetShaderiv(id,GL_COMPILE_STATUS,ok,0);
        if (ok[0]==0) throw new AssertionError(glGetShaderInfoLog(id));
        glAttachShader(program,id);
        glDeleteShader(id);
    }

    private static int link(String fragment) throws Exception {
        int program=glCreateProgram();
        attach(program,GL_VERTEX_SHADER,shader("VERT"));
        attach(program,GL_FRAGMENT_SHADER,fragment);
        glBindAttribLocation(program,0,"pos");
        glLinkProgram(program);
        int[] ok={0};
        glGetProgramiv(program,GL_LINK_STATUS,ok,0);
        if (ok[0]==0) throw new AssertionError(glGetProgramInfoLog(program));
        return program;
    }

    private static void init() throws Exception {
        EGLDisplay display=eglGetDisplay(EGL_DEFAULT_DISPLAY);
        if (!eglInitialize(display,null,0,null,0)) throw new AssertionError("eglInitialize");
        EGLConfig[] cfg=new EGLConfig[1];
        int[] n=new int[1];
        eglChooseConfig(display,new int[]{EGL_RED_SIZE,8,EGL_GREEN_SIZE,8,EGL_BLUE_SIZE,8,
                EGL_ALPHA_SIZE,8,EGL_SURFACE_TYPE,EGL_PBUFFER_BIT,EGL_RENDERABLE_TYPE,
                EGL_OPENGL_ES2_BIT,EGL_NONE},0,cfg,0,1,n,0);
        EGLContext ctx=eglCreateContext(display,cfg[0],EGL_NO_CONTEXT,new int[]{EGL_CONTEXT_CLIENT_VERSION,2,EGL_NONE},0);
        EGLSurface surface=eglCreatePbufferSurface(display,cfg[0],new int[]{EGL_WIDTH,N,EGL_HEIGHT,N,EGL_NONE},0);
        if (!eglMakeCurrent(display,surface,surface,ctx)) throw new AssertionError("eglMakeCurrent");
        String frag=shader("FRAG");
        glDeleteProgram(link(frag)); // Link the real external camera sampler too.
        int program=link(frag.replace("samplerExternalOES","sampler2D"));
        glUseProgram(program);
        glUniformMatrix4fv(glGetUniformLocation(program,"image"),1,false,
                new float[]{1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1},0);
        glUniformMatrix3fv(glGetUniformLocation(program,"geo"),1,false,new float[]{1,0,0,0,1,0,0,0,1},0);
        glUniform4f(glGetUniformLocation(program,"stepUV"),1f/N,0,0,1f/N);
        glUniform1i(glGetUniformLocation(program,"frame"),0);
        glUniform1i(glGetUniformLocation(program,"atlas"),1);
        enabled=glGetUniformLocation(program,"enabled");
        glViewport(0,0,N,N);
        glDisable(GL_DITHER);
        FloatBuffer vertices=ByteBuffer.allocateDirect(32).order(ByteOrder.nativeOrder()).asFloatBuffer();
        vertices.put(new float[]{-1,-1,1,-1,-1,1,1,1}).position(0);
        int[] buffer=new int[1];
        glGenBuffers(1,buffer,0);
        glBindBuffer(GL_ARRAY_BUFFER,buffer[0]);
        glBufferData(GL_ARRAY_BUFFER,32,vertices,GL_STATIC_DRAW);
        glVertexAttribPointer(0,2,GL_FLOAT,false,0,0);
        glEnableVertexAttribArray(0);
        glGenTextures(2,textures,0);
        for(int i=0;i<2;i++){
            glActiveTexture(GL_TEXTURE0+i);
            glBindTexture(GL_TEXTURE_2D,textures[i]);
            glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MAG_FILTER,GL_LINEAR);
            glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MIN_FILTER,GL_LINEAR);
        }
    }

    private static void pixel(ByteBuffer data,int rgb,int alpha) {
        data.put((byte)(rgb>>16)).put((byte)(rgb>>8)).put((byte)rgb).put((byte)alpha);
    }

    private static int render(int bg,int fg,int center,int alpha,boolean diagonal,boolean on) {
        ByteBuffer image=ByteBuffer.allocateDirect(N*N*4);
        for(int y=0;y<N;y++) for(int x=0;x<N;x++) {
            int side=x-4+(diagonal?y-4:0);
            pixel(image,side==0?center:(side>0?bg:fg),255);
        }
        image.flip();
        glActiveTexture(GL_TEXTURE0);
        glTexImage2D(GL_TEXTURE_2D,0,GL_RGBA,N,N,0,GL_RGBA,GL_UNSIGNED_BYTE,image);
        image.clear();
        pixel(image,PHOTO,alpha);
        image.flip();
        glActiveTexture(GL_TEXTURE1);
        glTexImage2D(GL_TEXTURE_2D,0,GL_RGBA,1,1,0,GL_RGBA,GL_UNSIGNED_BYTE,image);
        glUniform1i(enabled,on?1:0);
        glDrawArrays(GL_TRIANGLE_STRIP,0,4);
        ByteBuffer out=ByteBuffer.allocateDirect(4);
        glReadPixels(4,4,1,1,GL_RGBA,GL_UNSIGNED_BYTE,out);
        if (glGetError()!=GL_NO_ERROR) throw new AssertionError("GL draw");
        return (out.getInt()>>>8);
    }

    private static int mix(int a,int b,int percent) {
        int rgb=0;
        for(int shift=0;shift<=16;shift+=8)
            rgb|=((((a>>shift)&255)*percent+((b>>shift)&255)*(100-percent)+50)/100)<<shift;
        return rgb;
    }

    private static int error(int a,int b) {
        int max=0;
        for(int shift=0;shift<=16;shift+=8)
            max=Math.max(max,Math.abs(((a>>shift)&255)-((b>>shift)&255)));
        return max;
    }

    public static void main(String[] args) throws Exception {
        init();
        int before=0,after=0;
        for(int bg:new int[]{LIGHT,DARK,0xA3E2B2,0xC0E8C9}) {
            int fg=bg==DARK?0x29475f:ROAD;
            int ground=render(bg,bg,bg,255,false,true);
            if(error(ground,bg)<10) throw new AssertionError("Ground not replaced");
            for(int amount:new int[]{25,50,75}) {
                int center=mix(bg,fg,amount), want=mix(ground,fg,amount);
                int got=render(bg,fg,center,255,false,true);
                before+=error(center,want);
                after+=error(got,want);
                if(error(got,want)>4) throw new AssertionError("Fringe "+Integer.toHexString(got)+" vs "+Integer.toHexString(want));
                if (render(bg,fg,center,0,true,true)!=center || render(bg,fg,center,255,true,false)!=center)
                    throw new AssertionError("Missing tile or disabled");
            }
        }
        if (render(LIGHT,ROAD,ROAD,255,true,true)==ROAD || render(LIGHT,ROAD,ROAD,255,false,true)!=ROAD)
            throw new AssertionError("Diagonal / straight");
        if (render(LIGHT,ROAD,0xfa370a,255,true,true)!=0xfa370a) throw new AssertionError("Traffic icon");
        System.out.println(glGetString(GL_RENDERER)+" edge tests OK. Sum of max-channel errors "+before+" -> "+after);
        System.exit(0);
    }
}
