package e.e.a;
import android.widget.ListView;
public final class Page268 {
    private Page268(){}
    private static final int NATIVE_RESTORE248=0x7e023348;
    static int nextPage249(int count,int target,int previous,int steps){
        if(count<2||target<count||count<=previous||steps>=16)return -1;
        return Math.max(0,count-2);
    }
    public static int page249(ListView list,int total,int position){
        if(list==null)return total;
        try{
            Object saved=list.getTag(NATIVE_RESTORE248);
            if(!(saved instanceof int[]))return total;
            int[] state=(int[])saved;
            if(state.length!=4||state[0]!=position)return total;
            int count=Math.max(0,total-list.getFooterViewsCount());
            int next=nextPage249(count,position,state[2],state[3]);
            // Polling an already loaded/stalled page needs no view traversal.
            if(next<0)return count;
            if(!list.isAttachedToWindow()||!list.isShown()||list.getHeight()<=0||
               list.isLayoutRequested()||list.getChildCount()==0)return count;
            state[2]=count;state[3]++;
            android.util.Log.i("nicoid-scroll248","paging index="+position+" loaded="+count+" step="+state[3]);
            list.setSelectionFromTop(next,0);
            return count;
        }catch(RuntimeException error){
            android.util.Log.w("nicoid-scroll248","native paging skipped",error);
            return total;
        }
    }
}
