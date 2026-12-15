.class public final Lbtk;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I

.field a:I

.field final synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lbua;Lacvx;I)V
    .locals 0

    .line 1
    iput p3, p0, Lbtk;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lbtk;->b:Ljava/lang/Object;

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

.method public constructor <init>(Lbua;Lacvx;I[B)V
    .locals 0

    .line 10
    iput p3, p0, Lbtk;->$cid:I

    iput-object p1, p0, Lbtk;->b:Ljava/lang/Object;

    const/4 p1, 0x1

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Lvet;Lacvx;I)V
    .locals 0

    .line 11
    iput p3, p0, Lbtk;->$cid:I

    iput-object p1, p0, Lbtk;->b:Ljava/lang/Object;

    const/4 p1, 0x1

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 1
    iget v0, p0, Lbtk;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    check-cast p1, Lacvx;

    .line 9
    .line 10
    invoke-virtual {p0, p1}, Lacwm;->d(Lacvx;)Lacvx;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    sget-object p1, Lactx;->a:Lactx;

    .line 15
    .line 16
    check-cast p0, Lbtk;

    .line 17
    .line 18
    invoke-virtual {p0, p1}, Lbtk;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    check-cast p1, Lacvx;

    .line 24
    .line 25
    invoke-virtual {p0, p1}, Lacwm;->d(Lacvx;)Lacvx;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    sget-object p1, Lactx;->a:Lactx;

    .line 30
    .line 31
    check-cast p0, Lbtk;

    .line 32
    .line 33
    invoke-virtual {p0, p1}, Lbtk;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    goto :goto_0

    .line 38
    :cond_1
    check-cast p1, Lacvx;

    .line 39
    .line 40
    invoke-virtual {p0, p1}, Lacwm;->d(Lacvx;)Lacvx;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    sget-object p1, Lactx;->a:Lactx;

    .line 45
    .line 46
    check-cast p0, Lbtk;

    .line 47
    .line 48
    invoke-virtual {p0, p1}, Lbtk;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 4

    .line 1
    iget v0, p0, Lbtk;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    if-eq v0, v2, :cond_1

    .line 8
    .line 9
    sget-object v0, Lacwf;->a:Lacwf;

    .line 10
    .line 11
    iget v3, p0, Lbtk;->a:I

    .line 12
    .line 13
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    if-nez v3, :cond_0

    .line 17
    .line 18
    iget-object p1, p0, Lbtk;->b:Ljava/lang/Object;

    .line 19
    .line 20
    iput v2, p0, Lbtk;->a:I

    .line 21
    .line 22
    new-instance v2, Ltkx;

    .line 23
    .line 24
    check-cast p1, Lvet;

    .line 25
    .line 26
    const/4 v3, 0x0

    .line 27
    invoke-direct {v2, p1, v1, v3}, Ltkx;-><init>(Lvet;Lacvx;I)V

    .line 28
    .line 29
    .line 30
    iget-object p1, p1, Lvet;->e:Ljava/lang/Object;

    .line 31
    .line 32
    invoke-static {p1, v2, p0}, Lacyz;->j(Lacwc;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    if-eq p1, v0, :cond_3

    .line 37
    .line 38
    :cond_0
    iget-object p0, p0, Lbtk;->b:Ljava/lang/Object;

    .line 39
    .line 40
    move-object v0, p1

    .line 41
    check-cast v0, Ljava/lang/Boolean;

    .line 42
    .line 43
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 44
    .line 45
    .line 46
    move-result v0

    .line 47
    check-cast p0, Lvet;

    .line 48
    .line 49
    iget-object p0, p0, Lvet;->c:Ljava/lang/Object;

    .line 50
    .line 51
    check-cast p0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 52
    .line 53
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 54
    .line 55
    .line 56
    goto :goto_1

    .line 57
    :cond_1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 58
    .line 59
    iget v1, p0, Lbtk;->a:I

    .line 60
    .line 61
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 62
    .line 63
    .line 64
    if-nez v1, :cond_4

    .line 65
    .line 66
    iget-object p1, p0, Lbtk;->b:Ljava/lang/Object;

    .line 67
    .line 68
    check-cast p1, Lbua;

    .line 69
    .line 70
    invoke-virtual {p1}, Lbua;->m()Lluk;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    iput v2, p0, Lbtk;->a:I

    .line 75
    .line 76
    invoke-virtual {p1}, Lluk;->l()Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object p1

    .line 80
    if-ne p1, v0, :cond_4

    .line 81
    .line 82
    goto :goto_0

    .line 83
    :cond_2
    sget-object v0, Lacwf;->a:Lacwf;

    .line 84
    .line 85
    iget v3, p0, Lbtk;->a:I

    .line 86
    .line 87
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 88
    .line 89
    .line 90
    if-nez v3, :cond_4

    .line 91
    .line 92
    iget-object p1, p0, Lbtk;->b:Ljava/lang/Object;

    .line 93
    .line 94
    check-cast p1, Lbua;

    .line 95
    .line 96
    invoke-virtual {p1}, Lbua;->i()Lbui;

    .line 97
    .line 98
    .line 99
    move-result-object p1

    .line 100
    iput v2, p0, Lbtk;->a:I

    .line 101
    .line 102
    new-instance v2, Lbuv;

    .line 103
    .line 104
    invoke-direct {v2, v1}, Lbuv;-><init>(Lacvx;)V

    .line 105
    .line 106
    .line 107
    invoke-virtual {p1, v2, p0}, Lbui;->b(Lacxx;Lacvx;)Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object p1

    .line 111
    if-ne p1, v0, :cond_4

    .line 112
    .line 113
    :cond_3
    :goto_0
    move-object p1, v0

    .line 114
    :cond_4
    :goto_1
    return-object p1
.end method

.method public final d(Lacvx;)Lacvx;
    .locals 3

    .line 1
    iget v0, p0, Lbtk;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object p0, p0, Lbtk;->b:Ljava/lang/Object;

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    if-eq v0, v1, :cond_0

    .line 9
    .line 10
    new-instance v0, Lbtk;

    .line 11
    .line 12
    check-cast p0, Lvet;

    .line 13
    .line 14
    const/4 v1, 0x2

    .line 15
    invoke-direct {v0, p0, p1, v1}, Lbtk;-><init>(Lvet;Lacvx;I)V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    new-instance v0, Lbtk;

    .line 20
    .line 21
    check-cast p0, Lbua;

    .line 22
    .line 23
    const/4 v2, 0x0

    .line 24
    invoke-direct {v0, p0, p1, v1, v2}, Lbtk;-><init>(Lbua;Lacvx;I[B)V

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_1
    iget-object p0, p0, Lbtk;->b:Ljava/lang/Object;

    .line 29
    .line 30
    new-instance v0, Lbtk;

    .line 31
    .line 32
    check-cast p0, Lbua;

    .line 33
    .line 34
    const/4 v1, 0x0

    .line 35
    invoke-direct {v0, p0, p1, v1}, Lbtk;-><init>(Lbua;Lacvx;I)V

    .line 36
    .line 37
    .line 38
    :goto_0
    return-object v0
.end method
