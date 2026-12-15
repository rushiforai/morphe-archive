.class public final Liyx;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field private static final u:Lkii;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Lqgi;

.field public final d:Lacxs;

.field public e:Landroid/view/View;

.field public f:Landroid/view/View;

.field public g:Landroid/view/View;

.field public h:Liyr;

.field public i:I

.field public j:Z

.field public k:Z

.field public l:Liyq;

.field public final m:Ljava/util/EnumMap;

.field public final n:Ljava/util/EnumMap;

.field public o:I

.field public p:Landroid/view/inputmethod/CursorAnchorInfo;

.field public q:I

.field public final r:Lpvv;

.field public final s:Loki;

.field private final t:Lacxh;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lkii;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Liyx;->u:Lkii;

    .line 7
    .line 8
    const-string v0, "com/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsHolder"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Liyx;->a:Lxhg;

    .line 15
    .line 16
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Loki;Lqgi;Lacxh;Lacxs;)V
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "applicationContext"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    if-nez p2, :cond_1

    .line 9
    .line 10
    const-string v0, "delegate"

    .line 11
    .line 12
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    :cond_1
    if-nez p3, :cond_2

    .line 16
    .line 17
    const-string v0, "keyboardViewType"

    .line 18
    .line 19
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    :cond_2
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 23
    .line 24
    .line 25
    iput-object p1, p0, Liyx;->b:Landroid/content/Context;

    .line 26
    .line 27
    iput-object p2, p0, Liyx;->s:Loki;

    .line 28
    .line 29
    iput-object p3, p0, Liyx;->c:Lqgi;

    .line 30
    .line 31
    iput-object p4, p0, Liyx;->t:Lacxh;

    .line 32
    .line 33
    iput-object p5, p0, Liyx;->d:Lacxs;

    .line 34
    .line 35
    sget-object p1, Liyq;->a:Liyq;

    .line 36
    .line 37
    iput-object p1, p0, Liyx;->l:Liyq;

    .line 38
    .line 39
    new-instance p1, Ljava/util/EnumMap;

    .line 40
    .line 41
    const-class p2, Lrbl;

    .line 42
    .line 43
    invoke-direct {p1, p2}, Ljava/util/EnumMap;-><init>(Ljava/lang/Class;)V

    .line 44
    .line 45
    .line 46
    iput-object p1, p0, Liyx;->m:Ljava/util/EnumMap;

    .line 47
    .line 48
    new-instance p1, Ljava/util/EnumMap;

    .line 49
    .line 50
    invoke-direct {p1, p2}, Ljava/util/EnumMap;-><init>(Ljava/lang/Class;)V

    .line 51
    .line 52
    .line 53
    iput-object p1, p0, Liyx;->n:Ljava/util/EnumMap;

    .line 54
    .line 55
    const/4 p1, -0x1

    .line 56
    iput p1, p0, Liyx;->o:I

    .line 57
    .line 58
    new-instance p1, Liyw;

    .line 59
    .line 60
    invoke-direct {p1, p0}, Liyw;-><init>(Liyx;)V

    .line 61
    .line 62
    .line 63
    iput-object p1, p0, Liyx;->r:Lpvv;

    .line 64
    .line 65
    return-void
.end method

.method private final k()V
    .locals 1

    .line 1
    iget-object v0, p0, Liyx;->h:Liyr;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0}, Liyr;->f()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput v0, p0, Liyx;->q:I

    .line 10
    .line 11
    const/4 v0, -0x1

    .line 12
    iput v0, p0, Liyx;->o:I

    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method private final l(I)V
    .locals 2

    .line 1
    iget-object v0, p0, Liyx;->g:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Liyx;->c:Lqgi;

    .line 6
    .line 7
    sget-object v1, Lqgi;->d:Lqgi;

    .line 8
    .line 9
    if-ne p0, v1, :cond_0

    .line 10
    .line 11
    invoke-virtual {v0}, Landroid/view/View;->getVisibility()I

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-eq p0, p1, :cond_0

    .line 16
    .line 17
    invoke-virtual {v0, p1}, Landroid/view/View;->setVisibility(I)V

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method

.method private final m(Z)Z
    .locals 6

    .line 1
    iget-object v0, p0, Liyx;->s:Loki;

    .line 2
    .line 3
    invoke-virtual {v0}, Loki;->A()Lpvz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object v1, p0, Liyx;->c:Lqgi;

    .line 8
    .line 9
    iget v2, p0, Liyx;->i:I

    .line 10
    .line 11
    const/4 v3, 0x0

    .line 12
    invoke-virtual {p0}, Liyx;->f()Z

    .line 13
    .line 14
    .line 15
    move-result v4

    .line 16
    move v5, p1

    .line 17
    invoke-interface/range {v0 .. v5}, Lpvz;->g(Lqgi;IZZZ)Z

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    const/4 v0, 0x0

    .line 22
    if-eqz p1, :cond_1

    .line 23
    .line 24
    invoke-static {}, Lmtq;->t()Z

    .line 25
    .line 26
    .line 27
    move-result p1

    .line 28
    if-eqz p1, :cond_0

    .line 29
    .line 30
    invoke-direct {p0, v0}, Liyx;->l(I)V

    .line 31
    .line 32
    .line 33
    :cond_0
    const/4 v0, 0x1

    .line 34
    :cond_1
    return v0
.end method


# virtual methods
.method public final a()Ljava/util/List;
    .locals 2

    .line 1
    iget-object p0, p0, Liyx;->m:Ljava/util/EnumMap;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const-string v0, "<get-values>(...)"

    .line 8
    .line 9
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    new-instance v0, Ljava/util/ArrayList;

    .line 13
    .line 14
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 15
    .line 16
    .line 17
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    if-eqz v1, :cond_1

    .line 26
    .line 27
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    check-cast v1, Lizg;

    .line 32
    .line 33
    iget-object v1, v1, Lizg;->b:Lrbk;

    .line 34
    .line 35
    iget-object v1, v1, Lrbk;->e:Ljava/util/List;

    .line 36
    .line 37
    if-nez v1, :cond_0

    .line 38
    .line 39
    sget-object v1, Lacuo;->a:Lacuo;

    .line 40
    .line 41
    :cond_0
    invoke-static {v0, v1}, Lzws;->aC(Ljava/util/Collection;Ljava/lang/Iterable;)V

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_1
    return-object v0
