package e.e.a;
import android.app.Activity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import com.sauzask.nicoid.NicoidVideoFragment;

/** Install at the menu's actual creation boundary, including restored pager pages. */
public final class PlayerSave269 {
    public static void ensure(View root,Object player){
        if(root==null||!(player instanceof NicoidVideoFragment))return;
        NicoidVideoFragment f=(NicoidVideoFragment)player;Activity a=f.A1;
        if(a==null||a.isFinishing()||a.isDestroyed()||root.findViewWithTag("nicoid-save-mp4-116")!=null)return;
        View host=root.findViewWithTag("nicoid-player-save-host-310");
        if(!(host instanceof LinearLayout)){PlayerDownloads116.attach(f);return;}
        Button b=PlayerDownloads116.menuButton(a,PanelUi.tr(a,"動画・音声を保存","Save video or audio","儲存影片或音訊"),null);
        b.setTag("nicoid-save-mp4-116");
        MenuOrigin265.install(b,v->{
            if(!root.isAttachedToWindow()||a.isFinishing()||a.isDestroyed()||TabKeepD7.retired(f)||f.A1!=a)return;
            String id=HistoryRules.id(f.b0);
            if(VideoTabHistory248.isVideoId(id))DownloadUi115.choose(a,id,f.c0==null||f.c0.isEmpty()?id:f.c0);
        });
        PlayerPanel310.addSave((LinearLayout)host,b);
    }
}
