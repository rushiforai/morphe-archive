.class public final Lgcj;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Lgba;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/delight5/InputConnectionParser"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgcj;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lgba;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgcj;->b:Lgba;

    .line 5
    .line 6
    return-void
.end method

.method public static a(Ljava/lang/CharSequence;)I
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    move v2, v1

    .line 4
    :goto_0
    invoke-interface {p0}, Ljava/lang/CharSequence;->length()I

    .line 5
    .line 6
    .line 7
    move-result v3

    .line 8
    const/4 v4, -0x1

    .line 9
    if-ge v1, v3, :cond_3

    .line 10
    .line 11
    invoke-interface {p0, v1}, Ljava/lang/CharSequence;->charAt(I)C

    .line 12
    .line 13
    .line 14
    move-result v3

    .line 15
    if-eqz v2, :cond_0

    .line 16
    .line 17
    invoke-static {v3}, Ljava/lang/Character;->isLowSurrogate(C)Z

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    if-nez v2, :cond_2

    .line 22
    .line 23
    add-int/2addr v1, v4

    .line 24
    invoke-static {v0, v1}, Ljava/lang/Math;->max(II)I

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    goto :goto_2

    .line 29
    :cond_0
    invoke-static {v3}, Ljava/lang/Character;->isHighSurrogate(C)Z

    .line 30
    .line 31
    .line 32
    move-result v2

    .line 33
    if-eqz v2, :cond_1

    .line 34
    .line 35
    const/4 v2, 0x1

    .line 36
    goto :goto_1

    .line 37
    :cond_1
    invoke-static {v3}, Ljava/lang/Character;->isLowSurrogate(C)Z

    .line 38
    .line 39
    .line 40
    move-result v2

    .line 41
    if-nez v2, :cond_5

    .line 42
    .line 43
    :cond_2
    move v2, v0

    .line 44
    :goto_1
    add-int/lit8 v1, v1, 0x1

    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_3
    if-eqz v2, :cond_4

    .line 48
    .line 49
    invoke-interface {p0}, Ljava/lang/CharSequence;->length()I

    .line 50
    .line 51
    .line 52
    move-result p0

    .line 53
    add-int/lit8 v1, p0, -0x1

    .line 54
    .line 55
    goto :goto_2

    .line 56
    :cond_4
    move v1, v4

    .line 57
    :cond_5
    :goto_2
    return v1
.end method

