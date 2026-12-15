.class public final Lktp;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lomh;

.field public static final b:Lomh;

.field public static final c:Lomh;

.field public static final d:Lomh;

.field public static final e:Lomh;

.field public static final f:Lomh;

.field public static final g:Lomh;

.field public static final h:Lomh;

.field public static final i:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "speech_ondevice_locales"

    .line 2
    .line 3
    const-string v1, "en-US"

    .line 4
    .line 5
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Lktp;->a:Lomh;

    .line 10
    .line 11
    const-string v0, "force_speech_language_pack_updates"

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    sput-object v0, Lktp;->b:Lomh;

    .line 19
    .line 20
    const-string v0, "enable_fallback_ondevice_recognizer"

    .line 21
    .line 22
    const/4 v2, 0x1

    .line 23
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sput-object v0, Lktp;->c:Lomh;

    .line 28
    .line 29
    const-string v0, "enable_ondevice_recognizer"

    .line 30
    .line 31
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    sput-object v0, Lktp;->d:Lomh;

    .line 36
    .line 37
    const-string v0, "speech_superpacks_manifest_url"

    .line 38
    .line 39
    const-string v2, "https://dl.google.com/android/voice/gboard/en_us/ondevice_recognizer/superpacks-manifest-20191115.json"

    .line 40
    .line 41
    invoke-static {v0, v2}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    sput-object v0, Lktp;->e:Lomh;

    .line 46
    .line 47
    const-string v0, "speech_superpacks_small_lps_manifest_url"

    .line 48
    .line 49
    const-string v2, "https://dl.google.com/android/voice/gboard/terse/superpacks-manifest-20210519.json"

    .line 50
    .line 51
    invoke-static {v0, v2}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    sput-object v0, Lktp;->f:Lomh;

    .line 56
    .line 57
    const-string v0, "allow_metered_small_speech_pack_downloads"

    .line 58
    .line 59
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    sput-object v0, Lktp;->g:Lomh;

    .line 64
    .line 65
    const-string v0, "enable_beep_sound_at_recognition_end"

    .line 66
    .line 67
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    sput-object v0, Lktp;->h:Lomh;

    .line 72
    .line 73
    const-string v0, "g2p_resource_suparpacks_manifest_url"

    .line 74
    .line 75
    const-string v1, "https://dl.google.com/android/voice/gboard/g2p_resources/g2p_resource-manifest-20231215.json"

    .line 76
    .line 77
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    sput-object v0, Lktp;->i:Lomh;

    .line 82
    .line 83
    return-void
.end method
