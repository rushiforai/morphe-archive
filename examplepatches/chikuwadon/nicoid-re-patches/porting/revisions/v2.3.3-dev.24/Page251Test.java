package e.e.a;
import java.io.*;
import java.net.URL;
import java.nio.file.Files;
import java.util.*;
public final class Page251Test {
    static void ok(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args)throws Exception{
        ok(TabMotion241.publicUrl251(new URL("https://www.nicovideo.jp/search/test?page=2")));
        ok(TabMotion241.publicUrl251(new URL("https://www.nicovideo.jp/tag/test")));
        for(String url:new String[]{"https://www.nicovideo.jp.evil.invalid/search/test","http://www.nicovideo.jp/search/test","https://a@www.nicovideo.jp/search/test","https://www.nicovideo.jp/watch/sm1","https://www.nicovideo.jp:444/search/test","https://www.nicovideo.jp/search/test#x"})
            ok(!TabMotion241.publicUrl251(new URL(url)));
        Map<String,List<String>> headers=new HashMap<>();
        headers.put("User-Agent",Collections.singletonList("test"));ok(TabMotion241.publicHeaders251(headers));
        headers.put("Cookie",Collections.singletonList("private"));ok(!TabMotion241.publicHeaders251(headers));
        headers.clear();headers.put("Authorization",Collections.singletonList("private"));ok(!TabMotion241.publicHeaders251(headers));
        ok(TabMotion241.pageAge251(100000,50000,95000,45000)==5000);
        ok(TabMotion241.pageAge251(100000,50000,70000,20000)==-1);
        ok(TabMotion241.pageAge251(100000,50000,101000,49000)==-1);
        ok(TabMotion241.pageAge251(100000,50000,99000,45000)==-1);
        File dir=Files.createTempDirectory("page251-test").toFile();
        try{
            long wall=System.currentTimeMillis(),elapsed=50000;
            byte[] body="public fixture".getBytes("UTF-8");
            String name=TabMotion241.pageName251("page 1");
            ok(!name.contains("page 1")&&!name.equals(TabMotion241.pageName251("page 2")));
            ok(TabMotion241.writePage251(dir,name,body,wall,elapsed,0));
            File file=new File(dir,name);
            Object[] hit=TabMotion241.readPage251(file,wall+100,elapsed+100);
            ok(hit!=null&&Arrays.equals(body,(byte[])hit[0])&&((Long)hit[1])==100L);
            ok(TabMotion241.readPage251(file,wall+30000,elapsed+30000)==null);
            try(RandomAccessFile edit=new RandomAccessFile(file,"rw")){edit.seek(edit.length()-1);edit.write(0);}
            ok(TabMotion241.readPage251(file,wall+100,elapsed+100)==null);
            for(int i=0;i<12;i++)ok(TabMotion241.writePage251(dir,TabMotion241.pageName251("key "+i),body,wall,elapsed,0));
            ok(dir.list().length<=8);
            ok(TabMotion241.clearPageFiles251(dir)&&dir.list().length==0);
            ok(!TabMotion241.writePage251(dir,name,body,wall,elapsed,-1));
            ok(dir.list().length==0);
        }finally{TabMotion241.clearPageFiles251(dir);dir.delete();}
        System.out.println("PASS public search URL/header scope, expiry, digest, corruption, bounded files and obsolete write");
    }
}
