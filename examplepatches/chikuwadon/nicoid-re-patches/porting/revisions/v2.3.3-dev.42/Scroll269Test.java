package e.e.a;
public final class Scroll269Test {
    public static void main(String[] args){
        int n=0;
        for(int padding:new int[]{0,1,6,12,24,48})for(int offset:new int[]{-400,-100,-12,-1,0,1,12,100}){
            int rowTop=padding+offset;
            if(!Scroll269.selectionMatches257(false,100,20,20,8,true,rowTop,padding,offset))throw new AssertionError("same offset");
            if(Scroll269.selectionMatches257(true,100,20,20,8,true,rowTop,padding,offset))throw new AssertionError("pending layout");
            if(Scroll269.selectionMatches257(false,100,20,21,8,true,rowTop,padding,offset))throw new AssertionError("different row");
            if(Scroll269.selectionMatches257(false,100,20,20,8,true,rowTop,padding,offset+1))throw new AssertionError("different offset");
            n+=4;
        }
        System.out.println("PASS "+n+" selection coordinate cases");
    }
}
