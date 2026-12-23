#!/usr/bin/env python3
"""Google sign-in on the JVM (no APK): which requests go to microG, and when they are left to the app. They are left
alone with the switch off, without microG, with microG disabled, and in an app that still has its own signature.
"""
import hashlib
import sys
from pathlib import Path
sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parent))
from host_java import run, STUBS, PACKAGE

CONTEXT = 'android/content/Context.java'
SETTINGS = PACKAGE + 'settings/Settings.java'
EXTRA = {
    CONTEXT: STUBS[CONTEXT].replace('public class Context {', '''public class Context {
        public static final android.content.pm.PackageManager packages=new android.content.pm.PackageManager();
        public android.content.pm.PackageManager getPackageManager(){return packages;}
        public String getPackageName(){return "app.clone";}'''),
    SETTINGS: STUBS[SETTINGS].replace('appContext(){return null;}', '''appContext(){return context;}
        public static android.content.Context context=new android.content.Context();
        public static android.app.Activity resumedActivity(){return null;}'''),
    'android/content/pm/PackageManager.java': '''package android.content.pm; public class PackageManager {
        public static final int GET_META_DATA=128,GET_SIGNATURES=64;
        public static class NameNotFoundException extends Exception {}
        public Boolean microG; public String original; public byte[] signature={1};
        public ApplicationInfo getApplicationInfo(String name,int flags)throws NameNotFoundException{
          ApplicationInfo info=new ApplicationInfo();
          if(name.equals("app.revanced.android.gms")){if(microG==null)throw new NameNotFoundException();info.enabled=microG;}
          else if(original!=null){info.metaData=new android.os.Bundle();
            info.metaData.values.put("app.revanced.android.gms.SPOOFED_PACKAGE_SIGNATURE",original);}
          return info;}
        public PackageInfo getPackageInfo(String name,int flags){PackageInfo info=new PackageInfo();
          info.signatures=new Signature[]{new Signature(signature)};return info;} }''',
    'android/content/pm/ApplicationInfo.java': '''package android.content.pm; public class ApplicationInfo {
        public boolean enabled=true; public android.os.Bundle metaData; }''',
    'android/content/pm/PackageInfo.java': 'package android.content.pm; public class PackageInfo {public Signature[] signatures;}',
    'android/content/pm/Signature.java': '''package android.content.pm; public class Signature {private final byte[] bytes;
        public Signature(byte[] b){bytes=b;} public byte[] toByteArray(){return bytes;} }''',
    'android/os/Bundle.java': '''package android.os; public class Bundle {
        public final java.util.Map<String,String> values=new java.util.HashMap<>();
        public String getString(String k){return values.get(k);} }''',
    'android/content/Intent.java': '''package android.content; public class Intent {
        public String action,to; public Object extras; public Intent(String a){action=a;}
        public Intent(Intent i){action=i.action;to=i.to;extras=i.extras;} public String getAction(){return action;}
        public Intent setAction(String a){action=a;return this;} public Intent setPackage(String p){to=p;return this;} }''',
    'android/widget/Toast.java': '''package android.widget; public class Toast {public static final int LENGTH_LONG=1;
        public static String shown; private final String text; private Toast(String t){text=t;}
        public static Toast makeText(android.content.Context c,CharSequence t,int l){return new Toast(t.toString());}
        public void show(){shown=text;} }''',
    'android/accounts/Account.java': '''package android.accounts; public class Account {public final String name,type;
        public Account(String n,String t){name=n;type=t;} }''',
    'android/accounts/AuthenticatorException.java': 'package android.accounts; public class AuthenticatorException extends Exception {}',
    'android/accounts/OperationCanceledException.java': 'package android.accounts; public class OperationCanceledException extends Exception {}',
    'android/accounts/AccountManagerFuture.java': '''package android.accounts; public interface AccountManagerFuture<V> {
        V getResult(long t,java.util.concurrent.TimeUnit u)throws OperationCanceledException,java.io.IOException,AuthenticatorException; }''',
    'android/accounts/AccountManagerCallback.java': 'package android.accounts; public interface AccountManagerCallback<V> {}',
    'android/accounts/AccountManager.java': '''package android.accounts; public class AccountManager {
        public static final String KEY_AUTHTOKEN="authtoken"; public static Account asked; public static String token; public static boolean cancel;
        public static AccountManager get(android.content.Context c){return new AccountManager();}
        public AccountManagerFuture<android.os.Bundle> getAuthToken(Account a,String type,android.os.Bundle o,
            android.app.Activity screen,AccountManagerCallback<android.os.Bundle> c,android.os.Handler h){asked=a;
          return (t,u)->{if(cancel)throw new OperationCanceledException();
            android.os.Bundle b=new android.os.Bundle();b.values.put(KEY_AUTHTOKEN,token);return b;};} }''',
}