.method private static c(I)Lzgb;
    .locals 5

    .line 1
    sget-object v0, Lgcj;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x75

    .line 10
    .line 11
    const-string v2, "InputConnectionParser.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/delight5/InputConnectionParser"

    .line 14
    .line 15
    const-string v4, "responseWithError"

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
    add-int/lit8 p0, p0, -0x1

    .line 24
    .line 25
    const-string v1, "responseWithError(): parse_code: %d"

    .line 26
    .line 27
    invoke-interface {v0, v1, p0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 28
    .line 29
    .line 30
    sget-object v0, Lzgb;->a:Lzgb;

    .line 31
    .line 32
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    invoke-virtual {v0}, Laawz;->O()V

    .line 37
    .line 38
    .line 39
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 40
    .line 41
    check-cast v1, Lzgb;

    .line 42
    .line 43
    iput p0, v1, Lzgb;->f:I

    .line 44
    .line 45
    iget p0, v1, Lzgb;->b:I

    .line 46
    .line 47
    or-int/lit8 p0, p0, 0x8

    .line 48
    .line 49
    iput p0, v1, Lzgb;->b:I

    .line 50
    .line 51
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    check-cast p0, Lzgb;

    .line 56
    .line 57
    return-object p0
.end method


# virtual methods
.method public final b(JLpgo;ZILgcb;)Lzgb;
    .locals 16

    move/from16 v0, p5

    move-object/from16 v1, p6

    .line 1
    invoke-virtual/range {p3 .. p3}, Lpgo;->m()Ljava/lang/CharSequence;

    move-result-object v2

    .line 2
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    move-result v3

    const/16 v4, 0x28

    if-le v3, v4, :cond_0

    const/4 v0, 0x3

    .line 3
    invoke-static {v0}, Lgcj;->c(I)Lzgb;

    move-result-object v0

    return-object v0

    .line 4
    :cond_0
    invoke-virtual/range {p3 .. p3}, Lpgo;->o()Ljava/lang/CharSequence;

    move-result-object v3

    .line 5
    invoke-virtual/range {p3 .. p3}, Lpgo;->n()Ljava/lang/CharSequence;

    move-result-object v4

    .line 6
    invoke-interface {v3}, Ljava/lang/CharSequence;->length()I

    move-result v5

    const/4 v6, 0x0

    const/4 v7, 0x1

    if-ne v5, v0, :cond_1

    move v5, v7

    goto :goto_0

    :cond_1
    move v5, v6

    .line 7
    :goto_0
    invoke-interface {v4}, Ljava/lang/CharSequence;->length()I

    move-result v8

    if-ne v8, v0, :cond_2

    move v0, v7

    goto :goto_1

    :cond_2
    move v0, v6

    .line 8
    :goto_1
    invoke-static {v2}, Lgcj;->a(Ljava/lang/CharSequence;)I

    move-result v8

    const/4 v9, 0x2

    if-gez v8, :cond_19

    .line 9
    invoke-interface {v3}, Ljava/lang/CharSequence;->length()I

    move-result v8

    const/4 v10, -0x1

    add-int/2addr v8, v10

    move v11, v6

    :goto_2
    if-ltz v8, :cond_6

    .line 10
    invoke-interface {v3, v8}, Ljava/lang/CharSequence;->charAt(I)C

    move-result v12

    if-eqz v11, :cond_3

    .line 11
    invoke-static {v12}, Ljava/lang/Character;->isHighSurrogate(C)Z

    move-result v11

    if-nez v11, :cond_5

    .line 12
    invoke-interface {v3}, Ljava/lang/CharSequence;->length()I

    move-result v11

    add-int/2addr v11, v10

    add-int/lit8 v8, v8, 0x1

    invoke-static {v11, v8}, Ljava/lang/Math;->min(II)I

    move-result v8

    goto :goto_4

    .line 13
    :cond_3
    invoke-static {v12}, Ljava/lang/Character;->isLowSurrogate(C)Z

    move-result v11

    if-eqz v11, :cond_4

    move v11, v7

    goto :goto_3

    .line 14
    :cond_4
    invoke-static {v12}, Ljava/lang/Character;->isHighSurrogate(C)Z

    move-result v11

    if-nez v11, :cond_8

    :cond_5
    move v11, v6

    :goto_3
    add-int/lit8 v8, v8, -0x1

    goto :goto_2

    :cond_6
    if-eqz v11, :cond_7

    move v8, v6

    goto :goto_4

    :cond_7
    move v8, v10

    .line 15
    :cond_8
    :goto_4
    invoke-interface {v3}, Ljava/lang/CharSequence;->length()I

    move-result v11

    if-ltz v8, :cond_9

    add-int/2addr v8, v7

    .line 16
    invoke-interface {v3, v8, v11}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    move-result-object v3

    move v5, v7

    .line 17
    :cond_9
    invoke-static {v4}, Lgcj;->a(Ljava/lang/CharSequence;)I

    move-result v8

    if-ltz v8, :cond_a

    .line 18
    invoke-interface {v4, v6, v8}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    move-result-object v4

    move v0, v7

    :cond_a
    move-object/from16 v8, p3

    iget v8, v8, Lpgo;->e:I

    move-object/from16 v11, p0

    iget-object v11, v11, Lgcj;->b:Lgba;

    .line 19
    invoke-interface {v3}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    move-result-object v3

    .line 20
    invoke-interface {v2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    move-result-object v2

    .line 21
    invoke-interface {v4}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    move-result-object v4

    .line 22
    const-string v12, "Delight5DecoderWrapper.parseInputConnection"

    invoke-static {v12}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    :try_start_0
    iget-object v12, v11, Lgba;->A:Lgcm;

    if-nez v12, :cond_b

    .line 23
    sget-object v0, Lzgb;->a:Lzgb;

    goto/16 :goto_8

    .line 24
    :cond_b
    sget-object v13, Lzga;->a:Lzga;

    .line 25
    invoke-virtual {v13}, Laaxe;->n()Laawz;

    move-result-object v13

    .line 26
    invoke-virtual {v13}, Laawz;->O()V

    iget-object v14, v13, Laawz;->b:Laaxe;

    check-cast v14, Lzga;

    .line 27
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v15, v14, Lzga;->b:I

    or-int/2addr v15, v7

    iput v15, v14, Lzga;->b:I

    iput-object v3, v14, Lzga;->c:Ljava/lang/String;

    .line 28
    invoke-virtual {v13}, Laawz;->O()V

    iget-object v14, v13, Laawz;->b:Laaxe;

    check-cast v14, Lzga;

    .line 29
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v15, v14, Lzga;->b:I

    or-int/2addr v15, v9

    iput v15, v14, Lzga;->b:I

    iput-object v2, v14, Lzga;->d:Ljava/lang/String;

    .line 30
    invoke-virtual {v13}, Laawz;->O()V

    iget-object v9, v13, Laawz;->b:Laaxe;

    check-cast v9, Lzga;

    .line 31
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v14, v9, Lzga;->b:I

    or-int/lit8 v14, v14, 0x4

    iput v14, v9, Lzga;->b:I

    iput-object v4, v9, Lzga;->e:Ljava/lang/String;

    .line 32
    invoke-virtual {v13}, Laawz;->O()V

    iget-object v9, v13, Laawz;->b:Laaxe;

    check-cast v9, Lzga;

    iget v14, v9, Lzga;->b:I

    or-int/lit8 v14, v14, 0x8

    iput v14, v9, Lzga;->b:I

    iput-boolean v5, v9, Lzga;->f:Z

    .line 33
    invoke-virtual {v13}, Laawz;->O()V

    iget-object v5, v13, Laawz;->b:Laaxe;

    check-cast v5, Lzga;

    iget v9, v5, Lzga;->b:I

    or-int/lit8 v9, v9, 0x10

    iput v9, v5, Lzga;->b:I

    iput-boolean v0, v5, Lzga;->g:Z

    .line 34
    invoke-virtual {v13}, Laawz;->O()V

    iget-object v0, v13, Laawz;->b:Laaxe;

    check-cast v0, Lzga;

    iget v5, v0, Lzga;->b:I

    or-int/lit8 v5, v5, 0x20

    iput v5, v0, Lzga;->b:I

    move/from16 v5, p4

    iput-boolean v5, v0, Lzga;->h:Z

    iget-object v0, v11, Lgba;->h:Lqhw;

    .line 35
    invoke-interface {v0}, Lqhw;->g()Lqii;

    move-result-object v0

    invoke-virtual {v12}, Lgcm;->x()I

    move-result v5

    move-wide/from16 v14, p1

    .line 36
    invoke-static {v14, v15, v12, v5, v0}, Lgba;->H(JLgcm;ILqii;)Lzej;

    move-result-object v0

    .line 37
    invoke-virtual {v13}, Laawz;->O()V

    iget-object v5, v13, Laawz;->b:Laaxe;

    check-cast v5, Lzga;

    .line 38
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v0, v5, Lzga;->i:Lzej;

    iget v0, v5, Lzga;->b:I

    or-int/lit8 v0, v0, 0x40

    iput v0, v5, Lzga;->b:I

    iget v0, v1, Lgcb;->g:I

    .line 39
    invoke-virtual {v13}, Laawz;->O()V

    iget-object v5, v13, Laawz;->b:Laaxe;

    check-cast v5, Lzga;

    add-int/lit8 v9, v0, -0x1

    if-eqz v0, :cond_18

    iput v9, v5, Lzga;->k:I

    iget v9, v5, Lzga;->b:I

    or-int/lit16 v9, v9, 0x200

    iput v9, v5, Lzga;->b:I

    if-eq v0, v7, :cond_15

    const/4 v5, 0x6

    if-eq v0, v5, :cond_15

    const/4 v5, 0x5

    if-eq v0, v5, :cond_16

    .line 40
    new-instance v0, Ljava/lang/StringBuilder;

    .line 41
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    iget v2, v1, Lgcb;->c:I

    sub-int/2addr v2, v8

    invoke-virtual {v0}, Ljava/lang/String;->length()I

    move-result v3

    invoke-static {v2, v3}, Lgba;->F(II)I

    move-result v3

    .line 42
    invoke-virtual {v0, v6, v3}, Ljava/lang/String;->codePointCount(II)I

    move-result v3

    .line 43
    invoke-virtual {v13}, Laawz;->O()V

    iget-object v4, v13, Laawz;->b:Laaxe;

    check-cast v4, Lzga;

    iget v5, v4, Lzga;->b:I

    or-int/lit16 v5, v5, 0x400

    iput v5, v4, Lzga;->b:I

    iput v3, v4, Lzga;->m:I

    iget-object v3, v1, Lgcb;->d:Ljava/lang/CharSequence;

    .line 44
    invoke-interface {v3}, Ljava/lang/CharSequence;->length()I

    move-result v4

    add-int/2addr v4, v2

    invoke-virtual {v0}, Ljava/lang/String;->length()I

    move-result v5

    invoke-static {v4, v5}, Lgba;->F(II)I

    move-result v4

    .line 45
    invoke-virtual {v0, v6, v4}, Ljava/lang/String;->codePointCount(II)I

    move-result v4

    .line 46
    invoke-virtual {v13}, Laawz;->O()V

    iget-object v5, v13, Laawz;->b:Laaxe;

    check-cast v5, Lzga;

    iget v8, v5, Lzga;->b:I

    or-int/lit16 v8, v8, 0x800

    iput v8, v5, Lzga;->b:I

    iput v4, v5, Lzga;->n:I

    iget-object v4, v1, Lgcb;->e:Ljava/lang/CharSequence;

    if-eqz v4, :cond_c

    .line 47
    invoke-interface {v4}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    move-result-object v4

    .line 48
    invoke-virtual {v13}, Laawz;->O()V

    iget-object v5, v13, Laawz;->b:Laaxe;

    check-cast v5, Lzga;

    .line 49
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v8, v5, Lzga;->b:I

    or-int/lit16 v8, v8, 0x1000

    iput v8, v5, Lzga;->b:I

    iput-object v4, v5, Lzga;->p:Ljava/lang/String;

    :cond_c
    iget-object v1, v1, Lgcb;->f:Lwyx;

    if-eqz v1, :cond_12

    if-eqz v3, :cond_f

    invoke-virtual {v0}, Ljava/lang/String;->length()I

    move-result v4

    if-ge v2, v4, :cond_f

    .line 50
    invoke-interface {v3}, Ljava/lang/CharSequence;->length()I

    move-result v4

    neg-int v4, v4

    if-le v2, v4, :cond_f

    .line 51
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    move-result v4

    .line 52
    invoke-interface {v3}, Ljava/lang/CharSequence;->length()I

    move-result v5

    if-lt v4, v5, :cond_d

    if-eqz v2, :cond_10

    :cond_d
    if-lez v2, :cond_e

    .line 53
    invoke-static {v0, v6, v2}, Ljava/lang/Character;->codePointCount(Ljava/lang/CharSequence;II)I

    move-result v0

    goto :goto_5

    :cond_e
    neg-int v0, v2

    .line 54
    invoke-static {v3, v6, v0}, Ljava/lang/Character;->codePointCount(Ljava/lang/CharSequence;II)I

    move-result v0

    neg-int v0, v0

    .line 55
    :goto_5
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    move-result-object v1

    new-instance v2, Lgcd;

    invoke-direct {v2, v0, v6}, Lgcd;-><init>(II)V

    .line 56
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    move-result-object v0

    .line 57
    sget-object v1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 58
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    move-result-object v0

    move-object v1, v0

    check-cast v1, Lwyx;

    goto :goto_6

    .line 59
    :cond_f
    sget-object v1, Lxed;->a:Lwyx;

    .line 60
    :cond_10
    :goto_6
    invoke-virtual {v13}, Laawz;->O()V

    iget-object v0, v13, Laawz;->b:Laaxe;

    check-cast v0, Lzga;

    iget-object v2, v0, Lzga;->l:Laaxu;

    .line 61
    invoke-interface {v2}, Laaxu;->c()Z

    move-result v3

    if-nez v3, :cond_11

    .line 62
    invoke-interface {v2}, Laaxu;->size()I

    move-result v3

    shl-int/2addr v3, v7

    .line 63
    invoke-interface {v2, v3}, Laaxu;->e(I)Laaxu;

    move-result-object v2

    iput-object v2, v0, Lzga;->l:Laaxu;

    :cond_11
    iget-object v0, v0, Lzga;->l:Laaxu;

    .line 64
    invoke-static {v1, v0}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    :cond_12
    iget-object v0, v11, Lgba;->y:Lwyx;

    .line 65
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    move-result v0

    if-nez v0, :cond_14

    iget-object v0, v11, Lgba;->y:Lwyx;

    .line 66
    invoke-virtual {v13}, Laawz;->O()V

    iget-object v1, v13, Laawz;->b:Laaxe;

    check-cast v1, Lzga;

    iget-object v2, v1, Lzga;->o:Laaxu;

    .line 67
    invoke-interface {v2}, Laaxu;->c()Z

    move-result v3

    if-nez v3, :cond_13

    .line 68
    invoke-interface {v2}, Laaxu;->size()I

    move-result v3

    shl-int/2addr v3, v7

    .line 69
    invoke-interface {v2, v3}, Laaxu;->e(I)Laaxu;

    move-result-object v2

    iput-object v2, v1, Lzga;->o:Laaxu;

    :cond_13
    iget-object v1, v1, Lzga;->o:Laaxu;

    .line 70
    invoke-static {v0, v1}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    :cond_14
    iget-object v0, v13, Laawz;->b:Laaxe;

    .line 71
    check-cast v0, Lzga;

    iget-object v0, v0, Lzga;->l:Laaxu;

    invoke-static {v0}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    move-result-object v0

    .line 72
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    move-result-object v0

    iput-object v0, v11, Lgba;->y:Lwyx;

    goto :goto_7

    .line 73
    :cond_15
    sget-object v0, Lxed;->a:Lwyx;

    iput-object v0, v11, Lgba;->y:Lwyx;

    :cond_16
    :goto_7
    iget-object v0, v11, Lgba;->g:Lgct;

    iget-object v1, v0, Lgct;->d:Llhc;

    .line 74
    invoke-virtual {v1}, Llhc;->m()J

    move-result-wide v1

    .line 75
    invoke-virtual {v13}, Laawz;->O()V

    iget-object v3, v13, Laawz;->b:Laaxe;

    check-cast v3, Lzga;

    iget v4, v3, Lzga;->b:I

    or-int/lit16 v4, v4, 0x100

    iput v4, v3, Lzga;->b:I

    iput-wide v1, v3, Lzga;->j:J

    .line 76
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    move-result-wide v1

    sget-object v3, Lzfx;->t:Lzfx;

    .line 77
    invoke-virtual {v0, v3}, Lgct;->e(Lzfx;)V

    iget-object v4, v0, Lgct;->a:Lcom/google/android/keyboard/client/delight5/Decoder;

    .line 78
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    move-result-object v5

    check-cast v5, Lzga;

    invoke-virtual {v4, v5}, Lcom/google/android/keyboard/client/delight5/Decoder;->parseInputContext(Lzga;)Lzgb;

    move-result-object v4

    .line 79
    invoke-virtual {v0, v3}, Lgct;->f(Lzfx;)V

    .line 80
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    move-result-wide v8

    sub-long/2addr v8, v1

    iget-object v0, v0, Lgct;->b:Lqhw;

    .line 81
    sget-object v1, Lgbl;->t:Lgbl;

    invoke-interface {v0, v1, v8, v9}, Lqhw;->p(Lqif;J)V

    .line 82
    sget-object v1, Lgbi;->I:Lgbi;

    iget-object v2, v13, Laawz;->b:Laaxe;

    .line 83
    check-cast v2, Lzga;

    iget-wide v2, v2, Lzga;->j:J

    .line 84
    invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v2

    new-array v3, v7, [Ljava/lang/Object;

    aput-object v2, v3, v6

    invoke-interface {v0, v1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    move-object v0, v4

    .line 85
    :goto_8
    invoke-static {}, Landroid/os/Trace;->endSection()V

    iget v1, v0, Lzgb;->f:I

    invoke-static {v1}, La;->av(I)I

    move-result v1

    if-eqz v1, :cond_1a

    if-eq v1, v7, :cond_1a

    sget-object v1, Lgcj;->a:Lxhg;

    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    move-result-object v1

    .line 86
    check-cast v1, Lxhd;

    const/16 v2, 0x6e

    const-string v3, "InputConnectionParser.java"

    const-string v4, "com/google/android/apps/inputmethod/libs/delight5/InputConnectionParser"

    const-string v5, "parseInputConnection"

    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v1

    check-cast v1, Lxhd;

    iget v2, v0, Lzgb;->f:I

    invoke-static {v2}, La;->av(I)I

    move-result v2

    if-eqz v2, :cond_17

    move v7, v2

    :cond_17
    add-int/2addr v7, v10

    const-string v2, "parseInputConnection(): parse_code: %d"

    invoke-interface {v1, v2, v7}, Lxhd;->u(Ljava/lang/String;I)V

    goto :goto_9

    :cond_18
    const/4 v0, 0x0

    .line 87
    :try_start_1
    throw v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    :catchall_0
    move-exception v0

    .line 88
    invoke-static {}, Landroid/os/Trace;->endSection()V

    throw v0

    .line 89
    :cond_19
    invoke-static {v9}, Lgcj;->c(I)Lzgb;

    move-result-object v0

    :cond_1a
    :goto_9
    return-object v0
.end method
