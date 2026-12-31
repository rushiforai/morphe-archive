/* SPDX-License-Identifier: GPL-3.0-or-later */
package app.zaxor.extension.zalo.call;
import static org.junit.Assert.*;
import android.app.*;
import android.view.*;
import android.os.Looper;
import android.widget.FrameLayout;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Arrays;

@RunWith(RobolectricTestRunner.class) @Config(sdk=28)
public class ChatCallWindowTest {
    @Test public void callerMustMatchExactly() {
        assertFalse(SmartCallShield.selected("12", "Anh Tu", Arrays.asList("Anh", "123")));
        assertFalse(SmartCallShield.selected("12", "123", Arrays.asList("123")));
        assertTrue(SmartCallShield.selected("12", "Anh Tu", Arrays.asList("12")));
        assertTrue(SmartCallShield.selected("12", "Anh Tu", Arrays.asList("anh tu")));
        assertFalse(SmartCallShield.selected(null,null,null));
    }
    @Test public void sourceWindowOwnsDialogAndRebindingPreventsDispatch() {
        try (var controller=Robolectric.buildActivity(Activity.class).setup()) {
            Activity a=controller.get(); FrameLayout host=new FrameLayout(a); a.setContentView(host);
            // Robolectric reports GONE for a decor without a real display. Keep real attach and token checks.
            View source=new View(a){@Override public int getWindowVisibility(){return VISIBLE;}};
            host.addView(source);Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertTrue(source.isAttachedToWindow());assertTrue(source.isShown());assertNotNull(source.getWindowToken());
            Object chat=new Object();
            String[] text=CallConfirmation.buildDialogTexts(CallConfirmation.CallKind.VIDEO,"Fixture",true);
            AtomicInteger count=new AtomicInteger();assertNull(ChatCallWindow.show(chat,true,text,count::incrementAndGet));
            ChatCallWindow.bind(chat,source);
            Dialog dialog=ChatCallWindow.show(chat,true,text,count::incrementAndGet);
            assertSame(dialog, ChatCallWindow.show(chat,true,text,count::incrementAndGet));
            assertNotNull(dialog);assertSame(source.getWindowToken(),dialog.getWindow().getAttributes().token);
            assertEquals(WindowManager.LayoutParams.TYPE_APPLICATION_ATTACHED_DIALOG,dialog.getWindow().getAttributes().type);
            ChatCallWindow.bind(chat,new View(a));button(dialog,"Gọi ngay").performClick();Shadows.shadowOf(Looper.getMainLooper()).idle();assertEquals(0,count.get());
            ChatCallWindow.bind(chat,source);dialog=ChatCallWindow.show(chat,false,text,count::incrementAndGet);
            button(dialog,"Hủy").performClick();Shadows.shadowOf(Looper.getMainLooper()).idle();assertEquals(0,count.get());
            dialog=ChatCallWindow.show(chat,false,text,count::incrementAndGet);
            button(dialog,"Gọi ngay").performClick();button(dialog,"Gọi ngay").performClick();Shadows.shadowOf(Looper.getMainLooper()).idle();assertEquals(1,count.get());
            dialog=ChatCallWindow.show(chat,false,text,count::incrementAndGet);host.removeView(source);Shadows.shadowOf(Looper.getMainLooper()).idle();assertFalse(dialog.isShowing());assertEquals(1,count.get());
        }
    }
    private static View button(Dialog dialog, String text) {
        java.util.ArrayList<View> found=new java.util.ArrayList<>();
        dialog.getWindow().getDecorView().findViewsWithText(found,text,View.FIND_VIEWS_WITH_TEXT);
        assertEquals(1,found.size());
        return found.get(0);
    }
}
