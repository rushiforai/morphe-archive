package android.app;
import android.content.*;
public class Activity extends Context{
 public ContentResolver resolver=new ContentResolver();
 public boolean finishing,destroyed;public int destroyedQueries; public boolean isFinishing(){return finishing;}public boolean isDestroyed(){destroyedQueries++;if(android.os.Build.VERSION.SDK_INT<17)throw new NoSuchMethodError("pre-17 fixture");return destroyed;}
 public ContentResolver getContentResolver(){return resolver;}
}
