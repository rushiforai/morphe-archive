.class public final synthetic Ljuo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Ljuo;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 4

    .line 1
    iget p0, p0, Ljuo;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    packed-switch p0, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    sget-object p0, Lted;->a:Lxhg;

    .line 8
    .line 9
    goto :goto_2

    .line 10
    :pswitch_0
    sget-object p0, Lsxy;->a:Lxhg;

    .line 11
    .line 12
    goto :goto_2

    .line 13
    :pswitch_1
    sget-object p0, Lsxy;->a:Lxhg;

    .line 14
    .line 15
    goto :goto_2

    .line 16
    :pswitch_2
    sget-object p0, Lsxy;->a:Lxhg;

    .line 17
    .line 18
    goto :goto_2

    .line 19
    :pswitch_3
    const-string p0, "AUTOFILL_ACCESS_POINT_TOOLTIP"

    .line 20
    .line 21
    invoke-static {p0, v0, v0}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 22
    .line 23
    .line 24
    goto :goto_2

    .line 25
    :pswitch_4
    const-wide/32 v0, 0x927c0

    .line 26
    .line 27
    .line 28
    :try_start_0
    invoke-static {v0, v1}, Ljava/lang/Thread;->sleep(J)V
    :try_end_0
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_0

    .line 29
    .line 30
    .line 31
    goto :goto_0

    .line 32
    :catch_0
    move-exception p0

    .line 33
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    invoke-virtual {v0}, Ljava/lang/Thread;->interrupt()V

    .line 38
    .line 39
    .line 40
    const-class v0, Lmof;

    .line 41
    .line 42
    monitor-enter v0

    .line 43
    :try_start_1
    sget-object v1, Lmof;->b:Ljava/lang/Thread;

    .line 44
    .line 45
    if-eqz v1, :cond_0

    .line 46
    .line 47
    invoke-virtual {v1}, Ljava/lang/Thread;->isAlive()Z

    .line 48
    .line 49
    .line 50
    move-result v1

    .line 51
    if-eqz v1, :cond_0

    .line 52
    .line 53
    const-string v1, "AppDoctorRestartUtil"

    .line 54
    .line 55
    const-string v2, "Interrupted. Not restarting process"

    .line 56
    .line 57
    invoke-static {v1, v2, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 58
    .line 59
    .line 60
    monitor-exit v0

    .line 61
    goto :goto_2

    .line 62
    :cond_0
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 63
    :goto_0
    invoke-static {}, Lmof;->b()V

    .line 64
    .line 65
    .line 66
    goto :goto_2

    .line 67
    :goto_1
    :try_start_2
    monitor-exit v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 68
    throw p0

    .line 69
    :catchall_0
    move-exception p0

    .line 70
    goto :goto_1

    .line 71
    :pswitch_5
    const-string p0, "VOICE_MINIMIZE_TOOLTIP"

    .line 72
    .line 73
    invoke-static {p0, v0, v0}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 74
    .line 75
    .line 76
    goto :goto_2

    .line 77
    :pswitch_6
    sget-object p0, Lket;->b:Lxhg;

    .line 78
    .line 79
    new-instance p0, Lkej;

    .line 80
    .line 81
    const/4 v0, 0x0

    .line 82
    invoke-direct {p0, v0, v0, v0}, Lkej;-><init>(ZZZ)V

    .line 83
    .line 84
    .line 85
    invoke-static {p0}, Lkek;->a(Lkej;)V

    .line 86
    .line 87
    .line 88
    goto :goto_2

    .line 89
    :pswitch_7
    sget-object p0, Ljzn;->b:Ljzn;

    .line 90
    .line 91
    iget-object p0, p0, Ljzn;->l:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 92
    .line 93
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 94
    .line 95
    .line 96
    goto :goto_2

    .line 97
    :pswitch_8
    sget-object p0, Ljto;->a:Lxhg;

    .line 98
    .line 99
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    check-cast p0, Lxhd;

    .line 104
    .line 105
    const-string v0, "com/google/android/apps/inputmethod/libs/search/sticker/StickerSimplifiedController"

    .line 106
    .line 107
    const-string v1, "createBrowseSearchConfig"

    .line 108
    .line 109
    const/16 v2, 0x31c

    .line 110
    .line 111
    const-string v3, "StickerSimplifiedController.java"

    .line 112
    .line 113
    invoke-interface {p0, v0, v1, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 114
    .line 115
    .line 116
    move-result-object p0

    .line 117
    check-cast p0, Lxhd;

    .line 118
    .line 119
    const-string v0, "Clicking back icon in the browse status shouldn\'t happen"

    .line 120
    .line 121
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 122
    .line 123
    .line 124
    :goto_2
    :pswitch_9
    return-void

    .line 125
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_9
        :pswitch_6
        :pswitch_9
        :pswitch_9
        :pswitch_9
        :pswitch_9
        :pswitch_5
        :pswitch_9
        :pswitch_9
        :pswitch_4
        :pswitch_3
        :pswitch_9
        :pswitch_9
        :pswitch_9
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
