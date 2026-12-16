/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.net.Uri;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import app.fakh.extension.shared.Features;
import app.fakh.extension.shared.I18n;

/**
 * The contribution graph of a profile, drawn under the followers like the one on the website: a square for each day of the last
 * year, shaded by how much the user contributed. It is read from the GraphQL API with the account's token.
 */
final class ContributionGraph {
    private static final String TAG = "FakhContributions";

    private static final String ENDPOINT = "https://api.github.com/graphql";

    private static final String QUERY = "query($login:String!){user(login:$login){createdAt contributionsCollection{"
            + "contributionCalendar{totalContributions weeks{contributionDays{"
            + "contributionCount contributionLevel date weekday}}}}}}";

    // The shades of the website, from no contributions to the most, in dark and in light mode.
    private static final int[] DARK = {0xFF151B23, 0xFF033A16, 0xFF196C2E, 0xFF2EA043, 0xFF56D364};
    private static final int[] LIGHT = {0xFFEBEDF0, 0xFF9BE9A8, 0xFF40C463, 0xFF30A14E, 0xFF216E39};

    private ContributionGraph() {
    }

    /** The days of the calendar, week after week and Sunday first, as the API answers. */
    private static final class Calendar {
        int total;
        // The day the account was made, as yyyy-MM-dd.
        String joined;
        int weeks;
        int[] count;
        // The shade of each day, or -1 for a day the first and last weeks do not have.
        int[] level;
        String[] date;
    }

    // The calendars already read, so a profile scrolled out of the list and back does not read its graph again.
    private static final java.util.Map<String, Calendar> READ = new java.util.concurrent.ConcurrentHashMap<>();

    // The views waiting for the calendar of a login that is being read, so the join date and the card share one read.
    private static final java.util.Map<String, java.util.List<java.util.function.Consumer<Calendar>>> WAITING =
            new java.util.HashMap<>();

