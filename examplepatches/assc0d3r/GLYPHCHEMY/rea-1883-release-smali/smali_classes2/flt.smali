.class public Lflt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lsmm;
.implements Lsmn;
.implements Lpvx;


# static fields
.field public static final a:Lxhg;

.field public static final b:Lj$/time/Duration;

.field public static final c:Lj$/time/Duration;

.field private static final n:Lj$/time/Duration;


# instance fields
.field public final d:Lfmf;

.field public final e:Ljava/util/concurrent/atomic/AtomicReference;

.field public f:Lfls;

.field public g:Lflk;

.field public h:Landroid/os/CountDownTimer;

.field public i:Ljava/util/function/Consumer;

.field public j:Ljava/util/concurrent/Future;

.field public k:Ljava/util/concurrent/Future;

.field public l:Lndy;

.field public final m:Loki;

.field private final o:Ljava/util/concurrent/atomic/AtomicBoolean;

.field private final p:Ljava/util/concurrent/atomic/AtomicBoolean;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/agenticdictation/ui/AgenticDictationUiManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lflt;->a:Lxhg;

    .line 8
    .line 9
    const-wide/16 v0, 0x1f4

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lflt;->b:Lj$/time/Duration;

    .line 16
    .line 17
    const-wide/16 v0, 0x2

    .line 18
    .line 19
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Lflt;->n:Lj$/time/Duration;

    .line 24
    .line 25
    const-wide/16 v0, 0x12c

    .line 26
    .line 27
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    sput-object v0, Lflt;->c:Lj$/time/Duration;

    .line 32
    .line 33
    return-void
.end method

.method protected constructor <init>(Loki;Lfmf;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 5
    .line 6
    sget-object v1, Lfmg;->a:Lfmg;

    .line 7
    .line 8
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Lflt;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 12
    .line 13
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 14
    .line 15
    const/4 v1, 0x0

    .line 16
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 17
    .line 18
    .line 19
    iput-object v0, p0, Lflt;->o:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 20
    .line 21
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 22
    .line 23
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 24
    .line 25
    .line 26
    iput-object v0, p0, Lflt;->p:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 27
    .line 28
    iput-object p1, p0, Lflt;->m:Loki;

    .line 29
    .line 30
    iput-object p2, p0, Lflt;->d:Lfmf;

    .line 31
    .line 32
    return-void
.end method


# virtual methods
.method public final A(Lfmg;)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lflt;->j()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lflt;->d:Lfmf;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-virtual {v0, p1, v1}, Lfmf;->e(Lfmg;Lfib;)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p0, p1}, Lflt;->v(Lfmg;)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lflt;->n(Lfmg;)V

    .line 14
    .line 15
    .line 16
    sget-object v0, Lfmg;->f:Lfmg;

    .line 17
    .line 18
    if-ne p1, v0, :cond_0

    .line 19
    .line 20
    invoke-virtual {p0}, Lflt;->u()V

    .line 21
    .line 22
    .line 23
    :cond_0
    return-void
.end method

.method public final B()Z
    .locals 1

    .line 1
    iget-object p0, p0, Lflt;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lfmg;

    .line 8
    .line 9
    sget-object v0, Lfmg;->c:Lfmg;

    .line 10
    .line 11
    if-eq p0, v0, :cond_0

    .line 12
    .line 13
    sget-object v0, Lfmg;->b:Lfmg;

    .line 14
    .line 15
    if-eq p0, v0, :cond_0

    .line 16
    .line 17
    const/4 p0, 0x0

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x1

    .line 20
    :goto_0
    return p0
.end method

