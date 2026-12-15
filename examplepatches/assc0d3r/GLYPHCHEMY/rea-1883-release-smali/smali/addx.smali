.class final Laddx;
.super Laddv;
.source "PG"


# instance fields
.field private final a:Ladef;

.field private final b:Laddy;

.field private final c:Ladbx;

.field private final g:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ladef;Laddy;Ladbx;Ljava/lang/Object;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Laddv;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Laddx;->a:Ladef;

    .line 5
    .line 6
    iput-object p2, p0, Laddx;->b:Laddy;

    .line 7
    .line 8
    iput-object p3, p0, Laddx;->c:Ladbx;

    .line 9
    .line 10
    iput-object p4, p0, Laddx;->g:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 0

    .line 1
    const/4 p1, 0x0

    .line 2
    invoke-virtual {p0, p1}, Laddx;->c(Ladeq;)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public final b()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final c(Ladeq;)V
    .locals 5

    .line 1
    sget-boolean v0, Ladck;->a:Z

    .line 2
    .line 3
    iget-object v0, p0, Laddx;->a:Ladef;

    .line 4
    .line 5
    iget-object v1, p0, Laddx;->b:Laddy;

    .line 6
    .line 7
    iget-object v2, p0, Laddx;->c:Ladbx;

    .line 8
    .line 9
    invoke-static {v2}, Ladef;->V(Ladlv;)Ladbx;

    .line 10
    .line 11
    .line 12
    move-result-object v3

    .line 13
    iget-object p0, p0, Laddx;->g:Ljava/lang/Object;

    .line 14
    .line 15
    if-eqz v3, :cond_0

    .line 16
    .line 17
    invoke-virtual {v0, v1, v3, p0}, Ladef;->T(Laddy;Ladbx;Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    move-result v3

    .line 21
    if-nez v3, :cond_2

    .line 22
    .line 23
    :cond_0
    iget-object v3, v1, Laddy;->a:Ladek;

    .line 24
    .line 25
    const/4 v4, 0x2

    .line 26
    invoke-virtual {v3, v4}, Ladlv;->j(I)V

    .line 27
    .line 28
    .line 29
    invoke-static {v2}, Ladef;->V(Ladlv;)Ladbx;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    if-eqz v2, :cond_1

    .line 34
    .line 35
    invoke-virtual {v0, v1, v2, p0}, Ladef;->T(Laddy;Ladbx;Ljava/lang/Object;)Z

    .line 36
    .line 37
    .line 38
    move-result v2

    .line 39
    if-nez v2, :cond_2

    .line 40
    .line 41
    :cond_1
    invoke-virtual {v0, v1, p0, p1}, Ladef;->D(Laddy;Ljava/lang/Object;Ladeq;)Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    invoke-virtual {v0, p0}, Ladef;->m(Ljava/lang/Object;)V

    .line 46
    .line 47
    .line 48
    :cond_2
    return-void
.end method
