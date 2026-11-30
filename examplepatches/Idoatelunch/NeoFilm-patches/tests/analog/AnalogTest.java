package dev.filmcraft.extension.neofilm;

import android.content.Context;
import android.graphics.Bitmap;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Arrays;
import javax.imageio.ImageIO;

public class AnalogTest {
    static final int W=400,H=260;
    static final Context ctx=new Context();
    static Bitmap render() {
        Bitmap image=new Bitmap(W,H,0,true,true,Bitmap.Config.ARGB_8888);
        for(int y=0;y<H;y++) for(int x=0;x<W;x++) {
            double ridge=115+22*Math.sin(x/67.0)+9*Math.cos(x/23.0);
            int rgb = y<ridge ? new Color(88+y/2,142+y/3,185+y/4).getRGB()
                : new Color(52+y/4,81+y/5,46+y/6).getRGB();
            if(Math.hypot(x-278,y-57)<25) rgb=0xffffd796;
            image.pixels[y*W+x]=rgb;
        }
        AnalogImperfectionsEngine.apply(image,123456L,42);
        return image;
    }
    public static void main(String[] args) throws Exception {
        NeoFilmPrefs.reloadCache(new Context());
        assert NeoFilmPrefs.getAnalogIntensity() == 50;
        NeoFilmPrefs.get(ctx).edit().putInt("fc_analog_intensity",68).apply();
        NeoFilmPrefs.reloadCache(ctx);
        assert NeoFilmPrefs.profile==NeoFilmPrefs.AgingProfile.SUBTLE && NeoFilmPrefs.getAnalogIntensity()==68;
        NeoFilmPrefs.setAnalogIntensity(ctx, 35);
        NeoFilmPrefs.reloadCache(ctx);
        assert NeoFilmPrefs.getAnalogIntensity() == 35;
        NeoFilmPrefs.resetFilmCraftSettings(ctx);
        assert NeoFilmPrefs.getAnalogIntensity() == 50;
        assert NeoFilmPrefs.profile==NeoFilmPrefs.AgingProfile.AUTHENTIC;
        NeoFilmPrefs.setAnalogEnabled(ctx,true);
        NeoFilmPrefs.setAnalogRandomizeEveryRender(ctx,false);
        NeoFilmPrefs.setAnalogIntensity(ctx,0);
        Bitmap before=render();
        NeoFilmPrefs.setAnalogIntensity(ctx,100);
        BufferedImage sheet=new BufferedImage(W*2,(H+32)*4,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=sheet.createGraphics();
        String[] labels={"Original","Subtle","Authentic","Expired film","Color drift","Organic dust","Edge patina","Optical vignette"};
        int previous=0;
        for(int i=0;i<labels.length;i++) {
            NeoFilmPrefs.setProfile(ctx,i>=4 ? NeoFilmPrefs.AgingProfile.EXPIRED : NeoFilmPrefs.AgingProfile.values()[Math.max(0,i-1)]);
            for(var effect:NeoFilmPrefs.AgingEffect.values()) effect.set(ctx,i<4 || effect.ordinal()==i-4 ? 100 : 0);
            Bitmap image=i==0 ? before : render();
            int hash=Arrays.hashCode(image.pixels);
            assert i==0 || (hash!=previous && !Arrays.equals(image.pixels,before.pixels));
            assert i==0 || Arrays.equals(image.pixels,render().pixels);
            previous=hash;
            int x=(i%2)*W,y=(i/2)*(H+32);
            sheet.setRGB(x,y,W,H,image.pixels,0,W);
            g.setColor(Color.WHITE); g.setFont(new Font("SansSerif",Font.PLAIN,16));
            g.drawString(labels[i],x+8,y+H+22);
        }
        for(var effect:NeoFilmPrefs.AgingEffect.values()) effect.set(ctx,0);
        NeoFilmPrefs.reloadCache(ctx);
        assert NeoFilmPrefs.profile==NeoFilmPrefs.AgingProfile.EXPIRED;
        assert Arrays.equals(render().pixels,before.pixels);
        g.dispose();
        if(args.length>0) ImageIO.write(sheet,"png",new File(args[0]));
        System.out.println("Analog profiles, migration, determinism and zero-strength checks passed.");
    }
}
