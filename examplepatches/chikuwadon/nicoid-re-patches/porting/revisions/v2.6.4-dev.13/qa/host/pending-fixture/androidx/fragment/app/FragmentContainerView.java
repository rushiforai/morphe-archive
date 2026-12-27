package androidx.fragment.app;import android.content.Context;import android.widget.FrameLayout;import android.view.*;
public class FragmentContainerView extends FrameLayout{
 public int nonFragmentAttempts;public boolean ready=true;
 public FragmentContainerView(Context c){super(c);}
 public void addView(View v,int i,ViewGroup.LayoutParams p){if(ready && v.getClass().getName().endsWith("InfoPending312")){nonFragmentAttempts++;throw new IllegalStateException();}super.addView(v,i,p);}
}
