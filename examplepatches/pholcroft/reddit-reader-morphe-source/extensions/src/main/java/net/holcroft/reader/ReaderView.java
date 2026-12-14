package net.holcroft.reader;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.Color;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/** Programmatic equivalents of RiF 5.6.22's list layouts, LARGE text preset. */
final class ReaderView extends LinearLayout {
    private static final int FILL = -1, WRAP = -2;
    private static final int GREY = 0xffc0c0c0, UP = 0xffff8b60, DOWN = 0xff9494ff;
    private final boolean dark;
    private final int primary, secondary, divider;
    private final float density;
    private String currentId;
    private boolean expanded;
    private final Paint guidePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int[] guideColors = new int[0];
    private int guideDepth;
    private Row homeBinding;
    private HomeSort homeStrip;
    private boolean homeExpanded;
    private static java.lang.reflect.Method barFraction;

    // Read Reddit's Compose state inside AndroidView.update. A scroll tick
    // only moves the existing child, preserving its horizontal scroll position.
    private void moveHomeTabs(Row row) {
        float shown = 1f;
        try {
            if (barFraction == null) barFraction = row.transition.getClass().getMethod("a");
            shown = (Float)barFraction.invoke(row.transition);
        } catch (ReflectiveOperationException e) {
            Reader.report("Home bar motion fallback");
        }
        View tabs = getChildAt(0);
        tabs.setTranslationY((Math.min(1f, Math.max(0f, shown)) - 1f)
                * dp(HomeSort.TOOLBAR_HEIGHT + HomeSort.HEIGHT));
        tabs.setVisibility(shown <= 0f ? INVISIBLE : VISIBLE);
        if (shown >= 1f && !homeExpanded) homeStrip.redrawLabels();
        homeExpanded = shown >= 1f;
    }

    ReaderView(Context context) {
        super(context);
        density = getResources().getDisplayMetrics().density;
        dark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        primary = dark ? 0xfff5f5f5 : 0xff212121;
        secondary = dark ? 0xffaaaaaa : 0xff757575;
        divider = dark ? 0xff474747 : 0xffdddddd;
        setBackgroundColor(dark ? 0xff212121 : 0xffffffff);
        setOrientation(VERTICAL);
        setLayoutParams(new ViewGroup.LayoutParams(FILL, WRAP));
    }

    private int dp(int n) { return Math.round(density * n); }

    private LinearLayout group(int axis) {
        LinearLayout g = new LinearLayout(getContext());
        g.setOrientation(axis);
        g.setBaselineAligned(false);
        return g;
    }

    private TextView text(CharSequence label, int size, int color) {
        TextView t = new TextView(getContext());
        t.setTextColor(color);
        t.setTextSize(size);
        t.setText(label);
        return t;
    }

    private void click(View view, Row.Action action) {
        if (action == null) return;
        view.setOnClickListener(v -> {
            try { action.run(); }
            catch (Exception e) {
                Reader.report("Action failed " + e.getClass().getSimpleName());
                Toast.makeText(getContext(), "Reddit could not open this action", Toast.LENGTH_SHORT).show();
            }
        });
    }

    void bind(Row row) {
        if (row == homeBinding) {
            moveHomeTabs(row);
            return;
        }
        homeBinding = row.transition == null ? null : row;
        homeStrip = null;
        if (!row.id.equals(currentId) || row.collapsed) expanded = false;
        currentId = row.id;
        guideDepth = row.comment ? CommentGuides.depth(row.depth) : 0;
        removeAllViews();
        if (row.sortEvents != null) {
            HomeSort strip = new HomeSort(getContext(), row, dark);
            TextView emptyAction = strip.emptyHomeAction(row.feedState);
            if (row.transition != null) {
                homeStrip = strip;
                setBackgroundColor(Color.TRANSPARENT);
                LinearLayout panel = group(VERTICAL);
                panel.setBackgroundColor(dark ? 0xff212121 : 0xffffffff);
                panel.addView(strip, FILL, dp(HomeSort.HEIGHT));
                if (emptyAction != null) panel.addView(emptyAction, FILL, dp(48));
                LayoutParams params = new LayoutParams(FILL, WRAP);
                params.topMargin = dp(HomeSort.TOOLBAR_HEIGHT);
                addView(panel, params);
                moveHomeTabs(row);
                return;
            }
            addView(strip, FILL, dp(HomeSort.HEIGHT));
            if (emptyAction != null) addView(emptyAction, FILL, dp(48));
            // Popular's toolbar offset omits the system status bar on standalone screens.
            if (row.feedKind == 2) strip.post(() -> {
                android.view.WindowInsets insets = strip.getRootWindowInsets();
                if (insets == null || strip.getParent() != this) return;
                LayoutParams params = (LayoutParams) strip.getLayoutParams();
                params.topMargin = insets.getSystemWindowInsetTop();
                strip.setLayoutParams(params);
            });
            return;
        }
        if (row.search != null) {
            setBackgroundColor(Color.TRANSPARENT);
            LinearLayout bar = group(HORIZONTAL);
            bar.setGravity(Gravity.CENTER_VERTICAL);
            TextView title = text("REDDIT FRONT PAGE",19,primary);
            title.setSingleLine(true);
            title.setAutoSizeTextTypeUniformWithConfiguration(12, 19, 1, TypedValue.COMPLEX_UNIT_SP);
            title.setEllipsize(TextUtils.TruncateAt.END);
            bar.addView(title,new LayoutParams(0,WRAP,1));
            View search = new View(getContext()) {
                final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
                @Override protected void onDraw(Canvas c) {
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(dp(2));
                    paint.setColor(primary);
                    float x = getWidth()/2f, y = getHeight()/2f;
                    c.drawCircle(x-dp(2),y-dp(2),dp(7),paint);
                    c.drawLine(x+dp(3),y+dp(3),x+dp(10),y+dp(10),paint);
                }
            };
            search.setContentDescription("Search Reddit");
            bar.addView(search,dp(48),dp(48));
            click(search,row.search);
            addView(bar,FILL,dp(48));
            return;
        }
        if (row.comment) comment(row); else post(row);
        View line = new View(getContext());
        line.setBackgroundColor(divider);
        addView(line,FILL,1);
        if (row.openPost != null && getWidth() > 0) post(this::checkPostLayout);
    }

