package app.template.extension;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Minimal Android resource table containing only explicitly selected color entries.
 * Resource names and IDs originate from the installed APK, never SDK/library guesses.
 */
final class ThemeTable87 {
    static final class Entry {
        final String name; final int color;
        Entry(String name,int color){this.name=name;this.color=color;}
    }
    static byte[] build(String pkg,Map<Integer,Entry> entries){
        if(entries.isEmpty()||entries.size()>64||pkg.length()>127)throw new IllegalArgumentException("entries");
        TreeMap<Integer,Entry> sorted=new TreeMap<>(entries);
        int first=sorted.firstKey(), packageId=first>>>24,type=(first>>>16)&255,count=(sorted.lastKey()&65535)+1;
        if(packageId!=0x7f||type<1||type>64||count>4096)throw new IllegalArgumentException("resource ids");
        List<String> keys=new ArrayList<>();
        for(Map.Entry<Integer,Entry> e:sorted.entrySet()){
            if((e.getKey()>>>16)!=(first>>>16)||!e.getValue().name.matches("[a-zA-Z0-9_]+"))throw new IllegalArgumentException("resource type");
            keys.add(e.getValue().name);
        }
        String[] types=new String[type];for(int i=0;i<type-1;i++)types[i]="unused"+i;types[type-1]="color";
        byte[] tp=pool(Arrays.asList(types)),kp=pool(keys),global=pool(java.util.Collections.emptyList());
        Bytes spec=new Bytes();spec.head(0x202,16,16+count*4);spec.i(type);spec.i(count);
        for(int i=0;i<count;i++)spec.i(sorted.containsKey((first&0xffff0000)|i)?0x40001000:0);
        byte[] day=typeChunk(type,count,sorted,0),night=typeChunk(type,count,sorted,0x20);
        int packageSize=288+tp.length+kp.length+spec.size()+day.length+night.length;
        Bytes body=new Bytes();body.head(0x200,288,packageSize);body.i(packageId);
        byte[] name=pkg.getBytes(StandardCharsets.UTF_16LE);body.raw(name);body.zero(256-name.length);
        body.i(288);body.i(0);body.i(288+tp.length);body.i(0);body.i(0);
        body.raw(tp);body.raw(kp);body.raw(spec.bytes());body.raw(day);body.raw(night);
        Bytes result=new Bytes();result.head(2,12,12+global.length+body.size());result.i(1);result.raw(global);result.raw(body.bytes());return result.bytes();
    }
    private static byte[] typeChunk(int type,int count,TreeMap<Integer,Entry> entries,int uiMode){
        int start=84+4*count;
        Bytes b=new Bytes();b.head(0x201,84,start+16*entries.size());b.i(type);b.i(count);b.i(start);
        b.i(64);b.zero(25);b.b(uiMode);b.zero(34);
        int prefix=entries.firstKey()&0xffff0000,idx=0;
        for(int i=0;i<count;i++)b.i(entries.containsKey(prefix|i)?16*idx++:-1);
        idx=0;
        for(Entry e:entries.values()){b.s(8);b.s(0x0002);b.i(idx++);b.s(8);b.b(0);b.b(0x1c);b.i(e.color);}
        return b.bytes();
    }
    private static byte[] pool(List<String> strings){
        Bytes data=new Bytes();int[] offsets=new int[strings.size()];
        for(int i=0;i<strings.size();i++){String s=strings.get(i);offsets[i]=data.size();data.s(s.length());data.raw(s.getBytes(StandardCharsets.UTF_16LE));data.s(0);}
        while(data.size()%4!=0)data.b(0);
        int start=28+4*offsets.length;
        Bytes b=new Bytes();b.head(1,28,start+data.size());b.i(offsets.length);b.i(0);b.i(0);b.i(start);b.i(0);
        for(int o:offsets)b.i(o);b.raw(data.bytes());return b.bytes();
    }
    private static final class Bytes{
        final ByteArrayOutputStream o=new ByteArrayOutputStream();
        void b(int x){o.write(x&255);} void s(int x){b(x);b(x>>>8);} void i(int x){s(x);s(x>>>16);}
        void raw(byte[] x){o.write(x,0,x.length);} void zero(int n){while(n-->0)b(0);}
        void head(int type,int header,int size){s(type);s(header);i(size);}
        int size(){return o.size();}byte[] bytes(){return o.toByteArray();}
    }
}
