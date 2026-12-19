package widgetify.extension;

import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

/** Portable collection of appearance records; IDs are labels only, never restore destinations. */
final class AppearanceBackup {
    static final String HEADER="WAB1";
    static final int MAX_RECORDS=64, MAX_LENGTH=4096;
    private AppearanceBackup(){}
    static String encode(Map<Integer,AppearanceOptions> records){
        if(records==null||records.isEmpty()||records.size()>MAX_RECORDS)throw new IllegalArgumentException("record count");
        StringBuilder out=new StringBuilder(HEADER);
        for(Map.Entry<Integer,AppearanceOptions> e:new TreeMap<>(records).entrySet()){
            if(e.getKey()==null||e.getKey()<=0||e.getValue()==null)throw new IllegalArgumentException("record");
            out.append('\n').append(e.getKey()).append(':').append(e.getValue().portable());
        }
        if(out.length()>MAX_LENGTH)throw new IllegalArgumentException("backup length");
        return out.toString();
    }
    static SortedMap<Integer,AppearanceOptions> decode(String text){
        if(text==null||text.length()>MAX_LENGTH)throw new IllegalArgumentException("backup length");
        String[] lines=text.trim().split("\\r?\\n",-1);
        if(lines.length<2||lines.length>MAX_RECORDS+1||!HEADER.equals(lines[0]))throw new IllegalArgumentException("backup version or count");
        SortedMap<Integer,AppearanceOptions> result=new TreeMap<>();
        for(int i=1;i<lines.length;i++){
            int colon=lines[i].indexOf(':');
            if(colon<1||colon>10||!lines[i].substring(0,colon).matches("[1-9][0-9]{0,9}"))throw new IllegalArgumentException("slot label");
            int label=Integer.parseInt(lines[i].substring(0,colon));
            AppearanceOptions option=AppearanceOptions.fromPortable(lines[i].substring(colon+1));
            if(result.put(label,option)!=null)throw new IllegalArgumentException("duplicate slot label");
        }
        return result;
    }
}
