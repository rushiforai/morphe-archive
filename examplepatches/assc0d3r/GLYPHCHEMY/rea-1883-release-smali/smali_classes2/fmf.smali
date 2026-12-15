.class public abstract Lfmf;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:Lj$/time/Duration;


# instance fields
.field public final c:Ljava/lang/Runnable;

.field protected final d:Ljava/util/function/Consumer;

.field public e:Lfmg;

.field public f:Lfmg;

.field public g:Ljava/util/concurrent/ScheduledFuture;

.field public final h:Loki;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/agenticdictation/ui/RamblerUiManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfmf;->a:Lxhg;

    .line 8
    .line 9
    const-wide/16 v0, 0x4

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lfmf;->b:Lj$/time/Duration;

    .line 16
    .line 17
    return-void
.end method

.method protected constructor <init>(Loki;Ljava/lang/Runnable;Ljava/util/function/Consumer;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lfmg;->a:Lfmg;

    .line 5
    .line 6
    iput-object v0, p0, Lfmf;->e:Lfmg;

    .line 7
    .line 8
    iput-object v0, p0, Lfmf;->f:Lfmg;

    .line 9
    .line 10
    iput-object p1, p0, Lfmf;->h:Loki;

    .line 11
    .line 12
    iput-object p2, p0, Lfmf;->c:Ljava/lang/Runnable;

    .line 13
    .line 14
    iput-object p3, p0, Lfmf;->d:Ljava/util/function/Consumer;

    .line 15
    .line 16
    return-void
.end method

.method public static f(Lfmg;)Z
    .locals 1

    .line 1
    sget-object v0, Lfmg;->d:Lfmg;

    .line 2
    .line 3
    if-eq p0, v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Lfmg;->e:Lfmg;

    .line 6
    .line 7
    if-eq p0, v0, :cond_0

    .line 8
    .line 9
    sget-object v0, Lfmg;->f:Lfmg;

    .line 10
    .line 11
    if-eq p0, v0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, 0x0

    .line 16
    :goto_0
    return p0
.end method


# virtual methods
.method public abstract a()Lflz;
.end method

.method public final b()V
    .locals 2

    .line 1
    iget-object v0, p0, Lfmf;->g:Ljava/util/concurrent/ScheduledFuture;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    iput-object v1, p0, Lfmf;->g:Ljava/util/concurrent/ScheduledFuture;

    .line 7
    .line 8
    const/4 p0, 0x0

    .line 9
    invoke-interface {v0, p0}, Ljava/util/concurrent/ScheduledFuture;->cancel(Z)Z

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public abstract c()V
.end method

.method public final d(Ljava/lang/CharSequence;Z)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lfmf;->a()Lflz;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0, p1, p2}, Lflz;->q(Ljava/lang/CharSequence;Z)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final e(Lfmg;Lfib;)V
    .locals 5

    .line 1
    sget-object v0, Lfmf;->a:Lxhg;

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
    const/16 v1, 0x50

    .line 10
    .line 11
    const-string v2, "RamblerUiManager.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/agenticdictation/ui/RamblerUiManager"

    .line 14
    .line 15
    const-string v4, "updateUiState"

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
    iget-object v1, p0, Lfmf;->e:Lfmg;

    .line 24
    .line 25
    const-string v2, "newUiState: %s, oldUiState: %s, retryType: %s"

    .line 26
    .line 27
    invoke-interface {v0, v2, p1, v1, p2}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    iget-object v0, p0, Lfmf;->e:Lfmg;

    .line 31
    .line 32
    if-ne v0, p1, :cond_0

    .line 33
    .line 34
    sget-object v1, Lfmg;->d:Lfmg;

    .line 35
    .line 36
    if-ne p1, v1, :cond_2

    .line 37
    .line 38
    sget-object v1, Lfib;->c:Lfib;

    .line 39
    .line 40
    if-eq p2, v1, :cond_0

    .line 41
    .line 42
    sget-object v1, Lfib;->d:Lfib;

    .line 43
    .line 44
    if-ne p2, v1, :cond_2

    .line 45
    .line 46
    :cond_0
    sget-object v1, Lfmg;->b:Lfmg;

    .line 47
    .line 48
    if-ne p1, v1, :cond_1

    .line 49
    .line 50
    sget-object v1, Lfmg;->c:Lfmg;

    .line 51
    .line 52
    if-eq v0, v1, :cond_2

    .line 53
    .line 54
    :cond_1
    invoke-virtual {p0}, Lfmf;->b()V

    .line 55
    .line 56
    .line 57
    iget-object v0, p0, Lfmf;->e:Lfmg;

    .line 58
    .line 59
    iput-object v0, p0, Lfmf;->f:Lfmg;

    .line 60
    .line 61
    iput-object p1, p0, Lfmf;->e:Lfmg;

    .line 62
    .line 63
    sget-object v0, Lnqi;->a:Lnqi;

    .line 64
    .line 65
    new-instance v1, Lfeu;

    .line 66
    .line 67
    const/4 v2, 0x5

    .line 68
    invoke-direct {v1, p0, p1, p2, v2}, Lfeu;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 69
    .line 70
    .line 71
    invoke-interface {v0, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 72
    .line 73
    .line 74
    :cond_2
    return-void
.end method
