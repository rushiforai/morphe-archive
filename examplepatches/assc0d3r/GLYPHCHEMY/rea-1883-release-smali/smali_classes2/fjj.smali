.class final Lfjj;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field private static final b:Lwsg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/agenticdictation/extension/BiasingEditMetrics"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfjj;->a:Lxhg;

    .line 8
    .line 9
    sget-object v0, Lwqj;->b:Lwqk;

    .line 10
    .line 11
    invoke-static {v0}, Lwsg;->c(Lwqk;)Lwsg;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-virtual {v0}, Lwsg;->a()Lwsg;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    invoke-virtual {v0}, Lwsg;->h()Lwsg;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Lfjj;->b:Lwsg;

    .line 24
    .line 25
    return-void
.end method

.method public static a(Ljava/lang/CharSequence;)Lwyx;
    .locals 3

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
    sget-object v1, Lfjj;->b:Lwsg;

    .line 8
    .line 9
    invoke-virtual {v1, p0}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    if-eqz v1, :cond_1

    .line 22
    .line 23
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    check-cast v1, Ljava/lang/String;

    .line 28
    .line 29
    invoke-static {v1}, Lioa;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    .line 34
    .line 35
    .line 36
    move-result v2

    .line 37
    if-nez v2, :cond_0

    .line 38
    .line 39
    invoke-virtual {v0, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    :cond_0
    goto :goto_0

    .line 43
    :cond_1
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    return-object p0
.end method

.method public static b(Ljava/util/List;)Ljava/util/Map;
    .locals 4

    .line 1
    new-instance v0, Ljava/util/HashMap;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 4
    .line 5
    .line 6
    check-cast p0, Lwyx;

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    invoke-virtual {p0, v1}, Lwyx;->E(I)Lxfp;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    if-eqz v2, :cond_0

    .line 18
    .line 19
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    check-cast v2, Ljava/lang/String;

    .line 24
    .line 25
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    invoke-static {v0, v2, v3}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v3

    .line 33
    check-cast v3, Ljava/lang/Integer;

    .line 34
    .line 35
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 36
    .line 37
    .line 38
    move-result v3

    .line 39
    add-int/lit8 v3, v3, 0x1

    .line 40
    .line 41
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 42
    .line 43
    .line 44
    move-result-object v3

    .line 45
    invoke-interface {v0, v2, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_0
    return-object v0
.end method

.method public static c(Ljava/util/Map;Ljava/lang/String;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 3
    .line 4
    .line 5
    move-result-object v0

    .line 6
    invoke-static {p0, p1, v0}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    check-cast v0, Ljava/lang/Integer;

    .line 11
    .line 12
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    add-int/lit8 v0, v0, -0x1

    .line 17
    .line 18
    if-lez v0, :cond_0

    .line 19
    .line 20
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    invoke-interface {p0, p1, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    invoke-interface {p0, p1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    :goto_0
    return-void
.end method

.method public static d(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)Z
    .locals 5

    .line 1
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-virtual {v0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-static {p0, v0, p3}, Lfjj;->e(Ljava/lang/String;Ljava/lang/String;I)Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    const/4 v2, 0x0

    .line 18
    if-eqz v1, :cond_4

    .line 19
    .line 20
    invoke-static {p0, p1, p3}, Lfjj;->e(Ljava/lang/String;Ljava/lang/String;I)Z

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    invoke-static {p0, p2, p3}, Lfjj;->e(Ljava/lang/String;Ljava/lang/String;I)Z

    .line 25
    .line 26
    .line 27
    move-result p3

    .line 28
    const/4 v3, 0x1

    .line 29
    if-nez v1, :cond_0

    .line 30
    .line 31
    if-eqz p3, :cond_3

    .line 32
    .line 33
    :cond_0
    invoke-static {p0, v0}, Lfjj;->g(Ljava/lang/String;Ljava/lang/String;)I

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    const v4, 0x7fffffff

    .line 38
    .line 39
    .line 40
    if-eqz v1, :cond_1

    .line 41
    .line 42
    invoke-static {p0, p1}, Lfjj;->g(Ljava/lang/String;Ljava/lang/String;)I

    .line 43
    .line 44
    .line 45
    move-result p1

    .line 46
    invoke-static {v4, p1}, Ljava/lang/Math;->min(II)I

    .line 47
    .line 48
    .line 49
    move-result v4

    .line 50
    :cond_1
    if-eqz p3, :cond_2

    .line 51
    .line 52
    invoke-static {p0, p2}, Lfjj;->g(Ljava/lang/String;Ljava/lang/String;)I

    .line 53
    .line 54
    .line 55
    move-result p0

    .line 56
    invoke-static {v4, p0}, Ljava/lang/Math;->min(II)I

    .line 57
    .line 58
    .line 59
    move-result v4

    .line 60
    :cond_2
    if-ge v0, v4, :cond_4

    .line 61
    .line 62
    :cond_3
    move v2, v3

    .line 63
    :cond_4
    return v2
.end method

.method public static e(Ljava/lang/String;Ljava/lang/String;I)Z
    .locals 10

    .line 1
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    const/4 v2, 0x3

    .line 7
    if-lt v0, v2, :cond_3

    .line 8
    .line 9
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-lt v0, v2, :cond_3

    .line 14
    .line 15
    invoke-static {p0, p1}, Lfjj;->f(Ljava/lang/String;Ljava/lang/String;)I

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 20
    .line 21
    .line 22
    move-result v3

    .line 23
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 24
    .line 25
    .line 26
    move-result v4

    .line 27
    invoke-static {v3, v4}, Ljava/lang/Math;->max(II)I

    .line 28
    .line 29
    .line 30
    move-result v3

    .line 31
    shl-int/lit8 v4, v0, 0x1

    .line 32
    .line 33
    const/4 v5, 0x1

    .line 34
    if-lt v4, v3, :cond_2

    .line 35
    .line 36
    invoke-static {p0}, Liod;->f(Ljava/lang/String;)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object v4

    .line 40
    invoke-static {p1}, Liod;->f(Ljava/lang/String;)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v6

    .line 44
    invoke-static {v4, v6}, Lfjj;->f(Ljava/lang/String;Ljava/lang/String;)I

    .line 45
    .line 46
    .line 47
    move-result v7

    .line 48
    if-eqz v7, :cond_1

    .line 49
    .line 50
    invoke-virtual {p0, v1}, Ljava/lang/String;->charAt(I)C

    .line 51
    .line 52
    .line 53
    move-result v8

    .line 54
    invoke-virtual {p1, v1}, Ljava/lang/String;->charAt(I)C

    .line 55
    .line 56
    .line 57
    move-result v9

    .line 58
    if-ne v8, v9, :cond_0

    .line 59
    .line 60
    invoke-static {p0}, Liod;->c(Ljava/lang/String;)Ljava/lang/String;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    invoke-virtual {p0, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 65
    .line 66
    .line 67
    move-result p0

    .line 68
    if-nez p0, :cond_1

    .line 69
    .line 70
    invoke-static {p1}, Liod;->c(Ljava/lang/String;)Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    invoke-virtual {v4, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 75
    .line 76
    .line 77
    move-result p0

    .line 78
    if-nez p0, :cond_1

    .line 79
    .line 80
    :cond_0
    if-gt v7, p2, :cond_3

    .line 81
    .line 82
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    .line 83
    .line 84
    .line 85
    move-result p0

    .line 86
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 87
    .line 88
    .line 89
    move-result p1

    .line 90
    invoke-static {p0, p1}, Ljava/lang/Math;->min(II)I

    .line 91
    .line 92
    .line 93
    move-result p0

    .line 94
    if-lt p0, v2, :cond_3

    .line 95
    .line 96
    goto :goto_0

    .line 97
    :cond_1
    add-int/lit8 v3, v3, -0x2

    .line 98
    .line 99
    const/4 p0, 0x2

    .line 100
    invoke-static {p0, v3}, Ljava/lang/Math;->max(II)I

    .line 101
    .line 102
    .line 103
    move-result p0

    .line 104
    if-gt v0, p0, :cond_3

    .line 105
    .line 106
    :cond_2
    :goto_0
    move v1, v5

    .line 107
    :cond_3
    return v1
.end method

.method private static f(Ljava/lang/String;Ljava/lang/String;)I
    .locals 13

    .line 1
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    add-int/lit8 v1, v0, 0x1

    .line 6
    .line 7
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    add-int/lit8 v3, v2, 0x1

    .line 12
    .line 13
    const/4 v4, 0x2

    .line 14
    new-array v4, v4, [I

    .line 15
    .line 16
    const/4 v5, 0x1

    .line 17
    aput v3, v4, v5

    .line 18
    .line 19
    const/4 v3, 0x0

    .line 20
    aput v1, v4, v3

    .line 21
    .line 22
    sget-object v1, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 23
    .line 24
    invoke-static {v1, v4}, Ljava/lang/reflect/Array;->newInstance(Ljava/lang/Class;[I)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    check-cast v1, [[I

    .line 29
    .line 30
    move v4, v3

    .line 31
    :goto_0
    if-gt v4, v0, :cond_0

    .line 32
    .line 33
    aget-object v6, v1, v4

    .line 34
    .line 35
    aput v4, v6, v3

    .line 36
    .line 37
    add-int/lit8 v4, v4, 0x1

    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_0
    move v4, v3

    .line 41
    :goto_1
    if-gt v4, v2, :cond_1

    .line 42
    .line 43
    aget-object v6, v1, v3

    .line 44
    .line 45
    aput v4, v6, v4

    .line 46
    .line 47
    add-int/lit8 v4, v4, 0x1

    .line 48
    .line 49
    goto :goto_1

    .line 50
    :cond_1
    move v4, v5

    .line 51
    :goto_2
    if-gt v4, v0, :cond_5

    .line 52
    .line 53
    move v6, v5

    .line 54
    :goto_3
    if-gt v6, v2, :cond_4

    .line 55
    .line 56
    add-int/lit8 v7, v4, -0x1

    .line 57
    .line 58
    invoke-virtual {p0, v7}, Ljava/lang/String;->charAt(I)C

    .line 59
    .line 60
    .line 61
    move-result v8

    .line 62
    add-int/lit8 v9, v6, -0x1

    .line 63
    .line 64
    invoke-virtual {p1, v9}, Ljava/lang/String;->charAt(I)C

    .line 65
    .line 66
    .line 67
    move-result v10

    .line 68
    if-ne v8, v10, :cond_2

    .line 69
    .line 70
    move v8, v3

    .line 71
    goto :goto_4

    .line 72
    :cond_2
    move v8, v5

    .line 73
    :goto_4
    aget-object v10, v1, v4

    .line 74
    .line 75
    aget-object v11, v1, v7

    .line 76
    .line 77
    aget v11, v11, v6

    .line 78
    .line 79
    add-int/2addr v11, v5

    .line 80
    aget v12, v10, v9

    .line 81
    .line 82
    add-int/2addr v12, v5

    .line 83
    invoke-static {v11, v12}, Ljava/lang/Math;->min(II)I

    .line 84
    .line 85
    .line 86
    move-result v11

    .line 87
    aget-object v12, v1, v7

    .line 88
    .line 89
    aget v12, v12, v9

    .line 90
    .line 91
    add-int/2addr v12, v8

    .line 92
    invoke-static {v11, v12}, Ljava/lang/Math;->min(II)I

    .line 93
    .line 94
    .line 95
    move-result v8

    .line 96
    aput v8, v10, v6

    .line 97
    .line 98
    if-le v4, v5, :cond_3

    .line 99
    .line 100
    if-le v6, v5, :cond_3

    .line 101
    .line 102
    invoke-virtual {p0, v7}, Ljava/lang/String;->charAt(I)C

    .line 103
    .line 104
    .line 105
    move-result v7

    .line 106
    add-int/lit8 v8, v6, -0x2

    .line 107
    .line 108
    invoke-virtual {p1, v8}, Ljava/lang/String;->charAt(I)C

    .line 109
    .line 110
    .line 111
    move-result v10

    .line 112
    if-ne v7, v10, :cond_3

    .line 113
    .line 114
    add-int/lit8 v7, v4, -0x2

    .line 115
    .line 116
    invoke-virtual {p0, v7}, Ljava/lang/String;->charAt(I)C

    .line 117
    .line 118
    .line 119
    move-result v10

    .line 120
    invoke-virtual {p1, v9}, Ljava/lang/String;->charAt(I)C

    .line 121
    .line 122
    .line 123
    move-result v9

    .line 124
    if-ne v10, v9, :cond_3

    .line 125
    .line 126
    aget-object v9, v1, v4

    .line 127
    .line 128
    aget v10, v9, v6

    .line 129
    .line 130
    aget-object v7, v1, v7

    .line 131
    .line 132
    aget v7, v7, v8

    .line 133
    .line 134
    add-int/2addr v7, v5

    .line 135
    invoke-static {v10, v7}, Ljava/lang/Math;->min(II)I

    .line 136
    .line 137
    .line 138
    move-result v7

    .line 139
    aput v7, v9, v6

    .line 140
    .line 141
    :cond_3
    add-int/lit8 v6, v6, 0x1

    .line 142
    .line 143
    goto :goto_3

    .line 144
    :cond_4
    add-int/lit8 v4, v4, 0x1

    .line 145
    .line 146
    goto :goto_2

    .line 147
    :cond_5
    aget-object p0, v1, v0

    .line 148
    .line 149
    aget p0, p0, v2

    .line 150
    .line 151
    return p0
.end method

.method private static g(Ljava/lang/String;Ljava/lang/String;)I
    .locals 2

    .line 1
    invoke-static {p0}, Liod;->f(Ljava/lang/String;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {p1}, Liod;->f(Ljava/lang/String;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-static {v0, v1}, Lfjj;->f(Ljava/lang/String;Ljava/lang/String;)I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    shl-int/lit8 v0, v0, 0x10

    .line 14
    .line 15
    invoke-static {p0, p1}, Lfjj;->f(Ljava/lang/String;Ljava/lang/String;)I

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    add-int/2addr v0, p0

    .line 20
    return v0
.end method
