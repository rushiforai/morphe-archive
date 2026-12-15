.class public final Llga;
.super Llfx;
.source "PG"

# interfaces
.implements Llgu;


# instance fields
.field private final n:Laayi;


# direct methods
.method public constructor <init>(Llgb;Laayi;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Llfx;-><init>(Llfw;)V

    .line 2
    .line 3
    .line 4
    iput-object p2, p0, Llga;->n:Laayi;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final bridge synthetic a()Llfx;
    .locals 6

    .line 1
    invoke-super {p0}, Llfx;->a()Llfx;

    .line 2
    .line 3
    .line 4
    invoke-static {}, Llhc;->a()Llhc;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    iget-object v0, v0, Llhc;->a:Ljava/lang/Object;

    .line 9
    .line 10
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    const/4 v2, 0x0

    .line 19
    if-eqz v1, :cond_1

    .line 20
    .line 21
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    check-cast v1, Lzww;

    .line 26
    .line 27
    iget-object v3, p0, Llfx;->a:Llfw;

    .line 28
    .line 29
    invoke-interface {v3}, Llgv;->d()Z

    .line 30
    .line 31
    .line 32
    move-result v3

    .line 33
    if-nez v3, :cond_0

    .line 34
    .line 35
    new-instance v3, Lnxt;

    .line 36
    .line 37
    const/16 v4, 0x9

    .line 38
    .line 39
    invoke-direct {v3, v1, p0, v4, v2}, Lnxt;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 40
    .line 41
    .line 42
    new-instance v4, Llwz;

    .line 43
    .line 44
    const/16 v5, 0xc

    .line 45
    .line 46
    invoke-direct {v4, v1, p0, v5, v2}, Llwz;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 47
    .line 48
    .line 49
    invoke-static {p0, v3, v4}, Lvet;->b(Llgu;Lwsj;Lwqz;)V

    .line 50
    .line 51
    .line 52
    new-instance v3, Lnxt;

    .line 53
    .line 54
    const/16 v4, 0xa

    .line 55
    .line 56
    invoke-direct {v3, v1, p0, v4, v2}, Lnxt;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 57
    .line 58
    .line 59
    iget-object v1, v1, Lzww;->a:Ljava/lang/Object;

    .line 60
    .line 61
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    new-instance v2, Lqfv;

    .line 65
    .line 66
    const/16 v4, 0xe

    .line 67
    .line 68
    invoke-direct {v2, v1, v4}, Lqfv;-><init>(Ljava/lang/Object;I)V

    .line 69
    .line 70
    .line 71
    invoke-static {p0, v3, v2}, Lvet;->b(Llgu;Lwsj;Lwqz;)V

    .line 72
    .line 73
    .line 74
    :cond_0
    goto :goto_0

    .line 75
    :cond_1
    sget-object v0, Llgb;->m:Ljava/util/List;

    .line 76
    .line 77
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 82
    .line 83
    .line 84
    move-result v1

    .line 85
    if-eqz v1, :cond_2

    .line 86
    .line 87
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    check-cast p0, Llfz;

    .line 92
    .line 93
    invoke-interface {p0}, Llfz;->a()Llga;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    if-eqz p0, :cond_3

    .line 98
    .line 99
    goto :goto_1

    .line 100
    :cond_2
    move-object v2, p0

    .line 101
    :cond_3
    return-object v2
.end method

.method public final b()Llgy;
    .locals 22

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Llga;->n:Laayi;

    .line 4
    .line 5
    invoke-interface {v1}, Laayi;->h()Laawg;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    iget-object v2, v0, Llga;->m:Laaxb;

    .line 10
    .line 11
    invoke-virtual {v2}, Laawz;->O()V

    .line 12
    .line 13
    .line 14
    iget-object v3, v2, Laaxb;->b:Laaxe;

    .line 15
    .line 16
    check-cast v3, Labpv;

    .line 17
    .line 18
    sget-object v4, Labpv;->a:Labpv;

    .line 19
    .line 20
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    iget v4, v3, Labpv;->b:I

    .line 24
    .line 25
    or-int/lit16 v4, v4, 0x800

    .line 26
    .line 27
    iput v4, v3, Labpv;->b:I

    .line 28
    .line 29
    iput-object v1, v3, Labpv;->f:Laawg;

    .line 30
    .line 31
    iget-object v1, v0, Llga;->a:Llfw;

    .line 32
    .line 33
    check-cast v1, Llgb;

    .line 34
    .line 35
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    check-cast v2, Labpv;

    .line 40
    .line 41
    iget-object v4, v1, Llgb;->h:Ljava/lang/String;

    .line 42
    .line 43
    iget-object v10, v1, Llgb;->e:Landroid/content/Context;

    .line 44
    .line 45
    iget-object v9, v1, Llgb;->i:Llha;

    .line 46
    .line 47
    new-instance v11, Llgy;

    .line 48
    .line 49
    new-instance v3, Llhp;

    .line 50
    .line 51
    invoke-static {v10}, Llfw;->a(Landroid/content/Context;)I

    .line 52
    .line 53
    .line 54
    move-result v5

    .line 55
    iget-object v6, v0, Llga;->h:Ljava/lang/String;

    .line 56
    .line 57
    iget-object v7, v0, Llga;->g:Ljava/lang/String;

    .line 58
    .line 59
    invoke-virtual {v0}, Llfx;->g()I

    .line 60
    .line 61
    .line 62
    move-result v8

    .line 63
    invoke-direct/range {v3 .. v9}, Llhp;-><init>(Ljava/lang/String;ILjava/lang/String;Ljava/lang/String;ILlha;)V

    .line 64
    .line 65
    .line 66
    sget-object v1, Labvo;->a:Labvo;

    .line 67
    .line 68
    iget-object v1, v1, Labvo;->b:Labvp;

    .line 69
    .line 70
    const/4 v1, 0x1

    .line 71
    invoke-static {v10}, Labvp;->a(Landroid/content/Context;)Z

    .line 72
    .line 73
    .line 74
    move-result v4

    .line 75
    const/4 v5, 0x0

    .line 76
    if-eq v1, v4, :cond_0

    .line 77
    .line 78
    move-object v13, v2

    .line 79
    goto :goto_0

    .line 80
    :cond_0
    move-object v13, v5

    .line 81
    :goto_0
    invoke-virtual {v2}, Laavp;->j()[B

    .line 82
    .line 83
    .line 84
    move-result-object v14

    .line 85
    iget-object v1, v0, Llga;->c:Ljava/util/ArrayList;

    .line 86
    .line 87
    if-eqz v1, :cond_1

    .line 88
    .line 89
    sget-object v4, Llfw;->b:[Ljava/lang/String;

    .line 90
    .line 91
    invoke-virtual {v1, v4}, Ljava/util/ArrayList;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    move-result-object v1

    .line 95
    check-cast v1, [Ljava/lang/String;

    .line 96
    .line 97
    move-object/from16 v16, v1

    .line 98
    .line 99
    goto :goto_1

    .line 100
    :cond_1
    move-object/from16 v16, v5

    .line 101
    .line 102
    :goto_1
    iget-object v1, v0, Llga;->d:Ljava/util/ArrayList;

    .line 103
    .line 104
    invoke-static {v1}, Llfw;->e(Ljava/util/ArrayList;)[I

    .line 105
    .line 106
    .line 107
    move-result-object v17

    .line 108
    iget-object v1, v0, Llga;->e:Ljava/util/ArrayList;

    .line 109
    .line 110
    if-eqz v1, :cond_2

    .line 111
    .line 112
    sget-object v4, Llfw;->a:[Lmel;

    .line 113
    .line 114
    invoke-virtual {v1, v4}, Ljava/util/ArrayList;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object v1

    .line 118
    check-cast v1, [Lmel;

    .line 119
    .line 120
    move-object/from16 v18, v1

    .line 121
    .line 122
    goto :goto_2

    .line 123
    :cond_2
    move-object/from16 v18, v5

    .line 124
    .line 125
    :goto_2
    iget-object v0, v0, Llga;->f:Ljava/util/Set;

    .line 126
    .line 127
    if-eqz v0, :cond_3

    .line 128
    .line 129
    sget-object v1, Llfw;->b:[Ljava/lang/String;

    .line 130
    .line 131
    invoke-interface {v0, v1}, Ljava/util/Set;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    move-result-object v0

    .line 135
    move-object v5, v0

    .line 136
    check-cast v5, [Ljava/lang/String;

    .line 137
    .line 138
    :cond_3
    move-object/from16 v19, v5

    .line 139
    .line 140
    iget v0, v2, Labpv;->e:I

    .line 141
    .line 142
    const/16 v21, 0x0

    .line 143
    .line 144
    const/4 v15, 0x0

    .line 145
    move/from16 v20, v0

    .line 146
    .line 147
    move-object v12, v3

    .line 148
    invoke-direct/range {v11 .. v21}, Llgy;-><init>(Llhp;Labpv;[B[I[Ljava/lang/String;[I[Lmel;[Ljava/lang/String;ILjava/lang/Long;)V

    .line 149
    .line 150
    .line 151
    return-object v11
.end method

.method public final c()Lmgt;
    .locals 2

    .line 1
    iget-boolean v0, p0, Llga;->b:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    iput-boolean v0, p0, Llga;->b:Z

    .line 7
    .line 8
    iget-object v0, p0, Llga;->a:Llfw;

    .line 9
    .line 10
    check-cast v0, Llgb;

    .line 11
    .line 12
    iget-object v0, v0, Llgb;->f:Llgc;

    .line 13
    .line 14
    iget-object v1, p0, Llfx;->a:Llfw;

    .line 15
    .line 16
    check-cast v1, Llgb;

    .line 17
    .line 18
    check-cast v0, Llhh;

    .line 19
    .line 20
    invoke-virtual {v0, p0}, Llhh;->b(Llfx;)Lmgt;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    return-object p0

    .line 25
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 26
    .line 27
    const-string v0, "do not reuse LogEventBuilder"

    .line 28
    .line 29
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    throw p0
.end method

.method public final bridge synthetic f(D)V
    .locals 2

    .line 1
    iget-object p0, p0, Llga;->m:Laaxb;

    .line 2
    .line 3
    invoke-virtual {p0}, Laawz;->O()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Laaxb;->b:Laaxe;

    .line 7
    .line 8
    check-cast p0, Labpv;

    .line 9
    .line 10
    sget-object v0, Labpv;->a:Labpv;

    .line 11
    .line 12
    iget v0, p0, Labpv;->b:I

    .line 13
    .line 14
    const/high16 v1, 0x4000000

    .line 15
    .line 16
    or-int/2addr v0, v1

    .line 17
    iput v0, p0, Labpv;->b:I

    .line 18
    .line 19
    iput-wide p1, p0, Labpv;->j:D

    .line 20
    .line 21
    return-void
.end method
