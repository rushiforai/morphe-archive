package dev.rikunode.futatabi.imageng;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import java.lang.reflect.*;
import java.io.*;
import java.security.MessageDigest;
import java.util.Arrays;
public final class NgIconOfflineGate {
 public static void main(String[] args)throws Exception{
  Class<?> cls=Class.forName("dev.rikunode.futatabi.imageng.ImageNgInlineRows$MenuIcon");
  Constructor<?> ctor=cls.getDeclaredConstructor(boolean.class,int.class);ctor.setAccessible(true);
  int[][] masks=new int[2][];int n=0;
  for(int color:new int[]{0xffeeeeee,0xff202124})for(boolean manage:new boolean[]{false,true}){
   Drawable d=(Drawable)ctor.newInstance(manage,color);d.setBounds(0,0,72,72);
   Bitmap b=Bitmap.createBitmap(72,72,Bitmap.Config.ARGB_8888);d.draw(new Canvas(b));
   int[] pixels=new int[5184];b.getPixels(pixels,0,72,0,0,72,72);int ink=0;
   for(int v:pixels)if((v>>>24)>0){ink++;if((v>>>24)==255&&v!=color)throw new AssertionError("color");}
   if(ink<300||ink>4500)throw new AssertionError("ink bounds");
   if(n<2)masks[n]=pixels;n++;b.recycle();
  }
  if(Arrays.equals(masks[0],masks[1]))throw new AssertionError("icons identical");
  System.out.println("ICON_RENDER_PASS 4 light/dark glyph cases");
  ImageNgCacheLookupGate.main(new String[]{args[0]});
  File root=new File(args[0]);if(!root.mkdir())throw new AssertionError("fresh root");
  File f=new File(root,"local.png");
  try{
   Bitmap b=Bitmap.createBitmap(64,48,Bitmap.Config.ARGB_8888);
   for(int y=0;y<48;y++)for(int x=0;x<64;x++)b.setPixel(x,y,0xff000000|(((x*7+y*3)&255)*0x010101));
   ByteArrayOutputStream raw=new ByteArrayOutputStream();b.compress(Bitmap.CompressFormat.PNG,100,raw);b.recycle();
   byte[] original=raw.toByteArray();try(FileOutputStream out=new FileOutputStream(f)){out.write(original);}
   ImageNgFeatures features=ImageNgDecoder.extract(original,ImageNgFeatures.Kind.THUMBNAIL);
   byte[] read=new byte[(int)f.length()];try(DataInputStream in=new DataInputStream(new FileInputStream(f))){in.readFully(read);}
   if(!features.sha256.equals(ImageNgDecoder.extract(read,ImageNgFeatures.Kind.THUMBNAIL).sha256))throw new AssertionError("hash");
   Bitmap preview=BitmapFactory.decodeByteArray(read,0,read.length);if(preview==null||preview.getWidth()!=64||preview.getHeight()!=48)throw new AssertionError("decode");
   preview.recycle();if(!f.delete()||f.exists())throw new AssertionError("cache miss");
   if(!features.sha256.equals(ImageNgDecoder.extract(original,ImageNgFeatures.Kind.THUMBNAIL).sha256))throw new AssertionError("rule survives");
   System.out.println("CACHE_ONLY_ROUNDTRIP_PASS existing local bytes, SHA256, decode, eviction/miss");
  }finally{f.delete();root.delete();}
 }
}