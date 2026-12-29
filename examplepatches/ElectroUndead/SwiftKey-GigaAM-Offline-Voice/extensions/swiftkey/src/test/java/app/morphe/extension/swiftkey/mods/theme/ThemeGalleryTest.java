package app.morphe.extension.swiftkey.mods.theme;
import java.io.File;
import java.util.Collections;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class) @Config(sdk=35)
public class ThemeGalleryTest {
    @Test public void galleryRoundTrip() throws Exception {
        android.content.Context context=RuntimeEnvironment.getApplication();
        File root=ThemeStudioRuntime.getStudioDir(context);
        String json="{\"palette\":{},\"name\":\"A\"}";
        assertTrue(ThemeStudioRuntime.writeTextFileAtomic(new File(root,"custom_style.json"),json));
        ThemeGallery g=new ThemeGallery(root);
        assertEquals("legacy",g.active());
        g.add("B",json,Collections.singletonMap("img/key.png",new byte[]{42}),null,null);
        String b=g.active();
        ThemeStudioRuntime.reloadFromDisk(context);
        ThemeStudioEngine.ThemeConfig cfg=ThemeStudioRuntime.loadConfig(context);
        cfg.fontScalePercent=130;
        assertTrue(ThemeStudioRuntime.saveConfig(context,cfg));
        g.add(g.unique("B"),json,null,null,b);
        String copy=g.active();
        assertEquals("B (2)",g.name(copy));
        g.rename(copy,"C"); g.remove(b);
        ThemeStudioRuntime.reloadFromDisk(context);
        assertEquals(130,ThemeStudioRuntime.loadConfig(context).fontScalePercent);
        try(java.io.InputStream in=ThemeStudioRuntime.openCustomThemeAsset("themes/x/img/key.png")){assertEquals(42,in.read());}
        try {g.add("C",json,Collections.singletonMap("../bad",new byte[]{1}),copy,null);fail();} catch(java.io.IOException expected){}
        g=new ThemeGallery(root); assertEquals(copy,g.active());assertEquals(2,g.ids().size());
        g.add("C",json,Collections.emptyMap(),copy,null);assertFalse(g.dir(copy).exists());
        g.select("legacy");assertEquals(json,g.style(g.active()));
        g.select("");ThemeStudioRuntime.reloadFromDisk(context);assertFalse(ThemeStudioRuntime.hasCustomStyle(context));
    }
}
