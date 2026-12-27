package android.app;
import android.content.Context;import android.view.View;
public class Activity extends Context {
    public View root,toolbar;public boolean finishing,destroyed;
    public View findViewById(int id){return id==0x1020002?root:id==0x7f08002f?toolbar:null;}
    public boolean isFinishing(){return finishing;}public boolean isDestroyed(){return destroyed;}
}
