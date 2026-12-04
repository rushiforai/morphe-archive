import dev.rikunode.futatabi.picker.AttachmentPickerActivity;
public final class AttachmentPickerContractTest {
    static final String OPEN="android.intent.action.OPEN_DOCUMENT";
    static void check(boolean expected,String action,String type,boolean multi,String... filters){
        if(AttachmentPickerActivity.eligible(action,type,multi,filters)!=expected)throw new AssertionError(action+" "+type);
    }
    public static void main(String[] args){
        check(true,OPEN,"*/*",false,"image/jpeg","image/png","image/webp","image/gif","video/mp4","video/webm");
        check(true,OPEN,"*/*",false,"image/jpeg","video/mp4");
        check(false,OPEN,"*/*",true,"image/jpeg","video/mp4");
        check(true,OPEN,"*/*",true);
        check(true,OPEN,"*/*",true,(String[])null);
        check(false,OPEN,"*/*",false);
        check(false,OPEN,"*/*",false,(String[])null);
        check(false,OPEN,"*/*",false,"application/json");
        check(false,OPEN,"*/*",false,"image/jpeg");
        check(false,OPEN,"*/*",false,"video/mp4");
        check(false,OPEN,"*/*",false,"image/jpeg","video/mp4","application/pdf");
        check(false,"android.intent.action.OPEN_DOCUMENT_TREE","*/*",false,"image/jpeg","video/mp4");
        check(false,"android.intent.action.CREATE_DOCUMENT","*/*",false,"image/jpeg","video/mp4");
        check(false,OPEN,"image/*",false,"image/jpeg","video/mp4");
        System.out.println("PASS 14 launch scope cases");
    }
}