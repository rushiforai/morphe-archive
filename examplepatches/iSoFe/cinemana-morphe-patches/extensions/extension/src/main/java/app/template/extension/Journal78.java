package app.template.extension;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.regex.Pattern;

/** Bounded local journal. Disk methods run on one background executor only. */
final class Journal78 {
    static final int LIMIT=256*1024, QUEUE=128;
    private final ArrayDeque<String> pending=new ArrayDeque<>();
    private final File current, previous;
    private int dropped;
    Journal78(File dir) {
        current=new File(dir,"morphe-diagnostics78.log");
        previous=new File(dir,"morphe-diagnostics78.previous.log");
    }
    private static final Pattern URL=Pattern.compile("(?i)(?:https?://|content://|file://)[^\\s]+");
    private static final Pattern SECRET=Pattern.compile("(?i)(authorization|bearer|api[_ -]?key|access[_ -]?token|refresh[_ -]?token|push[_ -]?token|password|cookie|secret|token|session[_ -]?id)\\s*[:= ]\\s*(?:bearer\\s+)?[^\\s,;]+");
    private static final Pattern OPAQUE=Pattern.compile("[A-Za-z0-9_+/=.-]{40,}");
    private static final Pattern EMAIL=Pattern.compile("[\\w.+-]+@[\\w.-]+\\.[A-Za-z]{2,}");
    private static final Pattern UUID=Pattern.compile("(?i)\\b[0-9a-f]{8}(?:-[0-9a-f]{4}){3}-[0-9a-f]{12}\\b");
    private static final Pattern ERROR=Pattern.compile("((?:[\\w.$]+)?(?:Exception|Error|Throwable)):[^\\r\\n]*");
    static String clean(String raw) {
        if(raw==null)return "";
        String s=raw.length()>2000?raw.substring(0,2000):raw;
        s=URL.matcher(s).replaceAll("[url]");
        s=SECRET.matcher(s).replaceAll("$1=[redacted]");
        s=EMAIL.matcher(s).replaceAll("[email]");
        s=UUID.matcher(s).replaceAll("[id]");
        s=OPAQUE.matcher(s).replaceAll("[opaque]");
        s=ERROR.matcher(s).replaceAll("$1: [detail omitted]");
        s=s.replaceAll("[\\r\\n\\t\\p{Cntrl}]"," ");
        return s.length()>480?s.substring(0,480):s;
    }
    synchronized boolean hasPending(){return !pending.isEmpty()||dropped!=0;}
    synchronized void add(String event) {
        if(pending.size()>=QUEUE){pending.removeFirst();dropped++;}
        pending.addLast(event);
    }
    // Never hold the queue lock during IO. A failed batch is requeued up to the cap.
    void flush() throws IOException {
        ArrayDeque<String> batch;int lost;
        synchronized(this){
            if(pending.isEmpty()&&dropped==0)return;
            batch=new ArrayDeque<>(pending);pending.clear();lost=dropped;dropped=0;
        }
        try {
            StringBuilder s=new StringBuilder();
            if(lost>0)s.append("Dropped journal events: ").append(lost).append('\n');
            for(String e:batch)s.append(e).append('\n');
            byte[] bytes=s.toString().getBytes(StandardCharsets.UTF_8);
            // UTF-8 can exceed the character bound. Discard oldest bytes by whole line.
            while(bytes.length>LIMIT && !batch.isEmpty()){
                batch.removeFirst();lost++;
                s.setLength(0);s.append("Dropped journal events: ").append(lost).append('\n');
                for(String e:batch)s.append(e).append('\n');
                bytes=s.toString().getBytes(StandardCharsets.UTF_8);
            }
            if(current.length()+bytes.length>LIMIT){
                if(previous.exists()&&!previous.delete())throw new IOException("rotation delete");
                if(current.exists()&&!current.renameTo(previous))throw new IOException("rotation rename");
            }
            try(FileOutputStream out=new FileOutputStream(current,true)){out.write(bytes);out.flush();}
        }catch(IOException failure){
            synchronized(this){
                dropped+=lost;
                while(!batch.isEmpty()){if(pending.size()>=QUEUE){dropped+=batch.size();break;}pending.addFirst(batch.removeLast());}
            }
            throw failure;
        }
    }
    String history() throws IOException {
        return read(previous)+read(current);
    }
    private static String read(File file)throws IOException{
        if(!file.isFile())return "";
        // Read at most LIMIT bytes even if a prior version left an oversized file.
        try(RandomAccessFile in=new RandomAccessFile(file,"r")){
            int n=(int)Math.min(in.length(),LIMIT);byte[] b=new byte[n];
            in.seek(in.length()-n);in.readFully(b);return new String(b,StandardCharsets.UTF_8);
        }
    }
}
