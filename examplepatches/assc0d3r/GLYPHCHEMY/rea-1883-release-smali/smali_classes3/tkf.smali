.class public final Ltkf;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxaf;

.field public static final b:Lxaf;

.field public static final c:Lxaf;

.field public static final d:Lxaf;

.field public static final e:Lxaf;


# direct methods
.method static constructor <clinit>()V
    .locals 9

    .line 1
    const-string v0, "com.facebook.orca"

    .line 2
    .line 3
    const-string v1, "com.Slack"

    .line 4
    .line 5
    const-string v2, "com.discord"

    .line 6
    .line 7
    invoke-static {v2, v0, v1}, Lxaf;->r(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    sput-object v0, Ltkf;->a:Lxaf;

    .line 12
    .line 13
    const-string v0, "org.telegram.messenger"

    .line 14
    .line 15
    const-string v1, "com.whatsapp"

    .line 16
    .line 17
    const-string v2, "org.thoughtcrime.securesms"

    .line 18
    .line 19
    const-string v3, "com.snapchat.android"

    .line 20
    .line 21
    filled-new-array {v2, v3, v0, v1}, [Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object v6

    .line 25
    const-string v4, "com.kakao.talk"

    .line 26
    .line 27
    const-string v5, "jp.naver.line.android"

    .line 28
    .line 29
    const-string v0, "com.google.android.apps.messaging"

    .line 30
    .line 31
    const-string v1, "com.google.android.gm"

    .line 32
    .line 33
    const-string v2, "com.google.android.apps.hangouts"

    .line 34
    .line 35
    const-string v3, "com.google.android.apps.dynamite"

    .line 36
    .line 37
    invoke-static/range {v0 .. v6}, Lxaf;->u(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)Lxaf;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    sput-object v0, Ltkf;->b:Lxaf;

    .line 42
    .line 43
    new-instance v0, Lxev;

    .line 44
    .line 45
    const-string v1, "com.verizon.messaging.vzmsgs"

    .line 46
    .line 47
    invoke-direct {v0, v1}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 48
    .line 49
    .line 50
    sput-object v0, Ltkf;->c:Lxaf;

    .line 51
    .line 52
    const-string v0, "com.groupme.android"

    .line 53
    .line 54
    const-string v1, "com.twitter.android"

    .line 55
    .line 56
    const-string v2, "com.google.android.apps.googlevoice"

    .line 57
    .line 58
    invoke-static {v2, v0, v1}, Lxaf;->r(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    sput-object v0, Ltkf;->d:Lxaf;

    .line 63
    .line 64
    const-string v7, "org.telegram.messenger"

    .line 65
    .line 66
    const-string v8, "com.whatsapp"

    .line 67
    .line 68
    const-string v0, "com.google.android.apps.dynamite"

    .line 69
    .line 70
    const-string v1, "com.instagram"

    .line 71
    .line 72
    const-string v2, "com.kakao.talk"

    .line 73
    .line 74
    const-string v3, "jp.naver.line.android"

    .line 75
    .line 76
    const-string v4, "org.thoughtcrime.securesms"

    .line 77
    .line 78
    const-string v5, "com.Slack"

    .line 79
    .line 80
    const-string v6, "com.snapchat.android"

    .line 81
    .line 82
    filled-new-array/range {v0 .. v8}, [Ljava/lang/String;

    .line 83
    .line 84
    .line 85
    move-result-object v6

    .line 86
    const-string v4, "com.facebook.mlite"

    .line 87
    .line 88
    const-string v5, "com.google.android.apps.hangouts"

    .line 89
    .line 90
    const-string v0, "com.google.android.apps.messaging"

    .line 91
    .line 92
    const-string v1, "com.discord"

    .line 93
    .line 94
    const-string v2, "com.google.android.apps.docs.editors.docs"

    .line 95
    .line 96
    const-string v3, "com.facebook.orca"

    .line 97
    .line 98
    invoke-static/range {v0 .. v6}, Lxaf;->u(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)Lxaf;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    sput-object v0, Ltkf;->e:Lxaf;

    .line 103
    .line 104
    return-void
.end method
