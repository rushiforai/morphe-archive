package app.nity.companion;
public class StudioApplication extends android.app.Application {
 @Override public void onCreate(){super.onCreate();RewardsActivity.install(this);}
}
