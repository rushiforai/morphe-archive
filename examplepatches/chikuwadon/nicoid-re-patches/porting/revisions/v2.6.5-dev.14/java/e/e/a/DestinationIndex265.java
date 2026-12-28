package e.e.a;

import java.util.*;
/** UI-independent snapshot. Empty destination ID is a real playlist, never a sentinel for no selection. */
final class DestinationIndex265 {
    static final class Item {
        final boolean group; final String id,parent,title,key;
        int count=-1,knownTimes; long seconds; boolean complete=true, registered,ambiguous; String cover="";
        final void addVideo(long duration){count++;if(duration<0)complete=false;else{seconds+=duration;knownTimes++;}}
        Item(boolean group,String id,String parent,String title,String key){
            this.group=group;this.id=id;this.parent=parent;this.title=title;this.key=key;
        }
    }
    final LinkedHashMap<String,Item> groups=new LinkedHashMap<>(), lists=new LinkedHashMap<>();
    final HashMap<String,Item> named=new HashMap<>();
    final boolean remote;
    DestinationIndex265(boolean remote){this.remote=remote;}
    Item group(String id,String name){Item i=new Item(true,id,null,name,fold(name));i.count=0;groups.put(id,i);return i;}
    Item list(String id,String parent,String name,int count){
        Item g=groups.get(parent);String path=g==null?"":g.title;
        Item i=new Item(false,id,parent,name,fold(name+" "+path+" "+id));i.count=count;
        String label=(parent==null?"":parent)+"\0"+fold(name);Item existing=named.put(label,i);if(existing!=null&&!existing.id.equals(id))i.ambiguous=existing.ambiguous=true;
        if(lists.put(id,i)==null && g!=null && !id.isEmpty())g.count++; return i;
    }
    static boolean includesAll(Set<String> requested,Set<String> found){return !requested.isEmpty()&&found!=null&&found.containsAll(requested);}
    ArrayList<Item> visible(String group,String query,String exclude) {
        String q=fold(query);ArrayList<Item> out=new ArrayList<>();
        if(!remote&&group==null&&q.isEmpty()){out.addAll(groups.values());return out;}
        for(Item i:lists.values()){
            if(exclude!=null&&exclude.equals(i.id))continue;
            if(!q.isEmpty()?i.key.contains(q):remote||Objects.equals(group,i.parent))out.add(i);
        }
        return out;
    }
    static String fold(String s){
        if(s==null||s.isEmpty())return "";
        String n=java.text.Normalizer.normalize(s,java.text.Normalizer.Form.NFKC).toLowerCase(Locale.ROOT).trim();
        StringBuilder b=null;
        for(int i=0;i<n.length();i++){char c=n.charAt(i);if(c>='ァ'&&c<='ヶ'){if(b==null)b=new StringBuilder(n);b.setCharAt(i,(char)(c-0x60));}}
        return b==null?n:b.toString();
    }
}
