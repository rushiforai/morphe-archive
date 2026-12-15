.class public final Lpmu;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lomh;

.field static final b:Lomh;

.field private static final c:Lwyx;


# direct methods
.method static constructor <clinit>()V
    .locals 13

    .line 1
    const-string v0, "prevent_external_intents"

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sput-object v0, Lpmu;->a:Lomh;

    .line 9
    .line 10
    const-string v0, "com.google.android.gms.provider.action.PICK_IMAGES"

    .line 11
    .line 12
    const-string v1, "com.google.android.googlequicksearchbox.action.VOICE_IME_SETTINGS"

    .line 13
    .line 14
    filled-new-array {v0, v1}, [Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v12

    .line 18
    const-string v10, "android.provider.action.PICK_IMAGES"

    .line 19
    .line 20
    const-string v11, "androidx.activity.result.contract.action.PICK_IMAGES"

    .line 21
    .line 22
    const-string v0, "android.intent.action.VIEW"

    .line 23
    .line 24
    const-string v1, "android.intent.action.SEND"

    .line 25
    .line 26
    const-string v2, "android.intent.action.SEND_MULTIPLE"

    .line 27
    .line 28
    const-string v3, "android.intent.action.SENDTO"

    .line 29
    .line 30
    const-string v4, "android.intent.action.CHOOSER"

    .line 31
    .line 32
    const-string v5, "android.intent.action.GET_CONTENT"

    .line 33
    .line 34
    const-string v6, "android.intent.action.PICK"

    .line 35
    .line 36
    const-string v7, "android.intent.action.OPEN_DOCUMENT"

    .line 37
    .line 38
    const-string v8, "com.google.android.apps.betterbug.intent.FILE_BUG_DEEPLINK"

    .line 39
    .line 40
    const-string v9, "android.settings."

    .line 41
    .line 42
    invoke-static/range {v0 .. v12}, Lwyx;->B(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)Lwyx;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    sput-object v0, Lpmu;->c:Lwyx;

    .line 47
    .line 48
    const-string v1, "external_intent_actions"

    .line 49
    .line 50
    invoke-static {v0}, La;->a(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    invoke-static {v1, v0}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    sput-object v0, Lpmu;->b:Lomh;

    .line 59
    .line 60
    return-void
.end method
