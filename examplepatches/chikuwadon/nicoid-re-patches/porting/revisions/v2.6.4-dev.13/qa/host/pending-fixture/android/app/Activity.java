package android.app;
import android.view.View; import android.content.Context;
public class Activity extends Context {
 public boolean finishing, destroyed, windowFocus=true; public boolean hasWindowFocus(){return windowFocus;} public View root,toolbar;public android.view.Window window=new android.view.Window();public android.view.Window getWindow(){return window;}public android.content.ContentResolver getContentResolver(){return new android.content.ContentResolver();}
 public boolean isFinishing(){return finishing;} public boolean isDestroyed(){return destroyed;}
 static View find(View v,int id){if(v!=null&&v.id==id)return v;if(v instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)v; for(View c:g.children){View f=find(c,id);if(f!=null)return f;}}return null;}
 public View findViewById(int id){if(id==0x7f08002f) return toolbar; if(id==16908290)return root;return find(root,id);}
}
