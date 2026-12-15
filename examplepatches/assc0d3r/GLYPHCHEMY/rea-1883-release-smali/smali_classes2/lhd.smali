.class public final Llhd;
.super Llfx;
.source "PG"


# direct methods
.method public constructor <init>(Llfw;Laawg;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Llfx;-><init>(Llfw;)V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Llhd;->m:Laaxb;

    .line 5
    .line 6
    invoke-virtual {p0}, Laawz;->O()V

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Laaxb;->b:Laaxe;

    .line 10
    .line 11
    check-cast p0, Labpv;

    .line 12
    .line 13
    sget-object p1, Labpv;->a:Labpv;

    .line 14
    .line 15
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    iget p1, p0, Labpv;->b:I

    .line 19
    .line 20
    or-int/lit16 p1, p1, 0x800

    .line 21
    .line 22
    iput p1, p0, Labpv;->b:I

    .line 23
    .line 24
    iput-object p2, p0, Labpv;->f:Laawg;

    .line 25
    .line 26
    return-void
.end method


# virtual methods
.method public final b()Llgy;
    .locals 12

    .line 1
    iget-object v0, p0, Llhd;->m:Laaxb;

    .line 2
    .line 3
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Labpv;

    .line 8
    .line 9
    new-instance v1, Llgy;

    .line 10
    .line 11
    new-instance v2, Llhp;

    .line 12
    .line 13
    iget-object v3, p0, Llhd;->a:Llfw;

    .line 14
    .line 15
    iget-object v9, v3, Llfw;->e:Landroid/content/Context;

    .line 16
    .line 17
    move-object v4, v3

    .line 18
    iget-object v3, v4, Llfw;->h:Ljava/lang/String;

    .line 19
    .line 20
    move-object v5, v4

    .line 21
    invoke-static {v9}, Llfw;->a(Landroid/content/Context;)I

    .line 22
    .line 23
    .line 24
    move-result v4

    .line 25
    move-object v6, v5

    .line 26
    iget-object v5, p0, Llhd;->h:Ljava/lang/String;

    .line 27
    .line 28
    move-object v7, v6

    .line 29
    iget-object v6, p0, Llhd;->g:Ljava/lang/String;

    .line 30
    .line 31
    move-object v8, v7

    .line 32
    invoke-virtual {p0}, Llfx;->g()I

    .line 33
    .line 34
    .line 35
    move-result v7

    .line 36
    iget-object v8, v8, Llfw;->i:Llha;

    .line 37
    .line 38
    invoke-direct/range {v2 .. v8}, Llhp;-><init>(Ljava/lang/String;ILjava/lang/String;Ljava/lang/String;ILlha;)V

    .line 39
    .line 40
    .line 41
    sget-object v3, Labvo;->a:Labvo;

    .line 42
    .line 43
    iget-object v3, v3, Labvo;->b:Labvp;

    .line 44
    .line 45
    const/4 v3, 0x1

    .line 46
    invoke-static {v9}, Labvp;->a(Landroid/content/Context;)Z

    .line 47
    .line 48
    .line 49
    move-result v4

    .line 50
    const/4 v5, 0x0

    .line 51
    if-eq v3, v4, :cond_0

    .line 52
    .line 53
    move-object v3, v0

    .line 54
    goto :goto_0

    .line 55
    :cond_0
    move-object v3, v5

    .line 56
    :goto_0
    invoke-virtual {v0}, Laavp;->j()[B

    .line 57
    .line 58
    .line 59
    move-result-object v4

    .line 60
    move-object v6, v5

    .line 61
    invoke-static {v6}, Llfw;->e(Ljava/util/ArrayList;)[I

    .line 62
    .line 63
    .line 64
    move-result-object v5

    .line 65
    iget-object v7, p0, Llhd;->c:Ljava/util/ArrayList;

    .line 66
    .line 67
    if-eqz v7, :cond_1

    .line 68
    .line 69
    sget-object v8, Llfw;->b:[Ljava/lang/String;

    .line 70
    .line 71
    invoke-virtual {v7, v8}, Ljava/util/ArrayList;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object v7

    .line 75
    check-cast v7, [Ljava/lang/String;

    .line 76
    .line 77
    goto :goto_1

    .line 78
    :cond_1
    move-object v7, v6

    .line 79
    :goto_1
    iget-object v8, p0, Llhd;->d:Ljava/util/ArrayList;

    .line 80
    .line 81
    invoke-static {v8}, Llfw;->e(Ljava/util/ArrayList;)[I

    .line 82
    .line 83
    .line 84
    move-result-object v8

    .line 85
    iget-object v9, p0, Llhd;->e:Ljava/util/ArrayList;

    .line 86
    .line 87
    if-eqz v9, :cond_2

    .line 88
    .line 89
    sget-object v10, Llfw;->a:[Lmel;

    .line 90
    .line 91
    invoke-virtual {v9, v10}, Ljava/util/ArrayList;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    move-result-object v9

    .line 95
    check-cast v9, [Lmel;

    .line 96
    .line 97
    goto :goto_2

    .line 98
    :cond_2
    move-object v9, v6

    .line 99
    :goto_2
    iget-object p0, p0, Llhd;->f:Ljava/util/Set;

    .line 100
    .line 101
    if-eqz p0, :cond_3

    .line 102
    .line 103
    sget-object v6, Llfw;->b:[Ljava/lang/String;

    .line 104
    .line 105
    invoke-interface {p0, v6}, Ljava/util/Set;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 106
    .line 107
    .line 108
    move-result-object p0

    .line 109
    check-cast p0, [Ljava/lang/String;

    .line 110
    .line 111
    goto :goto_3

    .line 112
    :cond_3
    move-object p0, v6

    .line 113
    :goto_3
    iget v10, v0, Labpv;->e:I

    .line 114
    .line 115
    const/4 v11, 0x0

    .line 116
    move-object v6, v7

    .line 117
    move-object v7, v8

    .line 118
    move-object v8, v9

    .line 119
    move-object v9, p0

    .line 120
    invoke-direct/range {v1 .. v11}, Llgy;-><init>(Llhp;Labpv;[B[I[Ljava/lang/String;[I[Lmel;[Ljava/lang/String;ILjava/lang/Long;)V

    .line 121
    .line 122
    .line 123
    return-object v1
.end method

.method public final c()Lmgt;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final bridge synthetic f(D)V
    .locals 0

    .line 1
    return-void
.end method
