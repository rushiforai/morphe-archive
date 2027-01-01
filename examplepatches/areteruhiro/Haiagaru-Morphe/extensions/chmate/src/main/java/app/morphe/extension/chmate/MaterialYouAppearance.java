
package app.morphe.extension.chmate;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.*;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.view.*;
import android.text.*;
import android.text.style.*;
import java.util.regex.Pattern;
import java.util.regex.Matcher;
import android.widget.*;
import java.util.WeakHashMap;

/** Draws optional response surfaces while preserving the native row and its callbacks. */
public final class MaterialYouAppearance {
    private static final int COMPACT_OWN_TAG=0x48690f14;
    private static final int COMPACT_MODEL_TAG=0x48690f15;
    private static final WeakHashMap<TextView, RowState> ROWS = new WeakHashMap<>();
    private static final class RowState {
        final android.graphics.drawable.Drawable background;
        final Drawable[] drawables;
        final int left,top,right,bottom;
        final int drawablePadding;
        final android.content.res.ColorStateList textColors;
        final int gravity;
        boolean own, body;
        String badgeNumber;
        Drawable appliedIcon;
        Bitmap iconBitmap;
        int iconColor;
        int style = -1, details, backgroundColor, accent, foreground, width, lineChars, linePixels, icon = -1;
        RowState(TextView view) {
            textColors=view.getTextColors();gravity=view.getGravity();
            background=view.getBackground();left=view.getPaddingLeft();top=view.getPaddingTop();
            right=view.getPaddingRight();bottom=view.getPaddingBottom();
            drawables=view.getCompoundDrawablesRelative();drawablePadding=view.getCompoundDrawablePadding();
        }
    }
    private MaterialYouAppearance() {}

    public static int responsePopupWidth(int available) {
        if (!MaterialYouThemes.enabled()) return available * 80 / 100;
        return available * (largeResponsePopup() ? 98 : 94) / 100;
    }

    public static int responsePopupHeight(View popup, int measured, Rect bounds) {
        Context context = MaterialYouThemes.context();
        if (!MaterialYouThemes.enabled() || context == null) return measured;
        int available = bounds.height();
        boolean large = largeResponsePopup();
        int minimum = Math.round(context.getResources().getDisplayMetrics().density * (large ? 280 : 200));
        int expanded = Math.max(measured, Math.min(minimum, available * (large ? 40 : 28) / 100));
        if (expanded > measured) fillPopupBackground(popup);
        return expanded;
    }

    private static void fillPopupBackground(View popup) {
        if (!(popup instanceof ViewGroup) || popup.getBackground() instanceof PopupBackground) return;
        ViewGroup group = (ViewGroup) popup;
        for (int i = 0; i < group.getChildCount(); i++) {
            Drawable background = group.getChildAt(i).getBackground();
            if (!(background instanceof ColorDrawable)) continue;
            Drawable frame = popup.getBackground();
            int color = ((ColorDrawable) background).getColor() | 0xff000000;
            popup.setBackground(new PopupBackground(color, frame));
            return;
        }
    }

    private static final class PopupBackground extends LayerDrawable {
        PopupBackground(int color, Drawable frame) {
            super(frame == null ? new Drawable[]{new ColorDrawable(color)}
                    : new Drawable[]{new ColorDrawable(color), frame});
        }
    }

    public static int responseLinkLeft(Layout layout, int line) {
        return (int) Math.floor(layout.getLineLeft(line));
    }

    private static boolean largeResponsePopup() {
        Context context = MaterialYouThemes.context();
        return context != null && (FeatureSwitches.prefs(context).getInt(MaterialYouEditor.DETAILS, 0)
                & MaterialYouEditor.LARGE_POPUP) != 0;
    }

    private static final class ChatBubble extends Drawable {
        private final java.lang.ref.WeakReference<TextView> owner;
        private final GradientDrawable surface;
        private final boolean own;
        private final int inset;

        ChatBubble(TextView owner,GradientDrawable surface,boolean own,int inset) {
            this.owner=new java.lang.ref.WeakReference<>(owner);
            this.surface=surface;
            this.own=own;
            this.inset=inset;
        }

        @Override public void draw(Canvas canvas) {
            TextView view=owner.get();
            if(view==null || view.getLayout()==null)return;
            Layout layout=view.getLayout();
            float widest=0;
            for(int line=0;line<layout.getLineCount();line++)
                widest=Math.max(widest,layout.getLineMax(line));
            Rect bounds=getBounds();
            int room=Math.max(0,bounds.width()-inset*2);
            int edgePadding=(own?view.getTotalPaddingRight():view.getTotalPaddingLeft())-inset;
            int width=Math.min(room,(int)Math.ceil(widest)+edgePadding+dp(view,10));
            int left=own?bounds.right-inset-width:bounds.left+inset;
            surface.setBounds(left,bounds.top,left+width,bounds.bottom-dp(view,4));
            surface.draw(canvas);
        }
        @Override public void setAlpha(int alpha){surface.setAlpha(alpha);invalidateSelf();}
        @Override public void setColorFilter(ColorFilter filter){surface.setColorFilter(filter);invalidateSelf();}
        @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }

