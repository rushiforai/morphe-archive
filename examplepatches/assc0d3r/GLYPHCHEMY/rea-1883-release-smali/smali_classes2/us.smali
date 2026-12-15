.class public final Lus;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field a:I

.field final synthetic b:I

.field final synthetic c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lacvx;ILahe;I)V
    .locals 0

    .line 1
    iput p4, p0, Lus;->$cid:I

    .line 2
    .line 3
    iput p2, p0, Lus;->b:I

    .line 4
    .line 5
    iput-object p3, p0, Lus;->c:Ljava/lang/Object;

    .line 6
    .line 7
    const/4 p2, 0x2

    .line 8
    invoke-direct {p0, p2, p1}, Lacws;-><init>(ILacvx;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Ladco;ILacvx;I)V
    .locals 0

    .line 12
    iput p4, p0, Lus;->$cid:I

    iput-object p1, p0, Lus;->c:Ljava/lang/Object;

    iput p2, p0, Lus;->b:I

    const/4 p1, 0x2

    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget v0, p0, Lus;->$cid:I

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
    check-cast p0, Lus;

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Lus;->b(Ljava/lang/Object;)Ljava/lang/Object;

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
    check-cast p0, Lus;

    .line 33
    .line 34
    invoke-virtual {p0, p1}, Lus;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 6

    .line 1
    iget v0, p0, Lus;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, 0x1

    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    sget-object v0, Lacwf;->a:Lacwf;

    .line 8
    .line 9
    iget v3, p0, Lus;->a:I

    .line 10
    .line 11
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    if-eq v3, v2, :cond_2

    .line 17
    .line 18
    goto :goto_2

    .line 19
    :cond_0
    iget p1, p0, Lus;->b:I

    .line 20
    .line 21
    iget-object v3, p0, Lus;->c:Ljava/lang/Object;

    .line 22
    .line 23
    if-nez p1, :cond_1

    .line 24
    .line 25
    move p1, v2

    .line 26
    goto :goto_0

    .line 27
    :cond_1
    const/4 p1, 0x0

    .line 28
    :goto_0
    sget-wide v4, Luk;->d:J

    .line 29
    .line 30
    iput v2, p0, Lus;->a:I

    .line 31
    .line 32
    check-cast v3, Lahe;

    .line 33
    .line 34
    invoke-virtual {v3, p1, v2, v4, v5}, Lahe;->e(ZZJ)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    if-eq p1, v0, :cond_6

    .line 39
    .line 40
    :cond_2
    check-cast p1, Ladco;

    .line 41
    .line 42
    iput v1, p0, Lus;->a:I

    .line 43
    .line 44
    invoke-interface {p1, p0}, Ladco;->a(Lacvx;)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    if-ne p1, v0, :cond_8

    .line 49
    .line 50
    goto :goto_1

    .line 51
    :cond_3
    sget-object v0, Lacwf;->a:Lacwf;

    .line 52
    .line 53
    iget v3, p0, Lus;->a:I

    .line 54
    .line 55
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 56
    .line 57
    .line 58
    if-eqz v3, :cond_4

    .line 59
    .line 60
    if-eq v3, v2, :cond_5

    .line 61
    .line 62
    goto :goto_2

    .line 63
    :cond_4
    iget-object p1, p0, Lus;->c:Ljava/lang/Object;

    .line 64
    .line 65
    iput v2, p0, Lus;->a:I

    .line 66
    .line 67
    invoke-interface {p1, p0}, Ladco;->a(Lacvx;)Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    if-eq p1, v0, :cond_6

    .line 72
    .line 73
    :cond_5
    iget v2, p0, Lus;->b:I

    .line 74
    .line 75
    check-cast p1, Ljava/util/List;

    .line 76
    .line 77
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 78
    .line 79
    .line 80
    move-result v3

    .line 81
    if-ge v2, v3, :cond_7

    .line 82
    .line 83
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object p1

    .line 87
    check-cast p1, Ladco;

    .line 88
    .line 89
    iput v1, p0, Lus;->a:I

    .line 90
    .line 91
    invoke-interface {p1, p0}, Ladco;->a(Lacvx;)Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    move-result-object p1

    .line 95
    if-ne p1, v0, :cond_8

    .line 96
    .line 97
    :cond_6
    :goto_1
    move-object p1, v0

    .line 98
    goto :goto_2

    .line 99
    :cond_7
    const/4 p1, 0x0

    .line 100
    :cond_8
    :goto_2
    return-object p1
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 2

    .line 1
    iget p1, p0, Lus;->$cid:I

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    iget p1, p0, Lus;->b:I

    .line 6
    .line 7
    iget-object p0, p0, Lus;->c:Ljava/lang/Object;

    .line 8
    .line 9
    new-instance v0, Lus;

    .line 10
    .line 11
    check-cast p0, Lahe;

    .line 12
    .line 13
    const/4 v1, 0x1

    .line 14
    invoke-direct {v0, p2, p1, p0, v1}, Lus;-><init>(Lacvx;ILahe;I)V

    .line 15
    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    new-instance v0, Lus;

    .line 19
    .line 20
    iget-object p1, p0, Lus;->c:Ljava/lang/Object;

    .line 21
    .line 22
    iget p0, p0, Lus;->b:I

    .line 23
    .line 24
    const/4 v1, 0x0

    .line 25
    invoke-direct {v0, p1, p0, p2, v1}, Lus;-><init>(Ladco;ILacvx;I)V

    .line 26
    .line 27
    .line 28
    :goto_0
    return-object v0
.end method
