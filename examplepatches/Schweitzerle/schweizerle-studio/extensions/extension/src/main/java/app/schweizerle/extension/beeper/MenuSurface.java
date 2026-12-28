package app.schweizerle.extension.beeper;

import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

import static app.schweizerle.extension.beeper.RowGlass.blend;

/** Only the two native containers tagged by the preference and dropdown hooks. */
public final class MenuSurface {
    public static final String LIST = "list", ORIGINAL = "original", SILK = "silk", CARDS = "cards",
            OPAL = "opal", ASTRAL = "astral";
    private static final int FAMILY = 0xF, TILE = 2, POPUP = 3;
    private static final Paint BRUSH = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private static final RectF BOX = new RectF();
    private static String tileStyle, popupStyle;
    private static float tint;
    private static String list;

    private MenuSurface() {}

    static void reset() { tileStyle = popupStyle = null; }

    private static void load() {
        if (tileStyle != null) return;
        SharedPreferences p = PatchSettings.preferences();
        if (p == null) return;
        list = p.getString(PatchSettings.KEY_LIST_STYLE,PatchSettings.DEFAULT_LIST_STYLE);
        tileStyle = p.getString(PatchSettings.KEY_TILES,LIST);
        popupStyle = p.getString(PatchSettings.KEY_POPUP,OPAL);
        tint = p.getFloat(PatchSettings.KEY_MENU_TINT,PatchSettings.DEFAULT_MENU_TINT);
    }

    public static long tile(long original) {
        load();
        return tileStyle == null || ORIGINAL.equals(tileStyle) ? original : SchemeColors.fromArgb(RowGlass.tag(FAMILY) | TILE);
    }

    public static long cover(long original) {
        load();
        return popupStyle == null || ORIGINAL.equals(popupStyle) ? original : 0L;
    }

    public static long popup(long original) {
        load();
        return popupStyle == null || ORIGINAL.equals(popupStyle) ? original : SchemeColors.fromArgb(RowGlass.tag(FAMILY) | POPUP);
    }

    static boolean draw(Canvas c, Path shape, float l, float t, float r, float b, float radius, Paint paint) {
        int tag = RowGlass.tagged(paint, FAMILY);
        if (tag != TILE && tag != POPUP) return false;
        if (shape != null) shape.computeBounds(BOX,true);
        else BOX.set(l,t,r,b);
        if (BOX.isEmpty()) return true;
        load();
        c.save();
        if (shape != null) c.clipPath(shape);
        float dp = Resources.getSystem().getDisplayMetrics().density;
        if (tag==TILE && LIST.equals(tileStyle)) {
            listTile(c,BOX,dp,radius,list,tint,SchemeColors.baseColor(),SchemeColors.primaryColor());
            c.restore();
            return true;
        }
        render(c,BOX,dp,radius,
                tag == POPUP,tag == POPUP ? popupStyle : tileStyle,tint,
                SchemeColors.baseColor(),SchemeColors.primaryColor());
        c.restore();
        return true;
    }

    /** Mirror the selected row treatment at the native icon position. No contact data in Settings. */
    public static void listTile(Canvas c, RectF box, float dp, float radius, String style,
                                float amount, int base, int accent) {
        if (RowGlass.LIST_OFF.equals(style) || box.width()<180*dp || box.height()<44*dp) {
            render(c,box,dp,radius,false,ORIGINAL,amount,base,accent);
            return;
        }
        if (RowGlass.LIST_SHEET.equals(style) || RowGlass.LIST_PLAIN.equals(style)) {
            render(c,box,dp,radius,false,LIST,amount,base,accent);
            return;
        }
        c.save();
        c.translate(box.left,box.top);
        float w=box.width(), h=box.height();
        if (radius>0) {
            Path outline=new Path();
            outline.addRoundRect(0,0,w,h,radius,radius,Path.Direction.CW);
            c.clipPath(outline);
        }
        if (Resources.getSystem().getConfiguration().getLayoutDirection()==1) c.scale(-1,1,w*.5f,h*.5f);
        boolean dark=Color.luminance(base)<.42;
        int ground=blend(base,dark ? Color.WHITE : Color.BLACK,.034f);
        BRUSH.setShader(null);
        BRUSH.setStyle(Paint.Style.FILL);
        BRUSH.setColor(ground);
        c.drawRect(0,0,w,h,BRUSH);
        int echo=blend(accent,dark ? 0xffa0caff : 0xff405697,.46f);
        new InboxSurface(style,accent,echo,amount*.69f,1,true,w,h,dp,ground,accent,true)
                .draw(c,0,0);
        c.restore();
    }

    /** Preview uses the same paint in logical dp. Compose retains its own shape and ripple. */
    public static void render(Canvas c, RectF box, float dp, float radius, boolean popup,
                              String style, float amount, int base, int accent) {
        c.save();
        c.translate(box.left,box.top);
        c.scale(dp,dp);
        MenuMaterial material=new MenuMaterial(c,box.width()/dp,box.height()/dp,radius/dp,amount,base,accent);
        if (ORIGINAL.equals(style)) material.original();
        else if (ASTRAL.equals(style)) material.astral();
        else if (popup) material.opal();
        else if (CARDS.equals(style)) material.cards();
        else if (SILK.equals(style)) material.silk();
        else material.glass();
        c.restore();
    }
}
