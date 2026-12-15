.class public final Lpdq;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Z

.field public b:I

.field public c:Z

.field public final d:Lpea;

.field public final e:Lpds;

.field public f:Z

.field private final g:Lpeb;


# direct methods
.method public constructor <init>(Lpds;Lpeb;Lpea;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpdq;->e:Lpds;

    .line 5
    .line 6
    iput-object p2, p0, Lpdq;->g:Lpeb;

    .line 7
    .line 8
    iput-object p3, p0, Lpdq;->d:Lpea;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method final a()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lpdq;->c:Z

    .line 3
    .line 4
    return-void
.end method

.method public final b()V
    .locals 1

    .line 1
    iget v0, p0, Lpdq;->b:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 v0, 0x0

    .line 8
    :goto_0
    iget-object p0, p0, Lpdq;->e:Lpds;

    .line 9
    .line 10
    invoke-interface {p0, v0}, Lpds;->a(Z)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final c(Lojj;Z)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eqz p2, :cond_0

    .line 3
    .line 4
    iget p1, p1, Lojj;->w:I

    .line 5
    .line 6
    if-eq p1, v0, :cond_1

    .line 7
    .line 8
    iget-boolean p1, p0, Lpdq;->c:Z

    .line 9
    .line 10
    if-eqz p1, :cond_1

    .line 11
    .line 12
    iget-boolean p1, p0, Lpdq;->f:Z

    .line 13
    .line 14
    xor-int/2addr p1, v0

    .line 15
    iput-boolean p1, p0, Lpdq;->c:Z

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    invoke-virtual {p1}, Lojj;->k()Z

    .line 19
    .line 20
    .line 21
    move-result p1

    .line 22
    if-nez p1, :cond_1

    .line 23
    .line 24
    iput-boolean v0, p0, Lpdq;->c:Z

    .line 25
    .line 26
    :cond_1
    :goto_0
    return-void
.end method

.method public final d()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lpdq;->f:Z

    .line 3
    .line 4
    return-void
.end method

.method public final e()V
    .locals 3

    .line 1
    iget-boolean v0, p0, Lpdq;->a:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iget-object v0, p0, Lpdq;->d:Lpea;

    .line 7
    .line 8
    invoke-virtual {v0}, Lpea;->c()Lozy;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    invoke-interface {v0}, Lozy;->w()Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    iget-object v0, p0, Lpdq;->g:Lpeb;

    .line 19
    .line 20
    sget-object v2, Lpgb;->b:Lpgb;

    .line 21
    .line 22
    invoke-static {v2}, Lpgc;->a(Lpgb;)Lpgc;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    invoke-interface {v0, v2, v1}, Lpeb;->dF(Lpgc;Z)Lpfg;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    invoke-interface {v0}, Lpfg;->k()I

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    goto :goto_0

    .line 35
    :cond_0
    move v0, v1

    .line 36
    :goto_0
    iput v0, p0, Lpdq;->b:I

    .line 37
    .line 38
    iput-boolean v1, p0, Lpdq;->c:Z

    .line 39
    .line 40
    return-void
.end method
