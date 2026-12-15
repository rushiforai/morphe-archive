.class public final Lbdu;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static a:Z = false

.field public static b:J


# instance fields
.field public c:Z

.field d:I

.field e:[Lbdt;

.field public f:Z

.field public g:Z

.field h:I

.field i:I

.field public final j:Lyay;

.field private k:I

.field private l:I

.field private m:I

.field private n:[Z

.field private o:I

.field private p:[Lbdx;

.field private q:I

.field private final r:Lbdt;

.field private s:Lbdt;


# direct methods
.method static constructor <clinit>()V
    .locals 0

    .line 1
    return-void
.end method

.method public constructor <init>()V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/16 v0, 0x3e8

    .line 5
    .line 6
    iput v0, p0, Lbdu;->k:I

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    iput-boolean v1, p0, Lbdu;->c:Z

    .line 10
    .line 11
    iput v1, p0, Lbdu;->d:I

    .line 12
    .line 13
    const/16 v2, 0x20

    .line 14
    .line 15
    iput v2, p0, Lbdu;->l:I

    .line 16
    .line 17
    iput v2, p0, Lbdu;->m:I

    .line 18
    .line 19
    iput-boolean v1, p0, Lbdu;->f:Z

    .line 20
    .line 21
    iput-boolean v1, p0, Lbdu;->g:Z

    .line 22
    .line 23
    new-array v3, v2, [Z

    .line 24
    .line 25
    iput-object v3, p0, Lbdu;->n:[Z

    .line 26
    .line 27
    const/4 v3, 0x1

    .line 28
    iput v3, p0, Lbdu;->h:I

    .line 29
    .line 30
    iput v1, p0, Lbdu;->i:I

    .line 31
    .line 32
    iput v2, p0, Lbdu;->o:I

    .line 33
    .line 34
    new-array v0, v0, [Lbdx;

    .line 35
    .line 36
    iput-object v0, p0, Lbdu;->p:[Lbdx;

    .line 37
    .line 38
    iput v1, p0, Lbdu;->q:I

    .line 39
    .line 40
    new-array v0, v2, [Lbdt;

    .line 41
    .line 42
    iput-object v0, p0, Lbdu;->e:[Lbdt;

    .line 43
    .line 44
    invoke-direct {p0}, Lbdu;->t()V

    .line 45
    .line 46
    .line 47
    new-instance v0, Lyay;

    .line 48
    .line 49
    invoke-direct {v0}, Lyay;-><init>()V

    .line 50
    .line 51
    .line 52
    iput-object v0, p0, Lbdu;->j:Lyay;

    .line 53
    .line 54
    new-instance v1, Lbdw;

    .line 55
    .line 56
    invoke-direct {v1, v0}, Lbdw;-><init>(Lyay;)V

    .line 57
    .line 58
    .line 59
    iput-object v1, p0, Lbdu;->r:Lbdt;

    .line 60
    .line 61
    new-instance v1, Lbdt;

    .line 62
    .line 63
    invoke-direct {v1, v0}, Lbdt;-><init>(Lyay;)V

    .line 64
    .line 65
    .line 66
    iput-object v1, p0, Lbdu;->s:Lbdt;

    .line 67
    .line 68
    return-void
.end method

.method public static final o(Ljava/lang/Object;)I
    .locals 1

    .line 1
    check-cast p0, Lbet;

    .line 2
    .line 3
    iget-object p0, p0, Lbet;->h:Lbdx;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    iget p0, p0, Lbdx;->f:F

    .line 8
    .line 9
    const/high16 v0, 0x3f000000    # 0.5f

    .line 10
    .line 11
    add-float/2addr p0, v0

    .line 12
    float-to-int p0, p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 p0, 0x0

    .line 15
    :goto_0
    return p0
.end method

.method private final q(Lbdt;)V
    .locals 7

    .line 1
    iget-boolean v0, p1, Lbdt;->d:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p1, Lbdt;->a:Lbdx;

    .line 6
    .line 7
    iget p1, p1, Lbdt;->b:F

    .line 8
    .line 9
    invoke-virtual {v0, p0, p1}, Lbdx;->d(Lbdu;F)V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    iget-object v0, p0, Lbdu;->e:[Lbdt;

    .line 14
    .line 15
    iget v1, p0, Lbdu;->i:I

    .line 16
    .line 17
    aput-object p1, v0, v1

    .line 18
    .line 19
    iget-object v0, p1, Lbdt;->a:Lbdx;

    .line 20
    .line 21
    iput v1, v0, Lbdx;->d:I

    .line 22
    .line 23
    add-int/lit8 v1, v1, 0x1

    .line 24
    .line 25
    iput v1, p0, Lbdu;->i:I

    .line 26
    .line 27
    invoke-virtual {v0, p0, p1}, Lbdx;->e(Lbdu;Lbdt;)V

    .line 28
    .line 29
    .line 30
    :goto_0
    iget-boolean p1, p0, Lbdu;->c:Z

    .line 31
    .line 32
    if-eqz p1, :cond_7

    .line 33
    .line 34
    const/4 p1, 0x0

    .line 35
    move v0, p1

    .line 36
    :goto_1
    iget v1, p0, Lbdu;->i:I

    .line 37
    .line 38
    if-ge v0, v1, :cond_6

    .line 39
    .line 40
    iget-object v1, p0, Lbdu;->e:[Lbdt;

    .line 41
    .line 42
    aget-object v1, v1, v0

    .line 43
    .line 44
    if-nez v1, :cond_1

    .line 45
    .line 46
    sget-object v1, Ljava/lang/System;->out:Ljava/io/PrintStream;

    .line 47
    .line 48
    const-string v2, "WTF"

    .line 49
    .line 50
    invoke-virtual {v1, v2}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    :cond_1
    iget-object v1, p0, Lbdu;->e:[Lbdt;

    .line 54
    .line 55
    aget-object v1, v1, v0

    .line 56
    .line 57
    if-eqz v1, :cond_5

    .line 58
    .line 59
    iget-boolean v2, v1, Lbdt;->d:Z

    .line 60
    .line 61
    if-eqz v2, :cond_5

    .line 62
    .line 63
    iget-object v2, v1, Lbdt;->a:Lbdx;

    .line 64
    .line 65
    iget v3, v1, Lbdt;->b:F

    .line 66
    .line 67
    invoke-virtual {v2, p0, v3}, Lbdx;->d(Lbdu;F)V

    .line 68
    .line 69
    .line 70
    iget-object v2, p0, Lbdu;->j:Lyay;

    .line 71
    .line 72
    iget-object v2, v2, Lyay;->b:Ljava/lang/Object;

    .line 73
    .line 74
    check-cast v2, Llhm;

    .line 75
    .line 76
    invoke-virtual {v2, v1}, Llhm;->h(Ljava/lang/Object;)V

    .line 77
    .line 78
    .line 79
    iget-object v1, p0, Lbdu;->e:[Lbdt;

    .line 80
    .line 81
    const/4 v2, 0x0

    .line 82
    aput-object v2, v1, v0

    .line 83
    .line 84
    add-int/lit8 v1, v0, 0x1

    .line 85
    .line 86
    move v3, v1

    .line 87
    :goto_2
    iget v4, p0, Lbdu;->i:I

    .line 88
    .line 89
    if-ge v1, v4, :cond_3

    .line 90
    .line 91
    iget-object v3, p0, Lbdu;->e:[Lbdt;

    .line 92
    .line 93
    add-int/lit8 v4, v1, -0x1

    .line 94
    .line 95
    aget-object v5, v3, v1

    .line 96
    .line 97
    aput-object v5, v3, v4

    .line 98
    .line 99
    iget-object v3, v5, Lbdt;->a:Lbdx;

    .line 100
    .line 101
    iget v5, v3, Lbdx;->d:I

    .line 102
    .line 103
    if-ne v5, v1, :cond_2

    .line 104
    .line 105
    iput v4, v3, Lbdx;->d:I

    .line 106
    .line 107
    :cond_2
    add-int/lit8 v3, v1, 0x1

    .line 108
    .line 109
    move v6, v3

    .line 110
    move v3, v1

    .line 111
    move v1, v6

    .line 112
    goto :goto_2

    .line 113
    :cond_3
    if-ge v3, v4, :cond_4

    .line 114
    .line 115
    iget-object v1, p0, Lbdu;->e:[Lbdt;

    .line 116
    .line 117
    aput-object v2, v1, v3

    .line 118
    .line 119
    :cond_4
    add-int/lit8 v4, v4, -0x1

    .line 120
    .line 121
    iput v4, p0, Lbdu;->i:I

    .line 122
    .line 123
    add-int/lit8 v0, v0, -0x1

    .line 124
    .line 125
    :cond_5
    add-int/lit8 v0, v0, 0x1

    .line 126
    .line 127
    goto :goto_1

    .line 128
    :cond_6
    iput-boolean p1, p0, Lbdu;->c:Z

    .line 129
    .line 130
    :cond_7
    return-void
.end method

.method private final r()V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    iget v1, p0, Lbdu;->i:I

    .line 3
    .line 4
    if-ge v0, v1, :cond_0

    .line 5
    .line 6
    iget-object v1, p0, Lbdu;->e:[Lbdt;

    .line 7
    .line 8
    aget-object v1, v1, v0

    .line 9
    .line 10
    iget-object v2, v1, Lbdt;->a:Lbdx;

    .line 11
    .line 12
    iget v1, v1, Lbdt;->b:F

    .line 13
    .line 14
    iput v1, v2, Lbdx;->f:F

    .line 15
    .line 16
    add-int/lit8 v0, v0, 0x1

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    return-void
.end method

.method private final s()V
    .locals 3

    .line 1
    iget v0, p0, Lbdu;->l:I

    .line 2
    .line 3
    shl-int/lit8 v0, v0, 0x1

    .line 4
    .line 5
    iput v0, p0, Lbdu;->l:I

    .line 6
    .line 7
    iget-object v1, p0, Lbdu;->e:[Lbdt;

    .line 8
    .line 9
    invoke-static {v1, v0}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, [Lbdt;

    .line 14
    .line 15
    iput-object v0, p0, Lbdu;->e:[Lbdt;

    .line 16
    .line 17
    iget-object v0, p0, Lbdu;->j:Lyay;

    .line 18
    .line 19
    iget-object v1, v0, Lyay;->c:Ljava/lang/Object;

    .line 20
    .line 21
    iget v2, p0, Lbdu;->l:I

    .line 22
    .line 23
    check-cast v1, [Ljava/lang/Object;

    .line 24
    .line 25
    invoke-static {v1, v2}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    check-cast v1, [Lbdx;

    .line 30
    .line 31
    iput-object v1, v0, Lyay;->c:Ljava/lang/Object;

    .line 32
    .line 33
    iget v0, p0, Lbdu;->l:I

    .line 34
    .line 35
    new-array v1, v0, [Z

    .line 36
    .line 37
    iput-object v1, p0, Lbdu;->n:[Z

    .line 38
    .line 39
    iput v0, p0, Lbdu;->m:I

    .line 40
    .line 41
    iput v0, p0, Lbdu;->o:I

    .line 42
    .line 43
    return-void
.end method

.method private final t()V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    iget v1, p0, Lbdu;->i:I

    .line 3
    .line 4
    if-ge v0, v1, :cond_1

    .line 5
    .line 6
    iget-object v1, p0, Lbdu;->e:[Lbdt;

    .line 7
    .line 8
    aget-object v1, v1, v0

    .line 9
    .line 10
    if-eqz v1, :cond_0

    .line 11
    .line 12
    iget-object v2, p0, Lbdu;->j:Lyay;

    .line 13
    .line 14
    iget-object v2, v2, Lyay;->b:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast v2, Llhm;

    .line 17
    .line 18
    invoke-virtual {v2, v1}, Llhm;->h(Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    :cond_0
    iget-object v1, p0, Lbdu;->e:[Lbdt;

    .line 22
    .line 23
    const/4 v2, 0x0

    .line 24
    aput-object v2, v1, v0

    .line 25
    .line 26
    add-int/lit8 v0, v0, 0x1

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_1
    return-void
.end method

.method private final u(Lbdt;)V
    .locals 14

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    :goto_0
    iget v2, p0, Lbdu;->h:I

    .line 4
    .line 5
    if-ge v1, v2, :cond_0

    .line 6
    .line 7
    iget-object v2, p0, Lbdu;->n:[Z

    .line 8
    .line 9
    aput-boolean v0, v2, v1

    .line 10
    .line 11
    add-int/lit8 v1, v1, 0x1

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    move v1, v0

    .line 15
    move v2, v1

    .line 16
    :goto_1
    if-nez v1, :cond_7

    .line 17
    .line 18
    const/4 v1, 0x1

    .line 19
    add-int/2addr v2, v1

    .line 20
    iget v3, p0, Lbdu;->h:I

    .line 21
    .line 22
    shl-int/2addr v3, v1

    .line 23
    if-ge v2, v3, :cond_7

    .line 24
    .line 25
    iget-object v3, p1, Lbdt;->a:Lbdx;

    .line 26
    .line 27
    if-eqz v3, :cond_1

    .line 28
    .line 29
    iget-object v4, p0, Lbdu;->n:[Z

    .line 30
    .line 31
    iget v3, v3, Lbdx;->c:I

    .line 32
    .line 33
    aput-boolean v1, v4, v3

    .line 34
    .line 35
    :cond_1
    iget-object v3, p0, Lbdu;->n:[Z

    .line 36
    .line 37
    invoke-virtual {p1, v3}, Lbdt;->k([Z)Lbdx;

    .line 38
    .line 39
    .line 40
    move-result-object v3

    .line 41
    if-eqz v3, :cond_6

    .line 42
    .line 43
    iget-object v4, p0, Lbdu;->n:[Z

    .line 44
    .line 45
    iget v5, v3, Lbdx;->c:I

    .line 46
    .line 47
    aget-boolean v6, v4, v5

    .line 48
    .line 49
    if-nez v6, :cond_7

    .line 50
    .line 51
    aput-boolean v1, v4, v5

    .line 52
    .line 53
    const/4 v4, -0x1

    .line 54
    const v5, 0x7f7fffff    # Float.MAX_VALUE

    .line 55
    .line 56
    .line 57
    move v6, v0

    .line 58
    move v7, v4

    .line 59
    :goto_2
    iget v8, p0, Lbdu;->i:I

    .line 60
    .line 61
    if-ge v6, v8, :cond_4

    .line 62
    .line 63
    iget-object v8, p0, Lbdu;->e:[Lbdt;

    .line 64
    .line 65
    aget-object v8, v8, v6

    .line 66
    .line 67
    iget-object v9, v8, Lbdt;->a:Lbdx;

    .line 68
    .line 69
    iget v9, v9, Lbdx;->n:I

    .line 70
    .line 71
    if-eq v9, v1, :cond_3

    .line 72
    .line 73
    iget-boolean v9, v8, Lbdt;->d:Z

    .line 74
    .line 75
    if-nez v9, :cond_3

    .line 76
    .line 77
    iget-object v9, v8, Lbdt;->e:Lbds;

    .line 78
    .line 79
    iget v10, v9, Lbds;->e:I

    .line 80
    .line 81
    if-eq v10, v4, :cond_3

    .line 82
    .line 83
    move v11, v0

    .line 84
    :goto_3
    if-eq v10, v4, :cond_3

    .line 85
    .line 86
    iget v12, v9, Lbds;->a:I

    .line 87
    .line 88
    if-ge v11, v12, :cond_3

    .line 89
    .line 90
    iget-object v12, v9, Lbds;->b:[I

    .line 91
    .line 92
    aget v12, v12, v10

    .line 93
    .line 94
    iget v13, v3, Lbdx;->c:I

    .line 95
    .line 96
    if-ne v12, v13, :cond_2

    .line 97
    .line 98
    iget-object v9, v8, Lbdt;->e:Lbds;

    .line 99
    .line 100
    invoke-virtual {v9, v3}, Lbds;->a(Lbdx;)F

    .line 101
    .line 102
    .line 103
    move-result v9

    .line 104
    const/4 v10, 0x0

    .line 105
    cmpg-float v10, v9, v10

    .line 106
    .line 107
    if-gez v10, :cond_3

    .line 108
    .line 109
    iget v8, v8, Lbdt;->b:F

    .line 110
    .line 111
    neg-float v8, v8

    .line 112
    div-float/2addr v8, v9

    .line 113
    cmpg-float v9, v8, v5

    .line 114
    .line 115
    if-gez v9, :cond_3

    .line 116
    .line 117
    move v7, v6

    .line 118
    move v5, v8

    .line 119
    goto :goto_4

    .line 120
    :cond_2
    iget-object v12, v9, Lbds;->c:[I

    .line 121
    .line 122
    aget v10, v12, v10

    .line 123
    .line 124
    add-int/lit8 v11, v11, 0x1

    .line 125
    .line 126
    goto :goto_3

    .line 127
    :cond_3
    :goto_4
    add-int/lit8 v6, v6, 0x1

    .line 128
    .line 129
    goto :goto_2

    .line 130
    :cond_4
    if-ltz v7, :cond_5

    .line 131
    .line 132
    iget-object v1, p0, Lbdu;->e:[Lbdt;

    .line 133
    .line 134
    aget-object v1, v1, v7

    .line 135
    .line 136
    iget-object v5, v1, Lbdt;->a:Lbdx;

    .line 137
    .line 138
    iput v4, v5, Lbdx;->d:I

    .line 139
    .line 140
    invoke-virtual {v1, v3}, Lbdt;->b(Lbdx;)V

    .line 141
    .line 142
    .line 143
    iget-object v3, v1, Lbdt;->a:Lbdx;

    .line 144
    .line 145
    iput v7, v3, Lbdx;->d:I

    .line 146
    .line 147
    invoke-virtual {v3, p0, v1}, Lbdx;->e(Lbdu;Lbdt;)V

    .line 148
    .line 149
    .line 150
    :cond_5
    move v1, v0

    .line 151
    :cond_6
    goto/16 :goto_1

    .line 152
    .line 153
    :cond_7
    return-void
.end method

.method private final v(I)Lbdx;
    .locals 3

    .line 1
    iget-object v0, p0, Lbdu;->j:Lyay;

    .line 2
    .line 3
    iget-object v0, v0, Lyay;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast v0, Llhm;

    .line 6
    .line 7
    invoke-virtual {v0}, Llhm;->g()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lbdx;

    .line 12
    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    new-instance v0, Lbdx;

    .line 16
    .line 17
    invoke-direct {v0, p1}, Lbdx;-><init>(I)V

    .line 18
    .line 19
    .line 20
    iput p1, v0, Lbdx;->n:I

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    invoke-virtual {v0}, Lbdx;->c()V

    .line 24
    .line 25
    .line 26
    iput p1, v0, Lbdx;->n:I

    .line 27
    .line 28
    :goto_0
    iget p1, p0, Lbdu;->q:I

    .line 29
    .line 30
    iget v1, p0, Lbdu;->k:I

    .line 31
    .line 32
    if-lt p1, v1, :cond_1

    .line 33
    .line 34
    shl-int/lit8 v1, v1, 0x1

    .line 35
    .line 36
    iput v1, p0, Lbdu;->k:I

    .line 37
    .line 38
    iget-object p1, p0, Lbdu;->p:[Lbdx;

    .line 39
    .line 40
    invoke-static {p1, v1}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    check-cast p1, [Lbdx;

    .line 45
    .line 46
    iput-object p1, p0, Lbdu;->p:[Lbdx;

    .line 47
    .line 48
    :cond_1
    iget-object p1, p0, Lbdu;->p:[Lbdx;

    .line 49
    .line 50
    iget v1, p0, Lbdu;->q:I

    .line 51
    .line 52
    add-int/lit8 v2, v1, 0x1

    .line 53
    .line 54
    iput v2, p0, Lbdu;->q:I

    .line 55
    .line 56
    aput-object v0, p1, v1

    .line 57
    .line 58
    return-object v0
.end method


# virtual methods
.method public final a()Lbdt;
    .locals 5

    .line 1
    iget-object p0, p0, Lbdu;->j:Lyay;

    .line 2
    .line 3
    iget-object v0, p0, Lyay;->b:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast v0, Llhm;

    .line 6
    .line 7
    invoke-virtual {v0}, Llhm;->g()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lbdt;

    .line 12
    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    new-instance v0, Lbdt;

    .line 16
    .line 17
    invoke-direct {v0, p0}, Lbdt;-><init>(Lyay;)V

    .line 18
    .line 19
    .line 20
    sget-wide v1, Lbdu;->b:J

    .line 21
    .line 22
    const-wide/16 v3, 0x1

    .line 23
    .line 24
    add-long/2addr v1, v3

    .line 25
    sput-wide v1, Lbdu;->b:J

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    const/4 p0, 0x0

    .line 29
    iput-object p0, v0, Lbdt;->a:Lbdx;

    .line 30
    .line 31
    iget-object p0, v0, Lbdt;->e:Lbds;

    .line 32
    .line 33
    invoke-virtual {p0}, Lbds;->f()V

    .line 34
    .line 35
    .line 36
    const/4 p0, 0x0

    .line 37
    iput p0, v0, Lbdt;->b:F

    .line 38
    .line 39
    const/4 p0, 0x0

    .line 40
    iput-boolean p0, v0, Lbdt;->d:Z

    .line 41
    .line 42
    :goto_0
    sget p0, Lbdx;->a:I

    .line 43
    .line 44
    add-int/lit8 p0, p0, 0x1

    .line 45
    .line 46
    sput p0, Lbdx;->a:I

    .line 47
    .line 48
    return-object v0
.end method

.method public final b(Ljava/lang/Object;)Lbdx;
    .locals 4

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x0

    .line 4
    goto :goto_1

    .line 5
    :cond_0
    iget v0, p0, Lbdu;->h:I

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    add-int/2addr v0, v1

    .line 9
    iget v2, p0, Lbdu;->m:I

    .line 10
    .line 11
    if-lt v0, v2, :cond_1

    .line 12
    .line 13
    invoke-direct {p0}, Lbdu;->s()V

    .line 14
    .line 15
    .line 16
    :cond_1
    check-cast p1, Lbet;

    .line 17
    .line 18
    iget-object v0, p1, Lbet;->h:Lbdx;

    .line 19
    .line 20
    if-nez v0, :cond_2

    .line 21
    .line 22
    invoke-virtual {p1}, Lbet;->l()V

    .line 23
    .line 24
    .line 25
    iget-object p1, p1, Lbet;->h:Lbdx;

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_2
    move-object p1, v0

    .line 29
    :goto_0
    iget v0, p1, Lbdx;->c:I

    .line 30
    .line 31
    const/4 v2, -0x1

    .line 32
    if-eq v0, v2, :cond_4

    .line 33
    .line 34
    iget v3, p0, Lbdu;->d:I

    .line 35
    .line 36
    if-gt v0, v3, :cond_3

    .line 37
    .line 38
    iget-object v3, p0, Lbdu;->j:Lyay;

    .line 39
    .line 40
    iget-object v3, v3, Lyay;->c:Ljava/lang/Object;

    .line 41
    .line 42
    check-cast v3, [Lbdx;

    .line 43
    .line 44
    aget-object v3, v3, v0

    .line 45
    .line 46
    if-nez v3, :cond_5

    .line 47
    .line 48
    :cond_3
    if-eq v0, v2, :cond_4

    .line 49
    .line 50
    invoke-virtual {p1}, Lbdx;->c()V

    .line 51
    .line 52
    .line 53
    :cond_4
    iget v0, p0, Lbdu;->d:I

    .line 54
    .line 55
    add-int/2addr v0, v1

    .line 56
    iput v0, p0, Lbdu;->d:I

    .line 57
    .line 58
    iget v2, p0, Lbdu;->h:I

    .line 59
    .line 60
    add-int/2addr v2, v1

    .line 61
    iput v2, p0, Lbdu;->h:I

    .line 62
    .line 63
    iput v0, p1, Lbdx;->c:I

    .line 64
    .line 65
    iput v1, p1, Lbdx;->n:I

    .line 66
    .line 67
    iget-object p0, p0, Lbdu;->j:Lyay;

    .line 68
    .line 69
    iget-object p0, p0, Lyay;->c:Ljava/lang/Object;

    .line 70
    .line 71
    check-cast p0, [Lbdx;

    .line 72
    .line 73
    aput-object p1, p0, v0

    .line 74
    .line 75
    :cond_5
    move-object p0, p1

    .line 76
    :goto_1
    return-object p0
.end method

.method public final c()Lbdx;
    .locals 3

    .line 1
    iget v0, p0, Lbdu;->h:I

    .line 2
    .line 3
    add-int/lit8 v0, v0, 0x1

    .line 4
    .line 5
    iget v1, p0, Lbdu;->m:I

    .line 6
    .line 7
    if-lt v0, v1, :cond_0

    .line 8
    .line 9
    invoke-direct {p0}, Lbdu;->s()V

    .line 10
    .line 11
    .line 12
    :cond_0
    const/4 v0, 0x3

    .line 13
    invoke-direct {p0, v0}, Lbdu;->v(I)Lbdx;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    iget v1, p0, Lbdu;->d:I

    .line 18
    .line 19
    add-int/lit8 v1, v1, 0x1

    .line 20
    .line 21
    iput v1, p0, Lbdu;->d:I

    .line 22
    .line 23
    iget v2, p0, Lbdu;->h:I

    .line 24
    .line 25
    add-int/lit8 v2, v2, 0x1

    .line 26
    .line 27
    iput v2, p0, Lbdu;->h:I

    .line 28
    .line 29
    iput v1, v0, Lbdx;->c:I

    .line 30
    .line 31
    iget-object p0, p0, Lbdu;->j:Lyay;

    .line 32
    .line 33
    iget-object p0, p0, Lyay;->c:Ljava/lang/Object;

    .line 34
    .line 35
    check-cast p0, [Lbdx;

    .line 36
    .line 37
    aput-object v0, p0, v1

    .line 38
    .line 39
    return-object v0
.end method

.method public final d(Lbdx;Lbdx;IFLbdx;Lbdx;II)V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lbdu;->a()Lbdt;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/high16 v1, 0x3f800000    # 1.0f

    .line 6
    .line 7
    if-ne p2, p5, :cond_0

    .line 8
    .line 9
    iget-object p3, v0, Lbdt;->e:Lbds;

    .line 10
    .line 11
    invoke-virtual {p3, p1, v1}, Lbds;->g(Lbdx;F)V

    .line 12
    .line 13
    .line 14
    iget-object p1, v0, Lbdt;->e:Lbds;

    .line 15
    .line 16
    invoke-virtual {p1, p6, v1}, Lbds;->g(Lbdx;F)V

    .line 17
    .line 18
    .line 19
    iget-object p1, v0, Lbdt;->e:Lbds;

    .line 20
    .line 21
    const/high16 p3, -0x40000000    # -2.0f

    .line 22
    .line 23
    invoke-virtual {p1, p2, p3}, Lbds;->g(Lbdx;F)V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    const/high16 v2, 0x3f000000    # 0.5f

    .line 28
    .line 29
    cmpl-float v2, p4, v2

    .line 30
    .line 31
    const/high16 v3, -0x40800000    # -1.0f

    .line 32
    .line 33
    if-nez v2, :cond_2

    .line 34
    .line 35
    iget-object p4, v0, Lbdt;->e:Lbds;

    .line 36
    .line 37
    invoke-virtual {p4, p1, v1}, Lbds;->g(Lbdx;F)V

    .line 38
    .line 39
    .line 40
    iget-object p1, v0, Lbdt;->e:Lbds;

    .line 41
    .line 42
    invoke-virtual {p1, p2, v3}, Lbds;->g(Lbdx;F)V

    .line 43
    .line 44
    .line 45
    iget-object p1, v0, Lbdt;->e:Lbds;

    .line 46
    .line 47
    invoke-virtual {p1, p5, v3}, Lbds;->g(Lbdx;F)V

    .line 48
    .line 49
    .line 50
    iget-object p1, v0, Lbdt;->e:Lbds;

    .line 51
    .line 52
    invoke-virtual {p1, p6, v1}, Lbds;->g(Lbdx;F)V

    .line 53
    .line 54
    .line 55
    if-gtz p3, :cond_1

    .line 56
    .line 57
    if-lez p7, :cond_6

    .line 58
    .line 59
    :cond_1
    neg-int p1, p3

    .line 60
    add-int/2addr p1, p7

    .line 61
    int-to-float p1, p1

    .line 62
    iput p1, v0, Lbdt;->b:F

    .line 63
    .line 64
    goto :goto_0

    .line 65
    :cond_2
    const/4 v2, 0x0

    .line 66
    cmpg-float v2, p4, v2

    .line 67
    .line 68
    if-gtz v2, :cond_3

    .line 69
    .line 70
    iget-object p4, v0, Lbdt;->e:Lbds;

    .line 71
    .line 72
    invoke-virtual {p4, p1, v3}, Lbds;->g(Lbdx;F)V

    .line 73
    .line 74
    .line 75
    iget-object p1, v0, Lbdt;->e:Lbds;

    .line 76
    .line 77
    invoke-virtual {p1, p2, v1}, Lbds;->g(Lbdx;F)V

    .line 78
    .line 79
    .line 80
    int-to-float p1, p3

    .line 81
    iput p1, v0, Lbdt;->b:F

    .line 82
    .line 83
    goto :goto_0

    .line 84
    :cond_3
    cmpl-float v2, p4, v1

    .line 85
    .line 86
    if-ltz v2, :cond_4

    .line 87
    .line 88
    iget-object p1, v0, Lbdt;->e:Lbds;

    .line 89
    .line 90
    invoke-virtual {p1, p6, v3}, Lbds;->g(Lbdx;F)V

    .line 91
    .line 92
    .line 93
    iget-object p1, v0, Lbdt;->e:Lbds;

    .line 94
    .line 95
    invoke-virtual {p1, p5, v1}, Lbds;->g(Lbdx;F)V

    .line 96
    .line 97
    .line 98
    neg-int p1, p7

    .line 99
    int-to-float p1, p1

    .line 100
    iput p1, v0, Lbdt;->b:F

    .line 101
    .line 102
    goto :goto_0

    .line 103
    :cond_4
    iget-object v2, v0, Lbdt;->e:Lbds;

    .line 104
    .line 105
    sub-float/2addr v1, p4

    .line 106
    invoke-virtual {v2, p1, v1}, Lbds;->g(Lbdx;F)V

    .line 107
    .line 108
    .line 109
    iget-object p1, v0, Lbdt;->e:Lbds;

    .line 110
    .line 111
    neg-float v2, v1

    .line 112
    invoke-virtual {p1, p2, v2}, Lbds;->g(Lbdx;F)V

    .line 113
    .line 114
    .line 115
    iget-object p1, v0, Lbdt;->e:Lbds;

    .line 116
    .line 117
    neg-float p2, p4

    .line 118
    invoke-virtual {p1, p5, p2}, Lbds;->g(Lbdx;F)V

    .line 119
    .line 120
    .line 121
    iget-object p1, v0, Lbdt;->e:Lbds;

    .line 122
    .line 123
    invoke-virtual {p1, p6, p4}, Lbds;->g(Lbdx;F)V

    .line 124
    .line 125
    .line 126
    if-gtz p3, :cond_5

    .line 127
    .line 128
    if-lez p7, :cond_6

    .line 129
    .line 130
    :cond_5
    neg-int p1, p3

    .line 131
    int-to-float p2, p7

    .line 132
    mul-float/2addr p2, p4

    .line 133
    int-to-float p1, p1

    .line 134
    mul-float/2addr p1, v1

    .line 135
    add-float/2addr p1, p2

    .line 136
    iput p1, v0, Lbdt;->b:F

    .line 137
    .line 138
    :cond_6
    :goto_0
    const/16 p1, 0x8

    .line 139
    .line 140
    if-eq p8, p1, :cond_7

    .line 141
    .line 142
    invoke-virtual {v0, p0, p8}, Lbdt;->f(Lbdu;I)V

    .line 143
    .line 144
    .line 145
    :cond_7
    invoke-virtual {p0, v0}, Lbdu;->e(Lbdt;)V

    .line 146
    .line 147
    .line 148
    return-void
.end method

.method public final e(Lbdt;)V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget v2, v0, Lbdu;->i:I

    .line 6
    .line 7
    const/4 v3, 0x1

    .line 8
    add-int/2addr v2, v3

    .line 9
    iget v4, v0, Lbdu;->o:I

    .line 10
    .line 11
    if-ge v2, v4, :cond_0

    .line 12
    .line 13
    iget v2, v0, Lbdu;->h:I

    .line 14
    .line 15
    add-int/2addr v2, v3

    .line 16
    iget v4, v0, Lbdu;->m:I

    .line 17
    .line 18
    if-lt v2, v4, :cond_1

    .line 19
    .line 20
    :cond_0
    invoke-direct {v0}, Lbdu;->s()V

    .line 21
    .line 22
    .line 23
    :cond_1
    iget-boolean v2, v1, Lbdt;->d:Z

    .line 24
    .line 25
    if-nez v2, :cond_1e

    .line 26
    .line 27
    iget-object v2, v0, Lbdu;->e:[Lbdt;

    .line 28
    .line 29
    array-length v2, v2

    .line 30
    const/4 v4, -0x1

    .line 31
    if-eqz v2, :cond_8

    .line 32
    .line 33
    const/4 v2, 0x0

    .line 34
    :goto_0
    if-nez v2, :cond_7

    .line 35
    .line 36
    iget-object v6, v1, Lbdt;->e:Lbds;

    .line 37
    .line 38
    iget v6, v6, Lbds;->a:I

    .line 39
    .line 40
    const/4 v7, 0x0

    .line 41
    :goto_1
    if-ge v7, v6, :cond_3

    .line 42
    .line 43
    iget-object v8, v1, Lbdt;->e:Lbds;

    .line 44
    .line 45
    invoke-virtual {v8, v7}, Lbds;->d(I)Lbdx;

    .line 46
    .line 47
    .line 48
    move-result-object v8

    .line 49
    iget v9, v8, Lbdx;->d:I

    .line 50
    .line 51
    if-ne v9, v4, :cond_2

    .line 52
    .line 53
    iget-boolean v9, v8, Lbdx;->g:Z

    .line 54
    .line 55
    if-nez v9, :cond_2

    .line 56
    .line 57
    iget-boolean v8, v8, Lbdx;->m:Z

    .line 58
    .line 59
    goto :goto_2

    .line 60
    :cond_2
    iget-object v9, v1, Lbdt;->c:Ljava/util/ArrayList;

    .line 61
    .line 62
    invoke-virtual {v9, v8}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 63
    .line 64
    .line 65
    :goto_2
    add-int/lit8 v7, v7, 0x1

    .line 66
    .line 67
    goto :goto_1

    .line 68
    :cond_3
    iget-object v6, v1, Lbdt;->c:Ljava/util/ArrayList;

    .line 69
    .line 70
    invoke-virtual {v6}, Ljava/util/ArrayList;->size()I

    .line 71
    .line 72
    .line 73
    move-result v7

    .line 74
    if-lez v7, :cond_6

    .line 75
    .line 76
    const/4 v8, 0x0

    .line 77
    :goto_3
    if-ge v8, v7, :cond_5

    .line 78
    .line 79
    invoke-virtual {v6, v8}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object v9

    .line 83
    check-cast v9, Lbdx;

    .line 84
    .line 85
    iget-boolean v10, v9, Lbdx;->g:Z

    .line 86
    .line 87
    if-eqz v10, :cond_4

    .line 88
    .line 89
    invoke-virtual {v1, v0, v9, v3}, Lbdt;->c(Lbdu;Lbdx;Z)V

    .line 90
    .line 91
    .line 92
    goto :goto_4

    .line 93
    :cond_4
    iget-boolean v10, v9, Lbdx;->m:Z

    .line 94
    .line 95
    iget-object v10, v0, Lbdu;->e:[Lbdt;

    .line 96
    .line 97
    iget v9, v9, Lbdx;->d:I

    .line 98
    .line 99
    aget-object v9, v10, v9

    .line 100
    .line 101
    invoke-virtual {v1, v0, v9, v3}, Lbdt;->d(Lbdu;Lbdt;Z)V

    .line 102
    .line 103
    .line 104
    :goto_4
    add-int/lit8 v8, v8, 0x1

    .line 105
    .line 106
    goto :goto_3

    .line 107
    :cond_5
    invoke-virtual {v6}, Ljava/util/ArrayList;->clear()V

    .line 108
    .line 109
    .line 110
    goto :goto_5

    .line 111
    :cond_6
    move v2, v3

    .line 112
    :goto_5
    goto :goto_0

    .line 113
    :cond_7
    iget-object v2, v1, Lbdt;->a:Lbdx;

    .line 114
    .line 115
    if-eqz v2, :cond_8

    .line 116
    .line 117
    iget-object v2, v1, Lbdt;->e:Lbds;

    .line 118
    .line 119
    iget v2, v2, Lbds;->a:I

    .line 120
    .line 121
    if-nez v2, :cond_8

    .line 122
    .line 123
    iput-boolean v3, v1, Lbdt;->d:Z

    .line 124
    .line 125
    iput-boolean v3, v0, Lbdu;->c:Z

    .line 126
    .line 127
    :cond_8
    invoke-virtual {v1}, Lbdt;->e()Z

    .line 128
    .line 129
    .line 130
    move-result v2

    .line 131
    if-nez v2, :cond_1f

    .line 132
    .line 133
    iget v2, v1, Lbdt;->b:F

    .line 134
    .line 135
    const/4 v6, 0x0

    .line 136
    cmpg-float v7, v2, v6

    .line 137
    .line 138
    if-gez v7, :cond_9

    .line 139
    .line 140
    neg-float v2, v2

    .line 141
    iput v2, v1, Lbdt;->b:F

    .line 142
    .line 143
    iget-object v2, v1, Lbdt;->e:Lbds;

    .line 144
    .line 145
    iget v7, v2, Lbds;->e:I

    .line 146
    .line 147
    const/4 v8, 0x0

    .line 148
    :goto_6
    if-eq v7, v4, :cond_9

    .line 149
    .line 150
    iget v9, v2, Lbds;->a:I

    .line 151
    .line 152
    if-ge v8, v9, :cond_9

    .line 153
    .line 154
    iget-object v9, v2, Lbds;->d:[F

    .line 155
    .line 156
    aget v10, v9, v7

    .line 157
    .line 158
    neg-float v10, v10

    .line 159
    aput v10, v9, v7

    .line 160
    .line 161
    iget-object v9, v2, Lbds;->c:[I

    .line 162
    .line 163
    aget v7, v9, v7

    .line 164
    .line 165
    add-int/lit8 v8, v8, 0x1

    .line 166
    .line 167
    goto :goto_6

    .line 168
    :cond_9
    iget-object v2, v1, Lbdt;->e:Lbds;

    .line 169
    .line 170
    iget v2, v2, Lbds;->a:I

    .line 171
    .line 172
    const/4 v7, 0x0

    .line 173
    move v11, v6

    .line 174
    move v13, v11

    .line 175
    move-object v9, v7

    .line 176
    move-object v10, v9

    .line 177
    const/4 v8, 0x0

    .line 178
    const/4 v12, 0x0

    .line 179
    const/4 v14, 0x0

    .line 180
    :goto_7
    if-ge v8, v2, :cond_13

    .line 181
    .line 182
    iget-object v15, v1, Lbdt;->e:Lbds;

    .line 183
    .line 184
    invoke-virtual {v15, v8}, Lbds;->b(I)F

    .line 185
    .line 186
    .line 187
    move-result v15

    .line 188
    iget-object v5, v1, Lbdt;->e:Lbds;

    .line 189
    .line 190
    invoke-virtual {v5, v8}, Lbds;->d(I)Lbdx;

    .line 191
    .line 192
    .line 193
    move-result-object v5

    .line 194
    move/from16 v16, v6

    .line 195
    .line 196
    iget v6, v5, Lbdx;->n:I

    .line 197
    .line 198
    if-ne v6, v3, :cond_d

    .line 199
    .line 200
    if-nez v9, :cond_a

    .line 201
    .line 202
    iget v6, v5, Lbdx;->l:I

    .line 203
    .line 204
    if-gt v6, v3, :cond_b

    .line 205
    .line 206
    goto :goto_8

    .line 207
    :cond_a
    cmpl-float v6, v11, v15

    .line 208
    .line 209
    if-lez v6, :cond_c

    .line 210
    .line 211
    iget v6, v5, Lbdx;->l:I

    .line 212
    .line 213
    if-gt v6, v3, :cond_b

    .line 214
    .line 215
    :goto_8
    goto :goto_9

    .line 216
    :cond_b
    const/4 v12, 0x0

    .line 217
    goto :goto_a

    .line 218
    :cond_c
    if-nez v12, :cond_12

    .line 219
    .line 220
    iget v6, v5, Lbdx;->l:I

    .line 221
    .line 222
    if-gt v6, v3, :cond_12

    .line 223
    .line 224
    :goto_9
    move v12, v3

    .line 225
    :goto_a
    move-object v9, v5

    .line 226
    move v11, v15

    .line 227
    goto :goto_e

    .line 228
    :cond_d
    if-nez v9, :cond_12

    .line 229
    .line 230
    cmpg-float v6, v15, v16

    .line 231
    .line 232
    if-gez v6, :cond_11

    .line 233
    .line 234
    if-nez v10, :cond_e

    .line 235
    .line 236
    iget v6, v5, Lbdx;->l:I

    .line 237
    .line 238
    if-gt v6, v3, :cond_f

    .line 239
    .line 240
    goto :goto_b

    .line 241
    :cond_e
    cmpl-float v6, v13, v15

    .line 242
    .line 243
    if-lez v6, :cond_10

    .line 244
    .line 245
    iget v6, v5, Lbdx;->l:I

    .line 246
    .line 247
    if-gt v6, v3, :cond_f

    .line 248
    .line 249
    :goto_b
    goto :goto_c

    .line 250
    :cond_f
    const/4 v14, 0x0

    .line 251
    goto :goto_d

    .line 252
    :cond_10
    if-nez v14, :cond_11

    .line 253
    .line 254
    iget v6, v5, Lbdx;->l:I

    .line 255
    .line 256
    if-gt v6, v3, :cond_11

    .line 257
    .line 258
    :goto_c
    move v14, v3

    .line 259
    :goto_d
    move-object v10, v5

    .line 260
    move-object v9, v7

    .line 261
    move v13, v15

    .line 262
    goto :goto_e

    .line 263
    :cond_11
    move-object v9, v7

    .line 264
    :cond_12
    :goto_e
    add-int/lit8 v8, v8, 0x1

    .line 265
    .line 266
    move/from16 v6, v16

    .line 267
    .line 268
    goto :goto_7

    .line 269
    :cond_13
    move/from16 v16, v6

    .line 270
    .line 271
    if-nez v9, :cond_14

    .line 272
    .line 273
    move-object v9, v10

    .line 274
    :cond_14
    if-nez v9, :cond_15

    .line 275
    .line 276
    move v2, v3

    .line 277
    goto :goto_f

    .line 278
    :cond_15
    invoke-virtual {v1, v9}, Lbdt;->b(Lbdx;)V

    .line 279
    .line 280
    .line 281
    const/4 v2, 0x0

    .line 282
    :goto_f
    iget-object v5, v1, Lbdt;->e:Lbds;

    .line 283
    .line 284
    iget v5, v5, Lbds;->a:I

    .line 285
    .line 286
    if-nez v5, :cond_16

    .line 287
    .line 288
    iput-boolean v3, v1, Lbdt;->d:Z

    .line 289
    .line 290
    :cond_16
    if-eqz v2, :cond_1c

    .line 291
    .line 292
    iget v2, v0, Lbdu;->h:I

    .line 293
    .line 294
    add-int/2addr v2, v3

    .line 295
    iget v5, v0, Lbdu;->m:I

    .line 296
    .line 297
    if-lt v2, v5, :cond_17

    .line 298
    .line 299
    invoke-direct {v0}, Lbdu;->s()V

    .line 300
    .line 301
    .line 302
    :cond_17
    const/4 v2, 0x3

    .line 303
    invoke-direct {v0, v2}, Lbdu;->v(I)Lbdx;

    .line 304
    .line 305
    .line 306
    move-result-object v2

    .line 307
    iget v5, v0, Lbdu;->d:I

    .line 308
    .line 309
    add-int/2addr v5, v3

    .line 310
    iput v5, v0, Lbdu;->d:I

    .line 311
    .line 312
    iget v6, v0, Lbdu;->h:I

    .line 313
    .line 314
    add-int/2addr v6, v3

    .line 315
    iput v6, v0, Lbdu;->h:I

    .line 316
    .line 317
    iput v5, v2, Lbdx;->c:I

    .line 318
    .line 319
    iget-object v6, v0, Lbdu;->j:Lyay;

    .line 320
    .line 321
    iget-object v8, v6, Lyay;->c:Ljava/lang/Object;

    .line 322
    .line 323
    check-cast v8, [Lbdx;

    .line 324
    .line 325
    aput-object v2, v8, v5

    .line 326
    .line 327
    iput-object v2, v1, Lbdt;->a:Lbdx;

    .line 328
    .line 329
    iget v5, v0, Lbdu;->i:I

    .line 330
    .line 331
    invoke-direct/range {p0 .. p1}, Lbdu;->q(Lbdt;)V

    .line 332
    .line 333
    .line 334
    iget v8, v0, Lbdu;->i:I

    .line 335
    .line 336
    add-int/2addr v5, v3

    .line 337
    if-ne v8, v5, :cond_1c

    .line 338
    .line 339
    iget-object v5, v0, Lbdu;->s:Lbdt;

    .line 340
    .line 341
    iput-object v7, v5, Lbdt;->a:Lbdx;

    .line 342
    .line 343
    iget-object v8, v5, Lbdt;->e:Lbds;

    .line 344
    .line 345
    invoke-virtual {v8}, Lbds;->f()V

    .line 346
    .line 347
    .line 348
    const/4 v8, 0x0

    .line 349
    :goto_10
    iget-object v9, v1, Lbdt;->e:Lbds;

    .line 350
    .line 351
    iget v10, v9, Lbds;->a:I

    .line 352
    .line 353
    if-ge v8, v10, :cond_18

    .line 354
    .line 355
    invoke-virtual {v9, v8}, Lbds;->d(I)Lbdx;

    .line 356
    .line 357
    .line 358
    move-result-object v9

    .line 359
    iget-object v10, v1, Lbdt;->e:Lbds;

    .line 360
    .line 361
    invoke-virtual {v10, v8}, Lbds;->b(I)F

    .line 362
    .line 363
    .line 364
    move-result v10

    .line 365
    iget-object v11, v5, Lbdt;->e:Lbds;

    .line 366
    .line 367
    invoke-virtual {v11, v9, v10, v3}, Lbds;->e(Lbdx;FZ)V

    .line 368
    .line 369
    .line 370
    add-int/lit8 v8, v8, 0x1

    .line 371
    .line 372
    goto :goto_10

    .line 373
    :cond_18
    iget-object v5, v0, Lbdu;->s:Lbdt;

    .line 374
    .line 375
    invoke-direct {v0, v5}, Lbdu;->u(Lbdt;)V

    .line 376
    .line 377
    .line 378
    iget v5, v2, Lbdx;->d:I

    .line 379
    .line 380
    if-ne v5, v4, :cond_1b

    .line 381
    .line 382
    iget-object v5, v1, Lbdt;->a:Lbdx;

    .line 383
    .line 384
    if-ne v5, v2, :cond_19

    .line 385
    .line 386
    invoke-virtual {v1, v7, v2}, Lbdt;->a([ZLbdx;)Lbdx;

    .line 387
    .line 388
    .line 389
    move-result-object v2

    .line 390
    if-eqz v2, :cond_19

    .line 391
    .line 392
    invoke-virtual {v1, v2}, Lbdt;->b(Lbdx;)V

    .line 393
    .line 394
    .line 395
    :cond_19
    iget-boolean v2, v1, Lbdt;->d:Z

    .line 396
    .line 397
    if-nez v2, :cond_1a

    .line 398
    .line 399
    iget-object v2, v1, Lbdt;->a:Lbdx;

    .line 400
    .line 401
    invoke-virtual {v2, v0, v1}, Lbdx;->e(Lbdu;Lbdt;)V

    .line 402
    .line 403
    .line 404
    :cond_1a
    iget-object v2, v6, Lyay;->b:Ljava/lang/Object;

    .line 405
    .line 406
    check-cast v2, Llhm;

    .line 407
    .line 408
    invoke-virtual {v2, v1}, Llhm;->h(Ljava/lang/Object;)V

    .line 409
    .line 410
    .line 411
    iget v2, v0, Lbdu;->i:I

    .line 412
    .line 413
    add-int/2addr v2, v4

    .line 414
    iput v2, v0, Lbdu;->i:I

    .line 415
    .line 416
    :cond_1b
    move v5, v3

    .line 417
    goto :goto_11

    .line 418
    :cond_1c
    const/4 v5, 0x0

    .line 419
    :goto_11
    iget-object v2, v1, Lbdt;->a:Lbdx;

    .line 420
    .line 421
    if-eqz v2, :cond_1f

    .line 422
    .line 423
    iget v2, v2, Lbdx;->n:I

    .line 424
    .line 425
    if-eq v2, v3, :cond_1d

    .line 426
    .line 427
    iget v2, v1, Lbdt;->b:F

    .line 428
    .line 429
    cmpg-float v2, v2, v16

    .line 430
    .line 431
    if-ltz v2, :cond_1f

    .line 432
    .line 433
    :cond_1d
    if-nez v5, :cond_1f

    .line 434
    .line 435
    :cond_1e
    invoke-direct/range {p0 .. p1}, Lbdu;->q(Lbdt;)V

    .line 436
    .line 437
    .line 438
    :cond_1f
    return-void
.end method

.method public final f(Lbdx;I)V
    .locals 3

    .line 1
    iget v0, p1, Lbdx;->d:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, -0x1

    .line 5
    if-ne v0, v2, :cond_0

    .line 6
    .line 7
    int-to-float p2, p2

    .line 8
    invoke-virtual {p1, p0, p2}, Lbdx;->d(Lbdu;F)V

    .line 9
    .line 10
    .line 11
    const/4 p1, 0x0

    .line 12
    :goto_0
    iget p2, p0, Lbdu;->d:I

    .line 13
    .line 14
    add-int/2addr p2, v1

    .line 15
    if-ge p1, p2, :cond_5

    .line 16
    .line 17
    iget-object p2, p0, Lbdu;->j:Lyay;

    .line 18
    .line 19
    iget-object p2, p2, Lyay;->c:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast p2, [Lbdx;

    .line 22
    .line 23
    aget-object p2, p2, p1

    .line 24
    .line 25
    add-int/lit8 p1, p1, 0x1

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    if-eq v0, v2, :cond_4

    .line 29
    .line 30
    iget-object v2, p0, Lbdu;->e:[Lbdt;

    .line 31
    .line 32
    aget-object v0, v2, v0

    .line 33
    .line 34
    iget-boolean v2, v0, Lbdt;->d:Z

    .line 35
    .line 36
    if-eqz v2, :cond_1

    .line 37
    .line 38
    int-to-float p0, p2

    .line 39
    iput p0, v0, Lbdt;->b:F

    .line 40
    .line 41
    goto :goto_2

    .line 42
    :cond_1
    iget-object v2, v0, Lbdt;->e:Lbds;

    .line 43
    .line 44
    iget v2, v2, Lbds;->a:I

    .line 45
    .line 46
    if-nez v2, :cond_2

    .line 47
    .line 48
    int-to-float p0, p2

    .line 49
    iput-boolean v1, v0, Lbdt;->d:Z

    .line 50
    .line 51
    iput p0, v0, Lbdt;->b:F

    .line 52
    .line 53
    goto :goto_2

    .line 54
    :cond_2
    invoke-virtual {p0}, Lbdu;->a()Lbdt;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    if-gez p2, :cond_3

    .line 59
    .line 60
    neg-int p2, p2

    .line 61
    int-to-float p2, p2

    .line 62
    iput p2, v0, Lbdt;->b:F

    .line 63
    .line 64
    iget-object p2, v0, Lbdt;->e:Lbds;

    .line 65
    .line 66
    const/high16 v1, 0x3f800000    # 1.0f

    .line 67
    .line 68
    invoke-virtual {p2, p1, v1}, Lbds;->g(Lbdx;F)V

    .line 69
    .line 70
    .line 71
    goto :goto_1

    .line 72
    :cond_3
    int-to-float p2, p2

    .line 73
    iput p2, v0, Lbdt;->b:F

    .line 74
    .line 75
    iget-object p2, v0, Lbdt;->e:Lbds;

    .line 76
    .line 77
    const/high16 v1, -0x40800000    # -1.0f

    .line 78
    .line 79
    invoke-virtual {p2, p1, v1}, Lbds;->g(Lbdx;F)V

    .line 80
    .line 81
    .line 82
    :goto_1
    invoke-virtual {p0, v0}, Lbdu;->e(Lbdt;)V

    .line 83
    .line 84
    .line 85
    goto :goto_2

    .line 86
    :cond_4
    int-to-float p2, p2

    .line 87
    invoke-virtual {p0}, Lbdu;->a()Lbdt;

    .line 88
    .line 89
    .line 90
    move-result-object v0

    .line 91
    iput-object p1, v0, Lbdt;->a:Lbdx;

    .line 92
    .line 93
    iput p2, p1, Lbdx;->f:F

    .line 94
    .line 95
    iput p2, v0, Lbdt;->b:F

    .line 96
    .line 97
    iput-boolean v1, v0, Lbdt;->d:Z

    .line 98
    .line 99
    invoke-virtual {p0, v0}, Lbdu;->e(Lbdt;)V

    .line 100
    .line 101
    .line 102
    :cond_5
    :goto_2
    return-void
.end method

.method public final g(Lbdx;Lbdx;II)V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lbdu;->a()Lbdt;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0}, Lbdu;->c()Lbdx;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    const/4 v2, 0x0

    .line 10
    iput v2, v1, Lbdx;->e:I

    .line 11
    .line 12
    invoke-virtual {v0, p1, p2, v1, p3}, Lbdt;->h(Lbdx;Lbdx;Lbdx;I)V

    .line 13
    .line 14
    .line 15
    const/16 p1, 0x8

    .line 16
    .line 17
    if-eq p4, p1, :cond_0

    .line 18
    .line 19
    iget-object p1, v0, Lbdt;->e:Lbds;

    .line 20
    .line 21
    invoke-virtual {p1, v1}, Lbds;->a(Lbdx;)F

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    neg-float p1, p1

    .line 26
    float-to-int p1, p1

    .line 27
    invoke-virtual {p0, v0, p1, p4}, Lbdu;->i(Lbdt;II)V

    .line 28
    .line 29
    .line 30
    :cond_0
    invoke-virtual {p0, v0}, Lbdu;->e(Lbdt;)V

    .line 31
    .line 32
    .line 33
    return-void
.end method

.method public final h(Lbdx;Lbdx;II)V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lbdu;->a()Lbdt;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0}, Lbdu;->c()Lbdx;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    const/4 v2, 0x0

    .line 10
    iput v2, v1, Lbdx;->e:I

    .line 11
    .line 12
    invoke-virtual {v0, p1, p2, v1, p3}, Lbdt;->i(Lbdx;Lbdx;Lbdx;I)V

    .line 13
    .line 14
    .line 15
    const/16 p1, 0x8

    .line 16
    .line 17
    if-eq p4, p1, :cond_0

    .line 18
    .line 19
    iget-object p1, v0, Lbdt;->e:Lbds;

    .line 20
    .line 21
    invoke-virtual {p1, v1}, Lbds;->a(Lbdx;)F

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    neg-float p1, p1

    .line 26
    float-to-int p1, p1

    .line 27
    invoke-virtual {p0, v0, p1, p4}, Lbdu;->i(Lbdt;II)V

    .line 28
    .line 29
    .line 30
    :cond_0
    invoke-virtual {p0, v0}, Lbdu;->e(Lbdt;)V

    .line 31
    .line 32
    .line 33
    return-void
.end method

.method final i(Lbdt;II)V
    .locals 0

    .line 1
    invoke-virtual {p0, p3}, Lbdu;->p(I)Lbdx;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    int-to-float p2, p2

    .line 6
    iget-object p1, p1, Lbdt;->e:Lbds;

    .line 7
    .line 8
    invoke-virtual {p1, p0, p2}, Lbds;->g(Lbdx;F)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final j()V
    .locals 3

    .line 1
    iget-object v0, p0, Lbdu;->r:Lbdt;

    .line 2
    .line 3
    invoke-virtual {v0}, Lbdt;->e()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    invoke-direct {p0}, Lbdu;->r()V

    .line 10
    .line 11
    .line 12
    goto :goto_1

    .line 13
    :cond_0
    iget-boolean v1, p0, Lbdu;->g:Z

    .line 14
    .line 15
    if-eqz v1, :cond_3

    .line 16
    .line 17
    const/4 v1, 0x0

    .line 18
    :goto_0
    iget v2, p0, Lbdu;->i:I

    .line 19
    .line 20
    if-ge v1, v2, :cond_2

    .line 21
    .line 22
    iget-object v2, p0, Lbdu;->e:[Lbdt;

    .line 23
    .line 24
    aget-object v2, v2, v1

    .line 25
    .line 26
    iget-boolean v2, v2, Lbdt;->d:Z

    .line 27
    .line 28
    if-nez v2, :cond_1

    .line 29
    .line 30
    invoke-virtual {p0, v0}, Lbdu;->l(Lbdt;)V

    .line 31
    .line 32
    .line 33
    goto :goto_1

    .line 34
    :cond_1
    add-int/lit8 v1, v1, 0x1

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_2
    invoke-direct {p0}, Lbdu;->r()V

    .line 38
    .line 39
    .line 40
    goto :goto_1

    .line 41
    :cond_3
    invoke-virtual {p0, v0}, Lbdu;->l(Lbdt;)V

    .line 42
    .line 43
    .line 44
    :goto_1
    return-void
.end method

.method public final k()V
    .locals 10

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    :goto_0
    iget-object v2, p0, Lbdu;->j:Lyay;

    .line 4
    .line 5
    iget-object v3, v2, Lyay;->c:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast v3, [Lbdx;

    .line 8
    .line 9
    array-length v4, v3

    .line 10
    if-ge v1, v4, :cond_1

    .line 11
    .line 12
    aget-object v2, v3, v1

    .line 13
    .line 14
    if-eqz v2, :cond_0

    .line 15
    .line 16
    invoke-virtual {v2}, Lbdx;->c()V

    .line 17
    .line 18
    .line 19
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_1
    iget-object v1, v2, Lyay;->a:Ljava/lang/Object;

    .line 23
    .line 24
    iget-object v3, p0, Lbdu;->p:[Lbdx;

    .line 25
    .line 26
    iget v4, p0, Lbdu;->q:I

    .line 27
    .line 28
    array-length v5, v3

    .line 29
    if-le v4, v5, :cond_2

    .line 30
    .line 31
    move v4, v5

    .line 32
    :cond_2
    move v5, v0

    .line 33
    :goto_1
    if-ge v5, v4, :cond_4

    .line 34
    .line 35
    aget-object v6, v3, v5

    .line 36
    .line 37
    move-object v7, v1

    .line 38
    check-cast v7, Llhm;

    .line 39
    .line 40
    iget v8, v7, Llhm;->a:I

    .line 41
    .line 42
    const/16 v9, 0x100

    .line 43
    .line 44
    if-ge v8, v9, :cond_3

    .line 45
    .line 46
    iget-object v9, v7, Llhm;->b:Ljava/lang/Object;

    .line 47
    .line 48
    check-cast v9, [Ljava/lang/Object;

    .line 49
    .line 50
    aput-object v6, v9, v8

    .line 51
    .line 52
    add-int/lit8 v8, v8, 0x1

    .line 53
    .line 54
    iput v8, v7, Llhm;->a:I

    .line 55
    .line 56
    :cond_3
    add-int/lit8 v5, v5, 0x1

    .line 57
    .line 58
    goto :goto_1

    .line 59
    :cond_4
    iput v0, p0, Lbdu;->q:I

    .line 60
    .line 61
    iget-object v1, v2, Lyay;->c:Ljava/lang/Object;

    .line 62
    .line 63
    check-cast v1, [Ljava/lang/Object;

    .line 64
    .line 65
    const/4 v3, 0x0

    .line 66
    invoke-static {v1, v3}, Ljava/util/Arrays;->fill([Ljava/lang/Object;Ljava/lang/Object;)V

    .line 67
    .line 68
    .line 69
    iput v0, p0, Lbdu;->d:I

    .line 70
    .line 71
    iget-object v1, p0, Lbdu;->r:Lbdt;

    .line 72
    .line 73
    check-cast v1, Lbdw;

    .line 74
    .line 75
    iput v0, v1, Lbdw;->f:I

    .line 76
    .line 77
    const/4 v3, 0x0

    .line 78
    iput v3, v1, Lbdw;->b:F

    .line 79
    .line 80
    const/4 v1, 0x1

    .line 81
    iput v1, p0, Lbdu;->h:I

    .line 82
    .line 83
    move v1, v0

    .line 84
    :goto_2
    iget v3, p0, Lbdu;->i:I

    .line 85
    .line 86
    if-ge v1, v3, :cond_5

    .line 87
    .line 88
    iget-object v3, p0, Lbdu;->e:[Lbdt;

    .line 89
    .line 90
    aget-object v3, v3, v1

    .line 91
    .line 92
    add-int/lit8 v1, v1, 0x1

    .line 93
    .line 94
    goto :goto_2

    .line 95
    :cond_5
    invoke-direct {p0}, Lbdu;->t()V

    .line 96
    .line 97
    .line 98
    iput v0, p0, Lbdu;->i:I

    .line 99
    .line 100
    new-instance v0, Lbdt;

    .line 101
    .line 102
    invoke-direct {v0, v2}, Lbdt;-><init>(Lyay;)V

    .line 103
    .line 104
    .line 105
    iput-object v0, p0, Lbdu;->s:Lbdt;

    .line 106
    .line 107
    return-void
.end method

.method final l(Lbdt;)V
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const/4 v2, 0x0

    .line 4
    :goto_0
    iget v3, v0, Lbdu;->i:I

    .line 5
    .line 6
    if-ge v2, v3, :cond_9

    .line 7
    .line 8
    iget-object v3, v0, Lbdu;->e:[Lbdt;

    .line 9
    .line 10
    aget-object v3, v3, v2

    .line 11
    .line 12
    iget-object v4, v3, Lbdt;->a:Lbdx;

    .line 13
    .line 14
    iget v4, v4, Lbdx;->n:I

    .line 15
    .line 16
    const/4 v5, 0x1

    .line 17
    if-eq v4, v5, :cond_8

    .line 18
    .line 19
    iget v3, v3, Lbdt;->b:F

    .line 20
    .line 21
    const/4 v4, 0x0

    .line 22
    cmpg-float v3, v3, v4

    .line 23
    .line 24
    if-gez v3, :cond_8

    .line 25
    .line 26
    const/4 v2, 0x0

    .line 27
    const/4 v3, 0x0

    .line 28
    :goto_1
    if-nez v2, :cond_9

    .line 29
    .line 30
    add-int/2addr v3, v5

    .line 31
    const/4 v2, -0x1

    .line 32
    const v6, 0x7f7fffff    # Float.MAX_VALUE

    .line 33
    .line 34
    .line 35
    move v8, v2

    .line 36
    move v9, v8

    .line 37
    const/4 v7, 0x0

    .line 38
    const/4 v10, 0x0

    .line 39
    :goto_2
    iget v11, v0, Lbdu;->i:I

    .line 40
    .line 41
    if-ge v7, v11, :cond_5

    .line 42
    .line 43
    iget-object v11, v0, Lbdu;->e:[Lbdt;

    .line 44
    .line 45
    aget-object v11, v11, v7

    .line 46
    .line 47
    iget-object v12, v11, Lbdt;->a:Lbdx;

    .line 48
    .line 49
    iget v12, v12, Lbdx;->n:I

    .line 50
    .line 51
    if-eq v12, v5, :cond_4

    .line 52
    .line 53
    iget-boolean v12, v11, Lbdt;->d:Z

    .line 54
    .line 55
    if-nez v12, :cond_4

    .line 56
    .line 57
    iget v12, v11, Lbdt;->b:F

    .line 58
    .line 59
    cmpg-float v12, v12, v4

    .line 60
    .line 61
    if-gez v12, :cond_4

    .line 62
    .line 63
    iget-object v12, v11, Lbdt;->e:Lbds;

    .line 64
    .line 65
    iget v12, v12, Lbds;->a:I

    .line 66
    .line 67
    const/4 v13, 0x0

    .line 68
    :goto_3
    if-ge v13, v12, :cond_4

    .line 69
    .line 70
    iget-object v14, v11, Lbdt;->e:Lbds;

    .line 71
    .line 72
    invoke-virtual {v14, v13}, Lbds;->d(I)Lbdx;

    .line 73
    .line 74
    .line 75
    move-result-object v14

    .line 76
    iget-object v15, v11, Lbdt;->e:Lbds;

    .line 77
    .line 78
    invoke-virtual {v15, v14}, Lbds;->a(Lbdx;)F

    .line 79
    .line 80
    .line 81
    move-result v15

    .line 82
    cmpg-float v16, v15, v4

    .line 83
    .line 84
    if-lez v16, :cond_3

    .line 85
    .line 86
    const/4 v1, 0x0

    .line 87
    :goto_4
    const/16 v4, 0x9

    .line 88
    .line 89
    if-ge v1, v4, :cond_3

    .line 90
    .line 91
    iget-object v4, v14, Lbdx;->h:[F

    .line 92
    .line 93
    aget v4, v4, v1

    .line 94
    .line 95
    div-float/2addr v4, v15

    .line 96
    cmpg-float v17, v4, v6

    .line 97
    .line 98
    if-gez v17, :cond_0

    .line 99
    .line 100
    if-eq v1, v10, :cond_1

    .line 101
    .line 102
    :cond_0
    if-le v1, v10, :cond_2

    .line 103
    .line 104
    :cond_1
    iget v9, v14, Lbdx;->c:I

    .line 105
    .line 106
    move v10, v1

    .line 107
    move v6, v4

    .line 108
    move v8, v7

    .line 109
    :cond_2
    add-int/lit8 v1, v1, 0x1

    .line 110
    .line 111
    goto :goto_4

    .line 112
    :cond_3
    add-int/lit8 v13, v13, 0x1

    .line 113
    .line 114
    const/4 v4, 0x0

    .line 115
    goto :goto_3

    .line 116
    :cond_4
    add-int/lit8 v7, v7, 0x1

    .line 117
    .line 118
    const/4 v4, 0x0

    .line 119
    goto :goto_2

    .line 120
    :cond_5
    if-eq v8, v2, :cond_6

    .line 121
    .line 122
    iget-object v1, v0, Lbdu;->e:[Lbdt;

    .line 123
    .line 124
    aget-object v1, v1, v8

    .line 125
    .line 126
    iget-object v4, v1, Lbdt;->a:Lbdx;

    .line 127
    .line 128
    iput v2, v4, Lbdx;->d:I

    .line 129
    .line 130
    iget-object v2, v0, Lbdu;->j:Lyay;

    .line 131
    .line 132
    iget-object v2, v2, Lyay;->c:Ljava/lang/Object;

    .line 133
    .line 134
    check-cast v2, [Lbdx;

    .line 135
    .line 136
    aget-object v2, v2, v9

    .line 137
    .line 138
    invoke-virtual {v1, v2}, Lbdt;->b(Lbdx;)V

    .line 139
    .line 140
    .line 141
    iget-object v2, v1, Lbdt;->a:Lbdx;

    .line 142
    .line 143
    iput v8, v2, Lbdx;->d:I

    .line 144
    .line 145
    invoke-virtual {v2, v0, v1}, Lbdx;->e(Lbdu;Lbdt;)V

    .line 146
    .line 147
    .line 148
    const/4 v1, 0x0

    .line 149
    goto :goto_5

    .line 150
    :cond_6
    move v1, v5

    .line 151
    :goto_5
    iget v2, v0, Lbdu;->h:I

    .line 152
    .line 153
    div-int/lit8 v2, v2, 0x2

    .line 154
    .line 155
    if-le v3, v2, :cond_7

    .line 156
    .line 157
    const/4 v2, 0x0

    .line 158
    goto :goto_6

    .line 159
    :cond_7
    move v2, v5

    .line 160
    :goto_6
    xor-int/2addr v2, v5

    .line 161
    or-int/2addr v2, v1

    .line 162
    const/4 v4, 0x0

    .line 163
    goto/16 :goto_1

    .line 164
    .line 165
    :cond_8
    add-int/lit8 v2, v2, 0x1

    .line 166
    .line 167
    goto/16 :goto_0

    .line 168
    .line 169
    :cond_9
    invoke-direct/range {p0 .. p1}, Lbdu;->u(Lbdt;)V

    .line 170
    .line 171
    .line 172
    invoke-direct {v0}, Lbdu;->r()V

    .line 173
    .line 174
    .line 175
    return-void
.end method

.method public final m(Lbdx;Lbdx;II)V
    .locals 5

    .line 1
    const/16 v0, 0x8

    .line 2
    .line 3
    if-ne p4, v0, :cond_1

    .line 4
    .line 5
    iget-boolean p4, p2, Lbdx;->g:Z

    .line 6
    .line 7
    if-eqz p4, :cond_0

    .line 8
    .line 9
    iget p4, p1, Lbdx;->d:I

    .line 10
    .line 11
    const/4 v1, -0x1

    .line 12
    if-ne p4, v1, :cond_0

    .line 13
    .line 14
    iget p2, p2, Lbdx;->f:F

    .line 15
    .line 16
    int-to-float p3, p3

    .line 17
    add-float/2addr p2, p3

    .line 18
    invoke-virtual {p1, p0, p2}, Lbdx;->d(Lbdu;F)V

    .line 19
    .line 20
    .line 21
    goto :goto_2

    .line 22
    :cond_0
    move p4, v0

    .line 23
    :cond_1
    invoke-virtual {p0}, Lbdu;->a()Lbdt;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    const/high16 v2, 0x3f800000    # 1.0f

    .line 28
    .line 29
    const/high16 v3, -0x40800000    # -1.0f

    .line 30
    .line 31
    if-eqz p3, :cond_3

    .line 32
    .line 33
    if-gez p3, :cond_2

    .line 34
    .line 35
    neg-int p3, p3

    .line 36
    const/4 v4, 0x1

    .line 37
    goto :goto_0

    .line 38
    :cond_2
    const/4 v4, 0x0

    .line 39
    :goto_0
    int-to-float p3, p3

    .line 40
    iput p3, v1, Lbdt;->b:F

    .line 41
    .line 42
    if-eqz v4, :cond_3

    .line 43
    .line 44
    iget-object p3, v1, Lbdt;->e:Lbds;

    .line 45
    .line 46
    invoke-virtual {p3, p1, v2}, Lbds;->g(Lbdx;F)V

    .line 47
    .line 48
    .line 49
    iget-object p1, v1, Lbdt;->e:Lbds;

    .line 50
    .line 51
    invoke-virtual {p1, p2, v3}, Lbds;->g(Lbdx;F)V

    .line 52
    .line 53
    .line 54
    goto :goto_1

    .line 55
    :cond_3
    iget-object p3, v1, Lbdt;->e:Lbds;

    .line 56
    .line 57
    invoke-virtual {p3, p1, v3}, Lbds;->g(Lbdx;F)V

    .line 58
    .line 59
    .line 60
    iget-object p1, v1, Lbdt;->e:Lbds;

    .line 61
    .line 62
    invoke-virtual {p1, p2, v2}, Lbds;->g(Lbdx;F)V

    .line 63
    .line 64
    .line 65
    :goto_1
    if-eq p4, v0, :cond_4

    .line 66
    .line 67
    invoke-virtual {v1, p0, p4}, Lbdt;->f(Lbdu;I)V

    .line 68
    .line 69
    .line 70
    :cond_4
    invoke-virtual {p0, v1}, Lbdu;->e(Lbdt;)V

    .line 71
    .line 72
    .line 73
    :goto_2
    return-void
.end method

.method public final n(Lbdx;Lbdx;Lbdx;Lbdx;F)V
    .locals 6

    .line 1
    invoke-virtual {p0}, Lbdu;->a()Lbdt;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    move-object v1, p1

    .line 6
    move-object v2, p2

    .line 7
    move-object v3, p3

    .line 8
    move-object v4, p4

    .line 9
    move v5, p5

    .line 10
    invoke-virtual/range {v0 .. v5}, Lbdt;->g(Lbdx;Lbdx;Lbdx;Lbdx;F)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {p0, v0}, Lbdu;->e(Lbdt;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final p(I)Lbdx;
    .locals 3

    .line 1
    iget v0, p0, Lbdu;->h:I

    .line 2
    .line 3
    add-int/lit8 v0, v0, 0x1

    .line 4
    .line 5
    iget v1, p0, Lbdu;->m:I

    .line 6
    .line 7
    if-lt v0, v1, :cond_0

    .line 8
    .line 9
    invoke-direct {p0}, Lbdu;->s()V

    .line 10
    .line 11
    .line 12
    :cond_0
    const/4 v0, 0x4

    .line 13
    invoke-direct {p0, v0}, Lbdu;->v(I)Lbdx;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    iget v1, p0, Lbdu;->d:I

    .line 18
    .line 19
    add-int/lit8 v1, v1, 0x1

    .line 20
    .line 21
    iput v1, p0, Lbdu;->d:I

    .line 22
    .line 23
    iget v2, p0, Lbdu;->h:I

    .line 24
    .line 25
    add-int/lit8 v2, v2, 0x1

    .line 26
    .line 27
    iput v2, p0, Lbdu;->h:I

    .line 28
    .line 29
    iput v1, v0, Lbdx;->c:I

    .line 30
    .line 31
    iput p1, v0, Lbdx;->e:I

    .line 32
    .line 33
    iget-object p1, p0, Lbdu;->j:Lyay;

    .line 34
    .line 35
    iget-object p1, p1, Lyay;->c:Ljava/lang/Object;

    .line 36
    .line 37
    check-cast p1, [Lbdx;

    .line 38
    .line 39
    aput-object v0, p1, v1

    .line 40
    .line 41
    iget-object p0, p0, Lbdu;->r:Lbdt;

    .line 42
    .line 43
    check-cast p0, Lbdw;

    .line 44
    .line 45
    iget-object p1, p0, Lbdw;->g:Lbdv;

    .line 46
    .line 47
    iput-object v0, p1, Lbdv;->a:Lbdx;

    .line 48
    .line 49
    iget-object p1, p1, Lbdv;->a:Lbdx;

    .line 50
    .line 51
    iget-object p1, p1, Lbdx;->i:[F

    .line 52
    .line 53
    const/4 v1, 0x0

    .line 54
    invoke-static {p1, v1}, Ljava/util/Arrays;->fill([FF)V

    .line 55
    .line 56
    .line 57
    iget-object p1, v0, Lbdx;->i:[F

    .line 58
    .line 59
    iget v1, v0, Lbdx;->e:I

    .line 60
    .line 61
    const/high16 v2, 0x3f800000    # 1.0f

    .line 62
    .line 63
    aput v2, p1, v1

    .line 64
    .line 65
    invoke-virtual {p0, v0}, Lbdw;->l(Lbdx;)V

    .line 66
    .line 67
    .line 68
    return-object v0
.end method
