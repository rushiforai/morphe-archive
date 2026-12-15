.class public final Lpea;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lobz;
.implements Lqlj;


# static fields
.field public static final a:Lomh;

.field public static final b:Lxhg;

.field public static final c:Locc;

.field public static final d:Lomh;

.field public static final e:Lomh;

.field private static final z:Lxaf;


# instance fields
.field private final A:Lpaq;

.field private final B:Lxaf;

.field public final f:Landroid/content/Context;

.field public final g:Lpeb;

.field public final h:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

.field public i:Z

.field public j:Lpwp;

.field public final k:Lpep;

.field public final l:Lpeu;

.field public final m:Lpdq;

.field public final n:Lpes;

.field public final o:Z

.field public final p:Z

.field public final q:Z

.field public r:Lozy;

.field public s:Lpdy;

.field public t:Lozm;

.field public final u:Ljava/lang/Object;

.field public v:Ljava/util/function/Supplier;

.field public w:Lqgf;

.field public x:Lqgf;

.field public y:I


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    const-string v0, "enable_modifier_key_handler"

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    invoke-static {v0}, Lply;->c(Lomh;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lpea;->a:Lomh;

    .line 12
    .line 13
    const-string v0, "com/google/android/libraries/inputmethod/inputbundle/InputBundle"

    .line 14
    .line 15
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    sput-object v0, Lpea;->b:Lxhg;

    .line 20
    .line 21
    new-instance v0, Locc;

    .line 22
    .line 23
    const-string v1, "InputBundle"

    .line 24
    .line 25
    invoke-direct {v0, v1}, Locc;-><init>(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sput-object v0, Lpea;->c:Locc;

    .line 29
    .line 30
    const-string v0, "enable_text_conversion_off_the_spot"

    .line 31
    .line 32
    const/4 v1, 0x1

    .line 33
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    invoke-static {v0}, Lply;->c(Lomh;)V

    .line 38
    .line 39
    .line 40
    sput-object v0, Lpea;->d:Lomh;

    .line 41
    .line 42
    const-string v0, "enable_back_to_prime_as_top_level"

    .line 43
    .line 44
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    invoke-static {v0}, Lply;->c(Lomh;)V

    .line 49
    .line 50
    .line 51
    sput-object v0, Lpea;->e:Lomh;

    .line 52
    .line 53
    sget-object v0, Lqge;->b:Lqge;

    .line 54
    .line 55
    sget-object v1, Lqge;->j:Lqge;

    .line 56
    .line 57
    sget-object v2, Lqge;->d:Lqge;

    .line 58
    .line 59
    sget-object v3, Lqge;->c:Lqge;

    .line 60
    .line 61
    invoke-static {v0, v1, v2, v3}, Lxaf;->s(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    sput-object v0, Lpea;->z:Lxaf;

    .line 66
    .line 67
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lpeb;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;)V
    .locals 9

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lpdy;->a:Lpdy;

    .line 5
    .line 6
    iput-object v0, p0, Lpea;->s:Lpdy;

    .line 7
    .line 8
    const/4 v0, 0x1

    .line 9
    iput v0, p0, Lpea;->y:I

    .line 10
    .line 11
    new-instance v0, Ljava/lang/Object;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lpea;->u:Ljava/lang/Object;

    .line 17
    .line 18
    iput-object p3, p0, Lpea;->h:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 19
    .line 20
    iput-object p1, p0, Lpea;->f:Landroid/content/Context;

    .line 21
    .line 22
    iput-object p2, p0, Lpea;->g:Lpeb;

    .line 23
    .line 24
    new-instance v0, Lpaq;

    .line 25
    .line 26
    new-instance v1, Lpdw;

    .line 27
    .line 28
    invoke-direct {v1, p0}, Lpdv;-><init>(Lpea;)V

    .line 29
    .line 30
    .line 31
    invoke-direct {v0, v1}, Lpaq;-><init>(Lpac;)V

    .line 32
    .line 33
    .line 34
    iput-object v0, p0, Lpea;->A:Lpaq;

    .line 35
    .line 36
    new-instance v0, Lpeu;

    .line 37
    .line 38
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 39
    .line 40
    .line 41
    iput-object v0, p0, Lpea;->l:Lpeu;

    .line 42
    .line 43
    new-instance v1, Lpes;

    .line 44
    .line 45
    new-instance v2, Lpet;

    .line 46
    .line 47
    invoke-direct {v2}, Lpet;-><init>()V

    .line 48
    .line 49
    .line 50
    new-instance v3, Lpeq;

    .line 51
    .line 52
    sget-object v4, Lper;->a:Lper;

    .line 53
    .line 54
    invoke-direct {v3, v4}, Lpeq;-><init>(Lper;)V

    .line 55
    .line 56
    .line 57
    new-instance v4, Lpeq;

    .line 58
    .line 59
    sget-object v5, Lper;->b:Lper;

    .line 60
    .line 61
    invoke-direct {v4, v5}, Lpeq;-><init>(Lper;)V

    .line 62
    .line 63
    .line 64
    new-instance v5, Lpeq;

    .line 65
    .line 66
    sget-object v6, Lper;->c:Lper;

    .line 67
    .line 68
    invoke-direct {v5, v6}, Lpeq;-><init>(Lper;)V

    .line 69
    .line 70
    .line 71
    new-instance v6, Lpeq;

    .line 72
    .line 73
    sget-object v7, Lper;->d:Lper;

    .line 74
    .line 75
    invoke-direct {v6, v7}, Lpeq;-><init>(Lper;)V

    .line 76
    .line 77
    .line 78
    new-instance v7, Lpeq;

    .line 79
    .line 80
    sget-object v8, Lper;->e:Lper;

    .line 81
    .line 82
    invoke-direct {v7, v8}, Lpeq;-><init>(Lper;)V

    .line 83
    .line 84
    .line 85
    invoke-static/range {v2 .. v7}, Lwyx;->v(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 86
    .line 87
    .line 88
    move-result-object v2

    .line 89
    new-instance v3, Lsqe;

    .line 90
    .line 91
    invoke-direct {v3, p0}, Lsqe;-><init>(Lpea;)V

    .line 92
    .line 93
    .line 94
    invoke-direct {v1, v2, v3}, Lpes;-><init>(Lwyx;Lsqe;)V

    .line 95
    .line 96
    .line 97
    iput-object v1, p0, Lpea;->n:Lpes;

    .line 98
    .line 99
    sget-object v2, Lpea;->a:Lomh;

    .line 100
    .line 101
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    move-result-object v2

    .line 105
    check-cast v2, Ljava/lang/Boolean;

    .line 106
    .line 107
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 108
    .line 109
    .line 110
    move-result v2

    .line 111
    iput-boolean v2, p0, Lpea;->o:Z

    .line 112
    .line 113
    sget-object v3, Lpea;->d:Lomh;

    .line 114
    .line 115
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object v3

    .line 119
    check-cast v3, Ljava/lang/Boolean;

    .line 120
    .line 121
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 122
    .line 123
    .line 124
    move-result v3

    .line 125
    iput-boolean v3, p0, Lpea;->p:Z

    .line 126
    .line 127
    sget-object v3, Lpea;->e:Lomh;

    .line 128
    .line 129
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 130
    .line 131
    .line 132
    move-result-object v3

    .line 133
    check-cast v3, Ljava/lang/Boolean;

    .line 134
    .line 135
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 136
    .line 137
    .line 138
    move-result v3

    .line 139
    iput-boolean v3, p0, Lpea;->q:Z

    .line 140
    .line 141
    if-eqz v2, :cond_0

    .line 142
    .line 143
    move-object v0, v1

    .line 144
    :cond_0
    new-instance v7, Lpdq;

    .line 145
    .line 146
    invoke-direct {v7, v0, p2, p0}, Lpdq;-><init>(Lpds;Lpeb;Lpea;)V

    .line 147
    .line 148
    .line 149
    iput-object v7, p0, Lpea;->m:Lpdq;

    .line 150
    .line 151
    invoke-interface {v0, v7}, Lpds;->c(Lpdq;)V

    .line 152
    .line 153
    .line 154
    new-instance v1, Lpep;

    .line 155
    .line 156
    new-instance v5, Lpeh;

    .line 157
    .line 158
    invoke-direct {v5, p0}, Lpeg;-><init>(Lpea;)V

    .line 159
    .line 160
    .line 161
    move-object v6, p0

    .line 162
    move-object v2, p1

    .line 163
    move-object v3, p2

    .line 164
    move-object v4, p3

    .line 165
    invoke-direct/range {v1 .. v7}, Lpep;-><init>(Landroid/content/Context;Lpeb;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lpnq;Lpea;Lpdq;)V

    .line 166
    .line 167
    .line 168
    iput-object v1, v6, Lpea;->k:Lpep;

    .line 169
    .line 170
    iget-object p0, v4, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->q:Lqel;

    .line 171
    .line 172
    const p1, 0x7f0b02f3

    .line 173
    .line 174
    .line 175
    const/4 p2, 0x0

    .line 176
    invoke-virtual {p0, p1, p2}, Lqel;->a(II)I

    .line 177
    .line 178
    .line 179
    move-result p0

    .line 180
    if-eqz p0, :cond_3

    .line 181
    .line 182
    invoke-virtual {v2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 183
    .line 184
    .line 185
    move-result-object p1

    .line 186
    invoke-virtual {p1, p0}, Landroid/content/res/Resources;->obtainTypedArray(I)Landroid/content/res/TypedArray;

    .line 187
    .line 188
    .line 189
    move-result-object p0

    .line 190
    new-instance p1, Lxad;

    .line 191
    .line 192
    invoke-direct {p1}, Lxad;-><init>()V

    .line 193
    .line 194
    .line 195
    :goto_0
    invoke-virtual {p0}, Landroid/content/res/TypedArray;->length()I

    .line 196
    .line 197
    .line 198
    move-result p3

    .line 199
    if-ge p2, p3, :cond_2

    .line 200
    .line 201
    invoke-virtual {p0, p2}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    .line 202
    .line 203
    .line 204
    move-result-object p3

    .line 205
    if-eqz p3, :cond_1

    .line 206
    .line 207
    sget-object v0, Lqge;->a:Lxhg;

    .line 208
    .line 209
    invoke-static {p3}, Lqev;->p(Ljava/lang/String;)Lqge;

    .line 210
    .line 211
    .line 212
    move-result-object p3

    .line 213
    invoke-virtual {p1, p3}, Lxad;->h(Ljava/lang/Object;)V

    .line 214
    .line 215
    .line 216
    :cond_1
    add-int/lit8 p2, p2, 0x1

    .line 217
    .line 218
    goto :goto_0

    .line 219
    :cond_2
    invoke-virtual {p0}, Landroid/content/res/TypedArray;->recycle()V

    .line 220
    .line 221
    .line 222
    invoke-virtual {p1}, Lxad;->g()Lxaf;

    .line 223
    .line 224
    .line 225
    move-result-object p0

    .line 226
    iput-object p0, v6, Lpea;->B:Lxaf;

    .line 227
    .line 228
    goto :goto_1

    .line 229
    :cond_3
    sget-object p0, Lxej;->a:Lxej;

    .line 230
    .line 231
    iput-object p0, v6, Lpea;->B:Lxaf;

    .line 232
    .line 233
    :goto_1
    return-void
.end method

.method public static d(Lqgi;)Lpdz;
    .locals 1

    .line 1
    if-eqz p0, :cond_2

    .line 2
    .line 3
    invoke-virtual {p0}, Lqgi;->ordinal()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-eqz p0, :cond_2

    .line 8
    .line 9
    const/4 v0, 0x1

    .line 10
    if-eq p0, v0, :cond_2

    .line 11
    .line 12
    const/4 v0, 0x2

    .line 13
    if-eq p0, v0, :cond_1

    .line 14
    .line 15
    const/4 v0, 0x3

    .line 16
    if-ne p0, v0, :cond_0

    .line 17
    .line 18
    sget-object p0, Lpdz;->c:Lpdz;

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    new-instance p0, Ljava/lang/RuntimeException;

    .line 22
    .line 23
    const/4 v0, 0x0

    .line 24
    invoke-direct {p0, v0, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 25
    .line 26
    .line 27
    throw p0

    .line 28
    :cond_1
    sget-object p0, Lpdz;->a:Lpdz;

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_2
    sget-object p0, Lpdz;->b:Lpdz;

    .line 32
    .line 33
    :goto_0
    return-object p0
.end method


# virtual methods
.method final A(Z)V
    .locals 2

    .line 1
    iget-object v0, p0, Lpea;->s:Lpdy;

    .line 2
    .line 3
    sget-object v1, Lpdy;->b:Lpdy;

    .line 4
    .line 5
    if-ne v0, v1, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lpea;->r:Lozy;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-interface {p0, p1}, Lozy;->fM(Z)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method final B(Lnzf;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 2
    .line 3
    invoke-interface {p0}, Lpeb;->dC()Lnzh;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-interface {p0, p1}, Lnzh;->d(Lnzf;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method final C(IILjava/lang/CharSequence;ZZ)V
    .locals 6

    .line 1
    iget-object v0, p0, Lpea;->s:Lpdy;

    .line 2
    .line 3
    sget-object v1, Lpdy;->b:Lpdy;

    .line 4
    .line 5
    if-ne v0, v1, :cond_1

    .line 6
    .line 7
    invoke-virtual {p0}, Lpea;->f()Lpfg;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    move v1, p1

    .line 12
    move v2, p2

    .line 13
    move-object v3, p3

    .line 14
    move v4, p4

    .line 15
    move v5, p5

    .line 16
    invoke-interface/range {v0 .. v5}, Lpfg;->g(IILjava/lang/CharSequence;ZZ)Z

    .line 17
    .line 18
    .line 19
    move-result p1

    .line 20
    const/4 p2, 0x1

    .line 21
    if-ne p2, p1, :cond_0

    .line 22
    .line 23
    const/4 p2, 0x2

    .line 24
    :cond_0
    invoke-virtual {p0, p2}, Lpea;->Q(I)V

    .line 25
    .line 26
    .line 27
    iget-object p1, p0, Lpea;->m:Lpdq;

    .line 28
    .line 29
    invoke-virtual {p1}, Lpdq;->a()V

    .line 30
    .line 31
    .line 32
    invoke-virtual {p0}, Lpea;->n()Lqhw;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    sget-object p1, Lpee;->g:Lpee;

    .line 37
    .line 38
    const/4 p2, 0x0

    .line 39
    new-array p2, p2, [Ljava/lang/Object;

    .line 40
    .line 41
    invoke-interface {p0, p1, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    :cond_1
    return-void
.end method

.method public final D(Lqge;Lpdx;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpea;->k:Lpep;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Lpep;->j(Lqge;Lpdx;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final E(Ljava/lang/CharSequence;ILjava/lang/Object;)V
    .locals 7

    .line 1
    iget-object v0, p0, Lpea;->s:Lpdy;

    .line 2
    .line 3
    sget-object v1, Lpdy;->b:Lpdy;

    .line 4
    .line 5
    if-ne v0, v1, :cond_7

    .line 6
    .line 7
    if-nez p1, :cond_0

    .line 8
    .line 9
    const-string p1, ""

    .line 10
    .line 11
    :cond_0
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    xor-int/lit8 v2, v0, 0x1

    .line 16
    .line 17
    iget-object v3, p0, Lpea;->h:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 18
    .line 19
    iget-boolean v3, v3, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->j:Z

    .line 20
    .line 21
    const/16 v4, 0x21

    .line 22
    .line 23
    const/4 v5, 0x1

    .line 24
    if-nez v3, :cond_3

    .line 25
    .line 26
    iget-object v3, p0, Lpea;->k:Lpep;

    .line 27
    .line 28
    iget-object v6, v3, Lpep;->h:Lpdy;

    .line 29
    .line 30
    if-ne v6, v1, :cond_3

    .line 31
    .line 32
    invoke-virtual {v3, p1}, Lpep;->q(Ljava/lang/CharSequence;)Z

    .line 33
    .line 34
    .line 35
    move-result v1

    .line 36
    if-eqz v1, :cond_3

    .line 37
    .line 38
    iget-boolean p1, p0, Lpea;->p:Z

    .line 39
    .line 40
    if-eqz p1, :cond_1

    .line 41
    .line 42
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 43
    .line 44
    if-lt p1, v4, :cond_1

    .line 45
    .line 46
    invoke-static {p3}, Lan$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Z

    .line 47
    .line 48
    .line 49
    move-result p1

    .line 50
    if-eqz p1, :cond_1

    .line 51
    .line 52
    invoke-static {p3}, Lan$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/view/inputmethod/TextAttribute;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    invoke-static {p1}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/TextAttribute;)Ljava/util/List;

    .line 57
    .line 58
    .line 59
    move-result-object p1

    .line 60
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 61
    .line 62
    .line 63
    move-result p1

    .line 64
    if-nez p1, :cond_1

    .line 65
    .line 66
    invoke-virtual {p0}, Lpea;->f()Lpfg;

    .line 67
    .line 68
    .line 69
    move-result-object p1

    .line 70
    const-string p2, "\u200b"

    .line 71
    .line 72
    invoke-interface {p1, p2, v5, p3}, Lpfg;->E(Ljava/lang/CharSequence;ILjava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    :cond_1
    if-eq v5, v0, :cond_2

    .line 76
    .line 77
    const/4 v5, 0x3

    .line 78
    :cond_2
    invoke-virtual {p0, v5}, Lpea;->Q(I)V

    .line 79
    .line 80
    .line 81
    goto :goto_1

    .line 82
    :cond_3
    iget v1, p0, Lpea;->y:I

    .line 83
    .line 84
    const/4 v3, 0x2

    .line 85
    if-eq v1, v3, :cond_4

    .line 86
    .line 87
    if-nez v0, :cond_6

    .line 88
    .line 89
    move v2, v5

    .line 90
    :cond_4
    if-eqz p3, :cond_5

    .line 91
    .line 92
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 93
    .line 94
    if-lt v0, v4, :cond_5

    .line 95
    .line 96
    invoke-virtual {p0}, Lpea;->f()Lpfg;

    .line 97
    .line 98
    .line 99
    move-result-object v0

    .line 100
    invoke-interface {v0, p1, p2, p3}, Lpfg;->E(Ljava/lang/CharSequence;ILjava/lang/Object;)V

    .line 101
    .line 102
    .line 103
    goto :goto_0

    .line 104
    :cond_5
    invoke-virtual {p0}, Lpea;->f()Lpfg;

    .line 105
    .line 106
    .line 107
    move-result-object p3

    .line 108
    invoke-interface {p3, p1, p2}, Lpfg;->e(Ljava/lang/CharSequence;I)V

    .line 109
    .line 110
    .line 111
    :goto_0
    iget-object p1, p0, Lpea;->m:Lpdq;

    .line 112
    .line 113
    invoke-virtual {p1}, Lpdq;->a()V

    .line 114
    .line 115
    .line 116
    if-eqz v2, :cond_6

    .line 117
    .line 118
    move v5, v3

    .line 119
    :cond_6
    invoke-virtual {p0, v5}, Lpea;->Q(I)V

    .line 120
    .line 121
    .line 122
    :cond_7
    :goto_1
    return-void
.end method

.method public final F(Ljava/util/List;)V
    .locals 3

    .line 1
    iget-object p0, p0, Lpea;->k:Lpep;

    .line 2
    .line 3
    invoke-virtual {p0}, Lpep;->p()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Lpep;->s:Lpni;

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-interface {v0, p1}, Lpni;->k(Ljava/util/List;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0}, Lpep;->d()Lqhw;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    sget-object v0, Lpee;->i:Lpee;

    .line 21
    .line 22
    const/4 v1, 0x1

    .line 23
    new-array v1, v1, [Ljava/lang/Object;

    .line 24
    .line 25
    const/4 v2, 0x0

    .line 26
    aput-object p1, v1, v2

    .line 27
    .line 28
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    :cond_0
    return-void
.end method

.method final G(Lqgf;)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lpea;->q:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    if-nez p1, :cond_1

    .line 6
    .line 7
    const/4 p1, 0x0

    .line 8
    :cond_0
    iput-object p1, p0, Lpea;->w:Lqgf;

    .line 9
    .line 10
    :cond_1
    return-void
.end method

.method public final H(Lqge;)V
    .locals 1

    .line 1
    new-instance v0, Lqgf;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Lqgf;-><init>(Lqge;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, v0}, Lpea;->I(Lqgf;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final I(Lqgf;)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lpea;->h()Lpnp;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    instance-of v0, v0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardAddEntryKeyboard;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    invoke-interface {p0, p1, v0}, Lpeb;->dP(Lqgf;Landroid/view/inputmethod/EditorInfo;)V

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    invoke-virtual {p0, p1}, Lpea;->J(Lqgf;)V

    .line 17
    .line 18
    .line 19
    :goto_0
    return-void
.end method

.method final J(Lqgf;)V
    .locals 5

    .line 1
    sget-object v0, Lpea;->b:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x228

    .line 10
    .line 11
    const-string v2, "InputBundle.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/inputbundle/InputBundle"

    .line 14
    .line 15
    const-string v4, "switchToKeyboardDirectly"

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
    const-string v1, "switchToKeyboardDirectly(): %s"

    .line 24
    .line 25
    invoke-interface {v0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    sget-object v0, Lpea;->c:Locc;

    .line 29
    .line 30
    invoke-virtual {v0, v1, p1}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    iget-object v0, p0, Lpea;->s:Lpdy;

    .line 34
    .line 35
    sget-object v1, Lpdy;->c:Lpdy;

    .line 36
    .line 37
    if-eq v0, v1, :cond_1

    .line 38
    .line 39
    iget-object v0, p0, Lpea;->k:Lpep;

    .line 40
    .line 41
    iget-object v1, v0, Lpep;->h:Lpdy;

    .line 42
    .line 43
    sget-object v2, Lpdy;->b:Lpdy;

    .line 44
    .line 45
    if-ne v1, v2, :cond_0

    .line 46
    .line 47
    invoke-virtual {v0, p1}, Lpep;->m(Lqgf;)V

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_0
    iput-object p1, p0, Lpea;->x:Lqgf;

    .line 52
    .line 53
    :cond_1
    :goto_0
    return-void
.end method

.method public final K(Z)V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lpea;->t:Lozm;

    .line 3
    .line 4
    iget-object p0, p0, Lpea;->k:Lpep;

    .line 5
    .line 6
    invoke-virtual {p0}, Lpep;->p()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iget-object v0, p0, Lpep;->s:Lpni;

    .line 13
    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    invoke-interface {v0, p1}, Lpni;->l(Z)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {p0}, Lpep;->d()Lqhw;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    sget-object v0, Lpee;->k:Lpee;

    .line 24
    .line 25
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    const/4 v1, 0x1

    .line 30
    new-array v1, v1, [Ljava/lang/Object;

    .line 31
    .line 32
    const/4 v2, 0x0

    .line 33
    aput-object p1, v1, v2

    .line 34
    .line 35
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    :cond_0
    return-void
.end method

.method public final L(Lqgf;Lqge;)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lpea;->i()Lqge;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Lqge;->b:Lqge;

    .line 8
    .line 9
    :cond_0
    iget-object p0, p0, Lpea;->k:Lpep;

    .line 10
    .line 11
    iget-object v1, p1, Lqgf;->a:Lqge;

    .line 12
    .line 13
    if-ne v0, v1, :cond_1

    .line 14
    .line 15
    new-instance p1, Lqgf;

    .line 16
    .line 17
    invoke-direct {p1, p2}, Lqgf;-><init>(Lqge;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0, p1}, Lpep;->m(Lqgf;)V

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_1
    invoke-virtual {p0, p1}, Lpep;->m(Lqgf;)V

    .line 25
    .line 26
    .line 27
    :goto_0
    return-void
.end method

.method public final M()V
    .locals 1

    .line 1
    iget-object p0, p0, Lpea;->k:Lpep;

    .line 2
    .line 3
    iget-object p0, p0, Lpep;->d:Lpnp;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    sget-object v0, Lqgi;->b:Lqgi;

    .line 8
    .line 9
    invoke-interface {p0, v0}, Lpnp;->eW(Lqgi;)Landroid/view/View;

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final N(ILojj;)Z
    .locals 6

    .line 1
    const/16 v0, -0x279d

    .line 2
    .line 3
    if-ne p1, v0, :cond_1

    .line 4
    .line 5
    const-class p1, Lqgq;

    .line 6
    .line 7
    invoke-virtual {p2, p1, v0}, Lojj;->h(Ljava/lang/Class;I)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    check-cast p1, Lqgq;

    .line 12
    .line 13
    if-eqz p1, :cond_0

    .line 14
    .line 15
    iget v1, p1, Lqgq;->a:I

    .line 16
    .line 17
    iget v2, p1, Lqgq;->b:I

    .line 18
    .line 19
    iget-object v3, p1, Lqgq;->c:Ljava/lang/CharSequence;

    .line 20
    .line 21
    const/4 v4, 0x1

    .line 22
    const/4 v5, 0x0

    .line 23
    move-object v0, p0

    .line 24
    invoke-virtual/range {v0 .. v5}, Lpea;->C(IILjava/lang/CharSequence;ZZ)V

    .line 25
    .line 26
    .line 27
    :cond_0
    const/4 p0, 0x1

    .line 28
    goto :goto_0

    .line 29
    :cond_1
    const/4 p0, 0x0

    .line 30
    :goto_0
    return p0
.end method

.method final O(Lqge;)Z
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Lpea;->B:Lxaf;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method final P(Lqge;)Z
    .locals 1

    .line 1
    sget-object v0, Lpea;->z:Lxaf;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Lpea;->O(Lqge;)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    if-nez p0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x1

    .line 18
    :goto_0
    return p0
.end method

.method public final Q(I)V
    .locals 1

    .line 1
    iget v0, p0, Lpea;->y:I

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    iput p1, p0, Lpea;->y:I

    .line 6
    .line 7
    :cond_0
    return-void
.end method

.method public final a()I
    .locals 2

    .line 1
    iget-object v0, p0, Lpea;->h:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 2
    .line 3
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->f:Lskw;

    .line 4
    .line 5
    invoke-virtual {v0}, Lskw;->H()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_1

    .line 10
    .line 11
    invoke-virtual {p0}, Lpea;->g()Lpho;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    invoke-interface {p0}, Lpho;->i()Lskw;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    sget-object v0, Lskw;->d:Lskw;

    .line 23
    .line 24
    :cond_1
    :goto_0
    invoke-virtual {v0}, Lskw;->a()I

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    return p0
.end method

.method final b()Lmrd;
    .locals 0

    .line 1
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 2
    .line 3
    invoke-interface {p0}, Lpeb;->dB()Lmrd;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final c()Lozy;
    .locals 5

    .line 1
    iget-object v0, p0, Lpea;->r:Lozy;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lpea;->h:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 6
    .line 7
    iget-object v1, p0, Lpea;->f:Landroid/content/Context;

    .line 8
    .line 9
    iget-object v2, p0, Lpea;->A:Lpaq;

    .line 10
    .line 11
    iget-object v3, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->d:Ljava/lang/String;

    .line 12
    .line 13
    invoke-static {v1, v3, v0, v2}, Lpjh;->x(Landroid/content/Context;Ljava/lang/String;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lpac;)Lozy;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    iput-object v0, p0, Lpea;->r:Lozy;

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    sget-object p0, Lpea;->b:Lxhg;

    .line 23
    .line 24
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Lxhd;

    .line 29
    .line 30
    const/16 v0, 0x296

    .line 31
    .line 32
    const-string v1, "InputBundle.java"

    .line 33
    .line 34
    const-string v2, "com/google/android/libraries/inputmethod/inputbundle/InputBundle"

    .line 35
    .line 36
    const-string v4, "createIme"

    .line 37
    .line 38
    invoke-interface {p0, v2, v4, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    check-cast p0, Lxhd;

    .line 43
    .line 44
    const-string v0, "Failed to load IME class: %s"

    .line 45
    .line 46
    invoke-interface {p0, v0, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    new-instance v0, Lwsr;

    .line 54
    .line 55
    const-string v1, "Failed to load IME class: "

    .line 56
    .line 57
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    invoke-direct {v0, p0}, Lwsr;-><init>(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    throw v0

    .line 65
    :cond_1
    :goto_0
    return-object v0
.end method

.method public final synthetic close()V
    .locals 0

    .line 1
    invoke-static {p0}, Lpjh;->cn(Lqlj;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 2

    .line 1
    iget-object v0, p0, Lpea;->s:Lpdy;

    .line 2
    .line 3
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const-string v1, "imeStatus = "

    .line 12
    .line 13
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    iget v0, p0, Lpea;->y:I

    .line 21
    .line 22
    invoke-static {v0}, Lpjh;->t(I)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    const-string v1, "composingStatus = "

    .line 27
    .line 28
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    iget-object v0, p0, Lpea;->w:Lqgf;

    .line 36
    .line 37
    invoke-static {v0, p2}, Lqgf;->a(Lqgf;Z)Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    const-string v1, "savedTopLevelKeyboardTypeAndPayload = "

    .line 42
    .line 43
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    iget-object v0, p0, Lpea;->x:Lqgf;

    .line 51
    .line 52
    invoke-static {v0, p2}, Lqgf;->a(Lqgf;Z)Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    const-string v1, "toBeActivatedKeyboardTypeAndPayload = "

    .line 57
    .line 58
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    iget-object v0, p0, Lpea;->r:Lozy;

    .line 66
    .line 67
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    const-string v1, "ime = "

    .line 76
    .line 77
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    iget-object v0, p0, Lpea;->h:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 85
    .line 86
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 87
    .line 88
    .line 89
    move-result-object v0

    .line 90
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    move-result-object v0

    .line 94
    const-string v1, "ImeDef = "

    .line 95
    .line 96
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 97
    .line 98
    .line 99
    move-result-object v0

    .line 100
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    new-instance v0, Ljava/lang/StringBuilder;

    .line 104
    .line 105
    const-string v1, "useModifierKeyHandler = "

    .line 106
    .line 107
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 108
    .line 109
    .line 110
    iget-boolean v1, p0, Lpea;->o:Z

    .line 111
    .line 112
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 113
    .line 114
    .line 115
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 116
    .line 117
    .line 118
    move-result-object v0

    .line 119
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 120
    .line 121
    .line 122
    new-instance v0, Ljava/lang/StringBuilder;

    .line 123
    .line 124
    const-string v1, "useTextConversionOffTheSpot = "

    .line 125
    .line 126
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    iget-boolean v1, p0, Lpea;->p:Z

    .line 130
    .line 131
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 132
    .line 133
    .line 134
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 135
    .line 136
    .line 137
    move-result-object v0

    .line 138
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 139
    .line 140
    .line 141
    new-instance v0, Ljava/lang/StringBuilder;

    .line 142
    .line 143
    const-string v1, "useBackToPrimeAsTopLevel = "

    .line 144
    .line 145
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 146
    .line 147
    .line 148
    iget-boolean v1, p0, Lpea;->q:Z

    .line 149
    .line 150
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 151
    .line 152
    .line 153
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 154
    .line 155
    .line 156
    move-result-object v0

    .line 157
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 158
    .line 159
    .line 160
    iget-object p0, p0, Lpea;->k:Lpep;

    .line 161
    .line 162
    invoke-virtual {p0, p1, p2}, Lpep;->dump(Landroid/util/Printer;Z)V

    .line 163
    .line 164
    .line 165
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 166
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method final e(Lpgc;)Lpfg;
    .locals 1

    .line 1
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-interface {p0, p1, v0}, Lpeb;->dF(Lpgc;Z)Lpfg;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    return-object p0
.end method

.method public final f()Lpfg;
    .locals 3

    .line 1
    sget-object v0, Lpgb;->b:Lpgb;

    .line 2
    .line 3
    new-instance v1, Lwza;

    .line 4
    .line 5
    const/4 v2, 0x4

    .line 6
    invoke-direct {v1, v2}, Lwza;-><init>(I)V

    .line 7
    .line 8
    .line 9
    invoke-static {v0, v1}, Lpjh;->k(Lpgb;Lwza;)Lpgc;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-virtual {p0, v0}, Lpea;->e(Lpgc;)Lpfg;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final g()Lpho;
    .locals 0

    .line 1
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 2
    .line 3
    invoke-interface {p0}, Lpeb;->dG()Lpho;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final h()Lpnp;
    .locals 0

    .line 1
    iget-object p0, p0, Lpea;->k:Lpep;

    .line 2
    .line 3
    iget-object p0, p0, Lpep;->d:Lpnp;

    .line 4
    .line 5
    return-object p0
.end method

.method public final i()Lqge;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lpea;->l()Lqgf;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lqgf;->a:Lqge;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return-object p0
.end method

.method public final j()Lqge;
    .locals 0

    .line 1
    iget-object p0, p0, Lpea;->v:Ljava/util/function/Supplier;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    check-cast p0, Lqge;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    sget-object p0, Lqge;->b:Lqge;

    .line 13
    .line 14
    :goto_0
    return-object p0
.end method

.method public final k(Lqgf;)Lqgf;
    .locals 2

    .line 1
    iget-boolean v0, p0, Lpea;->q:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lpea;->w:Lqgf;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p1, Lqgf;->a:Lqge;

    .line 10
    .line 11
    sget-object v1, Lqge;->b:Lqge;

    .line 12
    .line 13
    if-ne v0, v1, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0}, Lpea;->i()Lqge;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    invoke-virtual {p0, v0}, Lpea;->P(Lqge;)Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-nez v0, :cond_0

    .line 24
    .line 25
    iget-object p1, p0, Lpea;->w:Lqgf;

    .line 26
    .line 27
    :cond_0
    return-object p1
.end method

.method public final l()Lqgf;
    .locals 0

    .line 1
    iget-object p0, p0, Lpea;->k:Lpep;

    .line 2
    .line 3
    invoke-virtual {p0}, Lpep;->c()Lqgf;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method final m()Lqgf;
    .locals 1

    .line 1
    iget-object p0, p0, Lpea;->k:Lpep;

    .line 2
    .line 3
    iget-object v0, p0, Lpep;->g:Lqgf;

    .line 4
    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lpep;->c()Lqgf;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    :cond_0
    return-object v0
.end method

.method public final n()Lqhw;
    .locals 0

    .line 1
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 2
    .line 3
    invoke-interface {p0}, Lpeb;->dK()Lqhw;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final o()Lskw;
    .locals 0

    .line 1
    iget-object p0, p0, Lpea;->h:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 2
    .line 3
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->f:Lskw;

    .line 4
    .line 5
    return-object p0
.end method

.method public final onClosing()V
    .locals 8

    .line 1
    iget-object v0, p0, Lpea;->r:Lozy;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {p0}, Lpea;->w()V

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Lpea;->r:Lozy;

    .line 10
    .line 11
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 12
    .line 13
    .line 14
    iput-object v1, p0, Lpea;->r:Lozy;

    .line 15
    .line 16
    :cond_0
    invoke-virtual {p0}, Lpea;->x()V

    .line 17
    .line 18
    .line 19
    iget-object v0, p0, Lpea;->k:Lpep;

    .line 20
    .line 21
    iput-object v1, v0, Lpep;->d:Lpnp;

    .line 22
    .line 23
    iput-object v1, v0, Lpep;->f:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 24
    .line 25
    iput-object v1, v0, Lpep;->e:Lqgf;

    .line 26
    .line 27
    iput-object v1, v0, Lpep;->g:Lqgf;

    .line 28
    .line 29
    iget-object v2, v0, Lpep;->c:Lpeo;

    .line 30
    .line 31
    iget-object v3, v2, Lpeo;->b:Lbar;

    .line 32
    .line 33
    iget v4, v3, Lbar;->d:I

    .line 34
    .line 35
    const/4 v5, 0x0

    .line 36
    :goto_0
    if-ge v5, v4, :cond_1

    .line 37
    .line 38
    invoke-virtual {v3, v5}, Lbar;->g(I)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v6

    .line 42
    check-cast v6, Lpnv;

    .line 43
    .line 44
    iget-object v6, v6, Lpnv;->a:Lpnp;

    .line 45
    .line 46
    invoke-static {v6}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 47
    .line 48
    .line 49
    iget-object v7, v2, Lpeo;->i:Ljava/util/function/Consumer;

    .line 50
    .line 51
    invoke-static {v7, v6}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    add-int/lit8 v5, v5, 0x1

    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_1
    invoke-virtual {v3}, Lbar;->clear()V

    .line 58
    .line 59
    .line 60
    iget-object v3, v2, Lpeo;->c:Lbar;

    .line 61
    .line 62
    invoke-virtual {v3}, Lbar;->clear()V

    .line 63
    .line 64
    .line 65
    iget-object v3, v2, Lpeo;->d:Lbar;

    .line 66
    .line 67
    invoke-virtual {v3}, Lbar;->clear()V

    .line 68
    .line 69
    .line 70
    const/4 v3, 0x1

    .line 71
    iput-boolean v3, v2, Lpeo;->h:Z

    .line 72
    .line 73
    sget-object v2, Lpdy;->c:Lpdy;

    .line 74
    .line 75
    iput-object v2, v0, Lpep;->h:Lpdy;

    .line 76
    .line 77
    iget-object v0, v0, Lpep;->r:Lpey;

    .line 78
    .line 79
    invoke-virtual {v0}, Lpey;->close()V

    .line 80
    .line 81
    .line 82
    iget-object v0, p0, Lpea;->j:Lpwp;

    .line 83
    .line 84
    if-eqz v0, :cond_2

    .line 85
    .line 86
    invoke-interface {v0}, Lpwp;->close()V

    .line 87
    .line 88
    .line 89
    :cond_2
    iput-object v1, p0, Lpea;->j:Lpwp;

    .line 90
    .line 91
    iput-object v2, p0, Lpea;->s:Lpdy;

    .line 92
    .line 93
    return-void
.end method

.method public final p()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lpea;->h:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 2
    .line 3
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->c:Ljava/lang/String;

    .line 4
    .line 5
    return-object p0
.end method

.method public final q()V
    .locals 6

    .line 1
    iget-object v0, p0, Lpea;->s:Lpdy;

    .line 2
    .line 3
    sget-object v1, Lpdy;->b:Lpdy;

    .line 4
    .line 5
    if-ne v0, v1, :cond_2

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    invoke-virtual {p0, v0}, Lpea;->F(Ljava/util/List;)V

    .line 9
    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-virtual {p0, v1}, Lpea;->K(Z)V

    .line 13
    .line 14
    .line 15
    iget v2, p0, Lpea;->y:I

    .line 16
    .line 17
    const/4 v3, 0x3

    .line 18
    const/4 v4, 0x1

    .line 19
    if-ne v2, v3, :cond_0

    .line 20
    .line 21
    const-string v2, ""

    .line 22
    .line 23
    invoke-virtual {p0, v2, v4, v0}, Lpea;->E(Ljava/lang/CharSequence;ILjava/lang/Object;)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {p0}, Lpea;->c()Lozy;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    invoke-interface {v0}, Lozy;->a()V

    .line 31
    .line 32
    .line 33
    :cond_0
    iget v0, p0, Lpea;->y:I

    .line 34
    .line 35
    if-eq v0, v4, :cond_2

    .line 36
    .line 37
    invoke-virtual {p0}, Lpea;->n()Lqhw;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    sget-object v2, Lpee;->b:Lpee;

    .line 42
    .line 43
    iget v3, p0, Lpea;->y:I

    .line 44
    .line 45
    const/4 v5, 0x2

    .line 46
    if-ne v3, v5, :cond_1

    .line 47
    .line 48
    move v3, v4

    .line 49
    goto :goto_0

    .line 50
    :cond_1
    move v3, v1

    .line 51
    :goto_0
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 52
    .line 53
    .line 54
    move-result-object v3

    .line 55
    new-array v5, v4, [Ljava/lang/Object;

    .line 56
    .line 57
    aput-object v3, v5, v1

    .line 58
    .line 59
    invoke-interface {v0, v2, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {p0, v4}, Lpea;->Q(I)V

    .line 63
    .line 64
    .line 65
    invoke-virtual {p0}, Lpea;->c()Lozy;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    invoke-interface {p0}, Lozy;->a()V

    .line 70
    .line 71
    .line 72
    :cond_2
    return-void
.end method

.method public final r(Lqge;)V
    .locals 10

    .line 1
    const-string v0, "activateIme: %s, keyboardType=%s"

    .line 2
    .line 3
    const-string v1, "activateIme"

    .line 4
    .line 5
    const-string v2, "com/google/android/libraries/inputmethod/inputbundle/InputBundle"

    .line 6
    .line 7
    const-string v3, "InputBundle.activateIme"

    .line 8
    .line 9
    invoke-static {v3}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    const-string v3, "InputBundle.java"

    .line 13
    .line 14
    :try_start_0
    sget-object v4, Lpea;->b:Lxhg;

    .line 15
    .line 16
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 17
    .line 18
    .line 19
    move-result-object v5

    .line 20
    check-cast v5, Lxhd;

    .line 21
    .line 22
    const/16 v6, 0x26e

    .line 23
    .line 24
    invoke-interface {v5, v2, v1, v6, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object v5

    .line 28
    check-cast v5, Lxhd;

    .line 29
    .line 30
    iget-object v6, p0, Lpea;->s:Lpdy;

    .line 31
    .line 32
    invoke-interface {v5, v0, v6, p1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 33
    .line 34
    .line 35
    sget-object v5, Lpea;->c:Locc;

    .line 36
    .line 37
    iget-object v6, p0, Lpea;->s:Lpdy;

    .line 38
    .line 39
    invoke-virtual {v5, v0, v6, p1}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    iget-object v0, p0, Lpea;->s:Lpdy;

    .line 43
    .line 44
    sget-object v5, Lpdy;->a:Lpdy;

    .line 45
    .line 46
    if-ne v0, v5, :cond_4

    .line 47
    .line 48
    sget-object v0, Lpdy;->b:Lpdy;

    .line 49
    .line 50
    iput-object v0, p0, Lpea;->s:Lpdy;

    .line 51
    .line 52
    invoke-virtual {p0}, Lpea;->n()Lqhw;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    sget-object v5, Lqis;->c:Lqis;

    .line 57
    .line 58
    invoke-interface {v0, v5}, Lqhw;->h(Lqid;)V

    .line 59
    .line 60
    .line 61
    iget-object v0, p0, Lpea;->g:Lpeb;

    .line 62
    .line 63
    invoke-interface {v0}, Lpeb;->dA()Landroid/view/inputmethod/EditorInfo;

    .line 64
    .line 65
    .line 66
    move-result-object v5

    .line 67
    iget-object v6, p0, Lpea;->m:Lpdq;

    .line 68
    .line 69
    iget-object v7, p0, Lpea;->f:Landroid/content/Context;

    .line 70
    .line 71
    invoke-static {v7}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 72
    .line 73
    .line 74
    move-result-object v7

    .line 75
    const v8, 0x7f1408f7

    .line 76
    .line 77
    .line 78
    const/4 v9, 0x0

    .line 79
    invoke-virtual {v7, v8, v9}, Lcgm;->x(IZ)Z

    .line 80
    .line 81
    .line 82
    move-result v7

    .line 83
    const/4 v8, 0x1

    .line 84
    if-eqz v7, :cond_0

    .line 85
    .line 86
    invoke-static {v5}, Lodi;->C(Landroid/view/inputmethod/EditorInfo;)Z

    .line 87
    .line 88
    .line 89
    move-result v7

    .line 90
    if-eqz v7, :cond_0

    .line 91
    .line 92
    iget v7, v5, Landroid/view/inputmethod/EditorInfo;->inputType:I

    .line 93
    .line 94
    and-int/lit16 v7, v7, 0x7000

    .line 95
    .line 96
    if-eqz v7, :cond_0

    .line 97
    .line 98
    move v7, v8

    .line 99
    goto :goto_0

    .line 100
    :cond_0
    move v7, v9

    .line 101
    :goto_0
    iput-boolean v7, v6, Lpdq;->a:Z

    .line 102
    .line 103
    invoke-virtual {p0}, Lpea;->c()Lozy;

    .line 104
    .line 105
    .line 106
    move-result-object v6

    .line 107
    if-eqz v5, :cond_1

    .line 108
    .line 109
    invoke-interface {v0}, Lpeb;->I()Z

    .line 110
    .line 111
    .line 112
    move-result v1

    .line 113
    invoke-interface {v6, v5, v1, p1}, Lozy;->fK(Landroid/view/inputmethod/EditorInfo;ZLqge;)V

    .line 114
    .line 115
    .line 116
    invoke-interface {v0}, Lpeb;->isFullscreenMode()Z

    .line 117
    .line 118
    .line 119
    move-result p1

    .line 120
    iput-boolean p1, p0, Lpea;->i:Z

    .line 121
    .line 122
    invoke-interface {v6, p1}, Lozy;->fP(Z)V

    .line 123
    .line 124
    .line 125
    instance-of p1, v6, Lnzf;

    .line 126
    .line 127
    if-eqz p1, :cond_2

    .line 128
    .line 129
    check-cast v6, Lnzf;

    .line 130
    .line 131
    invoke-virtual {p0, v6}, Lpea;->t(Lnzf;)V

    .line 132
    .line 133
    .line 134
    goto :goto_1

    .line 135
    :cond_1
    sget-object p1, Lood;->a:Lood;

    .line 136
    .line 137
    invoke-virtual {v4, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 138
    .line 139
    .line 140
    move-result-object p1

    .line 141
    const/16 v4, 0x286

    .line 142
    .line 143
    invoke-interface {p1, v2, v1, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 144
    .line 145
    .line 146
    move-result-object p1

    .line 147
    check-cast p1, Lxhd;

    .line 148
    .line 149
    const-string v1, "activateIme with a null editorInfo"

    .line 150
    .line 151
    invoke-interface {p1, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 152
    .line 153
    .line 154
    :cond_2
    :goto_1
    invoke-virtual {p0}, Lpea;->n()Lqhw;

    .line 155
    .line 156
    .line 157
    move-result-object p1

    .line 158
    sget-object v1, Lpee;->a:Lpee;

    .line 159
    .line 160
    new-array v2, v8, [Ljava/lang/Object;

    .line 161
    .line 162
    aput-object v5, v2, v9

    .line 163
    .line 164
    invoke-interface {p1, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 165
    .line 166
    .line 167
    iget-object p0, p0, Lpea;->h:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 168
    .line 169
    iget p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->m:I

    .line 170
    .line 171
    if-eqz p0, :cond_3

    .line 172
    .line 173
    invoke-interface {v0, p0}, Lpeb;->showStatusIcon(I)V

    .line 174
    .line 175
    .line 176
    goto :goto_2

    .line 177
    :cond_3
    invoke-interface {v0}, Lpeb;->hideStatusIcon()V

    .line 178
    .line 179
    .line 180
    goto :goto_2

    .line 181
    :cond_4
    sget-object p1, Lpdy;->b:Lpdy;

    .line 182
    .line 183
    if-ne v0, p1, :cond_5

    .line 184
    .line 185
    invoke-virtual {p0}, Lpea;->q()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 186
    .line 187
    .line 188
    :cond_5
    :goto_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 189
    .line 190
    .line 191
    return-void

    .line 192
    :catchall_0
    move-exception p0

    .line 193
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 194
    .line 195
    .line 196
    throw p0
.end method

.method final s(Lqgf;)V
    .locals 13

    .line 1
    const-string v0, "activateKeyboard(): type=%s, status=%s, imeDef=%s"

    .line 2
    .line 3
    const-string v1, "com/google/android/libraries/inputmethod/inputbundle/KeyboardWrapper"

    .line 4
    .line 5
    sget-object v2, Lpea;->b:Lxhg;

    .line 6
    .line 7
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object v3

    .line 11
    check-cast v3, Lxhd;

    .line 12
    .line 13
    const/16 v4, 0x2ad

    .line 14
    .line 15
    const-string v5, "com/google/android/libraries/inputmethod/inputbundle/InputBundle"

    .line 16
    .line 17
    const-string v6, "activateKeyboard"

    .line 18
    .line 19
    const-string v7, "InputBundle.java"

    .line 20
    .line 21
    invoke-interface {v3, v5, v6, v4, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object v3

    .line 25
    check-cast v3, Lxhd;

    .line 26
    .line 27
    iget-object v4, p0, Lpea;->s:Lpdy;

    .line 28
    .line 29
    const-string v8, "activateKeyboard: %s, type=%s"

    .line 30
    .line 31
    invoke-interface {v3, v8, v4, p1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    sget-object v3, Lpea;->c:Locc;

    .line 35
    .line 36
    iget-object v4, p0, Lpea;->s:Lpdy;

    .line 37
    .line 38
    invoke-virtual {v3, v8, v4, p1}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    iget-object v3, p0, Lpea;->s:Lpdy;

    .line 42
    .line 43
    sget-object v4, Lpdy;->b:Lpdy;

    .line 44
    .line 45
    if-eq v3, v4, :cond_0

    .line 46
    .line 47
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    check-cast p1, Lxhd;

    .line 52
    .line 53
    const/16 v0, 0x2b0

    .line 54
    .line 55
    invoke-interface {p1, v5, v6, v0, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    check-cast p1, Lxhd;

    .line 60
    .line 61
    iget-object p0, p0, Lpea;->s:Lpdy;

    .line 62
    .line 63
    const-string v0, "not able to activate keyboard since ime is not active, imeStatus: %s"

    .line 64
    .line 65
    invoke-interface {p1, v0, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 66
    .line 67
    .line 68
    goto :goto_1

    .line 69
    :cond_0
    iget-object p0, p0, Lpea;->k:Lpep;

    .line 70
    .line 71
    const-string v2, "KeyboardWrapper.activateKeyboard"

    .line 72
    .line 73
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    const-string v2, "KeyboardWrapper.java"

    .line 77
    .line 78
    :try_start_0
    iget-object v3, p1, Lqgf;->a:Lqge;

    .line 79
    .line 80
    sget-object v5, Lpep;->a:Lxhg;

    .line 81
    .line 82
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 83
    .line 84
    .line 85
    move-result-object v7

    .line 86
    check-cast v7, Lxhd;

    .line 87
    .line 88
    const/16 v8, 0x24a

    .line 89
    .line 90
    invoke-interface {v7, v1, v6, v8, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 91
    .line 92
    .line 93
    move-result-object v7

    .line 94
    check-cast v7, Lxhd;

    .line 95
    .line 96
    iget-object v8, p0, Lpep;->h:Lpdy;

    .line 97
    .line 98
    iget-object v9, p0, Lpep;->n:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 99
    .line 100
    invoke-interface {v7, v0, v3, v8, v9}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 101
    .line 102
    .line 103
    sget-object v7, Lpep;->b:Locc;

    .line 104
    .line 105
    iget-object v8, p0, Lpep;->h:Lpdy;

    .line 106
    .line 107
    const/4 v10, 0x1

    .line 108
    new-array v11, v10, [Ljava/lang/Object;

    .line 109
    .line 110
    const/4 v12, 0x0

    .line 111
    aput-object v9, v11, v12

    .line 112
    .line 113
    invoke-virtual {v7, v0, v3, v8, v11}, Locc;->d(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 114
    .line 115
    .line 116
    iget-object v0, p0, Lpep;->h:Lpdy;

    .line 117
    .line 118
    sget-object v7, Lpdy;->a:Lpdy;

    .line 119
    .line 120
    if-ne v0, v7, :cond_1

    .line 121
    .line 122
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 123
    .line 124
    .line 125
    move-result-wide v0

    .line 126
    iput-wide v0, p0, Lpep;->j:J

    .line 127
    .line 128
    iput-object v4, p0, Lpep;->h:Lpdy;

    .line 129
    .line 130
    iput-boolean v10, p0, Lpep;->l:Z

    .line 131
    .line 132
    iput-object p1, p0, Lpep;->g:Lqgf;

    .line 133
    .line 134
    invoke-virtual {p0, v3, p0}, Lpep;->j(Lqge;Lpdx;)V

    .line 135
    .line 136
    .line 137
    goto :goto_0

    .line 138
    :cond_1
    if-ne v0, v4, :cond_2

    .line 139
    .line 140
    invoke-virtual {p0}, Lpep;->b()Lqge;

    .line 141
    .line 142
    .line 143
    move-result-object p1

    .line 144
    if-eq v3, p1, :cond_2

    .line 145
    .line 146
    sget-object p0, Lood;->a:Lood;

    .line 147
    .line 148
    invoke-virtual {v5, p0}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 149
    .line 150
    .line 151
    move-result-object p0

    .line 152
    const/16 p1, 0x257

    .line 153
    .line 154
    invoke-interface {p0, v1, v6, p1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 155
    .line 156
    .line 157
    move-result-object p0

    .line 158
    check-cast p0, Lxhd;

    .line 159
    .line 160
    const-string p1, "doesn\'t allow to activate another keyboard before deactivateKeyboard()"

    .line 161
    .line 162
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 163
    .line 164
    .line 165
    goto :goto_0

    .line 166
    :cond_2
    iget-object p0, p0, Lpep;->h:Lpdy;

    .line 167
    .line 168
    sget-object p1, Lpdy;->c:Lpdy;

    .line 169
    .line 170
    if-ne p0, p1, :cond_3

    .line 171
    .line 172
    sget-object p0, Lood;->a:Lood;

    .line 173
    .line 174
    invoke-virtual {v5, p0}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 175
    .line 176
    .line 177
    move-result-object p0

    .line 178
    const/16 p1, 0x25a

    .line 179
    .line 180
    invoke-interface {p0, v1, v6, p1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 181
    .line 182
    .line 183
    move-result-object p0

    .line 184
    check-cast p0, Lxhd;

    .line 185
    .line 186
    const-string p1, "activateKeyboard is called after closing all keyboards"

    .line 187
    .line 188
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 189
    .line 190
    .line 191
    :cond_3
    :goto_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 192
    .line 193
    .line 194
    :goto_1
    return-void

    .line 195
    :catchall_0
    move-exception p0

    .line 196
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 197
    .line 198
    .line 199
    throw p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method final t(Lnzf;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 2
    .line 3
    invoke-interface {p0}, Lpeb;->dC()Lnzh;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-interface {p0, p1}, Lnzh;->b(Lnzf;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    invoke-static {p0}, Lwcs;->bI(Ljava/lang/Object;)Lwrj;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "stringId"

    .line 6
    .line 7
    invoke-virtual {p0}, Lpea;->p()Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    const-string v1, "language"

    .line 15
    .line 16
    invoke-virtual {p0}, Lpea;->o()Lskw;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    iget-object v1, p0, Lpea;->h:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 24
    .line 25
    iget-object p0, p0, Lpea;->f:Landroid/content/Context;

    .line 26
    .line 27
    const-string v2, "languageTag"

    .line 28
    .line 29
    invoke-virtual {v1, p0}, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->a(Landroid/content/Context;)Ljava/lang/CharSequence;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    invoke-virtual {v0, v2, p0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    const-string p0, "imeDef"

    .line 37
    .line 38
    invoke-virtual {v0, p0, v1}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {v0}, Lwrj;->toString()Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    return-object p0
.end method

.method public final u()V
    .locals 3

    .line 1
    iget v0, p0, Lpea;->y:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    if-ne v0, v1, :cond_2

    .line 5
    .line 6
    invoke-virtual {p0}, Lpea;->c()Lozy;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    instance-of v1, v0, Lcom/google/android/libraries/inputmethod/ime/processor/AsyncProcessorBasedIme;

    .line 11
    .line 12
    if-eqz v1, :cond_1

    .line 13
    .line 14
    check-cast v0, Lcom/google/android/libraries/inputmethod/ime/processor/AsyncProcessorBasedIme;

    .line 15
    .line 16
    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/ime/processor/AsyncProcessorBasedIme;->f:Lcom/google/android/libraries/inputmethod/ime/processor/ProcessorBasedIme;

    .line 17
    .line 18
    const/4 v2, 0x0

    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/ime/processor/AsyncProcessorBasedIme;->f:Lcom/google/android/libraries/inputmethod/ime/processor/ProcessorBasedIme;

    .line 22
    .line 23
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/ime/processor/ProcessorBasedIme;->a:Lpcj;

    .line 24
    .line 25
    iget-object v0, v0, Lpcj;->c:Lcom/google/android/libraries/inputmethod/ime/processor/core/BaseDecodeProcessor;

    .line 26
    .line 27
    instance-of v1, v0, Lcom/google/android/libraries/inputmethod/ime/processor/core/BaseDecodeProcessor;

    .line 28
    .line 29
    if-eqz v1, :cond_0

    .line 30
    .line 31
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/ime/processor/core/BaseDecodeProcessor;->x()Ljava/lang/CharSequence;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    :cond_0
    if-eqz v2, :cond_1

    .line 36
    .line 37
    invoke-virtual {p0}, Lpea;->f()Lpfg;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    invoke-interface {v0, v2}, Lpfg;->d(Ljava/lang/CharSequence;)V

    .line 42
    .line 43
    .line 44
    :cond_1
    invoke-virtual {p0}, Lpea;->f()Lpfg;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    invoke-interface {v0}, Lpfg;->b()V

    .line 49
    .line 50
    .line 51
    :cond_2
    invoke-virtual {p0}, Lpea;->q()V

    .line 52
    .line 53
    .line 54
    iget-object p0, p0, Lpea;->m:Lpdq;

    .line 55
    .line 56
    invoke-virtual {p0}, Lpdq;->a()V

    .line 57
    .line 58
    .line 59
    return-void
.end method

.method public final v(Ljava/lang/CharSequence;IZ)V
    .locals 4

    .line 1
    iget-object v0, p0, Lpea;->s:Lpdy;

    .line 2
    .line 3
    sget-object v1, Lpdy;->b:Lpdy;

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    const/4 v3, 0x0

    .line 7
    if-ne v0, v1, :cond_2

    .line 8
    .line 9
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const/4 v1, 0x2

    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    iget v0, p0, Lpea;->y:I

    .line 17
    .line 18
    if-eq v0, v1, :cond_0

    .line 19
    .line 20
    move p2, v3

    .line 21
    goto :goto_1

    .line 22
    :cond_0
    invoke-static {p1}, Lpjh;->bL(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    if-eqz p3, :cond_1

    .line 27
    .line 28
    invoke-virtual {p0}, Lpea;->f()Lpfg;

    .line 29
    .line 30
    .line 31
    move-result-object p3

    .line 32
    invoke-interface {p3, v0, p2}, Lpfg;->p(Ljava/lang/CharSequence;I)V

    .line 33
    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_1
    invoke-virtual {p0}, Lpea;->f()Lpfg;

    .line 37
    .line 38
    .line 39
    move-result-object p3

    .line 40
    invoke-interface {p3, v0, p2}, Lpfg;->r(Ljava/lang/CharSequence;I)V

    .line 41
    .line 42
    .line 43
    :goto_0
    iget-object p2, p0, Lpea;->m:Lpdq;

    .line 44
    .line 45
    invoke-virtual {p2}, Lpdq;->a()V

    .line 46
    .line 47
    .line 48
    move p2, v2

    .line 49
    :goto_1
    iget p3, p0, Lpea;->y:I

    .line 50
    .line 51
    if-ne p3, v1, :cond_3

    .line 52
    .line 53
    invoke-virtual {p0, v2}, Lpea;->Q(I)V

    .line 54
    .line 55
    .line 56
    goto :goto_2

    .line 57
    :cond_2
    move p2, v3

    .line 58
    :cond_3
    :goto_2
    invoke-virtual {p0}, Lpea;->n()Lqhw;

    .line 59
    .line 60
    .line 61
    move-result-object p3

    .line 62
    sget-object v0, Lpee;->f:Lpee;

    .line 63
    .line 64
    new-array v1, v2, [Ljava/lang/Object;

    .line 65
    .line 66
    aput-object p1, v1, v3

    .line 67
    .line 68
    invoke-interface {p3, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 69
    .line 70
    .line 71
    if-eqz p2, :cond_4

    .line 72
    .line 73
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 74
    .line 75
    new-instance p2, Lqey;

    .line 76
    .line 77
    const/4 p3, 0x0

    .line 78
    const v0, 0x7fffffff

    .line 79
    .line 80
    .line 81
    const/16 v1, -0x27e8

    .line 82
    .line 83
    invoke-direct {p2, v1, p3, p1, v0}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 84
    .line 85
    .line 86
    invoke-static {p2}, Lojj;->d(Lqey;)Lojj;

    .line 87
    .line 88
    .line 89
    move-result-object p1

    .line 90
    invoke-interface {p0, p1}, Lpeb;->ec(Lojj;)Z

    .line 91
    .line 92
    .line 93
    :cond_4
    return-void
.end method

.method public final w()V
    .locals 2

    .line 1
    iget-object v0, p0, Lpea;->s:Lpdy;

    .line 2
    .line 3
    sget-object v1, Lpdy;->b:Lpdy;

    .line 4
    .line 5
    if-ne v0, v1, :cond_1

    .line 6
    .line 7
    invoke-virtual {p0}, Lpea;->u()V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p0}, Lpea;->c()Lozy;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    instance-of v1, v0, Lnzf;

    .line 15
    .line 16
    if-eqz v1, :cond_0

    .line 17
    .line 18
    move-object v1, v0

    .line 19
    check-cast v1, Lnzf;

    .line 20
    .line 21
    invoke-virtual {p0, v1}, Lpea;->B(Lnzf;)V

    .line 22
    .line 23
    .line 24
    :cond_0
    invoke-interface {v0}, Lozy;->fN()V

    .line 25
    .line 26
    .line 27
    iget-object v0, p0, Lpea;->g:Lpeb;

    .line 28
    .line 29
    invoke-interface {v0}, Lpeb;->hideStatusIcon()V

    .line 30
    .line 31
    .line 32
    invoke-virtual {p0}, Lpea;->n()Lqhw;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    sget-object v1, Lqis;->c:Lqis;

    .line 37
    .line 38
    invoke-interface {v0, v1}, Lqhw;->j(Lqid;)V

    .line 39
    .line 40
    .line 41
    :cond_1
    sget-object v0, Lpdy;->a:Lpdy;

    .line 42
    .line 43
    iput-object v0, p0, Lpea;->s:Lpdy;

    .line 44
    .line 45
    iget-object v0, p0, Lpea;->m:Lpdq;

    .line 46
    .line 47
    const/4 v1, 0x0

    .line 48
    iput v1, v0, Lpdq;->b:I

    .line 49
    .line 50
    iput-boolean v1, v0, Lpdq;->c:Z

    .line 51
    .line 52
    iput-boolean v1, v0, Lpdq;->a:Z

    .line 53
    .line 54
    iput-boolean v1, p0, Lpea;->i:Z

    .line 55
    .line 56
    return-void
.end method

.method public final x()V
    .locals 8

    .line 1
    iget-object p0, p0, Lpea;->k:Lpep;

    .line 2
    .line 3
    invoke-virtual {p0}, Lpep;->p()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    sget-object v1, Lpdy;->a:Lpdy;

    .line 8
    .line 9
    iput-object v1, p0, Lpep;->h:Lpdy;

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    iput-object v1, p0, Lpep;->s:Lpni;

    .line 13
    .line 14
    iput-object v1, p0, Lpep;->t:Lpnl;

    .line 15
    .line 16
    iget-object v2, p0, Lpep;->p:Lpea;

    .line 17
    .line 18
    sget-object v3, Lqec;->a:Lqec;

    .line 19
    .line 20
    invoke-virtual {v2, v3}, Lpea;->z(Lqec;)V

    .line 21
    .line 22
    .line 23
    const/4 v3, 0x0

    .line 24
    invoke-virtual {v2, v3}, Lpea;->A(Z)V

    .line 25
    .line 26
    .line 27
    iget-object v2, p0, Lpep;->r:Lpey;

    .line 28
    .line 29
    iput-boolean v3, v2, Lpey;->e:Z

    .line 30
    .line 31
    iput-object v1, v2, Lpey;->d:Landroid/view/inputmethod/EditorInfo;

    .line 32
    .line 33
    iget-object v4, v2, Lpey;->b:Ljava/util/HashMap;

    .line 34
    .line 35
    invoke-virtual {v4}, Ljava/util/HashMap;->entrySet()Ljava/util/Set;

    .line 36
    .line 37
    .line 38
    move-result-object v4

    .line 39
    invoke-interface {v4}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 40
    .line 41
    .line 42
    move-result-object v4

    .line 43
    :goto_0
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 44
    .line 45
    .line 46
    move-result v5

    .line 47
    if-eqz v5, :cond_1

    .line 48
    .line 49
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v5

    .line 53
    check-cast v5, Ljava/util/Map$Entry;

    .line 54
    .line 55
    invoke-interface {v5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v6

    .line 59
    check-cast v6, Lqge;

    .line 60
    .line 61
    invoke-interface {v5}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    move-result-object v5

    .line 65
    check-cast v5, Lpex;

    .line 66
    .line 67
    iget-object v7, v5, Lpex;->b:Ljava/lang/Object;

    .line 68
    .line 69
    if-nez v7, :cond_0

    .line 70
    .line 71
    iget-object v5, v2, Lpey;->a:Lpeo;

    .line 72
    .line 73
    invoke-virtual {v5, v6, v2}, Lpeo;->f(Lqge;Lpdx;)V

    .line 74
    .line 75
    .line 76
    goto :goto_1

    .line 77
    :cond_0
    invoke-virtual {v2, v5}, Lpey;->c(Lpex;)V

    .line 78
    .line 79
    .line 80
    :goto_1
    goto :goto_0

    .line 81
    :cond_1
    if-eqz v0, :cond_2

    .line 82
    .line 83
    iget-object v0, p0, Lpep;->d:Lpnp;

    .line 84
    .line 85
    if-eqz v0, :cond_2

    .line 86
    .line 87
    invoke-interface {v0}, Lpnp;->f()V

    .line 88
    .line 89
    .line 90
    iget-object v0, p0, Lpep;->d:Lpnp;

    .line 91
    .line 92
    instance-of v0, v0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardAddEntryKeyboard;

    .line 93
    .line 94
    if-eqz v0, :cond_2

    .line 95
    .line 96
    iget-object v0, p0, Lpep;->m:Lpeb;

    .line 97
    .line 98
    invoke-interface {v0, v1}, Lpeb;->dY(Lpfs;)V

    .line 99
    .line 100
    .line 101
    :cond_2
    iget-object v0, p0, Lpep;->g:Lqgf;

    .line 102
    .line 103
    if-eqz v0, :cond_3

    .line 104
    .line 105
    iget-object v2, p0, Lpep;->c:Lpeo;

    .line 106
    .line 107
    iget-object v0, v0, Lqgf;->a:Lqge;

    .line 108
    .line 109
    invoke-virtual {v2, v0, p0}, Lpeo;->f(Lqge;Lpdx;)V

    .line 110
    .line 111
    .line 112
    sget-object v0, Lpep;->a:Lxhg;

    .line 113
    .line 114
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 115
    .line 116
    .line 117
    move-result-object v0

    .line 118
    check-cast v0, Lxhd;

    .line 119
    .line 120
    const/16 v2, 0x1fb

    .line 121
    .line 122
    const-string v4, "KeyboardWrapper.java"

    .line 123
    .line 124
    const-string v5, "com/google/android/libraries/inputmethod/inputbundle/KeyboardWrapper"

    .line 125
    .line 126
    const-string v6, "onDeactivate"

    .line 127
    .line 128
    invoke-interface {v0, v5, v6, v2, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 129
    .line 130
    .line 131
    move-result-object v0

    .line 132
    check-cast v0, Lxhd;

    .line 133
    .line 134
    iget-object v2, p0, Lpep;->g:Lqgf;

    .line 135
    .line 136
    const-string v4, "Cancel the target keyboard type while deactivating, %s"

    .line 137
    .line 138
    invoke-interface {v0, v4, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 139
    .line 140
    .line 141
    iput-object v1, p0, Lpep;->g:Lqgf;

    .line 142
    .line 143
    :cond_3
    iput-boolean v3, p0, Lpep;->l:Z

    .line 144
    .line 145
    const/4 v0, 0x1

    .line 146
    iput-boolean v0, p0, Lpep;->i:Z

    .line 147
    .line 148
    iget-object v0, p0, Lpep;->q:Lpdq;

    .line 149
    .line 150
    iget-object v0, v0, Lpdq;->e:Lpds;

    .line 151
    .line 152
    invoke-interface {v0, v1}, Lpds;->d(Lpnp;)V

    .line 153
    .line 154
    .line 155
    invoke-virtual {p0}, Lpep;->l()V

    .line 156
    .line 157
    .line 158
    iput-boolean v3, p0, Lpep;->u:Z

    .line 159
    .line 160
    return-void
.end method

.method public final y(Lojj;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lpea;->s:Lpdy;

    .line 2
    .line 3
    sget-object v1, Lpdy;->b:Lpdy;

    .line 4
    .line 5
    if-ne v0, v1, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lpea;->c()Lozy;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-interface {p0, p1}, Lozy;->b(Lojj;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method final z(Lqec;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lpea;->s:Lpdy;

    .line 2
    .line 3
    sget-object v1, Lpdy;->b:Lpdy;

    .line 4
    .line 5
    if-ne v0, v1, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lpea;->r:Lozy;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-interface {p0, p1}, Lozy;->fL(Lqec;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method
