.class public final Luw;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field a:Ljava/lang/Object;

.field b:I

.field final synthetic c:Luz;

.field final synthetic d:Ljava/util/Map;

.field final synthetic e:Lwt;

.field final synthetic f:Laqy;

.field final synthetic g:Lahe;


# direct methods
.method public constructor <init>(Luz;Lacvx;Ljava/util/Map;Lwt;Laqy;Lahe;I)V
    .locals 0

    .line 1
    iput p7, p0, Luw;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Luw;->c:Luz;

    .line 4
    .line 5
    iput-object p3, p0, Luw;->d:Ljava/util/Map;

    .line 6
    .line 7
    iput-object p4, p0, Luw;->e:Lwt;

    .line 8
    .line 9
    iput-object p5, p0, Luw;->f:Laqy;

    .line 10
    .line 11
    iput-object p6, p0, Luw;->g:Lahe;

    .line 12
    .line 13
    const/4 p1, 0x2

    .line 14
    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public constructor <init>(Luz;Lacvx;Ljava/util/Map;Lwt;Laqy;Lahe;I[B)V
    .locals 0

    .line 18
    iput p7, p0, Luw;->$cid:I

    iput-object p1, p0, Luw;->c:Luz;

    iput-object p3, p0, Luw;->d:Ljava/util/Map;

    iput-object p4, p0, Luw;->e:Lwt;

    iput-object p5, p0, Luw;->f:Laqy;

    iput-object p6, p0, Luw;->g:Lahe;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget v0, p0, Luw;->$cid:I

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
    check-cast p0, Luw;

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Luw;->b(Ljava/lang/Object;)Ljava/lang/Object;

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
    check-cast p0, Luw;

    .line 33
    .line 34
    invoke-virtual {p0, p1}, Luw;->b(Ljava/lang/Object;)Ljava/lang/Object;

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
    iget v0, p0, Luw;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    sget-object v0, Lacwf;->a:Lacwf;

    .line 7
    .line 8
    iget v2, p0, Luw;->b:I

    .line 9
    .line 10
    if-eqz v2, :cond_0

    .line 11
    .line 12
    iget-object p0, p0, Luw;->a:Ljava/lang/Object;

    .line 13
    .line 14
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_0

    .line 15
    .line 16
    .line 17
    goto :goto_2

    .line 18
    :catch_0
    move-exception p1

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    iget-object p1, p0, Luw;->c:Luz;

    .line 24
    .line 25
    iget-object v2, p0, Luw;->d:Ljava/util/Map;

    .line 26
    .line 27
    iget-object v3, p0, Luw;->e:Lwt;

    .line 28
    .line 29
    iget-object v4, p0, Luw;->f:Laqy;

    .line 30
    .line 31
    iget-object v5, p0, Luw;->g:Lahe;

    .line 32
    .line 33
    invoke-virtual {p1}, Luz;->a()Lxg;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    invoke-interface {p1, v2, v3, v4, v5}, Lwu;->j(Ljava/util/Map;Lwt;Laqy;Lahe;)Ladco;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    :try_start_1
    iput-object p1, p0, Luw;->a:Ljava/lang/Object;

    .line 42
    .line 43
    iput v1, p0, Luw;->b:I

    .line 44
    .line 45
    move-object v1, p1

    .line 46
    check-cast v1, Ladef;

    .line 47
    .line 48
    invoke-virtual {v1, p0}, Ladef;->C(Lacvx;)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object p1
    :try_end_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_1

    .line 52
    if-ne p1, v0, :cond_3

    .line 53
    .line 54
    goto :goto_1

    .line 55
    :catch_1
    move-exception p0

    .line 56
    move-object v6, p1

    .line 57
    move-object p1, p0

    .line 58
    move-object p0, v6

    .line 59
    :goto_0
    invoke-interface {p0, p1}, Ladco;->t(Ljava/util/concurrent/CancellationException;)V

    .line 60
    .line 61
    .line 62
    throw p1

    .line 63
    :cond_1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 64
    .line 65
    iget v2, p0, Luw;->b:I

    .line 66
    .line 67
    if-eqz v2, :cond_2

    .line 68
    .line 69
    iget-object p0, p0, Luw;->a:Ljava/lang/Object;

    .line 70
    .line 71
    :try_start_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_2
    .catch Ljava/util/concurrent/CancellationException; {:try_start_2 .. :try_end_2} :catch_2

    .line 72
    .line 73
    .line 74
    goto :goto_2

    .line 75
    :catch_2
    move-exception p1

    .line 76
    goto :goto_3

    .line 77
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 78
    .line 79
    .line 80
    iget-object p1, p0, Luw;->c:Luz;

    .line 81
    .line 82
    iget-object v2, p0, Luw;->d:Ljava/util/Map;

    .line 83
    .line 84
    iget-object v3, p0, Luw;->e:Lwt;

    .line 85
    .line 86
    iget-object v4, p0, Luw;->f:Laqy;

    .line 87
    .line 88
    iget-object v5, p0, Luw;->g:Lahe;

    .line 89
    .line 90
    invoke-virtual {p1}, Luz;->a()Lxg;

    .line 91
    .line 92
    .line 93
    move-result-object p1

    .line 94
    invoke-interface {p1, v2, v3, v4, v5}, Lwu;->m(Ljava/util/Map;Lwt;Laqy;Lahe;)Ladco;

    .line 95
    .line 96
    .line 97
    move-result-object p1

    .line 98
    :try_start_3
    iput-object p1, p0, Luw;->a:Ljava/lang/Object;

    .line 99
    .line 100
    iput v1, p0, Luw;->b:I

    .line 101
    .line 102
    invoke-interface {p1, p0}, Ladco;->a(Lacvx;)Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object p1
    :try_end_3
    .catch Ljava/util/concurrent/CancellationException; {:try_start_3 .. :try_end_3} :catch_3

    .line 106
    if-ne p1, v0, :cond_3

    .line 107
    .line 108
    :goto_1
    move-object p1, v0

    .line 109
    :cond_3
    :goto_2
    return-object p1

    .line 110
    :catch_3
    move-exception p0

    .line 111
    move-object v6, p1

    .line 112
    move-object p1, p0

    .line 113
    move-object p0, v6

    .line 114
    :goto_3
    invoke-interface {p0, p1}, Ladco;->t(Ljava/util/concurrent/CancellationException;)V

    .line 115
    .line 116
    .line 117
    throw p1
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 9

    .line 1
    iget p1, p0, Luw;->$cid:I

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    new-instance v0, Luw;

    .line 6
    .line 7
    iget-object v1, p0, Luw;->c:Luz;

    .line 8
    .line 9
    iget-object v3, p0, Luw;->d:Ljava/util/Map;

    .line 10
    .line 11
    iget-object v4, p0, Luw;->e:Lwt;

    .line 12
    .line 13
    iget-object v5, p0, Luw;->f:Laqy;

    .line 14
    .line 15
    iget-object v6, p0, Luw;->g:Lahe;

    .line 16
    .line 17
    const/4 v7, 0x1

    .line 18
    const/4 v8, 0x0

    .line 19
    move-object v2, p2

    .line 20
    invoke-direct/range {v0 .. v8}, Luw;-><init>(Luz;Lacvx;Ljava/util/Map;Lwt;Laqy;Lahe;I[B)V

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    move-object v2, p2

    .line 25
    new-instance v0, Luw;

    .line 26
    .line 27
    iget-object v1, p0, Luw;->c:Luz;

    .line 28
    .line 29
    iget-object v3, p0, Luw;->d:Ljava/util/Map;

    .line 30
    .line 31
    iget-object v4, p0, Luw;->e:Lwt;

    .line 32
    .line 33
    iget-object v5, p0, Luw;->f:Laqy;

    .line 34
    .line 35
    iget-object v6, p0, Luw;->g:Lahe;

    .line 36
    .line 37
    const/4 v7, 0x0

    .line 38
    invoke-direct/range {v0 .. v7}, Luw;-><init>(Luz;Lacvx;Ljava/util/Map;Lwt;Laqy;Lahe;I)V

    .line 39
    .line 40
    .line 41
    :goto_0
    return-object v0
.end method
