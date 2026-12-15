.class public final Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfoJsonAdapter;
.super Labqz;
.source "PG"


# instance fields
.field private final a:Labqz;

.field private final b:Labqz;

.field private final c:Labqz;

.field private final d:Labqz;

.field private final e:Laaqh;


# direct methods
.method public constructor <init>(Labrt;)V
    .locals 7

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
    const-string v0, "kbType"

    .line 10
    .line 11
    const-string v1, "initialStates"

    .line 12
    .line 13
    const-string v2, "keyboardSources"

    .line 14
    .line 15
    const-string v3, "extraValues"

    .line 16
    .line 17
    filled-new-array {v0, v1, v2, v3}, [Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v4

    .line 21
    invoke-static {v4}, Laaab;->a([Ljava/lang/String;)Laaqh;

    .line 22
    .line 23
    .line 24
    move-result-object v4

    .line 25
    iput-object v4, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfoJsonAdapter;->e:Laaqh;

    .line 26
    .line 27
    const-class v4, Lqge;

    .line 28
    .line 29
    sget-object v5, Lacuq;->a:Lacuq;

    .line 30
    .line 31
    invoke-virtual {p1, v4, v5, v0}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfoJsonAdapter;->a:Labqz;

    .line 36
    .line 37
    sget-object v0, Ljava/lang/Long;->TYPE:Ljava/lang/Class;

    .line 38
    .line 39
    new-instance v4, Lqft;

    .line 40
    .line 41
    const/4 v6, 0x1

    .line 42
    invoke-direct {v4, v6}, Lqft;-><init>(I)V

    .line 43
    .line 44
    .line 45
    invoke-static {v4}, Lzws;->S(Ljava/lang/Object;)Ljava/util/Set;

    .line 46
    .line 47
    .line 48
    move-result-object v4

    .line 49
    invoke-virtual {p1, v0, v4, v1}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfoJsonAdapter;->b:Labqz;

    .line 54
    .line 55
    const-class v0, Lqga;

    .line 56
    .line 57
    new-array v1, v6, [Ljava/lang/reflect/Type;

    .line 58
    .line 59
    const/4 v4, 0x0

    .line 60
    aput-object v0, v1, v4

    .line 61
    .line 62
    const-class v0, Ljava/util/List;

    .line 63
    .line 64
    invoke-static {v0, v1}, Laajw;->c(Ljava/lang/reflect/Type;[Ljava/lang/reflect/Type;)Ljava/lang/reflect/ParameterizedType;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    invoke-virtual {p1, v0, v5, v2}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfoJsonAdapter;->c:Labqz;

    .line 73
    .line 74
    const-class v0, Lqel;

    .line 75
    .line 76
    invoke-virtual {p1, v0, v5, v3}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 77
    .line 78
    .line 79
    move-result-object p1

    .line 80
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfoJsonAdapter;->d:Labqz;

    .line 81
    .line 82
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Labre;)Ljava/lang/Object;
    .locals 9

    .line 1
    invoke-virtual {p1}, Labre;->g()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    move-object v1, v0

    .line 6
    move-object v4, v1

    .line 7
    move-object v5, v4

    .line 8
    :goto_0
    invoke-virtual {p1}, Labre;->m()Z

    .line 9
    .line 10
    .line 11
    move-result v2

    .line 12
    const-string v6, "extraValues"

    .line 13
    .line 14
    const-string v3, "initialStates"

    .line 15
    .line 16
    const-string v7, "kbType"

    .line 17
    .line 18
    if-eqz v2, :cond_6

    .line 19
    .line 20
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfoJsonAdapter;->e:Laaqh;

    .line 21
    .line 22
    invoke-virtual {p1, v2}, Labre;->p(Laaqh;)I

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    const/4 v8, -0x1

    .line 27
    if-eq v2, v8, :cond_4

    .line 28
    .line 29
    if-eqz v2, :cond_3

    .line 30
    .line 31
    const/4 v7, 0x1

    .line 32
    if-eq v2, v7, :cond_2

    .line 33
    .line 34
    const/4 v3, 0x2

    .line 35
    if-eq v2, v3, :cond_1

    .line 36
    .line 37
    const/4 v3, 0x3

    .line 38
    if-ne v2, v3, :cond_5

    .line 39
    .line 40
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfoJsonAdapter;->d:Labqz;

    .line 41
    .line 42
    invoke-virtual {v2, p1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v2

    .line 46
    check-cast v2, Lqel;

    .line 47
    .line 48
    if-eqz v2, :cond_0

    .line 49
    .line 50
    move-object v5, v2

    .line 51
    goto :goto_1

    .line 52
    :cond_0
    invoke-static {v6, v6, p1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    throw p0

    .line 57
    :cond_1
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfoJsonAdapter;->c:Labqz;

    .line 58
    .line 59
    invoke-virtual {v2, p1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object v2

    .line 63
    check-cast v2, Ljava/util/List;

    .line 64
    .line 65
    move-object v4, v2

    .line 66
    goto :goto_1

    .line 67
    :cond_2
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfoJsonAdapter;->b:Labqz;

    .line 68
    .line 69
    invoke-virtual {v0, p1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    check-cast v0, Ljava/lang/Long;

    .line 74
    .line 75
    if-nez v0, :cond_5

    .line 76
    .line 77
    invoke-static {v3, v3, p1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    throw p0

    .line 82
    :cond_3
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfoJsonAdapter;->a:Labqz;

    .line 83
    .line 84
    invoke-virtual {v1, p1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v1

    .line 88
    check-cast v1, Lqge;

    .line 89
    .line 90
    if-nez v1, :cond_5

    .line 91
    .line 92
    invoke-static {v7, v7, p1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    throw p0

    .line 97
    :cond_4
    invoke-virtual {p1}, Labre;->k()V

    .line 98
    .line 99
    .line 100
    invoke-virtual {p1}, Labre;->l()V

    .line 101
    .line 102
    .line 103
    :cond_5
    :goto_1
    goto :goto_0

    .line 104
    :cond_6
    invoke-virtual {p1}, Labre;->i()V

    .line 105
    .line 106
    .line 107
    move-object p0, v0

    .line 108
    new-instance v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfo;

    .line 109
    .line 110
    if-eqz v1, :cond_9

    .line 111
    .line 112
    if-eqz p0, :cond_8

    .line 113
    .line 114
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 115
    .line 116
    .line 117
    move-result-wide v2

    .line 118
    if-eqz v5, :cond_7

    .line 119
    .line 120
    invoke-direct/range {v0 .. v5}, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfo;-><init>(Lqge;JLjava/util/List;Lqel;)V

    .line 121
    .line 122
    .line 123
    return-object v0

    .line 124
    :cond_7
    invoke-static {v6, v6, p1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 125
    .line 126
    .line 127
    move-result-object p0

    .line 128
    throw p0

    .line 129
    :cond_8
    invoke-static {v3, v3, p1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    throw p0

    .line 134
    :cond_9
    invoke-static {v7, v7, p1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 135
    .line 136
    .line 137
    move-result-object p0

    .line 138
    throw p0
.end method

.method public final bridge synthetic b(Labrh;Ljava/lang/Object;)V
    .locals 3

    .line 1
    check-cast p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfo;

    .line 2
    .line 3
    if-eqz p2, :cond_0

    .line 4
    .line 5
    invoke-virtual {p1}, Labrh;->d()V

    .line 6
    .line 7
    .line 8
    const-string v0, "kbType"

    .line 9
    .line 10
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfoJsonAdapter;->a:Labqz;

    .line 14
    .line 15
    iget-object v1, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfo;->a:Lqge;

    .line 16
    .line 17
    invoke-virtual {v0, p1, v1}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    const-string v0, "initialStates"

    .line 21
    .line 22
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfoJsonAdapter;->b:Labqz;

    .line 26
    .line 27
    iget-wide v1, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfo;->b:J

    .line 28
    .line 29
    invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    invoke-virtual {v0, p1, v1}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    const-string v0, "keyboardSources"

    .line 37
    .line 38
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfoJsonAdapter;->c:Labqz;

    .line 42
    .line 43
    iget-object v1, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfo;->c:Ljava/util/List;

    .line 44
    .line 45
    invoke-virtual {v0, p1, v1}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 46
    .line 47
    .line 48
    const-string v0, "extraValues"

    .line 49
    .line 50
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfoJsonAdapter;->d:Labqz;

    .line 54
    .line 55
    iget-object p2, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfo;->d:Lqel;

    .line 56
    .line 57
    invoke-virtual {p0, p1, p2}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {p1}, Labrh;->e()V

    .line 61
    .line 62
    .line 63
    return-void

    .line 64
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 65
    .line 66
    const-string p1, "value was null! Wrap in .nullSafe() to write nullable values."

    .line 67
    .line 68
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    throw p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "GeneratedJsonAdapter(KeyboardDefInfo)"

    .line 2
    .line 3
    return-object p0
.end method
