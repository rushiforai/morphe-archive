.class public final Ladd;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I

.field a:I

.field final synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lacxs;Lacvx;I)V
    .locals 0

    .line 1
    iput p3, p0, Ladd;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Ladd;->b:Ljava/lang/Object;

    .line 4
    .line 5
    const/4 p1, 0x1

    .line 6
    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Ladc;Lacvx;I)V
    .locals 0

    .line 10
    iput p3, p0, Ladd;->$cid:I

    iput-object p1, p0, Ladd;->b:Ljava/lang/Object;

    const/4 p1, 0x1

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Lbsj;Lacvx;I)V
    .locals 0

    .line 11
    iput p3, p0, Ladd;->$cid:I

    iput-object p1, p0, Ladd;->b:Ljava/lang/Object;

    const/4 p1, 0x1

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Luj;Lacvx;I)V
    .locals 0

    .line 12
    iput p3, p0, Ladd;->$cid:I

    iput-object p1, p0, Ladd;->b:Ljava/lang/Object;

    const/4 p1, 0x1

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 1
    iget v0, p0, Ladd;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_1

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_0

    .line 10
    .line 11
    check-cast p1, Lacvx;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lacwm;->d(Lacvx;)Lacvx;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    sget-object p1, Lactx;->a:Lactx;

    .line 18
    .line 19
    check-cast p0, Ladd;

    .line 20
    .line 21
    invoke-virtual {p0, p1}, Ladd;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    check-cast p1, Lacvx;

    .line 27
    .line 28
    invoke-virtual {p0, p1}, Lacwm;->d(Lacvx;)Lacvx;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    sget-object p1, Lactx;->a:Lactx;

    .line 33
    .line 34
    check-cast p0, Ladd;

    .line 35
    .line 36
    invoke-virtual {p0, p1}, Ladd;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :cond_1
    check-cast p1, Lacvx;

    .line 42
    .line 43
    invoke-virtual {p0, p1}, Lacwm;->d(Lacvx;)Lacvx;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    sget-object p1, Lactx;->a:Lactx;

    .line 48
    .line 49
    check-cast p0, Ladd;

    .line 50
    .line 51
    invoke-virtual {p0, p1}, Ladd;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    goto :goto_0

    .line 56
    :cond_2
    check-cast p1, Lacvx;

    .line 57
    .line 58
    invoke-virtual {p0, p1}, Lacwm;->d(Lacvx;)Lacvx;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    sget-object p1, Lactx;->a:Lactx;

    .line 63
    .line 64
    check-cast p0, Ladd;

    .line 65
    .line 66
    invoke-virtual {p0, p1}, Ladd;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 3

    .line 1
    iget v0, p0, Ladd;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_3

    .line 5
    .line 6
    if-eq v0, v1, :cond_2

    .line 7
    .line 8
    const/4 v2, 0x2

    .line 9
    if-eq v0, v2, :cond_0

    .line 10
    .line 11
    sget-object v0, Lacwf;->a:Lacwf;

    .line 12
    .line 13
    iget v2, p0, Ladd;->a:I

    .line 14
    .line 15
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    if-nez v2, :cond_7

    .line 19
    .line 20
    iget-object p1, p0, Ladd;->b:Ljava/lang/Object;

    .line 21
    .line 22
    iput v1, p0, Ladd;->a:I

    .line 23
    .line 24
    invoke-interface {p1, p0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    if-ne p1, v0, :cond_7

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    sget-object v0, Lacwf;->a:Lacwf;

    .line 32
    .line 33
    iget v2, p0, Ladd;->a:I

    .line 34
    .line 35
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    if-nez v2, :cond_1

    .line 39
    .line 40
    iget-object p1, p0, Ladd;->b:Ljava/lang/Object;

    .line 41
    .line 42
    iput v1, p0, Ladd;->a:I

    .line 43
    .line 44
    invoke-interface {p1}, Lbsj;->a()Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    if-eq p0, v0, :cond_5

    .line 49
    .line 50
    :cond_1
    sget-object p1, Lactx;->a:Lactx;

    .line 51
    .line 52
    goto :goto_1

    .line 53
    :cond_2
    sget-object v0, Lacwf;->a:Lacwf;

    .line 54
    .line 55
    iget v2, p0, Ladd;->a:I

    .line 56
    .line 57
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    if-nez v2, :cond_7

    .line 61
    .line 62
    iget-object p1, p0, Ladd;->b:Ljava/lang/Object;

    .line 63
    .line 64
    iput v1, p0, Ladd;->a:I

    .line 65
    .line 66
    check-cast p1, Luj;

    .line 67
    .line 68
    invoke-virtual {p1, p0}, Luj;->g(Lacvx;)Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object p1

    .line 72
    if-ne p1, v0, :cond_7

    .line 73
    .line 74
    goto :goto_0

    .line 75
    :cond_3
    sget-object v0, Lacwf;->a:Lacwf;

    .line 76
    .line 77
    iget v2, p0, Ladd;->a:I

    .line 78
    .line 79
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 80
    .line 81
    .line 82
    if-nez v2, :cond_6

    .line 83
    .line 84
    iget-object p1, p0, Ladd;->b:Ljava/lang/Object;

    .line 85
    .line 86
    iput v1, p0, Ladd;->a:I

    .line 87
    .line 88
    check-cast p1, Ladc;

    .line 89
    .line 90
    iget-object p1, p1, Ladc;->e:Ladby;

    .line 91
    .line 92
    invoke-virtual {p1, p0}, Ladef;->C(Lacvx;)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    if-eq p0, v0, :cond_4

    .line 97
    .line 98
    sget-object p0, Lactx;->a:Lactx;

    .line 99
    .line 100
    :cond_4
    if-ne p0, v0, :cond_6

    .line 101
    .line 102
    :cond_5
    :goto_0
    move-object p1, v0

    .line 103
    goto :goto_1

    .line 104
    :cond_6
    sget-object p1, Lactx;->a:Lactx;

    .line 105
    .line 106
    :cond_7
    :goto_1
    return-object p1
.end method

.method public final d(Lacvx;)Lacvx;
    .locals 2

    .line 1
    iget v0, p0, Ladd;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_1

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_0

    .line 10
    .line 11
    new-instance v0, Ladd;

    .line 12
    .line 13
    iget-object p0, p0, Ladd;->b:Ljava/lang/Object;

    .line 14
    .line 15
    const/4 v1, 0x3

    .line 16
    invoke-direct {v0, p0, p1, v1}, Ladd;-><init>(Lacxs;Lacvx;I)V

    .line 17
    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Ladd;

    .line 21
    .line 22
    iget-object p0, p0, Ladd;->b:Ljava/lang/Object;

    .line 23
    .line 24
    invoke-direct {v0, p0, p1, v1}, Ladd;-><init>(Lbsj;Lacvx;I)V

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_1
    iget-object p0, p0, Ladd;->b:Ljava/lang/Object;

    .line 29
    .line 30
    new-instance v0, Ladd;

    .line 31
    .line 32
    check-cast p0, Luj;

    .line 33
    .line 34
    invoke-direct {v0, p0, p1, v1}, Ladd;-><init>(Luj;Lacvx;I)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_2
    iget-object p0, p0, Ladd;->b:Ljava/lang/Object;

    .line 39
    .line 40
    new-instance v0, Ladd;

    .line 41
    .line 42
    check-cast p0, Ladc;

    .line 43
    .line 44
    const/4 v1, 0x0

    .line 45
    invoke-direct {v0, p0, p1, v1}, Ladd;-><init>(Ladc;Lacvx;I)V

    .line 46
    .line 47
    .line 48
    :goto_0
    return-object v0
.end method
