.class public final Lhpd;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/GenAiTextSelector"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhpd;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method static a(Lpgo;)Lpgo;
    .locals 7

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    :goto_0
    iget v2, p0, Lpgo;->c:I

    .line 4
    .line 5
    const/4 v3, 0x1

    .line 6
    if-ge v0, v2, :cond_0

    .line 7
    .line 8
    iget-object v4, p0, Lpgo;->b:Ljava/lang/CharSequence;

    .line 9
    .line 10
    invoke-interface {v4, v0}, Ljava/lang/CharSequence;->charAt(I)C

    .line 11
    .line 12
    .line 13
    move-result v4

    .line 14
    invoke-static {v4}, Ljava/lang/Character;->isWhitespace(C)Z

    .line 15
    .line 16
    .line 17
    move-result v4

    .line 18
    if-eqz v4, :cond_0

    .line 19
    .line 20
    add-int/lit8 v0, v0, 0x1

    .line 21
    .line 22
    move v1, v3

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    invoke-virtual {p0}, Lpgo;->e()I

    .line 25
    .line 26
    .line 27
    move-result v4

    .line 28
    add-int/lit8 v4, v4, -0x1

    .line 29
    .line 30
    :goto_1
    iget v5, p0, Lpgo;->d:I

    .line 31
    .line 32
    if-lt v4, v5, :cond_1

    .line 33
    .line 34
    iget-object v6, p0, Lpgo;->b:Ljava/lang/CharSequence;

    .line 35
    .line 36
    invoke-interface {v6, v4}, Ljava/lang/CharSequence;->charAt(I)C

    .line 37
    .line 38
    .line 39
    move-result v6

    .line 40
    invoke-static {v6}, Ljava/lang/Character;->isWhitespace(C)Z

    .line 41
    .line 42
    .line 43
    move-result v6

    .line 44
    if-eqz v6, :cond_1

    .line 45
    .line 46
    add-int/lit8 v4, v4, -0x1

    .line 47
    .line 48
    move v1, v3

    .line 49
    goto :goto_1

    .line 50
    :cond_1
    sub-int/2addr v4, v5

    .line 51
    add-int/2addr v4, v3

    .line 52
    if-eqz v1, :cond_2

    .line 53
    .line 54
    sub-int/2addr v2, v0

    .line 55
    invoke-virtual {p0, v2, v4}, Lpgo;->k(II)Lpgo;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    :cond_2
    return-object p0
.end method

