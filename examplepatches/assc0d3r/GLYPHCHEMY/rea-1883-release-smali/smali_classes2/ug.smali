.class public final Lug;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field a:I

.field final synthetic b:I

.field final synthetic c:J

.field final synthetic d:Lahe;


# direct methods
.method public constructor <init>(Lacvx;ILahe;JI)V
    .locals 0

    .line 1
    iput p6, p0, Lug;->$cid:I

    .line 2
    .line 3
    iput p2, p0, Lug;->b:I

    .line 4
    .line 5
    iput-object p3, p0, Lug;->d:Lahe;

    .line 6
    .line 7
    iput-wide p4, p0, Lug;->c:J

    .line 8
    .line 9
    const/4 p2, 0x2

    .line 10
    invoke-direct {p0, p2, p1}, Lacws;-><init>(ILacvx;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Lacvx;ILahe;JI[B)V
    .locals 0

    .line 14
    iput p6, p0, Lug;->$cid:I

    iput p2, p0, Lug;->b:I

    iput-object p3, p0, Lug;->d:Lahe;

    iput-wide p4, p0, Lug;->c:J

    const/4 p2, 0x2

    invoke-direct {p0, p2, p1}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget v0, p0, Lug;->$cid:I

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
    check-cast p0, Lug;

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Lug;->b(Ljava/lang/Object;)Ljava/lang/Object;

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
    check-cast p0, Lug;

    .line 33
    .line 34
    invoke-virtual {p0, p1}, Lug;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 7

    .line 1
    iget v0, p0, Lug;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x1

    .line 6
    if-eqz v0, :cond_3

    .line 7
    .line 8
    sget-object v0, Lacwf;->a:Lacwf;

    .line 9
    .line 10
    iget v4, p0, Lug;->a:I

    .line 11
    .line 12
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    if-eqz v4, :cond_0

    .line 16
    .line 17
    if-eq v4, v3, :cond_2

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    iget p1, p0, Lug;->b:I

    .line 21
    .line 22
    iget-object v4, p0, Lug;->d:Lahe;

    .line 23
    .line 24
    if-nez p1, :cond_1

    .line 25
    .line 26
    move v2, v3

    .line 27
    :cond_1
    iget-wide v5, p0, Lug;->c:J

    .line 28
    .line 29
    iput v3, p0, Lug;->a:I

    .line 30
    .line 31
    invoke-virtual {v4, v2, v2, v5, v6}, Lahe;->e(ZZJ)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    if-eq p1, v0, :cond_7

    .line 36
    .line 37
    :cond_2
    check-cast p1, Ladco;

    .line 38
    .line 39
    iput v1, p0, Lug;->a:I

    .line 40
    .line 41
    invoke-interface {p1, p0}, Ladco;->o(Lacvx;)Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    if-eq p0, v0, :cond_7

    .line 46
    .line 47
    :goto_0
    sget-object p1, Lactx;->a:Lactx;

    .line 48
    .line 49
    goto :goto_1

    .line 50
    :cond_3
    sget-object v0, Lacwf;->a:Lacwf;

    .line 51
    .line 52
    iget v4, p0, Lug;->a:I

    .line 53
    .line 54
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 55
    .line 56
    .line 57
    if-eqz v4, :cond_4

    .line 58
    .line 59
    if-eq v4, v3, :cond_6

    .line 60
    .line 61
    goto :goto_1

    .line 62
    :cond_4
    iget p1, p0, Lug;->b:I

    .line 63
    .line 64
    iget-object v4, p0, Lug;->d:Lahe;

    .line 65
    .line 66
    if-nez p1, :cond_5

    .line 67
    .line 68
    move v2, v3

    .line 69
    :cond_5
    iget-wide v5, p0, Lug;->c:J

    .line 70
    .line 71
    iput v3, p0, Lug;->a:I

    .line 72
    .line 73
    invoke-virtual {v4, v2, v2, v5, v6}, Lahe;->e(ZZJ)Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    if-eq p1, v0, :cond_7

    .line 78
    .line 79
    :cond_6
    check-cast p1, Ladco;

    .line 80
    .line 81
    iput v1, p0, Lug;->a:I

    .line 82
    .line 83
    invoke-interface {p1, p0}, Ladco;->a(Lacvx;)Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object p1

    .line 87
    if-ne p1, v0, :cond_8

    .line 88
    .line 89
    :cond_7
    move-object p1, v0

    .line 90
    :cond_8
    :goto_1
    return-object p1
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 8

    .line 1
    iget p1, p0, Lug;->$cid:I

    .line 2
    .line 3
    iget v2, p0, Lug;->b:I

    .line 4
    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    iget-object v3, p0, Lug;->d:Lahe;

    .line 8
    .line 9
    iget-wide v4, p0, Lug;->c:J

    .line 10
    .line 11
    new-instance v0, Lug;

    .line 12
    .line 13
    const/4 v6, 0x1

    .line 14
    const/4 v7, 0x0

    .line 15
    move-object v1, p2

    .line 16
    invoke-direct/range {v0 .. v7}, Lug;-><init>(Lacvx;ILahe;JI[B)V

    .line 17
    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    move-object v1, p2

    .line 21
    iget-object v3, p0, Lug;->d:Lahe;

    .line 22
    .line 23
    iget-wide v4, p0, Lug;->c:J

    .line 24
    .line 25
    new-instance v0, Lug;

    .line 26
    .line 27
    const/4 v6, 0x0

    .line 28
    invoke-direct/range {v0 .. v6}, Lug;-><init>(Lacvx;ILahe;JI)V

    .line 29
    .line 30
    .line 31
    :goto_0
    return-object v0
.end method
