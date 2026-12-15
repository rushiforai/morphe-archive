.class public final Liml;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lhgs;


# virtual methods
.method public final a(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Laawz;Ljava/util/List;Ljava/util/List;)V
    .locals 1

    .line 1
    const-string p0, "softKeyView"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string p0, "keyProtoBuilder"

    .line 7
    .line 8
    invoke-static {p2, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->isShown()Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-eqz p0, :cond_2

    .line 16
    .line 17
    sget-object p0, Lqdz;->a:Lqdz;

    .line 18
    .line 19
    invoke-virtual {p1, p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->f(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    if-eqz p0, :cond_2

    .line 24
    .line 25
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    iget-object p1, p1, Lqey;->d:Lqex;

    .line 30
    .line 31
    sget-object p4, Lqex;->b:Lqex;

    .line 32
    .line 33
    if-ne p1, p4, :cond_0

    .line 34
    .line 35
    const/4 p1, 0x0

    .line 36
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c(I)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    if-eqz p0, :cond_2

    .line 41
    .line 42
    invoke-virtual {p2}, Laawz;->O()V

    .line 43
    .line 44
    .line 45
    iget-object p4, p2, Laawz;->b:Laaxe;

    .line 46
    .line 47
    check-cast p4, Lzdh;

    .line 48
    .line 49
    sget-object v0, Lzdh;->a:Lzdh;

    .line 50
    .line 51
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    iget v0, p4, Lzdh;->b:I

    .line 55
    .line 56
    or-int/lit8 v0, v0, 0x8

    .line 57
    .line 58
    iput v0, p4, Lzdh;->b:I

    .line 59
    .line 60
    iput-object p0, p4, Lzdh;->f:Ljava/lang/String;

    .line 61
    .line 62
    invoke-virtual {p0, p1}, Ljava/lang/String;->codePointAt(I)I

    .line 63
    .line 64
    .line 65
    move-result p0

    .line 66
    invoke-virtual {p2}, Laawz;->O()V

    .line 67
    .line 68
    .line 69
    iget-object p1, p2, Laawz;->b:Laaxe;

    .line 70
    .line 71
    check-cast p1, Lzdh;

    .line 72
    .line 73
    iget p4, p1, Lzdh;->b:I

    .line 74
    .line 75
    or-int/lit8 p4, p4, 0x2

    .line 76
    .line 77
    iput p4, p1, Lzdh;->b:I

    .line 78
    .line 79
    iput p0, p1, Lzdh;->d:I

    .line 80
    .line 81
    goto :goto_0

    .line 82
    :cond_0
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    .line 83
    .line 84
    .line 85
    move-result-object p1

    .line 86
    iget p1, p1, Lqey;->c:I

    .line 87
    .line 88
    const/16 p4, -0x272b

    .line 89
    .line 90
    if-ne p1, p4, :cond_1

    .line 91
    .line 92
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    iget-object p0, p0, Lqey;->e:Ljava/lang/Object;

    .line 97
    .line 98
    const-string p1, "null cannot be cast to non-null type kotlin.String"

    .line 99
    .line 100
    invoke-static {p0, p1}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    check-cast p0, Ljava/lang/String;

    .line 104
    .line 105
    invoke-virtual {p2}, Laawz;->O()V

    .line 106
    .line 107
    .line 108
    iget-object p1, p2, Laawz;->b:Laaxe;

    .line 109
    .line 110
    check-cast p1, Lzdh;

    .line 111
    .line 112
    sget-object v0, Lzdh;->a:Lzdh;

    .line 113
    .line 114
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    iget v0, p1, Lzdh;->b:I

    .line 118
    .line 119
    or-int/lit8 v0, v0, 0x8

    .line 120
    .line 121
    iput v0, p1, Lzdh;->b:I

    .line 122
    .line 123
    iput-object p0, p1, Lzdh;->f:Ljava/lang/String;

    .line 124
    .line 125
    invoke-virtual {p2}, Laawz;->O()V

    .line 126
    .line 127
    .line 128
    iget-object p0, p2, Laawz;->b:Laaxe;

    .line 129
    .line 130
    check-cast p0, Lzdh;

    .line 131
    .line 132
    iget p1, p0, Lzdh;->b:I

    .line 133
    .line 134
    or-int/lit8 p1, p1, 0x2

    .line 135
    .line 136
    iput p1, p0, Lzdh;->b:I

    .line 137
    .line 138
    iput p4, p0, Lzdh;->d:I

    .line 139
    .line 140
    goto :goto_0

    .line 141
    :cond_1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    .line 142
    .line 143
    .line 144
    move-result-object p1

    .line 145
    iget p1, p1, Lqey;->c:I

    .line 146
    .line 147
    const/16 p4, -0x2712

    .line 148
    .line 149
    if-eq p1, p4, :cond_2

    .line 150
    .line 151
    invoke-virtual {p2}, Laawz;->O()V

    .line 152
    .line 153
    .line 154
    iget-object p1, p2, Laawz;->b:Laaxe;

    .line 155
    .line 156
    check-cast p1, Lzdh;

    .line 157
    .line 158
    sget-object p4, Lzdh;->a:Lzdh;

    .line 159
    .line 160
    iget p4, p1, Lzdh;->b:I

    .line 161
    .line 162
    and-int/lit8 p4, p4, -0x9

    .line 163
    .line 164
    iput p4, p1, Lzdh;->b:I

    .line 165
    .line 166
    sget-object p4, Lzdh;->a:Lzdh;

    .line 167
    .line 168
    iget-object p4, p4, Lzdh;->f:Ljava/lang/String;

    .line 169
    .line 170
    iput-object p4, p1, Lzdh;->f:Ljava/lang/String;

    .line 171
    .line 172
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    .line 173
    .line 174
    .line 175
    move-result-object p0

    .line 176
    iget p0, p0, Lqey;->c:I

    .line 177
    .line 178
    invoke-virtual {p2}, Laawz;->O()V

    .line 179
    .line 180
    .line 181
    iget-object p1, p2, Laawz;->b:Laaxe;

    .line 182
    .line 183
    check-cast p1, Lzdh;

    .line 184
    .line 185
    iget p4, p1, Lzdh;->b:I

    .line 186
    .line 187
    or-int/lit8 p4, p4, 0x2

    .line 188
    .line 189
    iput p4, p1, Lzdh;->b:I

    .line 190
    .line 191
    iput p0, p1, Lzdh;->d:I

    .line 192
    .line 193
    :goto_0
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 194
    .line 195
    .line 196
    move-result-object p0

    .line 197
    const-string p1, "build(...)"

    .line 198
    .line 199
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 200
    .line 201
    .line 202
    invoke-interface {p3, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 203
    .line 204
    .line 205
    :cond_2
    return-void
.end method
