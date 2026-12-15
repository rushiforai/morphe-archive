.class public final enum Lkte;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lkte;

.field public static final enum b:Lkte;

.field public static final enum c:Lkte;

.field public static final enum d:Lkte;

.field public static final enum e:Lkte;

.field public static final enum f:Lkte;

.field public static final enum g:Lkte;

.field public static final enum h:Lkte;

.field private static final synthetic i:[Lkte;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lkte;

    .line 2
    .line 3
    const-string v1, "AUDIO"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lkte;->a:Lkte;

    .line 10
    .line 11
    const/16 v1, 0x8

    .line 12
    .line 13
    new-array v1, v1, [Lkte;

    .line 14
    .line 15
    aput-object v0, v1, v2

    .line 16
    .line 17
    new-instance v0, Lkte;

    .line 18
    .line 19
    const-string v2, "NETWORK"

    .line 20
    .line 21
    const/4 v3, 0x1

    .line 22
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lkte;->b:Lkte;

    .line 26
    .line 27
    aput-object v0, v1, v3

    .line 28
    .line 29
    new-instance v0, Lkte;

    .line 30
    .line 31
    const-string v2, "SERVER_PROTOCOL"

    .line 32
    .line 33
    const/4 v3, 0x2

    .line 34
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 35
    .line 36
    .line 37
    sput-object v0, Lkte;->c:Lkte;

    .line 38
    .line 39
    aput-object v0, v1, v3

    .line 40
    .line 41
    new-instance v0, Lkte;

    .line 42
    .line 43
    const-string v2, "SERVER_QUOTA_DRAINED"

    .line 44
    .line 45
    const/4 v3, 0x3

    .line 46
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 47
    .line 48
    .line 49
    sput-object v0, Lkte;->d:Lkte;

    .line 50
    .line 51
    aput-object v0, v1, v3

    .line 52
    .line 53
    new-instance v0, Lkte;

    .line 54
    .line 55
    const-string v2, "OTHER"

    .line 56
    .line 57
    const/4 v3, 0x4

    .line 58
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 59
    .line 60
    .line 61
    sput-object v0, Lkte;->e:Lkte;

    .line 62
    .line 63
    aput-object v0, v1, v3

    .line 64
    .line 65
    new-instance v0, Lkte;

    .line 66
    .line 67
    const-string v2, "AUDIO_FOCUS_FAILURE"

    .line 68
    .line 69
    const/4 v3, 0x5

    .line 70
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 71
    .line 72
    .line 73
    sput-object v0, Lkte;->f:Lkte;

    .line 74
    .line 75
    aput-object v0, v1, v3

    .line 76
    .line 77
    new-instance v0, Lkte;

    .line 78
    .line 79
    const-string v2, "NO_SPEECH_DETECTED"

    .line 80
    .line 81
    const/4 v3, 0x6

    .line 82
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 83
    .line 84
    .line 85
    sput-object v0, Lkte;->g:Lkte;

    .line 86
    .line 87
    aput-object v0, v1, v3

    .line 88
    .line 89
    new-instance v0, Lkte;

    .line 90
    .line 91
    const-string v2, "SYSTEM_SILENCED"

    .line 92
    .line 93
    const/4 v3, 0x7

    .line 94
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 95
    .line 96
    .line 97
    sput-object v0, Lkte;->h:Lkte;

    .line 98
    .line 99
    aput-object v0, v1, v3

    .line 100
    .line 101
    sput-object v1, Lkte;->i:[Lkte;

    .line 102
    .line 103
    return-void
.end method

.method public static values()[Lkte;
    .locals 1

    .line 1
    sget-object v0, Lkte;->i:[Lkte;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lkte;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lkte;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()Lsna;
    .locals 1

    .line 1
    invoke-virtual {p0}, Lkte;->ordinal()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    packed-switch p0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    new-instance p0, Ljava/lang/RuntimeException;

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    invoke-direct {p0, v0, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 12
    .line 13
    .line 14
    throw p0

    .line 15
    :pswitch_0
    sget-object p0, Lsna;->m:Lsna;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :pswitch_1
    sget-object p0, Lsna;->T:Lsna;

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :pswitch_2
    sget-object p0, Lsna;->h:Lsna;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :pswitch_3
    sget-object p0, Lsna;->d:Lsna;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :pswitch_4
    sget-object p0, Lsna;->V:Lsna;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :pswitch_5
    sget-object p0, Lsna;->f:Lsna;

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :pswitch_6
    sget-object p0, Lsna;->e:Lsna;

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :pswitch_7
    sget-object p0, Lsna;->g:Lsna;

    .line 37
    .line 38
    :goto_0
    return-object p0

    .line 39
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