    static int mix(int background,int accent,float factor) {
        return Color.rgb((int)(Color.red(background)*(1-factor)+Color.red(accent)*factor),
                (int)(Color.green(background)*(1-factor)+Color.green(accent)*factor),
                (int)(Color.blue(background)*(1-factor)+Color.blue(accent)*factor));
    }
    private static int dp(View view,int value) {
        return Math.round(value*view.getResources().getDisplayMetrics().density);
    }
    static int[] colors(Context context,String screen) {
        SharedPreferences prefs=FeatureSwitches.prefs(context);
        String value=prefs.getString(MaterialYouEditor.screenKey(screen),"");
        if(value.isEmpty())value=prefs.getString(MaterialYouThemes.PALETTE,"");
        try{return MaterialYouThemes.colors(context,value);}
        catch(RuntimeException error){return MaterialYouThemes.nativeColors(context);}
    }

    private static final class Own { final boolean value; Own(boolean value){this.value=value;} }

    public static Spanned markNativeOwn(Spanned source,int flags) {
        if(!MaterialYouThemes.enabled() || source==null || source.length()==0)return source;
        Spannable marked=source instanceof Spannable?(Spannable)source:new SpannableString(source);
        for(Own previous:marked.getSpans(0,marked.length(),Own.class))marked.removeSpan(previous);
        marked.setSpan(new Own((flags&1)!=0),0,marked.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return marked;
    }
    private static final class DetailColor extends ForegroundColorSpan { DetailColor(int color){super(color);} }
    private static final class DetailBold extends StyleSpan { DetailBold(){super(Typeface.BOLD);} }
    private static final class Details { final int mask,color; Details(int mask,int color){this.mask=mask;this.color=color;} }
    private static final Pattern QUOTE = Pattern.compile(">>[0-9]+(?:[-,][0-9]+)*");
    private static final Pattern LINK = Pattern.compile("https?://[^\\s<>]+");
    private static final Pattern NUMBER = Pattern.compile("^\\s*(\\d{1,4})");
    private static final Pattern HEADER_TIME = Pattern.compile("(?<!\\d)\\d{1,2}:\\d{2}(?::\\d{2})?(?!\\d)");
    private static final Pattern HEADER_DATE = Pattern.compile(
            "(?:(?:\\d{2,4}/)?\\d{1,2}/\\d{1,2}(?:[（(][^）)\\r\\n]{1,5}[）)])?[ \\t]+)?"
            + "\\d{1,2}:\\d{2}(?::\\d{2})?(?:\\.\\d+)?");
    private static final class HiddenHeader extends ReplacementSpan {
        @Override public int getSize(Paint paint,CharSequence text,int start,int end,Paint.FontMetricsInt fm){return 0;}
        @Override public void draw(Canvas canvas,CharSequence text,int start,int end,float x,int top,int y,int bottom,Paint paint){}
    }
    private static final class HeaderVisibility {
        final int mask;
        HeaderVisibility(int mask){this.mask=mask;}
    }
    private static final Pattern COMPACT_NUMBER = Pattern.compile("^\\s*\\d{1,4} {2}");
    private static final Pattern HEADER_PREFIX = Pattern.compile("^\\s*\\d{1,4}(?:\\s*\\(\\d+\\))?\\s+");
    private static final Pattern DISPLAY_NAME_END = Pattern.compile("\\s*[（(][^）)\\r\\n]*[）)]|\\s+[0-9]+/[0-9]+(?:\\s|$)|\\s+(?:sage|age)(?:\\s|$)");
    private static final int PENDING_HEADER_TAG=0x48690f13;

    private static final class ReplyIcon extends Drawable {
        private final int style,color;
        private final String number;
        private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        ReplyIcon(int style,int color,String number){this.style=style;this.color=color;this.number=number;}
        @Override public int getIntrinsicWidth(){return 24;}
        @Override public int getIntrinsicHeight(){return 24;}
        @Override public void setAlpha(int alpha){paint.setAlpha(alpha);invalidateSelf();}
        @Override public void setColorFilter(ColorFilter filter){paint.setColorFilter(filter);invalidateSelf();}
        @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
        @Override public void draw(Canvas canvas) {
            Rect bounds=getBounds();if(bounds.width()<=0||bounds.height()<=0)return;
            int save=canvas.save();canvas.translate(bounds.left,bounds.top);
            canvas.scale(bounds.width()/24f,bounds.height()/24f);
            paint.setColor(color);paint.setStyle(Paint.Style.FILL);paint.setStrokeWidth(2f);
            if(style==1) {
                canvas.drawCircle(12,12,11,paint);paint.setColor(Color.WHITE);paint.setTextAlign(Paint.Align.CENTER);
                paint.setTypeface(Typeface.create(Typeface.DEFAULT,Typeface.BOLD));paint.setTextSize(number.length()>2?8:10);
                Paint.FontMetrics metrics=paint.getFontMetrics();canvas.drawText(number,12,12-(metrics.ascent+metrics.descent)/2,paint);
            } else if(style==2) {
                canvas.drawCircle(12,12,11,paint);
                paint.setColor(Color.luminance(color)>.45f?0xff263238:Color.WHITE);
                canvas.drawCircle(12,8.2f,3.2f,paint);canvas.drawRoundRect(6.4f,12.5f,17.6f,19.5f,5.5f,5.5f,paint);
            } else if(style==3) {
                canvas.drawRoundRect(2,3,22,18,5,5,paint);
                Path tail=new Path();tail.moveTo(7,16);tail.lineTo(6,22);tail.lineTo(13,17);tail.close();canvas.drawPath(tail,paint);
                paint.setColor(Color.WHITE);canvas.drawCircle(8,10.5f,1.3f,paint);canvas.drawCircle(12,10.5f,1.3f,paint);canvas.drawCircle(16,10.5f,1.3f,paint);
            } else if(style==4) {
                Path star=new Path();
                for(int i=0;i<10;i++) { double angle=-Math.PI/2+i*Math.PI/5; float radius=i%2==0?11:4.7f; float x=12+(float)Math.cos(angle)*radius; float y=12+(float)Math.sin(angle)*radius; if(i==0)star.moveTo(x,y);else star.lineTo(x,y); }
                star.close();canvas.drawPath(star,paint);
            }
            canvas.restoreToCount(save);
        }
    }

    static Drawable replyIcon(Context context,int style,int color,String number) {
        ReplyIcon icon=new ReplyIcon(style,color,number);
        int size=Math.round(20*context.getResources().getDisplayMetrics().density);
        icon.setBounds(0,0,size,size);
        return icon;
    }

    static Spanned mark(Spanned source,Object adapter,Object response,int number) {
        if(!MaterialYouThemes.enabled()||MaterialYouThemes.context()==null||FeatureSwitches.prefs(MaterialYouThemes.context()).getInt(MaterialYouEditor.STYLE,0)!=3)return source;
        if(!(source instanceof Spannable))source=new SpannableString(source);
        try { ((Spannable)source).setSpan(new Own(ExtraQuickFilters.materialOwnResponse(adapter,number)),0,source.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE); }
        catch(Exception ignored) {}
        return source;
    }

    static void response(TextView header,PosterHighlightRules.Poster poster) {
        if(!MaterialYouThemes.enabled()){
            RowState old=ROWS.remove(header);
            if(old!=null)restoreRow(header,old);
            if(poster!=null)applyHeaderVisibility(header,poster,0);
            return;
        }
        RowState previous=ROWS.get(header);
        // The native body is bound separately from the marked header. Its own
        // setText callback must not remove an appearance supplied by that header.
        if(poster==null && previous!=null && previous.body
                && !isResponseHeader(header.getText()) && !isCompactResponse(header,header.getText()))return;
        boolean wasStyled=previous!=null;
        // Tree-order rebinding can temporarily omit the poster identity span.
        // Identify native headers by their response number and timestamp so
        // icons remain on headers while body/control rows stay clean.
        CharSequence text=header.getText();
        boolean responseHeader=isResponseHeader(text) || (poster!=null && NUMBER.matcher(text).find());
        paint(header,poster,header.getText(),responseHeader);
        if(responseHeader && poster!=null && (wasStyled||ROWS.containsKey(header)) && !Boolean.TRUE.equals(header.getTag(0x48690f12))) {
            header.setTag(0x48690f12,true);
            header.post(()->{
                header.setTag(0x48690f12,null);
                PosterHighlight.applyMaterialBody(header);
            });
        }
    }

    private static boolean isResponseHeader(CharSequence text) {
        if(text==null || !HEADER_TIME.matcher(text).find())return false;
        Matcher prefix=HEADER_PREFIX.matcher(text);
        return prefix.find() && prefix.end()<text.length() && text.charAt(prefix.end())!=':';
    }

    private static boolean isCompactResponse(TextView view,CharSequence text) {
        if(text==null || !COMPACT_NUMBER.matcher(text).find())return false;
        int id=view.getId();
        String type=view.getClass().getName();
        return (id==0x7f0a02b9 && type.equals("o.r8lambdaDC40CispcBM3LVwPP01tT_FjLc"))
                || (id==0x7f0902d7 && type.equals("o.zzbhp"));
    }

    public static void compactFlags(View row,int flags) {
        if(!MaterialYouThemes.enabled())return;
        row.setTag(COMPACT_OWN_TAG,(flags&1)!=0);
        row.post(()->EmojiFontFallback.applyToRow(row));
    }

    static void legacyCompactFlags(View row,android.widget.BaseAdapter adapter,int position) {
        if(!MaterialYouThemes.enabled()
                || !adapter.getClass().getName().equals("o.m9ExternalSyntheticLambda1"))return;
        row.setTag(COMPACT_OWN_TAG,null);
        row.setTag(COMPACT_MODEL_TAG,null);
        try {
            Object response=ExtraQuickFilters.rowResponse(adapter.getItem(position));
            if(response!=null) {
                row.setTag(COMPACT_MODEL_TAG,response);
                row.setTag(COMPACT_OWN_TAG,ExtraQuickFilters.materialOwnResponse(adapter,ExtraQuickFilters.number(response)));
            }
        } catch(Exception ignored) {}
    }

    private static PosterHighlightRules.Poster compactPoster(TextView view) {
        Matcher number=NUMBER.matcher(view.getText());
        if(!number.find())return null;
        int visibleNumber=Integer.parseInt(number.group(1));
        View node=view;
        for(int depth=0;depth<4 && node!=null;depth++) {
            try {
                Object response=node.getTag(COMPACT_MODEL_TAG);
                if(response==null && node.getClass().getName().equals("o.zzbhe"))
                    response=ResponseArchiveEntry.field(node,"mRes");
                if(response!=null && ExtraQuickFilters.number(response)==visibleNumber)
                    return PosterHighlight.poster(response);
            }catch(Exception ignored) {}
            node=node.getParent() instanceof View?(View)node.getParent():null;
        }
        return null;
    }

    private static Boolean nativeRowOwn(TextView view) {
        View node=view;
        for(int depth=0;depth<4 && node!=null;depth++) {
            Object own=node.getTag(COMPACT_OWN_TAG);
            if(own instanceof Boolean)return (Boolean)own;
            node=node.getParent() instanceof View?(View)node.getParent():null;
        }
        return null;
    }

    /** Fallback for native/tree rows whose binder skips the normal response decorator. */
    static void scheduleHeader(Object target,CharSequence source) {
        if(!(target instanceof TextView)||target instanceof EditText||!MaterialYouThemes.enabled())return;
        if(!isResponseHeader(source) && !isCompactResponse((TextView)target,source) && !(source instanceof Spanned
                && PosterHighlight.hasResponseIdentity((Spanned)source) && NUMBER.matcher(source).find()))return;
        TextView header=(TextView)target;
        String expected=source.toString();
        if(expected.equals(header.getTag(PENDING_HEADER_TAG)))return;
        header.setTag(PENDING_HEADER_TAG,expected);
        header.post(()->{
            if(!expected.equals(header.getTag(PENDING_HEADER_TAG)))return;
            header.setTag(PENDING_HEADER_TAG,null);
            if(!header.isAttachedToWindow()||!expected.contentEquals(header.getText()))return;
            PosterHighlight.apply(header);
        });
    }

    static void responseBody(TextView header,PosterHighlightRules.Poster poster) {
        View child=header;
        for(int depth=0;depth<3&&child.getParent() instanceof ViewGroup;depth++) {
            ViewGroup parent=(ViewGroup)child.getParent();
            for(int i=0;i<parent.getChildCount();i++) {
                View view=parent.getChildAt(i);
                if(view==child || !(view instanceof TextView) || view instanceof EditText)continue;
                TextView body=(TextView)view;
                if(body.getText().length()==0)continue;
                paint(body,poster,header.getText(),false);
                return;
            }
            child=parent;
        }
    }

    private static void paint(TextView view,PosterHighlightRules.Poster poster,CharSequence headerText,boolean header) {
        SharedPreferences prefs=FeatureSwitches.prefs(view.getContext());
        int style=prefs.getInt(MaterialYouEditor.STYLE,0);
        int details=prefs.getInt(MaterialYouEditor.DETAILS,0);
        boolean compact=isCompactResponse(view,view.getText());
        int lineChars=prefs.getInt(MaterialYouEditor.LINE_CHARS,0);
        boolean iconRow=header || compact;
        if(compact && poster==null)poster=compactPoster(view);
        if(header && !compact && poster!=null)
            applyHeaderVisibility(view,poster,details&MaterialYouEditor.HEADER_VISIBILITY_MASK);
        int iconStyle=iconRow?MaterialYouEditor.iconStyle(prefs,poster,header?headerText:null):0;
        Bitmap iconBitmap=iconRow?MaterialYouEditor.customIcon(prefs,poster,header?headerText:null):null;
        if(iconBitmap!=null)iconStyle=2;
        String override=prefs.getString(MaterialYouEditor.screenKey("responses"),"");
        RowState state=ROWS.get(view);
        boolean customPalette=!prefs.getString(MaterialYouThemes.PALETTE,"").isEmpty();
        boolean hasAppearance=style!=0||details!=0||lineChars!=0||iconStyle!=0||!override.isEmpty()||customPalette;
        if(poster==null && !iconRow)hasAppearance=false;
        if(!hasAppearance) {
            if(poster!=null&&view.getText() instanceof Spannable)applyDetails((Spannable)view.getText(),poster,0,0);
            if(state!=null) {
                restoreRow(view,state);
                ROWS.remove(view);
            }
            return;
        }
        if(state==null){state=new RowState(view);ROWS.put(view,state);}
        boolean roleChanged=state.body==header;
        state.body=!header;
        int[] colors=colors(view.getContext(),"responses");
        int bg=colors[0],accent=colors[2];
        int iconColor=iconStyle==2&&iconBitmap==null
                ?MaterialYouEditor.personColor(prefs,poster,compact?null:headerText,accent):accent;
        CharSequence raw=view.getText();
        Boolean rowOwn=style==3?nativeRowOwn(view):null;
        boolean own=Boolean.TRUE.equals(rowOwn);
        if(poster!=null&&raw instanceof Spanned) {
            if(raw instanceof Spannable)applyDetails((Spannable)raw,poster,header?details&8:details&7,accent);
        }
        // A compact row is rebound independently of the full header. Prefer
        // the mark captured for this binding over a span copied from a header.
        if((!compact || rowOwn==null) && headerText instanceof Spanned) {
            Own[] spans=((Spanned)headerText).getSpans(0,headerText.length(),Own.class);
            if(spans.length>0)own=spans[0].value;
        }
        boolean themed=!override.isEmpty()||!prefs.getString(MaterialYouThemes.PALETTE,"").isEmpty();
        int textColor=themed?colors[1]:state.textColors.getDefaultColor();
        if(themed&&view.getCurrentTextColor()!=textColor)view.setTextColor(textColor);
        int width=view.getWidth();
        if(width<=0&&view.getParent() instanceof View)width=((View)view.getParent()).getWidth();
        int linePixels=lineChars>0&&!iconRow?Math.round(view.getPaint().measureText("あ")*lineChars):0;
        String badgeNumber=null;
        if(iconStyle==1) {
            Matcher number=NUMBER.matcher(headerText);
            badgeNumber=number.find()?number.group(1):"1";
        }
        boolean hasExpectedIcon=iconStyle==0 || (state.appliedIcon!=null
                && view.getCompoundDrawables()[style==3&&own?2:0]==state.appliedIcon);
        if(!roleChanged&&hasExpectedIcon&&state.iconBitmap==iconBitmap&&state.iconColor==iconColor&&java.util.Objects.equals(state.badgeNumber,badgeNumber)
                &&state.width==width&&state.lineChars==lineChars&&state.linePixels==linePixels&&state.style==style&&state.details==details&&state.icon==iconStyle&&state.backgroundColor==bg&&state.accent==accent&&state.foreground==colors[1]&&state.own==own)return;
        state.badgeNumber=badgeNumber;
        state.iconBitmap=iconBitmap;
        state.iconColor=iconColor;
        state.width=width;state.lineChars=lineChars;state.linePixels=linePixels;state.style=style;state.details=details;state.icon=iconStyle;state.backgroundColor=bg;state.accent=accent;state.foreground=colors[1];state.own=own;
        if(iconRow||roleChanged||state.appliedIcon!=null) {
            if(iconStyle==0) {
                state.appliedIcon=null;
                view.setCompoundDrawablesRelative(state.drawables[0],state.drawables[1],state.drawables[2],state.drawables[3]);
                view.setCompoundDrawablePadding(state.drawablePadding);
            } else {
                Drawable icon;
                if(iconBitmap==null)icon=replyIcon(view.getContext(),iconStyle,iconColor,badgeNumber);
                else {
                    icon=new android.graphics.drawable.BitmapDrawable(view.getResources(),iconBitmap);
                    icon.setBounds(0,0,dp(view,24),dp(view,24));
                }
                state.appliedIcon=icon;
                if(style==3&&own) {
                    view.setCompoundDrawables(state.drawables[0],state.drawables[1],icon,state.drawables[3]);
                } else {
                    view.setCompoundDrawables(icon,state.drawables[1],state.drawables[2],state.drawables[3]);
                }
                view.setCompoundDrawablePadding(dp(view,5));
            }
        }
        GradientDrawable background=new GradientDrawable();
        background.setColor(mix(bg,accent,style==3?(own?.22f:.09f):style==2?.07f:style==1?.09f:0f));
        int radius=dp(view,style==3?18:style==1?12:style==2?4:0);
        if(header)background.setCornerRadii(new float[]{radius,radius,radius,radius,0,0,0,0});
        else {
            int bottomRight=style==3&&own?dp(view,4):radius;
            int bottomLeft=style==3&&!own?dp(view,4):radius;
            background.setCornerRadii(new float[]{0,0,0,0,bottomRight,bottomRight,bottomLeft,bottomLeft});
        }
        int inset=dp(view,style==0?0:style==2?6:12);
        int vertical=dp(view,(details&1)!=0?12:style==0?0:6);
        // Use the actual response pane width. The other pane in tablet/DeX
        // layouts is not part of the space available to the message.
        int offset=width<=0?dp(view,30):Math.min(dp(view,72),Math.max(dp(view,12),width/11));
        int left=inset+(style==3&&own?offset:0);
        int right=inset+(style==3&&!own?offset:0);
        view.setGravity(style==3?(state.gravity & ~Gravity.RELATIVE_HORIZONTAL_GRAVITY_MASK)
                | (own?Gravity.RIGHT:Gravity.LEFT):state.gravity);
        if(style==3) {
            if(header) {
                view.setBackground(state.background);
            } else {
                int small=dp(view,4);
                background.setCornerRadii(new float[]{radius,radius,radius,radius,
                        own?small:radius,own?small:radius,own?radius:small,own?radius:small});
                view.setBackground(new ChatBubble(view,background,own,inset));
            }
        } else {
            view.setBackground(new android.graphics.drawable.InsetDrawable(background,left,header?dp(view,style==0?0:3):0,
                    right,header?0:dp(view,style==0?0:4)));
        }
        int chatPadding=style==3&&!header?dp(view,7):0;
        int paddingLeft=state.left+left+(style==0?0:dp(view,6));
        int paddingRight=state.right+right+(style==0?0:dp(view,6));
        if(linePixels>0 && width>0) {
            int extra=Math.max(0,width-paddingLeft-paddingRight-linePixels);
            if(style==3&&own)paddingLeft+=extra;
            else paddingRight+=extra;
        }
        view.setPadding(paddingLeft,state.top+(header?vertical:0)+chatPadding,
                paddingRight,state.bottom+(header?0:vertical)+chatPadding);
        if(!themed)view.setTextColor(state.textColors);
    }

    private static void restoreRow(TextView view,RowState state){
        view.setBackground(state.background);
        view.setTextColor(state.textColors);
        view.setGravity(state.gravity);
        view.setPadding(state.left,state.top,state.right,state.bottom);
        view.setCompoundDrawablesRelative(state.drawables[0],state.drawables[1],state.drawables[2],state.drawables[3]);
        view.setCompoundDrawablePadding(state.drawablePadding);
        if(view.getText() instanceof Spannable)applyDetails((Spannable)view.getText(),null,0,0);
    }

    private static void applyHeaderVisibility(TextView view,PosterHighlightRules.Poster poster,int mask) {
        if(!(view.getText() instanceof Spanned))return;
        Spanned source=(Spanned)view.getText();
        HeaderVisibility[] previous=source.getSpans(0,source.length(),HeaderVisibility.class);
        if(previous.length==0 && mask==0 || previous.length!=0 && previous[0].mask==mask)return;
        Spannable text=new SpannableString(source);
        for(HeaderVisibility stamp:previous)text.removeSpan(stamp);
        for(HiddenHeader hidden:source.getSpans(0,source.length(),HiddenHeader.class))text.removeSpan(hidden);
        if(mask!=0) {
            String value=source.toString();
            Matcher number=HEADER_PREFIX.matcher(value);
            int start=number.find()?number.end():0;
            Matcher date=HEADER_DATE.matcher(value);
            int dateStart=date.find(start)?date.start():value.length();
            if((mask&MaterialYouEditor.HIDE_NAME)!=0) {
                String name=poster.name;
                int qualifier=name.length();
                for(String suffix:new String[]{poster.slip,poster.trip}) {
                    if(suffix.isEmpty())continue;
                    int at=name.indexOf(suffix);
                    if(at>=0)qualifier=Math.min(qualifier,at);
                }
                name=name.substring(0,qualifier).replaceFirst("[\\s(（◆]+$","");
                Matcher boundary=DISPLAY_NAME_END.matcher(value);
                int end=dateStart;
                if(boundary.find(start))end=Math.min(end,boundary.start());
                if(!hideHeaderToken(text,value,name,start,end)){
                    while(end>start&&Character.isWhitespace(value.charAt(end-1)))end--;
                    if(end>start)hideHeaderRange(text,start,end);
                }
            }
            if((mask&MaterialYouEditor.HIDE_TRIP)!=0) {
                if(!poster.slip.isEmpty()){
                    Matcher qualifierPattern=Pattern.compile("[（(][^）)\\r\\n]*"+Pattern.quote(poster.slip)+"[^）)\\r\\n]*[）)]").matcher(value);
                    if(qualifierPattern.find(start)&&qualifierPattern.end()<=dateStart)
                        hideHeaderRange(text,qualifierPattern.start(),qualifierPattern.end());
                    else hideHeaderToken(text,value,poster.slip,start,dateStart);
                }
                if(!poster.trip.isEmpty()&&!hideHeaderToken(text,value,"◆"+poster.trip,start,dateStart))
                    hideHeaderToken(text,value,poster.trip,start,dateStart);
            }
            if((mask&MaterialYouEditor.HIDE_ID)!=0 && !poster.id.isEmpty()) {
                Matcher id=Pattern.compile("(?:ID[:：])?"+Pattern.quote(poster.id)+"(?:[ \\t]+\\([0-9]+/[0-9]+\\))?").matcher(value);
                if(id.find(dateStart))hideHeaderRange(text,id.start(),id.end());
            }
            if((mask&MaterialYouEditor.HIDE_DATE)!=0 && dateStart<value.length())
                hideHeaderRange(text,dateStart,date.end());
            text.setSpan(new HeaderVisibility(mask),0,text.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        view.setText(text,TextView.BufferType.SPANNABLE);
    }

    private static boolean hideHeaderToken(Spannable text,String value,String token,int start,int end) {
        if(token.isEmpty())return false;
        int index=value.indexOf(token,start);
        if(index<0 || index+token.length()>end)return false;
        hideHeaderRange(text,index,index+token.length());
        return true;
    }

    private static void hideHeaderRange(Spannable text,int start,int end) {
        text.setSpan(new HiddenHeader(),start,end,Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }

    private static void applyDetails(Spannable text,PosterHighlightRules.Poster poster,int mask,int color) {
        Details[] old=text.getSpans(0,text.length(),Details.class);
        if(old.length==0&&mask==0||old.length>0&&old[0].mask==mask&&old[0].color==color)return;
        for(Details span:old)text.removeSpan(span);
        for(DetailColor span:text.getSpans(0,text.length(),DetailColor.class))text.removeSpan(span);
        for(DetailBold span:text.getSpans(0,text.length(),DetailBold.class))text.removeSpan(span);
        if((mask&2)!=0) {
            Matcher m=QUOTE.matcher(text);while(m.find())text.setSpan(new DetailBold(),m.start(),m.end(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        if((mask&4)!=0) {
            Matcher m=LINK.matcher(text);while(m.find())text.setSpan(new DetailColor(color),m.start(),m.end(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        if((mask&8)!=0) {
            String first=text.toString();
            int end=first.indexOf('\n');
            if(end<0)end=Math.min(first.length(),256);
            for(String identity:new String[]{poster.id,poster.slip,poster.trip}) {
                if(identity.isEmpty())continue;
                int pos=first.indexOf(identity);
                if(pos>=0&&pos+identity.length()<=end)
                    text.setSpan(new DetailBold(),pos,pos+identity.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        if(mask!=0&&text.length()>0)text.setSpan(new Details(mask,color),0,text.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }

    static String screen(Context context) {
        String name=context.getClass().getSimpleName();
        if(name.contains("ResEdit"))return "posting";
        if(name.contains("Setting")||name.contains("Preference"))return "settings";
        if(name.contains("Image")||name.contains("Video")||name.contains("MediaViewer"))return "viewer";
        if(name.contains("ResList"))return "responses";
        if(name.contains("ThreadList")||name.contains("BoardActivity"))return "threads";
        if(name.contains("Home")||name.contains("MainActivity"))return "home";
        return "";
    }

    static int[] screenPalette(Context context) {
        if(!MaterialYouThemes.enabled())return null;
        String screen=screen(context);
        if(screen.isEmpty()||FeatureSwitches.prefs(context).getString(MaterialYouEditor.screenKey(screen),"").isEmpty())return null;
        int[] palette=colors(context,screen);
        return new int[]{palette[0],palette[1],palette[2],palette[0],palette[2],palette[0],palette[0]};
    }

    static void window(Activity activity) {
        int[] palette=screenPalette(activity);
        if(palette==null)return;
        Window window=activity.getWindow();
        window.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(palette[0]));
        window.setStatusBarColor(palette[0]);
        window.setNavigationBarColor(palette[0]);
    }

    private static final int[] POST_TOOLBARS={0x7f0a00c3,0x7f090087,0x7f0900a9};
    private static final String POST_TOOLS="haiagaru.material.postTools";

    private static void addPostTools(View root,EditText editor) {
        View anchor=editor;
        while(anchor.getParent() instanceof ViewGroup) {
            ViewGroup host=(ViewGroup)anchor.getParent();
            if(host instanceof LinearLayout && ((LinearLayout)host).getOrientation()==LinearLayout.VERTICAL) {
                Button tools=new Button(root.getContext());
                tools.setText("＋");
                tools.setContentDescription("書き込みツール");
                tools.setTag(POST_TOOLS);
                tools.setOnClickListener(view->showPostTools(root,editor,view));
                host.addView(tools,host.indexOfChild(anchor),new LinearLayout.LayoutParams(dp(root,52),dp(root,48)));
                return;
            }
            if(anchor==root)return;
            anchor=host;
        }
    }

    private static void showPostTools(View root,EditText editor,View source) {
        Activity activity=NativeToolTabs.activity(root.getContext());
        if(activity==null)return;
        PopupMenu popup=new PopupMenu(activity,source);
        View toolbar=null;
        for(int id:POST_TOOLBARS) {
            toolbar=activity.findViewById(id);
            if(toolbar!=null)break;
        }
        addToolItems(popup.getMenu(),toolbar);
        addNativeTools(popup.getMenu(),toolbar,root,activity);
        popup.getMenu().add("記号を挿入").setOnMenuItemClickListener(item->{
            String[] choices={"：","；","／","＠","＃","→","…","≠","※","★","♪"};
            new HaiagaruDialog.Builder(activity).setTitle("記号を挿入").setItems(choices,(dialog,index)->{
                int start=Math.max(0,editor.getSelectionStart()),end=Math.max(0,editor.getSelectionEnd());
                editor.getText().replace(Math.min(start,end),Math.max(start,end),choices[index]);
            }).setNegativeButton("戻る",null).show();
            return true;
        });
        popup.show();
    }

    private static final WeakHashMap<View,Object> POST_TOOLBAR_MODELS=new WeakHashMap<>();

    static void rememberPostToolbar(View toolbar,Object model) {
        if(MaterialYouThemes.enabled() && toolbar!=null && model!=null &&
                FeatureSwitches.prefs(toolbar.getContext()).getInt(MaterialYouEditor.COMPOSER,0)==2)
            POST_TOOLBAR_MODELS.put(toolbar,model);
    }

    private static void addNativeTools(Menu menu,View toolbar,View root,Activity activity) {
        Object model=POST_TOOLBAR_MODELS.get(toolbar);
        if(model==null)return;
        Object fragment=root.getTag(0x48690f13);
        if(!(fragment instanceof java.lang.ref.WeakReference))return;
        Object owner=((java.lang.ref.WeakReference<?>)fragment).get();
        if(owner==null)return;
        try {
            boolean legacy=model instanceof java.util.List;
            boolean middle=toolbar.getId()==0x7f090087;
            java.util.List<?> items=legacy?(java.util.List<?>)model:(java.util.List<?>)NativeFields.find(model.getClass(),middle?"b":"a").get(model);
            String methodName=legacy?"d":middle?"e":"b";
            java.lang.reflect.Method command=owner.getClass().getDeclaredMethod(methodName,int.class,Object.class);
            command.setAccessible(true);
            for(Object item:items) {
                int action=NativeFields.find(item.getClass(),middle?"b":"c").getInt(item);
                boolean visible=NativeFields.find(item.getClass(),legacy?"g":middle?"c":"b").getBoolean(item);
                if(!visible)continue;
                Object spec=item;
                if(!legacy)for(java.lang.reflect.Field f:item.getClass().getDeclaredFields()) {
                    if(f.getType().getName().endsWith(".ToolbarButtonSpec")){f.setAccessible(true);spec=f.get(item);break;}
                }
                String label=action==7?"その他の操作":action==18?"画像をアップロード":"";
                if(label.isEmpty()) {
                    for(String field:legacy?new String[]{"b","e"}:new String[]{"d","b","c"}) {
                        try {
                            int id=NativeFields.find(spec.getClass(),field).getInt(spec);
                            if(id!=0 && "string".equals(activity.getResources().getResourceTypeName(id))) {label=activity.getString(id);break;}
                        }catch(Exception ignored){}
                    }
                }
                boolean duplicate=false;
                for(int i=0;i<menu.size();i++)if(label.contentEquals(menu.getItem(i).getTitle())){duplicate=true;break;}
                if(duplicate||label.isEmpty()||label.contains("書き込")||label.contains("投稿する")||label.equals("送信")||label.contains("閉じ"))continue;
                menu.add(label).setOnMenuItemClickListener(clicked->{
                    try{return Boolean.TRUE.equals(command.invoke(owner,action,toolbar));}
                    catch(Exception unavailable){android.util.Log.w("Haiagaru","Material You posting tool unavailable",unavailable);return false;}
                });
            }
        }catch(Exception error){android.util.Log.w("Haiagaru","Material You posting toolbar unavailable",error);}
    }

    private static void addToolItems(Menu menu,View view) {
        if(view==null||view.getVisibility()!=View.VISIBLE)return;
        CharSequence label=view.getContentDescription();
        if((label==null||label.length()==0)&&view instanceof TextView)label=((TextView)view).getText();
        if(view.isClickable()&&view.isEnabled()&&label!=null&&label.length()>0) {
            String name=label.toString();
            if(!name.contains("書き込")&&!name.contains("投稿する")&&!name.equals("送信")&&!name.contains("閉じ")) {
                menu.add(label).setOnMenuItemClickListener(item->view.performClick());
            }
            return;
        }
        if(view instanceof ViewGroup) {
            ViewGroup group=(ViewGroup)view;
            for(int i=0;i<group.getChildCount();i++)addToolItems(menu,group.getChildAt(i));
        }
    }

    static void posting(Object fragment,View root, EditText editor, boolean newThread) {
        if(!MaterialYouThemes.enabled())return;
        SharedPreferences prefs=FeatureSwitches.prefs(root.getContext());
        int style=prefs.getInt(MaterialYouEditor.COMPOSER,0);
        String override=prefs.getString(MaterialYouEditor.screenKey("posting"),"");
        if(style==0&&override.isEmpty())return;
        int[] colors=colors(root.getContext(),"posting");
        GradientDrawable background=new GradientDrawable();
        background.setColor(mix(colors[0],colors[2],.09f));
        background.setStroke(dp(root,1),colors[2]);
        background.setCornerRadius(dp(root,style==2?24:12));
        editor.setBackground(background);
        editor.setTextColor(colors[1]);
        int padding=dp(root,12);
        editor.setPadding(padding,padding,padding,padding);
        if(style==2&&!newThread){
            editor.setMinLines(2);
            Activity activity=NativeToolTabs.activity(root.getContext());
            if(activity!=null && activity.getClass().getName().endsWith("ResEditActivity$Dialog")) {
                root.post(() -> {
                    View child=root;
                    while(child.getParent() instanceof ViewGroup) {
                        ViewGroup parent=(ViewGroup)child.getParent();
                        if(parent.getChildCount()==1 && parent.getHeight()>0 &&
                                parent.getHeight()>child.getHeight() + dp(root,40)) {
                            ViewGroup.LayoutParams params=child.getLayoutParams();
                            if(params instanceof FrameLayout.LayoutParams) {
                                FrameLayout.LayoutParams frame=(FrameLayout.LayoutParams)params;
                                frame.gravity=Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL;
                                child.setLayoutParams(frame);
                                break;
                            }
                        }
                        child=parent;
                    }
                });
            }
        }
    }
}
