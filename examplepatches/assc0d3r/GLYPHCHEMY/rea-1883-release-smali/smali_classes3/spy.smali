.class public final Lspy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ltfo;


# static fields
.field public static final a:Lxhg;

.field public static final b:I

.field public static final c:I

.field public static final q:Lswa;


# instance fields
.field public final d:Ltea;

.field public final e:Ladci;

.field public final f:Landroid/content/Context;

.field public final g:Ljava/util/concurrent/Executor;

.field public final h:Ljava/util/Queue;

.field public final i:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final j:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final k:Ljava/util/concurrent/atomic/AtomicReference;

.field public final l:Ljava/util/concurrent/atomic/AtomicReference;

.field public final m:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public n:Ltli;

.field public final o:Ljava/lang/String;

.field public final p:Lsqt;

.field private final r:Ljava/util/concurrent/Executor;

.field private final s:J


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lswa;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lspy;->q:Lswa;

    .line 7
    .line 8
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/AudioSession"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Lspy;->a:Lxhg;

    .line 15
    .line 16
    const/16 v0, 0x96

    .line 17
    .line 18
    sput v0, Lspy;->b:I

    .line 19
    .line 20
    sput v0, Lspy;->c:I

    .line 21
    .line 22
    return-void
.end method

.method public constructor <init>(Lsl;Ltea;Lsqt;Ladci;Ljava/util/concurrent/Executor;Landroid/content/Context;)V
    .locals 1

    .line 1
    const-string v0, "debugIdSequence"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "dictationLogger"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "lightweightScope"

    .line 12
    .line 13
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 17
    .line 18
    .line 19
    iput-object p2, p0, Lspy;->d:Ltea;

    .line 20
    .line 21
    iput-object p3, p0, Lspy;->p:Lsqt;

    .line 22
    .line 23
    iput-object p4, p0, Lspy;->e:Ladci;

    .line 24
    .line 25
    iput-object p5, p0, Lspy;->r:Ljava/util/concurrent/Executor;

    .line 26
    .line 27
    iput-object p6, p0, Lspy;->f:Landroid/content/Context;

    .line 28
    .line 29
    iget-object p1, p1, Lsl;->a:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast p1, Ljava/util/concurrent/atomic/AtomicLong;

    .line 32
    .line 33
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicLong;->getAndIncrement()J

    .line 34
    .line 35
    .line 36
    move-result-wide p1

    .line 37
    iput-wide p1, p0, Lspy;->s:J

    .line 38
    .line 39
    new-instance p3, Lycn;

    .line 40
    .line 41
    invoke-direct {p3, p5}, Lycn;-><init>(Ljava/util/concurrent/Executor;)V

    .line 42
    .line 43
    .line 44
    iput-object p3, p0, Lspy;->g:Ljava/util/concurrent/Executor;

    .line 45
    .line 46
    sget p3, Lspy;->b:I

    .line 47
    .line 48
    new-instance p4, Lwxm;

    .line 49
    .line 50
    invoke-direct {p4, p3}, Lwxm;-><init>(I)V

    .line 51
    .line 52
    .line 53
    iput-object p4, p0, Lspy;->h:Ljava/util/Queue;

    .line 54
    .line 55
    new-instance p3, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 56
    .line 57
    const/4 p4, 0x0

    .line 58
    invoke-direct {p3, p4}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 59
    .line 60
    .line 61
    iput-object p3, p0, Lspy;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 62
    .line 63
    new-instance p3, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 64
    .line 65
    invoke-direct {p3, p4}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 66
    .line 67
    .line 68
    iput-object p3, p0, Lspy;->j:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 69
    .line 70
    new-instance p3, Ljava/util/concurrent/atomic/AtomicReference;

    .line 71
    .line 72
    sget-object p5, Lkyd;->a:Lkyd;

    .line 73
    .line 74
    invoke-direct {p3, p5}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 75
    .line 76
    .line 77
    iput-object p3, p0, Lspy;->k:Ljava/util/concurrent/atomic/AtomicReference;

    .line 78
    .line 79
    new-instance p3, Ljava/util/concurrent/atomic/AtomicReference;

    .line 80
    .line 81
    invoke-direct {p3}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    .line 82
    .line 83
    .line 84
    iput-object p3, p0, Lspy;->l:Ljava/util/concurrent/atomic/AtomicReference;

    .line 85
    .line 86
    new-instance p3, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 87
    .line 88
    invoke-direct {p3, p4}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 89
    .line 90
    .line 91
    iput-object p3, p0, Lspy;->m:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 92
    .line 93
    new-instance p3, Ljava/lang/StringBuilder;

    .line 94
    .line 95
    const-string p4, "AudioSession#"

    .line 96
    .line 97
    invoke-direct {p3, p4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 98
    .line 99
    .line 100
    invoke-virtual {p3, p1, p2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 101
    .line 102
    .line 103
    invoke-virtual {p3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 104
    .line 105
    .line 106
    move-result-object p1

    .line 107
    iput-object p1, p0, Lspy;->o:Ljava/lang/String;

    .line 108
    .line 109
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 5

    .line 1
    sget-object v0, Lspy;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/16 v1, 0x88

    .line 8
    .line 9
    const-string v2, "AudioSession.kt"

    .line 10
    .line 11
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/AudioSession"

    .line 12
    .line 13
    const-string v4, "closeStreamAndReleaseFocus"

    .line 14
    .line 15
    invoke-interface {v0, v3, v4, v1, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Lxhd;

    .line 20
    .line 21
    const-string v1, "Closing stream and releasing focus for: %s [SD]"

    .line 22
    .line 23
    iget-object v2, p0, Lspy;->o:Ljava/lang/String;

    .line 24
    .line 25
    invoke-interface {v0, v1, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    iget-object v0, p0, Lspy;->d:Ltea;

    .line 29
    .line 30
    invoke-interface {v0}, Ltea;->f()V

    .line 31
    .line 32
    .line 33
    iget-object v0, p0, Lspy;->p:Lsqt;

    .line 34
    .line 35
    invoke-virtual {v0}, Lsqt;->close()V

    .line 36
    .line 37
    .line 38
    iget-object p0, p0, Lspy;->n:Ltli;

    .line 39
    .line 40
    if-eqz p0, :cond_0

    .line 41
    .line 42
    const/4 v0, 0x0

    .line 43
    invoke-virtual {p0, v0}, Ltli;->a(Z)Lycb;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    goto :goto_0

    .line 48
    :cond_0
    const/4 p0, 0x0

    .line 49
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    :goto_0
    return-object p0
.end method

.method public final b()V
    .locals 3

    .line 1
    new-instance v0, Lsbh;

    .line 2
    .line 3
    const/4 v1, 0x7

    .line 4
    invoke-direct {v0, p0, v1}, Lsbh;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object v1, p0, Lspy;->g:Ljava/util/concurrent/Executor;

    .line 8
    .line 9
    invoke-static {v0, v1}, Lxku;->al(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)Lycb;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iget-object p0, p0, Lspy;->o:Ljava/lang/String;

    .line 14
    .line 15
    const/4 v1, 0x1

    .line 16
    new-array v1, v1, [Ljava/lang/Object;

    .line 17
    .line 18
    const/4 v2, 0x0

    .line 19
    aput-object p0, v1, v2

    .line 20
    .line 21
    const-string p0, "Failed to clear audio buffer in %s. [SD]"

    .line 22
    .line 23
    invoke-static {v0, p0, v1}, Ltjs;->k(Lycb;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 24
    .line 25
    .line 26
    return-void
.end method

.method public final c(Ltfk;)V
    .locals 2

    .line 1
    :goto_0
    iget-object v0, p0, Lspy;->h:Ljava/util/Queue;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/Queue;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_2

    .line 8
    .line 9
    invoke-interface {v0}, Ljava/util/Queue;->poll()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    iget-object v1, p1, Ltfk;->n:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 16
    .line 17
    check-cast v0, Lvgi;

    .line 18
    .line 19
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    if-nez v1, :cond_0

    .line 24
    .line 25
    iget-object v1, p1, Ltfk;->f:Ltff;

    .line 26
    .line 27
    invoke-interface {v1, v0}, Ltff;->b(Lvgi;)V

    .line 28
    .line 29
    .line 30
    :cond_0
    goto :goto_0

    .line 31
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 32
    .line 33
    const-string p1, "Required value was null."

    .line 34
    .line 35
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    throw p0

    .line 39
    :cond_2
    return-void
.end method

.method public final d(Ltfk;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lspy;->l:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-static {p0, p1}, La;->y(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final e(Ltfk;)V
    .locals 5

    .line 1
    sget-object v0, Lspy;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/16 v1, 0x8f

    .line 8
    .line 9
    const-string v2, "AudioSession.kt"

    .line 10
    .line 11
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/AudioSession"

    .line 12
    .line 13
    const-string v4, "setConsumer"

    .line 14
    .line 15
    invoke-interface {v0, v3, v4, v1, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Lxhd;

    .line 20
    .line 21
    iget-object v1, p1, Ltfk;->q:Ljava/lang/String;

    .line 22
    .line 23
    iget-object v2, p0, Lspy;->o:Ljava/lang/String;

    .line 24
    .line 25
    const-string v3, "Setting %s on %s [SD]"

    .line 26
    .line 27
    invoke-interface {v0, v3, v1, v2}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    iget-object v0, p0, Lspy;->m:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 31
    .line 32
    const/4 v1, 0x0

    .line 33
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 34
    .line 35
    .line 36
    iget-object v0, p0, Lspy;->l:Ljava/util/concurrent/atomic/AtomicReference;

    .line 37
    .line 38
    invoke-virtual {v0, p1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    new-instance v0, Lqqo;

    .line 42
    .line 43
    const/16 v3, 0x13

    .line 44
    .line 45
    invoke-direct {v0, p0, p1, v3}, Lqqo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    iget-object p0, p0, Lspy;->g:Ljava/util/concurrent/Executor;

    .line 49
    .line 50
    invoke-static {v0, p0}, Lxku;->al(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)Lycb;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    const/4 p1, 0x1

    .line 55
    new-array p1, p1, [Ljava/lang/Object;

    .line 56
    .line 57
    aput-object v2, p1, v1

    .line 58
    .line 59
    const-string v0, "Failed to consume audio in %s. [SD]"

    .line 60
    .line 61
    invoke-static {p0, v0, p1}, Ltjs;->k(Lycb;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 62
    .line 63
    .line 64
    return-void
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "AudioSession#"

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-wide v1, p0, Lspy;->s:J

    .line 9
    .line 10
    invoke-virtual {v0, v1, v2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method
