package app.lowmist.extension.telegramx.messages;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.drinkless.tdlib.TdApi;
import org.junit.Before;
import org.junit.Test;

import app.lowmist.extension.telegramx.TestContext;
import app.lowmist.extension.telegramx.settings.Settings;

public class ConfirmSendingPatchTest {

    @Before
    public void setUp() {
        TestContext.install();
        Settings.CONFIRM_STICKERS.save(true);
        Settings.CONFIRM_RECORDINGS.save(true);
    }

    private static String getQuestion(TdApi.InputMessageContent content) {
        TdApi.SendMessage message = new TdApi.SendMessage();
        message.inputMessageContent = content;
        return ConfirmSendingPatch.getQuestion(message);
    }

    private static String getInlineQuestion(long queryId, String resultId) {
        TdApi.SendInlineQueryResultMessage message = new TdApi.SendInlineQueryResultMessage();
        message.queryId = queryId;
        message.resultId = resultId;
        return ConfirmSendingPatch.getQuestion(message);
    }

    @Test
    public void onlyAsksForWhatIsTurnedOn() {
        assertEquals("lowmist_confirm_sticker", getQuestion(new TdApi.InputMessageSticker()));
        assertEquals("lowmist_confirm_voice", getQuestion(new TdApi.InputMessageVoiceNote()));
        assertNull(getQuestion(new TdApi.InputMessageText()));

        Settings.CONFIRM_STICKERS.save(false);
        assertNull(getQuestion(new TdApi.InputMessageSticker()));
        assertEquals("lowmist_confirm_video", getQuestion(new TdApi.InputMessageVideoNote()));
    }

    @Test
    public void asksForGifsOfASearchButNotForOtherResults() {
        TdApi.InlineQueryResultAnimation gif = new TdApi.InlineQueryResultAnimation();
        gif.id = "gif";
        TdApi.InlineQueryResultArticle article = new TdApi.InlineQueryResultArticle();
        article.id = "article";
        TdApi.InlineQueryResults results = new TdApi.InlineQueryResults();
        results.inlineQueryId = 5;
        results.results = new TdApi.InlineQueryResult[]{gif, article};
        new ConfirmSendingPatch().onResult(1, null, results);

        assertEquals("lowmist_confirm_this", getInlineQuestion(5, "gif"));
        assertNull(getInlineQuestion(5, "article"));
        assertNull(getInlineQuestion(6, "gif"));
    }
}
