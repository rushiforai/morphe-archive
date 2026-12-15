.class public final Lnwi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Z

.field public final d:Lnvw;

.field public final e:Lnvu;

.field public final f:Lnvo;

.field public g:Lreh;

.field public h:Z

.field public i:Lnxd;

.field public j:Legn;

.field public final k:Lnxo;

.field public final l:Lcdh;

.field public final m:Ljava/lang/Runnable;

.field public final n:Lntb;

.field public final o:Lwsj;

.field public final p:Ljat;

.field public final q:Ltjz;

.field public final r:Lnyp;

.field private final s:Lqhw;

.field private final t:I

.field private u:Lorh;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/contentsuggestion/ui/ContentSuggestionConsumer"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lnwi;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Ljat;Lnvw;Lntb;Lnwl;Lcdh;Ljava/lang/Runnable;Lnwk;Lwsj;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ltjz;

    .line 5
    .line 6
    invoke-direct {v0}, Ltjz;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lnwi;->q:Ltjz;

    .line 10
    .line 11
    new-instance v0, Lnyp;

    .line 12
    .line 13
    invoke-direct {v0}, Lnyp;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lnwi;->r:Lnyp;

    .line 17
    .line 18
    iput-object p1, p0, Lnwi;->b:Landroid/content/Context;

    .line 19
    .line 20
    iput-object p2, p0, Lnwi;->s:Lqhw;

    .line 21
    .line 22
    iput-object p4, p0, Lnwi;->d:Lnvw;

    .line 23
    .line 24
    iget-object p2, p6, Lnwl;->a:Lnvu;

    .line 25
    .line 26
    iput-object p2, p0, Lnwi;->e:Lnvu;

    .line 27
    .line 28
    iget-object p2, p6, Lnwl;->e:Lnvo;

    .line 29
    .line 30
    iput-object p2, p0, Lnwi;->f:Lnvo;

    .line 31
    .line 32
    iput-object p3, p0, Lnwi;->p:Ljat;

    .line 33
    .line 34
    iget p2, p6, Lnwl;->g:I

    .line 35
    .line 36
    iput p2, p0, Lnwi;->t:I

    .line 37
    .line 38
    iget-boolean p2, p6, Lnwl;->d:Z

    .line 39
    .line 40
    iput-boolean p2, p0, Lnwi;->c:Z

    .line 41
    .line 42
    iput-object p5, p0, Lnwi;->n:Lntb;

    .line 43
    .line 44
    new-instance p2, Lnxo;

    .line 45
    .line 46
    sget-object p3, Ljas;->c:Lomh;

    .line 47
    .line 48
    invoke-interface {p3}, Lomh;->g()Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object p3

    .line 52
    check-cast p3, Ljava/lang/Long;

    .line 53
    .line 54
    invoke-virtual {p3}, Ljava/lang/Long;->longValue()J

    .line 55
    .line 56
    .line 57
    move-result-wide p3

    .line 58
    invoke-static {p3, p4}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 59
    .line 60
    .line 61
    move-result-object p3

    .line 62
    sget-object p4, Lnqi;->b:Lnqi;

    .line 63
    .line 64
    invoke-direct {p2, p3, p4}, Lnxo;-><init>(Lj$/time/Duration;Lycf;)V

    .line 65
    .line 66
    .line 67
    iput-object p2, p0, Lnwi;->k:Lnxo;

    .line 68
    .line 69
    iput-object p7, p0, Lnwi;->l:Lcdh;

    .line 70
    .line 71
    iput-object p8, p0, Lnwi;->m:Ljava/lang/Runnable;

    .line 72
    .line 73
    iput-object p10, p0, Lnwi;->o:Lwsj;

    .line 74
    .line 75
    const/4 p2, 0x0

    .line 76
    invoke-virtual {p0, p1, p9, p2}, Lnwi;->a(Landroid/content/Context;Lnwk;Z)Lreh;

    .line 77
    .line 78
    .line 79
    move-result-object p1

    .line 80
    iput-object p1, p0, Lnwi;->g:Lreh;

    .line 81
    .line 82
    sget-object p1, Lnwk;->b:Lnwk;

    .line 83
    .line 84
    if-ne p9, p1, :cond_0

    .line 85
    .line 86
    const/4 p2, 0x1

    .line 87
    :cond_0
    iput-boolean p2, p0, Lnwi;->h:Z

    .line 88
    .line 89
    new-instance p1, Lnxd;

    .line 90
    .line 91
    iget-object p2, p0, Lnwi;->g:Lreh;

    .line 92
    .line 93
    invoke-direct {p1, p2}, Lnes;-><init>(Lreh;)V

    .line 94
    .line 95
    .line 96
    iput-object p1, p0, Lnwi;->i:Lnxd;

    .line 97
    .line 98
    invoke-virtual {v0, p1, p1}, Lnyp;->e(Ljava/lang/Object;Lnes;)V

    .line 99
    .line 100
    .line 101
    return-void
.end method

.method private final j(I)I
    .locals 1

    .line 1
    iget v0, p0, Lnwi;->t:I

    .line 2
    .line 3
    iget-object p0, p0, Lnwi;->f:Lnvo;

    .line 4
    .line 5
    iget p0, p0, Lnvo;->d:I

    .line 6
    .line 7
    sub-int/2addr p0, p1

    .line 8
    invoke-static {v0, p0}, Ljava/lang/Math;->min(II)I

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    const/4 p1, 0x0

    .line 13
    invoke-static {p1, p0}, Ljava/lang/Math;->max(II)I

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    return p0
.end method

