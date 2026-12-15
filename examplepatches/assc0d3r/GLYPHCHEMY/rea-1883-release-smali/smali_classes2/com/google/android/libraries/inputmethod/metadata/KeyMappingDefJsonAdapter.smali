.class public final Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDefJsonAdapter;
.super Labqz;
.source "PG"


# instance fields
.field private final a:Labqz;

.field private final b:Labqz;

.field private final c:Laaqh;


# direct methods
.method public constructor <init>(Labrt;)V
    .locals 9

    .line 1
    const-string v0, "moshi"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Labqz;-><init>()V

    .line 7
    .line 8
    .line 9
    const-string v0, "viewToKeyMapping"

    .line 10
    .line 11
    const-string v1, "viewToKeyGroupMapping"

    .line 12
    .line 13
    filled-new-array {v0, v1}, [Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    invoke-static {v2}, Laaab;->a([Ljava/lang/String;)Laaqh;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    iput-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDefJsonAdapter;->c:Laaqh;

    .line 22
    .line 23
    const-class v2, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 24
    .line 25
    const/4 v3, 0x1

    .line 26
    new-array v4, v3, [Ljava/lang/reflect/Type;

    .line 27
    .line 28
    new-array v5, v3, [Ljava/lang/reflect/Type;

    .line 29
    .line 30
    const/4 v6, 0x0

    .line 31
    aput-object v2, v5, v6

    .line 32
    .line 33
    const-class v7, Lqhc;

    .line 34
    .line 35
    invoke-static {v7, v5}, Laajw;->c(Ljava/lang/reflect/Type;[Ljava/lang/reflect/Type;)Ljava/lang/reflect/ParameterizedType;

    .line 36
    .line 37
    .line 38
    move-result-object v5

    .line 39
    aput-object v5, v4, v6

    .line 40
    .line 41
    const-class v5, Landroid/util/SparseArray;

    .line 42
    .line 43
    invoke-static {v5, v4}, Laajw;->c(Ljava/lang/reflect/Type;[Ljava/lang/reflect/Type;)Ljava/lang/reflect/ParameterizedType;

    .line 44
    .line 45
    .line 46
    move-result-object v4

    .line 47
    sget-object v8, Lacuq;->a:Lacuq;

    .line 48
    .line 49
    invoke-virtual {p1, v4, v8, v0}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDefJsonAdapter;->a:Labqz;

    .line 54
    .line 55
    new-array v0, v3, [Ljava/lang/reflect/Type;

    .line 56
    .line 57
    new-array v3, v3, [Ljava/lang/reflect/Type;

    .line 58
    .line 59
    invoke-static {v2}, Laajw;->b(Ljava/lang/reflect/Type;)Ljava/lang/reflect/GenericArrayType;

    .line 60
    .line 61
    .line 62
    move-result-object v2

    .line 63
    aput-object v2, v3, v6

    .line 64
    .line 65
    invoke-static {v7, v3}, Laajw;->c(Ljava/lang/reflect/Type;[Ljava/lang/reflect/Type;)Ljava/lang/reflect/ParameterizedType;

    .line 66
    .line 67
    .line 68
    move-result-object v2

    .line 69
    aput-object v2, v0, v6

    .line 70
    .line 71
    invoke-static {v5, v0}, Laajw;->c(Ljava/lang/reflect/Type;[Ljava/lang/reflect/Type;)Ljava/lang/reflect/ParameterizedType;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    invoke-virtual {p1, v0, v8, v1}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 76
    .line 77
    .line 78
    move-result-object p1

    .line 79
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDefJsonAdapter;->b:Labqz;

    .line 80
    .line 81
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Labre;)Ljava/lang/Object;
    .locals 6

    .line 1
    invoke-virtual {p1}, Labre;->g()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    move-object v1, v0

    .line 6
    :goto_0
    invoke-virtual {p1}, Labre;->m()Z

    .line 7
    .line 8
    .line 9
    move-result v2

    .line 10
    const-string v3, "viewToKeyGroupMapping"

    .line 11
    .line 12
    const-string v4, "viewToKeyMapping"

    .line 13
    .line 14
    if-eqz v2, :cond_3

    .line 15
    .line 16
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDefJsonAdapter;->c:Laaqh;

    .line 17
    .line 18
    invoke-virtual {p1, v2}, Labre;->p(Laaqh;)I

    .line 19
    .line 20
    .line 21
    move-result v2

    .line 22
    const/4 v5, -0x1

    .line 23
    if-eq v2, v5, :cond_1

    .line 24
    .line 25
    if-eqz v2, :cond_0

    .line 26
    .line 27
    const/4 v4, 0x1

    .line 28
    if-ne v2, v4, :cond_2

    .line 29
    .line 30
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDefJsonAdapter;->b:Labqz;

    .line 31
    .line 32
    invoke-virtual {v1, p1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    check-cast v1, Landroid/util/SparseArray;

    .line 37
    .line 38
    if-nez v1, :cond_2

    .line 39
    .line 40
    invoke-static {v3, v3, p1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    throw p0

    .line 45
    :cond_0
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDefJsonAdapter;->a:Labqz;

    .line 46
    .line 47
    invoke-virtual {v0, p1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    check-cast v0, Landroid/util/SparseArray;

    .line 52
    .line 53
    if-nez v0, :cond_2

    .line 54
    .line 55
    invoke-static {v4, v4, p1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    throw p0

    .line 60
    :cond_1
    invoke-virtual {p1}, Labre;->k()V

    .line 61
    .line 62
    .line 63
    invoke-virtual {p1}, Labre;->l()V

    .line 64
    .line 65
    .line 66
    :cond_2
    goto :goto_0

    .line 67
    :cond_3
    invoke-virtual {p1}, Labre;->i()V

    .line 68
    .line 69
    .line 70
    new-instance p0, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;

    .line 71
    .line 72
    if-eqz v0, :cond_5

    .line 73
    .line 74
    if-eqz v1, :cond_4

    .line 75
    .line 76
    invoke-direct {p0, v0, v1}, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;-><init>(Landroid/util/SparseArray;Landroid/util/SparseArray;)V

    .line 77
    .line 78
    .line 79
    return-object p0

    .line 80
    :cond_4
    invoke-static {v3, v3, p1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    throw p0

    .line 85
    :cond_5
    invoke-static {v4, v4, p1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    throw p0
.end method

.method public final bridge synthetic b(Labrh;Ljava/lang/Object;)V
    .locals 2

    .line 1
    check-cast p2, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;

    .line 2
    .line 3
    if-eqz p2, :cond_0

    .line 4
    .line 5
    invoke-virtual {p1}, Labrh;->d()V

    .line 6
    .line 7
    .line 8
    const-string v0, "viewToKeyMapping"

    .line 9
    .line 10
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDefJsonAdapter;->a:Labqz;

    .line 14
    .line 15
    iget-object v1, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;->b:Landroid/util/SparseArray;

    .line 16
    .line 17
    invoke-virtual {v0, p1, v1}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    const-string v0, "viewToKeyGroupMapping"

    .line 21
    .line 22
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDefJsonAdapter;->b:Labqz;

    .line 26
    .line 27
    iget-object p2, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;->c:Landroid/util/SparseArray;

    .line 28
    .line 29
    invoke-virtual {p0, p1, p2}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {p1}, Labrh;->e()V

    .line 33
    .line 34
    .line 35
    return-void

    .line 36
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 37
    .line 38
    const-string p1, "value was null! Wrap in .nullSafe() to write nullable values."

    .line 39
    .line 40
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    throw p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "GeneratedJsonAdapter(KeyMappingDef)"

    .line 2
    .line 3
    return-object p0
.end method
