.class final Luf;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:I

.field synthetic b:Ljava/lang/Object;

.field final synthetic c:Z

.field final synthetic d:Luj;

.field final synthetic e:Z

.field final synthetic f:I

.field final synthetic g:Z

.field final synthetic h:Z


# direct methods
.method public constructor <init>(ZLuj;ZIZZLacvx;)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Luf;->c:Z

    .line 2
    .line 3
    iput-object p2, p0, Luf;->d:Luj;

    .line 4
    .line 5
    iput-boolean p3, p0, Luf;->e:Z

    .line 6
    .line 7
    iput p4, p0, Luf;->f:I

    .line 8
    .line 9
    iput-boolean p5, p0, Luf;->g:Z

    .line 10
    .line 11
    iput-boolean p6, p0, Luf;->h:Z

    .line 12
    .line 13
    const/4 p1, 0x2

    .line 14
    invoke-direct {p0, p1, p7}, Lacws;-><init>(ILacvx;)V

    .line 15
    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Lahe;

    .line 2
    .line 3
    check-cast p2, Lacvx;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object p1, Lactx;->a:Lactx;

    .line 10
    .line 11
    check-cast p0, Luf;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Luf;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 6

    .line 1
    iget-object v0, p0, Luf;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Lahe;

    .line 4
    .line 5
    sget-object v1, Lacwf;->a:Lacwf;

    .line 6
    .line 7
    iget v2, p0, Luf;->a:I

    .line 8
    .line 9
    const/4 v3, 0x1

    .line 10
    const/4 v4, 0x3

    .line 11
    const-string v5, "CXCP"

    .line 12
    .line 13
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    if-eqz v2, :cond_0

    .line 17
    .line 18
    if-eq v2, v3, :cond_4

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    iget-boolean p1, p0, Luf;->c:Z

    .line 22
    .line 23
    const/4 v2, 0x0

    .line 24
    if-eqz p1, :cond_1

    .line 25
    .line 26
    invoke-static {v5, v4}, Lamq;->f(Ljava/lang/String;I)Z

    .line 27
    .line 28
    .line 29
    iget-object p1, p0, Luf;->d:Luj;

    .line 30
    .line 31
    iget-object p1, p1, Luj;->a:Lwn;

    .line 32
    .line 33
    invoke-virtual {p1, v2, v3, v2, v0}, Lwn;->c(IZZLahe;)Ladco;

    .line 34
    .line 35
    .line 36
    invoke-static {v5, v4}, Lamq;->f(Ljava/lang/String;I)Z

    .line 37
    .line 38
    .line 39
    :cond_1
    if-eqz v0, :cond_4

    .line 40
    .line 41
    iget-boolean p1, p0, Luf;->e:Z

    .line 42
    .line 43
    if-eqz p1, :cond_3

    .line 44
    .line 45
    invoke-static {v5, v4}, Lamq;->f(Ljava/lang/String;I)Z

    .line 46
    .line 47
    .line 48
    iget p1, p0, Luf;->f:I

    .line 49
    .line 50
    if-nez p1, :cond_2

    .line 51
    .line 52
    move v2, v3

    .line 53
    :cond_2
    iput-object v0, p0, Luf;->b:Ljava/lang/Object;

    .line 54
    .line 55
    iput v3, p0, Luf;->a:I

    .line 56
    .line 57
    invoke-virtual {v0, v2}, Lahe;->f(Z)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    if-ne p1, v1, :cond_4

    .line 62
    .line 63
    goto :goto_1

    .line 64
    :cond_3
    iget-boolean p1, p0, Luf;->g:Z

    .line 65
    .line 66
    if-eqz p1, :cond_4

    .line 67
    .line 68
    iget p1, p0, Luf;->f:I

    .line 69
    .line 70
    if-nez p1, :cond_4

    .line 71
    .line 72
    invoke-static {v5, v4}, Lamq;->f(Ljava/lang/String;I)Z

    .line 73
    .line 74
    .line 75
    sget-wide v2, Luk;->b:J

    .line 76
    .line 77
    iput-object v0, p0, Luf;->b:Ljava/lang/Object;

    .line 78
    .line 79
    const/4 p1, 0x2

    .line 80
    iput p1, p0, Luf;->a:I

    .line 81
    .line 82
    invoke-static {v0, v2, v3, p0}, Luj;->q(Lahe;JLacvx;)Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object p1

    .line 86
    if-eq p1, v1, :cond_7

    .line 87
    .line 88
    :goto_0
    invoke-static {v5, v4}, Lamq;->f(Ljava/lang/String;I)Z

    .line 89
    .line 90
    .line 91
    :cond_4
    iget-boolean p1, p0, Luf;->h:Z

    .line 92
    .line 93
    if-eqz p1, :cond_6

    .line 94
    .line 95
    invoke-static {v5, v4}, Lamq;->f(Ljava/lang/String;I)Z

    .line 96
    .line 97
    .line 98
    iget-object p0, p0, Luf;->d:Luj;

    .line 99
    .line 100
    iget-object p0, p0, Luj;->e:Lvp;

    .line 101
    .line 102
    if-eqz p0, :cond_5

    .line 103
    .line 104
    invoke-virtual {p0, v0}, Lvp;->i(Lahe;)V

    .line 105
    .line 106
    .line 107
    :cond_5
    invoke-static {v5, v4}, Lamq;->f(Ljava/lang/String;I)Z

    .line 108
    .line 109
    .line 110
    :cond_6
    sget-object v1, Lactx;->a:Lactx;

    .line 111
    .line 112
    :cond_7
    :goto_1
    return-object v1
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 8

    .line 1
    new-instance v0, Luf;

    .line 2
    .line 3
    iget-boolean v1, p0, Luf;->c:Z

    .line 4
    .line 5
    iget-object v2, p0, Luf;->d:Luj;

    .line 6
    .line 7
    iget-boolean v3, p0, Luf;->e:Z

    .line 8
    .line 9
    iget v4, p0, Luf;->f:I

    .line 10
    .line 11
    iget-boolean v5, p0, Luf;->g:Z

    .line 12
    .line 13
    iget-boolean v6, p0, Luf;->h:Z

    .line 14
    .line 15
    move-object v7, p2

    .line 16
    invoke-direct/range {v0 .. v7}, Luf;-><init>(ZLuj;ZIZZLacvx;)V

    .line 17
    .line 18
    .line 19
    iput-object p1, v0, Luf;->b:Ljava/lang/Object;

    .line 20
    .line 21
    return-object v0
.end method
