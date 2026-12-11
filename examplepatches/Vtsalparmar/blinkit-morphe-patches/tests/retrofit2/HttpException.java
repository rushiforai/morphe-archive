package retrofit2;
/** Test double matching the APK's numeric accessor only. */
public final class HttpException extends RuntimeException {
    private final int code;
    public HttpException(int code){super("private response body");this.code=code;}
    public int a(){return code;}
}
