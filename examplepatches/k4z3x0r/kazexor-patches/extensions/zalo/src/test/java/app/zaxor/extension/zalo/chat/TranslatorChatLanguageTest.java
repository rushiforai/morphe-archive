package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertEquals;

import android.content.Context;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public class TranslatorChatLanguageTest {
    @Test public void eachChatKeepsItsOwnLanguage() {
        Context context = RuntimeEnvironment.getApplication();
        MessageTranslator.setTargetLang(context, "me_1", "ja");
        MessageTranslator.setTargetLang(context, "me_2", "en");
        assertEquals("ja", MessageTranslator.targetLang(context, "me_1"));
        assertEquals("en", MessageTranslator.targetLang(context, "me_2"));
        assertEquals("en", MessageTranslator.targetLang(context, "me_3"));
    }
}
