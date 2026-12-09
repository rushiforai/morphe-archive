package app.belanje.qr;
import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.net.Uri;
import java.io.*;
import java.lang.reflect.*;
public class SmokeActivity extends Activity {
  private void check(boolean value,String message) {if(!value)throw new AssertionError(message);}
  private File active() throws Exception {Method m=ReminderQr.class.getDeclaredMethod("qrFile",android.content.Context.class);m.setAccessible(true);return (File)m.invoke(null,this);}
  private void put(File input) throws Exception {Method m=ReminderQr.class.getDeclaredMethod("importImage",android.content.Context.class,Uri.class);m.setAccessible(true);m.invoke(null,this,Uri.fromFile(input));}
  private File image(String name,int color)throws Exception {File f=new File(getCacheDir(),name);Bitmap b=Bitmap.createBitmap(32,32,Bitmap.Config.ARGB_8888);b.eraseColor(color);try(FileOutputStream out=new FileOutputStream(f)){b.compress(Bitmap.CompressFormat.PNG,100,out);}b.recycle();return f;}
  public void onCreate(Bundle state){super.onCreate(state);new Thread(()->{try{
    getSharedPreferences("belanje_reminder_qr_patch",0).edit().clear().commit();
    File legacy=new File(getNoBackupFilesDir(),"belanje-reminder-qr.png");
    try(FileInputStream in=new FileInputStream(image("legacy.png",Color.RED));FileOutputStream out=new FileOutputStream(legacy)){byte[] data=new byte[4096];int n;while((n=in.read(data))!=-1)out.write(data,0,n);}
    check(active().equals(legacy),"legacy image is not readable");
    put(image("first.png",Color.GREEN));File first=active();
    check(!first.equals(legacy)&&first.isFile()&&!legacy.exists(),"legacy migration failed");
    put(image("second.png",Color.BLUE));File second=active();
    check(!second.equals(first)&&second.isFile()&&!first.exists(),"replacement reused URI or retained old file");
    Bitmap actual=BitmapFactory.decodeFile(second.toString());check(actual.getPixel(0,0)==Color.BLUE,"replacement pixels are incorrect");actual.recycle();
    File bad=new File(getCacheDir(),"bad.png");try(FileOutputStream out=new FileOutputStream(bad)){out.write(new byte[]{1,2,3});}
    boolean failed=false;try{put(bad);}catch(InvocationTargetException expected){failed=true;}
    check(failed&&active().equals(second)&&second.isFile(),"failed upload replaced saved image");
    check(second.delete()&&!active().isFile(),"removed image reappeared");
    put(image("third.png",Color.RED));check(active().isFile()&&!active().equals(second),"upload after removal failed");
    android.util.Log.i("NityQrSmoke","PASS: legacy migration, unique URI, replacement pixels, old file cleanup, invalid-image preservation, removal and reupload");
  }catch(Throwable e){android.util.Log.e("NityQrSmoke","FAIL",e);}finally{finish();}},"Smoke").start();}
}
