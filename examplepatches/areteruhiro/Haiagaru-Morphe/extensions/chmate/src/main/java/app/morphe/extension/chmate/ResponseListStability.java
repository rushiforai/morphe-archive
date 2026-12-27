package app.morphe.extension.chmate;

import android.view.View;
import android.view.ViewGroup;
import java.lang.reflect.Method;

/** Prevent response-list animations from recycling a temporarily detached view. */
public final class ResponseListStability {
    public static void attach(View root){
        if(root==null)return;
        if(!disable(root))root.post(()->disable(root));
    }
    private static boolean disable(View view){
        for(Class<?> type=view.getClass();type!=null;type=type.getSuperclass()){
            if(!type.getName().equals("androidx.recyclerview.widget.RecyclerView"))continue;
            try{
                Method get=type.getMethod("getItemAnimator");
                Method set=type.getMethod("setItemAnimator",get.getReturnType());
                if(get.invoke(view)!=null)set.invoke(view,new Object[]{null});
            }catch(ReflectiveOperationException|RuntimeException failure){
                android.util.Log.w("Haiagaru","Response list animator unavailable",failure);
            }
            return true;
        }
        if(view instanceof ViewGroup){
            ViewGroup group=(ViewGroup)view;
            for(int i=0;i<group.getChildCount();i++)if(disable(group.getChildAt(i)))return true;
        }
        return false;
    }
    private ResponseListStability(){}
}
