package io.github.universalmicrog.patches.all.misc.microg;

import app.morphe.patcher.patch.Option;
import app.morphe.patcher.patch.OptionKt;
import app.morphe.patcher.patch.Patch;
import app.morphe.patcher.patch.PatchDefinition;
import app.morphe.patcher.patch.PatchKt;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Logger;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;

public final class SpoofInstallSourcePatchKt {
    private static final Patch spoofInstallSourcePatch = PatchKt.patch(
            "Spoof install source",
            "Makes the app think it was installed from a specific store (default: Google Play). Useful when an app blocks features or shows errors because it detects it was not installed from the Play Store.",
            false,
            new Function1<PatchDefinition, Unit>() {
                @Override
                public Unit invoke(PatchDefinition def) {
                    Map<String, String> values = new LinkedHashMap<>();
                    values.put("Google Play Store", "com.android.vending");
                    values.put("Samsung Galaxy Store", "com.sec.android.app.samsungapps");
                    values.put("Huawei AppGallery", "com.huawei.appmarket");
                    values.put("Amazon Appstore", "com.amazon.venezia");
                    values.put("Xiaomi GetApps", "com.xiaomi.mipicks");
                    values.put("F-Droid", "org.fdroid.fdroid");

                    final Option<String> installerOption = OptionKt.stringOption(
                            def,
                            "installerPackageName",
                            "com.android.vending",
                            values,
                            "Store to impersonate",
                            "Most apps only check for the Google Play Store, so the default is usually correct.",
                            true,
                            new Function2<Option<String>, String, Boolean>() {
                                @Override
                                public Boolean invoke(Option<String> opt, String val) {
                                    return val == null || val.matches("^[a-z]\\w*(\\.[a-z]\\w*)+$");
                                }
                            }
                    );

                    def.execute(new Function0<Unit>() {
                        @Override
                        public Unit invoke() {
                            String installer = installerOption.getValue();
                            if (installer == null || installer.isEmpty()) {
                                installer = "com.android.vending";
                            }
                            AccountManagerFallbackPatch.patchInstallSource(
                                    installer,
                                    Logger.getLogger("SpoofInstallSourcePatch")
                            );
                            return Unit.INSTANCE;
                        }
                    });
                    return Unit.INSTANCE;
                }
            }
    );

    private SpoofInstallSourcePatchKt() {}

    public static Patch getSpoofInstallSourcePatch() {
        return spoofInstallSourcePatch;
    }
}
