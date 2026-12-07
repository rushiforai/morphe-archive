package io.github.sabopura.violatv.appearance;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_DEFAULTS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import android.app.Activity;
import android.content.pm.ApplicationInfo;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.TextPaint;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.invocation.InvocationOnMock;

/**
 * Android's text measuring as a JVM test sees it: every TextPaint (made or copied) keeps its type, size and spacing,
 * and Layout.getDesiredWidth and measureText give a [model]'s widths, a line taking its spacing once per spaced letter
 * (Android lays none at a line's ends). Twitch's views are mocks with a spacing of their own, whose posts are kept to
 * run. Nocturne's Inter, Roobert and Roboto tell apart by PROBE.
 */
final class FitBench implements AutoCloseable {
    static final String OWNER = "tv.twitch.android.app";
    /** The table's ids in this app, by name: from 0x7f0b0100 in the table's order. */
    static final int FIRST_ID = 0x7f0b0100;

    /** A text's width without spacing at a size, and how many letters take the spacing. */
    interface Model {
        float[] measure(CharSequence text, float size);
    }

    /** One paint's state. */
    static final class Paint {
        Typeface type;
        float size;
        float spacing;
    }

    final Map<TextPaint, Paint> paints = new IdentityHashMap<>();
    final Typeface inter = mock(Typeface.class);
    /** Another of Nocturne's Inters (its regular). */
    final Typeface interRegular = mock(Typeface.class);
    final Typeface roobert = mock(Typeface.class);
    final Typeface roboto = mock(Typeface.class);
    final Resources resources = mock(Resources.class);
    Model model;
    /** How many lines were measured (Layout.getDesiredWidth). */
    int desired;
    private final MockedConstruction<TextPaint> made;
    private final MockedStatic<Layout> layouts;

    FitBench(Model model) {
        this.model = model;
        made = mockConstruction(TextPaint.class, withSettings().defaultAnswer(this::answer), (paint, context) -> {
            Paint state = new Paint();
            List<?> arguments = context.arguments();
            Paint from = arguments.isEmpty() ? null : paints.get(arguments.get(0));
            if (from != null) {
                state.type = from.type;
                state.size = from.size;
                state.spacing = from.spacing;
            }
            paints.put(paint, state);
        });
        layouts = mockStatic(Layout.class);
        layouts.when(() -> Layout.getDesiredWidth(any(CharSequence.class), any(TextPaint.class))).thenAnswer(call -> {
            desired++;
            return width(call.getArgument(0), paints.get(call.getArgument(1)));
        });
        when(resources.getResourcePackageName(anyInt())).thenReturn(OWNER);
        when(resources.getIdentifier(anyString(), anyString(), anyString())).thenReturn(0);
        for (int i = 0; i < InterFitTable.VIEWS.length; i += 2) {
            when(resources.getIdentifier(InterFitTable.VIEWS[i], "id", OWNER)).thenReturn(FIRST_ID + i / 2);
        }
        for (int i = 0; i < Nocturne.FONTS.length; i++) {
            when(resources.getIdentifier(Nocturne.FONTS[i][1], "font", OWNER)).thenReturn(0x7f090005 + i);
            when(resources.getFont(0x7f090005 + i)).thenReturn("inter_regular".equals(Nocturne.FONTS[i][1]) ? interRegular : inter);
        }
    }

    /** The id the app gives the table's view [name]. */
    static int id(String name) {
        for (int i = 0; i < InterFitTable.VIEWS.length; i += 2) {
            if (InterFitTable.VIEWS[i].equals(name)) return FIRST_ID + i / 2;
        }
        throw new AssertionError(name + " is not in the table");
    }

    /** A paint of [type] at [size]. */
    TextPaint paint(Typeface type, float size) {
        TextPaint paint = mock(TextPaint.class, withSettings().defaultAnswer(this::answer));
        Paint state = new Paint();
        state.type = type;
        state.size = size;
        paints.put(paint, state);
        return paint;
    }

    /** [text]'s width in [paint]. */
    float width(CharSequence text, Paint paint) {
        if (NocturneFit.PROBE.contentEquals(text)) {
            return paint.type == inter ? 2600f : paint.type == interRegular ? 2550f : paint.type == roobert ? 2480f : 2390f;
        }
        float[] measured = model.measure(text, paint.size);
        return measured[0] + measured[1] * paint.spacing * paint.size;
    }

    private Object answer(InvocationOnMock call) throws Throwable {
        Paint state = paints.get(call.getMock());
        if (state == null) return RETURNS_DEFAULTS.answer(call);
        switch (call.getMethod().getName()) {
            case "setLetterSpacing": state.spacing = call.getArgument(0); return null;
            case "getLetterSpacing": return state.spacing;
            case "setTypeface": state.type = call.getArgument(0); return state.type;
            case "getTypeface": return state.type;
            case "setTextSize": state.size = call.getArgument(0); return null;
            case "getTextSize": return state.size;
            case "measureText":
                if (call.getArguments().length == 1 && call.getArgument(0) instanceof String) return width((String) call.getArgument(0), state);
                return RETURNS_DEFAULTS.answer(call);
            default: return RETURNS_DEFAULTS.answer(call);
        }
    }

