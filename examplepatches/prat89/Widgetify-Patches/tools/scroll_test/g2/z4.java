package g2;
import android.content.Context; import android.widget.RemoteViews;
public class z4 { public static int source,calls; public static boolean fail,lastFlag; public static RemoteViews row;
 public z4(Context context,int id){source=id;}
 public RemoteViews a(boolean flag){calls++;lastFlag=flag;if(fail)throw new IllegalStateException();return row=new RemoteViews();}
}
