.class public final Lrdk;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Lrdg;

.field public b:Ljava/lang/String;

.field public c:Lrdl;

.field public d:B

.field private e:Lwza;

.field private f:Lwze;

.field private g:Z

.field private h:Lrcx;

.field private i:Z


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final a()Lrdm;
    .locals 10

    .line 1
    iget-object v0, p0, Lrdk;->e:Lwza;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {v0, v1}, Lwza;->f(Z)Lwze;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iput-object v0, p0, Lrdk;->f:Lwze;

    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    iget-object v0, p0, Lrdk;->f:Lwze;

    .line 14
    .line 15
    if-nez v0, :cond_1

    .line 16
    .line 17
    sget-object v0, Lxei;->b:Lwze;

    .line 18
    .line 19
    iput-object v0, p0, Lrdk;->f:Lwze;

    .line 20
    .line 21
    :cond_1
    :goto_0
    iget-byte v0, p0, Lrdk;->d:B

    .line 22
    .line 23
    const/4 v2, 0x7

    .line 24
    if-ne v0, v2, :cond_2

    .line 25
    .line 26
    iget-object v3, p0, Lrdk;->a:Lrdg;

    .line 27
    .line 28
    if-eqz v3, :cond_2

    .line 29
    .line 30
    iget-object v8, p0, Lrdk;->h:Lrcx;

    .line 31
    .line 32
    if-eqz v8, :cond_2

    .line 33
    .line 34
    new-instance v2, Lrdm;

    .line 35
    .line 36
    iget-object v4, p0, Lrdk;->f:Lwze;

    .line 37
    .line 38
    iget-boolean v5, p0, Lrdk;->g:Z

    .line 39
    .line 40
    iget-object v6, p0, Lrdk;->b:Ljava/lang/String;

    .line 41
    .line 42
    iget-object v7, p0, Lrdk;->c:Lrdl;

    .line 43
    .line 44
    iget-boolean v9, p0, Lrdk;->i:Z

    .line 45
    .line 46
    invoke-direct/range {v2 .. v9}, Lrdm;-><init>(Lrdg;Lwze;ZLjava/lang/String;Lrdl;Lrcx;Z)V

    .line 47
    .line 48
    .line 49
    return-object v2

    .line 50
    :cond_2
    new-instance v0, Ljava/lang/StringBuilder;

    .line 51
    .line 52
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 53
    .line 54
    .line 55
    iget-object v2, p0, Lrdk;->a:Lrdg;

    .line 56
    .line 57
    if-nez v2, :cond_3

    .line 58
    .line 59
    const-string v2, " tableDef"

    .line 60
    .line 61
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 62
    .line 63
    .line 64
    :cond_3
    iget-byte v2, p0, Lrdk;->d:B

    .line 65
    .line 66
    and-int/2addr v2, v1

    .line 67
    if-nez v2, :cond_4

    .line 68
    .line 69
    const-string v1, " indexQueryableFields"

    .line 70
    .line 71
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 72
    .line 73
    .line 74
    :cond_4
    iget-byte v1, p0, Lrdk;->d:B

    .line 75
    .line 76
    and-int/lit8 v1, v1, 0x2

    .line 77
    .line 78
    if-nez v1, :cond_5

    .line 79
    .line 80
    const-string v1, " dropDataIfUpdated"

    .line 81
    .line 82
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 83
    .line 84
    .line 85
    :cond_5
    iget-object v1, p0, Lrdk;->h:Lrcx;

    .line 86
    .line 87
    if-nez v1, :cond_6

    .line 88
    .line 89
    const-string v1, " dataPolicy"

    .line 90
    .line 91
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 92
    .line 93
    .line 94
    :cond_6
    iget-byte p0, p0, Lrdk;->d:B

    .line 95
    .line 96
    and-int/lit8 p0, p0, 0x4

    .line 97
    .line 98
    if-nez p0, :cond_7

    .line 99
    .line 100
    const-string p0, " enableFileStorage"

    .line 101
    .line 102
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 103
    .line 104
    .line 105
    :cond_7
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 106
    .line 107
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    const-string v1, "Missing required properties:"

    .line 112
    .line 113
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object v0

    .line 117
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 118
    .line 119
    .line 120
    throw p0
.end method

.method public final b(Ljava/lang/String;Laayc;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lrdk;->e:Lwza;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lrdk;->f:Lwze;

    .line 6
    .line 7
    const/4 v1, 0x4

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    new-instance v0, Lwza;

    .line 11
    .line 12
    invoke-direct {v0, v1}, Lwza;-><init>(I)V

    .line 13
    .line 14
    .line 15
    iput-object v0, p0, Lrdk;->e:Lwza;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    new-instance v0, Lwza;

    .line 19
    .line 20
    invoke-direct {v0, v1}, Lwza;-><init>(I)V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lrdk;->e:Lwza;

    .line 24
    .line 25
    iget-object v1, p0, Lrdk;->f:Lwze;

    .line 26
    .line 27
    invoke-virtual {v0, v1}, Lwza;->j(Ljava/util/Map;)V

    .line 28
    .line 29
    .line 30
    const/4 v0, 0x0

    .line 31
    iput-object v0, p0, Lrdk;->f:Lwze;

    .line 32
    .line 33
    :cond_1
    :goto_0
    iget-object p0, p0, Lrdk;->e:Lwza;

    .line 34
    .line 35
    invoke-virtual {p0, p1, p2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    return-void
.end method

.method public final c(Lrcx;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lrdk;->h:Lrcx;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null dataPolicy"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final d(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lrdk;->i:Z

    .line 2
    .line 3
    iget-byte p1, p0, Lrdk;->d:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x4

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lrdk;->d:B

    .line 9
    .line 10
    return-void
.end method

.method public final e(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lrdk;->g:Z

    .line 2
    .line 3
    iget-byte p1, p0, Lrdk;->d:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x1

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lrdk;->d:B

    .line 9
    .line 10
    return-void
.end method
