package widgetify.extension;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Small versioned record; no page text, widget identity or credentials. */
final class AppearanceOptions {
    static final int MAGIC = 0x57415031;
    static final int NATIVE = 0, SHORT = 1, LABEL = 2, HIDDEN = 3;
    static final int LEFT = 0, CENTER = 1, RIGHT = 2;
    static final int SOLID = 0, GLASS = 1, CLEAR = 2;
    private static final Pattern CLOCK = Pattern.compile("(?<![0-9])(?:[01]?[0-9]|2[0-3]):[0-5][0-9](?:\\s?(?:AM|PM))?(?![0-9])", Pattern.CASE_INSENSITIVE);
    final boolean enabled, border;
    final int mode, alignment, background, size, radius;
    AppearanceOptions(boolean enabled,int mode,int alignment,int background,int size,int radius,boolean border) {
        if(mode<0||mode>3||alignment<0||alignment>2||background<0||background>2||size<8||size>18||radius< -1||radius>28||(radius>=0&&radius%4!=0))throw new IllegalArgumentException("appearance option");
        this.enabled=enabled;this.mode=mode;this.alignment=alignment;this.background=background;this.size=size;this.radius=radius;this.border=border;
    }
    static AppearanceOptions defaults(){return new AppearanceOptions(false,NATIVE,RIGHT,GLASS,11,-1,false);}
    static AppearanceOptions read(DataInputStream in)throws IOException{
        if(in.readInt()!=MAGIC)throw new IOException("version");
        try{
            AppearanceOptions x=new AppearanceOptions(in.readBoolean(),in.readUnsignedByte(),in.readUnsignedByte(),in.readUnsignedByte(),in.readUnsignedByte(),in.readByte(),in.readBoolean());
            if(in.read()!=-1)throw new IOException("trailing data");return x;
        }catch(IllegalArgumentException ex){throw new IOException("invalid appearance",ex);}
    }
    void write(DataOutputStream out)throws IOException{
        out.writeInt(MAGIC);out.writeBoolean(enabled);out.writeByte(mode);out.writeByte(alignment);out.writeByte(background);out.writeByte(size);out.writeByte(radius);out.writeBoolean(border);out.flush();
    }
    // Portable appearance-only preset. No source content, URLs or device-local IDs.
    String portable(){return "WAP1:"+(enabled?1:0)+","+mode+","+alignment+","+background+","+size+","+radius+","+(border?1:0);}
    static AppearanceOptions fromPortable(String text){
        if(text==null||text.length()>80)throw new IllegalArgumentException("Invalid appearance preset");
        String value=text.trim();
        if(!value.matches("WAP1:[01],[0-3],[0-2],[0-2],(?:[89]|1[0-8]),(?:-1|0|4|8|12|16|20|24|28),[01]"))throw new IllegalArgumentException("Invalid or unsupported appearance preset");
        String[] p=value.substring(5).split(",",-1);
        return new AppearanceOptions(p[0].equals("1"),Integer.parseInt(p[1]),Integer.parseInt(p[2]),Integer.parseInt(p[3]),Integer.parseInt(p[4]),Integer.parseInt(p[5]),p[6].equals("1"));
    }
    String subtitle(String nativeText){
        if(nativeText==null||nativeText.isEmpty()||mode==HIDDEN)return null;
        if(mode==NATIVE)return nativeText;
        Matcher m=CLOCK.matcher(nativeText);
        // Leave non-clock native status messages intact, e.g. Updating or Error.
        // A date with a clock is accepted only if the entire input looks temporal.
        if(!nativeText.matches("(?i)[0-9\\s:.,/\\-APM]+")||!m.find())return nativeText;
        String time=m.group();
        return mode==LABEL?"Last update: "+time:time;
    }
    int backgroundColor(){return background==SOLID?0xff151219:background==GLASS?0xaa201c27:0x00000000;}
    int borderRadius(){return radius<0?12:radius;}
}
