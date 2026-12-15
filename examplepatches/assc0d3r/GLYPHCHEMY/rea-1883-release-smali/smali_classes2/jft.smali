.class public final Ljft;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljfa;


# static fields
.field public static final b:Lxhg;


# instance fields
.field public final c:Ljfa;

.field public final d:Ljava/util/concurrent/atomic/AtomicInteger;

.field private final e:Ljfa;

.field private final f:Ljava/util/concurrent/Executor;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchWithFallbackEngine"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljft;->b:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Ljfa;Ljfa;Ljava/util/concurrent/Executor;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Ljft;->d:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 11
    .line 12
    iput-object p1, p0, Ljft;->e:Ljfa;

    .line 13
    .line 14
    iput-object p2, p0, Ljft;->c:Ljfa;

    .line 15
    .line 16
    iput-object p3, p0, Ljft;->f:Ljava/util/concurrent/Executor;

    .line 17
    .line 18
    return-void
.end method

.method private final h()Z
    .locals 4

    .line 1
    sget-object v0, Lgoj;->z:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Long;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 10
    .line 11
    .line 12
    move-result-wide v0

    .line 13
    const-wide/16 v2, 0x0

    .line 14
    .line 15
    cmp-long v2, v0, v2

    .line 16
    .line 17
    if-lez v2, :cond_0

    .line 18
    .line 19
    iget-object p0, p0, Ljft;->d:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 20
    .line 21
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    int-to-long v2, p0

    .line 26
    cmp-long p0, v2, v0

    .line 27
    .line 28
    if-ltz p0, :cond_0

    .line 29
    .line 30
    const/4 p0, 0x1

    .line 31
    goto :goto_0

    .line 32
    :cond_0
    const/4 p0, 0x0

    .line 33
    :goto_0
    return p0
.end method


# virtual methods
.method public final a()Lgmj;
    .locals 2

    .line 1
    invoke-direct {p0}, Ljft;->h()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Ljft;->e:Ljfa;

    .line 8
    .line 9
    invoke-interface {v0}, Ljfa;->a()Lgmj;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    sget-object v1, Lgmj;->b:Lgmj;

    .line 14
    .line 15
    if-eq v0, v1, :cond_1

    .line 16
    .line 17
    :cond_0
    iget-object p0, p0, Ljft;->c:Ljfa;

    .line 18
    .line 19
    invoke-interface {p0}, Ljfa;->a()Lgmj;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    :cond_1
    return-object v1
.end method

.method public final b(Landroid/content/Context;Ljava/util/List;Ljex;)Lorm;
    .locals 8

    .line 1
    invoke-direct {p0}, Ljft;->h()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Ljft;->b:Lxhg;

    .line 8
    .line 9
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Lxhd;

    .line 14
    .line 15
    const/16 v1, 0x49

    .line 16
    .line 17
    const-string v2, "EmojiSearchWithFallbackEngine.java"

    .line 18
    .line 19
    const-string v3, "com/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchWithFallbackEngine"

    .line 20
    .line 21
    const-string v4, "searchEmojis"

    .line 22
    .line 23
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Lxhd;

    .line 28
    .line 29
    iget-object v1, p0, Ljft;->d:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 30
    .line 31
    const-string v2, "Primary emoji search engine disabled due to reaching failure threshold (%d) in session, using secondary engine."

    .line 32
    .line 33
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 34
    .line 35
    .line 36
    move-result v1

    .line 37
    invoke-interface {v0, v2, v1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 38
    .line 39
    .line 40
    iget-object p0, p0, Ljft;->c:Ljfa;

    .line 41
    .line 42
    invoke-interface {p0, p1, p2, p3}, Ljfa;->b(Landroid/content/Context;Ljava/util/List;Ljex;)Lorm;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    goto :goto_0

    .line 47
    :cond_0
    iget-object v0, p0, Ljft;->e:Ljfa;

    .line 48
    .line 49
    invoke-interface {v0, p1, p2, p3}, Ljfa;->b(Landroid/content/Context;Ljava/util/List;Ljex;)Lorm;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    new-instance v1, Lgaa;

    .line 54
    .line 55
    const/4 v6, 0x7

    .line 56
    const/4 v7, 0x0

    .line 57
    move-object v2, p0

    .line 58
    move-object v3, p1

    .line 59
    move-object v4, p2

    .line 60
    move-object v5, p3

    .line 61
    invoke-direct/range {v1 .. v7}, Lgaa;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 62
    .line 63
    .line 64
    iget-object p0, v2, Ljft;->f:Ljava/util/concurrent/Executor;

    .line 65
    .line 66
    const-class p1, Ljava/lang/Throwable;

    .line 67
    .line 68
    invoke-virtual {v0, p1, v1, p0}, Lorm;->d(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    :goto_0
    return-object p0
.end method

.method public final c()Lj$/time/Duration;
    .locals 1

    .line 1
    invoke-direct {p0}, Ljft;->h()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Ljft;->c:Ljfa;

    .line 8
    .line 9
    invoke-interface {p0}, Ljfa;->c()Lj$/time/Duration;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iget-object p0, p0, Ljft;->e:Ljfa;

    .line 15
    .line 16
    invoke-interface {p0}, Ljfa;->c()Lj$/time/Duration;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    :goto_0
    return-object p0
.end method

.method public final d(Landroid/content/Context;)V
    .locals 2

    .line 1
    iget-object v0, p0, Ljft;->d:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Ljft;->e:Ljfa;

    .line 8
    .line 9
    invoke-interface {v0, p1}, Ljfa;->d(Landroid/content/Context;)V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Ljft;->c:Ljfa;

    .line 13
    .line 14
    invoke-interface {p0, p1}, Ljfa;->d(Landroid/content/Context;)V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final e()V
    .locals 2

    .line 1
    iget-object v0, p0, Ljft;->d:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Ljft;->e:Ljfa;

    .line 8
    .line 9
    invoke-interface {v0}, Ljfa;->e()V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Ljft;->c:Ljfa;

    .line 13
    .line 14
    invoke-interface {p0}, Ljfa;->e()V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final f()Z
    .locals 1

    .line 1
    invoke-direct {p0}, Ljft;->h()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Ljft;->e:Ljfa;

    .line 8
    .line 9
    invoke-interface {v0}, Ljfa;->f()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_1

    .line 14
    .line 15
    :cond_0
    iget-object p0, p0, Ljft;->c:Ljfa;

    .line 16
    .line 17
    invoke-interface {p0}, Ljfa;->f()Z

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    if-eqz p0, :cond_2

    .line 22
    .line 23
    :cond_1
    const/4 p0, 0x1

    .line 24
    goto :goto_0

    .line 25
    :cond_2
    const/4 p0, 0x0

    .line 26
    :goto_0
    return p0
.end method

.method public final g()Z
    .locals 1

    .line 1
    invoke-direct {p0}, Ljft;->h()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Ljft;->c:Ljfa;

    .line 8
    .line 9
    invoke-interface {p0}, Ljfa;->g()Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iget-object p0, p0, Ljft;->e:Ljfa;

    .line 15
    .line 16
    invoke-interface {p0}, Ljfa;->g()Z

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    :goto_0
    return p0
.end method
