.class public final Ljbk;
.super Ljbp;
.source "PG"

# interfaces
.implements Lqkl;


# static fields
.field public static final a:Lkii;

.field private static final b:Lxhg;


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
    sput-object v0, Ljbk;->a:Lkii;

    .line 7
    .line 8
    const-string v0, "com/google/android/apps/inputmethod/libs/search/customsticker/CustomStickerKeyboardProviderModuleProvider"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Ljbk;->b:Lxhg;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final getModuleDef(Landroid/content/Context;)Lqkv;
    .locals 9

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string p0, "applicationContext"

    .line 4
    .line 5
    invoke-static {p0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    sget-object p0, Ljbk;->b:Lxhg;

    .line 9
    .line 10
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    const/16 v0, 0x1f

    .line 15
    .line 16
    const-string v1, "CustomStickerKeyboardProviderModuleProvider.kt"

    .line 17
    .line 18
    const-string v2, "com/google/android/apps/inputmethod/libs/search/customsticker/CustomStickerKeyboardProviderModuleProvider"

    .line 19
    .line 20
    const-string v3, "getModuleDef"

    .line 21
    .line 22
    invoke-interface {p0, v2, v3, v0, v1}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    check-cast p0, Lxhd;

    .line 27
    .line 28
    invoke-interface {p0}, Lxhd;->r()V

    .line 29
    .line 30
    .line 31
    const-class p0, Ljcx;

    .line 32
    .line 33
    const-class v0, Ljbj;

    .line 34
    .line 35
    sget-object v1, Lqku;->a:Lqku;

    .line 36
    .line 37
    new-instance v2, Lqkt;

    .line 38
    .line 39
    const/16 v3, 0x22

    .line 40
    .line 41
    invoke-direct {v2, v3, p0, v0, v1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 42
    .line 43
    .line 44
    sget-object p0, Lqkq;->a:Lxhg;

    .line 45
    .line 46
    new-instance p0, Lqkn;

    .line 47
    .line 48
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 49
    .line 50
    .line 51
    const/4 v0, 0x5

    .line 52
    new-array v0, v0, [Lqpc;

    .line 53
    .line 54
    const/4 v1, 0x0

    .line 55
    sget-object v3, Lpmd;->b:Lqpc;

    .line 56
    .line 57
    aput-object v3, v0, v1

    .line 58
    .line 59
    const/4 v1, 0x1

    .line 60
    sget-object v3, Lrjp;->a:Lrjp;

    .line 61
    .line 62
    aput-object v3, v0, v1

    .line 63
    .line 64
    const/4 v1, 0x2

    .line 65
    sget-object v3, Lpiy;->a:Lpiy;

    .line 66
    .line 67
    aput-object v3, v0, v1

    .line 68
    .line 69
    const/4 v1, 0x3

    .line 70
    sget-object v3, Lrjb;->a:Lqpc;

    .line 71
    .line 72
    aput-object v3, v0, v1

    .line 73
    .line 74
    const/4 v1, 0x4

    .line 75
    sget-object v3, Lnbr;->d:Lqpc;

    .line 76
    .line 77
    aput-object v3, v0, v1

    .line 78
    .line 79
    invoke-virtual {p0, v0}, Lqkn;->h([Lqpc;)V

    .line 80
    .line 81
    .line 82
    sget-object v0, Lojp;->b:Lomh;

    .line 83
    .line 84
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    const-string v1, "getValue(...)"

    .line 89
    .line 90
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 91
    .line 92
    .line 93
    check-cast v0, Ljava/lang/Number;

    .line 94
    .line 95
    invoke-virtual {v0}, Ljava/lang/Number;->longValue()J

    .line 96
    .line 97
    .line 98
    move-result-wide v0

    .line 99
    iput-wide v0, p0, Lqkn;->f:J

    .line 100
    .line 101
    new-instance v0, Lidn;

    .line 102
    .line 103
    const/16 v1, 0xf

    .line 104
    .line 105
    invoke-direct {v0, v1}, Lidn;-><init>(I)V

    .line 106
    .line 107
    .line 108
    iput-object v0, p0, Lqkn;->m:Ljava/util/function/Predicate;

    .line 109
    .line 110
    sget-object v0, Lojp;->c:Lomh;

    .line 111
    .line 112
    invoke-virtual {p0, v0}, Lqkn;->k(Lomh;)V

    .line 113
    .line 114
    .line 115
    sget-object v0, Ljbs;->a:Ljbs;

    .line 116
    .line 117
    sget-object v0, Ljbs;->b:Lomh;

    .line 118
    .line 119
    invoke-virtual {p0, v0}, Lqkn;->k(Lomh;)V

    .line 120
    .line 121
    .line 122
    new-instance v3, Lqkp;

    .line 123
    .line 124
    sget-object v4, Ljbs;->c:Lomh;

    .line 125
    .line 126
    const/4 v7, 0x0

    .line 127
    const/4 v8, 0x0

    .line 128
    const/4 v5, 0x0

    .line 129
    const/4 v6, 0x0

    .line 130
    invoke-direct/range {v3 .. v8}, Lqkp;-><init>(Lomh;[Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 131
    .line 132
    .line 133
    invoke-virtual {p0, v3}, Lqkn;->d(Lqkp;)V

    .line 134
    .line 135
    .line 136
    iput-object p0, v2, Lqkt;->f:Lqkn;

    .line 137
    .line 138
    sget-object p0, Ljbr;->a:Ljbr;

    .line 139
    .line 140
    sget-object p0, Ljbr;->b:Lqge;

    .line 141
    .line 142
    invoke-virtual {v2, p0}, Lqkt;->a(Lqge;)V

    .line 143
    .line 144
    .line 145
    const-string v0, "default_keyboard"

    .line 146
    .line 147
    invoke-virtual {v2, v0, p0}, Lqkt;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 148
    .line 149
    .line 150
    if-nez p1, :cond_1

    .line 151
    .line 152
    const-string p0, "context"

    .line 153
    .line 154
    invoke-static {p0}, Lacyo;->i(Ljava/lang/String;)V

    .line 155
    .line 156
    .line 157
    :cond_1
    const-class p0, Ljdl;

    .line 158
    .line 159
    invoke-static {p1, p0}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 160
    .line 161
    .line 162
    move-result-object p0

    .line 163
    check-cast p0, Ljdl;

    .line 164
    .line 165
    invoke-interface {p0}, Ljdl;->H()Ljdm;

    .line 166
    .line 167
    .line 168
    move-result-object p0

    .line 169
    const-string p1, "expression_corpus_selector_provider"

    .line 170
    .line 171
    invoke-virtual {v2, p1, p0}, Lqkt;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 172
    .line 173
    .line 174
    new-instance p0, Lqkv;

    .line 175
    .line 176
    invoke-direct {p0, v2}, Lqkv;-><init>(Lqkt;)V

    .line 177
    .line 178
    .line 179
    return-object p0
.end method
