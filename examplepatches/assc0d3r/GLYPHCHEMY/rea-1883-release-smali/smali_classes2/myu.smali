.class public final Lmyu;
.super Lmwu;
.source "PG"


# static fields
.field public static final m:Lxhg;


# instance fields
.field public final n:Lqzm;

.field public o:Lmyt;

.field public p:Lmys;

.field public q:Z

.field public r:Lycb;

.field public final s:Lnrb;

.field private t:Lomj;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/accesspoint/impl/CustomizedOrderPersonalizeTopBarHandler"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lmyu;->m:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lnrb;)V
    .locals 2

    .line 1
    const-string v0, "usage_store_key_customized_order_personalize_top_bar"

    .line 2
    .line 3
    sget-object v1, Lmve;->g:Lomh;

    .line 4
    .line 5
    invoke-direct {p0, p1, v0, v1}, Lmwu;-><init>(Landroid/content/Context;Ljava/lang/String;Lomh;)V

    .line 6
    .line 7
    .line 8
    iput-object p2, p0, Lmyu;->s:Lnrb;

    .line 9
    .line 10
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    iput-object p1, p0, Lmyu;->n:Lqzm;

    .line 15
    .line 16
    invoke-virtual {p0}, Lmwu;->g()V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method private final x()V
    .locals 1

    .line 1
    iget-object p0, p0, Lmyu;->n:Lqzm;

    .line 2
    .line 3
    const v0, 0x7f14091a

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, v0}, Lcgm;->v(I)V

    .line 7
    .line 8
    .line 9
    const v0, 0x7f14091b

    .line 10
    .line 11
    .line 12
    invoke-virtual {p0, v0}, Lcgm;->v(I)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method private final y()V
    .locals 1

    .line 1
    iget-object v0, p0, Lmyu;->t:Lomj;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {v0}, Lomk;->l(Lomj;)V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lmyu;->t:Lomj;

    .line 10
    .line 11
    :cond_0
    return-void
.end method


# virtual methods
.method protected final d()V
    .locals 7

    .line 1
    invoke-virtual {p0}, Lmwu;->e()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lmyu;->o:Lmyt;

    .line 5
    .line 6
    iget-boolean v1, p0, Lmyu;->q:Z

    .line 7
    .line 8
    if-nez v1, :cond_1

    .line 9
    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    iget-object v1, p0, Lmyu;->n:Lqzm;

    .line 13
    .line 14
    const v2, 0x7f14091a

    .line 15
    .line 16
    .line 17
    const-wide/16 v3, -0x1

    .line 18
    .line 19
    invoke-virtual {v1, v2, v3, v4}, Lcgm;->m(IJ)J

    .line 20
    .line 21
    .line 22
    move-result-wide v5

    .line 23
    cmp-long v2, v5, v3

    .line 24
    .line 25
    const v3, 0x7f14091b

    .line 26
    .line 27
    .line 28
    const-string v4, ""

    .line 29
    .line 30
    invoke-virtual {v1, v3, v4}, Lcgm;->o(ILjava/lang/String;)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v1

    .line 34
    if-eqz v2, :cond_0

    .line 35
    .line 36
    iget-object v2, v0, Lmyt;->a:Ljava/lang/String;

    .line 37
    .line 38
    invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 39
    .line 40
    .line 41
    move-result v1

    .line 42
    if-eqz v1, :cond_0

    .line 43
    .line 44
    invoke-static {v5, v6}, Lj$/time/Instant;->ofEpochMilli(J)Lj$/time/Instant;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    new-instance v2, Llxj;

    .line 49
    .line 50
    const/16 v3, 0xe

    .line 51
    .line 52
    const/4 v4, 0x0

    .line 53
    invoke-direct {v2, p0, v0, v3, v4}, Llxj;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {p0, v1, v2}, Lmwu;->b(Lj$/time/Instant;Ljava/lang/Runnable;)V

    .line 57
    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_0
    invoke-virtual {p0, v0}, Lmyu;->v(Lmyt;)V

    .line 61
    .line 62
    .line 63
    :cond_1
    :goto_0
    return-void
.end method

