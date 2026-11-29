package app.yydarlinker.aicaptions;

import app.yydarlinker.aicaptions.settings.CaptionStrings;
import android.app.Activity;import android.content.Context;import android.content.res.Configuration;import android.os.LocaleList;
import org.junit.*;import org.junit.runner.RunWith;import org.robolectric.*;import org.robolectric.annotation.*;
import java.util.*;import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class) @Config(sdk=28)
public class CaptionLocalizationTest {
    @Test public void everySupportedLanguageLoadsTheActualAndroidResource(){
        Activity a=Robolectric.buildActivity(Activity.class).setup().get();
        String[][] expected={{"en","Cancel","Translating…"},{"zh-CN","取消","翻译中…"},{"zh-TW","取消","翻譯中…"},{"es","Cancelar","Traduciendo…"},{"fr","Annuler","Traduction en cours…"},{"de","Abbrechen","Wird übersetzt…"},{"pt","Cancelar","Traduzindo…"},{"ru","Отмена","Перевод…"},{"ja","キャンセル","翻訳中…"},{"ko","취소","번역 중…"},{"ar","إلغاء","تجري الترجمة…"},{"hi","रद्द करें","अनुवाद हो रहा है…"},{"id","Batal","Menerjemahkan…"},{"vi","Hủy","Đang dịch…"}};
        Set<String> reasoningNotices = new HashSet<>();
        for(String[] row:expected){Configuration config=new Configuration(a.getResources().getConfiguration());config.setLocales(new LocaleList(Locale.forLanguageTag(row[0])));Context c=a.createConfigurationContext(config);
            assertNotEquals(row[0],0,c.getResources().getIdentifier("cap_cancel","string",c.getPackageName()));
            assertEquals(row[0],row[1],CaptionStrings.get(c,"cancel"));
            assertNotEquals(row[0],0,c.getResources().getIdentifier("cap_caption_translating","string",c.getPackageName()));
            assertEquals(row[0],row[2],CaptionStrings.get(c,"caption_translating"));
            assertNotEquals(row[0], 0, c.getResources().getIdentifier("cap_api_test_reasoning", "string", c.getPackageName()));
            assertTrue(row[0], reasoningNotices.add(CaptionStrings.get(c, "api_test_reasoning")));
            assertTrue(row[0], CaptionStrings.get(c, "api_test_ok").contains("%s"));
            assertEquals(row[0],0,c.getResources().getIdentifier("cap_caption_overflow","string",c.getPackageName()));
        }a.finish();
    }
    @Test public void unsupportedLanguageUsesEnglishNotHardcodedChinese(){
        Activity a=Robolectric.buildActivity(Activity.class).setup().get();Configuration config=new Configuration(a.getResources().getConfiguration());config.setLocales(new LocaleList(Locale.forLanguageTag("sw")));
        assertEquals("Caption style",CaptionStrings.get(a.createConfigurationContext(config),"style"));a.finish();
    }
    @Test public void localizationDoesNotModifyModelIdsOrUserConfiguration(){
        Activity a=Robolectric.buildActivity(Activity.class).setup().get();assertEquals("deepseek-v4-flash",CaptionStrings.localize(a,"deepseek-v4-flash"));assertEquals("https://example.test/v1",CaptionStrings.localize(a,"https://example.test/v1"));a.finish();
    }
}
