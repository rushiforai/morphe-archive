package dev.vtsal.blinkitlit.extension;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;
/** Small vector icons and the approved grocery-bag illustration; no bitmap dependencies. */
final class DashboardGlyph extends View{
    private final int kind,color;private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    DashboardGlyph(Context c,int kind,int color){super(c);this.kind=kind;this.color=color;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
    @Override protected void onDraw(Canvas canvas){
        super.onDraw(canvas);float scale=Math.min(getWidth(),getHeight())/32f;
        canvas.save();canvas.translate((getWidth()-32*scale)/2,(getHeight()-32*scale)/2);canvas.scale(scale,scale);
        p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
        Path a=new Path();
        switch(kind){
        case 0:
            a.moveTo(4,14);a.lineTo(16,4);a.lineTo(28,14);a.moveTo(7,13);a.lineTo(7,28);a.lineTo(13,28);a.lineTo(13,20);a.lineTo(19,20);a.lineTo(19,28);a.lineTo(25,28);a.lineTo(25,13);canvas.drawPath(a,p);break;
        case 1:case 5:
            canvas.drawRoundRect(new RectF(5,10,27,28),3,3,p);a.moveTo(11,10);a.lineTo(11,7);a.quadTo(16,0,21,7);a.lineTo(21,10);canvas.drawPath(a,p);break;
        case 2:
            for(int i=0;i<4;i++){int x=4+(i%2)*14,y=4+(i/2)*14;canvas.drawRoundRect(new RectF(x,y,x+10,y+10),2,2,p);}break;
        case 3:
            canvas.drawRect(9,3,23,11,p);canvas.drawRoundRect(new RectF(4,11,28,23),3,3,p);canvas.drawRect(9,19,23,29,p);canvas.drawPoint(24,15,p);break;
        case 4:
            a.moveTo(5,4);a.lineTo(5,27);a.lineTo(28,27);canvas.drawPath(a,p);canvas.drawLine(11,22,11,15,p);canvas.drawLine(18,22,18,8,p);canvas.drawLine(25,22,25,12,p);break;
        case 6:
            canvas.drawRoundRect(new RectF(7,4,25,28),2,2,p);for(int y=11;y<=22;y+=5)canvas.drawLine(11,y,21,y,p);break;
        case 7:
            canvas.drawRoundRect(new RectF(4,7,28,28),3,3,p);canvas.drawLine(4,13,28,13,p);canvas.drawLine(10,4,10,10,p);canvas.drawLine(22,4,22,10,p);canvas.drawPoint(12,19,p);canvas.drawPoint(20,19,p);break;
        case 8:
            p.setStyle(Paint.Style.FILL);p.setColor(0xffd6b455);canvas.drawCircle(16,16,15,p);
            p.setColor(0xfff5e8c4);canvas.drawRoundRect(new RectF(7,10,25,29),2,2,p);
            p.setStyle(Paint.Style.STROKE);p.setColor(0xff836823);p.setStrokeWidth(1.5f);a.moveTo(12,11);a.lineTo(12,7);a.quadTo(16,1,20,7);a.lineTo(20,11);canvas.drawPath(a,p);
            p.setStyle(Paint.Style.FILL);p.setColor(0xff368347);canvas.drawRoundRect(new RectF(11,15,21,24),1.5f,1.5f,p);
            p.setColor(0xffffffff);p.setTextSize(8);p.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);p.setTextAlign(Paint.Align.CENTER);canvas.drawText("₹",16,22,p);break;
        case 9:
            p.setStyle(Paint.Style.FILL);p.setColor(0xff30654b);canvas.drawCircle(16,16,15,p);
            p.setColor(0xff8abf91);canvas.drawRoundRect(new RectF(6,11,26,29),3,3,p);
            p.setStyle(Paint.Style.STROKE);p.setColor(0xffc0dfb2);p.setStrokeWidth(1.8f);a.moveTo(11,12);a.lineTo(11,8);a.quadTo(16,1,21,8);a.lineTo(21,12);canvas.drawPath(a,p);
            p.setColor(0xffeff9df);a.reset();a.moveTo(11,20);a.lineTo(15,24);a.lineTo(22,16);canvas.drawPath(a,p);break;
        default: a.moveTo(19,7);a.lineTo(10,16);a.lineTo(19,25);canvas.drawPath(a,p);
        }canvas.restore();
    }
}
