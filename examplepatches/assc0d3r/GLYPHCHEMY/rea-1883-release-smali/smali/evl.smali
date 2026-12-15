.class public final Levl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqzf;
.implements Lqzl;


# instance fields
.field private final a:Lpiq;

.field private final b:Lqzm;

.field private c:Ljava/lang/Runnable;

.field private final d:Loao;

.field private final e:Lphm;

.field private final f:Lomj;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 5

    .line 1
    invoke-static {p1}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    new-instance v1, Levj;

    .line 9
    .line 10
    invoke-direct {v1, p0}, Levj;-><init>(Levl;)V

    .line 11
    .line 12
    .line 13
    iput-object v1, p0, Levl;->d:Loao;

    .line 14
    .line 15
    new-instance v2, Levk;

    .line 16
    .line 17
    invoke-direct {v2, p0}, Levk;-><init>(Levl;)V

    .line 18
    .line 19
    .line 20
    iput-object v2, p0, Levl;->e:Lphm;

    .line 21
    .line 22
    new-instance v3, Levm;

    .line 23
    .line 24
    const/4 v4, 0x1

    .line 25
    invoke-direct {v3, p0, v4}, Levm;-><init>(Ljava/lang/Object;I)V

    .line 26
    .line 27
    .line 28
    iput-object v3, p0, Levl;->f:Lomj;

    .line 29
    .line 30
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 31
    .line 32
    .line 33
    iput-object v0, p0, Levl;->a:Lpiq;

    .line 34
    .line 35
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    iput-object p1, p0, Levl;->b:Lqzm;

    .line 40
    .line 41
    sget-object v0, Lnqi;->a:Lnqi;

    .line 42
    .line 43
    invoke-virtual {v1, v0}, Loao;->d(Ljava/util/concurrent/Executor;)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v2, v0}, Lphm;->d(Ljava/util/concurrent/Executor;)V

    .line 47
    .line 48
    .line 49
    new-array v0, v4, [Lomh;

    .line 50
    .line 51
    const/4 v1, 0x0

    .line 52
    sget-object v2, Lojp;->c:Lomh;

    .line 53
    .line 54
    aput-object v2, v0, v1

    .line 55
    .line 56
    sget-object v1, Lomk;->a:Lomh;

    .line 57
    .line 58
    sget-object v1, Lomq;->a:Lomq;

    .line 59
    .line 60
    invoke-virtual {v1, v3, v0}, Lomq;->o(Lomj;[Lomh;)V

    .line 61
    .line 62
    .line 63
    const v0, 0x7f140a82

    .line 64
    .line 65
    .line 66
    invoke-virtual {p1, p0, v0}, Lqzm;->Z(Lqzl;I)V

    .line 67
    .line 68
    .line 69
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 0

    .line 1
    iget-object p0, p0, Levl;->c:Ljava/lang/Runnable;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final c(Ljava/lang/Runnable;)V
    .locals 0

    .line 1
    iput-object p1, p0, Levl;->c:Ljava/lang/Runnable;

    .line 2
    .line 3
    return-void
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 3

    .line 1
    invoke-static {}, Lojp;->b()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-nez v0, :cond_1

    .line 7
    .line 8
    invoke-static {}, Loaq;->e()Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    const/4 v2, 0x1

    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    iget-object p0, p0, Levl;->b:Lqzm;

    .line 16
    .line 17
    const v0, 0x7f140a82

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0, v0, v1}, Lcgm;->x(IZ)Z

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    if-nez p0, :cond_1

    .line 25
    .line 26
    :cond_0
    move v1, v2

    .line 27
    :cond_1
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    return-object p0
.end method

.method public final gp(Lqzm;Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Levl;->a()V

    .line 2
    .line 3
    .line 4
    return-void
.end method
