.class final Lbth;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field a:Ljava/lang/Object;

.field b:I

.field final synthetic c:Lbua;

.field final synthetic d:Lacxw;


# direct methods
.method public constructor <init>(Lbua;Lacxw;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lbth;->c:Lbua;

    .line 2
    .line 3
    iput-object p2, p0, Lbth;->d:Lacxw;

    .line 4
    .line 5
    const/4 p1, 0x1

    .line 6
    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Lacvx;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lacwm;->d(Lacvx;)Lacvx;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object p1, Lactx;->a:Lactx;

    .line 8
    .line 9
    check-cast p0, Lbth;

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Lbth;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 5

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Lbth;->b:I

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    if-eqz v1, :cond_1

    .line 7
    .line 8
    if-eq v1, v2, :cond_0

    .line 9
    .line 10
    iget-object p0, p0, Lbth;->a:Ljava/lang/Object;

    .line 11
    .line 12
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    goto :goto_1

    .line 16
    :cond_0
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 17
    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_1
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    :try_start_1
    iget-object p1, p0, Lbth;->c:Lbua;

    .line 24
    .line 25
    iget-object v1, p0, Lbth;->d:Lacxw;

    .line 26
    .line 27
    iput v2, p0, Lbth;->b:I

    .line 28
    .line 29
    invoke-virtual {p1, v2, v1, p0}, Lbua;->f(ZLacxw;Lacvx;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    if-eq p1, v0, :cond_2

    .line 34
    .line 35
    :goto_0
    check-cast p1, Lbut;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 36
    .line 37
    goto :goto_2

    .line 38
    :catchall_0
    move-exception p1

    .line 39
    iget-object v1, p0, Lbth;->d:Lacxw;

    .line 40
    .line 41
    sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 42
    .line 43
    iput-object p1, p0, Lbth;->a:Ljava/lang/Object;

    .line 44
    .line 45
    const/4 v3, 0x2

    .line 46
    iput v3, p0, Lbth;->b:I

    .line 47
    .line 48
    invoke-interface {v1, v2, p0}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    if-eq p0, v0, :cond_2

    .line 53
    .line 54
    move-object v4, p1

    .line 55
    move-object p1, p0

    .line 56
    move-object p0, v4

    .line 57
    :goto_1
    check-cast p1, Ljava/lang/Number;

    .line 58
    .line 59
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 60
    .line 61
    .line 62
    move-result p1

    .line 63
    new-instance v0, Lbun;

    .line 64
    .line 65
    check-cast p0, Ljava/lang/Throwable;

    .line 66
    .line 67
    invoke-direct {v0, p0, p1}, Lbun;-><init>(Ljava/lang/Throwable;I)V

    .line 68
    .line 69
    .line 70
    move-object p1, v0

    .line 71
    :goto_2
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 72
    .line 73
    new-instance v0, Lactk;

    .line 74
    .line 75
    invoke-direct {v0, p1, p0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 76
    .line 77
    .line 78
    :cond_2
    return-object v0
.end method

.method public final d(Lacvx;)Lacvx;
    .locals 2

    .line 1
    new-instance v0, Lbth;

    .line 2
    .line 3
    iget-object v1, p0, Lbth;->c:Lbua;

    .line 4
    .line 5
    iget-object p0, p0, Lbth;->d:Lacxw;

    .line 6
    .line 7
    invoke-direct {v0, v1, p0, p1}, Lbth;-><init>(Lbua;Lacxw;Lacvx;)V

    .line 8
    .line 9
    .line 10
    return-object v0
.end method