PROBE = r'''
import android.accounts.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.widget.Toast;
import io.github.jordanwoodson.extension.shared.GoogleSignIn;
import io.github.jordanwoodson.extension.shared.settings.Settings;
import java.util.*;

public class GoogleSignInProbe {
  static final String GMS="com.google.android.gms",MICROG="app.revanced.android.gms";
  static final String IDENTITY=".auth.api.identity.service.signin.START",SIGN_IN=".auth.api.signin.service.START",SCREEN=".auth.GOOGLE_SIGN_IN";
  static final PackageManager packages=Context.packages;
  static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
  static class Google implements GoogleSignIn.Option {}

  static void stock(String why)throws Exception{
    check(GoogleSignIn.service(GMS+IDENTITY)==null,why+": service");
    Intent screen=new Intent(GMS+SCREEN).setPackage(GMS);
    check(GoogleSignIn.screen(screen)==screen,why+": screen");
    check(!GoogleSignIn.throughLibrary(List.of(new Google())),why+": provider");
    check(GoogleSignIn.accessToken(null,new Account("name","com.google"),"oauth2:email")==null,why+": token");
  }

  public static void main(String[] args)throws Exception{
    String[] scenario=args[0].split(":");
    boolean resigned=scenario[0].equals("resigned");
    packages.original=scenario[1];packages.microG=true;
    Settings.values.put("google_sign_in","true");
    if(!resigned){stock(scenario[0]);check(Toast.shown==null,"nothing to say");System.out.println("PASS "+scenario[0]+": left alone");return;}

    for(String action:new String[]{IDENTITY,SIGN_IN}){
      Intent service=GoogleSignIn.service(GMS+action);
      check(service.action.equals(MICROG+action)&&service.to.equals(MICROG),"service "+action);
    }
    for(String action:new String[]{".measurement.START",".cast.service.BIND_CAST_DEVICE_CONTROLLER_SERVICE",".auth.api.identity.service.credentialsaving.START"})
      check(GoogleSignIn.service(GMS+action)==null,"stays with Play services: "+action);

    Intent stock=new Intent(GMS+SCREEN).setPackage(GMS);stock.extras="config";
    Intent screen=GoogleSignIn.screen(stock);
    check(screen.action.equals(MICROG+SCREEN)&&screen.to.equals(MICROG)&&screen.extras=="config","screen");
    Intent other=new Intent(GMS+".auth.APPAUTH_SIGN_IN");
    check(GoogleSignIn.screen(other)==other,"another screen");

    check(GoogleSignIn.throughLibrary(List.of(new Google())),"Google option");
    check(!GoogleSignIn.throughLibrary(List.of(new Object())),"password");
    check(!GoogleSignIn.throughLibrary(List.of(new Google(),new Object())),"Google and password");
    check(!GoogleSignIn.throughLibrary(List.of()),"no option");

    AccountManager.token="token";
    check(GoogleSignIn.accessToken(null,new Account("name","com.google"),"oauth2:email").equals("token"),"token");
    check(AccountManager.asked.name.equals("name")&&AccountManager.asked.type.equals("app.revanced"),"microG's account");
    for(boolean cancel:new boolean[]{true,false}){
      AccountManager.token=null;AccountManager.cancel=cancel;
      try{GoogleSignIn.accessToken(null,new Account("name","com.google"),"oauth2:email");check(false,"no token must fail");}
      catch(java.io.IOException expected){}
    }
    check(Toast.shown==null,"nothing to say with microG");

    Settings.values.put("google_sign_in","false");stock("switch off");
    check(Toast.shown==null,"nothing to say when off");
    Settings.values.put("google_sign_in","true");
    for(Boolean microG:new Boolean[]{null,false}){
      packages.microG=microG;Toast.shown=null;
      check(GoogleSignIn.service(GMS+IDENTITY)==null,"no microG");
      android.os.Handler.advance(0);check(Toast.shown==null,"a connection alone says nothing");
      stock("microG "+microG);android.os.Handler.advance(0);
      check(Toast.shown!=null&&Toast.shown.contains("MicroG RE"),"says what is missing");
    }
    System.out.println("PASS sign-in goes to microG, everything else and every other case stays as it was");
  }
}
'''

if __name__ == '__main__':
    own = hashlib.sha1(b'\x01').hexdigest()
    run('GoogleSignInProbe', ['GoogleSignIn.java'], PROBE,
        ['resigned:' + '00' * 20, 'original signature:' + own, 'original signature, capitals:' + own.upper()], extra=EXTRA)