.method private final k(Lorm;Lcdh;Lnss;)V
    .locals 7

    .line 1
    new-instance v0, Lwys;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 5
    .line 6
    .line 7
    iget-object v2, p0, Lnwi;->b:Landroid/content/Context;

    .line 8
    .line 9
    new-instance v3, Lnxl;

    .line 10
    .line 11
    invoke-static {v2}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 12
    .line 13
    .line 14
    move-result-object v4

    .line 15
    sget-object v5, Lnwd;->a:Landroid/net/Uri;

    .line 16
    .line 17
    invoke-virtual {v4, v5}, Lduw;->f(Landroid/net/Uri;)Ldut;

    .line 18
    .line 19
    .line 20
    move-result-object v4

    .line 21
    invoke-virtual {v4}, Lefu;->v()Lefu;

    .line 22
    .line 23
    .line 24
    move-result-object v4

    .line 25
    check-cast v4, Ldut;

    .line 26
    .line 27
    invoke-virtual {v2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 28
    .line 29
    .line 30
    move-result-object v5

    .line 31
    const v6, 0x7f070148

    .line 32
    .line 33
    .line 34
    invoke-virtual {v5, v6}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 35
    .line 36
    .line 37
    move-result v5

    .line 38
    invoke-virtual {v4, v5}, Lefu;->J(I)Lefu;

    .line 39
    .line 40
    .line 41
    move-result-object v4

    .line 42
    check-cast v4, Ldut;

    .line 43
    .line 44
    invoke-virtual {v2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 45
    .line 46
    .line 47
    move-result-object v5

    .line 48
    const v6, 0x7f14030a

    .line 49
    .line 50
    .line 51
    invoke-virtual {v5, v6}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object v5

    .line 55
    invoke-virtual {v2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 56
    .line 57
    .line 58
    move-result-object v2

    .line 59
    const v6, 0x7f0c001d

    .line 60
    .line 61
    .line 62
    invoke-virtual {v2, v6}, Landroid/content/res/Resources;->getInteger(I)I

    .line 63
    .line 64
    .line 65
    move-result v2

    .line 66
    invoke-direct {v3, v4, v5, v2}, Lnxl;-><init>(Ldut;Ljava/lang/String;I)V

    .line 67
    .line 68
    .line 69
    invoke-static {v3}, Lqua;->l(Lnxl;)Lnxc;

    .line 70
    .line 71
    .line 72
    move-result-object v2

    .line 73
    invoke-virtual {v0, v2}, Lwys;->h(Ljava/lang/Object;)V

    .line 74
    .line 75
    .line 76
    sget-object v2, Lnwx;->a:Lnwx;

    .line 77
    .line 78
    invoke-virtual {v0, v2}, Lwys;->h(Ljava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    iget-object v2, p0, Lnwi;->g:Lreh;

    .line 82
    .line 83
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    const-class v3, Lnxc;

    .line 88
    .line 89
    const/4 v4, 0x0

    .line 90
    invoke-virtual {v2, v3, v4, v0}, Lreh;->I(Ljava/lang/Class;ILjava/util/Collection;)V

    .line 91
    .line 92
    .line 93
    invoke-virtual {p1}, Lorm;->x()Lwrk;

    .line 94
    .line 95
    .line 96
    move-result-object v0

    .line 97
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 98
    .line 99
    .line 100
    move-result v2

    .line 101
    if-eqz v2, :cond_0

    .line 102
    .line 103
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 104
    .line 105
    .line 106
    move-result-object v2

    .line 107
    check-cast v2, Lnst;

    .line 108
    .line 109
    iget-object v2, v2, Lnst;->a:Lozf;

    .line 110
    .line 111
    iget-object v2, v2, Lozf;->u:Lwze;

    .line 112
    .line 113
    invoke-virtual {v2}, Lwze;->isEmpty()Z

    .line 114
    .line 115
    .line 116
    move-result v2

    .line 117
    if-nez v2, :cond_0

    .line 118
    .line 119
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 120
    .line 121
    .line 122
    move-result-object p1

    .line 123
    check-cast p1, Lnst;

    .line 124
    .line 125
    invoke-virtual {p0, p1}, Lnwi;->d(Lnst;)V

    .line 126
    .line 127
    .line 128
    goto :goto_0

    .line 129
    :cond_0
    iget-object v0, p0, Lnwi;->k:Lnxo;

    .line 130
    .line 131
    iget-object v2, v0, Lnxo;->b:Ljava/lang/Object;

    .line 132
    .line 133
    check-cast v2, Lj$/time/Duration;

    .line 134
    .line 135
    invoke-virtual {v2}, Lj$/time/Duration;->toMillis()J

    .line 136
    .line 137
    .line 138
    move-result-wide v3

    .line 139
    const-wide/16 v5, 0x0

    .line 140
    .line 141
    cmp-long v3, v3, v5

    .line 142
    .line 143
    if-lez v3, :cond_1

    .line 144
    .line 145
    const/4 v3, 0x1

    .line 146
    iput-boolean v3, v0, Lnxo;->a:Z

    .line 147
    .line 148
    iget-object v0, v0, Lnxo;->c:Ljava/lang/Object;

    .line 149
    .line 150
    check-cast v0, Lorg;

    .line 151
    .line 152
    const/4 v3, 0x0

    .line 153
    invoke-virtual {v0, v3, v2}, Lorg;->b(Lcdh;Lj$/time/Duration;)V

    .line 154
    .line 155
    .line 156
    :cond_1
    new-instance v0, Lorv;

    .line 157
    .line 158
    invoke-direct {v0}, Lorv;-><init>()V

    .line 159
    .line 160
    .line 161
    new-instance v2, Lmap;

    .line 162
    .line 163
    const/16 v3, 0xc

    .line 164
    .line 165
    invoke-direct {v2, p0, v3}, Lmap;-><init>(Ljava/lang/Object;I)V

    .line 166
    .line 167
    .line 168
    invoke-virtual {v0, v2}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 169
    .line 170
    .line 171
    new-instance v2, Lnwe;

    .line 172
    .line 173
    invoke-direct {v2, p0, p3, v1}, Lnwe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 174
    .line 175
    .line 176
    invoke-virtual {v0, v2}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 177
    .line 178
    .line 179
    sget-object p3, Lnqi;->b:Lnqi;

    .line 180
    .line 181
    iput-object p3, v0, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 182
    .line 183
    iput-object p2, v0, Lorv;->b:Lcdh;

    .line 184
    .line 185
    sget-object p2, Lcdb;->c:Lcdb;

    .line 186
    .line 187
    iput-object p2, v0, Lorv;->c:Lcdb;

    .line 188
    .line 189
    invoke-virtual {v0}, Lorv;->a()Lorh;

    .line 190
    .line 191
    .line 192
    move-result-object p2

    .line 193
    iput-object p2, p0, Lnwi;->u:Lorh;

    .line 194
    .line 195
    invoke-virtual {p1, p2}, Lorm;->E(Lorh;)V

    .line 196
    .line 197
    .line 198
    :goto_0
    return-void
.end method

.method private final l()Z
    .locals 2

    .line 1
    iget-object v0, p0, Lnwi;->g:Lreh;

    .line 2
    .line 3
    invoke-virtual {v0}, Lreh;->X()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    iget-object p0, p0, Lnwi;->g:Lreh;

    .line 11
    .line 12
    const-class v0, Lnxc;

    .line 13
    .line 14
    invoke-virtual {p0, v0, v1}, Lreh;->D(Ljava/lang/Class;I)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    check-cast p0, Lnxc;

    .line 19
    .line 20
    invoke-virtual {p0}, Lnxc;->a()Lnxb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    sget-object v0, Lnxb;->b:Lnxb;

    .line 25
    .line 26
    if-ne p0, v0, :cond_0

    .line 27
    .line 28
    const/4 v1, 0x1

    .line 29
    :cond_0
    return v1
.end method


# virtual methods
.method public final a(Landroid/content/Context;Lnwk;Z)Lreh;
    .locals 8

    .line 1
    new-instance v0, Lwza;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, v1}, Lwza;-><init>(I)V

    .line 5
    .line 6
    .line 7
    new-instance v2, Lpqu;

    .line 8
    .line 9
    invoke-direct {v2}, Lpqu;-><init>()V

    .line 10
    .line 11
    .line 12
    new-instance v3, Lnta;

    .line 13
    .line 14
    const/16 v4, 0xc

    .line 15
    .line 16
    invoke-direct {v3, v4}, Lnta;-><init>(I)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {v2, v3}, Lpqu;->g(Lwqz;)V

    .line 20
    .line 21
    .line 22
    sget-object v3, Lnxb;->a:Lnxb;

    .line 23
    .line 24
    new-instance v4, Lnvh;

    .line 25
    .line 26
    const/4 v5, 0x2

    .line 27
    invoke-direct {v4, p0, p1, v5}, Lnvh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 28
    .line 29
    .line 30
    iget v6, p2, Lnwk;->c:I

    .line 31
    .line 32
    invoke-virtual {v2, v3, v6, v4}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 33
    .line 34
    .line 35
    sget-object v3, Lnxb;->b:Lnxb;

    .line 36
    .line 37
    new-instance v4, Lnta;

    .line 38
    .line 39
    const/16 v7, 0xd

    .line 40
    .line 41
    invoke-direct {v4, v7}, Lnta;-><init>(I)V

    .line 42
    .line 43
    .line 44
    iget v7, p2, Lnwk;->h:I

    .line 45
    .line 46
    invoke-virtual {v2, v3, v7, v4}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 47
    .line 48
    .line 49
    sget-object v3, Lnxb;->c:Lnxb;

    .line 50
    .line 51
    if-eqz p3, :cond_0

    .line 52
    .line 53
    iget v6, p2, Lnwk;->d:I

    .line 54
    .line 55
    :cond_0
    new-instance v4, Ljub;

    .line 56
    .line 57
    invoke-direct {v4, p0, v1}, Ljub;-><init>(Ljava/lang/Object;I)V

    .line 58
    .line 59
    .line 60
    if-eqz p3, :cond_1

    .line 61
    .line 62
    new-instance p3, Lnwg;

    .line 63
    .line 64
    invoke-direct {p3, p0, v4}, Lnwg;-><init>(Lnwi;Ljava/util/function/BiConsumer;)V

    .line 65
    .line 66
    .line 67
    goto :goto_0

    .line 68
    :cond_1
    new-instance p3, Lnwh;

    .line 69
    .line 70
    invoke-direct {p3, p0, v4}, Lnwh;-><init>(Lnwi;Ljava/util/function/BiConsumer;)V

    .line 71
    .line 72
    .line 73
    :goto_0
    invoke-virtual {v2, v3, v6, p3}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 74
    .line 75
    .line 76
    iget p3, p2, Lnwk;->e:I

    .line 77
    .line 78
    sget-object v1, Lnxb;->d:Lnxb;

    .line 79
    .line 80
    new-instance v3, Lnta;

    .line 81
    .line 82
    const/16 v4, 0xe

    .line 83
    .line 84
    invoke-direct {v3, v4}, Lnta;-><init>(I)V

    .line 85
    .line 86
    .line 87
    invoke-virtual {v2, v1, p3, v3}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 88
    .line 89
    .line 90
    iget p3, p2, Lnwk;->g:I

    .line 91
    .line 92
    sget-object v1, Lnxb;->e:Lnxb;

    .line 93
    .line 94
    new-instance v3, Ljmi;

    .line 95
    .line 96
    invoke-direct {v3, p0, p1, v5}, Ljmi;-><init>(Ljava/lang/Object;Landroid/content/Context;I)V

    .line 97
    .line 98
    .line 99
    sget v4, Lrez;->t:I

    .line 100
    .line 101
    new-instance v4, Lrex;

    .line 102
    .line 103
    invoke-direct {v4, v3}, Lrex;-><init>(Ljava/util/function/BiConsumer;)V

    .line 104
    .line 105
    .line 106
    invoke-virtual {v2, v1, p3, v4}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 107
    .line 108
    .line 109
    iget p2, p2, Lnwk;->f:I

    .line 110
    .line 111
    sget-object p3, Lnxb;->f:Lnxb;

    .line 112
    .line 113
    new-instance v1, Ljzj;

    .line 114
    .line 115
    const/16 v3, 0x11

    .line 116
    .line 117
    invoke-direct {v1, p0, v3}, Ljzj;-><init>(Ljava/lang/Object;I)V

    .line 118
    .line 119
    .line 120
    invoke-virtual {v2, p3, p2, v1}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 121
    .line 122
    .line 123
    invoke-virtual {v2}, Lpqu;->b()Lrfc;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    const-class p2, Lnxc;

    .line 128
    .line 129
    invoke-virtual {v0, p2, p0}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 130
    .line 131
    .line 132
    const/4 p0, 0x0

    .line 133
    invoke-static {v0, p1, p0}, Lrfl;->b(Lwza;Landroid/content/Context;Lmg;)Lreh;

    .line 134
    .line 135
    .line 136
    move-result-object p0

    .line 137
    return-object p0
.end method

.method final b()V
    .locals 4

    .line 1
    iget-object v0, p0, Lnwi;->g:Lreh;

    .line 2
    .line 3
    invoke-virtual {v0}, Lreh;->J()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lnwi;->q:Ltjz;

    .line 7
    .line 8
    iget-object v1, v0, Ltjz;->c:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast v1, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 11
    .line 12
    const/4 v2, 0x0

    .line 13
    invoke-virtual {v1, v2}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 14
    .line 15
    .line 16
    iget-object v1, v0, Ltjz;->d:Ljava/lang/Object;

    .line 17
    .line 18
    check-cast v1, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 19
    .line 20
    invoke-virtual {v1, v2}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 21
    .line 22
    .line 23
    iget-object v1, v0, Ltjz;->b:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast v1, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 26
    .line 27
    invoke-virtual {v1, v2}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 28
    .line 29
    .line 30
    iget-object v0, v0, Ltjz;->a:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 33
    .line 34
    invoke-virtual {v0, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 35
    .line 36
    .line 37
    iget-object v0, p0, Lnwi;->j:Legn;

    .line 38
    .line 39
    const/4 v1, 0x0

    .line 40
    if-eqz v0, :cond_0

    .line 41
    .line 42
    iget-object v0, p0, Lnwi;->b:Landroid/content/Context;

    .line 43
    .line 44
    invoke-static {v0}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    iget-object v3, p0, Lnwi;->j:Legn;

    .line 49
    .line 50
    invoke-virtual {v0, v3}, Lduw;->l(Legn;)V

    .line 51
    .line 52
    .line 53
    iput-object v1, p0, Lnwi;->j:Legn;

    .line 54
    .line 55
    :cond_0
    iget-object v0, p0, Lnwi;->u:Lorh;

    .line 56
    .line 57
    if-eqz v0, :cond_1

    .line 58
    .line 59
    invoke-interface {v0}, Lorh;->close()V

    .line 60
    .line 61
    .line 62
    iput-object v1, p0, Lnwi;->u:Lorh;

    .line 63
    .line 64
    :cond_1
    iget-object p0, p0, Lnwi;->k:Lnxo;

    .line 65
    .line 66
    iget-object v0, p0, Lnxo;->c:Ljava/lang/Object;

    .line 67
    .line 68
    check-cast v0, Lorg;

    .line 69
    .line 70
    invoke-virtual {v0}, Lorg;->a()V

    .line 71
    .line 72
    .line 73
    iput-boolean v2, p0, Lnxo;->a:Z

    .line 74
    .line 75
    new-instance v0, Ljuo;

    .line 76
    .line 77
    const/16 v1, 0xf

    .line 78
    .line 79
    invoke-direct {v0, v1}, Ljuo;-><init>(I)V

    .line 80
    .line 81
    .line 82
    iput-object v0, p0, Lnxo;->d:Ljava/lang/Object;

    .line 83
    .line 84
    return-void
.end method

.method public final c(Lwrk;Lwyx;)V
    .locals 6

    .line 1
    invoke-virtual {p0}, Lnwi;->b()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lwys;

    .line 5
    .line 6
    const/4 v1, 0x4

    .line 7
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p1}, Lwrk;->f()Z

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    const/4 v3, 0x1

    .line 15
    const/4 v4, 0x0

    .line 16
    if-eqz v2, :cond_0

    .line 17
    .line 18
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    check-cast v2, Lnst;

    .line 23
    .line 24
    iget-object v2, v2, Lnst;->d:Lnsr;

    .line 25
    .line 26
    sget-object v5, Lnsr;->a:Lnsr;

    .line 27
    .line 28
    if-eq v2, v5, :cond_0

    .line 29
    .line 30
    move v2, v3

    .line 31
    goto :goto_0

    .line 32
    :cond_0
    move v2, v4

    .line 33
    :goto_0
    invoke-virtual {p1}, Lwrk;->f()Z

    .line 34
    .line 35
    .line 36
    move-result v5

    .line 37
    if-eqz v5, :cond_1

    .line 38
    .line 39
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v5

    .line 43
    check-cast v5, Lnst;

    .line 44
    .line 45
    invoke-static {v5}, Lnxc;->f(Lnst;)Lnxc;

    .line 46
    .line 47
    .line 48
    move-result-object v5

    .line 49
    invoke-virtual {v0, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    invoke-static {p2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 53
    .line 54
    .line 55
    move-result-object p2

    .line 56
    new-instance v5, Lndx;

    .line 57
    .line 58
    invoke-direct {v5, p1, v1}, Lndx;-><init>(Ljava/lang/Object;I)V

    .line 59
    .line 60
    .line 61
    invoke-interface {p2, v5}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    sget-object p2, Lwwd;->a:Lj$/util/stream/Collector;

    .line 66
    .line 67
    invoke-interface {p1, p2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    move-object p2, p1

    .line 72
    check-cast p2, Lwyx;

    .line 73
    .line 74
    iget-boolean p1, p0, Lnwi;->c:Z

    .line 75
    .line 76
    if-eqz p1, :cond_2

    .line 77
    .line 78
    if-eqz v2, :cond_2

    .line 79
    .line 80
    sget-object p1, Lnwx;->a:Lnwx;

    .line 81
    .line 82
    invoke-virtual {v0, p1}, Lwys;->h(Ljava/lang/Object;)V

    .line 83
    .line 84
    .line 85
    iget-boolean p1, p0, Lnwi;->h:Z

    .line 86
    .line 87
    if-eqz p1, :cond_2

    .line 88
    .line 89
    const/4 v3, 0x2

    .line 90
    goto :goto_1

    .line 91
    :cond_1
    move v3, v4

    .line 92
    :cond_2
    :goto_1
    invoke-direct {p0, v3}, Lnwi;->j(I)I

    .line 93
    .line 94
    .line 95
    move-result p1

    .line 96
    invoke-virtual {p2}, Lwyx;->size()I

    .line 97
    .line 98
    .line 99
    move-result v1

    .line 100
    invoke-static {v1, p1}, Ljava/lang/Math;->min(II)I

    .line 101
    .line 102
    .line 103
    move-result p1

    .line 104
    invoke-virtual {p2, v4, p1}, Lwyx;->c(II)Lwyx;

    .line 105
    .line 106
    .line 107
    move-result-object p1

    .line 108
    new-instance p2, Lnta;

    .line 109
    .line 110
    const/16 v1, 0xb

    .line 111
    .line 112
    invoke-direct {p2, v1}, Lnta;-><init>(I)V

    .line 113
    .line 114
    .line 115
    invoke-static {p1, p2}, Lwcs;->aw(Ljava/lang/Iterable;Lwqz;)Ljava/lang/Iterable;

    .line 116
    .line 117
    .line 118
    move-result-object p1

    .line 119
    invoke-virtual {v0, p1}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 120
    .line 121
    .line 122
    iget-object p1, p0, Lnwi;->g:Lreh;

    .line 123
    .line 124
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 125
    .line 126
    .line 127
    move-result-object p2

    .line 128
    const-class v0, Lnxc;

    .line 129
    .line 130
    invoke-virtual {p1, v0, p2}, Lreh;->H(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 131
    .line 132
    .line 133
    iget-object p0, p0, Lnwi;->g:Lreh;

    .line 134
    .line 135
    sget-object p1, Lnwu;->a:Lnwu;

    .line 136
    .line 137
    invoke-virtual {p0, p1}, Lreh;->F(Ljava/lang/Object;)V

    .line 138
    .line 139
    .line 140
    return-void
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-object v0, p0, Lnwi;->d:Lnvw;

    .line 2
    .line 3
    invoke-interface {v0}, Lnvw;->close()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lnwi;->r:Lnyp;

    .line 7
    .line 8
    iget-object p0, p0, Lnwi;->i:Lnxd;

    .line 9
    .line 10
    invoke-virtual {v0, p0}, Lnyp;->c(Ljava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final d(Lnst;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Lnwi;->l()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lnwi;->g:Lreh;

    .line 8
    .line 9
    invoke-static {p1}, Lnxc;->f(Lnst;)Lnxc;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    invoke-virtual {v0, v1}, Lreh;->Z(Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    iget-object p0, p0, Lnwi;->p:Ljat;

    .line 17
    .line 18
    iget-object p1, p1, Lnst;->b:Lnss;

    .line 19
    .line 20
    invoke-virtual {p0, p1}, Ljat;->e(Lnss;)V

    .line 21
    .line 22
    .line 23
    :cond_0
    return-void
.end method

.method public final e(Ljava/lang/Throwable;Lnss;)V
    .locals 3

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    invoke-static {p1}, Lwsn;->b(Ljava/lang/Throwable;)Ljava/lang/Throwable;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p1, 0x0

    .line 9
    :goto_0
    sget-object v0, Lnss;->b:Lnss;

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    const/4 v2, 0x1

    .line 13
    if-ne p2, v0, :cond_2

    .line 14
    .line 15
    iget-object p0, p0, Lnwi;->s:Lqhw;

    .line 16
    .line 17
    sget-object p2, Lnwc;->d:Lnwc;

    .line 18
    .line 19
    instance-of p1, p1, Ljava/util/NoSuchElementException;

    .line 20
    .line 21
    if-eqz p1, :cond_1

    .line 22
    .line 23
    sget-object p1, Lxue;->b:Lxue;

    .line 24
    .line 25
    goto :goto_1

    .line 26
    :cond_1
    sget-object p1, Lxue;->a:Lxue;

    .line 27
    .line 28
    :goto_1
    new-array v0, v2, [Ljava/lang/Object;

    .line 29
    .line 30
    aput-object p1, v0, v1

    .line 31
    .line 32
    invoke-interface {p0, p2, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 33
    .line 34
    .line 35
    goto :goto_3

    .line 36
    :cond_2
    sget-object v0, Lnss;->f:Lnss;

    .line 37
    .line 38
    if-ne p2, v0, :cond_4

    .line 39
    .line 40
    iget-object p0, p0, Lnwi;->s:Lqhw;

    .line 41
    .line 42
    sget-object p2, Lnwc;->f:Lnwc;

    .line 43
    .line 44
    instance-of p1, p1, Ljava/util/NoSuchElementException;

    .line 45
    .line 46
    if-eqz p1, :cond_3

    .line 47
    .line 48
    sget-object p1, Lxud;->b:Lxud;

    .line 49
    .line 50
    goto :goto_2

    .line 51
    :cond_3
    sget-object p1, Lxud;->a:Lxud;

    .line 52
    .line 53
    :goto_2
    new-array v0, v2, [Ljava/lang/Object;

    .line 54
    .line 55
    aput-object p1, v0, v1

    .line 56
    .line 57
    invoke-interface {p0, p2, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    :cond_4
    :goto_3
    return-void
.end method

.method public final f(Ljava/lang/Throwable;Lnss;)V
    .locals 7

    .line 1
    invoke-direct {p0}, Lnwi;->l()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    invoke-static {p1}, Lwsn;->b(Ljava/lang/Throwable;)Ljava/lang/Throwable;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 v0, 0x0

    .line 15
    :goto_0
    iget-object v1, p0, Lnwi;->g:Lreh;

    .line 16
    .line 17
    iget-object v2, p0, Lnwi;->b:Landroid/content/Context;

    .line 18
    .line 19
    instance-of v0, v0, Ljava/util/NoSuchElementException;

    .line 20
    .line 21
    if-eqz v0, :cond_1

    .line 22
    .line 23
    invoke-static {v2}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sget-object v3, Lnwd;->b:Landroid/net/Uri;

    .line 28
    .line 29
    invoke-virtual {v0, v3}, Lduw;->f(Landroid/net/Uri;)Ldut;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    invoke-virtual {v0}, Lefu;->D()Lefu;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    check-cast v0, Ldut;

    .line 38
    .line 39
    invoke-virtual {v2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 40
    .line 41
    .line 42
    move-result-object v3

    .line 43
    const v4, 0x7f070149

    .line 44
    .line 45
    .line 46
    invoke-virtual {v3, v4}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 47
    .line 48
    .line 49
    move-result v3

    .line 50
    invoke-virtual {v0, v3}, Lefu;->J(I)Lefu;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    check-cast v0, Ldut;

    .line 55
    .line 56
    const v3, 0x7f0c001e

    .line 57
    .line 58
    .line 59
    const v4, 0x7f14030b

    .line 60
    .line 61
    .line 62
    goto :goto_1

    .line 63
    :cond_1
    invoke-static {v2}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    const v3, 0x7f080430

    .line 68
    .line 69
    .line 70
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 71
    .line 72
    .line 73
    move-result-object v3

    .line 74
    invoke-virtual {v0, v3}, Lduw;->g(Ljava/lang/Integer;)Ldut;

    .line 75
    .line 76
    .line 77
    move-result-object v0

    .line 78
    invoke-virtual {v0}, Lefu;->D()Lefu;

    .line 79
    .line 80
    .line 81
    move-result-object v0

    .line 82
    check-cast v0, Ldut;

    .line 83
    .line 84
    invoke-virtual {v2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 85
    .line 86
    .line 87
    move-result-object v3

    .line 88
    const v4, 0x7f070148

    .line 89
    .line 90
    .line 91
    invoke-virtual {v3, v4}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 92
    .line 93
    .line 94
    move-result v3

    .line 95
    invoke-virtual {v0, v3}, Lefu;->J(I)Lefu;

    .line 96
    .line 97
    .line 98
    move-result-object v0

    .line 99
    check-cast v0, Ldut;

    .line 100
    .line 101
    const v3, 0x7f0c001d

    .line 102
    .line 103
    .line 104
    const v4, 0x7f140309

    .line 105
    .line 106
    .line 107
    :goto_1
    new-instance v5, Lnxl;

    .line 108
    .line 109
    invoke-virtual {v2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 110
    .line 111
    .line 112
    move-result-object v6

    .line 113
    invoke-virtual {v6, v4}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object v4

    .line 117
    invoke-virtual {v2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 118
    .line 119
    .line 120
    move-result-object v2

    .line 121
    invoke-virtual {v2, v3}, Landroid/content/res/Resources;->getInteger(I)I

    .line 122
    .line 123
    .line 124
    move-result v2

    .line 125
    invoke-direct {v5, v0, v4, v2}, Lnxl;-><init>(Ldut;Ljava/lang/String;I)V

    .line 126
    .line 127
    .line 128
    invoke-static {v5}, Lqua;->l(Lnxl;)Lnxc;

    .line 129
    .line 130
    .line 131
    move-result-object v0

    .line 132
    invoke-virtual {v1, v0}, Lreh;->Z(Ljava/lang/Object;)V

    .line 133
    .line 134
    .line 135
    invoke-virtual {p0, p1, p2}, Lnwi;->e(Ljava/lang/Throwable;Lnss;)V

    .line 136
    .line 137
    .line 138
    :cond_2
    return-void
.end method

.method public final g(Lnvx;Z)V
    .locals 7

    .line 1
    iget-object v0, p1, Lnvx;->b:Lwyx;

    .line 2
    .line 3
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget-object v0, p1, Lnvx;->d:Lwyx;

    .line 10
    .line 11
    :cond_0
    sget-object v2, Lxed;->a:Lwyx;

    .line 12
    .line 13
    if-nez v1, :cond_1

    .line 14
    .line 15
    iget-object v1, p1, Lnvx;->d:Lwyx;

    .line 16
    .line 17
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    new-instance v2, Lndx;

    .line 22
    .line 23
    const/4 v3, 0x6

    .line 24
    invoke-direct {v2, v0, v3}, Lndx;-><init>(Ljava/lang/Object;I)V

    .line 25
    .line 26
    .line 27
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    sget-object v2, Lwwd;->a:Lj$/util/stream/Collector;

    .line 32
    .line 33
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    move-object v2, v1

    .line 38
    check-cast v2, Lwyx;

    .line 39
    .line 40
    :cond_1
    iget-object p1, p1, Lnvx;->c:Lwyx;

    .line 41
    .line 42
    iget-object v1, p0, Lnwi;->f:Lnvo;

    .line 43
    .line 44
    const/4 v3, 0x3

    .line 45
    new-array v4, v3, [Lwyx;

    .line 46
    .line 47
    const/4 v5, 0x0

    .line 48
    aput-object p1, v4, v5

    .line 49
    .line 50
    const/4 v6, 0x1

    .line 51
    aput-object v0, v4, v6

    .line 52
    .line 53
    const/4 v0, 0x2

    .line 54
    aput-object v2, v4, v0

    .line 55
    .line 56
    invoke-static {v4}, Lj$/util/stream/Stream$-CC;->of([Ljava/lang/Object;)Lj$/util/stream/Stream;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    new-instance v2, Lnve;

    .line 61
    .line 62
    invoke-direct {v2, v3}, Lnve;-><init>(I)V

    .line 63
    .line 64
    .line 65
    invoke-interface {v0, v2}, Lj$/util/stream/Stream;->flatMap(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    iget v1, v1, Lnvo;->d:I

    .line 70
    .line 71
    int-to-long v1, v1

    .line 72
    invoke-interface {v0, v1, v2}, Lj$/util/stream/Stream;->limit(J)Lj$/util/stream/Stream;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    sget-object v1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 77
    .line 78
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object v0

    .line 82
    check-cast v0, Lwyx;

    .line 83
    .line 84
    new-instance v1, Lwys;

    .line 85
    .line 86
    const/4 v2, 0x4

    .line 87
    invoke-direct {v1, v2}, Lwym;-><init>(I)V

    .line 88
    .line 89
    .line 90
    invoke-virtual {v0}, Lwyx;->size()I

    .line 91
    .line 92
    .line 93
    move-result v2

    .line 94
    invoke-virtual {p1}, Lwyx;->size()I

    .line 95
    .line 96
    .line 97
    move-result v3

    .line 98
    if-le v2, v3, :cond_2

    .line 99
    .line 100
    invoke-virtual {p1}, Lwyx;->size()I

    .line 101
    .line 102
    .line 103
    move-result v2

    .line 104
    invoke-virtual {v0, v5, v2}, Lwyx;->c(II)Lwyx;

    .line 105
    .line 106
    .line 107
    move-result-object v2

    .line 108
    invoke-virtual {v1, v2}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 109
    .line 110
    .line 111
    invoke-virtual {p1}, Lwyx;->size()I

    .line 112
    .line 113
    .line 114
    move-result p1

    .line 115
    invoke-virtual {v0}, Lwyx;->size()I

    .line 116
    .line 117
    .line 118
    move-result v2

    .line 119
    invoke-virtual {v0, p1, v2}, Lwyx;->c(II)Lwyx;

    .line 120
    .line 121
    .line 122
    move-result-object p1

    .line 123
    invoke-virtual {v1, p1}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 124
    .line 125
    .line 126
    goto :goto_0

    .line 127
    :cond_2
    invoke-virtual {v1, v0}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 128
    .line 129
    .line 130
    :goto_0
    if-eqz p2, :cond_3

    .line 131
    .line 132
    sget-object p1, Lnwu;->a:Lnwu;

    .line 133
    .line 134
    invoke-virtual {v1, p1}, Lwys;->h(Ljava/lang/Object;)V

    .line 135
    .line 136
    .line 137
    goto :goto_1

    .line 138
    :cond_3
    iget-object p1, p0, Lnwi;->e:Lnvu;

    .line 139
    .line 140
    invoke-virtual {p1}, Lnvu;->d()Z

    .line 141
    .line 142
    .line 143
    move-result p1

    .line 144
    if-eqz p1, :cond_4

    .line 145
    .line 146
    sget-object p1, Lnwy;->a:Lnwy;

    .line 147
    .line 148
    invoke-virtual {v1, p1}, Lwys;->h(Ljava/lang/Object;)V

    .line 149
    .line 150
    .line 151
    :cond_4
    :goto_1
    iget-object p0, p0, Lnwi;->g:Lreh;

    .line 152
    .line 153
    invoke-virtual {v1}, Lwys;->g()Lwyx;

    .line 154
    .line 155
    .line 156
    move-result-object p1

    .line 157
    const-class p2, Lnxc;

    .line 158
    .line 159
    invoke-virtual {p0, p2, p1}, Lreh;->T(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 160
    .line 161
    .line 162
    return-void
.end method

.method public final h(Lnsv;Lcdh;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lnwi;->f:Lnvo;

    .line 2
    .line 3
    iget-object v1, v0, Lnvo;->b:Lwsj;

    .line 4
    .line 5
    invoke-interface {v1}, Lwsj;->get()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    check-cast v1, Ljava/lang/Boolean;

    .line 10
    .line 11
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-nez v1, :cond_0

    .line 16
    .line 17
    const/4 v0, 0x0

    .line 18
    invoke-virtual {p0, p1, p2, v0}, Lnwi;->i(Lnsv;Lcdh;Z)V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    iget-object v1, p0, Lnwi;->n:Lntb;

    .line 23
    .line 24
    invoke-static {v1, v0}, Lqua;->m(Lntb;Lnvo;)Lorm;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    new-instance v1, Lorv;

    .line 29
    .line 30
    invoke-direct {v1}, Lorv;-><init>()V

    .line 31
    .line 32
    .line 33
    new-instance v2, Lgnr;

    .line 34
    .line 35
    const/16 v3, 0xf

    .line 36
    .line 37
    invoke-direct {v2, p0, p1, p2, v3}, Lgnr;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {v1, v2}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 41
    .line 42
    .line 43
    new-instance v2, Lgnr;

    .line 44
    .line 45
    const/16 v3, 0x10

    .line 46
    .line 47
    invoke-direct {v2, p0, p1, p2, v3}, Lgnr;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 48
    .line 49
    .line 50
    invoke-virtual {v1, v2}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 51
    .line 52
    .line 53
    new-instance v2, Lgnr;

    .line 54
    .line 55
    const/16 v3, 0x11

    .line 56
    .line 57
    invoke-direct {v2, p0, p1, p2, v3}, Lgnr;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {v1, v2}, Lorv;->b(Ljava/util/function/Consumer;)V

    .line 61
    .line 62
    .line 63
    iput-object p2, v1, Lorv;->b:Lcdh;

    .line 64
    .line 65
    sget-object p0, Lcdb;->c:Lcdb;

    .line 66
    .line 67
    iput-object p0, v1, Lorv;->c:Lcdb;

    .line 68
    .line 69
    sget-object p0, Lnqi;->b:Lnqi;

    .line 70
    .line 71
    iput-object p0, v1, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 72
    .line 73
    invoke-virtual {v1}, Lorv;->a()Lorh;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    invoke-virtual {v0, p0}, Lorm;->E(Lorh;)V

    .line 78
    .line 79
    .line 80
    :goto_0
    return-void
.end method

.method public final i(Lnsv;Lcdh;Z)V
    .locals 4

    .line 1
    iget-object v0, p1, Lnsv;->b:Lwyx;

    .line 2
    .line 3
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lnwi;->b()V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Lnwi;->o:Lwsj;

    .line 13
    .line 14
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    check-cast p0, Lnsu;

    .line 19
    .line 20
    iget-object p0, p0, Lnsu;->b:Ljava/lang/String;

    .line 21
    .line 22
    return-void

    .line 23
    :cond_0
    if-eqz p3, :cond_4

    .line 24
    .line 25
    iget-object p3, p1, Lnsv;->d:Lwrk;

    .line 26
    .line 27
    invoke-virtual {p3}, Lwrk;->f()Z

    .line 28
    .line 29
    .line 30
    move-result v1

    .line 31
    if-eqz v1, :cond_1

    .line 32
    .line 33
    invoke-virtual {p3}, Lwrk;->b()Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object p3

    .line 37
    sget-object v1, Lnss;->f:Lnss;

    .line 38
    .line 39
    invoke-static {p3, v1}, Landroid/util/Pair;->create(Ljava/lang/Object;Ljava/lang/Object;)Landroid/util/Pair;

    .line 40
    .line 41
    .line 42
    move-result-object p3

    .line 43
    goto :goto_0

    .line 44
    :cond_1
    iget-object p3, p1, Lnsv;->c:Lwrk;

    .line 45
    .line 46
    invoke-virtual {p3}, Lwrk;->f()Z

    .line 47
    .line 48
    .line 49
    move-result v1

    .line 50
    if-eqz v1, :cond_2

    .line 51
    .line 52
    invoke-virtual {p3}, Lwrk;->b()Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object p3

    .line 56
    sget-object v1, Lnss;->b:Lnss;

    .line 57
    .line 58
    invoke-static {p3, v1}, Landroid/util/Pair;->create(Ljava/lang/Object;Ljava/lang/Object;)Landroid/util/Pair;

    .line 59
    .line 60
    .line 61
    move-result-object p3

    .line 62
    goto :goto_0

    .line 63
    :cond_2
    const/4 p3, 0x0

    .line 64
    :goto_0
    if-eqz p3, :cond_3

    .line 65
    .line 66
    new-instance v0, Lorv;

    .line 67
    .line 68
    invoke-direct {v0}, Lorv;-><init>()V

    .line 69
    .line 70
    .line 71
    new-instance v1, Lgnr;

    .line 72
    .line 73
    const/16 v2, 0xd

    .line 74
    .line 75
    invoke-direct {v1, p0, p1, p3, v2}, Lgnr;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 76
    .line 77
    .line 78
    invoke-virtual {v0, v1}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 79
    .line 80
    .line 81
    new-instance v1, Lgnr;

    .line 82
    .line 83
    const/16 v2, 0xe

    .line 84
    .line 85
    invoke-direct {v1, p0, p1, p3, v2}, Lgnr;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {v0, v1}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 89
    .line 90
    .line 91
    sget-object p1, Lnqi;->b:Lnqi;

    .line 92
    .line 93
    iput-object p1, v0, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 94
    .line 95
    iput-object p2, v0, Lorv;->b:Lcdh;

    .line 96
    .line 97
    sget-object p1, Lcdb;->c:Lcdb;

    .line 98
    .line 99
    iput-object p1, v0, Lorv;->c:Lcdb;

    .line 100
    .line 101
    invoke-virtual {v0}, Lorv;->a()Lorh;

    .line 102
    .line 103
    .line 104
    move-result-object p1

    .line 105
    iput-object p1, p0, Lnwi;->u:Lorh;

    .line 106
    .line 107
    iget-object p1, p3, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 108
    .line 109
    check-cast p1, Lorm;

    .line 110
    .line 111
    iget-object p0, p0, Lnwi;->u:Lorh;

    .line 112
    .line 113
    invoke-virtual {p1, p0}, Lorm;->E(Lorh;)V

    .line 114
    .line 115
    .line 116
    goto :goto_2

    .line 117
    :cond_3
    sget-object p1, Lwpr;->a:Lwpr;

    .line 118
    .line 119
    invoke-virtual {p0, p1, v0}, Lnwi;->c(Lwrk;Lwyx;)V

    .line 120
    .line 121
    .line 122
    goto :goto_2

    .line 123
    :cond_4
    invoke-virtual {p0}, Lnwi;->b()V

    .line 124
    .line 125
    .line 126
    iget-object p3, p1, Lnsv;->d:Lwrk;

    .line 127
    .line 128
    invoke-virtual {p3}, Lwrk;->f()Z

    .line 129
    .line 130
    .line 131
    move-result v1

    .line 132
    const/4 v2, 0x0

    .line 133
    const/4 v3, 0x1

    .line 134
    if-eqz v1, :cond_5

    .line 135
    .line 136
    invoke-virtual {p3}, Lwrk;->b()Ljava/lang/Object;

    .line 137
    .line 138
    .line 139
    move-result-object p1

    .line 140
    sget-object p3, Lnss;->f:Lnss;

    .line 141
    .line 142
    check-cast p1, Lorm;

    .line 143
    .line 144
    invoke-direct {p0, p1, p2, p3}, Lnwi;->k(Lorm;Lcdh;Lnss;)V

    .line 145
    .line 146
    .line 147
    goto :goto_1

    .line 148
    :cond_5
    iget-object p1, p1, Lnsv;->c:Lwrk;

    .line 149
    .line 150
    invoke-virtual {p1}, Lwrk;->f()Z

    .line 151
    .line 152
    .line 153
    move-result p3

    .line 154
    if-eqz p3, :cond_6

    .line 155
    .line 156
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 157
    .line 158
    .line 159
    move-result-object p1

    .line 160
    sget-object p3, Lnss;->b:Lnss;

    .line 161
    .line 162
    check-cast p1, Lorm;

    .line 163
    .line 164
    invoke-direct {p0, p1, p2, p3}, Lnwi;->k(Lorm;Lcdh;Lnss;)V

    .line 165
    .line 166
    .line 167
    goto :goto_1

    .line 168
    :cond_6
    move v3, v2

    .line 169
    :goto_1
    invoke-direct {p0, v3}, Lnwi;->j(I)I

    .line 170
    .line 171
    .line 172
    move-result p1

    .line 173
    invoke-virtual {v0}, Lwyx;->size()I

    .line 174
    .line 175
    .line 176
    move-result p2

    .line 177
    invoke-static {p2, p1}, Ljava/lang/Math;->min(II)I

    .line 178
    .line 179
    .line 180
    move-result p1

    .line 181
    invoke-virtual {v0, v2, p1}, Lwyx;->c(II)Lwyx;

    .line 182
    .line 183
    .line 184
    move-result-object p1

    .line 185
    iget-object p2, p0, Lnwi;->g:Lreh;

    .line 186
    .line 187
    new-instance p3, Lnta;

    .line 188
    .line 189
    const/16 v0, 0xb

    .line 190
    .line 191
    invoke-direct {p3, v0}, Lnta;-><init>(I)V

    .line 192
    .line 193
    .line 194
    invoke-static {p1, p3}, Lwcs;->aw(Ljava/lang/Iterable;Lwqz;)Ljava/lang/Iterable;

    .line 195
    .line 196
    .line 197
    move-result-object p1

    .line 198
    const-class p3, Lnxc;

    .line 199
    .line 200
    invoke-virtual {p2, p3, p1}, Lreh;->G(Ljava/lang/Class;Ljava/lang/Iterable;)V

    .line 201
    .line 202
    .line 203
    iget-object p1, p0, Lnwi;->e:Lnvu;

    .line 204
    .line 205
    invoke-virtual {p1}, Lnvu;->d()Z

    .line 206
    .line 207
    .line 208
    move-result p1

    .line 209
    if-eqz p1, :cond_7

    .line 210
    .line 211
    iget-object p0, p0, Lnwi;->g:Lreh;

    .line 212
    .line 213
    sget-object p1, Lnwy;->a:Lnwy;

    .line 214
    .line 215
    invoke-virtual {p0, p1}, Lreh;->F(Ljava/lang/Object;)V

    .line 216
    .line 217
    .line 218
    :cond_7
    :goto_2
    return-void
.end method