.end method

.method public final b()V
    .locals 3

    .line 1
    iget v0, p0, Liyx;->i:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Liyx;->s:Loki;

    .line 6
    .line 7
    iget-object v1, p0, Liyx;->c:Lqgi;

    .line 8
    .line 9
    invoke-virtual {v0}, Loki;->A()Lpvz;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iget p0, p0, Liyx;->i:I

    .line 14
    .line 15
    check-cast v0, Lpwo;

    .line 16
    .line 17
    const/4 v2, 0x0

    .line 18
    invoke-virtual {v0, v2, v1, p0}, Lpwo;->A(Lqge;Lqgi;I)V

    .line 19
    .line 20
    .line 21
    :cond_0
    return-void
.end method

.method public final c(Lrbl;Z)V
    .locals 3

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "category"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object v0, p0, Liyx;->m:Ljava/util/EnumMap;

    .line 9
    .line 10
    invoke-virtual {v0, p1}, Ljava/util/EnumMap;->containsKey(Ljava/lang/Object;)Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-nez v1, :cond_1

    .line 15
    .line 16
    iget-object v1, p0, Liyx;->n:Ljava/util/EnumMap;

    .line 17
    .line 18
    invoke-virtual {v1, p1}, Ljava/util/EnumMap;->containsKey(Ljava/lang/Object;)Z

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    if-eqz v1, :cond_9

    .line 23
    .line 24
    :cond_1
    iget-object v1, p0, Liyx;->h:Liyr;

    .line 25
    .line 26
    if-eqz v1, :cond_8

    .line 27
    .line 28
    invoke-virtual {v0, p1}, Ljava/util/EnumMap;->containsKey(Ljava/lang/Object;)Z

    .line 29
    .line 30
    .line 31
    move-result v1

    .line 32
    if-nez v1, :cond_2

    .line 33
    .line 34
    iget-object v1, p0, Liyx;->n:Ljava/util/EnumMap;

    .line 35
    .line 36
    invoke-virtual {v1, p1}, Ljava/util/EnumMap;->containsKey(Ljava/lang/Object;)Z

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    if-eqz v1, :cond_8

    .line 41
    .line 42
    :cond_2
    sget-object v1, Lrbg;->a:Lomh;

    .line 43
    .line 44
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    check-cast v1, Ljava/lang/Boolean;

    .line 49
    .line 50
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 51
    .line 52
    .line 53
    move-result v1

    .line 54
    if-eqz v1, :cond_5

    .line 55
    .line 56
    iget-object v1, p0, Liyx;->n:Ljava/util/EnumMap;

    .line 57
    .line 58
    invoke-virtual {v1, p1}, Ljava/util/EnumMap;->containsKey(Ljava/lang/Object;)Z

    .line 59
    .line 60
    .line 61
    move-result v1

    .line 62
    if-eqz v1, :cond_3

    .line 63
    .line 64
    invoke-direct {p0, p2}, Liyx;->m(Z)Z

    .line 65
    .line 66
    .line 67
    move-result v1

    .line 68
    if-eqz v1, :cond_3

    .line 69
    .line 70
    invoke-direct {p0}, Liyx;->k()V

    .line 71
    .line 72
    .line 73
    :cond_3
    invoke-virtual {v0, p1}, Ljava/util/EnumMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object v1

    .line 77
    check-cast v1, Lizg;

    .line 78
    .line 79
    if-eqz v1, :cond_8

    .line 80
    .line 81
    invoke-virtual {v1}, Lizg;->g()V

    .line 82
    .line 83
    .line 84
    invoke-interface {v0}, Ljava/util/Map;->isEmpty()Z

    .line 85
    .line 86
    .line 87
    move-result v1

    .line 88
    if-nez v1, :cond_4

    .line 89
    .line 90
    iget-boolean v1, p0, Liyx;->j:Z

    .line 91
    .line 92
    if-eqz v1, :cond_4

    .line 93
    .line 94
    new-instance v1, Ljava/util/EnumMap;

    .line 95
    .line 96
    const-class v2, Lrbl;

    .line 97
    .line 98
    invoke-direct {v1, v2}, Ljava/util/EnumMap;-><init>(Ljava/lang/Class;)V

    .line 99
    .line 100
    .line 101
    invoke-virtual {v1, v0}, Ljava/util/EnumMap;->putAll(Ljava/util/Map;)V

    .line 102
    .line 103
    .line 104
    invoke-virtual {p0, v1}, Liyx;->j(Ljava/util/EnumMap;)Z

    .line 105
    .line 106
    .line 107
    move-result v0

    .line 108
    if-nez v0, :cond_8

    .line 109
    .line 110
    invoke-direct {p0, p2}, Liyx;->m(Z)Z

    .line 111
    .line 112
    .line 113
    move-result p2

    .line 114
    if-eqz p2, :cond_8

    .line 115
    .line 116
    invoke-direct {p0}, Liyx;->k()V

    .line 117
    .line 118
    .line 119
    goto :goto_1

    .line 120
    :cond_4
    invoke-direct {p0, p2}, Liyx;->m(Z)Z

    .line 121
    .line 122
    .line 123
    move-result p2

    .line 124
    if-eqz p2, :cond_8

    .line 125
    .line 126
    invoke-direct {p0}, Liyx;->k()V

    .line 127
    .line 128
    .line 129
    goto :goto_1

    .line 130
    :cond_5
    invoke-direct {p0, p2}, Liyx;->m(Z)Z

    .line 131
    .line 132
    .line 133
    move-result p2

    .line 134
    if-eqz p2, :cond_6

    .line 135
    .line 136
    invoke-direct {p0}, Liyx;->k()V

    .line 137
    .line 138
    .line 139
    :cond_6
    invoke-virtual {v0}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 140
    .line 141
    .line 142
    move-result-object p2

    .line 143
    invoke-interface {p2}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 144
    .line 145
    .line 146
    move-result-object p2

    .line 147
    :goto_0
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 148
    .line 149
    .line 150
    move-result v1

    .line 151
    if-eqz v1, :cond_7

    .line 152
    .line 153
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 154
    .line 155
    .line 156
    move-result-object v1

    .line 157
    const-string v2, "next(...)"

    .line 158
    .line 159
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 160
    .line 161
    .line 162
    check-cast v1, Lizg;

    .line 163
    .line 164
    invoke-virtual {v1}, Lizg;->g()V

    .line 165
    .line 166
    .line 167
    goto :goto_0

    .line 168
    :cond_7
    invoke-virtual {v0}, Ljava/util/EnumMap;->clear()V

    .line 169
    .line 170
    .line 171
    :cond_8
    :goto_1
    iget-object p0, p0, Liyx;->n:Ljava/util/EnumMap;

    .line 172
    .line 173
    invoke-virtual {p0, p1}, Ljava/util/EnumMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 174
    .line 175
    .line 176
    :cond_9
    return-void
