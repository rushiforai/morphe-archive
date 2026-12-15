.class public final synthetic Lnis;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p4, p0, Lnis;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lnis;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lnis;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lnis;->c:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Lskw;Lpho;Ljava/lang/String;I)V
    .locals 0

    .line 13
    iput p4, p0, Lnis;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnis;->b:Ljava/lang/Object;

    iput-object p2, p0, Lnis;->a:Ljava/lang/Object;

    iput-object p3, p0, Lnis;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ltsp;Ljava/lang/String;Lluk;I)V
    .locals 0

    .line 14
    iput p4, p0, Lnis;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnis;->b:Ljava/lang/Object;

    iput-object p2, p0, Lnis;->c:Ljava/lang/Object;

    iput-object p3, p0, Lnis;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 8

    .line 1
    iget v0, p0, Lnis;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_a

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    const/4 v2, 0x0

    .line 7
    if-eq v0, v1, :cond_8

    .line 8
    .line 9
    const/4 v3, 0x2

    .line 10
    if-eq v0, v3, :cond_7

    .line 11
    .line 12
    const/4 v3, 0x3

    .line 13
    if-eq v0, v3, :cond_2

    .line 14
    .line 15
    const/4 v1, 0x4

    .line 16
    if-eq v0, v1, :cond_0

    .line 17
    .line 18
    check-cast p1, Lcwj;

    .line 19
    .line 20
    iget-object v0, p0, Lnis;->a:Ljava/lang/Object;

    .line 21
    .line 22
    iget-object v1, p0, Lnis;->c:Ljava/lang/Object;

    .line 23
    .line 24
    check-cast v1, Ljava/lang/String;

    .line 25
    .line 26
    check-cast v0, Lluk;

    .line 27
    .line 28
    invoke-virtual {p1, v1, v0}, Lcwj;->c(Ljava/lang/String;Lluk;)Lcwd;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    const-string v0, "Enqueue periodic work: name="

    .line 33
    .line 34
    invoke-virtual {v0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    iget-object p0, p0, Lnis;->b:Ljava/lang/Object;

    .line 39
    .line 40
    check-cast p0, Ltsp;

    .line 41
    .line 42
    invoke-virtual {p0, p1, v0}, Ltsp;->i(Lcwd;Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    return-object p1

    .line 46
    :cond_0
    check-cast p1, Ltio;

    .line 47
    .line 48
    iget-object v0, p0, Lnis;->b:Ljava/lang/Object;

    .line 49
    .line 50
    check-cast v0, Ljava/lang/String;

    .line 51
    .line 52
    invoke-static {p1, v0}, Ltip;->n(Ltio;Ljava/lang/String;)Lkzh;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    sget-object v1, Lkzh;->b:Lkzh;

    .line 57
    .line 58
    if-ne v0, v1, :cond_1

    .line 59
    .line 60
    iget-object v1, p0, Lnis;->a:Ljava/lang/Object;

    .line 61
    .line 62
    iget-object p0, p0, Lnis;->c:Ljava/lang/Object;

    .line 63
    .line 64
    check-cast v1, Ltip;

    .line 65
    .line 66
    invoke-virtual {v1, p1, p0}, Ltip;->l(Ltio;Ljava/util/Collection;)V

    .line 67
    .line 68
    .line 69
    :cond_1
    move-object p1, v0

    .line 70
    return-object p1

    .line 71
    :cond_2
    check-cast p1, Lwyx;

    .line 72
    .line 73
    sget-object v0, Lpiq;->a:Lxhg;

    .line 74
    .line 75
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 76
    .line 77
    .line 78
    move-result v0

    .line 79
    if-nez v0, :cond_9

    .line 80
    .line 81
    iget-object v0, p0, Lnis;->c:Ljava/lang/Object;

    .line 82
    .line 83
    iget-object v3, p0, Lnis;->a:Ljava/lang/Object;

    .line 84
    .line 85
    if-eqz v3, :cond_3

    .line 86
    .line 87
    iget-object p0, p0, Lnis;->b:Ljava/lang/Object;

    .line 88
    .line 89
    invoke-interface {v3}, Lpho;->i()Lskw;

    .line 90
    .line 91
    .line 92
    move-result-object v4

    .line 93
    check-cast p0, Lskw;

    .line 94
    .line 95
    invoke-virtual {p0}, Lskw;->t()Ljava/util/Locale;

    .line 96
    .line 97
    .line 98
    move-result-object p0

    .line 99
    invoke-static {p0}, Lk$$ExternalSyntheticApiModelOutline0;->m(Ljava/util/Locale;)[I

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    if-eqz p0, :cond_3

    .line 104
    .line 105
    invoke-virtual {v4}, Lskw;->t()Ljava/util/Locale;

    .line 106
    .line 107
    .line 108
    move-result-object v4

    .line 109
    invoke-static {v4}, Lk$$ExternalSyntheticApiModelOutline0;->m(Ljava/util/Locale;)[I

    .line 110
    .line 111
    .line 112
    move-result-object v4

    .line 113
    invoke-static {p0, v4}, Ljava/util/Arrays;->equals([I[I)Z

    .line 114
    .line 115
    .line 116
    move-result p0

    .line 117
    if-eqz p0, :cond_3

    .line 118
    .line 119
    invoke-interface {v3}, Lpho;->q()Ljava/lang/String;

    .line 120
    .line 121
    .line 122
    move-result-object p0

    .line 123
    goto :goto_0

    .line 124
    :cond_3
    move-object p0, v0

    .line 125
    :goto_0
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 126
    .line 127
    .line 128
    move-result v3

    .line 129
    const/4 v4, 0x0

    .line 130
    move v5, v4

    .line 131
    :goto_1
    if-ge v5, v3, :cond_6

    .line 132
    .line 133
    invoke-interface {p1, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 134
    .line 135
    .line 136
    move-result-object v6

    .line 137
    check-cast v6, Lpho;

    .line 138
    .line 139
    invoke-interface {v6}, Lpho;->q()Ljava/lang/String;

    .line 140
    .line 141
    .line 142
    move-result-object v7

    .line 143
    invoke-static {v7, p0}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 144
    .line 145
    .line 146
    move-result v7

    .line 147
    if-eqz v7, :cond_4

    .line 148
    .line 149
    move-object p1, v6

    .line 150
    goto :goto_2

    .line 151
    :cond_4
    invoke-interface {v6}, Lpho;->q()Ljava/lang/String;

    .line 152
    .line 153
    .line 154
    move-result-object v7

    .line 155
    invoke-static {v7, v0}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 156
    .line 157
    .line 158
    move-result v7

    .line 159
    if-ne v1, v7, :cond_5

    .line 160
    .line 161
    move-object v2, v6

    .line 162
    :cond_5
    add-int/lit8 v5, v5, 0x1

    .line 163
    .line 164
    goto :goto_1

    .line 165
    :cond_6
    if-nez v2, :cond_9

    .line 166
    .line 167
    invoke-virtual {p1, v4}, Lwyx;->get(I)Ljava/lang/Object;

    .line 168
    .line 169
    .line 170
    move-result-object p0

    .line 171
    move-object p1, p0

    .line 172
    check-cast p1, Lpho;

    .line 173
    .line 174
    goto :goto_2

    .line 175
    :cond_7
    check-cast p1, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 176
    .line 177
    if-eqz p1, :cond_9

    .line 178
    .line 179
    iget-object v0, p0, Lnis;->c:Ljava/lang/Object;

    .line 180
    .line 181
    iget-object v1, p0, Lnis;->b:Ljava/lang/Object;

    .line 182
    .line 183
    iget-object p0, p0, Lnis;->a:Ljava/lang/Object;

    .line 184
    .line 185
    check-cast p0, Lpiq;

    .line 186
    .line 187
    check-cast v1, Lskw;

    .line 188
    .line 189
    check-cast v0, Ltuy;

    .line 190
    .line 191
    invoke-virtual {p0, p1, v1, v0}, Lpiq;->D(Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lskw;Ltuy;)Lphx;

    .line 192
    .line 193
    .line 194
    move-result-object p1

    .line 195
    goto :goto_2

    .line 196
    :cond_8
    check-cast p1, Ljava/lang/Void;

    .line 197
    .line 198
    iget-object p1, p0, Lnis;->c:Ljava/lang/Object;

    .line 199
    .line 200
    iget-object p0, p0, Lnis;->a:Ljava/lang/Object;

    .line 201
    .line 202
    check-cast p0, Lgba;

    .line 203
    .line 204
    check-cast p1, Lzin;

    .line 205
    .line 206
    invoke-virtual {p0, p1}, Lgba;->c(Lzin;)Lycb;

    .line 207
    .line 208
    .line 209
    :cond_9
    move-object p1, v2

    .line 210
    goto :goto_2

    .line 211
    :cond_a
    if-eqz p1, :cond_b

    .line 212
    .line 213
    iget-object v0, p0, Lnis;->c:Ljava/lang/Object;

    .line 214
    .line 215
    iget-object v1, p0, Lnis;->b:Ljava/lang/Object;

    .line 216
    .line 217
    iget-object p0, p0, Lnis;->a:Ljava/lang/Object;

    .line 218
    .line 219
    check-cast p0, Lniu;

    .line 220
    .line 221
    check-cast v1, Ljava/lang/String;

    .line 222
    .line 223
    check-cast v0, Ljava/lang/String;

    .line 224
    .line 225
    invoke-virtual {p0, v1, v0, p1}, Lniu;->a(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;)V

    .line 226
    .line 227
    .line 228
    :cond_b
    :goto_2
    return-object p1
.end method
