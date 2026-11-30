import haodh.NativeAiStorage;
import haodh.NativeAiQueue;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
public class StorageTest {
    public static class Query { Object value; Query(Object v){value=v;} public Object e(){return value;} }
    public static class Table {
        om4 row; int writes; boolean failWrite,dropWrite;
        public Query S(String id) { return new Query(row != null && row.a.equals(id) ? row : null); }
        public Object Z(om4 updated) { if(failWrite)throw new IllegalStateException("disk full"); writes++;if(!dropWrite)row=updated;return null; }
    }
    public static class Db { public final Table e = new Table(); }
    public static class Manager { Db db=new Db(); public Object k(String book,lq7 operation){nnh lambda=(nnh)operation;if(lambda.getArity()!=2)throw new AssertionError("arity");return operation.invoke(db,null);} public Object j(String book,lq7 operation){nnh lambda=(nnh)operation;if(lambda.getArity()!=2)throw new AssertionError("arity");return operation.invoke(db,null);} }
    public static class Repository { public String a="book"; public Manager b=new Manager(); }
    public static class Reader { public String n0="book"; public Repository repo=new Repository(); public Object I0(){return repo;} }
    static List<String> p(String model){return Arrays.asList("convert-editor",model,"style","auto","vi","prompt");}
    static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
    static Reader reader(){Reader r=new Reader();r.repo.b.db.e.row=new om4(2,100,101,"book_2","book",new LinkedHashMap<String,String>(){{put("raw","original");put("other-engine","other");}});return r;}
    static boolean save(Reader r,List<?> p,String text){return NativeAiStorage.save(r,2,"convert-editor",p,text);}
    public static void main(String[] args){
        List<String> p1=p("model1"),p2=p("model2"); NativeAiQueue.current=p1;
        Reader r=reader(); Map<String,String> original=r.repo.b.db.e.row.d;
        check(save(r,p1,"edited1"),"successful durable native write");
        check(NativeAiStorage.load(r,2,"convert-editor",p1).equals("edited1"),"native read callback uses the required superclass");
        Map<String,String> content=r.repo.b.db.e.row.d;
        check(content.get("raw").equals("original") && content.get("other-engine").equals("other"),"raw/other engine retained");
        check(!original.containsKey("convert-editor"),"old map immutable");
        check(r.repo.b.db.e.row.e==100,"create timestamp preserved");
        check(content.get("convert-editor").equals("edited1"),"native engine slot for badge");
        check(NativeAiStorage.select(content,"convert-editor",p2)==null,"model mismatch rejected");
        NativeAiQueue.current=p2;check(save(r,p2,"edited2"),"second profile saves");
        check(NativeAiStorage.select(r.repo.b.db.e.row.d,"convert-editor",p1).equals("edited1"),"old scoped variant retained");
        check(NativeAiStorage.select(r.repo.b.db.e.row.d,"convert-editor",p2).equals("edited2"),"new scoped variant retained");
        Map<String,String> downloaded=new LinkedHashMap<>(r.repo.b.db.e.row.d);downloaded.put("convert-editor","fresh native download");
        check(NativeAiStorage.select(downloaded,"convert-editor",p1).equals("fresh native download"),"native download supersedes older profile metadata");
        int writes=r.repo.b.db.e.writes;
        check(!save(r,p1,"stale"),"stale profile rejected");
        check(!NativeAiStorage.saveGuarded(r,2,"convert-editor",p2,"stale",()->false),"navigation guard rejected");
        AtomicInteger checks=new AtomicInteger();check(!NativeAiStorage.saveGuarded(r,2,"convert-editor",p2,"late",()->checks.incrementAndGet()==1),"guard repeated before write");
        check(r.repo.b.db.e.writes==writes,"stale results never write");
        r=reader();r.repo.b.db.e.failWrite=true;check(!save(r,p2,"bad"),"write failure reports false");check(!r.repo.b.db.e.row.d.containsKey("convert-editor"),"failed write never marks");
        r=reader();r.repo.b.db.e.dropWrite=true;check(!save(r,p2,"lost"),"readback detects lost write");
        r=reader();r.repo.b.db.e.row=null;check(!save(r,p2,"no raw"),"missing raw row rejected");
        r=reader();r.repo.b.db.e.row.d.remove("raw");check(!save(r,p2,"no raw"),"missing raw key rejected");
        r=reader();r.n0="another book";check(!save(r,p2,"wrong book"),"book mismatch rejected");
        r=reader();NativeAiQueue.failAwait=true;check(!save(r,p2,"open failed"),"storage open failure");NativeAiQueue.failAwait=false;
        check(NativeAiStorage.select(Collections.singletonMap("native","downloaded"),"native",p1).equals("downloaded"),"legacy downloader compatibility");
        check(!NativeAiStorage.save(reader(),2,"raw",p2,"overwrite"),"raw engine rejected");
        System.out.println("PASS: native persistence, raw retention, profile variants, guards, write/readback/open failures, legacy compatibility");
    }
}
