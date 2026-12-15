.class public final Lutu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final synthetic $cid:I

.field private final a:Labug;

.field private final b:Labug;

.field private final c:Labug;

.field private final d:Labug;

.field private final e:Labug;

.field private final f:Labug;

.field private final g:Labug;

.field private final h:Labug;

.field private final i:Labug;

.field private final j:Labug;

.field private final k:Labug;

.field private final l:Labug;


# direct methods
.method public constructor <init>(Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;I)V
    .locals 0

    .line 1
    iput p13, p0, Lutu;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lutu;->a:Labug;

    .line 7
    .line 8
    iput-object p2, p0, Lutu;->b:Labug;

    .line 9
    .line 10
    iput-object p3, p0, Lutu;->c:Labug;

    .line 11
    .line 12
    iput-object p4, p0, Lutu;->d:Labug;

    .line 13
    .line 14
    iput-object p5, p0, Lutu;->e:Labug;

    .line 15
    .line 16
    iput-object p6, p0, Lutu;->f:Labug;

    .line 17
    .line 18
    iput-object p7, p0, Lutu;->g:Labug;

    .line 19
    .line 20
    iput-object p8, p0, Lutu;->h:Labug;

    .line 21
    .line 22
    iput-object p9, p0, Lutu;->i:Labug;

    .line 23
    .line 24
    iput-object p10, p0, Lutu;->j:Labug;

    .line 25
    .line 26
    iput-object p11, p0, Lutu;->k:Labug;

    .line 27
    .line 28
    iput-object p12, p0, Lutu;->l:Labug;

    .line 29
    .line 30
    return-void
.end method

