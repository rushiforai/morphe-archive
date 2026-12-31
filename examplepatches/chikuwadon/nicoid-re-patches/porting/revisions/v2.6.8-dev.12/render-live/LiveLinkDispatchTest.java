package e.e.a;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class)
@Config(sdk=34,manifest=Config.NONE)
public class LiveLinkDispatchTest {
    private static final String URL="https://live.nicovideo.jp/watch/lv352059828";
    private static Intent view(String u){return new Intent(Intent.ACTION_VIEW,Uri.parse(u));}
    private static void check(Activity a,String id,boolean newTask) {
        Intent target=Shadows.shadowOf(a).getNextStartedActivity();
        assertNotNull(target);assertEquals("e.e.a.NicoliveActivity",target.getComponent().getClassName());
        assertEquals(a.getPackageName(),target.getComponent().getPackageName());assertEquals(id,target.getStringExtra("program"));
        assertNull(target.getData());assertNull(target.getClipData());assertNull(target.getSelector());assertNull(target.getAction());
        assertEquals(1,target.getExtras().size());
        assertEquals(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT|Intent.FLAG_ACTIVITY_SINGLE_TOP|(newTask?Intent.FLAG_ACTIVITY_NEW_TASK:0),target.getFlags());
        assertNull(Shadows.shadowOf(a).getNextStartedActivity());
    }
    @Test public void coldAndNewIntent() {
        Intent first=view(URL+"?a=b#c").putExtra("program","lv999").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        LiveLinkEntry268 a=Robolectric.buildActivity(LiveLinkEntry268.class,first).create().get();
        check(a,"lv352059828",true);assertTrue(a.isFinishing());
        a.onNewIntent(view("https://live.nicovideo.jp/watch/lv123"));check(a,"lv123",true);
        a.onNewIntent(view("https://other.example/watch/lv1"));assertNull(Shadows.shadowOf(a).getNextStartedActivity());
    }
    @Test public void rotationDoesNotReplay() {
        LiveLinkEntry268 a=Robolectric.buildActivity(LiveLinkEntry268.class,view(URL)).create(new Bundle()).get();
        assertNull(Shadows.shadowOf(a).getNextStartedActivity());assertTrue(a.isFinishing());
    }
    @Test public void nonViewIsNotLaunched() {
        LiveLinkEntry268 a=Robolectric.buildActivity(LiveLinkEntry268.class,new Intent(Intent.ACTION_SEND,Uri.parse(URL))).create().get();
        assertNull(Shadows.shadowOf(a).getNextStartedActivity());assertTrue(a.isFinishing());
    }
    @Test public void appAndShare() {
        Activity a=Robolectric.buildActivity(Activity.class).setup().get();
        assertTrue(LiveLinkEntry268.fromInput(a,"lv222"));check(a,"lv222",false);
        assertFalse(LiveLinkEntry268.fromInput(a,"sm9"));assertNull(Shadows.shadowOf(a).getNextStartedActivity());
        assertTrue(LiveLinkEntry268.fromShare(a,new Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_TEXT,"配信中\n"+URL)));check(a,"lv352059828",true);
        assertFalse(LiveLinkEntry268.fromShare(a,new Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_TEXT,URL+" https://www.nicovideo.jp/watch/sm9")));assertNull(Shadows.shadowOf(a).getNextStartedActivity());
    }
}