    // On Back, Compose can reuse the measured AndroidView while the newly
    // bound children still have zero bounds. Only repair a missed placement.
    private void checkPostLayout() {
        View strip = getChildAt(0);
        if (!isAttachedToWindow() || getWidth() == 0 || getHeight() == 0 ||
                strip == null || strip.getWidth() != 0) return;
        forceLayout();
        measure(MeasureSpec.makeMeasureSpec(getWidth(), MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
        layout(getLeft(), getTop(), getRight(), getBottom());
        if (getMeasuredHeight() != getHeight()) requestLayout();
        invalidate();
        Reader.report("Restored post layout");
    }

    private void post(Row r) {
        LinearLayout strip = group(HORIZONTAL);
        addView(strip,FILL,WRAP);
        FrameLayout votes = new FrameLayout(getContext());
        strip.addView(votes,dp(40),dp(70));
        TextView score = text(r.score,14,GREY);
        score.setTextSize(TypedValue.COMPLEX_UNIT_DIP,14);
        score.setTypeface(Typeface.DEFAULT_BOLD);
        score.setSingleLine();
        score.setGravity(Gravity.CENTER);
        score.setAutoSizeTextTypeUniformWithConfiguration(9,14,1,TypedValue.COMPLEX_UNIT_DIP);
        votes.addView(score,dp(40),dp(64));
        for (boolean up : new boolean[]{true,false}) {
            FrameLayout.LayoutParams pos = new FrameLayout.LayoutParams(dp(36),dp(32),Gravity.CENTER_HORIZONTAL);
            pos.topMargin = dp(up ? 0 : 32);
            votes.addView(arrow(r,up),pos);
        }

        LinearLayout info = group(VERTICAL);
        info.setMinimumHeight(dp(70));
        info.setPadding(dp(5),dp(2),dp(5),dp(2));
        strip.addView(info,new LayoutParams(0,WRAP,1));
        int blue = dark ? 0xffffffff : 0xff0000ff;
        int purple = dark ? 0xffaaaaff : 0xff551a8b;
        SpannableStringBuilder title = new SpannableStringBuilder(r.title);
        if (!r.domain.isEmpty()) {
            int start = title.length();
            title.append(" (").append(r.domain).append(")");
            title.setSpan(new ForegroundColorSpan(secondary),start,title.length(),33);
            title.setSpan(new RelativeSizeSpan(12f/14),start,title.length(),33);
        }
        TextView heading = text(title,14,r.read ? purple : blue);
        info.addView(heading,FILL,WRAP);
        heading.setPadding(0,0,0,dp(1));
        LinearLayout meta = group(HORIZONTAL);
        info.addView(meta,FILL,WRAP);
        String count = r.count;
        if (count.isEmpty() && !r.header) count = "0";
        if (count.matches("[0-9.,kKmM]+")) count += count.equals("1") ? " comment" : " comments";
        TextView comments = text(count,12,secondary);
        comments.setPadding(0,0,dp(5),0);
        click(comments,r.open);
        if (!count.isEmpty()) meta.addView(comments);
        TextView community = text(r.community.replaceFirst("^r/",""),12,secondary);
        click(community,r.communityClick);
        meta.addView(community);
        info.addView(text(age(r.time) + (r.author.isEmpty() ? "" : " by " + r.author.replaceFirst("^u/","")),12,secondary));
        if (!r.header) {
            click(info, r.openPost);
            info.setOnLongClickListener(view -> {
                toggle(r);
                return true;
            });
        }
        if (!r.thumbnail.isEmpty()) {
            ImageView image = new ImageView(getContext());
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            image.setContentDescription("Open media");
            strip.addView(image,dp(70),dp(70));
            click(image,r.media);
            Reader.loadImage(image,r.thumbnail);
        }
        if (expanded) {
            LinearLayout actions = group(HORIZONTAL);
            addView(actions,FILL,dp(36));
            button(actions,"share",r.share);
            button(actions,"…",r.overflow);
            button(actions,"comments",r.open);
        }
    }

    private static String age(String shortTime) {
        if (!shortTime.matches("[0-9]+(s|m|h|d|w|mo|y)")) return shortTime;
        String count = shortTime.replaceAll("[^0-9]","");
        String unit;
        switch (shortTime.substring(count.length())) {
            case "s": unit = "second"; break;
            case "m": unit = "minute"; break;
            case "h": unit = "hour"; break;
            case "d": unit = "day"; break;
            case "w": unit = "week"; break;
            case "mo": unit = "month"; break;
            default: unit = "year";
        }
        return count + " " + unit + (count.equals("1") ? "" : "s") + " ago";
    }

    private void toggle(Row r) {
        expanded = !expanded;
        bind(r);
    }

    @Override protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        // Draw through the separator. Rounding each child margin independently
        // would accumulate a visible offset next to Compose rows at fractional densities.
        for (int i = 0; i < guideDepth; i++) {
            float x = density * CommentGuides.center(i + 1);
            if (getLayoutDirection() == LAYOUT_DIRECTION_RTL) x = getWidth() - x;
            guidePaint.setColor(guideColors[i]);
            canvas.drawLine(x, 0, x, getHeight(), guidePaint);
        }
    }

    private void comment(Row r) {
        guidePaint.setStrokeWidth(density * CommentGuides.WIDTH);
        if (guideColors.length < guideDepth) guideColors = new int[guideDepth];
        long base = (long) CommentGuides.grey(dark) << 32;
        for (int i = 0; i < guideDepth; i++) {
            guideColors[i] = (int) (Reader.guideColor(i + 1, base) >>> 32);
        }
        LinearLayout content = group(VERTICAL);
        addView(content,FILL,WRAP);
        content.setPaddingRelative(dp(guideDepth * CommentGuides.STEP) + dp(CommentGuides.START),
                dp(expanded ? 0 : 8),dp(5),dp(4));
        if (expanded) {
            LinearLayout nav = group(HORIZONTAL);
            content.addView(nav,FILL,dp(36));
            button(nav,"done",() -> toggle(r));
            button(nav,"hide",r.open);
        }
        LinearLayout header = group(HORIZONTAL);
        content.addView(header,FILL,WRAP);
        TextView author = text((r.collapsed ? "[+] " : "") + r.author,12,0xff888888);
        author.setTypeface(Typeface.DEFAULT_BOLD);
        author.setMaxLines(1);
        author.setEllipsize(TextUtils.TruncateAt.END);
        header.addView(author);
        switch (r.role) {
            case "OP": header.addView(text(" [S]",12,0xff3388dd)); break;
            case "MOD": case "MODS": header.addView(text(" [M]",12,0xff228822)); break;
            case "ADMIN": header.addView(text(" [A]",12,0xffff0011)); break;
        }
        String points = r.score.isEmpty() ? "" : r.score + (r.score.equals("1") ? " point" : " points");
        header.addView(text("  " + points + "  " + age(r.time) + (r.edited ? "*" : ""),12,secondary));
        if (!r.collapsed) {
            TextView body = text(r.body,13,primary);
            body.setPadding(0,0,dp(5),dp(4));
            content.addView(body,FILL,WRAP);
        }
        click(content,r.collapsed ? r.open : () -> toggle(r));
        click(header,r.open);
        if (expanded) {
            LinearLayout actions = group(HORIZONTAL);
            content.addView(actions,FILL,dp(40));
            if (r.up != null) actions.addView(arrow(r,true),new LayoutParams(0,FILL,1));
            if (r.down != null) actions.addView(arrow(r,false),new LayoutParams(0,FILL,1));
            button(actions,"⋮",r.overflow);
            button(actions,"Reply",r.reply);
        }
    }

    private void button(LinearLayout bar, String label, Row.Action action) {
        if (action == null) return;
        TextView t = text(label,16,primary);
        if ("…".equals(label) || "⋮".equals(label)) t.setContentDescription("More actions");
        t.setGravity(Gravity.CENTER);
        click(t,action);
        bar.addView(t,new LayoutParams(0,FILL,1));
    }

    private View arrow(Row r, boolean up) {
        int color = up && "UP".equals(r.vote) ? UP : !up && "DOWN".equals(r.vote) ? DOWN : GREY;
        View v = new View(getContext()) {
            final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            final Path path = new Path();
            @Override protected void onDraw(Canvas canvas) {
                paint.setColor(color);
                float x = getWidth()/2f, y = r.comment ? getHeight()/2f : dp(up ? 12 : 20);
                float h = dp(4) * (up ? 1 : -1);
                path.reset();
                path.moveTo(x-dp(8),y+h);
                path.lineTo(x,y-h);
                path.lineTo(x+dp(8),y+h);
                path.close();
                canvas.drawPath(path,paint);
            }
        };
        v.setContentDescription(up ? "Upvote" : "Downvote");
        click(v,up ? r.up : r.down);
        return v;
    }
}
