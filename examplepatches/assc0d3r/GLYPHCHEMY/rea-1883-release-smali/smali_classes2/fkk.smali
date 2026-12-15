.class public final Lfkk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;
.implements Lkth;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Lsmi;

.field public final d:Lfkd;

.field public volatile e:Lktf;

.field public f:Ljava/io/InputStream;

.field public g:Lsmd;

.field public final h:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final i:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final j:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public volatile k:Lycb;

.field public l:Ltli;

.field public final m:Lslz;

.field private final n:Ljava/util/concurrent/atomic/AtomicBoolean;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteRecognizer"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfkk;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lsmi;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lfkk;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 11
    .line 12
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 13
    .line 14
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Lfkk;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 18
    .line 19
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 20
    .line 21
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 22
    .line 23
    .line 24
    iput-object v0, p0, Lfkk;->j:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 25
    .line 26
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 27
    .line 28
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 29
    .line 30
    .line 31
    iput-object v0, p0, Lfkk;->n:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 32
    .line 33
    new-instance v0, Lslz;

    .line 34
    .line 35
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 36
    .line 37
    .line 38
    iput-object v0, p0, Lfkk;->m:Lslz;

    .line 39
    .line 40
    iput-object p1, p0, Lfkk;->b:Landroid/content/Context;

    .line 41
    .line 42
    iput-object p2, p0, Lfkk;->c:Lsmi;

    .line 43
    .line 44
    new-instance p2, Lfkd;

    .line 45
    .line 46
    invoke-direct {p2, p1}, Lfkd;-><init>(Landroid/content/Context;)V

    .line 47
    .line 48
    .line 49
    iput-object p2, p0, Lfkk;->d:Lfkd;

    .line 50
    .line 51
    return-void
.end method

.method public static b(Lktt;)Lwyx;
    .locals 2

    .line 1
    iget-object p0, p0, Lktt;->c:Ljava/util/Collection;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Ljava/util/Collection;->isEmpty()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    new-instance v0, Leqt;

    .line 16
    .line 17
    const/16 v1, 0x14

    .line 18
    .line 19
    invoke-direct {v0, v1}, Leqt;-><init>(I)V

    .line 20
    .line 21
    .line 22
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    invoke-interface {p0}, Lj$/util/stream/Stream;->distinct()Lj$/util/stream/Stream;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 31
    .line 32
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    check-cast p0, Lwyx;

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    sget-object p0, Lxed;->a:Lwyx;

    .line 40
    .line 41
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final a()Lktg;
    .locals 0

    .line 1
    sget-object p0, Lktg;->c:Lktg;

    .line 2
    .line 3
    return-object p0
.end method

.method public final c()V
    .locals 7

    .line 1
    invoke-virtual {p0}, Lfkk;->k()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lfkk;->f:Ljava/io/InputStream;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    :try_start_0
    invoke-virtual {v0}, Ljava/io/InputStream;->close()V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 9
    .line 10
    .line 11
    goto :goto_0

    .line 12
    :catch_0
    move-exception v0

    .line 13
    move-object v6, v0

    .line 14
    sget-object v0, Lfkk;->a:Lxhg;

    .line 15
    .line 16
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    const/16 v4, 0x1fe

    .line 21
    .line 22
    const-string v5, "JetsonLiteRecognizer.java"

    .line 23
    .line 24
    const-string v1, "Failed to close input stream [Lite]"

    .line 25
    .line 26
    const-string v2, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteRecognizer"

    .line 27
    .line 28
    const-string v3, "closeInputStream"

    .line 29
    .line 30
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 31
    .line 32
    .line 33
    :goto_0
    const/4 v0, 0x0

    .line 34
    iput-object v0, p0, Lfkk;->f:Ljava/io/InputStream;

    .line 35
    .line 36
    :cond_0
    return-void
.end method

.method public final close()V
    .locals 5

    .line 1
    sget-object v0, Lfkk;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x14c

    .line 10
    .line 11
    const-string v2, "JetsonLiteRecognizer.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteRecognizer"

    .line 14
    .line 15
    const-string v4, "close"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "close() [Lite]"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {p0}, Lfkk;->g()V

    .line 29
    .line 30
    .line 31
    return-void