    /** A view of Twitch's, mocked, with a spacing of its own, what was set on it, and what it was asked to run. */
    final class Text {
        final TextView view;
        final TextPaint paint;
        float spacing;
        CharSequence text;
        int spacings;
        final ViewGroup.MarginLayoutParams place = new ViewGroup.MarginLayoutParams(0, 0);
        final List<Runnable> posted = new java.util.ArrayList<>();

        Text(Class<? extends TextView> type, int id, Typeface font, float size, String shown) {
            view = mock(type);
            paint = paint(font, size);
            text = shown;
            place.width = ViewGroup.LayoutParams.WRAP_CONTENT;
            place.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            when(view.getId()).thenReturn(id);
            when(view.getVisibility()).thenReturn(View.VISIBLE);
            when(view.getPaint()).thenReturn(paint);
            when(view.getTextSize()).thenReturn(size);
            when(view.getText()).thenAnswer(call -> text);
            when(view.getMaxLines()).thenReturn(1);
            when(view.getLayoutDirection()).thenReturn(View.LAYOUT_DIRECTION_LTR);
            when(view.getResources()).thenReturn(resources);
            when(view.getLayoutParams()).thenReturn(place);
            when(view.getMaxWidth()).thenReturn(Integer.MAX_VALUE);
            when(view.getMaxEms()).thenReturn(-1);
            when(view.getLetterSpacing()).thenAnswer(call -> spacing);
            doAnswer(call -> {
                spacing = call.getArgument(0);
                spacings++;
                return null;
            }).when(view).setLetterSpacing(org.mockito.ArgumentMatchers.anyFloat());
            when(view.post(any(Runnable.class))).thenAnswer(call -> posted.add(call.getArgument(0)));
        }

        /** Runs what it was asked to run. */
        void runPosted() {
            List<Runnable> now = new java.util.ArrayList<>(posted);
            posted.clear();
            for (Runnable each : now) each.run();
        }

        /** Its line's width as it is drawn now. */
        float drawn() {
            Paint now = new Paint();
            now.type = paints.get(paint).type;
            now.size = paints.get(paint).size;
            now.spacing = spacing;
            return width(NocturneFit.shown(view), now);
        }
    }

    /** A text as a TextView with a text watcher holds it (an Editable), with [spans] on it. */
    static final class Typed extends android.text.SpannableStringBuilder {
        private final String text;
        private final Object[] spans;

        Typed(String text, Object... spans) {
            this.text = text;
            this.spans = spans;
        }

        @Override
        public int length() {
            return text.length();
        }

        @Override
        public char charAt(int at) {
            return text.charAt(at);
        }

        @Override
        public String toString() {
            return text;
        }

        @Override
        public <T> T[] getSpans(int start, int end, Class<T> kind) {
            List<T> found = new java.util.ArrayList<>();
            for (Object span : spans) if (kind.isInstance(span)) found.add(kind.cast(span));
            @SuppressWarnings("unchecked")
            T[] all = found.toArray((T[]) java.lang.reflect.Array.newInstance(kind, 0));
            return all;
        }
    }

    /** A screen's top view holding [children], and its activity. */
    static ViewGroup decor(Resources resources, View... children) {
        ViewGroup decor = mock(ViewGroup.class);
        when(decor.getVisibility()).thenReturn(View.VISIBLE);
        when(decor.getResources()).thenReturn(resources);
        when(decor.getChildCount()).thenReturn(children.length);
        for (int i = 0; i < children.length; i++) when(decor.getChildAt(i)).thenReturn(children[i]);
        return decor;
    }

    static Activity activity() {
        Activity activity = mock(Activity.class);
        ApplicationInfo info = new ApplicationInfo();
        info.icon = 0x7f080001;
        when(activity.getApplicationInfo()).thenReturn(info);
        return activity;
    }

    /** NocturneFit as at a process's start: nothing fitted, no font or id known. */
    static void reset() throws ReflectiveOperationException {
        for (String name : new String[] {"FITS", "INTER", "HEARD"}) {
            Field field = NocturneFit.class.getDeclaredField(name);
            field.setAccessible(true);
            ((Map<?, ?>) field.get(null)).clear();
        }
        for (String name : new String[] {"inters", "ids"}) {
            Field field = NocturneFit.class.getDeclaredField(name);
            field.setAccessible(true);
            field.set(null, null);
        }
    }

    /** Letters of [advance] units of 1000 each, digits by their value in Inter SemiBold, a colon of 319. */
    static Model letters(int advance) {
        return (text, size) -> {
            float units = 0;
            int letters = 0;
            for (int i = 0; i < text.length(); i++) {
                char c = text.charAt(i);
                int value = Character.digit(c, 10);
                units += c == ':' ? 319 : value >= 0 ? NocturneFitTest.INTER[value] : advance;
                letters++;
            }
            return new float[] {units * size / 1000f, Math.max(0, letters - 1)};
        };
    }


    @Override
    public void close() {
        made.close();
        layouts.close();
    }
}
