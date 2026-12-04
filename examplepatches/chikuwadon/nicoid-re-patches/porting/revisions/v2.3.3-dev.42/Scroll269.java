package e.e.a;
import android.view.View;
import android.widget.ListView;
import java.util.ArrayList;

/** Selection offsets are relative to AbsListView's effective list padding. */
public final class Scroll269 {
    private Scroll269(){}
    // Retained original policy; compile-only mirror.
    static boolean selectionMatches257(boolean layoutRequested,int count,int expected,int first,int children,boolean hasRow,int rowTop,int paddingTop,int top){
        return !layoutRequested&&hasRow&&children>0&&expected>=0&&expected<count&&first==expected
            &&(long)rowTop-paddingTop==top;
    }
    private static boolean selectionMatches257(ListView list,int position,int top){
        View row=list.getChildAt(0);
        return selectionMatches257(list.isLayoutRequested(),list.getCount(),position,list.getFirstVisiblePosition(),
            list.getChildCount(),row!=null,row==null?0:row.getTop(),list.getListPaddingTop(),top);
    }
    public static Object[] snapshotCache246(ListView list,ArrayList<?> rows){
        if(list==null||rows==null||!list.isAttachedToWindow())return null;
        try{
            int headers=list.getHeaderViewsCount(),footers=list.getFooterViewsCount();
            if(list.getCount()-headers-footers!=rows.size()||list.getChildCount()==0)return null;
            int first=list.getFirstVisiblePosition(),position=first-headers;
            if(position<0||position>=rows.size())return null;
            View child=list.getChildAt(0);
            if(child==null)return null;
            int top=child.getTop()-list.getListPaddingTop();
            if(first==0&&top>=0)return null;
            String anchor=ListActions.value(rows.get(position),"videourl");
            return new Object[]{anchor,Integer.valueOf(position),Integer.valueOf(top)};
        }catch(RuntimeException ignored){return null;}
    }
}
