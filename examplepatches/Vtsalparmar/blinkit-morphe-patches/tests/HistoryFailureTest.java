import dev.vtsal.blinkit.extension.HistoryFailure;
import java.lang.reflect.InvocationTargetException;
public final class HistoryFailureTest{
    static void ok(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        IllegalStateException cause=new IllegalStateException("https://example.com/?token=secret-123");
        cause.setStackTrace(new StackTraceElement[]{
            new StackTraceElement("com.blinkit.commonwidgetized.core.repository.o","y","private-account-file",123),
            new StackTraceElement("other.package.Private","secret","private",1)
        });
        String s=HistoryFailure.describe(new InvocationTargetException(cause,"private user data"));
        ok(s.contains("InvocationTargetException")&&s.contains("IllegalStateException"));
        ok(s.contains("com.blinkit.commonwidgetized.core.repository.o.y"));
        ok(!s.contains("secret-123")&&!s.contains("example.com")&&!s.contains("private")&&!s.contains("other.package"));
        ok("Unknown".equals(HistoryFailure.describe(null)));
        for(int code:new int[]{400,401,403,404,429,500,503}){
            Throwable wrapped=new InvocationTargetException(new retrofit2.HttpException(code));
            ok(HistoryFailure.httpStatus(wrapped)==code);
            ok(!HistoryFailure.describe(wrapped).contains("private response body"));
        }
        ok(HistoryFailure.httpStatus(new retrofit2.HttpException(999))==0);
        ok(HistoryFailure.httpStatus(cause)==0);
        ok(HistoryFailure.httpStatus(null)==0);
        System.out.println("History failure privacy and exception-chain tests passed");
    }
}
