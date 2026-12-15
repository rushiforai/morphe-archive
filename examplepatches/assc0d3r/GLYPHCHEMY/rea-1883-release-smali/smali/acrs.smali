.class public abstract Lacrs;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Labza;

.field public final b:Labyz;


# direct methods
.method protected constructor <init>(Labza;Labyz;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    if-eqz p1, :cond_1

    .line 5
    .line 6
    iput-object p1, p0, Lacrs;->a:Labza;

    .line 7
    .line 8
    if-eqz p2, :cond_0

    .line 9
    .line 10
    iput-object p2, p0, Lacrs;->b:Labyz;

    .line 11
    .line 12
    return-void

    .line 13
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 14
    .line 15
    const-string p1, "callOptions"

    .line 16
    .line 17
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    throw p0

    .line 21
    :cond_1
    new-instance p0, Ljava/lang/NullPointerException;

    .line 22
    .line 23
    const-string p1, "channel"

    .line 24
    .line 25
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    throw p0
.end method


# virtual methods
.method protected abstract a(Labza;Labyz;)Lacrs;
.end method

.method public final e(Lj$/time/Duration;)Lacrs;
    .locals 2

    .line 1
    invoke-static {p1}, Laakj;->a(Lj$/time/Duration;)J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    sget-object p1, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 6
    .line 7
    invoke-virtual {p0, v0, v1, p1}, Lacrs;->f(JLjava/util/concurrent/TimeUnit;)Lacrs;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public final f(JLjava/util/concurrent/TimeUnit;)Lacrs;
    .locals 1

    .line 1
    iget-object v0, p0, Lacrs;->b:Labyz;

    .line 2
    .line 3
    invoke-static {p1, p2, p3}, Labzr;->c(JLjava/util/concurrent/TimeUnit;)Labzr;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-virtual {v0, p1}, Labyz;->b(Labzr;)Labyz;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    iget-object p2, p0, Lacrs;->a:Labza;

    .line 12
    .line 13
    invoke-virtual {p0, p2, p1}, Lacrs;->a(Labza;Labyz;)Lacrs;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final varargs g([Labzc;)Lacrs;
    .locals 1

    .line 1
    iget-object v0, p0, Lacrs;->a:Labza;

    .line 2
    .line 3
    invoke-static {v0, p1}, Lzwz;->v(Labza;[Labzc;)Labza;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    iget-object v0, p0, Lacrs;->b:Labyz;

    .line 8
    .line 9
    invoke-virtual {p0, p1, v0}, Lacrs;->a(Labza;Labyz;)Lacrs;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method public final h(Labyy;Ljava/lang/Object;)Lacrs;
    .locals 2

    .line 1
    iget-object v0, p0, Lacrs;->b:Labyz;

    .line 2
    .line 3
    iget-object v1, p0, Lacrs;->a:Labza;

    .line 4
    .line 5
    invoke-virtual {v0, p1, p2}, Labyz;->e(Labyy;Ljava/lang/Object;)Labyz;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    invoke-virtual {p0, v1, p1}, Lacrs;->a(Labza;Labyz;)Lacrs;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method public final i(Laakh;)Lacrs;
    .locals 1

    .line 1
    iget-object v0, p0, Lacrs;->b:Labyz;

    .line 2
    .line 3
    invoke-static {v0}, Labyz;->a(Labyz;)Labyx;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iput-object p1, v0, Labyx;->h:Laakh;

    .line 8
    .line 9
    new-instance p1, Labyz;

    .line 10
    .line 11
    invoke-direct {p1, v0}, Labyz;-><init>(Labyx;)V

    .line 12
    .line 13
    .line 14
    iget-object v0, p0, Lacrs;->a:Labza;

    .line 15
    .line 16
    invoke-virtual {p0, v0, p1}, Lacrs;->a(Labza;Labyz;)Lacrs;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    return-object p0
.end method
