package e.e.a;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
/** Draw the same joined line using a per-drawable reusable Path. */
public final class Path268 {
    private Path268(){}
    private Paint paint; // existing delivered field
    private Path linePath268;
    private void line(Canvas c,float... xy){
        Path p=linePath268;
        if(p==null){p=new Path();linePath268=p;}else p.rewind();
        p.moveTo(xy[0],xy[1]);
        for(int i=2;i<xy.length;i+=2)p.lineTo(xy[i],xy[i+1]);
        c.drawPath(p,paint);
    }
}
