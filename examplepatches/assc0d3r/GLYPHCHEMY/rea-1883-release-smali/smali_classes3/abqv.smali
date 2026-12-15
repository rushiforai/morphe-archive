.class public final Labqv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labqy;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Labqv;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/reflect/Type;Ljava/util/Set;Labrt;)Labqz;
    .locals 4

    .line 1
    iget p0, p0, Labqv;->$cid:I

    .line 2
    .line 3
    const-string v0, "annotations"

    .line 4
    .line 5
    const-string v1, "type"

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    if-eqz p0, :cond_5

    .line 9
    .line 10
    const/4 v3, 0x1

    .line 11
    if-eq p0, v3, :cond_2

    .line 12
    .line 13
    invoke-static {p1, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    invoke-interface {p2}, Ljava/util/Collection;->isEmpty()Z

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    if-eqz p0, :cond_7

    .line 24
    .line 25
    invoke-static {p1}, Laajx;->a(Ljava/lang/reflect/Type;)Ljava/lang/Class;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    const-class p2, Ljava/util/Map;

    .line 30
    .line 31
    invoke-static {p0, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    if-eqz v0, :cond_7

    .line 36
    .line 37
    const-string v0, "context"

    .line 38
    .line 39
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    const-string v0, "contextRawType"

    .line 43
    .line 44
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    const-class v0, Ljava/util/Properties;

    .line 48
    .line 49
    const/4 v1, 0x2

    .line 50
    const/4 v2, 0x0

    .line 51
    if-ne p1, v0, :cond_0

    .line 52
    .line 53
    new-array p0, v1, [Ljava/lang/reflect/Type;

    .line 54
    .line 55
    const-class p1, Ljava/lang/String;

    .line 56
    .line 57
    aput-object p1, p0, v2

    .line 58
    .line 59
    aput-object p1, p0, v3

    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_0
    invoke-static {p1, p0, p2}, Laajw;->e(Ljava/lang/reflect/Type;Ljava/lang/Class;Ljava/lang/Class;)Ljava/lang/reflect/Type;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    instance-of p1, p0, Ljava/lang/reflect/ParameterizedType;

    .line 67
    .line 68
    if-eqz p1, :cond_1

    .line 69
    .line 70
    check-cast p0, Ljava/lang/reflect/ParameterizedType;

    .line 71
    .line 72
    invoke-interface {p0}, Ljava/lang/reflect/ParameterizedType;->getActualTypeArguments()[Ljava/lang/reflect/Type;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    const-string p1, "getActualTypeArguments(...)"

    .line 77
    .line 78
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    goto :goto_0

    .line 82
    :cond_1
    new-array p0, v1, [Ljava/lang/reflect/Type;

    .line 83
    .line 84
    const-class p1, Ljava/lang/Object;

    .line 85
    .line 86
    aput-object p1, p0, v2

    .line 87
    .line 88
    aput-object p1, p0, v3

    .line 89
    .line 90
    :goto_0
    new-instance p1, Labrq;

    .line 91
    .line 92
    aget-object p2, p0, v2

    .line 93
    .line 94
    aget-object p0, p0, v3

    .line 95
    .line 96
    invoke-direct {p1, p3, p2, p0}, Labrq;-><init>(Labrt;Ljava/lang/reflect/Type;Ljava/lang/reflect/Type;)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {p1}, Labqz;->d()Labqz;

    .line 100
    .line 101
    .line 102
    move-result-object v2

    .line 103
    return-object v2

    .line 104
    :cond_2
    invoke-static {p1, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 105
    .line 106
    .line 107
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 108
    .line 109
    .line 110
    invoke-static {p1, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 111
    .line 112
    .line 113
    if-eqz p1, :cond_4

    .line 114
    .line 115
    instance-of p0, p1, Ljava/lang/reflect/GenericArrayType;

    .line 116
    .line 117
    if-eqz p0, :cond_3

    .line 118
    .line 119
    check-cast p1, Ljava/lang/reflect/GenericArrayType;

    .line 120
    .line 121
    invoke-interface {p1}, Ljava/lang/reflect/GenericArrayType;->getGenericComponentType()Ljava/lang/reflect/Type;

    .line 122
    .line 123
    .line 124
    move-result-object p0

    .line 125
    goto :goto_1

    .line 126
    :cond_3
    instance-of p0, p1, Ljava/lang/Class;

    .line 127
    .line 128
    if-eqz p0, :cond_4

    .line 129
    .line 130
    check-cast p1, Ljava/lang/Class;

    .line 131
    .line 132
    invoke-virtual {p1}, Ljava/lang/Class;->getComponentType()Ljava/lang/Class;

    .line 133
    .line 134
    .line 135
    move-result-object p0

    .line 136
    goto :goto_1

    .line 137
    :cond_4
    move-object p0, v2

    .line 138
    :goto_1
    if-eqz p0, :cond_7

    .line 139
    .line 140
    invoke-interface {p2}, Ljava/util/Collection;->isEmpty()Z

    .line 141
    .line 142
    .line 143
    move-result p1

    .line 144
    if-eqz p1, :cond_7

    .line 145
    .line 146
    invoke-static {p0}, Laajx;->a(Ljava/lang/reflect/Type;)Ljava/lang/Class;

    .line 147
    .line 148
    .line 149
    move-result-object p1

    .line 150
    invoke-virtual {p3, p0}, Labrt;->b(Ljava/lang/reflect/Type;)Labqz;

    .line 151
    .line 152
    .line 153
    move-result-object p0

    .line 154
    new-instance p2, Labqj;

    .line 155
    .line 156
    invoke-direct {p2, p1, p0}, Labqj;-><init>(Ljava/lang/Class;Labqz;)V

    .line 157
    .line 158
    .line 159
    invoke-virtual {p2}, Labqz;->d()Labqz;

    .line 160
    .line 161
    .line 162
    move-result-object v2

    .line 163
    goto :goto_2

    .line 164
    :cond_5
    invoke-static {p1, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 165
    .line 166
    .line 167
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 168
    .line 169
    .line 170
    invoke-interface {p2}, Ljava/util/Collection;->isEmpty()Z

    .line 171
    .line 172
    .line 173
    move-result p0

    .line 174
    if-eqz p0, :cond_7

    .line 175
    .line 176
    invoke-static {p1}, Laajx;->a(Ljava/lang/reflect/Type;)Ljava/lang/Class;

    .line 177
    .line 178
    .line 179
    move-result-object p0

    .line 180
    const-class p2, Ljava/util/List;

    .line 181
    .line 182
    invoke-static {p0, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 183
    .line 184
    .line 185
    move-result p2

    .line 186
    const-class v0, Ljava/util/Collection;

    .line 187
    .line 188
    if-nez p2, :cond_6

    .line 189
    .line 190
    invoke-static {p0, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 191
    .line 192
    .line 193
    move-result p2

    .line 194
    if-nez p2, :cond_6

    .line 195
    .line 196
    const-class p2, Ljava/util/Set;

    .line 197
    .line 198
    invoke-static {p0, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 199
    .line 200
    .line 201
    move-result p0

    .line 202
    if-eqz p0, :cond_7

    .line 203
    .line 204
    invoke-static {p1, v0}, Laajw;->d(Ljava/lang/reflect/Type;Ljava/lang/Class;)Ljava/lang/reflect/Type;

    .line 205
    .line 206
    .line 207
    move-result-object p0

    .line 208
    invoke-virtual {p3, p0}, Labrt;->b(Ljava/lang/reflect/Type;)Labqz;

    .line 209
    .line 210
    .line 211
    move-result-object p0

    .line 212
    new-instance p1, Labqu;

    .line 213
    .line 214
    invoke-direct {p1, p0}, Labqw;-><init>(Labqz;)V

    .line 215
    .line 216
    .line 217
    invoke-virtual {p1}, Labqz;->d()Labqz;

    .line 218
    .line 219
    .line 220
    move-result-object v2

    .line 221
    goto :goto_2

    .line 222
    :cond_6
    invoke-static {p1, v0}, Laajw;->d(Ljava/lang/reflect/Type;Ljava/lang/Class;)Ljava/lang/reflect/Type;

    .line 223
    .line 224
    .line 225
    move-result-object p0

    .line 226
    invoke-virtual {p3, p0}, Labrt;->b(Ljava/lang/reflect/Type;)Labqz;

    .line 227
    .line 228
    .line 229
    move-result-object p0

    .line 230
    new-instance p1, Labqt;

    .line 231
    .line 232
    invoke-direct {p1, p0}, Labqw;-><init>(Labqz;)V

    .line 233
    .line 234
    .line 235
    invoke-virtual {p1}, Labqz;->d()Labqz;

    .line 236
    .line 237
    .line 238
    move-result-object v2

    .line 239
    :cond_7
    :goto_2
    return-object v2
.end method
