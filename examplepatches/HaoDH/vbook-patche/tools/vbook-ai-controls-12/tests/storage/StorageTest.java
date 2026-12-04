import haodh.NativeAiStorage;
import haodh.NativeAiQueue;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
public class StorageTest {
    public static class Query { Object value; Query(Object v){value=v;} public Object e(){return value;} }
    public static class Table {
        po4 row; int writes; boolean failWrite,dropWrite;
        public Query S(String id) { return new Query(row != null && row.a.equals(id) ? row : null); }
        public Object Z(po4 updated) { if(failWrite)throw new IllegalStateException("disk full"); writes++;if(!dropWrite)row=updated;return null; }
    }
    public static class TitleTable {aw4 row;public Query S(String id){return new Query(row!=null&&row.a.equals(id)?row:null);}public void c0(aw4 value){row=value;}}
    public static class Db { public final Table e = new Table();public final TitleTable j=new TitleTable(); }
    public static class Manager { Db db=new Db(); public Object k(String book,gu7 operation){sth lambda=(sth)operation;if(lambda.getArity()!=2)throw new AssertionError("arity");return operation.invoke(db,null);} public Object j(String book,gu7 operation){sth lambda=(sth)operation;if(lambda.getArity()!=2)throw new AssertionError("arity");return operation.invoke(db,null);} }
    public static class Repository { public String a="book"; public Manager b=new Manager(); }
    public static class Reader { public String n0="book"; public Repository repo=new Repository(); public Object Q0(){return repo;} }
    static List<String> p(String model){return Arrays.asList("convert-editor",model,"style","auto","vi","prompt");}
    static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
    static Reader reader(){Reader r=new Reader();r.repo.b.db.e.row=new po4(2,100,101,"book_2","book",new LinkedHashMap<String,String>(){{put("raw","original");put("other-engine","other");}});return r;}
    static boolean save(Reader r,List<?> p,String text){return NativeAiStorage.save(r,2,"convert-editor",p,text);}
    public static void main(String[] args){
        String ai="197de470c37763badfff4eac96dd2e1b";
        Map<String,String> titles=new LinkedHashMap<>();titles.put("raw","Chương 06: Đám dân quê");titles.put(ai,"Ngày thứ hai, Trần Phỉ hoàn thành nhiệm vụ.");titles.put("other","Tên dịch thủ công");
        Map<String,String> bodies=new LinkedHashMap<>();bodies.put("raw","<p>Ngày thứ hai, Trần Phỉ hoàn thành nhiệm vụ.</p><p>Tiếp theo.</p>");
        Map<String,String> fixed=NativeAiStorage.repairedTitles(titles,bodies);
        check(fixed.get(ai).equals(titles.get("raw")),"restore proven corrupted AI title from original");
        check(fixed.get("__haodh_title_backup/"+ai).equals(titles.get(ai)),"backup previous title before repair");
        check(fixed.get("other").equals(titles.get("other"))&&titles.get(ai).startsWith("Ngày"),"other titles and source map unchanged");
        check(NativeAiStorage.repairedTitles(fixed,bodies).equals(fixed),"repair idempotent");
        titles.put(ai,"Tên người dùng tự đặt");check(NativeAiStorage.repairedTitles(titles,bodies).equals(titles),"unproven title never rewritten");
                List<String> p1=p("model1"),p2=p("model2"); NativeAiQueue.current=p1;
        Reader r=reader(); Map<String,String> original=r.repo.b.db.e.row.d;
        check(save(r,p1,"edited1"),"successful durable native write");
        check(NativeAiStorage.load(r,2,"convert-editor",p1).equals("edited1"),"native read callback uses the required superclass");
        try {
            r.repo.b.db.j.row=new aw4("book_2","book",new LinkedHashMap<String,String>(){{put("raw","Chương 3: Bản gốc");}},"url","meta",2,12L,13L);
            String[] stored=NativeAiStorage.readSaved(r,2,"convert-editor");
            // Non-HaoDH engines are rejected by the direct reader; legacy test storage engine remains supported by save/load.
            check(stored==null,"offline shortcut scoped to HaoDH engines");
            r.repo.b.db.e.row.d.put(ai,"Ngày thứ hai, Trần Phỉ hoàn thành nhiệm vụ. Nội dung đã dịch.");
            r.repo.b.db.j.row=new aw4("book_2","book",new LinkedHashMap<>(titles),"url","meta",2,12L,13L);
            r.repo.b.db.j.row.c.put(ai,"Ngày thứ hai, Trần Phỉ hoàn thành nhiệm vụ.");
            r.repo.b.db.e.row.d.put("raw",bodies.get("raw"));
            stored=NativeAiStorage.readSaved(r,2,ai);check(stored[0].equals(r.repo.b.db.e.row.d.get(ai))&&stored[1].equals(titles.get("raw")),"read exact durable engine text without provider");
            check(NativeAiStorage.repairBook(r,3)==1,"repair database chapter row");
            aw4 repaired=r.repo.b.db.j.row;check(repaired.c.get(ai).equals(titles.get("raw"))&&repaired.g==12L&&repaired.h==13L&&repaired.d.equals("url"),"repair preserves every non-title column");
            check(NativeAiStorage.repairBook(r,3)==0,"repair database idempotent");
            r.repo.b.db.e.row.d.remove(ai);r.repo.b.db.e.row.d.put("raw","original");
        }catch(Exception error){throw new AssertionError(error);}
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
