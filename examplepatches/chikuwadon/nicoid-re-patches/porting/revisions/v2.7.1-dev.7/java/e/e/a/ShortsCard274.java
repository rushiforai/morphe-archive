package e.e.a;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import org.json.JSONObject;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/** Lightweight portrait cards. Native feed/cache/listener ownership stays outside this class. */
final class ShortsCard274 {
    private static final int INK=0xffeeeeee;
    private static final int FADE_DP=22;
    private static final DateTimeFormatter SECONDS=DateTimeFormatter.ofPattern("uuuu/MM/dd HH:mm:ss",Locale.ROOT);
    private static final DateTimeFormatter MINUTES=DateTimeFormatter.ofPattern("uuuu/MM/dd HH:mm",Locale.ROOT);
    private ShortsCard274(){}
    private static int dp(Context c,int v){return PanelUi.dp(c,v);}

    static void info(LinearLayout panel){
        Context c=panel.getContext();
        panel.setPadding(dp(c,8),dp(c,FADE_DP),0,dp(c,4));
        panel.setBackground(new BottomInk(dp(c,FADE_DP)));
        panel.setElevation(0);
    }
    static void title(TextView title){
        title.setTextColor(Color.WHITE);title.setMaxLines(2);title.setEllipsize(TextUtils.TruncateAt.END);
        title.setIncludeFontPadding(false);
        title.setPaddingRelative(0,0,dp(title.getContext(),8),0);
    }
    static void dateStyle(TextView date){
        date.setSingleLine(false);date.setHorizontallyScrolling(false);
        date.setMaxLines(Integer.MAX_VALUE);date.setEllipsize(null);date.setIncludeFontPadding(false);
        date.setTextColor(INK);
        date.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_SIMPLE);
    }
    static void menu(TextView more,TextView counts,TextView date){
        // One compact metadata block: counts and complete date on adjacent
        // lines, with one real 48dp menu target at the end. The target no
        // longer inflates the count line and then leaves date on a separate row.
        LinearLayout panel=(LinearLayout)counts.getParent();
        int at=panel.indexOfChild(counts);panel.removeView(counts);panel.removeView(date);
        Context c=more.getContext();
        LinearLayout row=new LinearLayout(c);row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        panel.addView(row,at,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout data=new LinearLayout(c);data.setOrientation(LinearLayout.VERTICAL);
        data.setGravity(Gravity.START);data.setPaddingRelative(0,0,dp(c,2),0);
        row.addView(data,new LinearLayout.LayoutParams(0,-2,1f));
        counts.setTextColor(INK);counts.setIncludeFontPadding(false);
        counts.setSingleLine(false);counts.setEllipsize(null);
        counts.setMaxLines(Integer.MAX_VALUE);
        data.addView(counts,new LinearLayout.LayoutParams(-1,-2));
        data.addView(date,new LinearLayout.LayoutParams(-1,-2));
        int hit=dp(c,48),iconSize=dp(c,24);
        more.setText("");more.setGravity(Gravity.CENTER);more.setPadding(0,0,0,0);
        more.setMinWidth(hit);more.setMinHeight(hit);more.setElevation(0);
        GradientDrawable mask=new GradientDrawable();mask.setShape(GradientDrawable.OVAL);mask.setColor(Color.WHITE);
        more.setBackground(new RippleDrawable(ColorStateList.valueOf(0x41ffffff),null,mask));
        ControlChrome270.Glyph dots=new ControlChrome270.Glyph(c,"⋮");dots.p.setColor(Color.WHITE);
        Drawable motion=IconMotion265.wrap(more,dots,IconMotion265.OVERFLOW);
        motion.setBounds(0,0,iconSize,iconSize);
        more.setForegroundGravity(Gravity.CENTER);more.setForeground(motion);
        LinearLayout.LayoutParams menuTarget=new LinearLayout.LayoutParams(hit,hit);
        menuTarget.gravity=Gravity.BOTTOM;row.addView(more,menuTarget);
        // Hidden/missing counts cannot move the menu into the date. INVISIBLE is
        // reserved for counts only; its small weighted cell keeps end alignment.
    }
    static void counts(TextView view,int views,int comments,int likes){
        SpannableStringBuilder out=new SpannableStringBuilder();
        StringBuilder description=new StringBuilder();
        int accent=UiDialogs.accent(view.getContext());
        appendCount(out,description,0,views,"再生数",accent);
        appendCount(out,description,1,comments,"コメント",accent);
        appendCount(out,description,2,likes,"いいね",accent);
        view.setText(out);view.setContentDescription(description);
        view.setVisibility(out.length()==0?View.INVISIBLE:View.VISIBLE);
    }
    private static void appendCount(SpannableStringBuilder text,StringBuilder access,int index,int count,String label,int accent){
        if(count<0)return;
        if(text.length()!=0){text.append("  ");access.append(", ");}
        int at=text.length();text.append('\ufffc');
        text.setSpan(new VideoCounts.CountIcon(index,accent),at,at+1,Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        String n=VideoCountRules.format(count);
        text.append('\u00a0').append(n);
        access.append(UiStrings.translate(label)).append(' ').append(n);
    }
    static void bindDate(TextView view,String posted){
        String text=(posted==null || posted.isEmpty())?
                PanelUi.tr(view.getContext(),"投稿日時不明","Date unavailable","投稿時間不明"):posted;
        if(text.length()==16 && text.charAt(4)=='/' && text.charAt(7)=='/' &&
                text.charAt(10)==' ' && text.charAt(13)==':')text+=":--";
        view.setText(text);view.setVisibility(View.VISIBLE);
    }
    /** Exact known precision only. Missing seconds stay explicitly unknown. */
    static String posted(JSONObject root,JSONObject video,String previous){
        String parsed=readPosted(video);
        if(parsed==null && root!=video)parsed=readPosted(root);
        return parsed==null?previous:parsed;
    }
    private static String readPosted(JSONObject o){
        if(o==null)return null;
        String r=parse(o.optString("registeredAt",""));
        return r!=null?r:parse(o.optString("firstRegisteredAt",""));
    }
    static String parse(String raw){
        if(raw==null)return null;
        // Numeric wire timestamps, if present, explicitly encode Unix seconds
        // (10 digits) or milliseconds (13 digits); never infer a missing ISO second.
        if(raw.length()==10||raw.length()==13){
            boolean digits=true;
            for(int n=0;n<raw.length();n++)if(raw.charAt(n)<'0'||raw.charAt(n)>'9'){digits=false;break;}
            if(digits){
                long epoch=Long.parseLong(raw);
                return (raw.length()==10?Instant.ofEpochSecond(epoch):Instant.ofEpochMilli(epoch))
                        .atZone(ZoneId.systemDefault()).format(SECONDS);
            }
        }
        if(raw.length()<16 || raw.charAt(4)!='-' || raw.charAt(7)!='-' ||
                raw.charAt(10)!='T' || raw.charAt(13)!=':')return null;
        boolean hasSeconds=raw.length()>=19 && raw.charAt(16)==':';
        DateTimeFormatter fmt=hasSeconds?SECONDS:MINUTES;
        String value;
        try{
            value=OffsetDateTime.parse(raw).atZoneSameInstant(ZoneId.systemDefault()).format(fmt);
        }catch(DateTimeParseException noOffset){
            try{value=LocalDateTime.parse(raw).format(fmt);}
            catch(DateTimeParseException invalid){return null;}
        }
        return hasSeconds?value:value+":--";
    }
    static int cardHeight(FrameLayout card,int width){
        int target=Math.round(width*(16f/9f));Context c=card.getContext();
        // The ordinary portrait row stays exactly one thumbnail, no outside
        // panel. Extremely narrow and enlarged-text cases may need more room.
        if(width<dp(c,146) || c.getResources().getConfiguration().fontScale>1.4f){
            View info=card.getChildAt(1),duration=card.getChildAt(2);
            if(info!=null){
                info.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
                int head=dp(c,32);
                if(duration!=null && duration.getVisibility()!=View.GONE){
                    duration.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.AT_MOST),
                            View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
                    head+=duration.getMeasuredHeight();
                }
                target=Math.max(target,info.getMeasuredHeight()+head);
            }
        }
        return Math.max(1,target);
    }
    /** Measured width, real scaled date metrics, and existing grid spacing. */
    static final class Grid extends GridView {
        private final TextPaint dateMeasure=new TextPaint();
        private int applied;
        Grid(Context c){super(c);}
        @Override protected void onMeasure(int w,int h){
            int width=View.MeasureSpec.getSize(w)-getPaddingLeft()-getPaddingRight();
            if(width>0){
                Context c=getContext();int gap=Math.max(0,getRequestedHorizontalSpacing());
                dateMeasure.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP,11,
                        getResources().getDisplayMetrics()));
                int min=Math.max(dp(c,146),dp(c,18)+(int)Math.ceil(dateMeasure.measureText("8888/88/88 88:88:88")));
                int cols=Math.max(1,Math.min(4,(width+gap)/Math.max(1,min+gap)));
                if(cols!=applied){applied=cols;setNumColumns(cols);}
            }
            super.onMeasure(w,h);
        }
    }
    /** Do not crop away most of a landscape image in a portrait card. */
    static final class Thumbnail extends ImageView {
        Thumbnail(Context c){super(c);}
        private void choose(int w,int h){
            if(w<=0||h<=0)return;
            float target=getWidth()>0&&getHeight()>0?(float)getWidth()/getHeight():9f/16f;
            float ratio=(float)w/h/target;
            ScaleType next=ratio<.75f||ratio>1.34f?ScaleType.FIT_CENTER:ScaleType.CENTER_CROP;
            if(getScaleType()!=next)setScaleType(next);
        }
        @Override public void setImageDrawable(Drawable d){
            super.setImageDrawable(d);if(d!=null)choose(d.getIntrinsicWidth(),d.getIntrinsicHeight());
        }
        @Override public void setImageBitmap(Bitmap b){
            super.setImageBitmap(b);if(b!=null)choose(b.getWidth(),b.getHeight());
        }
        @Override protected void onDraw(Canvas canvas){
            // For exceptional non-portrait source art only: a flat neutral matte
            // behind the full bitmap, with no blur, bitmap copy, border or shadow.
            if(getScaleType()==ScaleType.FIT_CENTER && getDrawable()!=null)
                canvas.drawColor(0xff25282b);
            super.onDraw(canvas);
        }
        @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){
            super.onSizeChanged(w,h,oldw,oldh);Drawable d=getDrawable();
            if(d!=null)choose(d.getIntrinsicWidth(),d.getIntrinsicHeight());
        }
    }
    /** One finite gradient; shader recreated strictly on size changes, no blur/cache. */
    static final class BottomInk extends Drawable {
        private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int fade;
        BottomInk(int fade){this.fade=Math.max(1,fade);}
        @Override protected void onBoundsChange(Rect b){
            if(b.isEmpty()){paint.setShader(null);return;}
            float stop=Math.min(.95f,fade/(float)b.height());
            paint.setShader(new LinearGradient(0,b.top,0,b.bottom,
                   new int[]{0x00000000,0xb0000000,0xc8000000},
                   new float[]{0,stop,1},Shader.TileMode.CLAMP));
        }
        @Override public void draw(Canvas canvas){if(paint.getShader()!=null)canvas.drawRect(getBounds(),paint);}
        @Override public void setAlpha(int a){paint.setAlpha(a);invalidateSelf();}
        @Override public void setColorFilter(ColorFilter f){paint.setColorFilter(f);invalidateSelf();}
        @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }
}