    /**
     * Hands the calendar of a user to the callback on the main thread, reading it first when it is not known. The
     * callback gets null when the read fails.
     */
    private static void whenRead(String login, java.util.function.Consumer<Calendar> done) {
        Calendar known = READ.get(login);
        if (known != null) {
            done.accept(known);
            return;
        }
        boolean start;
        synchronized (WAITING) {
            java.util.List<java.util.function.Consumer<Calendar>> list = WAITING.get(login);
            start = list == null;
            if (start) {
                list = new java.util.ArrayList<>();
                WAITING.put(login, list);
            }
            list.add(done);
        }
        if (!start) return;
        new Thread(() -> {
            Calendar calendar = null;
            try {
                calendar = read(login);
                READ.put(login, calendar);
            } catch (Exception error) {
                Log.w(TAG, "Contributions not read", error);
            }
            Calendar result = calendar;
            java.util.List<java.util.function.Consumer<Calendar>> list;
            synchronized (WAITING) {
                list = WAITING.remove(login);
            }
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                for (java.util.function.Consumer<Calendar> consumer : list) consumer.accept(result);
            });
        }).start();
    }

    /**
     * A view for the profile: the join date under the followers, or the card of the graph after the header.
     *
     * @param context The context of the screen.
     * @param login   The user's login.
     * @param card    True for the card of the graph, false for the join date.
     * @return The view, or null without a login.
     */
    static View inline(Context context, String login, boolean card) {
        if (login == null) return null;
        Activity activity = MaterialYou.activity(context);
        if (activity == null) activity = BranchDelete.top();
        int[] colors = activity != null ? ChoiceSheets.colors(activity)
                : new int[] {Color.WHITE, Color.BLACK, Color.GRAY, Color.BLACK};
        float density = context.getResources().getDisplayMetrics().density;
        // The app asks for as much width as the content wants, and the card is to fill the profile.
        LinearLayout body = new LinearLayout(context) {
            @Override
            protected void onMeasure(int widthSpec, int heightSpec) {
                int width = MeasureSpec.getSize(widthSpec);
                super.onMeasure(width > 0 ? MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY) : widthSpec,
                        heightSpec);
            }
        };
        body.setOrientation(LinearLayout.VERTICAL);
        whenRead(login, calendar -> {
            body.removeAllViews();
            if (calendar != null) {
                fill(context, body, calendar, colors, card);
            } else if (card) {
                // Without the data the card stays out; the join date needs it too.
                body.setVisibility(View.GONE);
            }
        });
        return body;
    }

    /** The color a share of the way from one color to another. */
    static int blend(int from, int to, float share) {
        return Color.rgb(
                Math.round(Color.red(from) + (Color.red(to) - Color.red(from)) * share),
                Math.round(Color.green(from) + (Color.green(to) - Color.green(from)) * share),
                Math.round(Color.blue(from) + (Color.blue(to) - Color.blue(from)) * share));
    }

    /**
     * A color of the app by the name of its resource, which is what the profile page is drawn with, so the card matches the
     * sections around it in every theme.
     *
     * @return The color, or [fallback] when the app has no such color.
     */
    private static int appColor(Context context, String name, int fallback) {
        int id = context.getResources().getIdentifier(name, "color", context.getPackageName());
        return id != 0 ? context.getColor(id) : fallback;
    }

    /** The color of the gaps between the sections of a profile, a step away from the page color. */
    private static int gapColor(int surface) {
        if (Color.luminance(surface) < 0.5f) {
            return Color.rgb(Math.round(Color.red(surface) * 0.68f), Math.round(Color.green(surface) * 0.68f),
                    Math.round(Color.blue(surface) * 0.68f));
        }
        return Color.rgb(Color.red(surface), Math.max(0, Color.green(surface) - 8), Math.max(0, Color.blue(surface) - 6));
    }

    /** The five shades of the graph in the accent color: the page color with more and more of the accent in it. */
    private static int[] accentShades(int[] colors) {
        int[] shades = new int[5];
        float[] share = {0f, 0.3f, 0.55f, 0.8f, 1f};
        for (int i = 0; i < 5; i++) {
            int from = i == 0 ? colors[2] : colors[0];
            int to = i == 0 ? colors[0] : colors[3];
            float mix = i == 0 ? 0.85f : share[i];
            shades[i] = Color.rgb(
                    Math.round(Color.red(from) + (Color.red(to) - Color.red(from)) * mix),
                    Math.round(Color.green(from) + (Color.green(to) - Color.green(from)) * mix),
                    Math.round(Color.blue(from) + (Color.blue(to) - Color.blue(from)) * mix));
        }
        return shades;
    }

    /** The calendar of the last year of a user, read through the API. */
    private static Calendar read(String login) throws Exception {
        String token = NativeAssetDownload.token(Uri.parse(ENDPOINT));
        if (token == null) throw new IllegalStateException("No token");
        HttpURLConnection connection = (HttpURLConnection) new URL(ENDPOINT).openConnection();
        try {
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(30000);
            connection.setDoOutput(true);
            connection.setRequestProperty("Authorization", "Bearer " + token);
            connection.setRequestProperty("Content-Type", "application/json");
            JSONObject request = new JSONObject().put("query", QUERY)
                    .put("variables", new JSONObject().put("login", login));
            try (OutputStream out = connection.getOutputStream()) {
                out.write(request.toString().getBytes(StandardCharsets.UTF_8));
            }
            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                throw new IllegalStateException("HTTP " + connection.getResponseCode());
            }
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (InputStream in = connection.getInputStream()) {
                byte[] buffer = new byte[8192];
                for (int n; (n = in.read(buffer)) > 0; ) bytes.write(buffer, 0, n);
            }
            JSONObject user = new JSONObject(bytes.toString("UTF-8")).getJSONObject("data").getJSONObject("user");
            JSONObject calendar = user.getJSONObject("contributionsCollection").getJSONObject("contributionCalendar");
            JSONArray weeks = calendar.getJSONArray("weeks");
            Calendar result = new Calendar();
            result.total = calendar.getInt("totalContributions");
            result.joined = user.getString("createdAt").substring(0, 10);
            result.weeks = weeks.length();
            result.count = new int[result.weeks * 7];
            result.level = new int[result.weeks * 7];
            result.date = new String[result.weeks * 7];
            java.util.Arrays.fill(result.level, -1);
            for (int w = 0; w < result.weeks; w++) {
                JSONArray days = weeks.getJSONObject(w).getJSONArray("contributionDays");
                for (int d = 0; d < days.length(); d++) {
                    JSONObject day = days.getJSONObject(d);
                    int at = w * 7 + day.getInt("weekday");
                    result.count[at] = day.getInt("contributionCount");
                    result.level[at] = level(day.getString("contributionLevel"));
                    result.date[at] = day.getString("date");
                }
            }
            return result;
        } finally {
            connection.disconnect();
        }
    }

    /** The shade of a contribution level the API names. */
    private static int level(String name) {
        switch (name) {
            case "FIRST_QUARTILE":
                return 1;
            case "SECOND_QUARTILE":
                return 2;
            case "THIRD_QUARTILE":
                return 3;
            case "FOURTH_QUARTILE":
                return 4;
            default:
                return 0;
        }
    }

    /** Puts the total, the graph, what a tapped day holds and the legend into the sheet. */
    private static void fill(Context context, LinearLayout body, Calendar calendar, int[] colors, boolean cardPart) {
        float density = context.getResources().getDisplayMetrics().density;
        boolean dark = Color.luminance(colors[0]) < 0.5f;
        int[] shades = Features.on("fakh_contributions_accent") ? accentShades(colors) : dark ? DARK : LIGHT;
        // The join date is a row like the ones above it: the icon in the same column and the text of the same font.
        LinearLayout joined = new LinearLayout(context);
        joined.setGravity(Gravity.CENTER_VERTICAL);
        // The rows above are as tall as their text and a little padding, so the row is built the same way.
        joined.setPadding(0, Math.round(4 * density), 0, Math.round(4 * density));
        int icon = context.getResources().getIdentifier("ic_calendar_16", "drawable", context.getPackageName());
        if (icon != 0) {
            android.widget.ImageView image = new android.widget.ImageView(context);
            image.setImageResource(icon);
            image.setColorFilter(blend(colors[0], colors[1], 0.38f));
            LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(Math.round(16 * density),
                    Math.round(16 * density));
                        imageParams.rightMargin = Math.round(9 * density);
            joined.addView(image, imageParams);
        }
        // "Joined on" is dim and the date stands out, as the counts do in the rows above.
        String joinedOn = DateFormat.getDateInstance(DateFormat.MEDIUM).format(parse(calendar.joined));
        String sentence = I18n.f("Joined on %1$s", joinedOn);
        android.text.SpannableString joinedSpan = new android.text.SpannableString(sentence);
        int dateAt = sentence.indexOf(joinedOn);
        if (dateAt >= 0) {
            joinedSpan.setSpan(new android.text.style.ForegroundColorSpan(colors[1]), dateAt, dateAt + joinedOn.length(), 0);
            Typeface semibold = font(context, "inter_semibold");
            if (semibold != null) {
                joinedSpan.setSpan(new FontSpan(semibold), dateAt, dateAt + joinedOn.length(), 0);
            } else {
                joinedSpan.setSpan(new android.text.style.StyleSpan(Typeface.BOLD), dateAt, dateAt + joinedOn.length(), 0);
            }
        }
        TextView joinedText = label(context, "", blend(colors[0], colors[1], 0.55f));
        joinedText.setText(joinedSpan);
        joinedText.setTextSize(13.5f);
        joinedText.setIncludeFontPadding(false);
        joined.addView(joinedText);
        if (!cardPart) {
            body.addView(joined);
            return;
        }
        // The graph is a card of its own; the profile already pads it like the cards of its lists.
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        // The card is an item of the profile list of its own: a gap like the one before Pinned, then the card on the page.
        View gap = new View(context);
        gap.setBackgroundColor(appColor(context, "backgroundPrimary", gapColor(colors[0])));
        body.addView(gap, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.round(16 * density)));
        LinearLayout holder = new LinearLayout(context);
        holder.setBackgroundColor(appColor(context, "backgroundSecondary", colors[0]));
        holder.setPadding(Math.round(16 * density), Math.round(16 * density), Math.round(16 * density),
                Math.round(16 * density));
        holder.addView(card, cardParams);
        body.addView(holder);
        TextView total = label(context, I18n.f("%1$s contributions in the last year",
                NumberFormat.getIntegerInstance().format(calendar.total)), colors[1]);
        card.addView(total);
        TextView picked = label(context, "", colors[2]);
        picked.setVisibility(View.GONE);
        GraphView graph = new GraphView(context, calendar, shades, colors[2], day -> {
            int count = calendar.count[day];
            String date = DateFormat.getDateInstance(DateFormat.MEDIUM).format(parse(calendar.date[day]));
            picked.setVisibility(View.VISIBLE);
            picked.setText(count == 0 ? I18n.f("No contributions on %1$s", date)
                    : I18n.f("%1$s contributions on %2$s", NumberFormat.getIntegerInstance().format(count), date));
        });
        HorizontalScrollView scroll = new HorizontalScrollView(context);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.addView(graph);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        scrollParams.topMargin = Math.round(16 * density);
        card.addView(scroll, scrollParams);
        // The latest weeks are the ones that matter, so the graph starts at its right end.
        scroll.post(() -> scroll.fullScroll(View.FOCUS_RIGHT));
        LinearLayout.LayoutParams pickedParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        pickedParams.topMargin = Math.round(8 * density);
        card.addView(picked, pickedParams);

        LinearLayout legend = new LinearLayout(context);
        legend.setOrientation(LinearLayout.HORIZONTAL);
        legend.setGravity(Gravity.CENTER_VERTICAL | Gravity.END);
        legend.addView(label(context, I18n.tr("Less"), colors[2]));
        int box = Math.round(11 * density);
        for (int shade : shades) {
            View square = new View(context);
            square.setBackground(new android.graphics.drawable.GradientDrawable() {
                {
                    setColor(shade);
                    setCornerRadius(2 * density);
                }
            });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(box, box);
            params.setMarginStart(Math.round(4 * density));
            legend.addView(square, params);
        }
        TextView more = label(context, I18n.tr("More"), colors[2]);
        more.setPadding(Math.round(6 * density), 0, 0, 0);
        legend.addView(more);
        LinearLayout.LayoutParams legendParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        legendParams.topMargin = Math.round(12 * density);
        card.addView(legend, legendParams);
    }

    private static Date parse(String date) {
        try {
            return new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date);
        } catch (java.text.ParseException error) {
            return new Date();
        }
    }

    /**
     * A font of the app by the name of its resource, passed through the Font style patch like the app's own fonts are.
     *
     * @return The typeface, or null when the app has no such font.
     */
    private static Typeface font(Context context, String name) {
        int id = context.getResources().getIdentifier(name, "font", context.getPackageName());
        if (id == 0) return null;
        Typeface replaced = FontStyle.override(context, id);
        if (replaced != null) return replaced;
        try {
            return context.getResources().getFont(id);
        } catch (RuntimeException error) {
            return null;
        }
    }

    static TextView label(Context context, String text, int color) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextColor(color);
        view.setTextSize(13);
        // The app's own font, or the system font when Font style asks for it, so the texts read like the profile.
        Typeface face = font(context, "inter_regular");
        if (face != null) view.setTypeface(face);
        return view;
    }

    /** Draws a span of text in a typeface. */
    private static final class FontSpan extends android.text.style.MetricAffectingSpan {
        private final Typeface face;

        FontSpan(Typeface face) {
            this.face = face;
        }

        @Override
        public void updateDrawState(android.text.TextPaint paint) {
            paint.setTypeface(face);
        }

        @Override
        public void updateMeasureState(android.text.TextPaint paint) {
            paint.setTypeface(face);
        }
    }

    /** The squares of the graph, with the months above them. A touch on a day reports it. */
    private static final class GraphView extends View {
        interface OnDay {
            void picked(int day);
        }

        private final Calendar calendar;
        private final int[] shades;
        private final OnDay onDay;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final float cell;
        private final float gap;
        private final float top;
        private final float radius;
        private int chosen = -1;

        GraphView(Context context, Calendar calendar, int[] shades, int labelColor, OnDay onDay) {
            super(context);
            float density = context.getResources().getDisplayMetrics().density;
            this.calendar = calendar;
            this.shades = shades;
            this.onDay = onDay;
            cell = 11 * density;
            gap = 3 * density;
            top = 20 * density;
            radius = 2 * density;
            paint.setTextSize(11 * density);
            paint.setColor(labelColor);
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            setMeasuredDimension(Math.round(calendar.weeks * (cell + gap)), Math.round(top + 7 * (cell + gap)));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            SimpleDateFormat month = new SimpleDateFormat("MMM", Locale.getDefault());
            int previousMonth = -1;
            float lastLabel = -1e9f;
            for (int w = 0; w < calendar.weeks; w++) {
                float x = w * (cell + gap);
                String first = firstDate(w);
                if (first != null) {
                    int number = Integer.parseInt(first.substring(5, 7));
                    if (number != previousMonth) {
                        // The label of the first month would run into the next one.
                        if (x - lastLabel >= 3 * (cell + gap)) {
                            paint.setColor(shades[0] == DARK[0] ? 0xFF9198A1 : 0xFF59636E);
                            canvas.drawText(month.format(parse(first)), x, top - 7 * getResources().getDisplayMetrics().density,
                                    paint);
                            lastLabel = x;
                        }
                        previousMonth = number;
                    }
                }
                for (int d = 0; d < 7; d++) {
                    int at = w * 7 + d;
                    if (calendar.level[at] < 0) continue;
                    float y = top + d * (cell + gap);
                    rect.set(x, y, x + cell, y + cell);
                    paint.setStyle(Paint.Style.FILL);
                    paint.setColor(shades[calendar.level[at]]);
                    canvas.drawRoundRect(rect, radius, radius, paint);
                    if (at == chosen) {
                        paint.setStyle(Paint.Style.STROKE);
                        paint.setStrokeWidth(1.5f * getResources().getDisplayMetrics().density);
                        paint.setColor(shades[0] == DARK[0] ? 0xFFF0F6FC : 0xFF1F2328);
                        canvas.drawRoundRect(rect, radius, radius, paint);
                    }
                }
            }
            paint.setStyle(Paint.Style.FILL);
        }

        /** The date of the first day the week has. */
        private String firstDate(int week) {
            for (int d = 0; d < 7; d++) {
                if (calendar.date[week * 7 + d] != null) return calendar.date[week * 7 + d];
            }
            return null;
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            int action = event.getActionMasked();
            if (action != MotionEvent.ACTION_DOWN && action != MotionEvent.ACTION_MOVE
                    && action != MotionEvent.ACTION_UP) {
                return true;
            }
            int w = (int) (event.getX() / (cell + gap));
            int d = (int) ((event.getY() - top) / (cell + gap));
            if (w >= 0 && w < calendar.weeks && d >= 0 && d < 7 && calendar.level[w * 7 + d] >= 0
                    && chosen != w * 7 + d) {
                chosen = w * 7 + d;
                onDay.picked(chosen);
                invalidate();
            }
            // The scroll view takes the gesture once it turns sideways.
            getParent().requestDisallowInterceptTouchEvent(false);
            return true;
        }
    }
}
