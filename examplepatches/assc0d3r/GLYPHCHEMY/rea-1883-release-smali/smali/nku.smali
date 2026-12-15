.class public final Lnku;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lnmh;

.field public final b:Lnmg;

.field public final c:Lnmd;

.field public final d:Lnkg;

.field public e:Lmsa;

.field public f:Lpho;

.field public g:Lqpd;

.field private final h:Lmvh;

.field private final i:Lmvh;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 12

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lnmh;

    .line 5
    .line 6
    invoke-direct {v0, p1}, Lnmh;-><init>(Landroid/content/Context;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lnku;->a:Lnmh;

    .line 10
    .line 11
    new-instance v0, Lnmg;

    .line 12
    .line 13
    invoke-direct {v0, p1}, Lnmg;-><init>(Landroid/content/Context;)V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lnku;->b:Lnmg;

    .line 17
    .line 18
    new-instance v0, Lnmd;

    .line 19
    .line 20
    invoke-direct {v0, p1}, Lnmd;-><init>(Landroid/content/Context;)V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lnku;->c:Lnmd;

    .line 24
    .line 25
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 26
    .line 27
    const/16 v1, 0x22

    .line 28
    .line 29
    const v2, 0x7f0b2a6b

    .line 30
    .line 31
    .line 32
    const/16 v3, -0x275b

    .line 33
    .line 34
    const-string v4, "disabled"

    .line 35
    .line 36
    const/4 v5, 0x4

    .line 37
    const/4 v6, 0x2

    .line 38
    const/4 v7, 0x0

    .line 39
    if-lt v0, v1, :cond_0

    .line 40
    .line 41
    const v0, 0x7f1404dd

    .line 42
    .line 43
    .line 44
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    new-instance v1, Lmvh;

    .line 49
    .line 50
    new-instance v8, Llhc;

    .line 51
    .line 52
    invoke-direct {v8, v7}, Llhc;-><init>([B)V

    .line 53
    .line 54
    .line 55
    invoke-static {v0}, Lnku;->d(Ljava/lang/String;)Lmuy;

    .line 56
    .line 57
    .line 58
    move-result-object v9

    .line 59
    new-instance v10, Lnbe;

    .line 60
    .line 61
    const/4 v11, 0x5

    .line 62
    invoke-direct {v10, p1, v11}, Lnbe;-><init>(Ljava/lang/Object;I)V

    .line 63
    .line 64
    .line 65
    invoke-virtual {v9, v10}, Lmuy;->q(Ljava/lang/Runnable;)V

    .line 66
    .line 67
    .line 68
    invoke-virtual {v9}, Lmuy;->a()Lmvd;

    .line 69
    .line 70
    .line 71
    move-result-object v9

    .line 72
    invoke-virtual {v8, v6, v9}, Llhc;->i(ILmvd;)V

    .line 73
    .line 74
    .line 75
    invoke-static {v0}, Lnku;->d(Ljava/lang/String;)Lmuy;

    .line 76
    .line 77
    .line 78
    move-result-object v9

    .line 79
    sget-object v10, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 80
    .line 81
    invoke-virtual {v9, v4, v10}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 82
    .line 83
    .line 84
    const v10, 0x7f1416e8

    .line 85
    .line 86
    .line 87
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 88
    .line 89
    .line 90
    move-result-object v11

    .line 91
    invoke-virtual {v9, v3, v11}, Lmuy;->p(ILjava/lang/Object;)V

    .line 92
    .line 93
    .line 94
    invoke-virtual {v9, v10}, Lmuy;->g(I)V

    .line 95
    .line 96
    .line 97
    invoke-virtual {v9}, Lmuy;->a()Lmvd;

    .line 98
    .line 99
    .line 100
    move-result-object v9

    .line 101
    invoke-virtual {v8, v5, v9}, Llhc;->i(ILmvd;)V

    .line 102
    .line 103
    .line 104
    invoke-direct {v1, v2, v0, v8}, Lmvh;-><init>(ILjava/lang/String;Llhc;)V

    .line 105
    .line 106
    .line 107
    goto :goto_0

    .line 108
    :cond_0
    move-object v1, v7

    .line 109
    :goto_0
    iput-object v1, p0, Lnku;->i:Lmvh;

    .line 110
    .line 111
    new-instance v0, Lnks;

    .line 112
    .line 113
    invoke-direct {v0, p0, p1}, Lnks;-><init>(Lnku;Landroid/content/Context;)V

    .line 114
    .line 115
    .line 116
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 117
    .line 118
    .line 119
    move-result-object v1

    .line 120
    check-cast v1, Landroid/content/Context;

    .line 121
    .line 122
    const v8, 0x7f1404c5

    .line 123
    .line 124
    .line 125
    invoke-virtual {v1, v8}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 126
    .line 127
    .line 128
    move-result-object v1

    .line 129
    new-instance v8, Lmvh;

    .line 130
    .line 131
    new-instance v9, Llhc;

    .line 132
    .line 133
    invoke-direct {v9, v7}, Llhc;-><init>([B)V

    .line 134
    .line 135
    .line 136
    invoke-static {v1}, Lnku;->c(Ljava/lang/String;)Lmuy;

    .line 137
    .line 138
    .line 139
    move-result-object v7

    .line 140
    new-instance v10, Lnkt;

    .line 141
    .line 142
    invoke-direct {v10, v0}, Lnkt;-><init>(Ljava/util/function/Supplier;)V

    .line 143
    .line 144
    .line 145
    invoke-virtual {v7, v10}, Lmuy;->q(Ljava/lang/Runnable;)V

    .line 146
    .line 147
    .line 148
    invoke-virtual {v7}, Lmuy;->a()Lmvd;

    .line 149
    .line 150
    .line 151
    move-result-object v0

    .line 152
    invoke-virtual {v9, v6, v0}, Llhc;->i(ILmvd;)V

    .line 153
    .line 154
    .line 155
    invoke-static {v1}, Lnku;->c(Ljava/lang/String;)Lmuy;

    .line 156
    .line 157
    .line 158
    move-result-object v0

    .line 159
    sget-object v6, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 160
    .line 161
    invoke-virtual {v0, v4, v6}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 162
    .line 163
    .line 164
    const v4, 0x7f140887

    .line 165
    .line 166
    .line 167
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 168
    .line 169
    .line 170
    move-result-object v6

    .line 171
    invoke-virtual {v0, v3, v6}, Lmuy;->p(ILjava/lang/Object;)V

    .line 172
    .line 173
    .line 174
    invoke-virtual {v0, v4}, Lmuy;->g(I)V

    .line 175
    .line 176
    .line 177
    invoke-virtual {v0}, Lmuy;->a()Lmvd;

    .line 178
    .line 179
    .line 180
    move-result-object v0

    .line 181
    invoke-virtual {v9, v5, v0}, Llhc;->i(ILmvd;)V

    .line 182
    .line 183
    .line 184
    invoke-direct {v8, v2, v1, v9}, Lmvh;-><init>(ILjava/lang/String;Llhc;)V

    .line 185
    .line 186
    .line 187
    iput-object v8, p0, Lnku;->h:Lmvh;

    .line 188
    .line 189
    new-instance v0, Lnkg;

    .line 190
    .line 191
    invoke-direct {v0, p1}, Lnkg;-><init>(Landroid/content/Context;)V

    .line 192
    .line 193
    .line 194
    iput-object v0, p0, Lnku;->d:Lnkg;

    .line 195
    .line 196
    return-void
.end method

.method private static c(Ljava/lang/String;)Lmuy;
    .locals 4

    .line 1
    invoke-static {}, Lmvd;->c()Lmuy;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0, p0}, Lmuy;->l(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    const p0, 0x7f080493

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0, p0}, Lmuy;->i(I)V

    .line 12
    .line 13
    .line 14
    const p0, 0x7f14066a

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0, p0}, Lmuy;->j(I)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {v0, p0}, Lmuy;->h(I)V

    .line 21
    .line 22
    .line 23
    const/16 p0, 0x4c

    .line 24
    .line 25
    const/4 v1, 0x0

    .line 26
    filled-new-array {p0, v1}, [I

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    const v1, 0x7f140cf8

    .line 31
    .line 32
    .line 33
    const/16 v2, 0x2bc

    .line 34
    .line 35
    const/high16 v3, 0x10000

    .line 36
    .line 37
    invoke-virtual {v0, v1, v2, v3, p0}, Lmuy;->b(III[I)V

    .line 38
    .line 39
    .line 40
    sget-object p0, Lmsa;->b:Lmsa;

    .line 41
    .line 42
    new-instance v1, Lxev;

    .line 43
    .line 44
    invoke-direct {v1, p0}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    const-string p0, "widget_modes"

    .line 48
    .line 49
    invoke-virtual {v0, p0, v1}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    return-object v0
.end method

.method private static d(Ljava/lang/String;)Lmuy;
    .locals 2

    .line 1
    invoke-static {}, Lmvd;->c()Lmuy;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0, p0}, Lmuy;->l(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    const p0, 0x7f0804f5

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0, p0}, Lmuy;->i(I)V

    .line 12
    .line 13
    .line 14
    const p0, 0x7f1406a9

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0, p0}, Lmuy;->j(I)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {v0, p0}, Lmuy;->h(I)V

    .line 21
    .line 22
    .line 23
    sget-object p0, Lmsa;->a:Lmsa;

    .line 24
    .line 25
    sget-object v1, Lmsa;->f:Lmsa;

    .line 26
    .line 27
    invoke-static {p0, v1}, Lxaf;->q(Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    const-string v1, "widget_modes"

    .line 32
    .line 33
    invoke-virtual {v0, v1, p0}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    return-object v0
.end method


# virtual methods
.method public final a(Lqhw;Z)V
    .locals 7

    .line 1
    iget-object v0, p0, Lnku;->b:Lnmg;

    .line 2
    .line 3
    iget-boolean v1, v0, Lnmg;->e:Z

    .line 4
    .line 5
    if-eq v1, p2, :cond_0

    .line 6
    .line 7
    iput-boolean p2, v0, Lnmg;->e:Z

    .line 8
    .line 9
    invoke-virtual {v0}, Lnmg;->b()V

    .line 10
    .line 11
    .line 12
    :cond_0
    iget-object v0, p0, Lnku;->a:Lnmh;

    .line 13
    .line 14
    sget-object v1, Lnmf;->a:Lj$/time/Duration;

    .line 15
    .line 16
    invoke-static {}, Lmtq;->t()Z

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    if-eqz v1, :cond_3

    .line 21
    .line 22
    iget-object v1, v0, Lnmh;->a:Landroid/content/Context;

    .line 23
    .line 24
    invoke-static {v1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    sget-object v2, Lmsa;->b:Lmsa;

    .line 29
    .line 30
    invoke-static {v2}, Lpjh;->af(Lmsa;)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    invoke-virtual {v1, v2}, Lqzm;->al(Ljava/lang/String;)Z

    .line 35
    .line 36
    .line 37
    move-result v2

    .line 38
    if-eqz v2, :cond_3

    .line 39
    .line 40
    const/4 v2, 0x1

    .line 41
    if-eq v2, p2, :cond_1

    .line 42
    .line 43
    const-string v3, "horizontal_tooltip_shown_times"

    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_1
    const-string v3, "vertical_tooltip_shown_times"

    .line 47
    .line 48
    :goto_0
    const/4 v4, 0x0

    .line 49
    invoke-virtual {v1, v3, v4}, Lcgm;->b(Ljava/lang/String;I)I

    .line 50
    .line 51
    .line 52
    move-result v5

    .line 53
    const v6, 0x7fffffff

    .line 54
    .line 55
    .line 56
    if-eq v5, v6, :cond_3

    .line 57
    .line 58
    invoke-virtual {v1, v3, v6}, Lcgm;->g(Ljava/lang/String;I)V

    .line 59
    .line 60
    .line 61
    sget-object v1, Lnns;->f:Lnns;

    .line 62
    .line 63
    if-eq v2, p2, :cond_2

    .line 64
    .line 65
    const/4 v3, 0x4

    .line 66
    goto :goto_1

    .line 67
    :cond_2
    move v3, v2

    .line 68
    :goto_1
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 69
    .line 70
    .line 71
    move-result-object v3

    .line 72
    const/4 v6, 0x2

    .line 73
    new-array v6, v6, [Ljava/lang/Object;

    .line 74
    .line 75
    aput-object v3, v6, v4

    .line 76
    .line 77
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 78
    .line 79
    .line 80
    move-result-object v3

    .line 81
    aput-object v3, v6, v2

    .line 82
    .line 83
    invoke-interface {p1, v1, v6}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    :cond_3
    iget-boolean p1, v0, Lnmh;->d:Z

    .line 87
    .line 88
    if-eq p1, p2, :cond_4

    .line 89
    .line 90
    iput-boolean p2, v0, Lnmh;->d:Z

    .line 91
    .line 92
    invoke-virtual {v0}, Lnmh;->a()V

    .line 93
    .line 94
    .line 95
    :cond_4
    iget-object p0, p0, Lnku;->d:Lnkg;

    .line 96
    .line 97
    iget-boolean p1, p0, Lnkg;->g:Z

    .line 98
    .line 99
    if-eq p1, p2, :cond_5

    .line 100
    .line 101
    iput-boolean p2, p0, Lnkg;->g:Z

    .line 102
    .line 103
    invoke-virtual {p0}, Lnkg;->a()V

    .line 104
    .line 105
    .line 106
    :cond_5
    return-void
.end method

.method public final b(Z)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq v0, p1, :cond_0

    .line 3
    .line 4
    const/4 p1, 0x4

    .line 5
    goto :goto_0

    .line 6
    :cond_0
    const/4 p1, 0x2

    .line 7
    :goto_0
    iget-object v0, p0, Lnku;->i:Lmvh;

    .line 8
    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    invoke-virtual {v0, p1}, Lmvh;->b(I)V

    .line 12
    .line 13
    .line 14
    :cond_1
    iget-object p0, p0, Lnku;->h:Lmvh;

    .line 15
    .line 16
    if-eqz p0, :cond_2

    .line 17
    .line 18
    invoke-virtual {p0, p1}, Lmvh;->b(I)V

    .line 19
    .line 20
    .line 21
    :cond_2
    return-void
.end method