.method public final C()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lflt;->o:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final D(ILjava/lang/Runnable;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lflt;->d:Lfmf;

    .line 2
    .line 3
    invoke-virtual {p0}, Lfmf;->a()Lflz;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-interface {p0, p1, p2}, Lflz;->u(ILjava/lang/Runnable;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final synthetic a(Lqge;Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic d(Lqgi;Landroid/view/View;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public synthetic e(Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final synthetic f(Lqgi;Landroid/view/View;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic g(Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public synthetic gw(Lqge;Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public synthetic gx(Lqge;Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final h()Lfmg;
    .locals 0

    .line 1
    iget-object p0, p0, Lflt;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lfmg;

    .line 8
    .line 9
    return-object p0
.end method

.method public final i()V
    .locals 2

    .line 1
    iget-object v0, p0, Lflt;->h:Landroid/os/CountDownTimer;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    iput-object v1, p0, Lflt;->h:Landroid/os/CountDownTimer;

    .line 7
    .line 8
    iget-object p0, p0, Lflt;->d:Lfmf;

    .line 9
    .line 10
    invoke-virtual {p0}, Lfmf;->a()Lflz;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    invoke-interface {p0}, Lflz;->i()V

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0}, Landroid/os/CountDownTimer;->cancel()V

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method

.method public final j()V
    .locals 2

    .line 1
    iget-object v0, p0, Lflt;->k:Ljava/util/concurrent/Future;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Ljava/util/concurrent/Future;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lflt;->k:Ljava/util/concurrent/Future;

    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final k()V
    .locals 2

    .line 1
    iget-object v0, p0, Lflt;->j:Ljava/util/concurrent/Future;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Ljava/util/concurrent/Future;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lflt;->j:Ljava/util/concurrent/Future;

    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final l()V
    .locals 0

    .line 1
    return-void
.end method

.method public final m(Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final n(Lfmg;)V
    .locals 3

    .line 1
    sget-object v0, Lfmg;->d:Lfmg;

    .line 2
    .line 3
    if-ne p1, v0, :cond_1

    .line 4
    .line 5
    iget-object p1, p0, Lflt;->p:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    invoke-virtual {p1, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->getAndSet(Z)Z

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    if-eqz p1, :cond_1

    .line 13
    .line 14
    iget-object p1, p0, Lflt;->m:Loki;

    .line 15
    .line 16
    invoke-virtual {p1}, Loki;->j()Landroid/content/Context;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    if-nez p1, :cond_0

    .line 21
    .line 22
    sget-object p0, Lflt;->a:Lxhg;

    .line 23
    .line 24
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Lxhd;

    .line 29
    .line 30
    const/16 p1, 0x19f

    .line 31
    .line 32
    const-string v0, "AgenticDictationUiManager.java"

    .line 33
    .line 34
    const-string v1, "com/google/android/apps/inputmethod/libs/agenticdictation/ui/AgenticDictationUiManager"

    .line 35
    .line 36
    const-string v2, "maybeShowMicSilencedStatusText"

    .line 37
    .line 38
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    check-cast p0, Lxhd;

    .line 43
    .line 44
    const-string p1, "Keyboard context is null; cannot show mic disabled status text."

    .line 45
    .line 46
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    const v0, 0x7f140054

    .line 51
    .line 52
    .line 53
    invoke-virtual {p1, v0}, Landroid/content/Context;->getText(I)Ljava/lang/CharSequence;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    sget-object v0, Lnqi;->a:Lnqi;

    .line 58
    .line 59
    new-instance v1, Leqe;

    .line 60
    .line 61
    const/16 v2, 0x13

    .line 62
    .line 63
    invoke-direct {v1, p0, p1, v2}, Leqe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 64
    .line 65
    .line 66
    invoke-interface {v0, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 67
    .line 68
    .line 69
    :cond_1
    :goto_0
    return-void
.end method

.method public final o(Lsna;)V
    .locals 4

    .line 1
    sget-object v0, Lsna;->m:Lsna;

    .line 2
    .line 3
    if-ne p1, v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lflt;->B()Z

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    if-eqz p1, :cond_0

    .line 10
    .line 11
    sget-object p1, Lflt;->a:Lxhg;

    .line 12
    .line 13
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    check-cast p1, Lxhd;

    .line 18
    .line 19
    const/16 v0, 0x214

    .line 20
    .line 21
    const-string v1, "AgenticDictationUiManager.java"

    .line 22
    .line 23
    const-string v2, "com/google/android/apps/inputmethod/libs/agenticdictation/ui/AgenticDictationUiManager"

    .line 24
    .line 25
    const-string v3, "notifyVoiceStopReason"

    .line 26
    .line 27
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    check-cast p1, Lxhd;

    .line 32
    .line 33
    const-string v0, "Mic silenced by system; will show status text on PROCESSING."

    .line 34
    .line 35
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    iget-object p0, p0, Lflt;->p:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 39
    .line 40
    const/4 p1, 0x1

    .line 41
    invoke-virtual {p0, p1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 42
    .line 43
    .line 44
    :cond_0
    return-void
.end method

.method public final p()V
    .locals 0

    .line 1
    return-void
.end method

.method public final q()V
    .locals 0

    .line 1
    return-void
.end method

.method public final r()V
    .locals 0

    .line 1
    return-void
.end method

.method public final s()V
    .locals 5

    .line 1
    iget-object v0, p0, Lflt;->o:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0}, Lflt;->B()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    sget-object v0, Lflt;->a:Lxhg;

    .line 14
    .line 15
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Lxhd;

    .line 20
    .line 21
    const/16 v1, 0x200

    .line 22
    .line 23
    const-string v2, "AgenticDictationUiManager.java"

    .line 24
    .line 25
    const-string v3, "com/google/android/apps/inputmethod/libs/agenticdictation/ui/AgenticDictationUiManager"

    .line 26
    .line 27
    const-string v4, "onStartRecognition"

    .line 28
    .line 29
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    check-cast v0, Lxhd;

    .line 34
    .line 35
    invoke-virtual {p0}, Lflt;->h()Lfmg;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    const-string v1, "Ignoring start-of-speech received while the mic is off. Keep the current UI state: %s"

    .line 40
    .line 41
    invoke-interface {v0, v1, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_0
    sget-object v0, Lfmg;->c:Lfmg;

    .line 46
    .line 47
    invoke-virtual {p0, v0}, Lflt;->A(Lfmg;)V

    .line 48
    .line 49
    .line 50
    :goto_0
    return-void
.end method

.method public t()V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final u()V
    .locals 5

    .line 1
    sget-object v0, Lnqi;->a:Lnqi;

    .line 2
    .line 3
    new-instance v1, Lfll;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v1, p0, v2}, Lfll;-><init>(Ljava/lang/Object;I)V

    .line 7
    .line 8
    .line 9
    sget-object v2, Lflt;->n:Lj$/time/Duration;

    .line 10
    .line 11
    invoke-virtual {v2}, Lj$/time/Duration;->toMillis()J

    .line 12
    .line 13
    .line 14
    move-result-wide v2

    .line 15
    sget-object v4, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 16
    .line 17
    invoke-interface {v0, v1, v2, v3, v4}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    iput-object v0, p0, Lflt;->k:Ljava/util/concurrent/Future;

    .line 22
    .line 23
    return-void
.end method

.method public final v(Lfmg;)V
    .locals 2

    .line 1
    sget-object v0, Lfmg;->b:Lfmg;

    .line 2
    .line 3
    if-ne p1, v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lflt;->o:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lflt;->p:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 12
    .line 13
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 14
    .line 15
    .line 16
    :cond_0
    iget-object p0, p0, Lflt;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 17
    .line 18
    invoke-virtual {p0, p1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final w(Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final x(Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final y(Ljava/lang/String;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final z(I)V
    .locals 2

    .line 1
    iget-object p0, p0, Lflt;->d:Lfmf;

    .line 2
    .line 3
    iget-object v0, p0, Lfmf;->e:Lfmg;

    .line 4
    .line 5
    sget-object v1, Lfmg;->c:Lfmg;

    .line 6
    .line 7
    if-eq v0, v1, :cond_0

    .line 8
    .line 9
    sget-object v1, Lfmg;->b:Lfmg;

    .line 10
    .line 11
    if-ne v0, v1, :cond_1

    .line 12
    .line 13
    :cond_0
    invoke-virtual {p0}, Lfmf;->a()Lflz;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-interface {p0, p1}, Lflz;->r(I)V

    .line 18
    .line 19
    .line 20
    :cond_1
    return-void
.end method
