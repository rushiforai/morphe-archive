.class public final Lkup;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lioe;


# instance fields
.field private final a:Lkus;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lktt;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lkus;

    .line 5
    .line 6
    invoke-direct {v0, p1, p2}, Lkus;-><init>(Landroid/content/Context;Lktt;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lkup;->a:Lkus;

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a(Laaxb;)V
    .locals 19

    move-object/from16 v1, p1

    .line 1
    const-string v2, "setUserInfo"

    invoke-virtual {v1}, Laawz;->O()V

    iget-object v0, v1, Laaxb;->b:Laaxe;

    .line 2
    check-cast v0, Labjf;

    sget-object v3, Labjf;->a:Labjf;

    iget v3, v0, Labjf;->b:I

    const/4 v4, 0x2

    or-int/2addr v3, v4

    iput v3, v0, Labjf;->b:I

    const/4 v3, 0x1

    iput-boolean v3, v0, Labjf;->d:Z

    .line 3
    sget-object v0, Labmk;->o:Laegx;

    invoke-virtual {v1, v0}, Laaxb;->g(Laegx;)Z

    move-result v5

    if-nez v5, :cond_0

    sget-object v5, Labmk;->a:Labmk;

    .line 4
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    move-result-object v5

    goto :goto_0

    .line 5
    :cond_0
    invoke-virtual {v1, v0}, Laaxb;->f(Laegx;)Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Labmk;

    invoke-virtual {v5}, Laaxe;->q()Laawz;

    move-result-object v5

    :goto_0
    move-object/from16 v6, p0

    .line 6
    iget-object v6, v6, Lkup;->a:Lkus;

    .line 7
    sget-object v7, Lsms;->t:Lomh;

    invoke-interface {v7}, Lomh;->g()Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Ljava/lang/Boolean;

    invoke-virtual {v7}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v7

    .line 8
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v8, v5, Laawz;->b:Laaxe;

    .line 9
    check-cast v8, Labmk;

    iget v9, v8, Labmk;->b:I

    or-int/lit8 v9, v9, 0x10

    iput v9, v8, Labmk;->b:I

    iput-boolean v3, v8, Labmk;->f:Z

    .line 10
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v8, v5, Laawz;->b:Laaxe;

    .line 11
    check-cast v8, Labmk;

    iget v9, v8, Labmk;->c:I

    or-int/2addr v9, v4

    iput v9, v8, Labmk;->c:I

    iput-boolean v3, v8, Labmk;->k:Z

    .line 12
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v8, v5, Laawz;->b:Laaxe;

    .line 13
    check-cast v8, Labmk;

    iget v9, v8, Labmk;->b:I

    const/high16 v10, 0x2000000

    or-int/2addr v9, v10

    iput v9, v8, Labmk;->b:I

    iput-boolean v3, v8, Labmk;->j:Z

    .line 14
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v8, v5, Laawz;->b:Laaxe;

    .line 15
    check-cast v8, Labmk;

    iget v9, v8, Labmk;->c:I

    const/high16 v10, 0x40000

    or-int/2addr v9, v10

    iput v9, v8, Labmk;->c:I

    iput-boolean v7, v8, Labmk;->l:Z

    iget-object v7, v6, Lkus;->j:Lktt;

    iget-boolean v8, v7, Lktt;->h:Z

    const/4 v9, 0x0

    if-eq v3, v8, :cond_1

    move v8, v9

    goto :goto_1

    :cond_1
    move v8, v4

    .line 16
    :goto_1
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v11, v5, Laawz;->b:Laaxe;

    .line 17
    check-cast v11, Labmk;

    iget v12, v11, Labmk;->b:I

    const v13, 0x8000

    or-int/2addr v12, v13

    iput v12, v11, Labmk;->b:I

    iput v8, v11, Labmk;->g:I

    .line 18
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v8, v5, Laawz;->b:Laaxe;

    .line 19
    check-cast v8, Labmk;

    iget v11, v8, Labmk;->c:I

    const/high16 v12, 0x200000

    or-int/2addr v11, v12

    iput v11, v8, Labmk;->c:I

    iput-boolean v3, v8, Labmk;->m:Z

    iget v8, v8, Labmk;->b:I

    and-int/2addr v8, v3

    if-nez v8, :cond_2

    .line 20
    sget-object v8, Labhr;->a:Labhr;

    .line 21
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v11, v5, Laawz;->b:Laaxe;

    .line 22
    check-cast v11, Labmk;

    .line 23
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v8, v11, Labmk;->e:Labhr;

    iget v8, v11, Labmk;->b:I

    or-int/2addr v8, v3

    iput v8, v11, Labmk;->b:I

    :cond_2
    iget-object v8, v5, Laawz;->b:Laaxe;

    .line 24
    check-cast v8, Labmk;

    iget-object v8, v8, Labmk;->e:Labhr;

    if-nez v8, :cond_3

    .line 25
    sget-object v8, Labhr;->a:Labhr;

    .line 26
    :cond_3
    invoke-virtual {v8}, Laaxe;->q()Laawz;

    move-result-object v8

    check-cast v8, Laaxb;

    .line 27
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v11, v8, Laaxb;->b:Laaxe;

    .line 28
    check-cast v11, Labhr;

    iget v12, v11, Labhr;->b:I

    or-int/lit8 v12, v12, 0x8

    iput v12, v11, Labhr;->b:I

    iput-boolean v9, v11, Labhr;->c:Z

    .line 29
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v11, v5, Laawz;->b:Laaxe;

    .line 30
    check-cast v11, Labmk;

    invoke-virtual {v8}, Laawz;->J()Laaxe;

    move-result-object v8

    check-cast v8, Labhr;

    .line 31
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v8, v11, Labmk;->e:Labhr;

    iget v8, v11, Labmk;->b:I

    or-int/2addr v8, v3

    iput v8, v11, Labmk;->b:I

    iget-boolean v8, v7, Lktt;->n:Z

    const-string v12, "S3RequestMutator.java"

    const-string v13, "com/google/android/apps/inputmethod/libs/voiceime/s3/S3RequestMutator"

    if-eqz v8, :cond_4

    .line 32
    sget-object v14, Lndf;->A:Lomh;

    .line 33
    invoke-interface {v14}, Lomh;->g()Ljava/lang/Object;

    move-result-object v14

    check-cast v14, Ljava/lang/String;

    sget-object v15, Lkus;->a:Lxin;

    invoke-virtual {v15}, Lxgw;->b()Lxhu;

    move-result-object v16

    .line 34
    move-object/from16 v9, v16

    check-cast v9, Lxij;

    move/from16 v16, v10

    const/16 v10, 0x8c

    const/high16 v17, 0x80000

    const-string v11, "setRecognizerInfo"

    invoke-interface {v9, v13, v11, v10, v12}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v9

    check-cast v9, Lxij;

    const-string v10, "[Jetson] Using Jetson S3 routing key: %s"

    invoke-interface {v9, v10, v14}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 35
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v9, v5, Laawz;->b:Laaxe;

    .line 36
    check-cast v9, Labmk;

    .line 37
    invoke-static {v14}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v10, v9, Labmk;->b:I

    or-int v10, v10, v17

    iput v10, v9, Labmk;->b:I

    iput-object v14, v9, Labmk;->h:Ljava/lang/String;

    sget-object v9, Lndf;->B:Lomh;

    .line 38
    invoke-interface {v9}, Lomh;->g()Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Ljava/lang/String;

    .line 39
    invoke-static {v9}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v10

    if-nez v10, :cond_6

    invoke-virtual {v15}, Lxgw;->b()Lxhu;

    move-result-object v10

    .line 40
    check-cast v10, Lxij;

    const/16 v14, 0x94

    invoke-interface {v10, v13, v11, v14, v12}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v10

    check-cast v10, Lxij;

    const-string v11, "[Jetson] Using Jetson S3 secondary routing key: %s"

    invoke-interface {v10, v11, v9}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 41
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v10, v5, Laawz;->b:Laaxe;

    .line 42
    check-cast v10, Labmk;

    .line 43
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v11, v10, Labmk;->b:I

    const/high16 v14, 0x400000

    or-int/2addr v11, v14

    iput v11, v10, Labmk;->b:I

    iput-object v9, v10, Labmk;->i:Ljava/lang/String;

    goto :goto_2

    :cond_4
    move/from16 v16, v10

    const/high16 v17, 0x80000

    .line 44
    sget-object v9, Lsms;->r:Lomh;

    .line 45
    invoke-interface {v9}, Lomh;->g()Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Ljava/lang/String;

    .line 46
    invoke-static {v9}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v10

    if-nez v10, :cond_5

    sget-object v10, Lsms;->s:Lomh;

    iget-object v11, v7, Lktt;->b:Lskw;

    .line 47
    invoke-static {v10, v11}, Lrfj;->o(Lomh;Lskw;)Z

    move-result v10

    if-eqz v10, :cond_5

    .line 48
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v10, v5, Laawz;->b:Laaxe;

    .line 49
    check-cast v10, Labmk;

    .line 50
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v11, v10, Labmk;->b:I

    or-int v11, v11, v17

    iput v11, v10, Labmk;->b:I

    iput-object v9, v10, Labmk;->h:Ljava/lang/String;

    goto :goto_2

    .line 51
    :cond_5
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v9, v5, Laawz;->b:Laaxe;

    .line 52
    check-cast v9, Labmk;

    iget v10, v9, Labmk;->b:I

    const v11, -0x80001

    and-int/2addr v10, v11

    iput v10, v9, Labmk;->b:I

    sget-object v10, Labmk;->a:Labmk;

    iget-object v10, v10, Labmk;->h:Ljava/lang/String;

    iput-object v10, v9, Labmk;->h:Ljava/lang/String;

    .line 53
    :cond_6
    :goto_2
    iget-object v9, v5, Laawz;->b:Laaxe;

    .line 54
    check-cast v9, Labmk;

    iget v10, v9, Labmk;->d:I

    const/high16 v11, 0x100000

    and-int/2addr v10, v11

    if-eqz v10, :cond_8

    iget-object v9, v9, Labmk;->n:Labmf;

    if-nez v9, :cond_7

    .line 55
    sget-object v9, Labmf;->a:Labmf;

    .line 56
    :cond_7
    invoke-virtual {v9}, Laaxe;->q()Laawz;

    move-result-object v9

    goto :goto_3

    .line 57
    :cond_8
    sget-object v9, Labmf;->a:Labmf;

    .line 58
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    move-result-object v9

    .line 59
    :goto_3
    sget-object v10, Lnbr;->d:Lqpc;

    .line 60
    invoke-static {v10}, Lqpg;->f(Lqpc;)Z

    move-result v10

    xor-int/2addr v10, v3

    .line 61
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v14, v9, Laawz;->b:Laaxe;

    .line 62
    check-cast v14, Labmf;

    iget v15, v14, Labmf;->b:I

    or-int/2addr v15, v4

    iput v15, v14, Labmf;->b:I

    iput-boolean v10, v14, Labmf;->c:Z

    .line 63
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v10, v5, Laawz;->b:Laaxe;

    .line 64
    check-cast v10, Labmk;

    invoke-virtual {v9}, Laawz;->J()Laaxe;

    move-result-object v9

    check-cast v9, Labmf;

    .line 65
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v9, v10, Labmk;->n:Labmf;

    iget v9, v10, Labmk;->d:I

    or-int/2addr v9, v11

    iput v9, v10, Labmk;->d:I

    .line 66
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    move-result-object v5

    check-cast v5, Labmk;

    invoke-virtual {v1, v0, v5}, Laaxb;->h(Laegx;Ljava/lang/Object;)V

    iget-object v0, v6, Lkus;->i:Landroid/content/Context;

    .line 67
    sget-object v5, Labjd;->l:Laegx;

    invoke-virtual {v1, v5}, Laaxb;->g(Laegx;)Z

    move-result v9

    const/4 v10, 0x4

    if-eqz v9, :cond_9

    .line 68
    invoke-virtual {v1, v5}, Laaxb;->f(Laegx;)Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Labjd;

    invoke-virtual {v9}, Laaxe;->q()Laawz;

    move-result-object v9

    goto :goto_4

    .line 69
    :cond_9
    sget-object v9, Labjd;->a:Labjd;

    .line 70
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    move-result-object v9

    .line 71
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v11, v9, Laawz;->b:Laaxe;

    .line 72
    check-cast v11, Labjd;

    .line 73
    const-string v14, "Android"

    invoke-static {v14}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v15, v11, Labjd;->b:I

    or-int/2addr v15, v10

    iput v15, v11, Labjd;->b:I

    iput-object v14, v11, Labjd;->c:Ljava/lang/String;

    sget-object v11, Landroid/os/Build;->DISPLAY:Ljava/lang/String;

    .line 74
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v14, v9, Laawz;->b:Laaxe;

    .line 75
    check-cast v14, Labjd;

    .line 76
    invoke-static {v11}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v15, v14, Labjd;->b:I

    or-int/lit8 v15, v15, 0x8

    iput v15, v14, Labjd;->b:I

    iput-object v11, v14, Labjd;->d:Ljava/lang/String;

    sget-object v11, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 77
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v14, v9, Laawz;->b:Laaxe;

    .line 78
    check-cast v14, Labjd;

    .line 79
    invoke-static {v11}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v15, v14, Labjd;->b:I

    or-int/lit8 v15, v15, 0x40

    iput v15, v14, Labjd;->b:I

    iput-object v11, v14, Labjd;->g:Ljava/lang/String;

    .line 80
    sget-object v11, Labjb;->a:Labjb;

    .line 81
    invoke-virtual {v11}, Laaxe;->n()Laawz;

    move-result-object v11

    iget-boolean v14, v7, Lktt;->m:Z

    .line 82
    invoke-virtual {v11}, Laawz;->O()V

    iget-object v15, v11, Laawz;->b:Laaxe;

    .line 83
    check-cast v15, Labjb;

    iget v10, v15, Labjb;->b:I

    or-int/2addr v10, v3

    iput v10, v15, Labjb;->b:I

    iput-boolean v14, v15, Labjb;->c:Z

    .line 84
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 85
    check-cast v10, Labjd;

    invoke-virtual {v11}, Laawz;->J()Laaxe;

    move-result-object v11

    check-cast v11, Labjb;

    .line 86
    invoke-static {v11}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v11, v10, Labjd;->j:Labjb;

    iget v11, v10, Labjd;->b:I

    or-int/lit16 v11, v11, 0x4000

    iput v11, v10, Labjd;->b:I

    :goto_4
    if-eqz v8, :cond_b

    .line 87
    sget-object v8, Lndf;->D:Lomh;

    .line 88
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Ljava/lang/CharSequence;

    invoke-static {v10}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v10

    if-nez v10, :cond_a

    .line 89
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Ljava/lang/String;

    move v10, v3

    goto :goto_6

    :cond_a
    move v8, v3

    goto :goto_5

    :cond_b
    const/4 v8, 0x0

    .line 90
    :goto_5
    const-string v10, "gboard"

    move-object/from16 v18, v10

    move v10, v8

    move-object/from16 v8, v18

    .line 91
    :goto_6
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v11, v9, Laawz;->b:Laaxe;

    .line 92
    check-cast v11, Labjd;

    .line 93
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v14, v11, Labjd;->b:I

    or-int/lit8 v14, v14, 0x10

    iput v14, v11, Labjd;->b:I

    iput-object v8, v11, Labjd;->e:Ljava/lang/String;

    iget-object v8, v7, Lktt;->d:Ljava/lang/String;

    if-eqz v8, :cond_c

    .line 94
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v11, v9, Laawz;->b:Laaxe;

    .line 95
    check-cast v11, Labjd;

    .line 96
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v14, v11, Labjd;->b:I

    or-int/lit16 v14, v14, 0x800

    iput v14, v11, Labjd;->b:I

    iput-object v8, v11, Labjd;->h:Ljava/lang/String;

    goto :goto_7

    .line 97
    :cond_c
    sget-object v8, Lkus;->a:Lxin;

    invoke-virtual {v8}, Lxgw;->d()Lxhu;

    move-result-object v8

    .line 98
    check-cast v8, Lxij;

    const-string v11, "setClientInfo"

    const/16 v14, 0xca

    invoke-interface {v8, v13, v11, v14, v12}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v8

    check-cast v8, Lxij;

    const-string v11, "null TriggerApplicationId provided"

    invoke-interface {v8, v11}, Lxij;->t(Ljava/lang/String;)V

    .line 99
    :goto_7
    invoke-static {v0}, Lskm;->f(Landroid/content/Context;)Ljava/lang/String;

    move-result-object v8

    .line 100
    invoke-static {v8}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v11

    const-string v14, "-1"

    if-nez v11, :cond_d

    sget-object v11, Lkus;->h:Ljava/util/regex/Pattern;

    .line 101
    invoke-virtual {v11, v8}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v8

    .line 102
    invoke-virtual {v8}, Ljava/util/regex/Matcher;->find()Z

    move-result v11

    if-eqz v11, :cond_d

    .line 103
    invoke-virtual {v8, v3}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object v8

    .line 104
    invoke-static {v8}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v11

    if-nez v11, :cond_d

    move-object v14, v8

    .line 105
    :cond_d
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v8, v9, Laawz;->b:Laaxe;

    .line 106
    check-cast v8, Labjd;

    .line 107
    invoke-static {v14}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v11, v8, Labjd;->b:I

    or-int/lit8 v11, v11, 0x20

    iput v11, v8, Labjd;->b:I

    iput-object v14, v8, Labjd;->f:Ljava/lang/String;

    .line 108
    invoke-static {v0}, Lqjq;->a(Landroid/content/Context;)Lqjq;

    .line 109
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v8, v9, Laawz;->b:Laaxe;

    .line 110
    check-cast v8, Labjd;

    iput v3, v8, Labjd;->k:I

    iget v11, v8, Labjd;->b:I

    or-int v11, v11, v16

    iput v11, v8, Labjd;->b:I

    .line 111
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    move-result-object v8

    check-cast v8, Labjd;

    invoke-virtual {v1, v5, v8}, Laaxb;->h(Laegx;Ljava/lang/Object;)V

    .line 112
    sget-object v5, Labjh;->g:Laegx;

    invoke-virtual {v1, v5}, Laaxb;->g(Laegx;)Z

    move-result v8

    if-eqz v8, :cond_e

    .line 113
    invoke-virtual {v1, v5}, Laaxb;->f(Laegx;)Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Labjh;

    invoke-virtual {v5}, Laaxe;->q()Laawz;

    move-result-object v5

    goto :goto_8

    .line 114
    :cond_e
    sget-object v5, Labjh;->a:Labjh;

    .line 115
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    move-result-object v5

    .line 116
    :goto_8
    iget-object v8, v7, Lktt;->b:Lskw;

    if-nez v8, :cond_f

    const/4 v9, 0x0

    goto :goto_a

    .line 117
    :cond_f
    sget-object v9, Lkus;->b:Lskw;

    .line 118
    invoke-virtual {v8, v9}, Lskw;->equals(Ljava/lang/Object;)Z

    move-result v9

    if-eqz v9, :cond_10

    sget-object v8, Lkus;->e:Lskw;

    goto :goto_9

    .line 119
    :cond_10
    sget-object v9, Lkus;->c:Lskw;

    .line 120
    invoke-virtual {v8, v9}, Lskw;->equals(Ljava/lang/Object;)Z

    move-result v9

    if-eqz v9, :cond_11

    sget-object v8, Lkus;->f:Lskw;

    goto :goto_9

    :cond_11
    sget-object v9, Lkus;->d:Lskw;

    .line 121
    invoke-virtual {v8, v9}, Lskw;->equals(Ljava/lang/Object;)Z

    move-result v9

    if-eqz v9, :cond_12

    sget-object v8, Lkus;->g:Lskw;

    .line 122
    :cond_12
    :goto_9
    invoke-static {v8}, Laakf;->h(Lskw;)Labjc;

    move-result-object v9

    .line 123
    :goto_a
    const-string v11, "addPrimaryLocale"

    if-nez v9, :cond_13

    sget-object v8, Lkus;->a:Lxin;

    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    move-result-object v8

    .line 124
    check-cast v8, Lxij;

    const/16 v9, 0x15b

    invoke-interface {v8, v13, v11, v9, v12}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v8

    check-cast v8, Lxij;

    const-string v9, "addPrimaryLocale() : %s => NULL"

    invoke-interface {v8, v9, v7}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    goto :goto_b

    .line 125
    :cond_13
    sget-object v14, Lkus;->a:Lxin;

    invoke-virtual {v14}, Lxgw;->b()Lxhu;

    move-result-object v14

    .line 126
    check-cast v14, Lxij;

    const/16 v15, 0x15d

    invoke-interface {v14, v13, v11, v15, v12}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v11

    check-cast v11, Lxij;

    iget-object v14, v9, Labjc;->c:Ljava/lang/String;

    const-string v15, "addPrimaryLocale() : %s => %s => %s"

    invoke-interface {v11, v15, v7, v8, v14}, Lxij;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 127
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v8, v5, Laawz;->b:Laaxe;

    .line 128
    check-cast v8, Labjh;

    .line 129
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v9, v8, Labjh;->d:Labjc;

    iget v9, v8, Labjh;->b:I

    or-int/2addr v9, v3

    iput v9, v8, Labjh;->b:I

    .line 130
    :goto_b
    iget-object v8, v7, Lktt;->c:Ljava/util/Collection;

    const-string v9, "addSecondaryLocales"

    if-eqz v8, :cond_17

    .line 131
    invoke-interface {v8}, Ljava/util/Collection;->isEmpty()Z

    move-result v11

    if-nez v11, :cond_17

    .line 132
    invoke-interface {v8}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    move-result-object v8

    :goto_c
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    move-result v11

    if-eqz v11, :cond_16

    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v11

    check-cast v11, Lskw;

    if-nez v11, :cond_14

    sget-object v11, Lkus;->a:Lxin;

    invoke-virtual {v11}, Lxgw;->d()Lxhu;

    move-result-object v11

    .line 133
    check-cast v11, Lxij;

    const/16 v14, 0x139

    invoke-interface {v11, v13, v9, v14, v12}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v11

    check-cast v11, Lxij;

    const-string v14, "addSecondaryLocales() : %s contains a NULL language tag"

    invoke-interface {v11, v14, v7}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    move/from16 v16, v3

    goto :goto_e

    .line 134
    :cond_14
    invoke-static {v11}, Laakf;->h(Lskw;)Labjc;

    move-result-object v14

    sget-object v15, Lkus;->a:Lxin;

    invoke-virtual {v15}, Lxgw;->b()Lxhu;

    move-result-object v16

    .line 135
    check-cast v16, Lxij;

    invoke-interface/range {v16 .. v16}, Lxij;->X()Z

    move-result v16

    if-eqz v16, :cond_15

    invoke-virtual {v15}, Lxgw;->b()Lxhu;

    move-result-object v15

    .line 136
    check-cast v15, Lxij;

    move/from16 v16, v3

    const/16 v3, 0x13e

    invoke-interface {v15, v13, v9, v3, v12}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v3

    check-cast v3, Lxij;

    iget-object v15, v14, Labjc;->c:Ljava/lang/String;

    const-string v4, "addSecondaryLocales() : %s => %s => %s"

    invoke-interface {v3, v4, v7, v11, v15}, Lxij;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    goto :goto_d

    :cond_15
    move/from16 v16, v3

    .line 137
    :goto_d
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v3, v5, Laawz;->b:Laaxe;

    .line 138
    check-cast v3, Labjh;

    .line 139
    invoke-static {v14}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 140
    invoke-virtual {v3}, Labjh;->b()V

    iget-object v3, v3, Labjh;->e:Laaxu;

    .line 141
    invoke-interface {v3, v14}, Laaxu;->add(Ljava/lang/Object;)Z

    :goto_e
    move/from16 v3, v16

    goto :goto_c

    :cond_16
    move/from16 v16, v3

    goto :goto_f

    :cond_17
    move/from16 v16, v3

    .line 142
    sget-object v3, Lkus;->a:Lxin;

    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    move-result-object v3

    .line 143
    check-cast v3, Lxij;

    const/16 v4, 0x134

    invoke-interface {v3, v13, v9, v4, v12}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v3

    check-cast v3, Lxij;

    const-string v4, "addSecondaryLocales() : %s => NONE"

    invoke-interface {v3, v4, v7}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    :goto_f
    sget-object v3, Lnbr;->a:Lqpc;

    .line 144
    invoke-static {v3}, Lqpg;->f(Lqpc;)Z

    move-result v3

    xor-int/lit8 v3, v3, 0x1

    .line 145
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v4, v5, Laawz;->b:Laaxe;

    .line 146
    check-cast v4, Labjh;

    iget v7, v4, Labjh;->b:I

    or-int/lit16 v7, v7, 0x800

    iput v7, v4, Labjh;->b:I

    iput-boolean v3, v4, Labjh;->f:Z

    if-eqz v10, :cond_19

    .line 147
    sget-object v3, Lndf;->E:Lomh;

    .line 148
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Ljava/lang/Boolean;

    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v3

    if-eqz v3, :cond_19

    .line 149
    :try_start_0
    invoke-static {v0}, Ltvf;->b(Landroid/content/Context;)Ltvf;

    move-result-object v0

    invoke-virtual {v0}, Ltvf;->a()Lorm;

    move-result-object v0

    .line 150
    invoke-interface {v0}, Ljava/util/concurrent/Future;->isDone()Z

    move-result v3

    if-eqz v3, :cond_18

    .line 151
    sget v3, Lxmf;->a:I

    .line 152
    sget-object v3, Lxme;->a:Lxmc;

    .line 153
    invoke-static {v0}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ltve;

    iget-object v0, v0, Ltve;->a:Ljava/lang/String;

    sget-object v4, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    invoke-interface {v3, v0, v4}, Lxmc;->b(Ljava/lang/CharSequence;Ljava/nio/charset/Charset;)Lxmb;

    move-result-object v0

    .line 154
    invoke-virtual {v0}, Lxmb;->toString()Ljava/lang/String;

    move-result-object v0

    .line 155
    sget-object v3, Labja;->a:Labja;

    .line 156
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    move-result-object v3

    check-cast v3, Laaxb;

    .line 157
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v4, v3, Laaxb;->b:Laaxe;

    .line 158
    check-cast v4, Labja;

    iget v7, v4, Labja;->b:I

    or-int/lit8 v7, v7, 0x1

    iput v7, v4, Labja;->b:I

    const/4 v7, 0x2

    iput v7, v4, Labja;->c:I

    .line 159
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v4, v3, Laaxb;->b:Laaxe;

    .line 160
    check-cast v4, Labja;

    .line 161
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v7, v4, Labja;->b:I

    or-int/lit8 v7, v7, 0x8

    iput v7, v4, Labja;->b:I

    iput-object v0, v4, Labja;->f:Ljava/lang/String;

    .line 162
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    move-result-object v0

    check-cast v0, Labja;

    .line 163
    invoke-virtual {v5, v0}, Laawz;->cO(Labja;)V

    goto :goto_10

    .line 164
    :cond_18
    sget-object v0, Lkus;->a:Lxin;

    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    move-result-object v0

    .line 165
    check-cast v0, Lxij;

    const/16 v3, 0x126

    invoke-interface {v0, v13, v2, v3, v12}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxij;

    const-string v3, "Zwieback ID not ready yet, skipping auth_token"

    invoke-interface {v0, v3}, Lxij;->t(Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_10

    :catch_0
    move-exception v0

    .line 166
    sget-object v3, Lkus;->a:Lxin;

    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    move-result-object v3

    .line 167
    check-cast v3, Lxij;

    invoke-interface {v3, v0}, Lxij;->i(Ljava/lang/Throwable;)Lxhu;

    move-result-object v0

    check-cast v0, Lxij;

    const/16 v3, 0x129

    invoke-interface {v0, v13, v2, v3, v12}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxij;

    const-string v2, "Failed to get Zwieback ID for auth_token"

    invoke-interface {v0, v2}, Lxij;->t(Ljava/lang/String;)V

    .line 168
    :cond_19
    :goto_10
    sget-object v0, Labjh;->g:Laegx;

    .line 169
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    move-result-object v2

    check-cast v2, Labjh;

    invoke-virtual {v1, v0, v2}, Laaxb;->h(Laegx;Ljava/lang/Object;)V

    iget-object v0, v6, Lkus;->j:Lktt;

    iget-boolean v0, v0, Lktt;->n:Z

    if-eqz v0, :cond_1b

    .line 170
    sget-object v2, Lndf;->D:Lomh;

    .line 171
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ljava/lang/CharSequence;

    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v2

    if-nez v2, :cond_1b

    .line 172
    sget-object v2, Lndf;->G:Lomh;

    .line 173
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ljava/lang/Boolean;

    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v2

    if-eqz v2, :cond_1b

    .line 174
    sget-object v2, Labje;->b:Laegx;

    invoke-virtual {v1, v2}, Laaxb;->f(Laegx;)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Labje;

    invoke-virtual {v3}, Laaxe;->q()Laawz;

    move-result-object v3

    check-cast v3, Laaxb;

    .line 175
    sget-object v4, Labjl;->c:Laegx;

    .line 176
    invoke-virtual {v3, v4}, Laaxb;->f(Laegx;)Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Labjl;

    invoke-virtual {v5}, Laaxe;->q()Laawz;

    move-result-object v5

    .line 177
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 178
    check-cast v7, Labjl;

    iget-object v8, v7, Labjl;->b:Laaxo;

    .line 179
    invoke-interface {v8}, Laaxo;->c()Z

    move-result v9

    if-nez v9, :cond_1a

    .line 180
    invoke-static {v8}, Laaxe;->D(Laaxo;)Laaxo;

    move-result-object v8

    iput-object v8, v7, Labjl;->b:Laaxo;

    :cond_1a
    iget-object v7, v7, Labjl;->b:Laaxo;

    const-wide/32 v8, 0x4f87a15

    .line 181
    invoke-interface {v7, v8, v9}, Laaxo;->f(J)V

    .line 182
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    move-result-object v5

    check-cast v5, Labjl;

    invoke-virtual {v3, v4, v5}, Laaxb;->h(Laegx;Ljava/lang/Object;)V

    .line 183
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    move-result-object v3

    check-cast v3, Labje;

    invoke-virtual {v1, v2, v3}, Laaxb;->h(Laegx;Ljava/lang/Object;)V

    .line 184
    :cond_1b
    iget-object v2, v6, Lkus;->i:Landroid/content/Context;

    .line 185
    invoke-static {v2}, Lkvl;->x(Landroid/content/Context;)Z

    move-result v2

    if-eqz v2, :cond_1c

    if-nez v0, :cond_1c

    move/from16 v9, v16

    goto :goto_11

    :cond_1c
    const/4 v9, 0x0

    :goto_11
    iget-object v0, v6, Lkus;->k:Lsmr;

    const/4 v2, 0x4

    .line 186
    invoke-virtual {v0, v1, v9, v2}, Lsmr;->a(Laaxb;ZI)V

    .line 187
    sget-object v0, Labjm;->a:Labjm;

    .line 188
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    move-result-object v0

    .line 189
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 190
    check-cast v2, Labjm;

    iget v3, v2, Labjm;->b:I

    or-int/lit8 v3, v3, 0x1

    iput v3, v2, Labjm;->b:I

    const/16 v3, 0x1f4

    iput v3, v2, Labjm;->c:I

    .line 191
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    move-result-object v0

    check-cast v0, Labjm;

    sget-object v2, Labjm;->d:Laegx;

    .line 192
    invoke-virtual {v1, v2, v0}, Laaxb;->h(Laegx;Ljava/lang/Object;)V

    return-void
.end method
