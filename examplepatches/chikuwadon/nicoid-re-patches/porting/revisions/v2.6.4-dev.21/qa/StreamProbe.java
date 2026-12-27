import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.*;
import java.nio.file.*;
import java.util.*;
public class StreamProbe {
  static int checks;
  static void ok(boolean b){checks++;if(!b)throw new AssertionError("case "+checks);}
  static final class Tracked extends FilterInputStream {
    int closed;Throwable fail;
    Tracked(Path file) throws IOException{super(Files.newInputStream(file));}
    @Override public void close() throws IOException {
      closed++;super.close();
      if(fail instanceof IOException)throw (IOException)fail;
      if(fail instanceof Error)throw (Error)fail;
    }
    void cleanup() throws IOException {in.close();}
  }
  public static void main(String[] args)throws Exception{
    boolean fixed="after".equals(args[0]); Path p=Files.createTempFile("thumb-",".tmp");
    PrintStream err=System.err;
    try{
      System.setErr(new PrintStream(OutputStream.nullOutputStream()));
      for(int i=0;i<6;i++)for(int j=0;j<3;j++){
        Tracked stream=new Tracked(p);Bitmap b=new Bitmap();BitmapFactory.output=i==1?null:b;
        Throwable ex=i==2?new RuntimeException("decoder"):i>=3?new AssertionError("decoder"):null;
        BitmapFactory.error=ex;stream.fail=j==1?new IOException("close"):j==2?(i==5?ex:new AssertionError("close")):null;
        Bitmap got=null;Throwable thrown=null;
        try {got=LocalDecode.read(stream);}catch(Throwable e){thrown=e;}
        ok(stream.closed==(fixed?1:0));
        if(ex instanceof Error)ok(thrown==ex); else if(fixed&&ex==null&&stream.fail instanceof Error)ok(thrown==stream.fail);else ok(thrown==null);
        if(ex==null&&thrown==null)ok(got==BitmapFactory.output);
        if(ex!=null)ok(ex.getSuppressed().length==((fixed&&stream.fail!=null&&stream.fail!=ex)?1:0));
        stream.cleanup();
      }
      List<Tracked> many=new ArrayList<>();int openBeforeCleanup=0;
      BitmapFactory.output=new Bitmap();BitmapFactory.error=null;
      try{for(int i=0;i<256;i++){Tracked t=new Tracked(p);many.add(t);ok(LocalDecode.read(t)==BitmapFactory.output);if(t.closed==0)openBeforeCleanup++;}}
      finally{for(Tracked t:many)t.cleanup();}
      ok(openBeforeCleanup==(fixed?0:256));
      System.out.println("PASS projected real disk-decode blocks: "+args[0]+" checks="+checks+" unclosed after 256 reads="+openBeforeCleanup);
    } finally{System.setErr(err);Files.delete(p);}
  }
}