.method public static final b(Lhem;Landroid/view/inputmethod/EditorInfo;ZZLj$/util/Optional;ZZI)Lpgo;
    .locals 24

    move-object/from16 v0, p0

    move/from16 v1, p3

    move/from16 v2, p7

    .line 1
    sget-object v3, Lpgo;->a:Lpgo;

    .line 2
    invoke-interface {v0, v1}, Lhem;->C(Z)Lpgo;

    move-result-object v4

    .line 3
    invoke-virtual/range {p4 .. p4}, Lj$/util/Optional;->isPresent()Z

    move-result v5

    if-eqz v5, :cond_0

    invoke-virtual/range {p4 .. p4}, Lj$/util/Optional;->get()Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Lrcn;

    iget v5, v5, Lrcn;->a:I

    goto :goto_0

    :cond_0
    const/4 v5, -0x1

    .line 4
    :goto_0
    invoke-virtual/range {p4 .. p4}, Lj$/util/Optional;->isPresent()Z

    move-result v7

    if-eqz v7, :cond_1

    invoke-virtual/range {p4 .. p4}, Lj$/util/Optional;->get()Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Lrcn;

    iget v7, v7, Lrcn;->b:I

    goto :goto_1

    :cond_1
    const/4 v7, -0x1

    .line 5
    :goto_1
    invoke-virtual/range {p4 .. p4}, Lj$/util/Optional;->isPresent()Z

    move-result v8

    const/4 v9, 0x0

    if-eqz v8, :cond_4

    iget v8, v4, Lpgo;->e:I

    iget v10, v4, Lpgo;->c:I

    add-int v11, v8, v10

    if-ne v5, v11, :cond_2

    iget v11, v4, Lpgo;->d:I

    add-int/2addr v11, v8

    if-eq v7, v11, :cond_4

    :cond_2
    sub-int/2addr v5, v8

    sub-int/2addr v7, v8

    sget-object v11, Lhpd;->a:Lxhg;

    invoke-virtual {v11}, Lxgw;->b()Lxhu;

    move-result-object v12

    .line 6
    check-cast v12, Lxhd;

    const/16 v13, 0x78

    const-string v14, "com/google/android/apps/inputmethod/libs/jarvis/GenAiTextSelector"

    const-string v15, "getSurroundingText"

    const/16 v16, -0x1

    const-string v6, "GenAiTextSelector.java"

    invoke-interface {v12, v14, v15, v13, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v12

    move-object/from16 v17, v12

    check-cast v17, Lxhd;

    .line 7
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v19

    iget v10, v4, Lpgo;->d:I

    .line 8
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v20

    .line 9
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v21

    .line 10
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v22

    .line 11
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v23

    const-string v18, "Restoring original selection state from [%d, %d) to [%d, %d) (offset=%d)"

    .line 12
    invoke-interface/range {v17 .. v23}, Lxhd;->Q(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    if-ltz v5, :cond_3

    if-lt v7, v5, :cond_3

    .line 13
    invoke-virtual {v4}, Lpgo;->e()I

    move-result v8

    if-gt v7, v8, :cond_3

    .line 14
    invoke-virtual {v4}, Lpgo;->f()Lpgn;

    move-result-object v4

    iput v5, v4, Lpgn;->b:I

    iput v7, v4, Lpgn;->c:I

    new-instance v5, Lpgo;

    .line 15
    invoke-direct {v5, v4}, Lpgo;-><init>(Lpgn;)V

    move-object v4, v5

    goto :goto_2

    .line 16
    :cond_3
    invoke-virtual {v11}, Lxgw;->d()Lxhu;

    move-result-object v5

    .line 17
    check-cast v5, Lxhd;

    const/16 v7, 0x88

    invoke-interface {v5, v14, v15, v7, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v5

    check-cast v5, Lxhd;

    const-string v6, "Restoring original selection state failed"

    invoke-interface {v5, v6}, Lxhd;->t(Ljava/lang/String;)V

    goto :goto_2

    :cond_4
    const/16 v16, -0x1

    if-nez p5, :cond_5

    if-eqz p6, :cond_6

    .line 18
    :cond_5
    invoke-virtual {v4}, Lpgo;->p()Z

    move-result v5

    if-eqz v5, :cond_6

    .line 19
    invoke-virtual {v4, v9, v9}, Lpgo;->k(II)Lpgo;

    move-result-object v4

    .line 20
    :cond_6
    :goto_2
    invoke-virtual {v4}, Lpgo;->toString()Ljava/lang/String;

    move-result-object v5

    const-string v6, "\u200b"

    const-string v7, ""

    invoke-virtual {v5, v6, v7}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v5}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v5}, Ljava/lang/String;->isEmpty()Z

    move-result v5

    const/4 v6, 0x1

    if-ne v6, v5, :cond_7

    move-object v4, v3

    :cond_7
    move-object/from16 v5, p1

    .line 21
    invoke-static {v4, v5}, Lhpo;->b(Lpgo;Landroid/view/inputmethod/EditorInfo;)Lpgo;

    move-result-object v4

    .line 22
    invoke-virtual {v4}, Lpgo;->q()Z

    move-result v5

    if-nez v5, :cond_1e

    if-eqz p6, :cond_1e

    const/4 v5, 0x0

    .line 23
    invoke-interface {v0, v5, v1}, Lhem;->v(Lqhg;Z)Lpfg;

    move-result-object v0

    if-eqz v0, :cond_1f

    .line 24
    sget-object v1, Lpgs;->a:Ljava/util/regex/Pattern;

    .line 25
    invoke-virtual {v4}, Lpgo;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v4}, Lpgo;->e()I

    move-result v3

    invoke-static {v1, v9, v3}, Lpgs;->a(Ljava/lang/String;II)I

    move-result v1

    if-le v1, v2, :cond_17

    .line 26
    invoke-virtual {v4}, Lpgo;->p()Z

    move-result v1

    if-eqz v1, :cond_8

    .line 27
    invoke-virtual {v4, v9, v9}, Lpgo;->k(II)Lpgo;

    move-result-object v3

    .line 28
    invoke-virtual {v3}, Lpgo;->toString()Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v3}, Lpgo;->e()I

    move-result v8

    invoke-static {v5, v9, v8}, Lpgs;->a(Ljava/lang/String;II)I

    move-result v5

    if-le v5, v2, :cond_18

    .line 29
    invoke-virtual {v3}, Lpgo;->f()Lpgn;

    move-result-object v3

    iput v9, v3, Lpgn;->b:I

    iput v9, v3, Lpgn;->c:I

    new-instance v5, Lpgo;

    .line 30
    invoke-direct {v5, v3}, Lpgo;-><init>(Lpgn;)V

    goto :goto_3

    :cond_8
    move-object v5, v4

    :goto_3
    mul-int/lit8 v3, v2, 0x14

    .line 31
    invoke-virtual {v5}, Lpgo;->o()Ljava/lang/CharSequence;

    move-result-object v8

    invoke-interface {v8}, Ljava/lang/CharSequence;->length()I

    move-result v8

    invoke-static {v8, v3}, Ljava/lang/Math;->min(II)I

    move-result v8

    .line 32
    invoke-virtual {v5}, Lpgo;->n()Ljava/lang/CharSequence;

    move-result-object v10

    invoke-interface {v10}, Ljava/lang/CharSequence;->length()I

    move-result v10

    invoke-static {v10, v3}, Ljava/lang/Math;->min(II)I

    move-result v3

    .line 33
    invoke-virtual {v5, v8, v3}, Lpgo;->k(II)Lpgo;

    move-result-object v3

    .line 34
    invoke-virtual {v3}, Lpgo;->o()Ljava/lang/CharSequence;

    move-result-object v5

    new-instance v8, Limy;

    .line 35
    invoke-direct {v8, v5}, Limy;-><init>(Ljava/lang/CharSequence;)V

    .line 36
    invoke-virtual {v3}, Lpgo;->n()Ljava/lang/CharSequence;

    move-result-object v10

    new-instance v11, Limy;

    .line 37
    invoke-direct {v11, v10}, Limy;-><init>(Ljava/lang/CharSequence;)V

    .line 38
    invoke-interface {v5}, Ljava/lang/CharSequence;->length()I

    move-result v12

    const/4 v13, 0x2

    if-eqz v12, :cond_a

    .line 39
    invoke-interface {v5}, Ljava/lang/CharSequence;->length()I

    move-result v12

    invoke-static {v5, v12}, Lpgs;->b(Ljava/lang/CharSequence;I)Z

    move-result v12

    if-nez v12, :cond_a

    .line 40
    invoke-interface {v10}, Ljava/lang/CharSequence;->length()I

    move-result v12

    if-eqz v12, :cond_9

    .line 41
    invoke-interface {v10}, Ljava/lang/CharSequence;->length()I

    move-result v12

    const/4 v14, 0x3

    if-eqz v12, :cond_b

    .line 42
    invoke-interface {v10}, Ljava/lang/CharSequence;->length()I

    move-result v12

    invoke-static {v9, v12}, Ljava/lang/Math;->min(II)I

    move-result v12

    invoke-interface {v10, v9, v12}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    move-result-object v10

    sget-object v12, Lpgs;->a:Ljava/util/regex/Pattern;

    .line 43
    invoke-virtual {v12, v10}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v10

    .line 44
    invoke-virtual {v10}, Ljava/util/regex/Matcher;->find()Z

    move-result v12

    if-eqz v12, :cond_b

    invoke-virtual {v10}, Ljava/util/regex/Matcher;->start()I

    move-result v10

    if-nez v10, :cond_b

    :cond_9
    move v14, v13

    goto :goto_4

    :cond_a
    move v14, v6

    .line 45
    :cond_b
    :goto_4
    iget-object v10, v8, Limy;->b:Ljava/lang/Object;

    .line 46
    invoke-interface {v10}, Ljava/util/List;->isEmpty()Z

    move-result v12

    if-eqz v12, :cond_c

    .line 47
    invoke-virtual {v8}, Limy;->s()I

    move-result v10

    new-instance v12, Lpgq;

    invoke-direct {v12, v10, v10, v9}, Lpgq;-><init>(III)V

    goto :goto_5

    .line 48
    :cond_c
    invoke-interface {v10}, Ljava/util/List;->size()I

    move-result v12

    add-int/lit8 v12, v12, -0x1

    invoke-interface {v10, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v10

    move-object v12, v10

    check-cast v12, Lpgq;

    .line 49
    :goto_5
    iget-object v10, v11, Limy;->b:Ljava/lang/Object;

    .line 50
    invoke-interface {v10}, Ljava/util/List;->isEmpty()Z

    move-result v15

    if-eqz v15, :cond_d

    new-instance v10, Lpgq;

    invoke-direct {v10, v9, v9, v9}, Lpgq;-><init>(III)V

    goto :goto_6

    .line 51
    :cond_d
    invoke-interface {v10, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Lpgq;

    :goto_6
    add-int/lit8 v15, v14, -0x1

    if-eqz v15, :cond_f

    if-eq v15, v6, :cond_e

    .line 52
    new-instance v15, Lpgp;

    .line 53
    invoke-direct {v15, v12, v10}, Lpgp;-><init>(Lpgq;Lpgq;)V

    goto :goto_7

    .line 54
    :cond_e
    new-instance v15, Lpgp;

    new-instance v10, Lpgq;

    invoke-direct {v10, v9, v9, v9}, Lpgq;-><init>(III)V

    .line 55
    invoke-direct {v15, v12, v10}, Lpgp;-><init>(Lpgq;Lpgq;)V

    goto :goto_7

    .line 56
    :cond_f
    new-instance v15, Lpgp;

    .line 57
    invoke-virtual {v8}, Limy;->s()I

    move-result v12

    new-instance v6, Lpgq;

    invoke-direct {v6, v12, v12, v9}, Lpgq;-><init>(III)V

    invoke-direct {v15, v6, v10}, Lpgp;-><init>(Lpgq;Lpgq;)V

    .line 58
    :goto_7
    iget-object v6, v15, Lpgp;->a:Lpgq;

    .line 59
    iget v10, v6, Lpgq;->c:I

    iget-object v12, v15, Lpgp;->b:Lpgq;

    iget v15, v12, Lpgq;->c:I

    add-int v9, v10, v15

    if-gt v9, v2, :cond_10

    if-nez v1, :cond_10

    if-le v9, v13, :cond_10

    .line 60
    invoke-virtual {v6}, Lpgq;->a()I

    move-result v1

    invoke-virtual {v12}, Lpgq;->a()I

    move-result v2

    .line 61
    invoke-virtual {v3, v1, v2}, Lpgo;->l(II)Lpgo;

    move-result-object v1

    .line 62
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    goto/16 :goto_a

    :cond_10
    if-le v9, v2, :cond_14

    const/4 v6, 0x1

    if-eq v14, v6, :cond_11

    .line 63
    iget-object v1, v8, Limy;->a:Ljava/lang/Object;

    .line 64
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    move-result v6

    if-nez v6, :cond_11

    .line 65
    invoke-interface {v1}, Ljava/util/List;->size()I

    move-result v5

    add-int/lit8 v5, v5, -0x1

    invoke-interface {v1, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Lpgq;

    const/4 v6, 0x0

    goto :goto_8

    .line 66
    :cond_11
    invoke-interface {v5}, Ljava/lang/CharSequence;->length()I

    move-result v1

    new-instance v5, Lpgq;

    const/4 v6, 0x0

    invoke-direct {v5, v1, v1, v6}, Lpgq;-><init>(III)V

    move-object v1, v5

    :goto_8
    if-eq v14, v13, :cond_12

    iget-object v5, v11, Limy;->a:Ljava/lang/Object;

    .line 67
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    move-result v9

    if-nez v9, :cond_12

    .line 68
    invoke-interface {v5, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Lpgq;

    goto :goto_9

    .line 69
    :cond_12
    new-instance v5, Lpgq;

    invoke-direct {v5, v6, v6, v6}, Lpgq;-><init>(III)V

    .line 70
    :goto_9
    iget v6, v1, Lpgq;->c:I

    iget v9, v5, Lpgq;->c:I

    add-int/2addr v9, v6

    if-lt v9, v2, :cond_13

    .line 71
    invoke-virtual {v1}, Lpgq;->a()I

    move-result v1

    invoke-virtual {v5}, Lpgq;->a()I

    move-result v2

    .line 72
    invoke-virtual {v3, v1, v2}, Lpgo;->l(II)Lpgo;

    move-result-object v1

    goto :goto_a

    :cond_13
    sub-int v1, v2, v6

    .line 73
    invoke-static {v1, v15}, Ljava/lang/Math;->min(II)I

    move-result v1

    const/4 v6, 0x1

    .line 74
    invoke-virtual {v11, v6, v1}, Limy;->t(ZI)Lpgr;

    move-result-object v1

    iget v5, v1, Lpgr;->b:I

    sub-int/2addr v2, v5

    .line 75
    invoke-static {v2, v10}, Ljava/lang/Math;->min(II)I

    move-result v2

    const/4 v6, 0x0

    .line 76
    invoke-virtual {v8, v6, v2}, Limy;->t(ZI)Lpgr;

    move-result-object v2

    iget-object v2, v2, Lpgr;->a:Lpgq;

    .line 77
    iget v2, v2, Lpgq;->a:I

    .line 78
    invoke-virtual {v8, v2}, Limy;->r(I)I

    move-result v2

    iget-object v1, v1, Lpgr;->a:Lpgq;

    .line 79
    iget v1, v1, Lpgq;->b:I

    .line 80
    invoke-virtual {v3, v2, v1}, Lpgo;->l(II)Lpgo;

    move-result-object v1

    goto :goto_a

    :cond_14
    if-eqz v1, :cond_15

    sub-int v1, v2, v10

    const/4 v6, 0x1

    .line 81
    invoke-static {v11, v6, v1}, Lpgs;->c(Limy;ZI)Lpgr;

    move-result-object v1

    iget-object v1, v1, Lpgr;->a:Lpgq;

    .line 82
    iget v1, v1, Lpgq;->b:I

    const/4 v5, 0x0

    .line 83
    invoke-virtual {v3, v5, v1}, Lpgo;->l(II)Lpgo;

    move-result-object v1

    goto :goto_a

    :cond_15
    const/4 v5, 0x0

    const/4 v6, 0x1

    .line 84
    invoke-static {v8, v5, v2}, Lpgs;->c(Limy;ZI)Lpgr;

    move-result-object v1

    iget v9, v1, Lpgr;->b:I

    if-le v9, v6, :cond_16

    iget-object v1, v1, Lpgr;->a:Lpgq;

    .line 85
    iget v1, v1, Lpgq;->a:I

    .line 86
    invoke-virtual {v8, v1}, Limy;->r(I)I

    move-result v1

    .line 87
    invoke-virtual {v3, v1, v5}, Lpgo;->l(II)Lpgo;

    move-result-object v1

    goto :goto_a

    .line 88
    :cond_16
    invoke-static {v11, v6, v2}, Lpgs;->c(Limy;ZI)Lpgr;

    move-result-object v1

    iget-object v1, v1, Lpgr;->a:Lpgq;

    .line 89
    iget v1, v1, Lpgq;->b:I

    .line 90
    invoke-virtual {v3, v5, v1}, Lpgo;->l(II)Lpgo;

    move-result-object v1

    :goto_a
    move-object v3, v1

    .line 91
    invoke-virtual {v3}, Lpgo;->m()Ljava/lang/CharSequence;

    move-result-object v1

    invoke-interface {v1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    move-result-object v1

    iget-object v2, v4, Lpgo;->b:Ljava/lang/CharSequence;

    invoke-interface {v2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_18

    :cond_17
    move-object v3, v4

    .line 92
    :cond_18
    invoke-virtual {v3}, Lpgo;->m()Ljava/lang/CharSequence;

    move-result-object v1

    invoke-interface {v1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v4}, Lpgo;->m()Ljava/lang/CharSequence;

    move-result-object v2

    invoke-virtual {v1, v2}, Ljava/lang/String;->contentEquals(Ljava/lang/CharSequence;)Z

    move-result v1

    if-nez v1, :cond_1d

    .line 93
    invoke-virtual {v3}, Lpgo;->m()Ljava/lang/CharSequence;

    .line 94
    invoke-virtual {v3}, Lpgo;->b()I

    move-result v1

    .line 95
    invoke-virtual {v4}, Lpgo;->b()I

    move-result v2

    invoke-virtual {v4}, Lpgo;->n()Ljava/lang/CharSequence;

    move-result-object v5

    invoke-interface {v5}, Ljava/lang/CharSequence;->length()I

    move-result v5

    add-int/2addr v2, v5

    if-ge v1, v2, :cond_1a

    .line 96
    invoke-virtual {v3}, Lpgo;->m()Ljava/lang/CharSequence;

    move-result-object v1

    .line 97
    invoke-interface {v1}, Ljava/lang/CharSequence;->length()I

    move-result v2

    if-nez v2, :cond_19

    .line 98
    invoke-interface {v1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    move-result-object v1

    goto :goto_b

    .line 99
    :cond_19
    const-string v2, "(\\R)+\\z"

    .line 100
    invoke-static {v2}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v2

    invoke-virtual {v2, v1}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v1

    .line 101
    invoke-virtual {v1, v7}, Ljava/util/regex/Matcher;->replaceAll(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    .line 102
    :goto_b
    invoke-virtual {v3}, Lpgo;->d()I

    move-result v2

    invoke-virtual {v1}, Ljava/lang/String;->length()I

    move-result v1

    sub-int/2addr v2, v1

    if-lez v2, :cond_1a

    .line 103
    invoke-virtual {v3}, Lpgo;->f()Lpgn;

    move-result-object v1

    iget v3, v3, Lpgo;->d:I

    sub-int/2addr v3, v2

    iput v3, v1, Lpgn;->c:I

    new-instance v3, Lpgo;

    .line 104
    invoke-direct {v3, v1}, Lpgo;-><init>(Lpgn;)V

    :cond_1a
    if-eqz p2, :cond_1c

    iget v1, v3, Lpgo;->e:I

    .line 105
    invoke-virtual {v4}, Lpgo;->p()Z

    move-result v2

    if-eqz v2, :cond_1b

    .line 106
    invoke-interface {v0, v1, v1}, Lpfg;->F(II)V

    :cond_1b
    iget v2, v3, Lpgo;->c:I

    add-int/2addr v2, v1

    iget v4, v3, Lpgo;->d:I

    add-int/2addr v1, v4

    .line 107
    invoke-interface {v0, v2, v1}, Lpfg;->F(II)V

    :cond_1c
    move-object v4, v3

    .line 108
    :cond_1d
    invoke-static {v4}, Lhpd;->a(Lpgo;)Lpgo;

    move-result-object v3

    goto :goto_c

    .line 109
    :cond_1e
    invoke-static {v4}, Lhpd;->a(Lpgo;)Lpgo;

    move-result-object v3

    :cond_1f
    :goto_c
    return-object v3
.end method
