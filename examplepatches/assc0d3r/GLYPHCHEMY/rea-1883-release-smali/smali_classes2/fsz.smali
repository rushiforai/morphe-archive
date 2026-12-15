.class public final synthetic Lfsz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;

.field public final synthetic e:Ljava/lang/Object;

.field public final synthetic f:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Landroid/view/View;Landroid/view/View;Landroid/view/View;Landroid/support/v7/widget/RecyclerView;Lqzm;Lqhw;I)V
    .locals 0

    .line 1
    iput p7, p0, Lfsz;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfsz;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lfsz;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lfsz;->c:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p4, p0, Lfsz;->d:Ljava/lang/Object;

    .line 13
    .line 14
    iput-object p5, p0, Lfsz;->e:Ljava/lang/Object;

    .line 15
    .line 16
    iput-object p6, p0, Lfsz;->f:Ljava/lang/Object;

    .line 17
    .line 18
    return-void
.end method

.method public synthetic constructor <init>(Landroid/view/View;Landroid/view/View;Landroid/view/View;Landroid/view/View;Landroid/content/Context;Lqhw;I)V
    .locals 0

    .line 19
    iput p7, p0, Lfsz;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfsz;->a:Ljava/lang/Object;

    iput-object p2, p0, Lfsz;->b:Ljava/lang/Object;

    iput-object p3, p0, Lfsz;->c:Ljava/lang/Object;

    iput-object p4, p0, Lfsz;->f:Ljava/lang/Object;

    iput-object p5, p0, Lfsz;->d:Ljava/lang/Object;

    iput-object p6, p0, Lfsz;->e:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lffh;Ljava/lang/Runnable;Landroid/view/View;[ZLjava/lang/Runnable;Lqxf;I)V
    .locals 0

    .line 20
    iput p7, p0, Lfsz;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfsz;->a:Ljava/lang/Object;

    iput-object p2, p0, Lfsz;->c:Ljava/lang/Object;

    iput-object p3, p0, Lfsz;->d:Ljava/lang/Object;

    iput-object p4, p0, Lfsz;->e:Ljava/lang/Object;

    iput-object p5, p0, Lfsz;->f:Ljava/lang/Object;

    iput-object p6, p0, Lfsz;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 6

    .line 1
    iget v0, p0, Lfsz;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    if-eq v0, v2, :cond_1

    .line 8
    .line 9
    iget-object v0, p0, Lfsz;->f:Ljava/lang/Object;

    .line 10
    .line 11
    iget-object v3, p0, Lfsz;->c:Ljava/lang/Object;

    .line 12
    .line 13
    iget-object v4, p0, Lfsz;->b:Ljava/lang/Object;

    .line 14
    .line 15
    iget-object v5, p0, Lfsz;->a:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast v5, Landroid/view/View;

    .line 18
    .line 19
    check-cast v4, Landroid/view/View;

    .line 20
    .line 21
    check-cast v3, Landroid/view/View;

    .line 22
    .line 23
    check-cast v0, Landroid/view/View;

    .line 24
    .line 25
    invoke-static {p1, v5, v4, v3, v0}, Lftc;->a(Landroid/view/View;Landroid/view/View;Landroid/view/View;Landroid/view/View;Landroid/view/View;)V

    .line 26
    .line 27
    .line 28
    iget-object p1, p0, Lfsz;->d:Ljava/lang/Object;

    .line 29
    .line 30
    check-cast p1, Landroid/content/Context;

    .line 31
    .line 32
    invoke-static {p1}, Lftd;->j(Landroid/content/Context;)Z

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    if-eqz v0, :cond_0

    .line 37
    .line 38
    invoke-static {p1}, Lftd;->h(Landroid/content/Context;)V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    const v0, 0x7f140966

    .line 47
    .line 48
    .line 49
    invoke-virtual {p1, v0, v2}, Lcgm;->q(IZ)V

    .line 50
    .line 51
    .line 52
    :goto_0
    iget-object p0, p0, Lfsz;->e:Ljava/lang/Object;

    .line 53
    .line 54
    sget-object p1, Lfty;->m:Lfty;

    .line 55
    .line 56
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    new-array v2, v2, [Ljava/lang/Object;

    .line 61
    .line 62
    aput-object v0, v2, v1

    .line 63
    .line 64
    invoke-interface {p0, p1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 65
    .line 66
    .line 67
    goto :goto_1

    .line 68
    :cond_1
    iget-object p1, p0, Lfsz;->a:Ljava/lang/Object;

    .line 69
    .line 70
    check-cast p1, Lffh;

    .line 71
    .line 72
    iget-object p1, p1, Lffh;->f:Lsgf;

    .line 73
    .line 74
    const-string v0, "signboard_download_dialog"

    .line 75
    .line 76
    invoke-virtual {p1, v0}, Lsgf;->c(Ljava/lang/String;)Lycb;

    .line 77
    .line 78
    .line 79
    iget-object p1, p0, Lfsz;->c:Ljava/lang/Object;

    .line 80
    .line 81
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 82
    .line 83
    .line 84
    iget-object v3, p0, Lfsz;->b:Ljava/lang/Object;

    .line 85
    .line 86
    iget-object v2, p0, Lfsz;->f:Ljava/lang/Object;

    .line 87
    .line 88
    iget-object p1, p0, Lfsz;->e:Ljava/lang/Object;

    .line 89
    .line 90
    iget-object p0, p0, Lfsz;->d:Ljava/lang/Object;

    .line 91
    .line 92
    new-instance v0, Lew;

    .line 93
    .line 94
    move-object v4, p0

    .line 95
    check-cast v4, Landroid/view/View;

    .line 96
    .line 97
    move-object v1, p1

    .line 98
    check-cast v1, [Z

    .line 99
    .line 100
    const/16 v5, 0xb

    .line 101
    .line 102
    invoke-direct/range {v0 .. v5}, Lew;-><init>([ZLjava/lang/Runnable;Lqxf;Landroid/view/View;I)V

    .line 103
    .line 104
    .line 105
    const-wide/16 p0, 0xc8

    .line 106
    .line 107
    invoke-virtual {v4, v0, p0, p1}, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 108
    .line 109
    .line 110
    goto :goto_1

    .line 111
    :cond_2
    iget-object v0, p0, Lfsz;->d:Ljava/lang/Object;

    .line 112
    .line 113
    iget-object v3, p0, Lfsz;->c:Ljava/lang/Object;

    .line 114
    .line 115
    iget-object v4, p0, Lfsz;->b:Ljava/lang/Object;

    .line 116
    .line 117
    iget-object v5, p0, Lfsz;->a:Ljava/lang/Object;

    .line 118
    .line 119
    check-cast v5, Landroid/view/View;

    .line 120
    .line 121
    check-cast v4, Landroid/view/View;

    .line 122
    .line 123
    check-cast v3, Landroid/view/View;

    .line 124
    .line 125
    check-cast v0, Landroid/support/v7/widget/RecyclerView;

    .line 126
    .line 127
    invoke-static {v5, v4, v3, v0}, Lfta;->a(Landroid/view/View;Landroid/view/View;Landroid/view/View;Landroid/support/v7/widget/RecyclerView;)V

    .line 128
    .line 129
    .line 130
    iget-object v0, p0, Lfsz;->e:Ljava/lang/Object;

    .line 131
    .line 132
    check-cast v0, Lcgm;

    .line 133
    .line 134
    const v3, 0x7f140910

    .line 135
    .line 136
    .line 137
    invoke-virtual {v0, v3, v2}, Lcgm;->q(IZ)V

    .line 138
    .line 139
    .line 140
    const v3, 0x7f14090f

    .line 141
    .line 142
    .line 143
    invoke-virtual {v0, v3, v2}, Lcgm;->q(IZ)V

    .line 144
    .line 145
    .line 146
    sget-object v0, Lfty;->l:Lfty;

    .line 147
    .line 148
    const/4 v3, 0x7

    .line 149
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 150
    .line 151
    .line 152
    move-result-object v3

    .line 153
    new-array v4, v2, [Ljava/lang/Object;

    .line 154
    .line 155
    aput-object v3, v4, v1

    .line 156
    .line 157
    iget-object p0, p0, Lfsz;->f:Ljava/lang/Object;

    .line 158
    .line 159
    invoke-interface {p0, v0, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 160
    .line 161
    .line 162
    sget-object v0, Lfty;->c:Lfty;

    .line 163
    .line 164
    const/4 v3, 0x6

    .line 165
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 166
    .line 167
    .line 168
    move-result-object v3

    .line 169
    new-array v2, v2, [Ljava/lang/Object;

    .line 170
    .line 171
    aput-object v3, v2, v1

    .line 172
    .line 173
    invoke-interface {p0, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 174
    .line 175
    .line 176
    invoke-static {p1}, Lftd;->g(Landroid/view/View;)V

    .line 177
    .line 178
    .line 179
    :goto_1
    return-void
.end method
