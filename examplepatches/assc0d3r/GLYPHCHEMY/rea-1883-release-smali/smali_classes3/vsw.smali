.class public final synthetic Lvsw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lifo;Lskw;ILifv;I)V
    .locals 0

    .line 1
    iput p5, p0, Lvsw;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lvsw;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lvsw;->c:Ljava/lang/Object;

    .line 9
    .line 10
    iput p3, p0, Lvsw;->a:I

    .line 11
    .line 12
    iput-object p4, p0, Lvsw;->d:Ljava/lang/Object;

    .line 13
    .line 14
    return-void
.end method

.method public synthetic constructor <init>(Lvta;[Landroid/view/View;Ljava/util/List;II)V
    .locals 0

    .line 15
    iput p5, p0, Lvsw;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lvsw;->b:Ljava/lang/Object;

    iput-object p2, p0, Lvsw;->c:Ljava/lang/Object;

    iput-object p3, p0, Lvsw;->d:Ljava/lang/Object;

    iput p4, p0, Lvsw;->a:I

    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 6

    .line 1
    iget v0, p0, Lvsw;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    iget p1, p0, Lvsw;->a:I

    .line 6
    .line 7
    iget-object v0, p0, Lvsw;->b:Ljava/lang/Object;

    .line 8
    .line 9
    move-object v1, v0

    .line 10
    check-cast v1, Lifo;

    .line 11
    .line 12
    iput p1, v1, Lifo;->f:I

    .line 13
    .line 14
    invoke-virtual {v1}, Lifo;->t()V

    .line 15
    .line 16
    .line 17
    iget-object p1, v1, Lifo;->c:Lqzm;

    .line 18
    .line 19
    const-string v2, "pref_key_language_promo_selected"

    .line 20
    .line 21
    const/4 v3, 0x1

    .line 22
    invoke-virtual {p1, v2, v3}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 23
    .line 24
    .line 25
    iget-object p0, p0, Lvsw;->d:Ljava/lang/Object;

    .line 26
    .line 27
    check-cast p0, Lifv;

    .line 28
    .line 29
    iget-object p1, p0, Lifv;->b:Ljava/lang/String;

    .line 30
    .line 31
    invoke-static {p1}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    iget-object p0, p0, Lifv;->c:Laaxu;

    .line 36
    .line 37
    new-instance v2, Ljava/util/ArrayList;

    .line 38
    .line 39
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 40
    .line 41
    .line 42
    invoke-interface {p0}, Ljava/util/List;->isEmpty()Z

    .line 43
    .line 44
    .line 45
    move-result v3

    .line 46
    if-eqz v3, :cond_0

    .line 47
    .line 48
    iget-object v3, v1, Lifo;->b:Lphq;

    .line 49
    .line 50
    invoke-interface {v3, p1}, Lphq;->f(Lskw;)Lycb;

    .line 51
    .line 52
    .line 53
    move-result-object v3

    .line 54
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    goto :goto_1

    .line 58
    :cond_0
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 59
    .line 60
    .line 61
    move-result-object v3

    .line 62
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 63
    .line 64
    .line 65
    move-result v4

    .line 66
    if-eqz v4, :cond_1

    .line 67
    .line 68
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v4

    .line 72
    check-cast v4, Ljava/lang/String;

    .line 73
    .line 74
    iget-object v5, v1, Lifo;->b:Lphq;

    .line 75
    .line 76
    invoke-interface {v5, p1, v4}, Lphq;->h(Lskw;Ljava/lang/String;)Lycb;

    .line 77
    .line 78
    .line 79
    move-result-object v4

    .line 80
    invoke-interface {v2, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 81
    .line 82
    .line 83
    goto :goto_0

    .line 84
    :cond_1
    :goto_1
    invoke-virtual {v1, v2}, Lifo;->e(Ljava/util/List;)Lycb;

    .line 85
    .line 86
    .line 87
    move-result-object v2

    .line 88
    invoke-static {v2}, Lorm;->i(Lycb;)Lorm;

    .line 89
    .line 90
    .line 91
    move-result-object v2

    .line 92
    new-instance v3, Lfnx;

    .line 93
    .line 94
    const/4 v4, 0x7

    .line 95
    invoke-direct {v3, v0, p0, p1, v4}, Lfnx;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 96
    .line 97
    .line 98
    sget-object p0, Lnqi;->b:Lnqi;

    .line 99
    .line 100
    invoke-virtual {v2, v3, p0}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 101
    .line 102
    .line 103
    move-result-object p0

    .line 104
    new-instance p1, Lfli;

    .line 105
    .line 106
    const/16 v0, 0x8

    .line 107
    .line 108
    invoke-direct {p1, v1, v0}, Lfli;-><init>(Lifo;I)V

    .line 109
    .line 110
    .line 111
    sget-object v0, Lyav;->a:Lyav;

    .line 112
    .line 113
    invoke-virtual {p0, p1, v0}, Lorm;->F(Lybn;Ljava/util/concurrent/Executor;)V

    .line 114
    .line 115
    .line 116
    goto :goto_3

    .line 117
    :cond_2
    const/4 v0, 0x0

    .line 118
    move v1, v0

    .line 119
    :goto_2
    iget-object v2, p0, Lvsw;->c:Ljava/lang/Object;

    .line 120
    .line 121
    check-cast v2, [Landroid/view/View;

    .line 122
    .line 123
    array-length v3, v2

    .line 124
    if-ge v1, v3, :cond_3

    .line 125
    .line 126
    aget-object v2, v2, v1

    .line 127
    .line 128
    const/4 v3, 0x0

    .line 129
    invoke-virtual {v2, v3}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 130
    .line 131
    .line 132
    invoke-virtual {v2, v0}, Landroid/view/View;->setClickable(Z)V

    .line 133
    .line 134
    .line 135
    add-int/lit8 v1, v1, 0x1

    .line 136
    .line 137
    goto :goto_2

    .line 138
    :cond_3
    iget v0, p0, Lvsw;->a:I

    .line 139
    .line 140
    iget-object v1, p0, Lvsw;->d:Ljava/lang/Object;

    .line 141
    .line 142
    iget-object p0, p0, Lvsw;->b:Ljava/lang/Object;

    .line 143
    .line 144
    new-instance v2, Lpfn;

    .line 145
    .line 146
    const/16 v3, 0xa

    .line 147
    .line 148
    invoke-direct {v2, p0, v1, v0, v3}, Lpfn;-><init>(Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 149
    .line 150
    .line 151
    const-wide/16 v0, 0xc8

    .line 152
    .line 153
    invoke-virtual {p1, v2, v0, v1}, Landroid/view/View;->postOnAnimationDelayed(Ljava/lang/Runnable;J)V

    .line 154
    .line 155
    .line 156
    :goto_3
    return-void
.end method
