package widgetify.extension;
public class Diagnostics { public static String last; public static boolean fail; public static void securityEvent(String message){if(fail)throw new IllegalStateException();last=message;} }
