.class public final Lrbn;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Lrbq;

.field public b:Lwys;

.field public c:Lwyx;

.field public d:B

.field private e:F

.field private f:F

.field private g:F

.field private h:Z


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
.method public final a()Lrbo;
    .locals 7

    .line 1
    iget-object v0, p0, Lrbn;->b:Lwys;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iput-object v0, p0, Lrbn;->c:Lwyx;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    iget-object v0, p0, Lrbn;->c:Lwyx;

    .line 13
    .line 14
    if-nez v0, :cond_1

    .line 15
    .line 16
    sget-object v0, Lxed;->a:Lwyx;

    .line 17
    .line 18
    iput-object v0, p0, Lrbn;->c:Lwyx;

    .line 19
    .line 20
    :cond_1
    :goto_0
    iget-byte v0, p0, Lrbn;->d:B

    .line 21
    .line 22
    const/16 v1, 0x1f

    .line 23
    .line 24
    if-ne v0, v1, :cond_2

    .line 25
    .line 26
    iget-object v1, p0, Lrbn;->a:Lrbq;

    .line 27
    .line 28
    if-eqz v1, :cond_2

    .line 29
    .line 30
    new-instance v0, Lrbo;

    .line 31
    .line 32
    iget v2, p0, Lrbn;->e:F

    .line 33
    .line 34
    iget v3, p0, Lrbn;->f:F

    .line 35
    .line 36
    iget v4, p0, Lrbn;->g:F

    .line 37
    .line 38
    iget-boolean v5, p0, Lrbn;->h:Z

    .line 39
    .line 40
    iget-object v6, p0, Lrbn;->c:Lwyx;

    .line 41
    .line 42
    invoke-direct/range {v0 .. v6}, Lrbo;-><init>(Lrbq;FFFZLwyx;)V

    .line 43
    .line 44
    .line 45
    return-object v0

    .line 46
    :cond_2
    new-instance v0, Ljava/lang/StringBuilder;

    .line 47
    .line 48
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 49
    .line 50
    .line 51
    iget-object v1, p0, Lrbn;->a:Lrbq;

    .line 52
    .line 53
    if-nez v1, :cond_3

    .line 54
    .line 55
    const-string v1, " type"

    .line 56
    .line 57
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 58
    .line 59
    .line 60
    :cond_3
    iget-byte v1, p0, Lrbn;->d:B

    .line 61
    .line 62
    and-int/lit8 v1, v1, 0x1

    .line 63
    .line 64
    if-nez v1, :cond_4

    .line 65
    .line 66
    const-string v1, " probability"

    .line 67
    .line 68
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 69
    .line 70
    .line 71
    :cond_4
    iget-byte v1, p0, Lrbn;->d:B

    .line 72
    .line 73
    and-int/lit8 v1, v1, 0x2

    .line 74
    .line 75
    if-nez v1, :cond_5

    .line 76
    .line 77
    const-string v1, " unkPredictionProbability"

    .line 78
    .line 79
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 80
    .line 81
    .line 82
    :cond_5
    iget-byte v1, p0, Lrbn;->d:B

    .line 83
    .line 84
    and-int/lit8 v1, v1, 0x4

    .line 85
    .line 86
    if-nez v1, :cond_6

    .line 87
    .line 88
    const-string v1, " bestWordPredictionProbability"

    .line 89
    .line 90
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 91
    .line 92
    .line 93
    :cond_6
    iget-byte v1, p0, Lrbn;->d:B

    .line 94
    .line 95
    and-int/lit8 v1, v1, 0x8

    .line 96
    .line 97
    if-nez v1, :cond_7

    .line 98
    .line 99
    const-string v1, " endsWithSentenceTerminator"

    .line 100
    .line 101
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 102
    .line 103
    .line 104
    :cond_7
    iget-byte p0, p0, Lrbn;->d:B

    .line 105
    .line 106
    and-int/lit8 p0, p0, 0x10

    .line 107
    .line 108
    if-nez p0, :cond_8

    .line 109
    .line 110
    const-string p0, " isFlowMode"

    .line 111
    .line 112
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 113
    .line 114
    .line 115
    :cond_8
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 116
    .line 117
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 118
    .line 119
    .line 120
    move-result-object v0

    .line 121
    const-string v1, "Missing required properties:"

    .line 122
    .line 123
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 124
    .line 125
    .line 126
    move-result-object v0

    .line 127
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 128
    .line 129
    .line 130
    throw p0
.end method

.method public final b()Lwys;
    .locals 2

    .line 1
    iget-object v0, p0, Lrbn;->b:Lwys;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lrbn;->c:Lwyx;

    .line 6
    .line 7
    const/4 v1, 0x4

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    new-instance v0, Lwys;

    .line 11
    .line 12
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 13
    .line 14
    .line 15
    iput-object v0, p0, Lrbn;->b:Lwys;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    new-instance v0, Lwys;

    .line 19
    .line 20
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lrbn;->b:Lwys;

    .line 24
    .line 25
    iget-object v1, p0, Lrbn;->c:Lwyx;

    .line 26
    .line 27
    invoke-virtual {v0, v1}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 28
    .line 29
    .line 30
    const/4 v0, 0x0

    .line 31
    iput-object v0, p0, Lrbn;->c:Lwyx;

    .line 32
    .line 33
    :cond_1
    :goto_0
    iget-object p0, p0, Lrbn;->b:Lwys;

    .line 34
    .line 35
    return-object p0
.end method

.method public final c(F)V
    .locals 0

    .line 1
    iput p1, p0, Lrbn;->g:F

    .line 2
    .line 3
    iget-byte p1, p0, Lrbn;->d:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x4

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lrbn;->d:B

    .line 9
    .line 10
    return-void
.end method

.method public final d(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lrbn;->h:Z

    .line 2
    .line 3
    iget-byte p1, p0, Lrbn;->d:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x8

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lrbn;->d:B

    .line 9
    .line 10
    return-void
.end method

.method public final e(F)V
    .locals 0

    .line 1
    iput p1, p0, Lrbn;->e:F

    .line 2
    .line 3
    iget-byte p1, p0, Lrbn;->d:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x1

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lrbn;->d:B

    .line 9
    .line 10
    return-void
.end method

.method public final f(F)V
    .locals 0

    .line 1
    iput p1, p0, Lrbn;->f:F

    .line 2
    .line 3
    iget-byte p1, p0, Lrbn;->d:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x2

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lrbn;->d:B

    .line 9
    .line 10
    return-void
.end method
