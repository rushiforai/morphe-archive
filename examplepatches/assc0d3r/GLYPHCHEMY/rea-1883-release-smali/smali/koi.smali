.class public final Lkoi;
.super Lipv;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Loki;

.field private final c:Landroid/content/Context;

.field private d:Lmvd;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/universaldictation/ui/WritingToolsVoiceReportingController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkoi;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Loki;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Lipv;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Lkoi;->d:Lmvd;

    .line 6
    .line 7
    iput-object p1, p0, Lkoi;->c:Landroid/content/Context;

    .line 8
    .line 9
    iput-object p2, p0, Lkoi;->b:Loki;

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final c(Lipu;Lipu;)V
    .locals 1

    .line 1
    iget-object p1, p1, Lipu;->b:Lips;

    .line 2
    .line 3
    sget-object v0, Lips;->i:Lips;

    .line 4
    .line 5
    if-ne p1, v0, :cond_0

    .line 6
    .line 7
    iget-object p1, p2, Lipu;->b:Lips;

    .line 8
    .line 9
    if-eq p1, v0, :cond_0

    .line 10
    .line 11
    iget-object p1, p0, Lkoi;->d:Lmvd;

    .line 12
    .line 13
    if-eqz p1, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0}, Lkoi;->f()V

    .line 16
    .line 17
    .line 18
    :cond_0
    return-void
.end method

.method public final f()V
    .locals 2

    .line 1
    iget-object v0, p0, Lkoi;->d:Lmvd;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const v1, 0x7f0b04fd

    .line 6
    .line 7
    .line 8
    iget-object v0, v0, Lmvd;->b:Ljava/lang/String;

    .line 9
    .line 10
    invoke-static {v1, v0}, Lmvr;->a(ILjava/lang/String;)V

    .line 11
    .line 12
    .line 13
    const/4 v0, 0x0

    .line 14
    iput-object v0, p0, Lkoi;->d:Lmvd;

    .line 15
    .line 16
    invoke-virtual {p0}, Lipv;->e()V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method final g()V
    .locals 5

    .line 1
    iget-object v0, p0, Lkoi;->c:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {}, Lmvd;->c()Lmuy;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    const v2, 0x7f140818

    .line 8
    .line 9
    .line 10
    invoke-virtual {v0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-virtual {v1, v0}, Lmuy;->l(Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    const v0, 0x7f140819

    .line 18
    .line 19
    .line 20
    invoke-virtual {v1, v0}, Lmuy;->h(I)V

    .line 21
    .line 22
    .line 23
    new-instance v0, Lkfa;

    .line 24
    .line 25
    const/16 v2, 0xe

    .line 26
    .line 27
    invoke-direct {v0, p0, v2}, Lkfa;-><init>(Ljava/lang/Object;I)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {v1, v0}, Lmuy;->q(Ljava/lang/Runnable;)V

    .line 31
    .line 32
    .line 33
    iget-object v0, p0, Lkoi;->b:Loki;

    .line 34
    .line 35
    invoke-virtual {v0}, Loki;->ay()Z

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    invoke-static {v0}, Lhwk;->a(Z)Z

    .line 40
    .line 41
    .line 42
    move-result v0

    .line 43
    const/4 v2, 0x1

    .line 44
    if-eq v2, v0, :cond_0

    .line 45
    .line 46
    const v0, 0x7f0e0825

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    const v0, 0x7f0e0826

    .line 51
    .line 52
    .line 53
    :goto_0
    const-string v2, "layout"

    .line 54
    .line 55
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    invoke-virtual {v1, v2, v0}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {v1}, Lmuy;->a()Lmvd;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    iput-object v0, p0, Lkoi;->d:Lmvd;

    .line 67
    .line 68
    const v1, 0x7f0b04fd

    .line 69
    .line 70
    .line 71
    invoke-static {v1, v0}, Lmvp;->a(ILmvd;)V

    .line 72
    .line 73
    .line 74
    sget-object v0, Lkoi;->a:Lxhg;

    .line 75
    .line 76
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    check-cast v0, Lxhd;

    .line 81
    .line 82
    const/16 v1, 0x31

    .line 83
    .line 84
    const-string v2, "WritingToolsVoiceReportingController.java"

    .line 85
    .line 86
    const-string v3, "com/google/android/apps/inputmethod/libs/universaldictation/ui/WritingToolsVoiceReportingController"

    .line 87
    .line 88
    const-string v4, "showButton"

    .line 89
    .line 90
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 91
    .line 92
    .line 93
    move-result-object v0

    .line 94
    check-cast v0, Lxhd;

    .line 95
    .line 96
    const-string v1, "WTv1: Done calling AddAccessPointNotification.notify()"

    .line 97
    .line 98
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 99
    .line 100
    .line 101
    sget-object v0, Lnqi;->b:Lnqi;

    .line 102
    .line 103
    invoke-virtual {p0, v0}, Lipv;->d(Ljava/util/concurrent/Executor;)V

    .line 104
    .line 105
    .line 106
    return-void
.end method
