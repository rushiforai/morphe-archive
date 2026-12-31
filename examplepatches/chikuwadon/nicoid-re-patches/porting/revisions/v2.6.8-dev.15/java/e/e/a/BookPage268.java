package e.e.a;
import android.app.Activity;
import android.os.Bundle;
import android.view.*;
import androidx.fragment.app.Fragment;
import com.sauzask.nicoid.NicoidVideoFragment;

/** Real child of the stock video pager. The same binding is used after FragmentPagerAdapter reattachment. */
public final class BookPage268 extends Fragment {
    private NicoidVideoFragment owner;
    private java.lang.ref.WeakReference<BookmarkUi268.Pane> page;
    public BookPage268(){}
    private static final java.util.WeakHashMap<Object,java.lang.ref.WeakReference<BookPage268>> active=new java.util.WeakHashMap<>();
    public static void changed(Object player){java.lang.ref.WeakReference<BookPage268> ref=active.get(player);BookPage268 p=ref==null?null:ref.get();if(p!=null&&p.owner==player&&p.page!=null){BookmarkUi268.Pane v=p.page.get();if(v!=null)v.bind(p.owner);}}
    public static void bind(Object page,Object player){
        if(!(page instanceof BookPage268))return;
        BookPage268 p=(BookPage268)page;p.owner=player instanceof NicoidVideoFragment?(NicoidVideoFragment)player:null;
        if(p.owner!=null)active.put(p.owner,new java.lang.ref.WeakReference<>(p));
        BookmarkUi268.Pane live=p.page==null?null:p.page.get();
        if(live!=null)live.bind(p.owner);
    }
    /** Obfuscated stock androidx Fragment.onCreateView in nicoid 6.49 */
    public View a(LayoutInflater inflater,ViewGroup container,Bundle state){
        Activity host=owner==null?null:owner.A1;
        if(host==null){android.content.Context c=inflater.getContext();while(c instanceof android.content.ContextWrapper&&!(c instanceof Activity)){android.content.Context b=((android.content.ContextWrapper)c).getBaseContext();if(b==c)break;c=b;}if(c instanceof Activity)host=(Activity)c;}
        if(host==null)return new View(inflater.getContext());
        BookmarkUi268.Pane v=new BookmarkUi268.Pane(host,false);v.bind(owner);page=new java.lang.ref.WeakReference<>(v);return v;
    }
}
