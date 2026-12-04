package e.e.a;
import java.util.Arrays;
public final class Quality270Test {
    public static void main(String[] args) {
        int n=0;
        for(int normal:new int[]{0,2,3,4,5}) {
            int[] expected={normal,0,2,3,4,5};
            for(int m=-1;m<=4;m++){
                if(Quality270.convertMobile(m,normal)!=expected[m+1])throw new AssertionError("mobile mapping");
                n++;
            }
        }
        for(int i:new int[]{0,1,5}){if(Quality270.ceiling270(i)!=Integer.MAX_VALUE)throw new AssertionError("maximum");n++;}
        if(Quality270.ceiling270(2)!=720||Quality270.ceiling270(3)!=480||Quality270.ceiling270(4)!=360)throw new AssertionError("fixed ceiling");
        n+=3;
        CharSequence[] old={"0","2","3","4"};
        if(!Arrays.equals(Quality270.prepend270(old,"5"),new CharSequence[]{"5","0","2","3","4"})||old.length!=4)throw new AssertionError("preference preservation");
        if(!Arrays.equals(Quality270.labels270(new String[]{"High","Standard","Low"}),new String[]{"自動","最大画質","高画質 (720p)","標準画質 (480p)","低画質 (360p)"}))throw new AssertionError("dialog order");
        int[] menu={5,0,2,3,4}; for(int i=0;i<menu.length;i++){if(Quality270.menuMode270(i)!=menu[i])throw new AssertionError("menu mapping"); n++;}
        System.out.println("PASS "+(n+2)+" quality mapping and ordering cases");
    }
}
