.class final Lhei;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field final synthetic a:Lhej;


# direct methods
.method public constructor <init>(Lhej;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhei;->a:Lhej;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final bridge synthetic apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 4

    .line 1
    check-cast p1, Lylb;

    .line 2
    .line 3
    iget-object v0, p1, Lylb;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast v0, Lrqm;

    .line 6
    .line 7
    invoke-virtual {v0}, Lrqm;->ordinal()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const/4 v1, 0x2

    .line 12
    const/4 v2, 0x0

    .line 13
    if-eqz v0, :cond_2

    .line 14
    .line 15
    const/4 v3, 0x1

    .line 16
    if-eq v0, v3, :cond_1

    .line 17
    .line 18
    if-ne v0, v1, :cond_0

    .line 19
    .line 20
    const/4 v1, 0x0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    new-instance p0, Ljava/lang/RuntimeException;

    .line 23
    .line 24
    invoke-direct {p0, v2, v2}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 25
    .line 26
    .line 27
    throw p0

    .line 28
    :cond_1
    move v1, v3

    .line 29
    :cond_2
    :goto_0
    if-eqz v1, :cond_3

    .line 30
    .line 31
    new-instance v0, Lwys;

    .line 32
    .line 33
    const/4 v2, 0x4

    .line 34
    invoke-direct {v0, v2}, Lwym;-><init>(I)V

    .line 35
    .line 36
    .line 37
    iget-object p0, p0, Lhei;->a:Lhej;

    .line 38
    .line 39
    new-instance v2, Landroid/text/style/BackgroundColorSpan;

    .line 40
    .line 41
    iget p0, p0, Lhej;->a:I

    .line 42
    .line 43
    invoke-direct {v2, p0}, Landroid/text/style/BackgroundColorSpan;-><init>(I)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v0, v2}, Lwys;->h(Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    new-instance p0, Lqhf;

    .line 50
    .line 51
    iget-object p1, p1, Lylb;->b:Ljava/lang/Object;

    .line 52
    .line 53
    invoke-direct {p0, v1, p1}, Lqhf;-><init>(ILjava/lang/CharSequence;)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {v0, p0}, Lwys;->h(Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 60
    .line 61
    .line 62
    move-result-object v2

    .line 63
    :cond_3
    return-object v2
.end method
