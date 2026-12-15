.class final Lkub;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lojl;


# instance fields
.field public a:Lndy;

.field final synthetic b:Lkuc;


# direct methods
.method public constructor <init>(Lkuc;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkub;->b:Lkuc;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final m(Lojj;)Z
    .locals 6

    .line 1
    invoke-virtual {p1}, Lojj;->a()I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    const/16 v0, -0x273a

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    if-ne p1, v0, :cond_1

    .line 9
    .line 10
    sget-object p1, Lkuc;->a:Lxhg;

    .line 11
    .line 12
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Lxhd;

    .line 17
    .line 18
    const/16 v2, 0x98

    .line 19
    .line 20
    const-string v3, "com/google/android/apps/inputmethod/libs/voiceime/extension/VoiceImeExtension$4"

    .line 21
    .line 22
    const-string v4, "consumeEvent"

    .line 23
    .line 24
    const-string v5, "VoiceImeExtension.java"

    .line 25
    .line 26
    invoke-interface {v0, v3, v4, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    check-cast v0, Lxhd;

    .line 31
    .line 32
    const-string v2, "consuming LAUNCH_VOICE_IME [RD]"

    .line 33
    .line 34
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    invoke-static {}, Lpmj;->h()Z

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    if-eqz v0, :cond_1

    .line 42
    .line 43
    iget-object v0, p0, Lkub;->b:Lkuc;

    .line 44
    .line 45
    iget-object v0, v0, Lkuc;->h:Loki;

    .line 46
    .line 47
    invoke-virtual {v0}, Loki;->j()Landroid/content/Context;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    const/4 v1, 0x1

    .line 52
    :try_start_0
    invoke-static {v0}, Lpjw;->d(Landroid/content/Context;)Z

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    if-eqz v0, :cond_0

    .line 57
    .line 58
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 59
    .line 60
    .line 61
    move-result-object p1

    .line 62
    check-cast p1, Lxhd;

    .line 63
    .line 64
    const/16 v0, 0xa1

    .line 65
    .line 66
    invoke-interface {p1, v3, v4, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 67
    .line 68
    .line 69
    move-result-object p1

    .line 70
    check-cast p1, Lxhd;

    .line 71
    .line 72
    const-string v0, "System voice IME launched [RD]"

    .line 73
    .line 74
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 75
    .line 76
    .line 77
    goto :goto_0

    .line 78
    :catch_0
    :cond_0
    new-instance p1, Lkua;

    .line 79
    .line 80
    invoke-direct {p1, p0}, Lkua;-><init>(Lkub;)V

    .line 81
    .line 82
    .line 83
    iput-object p1, p0, Lkub;->a:Lndy;

    .line 84
    .line 85
    invoke-virtual {p1}, Lndy;->g()V

    .line 86
    .line 87
    .line 88
    iget-object p0, p0, Lkub;->b:Lkuc;

    .line 89
    .line 90
    sget-object p1, Lnds;->a:Lndt;

    .line 91
    .line 92
    iget-object p0, p0, Lkuc;->b:Landroid/content/Context;

    .line 93
    .line 94
    const-string v0, "VOICE_UNSUPPORTED"

    .line 95
    .line 96
    invoke-interface {p1, p0, v0}, Lndt;->a(Landroid/content/Context;Ljava/lang/String;)V

    .line 97
    .line 98
    .line 99
    :cond_1
    :goto_0
    return v1
.end method
