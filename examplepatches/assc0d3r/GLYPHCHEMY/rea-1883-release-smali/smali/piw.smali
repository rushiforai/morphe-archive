.class public final Lpiw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ltui;


# instance fields
.field public final a:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

.field public final b:Luci;

.field private final c:Landroid/util/SparseArray;

.field private final d:Lpiv;


# direct methods
.method public constructor <init>(Lpiv;Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;Luci;)V
    .locals 9

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v2, Landroid/util/SparseArray;

    .line 5
    .line 6
    invoke-direct {v2}, Landroid/util/SparseArray;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v2, p0, Lpiw;->c:Landroid/util/SparseArray;

    .line 10
    .line 11
    iput-object p1, p0, Lpiw;->d:Lpiv;

    .line 12
    .line 13
    iput-object p2, p0, Lpiw;->a:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 14
    .line 15
    iput-object p3, p0, Lpiw;->b:Luci;

    .line 16
    .line 17
    const-string p1, "LanguageConditionsManager.initializeConditionMatcherProviders"

    .line 18
    .line 19
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    :try_start_0
    iget-object v4, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->d:[I

    .line 23
    .line 24
    iget-object v5, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->e:[I

    .line 25
    .line 26
    iget-object v6, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->f:[I

    .line 27
    .line 28
    iget-object v7, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->g:[I

    .line 29
    .line 30
    iget-object v8, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->h:[I

    .line 31
    .line 32
    const/4 v3, 0x0

    .line 33
    move-object v1, p0

    .line 34
    move-object v0, p3

    .line 35
    invoke-static/range {v0 .. v8}, Lpiw;->e(Luci;Ltui;Landroid/util/SparseArray;Lskw;[I[I[I[I[I)V

    .line 36
    .line 37
    .line 38
    iget-object p0, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->a:Ljava/util/Map;

    .line 39
    .line 40
    invoke-interface {p0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 49
    .line 50
    .line 51
    move-result p1

    .line 52
    if-eqz p1, :cond_3

    .line 53
    .line 54
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    check-cast p1, Ljava/util/Map$Entry;

    .line 59
    .line 60
    invoke-interface {p1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object p2

    .line 64
    check-cast p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;

    .line 65
    .line 66
    iget-object p3, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->h:[I

    .line 67
    .line 68
    array-length p3, p3

    .line 69
    if-nez p3, :cond_0

    .line 70
    .line 71
    iget-object p3, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->i:[I

    .line 72
    .line 73
    array-length p3, p3

    .line 74
    if-nez p3, :cond_0

    .line 75
    .line 76
    iget-object p3, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->j:[I

    .line 77
    .line 78
    array-length p3, p3

    .line 79
    if-nez p3, :cond_0

    .line 80
    .line 81
    iget-object p3, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->k:[I

    .line 82
    .line 83
    array-length p3, p3

    .line 84
    if-nez p3, :cond_0

    .line 85
    .line 86
    iget-object p3, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->l:[I

    .line 87
    .line 88
    array-length p3, p3

    .line 89
    if-eqz p3, :cond_2

    .line 90
    .line 91
    :cond_0
    invoke-interface {p1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    move-result-object p1

    .line 95
    check-cast p1, Ljava/lang/String;

    .line 96
    .line 97
    invoke-static {p1}, Lskw;->h(Ljava/lang/String;)Lskw;

    .line 98
    .line 99
    .line 100
    move-result-object p3

    .line 101
    if-nez p3, :cond_1

    .line 102
    .line 103
    new-instance p3, Lsku;

    .line 104
    .line 105
    invoke-direct {p3}, Lsku;-><init>()V

    .line 106
    .line 107
    .line 108
    invoke-virtual {p3, p1}, Lsku;->b(Ljava/lang/String;)Lskw;

    .line 109
    .line 110
    .line 111
    move-result-object p3

    .line 112
    :cond_1
    move-object v3, p3

    .line 113
    iget-object v4, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->h:[I

    .line 114
    .line 115
    iget-object v5, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->i:[I

    .line 116
    .line 117
    iget-object v6, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->j:[I

    .line 118
    .line 119
    iget-object v7, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->k:[I

    .line 120
    .line 121
    iget-object v8, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->l:[I

    .line 122
    .line 123
    invoke-static/range {v0 .. v8}, Lpiw;->e(Luci;Ltui;Landroid/util/SparseArray;Lskw;[I[I[I[I[I)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 124
    .line 125
    .line 126
    :cond_2
    goto :goto_0

    .line 127
    :cond_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 128
    .line 129
    .line 130
    return-void

    .line 131
    :catchall_0
    move-exception v0

    .line 132
    move-object p0, v0

    .line 133
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 134
    .line 135
    .line 136
    throw p0
.end method

.method public static varargs a(Landroid/util/SparseIntArray;[[I)V
    .locals 6

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    :goto_0
    const/4 v2, 0x5

    .line 4
    if-ge v1, v2, :cond_1

    .line 5
    .line 6
    aget-object v2, p1, v1

    .line 7
    .line 8
    array-length v3, v2

    .line 9
    move v4, v0

    .line 10
    :goto_1
    if-ge v4, v3, :cond_0

    .line 11
    .line 12
    aget v5, v2, v4

    .line 13
    .line 14
    invoke-virtual {p0, v5, v5}, Landroid/util/SparseIntArray;->put(II)V

    .line 15
    .line 16
    .line 17
    add-int/lit8 v4, v4, 0x1

    .line 18
    .line 19
    goto :goto_1

    .line 20
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_1
    return-void
.end method

.method private static d(Landroid/util/SparseArray;ILskw;)V
    .locals 2

    .line 1
    if-eqz p2, :cond_1

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/util/Set;

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    new-instance v0, Lazq;

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-direct {v0, v1}, Lazq;-><init>(I)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {p0, p1, v0}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    :cond_0
    invoke-interface {v0, p2}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 21
    .line 22
    .line 23
    :cond_1
    return-void
.end method

.method private static e(Luci;Ltui;Landroid/util/SparseArray;Lskw;[I[I[I[I[I)V
    .locals 20

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    move-object/from16 v2, p2

    move-object/from16 v3, p3

    move-object/from16 v4, p4

    move-object/from16 v5, p5

    move-object/from16 v6, p6

    move-object/from16 v7, p7

    move-object/from16 v8, p8

    .line 1
    array-length v9, v4

    const/4 v11, 0x0

    :goto_0
    if-ge v11, v9, :cond_1

    aget v14, v4, v11

    iget-object v12, v0, Luci;->b:Ljava/lang/Object;

    check-cast v12, Landroid/util/SparseArray;

    .line 2
    invoke-virtual {v12, v14}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    move-result-object v13

    check-cast v13, Ltuj;

    if-nez v13, :cond_0

    move-object v15, v12

    new-instance v12, Ltvb;

    iget-object v13, v0, Luci;->a:Ljava/lang/Object;

    check-cast v13, Landroid/content/Context;

    move-object/from16 v16, v15

    .line 3
    invoke-static {v13}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    move-result-object v15

    const/16 v17, 0x1

    const/16 v18, 0x0

    move-object/from16 v19, v16

    move/from16 v16, v14

    move-object/from16 v10, v19

    invoke-direct/range {v12 .. v18}, Ltvb;-><init>(Landroid/content/Context;ILqzm;II[B)V

    iget v13, v12, Lttv;->b:I

    .line 4
    invoke-virtual {v10, v13, v12}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    move-object v13, v12

    .line 5
    :cond_0
    invoke-interface {v13, v1}, Ltuj;->c(Ltui;)V

    .line 6
    invoke-static {v2, v14, v3}, Lpiw;->d(Landroid/util/SparseArray;ILskw;)V

    add-int/lit8 v11, v11, 0x1

    goto :goto_0

    .line 7
    :cond_1
    array-length v4, v5

    const/4 v9, 0x0

    :goto_1
    if-ge v9, v4, :cond_3

    aget v12, v5, v9

    iget-object v10, v0, Luci;->b:Ljava/lang/Object;

    check-cast v10, Landroid/util/SparseArray;

    .line 8
    invoke-virtual {v10, v12}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    move-result-object v11

    check-cast v11, Ltuj;

    if-nez v11, :cond_2

    move-object v13, v10

    new-instance v10, Ltvb;

    iget-object v11, v0, Luci;->a:Ljava/lang/Object;

    check-cast v11, Landroid/content/Context;

    move-object v14, v13

    .line 9
    invoke-static {v11}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    move-result-object v13

    const/4 v15, 0x0

    move-object/from16 v16, v14

    move v14, v12

    move/from16 v17, v4

    move-object/from16 v4, v16

    invoke-direct/range {v10 .. v15}, Ltvb;-><init>(Landroid/content/Context;ILqzm;II)V

    iget v11, v10, Lttv;->b:I

    .line 10
    invoke-virtual {v4, v11, v10}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    move-object v11, v10

    goto :goto_2

    :cond_2
    move/from16 v17, v4

    .line 11
    :goto_2
    invoke-interface {v11, v1}, Ltuj;->c(Ltui;)V

    .line 12
    invoke-static {v2, v12, v3}, Lpiw;->d(Landroid/util/SparseArray;ILskw;)V

    add-int/lit8 v9, v9, 0x1

    move/from16 v4, v17

    goto :goto_1

    .line 13
    :cond_3
    array-length v4, v6

    const/4 v5, 0x0

    :goto_3
    if-ge v5, v4, :cond_5

    aget v9, v6, v5

    iget-object v10, v0, Luci;->b:Ljava/lang/Object;

    check-cast v10, Landroid/util/SparseArray;

    .line 14
    invoke-virtual {v10, v9}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    move-result-object v11

    check-cast v11, Ltuj;

    if-nez v11, :cond_4

    new-instance v11, Lttx;

    iget-object v12, v0, Luci;->a:Ljava/lang/Object;

    check-cast v12, Landroid/content/Context;

    const/4 v13, 0x0

    .line 15
    invoke-direct {v11, v12, v9, v13}, Lttx;-><init>(Landroid/content/Context;II)V

    iget v12, v11, Lttv;->b:I

    .line 16
    invoke-virtual {v10, v12, v11}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 17
    :cond_4
    invoke-interface {v11, v1}, Ltuj;->c(Ltui;)V

    .line 18
    invoke-static {v2, v9, v3}, Lpiw;->d(Landroid/util/SparseArray;ILskw;)V

    add-int/lit8 v5, v5, 0x1

    goto :goto_3

    :cond_5
    const/4 v13, 0x0

    .line 19
    array-length v4, v7

    move v5, v13

    :goto_4
    if-ge v5, v4, :cond_7

    aget v6, v7, v5

    iget-object v9, v0, Luci;->b:Ljava/lang/Object;

    check-cast v9, Landroid/util/SparseArray;

    .line 20
    invoke-virtual {v9, v6}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Ltuj;

    if-nez v10, :cond_6

    new-instance v10, Ltty;

    iget-object v11, v0, Luci;->a:Ljava/lang/Object;

    check-cast v11, Landroid/content/Context;

    .line 21
    invoke-direct {v10, v11, v6}, Ltty;-><init>(Landroid/content/Context;I)V

    iget v11, v10, Lttv;->b:I

    .line 22
    invoke-virtual {v9, v11, v10}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 23
    :cond_6
    invoke-interface {v10, v1}, Ltuj;->c(Ltui;)V

    .line 24
    invoke-static {v2, v6, v3}, Lpiw;->d(Landroid/util/SparseArray;ILskw;)V

    add-int/lit8 v5, v5, 0x1

    goto :goto_4

    .line 25
    :cond_7
    array-length v4, v8

    move v10, v13

    :goto_5
    if-ge v10, v4, :cond_9

    aget v5, v8, v10

    iget-object v6, v0, Luci;->b:Ljava/lang/Object;

    check-cast v6, Landroid/util/SparseArray;

    .line 26
    invoke-virtual {v6, v5}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Ltuj;

    if-eqz v6, :cond_8

    .line 27
    invoke-interface {v6, v1}, Ltuj;->c(Ltui;)V

    .line 28
    invoke-static {v2, v5, v3}, Lpiw;->d(Landroid/util/SparseArray;ILskw;)V

    add-int/lit8 v10, v10, 0x1

    goto :goto_5

    .line 29
    :cond_8
    iget-object v0, v0, Luci;->a:Ljava/lang/Object;

    new-instance v1, Ljava/util/NoSuchElementException;

    check-cast v0, Landroid/content/Context;

    .line 30
    invoke-virtual {v0, v5}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v0

    const-string v2, "Invalid SpecialConditionMatcherProvider: "

    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    invoke-direct {v1, v0}, Ljava/util/NoSuchElementException;-><init>(Ljava/lang/String;)V

    throw v1

    :cond_9
    return-void
.end method


# virtual methods
.method public final b(ILjava/lang/String;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lpiw;->c:Landroid/util/SparseArray;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    check-cast p1, Ljava/util/Set;

    .line 8
    .line 9
    iget-object p0, p0, Lpiw;->d:Lpiv;

    .line 10
    .line 11
    if-eqz p1, :cond_0

    .line 12
    .line 13
    check-cast p0, Lpiq;

    .line 14
    .line 15
    invoke-virtual {p0, p1, p2}, Lpiq;->ad(Ljava/util/Collection;Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    const/4 p1, 0x0

    .line 19
    invoke-virtual {p0, p2, p1}, Lpiq;->W(Ljava/lang/String;Z)V

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    check-cast p0, Lpiq;

    .line 24
    .line 25
    const/4 p1, 0x0

    .line 26
    invoke-virtual {p0, p1, p2}, Lpiq;->ad(Ljava/util/Collection;Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    const/4 p1, 0x1

    .line 30
    invoke-virtual {p0, p2, p1}, Lpiq;->W(Ljava/lang/String;Z)V

    .line 31
    .line 32
    .line 33
    :goto_0
    return-void
.end method

.method public final varargs c(Ltuy;[[I)V
    .locals 7

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    :goto_0
    const/4 v2, 0x5

    .line 4
    if-ge v1, v2, :cond_1

    .line 5
    .line 6
    aget-object v2, p2, v1

    .line 7
    .line 8
    array-length v3, v2

    .line 9
    move v4, v0

    .line 10
    :goto_1
    if-ge v4, v3, :cond_0

    .line 11
    .line 12
    aget v5, v2, v4

    .line 13
    .line 14
    iget-object v6, p0, Lpiw;->b:Luci;

    .line 15
    .line 16
    invoke-virtual {v6, v5}, Luci;->a(I)Ltuj;

    .line 17
    .line 18
    .line 19
    move-result-object v5

    .line 20
    invoke-interface {v5}, Ltuj;->b()Ltuh;

    .line 21
    .line 22
    .line 23
    move-result-object v5

    .line 24
    invoke-virtual {p1, v5}, Ltuy;->b(Ltuh;)V

    .line 25
    .line 26
    .line 27
    add-int/lit8 v4, v4, 0x1

    .line 28
    .line 29
    goto :goto_1

    .line 30
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_1
    return-void
.end method
