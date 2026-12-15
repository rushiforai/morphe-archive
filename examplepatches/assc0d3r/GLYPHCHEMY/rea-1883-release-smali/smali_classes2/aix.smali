.class public abstract Laix;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field private final a:Ladbe;

.field public final b:Ladby;


# direct methods
.method public constructor <init>()V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Ladbh;->a:Ladbh;

    .line 5
    .line 6
    new-instance v1, Ladbe;

    .line 7
    .line 8
    const/4 v2, 0x1

    .line 9
    invoke-direct {v1, v2, v0}, Ladbe;-><init>(ILacyz;)V

    .line 10
    .line 11
    .line 12
    iput-object v1, p0, Laix;->a:Ladbe;

    .line 13
    .line 14
    new-instance v0, Ladby;

    .line 15
    .line 16
    invoke-direct {v0}, Ladby;-><init>()V

    .line 17
    .line 18
    .line 19
    iput-object v0, p0, Laix;->b:Ladby;

    .line 20
    .line 21
    return-void
.end method


# virtual methods
.method protected abstract a()V
.end method

.method public final c()I
    .locals 2

    .line 1
    iget-object v0, p0, Laix;->a:Ladbe;

    .line 2
    .line 3
    iget v0, v0, Ladbe;->b:I

    .line 4
    .line 5
    const/4 v1, 0x2

    .line 6
    if-eqz v0, :cond_2

    .line 7
    .line 8
    iget-object p0, p0, Laix;->b:Ladby;

    .line 9
    .line 10
    invoke-interface {p0}, Ladco;->w()Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-nez v0, :cond_0

    .line 15
    .line 16
    const/4 v1, 0x0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    invoke-interface {p0}, Ladco;->v()Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-nez v0, :cond_2

    .line 23
    .line 24
    invoke-virtual {p0}, Ladef;->E()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Lajg;

    .line 29
    .line 30
    iget-object p0, p0, Lajg;->a:Ljava/lang/Object;

    .line 31
    .line 32
    invoke-static {p0}, Lajg;->a(Ljava/lang/Object;)Z

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    if-eqz v0, :cond_1

    .line 37
    .line 38
    const/4 v1, 0x1

    .line 39
    goto :goto_0

    .line 40
    :cond_1
    check-cast p0, Laaq;

    .line 41
    .line 42
    iget v1, p0, Laaq;->a:I

    .line 43
    .line 44
    :cond_2
    :goto_0
    return v1
.end method

.method public final d()V
    .locals 3

    .line 1
    iget-object v0, p0, Laix;->a:Ladbe;

    .line 2
    .line 3
    invoke-virtual {v0}, Ladbe;->a()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Laix;->b:Ladby;

    .line 10
    .line 11
    new-instance v1, Laaq;

    .line 12
    .line 13
    const/4 v2, 0x2

    .line 14
    invoke-direct {v1, v2}, Laaq;-><init>(I)V

    .line 15
    .line 16
    .line 17
    new-instance v2, Lajg;

    .line 18
    .line 19
    invoke-direct {v2, v1}, Lajg;-><init>(Ljava/lang/Object;)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {v0, v2}, Ladef;->S(Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    invoke-virtual {p0}, Laix;->a()V

    .line 26
    .line 27
    .line 28
    :cond_0
    return-void
.end method
