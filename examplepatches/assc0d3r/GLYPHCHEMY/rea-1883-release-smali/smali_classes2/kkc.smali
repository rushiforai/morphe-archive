.class public final synthetic Lkkc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field public final synthetic a:Ljava/util/List;

.field public final synthetic b:I

.field public final synthetic c:Ljava/util/Set;

.field public final synthetic d:Ljava/util/Set;

.field public final synthetic e:Ljava/util/List;

.field public final synthetic f:Ljava/util/List;

.field public final synthetic g:Ljava/util/function/Function;

.field public final synthetic h:Ljava/util/concurrent/Executor;

.field public final synthetic i:Lnrb;


# direct methods
.method public synthetic constructor <init>(Ljava/util/List;ILjava/util/Set;Ljava/util/Set;Ljava/util/List;Ljava/util/List;Lnrb;Ljava/util/function/Function;Ljava/util/concurrent/Executor;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkkc;->a:Ljava/util/List;

    .line 5
    .line 6
    iput p2, p0, Lkkc;->b:I

    .line 7
    .line 8
    iput-object p3, p0, Lkkc;->c:Ljava/util/Set;

    .line 9
    .line 10
    iput-object p4, p0, Lkkc;->d:Ljava/util/Set;

    .line 11
    .line 12
    iput-object p5, p0, Lkkc;->e:Ljava/util/List;

    .line 13
    .line 14
    iput-object p6, p0, Lkkc;->f:Ljava/util/List;

    .line 15
    .line 16
    iput-object p7, p0, Lkkc;->i:Lnrb;

    .line 17
    .line 18
    iput-object p8, p0, Lkkc;->g:Ljava/util/function/Function;

    .line 19
    .line 20
    iput-object p9, p0, Lkkc;->h:Ljava/util/concurrent/Executor;

    .line 21
    .line 22
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 14

    .line 1
    check-cast p1, Lkkh;

    .line 2
    .line 3
    iget-object v0, p1, Lkkh;->b:Lovw;

    .line 4
    .line 5
    sget-object v1, Lkkj;->a:Lxhg;

    .line 6
    .line 7
    iget-object v5, p0, Lkkc;->c:Ljava/util/Set;

    .line 8
    .line 9
    iget v1, p0, Lkkc;->b:I

    .line 10
    .line 11
    sget-object v2, Lovw;->o:Lovw;

    .line 12
    .line 13
    iget-object v3, p0, Lkkc;->a:Ljava/util/List;

    .line 14
    .line 15
    iget-object v6, p0, Lkkc;->d:Ljava/util/Set;

    .line 16
    .line 17
    const-string v4, "auditBatchesAsync"

    .line 18
    .line 19
    const-string v7, "com/google/android/apps/inputmethod/libs/trainingcache/resulthandler/UserDictionaryTypoLcResultHandler"

    .line 20
    .line 21
    const-string v8, "UserDictionaryTypoLcResultHandler.java"

    .line 22
    .line 23
    if-ne v0, v2, :cond_0

    .line 24
    .line 25
    sget-object p0, Lkkj;->a:Lxhg;

    .line 26
    .line 27
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    check-cast p0, Lxhd;

    .line 32
    .line 33
    const/16 p1, 0x38f

    .line 34
    .line 35
    invoke-interface {p0, v7, v4, p1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    check-cast p0, Lxhd;

    .line 40
    .line 41
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 42
    .line 43
    .line 44
    move-result p1

    .line 45
    sub-int/2addr p1, v1

    .line 46
    add-int/lit8 p1, p1, -0x1

    .line 47
    .line 48
    const-string v0, "[UserDictionaryTypoLc] AICore is busy. Abandoning the remaining %d audit batch(es)."

    .line 49
    .line 50
    invoke-interface {p0, v0, p1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 51
    .line 52
    .line 53
    new-instance p0, Lkkg;

    .line 54
    .line 55
    invoke-static {v5}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    invoke-static {v6}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    invoke-direct {p0, p1, v0}, Lkkg;-><init>(Lwyx;Lwyx;)V

    .line 64
    .line 65
    .line 66
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    goto :goto_2

    .line 71
    :cond_0
    iget-object p1, p1, Lkkh;->a:Lwyx;

    .line 72
    .line 73
    const/4 v0, 0x1

    .line 74
    if-eqz p1, :cond_4

    .line 75
    .line 76
    new-instance v2, Ljava/util/ArrayList;

    .line 77
    .line 78
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 79
    .line 80
    .line 81
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 82
    .line 83
    .line 84
    move-result v9

    .line 85
    const/4 v10, 0x0

    .line 86
    move v11, v10

    .line 87
    :goto_0
    if-ge v11, v9, :cond_2

    .line 88
    .line 89
    invoke-interface {p1, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object v12

    .line 93
    check-cast v12, Liuy;

    .line 94
    .line 95
    iget-object v12, v12, Liuy;->a:Ljava/lang/String;

    .line 96
    .line 97
    invoke-static {v12}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 98
    .line 99
    .line 100
    move-result v13

    .line 101
    if-nez v13, :cond_1

    .line 102
    .line 103
    invoke-static {v12}, Laawg;->u(Ljava/lang/String;)Laawg;

    .line 104
    .line 105
    .line 106
    move-result-object v12

    .line 107
    invoke-interface {v2, v12}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 108
    .line 109
    .line 110
    :cond_1
    add-int/lit8 v11, v11, 0x1

    .line 111
    .line 112
    goto :goto_0

    .line 113
    :cond_2
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    .line 114
    .line 115
    .line 116
    move-result p1

    .line 117
    if-eqz p1, :cond_3

    .line 118
    .line 119
    invoke-static {}, Lqht;->b()Lqhw;

    .line 120
    .line 121
    .line 122
    move-result-object p1

    .line 123
    sget-object v2, Lsbl;->M:Lsbl;

    .line 124
    .line 125
    sget-object v9, Lovw;->b:Lovw;

    .line 126
    .line 127
    iget v9, v9, Lovw;->C:I

    .line 128
    .line 129
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 130
    .line 131
    .line 132
    move-result-object v9

    .line 133
    new-array v11, v0, [Ljava/lang/Object;

    .line 134
    .line 135
    aput-object v9, v11, v10

    .line 136
    .line 137
    invoke-interface {p1, v2, v11}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 138
    .line 139
    .line 140
    sget-object p1, Lkkj;->a:Lxhg;

    .line 141
    .line 142
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 143
    .line 144
    .line 145
    move-result-object p1

    .line 146
    check-cast p1, Lxhd;

    .line 147
    .line 148
    const/16 v2, 0x3a3

    .line 149
    .line 150
    invoke-interface {p1, v7, v4, v2, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 151
    .line 152
    .line 153
    move-result-object p1

    .line 154
    check-cast p1, Lxhd;

    .line 155
    .line 156
    const-string v2, "[UserDictionaryTypoLc] Empty response auditing batch %d with AICore."

    .line 157
    .line 158
    invoke-interface {p1, v2, v1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 159
    .line 160
    .line 161
    goto :goto_1

    .line 162
    :cond_3
    iget-object p1, p0, Lkkc;->f:Ljava/util/List;

    .line 163
    .line 164
    iget-object v4, p0, Lkkc;->e:Ljava/util/List;

    .line 165
    .line 166
    invoke-static {v2, v4}, Lkkj;->c(Ljava/util/List;Ljava/util/List;)Lwyx;

    .line 167
    .line 168
    .line 169
    move-result-object v2

    .line 170
    invoke-interface {v5, v2}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 171
    .line 172
    .line 173
    invoke-interface {v6, p1}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 174
    .line 175
    .line 176
    :cond_4
    :goto_1
    iget-object v7, p0, Lkkc;->h:Ljava/util/concurrent/Executor;

    .line 177
    .line 178
    iget-object v2, p0, Lkkc;->g:Ljava/util/function/Function;

    .line 179
    .line 180
    iget-object p0, p0, Lkkc;->i:Lnrb;

    .line 181
    .line 182
    add-int/lit8 v4, v1, 0x1

    .line 183
    .line 184
    move-object v1, p0

    .line 185
    invoke-static/range {v1 .. v7}, Lkkj;->e(Lnrb;Ljava/util/function/Function;Ljava/util/List;ILjava/util/Set;Ljava/util/Set;Ljava/util/concurrent/Executor;)Lycb;

    .line 186
    .line 187
    .line 188
    move-result-object p0

    .line 189
    :goto_2
    return-object p0
.end method
