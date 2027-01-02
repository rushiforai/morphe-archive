package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

import java.time.Duration;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public class RamblerChangesViewTest {
    private static final String BEFORE =
            "hey sorry something came up and i cant make it today can we do tomorrow instead";
    private static final String AFTER =
            "Sorry, something came up and I can't make it today. Could we meet tomorrow instead?";

    @Before
    @After
    public void reset() {
        RamblerPostDictationUndoChip.clearForTesting();
        RamblerWidgetThemeHelper.clearForTesting();
    }

    private static String marked(String before, String after) {
        List<RamblerChangesView.Part> parts = RamblerChangesView.compare(before, after);
        if (parts == null) {
            return null;
        }
        StringBuilder out = new StringBuilder();
        for (RamblerChangesView.Part part : parts) {
            switch (part.kind) {
                case REMOVED: out.append('[').append(part.text).append(']'); break;
                case ADDED: out.append('{').append(part.text).append('}'); break;
                default: out.append(part.text);
            }
        }
        return out.toString();
    }

    @Test
    public void marksRemovedAndAddedWords() {
        assertEquals("[hey] {Sorry,} something came up and {I can't} make it {today.} "
                + "[can] {Could} we [do] {meet} tomorrow {instead?}", marked(BEFORE, AFTER));
        assertEquals("one [two] three", marked("one two three", "one three"));
        assertEquals("one {two} three", marked("one three", "one two three"));
        assertEquals("one two", marked("one  two", "one two"));
        assertEquals("first line\nsecond {new} line",
                marked("first line\nsecond line", "first line\nsecond new line"));
    }

    @Test
    public void comparesScriptsWithoutSpacesByCharacter() {
        assertEquals("我[明]{後}天去", marked("我明天去", "我後天去"));
    }

    @Test
    public void translationsAndHugeTextsShowTheOriginalInstead() {
        assertNull(marked("hello everyone how are you", "Bonjour tout le monde"));
        assertNull(marked("", "text"));
        StringBuilder a = new StringBuilder();
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < 1100; i++) {
            a.append("a").append(i).append(' ');
            b.append("b").append(i).append(' ');
        }
        assertNull(marked(a.toString(), b.toString()));
        assertFalse(RamblerChangesView.differs("same ", "same"));
        assertFalse(RamblerChangesView.differs(null, "same"));
        assertTrue(RamblerChangesView.differs("a", "b"));
    }

    @Test
    public void secondTapOpensChangesAndOtherActionsCloseThem() {
        Context context = RuntimeEnvironment.getApplication();
        String[] buffer = {"hello everyone"};
        RamblerPostDictationByok.clearForTesting();
        RamblerTextPipeline.clearForTesting();
        RamblerEnhancementsSettings.writePostActionChipsEnabled(context, true);
        RamblerEnhancementsSettings.writePostActionChipsMode(
                context, RamblerEnhancementsSettings.POST_ACTION_CHIPS_MODE_AUTO);
        RamblerWritingToolsByokClient.setConfigOverrideForTesting(new RamblerWritingToolsByokClient.Config(
                true,
                RamblerWritingToolsByokClient.PROVIDER_OPENAI,
                "sk-test-secret",
                RamblerWritingToolsByokClient.GROQ_BASE_URL,
                RamblerWritingToolsByokClient.GROQ_DEFAULT_MODEL));
        RamblerPostDictationByok.setOverridesForTesting(
                (cfg, task) -> RamblerWritingToolsByokClient.CallResult.ok(
                        RamblerPostDictationByok.CUSTOM_PROMPT_CHIP_ID.equals(task.sourceId) ? "Hello, everyone" : "Hello everyone!", 200, 10),
                bridge(buffer), (ctx, msg) -> { }, true);
        try {
            EditorInfo editor = new EditorInfo();
            editor.packageName = "com.example";
            editor.fieldId = 5;
            editor.inputType = 1;
            RamblerTextPipeline.rememberActiveEditorInfo(editor);
            RamblerPostDictationByok.maybeRunAsync(
                    context, new Object(), editor, "com.example", "hello everyone", 0);
            String polish = RamblerPostDictationByok.CHIP_BUILTIN_POLISH;
            assertNull(changesItem(context));

            assertTrue(RamblerPostDictationByok.triggerActionChip(context, polish));
            assertEquals(polish, changesItem(context).id);
            assertFalse(changesItem(context).changesOpen);

            assertTrue(RamblerPostDictationByok.triggerActionChip(context, polish));
            assertTrue(changesItem(context).changesOpen);
            assertEquals("hello everyone", changesItem(context).before);
            assertEquals("Hello everyone!", changesItem(context).after);
            assertEquals("Looking never changes the text", "Hello everyone!", buffer[0]);

            assertTrue(RamblerPostDictationByok.triggerActionChip(context, polish));
            assertFalse(changesItem(context).changesOpen);

            RamblerPostDictationByok.triggerActionChip(context, polish);
            assertTrue(RamblerPostDictationByok.triggerActionChip(context, null));
            assertNull(changesItem(context));
            assertTrue(RamblerPostDictationByok.triggerActionChip(context, polish));
            assertFalse("Starts closed again", changesItem(context).changesOpen);

            assertTrue(RamblerPostDictationByok.triggerCustomPrompt(context, "add a comma"));
            RamblerPostDictationUndoChip.ChipItem typed = changesItem(context);
            assertEquals(RamblerPostDictationByok.CUSTOM_PROMPT_CHIP_ID, typed.id);
            assertTrue(typed.onlyForChanges);
            assertEquals("Compared with what Original restores", "hello everyone", typed.before);
        } finally {
            RamblerWritingToolsByokClient.setConfigOverrideForTesting(null);
            RamblerPostDictationByok.clearForTesting();
            RamblerTextPipeline.clearForTesting();
        }
    }

    @Test
    public void barShowsArrowAndOpensChangesAboveIt() {
        LinearLayout holder = keyboard();
        show(holder, false);
        LinearLayout wrapper = (LinearLayout) holder.getChildAt(0);
        TextView chip = (TextView) findText(wrapper, "Polish");
        RamblerChangesView.Arrow arrow =
                (RamblerChangesView.Arrow) chip.getCompoundDrawablesRelative()[2];
        assertFalse(arrow.isOpen());
        assertEquals("Polish, show changes", chip.getContentDescription());
        assertNull(((TextView) findText(wrapper, "Shorten")).getCompoundDrawablesRelative()[2]);
        assertNull(wrapper.findViewWithTag(RamblerChangesView.TAG));

        show(holder, true);
        View changes = wrapper.findViewWithTag(RamblerChangesView.TAG);
        assertNotNull(changes);
        assertEquals("Above the bar", 0, wrapper.indexOfChild(changes));
        assertTrue(((RamblerChangesView.Arrow) ((TextView) findText(wrapper, "Polish"))
                .getCompoundDrawablesRelative()[2]).isOpen());
        // Time to read: longer than the bar normally stays.
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(20));
        assertTrue(RamblerPostDictationUndoChip.isShowing());
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(11));
        assertFalse(RamblerPostDictationUndoChip.isShowing());

        show(holder, true);
        show(holder, false);
        assertNull(holder.findViewWithTag(RamblerChangesView.TAG));
    }

    @Test
    public void appliedActionFurtherRightStaysInView() {
        LinearLayout holder = keyboard();
        java.util.ArrayList<RamblerPostDictationUndoChip.ChipItem> items = new java.util.ArrayList<>();
        for (int i = 0; i < 12; i++) {
            items.add(new RamblerPostDictationUndoChip.ChipItem("c" + i, "A longer action " + i));
        }
        items.add(new RamblerPostDictationUndoChip.ChipItem(
                "polish", "Polish", BEFORE, AFTER, false, false));
        RamblerPostDictationUndoChip.showActionBar(
                holder.getContext(), items, "polish", null, true, null, id -> { }, null);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        layout(holder);
        View chip = findText(holder, "Polish");
        View scroll = (View) chip.getParent().getParent();
        assertTrue(chip.getRight() > scroll.getWidth());
        assertTrue(chip.getLeft() >= scroll.getScrollX());
        assertTrue(chip.getRight() <= scroll.getScrollX() + scroll.getWidth());
    }

    static LinearLayout keyboard() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        LinearLayout holder = new LinearLayout(activity);
        holder.setOrientation(LinearLayout.VERTICAL);
        FrameLayout header = new FrameLayout(activity);
        holder.addView(header, new LinearLayout.LayoutParams(400, 50));
        holder.addView(new FrameLayout(activity), new LinearLayout.LayoutParams(400, 300));
        activity.setContentView(holder);
        layout(holder);
        RamblerPostDictationUndoChip.rememberKeyboardView(header);
        return holder;
    }

    static void layout(View holder) {
        int exact = View.MeasureSpec.EXACTLY;
        holder.measure(View.MeasureSpec.makeMeasureSpec(400, exact),
                View.MeasureSpec.makeMeasureSpec(500, exact));
        holder.layout(0, 0, 400, 500);
    }

    static void show(LinearLayout holder, boolean open) {
        RamblerPostDictationUndoChip.showActionBar(
                holder.getContext(),
                Arrays.asList(
                        new RamblerPostDictationUndoChip.ChipItem(
                                "polish", "Polish", BEFORE, AFTER, open, false),
                        new RamblerPostDictationUndoChip.ChipItem("shorten", "Shorten")),
                "polish", null, true, null, id -> { }, null);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        layout(holder);
    }

    private static View findText(View view, String text) {
        if (view instanceof TextView && text.contentEquals(((TextView) view).getText())) {
            return view;
        }
        if (view instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
                View found = findText(((ViewGroup) view).getChildAt(i), text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static RamblerPostDictationByok.EditorBridge bridge(String[] buffer) {
        return new RamblerPostDictationByok.EditorBridge() {
            @Override
            public String readTextBeforeCursor(Object pcn, int length) {
                return buffer[0];
            }

            @Override
            public boolean replaceBeforeCursor(Object pcn, int deleteCount, String replacement) {
                buffer[0] = buffer[0].substring(0, buffer[0].length() - deleteCount) + replacement;
                return true;
            }

            @Override
            public void dispatchAction(Object pcn, int imeAction) {
            }
        };
    }

    private static RamblerPostDictationUndoChip.ChipItem changesItem(Context context) {
        for (RamblerPostDictationUndoChip.ChipItem item
                : RamblerPostDictationByok.chipItemsForTesting(context)) {
            if (item.hasChanges()) {
                return item;
            }
        }
        return null;
    }
}
