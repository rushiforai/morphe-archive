.class public abstract Lklc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lkkq;
.implements Lkld;


# static fields
.field public static final g:Lxhg;


# instance fields
.field private a:Lkle;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/translate/ThrottledTranslator"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lklc;->g:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method protected abstract a(Lklt;)Lycb;
.end method

.method public final c()V
    .locals 0

    .line 1
    iget-object p0, p0, Lklc;->a:Lkle;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lkle;->a()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final d(Lklt;Lkkp;)V
    .locals 8

    .line 1
    iget-object v0, p1, Lklt;->a:Ljava/lang/String;

    .line 2
    .line 3
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    new-instance p0, Lacnx;

    .line 10
    .line 11
    const/4 p1, 0x2

    .line 12
    invoke-direct {p0, p1}, Lacnx;-><init>(I)V

    .line 13
    .line 14
    .line 15
    invoke-interface {p2, p0}, Lkkp;->a(Lacnx;)V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    iget-boolean v0, p1, Lklt;->e:Z

    .line 20
    .line 21
    if-nez v0, :cond_2

    .line 22
    .line 23
    iget-object v1, p0, Lklc;->a:Lkle;

    .line 24
    .line 25
    if-eqz v1, :cond_2

    .line 26
    .line 27
    invoke-virtual {v1}, Lkle;->a()V

    .line 28
    .line 29
    .line 30
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    invoke-virtual {p0}, Lj$/time/Instant;->toEpochMilli()J

    .line 35
    .line 36
    .line 37
    move-result-wide v2

    .line 38
    iget-wide v4, v1, Lkle;->b:J

    .line 39
    .line 40
    sub-long v6, v2, v4

    .line 41
    .line 42
    const-wide/16 v2, 0x0

    .line 43
    .line 44
    cmp-long p0, v4, v2

    .line 45
    .line 46
    if-eqz p0, :cond_1

    .line 47
    .line 48
    iget-wide v2, v1, Lkle;->d:J

    .line 49
    .line 50
    cmp-long p0, v6, v2

    .line 51
    .line 52
    if-gez p0, :cond_1

    .line 53
    .line 54
    new-instance v0, Lkcu;

    .line 55
    .line 56
    const/16 v4, 0x8

    .line 57
    .line 58
    const/4 v5, 0x0

    .line 59
    move-object v2, p1

    .line 60
    move-object v3, p2

    .line 61
    invoke-direct/range {v0 .. v5}, Lkcu;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V

    .line 62
    .line 63
    .line 64
    iput-object v0, v1, Lkle;->a:Ljava/lang/Runnable;

    .line 65
    .line 66
    iget-wide p0, v1, Lkle;->e:J

    .line 67
    .line 68
    iget-wide v2, v1, Lkle;->c:J

    .line 69
    .line 70
    sub-long/2addr v2, v6

    .line 71
    invoke-static {p0, p1, v2, v3}, Ljava/lang/Math;->max(JJ)J

    .line 72
    .line 73
    .line 74
    move-result-wide p0

    .line 75
    iget-object p2, v1, Lkle;->a:Ljava/lang/Runnable;

    .line 76
    .line 77
    invoke-static {p2, p0, p1}, Lvmf;->d(Ljava/lang/Runnable;J)V

    .line 78
    .line 79
    .line 80
    goto :goto_0

    .line 81
    :cond_1
    move-object v2, p1

    .line 82
    move-object v3, p2

    .line 83
    invoke-virtual {v1, v2, v3}, Lkle;->b(Lklt;Lkkp;)V

    .line 84
    .line 85
    .line 86
    goto :goto_0

    .line 87
    :cond_2
    move-object v2, p1

    .line 88
    move-object v3, p2

    .line 89
    invoke-virtual {p0, v2, v3}, Lklc;->e(Lklt;Lkkp;)V

    .line 90
    .line 91
    .line 92
    :goto_0
    return-void
.end method

.method public final e(Lklt;Lkkp;)V
    .locals 2

    .line 1
    invoke-virtual {p0, p1}, Lklc;->a(Lklt;)Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    new-instance v0, Ljap;

    .line 6
    .line 7
    const/16 v1, 0xa

    .line 8
    .line 9
    invoke-direct {v0, p0, p2, v1}, Ljap;-><init>(Lklc;Lkkp;I)V

    .line 10
    .line 11
    .line 12
    sget-object p0, Lnqi;->b:Lnqi;

    .line 13
    .line 14
    invoke-static {p1, v0, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final synthetic f(Ljava/lang/String;Ljava/lang/String;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final hu()V
    .locals 3

    .line 1
    iget-object v0, p0, Lklc;->a:Lkle;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lkle;

    .line 6
    .line 7
    invoke-direct {v0, p0}, Lkle;-><init>(Lkld;)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lklc;->a:Lkle;

    .line 11
    .line 12
    :cond_0
    if-eqz v0, :cond_1

    .line 13
    .line 14
    const-wide/16 v1, 0x0

    .line 15
    .line 16
    iput-wide v1, v0, Lkle;->b:J

    .line 17
    .line 18
    sget-object p0, Lklj;->b:Lomh;

    .line 19
    .line 20
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    check-cast p0, Ljava/lang/Long;

    .line 25
    .line 26
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 27
    .line 28
    .line 29
    move-result-wide v1

    .line 30
    iput-wide v1, v0, Lkle;->c:J

    .line 31
    .line 32
    sget-object p0, Lklj;->c:Lomh;

    .line 33
    .line 34
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    check-cast p0, Ljava/lang/Long;

    .line 39
    .line 40
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 41
    .line 42
    .line 43
    move-result-wide v1

    .line 44
    iput-wide v1, v0, Lkle;->d:J

    .line 45
    .line 46
    sget-object p0, Lklj;->d:Lomh;

    .line 47
    .line 48
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    check-cast p0, Ljava/lang/Long;

    .line 53
    .line 54
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 55
    .line 56
    .line 57
    move-result-wide v1

    .line 58
    iput-wide v1, v0, Lkle;->e:J

    .line 59
    .line 60
    :cond_1
    return-void
.end method
