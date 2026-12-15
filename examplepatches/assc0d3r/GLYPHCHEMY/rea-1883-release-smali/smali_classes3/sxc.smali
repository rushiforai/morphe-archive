.class public final Lsxc;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static final a(Ljava/lang/Long;Ljava/lang/Long;Landroid/os/health/HealthStats;Luvj;I)Luvv;
    .locals 18

    move-object/from16 v0, p2

    move-object/from16 v1, p3

    .line 1
    new-instance v2, Luvv;

    sget-object v3, Ladpl;->a:Ladpl;

    .line 2
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    move-result-object v3

    check-cast v3, Lzbk;

    const/16 v4, 0x2711

    .line 3
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    const-wide/16 v6, 0x0

    cmp-long v8, v4, v6

    const/4 v9, 0x1

    if-eqz v8, :cond_0

    .line 4
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v8, v3, Lzbk;->b:Laaxe;

    .line 5
    check-cast v8, Ladpl;

    iget v10, v8, Ladpl;->b:I

    or-int/2addr v10, v9

    iput v10, v8, Ladpl;->b:I

    iput-wide v4, v8, Ladpl;->d:J

    :cond_0
    const/16 v4, 0x2712

    .line 6
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v8, v4, v6

    const/4 v10, 0x2

    if-eqz v8, :cond_1

    .line 7
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v8, v3, Lzbk;->b:Laaxe;

    .line 8
    check-cast v8, Ladpl;

    iget v11, v8, Ladpl;->b:I

    or-int/2addr v11, v10

    iput v11, v8, Ladpl;->b:I

    iput-wide v4, v8, Ladpl;->e:J

    :cond_1
    const/16 v4, 0x2713

    .line 9
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v8, v4, v6

    if-eqz v8, :cond_2

    .line 10
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v8, v3, Lzbk;->b:Laaxe;

    .line 11
    check-cast v8, Ladpl;

    iget v11, v8, Ladpl;->b:I

    or-int/lit8 v11, v11, 0x4

    iput v11, v8, Ladpl;->b:I

    iput-wide v4, v8, Ladpl;->f:J

    :cond_2
    const/16 v4, 0x2714

    .line 12
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v8, v4, v6

    if-eqz v8, :cond_3

    .line 13
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v8, v3, Lzbk;->b:Laaxe;

    .line 14
    check-cast v8, Ladpl;

    iget v11, v8, Ladpl;->b:I

    or-int/lit8 v11, v11, 0x8

    iput v11, v8, Ladpl;->b:I

    iput-wide v4, v8, Ladpl;->g:J

    :cond_3
    const/16 v4, 0x2715

    .line 15
    invoke-static {v0, v4}, Ltre;->d(Landroid/os/health/HealthStats;I)Ljava/util/List;

    move-result-object v4

    invoke-virtual {v3, v4}, Lzbk;->n(Ljava/lang/Iterable;)V

    const/16 v4, 0x2716

    .line 16
    invoke-static {v0, v4}, Ltre;->d(Landroid/os/health/HealthStats;I)Ljava/util/List;

    move-result-object v4

    invoke-virtual {v3, v4}, Lzbk;->o(Ljava/lang/Iterable;)V

    const/16 v4, 0x2717

    .line 17
    invoke-static {v0, v4}, Ltre;->d(Landroid/os/health/HealthStats;I)Ljava/util/List;

    move-result-object v4

    invoke-virtual {v3, v4}, Lzbk;->p(Ljava/lang/Iterable;)V

    const/16 v4, 0x2718

    .line 18
    invoke-static {v0, v4}, Ltre;->d(Landroid/os/health/HealthStats;I)Ljava/util/List;

    move-result-object v4

    invoke-virtual {v3, v4}, Lzbk;->m(Ljava/lang/Iterable;)V

    const/16 v4, 0x2719

    .line 19
    invoke-static {v0, v4}, Ltre;->d(Landroid/os/health/HealthStats;I)Ljava/util/List;

    move-result-object v4

    invoke-virtual {v3, v4}, Lzbk;->l(Ljava/lang/Iterable;)V

    const/16 v4, 0x271a

    .line 20
    invoke-static {v0, v4}, Ltre;->d(Landroid/os/health/HealthStats;I)Ljava/util/List;

    move-result-object v4

    invoke-virtual {v3, v4}, Lzbk;->h(Ljava/lang/Iterable;)V

    const/16 v4, 0x271b

    .line 21
    invoke-static {v0, v4}, Ltre;->g(Landroid/os/health/HealthStats;I)Ladpk;

    move-result-object v4

    if-eqz v4, :cond_4

    .line 22
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v5, v3, Lzbk;->b:Laaxe;

    .line 23
    check-cast v5, Ladpl;

    .line 24
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v4, v5, Ladpl;->n:Ladpk;

    iget v4, v5, Ladpl;->b:I

    or-int/lit8 v4, v4, 0x10

    iput v4, v5, Ladpl;->b:I

    :cond_4
    const/16 v4, 0x271c

    .line 25
    invoke-static {v0, v4}, Ltre;->d(Landroid/os/health/HealthStats;I)Ljava/util/List;

    move-result-object v4

    invoke-virtual {v3, v4}, Lzbk;->i(Ljava/lang/Iterable;)V

    sget-object v4, Luvr;->a:Luvr;

    const/16 v5, 0x271e

    .line 26
    invoke-static {v0, v5}, Ltre;->e(Landroid/os/health/HealthStats;I)Ljava/util/Map;

    move-result-object v5

    invoke-virtual {v4, v5}, Luvs;->e(Ljava/util/Map;)Ljava/util/List;

    move-result-object v4

    invoke-virtual {v3, v4}, Lzbk;->k(Ljava/lang/Iterable;)V

    sget-object v4, Luvq;->a:Luvq;

    const/16 v5, 0x271f

    .line 27
    invoke-static {v0, v5}, Ltre;->e(Landroid/os/health/HealthStats;I)Ljava/util/Map;

    move-result-object v5

    invoke-virtual {v4, v5}, Luvs;->e(Ljava/util/Map;)Ljava/util/List;

    move-result-object v4

    invoke-virtual {v3, v4}, Lzbk;->j(Ljava/lang/Iterable;)V

    const/16 v4, 0x2720

    .line 28
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v8, v4, v6

    if-eqz v8, :cond_5

    .line 29
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v8, v3, Lzbk;->b:Laaxe;

    .line 30
    check-cast v8, Ladpl;

    iget v11, v8, Ladpl;->b:I

    or-int/lit8 v11, v11, 0x20

    iput v11, v8, Ladpl;->b:I

    iput-wide v4, v8, Ladpl;->s:J

    :cond_5
    const/16 v4, 0x2721

    .line 31
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v8, v4, v6

    if-eqz v8, :cond_6

    .line 32
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v8, v3, Lzbk;->b:Laaxe;

    .line 33
    check-cast v8, Ladpl;

    iget v11, v8, Ladpl;->b:I

    or-int/lit8 v11, v11, 0x40

    iput v11, v8, Ladpl;->b:I

    iput-wide v4, v8, Ladpl;->t:J

    :cond_6
    const/16 v4, 0x2722

    .line 34
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v8, v4, v6

    if-eqz v8, :cond_7

    .line 35
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v8, v3, Lzbk;->b:Laaxe;

    .line 36
    check-cast v8, Ladpl;

    iget v11, v8, Ladpl;->b:I

    or-int/lit16 v11, v11, 0x80

    iput v11, v8, Ladpl;->b:I

    iput-wide v4, v8, Ladpl;->u:J

    :cond_7
    const/16 v4, 0x2723

    .line 37
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v8, v4, v6

    if-eqz v8, :cond_8

    .line 38
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v8, v3, Lzbk;->b:Laaxe;

    .line 39
    check-cast v8, Ladpl;

    iget v11, v8, Ladpl;->b:I

    or-int/lit16 v11, v11, 0x100

    iput v11, v8, Ladpl;->b:I

    iput-wide v4, v8, Ladpl;->v:J

    :cond_8
    const/16 v4, 0x2724

    .line 40
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v8, v4, v6

    if-eqz v8, :cond_9

    .line 41
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v8, v3, Lzbk;->b:Laaxe;

    .line 42
    check-cast v8, Ladpl;

    iget v11, v8, Ladpl;->b:I

    or-int/lit16 v11, v11, 0x200

    iput v11, v8, Ladpl;->b:I

    iput-wide v4, v8, Ladpl;->w:J

    :cond_9
    const/16 v4, 0x2725

    .line 43
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v8, v4, v6

    if-eqz v8, :cond_a

    .line 44
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v8, v3, Lzbk;->b:Laaxe;

    .line 45
    check-cast v8, Ladpl;

    iget v11, v8, Ladpl;->b:I

    or-int/lit16 v11, v11, 0x400

    iput v11, v8, Ladpl;->b:I

    iput-wide v4, v8, Ladpl;->x:J

    :cond_a
    const/16 v4, 0x2726

    .line 46
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v8, v4, v6

    if-eqz v8, :cond_b

    .line 47
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v8, v3, Lzbk;->b:Laaxe;

    .line 48
    check-cast v8, Ladpl;

    iget v11, v8, Ladpl;->b:I

    or-int/lit16 v11, v11, 0x800

    iput v11, v8, Ladpl;->b:I

    iput-wide v4, v8, Ladpl;->y:J

    :cond_b
    const/16 v4, 0x2727

    .line 49
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v8, v4, v6

    if-eqz v8, :cond_c

    .line 50
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v8, v3, Lzbk;->b:Laaxe;

    .line 51
    check-cast v8, Ladpl;

    iget v11, v8, Ladpl;->b:I

    or-int/lit16 v11, v11, 0x1000

    iput v11, v8, Ladpl;->b:I

    iput-wide v4, v8, Ladpl;->z:J

    :cond_c
    const/16 v4, 0x2728

    .line 52
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v8, v4, v6

    if-eqz v8, :cond_d

    .line 53
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v8, v3, Lzbk;->b:Laaxe;

    .line 54
    check-cast v8, Ladpl;

    iget v11, v8, Ladpl;->b:I

    or-int/lit16 v11, v11, 0x2000

    iput v11, v8, Ladpl;->b:I

    iput-wide v4, v8, Ladpl;->A:J

    :cond_d
    const/16 v4, 0x2729

    .line 55
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v8, v4, v6

    if-eqz v8, :cond_e

    .line 56
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v8, v3, Lzbk;->b:Laaxe;

    .line 57
    check-cast v8, Ladpl;

    iget v11, v8, Ladpl;->b:I

    or-int/lit16 v11, v11, 0x4000

    iput v11, v8, Ladpl;->b:I

    iput-wide v4, v8, Ladpl;->B:J

    :cond_e
    const/16 v4, 0x272a

    .line 58
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v8, v4, v6

    const v11, 0x8000

    if-eqz v8, :cond_f

    .line 59
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v8, v3, Lzbk;->b:Laaxe;

    .line 60
    check-cast v8, Ladpl;

    iget v12, v8, Ladpl;->b:I

    or-int/2addr v12, v11

    iput v12, v8, Ladpl;->b:I

    iput-wide v4, v8, Ladpl;->C:J

    :cond_f
    const/16 v4, 0x272b

    .line 61
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v8, v4, v6

    const/high16 v12, 0x10000

    if-eqz v8, :cond_10

    .line 62
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v8, v3, Lzbk;->b:Laaxe;

    .line 63
    check-cast v8, Ladpl;

    iget v13, v8, Ladpl;->b:I

    or-int/2addr v13, v12

    iput v13, v8, Ladpl;->b:I

    iput-wide v4, v8, Ladpl;->D:J

    :cond_10
    const/16 v4, 0x272c

    .line 64
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v8, v4, v6

    const/high16 v13, 0x20000

    if-eqz v8, :cond_11

    .line 65
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v8, v3, Lzbk;->b:Laaxe;

    .line 66
    check-cast v8, Ladpl;

    iget v14, v8, Ladpl;->b:I

    or-int/2addr v14, v13

    iput v14, v8, Ladpl;->b:I

    iput-wide v4, v8, Ladpl;->E:J

    :cond_11
    const/16 v4, 0x272d

    .line 67
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v8, v4, v6

    const/high16 v14, 0x40000

    if-eqz v8, :cond_12

    .line 68
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v8, v3, Lzbk;->b:Laaxe;

    .line 69
    check-cast v8, Ladpl;

    iget v15, v8, Ladpl;->b:I

    or-int/2addr v15, v14

    iput v15, v8, Ladpl;->b:I

    iput-wide v4, v8, Ladpl;->F:J

    :cond_12
    const/16 v4, 0x272e

    .line 70
    invoke-static {v0, v4}, Ltre;->g(Landroid/os/health/HealthStats;I)Ladpk;

    move-result-object v4

    const/high16 v5, 0x80000

    if-eqz v4, :cond_13

    .line 71
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v8, v3, Lzbk;->b:Laaxe;

    .line 72
    check-cast v8, Ladpl;

    .line 73
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v4, v8, Ladpl;->G:Ladpk;

    iget v4, v8, Ladpl;->b:I

    or-int/2addr v4, v5

    iput v4, v8, Ladpl;->b:I

    :cond_13
    const/16 v4, 0x272f

    move-wide v15, v6

    move v7, v5

    .line 74
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v5

    cmp-long v4, v5, v15

    if-eqz v4, :cond_14

    .line 75
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v4, v3, Lzbk;->b:Laaxe;

    .line 76
    check-cast v4, Ladpl;

    iget v8, v4, Ladpl;->b:I

    const/high16 v17, 0x100000

    or-int v8, v8, v17

    iput v8, v4, Ladpl;->b:I

    iput-wide v5, v4, Ladpl;->H:J

    :cond_14
    const/16 v4, 0x2730

    .line 77
    invoke-static {v0, v4}, Ltre;->g(Landroid/os/health/HealthStats;I)Ladpk;

    move-result-object v4

    if-eqz v4, :cond_15

    .line 78
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v5, v3, Lzbk;->b:Laaxe;

    .line 79
    check-cast v5, Ladpl;

    .line 80
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v4, v5, Ladpl;->I:Ladpk;

    iget v4, v5, Ladpl;->b:I

    const/high16 v6, 0x200000

    or-int/2addr v4, v6

    iput v4, v5, Ladpl;->b:I

    :cond_15
    const/16 v4, 0x2731

    .line 81
    invoke-static {v0, v4}, Ltre;->g(Landroid/os/health/HealthStats;I)Ladpk;

    move-result-object v4

    if-eqz v4, :cond_16

    .line 82
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v5, v3, Lzbk;->b:Laaxe;

    .line 83
    check-cast v5, Ladpl;

    .line 84
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v4, v5, Ladpl;->J:Ladpk;

    iget v4, v5, Ladpl;->b:I

    const/high16 v6, 0x400000

    or-int/2addr v4, v6

    iput v4, v5, Ladpl;->b:I

    :cond_16
    const/16 v4, 0x2732

    .line 85
    invoke-static {v0, v4}, Ltre;->g(Landroid/os/health/HealthStats;I)Ladpk;

    move-result-object v4

    if-eqz v4, :cond_17

    .line 86
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v5, v3, Lzbk;->b:Laaxe;

    .line 87
    check-cast v5, Ladpl;

    .line 88
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v4, v5, Ladpl;->K:Ladpk;

    iget v4, v5, Ladpl;->b:I

    const/high16 v6, 0x800000

    or-int/2addr v4, v6

    iput v4, v5, Ladpl;->b:I

    :cond_17
    const/16 v4, 0x2733

    .line 89
    invoke-static {v0, v4}, Ltre;->g(Landroid/os/health/HealthStats;I)Ladpk;

    move-result-object v4

    if-eqz v4, :cond_18

    .line 90
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v5, v3, Lzbk;->b:Laaxe;

    .line 91
    check-cast v5, Ladpl;

    .line 92
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v4, v5, Ladpl;->L:Ladpk;

    iget v4, v5, Ladpl;->b:I

    const/high16 v6, 0x1000000

    or-int/2addr v4, v6

    iput v4, v5, Ladpl;->b:I

    :cond_18
    const/16 v4, 0x2734

    .line 93
    invoke-static {v0, v4}, Ltre;->g(Landroid/os/health/HealthStats;I)Ladpk;

    move-result-object v4

    if-eqz v4, :cond_19

    .line 94
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v5, v3, Lzbk;->b:Laaxe;

    .line 95
    check-cast v5, Ladpl;

    .line 96
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v4, v5, Ladpl;->M:Ladpk;

    iget v4, v5, Ladpl;->b:I

    const/high16 v6, 0x2000000

    or-int/2addr v4, v6

    iput v4, v5, Ladpl;->b:I

    :cond_19
    const/16 v4, 0x2735

    .line 97
    invoke-static {v0, v4}, Ltre;->g(Landroid/os/health/HealthStats;I)Ladpk;

    move-result-object v4

    if-eqz v4, :cond_1a

    .line 98
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v5, v3, Lzbk;->b:Laaxe;

    .line 99
    check-cast v5, Ladpl;

    .line 100
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v4, v5, Ladpl;->N:Ladpk;

    iget v4, v5, Ladpl;->b:I

    const/high16 v6, 0x4000000

    or-int/2addr v4, v6

    iput v4, v5, Ladpl;->b:I

    :cond_1a
    const/16 v4, 0x2736

    .line 101
    invoke-static {v0, v4}, Ltre;->g(Landroid/os/health/HealthStats;I)Ladpk;

    move-result-object v4

    if-eqz v4, :cond_1b

    .line 102
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v5, v3, Lzbk;->b:Laaxe;

    .line 103
    check-cast v5, Ladpl;

    .line 104
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v4, v5, Ladpl;->O:Ladpk;

    iget v4, v5, Ladpl;->b:I

    const/high16 v6, 0x8000000

    or-int/2addr v4, v6

    iput v4, v5, Ladpl;->b:I

    :cond_1b
    const/16 v4, 0x2737

    .line 105
    invoke-static {v0, v4}, Ltre;->g(Landroid/os/health/HealthStats;I)Ladpk;

    move-result-object v4

    if-eqz v4, :cond_1c

    .line 106
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v5, v3, Lzbk;->b:Laaxe;

    .line 107
    check-cast v5, Ladpl;

    .line 108
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v4, v5, Ladpl;->P:Ladpk;

    iget v4, v5, Ladpl;->b:I

    const/high16 v6, 0x10000000

    or-int/2addr v4, v6

    iput v4, v5, Ladpl;->b:I

    :cond_1c
    const/16 v4, 0x2738

    .line 109
    invoke-static {v0, v4}, Ltre;->g(Landroid/os/health/HealthStats;I)Ladpk;

    move-result-object v4

    if-eqz v4, :cond_1d

    .line 110
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v5, v3, Lzbk;->b:Laaxe;

    .line 111
    check-cast v5, Ladpl;

    .line 112
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v4, v5, Ladpl;->Q:Ladpk;

    iget v4, v5, Ladpl;->b:I

    const/high16 v6, 0x20000000

    or-int/2addr v4, v6

    iput v4, v5, Ladpl;->b:I

    :cond_1d
    const/16 v4, 0x2739

    .line 113
    invoke-static {v0, v4}, Ltre;->g(Landroid/os/health/HealthStats;I)Ladpk;

    move-result-object v4

    if-eqz v4, :cond_1e

    .line 114
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v5, v3, Lzbk;->b:Laaxe;

    .line 115
    check-cast v5, Ladpl;

    .line 116
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v4, v5, Ladpl;->R:Ladpk;

    iget v4, v5, Ladpl;->b:I

    const/high16 v6, 0x40000000    # 2.0f

    or-int/2addr v4, v6

    iput v4, v5, Ladpl;->b:I

    :cond_1e
    const/16 v4, 0x273a

    .line 117
    invoke-static {v0, v4}, Ltre;->g(Landroid/os/health/HealthStats;I)Ladpk;

    move-result-object v4

    if-eqz v4, :cond_1f

    .line 118
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v5, v3, Lzbk;->b:Laaxe;

    .line 119
    check-cast v5, Ladpl;

    .line 120
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v4, v5, Ladpl;->S:Ladpk;

    iget v4, v5, Ladpl;->b:I

    const/high16 v6, -0x80000000

    or-int/2addr v4, v6

    iput v4, v5, Ladpl;->b:I

    :cond_1f
    const/16 v4, 0x273b

    .line 121
    invoke-static {v0, v4}, Ltre;->g(Landroid/os/health/HealthStats;I)Ladpk;

    move-result-object v4

    if-eqz v4, :cond_20

    .line 122
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v5, v3, Lzbk;->b:Laaxe;

    .line 123
    check-cast v5, Ladpl;

    .line 124
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v4, v5, Ladpl;->T:Ladpk;

    iget v4, v5, Ladpl;->c:I

    or-int/2addr v4, v9

    iput v4, v5, Ladpl;->c:I

    :cond_20
    const/16 v4, 0x273c

    .line 125
    invoke-static {v0, v4}, Ltre;->g(Landroid/os/health/HealthStats;I)Ladpk;

    move-result-object v4

    if-eqz v4, :cond_21

    .line 126
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v5, v3, Lzbk;->b:Laaxe;

    .line 127
    check-cast v5, Ladpl;

    .line 128
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v4, v5, Ladpl;->U:Ladpk;

    iget v4, v5, Ladpl;->c:I

    or-int/2addr v4, v10

    iput v4, v5, Ladpl;->c:I

    :cond_21
    const/16 v4, 0x273d

    .line 129
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v6, v4, v15

    if-eqz v6, :cond_22

    .line 130
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v6, v3, Lzbk;->b:Laaxe;

    .line 131
    check-cast v6, Ladpl;

    iget v8, v6, Ladpl;->c:I

    or-int/lit8 v8, v8, 0x4

    iput v8, v6, Ladpl;->c:I

    iput-wide v4, v6, Ladpl;->V:J

    :cond_22
    const/16 v4, 0x273e

    .line 132
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v6, v4, v15

    if-eqz v6, :cond_23

    .line 133
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v6, v3, Lzbk;->b:Laaxe;

    .line 134
    check-cast v6, Ladpl;

    iget v8, v6, Ladpl;->c:I

    or-int/lit8 v8, v8, 0x8

    iput v8, v6, Ladpl;->c:I

    iput-wide v4, v6, Ladpl;->W:J

    :cond_23
    const/16 v4, 0x273f

    .line 135
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v6, v4, v15

    if-eqz v6, :cond_24

    .line 136
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v6, v3, Lzbk;->b:Laaxe;

    .line 137
    check-cast v6, Ladpl;

    iget v8, v6, Ladpl;->c:I

    or-int/lit8 v8, v8, 0x10

    iput v8, v6, Ladpl;->c:I

    iput-wide v4, v6, Ladpl;->X:J

    :cond_24
    const/16 v4, 0x2740

    .line 138
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v6, v4, v15

    if-eqz v6, :cond_25

    .line 139
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v6, v3, Lzbk;->b:Laaxe;

    .line 140
    check-cast v6, Ladpl;

    iget v8, v6, Ladpl;->c:I

    or-int/lit8 v8, v8, 0x20

    iput v8, v6, Ladpl;->c:I

    iput-wide v4, v6, Ladpl;->Y:J

    :cond_25
    const/16 v4, 0x2741

    .line 141
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v6, v4, v15

    if-eqz v6, :cond_26

    .line 142
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v6, v3, Lzbk;->b:Laaxe;

    .line 143
    check-cast v6, Ladpl;

    iget v8, v6, Ladpl;->c:I

    or-int/lit8 v8, v8, 0x40

    iput v8, v6, Ladpl;->c:I

    iput-wide v4, v6, Ladpl;->Z:J

    :cond_26
    const/16 v4, 0x2742

    .line 144
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v6, v4, v15

    if-eqz v6, :cond_27

    .line 145
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v6, v3, Lzbk;->b:Laaxe;

    .line 146
    check-cast v6, Ladpl;

    iget v8, v6, Ladpl;->c:I

    or-int/lit16 v8, v8, 0x80

    iput v8, v6, Ladpl;->c:I

    iput-wide v4, v6, Ladpl;->aa:J

    :cond_27
    const/16 v4, 0x2743

    .line 147
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v6, v4, v15

    if-eqz v6, :cond_28

    .line 148
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v6, v3, Lzbk;->b:Laaxe;

    .line 149
    check-cast v6, Ladpl;

    iget v8, v6, Ladpl;->c:I

    or-int/lit16 v8, v8, 0x100

    iput v8, v6, Ladpl;->c:I

    iput-wide v4, v6, Ladpl;->ab:J

    :cond_28
    const/16 v4, 0x2744

    .line 150
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v6, v4, v15

    if-eqz v6, :cond_29

    .line 151
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v6, v3, Lzbk;->b:Laaxe;

    .line 152
    check-cast v6, Ladpl;

    iget v8, v6, Ladpl;->c:I

    or-int/lit16 v8, v8, 0x200

    iput v8, v6, Ladpl;->c:I

    iput-wide v4, v6, Ladpl;->ac:J

    :cond_29
    const/16 v4, 0x2745

    .line 153
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v6, v4, v15

    if-eqz v6, :cond_2a

    .line 154
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v6, v3, Lzbk;->b:Laaxe;

    .line 155
    check-cast v6, Ladpl;

    iget v8, v6, Ladpl;->c:I

    or-int/lit16 v8, v8, 0x400

    iput v8, v6, Ladpl;->c:I

    iput-wide v4, v6, Ladpl;->ad:J

    :cond_2a
    const/16 v4, 0x2746

    .line 156
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v6, v4, v15

    if-eqz v6, :cond_2b

    .line 157
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v6, v3, Lzbk;->b:Laaxe;

    .line 158
    check-cast v6, Ladpl;

    iget v8, v6, Ladpl;->c:I

    or-int/lit16 v8, v8, 0x800

    iput v8, v6, Ladpl;->c:I

    iput-wide v4, v6, Ladpl;->ae:J

    :cond_2b
    const/16 v4, 0x2747

    .line 159
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v6, v4, v15

    if-eqz v6, :cond_2c

    .line 160
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v6, v3, Lzbk;->b:Laaxe;

    .line 161
    check-cast v6, Ladpl;

    iget v8, v6, Ladpl;->c:I

    or-int/lit16 v8, v8, 0x1000

    iput v8, v6, Ladpl;->c:I

    iput-wide v4, v6, Ladpl;->af:J

    :cond_2c
    const/16 v4, 0x2748

    .line 162
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v6, v4, v15

    if-eqz v6, :cond_2d

    .line 163
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v6, v3, Lzbk;->b:Laaxe;

    .line 164
    check-cast v6, Ladpl;

    iget v8, v6, Ladpl;->c:I

    or-int/lit16 v8, v8, 0x2000

    iput v8, v6, Ladpl;->c:I

    iput-wide v4, v6, Ladpl;->ag:J

    :cond_2d
    const/16 v4, 0x2749

    .line 165
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v6, v4, v15

    if-eqz v6, :cond_2e

    .line 166
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v6, v3, Lzbk;->b:Laaxe;

    .line 167
    check-cast v6, Ladpl;

    iget v8, v6, Ladpl;->c:I

    or-int/lit16 v8, v8, 0x4000

    iput v8, v6, Ladpl;->c:I

    iput-wide v4, v6, Ladpl;->ah:J

    :cond_2e
    const/16 v4, 0x274a

    .line 168
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v6, v4, v15

    if-eqz v6, :cond_2f

    .line 169
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v6, v3, Lzbk;->b:Laaxe;

    .line 170
    check-cast v6, Ladpl;

    iget v8, v6, Ladpl;->c:I

    or-int/2addr v8, v11

    iput v8, v6, Ladpl;->c:I

    iput-wide v4, v6, Ladpl;->ai:J

    :cond_2f
    const/16 v4, 0x274b

    .line 171
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v6, v4, v15

    if-eqz v6, :cond_30

    .line 172
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v6, v3, Lzbk;->b:Laaxe;

    .line 173
    check-cast v6, Ladpl;

    iget v8, v6, Ladpl;->c:I

    or-int/2addr v8, v12

    iput v8, v6, Ladpl;->c:I

    iput-wide v4, v6, Ladpl;->aj:J

    :cond_30
    const/16 v4, 0x274d

    .line 174
    invoke-static {v0, v4}, Ltre;->g(Landroid/os/health/HealthStats;I)Ladpk;

    move-result-object v4

    if-eqz v4, :cond_31

    .line 175
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v5, v3, Lzbk;->b:Laaxe;

    .line 176
    check-cast v5, Ladpl;

    .line 177
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v4, v5, Ladpl;->ak:Ladpk;

    iget v4, v5, Ladpl;->c:I

    or-int/2addr v4, v13

    iput v4, v5, Ladpl;->c:I

    :cond_31
    const/16 v4, 0x274e

    .line 178
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v6, v4, v15

    if-eqz v6, :cond_32

    .line 179
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v6, v3, Lzbk;->b:Laaxe;

    .line 180
    check-cast v6, Ladpl;

    iget v8, v6, Ladpl;->c:I

    or-int/2addr v8, v14

    iput v8, v6, Ladpl;->c:I

    iput-wide v4, v6, Ladpl;->al:J

    :cond_32
    const/16 v4, 0x274f

    .line 181
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v6, v4, v15

    if-eqz v6, :cond_33

    .line 182
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v6, v3, Lzbk;->b:Laaxe;

    .line 183
    check-cast v6, Ladpl;

    iget v8, v6, Ladpl;->c:I

    or-int/2addr v8, v7

    iput v8, v6, Ladpl;->c:I

    iput-wide v4, v6, Ladpl;->am:J

    :cond_33
    const/16 v4, 0x2750

    .line 184
    invoke-static {v0, v4}, Ltre;->c(Landroid/os/health/HealthStats;I)J

    move-result-wide v4

    cmp-long v0, v4, v15

    if-eqz v0, :cond_34

    .line 185
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v0, v3, Lzbk;->b:Laaxe;

    .line 186
    check-cast v0, Ladpl;

    iget v6, v0, Ladpl;->c:I

    const/high16 v7, 0x100000

    or-int/2addr v6, v7

    iput v6, v0, Ladpl;->c:I

    iput-wide v4, v0, Ladpl;->an:J

    .line 187
    :cond_34
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    move-result-object v0

    check-cast v0, Ladpl;

    .line 188
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    move-result-object v0

    check-cast v0, Lzbk;

    iget-object v3, v0, Lzbk;->b:Laaxe;

    .line 189
    check-cast v3, Ladpl;

    iget-object v3, v3, Ladpl;->h:Laaxu;

    invoke-static {v3}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    const/4 v3, 0x0

    move v4, v3

    :goto_0
    iget-object v5, v1, Luvj;->d:Lylb;

    iget-object v6, v0, Lzbk;->b:Laaxe;

    .line 190
    check-cast v6, Ladpl;

    iget-object v6, v6, Ladpl;->h:Laaxu;

    .line 191
    invoke-interface {v6}, Laaxu;->size()I

    move-result v6

    iget-object v5, v5, Lylb;->a:Ljava/lang/Object;

    if-ge v4, v6, :cond_35

    .line 192
    invoke-virtual {v0, v4}, Lzbk;->e(I)Ladpk;

    move-result-object v6

    check-cast v5, Luvo;

    .line 193
    invoke-virtual {v5, v9, v6}, Luvo;->c(ILadpk;)Ladpk;

    move-result-object v5

    invoke-virtual {v0, v4, v5}, Lzbk;->u(ILadpk;)V

    add-int/lit8 v4, v4, 0x1

    goto :goto_0

    :cond_35
    iget-object v4, v0, Lzbk;->b:Laaxe;

    .line 194
    check-cast v4, Ladpl;

    iget-object v4, v4, Ladpl;->i:Laaxu;

    invoke-static {v4}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    move v4, v3

    :goto_1
    iget-object v6, v0, Lzbk;->b:Laaxe;

    .line 195
    check-cast v6, Ladpl;

    iget-object v6, v6, Ladpl;->i:Laaxu;

    .line 196
    invoke-interface {v6}, Laaxu;->size()I

    move-result v6

    if-ge v4, v6, :cond_36

    .line 197
    invoke-virtual {v0, v4}, Lzbk;->f(I)Ladpk;

    move-result-object v6

    move-object v7, v5

    check-cast v7, Luvo;

    .line 198
    invoke-virtual {v7, v9, v6}, Luvo;->c(ILadpk;)Ladpk;

    move-result-object v6

    invoke-virtual {v0, v4, v6}, Lzbk;->v(ILadpk;)V

    add-int/lit8 v4, v4, 0x1

    goto :goto_1

    :cond_36
    iget-object v4, v0, Lzbk;->b:Laaxe;

    .line 199
    check-cast v4, Ladpl;

    iget-object v4, v4, Ladpl;->j:Laaxu;

    invoke-static {v4}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    move v4, v3

    :goto_2
    iget-object v6, v0, Lzbk;->b:Laaxe;

    .line 200
    check-cast v6, Ladpl;

    iget-object v6, v6, Ladpl;->j:Laaxu;

    .line 201
    invoke-interface {v6}, Laaxu;->size()I

    move-result v6

    if-ge v4, v6, :cond_37

    .line 202
    invoke-virtual {v0, v4}, Lzbk;->g(I)Ladpk;

    move-result-object v6

    move-object v7, v5

    check-cast v7, Luvo;

    .line 203
    invoke-virtual {v7, v9, v6}, Luvo;->c(ILadpk;)Ladpk;

    move-result-object v6

    invoke-virtual {v0, v4, v6}, Lzbk;->w(ILadpk;)V

    add-int/lit8 v4, v4, 0x1

    goto :goto_2

    :cond_37
    iget-object v4, v0, Lzbk;->b:Laaxe;

    .line 204
    check-cast v4, Ladpl;

    iget-object v4, v4, Ladpl;->k:Laaxu;

    invoke-static {v4}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    move v4, v3

    :goto_3
    iget-object v6, v0, Lzbk;->b:Laaxe;

    .line 205
    check-cast v6, Ladpl;

    iget-object v6, v6, Ladpl;->k:Laaxu;

    .line 206
    invoke-interface {v6}, Laaxu;->size()I

    move-result v6

    if-ge v4, v6, :cond_38

    .line 207
    invoke-virtual {v0, v4}, Lzbk;->d(I)Ladpk;

    move-result-object v6

    move-object v7, v5

    check-cast v7, Luvo;

    .line 208
    invoke-virtual {v7, v9, v6}, Luvo;->c(ILadpk;)Ladpk;

    move-result-object v6

    invoke-virtual {v0, v4, v6}, Lzbk;->t(ILadpk;)V

    add-int/lit8 v4, v4, 0x1

    goto :goto_3

    :cond_38
    iget-object v4, v0, Lzbk;->b:Laaxe;

    .line 209
    check-cast v4, Ladpl;

    iget-object v4, v4, Ladpl;->l:Laaxu;

    invoke-static {v4}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    move v4, v3

    :goto_4
    iget-object v6, v0, Lzbk;->b:Laaxe;

    .line 210
    check-cast v6, Ladpl;

    iget-object v6, v6, Ladpl;->l:Laaxu;

    .line 211
    invoke-interface {v6}, Laaxu;->size()I

    move-result v6

    if-ge v4, v6, :cond_39

    .line 212
    invoke-virtual {v0, v4}, Lzbk;->c(I)Ladpk;

    move-result-object v6

    move-object v7, v5

    check-cast v7, Luvo;

    .line 213
    invoke-virtual {v7, v10, v6}, Luvo;->c(ILadpk;)Ladpk;

    move-result-object v6

    invoke-virtual {v0, v4, v6}, Lzbk;->s(ILadpk;)V

    add-int/lit8 v4, v4, 0x1

    goto :goto_4

    :cond_39
    iget-object v4, v0, Lzbk;->b:Laaxe;

    .line 214
    check-cast v4, Ladpl;

    iget-object v4, v4, Ladpl;->m:Laaxu;

    invoke-static {v4}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    move v4, v3

    :goto_5
    iget-object v6, v0, Lzbk;->b:Laaxe;

    .line 215
    check-cast v6, Ladpl;

    iget-object v6, v6, Ladpl;->m:Laaxu;

    .line 216
    invoke-interface {v6}, Laaxu;->size()I

    move-result v6

    if-ge v4, v6, :cond_3a

    .line 217
    invoke-virtual {v0, v4}, Lzbk;->a(I)Ladpk;

    move-result-object v6

    move-object v7, v5

    check-cast v7, Luvo;

    const/4 v8, 0x3

    .line 218
    invoke-virtual {v7, v8, v6}, Luvo;->c(ILadpk;)Ladpk;

    move-result-object v6

    invoke-virtual {v0, v4, v6}, Lzbk;->q(ILadpk;)V

    add-int/lit8 v4, v4, 0x1

    goto :goto_5

    :cond_3a
    iget-object v4, v0, Lzbk;->b:Laaxe;

    .line 219
    check-cast v4, Ladpl;

    iget-object v4, v4, Ladpl;->o:Laaxu;

    invoke-static {v4}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    :goto_6
    iget-object v4, v0, Lzbk;->b:Laaxe;

    .line 220
    check-cast v4, Ladpl;

    iget-object v4, v4, Ladpl;->o:Laaxu;

    .line 221
    invoke-interface {v4}, Laaxu;->size()I

    move-result v4

    if-ge v3, v4, :cond_3b

    .line 222
    invoke-virtual {v0, v3}, Lzbk;->b(I)Ladpk;

    move-result-object v4

    move-object v6, v5

    check-cast v6, Luvo;

    const/4 v7, 0x5

    .line 223
    invoke-virtual {v6, v7, v4}, Luvo;->c(ILadpk;)Ladpk;

    move-result-object v4

    invoke-virtual {v0, v3, v4}, Lzbk;->r(ILadpk;)V

    add-int/lit8 v3, v3, 0x1

    goto :goto_6

    .line 224
    :cond_3b
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    move-result-object v0

    check-cast v0, Ladpl;

    iget-object v1, v1, Luvj;->b:Ljava/lang/String;

    const-wide/32 v3, 0x3cf558b0

    .line 225
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v4

    if-nez v1, :cond_3c

    move-wide v6, v15

    goto :goto_7

    .line 226
    :cond_3c
    invoke-virtual {v1}, Ljava/lang/String;->hashCode()I

    move-result v1

    int-to-long v6, v1

    :goto_7
    invoke-static {v6, v7}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v5

    const/4 v8, 0x0

    const/4 v9, 0x0

    const/4 v7, 0x0

    move-object/from16 v3, p1

    move/from16 v6, p4

    move-object v1, v0

    move-object v0, v2

    move-object/from16 v2, p0

    invoke-direct/range {v0 .. v9}, Luvv;-><init>(Ladpl;Ljava/lang/Long;Ljava/lang/Long;Ljava/lang/Long;Ljava/lang/Long;ILjava/lang/String;Ladpo;Ljava/lang/Integer;)V

    return-object v0
