package e.e.a;
import android.graphics.*;
import android.graphics.drawable.Drawable;

/** Moves the actual menu glyph's constituent parts (24-unit path coordinates).
 * Rest frames always use the original immutable Glyph path and its Paint. No frame allocation. */
final class MenuGlyphSegments265 {
    private static final Path CLOUD=new Path();
    static{CLOUD.moveTo(5,16);CLOUD.cubicTo(0,15,1,9,6,9);CLOUD.cubicTo(8,2,16,3,18,9);CLOUD.cubicTo(23,9,24,16,19,17);}
    private MenuGlyphSegments265(){}
    static boolean draw(Canvas c,Drawable base,int role,float f,int direction,int event){
        if(!(base instanceof PlayerPanel310.Glyph))return false;
        PlayerPanel310.Glyph glyph=(PlayerPanel310.Glyph)base;
        if(glyph.id!=role)return false;
        if(role!=1&&role!=2&&role!=4&&role!=5&&role!=6&&role!=7&&role!=8&&role!=9&&role!=10&&role!=15&&role!=16&&role!=17&&role!=19&&role!=20)return false;
        Rect b=base.getBounds();if(b.isEmpty())return false;
        float u=4*f*(1-f)*(event==IconMotion265.PRESS?.5f:1f),d=direction;
        Paint p=glyph.p;int saved=c.save();c.translate(b.left,b.top);c.scale(b.width()/24f,b.height()/24f);
        switch(role){
            case 1:{
                c.drawPath(CLOUD,p);float dy=1.75f*u;
                c.drawLine(12,11+dy,12,21+dy,p);c.drawLine(8.5f,17.5f+dy,12,21+dy,p);c.drawLine(12,21+dy,15.5f,17.5f+dy,p);break;}
            case 2:{
                c.drawArc(2,6,22,26,180,180,false,p);c.drawLine(5,17,5,18,p);c.drawLine(19,17,19,18,p);
                int needle=c.save();c.rotate(24*d*u,12,16);c.drawLine(12,16,16,10,p);c.restoreToCount(needle);c.drawCircle(12,16,1,p);break;}
            case 4:{
                c.drawRoundRect(2,4,22,20,2,2,p);float dx=1.5f*u*d,dy=1.4f*u*d;
                int window=c.save();c.translate(dx,dy);c.scale(1-.15f*u,1-.15f*u,15,14);c.drawRoundRect(11,11,19,17,1,1,p);c.restoreToCount(window);break;}
            case 5:{
                c.drawLine(2,5,9,5,p);c.drawLine(9,5,11,7,p);c.drawLine(11,7,21,7,p);c.drawLine(21,7,21,19,p);c.drawLine(21,19,2,19,p);c.drawLine(2,19,2,5,p);
                float arm=3.5f+.7f*u;c.drawLine(12,12.5f-arm,12,12.5f+arm,p);c.drawLine(12-arm,12.5f,12+arm,12.5f,p);break;}
            case 6:{
                c.drawCircle(12,12,8.5f,p);int hand=c.save();c.rotate(60*d*u,12,12);c.drawLine(12,7,12,12,p);c.drawLine(12,12,16,14,p);c.restoreToCount(hand);break;}
            case 7:{
                c.drawLine(3,6,16,6,p);c.drawLine(3,10,16,10,p);c.drawLine(3,14,10+3*u,14,p);
                float arm=4.5f+.65f*u;c.drawLine(17,16.5f-arm,17,16.5f+arm,p);c.drawLine(17-arm,16.5f,17+arm,16.5f,p);break;}
            case 8:{
                float left=5-.8f*u,right=18+.8f*u,top=5-.65f*u,bottom=19+.65f*u;
                c.drawLine(left+2,11,right-2,top+1,p);c.drawLine(left+2,13,right-2,bottom-1,p);
                c.drawCircle(left,12,2.4f,p);c.drawCircle(right,top,2.4f,p);c.drawCircle(right,bottom,2.4f,p);break;}
            case 9:{
                float shift=1.0f*u;c.drawRoundRect(8+shift,7+shift,20+shift,21+shift,1.5f,1.5f,p);
                c.drawLine(15-shift,4-shift,4-shift,4-shift,p);c.drawLine(4-shift,4-shift,4-shift,17-shift,p);break;}
            case 10:{
                c.drawLine(8,5,4,5,p);c.drawLine(4,5,4,20,p);c.drawLine(4,20,19,20,p);c.drawLine(19,20,19,16,p);
                float x=1.4f*u,y=-1.4f*u;c.drawLine(12+x,4+y,20+x,4+y,p);c.drawLine(20+x,4+y,20+x,12+y,p);c.drawLine(20+x,4+y,10+x,14+y,p);break;}
            case 15:{
                float x=.65f*u,y=.65f*u;c.drawRoundRect(2+x,5-y,22-x,19+y,2,2,p);
                c.drawLine(6,15,6,9,p);c.drawLine(6,9,10,9,p);c.drawLine(10,9,10,15,p);
                c.drawLine(14,15,18,15,p);c.drawLine(18,15,18,9,p);c.drawLine(18,9,14,9,p);c.drawLine(14,9,14,15,p);break;}
            case 16:{
                c.drawLine(3,4,21,4,p);c.drawLine(21,4,21,20,p);c.drawLine(21,20,10,20,p);
                float inner=1+.10f*4*f*(1-f),outer=1+.08f*4*Math.max(0,f-.18f)*Math.max(0,1-f);
                int wave=c.save();c.scale(outer,outer,3,21);c.drawArc(-4,9,16,29,270,90,false,p);c.restoreToCount(wave);
                wave=c.save();c.scale(inner,inner,3,21);c.drawArc(-4,14,11,29,270,90,false,p);c.restoreToCount(wave);c.drawCircle(3,21,1,p);break;}
            case 17:{
                float q=.9f*u*d;float inner=4-q;
                c.drawCircle(12,12,5+.45f*u*d,p);c.drawLine(12,1,12,inner,p);c.drawLine(12,24-inner,12,23,p);
                c.drawLine(1,12,inner,12,p);c.drawLine(24-inner,12,23,12,p);break;}
            case 19:{
                float shift=1.2f*u*d;
                c.drawLine(4,9,4,5,p);c.drawLine(4,5,19,5,p);c.drawLine(19,5,19,10+shift,p);
                c.drawLine(16,8+shift,19,11+shift,p);c.drawLine(19,11+shift,22,8+shift,p);
                c.drawLine(20,15,20,19,p);c.drawLine(20,19,5,19,p);c.drawLine(5,19,5,14-shift,p);
                c.drawLine(2,16-shift,5,13-shift,p);c.drawLine(5,13-shift,8,16-shift,p);break;}
            case 20:{
                float q=1.1f*u*d;
                c.drawLine(3-q,9-q,3-q,3-q,p);c.drawLine(3-q,3-q,9-q,3-q,p);
                c.drawLine(15+q,3-q,21+q,3-q,p);c.drawLine(21+q,3-q,21+q,9-q,p);
                c.drawLine(21+q,15+q,21+q,21+q,p);c.drawLine(21+q,21+q,15+q,21+q,p);
                c.drawLine(9-q,21+q,3-q,21+q,p);c.drawLine(3-q,21+q,3-q,15+q,p);break;}
        }
        c.restoreToCount(saved);return true;
    }
}