.end method

.method public final d()V
    .locals 4

    .line 1
    iget-object v0, p0, Liyx;->m:Ljava/util/EnumMap;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/EnumMap;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_2

    .line 8
    .line 9
    new-instance v1, Ljava/util/EnumMap;

    .line 10
    .line 11
    const-class v2, Lrbl;

    .line 12
    .line 13
    invoke-direct {v1, v2}, Ljava/util/EnumMap;-><init>(Ljava/lang/Class;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {v1, v0}, Ljava/util/EnumMap;->putAll(Ljava/util/Map;)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {v0}, Ljava/util/EnumMap;->clear()V

    .line 20
    .line 21
    .line 22
    const/4 v0, 0x0

    .line 23
    invoke-direct {p0, v0}, Liyx;->m(Z)Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-eqz v0, :cond_2

    .line 28
    .line 29
    invoke-virtual {v1}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 38
    .line 39
    .line 40
    move-result v1

    .line 41
    if-eqz v1, :cond_1

    .line 42
    .line 43
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v1

    .line 47
    const-string v2, "next(...)"

    .line 48
    .line 49
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    check-cast v1, Lizg;

    .line 53
    .line 54
    invoke-virtual {v1}, Lizg;->g()V

    .line 55
    .line 56
    .line 57
    invoke-virtual {v1}, Lizg;->e()Z

    .line 58
    .line 59
    .line 60
    move-result v2

    .line 61
    if-eqz v2, :cond_0

    .line 62
    .line 63
    iget-object v2, p0, Liyx;->n:Ljava/util/EnumMap;

    .line 64
    .line 65
    invoke-virtual {v1}, Lizg;->a()Lrbl;

    .line 66
    .line 67
    .line 68
    move-result-object v3

    .line 69
    invoke-interface {v2, v3, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    :cond_0
    goto :goto_0

    .line 73
    :cond_1
    invoke-direct {p0}, Liyx;->k()V

    .line 74
    .line 75
    .line 76
    :cond_2
    return-void
.end method

.method public final e()Z
    .locals 4

    .line 1
    iget-object v0, p0, Liyx;->m:Ljava/util/EnumMap;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/EnumMap;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x0

    .line 8
    if-nez v1, :cond_2

    .line 9
    .line 10
    invoke-direct {p0, v2}, Liyx;->m(Z)Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-eqz v1, :cond_1

    .line 15
    .line 16
    invoke-virtual {v0}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    invoke-interface {v1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 25
    .line 26
    .line 27
    move-result v2

    .line 28
    if-eqz v2, :cond_0

    .line 29
    .line 30
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    const-string v3, "next(...)"

    .line 35
    .line 36
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    check-cast v2, Lizg;

    .line 40
    .line 41
    invoke-virtual {v2}, Lizg;->g()V

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_0
    invoke-direct {p0}, Liyx;->k()V

    .line 46
    .line 47
    .line 48
    :cond_1
    invoke-virtual {v0}, Ljava/util/EnumMap;->clear()V

    .line 49
    .line 50
    .line 51
    const/4 v2, 0x1

    .line 52
    :cond_2
    return v2
.end method

.method public final f()Z
    .locals 1

    .line 1
    iget-object p0, p0, Liyx;->c:Lqgi;

    .line 2
    .line 3
    sget-object v0, Lqgi;->c:Lqgi;

    .line 4
    .line 5
    if-eq p0, v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Lqgi;->d:Lqgi;

    .line 8
    .line 9
    if-eq p0, v0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x1

    .line 14
    :goto_0
    return p0
.end method

.method public final g(I)Z
    .locals 4

    .line 1
    iget-object v0, p0, Liyx;->m:Ljava/util/EnumMap;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/EnumMap;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    if-nez v0, :cond_2

    .line 9
    .line 10
    invoke-virtual {p0}, Liyx;->a()Ljava/util/List;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    iget v2, p0, Liyx;->q:I

    .line 15
    .line 16
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 17
    .line 18
    .line 19
    move-result v3

    .line 20
    if-eq v2, v3, :cond_0

    .line 21
    .line 22
    sget-object p0, Liyx;->a:Lxhg;

    .line 23
    .line 24
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    const/16 p1, 0x119

    .line 29
    .line 30
    const-string v0, "ProactiveSuggestionsHolder.kt"

    .line 31
    .line 32
    const-string v2, "com/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsHolder"

    .line 33
    .line 34
    const-string v3, "highlightCandidates"

    .line 35
    .line 36
    invoke-interface {p0, v2, v3, p1, v0}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    check-cast p0, Lxhd;

    .line 41
    .line 42
    const-string p1, "not consistent suggestions view count"

    .line 43
    .line 44
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_0
    if-ltz p1, :cond_2

    .line 49
    .line 50
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 51
    .line 52
    .line 53
    move-result v2

    .line 54
    if-ge p1, v2, :cond_2

    .line 55
    .line 56
    iget v2, p0, Liyx;->o:I

    .line 57
    .line 58
    if-eq p1, v2, :cond_2

    .line 59
    .line 60
    if-ltz v2, :cond_1

    .line 61
    .line 62
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object v2

    .line 66
    check-cast v2, Landroid/view/View;

    .line 67
    .line 68
    invoke-virtual {v2, v1}, Landroid/view/View;->setSelected(Z)V

    .line 69
    .line 70
    .line 71
    :cond_1
    iput p1, p0, Liyx;->o:I

    .line 72
    .line 73
    invoke-interface {v0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    check-cast p0, Landroid/view/View;

    .line 78
    .line 79
    const/4 v1, 0x1

    .line 80
    invoke-virtual {p0, v1}, Landroid/view/View;->setSelected(Z)V

    .line 81
    .line 82
    .line 83
    :cond_2
    :goto_0
    return v1
.end method

.method public final h()Z
    .locals 3

    .line 1
    iget-object v0, p0, Liyx;->p:Landroid/view/inputmethod/CursorAnchorInfo;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iget-object p0, p0, Liyx;->h:Liyr;

    .line 7
    .line 8
    if-eqz p0, :cond_0

    .line 9
    .line 10
    const/4 v2, 0x2

    .line 11
    new-array v2, v2, [I

    .line 12
    .line 13
    check-cast p0, Landroid/view/View;

    .line 14
    .line 15
    invoke-virtual {p0, v2}, Landroid/view/View;->getLocationOnScreen([I)V

    .line 16
    .line 17
    .line 18
    invoke-static {v0, v1}, Lrfl;->E(Landroid/view/inputmethod/CursorAnchorInfo;I)Landroid/graphics/Rect;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    aget v0, v2, v1

    .line 23
    .line 24
    iget p0, p0, Landroid/graphics/Rect;->bottom:I

    .line 25
    .line 26
    if-gt v0, p0, :cond_0

    .line 27
    .line 28
    const/4 v1, 0x0

    .line 29
    :cond_0
    return v1
.end method

.method public final i()Z
    .locals 10

    .line 1
    iget-object v0, p0, Liyx;->n:Ljava/util/EnumMap;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/EnumMap;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x0

    .line 8
    if-nez v1, :cond_9

    .line 9
    .line 10
    sget-object v1, Liyx;->a:Lxhg;

    .line 11
    .line 12
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    const/16 v3, 0x16b

    .line 17
    .line 18
    const-string v4, "ProactiveSuggestionsHolder.kt"

    .line 19
    .line 20
    const-string v5, "com/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsHolder"

    .line 21
    .line 22
    const-string v6, "maybeShowPendingSuggestions"

    .line 23
    .line 24
    invoke-interface {v1, v5, v6, v3, v4}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    check-cast v1, Lxhd;

    .line 29
    .line 30
    invoke-virtual {v0}, Ljava/util/EnumMap;->keySet()Ljava/util/Set;

    .line 31
    .line 32
    .line 33
    move-result-object v3

    .line 34
    const-string v4, "has pending suggestions to show: %s"

    .line 35
    .line 36
    invoke-interface {v1, v4, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    new-instance v1, Ljava/util/EnumMap;

    .line 40
    .line 41
    const-class v3, Lrbl;

    .line 42
    .line 43
    invoke-direct {v1, v3}, Ljava/util/EnumMap;-><init>(Ljava/lang/Class;)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v0}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 47
    .line 48
    .line 49
    move-result-object v3

    .line 50
    new-instance v4, Lhqt;

    .line 51
    .line 52
    const/16 v5, 0x9

    .line 53
    .line 54
    invoke-direct {v4, p0, v5}, Lhqt;-><init>(Ljava/lang/Object;I)V

    .line 55
    .line 56
    .line 57
    new-instance v5, Lima;

    .line 58
    .line 59
    const/16 v6, 0x8

    .line 60
    .line 61
    invoke-direct {v5, v4, v6}, Lima;-><init>(Ljava/lang/Object;I)V

    .line 62
    .line 63
    .line 64
    invoke-static {v3, v5}, Lj$/util/Collection$-EL;->removeIf(Ljava/util/Collection;Ljava/util/function/Predicate;)Z

    .line 65
    .line 66
    .line 67
    sget-object v3, Lrbg;->a:Lomh;

    .line 68
    .line 69
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object v3

    .line 73
    check-cast v3, Ljava/lang/Boolean;

    .line 74
    .line 75
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 76
    .line 77
    .line 78
    move-result v3

    .line 79
    if-nez v3, :cond_1

    .line 80
    .line 81
    invoke-static {}, Lrbl;->values()[Lrbl;

    .line 82
    .line 83
    .line 84
    move-result-object v3

    .line 85
    array-length v4, v3

    .line 86
    move v5, v2

    .line 87
    :goto_0
    if-ge v5, v4, :cond_6

    .line 88
    .line 89
    aget-object v6, v3, v5

    .line 90
    .line 91
    invoke-virtual {v0, v6}, Ljava/util/EnumMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    move-result-object v7

    .line 95
    check-cast v7, Lizg;

    .line 96
    .line 97
    if-eqz v7, :cond_0

    .line 98
    .line 99
    iget-object v8, p0, Liyx;->b:Landroid/content/Context;

    .line 100
    .line 101
    iget-object v9, p0, Liyx;->c:Lqgi;

    .line 102
    .line 103
    invoke-static {v8, v6, v9}, Lkii;->f(Landroid/content/Context;Lrbl;Lqgi;)Z

    .line 104
    .line 105
    .line 106
    move-result v8

    .line 107
    if-eqz v8, :cond_0

    .line 108
    .line 109
    invoke-interface {v1, v6, v7}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    goto :goto_3

    .line 113
    :cond_0
    add-int/lit8 v5, v5, 0x1

    .line 114
    .line 115
    goto :goto_0

    .line 116
    :cond_1
    invoke-virtual {v0}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 117
    .line 118
    .line 119
    move-result-object v3

    .line 120
    const-string v4, "<get-values>(...)"

    .line 121
    .line 122
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 123
    .line 124
    .line 125
    new-instance v4, Ljava/util/ArrayList;

    .line 126
    .line 127
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 128
    .line 129
    .line 130
    invoke-interface {v3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 131
    .line 132
    .line 133
    move-result-object v3

    .line 134
    :goto_1
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 135
    .line 136
    .line 137
    move-result v5

    .line 138
    if-eqz v5, :cond_3

    .line 139
    .line 140
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 141
    .line 142
    .line 143
    move-result-object v5

    .line 144
    move-object v6, v5

    .line 145
    check-cast v6, Lizg;

    .line 146
    .line 147
    iget-object v7, p0, Liyx;->b:Landroid/content/Context;

    .line 148
    .line 149
    invoke-virtual {v6}, Lizg;->a()Lrbl;

    .line 150
    .line 151
    .line 152
    move-result-object v6

    .line 153
    iget-object v8, p0, Liyx;->c:Lqgi;

    .line 154
    .line 155
    invoke-static {v7, v6, v8}, Lkii;->f(Landroid/content/Context;Lrbl;Lqgi;)Z

    .line 156
    .line 157
    .line 158
    move-result v6

    .line 159
    if-eqz v6, :cond_2

    .line 160
    .line 161
    invoke-interface {v4, v5}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 162
    .line 163
    .line 164
    :cond_2
    goto :goto_1

    .line 165
    :cond_3
    invoke-interface {v4}, Ljava/util/Collection;->size()I

    .line 166
    .line 167
    .line 168
    move-result v3

    .line 169
    invoke-static {v3}, Lzws;->Y(I)I

    .line 170
    .line 171
    .line 172
    move-result v3

    .line 173
    const/16 v5, 0x10

    .line 174
    .line 175
    if-ge v3, v5, :cond_4

    .line 176
    .line 177
    move v3, v5

    .line 178
    :cond_4
    new-instance v5, Ljava/util/LinkedHashMap;

    .line 179
    .line 180
    invoke-direct {v5, v3}, Ljava/util/LinkedHashMap;-><init>(I)V

    .line 181
    .line 182
    .line 183
    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 184
    .line 185
    .line 186
    move-result-object v3

    .line 187
    :goto_2
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 188
    .line 189
    .line 190
    move-result v4

    .line 191
    if-eqz v4, :cond_5

    .line 192
    .line 193
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 194
    .line 195
    .line 196
    move-result-object v4

    .line 197
    move-object v6, v4

    .line 198
    check-cast v6, Lizg;

    .line 199
    .line 200
    invoke-virtual {v6}, Lizg;->a()Lrbl;

    .line 201
    .line 202
    .line 203
    move-result-object v6

    .line 204
    invoke-interface {v5, v6, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 205
    .line 206
    .line 207
    goto :goto_2

    .line 208
    :cond_5
    invoke-interface {v1, v5}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    .line 209
    .line 210
    .line 211
    :cond_6
    :goto_3
    invoke-virtual {v1}, Ljava/util/EnumMap;->isEmpty()Z

    .line 212
    .line 213
    .line 214
    move-result v3

    .line 215
    if-eqz v3, :cond_8

    .line 216
    .line 217
    invoke-direct {p0, v2}, Liyx;->m(Z)Z

    .line 218
    .line 219
    .line 220
    move-result v1

    .line 221
    if-eqz v1, :cond_7

    .line 222
    .line 223
    invoke-direct {p0}, Liyx;->k()V

    .line 224
    .line 225
    .line 226
    :cond_7
    invoke-virtual {v0}, Ljava/util/EnumMap;->clear()V

    .line 227
    .line 228
    .line 229
    goto :goto_4

    .line 230
    :cond_8
    iget-object v3, p0, Liyx;->s:Loki;

    .line 231
    .line 232
    iget-object v4, p0, Liyx;->c:Lqgi;

    .line 233
    .line 234
    new-instance v5, Lqey;

    .line 235
    .line 236
    const/4 v6, 0x0

    .line 237
    const v7, 0x7fffffff

    .line 238
    .line 239
    .line 240
    const/16 v8, -0x278f

    .line 241
    .line 242
    invoke-direct {v5, v8, v6, v4, v7}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 243
    .line 244
    .line 245
    new-instance v4, Lojj;

    .line 246
    .line 247
    invoke-direct {v4}, Lojj;-><init>()V

    .line 248
    .line 249
    .line 250
    sget-object v6, Lqdz;->a:Lqdz;

    .line 251
    .line 252
    iput-object v6, v4, Lojj;->a:Lqdz;

    .line 253
    .line 254
    invoke-virtual {v4}, Lojj;->r()V

    .line 255
    .line 256
    .line 257
    invoke-virtual {v4, v5}, Lojj;->o(Lqey;)V

    .line 258
    .line 259
    .line 260
    invoke-virtual {v3, v4}, Loki;->O(Lojj;)V

    .line 261
    .line 262
    .line 263
    invoke-virtual {p0, v1}, Liyx;->j(Ljava/util/EnumMap;)Z

    .line 264
    .line 265
    .line 266
    move-result p0

    .line 267
    if-eqz p0, :cond_9

    .line 268
    .line 269
    invoke-virtual {v0}, Ljava/util/EnumMap;->clear()V

    .line 270
    .line 271
    .line 272
    const/4 v2, 0x1

    .line 273
    :cond_9
    :goto_4
    return v2
.end method

.method public final j(Ljava/util/EnumMap;)Z
    .locals 14

    .line 1
    invoke-virtual {p1}, Ljava/util/EnumMap;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-nez v0, :cond_19

    .line 7
    .line 8
    sget-object v0, Lpvy;->a:Lpvy;

    .line 9
    .line 10
    invoke-virtual {p1}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    const-string v3, "<get-values>(...)"

    .line 15
    .line 16
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    new-instance v4, Ljava/util/ArrayList;

    .line 20
    .line 21
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 22
    .line 23
    .line 24
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 29
    .line 30
    .line 31
    move-result v5

    .line 32
    if-eqz v5, :cond_1

    .line 33
    .line 34
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v5

    .line 38
    check-cast v5, Lizg;

    .line 39
    .line 40
    iget-object v5, v5, Lizg;->b:Lrbk;

    .line 41
    .line 42
    iget-object v5, v5, Lrbk;->e:Ljava/util/List;

    .line 43
    .line 44
    if-nez v5, :cond_0

    .line 45
    .line 46
    sget-object v5, Lacuo;->a:Lacuo;

    .line 47
    .line 48
    :cond_0
    invoke-static {v4, v5}, Lzws;->aC(Ljava/util/Collection;Ljava/lang/Iterable;)V

    .line 49
    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_1
    invoke-virtual {p1}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 53
    .line 54
    .line 55
    move-result-object v2

    .line 56
    invoke-interface {v2}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 57
    .line 58
    .line 59
    move-result-object v2

    .line 60
    move-object v9, v0

    .line 61
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 62
    .line 63
    .line 64
    move-result v0

    .line 65
    const/4 v5, 0x3

    .line 66
    const/4 v12, 0x2

    .line 67
    const-string v13, "next(...)"

    .line 68
    .line 69
    if-eqz v0, :cond_7

    .line 70
    .line 71
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    invoke-static {v0, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    check-cast v0, Lizg;

    .line 79
    .line 80
    invoke-virtual {v0}, Lizg;->a()Lrbl;

    .line 81
    .line 82
    .line 83
    move-result-object v6

    .line 84
    iget-object v7, p0, Liyx;->c:Lqgi;

    .line 85
    .line 86
    invoke-virtual {v7}, Lqgi;->ordinal()I

    .line 87
    .line 88
    .line 89
    move-result v7

    .line 90
    if-eqz v7, :cond_5

    .line 91
    .line 92
    if-eq v7, v12, :cond_3

    .line 93
    .line 94
    if-eq v7, v5, :cond_2

    .line 95
    .line 96
    sget-object v5, Liyq;->a:Liyq;

    .line 97
    .line 98
    goto :goto_2

    .line 99
    :cond_2
    sget-object v5, Lrbl;->b:Lrbl;

    .line 100
    .line 101
    if-ne v6, v5, :cond_5

    .line 102
    .line 103
    sget-object v5, Liyq;->a:Liyq;

    .line 104
    .line 105
    goto :goto_2

    .line 106
    :cond_3
    sget-object v5, Lrbl;->c:Lrbl;

    .line 107
    .line 108
    if-eq v6, v5, :cond_4

    .line 109
    .line 110
    invoke-static {v6}, Lrfl;->e(Lrbl;)Z

    .line 111
    .line 112
    .line 113
    move-result v5

    .line 114
    if-nez v5, :cond_4

    .line 115
    .line 116
    sget-object v5, Liyq;->a:Liyq;

    .line 117
    .line 118
    goto :goto_2

    .line 119
    :cond_4
    sget-object v5, Liyq;->b:Liyq;

    .line 120
    .line 121
    goto :goto_2

    .line 122
    :cond_5
    sget-object v5, Liyq;->c:Liyq;

    .line 123
    .line 124
    :goto_2
    iput-object v5, p0, Liyx;->l:Liyq;

    .line 125
    .line 126
    iget-object v0, v0, Lizg;->c:Lpvy;

    .line 127
    .line 128
    iget v5, v0, Lpvy;->e:I

    .line 129
    .line 130
    iget v6, v9, Lpvy;->e:I

    .line 131
    .line 132
    if-le v5, v6, :cond_6

    .line 133
    .line 134
    move-object v9, v0

    .line 135
    :cond_6
    goto :goto_1

    .line 136
    :cond_7
    iget-object v0, p0, Liyx;->h:Liyr;

    .line 137
    .line 138
    invoke-interface {v4}, Ljava/util/Collection;->isEmpty()Z

    .line 139
    .line 140
    .line 141
    move-result v2

    .line 142
    if-nez v2, :cond_18

    .line 143
    .line 144
    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 145
    .line 146
    .line 147
    move-result-object v2

    .line 148
    :goto_3
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 149
    .line 150
    .line 151
    move-result v6

    .line 152
    if-eqz v6, :cond_18

    .line 153
    .line 154
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 155
    .line 156
    .line 157
    move-result-object v6

    .line 158
    check-cast v6, Landroid/view/View;

    .line 159
    .line 160
    invoke-virtual {v6}, Landroid/view/View;->getVisibility()I

    .line 161
    .line 162
    .line 163
    move-result v6

    .line 164
    const/16 v7, 0x8

    .line 165
    .line 166
    if-eq v6, v7, :cond_17

    .line 167
    .line 168
    if-eqz v0, :cond_19

    .line 169
    .line 170
    iget-object v2, p0, Liyx;->t:Lacxh;

    .line 171
    .line 172
    invoke-interface {v2}, Lacxh;->a()Ljava/lang/Object;

    .line 173
    .line 174
    .line 175
    move-result-object v2

    .line 176
    check-cast v2, Ljava/lang/Boolean;

    .line 177
    .line 178
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 179
    .line 180
    .line 181
    move-result v2

    .line 182
    if-eqz v2, :cond_d

    .line 183
    .line 184
    invoke-virtual {p1}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 185
    .line 186
    .line 187
    move-result-object v2

    .line 188
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 189
    .line 190
    .line 191
    invoke-interface {v2}, Ljava/util/Collection;->isEmpty()Z

    .line 192
    .line 193
    .line 194
    move-result v6

    .line 195
    if-nez v6, :cond_d

    .line 196
    .line 197
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 198
    .line 199
    .line 200
    move-result-object v2

    .line 201
    :goto_4
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 202
    .line 203
    .line 204
    move-result v6

    .line 205
    if-eqz v6, :cond_d

    .line 206
    .line 207
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 208
    .line 209
    .line 210
    move-result-object v6

    .line 211
    check-cast v6, Lizg;

    .line 212
    .line 213
    iget-object v6, v6, Lizg;->b:Lrbk;

    .line 214
    .line 215
    iget-boolean v6, v6, Lrbk;->m:Z

    .line 216
    .line 217
    if-eqz v6, :cond_c

    .line 218
    .line 219
    new-instance v2, Lacvd;

    .line 220
    .line 221
    const/16 v6, 0xa

    .line 222
    .line 223
    invoke-direct {v2, v6}, Lacvd;-><init>(I)V

    .line 224
    .line 225
    .line 226
    iget-object v6, p0, Liyx;->f:Landroid/view/View;

    .line 227
    .line 228
    if-nez v6, :cond_b

    .line 229
    .line 230
    iget-object v6, p0, Liyx;->e:Landroid/view/View;

    .line 231
    .line 232
    if-eqz v6, :cond_8

    .line 233
    .line 234
    invoke-virtual {v6}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 235
    .line 236
    .line 237
    move-result-object v6

    .line 238
    if-nez v6, :cond_9

    .line 239
    .line 240
    :cond_8
    iget-object v6, p0, Liyx;->s:Loki;

    .line 241
    .line 242
    invoke-virtual {v6}, Loki;->j()Landroid/content/Context;

    .line 243
    .line 244
    .line 245
    move-result-object v6

    .line 246
    const-string v7, "getKeyboardContext(...)"

    .line 247
    .line 248
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 249
    .line 250
    .line 251
    :cond_9
    iget-object v7, p0, Liyx;->h:Liyr;

    .line 252
    .line 253
    instance-of v8, v7, Landroid/view/ViewGroup;

    .line 254
    .line 255
    if-eqz v8, :cond_a

    .line 256
    .line 257
    check-cast v7, Landroid/view/ViewGroup;

    .line 258
    .line 259
    goto :goto_5

    .line 260
    :cond_a
    const/4 v7, 0x0

    .line 261
    :goto_5
    invoke-static {v6}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 262
    .line 263
    .line 264
    move-result-object v6

    .line 265
    const v8, 0x7f0e0670

    .line 266
    .line 267
    .line 268
    invoke-virtual {v6, v8, v7, v1}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 269
    .line 270
    .line 271
    move-result-object v6

    .line 272
    new-instance v7, Liuj;

    .line 273
    .line 274
    invoke-direct {v7, p0, v5}, Liuj;-><init>(Ljava/lang/Object;I)V

    .line 275
    .line 276
    .line 277
    invoke-virtual {v6, v7}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 278
    .line 279
    .line 280
    iput-object v6, p0, Liyx;->f:Landroid/view/View;

    .line 281
    .line 282
    invoke-static {v6}, Lacyo;->c(Ljava/lang/Object;)V

    .line 283
    .line 284
    .line 285
    :cond_b
    invoke-interface {v2, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 286
    .line 287
    .line 288
    invoke-interface {v2, v4}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 289
    .line 290
    .line 291
    invoke-virtual {v2}, Lacvd;->f()Ljava/util/List;

    .line 292
    .line 293
    .line 294
    move-result-object v2

    .line 295
    goto :goto_6

    .line 296
    :cond_c
    goto :goto_4

    .line 297
    :cond_d
    move-object v2, v4

    .line 298
    :goto_6
    sget-object v5, Lrbk;->a:Ljava/util/Set;

    .line 299
    .line 300
    new-instance v5, Lrbj;

    .line 301
    .line 302
    invoke-direct {v5}, Lrbj;-><init>()V

    .line 303
    .line 304
    .line 305
    const-string v6, "internal"

    .line 306
    .line 307
    invoke-virtual {v5, v6}, Lrbj;->d(Ljava/lang/String;)V

    .line 308
    .line 309
    .line 310
    sget-object v6, Lrbl;->a:Lrbl;

    .line 311
    .line 312
    invoke-virtual {v5, v6}, Lrbj;->b(Lrbl;)V

    .line 313
    .line 314
    .line 315
    invoke-virtual {v5, v2}, Lrbj;->e(Ljava/util/List;)V

    .line 316
    .line 317
    .line 318
    invoke-virtual {v5}, Lrbj;->a()Lrbk;

    .line 319
    .line 320
    .line 321
    move-result-object v2

    .line 322
    iget-object v5, p0, Liyx;->l:Liyq;

    .line 323
    .line 324
    invoke-interface {v0, v2, v5}, Liyr;->e(Lrbk;Liyq;)I

    .line 325
    .line 326
    .line 327
    move-result v0

    .line 328
    if-lez v0, :cond_16

    .line 329
    .line 330
    iget-object v0, p0, Liyx;->s:Loki;

    .line 331
    .line 332
    iget-object v6, p0, Liyx;->c:Lqgi;

    .line 333
    .line 334
    invoke-virtual {v0}, Loki;->A()Lpvz;

    .line 335
    .line 336
    .line 337
    move-result-object v5

    .line 338
    iget v7, p0, Liyx;->i:I

    .line 339
    .line 340
    const/4 v10, 0x1

    .line 341
    const/4 v11, 0x0

    .line 342
    const/4 v8, 0x0

    .line 343
    invoke-interface/range {v5 .. v11}, Lpvz;->p(Lqgi;IZLpvy;ZZ)Z

    .line 344
    .line 345
    .line 346
    move-result v0

    .line 347
    if-eqz v0, :cond_14

    .line 348
    .line 349
    iget-object v0, p0, Liyx;->l:Liyq;

    .line 350
    .line 351
    sget-object v2, Liyq;->a:Liyq;

    .line 352
    .line 353
    if-eq v0, v2, :cond_e

    .line 354
    .line 355
    const/4 v1, 0x4

    .line 356
    :cond_e
    invoke-direct {p0, v1}, Liyx;->l(I)V

    .line 357
    .line 358
    .line 359
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 360
    .line 361
    .line 362
    move-result v0

    .line 363
    iput v0, p0, Liyx;->q:I

    .line 364
    .line 365
    invoke-virtual {p1}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 366
    .line 367
    .line 368
    move-result-object v0

    .line 369
    invoke-static {v0, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 370
    .line 371
    .line 372
    new-instance v1, Ljava/util/ArrayList;

    .line 373
    .line 374
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 375
    .line 376
    .line 377
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 378
    .line 379
    .line 380
    move-result-object v0

    .line 381
    :goto_7
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 382
    .line 383
    .line 384
    move-result v2

    .line 385
    if-eqz v2, :cond_10

    .line 386
    .line 387
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 388
    .line 389
    .line 390
    move-result-object v2

    .line 391
    move-object v3, v2

    .line 392
    check-cast v3, Lizg;

    .line 393
    .line 394
    iget-object v4, p0, Liyx;->m:Ljava/util/EnumMap;

    .line 395
    .line 396
    invoke-virtual {v4, v3}, Ljava/util/EnumMap;->containsValue(Ljava/lang/Object;)Z

    .line 397
    .line 398
    .line 399
    move-result v3

    .line 400
    if-nez v3, :cond_f

    .line 401
    .line 402
    invoke-interface {v1, v2}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 403
    .line 404
    .line 405
    :cond_f
    goto :goto_7

    .line 406
    :cond_10
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 407
    .line 408
    .line 409
    move-result-object v0

    .line 410
    :goto_8
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 411
    .line 412
    .line 413
    move-result v1

    .line 414
    if-eqz v1, :cond_13

    .line 415
    .line 416
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 417
    .line 418
    .line 419
    move-result-object v1

    .line 420
    check-cast v1, Lizg;

    .line 421
    .line 422
    iget-boolean v2, p0, Liyx;->k:Z

    .line 423
    .line 424
    const-string v3, "keyboardViewType"

    .line 425
    .line 426
    invoke-static {v6, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 427
    .line 428
    .line 429
    iget v3, v1, Lizg;->d:I

    .line 430
    .line 431
    if-eq v3, v12, :cond_11

    .line 432
    .line 433
    iput v12, v1, Lizg;->d:I

    .line 434
    .line 435
    iget-object v3, v1, Lizg;->b:Lrbk;

    .line 436
    .line 437
    iget-object v3, v3, Lrbk;->f:Lacxh;

    .line 438
    .line 439
    invoke-interface {v3}, Lacxh;->a()Ljava/lang/Object;

    .line 440
    .line 441
    .line 442
    :cond_11
    if-eqz v2, :cond_12

    .line 443
    .line 444
    invoke-virtual {v1, v6}, Lizg;->b(Lqgi;)V

    .line 445
    .line 446
    .line 447
    :cond_12
    goto :goto_8

    .line 448
    :cond_13
    iget-object p0, p0, Liyx;->m:Ljava/util/EnumMap;

    .line 449
    .line 450
    invoke-virtual {p0, p1}, Ljava/util/EnumMap;->putAll(Ljava/util/Map;)V

    .line 451
    .line 452
    .line 453
    const/4 v1, 0x1

    .line 454
    goto :goto_b

    .line 455
    :cond_14
    invoke-direct {p0}, Liyx;->k()V

    .line 456
    .line 457
    .line 458
    invoke-virtual {p1}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 459
    .line 460
    .line 461
    move-result-object p0

    .line 462
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 463
    .line 464
    .line 465
    move-result-object p0

    .line 466
    :goto_9
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 467
    .line 468
    .line 469
    move-result p1

    .line 470
    if-eqz p1, :cond_15

    .line 471
    .line 472
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 473
    .line 474
    .line 475
    move-result-object p1

    .line 476
    invoke-static {p1, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 477
    .line 478
    .line 479
    check-cast p1, Lizg;

    .line 480
    .line 481
    iget-object p1, p1, Lizg;->b:Lrbk;

    .line 482
    .line 483
    invoke-static {p1}, Lfhf;->ba(Lrbk;)V

    .line 484
    .line 485
    .line 486
    goto :goto_9

    .line 487
    :cond_15
    sget-object p0, Liyx;->a:Lxhg;

    .line 488
    .line 489
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 490
    .line 491
    .line 492
    move-result-object p0

    .line 493
    const/16 p1, 0x21c

    .line 494
    .line 495
    const-string v0, "ProactiveSuggestionsHolder.kt"

    .line 496
    .line 497
    const-string v2, "com/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsHolder"

    .line 498
    .line 499
    const-string v3, "setSuggestionsAndShow"

    .line 500
    .line 501
    invoke-interface {p0, v2, v3, p1, v0}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 502
    .line 503
    .line 504
    move-result-object p0

    .line 505
    check-cast p0, Lxhd;

    .line 506
    .line 507
    const-string p1, "trying to show proactive suggestions via KeyboardViewController failed."

    .line 508
    .line 509
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 510
    .line 511
    .line 512
    goto :goto_b

    .line 513
    :cond_16
    invoke-virtual {p1}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 514
    .line 515
    .line 516
    move-result-object p0

    .line 517
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 518
    .line 519
    .line 520
    move-result-object p0

    .line 521
    :goto_a
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 522
    .line 523
    .line 524
    move-result p1

    .line 525
    if-eqz p1, :cond_19

    .line 526
    .line 527
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 528
    .line 529
    .line 530
    move-result-object p1

    .line 531
    invoke-static {p1, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 532
    .line 533
    .line 534
    check-cast p1, Lizg;

    .line 535
    .line 536
    iget-object p1, p1, Lizg;->b:Lrbk;

    .line 537
    .line 538
    invoke-static {p1}, Lfhf;->ba(Lrbk;)V

    .line 539
    .line 540
    .line 541
    goto :goto_a

    .line 542
    :cond_17
    goto/16 :goto_3

    .line 543
    .line 544
    :cond_18
    invoke-virtual {p1}, Ljava/util/EnumMap;->keySet()Ljava/util/Set;

    .line 545
    .line 546
    .line 547
    :cond_19
    :goto_b
    return v1
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    iget-object v0, p0, Liyx;->c:Lqgi;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-static {v1}, Lwcs;->bH(Ljava/lang/Class;)Lwrj;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    const-string v2, "keyboardViewType"

    .line 12
    .line 13
    invoke-virtual {v1, v2, v0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    const-string v0, "holderView"

    .line 17
    .line 18
    iget-object v2, p0, Liyx;->h:Liyr;

    .line 19
    .line 20
    invoke-virtual {v1, v0, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    const-string v0, "canShowSuggestions"

    .line 24
    .line 25
    iget-boolean v2, p0, Liyx;->j:Z

    .line 26
    .line 27
    invoke-virtual {v1, v0, v2}, Lwrj;->h(Ljava/lang/String;Z)V

    .line 28
    .line 29
    .line 30
    const-string v0, "isKeyboardViewShown"

    .line 31
    .line 32
    iget-boolean v2, p0, Liyx;->k:Z

    .line 33
    .line 34
    invoke-virtual {v1, v0, v2}, Lwrj;->h(Ljava/lang/String;Z)V

    .line 35
    .line 36
    .line 37
    const-string v0, "currentSuggestions"

    .line 38
    .line 39
    iget-object v2, p0, Liyx;->m:Ljava/util/EnumMap;

    .line 40
    .line 41
    invoke-virtual {v1, v0, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    const-string v0, "allPendingSuggestions"

    .line 45
    .line 46
    iget-object p0, p0, Liyx;->n:Ljava/util/EnumMap;

    .line 47
    .line 48
    invoke-virtual {v1, v0, p0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {v1}, Lwrj;->toString()Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    return-object p0
.end method
