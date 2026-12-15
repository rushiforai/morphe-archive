.class public final Lgog;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lrft;


# instance fields
.field private final a:Lrfj;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lgnw;->a:Lomh;

    .line 5
    .line 6
    invoke-static {v0}, Lrfj;->a(Lomh;)Lrfj;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iput-object v0, p0, Lgog;->a:Lrfj;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final synthetic a(Lrfs;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final b(Landroid/content/Context;Lrfs;)V
    .locals 3

    .line 1
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object p0, p0, Lgog;->a:Lrfj;

    .line 6
    .line 7
    invoke-virtual {p0}, Lrfj;->f()Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    const v1, 0x7f14093b

    .line 12
    .line 13
    .line 14
    if-eqz p0, :cond_1

    .line 15
    .line 16
    sget-object p0, Lgnw;->b:Lomh;

    .line 17
    .line 18
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    check-cast p0, Ljava/lang/String;

    .line 23
    .line 24
    const-string v2, "-"

    .line 25
    .line 26
    invoke-virtual {p0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    if-nez p0, :cond_1

    .line 31
    .line 32
    invoke-static {p1}, Lmrb;->s(Landroid/content/Context;)Z

    .line 33
    .line 34
    .line 35
    move-result p0

    .line 36
    if-eqz p0, :cond_0

    .line 37
    .line 38
    sget-object p0, Lgnw;->n:Lomh;

    .line 39
    .line 40
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    check-cast p0, Ljava/lang/Boolean;

    .line 45
    .line 46
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 47
    .line 48
    .line 49
    move-result p0

    .line 50
    if-eqz p0, :cond_1

    .line 51
    .line 52
    :cond_0
    invoke-virtual {p2, v1}, Lrfs;->j(I)V

    .line 53
    .line 54
    .line 55
    invoke-virtual {v0, v1}, Lqzm;->ak(I)Z

    .line 56
    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_1
    invoke-virtual {p2, v1}, Lrfs;->g(I)V

    .line 60
    .line 61
    .line 62
    :goto_0
    return-void
.end method

.method public final synthetic c(Lrfs;)V
    .locals 0

    .line 1
    return-void
.end method