.method public constructor <init>(Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;I[B)V
    .locals 0

    .line 31
    iput p13, p0, Lutu;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lutu;->h:Labug;

    iput-object p2, p0, Lutu;->i:Labug;

    iput-object p3, p0, Lutu;->e:Labug;

    iput-object p4, p0, Lutu;->b:Labug;

    iput-object p5, p0, Lutu;->k:Labug;

    iput-object p6, p0, Lutu;->c:Labug;

    iput-object p7, p0, Lutu;->g:Labug;

    iput-object p8, p0, Lutu;->f:Labug;

    iput-object p9, p0, Lutu;->l:Labug;

    iput-object p10, p0, Lutu;->d:Labug;

    iput-object p11, p0, Lutu;->a:Labug;

    iput-object p12, p0, Lutu;->j:Labug;

    return-void
.end method


# virtual methods
.method public final synthetic get()Ljava/lang/Object;
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lutu;->$cid:I

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    iget-object v1, v0, Lutu;->h:Labug;

    .line 8
    .line 9
    check-cast v1, Luch;

    .line 10
    .line 11
    invoke-virtual {v1}, Luch;->a()Landroid/content/Context;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    iget-object v2, v0, Lutu;->i:Labug;

    .line 16
    .line 17
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    check-cast v2, Lvkh;

    .line 22
    .line 23
    iget-object v3, v0, Lutu;->e:Labug;

    .line 24
    .line 25
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    check-cast v3, Ltip;

    .line 30
    .line 31
    iget-object v4, v0, Lutu;->b:Labug;

    .line 32
    .line 33
    check-cast v4, Ltjj;

    .line 34
    .line 35
    invoke-virtual {v4}, Ltjj;->a()Lvon;

    .line 36
    .line 37
    .line 38
    move-result-object v4

    .line 39
    iget-object v5, v0, Lutu;->k:Labug;

    .line 40
    .line 41
    invoke-interface {v5}, Labug;->get()Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v5

    .line 45
    check-cast v5, Ltiz;

    .line 46
    .line 47
    iget-object v6, v0, Lutu;->c:Labug;

    .line 48
    .line 49
    check-cast v6, Labty;

    .line 50
    .line 51
    iget-object v6, v6, Labty;->a:Ljava/util/Map;

    .line 52
    .line 53
    iget-object v7, v0, Lutu;->g:Labug;

    .line 54
    .line 55
    invoke-interface {v7}, Labug;->get()Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v7

    .line 59
    check-cast v7, Lwcx;

    .line 60
    .line 61
    iget-object v8, v0, Lutu;->f:Labug;

    .line 62
    .line 63
    check-cast v8, Labue;

    .line 64
    .line 65
    invoke-virtual {v8}, Labue;->a()Ljava/util/Map;

    .line 66
    .line 67
    .line 68
    move-result-object v8

    .line 69
    iget-object v9, v0, Lutu;->l:Labug;

    .line 70
    .line 71
    iget-object v10, v0, Lutu;->d:Labug;

    .line 72
    .line 73
    invoke-static {v9}, Labua;->a(Labug;)Labso;

    .line 74
    .line 75
    .line 76
    move-result-object v9

    .line 77
    invoke-interface {v10}, Labug;->get()Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object v10

    .line 81
    check-cast v10, Ltea;

    .line 82
    .line 83
    iget-object v11, v0, Lutu;->a:Labug;

    .line 84
    .line 85
    check-cast v11, Leue;

    .line 86
    .line 87
    invoke-virtual {v11}, Leue;->a()Lj$/util/Optional;

    .line 88
    .line 89
    .line 90
    move-result-object v11

    .line 91
    iget-object v0, v0, Lutu;->j:Labug;

    .line 92
    .line 93
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object v0

    .line 97
    move-object v12, v0

    .line 98
    check-cast v12, Ltey;

    .line 99
    .line 100
    invoke-static {}, Lnqj;->a()Lycf;

    .line 101
    .line 102
    .line 103
    move-result-object v13

    .line 104
    invoke-static {}, Lnqj;->c()Lycf;

    .line 105
    .line 106
    .line 107
    move-result-object v14

    .line 108
    invoke-static {}, Lppx;->a()Lqhw;

    .line 109
    .line 110
    .line 111
    move-result-object v15

    .line 112
    new-instance v0, Ltil;

    .line 113
    .line 114
    invoke-direct/range {v0 .. v15}, Ltil;-><init>(Landroid/content/Context;Lvkh;Ltip;Lvon;Ltiz;Ljava/util/Map;Lwcx;Ljava/util/Map;Labso;Ltea;Lj$/util/Optional;Ltey;Lyce;Lycf;Lqhw;)V

    .line 115
    .line 116
    .line 117
    goto :goto_0

    .line 118
    :cond_0
    iget-object v1, v0, Lutu;->a:Labug;

    .line 119
    .line 120
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object v1

    .line 124
    check-cast v1, Lutk;

    .line 125
    .line 126
    iget-object v2, v0, Lutu;->b:Labug;

    .line 127
    .line 128
    check-cast v2, Labuc;

    .line 129
    .line 130
    iget-object v2, v2, Labuc;->a:Ljava/lang/Object;

    .line 131
    .line 132
    check-cast v2, Lwrk;

    .line 133
    .line 134
    iget-object v3, v0, Lutu;->c:Labug;

    .line 135
    .line 136
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 137
    .line 138
    .line 139
    move-result-object v3

    .line 140
    check-cast v3, Lmph;

    .line 141
    .line 142
    iget-object v12, v0, Lutu;->l:Labug;

    .line 143
    .line 144
    iget-object v11, v0, Lutu;->k:Labug;

    .line 145
    .line 146
    iget-object v10, v0, Lutu;->j:Labug;

    .line 147
    .line 148
    iget-object v9, v0, Lutu;->i:Labug;

    .line 149
    .line 150
    iget-object v8, v0, Lutu;->h:Labug;

    .line 151
    .line 152
    iget-object v7, v0, Lutu;->g:Labug;

    .line 153
    .line 154
    iget-object v6, v0, Lutu;->f:Labug;

    .line 155
    .line 156
    iget-object v5, v0, Lutu;->e:Labug;

    .line 157
    .line 158
    iget-object v4, v0, Lutu;->d:Labug;

    .line 159
    .line 160
    new-instance v0, Lutt;

    .line 161
    .line 162
    invoke-direct/range {v0 .. v12}, Lutt;-><init>(Lutk;Lwrk;Lmph;Lactd;Lactd;Lactd;Lactd;Lactd;Lactd;Lactd;Lactd;Lactd;)V

    .line 163
    .line 164
    .line 165
    :goto_0
    return-object v0
.end method
