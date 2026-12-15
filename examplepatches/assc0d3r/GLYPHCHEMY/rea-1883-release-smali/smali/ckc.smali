.class public final Lckc;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field a:I

.field final synthetic b:Lcig;

.field final synthetic c:Z

.field final synthetic d:Z

.field final synthetic e:Lacxs;


# direct methods
.method public constructor <init>(Lacvx;Lcig;ZZLacxs;I)V
    .locals 0

    .line 1
    iput p6, p0, Lckc;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lckc;->b:Lcig;

    .line 4
    .line 5
    iput-boolean p3, p0, Lckc;->c:Z

    .line 6
    .line 7
    iput-boolean p4, p0, Lckc;->d:Z

    .line 8
    .line 9
    iput-object p5, p0, Lckc;->e:Lacxs;

    .line 10
    .line 11
    const/4 p2, 0x2

    .line 12
    invoke-direct {p0, p2, p1}, Lacws;-><init>(ILacvx;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public constructor <init>(Lcig;ZZLacxs;Lacvx;I)V
    .locals 0

    .line 16
    iput p6, p0, Lckc;->$cid:I

    iput-object p1, p0, Lckc;->b:Lcig;

    iput-boolean p2, p0, Lckc;->d:Z

    iput-boolean p3, p0, Lckc;->c:Z

    iput-object p4, p0, Lckc;->e:Lacxs;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p5}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget v0, p0, Lckc;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Ladci;

    .line 6
    .line 7
    check-cast p2, Lacvx;

    .line 8
    .line 9
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    sget-object p1, Lactx;->a:Lactx;

    .line 14
    .line 15
    check-cast p0, Lckc;

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Lckc;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    check-cast p1, Ladci;

    .line 23
    .line 24
    check-cast p2, Lacvx;

    .line 25
    .line 26
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    sget-object p1, Lactx;->a:Lactx;

    .line 31
    .line 32
    check-cast p0, Lckc;

    .line 33
    .line 34
    invoke-virtual {p0, p1}, Lckc;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 10

    .line 1
    iget v0, p0, Lckc;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_2

    .line 5
    .line 6
    sget-object v0, Lacwf;->a:Lacwf;

    .line 7
    .line 8
    iget v2, p0, Lckc;->a:I

    .line 9
    .line 10
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    if-nez v2, :cond_3

    .line 14
    .line 15
    iget-object v5, p0, Lckc;->b:Lcig;

    .line 16
    .line 17
    invoke-virtual {v5}, Lcig;->t()Z

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    const/4 v2, 0x0

    .line 22
    if-eqz p1, :cond_0

    .line 23
    .line 24
    invoke-virtual {v5}, Lcig;->u()Z

    .line 25
    .line 26
    .line 27
    move-result p1

    .line 28
    if-nez p1, :cond_1

    .line 29
    .line 30
    :cond_0
    iget-boolean p1, p0, Lckc;->d:Z

    .line 31
    .line 32
    if-eqz p1, :cond_1

    .line 33
    .line 34
    move v3, v1

    .line 35
    goto :goto_0

    .line 36
    :cond_1
    move v3, v2

    .line 37
    :goto_0
    iget-boolean v4, p0, Lckc;->c:Z

    .line 38
    .line 39
    iget-object v7, p0, Lckc;->e:Lacxs;

    .line 40
    .line 41
    new-instance v2, Lcke;

    .line 42
    .line 43
    const/4 v8, 0x1

    .line 44
    const/4 v9, 0x0

    .line 45
    const/4 v6, 0x0

    .line 46
    invoke-direct/range {v2 .. v9}, Lcke;-><init>(ZZLcig;Lacvx;Lacxs;I[B)V

    .line 47
    .line 48
    .line 49
    iput v1, p0, Lckc;->a:I

    .line 50
    .line 51
    invoke-virtual {v5, v2, p0}, Lcig;->y(Lacxw;Lacvx;)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    if-ne p1, v0, :cond_3

    .line 56
    .line 57
    goto :goto_1

    .line 58
    :cond_2
    sget-object v0, Lacwf;->a:Lacwf;

    .line 59
    .line 60
    iget v2, p0, Lckc;->a:I

    .line 61
    .line 62
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    if-nez v2, :cond_3

    .line 66
    .line 67
    iget-object v5, p0, Lckc;->b:Lcig;

    .line 68
    .line 69
    iget-boolean v4, p0, Lckc;->c:Z

    .line 70
    .line 71
    iget-boolean v3, p0, Lckc;->d:Z

    .line 72
    .line 73
    iget-object v7, p0, Lckc;->e:Lacxs;

    .line 74
    .line 75
    new-instance v2, Lcke;

    .line 76
    .line 77
    const/4 v6, 0x0

    .line 78
    const/4 v8, 0x0

    .line 79
    invoke-direct/range {v2 .. v8}, Lcke;-><init>(ZZLcig;Lacvx;Lacxs;I)V

    .line 80
    .line 81
    .line 82
    iput v1, p0, Lckc;->a:I

    .line 83
    .line 84
    invoke-virtual {v5, v2, p0}, Lcig;->y(Lacxw;Lacvx;)Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    if-ne p1, v0, :cond_3

    .line 89
    .line 90
    :goto_1
    move-object p1, v0

    .line 91
    :cond_3
    return-object p1
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 7

    .line 1
    iget p1, p0, Lckc;->$cid:I

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    new-instance v0, Lckc;

    .line 6
    .line 7
    iget-object v1, p0, Lckc;->b:Lcig;

    .line 8
    .line 9
    iget-boolean v2, p0, Lckc;->d:Z

    .line 10
    .line 11
    iget-boolean v3, p0, Lckc;->c:Z

    .line 12
    .line 13
    iget-object v4, p0, Lckc;->e:Lacxs;

    .line 14
    .line 15
    const/4 v6, 0x1

    .line 16
    move-object v5, p2

    .line 17
    invoke-direct/range {v0 .. v6}, Lckc;-><init>(Lcig;ZZLacxs;Lacvx;I)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    move-object v1, p2

    .line 22
    iget-object v2, p0, Lckc;->b:Lcig;

    .line 23
    .line 24
    iget-boolean v3, p0, Lckc;->c:Z

    .line 25
    .line 26
    iget-boolean v4, p0, Lckc;->d:Z

    .line 27
    .line 28
    iget-object v5, p0, Lckc;->e:Lacxs;

    .line 29
    .line 30
    new-instance v0, Lckc;

    .line 31
    .line 32
    const/4 v6, 0x0

    .line 33
    invoke-direct/range {v0 .. v6}, Lckc;-><init>(Lacvx;Lcig;ZZLacxs;I)V

    .line 34
    .line 35
    .line 36
    :goto_0
    return-object v0
.end method
