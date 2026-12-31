package e.e.a;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

/** An external VIEW carries no trusted extras; never redispatch an implicit URL. */
public final class LiveLinkEntry268 extends Activity {
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        if(saved==null) accept(getIntent());
        finish();
    }
    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        accept(intent); finish();
    }
    private void accept(Intent intent) {
        if(intent!=null && Intent.ACTION_VIEW.equals(intent.getAction())) open(this,LiveLinkUri268.uri(intent.getDataString()),true);
    }
    private static boolean open(Context ctx,String program,boolean external) {
        if(ctx==null || program==null) return false;
        Intent to=new Intent().setClassName(ctx,"e.e.a.NicoliveActivity")
            .putExtra("program",program)
            .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT|Intent.FLAG_ACTIVITY_SINGLE_TOP);
        // An outside task opening a URL must route to the app's existing task,
        // not attach a second player to the external app's history.
        if(external || !(ctx instanceof Activity)) to.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        ctx.startActivity(to);return true;
    }
    public static boolean fromShare(Activity a, Intent i) {
        if(i==null || !Intent.ACTION_SEND.equals(i.getAction())) return false;
        CharSequence raw=i.getCharSequenceExtra(Intent.EXTRA_TEXT);
        if(raw==null || raw.length()>32768) return false;
        return open(a,LiveLinkUri268.text(raw.toString(),false),true);
    }
    public static boolean fromInput(Context ctx,String text) { return open(ctx,LiveLinkUri268.text(text,true),false); }
}
