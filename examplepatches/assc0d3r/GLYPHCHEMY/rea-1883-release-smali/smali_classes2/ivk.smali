.class public final Livk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lfnt;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Livk;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Livk;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const-string p0, "OnDeviceTextEmbedding.TextEmbedding"

    .line 6
    .line 7
    invoke-static {p0}, Lrxk;->a(Ljava/lang/String;)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const-string p0, "OnDeviceLlm.Llm"

    .line 13
    .line 14
    invoke-static {p0}, Lrxk;->a(Ljava/lang/String;)I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    :goto_0
    return p0
.end method

.method public final b()I
    .locals 0

    .line 1
    iget p0, p0, Livk;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const-string p0, "OnDeviceTextEmbedding.CheckFeatureAndInitialize"

    .line 6
    .line 7
    invoke-static {p0}, Lrxk;->a(Ljava/lang/String;)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const-string p0, "OnDeviceLlm.CheckFeatureAndInitialize"

    .line 13
    .line 14
    invoke-static {p0}, Lrxk;->a(Ljava/lang/String;)I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    :goto_0
    return p0
.end method

.method public final synthetic c(Lepi;Lfno;)Leph;
    .locals 3

    .line 1
    iget v0, p0, Livk;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    new-instance v0, Leqw;

    .line 6
    .line 7
    const/4 v1, 0x3

    .line 8
    const/4 v2, 0x0

    .line 9
    invoke-direct {v0, p0, v1, v2}, Leqw;-><init>(Livk;I[B)V

    .line 10
    .line 11
    .line 12
    if-eqz p1, :cond_0

    .line 13
    .line 14
    iget-object p0, p2, Lfno;->b:Lepa;

    .line 15
    .line 16
    new-instance p2, Lery;

    .line 17
    .line 18
    invoke-direct {p2, p0, v0, p1}, Lery;-><init>(Lepa;Lepj;Lepi;)V

    .line 19
    .line 20
    .line 21
    iget-object p0, p2, Lery;->a:Lepa;

    .line 22
    .line 23
    iget-object p1, p2, Lery;->c:Lepi;

    .line 24
    .line 25
    iget-object p2, p2, Lery;->b:Lepj;

    .line 26
    .line 27
    new-instance v0, Lesd;

    .line 28
    .line 29
    invoke-direct {v0, p0, p1, p2}, Lesd;-><init>(Lepa;Lepi;Lepj;)V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 34
    .line 35
    const-string p1, "Null feature"

    .line 36
    .line 37
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    throw p0

    .line 41
    :cond_1
    iget-object p2, p2, Lfno;->b:Lepa;

    .line 42
    .line 43
    invoke-static {p2}, Leqx;->a(Lepa;)Laavh;

    .line 44
    .line 45
    .line 46
    move-result-object p2

    .line 47
    new-instance v0, Leqw;

    .line 48
    .line 49
    const/4 v1, 0x4

    .line 50
    invoke-direct {v0, p0, v1}, Leqw;-><init>(Livk;I)V

    .line 51
    .line 52
    .line 53
    iput-object v0, p2, Laavh;->b:Ljava/lang/Object;

    .line 54
    .line 55
    invoke-virtual {p2, p1}, Laavh;->J(Lepi;)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {p2}, Laavh;->I()Leqx;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    invoke-static {p0}, Leqv;->i(Leqx;)Leqv;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    :goto_0
    return-object v0
.end method

.method public final d()Lqif;
    .locals 0

    .line 1
    iget p0, p0, Livk;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lfoo;->a:Lfoo;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    sget-object p0, Lota;->x:Lota;

    .line 9
    .line 10
    :goto_0
    return-object p0
.end method

.method public final e()Lj$/time/Duration;
    .locals 2

    .line 1
    iget p0, p0, Livk;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lfof;->d:Lomh;

    .line 6
    .line 7
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Ljava/lang/Long;

    .line 12
    .line 13
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 14
    .line 15
    .line 16
    move-result-wide v0

    .line 17
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    sget-object p0, Livs;->g:Lomh;

    .line 23
    .line 24
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Ljava/lang/Long;

    .line 29
    .line 30
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 31
    .line 32
    .line 33
    move-result-wide v0

    .line 34
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    :goto_0
    return-object p0
.end method

.method public final f()Ljava/lang/String;
    .locals 0

    .line 1
    iget p0, p0, Livk;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const-string p0, "TextEmbeddingService"

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const-string p0, "LlmService"

    .line 9
    .line 10
    :goto_0
    return-object p0
.end method

.method public final g(I)V
    .locals 0

    .line 1
    iget p0, p0, Livk;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const-string p0, "OnDeviceTextEmbedding.TextEmbedding"

    .line 6
    .line 7
    invoke-static {p0, p1}, Lrxk;->c(Ljava/lang/String;I)V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const-string p0, "OnDeviceLlm.Llm"

    .line 12
    .line 13
    invoke-static {p0, p1}, Lrxk;->c(Ljava/lang/String;I)V

    .line 14
    .line 15
    .line 16
    :goto_0
    return-void
.end method

.method public final h(I)V
    .locals 0

    .line 1
    iget p0, p0, Livk;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const-string p0, "OnDeviceTextEmbedding.CheckFeatureAndInitialize"

    .line 6
    .line 7
    invoke-static {p0, p1}, Lrxk;->c(Ljava/lang/String;I)V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const-string p0, "OnDeviceLlm.CheckFeatureAndInitialize"

    .line 12
    .line 13
    invoke-static {p0, p1}, Lrxk;->c(Ljava/lang/String;I)V

    .line 14
    .line 15
    .line 16
    :goto_0
    return-void
.end method

.method public final i()Z
    .locals 0

    .line 1
    iget p0, p0, Livk;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    sget-object p0, Livs;->e:Lomh;

    .line 8
    .line 9
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Ljava/lang/Boolean;

    .line 14
    .line 15
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    :goto_0
    return p0
.end method