.end method

.method public static synthetic b(I)Ljava/lang/String;
    .locals 0

    .line 1
    packed-switch p0, :pswitch_data_0

    .line 2
    .line 3
    .line 4
    const-string p0, "null"

    .line 5
    .line 6
    goto :goto_0

    .line 7
    :pswitch_0
    const-string p0, "UNKNOWN_IO_ERROR"

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :pswitch_1
    const-string p0, "FILE_SYSTEM_ERROR"

    .line 11
    .line 12
    goto :goto_0

    .line 13
    :pswitch_2
    const-string p0, "DISK_IO_ERROR"

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :pswitch_3
    const-string p0, "NETWORK_IO_ERROR"

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :pswitch_4
    const-string p0, "RESPONSE_CLOSE_ERROR"

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :pswitch_5
    const-string p0, "RESPONSE_OPEN_ERROR"

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :pswitch_6
    const-string p0, "REQUEST_ERROR"

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :pswitch_7
    const-string p0, "HTTP_ERROR"

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :pswitch_8
    const-string p0, "INVALID_REQUEST"

    .line 32
    .line 33
    goto :goto_0

    .line 34
    :pswitch_9
    const-string p0, "CANCELED"

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :pswitch_a
    const-string p0, "UNKNOWN"

    .line 38
    .line 39
    :goto_0
    return-object p0

    .line 40
    nop

    .line 41
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public static c()Ljava/security/KeyStore;
    .locals 2

    .line 1
    :try_start_0
    const-string v0, "AndroidKeyStore"

    .line 2
    .line 3
    invoke-static {v0}, Ljava/security/KeyStore;->getInstance(Ljava/lang/String;)Ljava/security/KeyStore;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/4 v1, 0x0

    .line 8
    invoke-virtual {v0, v1}, Ljava/security/KeyStore;->load(Ljava/security/KeyStore$LoadStoreParameter;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 9
    .line 10
    .line 11
    return-object v0

    .line 12
    :catch_0
    move-exception v0

    .line 13
    new-instance v1, Ljava/security/GeneralSecurityException;

    .line 14
    .line 15
    invoke-direct {v1, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/Throwable;)V

    .line 16
    .line 17
    .line 18
    throw v1
.end method

.method public static d(Lyhz;)Lyiy;
    .locals 1

    .line 1
    sget-object v0, Lyhz;->a:Lyhz;

    .line 2
    .line 3
    if-ne p0, v0, :cond_0

    .line 4
    .line 5
    new-instance p0, Lyir;

    .line 6
    .line 7
    const/16 v0, 0x10

    .line 8
    .line 9
    invoke-direct {p0, v0}, Lyir;-><init>(I)V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    sget-object v0, Lyhz;->b:Lyhz;

    .line 14
    .line 15
    if-ne p0, v0, :cond_1

    .line 16
    .line 17
    new-instance p0, Lyir;

    .line 18
    .line 19
    const/16 v0, 0x20

    .line 20
    .line 21
    invoke-direct {p0, v0}, Lyir;-><init>(I)V

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_1
    sget-object v0, Lyhz;->c:Lyhz;

    .line 26
    .line 27
    if-ne p0, v0, :cond_2

    .line 28
    .line 29
    new-instance p0, Lyis;

    .line 30
    .line 31
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 32
    .line 33
    .line 34
    :goto_0
    return-object p0

    .line 35
    :cond_2
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 36
    .line 37
    const-string v0, "Unrecognized HPKE AEAD identifier"

    .line 38
    .line 39
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    throw p0
.end method

.method public static e(Lyic;)Lyjb;
    .locals 2

    .line 1
    sget-object v0, Lyic;->f:Lyic;

    .line 2
    .line 3
    if-ne p0, v0, :cond_0

    .line 4
    .line 5
    new-instance p0, Lyjl;

    .line 6
    .line 7
    new-instance v0, Lwin;

    .line 8
    .line 9
    const-string v1, "HmacSha256"

    .line 10
    .line 11
    invoke-direct {v0, v1}, Lwin;-><init>(Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    const/4 v1, 0x0

    .line 15
    invoke-direct {p0, v0, v1}, Lyjl;-><init>(Lwin;I)V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    sget-object v0, Lyic;->a:Lyic;

    .line 20
    .line 21
    if-ne p0, v0, :cond_1

    .line 22
    .line 23
    sget-object p0, Lypg;->a:Lypg;

    .line 24
    .line 25
    invoke-static {p0}, Lyjl;->c(Lypg;)Lyjl;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    goto :goto_0

    .line 30
    :cond_1
    sget-object v0, Lyic;->b:Lyic;

    .line 31
    .line 32
    if-ne p0, v0, :cond_2

    .line 33
    .line 34
    sget-object p0, Lypg;->b:Lypg;

    .line 35
    .line 36
    invoke-static {p0}, Lyjl;->c(Lypg;)Lyjl;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :cond_2
    sget-object v0, Lyic;->c:Lyic;

    .line 42
    .line 43
    if-ne p0, v0, :cond_3

    .line 44
    .line 45
    sget-object p0, Lypg;->c:Lypg;

    .line 46
    .line 47
    invoke-static {p0}, Lyjl;->c(Lypg;)Lyjl;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    :goto_0
    return-object p0

    .line 52
    :cond_3
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 53
    .line 54
    const-string v0, "Unrecognized HPKE KEM identifier"

    .line 55
    .line 56
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    throw p0
.end method

.method public static f(Lyie;Ljava/lang/Integer;)Lyif;
    .locals 11

    .line 1
    const-string v0, "XWING"

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-static {v1}, Lsxc;->i(I)Z

    .line 5
    .line 6
    .line 7
    move-result v2

    .line 8
    if-eqz v2, :cond_d

    .line 9
    .line 10
    iget-object v2, p0, Lyie;->a:Lyic;

    .line 11
    .line 12
    sget-object v3, Lyic;->f:Lyic;

    .line 13
    .line 14
    invoke-virtual {v2, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    move-result v3

    .line 18
    const/4 v4, 0x0

    .line 19
    if-eqz v3, :cond_0

    .line 20
    .line 21
    const/16 v0, 0x20

    .line 22
    .line 23
    invoke-static {v0}, Lyln;->b(I)[B

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    aget-byte v1, v0, v4

    .line 28
    .line 29
    or-int/lit8 v1, v1, 0x7

    .line 30
    .line 31
    int-to-byte v1, v1

    .line 32
    aput-byte v1, v0, v4

    .line 33
    .line 34
    const/16 v1, 0x1f

    .line 35
    .line 36
    aget-byte v2, v0, v1

    .line 37
    .line 38
    and-int/lit8 v2, v2, 0x3f

    .line 39
    .line 40
    int-to-byte v3, v2

    .line 41
    aput-byte v3, v0, v1

    .line 42
    .line 43
    or-int/lit16 v2, v2, 0x80

    .line 44
    .line 45
    int-to-byte v2, v2

    .line 46
    aput-byte v2, v0, v1

    .line 47
    .line 48
    invoke-static {v0}, Lwin;->w([B)Lwin;

    .line 49
    .line 50
    .line 51
    move-result-object v1

    .line 52
    invoke-static {v0}, Ltri;->h([B)[B

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    invoke-static {v0}, Lypt;->b([B)Lypt;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    goto/16 :goto_2

    .line 61
    .line 62
    :cond_0
    sget-object v3, Lyic;->a:Lyic;

    .line 63
    .line 64
    invoke-virtual {v2, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 65
    .line 66
    .line 67
    move-result v5

    .line 68
    if-nez v5, :cond_3

    .line 69
    .line 70
    sget-object v5, Lyic;->b:Lyic;

    .line 71
    .line 72
    invoke-virtual {v2, v5}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 73
    .line 74
    .line 75
    move-result v5

    .line 76
    if-nez v5, :cond_3

    .line 77
    .line 78
    sget-object v5, Lyic;->c:Lyic;

    .line 79
    .line 80
    invoke-virtual {v2, v5}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 81
    .line 82
    .line 83
    move-result v5

    .line 84
    if-nez v5, :cond_3

    .line 85
    .line 86
    sget-object v1, Lyic;->g:Lyic;

    .line 87
    .line 88
    invoke-virtual {v2, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 89
    .line 90
    .line 91
    move-result v1

    .line 92
    if-eqz v1, :cond_2

    .line 93
    .line 94
    invoke-static {}, Lyjw;->a()Ljava/security/Provider;

    .line 95
    .line 96
    .line 97
    move-result-object v1

    .line 98
    if-eqz v1, :cond_1

    .line 99
    .line 100
    :try_start_0
    invoke-static {v0, v1}, Ljava/security/KeyPairGenerator;->getInstance(Ljava/lang/String;Ljava/security/Provider;)Ljava/security/KeyPairGenerator;

    .line 101
    .line 102
    .line 103
    move-result-object v2

    .line 104
    invoke-virtual {v2}, Ljava/security/KeyPairGenerator;->generateKeyPair()Ljava/security/KeyPair;

    .line 105
    .line 106
    .line 107
    move-result-object v2

    .line 108
    invoke-static {v0, v1}, Ljava/security/KeyFactory;->getInstance(Ljava/lang/String;Ljava/security/Provider;)Ljava/security/KeyFactory;

    .line 109
    .line 110
    .line 111
    move-result-object v0

    .line 112
    invoke-virtual {v2}, Ljava/security/KeyPair;->getPublic()Ljava/security/PublicKey;

    .line 113
    .line 114
    .line 115
    move-result-object v1

    .line 116
    const-class v3, Lyjc;

    .line 117
    .line 118
    invoke-virtual {v0, v1, v3}, Ljava/security/KeyFactory;->getKeySpec(Ljava/security/Key;Ljava/lang/Class;)Ljava/security/spec/KeySpec;

    .line 119
    .line 120
    .line 121
    move-result-object v1

    .line 122
    check-cast v1, Lyjc;

    .line 123
    .line 124
    invoke-virtual {v1}, Lyjc;->getEncoded()[B

    .line 125
    .line 126
    .line 127
    move-result-object v1

    .line 128
    invoke-static {v1}, Lypt;->b([B)Lypt;

    .line 129
    .line 130
    .line 131
    move-result-object v1

    .line 132
    invoke-virtual {v2}, Ljava/security/KeyPair;->getPrivate()Ljava/security/PrivateKey;

    .line 133
    .line 134
    .line 135
    move-result-object v2

    .line 136
    invoke-virtual {v0, v2, v3}, Ljava/security/KeyFactory;->getKeySpec(Ljava/security/Key;Ljava/lang/Class;)Ljava/security/spec/KeySpec;

    .line 137
    .line 138
    .line 139
    move-result-object v0

    .line 140
    check-cast v0, Lyjc;

    .line 141
    .line 142
    invoke-virtual {v0}, Lyjc;->getEncoded()[B

    .line 143
    .line 144
    .line 145
    move-result-object v0

    .line 146
    invoke-static {v0}, Lwin;->w([B)Lwin;

    .line 147
    .line 148
    .line 149
    move-result-object v0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 150
    move-object v10, v1

    .line 151
    move-object v1, v0

    .line 152
    move-object v0, v10

    .line 153
    goto/16 :goto_2

    .line 154
    .line 155
    :catch_0
    move-exception p0

    .line 156
    new-instance p1, Ljava/security/GeneralSecurityException;

    .line 157
    .line 158
    const-string v0, "Can\'t generate X-Wing key"

    .line 159
    .line 160
    invoke-direct {p1, v0, p0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 161
    .line 162
    .line 163
    throw p1

    .line 164
    :cond_1
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 165
    .line 166
    const-string p1, "Can\'t generate X-Wing key as Conscrypt is not available"

    .line 167
    .line 168
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 169
    .line 170
    .line 171
    throw p0

    .line 172
    :cond_2
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 173
    .line 174
    const-string p1, "Unknown KEM ID"

    .line 175
    .line 176
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 177
    .line 178
    .line 179
    throw p0

    .line 180
    :cond_3
    sget-object v0, Lyje;->a:[B

    .line 181
    .line 182
    if-ne v2, v3, :cond_4

    .line 183
    .line 184
    sget-object v0, Lypg;->a:Lypg;

    .line 185
    .line 186
    goto :goto_0

    .line 187
    :cond_4
    sget-object v0, Lyic;->b:Lyic;

    .line 188
    .line 189
    if-ne v2, v0, :cond_5

    .line 190
    .line 191
    sget-object v0, Lypg;->b:Lypg;

    .line 192
    .line 193
    goto :goto_0

    .line 194
    :cond_5
    sget-object v0, Lyic;->c:Lyic;

    .line 195
    .line 196
    if-ne v2, v0, :cond_c

    .line 197
    .line 198
    sget-object v0, Lypg;->c:Lypg;

    .line 199
    .line 200
    :goto_0
    invoke-static {v0}, Ltri;->p(Lypg;)Ljava/security/spec/ECParameterSpec;

    .line 201
    .line 202
    .line 203
    move-result-object v3

    .line 204
    invoke-static {v3}, Ltri;->m(Ljava/security/spec/ECParameterSpec;)Ljava/security/KeyPair;

    .line 205
    .line 206
    .line 207
    move-result-object v3

    .line 208
    sget-object v5, Lyph;->a:Lyph;

    .line 209
    .line 210
    invoke-virtual {v3}, Ljava/security/KeyPair;->getPublic()Ljava/security/PublicKey;

    .line 211
    .line 212
    .line 213
    move-result-object v6

    .line 214
    check-cast v6, Ljava/security/interfaces/ECPublicKey;

    .line 215
    .line 216
    invoke-interface {v6}, Ljava/security/interfaces/ECPublicKey;->getW()Ljava/security/spec/ECPoint;

    .line 217
    .line 218
    .line 219
    move-result-object v6

    .line 220
    invoke-static {v0}, Ltri;->p(Lypg;)Ljava/security/spec/ECParameterSpec;

    .line 221
    .line 222
    .line 223
    move-result-object v0

    .line 224
    invoke-virtual {v0}, Ljava/security/spec/ECParameterSpec;->getCurve()Ljava/security/spec/EllipticCurve;

    .line 225
    .line 226
    .line 227
    move-result-object v0

    .line 228
    invoke-static {v6, v0}, Lyjz;->f(Ljava/security/spec/ECPoint;Ljava/security/spec/EllipticCurve;)V

    .line 229
    .line 230
    .line 231
    invoke-static {v0}, Ltri;->l(Ljava/security/spec/EllipticCurve;)I

    .line 232
    .line 233
    .line 234
    move-result v0

    .line 235
    add-int/lit8 v0, v0, 0x7

    .line 236
    .line 237
    invoke-virtual {v5}, Lyph;->ordinal()I

    .line 238
    .line 239
    .line 240
    move-result v7

    .line 241
    div-int/lit8 v0, v0, 0x8

    .line 242
    .line 243
    if-eqz v7, :cond_b

    .line 244
    .line 245
    const/4 v8, 0x2

    .line 246
    if-eq v7, v1, :cond_9

    .line 247
    .line 248
    if-ne v7, v8, :cond_8

    .line 249
    .line 250
    shl-int/lit8 v1, v0, 0x1

    .line 251
    .line 252
    new-array v5, v1, [B

    .line 253
    .line 254
    invoke-virtual {v6}, Ljava/security/spec/ECPoint;->getAffineX()Ljava/math/BigInteger;

    .line 255
    .line 256
    .line 257
    move-result-object v7

    .line 258
    invoke-static {v7}, Ltre;->E(Ljava/math/BigInteger;)[B

    .line 259
    .line 260
    .line 261
    move-result-object v7

    .line 262
    array-length v8, v7

    .line 263
    if-le v8, v0, :cond_6

    .line 264
    .line 265
    sub-int v9, v8, v0

    .line 266
    .line 267
    invoke-static {v7, v9, v8}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 268
    .line 269
    .line 270
    move-result-object v7

    .line 271
    :cond_6
    invoke-virtual {v6}, Ljava/security/spec/ECPoint;->getAffineY()Ljava/math/BigInteger;

    .line 272
    .line 273
    .line 274
    move-result-object v6

    .line 275
    invoke-static {v6}, Ltre;->E(Ljava/math/BigInteger;)[B

    .line 276
    .line 277
    .line 278
    move-result-object v6

    .line 279
    array-length v8, v6

    .line 280
    if-le v8, v0, :cond_7

    .line 281
    .line 282
    sub-int v9, v8, v0

    .line 283
    .line 284
    invoke-static {v6, v9, v8}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 285
    .line 286
    .line 287
    move-result-object v6

    .line 288
    :cond_7
    array-length v8, v6

    .line 289
    sub-int/2addr v1, v8

    .line 290
    invoke-static {v6, v4, v5, v1, v8}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 291
    .line 292
    .line 293
    array-length v1, v7

    .line 294
    sub-int/2addr v0, v1

    .line 295
    invoke-static {v7, v4, v5, v0, v1}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 296
    .line 297
    .line 298
    goto :goto_1

    .line 299
    :cond_8
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 300
    .line 301
    invoke-virtual {v5}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 302
    .line 303
    .line 304
    move-result-object p1

    .line 305
    const-string v0, "invalid format:"

    .line 306
    .line 307
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 308
    .line 309
    .line 310
    move-result-object p1

    .line 311
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 312
    .line 313
    .line 314
    throw p0

    .line 315
    :cond_9
    add-int/2addr v0, v1

    .line 316
    new-array v5, v0, [B

    .line 317
    .line 318
    invoke-virtual {v6}, Ljava/security/spec/ECPoint;->getAffineX()Ljava/math/BigInteger;

    .line 319
    .line 320
    .line 321
    move-result-object v7

    .line 322
    invoke-static {v7}, Ltre;->E(Ljava/math/BigInteger;)[B

    .line 323
    .line 324
    .line 325
    move-result-object v7

    .line 326
    array-length v9, v7

    .line 327
    sub-int/2addr v0, v9

    .line 328
    invoke-static {v7, v4, v5, v0, v9}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 329
    .line 330
    .line 331
    invoke-virtual {v6}, Ljava/security/spec/ECPoint;->getAffineY()Ljava/math/BigInteger;

    .line 332
    .line 333
    .line 334
    move-result-object v0

    .line 335
    invoke-virtual {v0, v4}, Ljava/math/BigInteger;->testBit(I)Z

    .line 336
    .line 337
    .line 338
    move-result v0

    .line 339
    if-ne v1, v0, :cond_a

    .line 340
    .line 341
    const/4 v8, 0x3

    .line 342
    :cond_a
    aput-byte v8, v5, v4

    .line 343
    .line 344
    goto :goto_1

    .line 345
    :cond_b
    add-int/lit8 v5, v0, 0x1

    .line 346
    .line 347
    shl-int/2addr v0, v1

    .line 348
    add-int/2addr v0, v1

    .line 349
    new-array v1, v0, [B

    .line 350
    .line 351
    invoke-virtual {v6}, Ljava/security/spec/ECPoint;->getAffineX()Ljava/math/BigInteger;

    .line 352
    .line 353
    .line 354
    move-result-object v7

    .line 355
    invoke-static {v7}, Ltre;->E(Ljava/math/BigInteger;)[B

    .line 356
    .line 357
    .line 358
    move-result-object v7

    .line 359
    invoke-virtual {v6}, Ljava/security/spec/ECPoint;->getAffineY()Ljava/math/BigInteger;

    .line 360
    .line 361
    .line 362
    move-result-object v6

    .line 363
    invoke-static {v6}, Ltre;->E(Ljava/math/BigInteger;)[B

    .line 364
    .line 365
    .line 366
    move-result-object v6

    .line 367
    array-length v8, v6

    .line 368
    sub-int/2addr v0, v8

    .line 369
    invoke-static {v6, v4, v1, v0, v8}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 370
    .line 371
    .line 372
    array-length v0, v7

    .line 373
    sub-int/2addr v5, v0

    .line 374
    invoke-static {v7, v4, v1, v5, v0}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 375
    .line 376
    .line 377
    const/4 v0, 0x4

    .line 378
    aput-byte v0, v1, v4

    .line 379
    .line 380
    move-object v5, v1

    .line 381
    :goto_1
    invoke-static {v5}, Lypt;->b([B)Lypt;

    .line 382
    .line 383
    .line 384
    move-result-object v0

    .line 385
    invoke-virtual {v3}, Ljava/security/KeyPair;->getPrivate()Ljava/security/PrivateKey;

    .line 386
    .line 387
    .line 388
    move-result-object v1

    .line 389
    check-cast v1, Ljava/security/interfaces/ECPrivateKey;

    .line 390
    .line 391
    invoke-interface {v1}, Ljava/security/interfaces/ECPrivateKey;->getS()Ljava/math/BigInteger;

    .line 392
    .line 393
    .line 394
    move-result-object v1

    .line 395
    invoke-static {v2}, Lyje;->b(Lyic;)I

    .line 396
    .line 397
    .line 398
    move-result v2

    .line 399
    invoke-static {v1, v2}, Ltre;->F(Ljava/math/BigInteger;I)[B

    .line 400
    .line 401
    .line 402
    move-result-object v1

    .line 403
    invoke-static {v1}, Lwin;->w([B)Lwin;

    .line 404
    .line 405
    .line 406
    move-result-object v1

    .line 407
    :goto_2
    invoke-static {p0, v0, p1}, Lyih;->c(Lyie;Lypt;Ljava/lang/Integer;)Lyih;

    .line 408
    .line 409
    .line 410
    move-result-object p0

    .line 411
    invoke-static {p0, v1}, Lyif;->f(Lyih;Lwin;)Lyif;

    .line 412
    .line 413
    .line 414
    move-result-object p0

    .line 415
    return-object p0

    .line 416
    :cond_c
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 417
    .line 418
    const-string p1, "Unrecognized NIST HPKE KEM identifier"

    .line 419
    .line 420
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 421
    .line 422
    .line 423
    throw p0

    .line 424
    :cond_d
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 425
    .line 426
    const-string p1, "Cannot create HPKE keys in FIPS-mode."

    .line 427
    .line 428
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 429
    .line 430
    .line 431
    throw p0
.end method

.method public static g(Lyhw;Ljava/lang/Integer;)Lyhx;
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-static {v0}, Lsxc;->i(I)Z

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    if-eqz v0, :cond_3

    .line 7
    .line 8
    iget-object v0, p0, Lyhw;->b:Lyhs;

    .line 9
    .line 10
    sget-object v1, Lyhs;->a:Lyhs;

    .line 11
    .line 12
    if-ne v0, v1, :cond_0

    .line 13
    .line 14
    sget-object v0, Lyjz;->a:Ljava/security/spec/ECParameterSpec;

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    sget-object v1, Lyhs;->b:Lyhs;

    .line 18
    .line 19
    if-ne v0, v1, :cond_1

    .line 20
    .line 21
    sget-object v0, Lyjz;->b:Ljava/security/spec/ECParameterSpec;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_1
    sget-object v1, Lyhs;->c:Lyhs;

    .line 25
    .line 26
    if-ne v0, v1, :cond_2

    .line 27
    .line 28
    sget-object v0, Lyjz;->c:Ljava/security/spec/ECParameterSpec;

    .line 29
    .line 30
    :goto_0
    invoke-static {v0}, Ltri;->m(Ljava/security/spec/ECParameterSpec;)Ljava/security/KeyPair;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    invoke-virtual {v0}, Ljava/security/KeyPair;->getPublic()Ljava/security/PublicKey;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    check-cast v1, Ljava/security/interfaces/ECPublicKey;

    .line 39
    .line 40
    invoke-virtual {v0}, Ljava/security/KeyPair;->getPrivate()Ljava/security/PrivateKey;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    check-cast v0, Ljava/security/interfaces/ECPrivateKey;

    .line 45
    .line 46
    invoke-interface {v1}, Ljava/security/interfaces/ECPublicKey;->getW()Ljava/security/spec/ECPoint;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    invoke-static {p0, v1, p1}, Lyhy;->d(Lyhw;Ljava/security/spec/ECPoint;Ljava/lang/Integer;)Lyhy;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    invoke-interface {v0}, Ljava/security/interfaces/ECPrivateKey;->getS()Ljava/math/BigInteger;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    new-instance v0, Lwin;

    .line 59
    .line 60
    invoke-direct {v0, p1}, Lwin;-><init>(Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    invoke-static {p0, v0}, Lyhx;->f(Lyhy;Lwin;)Lyhx;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    return-object p0

    .line 68
    :cond_2
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 69
    .line 70
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    const-string v0, "Unsupported curve type: "

    .line 79
    .line 80
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object p1

    .line 84
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 85
    .line 86
    .line 87
    throw p0

    .line 88
    :cond_3
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 89
    .line 90
    const-string p1, "Cannot create ECIES keys in FIPS-mode."

    .line 91
    .line 92
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 93
    .line 94
    .line 95
    throw p0
.end method

.method public static final h(Lyic;Lyib;Lyhz;Lyid;)Lyie;
    .locals 1

    .line 1
    sget-object v0, Lyic;->g:Lyic;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    sget-object v0, Lyib;->a:Lyib;

    .line 10
    .line 11
    invoke-virtual {p1, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-nez v0, :cond_0

    .line 16
    .line 17
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 18
    .line 19
    const-string p1, "Only SHA256 KDF is supported with X-Wing KEM"

    .line 20
    .line 21
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    throw p0

    .line 25
    :cond_0
    new-instance v0, Lyie;

    .line 26
    .line 27
    invoke-direct {v0, p0, p1, p2, p3}, Lyie;-><init>(Lyic;Lyib;Lyhz;Lyid;)V

    .line 28
    .line 29
    .line 30
    return-object v0
.end method

.method public static i(I)Z
    .locals 6

    .line 1
    add-int/lit8 p0, p0, -0x1

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    const/4 v1, 0x0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-static {}, Lyhf;->a()Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-eqz p0, :cond_2

    .line 12
    .line 13
    :try_start_0
    const-string p0, "org.conscrypt.Conscrypt"

    .line 14
    .line 15
    invoke-static {p0}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    const-string v2, "isBoringSslFIPSBuild"

    .line 20
    .line 21
    const/4 v3, 0x0

    .line 22
    invoke-virtual {p0, v2, v3}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    invoke-virtual {p0, v3, v3}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    check-cast p0, Ljava/lang/Boolean;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :catch_0
    sget-object p0, Lyhf;->a:Ljava/util/logging/Logger;

    .line 34
    .line 35
    sget-object v2, Ljava/util/logging/Level;->INFO:Ljava/util/logging/Level;

    .line 36
    .line 37
    const-string v3, "checkConscryptIsAvailableAndUsesFipsBoringSsl"

    .line 38
    .line 39
    const-string v4, "Conscrypt is not available or does not support checking for FIPS build."

    .line 40
    .line 41
    const-string v5, "com.google.crypto.tink.config.internal.TinkFipsUtil"

    .line 42
    .line 43
    invoke-virtual {p0, v2, v5, v3, v4}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 47
    .line 48
    :goto_0
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 49
    .line 50
    .line 51
    move-result p0

    .line 52
    if-eqz p0, :cond_1

    .line 53
    .line 54
    goto :goto_1

    .line 55
    :cond_0
    invoke-static {}, Lyhf;->a()Z

    .line 56
    .line 57
    .line 58
    move-result p0

    .line 59
    if-eqz p0, :cond_2

    .line 60
    .line 61
    :cond_1
    move v0, v1

    .line 62
    :cond_2
    :goto_1
    return v0
.end method

.method public static j(Lyib;)Lwin;
    .locals 1

    .line 1
    sget-object v0, Lyib;->a:Lyib;

    .line 2
    .line 3
    if-ne p0, v0, :cond_0

    .line 4
    .line 5
    new-instance p0, Lwin;

    .line 6
    .line 7
    const-string v0, "HmacSha256"

    .line 8
    .line 9
    invoke-direct {p0, v0}, Lwin;-><init>(Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    sget-object v0, Lyib;->b:Lyib;

    .line 14
    .line 15
    if-ne p0, v0, :cond_1

    .line 16
    .line 17
    new-instance p0, Lwin;

    .line 18
    .line 19
    const-string v0, "HmacSha384"

    .line 20
    .line 21
    invoke-direct {p0, v0}, Lwin;-><init>(Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_1
    sget-object v0, Lyib;->c:Lyib;

    .line 26
    .line 27
    if-ne p0, v0, :cond_2

    .line 28
    .line 29
    new-instance p0, Lwin;

    .line 30
    .line 31
    const-string v0, "HmacSha512"

    .line 32
    .line 33
    invoke-direct {p0, v0}, Lwin;-><init>(Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    :goto_0
    return-object p0

    .line 37
    :cond_2
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 38
    .line 39
    const-string v0, "Unrecognized HPKE KDF identifier"

    .line 40
    .line 41
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    throw p0
.end method

.method public static final k(Lyhj;Lwin;Ljava/lang/Integer;)Lyhg;
    .locals 2

    .line 1
    if-eqz p0, :cond_6

    .line 2
    .line 3
    invoke-virtual {p1}, Lwin;->i()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget v1, p0, Lyhj;->a:I

    .line 8
    .line 9
    if-ne v1, v0, :cond_5

    .line 10
    .line 11
    invoke-virtual {p0}, Lyhj;->a()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    if-nez p2, :cond_0

    .line 18
    .line 19
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 20
    .line 21
    const-string p1, "Cannot create key without ID requirement with parameters with ID requirement"

    .line 22
    .line 23
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    throw p0

    .line 27
    :cond_0
    invoke-virtual {p0}, Lyhj;->a()Z

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    if-nez v0, :cond_1

    .line 32
    .line 33
    if-eqz p2, :cond_1

    .line 34
    .line 35
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 36
    .line 37
    const-string p1, "Cannot create key with ID requirement with parameters without ID requirement"

    .line 38
    .line 39
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    throw p0

    .line 43
    :cond_1
    iget-object v0, p0, Lyhj;->b:Lyhi;

    .line 44
    .line 45
    sget-object v1, Lyhi;->c:Lyhi;

    .line 46
    .line 47
    if-ne v0, v1, :cond_2

    .line 48
    .line 49
    sget-object v0, Lyks;->a:Lypt;

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_2
    sget-object v1, Lyhi;->b:Lyhi;

    .line 53
    .line 54
    if-ne v0, v1, :cond_3

    .line 55
    .line 56
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    .line 57
    .line 58
    .line 59
    move-result v0

    .line 60
    invoke-static {v0}, Lyks;->a(I)Lypt;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    goto :goto_0

    .line 65
    :cond_3
    sget-object v1, Lyhi;->a:Lyhi;

    .line 66
    .line 67
    if-ne v0, v1, :cond_4

    .line 68
    .line 69
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    .line 70
    .line 71
    .line 72
    move-result v0

    .line 73
    invoke-static {v0}, Lyks;->b(I)Lypt;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    :goto_0
    new-instance v1, Lyhg;

    .line 78
    .line 79
    invoke-direct {v1, p0, p1, v0, p2}, Lyhg;-><init>(Lyhj;Lwin;Lypt;Ljava/lang/Integer;)V

    .line 80
    .line 81
    .line 82
    return-object v1

    .line 83
    :cond_4
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 84
    .line 85
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object p1

    .line 89
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 90
    .line 91
    .line 92
    move-result-object p1

    .line 93
    const-string p2, "Unknown AesSivParameters.Variant: "

    .line 94
    .line 95
    invoke-virtual {p2, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 96
    .line 97
    .line 98
    move-result-object p1

    .line 99
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    throw p0

    .line 103
    :cond_5
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 104
    .line 105
    const-string p1, "Key size mismatch"

    .line 106
    .line 107
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 108
    .line 109
    .line 110
    throw p0

    .line 111
    :cond_6
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 112
    .line 113
    const-string p1, "Cannot build without parameters and/or key material"

    .line 114
    .line 115
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 116
    .line 117
    .line 118
    throw p0
.end method
