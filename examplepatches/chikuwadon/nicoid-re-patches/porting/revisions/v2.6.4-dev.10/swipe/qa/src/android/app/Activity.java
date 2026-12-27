package android.app;public class Activity extends android.content.Context{
 public int task=1;public boolean dead,finishing;public android.view.Window w=new android.view.Window();
 public boolean isDestroyed(){return dead;}public boolean isFinishing(){return finishing;}public int getTaskId(){return task;}public android.view.Window getWindow(){return w;}
}
