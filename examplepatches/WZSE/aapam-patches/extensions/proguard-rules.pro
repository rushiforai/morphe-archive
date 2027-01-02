-keep class ajstrick81.morphe.extension.primevideo.ads.SkipAdsPatch {
    public static *** skipAllMedia3AdGroups(com.google.common.collect.ImmutableMap);
    public static *** skipAllExo2AdGroups(com.google.common.collect.ImmutableMap);
    public static *** enforceAdBlock(com.android.volley.Request);
}

-keep class ajstrick81.morphe.extension.primevideo.nativehook.NativeHookLoader {
    public static void load();
}


-keep class app.aapam.extension.cred.** {
    public *;
    public static *;
}

-keep class app.aapam.extension.hotstar.** {
    public *;
    public static *;
}

-keep class app.aapam.extension.hotstarmobile.** {
    public *;
    public static *;
}

-keep class app.aapam.extension.cheq.** {
    public *;
    public static *;
}

-dontobfuscate

-keep class app.aapam.extension.terabox.** {
    *;
}

-keep class app.aapam.extension.sunnxt.** {
    *;
}
