.class public final Lqfx;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final g:Lqev;


# instance fields
.field public final a:Ljava/util/List;

.field public final b:Ljava/lang/String;

.field public final c:Lwze;

.field public final d:Lwze;

.field public final e:Z

.field public final f:Lysr;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lqev;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Lqev;-><init>([B)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lqfx;->g:Lqev;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;Lqge;Ljava/lang/String;Lysr;)V
    .locals 7

    .line 1
    const-string v0, "keyboardContext"

    .line 2
    .line 3
    if-nez p1, :cond_0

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
    const-string v1, "keyboardGroupDef"

    .line 11
    .line 12
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    :cond_1
    if-nez p3, :cond_2

    .line 16
    .line 17
    const-string v1, "type"

    .line 18
    .line 19
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    :cond_2
    invoke-virtual {p2, p3}, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->b(Lqge;)Ljava/util/List;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    invoke-static {}, Ltsh;->x()Ltsh;

    .line 27
    .line 28
    .line 29
    move-result-object p2

    .line 30
    iget p2, p2, Ltsh;->e:I

    .line 31
    .line 32
    if-nez p1, :cond_3

    .line 33
    .line 34
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    :cond_3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 38
    .line 39
    .line 40
    if-eqz v1, :cond_f

    .line 41
    .line 42
    iput-object v1, p0, Lqfx;->a:Ljava/util/List;

    .line 43
    .line 44
    new-instance v5, Lexv;

    .line 45
    .line 46
    const/16 p3, 0x8

    .line 47
    .line 48
    invoke-direct {v5, p3}, Lexv;-><init>(I)V

    .line 49
    .line 50
    .line 51
    const/4 v4, 0x0

    .line 52
    const/16 v6, 0x1e

    .line 53
    .line 54
    const-string v2, ","

    .line 55
    .line 56
    const/4 v3, 0x0

    .line 57
    invoke-static/range {v1 .. v6}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object p3

    .line 61
    iput-object p3, p0, Lqfx;->b:Ljava/lang/String;

    .line 62
    .line 63
    iput-object p5, p0, Lqfx;->f:Lysr;

    .line 64
    .line 65
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    invoke-virtual {v0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/res/Configuration;)Landroid/os/LocaleList;

    .line 74
    .line 75
    .line 76
    move-result-object v1

    .line 77
    invoke-static {v1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/os/LocaleList;)Z

    .line 78
    .line 79
    .line 80
    move-result v2

    .line 81
    const/4 v4, 0x1

    .line 82
    if-ne v4, v2, :cond_4

    .line 83
    .line 84
    move-object v1, v3

    .line 85
    :cond_4
    const/4 v2, 0x0

    .line 86
    if-eqz v1, :cond_5

    .line 87
    .line 88
    invoke-static {v1, v2}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/os/LocaleList;I)Ljava/util/Locale;

    .line 89
    .line 90
    .line 91
    move-result-object v1

    .line 92
    if-nez v1, :cond_6

    .line 93
    .line 94
    :cond_5
    iget-object v1, v0, Landroid/content/res/Configuration;->locale:Ljava/util/Locale;

    .line 95
    .line 96
    :cond_6
    if-eqz v1, :cond_7

    .line 97
    .line 98
    move v0, v4

    .line 99
    goto :goto_0

    .line 100
    :cond_7
    move v0, v2

    .line 101
    :goto_0
    iput-boolean v0, p0, Lqfx;->e:Z

    .line 102
    .line 103
    if-nez p1, :cond_8

    .line 104
    .line 105
    const-string p1, "context"

    .line 106
    .line 107
    invoke-static {p1}, Lacyo;->i(Ljava/lang/String;)V

    .line 108
    .line 109
    .line 110
    move-object p1, v3

    .line 111
    :cond_8
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 112
    .line 113
    .line 114
    move-result-object p1

    .line 115
    invoke-virtual {p1}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 116
    .line 117
    .line 118
    move-result-object p1

    .line 119
    new-instance v0, Lwza;

    .line 120
    .line 121
    const/4 v1, 0x4

    .line 122
    invoke-direct {v0, v1}, Lwza;-><init>(I)V

    .line 123
    .line 124
    .line 125
    const-string v5, "global_theme_key"

    .line 126
    .line 127
    invoke-virtual {v0, v5, p4}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 128
    .line 129
    .line 130
    invoke-static {p1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/res/Configuration;)Landroid/os/LocaleList;

    .line 131
    .line 132
    .line 133
    move-result-object p4

    .line 134
    invoke-static {p4}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/os/LocaleList;)Z

    .line 135
    .line 136
    .line 137
    move-result v5

    .line 138
    if-eq v4, v5, :cond_9

    .line 139
    .line 140
    move-object v3, p4

    .line 141
    :cond_9
    if-eqz v3, :cond_a

    .line 142
    .line 143
    invoke-static {v3, v2}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/os/LocaleList;I)Ljava/util/Locale;

    .line 144
    .line 145
    .line 146
    move-result-object p4

    .line 147
    if-nez p4, :cond_b

    .line 148
    .line 149
    :cond_a
    iget-object p4, p1, Landroid/content/res/Configuration;->locale:Ljava/util/Locale;

    .line 150
    .line 151
    :cond_b
    if-eqz p4, :cond_c

    .line 152
    .line 153
    invoke-virtual {p4}, Ljava/util/Locale;->toString()Ljava/lang/String;

    .line 154
    .line 155
    .line 156
    move-result-object p4

    .line 157
    if-nez p4, :cond_d

    .line 158
    .line 159
    :cond_c
    const-string p4, "null"

    .line 160
    .line 161
    :cond_d
    const-string v2, "global_locale"

    .line 162
    .line 163
    invoke-virtual {v0, v2, p4}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 164
    .line 165
    .line 166
    invoke-static {p2}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 167
    .line 168
    .line 169
    move-result-object p2

    .line 170
    const-string p4, "global_density_dpi"

    .line 171
    .line 172
    invoke-virtual {v0, p4, p2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 173
    .line 174
    .line 175
    iget p1, p1, Landroid/content/res/Configuration;->orientation:I

    .line 176
    .line 177
    invoke-static {p1}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 178
    .line 179
    .line 180
    move-result-object p1

    .line 181
    const-string p2, "global_orientation"

    .line 182
    .line 183
    invoke-virtual {v0, p2, p1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 184
    .line 185
    .line 186
    invoke-virtual {v0, v4}, Lwza;->f(Z)Lwze;

    .line 187
    .line 188
    .line 189
    move-result-object p1

    .line 190
    iput-object p1, p0, Lqfx;->c:Lwze;

    .line 191
    .line 192
    new-instance p2, Lwza;

    .line 193
    .line 194
    invoke-direct {p2, v1}, Lwza;-><init>(I)V

    .line 195
    .line 196
    .line 197
    const-string p4, "def_ids"

    .line 198
    .line 199
    invoke-virtual {p2, p4, p3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 200
    .line 201
    .line 202
    invoke-virtual {p2, p1}, Lwza;->j(Ljava/util/Map;)V

    .line 203
    .line 204
    .line 205
    if-eqz p5, :cond_e

    .line 206
    .line 207
    iget-object p1, p5, Lysr;->b:Ljava/lang/Object;

    .line 208
    .line 209
    invoke-virtual {p2, p1}, Lwza;->j(Ljava/util/Map;)V

    .line 210
    .line 211
    .line 212
    :cond_e
    invoke-virtual {p2, v4}, Lwza;->f(Z)Lwze;

    .line 213
    .line 214
    .line 215
    move-result-object p1

    .line 216
    iput-object p1, p0, Lqfx;->d:Lwze;

    .line 217
    .line 218
    return-void

    .line 219
    :cond_f
    new-instance p0, Lwsr;

    .line 220
    .line 221
    const-string p1, "No resources for keyboard defs."

    .line 222
    .line 223
    invoke-direct {p0, p1}, Lwsr;-><init>(Ljava/lang/String;)V

    .line 224
    .line 225
    .line 226
    throw p0
.end method


# virtual methods
.method public final a(Landroid/content/Context;)Ljava/lang/String;
    .locals 0

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string p1, "context"

    .line 4
    .line 5
    invoke-static {p1}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    const-string p1, "RequestKeyboardDefReady"

    .line 9
    .line 10
    invoke-virtual {p0, p1}, Lqfx;->c(Ljava/lang/String;)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    return-object p0
.end method

.method public final b(Landroid/content/Context;)Ljava/lang/String;
    .locals 0

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string p1, "context"

    .line 4
    .line 5
    invoke-static {p1}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    const-string p1, "RequestKeyboardDef"

    .line 9
    .line 10
    invoke-virtual {p0, p1}, Lqfx;->c(Ljava/lang/String;)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    return-object p0
.end method

.method public final c(Ljava/lang/String;)Ljava/lang/String;
    .locals 6

    .line 1
    new-instance v4, Lexv;

    .line 2
    .line 3
    const/4 v0, 0x7

    .line 4
    invoke-direct {v4, v0}, Lexv;-><init>(I)V

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Lqfx;->a:Ljava/util/List;

    .line 8
    .line 9
    const/4 v3, 0x0

    .line 10
    const/16 v5, 0x1e

    .line 11
    .line 12
    const-string v1, ","

    .line 13
    .line 14
    const/4 v2, 0x0

    .line 15
    invoke-static/range {v0 .. v5}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    new-instance v0, Ljava/lang/StringBuilder;

    .line 20
    .line 21
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 22
    .line 23
    .line 24
    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 25
    .line 26
    .line 27
    const/16 p1, 0x2d

    .line 28
    .line 29
    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 30
    .line 31
    .line 32
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 33
    .line 34
    .line 35
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    return-object p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 6

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lqfx;->a:Ljava/util/List;

    .line 7
    .line 8
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    if-eqz v2, :cond_3

    .line 17
    .line 18
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    check-cast v2, Lqga;

    .line 23
    .line 24
    instance-of v3, v2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardSource$Xml;

    .line 25
    .line 26
    const/4 v4, 0x0

    .line 27
    if-eqz v3, :cond_0

    .line 28
    .line 29
    check-cast v2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardSource$Xml;

    .line 30
    .line 31
    goto :goto_1

    .line 32
    :cond_0
    move-object v2, v4

    .line 33
    :goto_1
    if-eqz v2, :cond_1

    .line 34
    .line 35
    iget v2, v2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardSource$Xml;->a:I

    .line 36
    .line 37
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 38
    .line 39
    .line 40
    move-result-object v4

    .line 41
    :cond_1
    if-eqz v4, :cond_2

    .line 42
    .line 43
    invoke-interface {v0, v4}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 44
    .line 45
    .line 46
    :cond_2
    goto :goto_0

    .line 47
    :cond_3
    invoke-static {v0}, Lzws;->bn(Ljava/util/Collection;)[I

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    new-instance v2, Lwrj;

    .line 56
    .line 57
    invoke-virtual {v1}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object v1

    .line 61
    invoke-direct {v2, v1}, Lwrj;-><init>(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    array-length v1, v0

    .line 65
    invoke-static {v0, v1}, Ljava/util/Arrays;->copyOf([II)[I

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    sget-object v1, Lslj;->a:Ljava/util/Map;

    .line 70
    .line 71
    if-nez v0, :cond_4

    .line 72
    .line 73
    const-string v0, "null"

    .line 74
    .line 75
    goto :goto_3

    .line 76
    :cond_4
    new-instance v1, Ljava/util/ArrayList;

    .line 77
    .line 78
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 79
    .line 80
    .line 81
    const/4 v3, 0x0

    .line 82
    :goto_2
    array-length v4, v0

    .line 83
    if-ge v3, v4, :cond_5

    .line 84
    .line 85
    aget v4, v0, v3

    .line 86
    .line 87
    invoke-static {v4}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 88
    .line 89
    .line 90
    move-result-object v4

    .line 91
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 92
    .line 93
    .line 94
    move-result-object v4

    .line 95
    const-string v5, "#0x"

    .line 96
    .line 97
    invoke-virtual {v5, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 98
    .line 99
    .line 100
    move-result-object v4

    .line 101
    invoke-interface {v1, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 102
    .line 103
    .line 104
    add-int/lit8 v3, v3, 0x1

    .line 105
    .line 106
    goto :goto_2

    .line 107
    :cond_5
    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    :goto_3
    const-string v1, "defIds"

    .line 112
    .line 113
    invoke-virtual {v2, v1, v0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 114
    .line 115
    .line 116
    iget-object p0, p0, Lqfx;->b:Ljava/lang/String;

    .line 117
    .line 118
    const-string v0, "defIdsCacheKey"

    .line 119
    .line 120
    invoke-virtual {v2, v0, p0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 121
    .line 122
    .line 123
    invoke-virtual {v2}, Lwrj;->toString()Ljava/lang/String;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    return-object p0
.end method
