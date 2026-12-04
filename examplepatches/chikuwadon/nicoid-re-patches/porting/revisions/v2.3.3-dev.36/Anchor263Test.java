package e.e.a;
import java.util.ArrayList;
import java.util.Arrays;

public final class Anchor263Test {
    public static class Row {
        final Object url; Row(Object url){this.url=url;}
        public Object a(String key){if(!"videourl".equals(key))throw new AssertionError("key");return url;}
    }
    public static class Other extends Row {Other(Object url){super(url);}}
    public static class Broken extends Row {Broken(){super(null);} @Override public Object a(String key){throw new IllegalStateException("fixture");}}
    private static String originalValue(Object row){
        try{Object v=row.getClass().getMethod("a",String.class).invoke(row,"videourl");return v==null?"":v.toString();}
        catch(Exception e){return "";}
    }
    private static int reference(ArrayList<?> rows,String anchor,int pos){
        int count=rows==null?0:rows.size();
        int base=count<=0?-1:Math.max(0,Math.min(pos,count-1));
        if(base<0||anchor==null||anchor.isEmpty())return base;
        try{
            int far=Math.max(base,count-1-base);
            for(int d=0;d<=far;d++){
                int left=base-d;if(left>=0&&anchor.equals(originalValue(rows.get(left))))return left;
                int right=base+d;if(d!=0&&right>=0&&right<count&&anchor.equals(originalValue(rows.get(right))))return right;
            }
        }catch(RuntimeException ignored){}
        return base;
    }
    public static void main(String[] args){
        ArrayList<ArrayList<?>> lists=new ArrayList<>();
        lists.add(null);lists.add(new ArrayList<>());
        lists.add(new ArrayList<>(Arrays.asList(new Row("a"),new Row("b"),new Row("a"),new Row("c"),new Row("a"))));
        lists.add(new ArrayList<>(Arrays.asList(new Other("a"),null,new Object(),new Broken(),new Row("b"),new Other("a"),new Row(null),new Row(12))));
        ArrayList<Row> longList=new ArrayList<>();for(int i=0;i<1000;i++)longList.add(new Row(i%100==0?"a":"b"));lists.add(longList);
        int cases=0;
        for(ArrayList<?> rows:lists)for(String anchor:new String[]{null,"","a","b","c","12","missing"})
            for(int pos:new int[]{Integer.MIN_VALUE,-1,0,1,2,3,4,5,6,7,499,999,1000,Integer.MAX_VALUE}){
                if(reference(rows,anchor,pos)!=Anchor263.findRow246(rows,anchor,pos))throw new AssertionError("nearest match "+pos+" "+anchor);
                cases++;
            }
        System.out.println("PASS "+cases+" nearest anchor equivalence cases");
    }
}
