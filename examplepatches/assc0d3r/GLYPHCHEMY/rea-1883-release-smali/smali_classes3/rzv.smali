.class public final Lrzv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lryg;


# instance fields
.field private a:I

.field private final b:Lscn;

.field private c:Lrdo;


# direct methods
.method public constructor <init>(Lscn;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/16 v0, 0x64

    .line 5
    .line 6
    iput v0, p0, Lrzv;->a:I

    .line 7
    .line 8
    iput-object p1, p0, Lrzv;->b:Lscn;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a()Lwyx;
    .locals 7

    .line 1
    iget-object v0, p0, Lrzv;->c:Lrdo;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lxed;->a:Lwyx;

    .line 6
    .line 7
    goto :goto_2

    .line 8
    :cond_0
    new-instance v1, Lwys;

    .line 9
    .line 10
    const/4 v2, 0x4

    .line 11
    invoke-direct {v1, v2}, Lwym;-><init>(I)V

    .line 12
    .line 13
    .line 14
    invoke-static {}, Lsdb;->g()Z

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    if-eqz v2, :cond_1

    .line 19
    .line 20
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    invoke-static {v2}, Lsdb;->a(Lj$/time/Instant;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    goto :goto_0

    .line 29
    :cond_1
    const-string v2, ""

    .line 30
    .line 31
    :goto_0
    const/4 v3, 0x0

    .line 32
    :goto_1
    iget v4, p0, Lrzv;->a:I

    .line 33
    .line 34
    if-ge v3, v4, :cond_4

    .line 35
    .line 36
    invoke-virtual {v0}, Lrdo;->hasNext()Z

    .line 37
    .line 38
    .line 39
    move-result v4

    .line 40
    if-eqz v4, :cond_4

    .line 41
    .line 42
    invoke-virtual {v0}, Lrdo;->next()Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v4

    .line 46
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 47
    .line 48
    .line 49
    move-result v5

    .line 50
    if-nez v5, :cond_3

    .line 51
    .line 52
    move-object v5, v4

    .line 53
    check-cast v5, Laeip;

    .line 54
    .line 55
    iget-object v5, v5, Laeip;->c:Laeiu;

    .line 56
    .line 57
    if-nez v5, :cond_2

    .line 58
    .line 59
    sget-object v5, Laeiu;->a:Laeiu;

    .line 60
    .line 61
    :cond_2
    invoke-virtual {v5}, Laaxe;->q()Laawz;

    .line 62
    .line 63
    .line 64
    move-result-object v5

    .line 65
    invoke-static {v5, v2}, Lsdb;->j(Laawz;Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    check-cast v4, Laaxe;

    .line 69
    .line 70
    invoke-virtual {v4}, Laaxe;->q()Laawz;

    .line 71
    .line 72
    .line 73
    move-result-object v4

    .line 74
    invoke-virtual {v4}, Laawz;->O()V

    .line 75
    .line 76
    .line 77
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 78
    .line 79
    check-cast v6, Laeip;

    .line 80
    .line 81
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 82
    .line 83
    .line 84
    move-result-object v5

    .line 85
    check-cast v5, Laeiu;

    .line 86
    .line 87
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    iput-object v5, v6, Laeip;->c:Laeiu;

    .line 91
    .line 92
    iget v5, v6, Laeip;->b:I

    .line 93
    .line 94
    or-int/lit8 v5, v5, 0x1

    .line 95
    .line 96
    iput v5, v6, Laeip;->b:I

    .line 97
    .line 98
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 99
    .line 100
    .line 101
    move-result-object v4

    .line 102
    check-cast v4, Laeip;

    .line 103
    .line 104
    :cond_3
    new-instance v5, Lryf;

    .line 105
    .line 106
    check-cast v4, Laavp;

    .line 107
    .line 108
    invoke-virtual {v4}, Laavp;->j()[B

    .line 109
    .line 110
    .line 111
    move-result-object v4

    .line 112
    const/4 v6, 0x0

    .line 113
    invoke-direct {v5, v6, v4}, Lryf;-><init>([B[B)V

    .line 114
    .line 115
    .line 116
    invoke-virtual {v1, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 117
    .line 118
    .line 119
    add-int/lit8 v3, v3, 0x1

    .line 120
    .line 121
    goto :goto_1

    .line 122
    :cond_4
    invoke-virtual {v1}, Lwys;->g()Lwyx;

    .line 123
    .line 124
    .line 125
    move-result-object p0

    .line 126
    move-object v0, p0

    .line 127
    check-cast v0, Lxed;

    .line 128
    .line 129
    iget v0, v0, Lxed;->d:I

    .line 130
    .line 131
    :goto_2
    return-object p0
.end method

.method public final b(I)V
    .locals 0

    .line 1
    return-void
.end method

.method public final c(Ljava/lang/String;[B[B)V
    .locals 1

    .line 1
    iget-object p1, p0, Lrzv;->c:Lrdo;

    .line 2
    .line 3
    invoke-static {p1}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 4
    .line 5
    .line 6
    const/4 p1, 0x0

    .line 7
    iput-object p1, p0, Lrzv;->c:Lrdo;

    .line 8
    .line 9
    :try_start_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 10
    .line 11
    .line 12
    move-result-object p3

    .line 13
    sget-object v0, Laavs;->a:Laavs;

    .line 14
    .line 15
    invoke-static {v0, p2, p3}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 16
    .line 17
    .line 18
    move-result-object p2

    .line 19
    check-cast p2, Laavs;

    .line 20
    .line 21
    iget-object p2, p2, Laavs;->c:Laawg;

    .line 22
    .line 23
    invoke-static {}, Laawt;->a()Laawt;

    .line 24
    .line 25
    .line 26
    move-result-object p3

    .line 27
    sget-object v0, Lznp;->a:Lznp;

    .line 28
    .line 29
    invoke-static {v0, p2, p3}, Laaxe;->v(Laaxe;Laawg;Laawt;)Laaxe;

    .line 30
    .line 31
    .line 32
    move-result-object p2

    .line 33
    check-cast p2, Lznp;

    .line 34
    .line 35
    iget-object p3, p2, Lznp;->b:Ljava/lang/String;

    .line 36
    .line 37
    iget p2, p2, Lznp;->c:I

    .line 38
    .line 39
    iput p2, p0, Lrzv;->a:I

    .line 40
    .line 41
    sget-object p2, Lzui;->a:Lzui;

    .line 42
    .line 43
    const-string p2, "input"

    .line 44
    .line 45
    invoke-static {p3, p2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    sget-object p2, Lzui;->d:Lacxs;

    .line 49
    .line 50
    invoke-interface {p2, p3}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object p2

    .line 54
    check-cast p2, Lzts;

    .line 55
    .line 56
    iget-object p2, p0, Lrzv;->b:Lscn;

    .line 57
    .line 58
    iget-object p2, p2, Lscn;->a:Lsci;

    .line 59
    .line 60
    move-object v0, p2

    .line 61
    check-cast v0, Lscj;

    .line 62
    .line 63
    invoke-virtual {v0}, Lscj;->f()V

    .line 64
    .line 65
    .line 66
    check-cast p2, Lscj;

    .line 67
    .line 68
    iget-object p2, p2, Lscj;->c:Lrdf;

    .line 69
    .line 70
    check-cast p2, Lrdh;

    .line 71
    .line 72
    iget-object p2, p2, Lrdh;->c:Landroid/database/sqlite/SQLiteDatabase;

    .line 73
    .line 74
    new-instance v0, Lrdo;

    .line 75
    .line 76
    invoke-virtual {p2, p3, p1}, Landroid/database/sqlite/SQLiteDatabase;->rawQuery(Ljava/lang/String;[Ljava/lang/String;)Landroid/database/Cursor;

    .line 77
    .line 78
    .line 79
    move-result-object p1

    .line 80
    invoke-direct {v0, p1}, Lrdo;-><init>(Landroid/database/Cursor;)V

    .line 81
    .line 82
    .line 83
    iput-object v0, p0, Lrzv;->c:Lrdo;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 84
    .line 85
    return-void

    .line 86
    :catch_0
    move-exception p0

    .line 87
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 88
    .line 89
    const-string p2, "Failed to parse criteria"

    .line 90
    .line 91
    invoke-direct {p1, p2, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 92
    .line 93
    .line 94
    throw p1
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-object v0, p0, Lrzv;->c:Lrdo;

    .line 2
    .line 3
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput-object v0, p0, Lrzv;->c:Lrdo;

    .line 8
    .line 9
    return-void
.end method

.method public final d()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final synthetic e(Ljava/lang/String;[B[BLsbo;)V
    .locals 0

    .line 1
    invoke-interface {p0, p1, p2, p3}, Lryg;->c(Ljava/lang/String;[B[B)V

    .line 2
    .line 3
    .line 4
    return-void
.end method