.method public final i()V
    .locals 0

    .line 1
    invoke-super {p0}, Lmwu;->i()V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Lmyu;->y()V

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0}, Lmwu;->e()V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p0}, Lmyu;->r()V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method protected final j(Z)V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_0

    .line 3
    .line 4
    invoke-virtual {p0}, Lmyu;->w()V

    .line 5
    .line 6
    .line 7
    iget-object p1, p0, Lmyu;->t:Lomj;

    .line 8
    .line 9
    if-nez p1, :cond_1

    .line 10
    .line 11
    new-instance p1, Lhmt;

    .line 12
    .line 13
    const/4 v1, 0x4

    .line 14
    invoke-direct {p1, p0, v1}, Lhmt;-><init>(Ljava/lang/Object;I)V

    .line 15
    .line 16
    .line 17
    iput-object p1, p0, Lmyu;->t:Lomj;

    .line 18
    .line 19
    const/4 p0, 0x2

    .line 20
    new-array p0, p0, [Lomh;

    .line 21
    .line 22
    sget-object v1, Lmve;->m:Lomh;

    .line 23
    .line 24
    aput-object v1, p0, v0

    .line 25
    .line 26
    const/4 v0, 0x1

    .line 27
    sget-object v1, Lmve;->n:Lomh;

    .line 28
    .line 29
    aput-object v1, p0, v0

    .line 30
    .line 31
    invoke-static {p1, p0}, Lomk;->k(Lomj;[Lomh;)V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    const/4 p1, 0x0

    .line 36
    iput-object p1, p0, Lmyu;->o:Lmyt;

    .line 37
    .line 38
    iput-boolean v0, p0, Lmyu;->q:Z

    .line 39
    .line 40
    invoke-direct {p0}, Lmyu;->y()V

    .line 41
    .line 42
    .line 43
    invoke-virtual {p0}, Lmwu;->e()V

    .line 44
    .line 45
    .line 46
    iget-object p1, p0, Lmyu;->n:Lqzm;

    .line 47
    .line 48
    const v0, 0x7f140a57

    .line 49
    .line 50
    .line 51
    invoke-virtual {p1, v0}, Lcgm;->v(I)V

    .line 52
    .line 53
    .line 54
    invoke-direct {p0}, Lmyu;->x()V

    .line 55
    .line 56
    .line 57
    :cond_1
    :goto_0
    return-void
.end method

.method public final q(I)I
    .locals 0

    .line 1
    iget-object p0, p0, Lmyu;->p:Lmys;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lmys;->b:Ljava/lang/String;

    .line 6
    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    add-int/lit8 p1, p1, 0x1

    .line 10
    .line 11
    :cond_0
    return p1
.end method

.method public final r()V
    .locals 2

    .line 1
    iget-object v0, p0, Lmyu;->r:Lycb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lmyu;->r:Lycb;

    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final s(Lmyt;Ljava/lang/String;)V
    .locals 2

    .line 1
    invoke-super {p0}, Lmwu;->n()Z

    .line 2
    .line 3
    .line 4
    new-instance v0, Lmys;

    .line 5
    .line 6
    invoke-direct {v0, p1, p2}, Lmys;-><init>(Lmyt;Ljava/lang/String;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lmyu;->p:Lmys;

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Lmyu;->u(Lmyt;)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0, p1}, Lmyu;->v(Lmyt;)V

    .line 15
    .line 16
    .line 17
    iget-object p2, p0, Lmyu;->s:Lnrb;

    .line 18
    .line 19
    invoke-virtual {p2}, Lnrb;->f()V

    .line 20
    .line 21
    .line 22
    sget-object p2, Lnqi;->b:Lnqi;

    .line 23
    .line 24
    new-instance v0, Lkfv;

    .line 25
    .line 26
    const/4 v1, 0x6

    .line 27
    invoke-direct {v0, p0, p1, v1}, Lkfv;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 28
    .line 29
    .line 30
    invoke-interface {p2, v0}, Lycf;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    iput-object p1, p0, Lmyu;->r:Lycb;

    .line 35
    .line 36
    return-void
.end method

.method public final t(Lmyt;Ljava/lang/String;)V
    .locals 5

    .line 1
    sget-object v0, Lmyu;->m:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0xf1

    .line 10
    .line 11
    const-string v2, "CustomizedOrderPersonalizeTopBarHandler.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/accesspoint/impl/CustomizedOrderPersonalizeTopBarHandler"

    .line 14
    .line 15
    const-string v4, "promoteHighInvestmentFeature"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "Promote high investment feature: %s, replacedAccessPoint %s"

    .line 24
    .line 25
    invoke-virtual {p1}, Lmyt;->a()Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    invoke-interface {v0, v1, v2, p2}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    new-instance v0, Lmxf;

    .line 33
    .line 34
    new-instance v1, Lkcu;

    .line 35
    .line 36
    const/16 v2, 0x12

    .line 37
    .line 38
    invoke-direct {v1, p0, p1, p2, v2}, Lkcu;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 39
    .line 40
    .line 41
    new-instance p1, Lmap;

    .line 42
    .line 43
    const/4 p2, 0x3

    .line 44
    invoke-direct {p1, p0, p2}, Lmap;-><init>(Ljava/lang/Object;I)V

    .line 45
    .line 46
    .line 47
    invoke-direct {v0, v1, p1}, Lmxf;-><init>(Ljava/lang/Runnable;Ljava/util/function/Consumer;)V

    .line 48
    .line 49
    .line 50
    invoke-virtual {p0, v0}, Lmwu;->k(Lmws;)V

    .line 51
    .line 52
    .line 53
    return-void
.end method

.method public final u(Lmyt;)V
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lmyu;->q:Z

    .line 3
    .line 4
    new-instance v0, Lxad;

    .line 5
    .line 6
    invoke-direct {v0}, Lxad;-><init>()V

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lmyu;->n:Lqzm;

    .line 10
    .line 11
    const v1, 0x7f140a57

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0, v1}, Lqzm;->O(I)Ljava/util/Set;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    invoke-virtual {v0, v2}, Lxad;->j(Ljava/lang/Iterable;)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {p1}, Lmyt;->a()Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    invoke-virtual {v0, p1}, Lxad;->h(Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {v0}, Lxad;->g()Lxaf;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    invoke-virtual {p0, v1, p1}, Lcgm;->u(ILjava/util/Set;)V

    .line 33
    .line 34
    .line 35
    return-void
.end method

.method public final v(Lmyt;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lmyu;->b:Landroid/content/Context;

    .line 2
    .line 3
    const v1, 0x7f14091a

    .line 4
    .line 5
    .line 6
    invoke-virtual {v0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    invoke-virtual {v2}, Lj$/time/Instant;->toEpochMilli()J

    .line 15
    .line 16
    .line 17
    move-result-wide v2

    .line 18
    iget-object p0, p0, Lmyu;->n:Lqzm;

    .line 19
    .line 20
    invoke-virtual {p0, v1, v2, v3}, Lcgm;->h(Ljava/lang/String;J)V

    .line 21
    .line 22
    .line 23
    const v1, 0x7f14091b

    .line 24
    .line 25
    .line 26
    invoke-virtual {v0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    iget-object p1, p1, Lmyt;->a:Ljava/lang/String;

    .line 31
    .line 32
    invoke-virtual {p0, v0, p1}, Lcgm;->i(Ljava/lang/String;Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    return-void
.end method

.method public final w()V
    .locals 10

    .line 1
    invoke-super {p0}, Lmwu;->a()V

    .line 2
    .line 3
    .line 4
    const/4 v0, -0x1

    .line 5
    iput v0, p0, Lmwu;->l:I

    .line 6
    .line 7
    sget-object v0, Lmve;->m:Lomh;

    .line 8
    .line 9
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Ljava/lang/String;

    .line 14
    .line 15
    sget-object v1, Lmve;->n:Lomh;

    .line 16
    .line 17
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Ljava/lang/Long;

    .line 22
    .line 23
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 24
    .line 25
    .line 26
    move-result-wide v2

    .line 27
    iget-object v4, p0, Lmyu;->b:Landroid/content/Context;

    .line 28
    .line 29
    const v5, 0x7f1404a7

    .line 30
    .line 31
    .line 32
    invoke-virtual {v4, v5}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object v4

    .line 36
    invoke-virtual {v4, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 37
    .line 38
    .line 39
    move-result v4

    .line 40
    const-string v5, "CustomizedOrderPersonalizeTopBarHandler.java"

    .line 41
    .line 42
    const-string v6, "com/google/android/libraries/inputmethod/accesspoint/impl/CustomizedOrderPersonalizeTopBarHandler"

    .line 43
    .line 44
    const/4 v7, 0x0

    .line 45
    if-eqz v4, :cond_0

    .line 46
    .line 47
    const v4, 0x7f140ad1

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_0
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 52
    .line 53
    .line 54
    move-result v4

    .line 55
    if-nez v4, :cond_1

    .line 56
    .line 57
    sget-object v4, Lmyu;->m:Lxhg;

    .line 58
    .line 59
    invoke-virtual {v4}, Lxgw;->c()Lxhu;

    .line 60
    .line 61
    .line 62
    move-result-object v4

    .line 63
    check-cast v4, Lxhd;

    .line 64
    .line 65
    const-string v8, "getPromoteBannerLabel"

    .line 66
    .line 67
    const/16 v9, 0x8b

    .line 68
    .line 69
    invoke-interface {v4, v6, v8, v9, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 70
    .line 71
    .line 72
    move-result-object v4

    .line 73
    check-cast v4, Lxhd;

    .line 74
    .line 75
    const-string v8, "Unsupported high investment feature: %s"

    .line 76
    .line 77
    invoke-interface {v4, v8, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 78
    .line 79
    .line 80
    :cond_1
    move v4, v7

    .line 81
    :goto_0
    const-string v8, "updatePromotedHighInvestmentFeature"

    .line 82
    .line 83
    if-nez v4, :cond_2

    .line 84
    .line 85
    const/4 v0, 0x0

    .line 86
    iput-object v0, p0, Lmyu;->o:Lmyt;

    .line 87
    .line 88
    iput-boolean v7, p0, Lmyu;->q:Z

    .line 89
    .line 90
    invoke-direct {p0}, Lmyu;->x()V

    .line 91
    .line 92
    .line 93
    sget-object p0, Lmyu;->m:Lxhg;

    .line 94
    .line 95
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 96
    .line 97
    .line 98
    move-result-object p0

    .line 99
    check-cast p0, Lxhd;

    .line 100
    .line 101
    const/16 v0, 0x73

    .line 102
    .line 103
    invoke-interface {p0, v6, v8, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 104
    .line 105
    .line 106
    move-result-object p0

    .line 107
    check-cast p0, Lxhd;

    .line 108
    .line 109
    const-string v0, "The high investment feature is null"

    .line 110
    .line 111
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 112
    .line 113
    .line 114
    goto :goto_1

    .line 115
    :cond_2
    new-instance v4, Lmyt;

    .line 116
    .line 117
    invoke-direct {v4, v0, v2, v3}, Lmyt;-><init>(Ljava/lang/String;J)V

    .line 118
    .line 119
    .line 120
    iput-object v4, p0, Lmyu;->o:Lmyt;

    .line 121
    .line 122
    iget-object v2, p0, Lmyu;->n:Lqzm;

    .line 123
    .line 124
    const v3, 0x7f140a57

    .line 125
    .line 126
    .line 127
    invoke-virtual {v2, v3}, Lqzm;->O(I)Ljava/util/Set;

    .line 128
    .line 129
    .line 130
    move-result-object v3

    .line 131
    iget-object v4, p0, Lmyu;->o:Lmyt;

    .line 132
    .line 133
    invoke-virtual {v4}, Lmyt;->a()Ljava/lang/String;

    .line 134
    .line 135
    .line 136
    move-result-object v4

    .line 137
    invoke-interface {v3, v4}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 138
    .line 139
    .line 140
    move-result v3

    .line 141
    iput-boolean v3, p0, Lmyu;->q:Z

    .line 142
    .line 143
    sget-object v3, Lmyu;->m:Lxhg;

    .line 144
    .line 145
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 146
    .line 147
    .line 148
    move-result-object v3

    .line 149
    check-cast v3, Lxhd;

    .line 150
    .line 151
    const/16 v4, 0x79

    .line 152
    .line 153
    invoke-interface {v3, v6, v8, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 154
    .line 155
    .line 156
    move-result-object v3

    .line 157
    check-cast v3, Lxhd;

    .line 158
    .line 159
    iget-boolean v4, p0, Lmyu;->q:Z

    .line 160
    .line 161
    invoke-static {v4}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 162
    .line 163
    .line 164
    move-result-object v4

    .line 165
    const-string v5, "The high investment feature: %s, version= %d, hasPromoted %b"

    .line 166
    .line 167
    invoke-interface {v3, v5, v0, v1, v4}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 168
    .line 169
    .line 170
    const v1, 0x7f14091b

    .line 171
    .line 172
    .line 173
    const-string v3, ""

    .line 174
    .line 175
    invoke-virtual {v2, v1, v3}, Lcgm;->o(ILjava/lang/String;)Ljava/lang/String;

    .line 176
    .line 177
    .line 178
    move-result-object v1

    .line 179
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 180
    .line 181
    .line 182
    move-result v0

    .line 183
    if-nez v0, :cond_3

    .line 184
    .line 185
    invoke-direct {p0}, Lmyu;->x()V

    .line 186
    .line 187
    .line 188
    :cond_3
    :goto_1
    return-void
.end method
