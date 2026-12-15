.class public final Luwc;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Ljava/lang/String;

.field public b:Ladpo;

.field public c:Ljava/lang/String;

.field public d:Lvbs;

.field public e:Luxx;

.field public f:Ljava/util/function/Predicate;

.field public g:Luua;

.field private h:Z

.field private i:Ladrf;

.field private j:Z

.field private k:Z

.field private l:I

.field private m:I

.field private n:B


# virtual methods
.method public final a()Luwd;
    .locals 14

    .line 1
    iget-byte v0, p0, Luwc;->n:B

    .line 2
    .line 3
    const/16 v1, 0x1f

    .line 4
    .line 5
    if-ne v0, v1, :cond_0

    .line 6
    .line 7
    iget-object v3, p0, Luwc;->i:Ladrf;

    .line 8
    .line 9
    if-eqz v3, :cond_0

    .line 10
    .line 11
    iget-object v11, p0, Luwc;->f:Ljava/util/function/Predicate;

    .line 12
    .line 13
    if-eqz v11, :cond_0

    .line 14
    .line 15
    new-instance v0, Luwd;

    .line 16
    .line 17
    iget-object v1, p0, Luwc;->a:Ljava/lang/String;

    .line 18
    .line 19
    iget-boolean v2, p0, Luwc;->h:Z

    .line 20
    .line 21
    iget-object v4, p0, Luwc;->b:Ladpo;

    .line 22
    .line 23
    iget-object v5, p0, Luwc;->c:Ljava/lang/String;

    .line 24
    .line 25
    iget-object v6, p0, Luwc;->d:Lvbs;

    .line 26
    .line 27
    iget-boolean v7, p0, Luwc;->j:Z

    .line 28
    .line 29
    iget-object v8, p0, Luwc;->e:Luxx;

    .line 30
    .line 31
    iget-boolean v9, p0, Luwc;->k:Z

    .line 32
    .line 33
    iget v10, p0, Luwc;->l:I

    .line 34
    .line 35
    iget-object v12, p0, Luwc;->g:Luua;

    .line 36
    .line 37
    iget v13, p0, Luwc;->m:I

    .line 38
    .line 39
    invoke-direct/range {v0 .. v13}, Luwd;-><init>(Ljava/lang/String;ZLadrf;Ladpo;Ljava/lang/String;Lvbs;ZLuxx;ZILjava/util/function/Predicate;Luua;I)V

    .line 40
    .line 41
    .line 42
    return-object v0

    .line 43
    :cond_0
    new-instance v0, Ljava/lang/StringBuilder;

    .line 44
    .line 45
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 46
    .line 47
    .line 48
    iget-byte v1, p0, Luwc;->n:B

    .line 49
    .line 50
    and-int/lit8 v1, v1, 0x1

    .line 51
    .line 52
    if-nez v1, :cond_1

    .line 53
    .line 54
    const-string v1, " isEventNameConstant"

    .line 55
    .line 56
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 57
    .line 58
    .line 59
    :cond_1
    iget-object v1, p0, Luwc;->i:Ladrf;

    .line 60
    .line 61
    if-nez v1, :cond_2

    .line 62
    .line 63
    const-string v1, " metric"

    .line 64
    .line 65
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 66
    .line 67
    .line 68
    :cond_2
    iget-byte v1, p0, Luwc;->n:B

    .line 69
    .line 70
    and-int/lit8 v1, v1, 0x2

    .line 71
    .line 72
    if-nez v1, :cond_3

    .line 73
    .line 74
    const-string v1, " isUnsampled"

    .line 75
    .line 76
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 77
    .line 78
    .line 79
    :cond_3
    iget-byte v1, p0, Luwc;->n:B

    .line 80
    .line 81
    and-int/lit8 v1, v1, 0x4

    .line 82
    .line 83
    if-nez v1, :cond_4

    .line 84
    .line 85
    const-string v1, " shouldAttachActiveTraces"

    .line 86
    .line 87
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 88
    .line 89
    .line 90
    :cond_4
    iget-byte v1, p0, Luwc;->n:B

    .line 91
    .line 92
    and-int/lit8 v1, v1, 0x8

    .line 93
    .line 94
    if-nez v1, :cond_5

    .line 95
    .line 96
    const-string v1, " maxActiveTraces"

    .line 97
    .line 98
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 99
    .line 100
    .line 101
    :cond_5
    iget-object v1, p0, Luwc;->f:Ljava/util/function/Predicate;

    .line 102
    .line 103
    if-nez v1, :cond_6

    .line 104
    .line 105
    const-string v1, " activeTracePredicate"

    .line 106
    .line 107
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 108
    .line 109
    .line 110
    :cond_6
    iget-byte p0, p0, Luwc;->n:B

    .line 111
    .line 112
    and-int/lit8 p0, p0, 0x10

    .line 113
    .line 114
    if-nez p0, :cond_7

    .line 115
    .line 116
    const-string p0, " debugLogsSize"

    .line 117
    .line 118
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 119
    .line 120
    .line 121
    :cond_7
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 122
    .line 123
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 124
    .line 125
    .line 126
    move-result-object v0

    .line 127
    const-string v1, "Missing required properties:"

    .line 128
    .line 129
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 130
    .line 131
    .line 132
    move-result-object v0

    .line 133
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 134
    .line 135
    .line 136
    throw p0
.end method

.method public final b(Ljava/lang/String;)V
    .locals 0

    .line 1
    iput-object p1, p0, Luwc;->a:Ljava/lang/String;

    .line 2
    .line 3
    return-void
.end method

.method public final c(I)V
    .locals 0

    .line 1
    iput p1, p0, Luwc;->m:I

    .line 2
    .line 3
    iget-byte p1, p0, Luwc;->n:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x10

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Luwc;->n:B

    .line 9
    .line 10
    return-void
.end method

.method public final d(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Luwc;->h:Z

    .line 2
    .line 3
    iget-byte p1, p0, Luwc;->n:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x1

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Luwc;->n:B

    .line 9
    .line 10
    return-void
.end method

.method public final e(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Luwc;->j:Z

    .line 2
    .line 3
    iget-byte p1, p0, Luwc;->n:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x2

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Luwc;->n:B

    .line 9
    .line 10
    return-void
.end method

.method public final f(I)V
    .locals 0

    .line 1
    iput p1, p0, Luwc;->l:I

    .line 2
    .line 3
    iget-byte p1, p0, Luwc;->n:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x8

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Luwc;->n:B

    .line 9
    .line 10
    return-void
.end method

.method public final g(Ladrf;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Luwc;->i:Ladrf;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null metric"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final h(Ladpo;)V
    .locals 0

    .line 1
    iput-object p1, p0, Luwc;->b:Ladpo;

    .line 2
    .line 3
    return-void
.end method

.method public final i(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Luwc;->k:Z

    .line 2
    .line 3
    iget-byte p1, p0, Luwc;->n:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x4

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Luwc;->n:B

    .line 9
    .line 10
    return-void
.end method
