.class public final synthetic Lkbu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnLongClickListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljdj;Ljbw;I)V
    .locals 0

    .line 1
    iput p3, p0, Lkbu;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lkbu;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lkbu;->a:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Lkbv;Lmvd;I)V
    .locals 0

    .line 11
    iput p3, p0, Lkbu;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lkbu;->a:Ljava/lang/Object;

    iput-object p2, p0, Lkbu;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final onLongClick(Landroid/view/View;)Z
    .locals 10

    .line 1
    iget p1, p0, Lkbu;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-eqz p1, :cond_4

    .line 5
    .line 6
    iget-object p1, p0, Lkbu;->a:Ljava/lang/Object;

    .line 7
    .line 8
    const-string v1, "sticker"

    .line 9
    .line 10
    invoke-static {p1, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    iget-object p0, p0, Lkbu;->b:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p0, Ljdj;

    .line 16
    .line 17
    iget-object p0, p0, Ljdj;->s:Ljdn;

    .line 18
    .line 19
    instance-of v1, p1, Ljbu;

    .line 20
    .line 21
    if-nez v1, :cond_0

    .line 22
    .line 23
    check-cast p0, Ljdt;

    .line 24
    .line 25
    iget-object p0, p0, Ljdt;->h:Ladgf;

    .line 26
    .line 27
    sget-object p1, Ljcy;->a:Ljcy;

    .line 28
    .line 29
    invoke-static {p0, p1}, Lpjh;->Q(Ladgf;Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    goto :goto_2

    .line 33
    :cond_0
    move-object v1, p0

    .line 34
    check-cast v1, Ljdt;

    .line 35
    .line 36
    iget-object v2, v1, Ljdt;->i:Ladjd;

    .line 37
    .line 38
    :goto_0
    invoke-virtual {v2}, Ladjd;->c()Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    move-object v3, p0

    .line 43
    check-cast v3, Ljdf;

    .line 44
    .line 45
    iget-object v4, v3, Ljdf;->b:Ljde;

    .line 46
    .line 47
    invoke-virtual {v4}, Ljde;->ordinal()I

    .line 48
    .line 49
    .line 50
    move-result v4

    .line 51
    if-eqz v4, :cond_2

    .line 52
    .line 53
    if-ne v4, v0, :cond_1

    .line 54
    .line 55
    move-object v4, p1

    .line 56
    check-cast v4, Ljbu;

    .line 57
    .line 58
    invoke-static {v3, v4}, Ljdt;->b(Ljdf;Ljbu;)Ljdf;

    .line 59
    .line 60
    .line 61
    move-result-object v3

    .line 62
    goto :goto_1

    .line 63
    :cond_1
    new-instance p0, Lacti;

    .line 64
    .line 65
    invoke-direct {p0}, Lacti;-><init>()V

    .line 66
    .line 67
    .line 68
    throw p0

    .line 69
    :cond_2
    sget-object v5, Ljde;->b:Ljde;

    .line 70
    .line 71
    invoke-static {p1}, Lzws;->S(Ljava/lang/Object;)Ljava/util/Set;

    .line 72
    .line 73
    .line 74
    move-result-object v7

    .line 75
    const/4 v8, 0x0

    .line 76
    const/16 v9, 0x15

    .line 77
    .line 78
    const/4 v4, 0x0

    .line 79
    const/4 v6, 0x0

    .line 80
    invoke-static/range {v3 .. v9}, Ljdf;->b(Ljdf;ZLjde;Ljava/util/List;Ljava/util/Set;Ljava/util/Set;I)Ljdf;

    .line 81
    .line 82
    .line 83
    move-result-object v3

    .line 84
    :goto_1
    invoke-virtual {v2, p0, v3}, Ladjd;->f(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 85
    .line 86
    .line 87
    move-result p0

    .line 88
    if-eqz p0, :cond_3

    .line 89
    .line 90
    iget-object p0, v1, Ljdt;->e:Lqhw;

    .line 91
    .line 92
    sget-object p1, Lgyn;->D:Lgyn;

    .line 93
    .line 94
    sget-object v1, Lxqp;->a:Lxqp;

    .line 95
    .line 96
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 97
    .line 98
    .line 99
    move-result-object v1

    .line 100
    invoke-static {v1}, Lxlq;->g(Laawz;)Lwin;

    .line 101
    .line 102
    .line 103
    move-result-object v1

    .line 104
    invoke-virtual {v1}, Lwin;->g()V

    .line 105
    .line 106
    .line 107
    sget-object v2, Lxqo;->b:Lxqo;

    .line 108
    .line 109
    invoke-virtual {v1, v2}, Lwin;->e(Lxqo;)V

    .line 110
    .line 111
    .line 112
    sget-object v2, Lxqm;->A:Lxqm;

    .line 113
    .line 114
    invoke-virtual {v1, v2}, Lwin;->d(Lxqm;)V

    .line 115
    .line 116
    .line 117
    invoke-virtual {v1}, Lwin;->c()Lxqp;

    .line 118
    .line 119
    .line 120
    move-result-object v1

    .line 121
    new-array v2, v0, [Ljava/lang/Object;

    .line 122
    .line 123
    const/4 v3, 0x0

    .line 124
    aput-object v1, v2, v3

    .line 125
    .line 126
    invoke-interface {p0, p1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 127
    .line 128
    .line 129
    goto :goto_2

    .line 130
    :cond_3
    goto :goto_0

    .line 131
    :cond_4
    iget-object p1, p0, Lkbu;->b:Ljava/lang/Object;

    .line 132
    .line 133
    iget-object p0, p0, Lkbu;->a:Ljava/lang/Object;

    .line 134
    .line 135
    sget-object v1, Lqdz;->b:Lqdz;

    .line 136
    .line 137
    check-cast p0, Lkbv;

    .line 138
    .line 139
    check-cast p1, Lmvd;

    .line 140
    .line 141
    invoke-virtual {p0, p1, v1}, Lkbv;->o(Lmvd;Lqdz;)V

    .line 142
    .line 143
    .line 144
    :goto_2
    return v0
.end method
