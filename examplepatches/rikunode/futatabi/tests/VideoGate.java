import java.io.File;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import dev.rikunode.futatabi.video.VideoTranscoder;
public class VideoGate { public static void main(String[] args) throws Exception { File out=new File(args[1]); VideoTranscoder.compress(new File(args[0]),out,3072000); System.out.println("OUTPUT_SIZE="+out.length()); MediaExtractor x=new MediaExtractor(); try {x.setDataSource(out.getAbsolutePath()); for(int i=0;i<x.getTrackCount();i++){MediaFormat f=x.getTrackFormat(i); System.out.println("MIME="+f.getString(MediaFormat.KEY_MIME)+" DURATION_US="+f.getLong(MediaFormat.KEY_DURATION)+(f.containsKey(MediaFormat.KEY_WIDTH)?" WIDTH="+f.getInteger(MediaFormat.KEY_WIDTH)+" HEIGHT="+f.getInteger(MediaFormat.KEY_HEIGHT):""));}}finally{x.release();} } }
