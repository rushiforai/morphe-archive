.class public final Lcom/google/android/libraries/inputmethod/motioneventhandler/SpatialModelMotionEventHandler;
.super Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;
.source "PG"


# instance fields
.field private a:Lqlx;

.field private final b:Ljava/util/ArrayList;

.field private final c:Ljava/util/ArrayList;

.field private final g:Ljava/util/ArrayList;

.field private final h:F


# direct methods
.method public constructor <init>(Landroid/content/Context;Lqml;)V
    .locals 1

    .line 1
    invoke-direct {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;-><init>(Landroid/content/Context;Lqml;)V

    .line 2
    .line 3
    .line 4
    new-instance p2, Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-direct {p2}, Ljava/util/ArrayList;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/SpatialModelMotionEventHandler;->b:Ljava/util/ArrayList;

    .line 10
    .line 11
    new-instance p2, Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-direct {p2}, Ljava/util/ArrayList;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/SpatialModelMotionEventHandler;->c:Ljava/util/ArrayList;

    .line 17
    .line 18
    new-instance p2, Ljava/util/ArrayList;

    .line 19
    .line 20
    invoke-direct {p2}, Ljava/util/ArrayList;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/SpatialModelMotionEventHandler;->g:Ljava/util/ArrayList;

    .line 24
    .line 25
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    const p2, 0x7f0a0003

    .line 30
    .line 31
    .line 32
    const/4 v0, 0x1

    .line 33
    invoke-virtual {p1, p2, v0, v0}, Landroid/content/res/Resources;->getFraction(III)F

    .line 34
    .line 35
    .line 36
    move-result p1

    .line 37
    iput p1, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/SpatialModelMotionEventHandler;->h:F

    .line 38
    .line 39
    return-void
.end method


# virtual methods
.method public final h(Lqmf;Lqdz;Lqey;Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;JZZIZJI)V
    .locals 25

    if-eqz p3, :cond_f

    if-eqz p10, :cond_0

    const/4 v10, 0x1

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    move-object/from16 v2, p2

    move-object/from16 v3, p3

    move-object/from16 v4, p4

    move-wide/from16 v5, p5

    move/from16 v7, p7

    move/from16 v8, p8

    move/from16 v9, p9

    move-wide/from16 v11, p11

    move/from16 v13, p13

    .line 1
    invoke-super/range {v0 .. v13}, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->h(Lqmf;Lqdz;Lqey;Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;JZZIZJI)V

    return-void

    :cond_0
    move-object/from16 v0, p0

    move-object/from16 v1, p1

    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/SpatialModelMotionEventHandler;->a:Lqlx;

    if-nez v2, :cond_1

    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/SpatialModelMotionEventHandler;->e:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    if-eqz v2, :cond_1

    new-instance v3, Lqlx;

    .line 2
    invoke-direct {v3, v2}, Lqlx;-><init>(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V

    iput-object v3, v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/SpatialModelMotionEventHandler;->a:Lqlx;

    :cond_1
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/SpatialModelMotionEventHandler;->b:Ljava/util/ArrayList;

    .line 3
    invoke-virtual {v2}, Ljava/util/ArrayList;->clear()V

    iget-object v3, v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/SpatialModelMotionEventHandler;->c:Ljava/util/ArrayList;

    .line 4
    invoke-virtual {v3}, Ljava/util/ArrayList;->clear()V

    iget-object v4, v1, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    iget-object v5, v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/SpatialModelMotionEventHandler;->a:Lqlx;

    if-eqz v5, :cond_7

    if-eqz v4, :cond_7

    iget v7, v1, Lqmf;->e:F

    float-to-int v7, v7

    iget v8, v1, Lqmf;->f:F

    float-to-int v8, v8

    iget v9, v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/SpatialModelMotionEventHandler;->h:F

    .line 5
    invoke-virtual {v2, v4}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    iget-object v10, v5, Lqlx;->a:Ltpk;

    .line 6
    iget-object v11, v10, Ltpk;->a:Landroid/util/SparseArray;

    invoke-virtual {v4}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getId()I

    move-result v12

    invoke-virtual {v11, v12}, Landroid/util/SparseArray;->indexOfKey(I)I

    move-result v12

    if-ltz v12, :cond_6

    .line 7
    invoke-static {v4}, Lqlx;->c(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)Z

    move-result v4

    if-eqz v4, :cond_6

    int-to-float v4, v7

    .line 8
    iget v7, v5, Lqlx;->h:F

    mul-float/2addr v7, v4

    int-to-float v8, v8

    iget v13, v5, Lqlx;->i:F

    mul-float/2addr v13, v8

    iget-object v14, v5, Lqlx;->b:[Lqlq;

    .line 9
    aget-object v15, v14, v12

    invoke-virtual {v15, v7, v13}, Lqlq;->a(FF)F

    move-result v15

    invoke-static {v15}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v15

    invoke-virtual {v3, v15}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    iget-object v15, v5, Lqlx;->e:Ljava/util/ArrayList;

    .line 10
    invoke-virtual {v15}, Ljava/util/ArrayList;->clear()V

    iget-object v6, v5, Lqlx;->f:Ljava/util/ArrayList;

    .line 11
    invoke-virtual {v6}, Ljava/util/ArrayList;->clear()V

    iget-object v0, v5, Lqlx;->d:Ljava/util/ArrayList;

    .line 12
    invoke-virtual {v0}, Ljava/util/ArrayList;->clear()V

    iget-object v1, v5, Lqlx;->c:[[I

    .line 13
    aget-object v1, v1, v12

    array-length v12, v1

    move-object/from16 v19, v1

    const/4 v1, 0x0

    const/16 v20, 0x0

    :goto_0
    if-ge v1, v12, :cond_4

    move/from16 v21, v1

    aget v1, v19, v21

    .line 14
    invoke-virtual {v11, v1}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    move-result-object v16

    move/from16 v22, v1

    move-object/from16 v1, v16

    check-cast v1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 15
    invoke-static {v1}, Lqlx;->c(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)Z

    move-result v16

    move/from16 v17, v4

    if-eqz v16, :cond_2

    .line 16
    iget-object v4, v10, Ltpk;->b:[I

    aget v4, v4, v22

    int-to-float v4, v4

    move/from16 v16, v4

    .line 17
    iget-object v4, v10, Ltpk;->d:[I

    aget v4, v4, v22

    int-to-float v4, v4

    move/from16 v18, v4

    .line 18
    iget-object v4, v10, Ltpk;->c:[I

    aget v4, v4, v22

    int-to-float v4, v4

    move/from16 v23, v4

    .line 19
    iget-object v4, v10, Ltpk;->e:[I

    aget v4, v4, v22

    int-to-float v4, v4

    add-float v4, v23, v4

    add-float v18, v16, v18

    move/from16 v24, v16

    move/from16 v16, v4

    move-object v4, v15

    move/from16 v15, v23

    move-object/from16 v23, v14

    move/from16 v14, v18

    move/from16 v18, v8

    move v8, v13

    move/from16 v13, v24

    .line 20
    invoke-static/range {v13 .. v18}, Lqlx;->a(FFFFFF)F

    move-result v13

    iget v14, v5, Lqlx;->j:I

    int-to-float v14, v14

    cmpg-float v13, v13, v14

    if-gez v13, :cond_3

    add-int/lit8 v13, v20, 0x1

    .line 21
    invoke-static/range {v20 .. v20}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v14

    invoke-virtual {v4, v14}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 22
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 23
    aget-object v1, v23, v22

    invoke-virtual {v1, v7, v8}, Lqlq;->a(FF)F

    move-result v1

    invoke-static {v1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v1

    invoke-virtual {v6, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    move/from16 v20, v13

    goto :goto_1

    :cond_2
    move/from16 v18, v8

    move v8, v13

    move-object/from16 v23, v14

    move-object v4, v15

    :cond_3
    :goto_1
    add-int/lit8 v1, v21, 0x1

    move-object v15, v4

    move v13, v8

    move/from16 v4, v17

    move/from16 v8, v18

    move-object/from16 v14, v23

    goto :goto_0

    :cond_4
    move-object v4, v15

    iget-object v1, v5, Lqlx;->g:Ljava/util/Comparator;

    .line 24
    invoke-static {v4, v1}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    const/4 v1, 0x0

    .line 25
    invoke-virtual {v3, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Ljava/lang/Float;

    invoke-virtual {v5}, Ljava/lang/Float;->floatValue()F

    move-result v1

    const/4 v5, 0x0

    cmpl-float v5, v9, v5

    if-lez v5, :cond_5

    sub-float/2addr v1, v9

    .line 26
    invoke-interface {v4}, Ljava/util/List;->size()I

    move-result v5

    const/4 v7, 0x0

    :goto_2
    if-ge v7, v5, :cond_7

    invoke-interface {v4, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v8

    .line 27
    check-cast v8, Ljava/lang/Integer;

    invoke-virtual {v8}, Ljava/lang/Integer;->intValue()I

    move-result v8

    .line 28
    invoke-virtual {v6, v8}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Ljava/lang/Float;

    invoke-virtual {v9}, Ljava/lang/Float;->floatValue()F

    move-result v10

    cmpg-float v10, v10, v1

    if-ltz v10, :cond_7

    .line 29
    invoke-virtual {v0, v8}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    invoke-virtual {v2, v8}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 30
    invoke-virtual {v3, v9}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    add-int/lit8 v7, v7, 0x1

    goto :goto_2

    .line 31
    :cond_5
    invoke-interface {v4}, Ljava/util/List;->size()I

    move-result v1

    const/4 v5, 0x0

    :goto_3
    if-ge v5, v1, :cond_7

    invoke-interface {v4, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v7

    .line 32
    check-cast v7, Ljava/lang/Integer;

    invoke-virtual {v7}, Ljava/lang/Integer;->intValue()I

    move-result v7

    .line 33
    invoke-virtual {v0, v7}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    invoke-virtual {v2, v8}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 34
    invoke-virtual {v6, v7}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Ljava/lang/Float;

    invoke-virtual {v3, v7}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    add-int/lit8 v5, v5, 0x1

    goto :goto_3

    :cond_6
    const/high16 v0, 0x3f800000    # 1.0f

    .line 35
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v0

    invoke-virtual {v3, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 36
    :cond_7
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    move-result v0

    const/4 v1, 0x1

    if-gt v0, v1, :cond_8

    const/4 v10, 0x0

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    move-object/from16 v2, p2

    move-object/from16 v3, p3

    move-object/from16 v4, p4

    move-wide/from16 v5, p5

    move/from16 v7, p7

    move/from16 v8, p8

    move/from16 v9, p9

    move-wide/from16 v11, p11

    move/from16 v13, p13

    .line 37
    invoke-super/range {v0 .. v13}, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->h(Lqmf;Lqdz;Lqey;Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;JZZIZJI)V

    return-void

    :cond_8
    move-object/from16 v0, p0

    move-object/from16 v1, p1

    iget-object v4, v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/SpatialModelMotionEventHandler;->p:Lqml;

    .line 38
    invoke-interface {v4}, Lqml;->n()V

    iget-object v4, v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/SpatialModelMotionEventHandler;->g:Ljava/util/ArrayList;

    .line 39
    invoke-virtual {v4}, Ljava/util/ArrayList;->clear()V

    .line 40
    invoke-interface {v2}, Ljava/util/List;->size()I

    move-result v5

    const/4 v6, 0x0

    :goto_4
    if-ge v6, v5, :cond_9

    invoke-interface {v2, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v7

    .line 41
    check-cast v7, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    sget-object v8, Lqdz;->a:Lqdz;

    .line 42
    invoke-virtual {v7, v8}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->g(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    move-result-object v7

    invoke-virtual {v7}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    move-result-object v7

    invoke-virtual {v4, v7}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    add-int/lit8 v6, v6, 0x1

    goto :goto_4

    :cond_9
    invoke-static/range {p2 .. p2}, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->s(Lqdz;)Z

    move-result v2

    if-eqz v2, :cond_a

    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->p:Lqml;

    .line 43
    invoke-interface {v2}, Lqml;->n()V

    :cond_a
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->p:Lqml;

    .line 44
    invoke-static {}, Lojj;->b()Lojj;

    move-result-object v5

    move-wide/from16 v11, p11

    iput-wide v11, v5, Lojj;->j:J

    move-object/from16 v6, p2

    iput-object v6, v5, Lojj;->a:Lqdz;

    .line 45
    invoke-virtual {v1}, Lqmf;->d()I

    move-result v6

    iput v6, v5, Lojj;->e:I

    .line 46
    invoke-virtual {v1}, Lqmf;->J()Z

    move-result v6

    iput-boolean v6, v5, Lojj;->f:Z

    .line 47
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    move-result v6

    if-eqz v6, :cond_b

    sget-object v4, Lqey;->b:[Lqey;

    const/4 v6, 0x0

    goto :goto_5

    :cond_b
    const/4 v6, 0x0

    .line 48
    new-array v7, v6, [Lqey;

    .line 49
    invoke-interface {v4, v7}, Ljava/util/List;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    move-result-object v4

    check-cast v4, [Lqey;

    :goto_5
    iput-object v4, v5, Lojj;->b:[Lqey;

    .line 50
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    move-result v4

    if-eqz v4, :cond_c

    sget-object v3, Lnih;->c:[F

    goto :goto_7

    .line 51
    :cond_c
    invoke-interface {v3}, Ljava/util/List;->size()I

    move-result v4

    .line 52
    new-array v7, v4, [F

    :goto_6
    if-ge v6, v4, :cond_d

    .line 53
    invoke-interface {v3, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Ljava/lang/Float;

    invoke-virtual {v8}, Ljava/lang/Float;->floatValue()F

    move-result v8

    aput v8, v7, v6

    add-int/lit8 v6, v6, 0x1

    goto :goto_6

    :cond_d
    move-object v3, v7

    .line 54
    :goto_7
    iput-object v3, v5, Lojj;->g:[F

    .line 55
    invoke-virtual {v5}, Lojj;->i()V

    move-object/from16 v4, p4

    iput-object v4, v5, Lojj;->c:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    move-wide/from16 v3, p5

    iput-wide v3, v5, Lojj;->d:J

    iget v3, v1, Lqmf;->e:F

    iget v4, v1, Lqmf;->f:F

    .line 56
    invoke-virtual {v5, v3, v4}, Lojj;->q(FF)V

    iget v3, v1, Lqmf;->c:F

    iget v4, v1, Lqmf;->d:F

    .line 57
    invoke-virtual {v5, v3, v4}, Lojj;->n(FF)V

    iget v3, v1, Lqmf;->g:F

    iput v3, v5, Lojj;->q:F

    .line 58
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/motioneventhandler/AbstractMotionEventHandler;->z()I

    move-result v3

    iput v3, v5, Lojj;->h:I

    iget-object v1, v1, Lqmf;->w:Ljava/util/ArrayList;

    .line 59
    invoke-virtual {v5, v1}, Lojj;->p(Ljava/util/List;)V

    .line 60
    invoke-interface {v2}, Lqml;->j()Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    move-result-object v1

    iget-object v1, v1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->b:Lqgi;

    iput-object v1, v5, Lojj;->s:Lqgi;

    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->f:Lqlo;

    const/4 v1, 0x2

    if-eqz v0, :cond_e

    iget-boolean v0, v0, Lqlo;->h:Z

    if-eqz v0, :cond_e

    const/4 v1, 0x3

    :cond_e
    iput v1, v5, Lojj;->w:I

    .line 61
    invoke-interface {v2, v5}, Lqml;->o(Lojj;)V

    :cond_f
    return-void
.end method

.method public final k(ZIIII)V
    .locals 0

    .line 1
    invoke-super/range {p0 .. p5}, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->k(ZIIII)V

    .line 2
    .line 3
    .line 4
    if-eqz p1, :cond_0

    .line 5
    .line 6
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/SpatialModelMotionEventHandler;->a:Lqlx;

    .line 7
    .line 8
    if-eqz p0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0}, Lqlx;->b()V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method

.method public final o(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/SpatialModelMotionEventHandler;->e:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/SpatialModelMotionEventHandler;->a:Lqlx;

    .line 7
    .line 8
    :cond_0
    invoke-super {p0, p1}, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->o(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method