.end method

.method public final d(Ljava/lang/Throwable;Lktf;)V
    .locals 10

    .line 1
    invoke-virtual {p0}, Lfkk;->c()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lfkk;->h()V

    .line 5
    .line 6
    .line 7
    instance-of v0, p1, Ljava/util/concurrent/CancellationException;

    .line 8
    .line 9
    const-string v1, "handleRecognitionFailure"

    .line 10
    .line 11
    const-string v2, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteRecognizer"

    .line 12
    .line 13
    const-string v8, "JetsonLiteRecognizer.java"

    .line 14
    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    sget-object p0, Lfkk;->a:Lxhg;

    .line 18
    .line 19
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    check-cast p0, Lxhd;

    .line 24
    .line 25
    const/16 p1, 0x1e8

    .line 26
    .line 27
    invoke-interface {p0, v2, v1, p1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    check-cast p0, Lxhd;

    .line 32
    .line 33
    const-string p1, "JetsonLite recognition session was cancelled [Lite]."

    .line 34
    .line 35
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    goto :goto_1

    .line 39
    :cond_0
    iget-object p0, p0, Lfkk;->n:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 40
    .line 41
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 42
    .line 43
    .line 44
    move-result p0

    .line 45
    sget-object v0, Lfkk;->a:Lxhg;

    .line 46
    .line 47
    if-eqz p0, :cond_1

    .line 48
    .line 49
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    check-cast p0, Lxhd;

    .line 54
    .line 55
    const/16 p1, 0x1ec

    .line 56
    .line 57
    invoke-interface {p0, v2, v1, p1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    check-cast p0, Lxhd;

    .line 62
    .line 63
    const-string p1, "Ignoring recognition failure after at-start silence was handled [Lite]."

    .line 64
    .line 65
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    goto :goto_1

    .line 69
    :cond_1
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 70
    .line 71
    .line 72
    move-result-object v3

    .line 73
    const-string v6, "handleRecognitionFailure"

    .line 74
    .line 75
    const/16 v7, 0x1f0

    .line 76
    .line 77
    const-string v4, "Error during JetsonLite recognition [Lite]."

    .line 78
    .line 79
    const-string v5, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteRecognizer"

    .line 80
    .line 81
    move-object v9, p1

    .line 82
    invoke-static/range {v3 .. v9}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 83
    .line 84
    .line 85
    instance-of p0, v9, Lfjv;

    .line 86
    .line 87
    sget-object p1, Lkte;->e:Lkte;

    .line 88
    .line 89
    if-eqz p0, :cond_2

    .line 90
    .line 91
    move-object p1, v9

    .line 92
    check-cast p1, Lfjv;

    .line 93
    .line 94
    iget-object p0, p1, Lfjv;->a:Lvli;

    .line 95
    .line 96
    invoke-virtual {p0}, Lvli;->ordinal()I

    .line 97
    .line 98
    .line 99
    move-result p0

    .line 100
    packed-switch p0, :pswitch_data_0

    .line 101
    .line 102
    .line 103
    :pswitch_0
    sget-object p1, Lkte;->c:Lkte;

    .line 104
    .line 105
    goto :goto_0

    .line 106
    :pswitch_1
    sget-object p1, Lkte;->c:Lkte;

    .line 107
    .line 108
    goto :goto_0

    .line 109
    :pswitch_2
    sget-object p1, Lkte;->f:Lkte;

    .line 110
    .line 111
    goto :goto_0

    .line 112
    :pswitch_3
    sget-object p1, Lkte;->a:Lkte;

    .line 113
    .line 114
    goto :goto_0

    .line 115
    :pswitch_4
    sget-object p1, Lkte;->b:Lkte;

    .line 116
    .line 117
    goto :goto_0

    .line 118
    :pswitch_5
    sget-object p1, Lkte;->g:Lkte;

    .line 119
    .line 120
    :cond_2
    :goto_0
    invoke-interface {p2, p1}, Lktf;->b(Lkte;)V

    .line 121
    .line 122
    .line 123
    :goto_1
    return-void

    .line 124
    nop

    .line 125
    :pswitch_data_0
    .packed-switch 0x2
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_3
        :pswitch_0
        :pswitch_1
        :pswitch_0
        :pswitch_1
        :pswitch_1
        :pswitch_1
    .end packed-switch
.end method

.method public final e()V
    .locals 4

    .line 1
    iget-object v0, p0, Lfkk;->e:Lktf;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lfkk;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 6
    .line 7
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    iget-object p0, p0, Lfkk;->n:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 14
    .line 15
    const/4 v1, 0x0

    .line 16
    const/4 v2, 0x1

    .line 17
    invoke-virtual {p0, v1, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    if-eqz p0, :cond_1

    .line 22
    .line 23
    sget-object p0, Lkte;->h:Lkte;

    .line 24
    .line 25
    invoke-interface {v0, p0}, Lktf;->b(Lkte;)V

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    sget-object p0, Lfkk;->a:Lxhg;

    .line 30
    .line 31
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    check-cast p0, Lxhd;

    .line 36
    .line 37
    const/16 v0, 0x22c

    .line 38
    .line 39
    const-string v1, "JetsonLiteRecognizer.java"

    .line 40
    .line 41
    const-string v2, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteRecognizer"

    .line 42
    .line 43
    const-string v3, "handleSilencedAtStart"

    .line 44
    .line 45
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    check-cast p0, Lxhd;

    .line 50
    .line 51
    const-string v0, "Ignoring at-start silence: recognizer is not listening [Lite]"

    .line 52
    .line 53
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    :cond_1
    :goto_0
    return-void
.end method

.method public final f()V
    .locals 2

    .line 1
    iget-object v0, p0, Lfkk;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Lfkk;->j:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 8
    .line 9
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Lfkk;->n:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 13
    .line 14
    invoke-virtual {p0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final g()V
    .locals 5

    .line 1
    sget-object v0, Lfkk;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x144

    .line 10
    .line 11
    const-string v2, "JetsonLiteRecognizer.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteRecognizer"

    .line 14
    .line 15
    const-string v4, "shutdown"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "shutdown() [Lite]"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {p0}, Lfkk;->j()V

    .line 29
    .line 30
    .line 31
    iget-object v0, p0, Lfkk;->m:Lslz;

    .line 32
    .line 33
    invoke-virtual {v0}, Lslz;->c()V

    .line 34
    .line 35
    .line 36
    iget-object p0, p0, Lfkk;->d:Lfkd;

    .line 37
    .line 38
    invoke-virtual {p0}, Lfkd;->close()V

    .line 39
    .line 40
    .line 41
    return-void
.end method

.method public final h()V
    .locals 2

    .line 1
    iget-object v0, p0, Lfkk;->l:Ltli;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-virtual {v0, v1}, Ltli;->a(Z)Lycb;

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lfkk;->l:Ltli;

    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final i(Lsna;)V
    .locals 5

    .line 1
    sget-object v0, Lfkk;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x12f

    .line 10
    .line 11
    const-string v2, "JetsonLiteRecognizer.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteRecognizer"

    .line 14
    .line 15
    const-string v4, "stopListening"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "stopListening(): %s [Lite]"

    .line 24
    .line 25
    invoke-virtual {p1}, Lsna;->name()Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    invoke-interface {v0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    iget-object p1, p0, Lfkk;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 33
    .line 34
    const/4 v0, 0x0

    .line 35
    invoke-virtual {p1, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {p0}, Lfkk;->c()V

    .line 39
    .line 40
    .line 41
    invoke-virtual {p0}, Lfkk;->h()V

    .line 42
    .line 43
    .line 44
    iget-object p1, p0, Lfkk;->e:Lktf;

    .line 45
    .line 46
    if-eqz p1, :cond_0

    .line 47
    .line 48
    iget-object p0, p0, Lfkk;->e:Lktf;

    .line 49
    .line 50
    invoke-interface {p0}, Lktf;->h()V

    .line 51
    .line 52
    .line 53
    :cond_0
    return-void
.end method

.method public final j()V
    .locals 5

    .line 1
    sget-object v0, Lfkk;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x13a

    .line 10
    .line 11
    const-string v2, "JetsonLiteRecognizer.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteRecognizer"

    .line 14
    .line 15
    const-string v4, "stopRecognition"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "stopRecognition() [Lite]"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    iget-object v0, p0, Lfkk;->k:Lycb;

    .line 29
    .line 30
    if-eqz v0, :cond_0

    .line 31
    .line 32
    iget-object v0, p0, Lfkk;->k:Lycb;

    .line 33
    .line 34
    const/4 v1, 0x0

    .line 35
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 36
    .line 37
    .line 38
    const/4 v0, 0x0

    .line 39
    iput-object v0, p0, Lfkk;->k:Lycb;

    .line 40
    .line 41
    :cond_0
    sget-object v0, Lsna;->R:Lsna;

    .line 42
    .line 43
    invoke-virtual {p0, v0}, Lfkk;->i(Lsna;)V

    .line 44
    .line 45
    .line 46
    return-void
.end method

.method public final k()V
    .locals 1

    .line 1
    iget-object v0, p0, Lfkk;->g:Lsmd;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lsmd;->c()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lfkk;->g:Lsmd;

    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final l()[B
    .locals 0

    .line 1
    iget-object p0, p0, Lfkk;->m:Lslz;

    .line 2
    .line 3
    invoke-virtual {p0}, Lslz;->l()[B

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final m(Lsme;)[B
    .locals 0

    .line 1
    iget-object p0, p0, Lfkk;->m:Lslz;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lslz;->m(Lsme;)[B

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final n([BLktt;Lksl;Lktf;)V
    .locals 7

    .line 1
    sget-object p3, Lfkk;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {p3}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object p3

    .line 7
    check-cast p3, Lxhd;

    .line 8
    .line 9
    const/16 v0, 0x178

    .line 10
    .line 11
    const-string v1, "JetsonLiteRecognizer.java"

    .line 12
    .line 13
    const-string v2, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteRecognizer"

    .line 14
    .line 15
    const-string v3, "retryBatchRecognition"

    .line 16
    .line 17
    invoke-interface {p3, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object p3

    .line 21
    check-cast p3, Lxhd;

    .line 22
    .line 23
    const-string v0, "retryBatchRecognition() [Lite]"

    .line 24
    .line 25
    invoke-interface {p3, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    iput-object p4, p0, Lfkk;->e:Lktf;

    .line 29
    .line 30
    iget-object p3, p0, Lfkk;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 31
    .line 32
    const/4 v0, 0x1

    .line 33
    invoke-virtual {p3, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 34
    .line 35
    .line 36
    sget-object p3, Lnqi;->a:Lnqi;

    .line 37
    .line 38
    new-instance v0, Lew;

    .line 39
    .line 40
    const/16 v5, 0xc

    .line 41
    .line 42
    const/4 v6, 0x0

    .line 43
    move-object v1, p0

    .line 44
    move-object v4, p1

    .line 45
    move-object v3, p2

    .line 46
    move-object v2, p4

    .line 47
    invoke-direct/range {v0 .. v6}, Lew;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 48
    .line 49
    .line 50
    invoke-interface {p3, v0}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 51
    .line 52
    .line 53
    return-void
.end method

.method public final o(Lktt;Lksl;Lktf;)V
    .locals 6

    .line 1
    sget-object v0, Lfkk;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Lxhd;

    .line 8
    .line 9
    const/16 v2, 0x6c

    .line 10
    .line 11
    const-string v3, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteRecognizer"

    .line 12
    .line 13
    const-string v4, "startRecognition"

    .line 14
    .line 15
    const-string v5, "JetsonLiteRecognizer.java"

    .line 16
    .line 17
    invoke-interface {v1, v3, v4, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lxhd;

    .line 22
    .line 23
    const-string v2, "startRecognition() [Lite]"

    .line 24
    .line 25
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sget-object v1, Lndf;->P:Lomh;

    .line 29
    .line 30
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v1

    .line 34
    check-cast v1, Ljava/lang/Boolean;

    .line 35
    .line 36
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    iget-object v2, p0, Lfkk;->m:Lslz;

    .line 41
    .line 42
    invoke-virtual {v2, v1}, Lslz;->d(Z)V

    .line 43
    .line 44
    .line 45
    iput-object p3, p0, Lfkk;->e:Lktf;

    .line 46
    .line 47
    iget-object v1, p0, Lfkk;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 48
    .line 49
    const/4 v2, 0x1

    .line 50
    invoke-virtual {v1, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 51
    .line 52
    .line 53
    invoke-virtual {p2}, Lksl;->e()Z

    .line 54
    .line 55
    .line 56
    move-result v2

    .line 57
    if-eqz v2, :cond_0

    .line 58
    .line 59
    invoke-virtual {p2}, Lksl;->g()Z

    .line 60
    .line 61
    .line 62
    move-result v2

    .line 63
    if-eqz v2, :cond_0

    .line 64
    .line 65
    sget-object p2, Lnqi;->a:Lnqi;

    .line 66
    .line 67
    new-instance v0, Lfeu;

    .line 68
    .line 69
    const/4 v4, 0x3

    .line 70
    const/4 v5, 0x0

    .line 71
    move-object v1, p0

    .line 72
    move-object v3, p1

    .line 73
    move-object v2, p3

    .line 74
    invoke-direct/range {v0 .. v5}, Lfeu;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 75
    .line 76
    .line 77
    invoke-interface {p2, v0}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 78
    .line 79
    .line 80
    goto :goto_0

    .line 81
    :cond_0
    move-object v2, p3

    .line 82
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    check-cast p0, Lxhd;

    .line 87
    .line 88
    const/16 p1, 0x73

    .line 89
    .line 90
    invoke-interface {p0, v3, v4, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 91
    .line 92
    .line 93
    move-result-object p0

    .line 94
    check-cast p0, Lxhd;

    .line 95
    .line 96
    const-string p1, "startRecognition(): Cannot run with %s [Lite]"

    .line 97
    .line 98
    invoke-interface {p0, p1, p2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 99
    .line 100
    .line 101
    const/4 p0, 0x0

    .line 102
    invoke-virtual {v1, p0}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 103
    .line 104
    .line 105
    invoke-interface {v2}, Lktf;->f()V

    .line 106
    .line 107
    .line 108
    :goto_0
    return-void
.end method

.method public final p(Ldir;)V
    .locals 5

    .line 1
    iget-object v0, p0, Lfkk;->n:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    sget-object p0, Lfkk;->a:Lxhg;

    .line 10
    .line 11
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Lxhd;

    .line 16
    .line 17
    const/16 p1, 0x105

    .line 18
    .line 19
    const-string v0, "JetsonLiteRecognizer.java"

    .line 20
    .line 21
    const-string v1, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteRecognizer"

    .line 22
    .line 23
    const-string v2, "handleResult"

    .line 24
    .line 25
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Lxhd;

    .line 30
    .line 31
    const-string p1, "Ignoring result after at-start silence was handled [Lite]."

    .line 32
    .line 33
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    return-void

    .line 37
    :cond_0
    iget-object p0, p0, Lfkk;->e:Lktf;

    .line 38
    .line 39
    if-eqz p0, :cond_1

    .line 40
    .line 41
    sget-object v0, Labia;->a:Labia;

    .line 42
    .line 43
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    sget-object v1, Labju;->c:Labju;

    .line 48
    .line 49
    invoke-virtual {v0}, Laawz;->O()V

    .line 50
    .line 51
    .line 52
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 53
    .line 54
    check-cast v2, Labia;

    .line 55
    .line 56
    invoke-virtual {v1}, Labju;->a()I

    .line 57
    .line 58
    .line 59
    move-result v1

    .line 60
    iput v1, v2, Labia;->c:I

    .line 61
    .line 62
    iget v1, v2, Labia;->b:I

    .line 63
    .line 64
    const/4 v3, 0x1

    .line 65
    or-int/2addr v1, v3

    .line 66
    iput v1, v2, Labia;->b:I

    .line 67
    .line 68
    iget-object p1, p1, Ldir;->a:Ljava/lang/Object;

    .line 69
    .line 70
    invoke-virtual {v0}, Laawz;->O()V

    .line 71
    .line 72
    .line 73
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 74
    .line 75
    check-cast v1, Labia;

    .line 76
    .line 77
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    iget v2, v1, Labia;->b:I

    .line 81
    .line 82
    or-int/lit8 v2, v2, 0x8

    .line 83
    .line 84
    iput v2, v1, Labia;->b:I

    .line 85
    .line 86
    move-object v2, p1

    .line 87
    check-cast v2, Ljava/lang/String;

    .line 88
    .line 89
    iput-object v2, v1, Labia;->d:Ljava/lang/String;

    .line 90
    .line 91
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    check-cast v0, Labia;

    .line 96
    .line 97
    sget-object v1, Labib;->a:Labib;

    .line 98
    .line 99
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 100
    .line 101
    .line 102
    move-result-object v1

    .line 103
    invoke-virtual {v1}, Laawz;->O()V

    .line 104
    .line 105
    .line 106
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 107
    .line 108
    check-cast v4, Labib;

    .line 109
    .line 110
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    iget p1, v4, Labib;->b:I

    .line 114
    .line 115
    or-int/2addr p1, v3

    .line 116
    iput p1, v4, Labib;->b:I

    .line 117
    .line 118
    iput-object v2, v4, Labib;->c:Ljava/lang/String;

    .line 119
    .line 120
    invoke-virtual {v1}, Laawz;->O()V

    .line 121
    .line 122
    .line 123
    iget-object p1, v1, Laawz;->b:Laaxe;

    .line 124
    .line 125
    check-cast p1, Labib;

    .line 126
    .line 127
    iget v2, p1, Labib;->b:I

    .line 128
    .line 129
    or-int/lit8 v2, v2, 0x2

    .line 130
    .line 131
    iput v2, p1, Labib;->b:I

    .line 132
    .line 133
    iput-boolean v3, p1, Labib;->d:Z

    .line 134
    .line 135
    invoke-virtual {v1}, Laawz;->O()V

    .line 136
    .line 137
    .line 138
    iget-object p1, v1, Laawz;->b:Laaxe;

    .line 139
    .line 140
    check-cast p1, Labib;

    .line 141
    .line 142
    iget v2, p1, Labib;->b:I

    .line 143
    .line 144
    or-int/lit8 v2, v2, 0x10

    .line 145
    .line 146
    iput v2, p1, Labib;->b:I

    .line 147
    .line 148
    const-wide/high16 v2, 0x3ff0000000000000L    # 1.0

    .line 149
    .line 150
    iput-wide v2, p1, Labib;->g:D

    .line 151
    .line 152
    invoke-virtual {v1}, Laawz;->O()V

    .line 153
    .line 154
    .line 155
    iget-object p1, v1, Laawz;->b:Laaxe;

    .line 156
    .line 157
    check-cast p1, Labib;

    .line 158
    .line 159
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 160
    .line 161
    .line 162
    iput-object v0, p1, Labib;->j:Labia;

    .line 163
    .line 164
    iget v0, p1, Labib;->b:I

    .line 165
    .line 166
    or-int/lit8 v0, v0, 0x40

    .line 167
    .line 168
    iput v0, p1, Labib;->b:I

    .line 169
    .line 170
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 171
    .line 172
    .line 173
    move-result-object p1

    .line 174
    check-cast p1, Labib;

    .line 175
    .line 176
    sget-object v0, Labhx;->a:Labhx;

    .line 177
    .line 178
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 179
    .line 180
    .line 181
    move-result-object v0

    .line 182
    invoke-virtual {v0, p1}, Laawz;->cL(Labib;)V

    .line 183
    .line 184
    .line 185
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 186
    .line 187
    .line 188
    move-result-object p1

    .line 189
    check-cast p1, Labhx;

    .line 190
    .line 191
    invoke-interface {p0, p1}, Lktf;->k(Labhx;)V

    .line 192
    .line 193
    .line 194
    invoke-interface {p0}, Lktf;->j()V

    .line 195
    .line 196
    .line 197
    :cond_1
    return-void
.end method
