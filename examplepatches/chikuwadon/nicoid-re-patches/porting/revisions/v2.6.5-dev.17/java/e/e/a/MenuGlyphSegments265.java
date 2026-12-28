package e.e.a;
import android.graphics.*;
import android.graphics.drawable.Drawable;

/** 24-unit original glyphs, animated constituent geometry and bounded spring phase.
 * No per-frame Path, bitmap, View snapshot, clipping outside the original slot or text changes. */
final class MenuGlyphSegments265 {
    private static final Path CLOUD=new Path();
    static{CLOUD.moveTo(5,16);CLOUD.cubicTo(0,15,1,9,6,9);CLOUD.cubicTo(8,2,16,3,18,9);CLOUD.cubicTo(23,9,24,16,19,17);}
    private MenuGlyphSegments265(){}
    static boolean draw(Canvas c,Drawable base,int role,float f,int direction,int event){
        float u=IconMotion265.profile(role,f)*IconMotion265.gain(event);
        return draw(c,base,role,f,direction,event,u,u*direction,IconMotion265.loopMotion(f,event)*direction);
    }
    static boolean draw(Canvas c,Drawable base,int role,float f,int direction,int event,float u,float q,float angle){
        return draw(c,base,role,f,direction,event,u,q,angle,IconMotion265.castWaveAt(f,event,0),
                IconMotion265.castWaveAt(f,event,1),IconMotion265.castWaveAt(f,event,2));
    }
    static boolean draw(Canvas c,Drawable base,int role,float f,int direction,int event,float u,float q,float angle,
                        float innerWave,float outerWave,float compression){
        if(!(base instanceof PlayerPanel310.Glyph))return false;
        PlayerPanel310.Glyph glyph=(PlayerPanel310.Glyph)base;
        if(glyph.id!=role)return false;
        if(role<1||role>20||role==13)return false;
        Rect b=base.getBounds();if(b.isEmpty())return false;
        Paint p=glyph.p;int saved=c.save();c.translate(b.left,b.top);c.scale(b.width()/24f,b.height()/24f);
        switch(role){
            case 1:{
                c.drawPath(CLOUD,p);float dy=2.1f*u,tail=11+1.25f*u;
                c.drawLine(12,tail,12,21+dy,p);c.drawLine(8.5f-.8f*u,17.5f+dy,12,21+dy,p);c.drawLine(12,21+dy,15.5f+.8f*u,17.5f+dy,p);break;}
            case 2:{
                c.drawArc(2,6,22,26,180,180,false,p);c.drawLine(5,17,5,18,p);c.drawLine(19,17,19,18,p);
                int needle=c.save();c.rotate(72*q,12,16);c.drawLine(12,16,16,10,p);c.restoreToCount(needle);c.drawCircle(12,16,1,p);break;}
            case 3:{
                // Arc and ear cups spring independently within the original stroke envelope.
                c.drawArc(3-1.7f*u,2-.9f*u,21+1.7f*u,21+.5f*u,180,180,false,p);
                c.drawRoundRect(3-1.0f*u,11-1.2f*u,7+.7f*u,19+1.8f*u,1,1,p);
                c.drawRoundRect(17-.7f*u,11-1.2f*u,21+1.0f*u,19+1.8f*u,1,1,p);break;}
            case 4:{
                c.drawRoundRect(2-.95f*u,4-2.2f*u,22+.95f*u,20+2.2f*u,2,2,p);
                int window=c.save();c.translate(2.65f*q,1.85f*q);c.scale(1-.26f*u,1-.26f*u,15,14);
                c.drawRoundRect(11,11,19,17,1,1,p);c.restoreToCount(window);break;}
            case 5:{
                float delta=.80f*u;
                c.drawLine(2-delta,5-delta,9,5-delta,p);c.drawLine(9,5-delta,11,7-delta,p);c.drawLine(11,7-delta,21+delta,7-delta,p);
                c.drawLine(21+delta,7-delta,21+delta,19+delta,p);c.drawLine(21+delta,19+delta,2-delta,19+delta,p);c.drawLine(2-delta,19+delta,2-delta,5-delta,p);
                float arm=3.5f+1.7f*u,cy=12.5f+.55f*u;
                c.drawLine(12,cy-arm,12,cy+arm,p);c.drawLine(12-arm,cy,12+arm,cy,p);break;}
            case 6:{
                c.drawCircle(12,12,8.5f+1.05f*u,p);int hand=c.save();c.rotate(108*q,12,12);c.drawLine(12,7,12,12,p);c.drawLine(12,12,16,14,p);c.restoreToCount(hand);break;}
            case 7:{
                c.drawLine(3,6-.9f*u,16+2.25f*u,6-.9f*u,p);c.drawLine(3,10,16+1.45f*u,10,p);c.drawLine(3,14+.55f*u,10+4.6f*u,14+.55f*u,p);
                float arm=4.5f+1.45f*u;c.drawLine(17,16.5f-arm,17,16.5f+arm,p);c.drawLine(17-arm,16.5f,17+arm,16.5f,p);break;}
            case 8:{
                float left=5-1.25f*u,right=18+1.3f*u,top=5-1.2f*u,bottom=19+1.2f*u;
                c.drawLine(left+2,11,right-2,top+1,p);c.drawLine(left+2,13,right-2,bottom-1,p);
                float r=2.4f+.20f*u;c.drawCircle(left,12,r,p);c.drawCircle(right,top,r,p);c.drawCircle(right,bottom,r,p);break;}
            case 9:{
                float shift=2.0f*u;c.drawRoundRect(8+shift,7+shift,20+shift,21+shift,1.5f,1.5f,p);
                c.drawLine(15-shift,4-shift,4-shift,4-shift,p);c.drawLine(4-shift,4-shift,4-shift,17-shift,p);break;}
            case 10:{
                c.drawLine(8,5,4,5,p);c.drawLine(4,5,4,20,p);c.drawLine(4,20,19,20,p);c.drawLine(19,20,19,16,p);
                float x=2.5f*u,y=-2.5f*u;c.drawLine(12+x,4+y,20+x,4+y,p);c.drawLine(20+x,4+y,20+x,12+y,p);c.drawLine(20+x,4+y,10+x,14+y,p);break;}
            case 11:{
                int icon=c.save();c.translate(0,2.7f*u);float scale=1+.12f*u;
                // Floppy outline width/height 16 + stroke, safe translated envelope.
                scale=Math.min(scale,(11.4f-Math.abs(2.7f*u))/8.9f);c.scale(scale,scale,12,12);
                c.drawLine(5,4,17,4,p);c.drawLine(17,4,20,7,p);c.drawLine(20,7,20,20,p);c.drawLine(20,20,4,20,p);c.drawLine(4,20,4,4,p);c.drawLine(4,4,5,4,p);
                c.drawLine(8,4,8,9,p);c.drawLine(8,9,16,9,p);c.drawLine(16,9,16,4,p);
                c.drawLine(8,20,8,14,p);c.drawLine(8,14,16,14,p);c.drawLine(16,14,16,20,p);
                c.restoreToCount(icon);break;}
            case 12:{
                // Paper airplane glides inside its own reserved glyph slot.
                int plane=c.save();float dx=3.3f*u,dy=-2.9f*u;
                float scale=Math.min(1+.12f*u,Math.min((11.5f-Math.abs(dx))/10.9f,(11.5f-Math.abs(dy))/9.9f));
                c.translate(dx,dy);c.scale(scale,scale,12,12);
                c.drawLine(2,3,22,12,p);c.drawLine(22,12,2,21,p);c.drawLine(2,21,6,13,p);c.drawLine(6,13,2,3,p);c.drawLine(6,13,22,12,p);
                c.restoreToCount(plane);break;}
            case 14:{
                float x=3.0f*u;c.drawLine(9+x,5,16+x,12,p);c.drawLine(16+x,12,9+x,19,p);break;}
            case 15:{
                float x=.95f*u,y=2.6f*u;c.drawRoundRect(2-x,5-y,22+x,19+y,2,2,p);
                int digits=c.save();c.scale(1+.21f*u,1+.24f*u,12,12);
                c.drawLine(6,15,6,9,p);c.drawLine(6,9,10,9,p);c.drawLine(10,9,10,15,p);
                c.drawLine(14,15,18,15,p);c.drawLine(18,15,18,9,p);c.drawLine(18,9,14,9,p);c.drawLine(14,9,14,15,p);
                c.restoreToCount(digits);break;}
            case 16:{
                c.drawLine(3,4,21,4,p);c.drawLine(21,4,21,20,p);c.drawLine(21,20,10,20,p);
                float press=.10f*compression;
                float inner=1+.29f*innerWave-press;
                float outer=1+.22f*outerWave-press;
                int wave=c.save();c.scale(outer,outer,3,21);c.drawArc(-4,9,16,29,270,90,false,p);c.restoreToCount(wave);
                wave=c.save();c.scale(inner,inner,3,21);c.drawArc(-4,14,11,29,270,90,false,p);c.restoreToCount(wave);c.drawCircle(3,21,1,p);break;}
            case 17:{
                // Center expands/shrinks while the rays rotate and travel independently;
                // their endpoints never extend outside 1..23 even at the strongest peak.
                int rays=c.save();c.rotate(18*q,12,12);
                float inside=4-1.55f*q,outer=1+.85f*Math.max(0,-q);
                c.drawLine(12,outer,12,inside,p);c.drawLine(12,24-inside,12,24-outer,p);
                c.drawLine(outer,12,inside,12,p);c.drawLine(24-inside,12,24-outer,12,p);
                c.restoreToCount(rays);c.drawCircle(12,12,5+1.5f*q,p);break;}
            case 18:{
                // Speech outline elastic; text stroke moves independently of the container.
                int bubble=c.save();c.scale(1+.205f*u,1+.22f*u,12,12.5f);
                c.drawLine(3,4,21,4,p);c.drawLine(21,4,21,16,p);c.drawLine(21,16,11,16,p);
                c.drawLine(11,16,6,21,p);c.drawLine(6,21,6,16,p);c.drawLine(6,16,3,16,p);c.drawLine(3,16,3,4,p);
                c.restoreToCount(bubble);float arm=5+1.9f*u;
                c.drawLine(12-arm,9+.7f*u,12+arm,9+.7f*u,p);break;}
            case 19:{
                // Rotate the original paired-arrow route, not merely the arrowheads.
                // Extents (10.9,7.9) include stroke; bound any intermediate angle to slot.
                double rad=Math.toRadians(angle);float co=(float)Math.abs(Math.cos(rad)),si=(float)Math.abs(Math.sin(rad));
                float safe=Math.min(1,Math.min(11.55f/(10.9f*co+7.9f*si),11.55f/(10.9f*si+7.9f*co)));
                int turn=c.save();c.rotate(angle,12,12);c.scale(safe,safe,12,12);
                c.drawLine(4,9,4,5,p);c.drawLine(4,5,19,5,p);c.drawLine(19,5,19,10,p);
                c.drawLine(16,8,19,11,p);c.drawLine(19,11,22,8,p);
                c.drawLine(20,15,20,19,p);c.drawLine(20,19,5,19,p);c.drawLine(5,19,5,14,p);
                c.drawLine(2,16,5,13,p);c.drawLine(5,13,8,16,p);c.restoreToCount(turn);break;}
            case 20:{
                float edge=3-(q>=0?1.9f:3.65f)*q,arm=Math.min(6+1.4f*u,11-edge),mid=edge+arm,r=24-edge,mr=24-mid;
                c.drawLine(edge,mid,edge,edge,p);c.drawLine(edge,edge,mid,edge,p);
                c.drawLine(mr,edge,r,edge,p);c.drawLine(r,edge,r,mid,p);
                c.drawLine(r,mr,r,r,p);c.drawLine(r,r,mr,r,p);
                c.drawLine(mid,r,edge,r,p);c.drawLine(edge,r,edge,mr,p);break;}
        }
        c.restoreToCount(saved);return true;
    }
}
