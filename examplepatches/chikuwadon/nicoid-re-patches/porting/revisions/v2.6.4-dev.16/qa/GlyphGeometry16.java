package e.e.a;
import android.graphics.*;
public class GlyphGeometry16 {
    private static int n;
    static void near(float a,float b,String what){
        n++;if(Math.abs(a-b)>0.0001f*Math.max(1f,Math.abs(b))||!Float.isFinite(a))throw new AssertionError(what+" "+a+" != "+b);
    }
    static void need(boolean b,String what){n++;if(!b)throw new AssertionError(what);}
    public static void main(String[] args){
        Paint paint=new Paint(1);paint.setColor(0x8033c6af);paint.setAlpha(96);
        for(float size:new float[]{1,12,22,40,64,144})for(int i=-1;i<=101;i++){
            float phase=i/100f,p=Math.max(0f,Math.min(1f,phase)),progress=1f-Math.abs(2f*p-1f);
            // The existing fixture's FastEffects is identity. Reference the old formula independently.
            float r=size*.27f*(.83f+.17f*progress),corner=r*(1f-.68f*(.55f+.45f*progress));
            Canvas c=new Canvas();LoadingMotion314.glyph(c,paint,71,109,size,phase);
            need(c.shapes==1&&c.circles==1&&c.style==Paint.Style.STROKE&&c.depth==0,"outline/dot/restore");
            near(c.left,71-r,"left");near(c.right,71+r,"right");near(c.top,109-r,"top");near(c.bottom,109+r,"bottom");
            near(c.radius,corner,"corner");near(c.stroke,size*.059f,"stroke width");near(c.rotate,90*p,"90 degree phase");
            near(c.dotX,71,"dot x");near(c.dotY,109,"dot y");near(c.dotRadius,size*.044f,"dot radius");
            need(paint.alpha==96&&paint.color==0x8033c6af,"theme color/alpha untouched");
            need((float)Math.sqrt(2)*r+c.stroke/2<=size/2,"fits rotated bounds");
        }
        for(float size:new float[]{0,-1}){Canvas c=new Canvas();LoadingMotion314.glyph(c,paint,0,0,size,0);need(c.shapes==0&&c.circles==0&&c.depth==0,"empty bounds");}
        System.out.println("PASS dev.9 glyph geometry "+n+" checks on translated candidate DEX");
    }
}
