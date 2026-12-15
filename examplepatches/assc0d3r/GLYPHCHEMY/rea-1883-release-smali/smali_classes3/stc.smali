.class public final Lstc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lsta;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Ljava/util/concurrent/Executor;

.field public final c:Lsuc;

.field public final d:Ltev;

.field public final e:Lstl;

.field public final f:Lylb;

.field private final g:Lstr;

.field private final h:Lya;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/fulfillment/FulfillmentHandlerImpl"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lstc;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Ljava/util/Locale;Letd;Ltev;Lsuu;Llhc;Lylb;Lsl;Lya;Ljava/util/concurrent/Executor;)V
    .locals 9

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p6, p0, Lstc;->f:Lylb;

    const-string p6, "orationContext"

    invoke-static {p2, p6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    move-object/from16 p6, p7

    iget-object p6, p6, Lsl;->a:Ljava/lang/Object;

    check-cast p6, Llhc;

    iget-object p6, p6, Llhc;->a:Ljava/lang/Object;

    check-cast p6, Lvet;

    iget-object v0, p6, Lvet;->d:Ljava/lang/Object;

    .line 2
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    move-result-object v0

    move-object v3, v0

    check-cast v3, Ltea;

    iget-object v0, p6, Lvet;->c:Ljava/lang/Object;

    check-cast v0, Ltcb;

    .line 3
    invoke-virtual {v0}, Ltcb;->a()Ltca;

    move-result-object v4

    iget-object v0, p6, Lvet;->a:Ljava/lang/Object;

    .line 4
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    move-result-object v0

    move-object v5, v0

    check-cast v5, Lstw;

    .line 5
    new-instance v6, Lsza;

    invoke-direct {v6}, Ljava/lang/Object;-><init>()V

    iget-object v0, p6, Lvet;->e:Ljava/lang/Object;

    .line 6
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    move-result-object v0

    move-object v7, v0

    check-cast v7, Ltfc;

    iget-object p6, p6, Lvet;->b:Ljava/lang/Object;

    check-cast p6, Luch;

    .line 7
    invoke-virtual {p6}, Luch;->a()Landroid/content/Context;

    .line 8
    invoke-static {}, Lnqj;->c()Lycf;

    move-result-object v8

    .line 9
    new-instance v0, Lstu;

    move-object v1, p1

    move-object v2, p2

    invoke-direct/range {v0 .. v8}, Lstu;-><init>(Ljava/util/Locale;Letd;Ltea;Ltby;Lstw;Lsza;Ltfc;Ljava/util/concurrent/Executor;)V

    iput-object v0, p0, Lstc;->g:Lstr;

    move-object/from16 p6, p9

    iput-object p6, p0, Lstc;->b:Ljava/util/concurrent/Executor;

    iget-object p2, p2, Letd;->c:Lesx;

    if-nez p2, :cond_0

    .line 10
    sget-object p2, Lesx;->a:Lesx;

    :cond_0
    const-string p6, "keyboardConfig"

    .line 11
    invoke-static {p2, p6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    iget-object p6, p4, Lsuu;->b:Ltfc;

    .line 12
    invoke-virtual {p6, p1, p2}, Ltfc;->d(Ljava/util/Locale;Lesx;)Z

    move-result p2

    if-eqz p2, :cond_9

    sget-object p2, Lsuu;->a:Lxhg;

    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    move-result-object p2

    const/16 p6, 0x1b

    const-string v0, "HardcodedNluFulfillmentHandlerFactory.kt"

    .line 13
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/fulfillment/nlu/hardcoded/HardcodedNluFulfillmentHandlerFactory"

    const-string v3, "create"

    invoke-interface {p2, v2, v3, p6, v0}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object p2

    check-cast p2, Lxhd;

    const-string p6, "Enabling commands in all languages [SD]"

    invoke-interface {p2, p6}, Lxhd;->t(Ljava/lang/String;)V

    iget-object p2, p4, Lsuu;->c:Llhc;

    .line 14
    invoke-virtual {p2}, Llhc;->R()Ljava/util/Map;

    move-result-object p2

    if-eqz p2, :cond_6

    new-instance p6, Ljava/util/LinkedHashMap;

    .line 15
    invoke-direct {p6}, Ljava/util/LinkedHashMap;-><init>()V

    check-cast p2, Lxei;

    .line 16
    invoke-virtual {p2}, Lxei;->js()Lxaf;

    move-result-object p2

    check-cast p2, Lxef;

    .line 17
    invoke-virtual {p2}, Lxef;->k()Lxfo;

    move-result-object p2

    .line 18
    :goto_0
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    move-result v0

    if-eqz v0, :cond_2

    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/util/Map$Entry;

    .line 19
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lkxh;

    sget-object v3, Lkxh;->b:Lkxh;

    if-ne v2, v3, :cond_1

    .line 20
    invoke-interface {v0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v2

    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    move-result-object v0

    invoke-virtual {p6, v2, v0}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    :cond_1
    goto :goto_0

    .line 21
    :cond_2
    invoke-interface {p6}, Ljava/util/Map;->keySet()Ljava/util/Set;

    move-result-object p2

    if-eqz p2, :cond_6

    new-instance p6, Ljava/util/HashSet;

    .line 22
    invoke-direct {p6}, Ljava/util/HashSet;-><init>()V

    new-instance v0, Ljava/util/ArrayList;

    .line 23
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 24
    invoke-interface {p2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object p2

    :goto_1
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    move-result v2

    if-eqz v2, :cond_4

    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v2

    .line 25
    move-object v3, v2

    check-cast v3, Ljava/util/Locale;

    .line 26
    invoke-virtual {v3}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;

    move-result-object v3

    .line 27
    invoke-virtual {p6, v3}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_3

    .line 28
    invoke-virtual {v0, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    :cond_3
    goto :goto_1

    :cond_4
    new-instance p2, Ljava/util/ArrayList;

    .line 29
    invoke-direct {p2}, Ljava/util/ArrayList;-><init>()V

    .line 30
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object p6

    :goto_2
    invoke-interface {p6}, Ljava/util/Iterator;->hasNext()Z

    move-result v0

    if-eqz v0, :cond_7

    invoke-interface {p6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v0

    move-object v2, v0

    check-cast v2, Ljava/util/Locale;

    .line 31
    invoke-virtual {v2}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;

    move-result-object v2

    invoke-virtual {p1}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;

    move-result-object v3

    invoke-static {v2, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :cond_5

    .line 32
    invoke-interface {p2, v0}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    :cond_5
    goto :goto_2

    .line 33
    :cond_6
    sget-object p2, Lacuo;->a:Lacuo;

    .line 34
    :cond_7
    invoke-virtual {p4, p1}, Lsuu;->a(Ljava/util/Locale;)Lsuc;

    move-result-object p1

    new-instance p6, Ljava/util/ArrayList;

    const/16 v0, 0xa

    .line 35
    invoke-static {p2, v0}, Lzws;->aw(Ljava/lang/Iterable;I)I

    move-result v0

    invoke-direct {p6, v0}, Ljava/util/ArrayList;-><init>(I)V

    .line 36
    invoke-interface {p2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object p2

    :goto_3
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    move-result v0

    if-eqz v0, :cond_8

    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v0

    .line 37
    check-cast v0, Ljava/util/Locale;

    .line 38
    invoke-virtual {p4, v0}, Lsuu;->a(Ljava/util/Locale;)Lsuc;

    move-result-object v0

    .line 39
    invoke-interface {p6, v0}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    goto :goto_3

    :cond_8
    iget-object p2, p4, Lsuu;->d:Llhc;

    iget-object p2, p2, Llhc;->a:Ljava/lang/Object;

    check-cast p2, Llhc;

    iget-object p2, p2, Llhc;->a:Ljava/lang/Object;

    .line 40
    invoke-interface {p2}, Labug;->get()Ljava/lang/Object;

    move-result-object p2

    check-cast p2, Ladci;

    new-instance p4, Lsup;

    .line 41
    invoke-direct {p4, p1, p6, p2}, Lsup;-><init>(Lsuc;Ljava/util/List;Ladci;)V

    goto :goto_4

    .line 42
    :cond_9
    invoke-virtual {p4, p1}, Lsuu;->a(Ljava/util/Locale;)Lsuc;

    move-result-object p4

    .line 43
    :goto_4
    iput-object p4, p0, Lstc;->c:Lsuc;

    .line 44
    invoke-static {p4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    new-instance p1, Lkmx;

    const/16 p2, 0x9

    invoke-direct {p1, p4, p2}, Lkmx;-><init>(Ljava/lang/Object;I)V

    iget-object p2, p5, Llhc;->a:Ljava/lang/Object;

    check-cast p2, Llhc;

    iget-object p2, p2, Llhc;->a:Ljava/lang/Object;

    .line 45
    invoke-interface {p2}, Labug;->get()Ljava/lang/Object;

    move-result-object p2

    check-cast p2, Ladci;

    .line 46
    new-instance p4, Lstl;

    invoke-direct {p4, p1, p2}, Lstl;-><init>(Lacxw;Ladci;)V

    iput-object p4, p0, Lstc;->e:Lstl;

    iput-object p3, p0, Lstc;->d:Ltev;

    move-object/from16 p1, p8

    iput-object p1, p0, Lstc;->h:Lya;

    return-void
.end method


# virtual methods
.method public final a(Laavs;Lssy;)Lycb;
    .locals 9

    .line 1
    invoke-static {p1}, Ltjk;->b(Laavs;)Lj$/util/Optional;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Lj$/util/Optional;->isEmpty()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const/4 v2, 0x4

    .line 10
    if-nez v1, :cond_7

    .line 11
    .line 12
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    check-cast v1, Lkzs;

    .line 17
    .line 18
    iget v1, v1, Lkzs;->c:I

    .line 19
    .line 20
    invoke-static {v1}, Lkxr;->b(I)Lkxr;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    if-nez v1, :cond_0

    .line 25
    .line 26
    sget-object v1, Lkxr;->I:Lkxr;

    .line 27
    .line 28
    :cond_0
    sget-object v3, Lkxr;->G:Lkxr;

    .line 29
    .line 30
    if-ne v1, v3, :cond_7

    .line 31
    .line 32
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    check-cast v1, Lkzs;

    .line 37
    .line 38
    iget-object v1, v1, Lkzs;->d:Lkzq;

    .line 39
    .line 40
    if-nez v1, :cond_1

    .line 41
    .line 42
    sget-object v1, Lkzq;->a:Lkzq;

    .line 43
    .line 44
    :cond_1
    iget-object v3, v1, Lkzq;->c:Ljava/lang/String;

    .line 45
    .line 46
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    check-cast v1, Lkzs;

    .line 51
    .line 52
    iget-object v1, v1, Lkzs;->d:Lkzq;

    .line 53
    .line 54
    if-nez v1, :cond_2

    .line 55
    .line 56
    sget-object v1, Lkzq;->a:Lkzq;

    .line 57
    .line 58
    :cond_2
    iget-object v1, v1, Lkzq;->f:Lkzg;

    .line 59
    .line 60
    if-nez v1, :cond_3

    .line 61
    .line 62
    sget-object v1, Lkzg;->a:Lkzg;

    .line 63
    .line 64
    :cond_3
    iget-object v1, v1, Lkzg;->f:Lkzf;

    .line 65
    .line 66
    if-nez v1, :cond_4

    .line 67
    .line 68
    sget-object v1, Lkzf;->a:Lkzf;

    .line 69
    .line 70
    :cond_4
    iget-object v4, v1, Lkzf;->b:Ljava/lang/String;

    .line 71
    .line 72
    sget-object v1, Labhy;->j:Labhy;

    .line 73
    .line 74
    invoke-static {v3, v1}, Lswj;->e(Ljava/lang/String;Labhy;)Lwoh;

    .line 75
    .line 76
    .line 77
    move-result-object v1

    .line 78
    sget-object v5, Lxed;->a:Lwyx;

    .line 79
    .line 80
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object v6

    .line 84
    check-cast v6, Lkzs;

    .line 85
    .line 86
    iget-object v6, v6, Lkzs;->d:Lkzq;

    .line 87
    .line 88
    if-nez v6, :cond_5

    .line 89
    .line 90
    sget-object v6, Lkzq;->a:Lkzq;

    .line 91
    .line 92
    :cond_5
    const/4 v7, 0x1

    .line 93
    iget-boolean v8, v6, Lkzq;->e:Z

    .line 94
    .line 95
    const/4 v6, 0x2

    .line 96
    invoke-static/range {v3 .. v8}, Lstu;->b(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;IZZ)Lwoh;

    .line 97
    .line 98
    .line 99
    move-result-object v3

    .line 100
    invoke-static {v1, v3}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 101
    .line 102
    .line 103
    move-result-object v1

    .line 104
    sget-object v3, Lkzp;->a:Lkzp;

    .line 105
    .line 106
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 107
    .line 108
    .line 109
    move-result-object v3

    .line 110
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object v0

    .line 114
    check-cast v0, Lkzs;

    .line 115
    .line 116
    iget-object v0, v0, Lkzs;->d:Lkzq;

    .line 117
    .line 118
    if-nez v0, :cond_6

    .line 119
    .line 120
    sget-object v0, Lkzq;->a:Lkzq;

    .line 121
    .line 122
    :cond_6
    iget-boolean v0, v0, Lkzq;->e:Z

    .line 123
    .line 124
    invoke-virtual {v3}, Laawz;->O()V

    .line 125
    .line 126
    .line 127
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 128
    .line 129
    check-cast v4, Lkzp;

    .line 130
    .line 131
    iput-boolean v0, v4, Lkzp;->c:Z

    .line 132
    .line 133
    invoke-virtual {v3}, Laawz;->O()V

    .line 134
    .line 135
    .line 136
    iget-object v0, v3, Laawz;->b:Laaxe;

    .line 137
    .line 138
    check-cast v0, Lkzp;

    .line 139
    .line 140
    const/4 v4, 0x1

    .line 141
    iput-boolean v4, v0, Lkzp;->d:Z

    .line 142
    .line 143
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 144
    .line 145
    .line 146
    move-result-object v0

    .line 147
    check-cast v0, Lkzp;

    .line 148
    .line 149
    new-instance v3, Lstd;

    .line 150
    .line 151
    new-instance v4, Lssw;

    .line 152
    .line 153
    invoke-direct {v4, v0}, Lssw;-><init>(Lkzp;)V

    .line 154
    .line 155
    .line 156
    invoke-direct {v3, v2, v1, v4}, Lstd;-><init>(ILjava/util/List;Lssx;)V

    .line 157
    .line 158
    .line 159
    goto :goto_0

    .line 160
    :cond_7
    new-instance v3, Lstd;

    .line 161
    .line 162
    sget-object v0, Lxed;->a:Lwyx;

    .line 163
    .line 164
    sget-object v1, Lstu;->b:Lssw;

    .line 165
    .line 166
    invoke-direct {v3, v2, v0, v1}, Lstd;-><init>(ILjava/util/List;Lssx;)V

    .line 167
    .line 168
    .line 169
    :goto_0
    iget-object v0, v3, Lstd;->a:Ljava/util/List;

    .line 170
    .line 171
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 172
    .line 173
    .line 174
    move-result v0

    .line 175
    if-nez v0, :cond_8

    .line 176
    .line 177
    invoke-static {v3}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 178
    .line 179
    .line 180
    move-result-object p0

    .line 181
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 182
    .line 183
    .line 184
    move-result-object p0

    .line 185
    goto :goto_1

    .line 186
    :cond_8
    iget-object v0, p0, Lstc;->c:Lsuc;

    .line 187
    .line 188
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 189
    .line 190
    .line 191
    new-instance v1, Ljsh;

    .line 192
    .line 193
    const/16 v2, 0xe

    .line 194
    .line 195
    invoke-direct {v1, v0, v2}, Ljsh;-><init>(Ljava/lang/Object;I)V

    .line 196
    .line 197
    .line 198
    invoke-virtual {p0, p1, p2, v1}, Lstc;->c(Ljava/lang/Object;Lssy;Ljava/util/function/BiFunction;)Lycb;

    .line 199
    .line 200
    .line 201
    move-result-object p1

    .line 202
    new-instance p2, Lspc;

    .line 203
    .line 204
    const/4 v0, 0x5

    .line 205
    invoke-direct {p2, v0}, Lspc;-><init>(I)V

    .line 206
    .line 207
    .line 208
    iget-object p0, p0, Lstc;->b:Ljava/util/concurrent/Executor;

    .line 209
    .line 210
    invoke-static {p1, p2, p0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 211
    .line 212
    .line 213
    move-result-object p0

    .line 214
    :goto_1
    return-object p0
.end method

.method public final b(Ljava/lang/String;Lssy;Z)Lycb;
    .locals 7

    .line 1
    if-eqz p3, :cond_0

    .line 2
    .line 3
    new-instance v0, Lsqh;

    .line 4
    .line 5
    const/4 v4, 0x2

    .line 6
    const/4 v5, 0x0

    .line 7
    move-object v1, p0

    .line 8
    move-object v2, p1

    .line 9
    move-object v3, p2

    .line 10
    invoke-direct/range {v0 .. v5}, Lsqh;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 11
    .line 12
    .line 13
    iget-object p0, v1, Lstc;->b:Ljava/util/concurrent/Executor;

    .line 14
    .line 15
    invoke-static {v0, p0}, Lxku;->an(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    new-instance p2, Lrxx;

    .line 20
    .line 21
    const/4 v0, 0x7

    .line 22
    invoke-direct {p2, v1, v0}, Lrxx;-><init>(Lstc;I)V

    .line 23
    .line 24
    .line 25
    invoke-static {p1, p2, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    move-object v1, p0

    .line 30
    move-object v2, p1

    .line 31
    move-object v3, p2

    .line 32
    :goto_0
    iget-object p0, v1, Lstc;->g:Lstr;

    .line 33
    .line 34
    iget-object p1, v3, Lssy;->c:Ljava/util/List;

    .line 35
    .line 36
    move-object p2, p0

    .line 37
    check-cast p2, Lstu;

    .line 38
    .line 39
    iget-boolean v0, p2, Lstu;->h:Z

    .line 40
    .line 41
    if-eqz v0, :cond_1

    .line 42
    .line 43
    iget-object v0, p2, Lstu;->j:Lwmp;

    .line 44
    .line 45
    invoke-virtual {v0}, Lwmp;->a()Lycb;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 50
    .line 51
    .line 52
    move-result v0

    .line 53
    if-nez v0, :cond_1

    .line 54
    .line 55
    sget-object v0, Lstu;->c:[Ljava/lang/String;

    .line 56
    .line 57
    invoke-static {v0}, Lj$/util/DesugarArrays;->stream([Ljava/lang/Object;)Lj$/util/stream/Stream;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    sget-object v4, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 62
    .line 63
    invoke-virtual {v2, v4}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object v4

    .line 67
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    new-instance v5, Lref;

    .line 71
    .line 72
    const/16 v6, 0xa

    .line 73
    .line 74
    invoke-direct {v5, v4, v6}, Lref;-><init>(Ljava/lang/Object;I)V

    .line 75
    .line 76
    .line 77
    invoke-interface {v0, v5}, Lj$/util/stream/Stream;->noneMatch(Ljava/util/function/Predicate;)Z

    .line 78
    .line 79
    .line 80
    move-result v0

    .line 81
    if-eqz v0, :cond_1

    .line 82
    .line 83
    sget-object p0, Lstu;->a:Lxhg;

    .line 84
    .line 85
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    check-cast p0, Lxhd;

    .line 90
    .line 91
    const/4 p1, 0x1

    .line 92
    sget-object p2, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 93
    .line 94
    invoke-interface {p0, p1, p2}, Lxhd;->g(ILjava/util/concurrent/TimeUnit;)Lxhu;

    .line 95
    .line 96
    .line 97
    move-result-object p0

    .line 98
    check-cast p0, Lxhd;

    .line 99
    .line 100
    const/16 p1, 0x79

    .line 101
    .line 102
    const-string p2, "EmojiFulfillmentHandlerImpl.java"

    .line 103
    .line 104
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/fulfillment/emoji/impl/EmojiFulfillmentHandlerImpl"

    .line 105
    .line 106
    const-string v4, "fulfill"

    .line 107
    .line 108
    invoke-interface {p0, v0, v4, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 109
    .line 110
    .line 111
    move-result-object p0

    .line 112
    check-cast p0, Lxhd;

    .line 113
    .line 114
    const-string p1, "Emoji fulfiller not fully loaded yet. [SD]"

    .line 115
    .line 116
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 117
    .line 118
    .line 119
    new-instance p0, Lstd;

    .line 120
    .line 121
    sget-object p1, Lxed;->a:Lwyx;

    .line 122
    .line 123
    sget-object p2, Lstu;->b:Lssw;

    .line 124
    .line 125
    const/4 v0, 0x3

    .line 126
    invoke-direct {p0, v0, p1, p2}, Lstd;-><init>(ILjava/util/List;Lssx;)V

    .line 127
    .line 128
    .line 129
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    goto :goto_1

    .line 134
    :cond_1
    iget-object v0, p2, Lstu;->j:Lwmp;

    .line 135
    .line 136
    invoke-virtual {v0}, Lwmp;->a()Lycb;

    .line 137
    .line 138
    .line 139
    move-result-object v0

    .line 140
    invoke-static {v0}, Lorm;->i(Lycb;)Lorm;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    new-instance v4, Lstt;

    .line 145
    .line 146
    invoke-direct {v4, p2, v2, p1}, Lstt;-><init>(Lstu;Ljava/lang/String;Ljava/util/List;)V

    .line 147
    .line 148
    .line 149
    iget-object p1, p2, Lstu;->i:Ljava/util/concurrent/Executor;

    .line 150
    .line 151
    invoke-virtual {v0, v4, p1}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 152
    .line 153
    .line 154
    move-result-object p2

    .line 155
    new-instance v0, Lreg;

    .line 156
    .line 157
    const/16 v4, 0x13

    .line 158
    .line 159
    invoke-direct {v0, p0, v4}, Lreg;-><init>(Ljava/lang/Object;I)V

    .line 160
    .line 161
    .line 162
    const-class p0, Ljava/lang/Exception;

    .line 163
    .line 164
    invoke-virtual {p2, p0, v0, p1}, Lorm;->c(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 165
    .line 166
    .line 167
    move-result-object p0

    .line 168
    :goto_1
    invoke-static {p0}, Lybv;->v(Lycb;)Lybv;

    .line 169
    .line 170
    .line 171
    move-result-object p0

    .line 172
    new-instance v0, Livx;

    .line 173
    .line 174
    const/4 v5, 0x5

    .line 175
    move v4, p3

    .line 176
    invoke-direct/range {v0 .. v5}, Livx;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;ZI)V

    .line 177
    .line 178
    .line 179
    iget-object p1, v1, Lstc;->b:Ljava/util/concurrent/Executor;

    .line 180
    .line 181
    invoke-virtual {p0, v0, p1}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 182
    .line 183
    .line 184
    move-result-object p0

    .line 185
    return-object p0
.end method

.method public final c(Ljava/lang/Object;Lssy;Ljava/util/function/BiFunction;)Lycb;
    .locals 2

    .line 1
    new-instance v0, Lstb;

    .line 2
    .line 3
    invoke-direct {v0, p3, p1, p2}, Lstb;-><init>(Ljava/util/function/BiFunction;Ljava/lang/Object;Lssy;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lstc;->h:Lya;

    .line 7
    .line 8
    iget-object p1, p0, Lya;->a:Ljava/lang/Object;

    .line 9
    .line 10
    invoke-interface {p1}, Lmph;->a()J

    .line 11
    .line 12
    .line 13
    move-result-wide p1

    .line 14
    invoke-interface {v0}, Lacxh;->a()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object p3

    .line 18
    new-instance v0, Liaw;

    .line 19
    .line 20
    const/4 v1, 0x2

    .line 21
    invoke-direct {v0, p0, p1, p2, v1}, Liaw;-><init>(Lya;JI)V

    .line 22
    .line 23
    .line 24
    new-instance p0, Lszs;

    .line 25
    .line 26
    const/16 p1, 0x10

    .line 27
    .line 28
    invoke-direct {p0, v0, p1}, Lszs;-><init>(Ljava/lang/Object;I)V

    .line 29
    .line 30
    .line 31
    sget-object p1, Lyav;->a:Lyav;

    .line 32
    .line 33
    invoke-static {p3, p0, p1}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    new-instance p1, Ltkj;

    .line 38
    .line 39
    invoke-direct {p1, p3, p0}, Ltkj;-><init>(Lycb;Lycb;)V

    .line 40
    .line 41
    .line 42
    iget-object p0, p1, Ltkj;->a:Lycb;

    .line 43
    .line 44
    return-object p0
.end method
