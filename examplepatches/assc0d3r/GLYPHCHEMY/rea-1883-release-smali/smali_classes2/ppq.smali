.class public final Lppq;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lwyx;


# direct methods
.method public constructor <init>(Ljava/util/List;)V
    .locals 0

    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    invoke-static {p1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    move-result-object p1

    iput-object p1, p0, Lppq;->a:Lwyx;

    return-void
.end method

.method public constructor <init>(Lqfq;Lqey;Ljava/util/List;)V
    .locals 0

    .line 15
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    invoke-static {p1, p2, p3}, Lppq;->d(Lqfq;Lqey;Ljava/util/List;)Lwyx;

    move-result-object p1

    iput-object p1, p0, Lppq;->a:Lwyx;

    return-void
.end method

.method public varargs constructor <init>(Lqfq;Lqey;[Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {p3}, Lwyx;->p([Ljava/lang/Object;)Lwyx;

    .line 5
    .line 6
    .line 7
    move-result-object p3

    .line 8
    invoke-static {p1, p2, p3}, Lppq;->d(Lqfq;Lqey;Ljava/util/List;)Lwyx;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    iput-object p1, p0, Lppq;->a:Lwyx;

    .line 13
    .line 14
    return-void
.end method

.method private static b(Ljava/util/List;)I
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 3
    .line 4
    .line 5
    move-result v1

    .line 6
    if-ge v0, v1, :cond_0

    .line 7
    .line 8
    invoke-interface {p0, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    check-cast v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 13
    .line 14
    iget-object v1, v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 15
    .line 16
    sget-object v2, Lqdz;->a:Lqdz;

    .line 17
    .line 18
    if-eq v1, v2, :cond_1

    .line 19
    .line 20
    add-int/lit8 v0, v0, 0x1

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/high16 v0, -0x80000000

    .line 24
    .line 25
    :cond_1
    return v0
.end method

.method private static c(Ljava/util/List;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;
    .locals 2

    .line 1
    invoke-static {p0}, Lppq;->b(Ljava/util/List;)I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/high16 v1, -0x80000000

    .line 6
    .line 7
    if-ne v0, v1, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-interface {p0, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 16
    .line 17
    :goto_0
    return-object p0
.end method

.method private static d(Lqfq;Lqey;Ljava/util/List;)Lwyx;
    .locals 5

    .line 1
    invoke-virtual {p0}, Lqfq;->ordinal()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_1

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-ne p0, v1, :cond_0

    .line 10
    .line 11
    invoke-static {p2}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    new-instance p0, Ljava/lang/AssertionError;

    .line 17
    .line 18
    invoke-direct {p0}, Ljava/lang/AssertionError;-><init>()V

    .line 19
    .line 20
    .line 21
    throw p0

    .line 22
    :cond_1
    invoke-static {p2}, Lppq;->c(Ljava/util/List;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    if-eqz p0, :cond_2

    .line 27
    .line 28
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    goto :goto_0

    .line 33
    :cond_2
    sget-object p0, Lxed;->a:Lwyx;

    .line 34
    .line 35
    :goto_0
    invoke-static {p0}, Lppq;->b(Ljava/util/List;)I

    .line 36
    .line 37
    .line 38
    move-result p2

    .line 39
    const/high16 v1, -0x80000000

    .line 40
    .line 41
    if-eq p2, v1, :cond_6

    .line 42
    .line 43
    invoke-virtual {p0, p2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v1

    .line 47
    check-cast v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 48
    .line 49
    new-instance v2, Lqea;

    .line 50
    .line 51
    invoke-direct {v2}, Lqea;-><init>()V

    .line 52
    .line 53
    .line 54
    invoke-virtual {v2}, Lqea;->m()V

    .line 55
    .line 56
    .line 57
    iget-object v3, v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 58
    .line 59
    iput-object v3, v2, Lqea;->a:Lqdz;

    .line 60
    .line 61
    iget-object v3, v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->d:Lwyx;

    .line 62
    .line 63
    invoke-virtual {v2, v3}, Lqea;->o(Ljava/util/List;)V

    .line 64
    .line 65
    .line 66
    iget-boolean v3, v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->e:Z

    .line 67
    .line 68
    iput-boolean v3, v2, Lqea;->d:Z

    .line 69
    .line 70
    iget-boolean v3, v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->f:Z

    .line 71
    .line 72
    iput-boolean v3, v2, Lqea;->e:Z

    .line 73
    .line 74
    iget-boolean v3, v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->h:Z

    .line 75
    .line 76
    iput-boolean v3, v2, Lqea;->g:Z

    .line 77
    .line 78
    iget-boolean v3, v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->i:Z

    .line 79
    .line 80
    iput-boolean v3, v2, Lqea;->h:Z

    .line 81
    .line 82
    iget-boolean v3, v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->j:Z

    .line 83
    .line 84
    iput-boolean v3, v2, Lqea;->i:Z

    .line 85
    .line 86
    iget v3, v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->g:I

    .line 87
    .line 88
    iput v3, v2, Lqea;->f:I

    .line 89
    .line 90
    iget-object v3, v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->n:Lwyx;

    .line 91
    .line 92
    invoke-virtual {v2, v3}, Lqea;->s(Ljava/util/List;)V

    .line 93
    .line 94
    .line 95
    iget-object v3, v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->o:[I

    .line 96
    .line 97
    array-length v4, v3

    .line 98
    invoke-static {v3, v4}, Ljava/util/Arrays;->copyOf([II)[I

    .line 99
    .line 100
    .line 101
    move-result-object v3

    .line 102
    invoke-virtual {v2, v3}, Lqea;->r([I)V

    .line 103
    .line 104
    .line 105
    iget v3, v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->k:I

    .line 106
    .line 107
    iput v3, v2, Lqea;->j:I

    .line 108
    .line 109
    iget v3, v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->l:I

    .line 110
    .line 111
    iput v3, v2, Lqea;->k:I

    .line 112
    .line 113
    iget-object v3, v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->m:Ljava/lang/String;

    .line 114
    .line 115
    iput-object v3, v2, Lqea;->l:Ljava/lang/String;

    .line 116
    .line 117
    iget-boolean v1, v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->p:Z

    .line 118
    .line 119
    iput-boolean v1, v2, Lqea;->n:Z

    .line 120
    .line 121
    new-array v0, v0, [Lqey;

    .line 122
    .line 123
    const/4 v1, 0x0

    .line 124
    aput-object p1, v0, v1

    .line 125
    .line 126
    invoke-virtual {v2, v0}, Lqea;->q([Lqey;)V

    .line 127
    .line 128
    .line 129
    iget-object p1, p1, Lqey;->e:Ljava/lang/Object;

    .line 130
    .line 131
    instance-of v0, p1, Ljava/lang/String;

    .line 132
    .line 133
    if-eqz v0, :cond_3

    .line 134
    .line 135
    check-cast p1, Ljava/lang/String;

    .line 136
    .line 137
    filled-new-array {p1}, [Ljava/lang/String;

    .line 138
    .line 139
    .line 140
    move-result-object p1

    .line 141
    invoke-virtual {v2, p1}, Lqea;->v([Ljava/lang/String;)V

    .line 142
    .line 143
    .line 144
    :cond_3
    invoke-virtual {v2}, Lqea;->b()Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 145
    .line 146
    .line 147
    move-result-object p1

    .line 148
    if-eqz p1, :cond_6

    .line 149
    .line 150
    invoke-virtual {p0}, Lwyx;->size()I

    .line 151
    .line 152
    .line 153
    move-result v0

    .line 154
    invoke-static {v0}, Lwyx;->f(I)Lwys;

    .line 155
    .line 156
    .line 157
    move-result-object v0

    .line 158
    :goto_1
    invoke-virtual {p0}, Lwyx;->size()I

    .line 159
    .line 160
    .line 161
    move-result v2

    .line 162
    if-ge v1, v2, :cond_5

    .line 163
    .line 164
    if-ne v1, p2, :cond_4

    .line 165
    .line 166
    move-object v2, p1

    .line 167
    goto :goto_2

    .line 168
    :cond_4
    invoke-virtual {p0, v1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 169
    .line 170
    .line 171
    move-result-object v2

    .line 172
    check-cast v2, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 173
    .line 174
    :goto_2
    invoke-virtual {v0, v2}, Lwys;->h(Ljava/lang/Object;)V

    .line 175
    .line 176
    .line 177
    add-int/lit8 v1, v1, 0x1

    .line 178
    .line 179
    goto :goto_1

    .line 180
    :cond_5
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 181
    .line 182
    .line 183
    move-result-object p0

    .line 184
    :cond_6
    return-object p0
.end method


# virtual methods
.method public final a()Ljava/lang/String;
    .locals 1

    .line 1
    iget-object p0, p0, Lppq;->a:Lwyx;

    .line 2
    .line 3
    invoke-static {p0}, Lppq;->c(Ljava/util/List;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    iget-object p0, p0, Lqey;->e:Ljava/lang/Object;

    .line 14
    .line 15
    instance-of v0, p0, Ljava/lang/String;

    .line 16
    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    check-cast p0, Ljava/lang/String;

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    const/4 p0, 0x0

    .line 23
    :goto_0
    return-object p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 1

    .line 1
    instance-of v0, p1, Lppq;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    check-cast p1, Lppq;

    .line 6
    .line 7
    if-ne p1, p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    iget-object p0, p0, Lppq;->a:Lwyx;

    .line 12
    .line 13
    iget-object p1, p1, Lppq;->a:Lwyx;

    .line 14
    .line 15
    invoke-static {p0, p1}, Lwcs;->ae(Ljava/util/List;Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    goto :goto_0

    .line 20
    :cond_1
    const/4 p0, 0x0

    .line 21
    :goto_0
    return p0
.end method

.method public final hashCode()I
    .locals 0

    .line 1
    iget-object p0, p0, Lppq;->a:Lwyx;

    .line 2
    .line 3
    invoke-virtual {p0}, Lwyx;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    invoke-static {p0}, Lwcs;->bI(Ljava/lang/Object;)Lwrj;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "actionDefs"

    .line 6
    .line 7
    iget-object p0, p0, Lppq;->a:Lwyx;

    .line 8
    .line 9
    invoke-virtual {v0, v1, p0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v0}, Lwrj;->toString()Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method
