.class public final Ladss;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/String;

.field public final b:Ljava/lang/String;

.field public final c:I

.field public final d:Ljava/util/List;

.field public final e:Ljava/lang/String;

.field private final f:Ljava/lang/String;

.field private final g:Ljava/lang/String;

.field private final h:Ljava/lang/String;


# direct methods
.method public constructor <init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ILjava/util/List;Ljava/lang/String;Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ladss;->a:Ljava/lang/String;

    .line 5
    .line 6
    iput-object p2, p0, Ladss;->f:Ljava/lang/String;

    .line 7
    .line 8
    iput-object p3, p0, Ladss;->g:Ljava/lang/String;

    .line 9
    .line 10
    iput-object p4, p0, Ladss;->b:Ljava/lang/String;

    .line 11
    .line 12
    iput p5, p0, Ladss;->c:I

    .line 13
    .line 14
    iput-object p6, p0, Ladss;->d:Ljava/util/List;

    .line 15
    .line 16
    iput-object p7, p0, Ladss;->h:Ljava/lang/String;

    .line 17
    .line 18
    iput-object p8, p0, Ladss;->e:Ljava/lang/String;

    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/String;
    .locals 3

    .line 1
    iget-object v0, p0, Ladss;->g:Ljava/lang/String;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/lang/CharSequence;->length()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    const-string p0, ""

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    iget-object v0, p0, Ladss;->e:Ljava/lang/String;

    .line 13
    .line 14
    iget-object p0, p0, Ladss;->a:Ljava/lang/String;

    .line 15
    .line 16
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    add-int/lit8 p0, p0, 0x3

    .line 21
    .line 22
    const/16 v1, 0x3a

    .line 23
    .line 24
    invoke-static {v0, v1, p0}, Lacyo;->as(Ljava/lang/CharSequence;CI)I

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    add-int/lit8 p0, p0, 0x1

    .line 29
    .line 30
    const/16 v1, 0x40

    .line 31
    .line 32
    const/4 v2, 0x0

    .line 33
    invoke-static {v0, v1, v2}, Lacyo;->as(Ljava/lang/CharSequence;CI)I

    .line 34
    .line 35
    .line 36
    move-result v1

    .line 37
    invoke-virtual {v0, p0, v1}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    const-string v0, "substring(...)"

    .line 42
    .line 43
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    :goto_0
    return-object p0
.end method

.method public final b()Ljava/lang/String;
    .locals 5

    .line 1
    iget-object v0, p0, Ladss;->a:Ljava/lang/String;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    add-int/lit8 v0, v0, 0x3

    .line 8
    .line 9
    iget-object p0, p0, Ladss;->e:Ljava/lang/String;

    .line 10
    .line 11
    const/16 v1, 0x2f

    .line 12
    .line 13
    invoke-static {p0, v1, v0}, Lacyo;->as(Ljava/lang/CharSequence;CI)I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    sget v1, Ladto;->a:I

    .line 18
    .line 19
    move v1, v0

    .line 20
    :goto_0
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    if-ge v1, v2, :cond_0

    .line 25
    .line 26
    invoke-virtual {p0, v1}, Ljava/lang/String;->charAt(I)C

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    const-string v3, "?#"

    .line 31
    .line 32
    const/4 v4, 0x0

    .line 33
    invoke-static {v3, v2, v4}, Lacyo;->as(Ljava/lang/CharSequence;CI)I

    .line 34
    .line 35
    .line 36
    move-result v2

    .line 37
    if-gez v2, :cond_1

    .line 38
    .line 39
    add-int/lit8 v1, v1, 0x1

    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    move v1, v2

    .line 43
    :cond_1
    invoke-virtual {p0, v0, v1}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    const-string v0, "substring(...)"

    .line 48
    .line 49
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    return-object p0
.end method

.method public final c()Ljava/lang/String;
    .locals 4

    .line 1
    iget-object v0, p0, Ladss;->d:Ljava/util/List;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_1

    .line 7
    :cond_0
    iget-object p0, p0, Ladss;->e:Ljava/lang/String;

    .line 8
    .line 9
    const/16 v0, 0x3f

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-static {p0, v0, v1}, Lacyo;->as(Ljava/lang/CharSequence;CI)I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    add-int/lit8 v0, v0, 0x1

    .line 17
    .line 18
    sget v1, Ladto;->a:I

    .line 19
    .line 20
    move v1, v0

    .line 21
    :goto_0
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    if-ge v1, v2, :cond_1

    .line 26
    .line 27
    invoke-virtual {p0, v1}, Ljava/lang/String;->charAt(I)C

    .line 28
    .line 29
    .line 30
    move-result v2

    .line 31
    const/16 v3, 0x23

    .line 32
    .line 33
    if-eq v2, v3, :cond_2

    .line 34
    .line 35
    add-int/lit8 v1, v1, 0x1

    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_1
    move v1, v2

    .line 39
    :cond_2
    invoke-virtual {p0, v0, v1}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    const-string v0, "substring(...)"

    .line 44
    .line 45
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    :goto_1
    return-object p0
.end method

.method public final d()Ljava/lang/String;
    .locals 5

    .line 1
    iget-object v0, p0, Ladss;->f:Ljava/lang/String;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/lang/CharSequence;->length()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    const-string p0, ""

    .line 10
    .line 11
    goto :goto_1

    .line 12
    :cond_0
    iget-object v0, p0, Ladss;->a:Ljava/lang/String;

    .line 13
    .line 14
    iget-object p0, p0, Ladss;->e:Ljava/lang/String;

    .line 15
    .line 16
    sget v1, Ladto;->a:I

    .line 17
    .line 18
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    add-int/lit8 v0, v0, 0x3

    .line 23
    .line 24
    move v1, v0

    .line 25
    :goto_0
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 26
    .line 27
    .line 28
    move-result v2

    .line 29
    if-ge v1, v2, :cond_1

    .line 30
    .line 31
    invoke-virtual {p0, v1}, Ljava/lang/String;->charAt(I)C

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    const-string v3, ":@"

    .line 36
    .line 37
    const/4 v4, 0x0

    .line 38
    invoke-static {v3, v2, v4}, Lacyo;->as(Ljava/lang/CharSequence;CI)I

    .line 39
    .line 40
    .line 41
    move-result v2

    .line 42
    if-gez v2, :cond_2

    .line 43
    .line 44
    add-int/lit8 v1, v1, 0x1

    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_1
    move v1, v2

    .line 48
    :cond_2
    invoke-virtual {p0, v0, v1}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    const-string v0, "substring(...)"

    .line 53
    .line 54
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    :goto_1
    return-object p0
.end method

.method public final e()Ljava/lang/String;
    .locals 9

    .line 1
    const-string v0, "/..."

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Ladss;->i(Ljava/lang/String;)Ladsr;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    invoke-static {}, Lacyo;->g()V

    .line 10
    .line 11
    .line 12
    :cond_0
    const/4 v7, 0x0

    .line 13
    const/16 v8, 0x7b

    .line 14
    .line 15
    const-string v0, ""

    .line 16
    .line 17
    const/4 v1, 0x0

    .line 18
    const/4 v2, 0x0

    .line 19
    const-string v3, " \"\':;<=>@[]^`{}|/\\?#"

    .line 20
    .line 21
    const/4 v4, 0x0

    .line 22
    const/4 v5, 0x0

    .line 23
    const/4 v6, 0x0

    .line 24
    invoke-static/range {v0 .. v8}, Ladym;->b(Ljava/lang/String;IILjava/lang/String;ZZZZI)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    iput-object v0, p0, Ladsr;->b:Ljava/lang/String;

    .line 29
    .line 30
    const-string v0, ""

    .line 31
    .line 32
    const-string v3, " \"\':;<=>@[]^`{}|/\\?#"

    .line 33
    .line 34
    invoke-static/range {v0 .. v8}, Ladym;->b(Ljava/lang/String;IILjava/lang/String;ZZZZI)Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    iput-object v0, p0, Ladsr;->c:Ljava/lang/String;

    .line 39
    .line 40
    invoke-virtual {p0}, Ladsr;->a()Ladss;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    iget-object p0, p0, Ladss;->e:Ljava/lang/String;

    .line 45
    .line 46
    return-object p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 1

    .line 1
    instance-of v0, p1, Ladss;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Ladss;

    .line 6
    .line 7
    iget-object p1, p1, Ladss;->e:Ljava/lang/String;

    .line 8
    .line 9
    iget-object p0, p0, Ladss;->e:Ljava/lang/String;

    .line 10
    .line 11
    invoke-static {p1, p0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    const/4 p0, 0x1

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x0

    .line 20
    :goto_0
    return p0
.end method

.method public final f()Ljava/net/URI;
    .locals 15

    .line 1
    new-instance v0, Ladsr;

    .line 2
    .line 3
    invoke-direct {v0}, Ladsr;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Ladss;->a:Ljava/lang/String;

    .line 7
    .line 8
    iput-object v1, v0, Ladsr;->a:Ljava/lang/String;

    .line 9
    .line 10
    invoke-virtual {p0}, Ladss;->d()Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    const-string v3, "<set-?>"

    .line 15
    .line 16
    if-nez v2, :cond_0

    .line 17
    .line 18
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    :cond_0
    iput-object v2, v0, Ladsr;->b:Ljava/lang/String;

    .line 22
    .line 23
    invoke-virtual {p0}, Ladss;->a()Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    if-nez v2, :cond_1

    .line 28
    .line 29
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    :cond_1
    iput-object v2, v0, Ladsr;->c:Ljava/lang/String;

    .line 33
    .line 34
    iget-object v2, p0, Ladss;->b:Ljava/lang/String;

    .line 35
    .line 36
    iput-object v2, v0, Ladsr;->d:Ljava/lang/String;

    .line 37
    .line 38
    iget v2, p0, Ladss;->c:I

    .line 39
    .line 40
    invoke-static {v1}, Laeib;->g(Ljava/lang/String;)I

    .line 41
    .line 42
    .line 43
    move-result v1

    .line 44
    if-ne v2, v1, :cond_2

    .line 45
    .line 46
    const/4 v2, -0x1

    .line 47
    :cond_2
    iput v2, v0, Ladsr;->e:I

    .line 48
    .line 49
    iget-object v1, v0, Ladsr;->f:Ljava/util/List;

    .line 50
    .line 51
    invoke-interface {v1}, Ljava/util/List;->clear()V

    .line 52
    .line 53
    .line 54
    invoke-virtual {p0}, Ladss;->h()Ljava/util/List;

    .line 55
    .line 56
    .line 57
    move-result-object v2

    .line 58
    invoke-interface {v1, v2}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 59
    .line 60
    .line 61
    invoke-virtual {p0}, Ladss;->c()Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v2

    .line 65
    invoke-virtual {v0, v2}, Ladsr;->b(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    iget-object v2, p0, Ladss;->h:Ljava/lang/String;

    .line 69
    .line 70
    const/4 v3, 0x0

    .line 71
    const/4 v4, 0x0

    .line 72
    if-nez v2, :cond_3

    .line 73
    .line 74
    move-object p0, v4

    .line 75
    goto :goto_0

    .line 76
    :cond_3
    iget-object p0, p0, Ladss;->e:Ljava/lang/String;

    .line 77
    .line 78
    const/16 v2, 0x23

    .line 79
    .line 80
    invoke-static {p0, v2, v3}, Lacyo;->as(Ljava/lang/CharSequence;CI)I

    .line 81
    .line 82
    .line 83
    move-result v2

    .line 84
    add-int/lit8 v2, v2, 0x1

    .line 85
    .line 86
    invoke-virtual {p0, v2}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    const-string v2, "substring(...)"

    .line 91
    .line 92
    invoke-static {p0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 93
    .line 94
    .line 95
    :goto_0
    iput-object p0, v0, Ladsr;->h:Ljava/lang/String;

    .line 96
    .line 97
    iget-object p0, v0, Ladsr;->d:Ljava/lang/String;

    .line 98
    .line 99
    const-string v2, ""

    .line 100
    .line 101
    if-eqz p0, :cond_4

    .line 102
    .line 103
    new-instance v5, Laday;

    .line 104
    .line 105
    const-string v6, "[\"<>^`{|}]"

    .line 106
    .line 107
    invoke-direct {v5, v6}, Laday;-><init>(Ljava/lang/String;)V

    .line 108
    .line 109
    .line 110
    invoke-virtual {v5, p0, v2}, Laday;->a(Ljava/lang/CharSequence;Ljava/lang/String;)Ljava/lang/String;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    goto :goto_1

    .line 115
    :cond_4
    move-object p0, v4

    .line 116
    :goto_1
    iput-object p0, v0, Ladsr;->d:Ljava/lang/String;

    .line 117
    .line 118
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 119
    .line 120
    .line 121
    move-result p0

    .line 122
    move v5, v3

    .line 123
    :goto_2
    if-ge v5, p0, :cond_5

    .line 124
    .line 125
    invoke-interface {v1, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 126
    .line 127
    .line 128
    move-result-object v6

    .line 129
    check-cast v6, Ljava/lang/String;

    .line 130
    .line 131
    const/4 v13, 0x0

    .line 132
    const/16 v14, 0x63

    .line 133
    .line 134
    const/4 v7, 0x0

    .line 135
    const/4 v8, 0x0

    .line 136
    const-string v9, "[]"

    .line 137
    .line 138
    const/4 v10, 0x1

    .line 139
    const/4 v11, 0x1

    .line 140
    const/4 v12, 0x0

    .line 141
    invoke-static/range {v6 .. v14}, Ladym;->b(Ljava/lang/String;IILjava/lang/String;ZZZZI)Ljava/lang/String;

    .line 142
    .line 143
    .line 144
    move-result-object v6

    .line 145
    invoke-interface {v1, v5, v6}, Ljava/util/List;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 146
    .line 147
    .line 148
    add-int/lit8 v5, v5, 0x1

    .line 149
    .line 150
    goto :goto_2

    .line 151
    :cond_5
    iget-object p0, v0, Ladsr;->g:Ljava/util/List;

    .line 152
    .line 153
    if-eqz p0, :cond_7

    .line 154
    .line 155
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 156
    .line 157
    .line 158
    move-result v1

    .line 159
    :goto_3
    if-ge v3, v1, :cond_7

    .line 160
    .line 161
    invoke-interface {p0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 162
    .line 163
    .line 164
    move-result-object v5

    .line 165
    check-cast v5, Ljava/lang/String;

    .line 166
    .line 167
    if-eqz v5, :cond_6

    .line 168
    .line 169
    const/4 v12, 0x0

    .line 170
    const/16 v13, 0x43

    .line 171
    .line 172
    const/4 v6, 0x0

    .line 173
    const/4 v7, 0x0

    .line 174
    const-string v8, "\\^`{|}"

    .line 175
    .line 176
    const/4 v9, 0x1

    .line 177
    const/4 v10, 0x1

    .line 178
    const/4 v11, 0x1

    .line 179
    invoke-static/range {v5 .. v13}, Ladym;->b(Ljava/lang/String;IILjava/lang/String;ZZZZI)Ljava/lang/String;

    .line 180
    .line 181
    .line 182
    move-result-object v5

    .line 183
    goto :goto_4

    .line 184
    :cond_6
    move-object v5, v4

    .line 185
    :goto_4
    invoke-interface {p0, v3, v5}, Ljava/util/List;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 186
    .line 187
    .line 188
    add-int/lit8 v3, v3, 0x1

    .line 189
    .line 190
    goto :goto_3

    .line 191
    :cond_7
    iget-object v5, v0, Ladsr;->h:Ljava/lang/String;

    .line 192
    .line 193
    if-eqz v5, :cond_8

    .line 194
    .line 195
    const/4 v12, 0x1

    .line 196
    const/16 v13, 0x23

    .line 197
    .line 198
    const/4 v6, 0x0

    .line 199
    const/4 v7, 0x0

    .line 200
    const-string v8, " \"#<>\\^`{|}"

    .line 201
    .line 202
    const/4 v9, 0x1

    .line 203
    const/4 v10, 0x1

    .line 204
    const/4 v11, 0x0

    .line 205
    invoke-static/range {v5 .. v13}, Ladym;->b(Ljava/lang/String;IILjava/lang/String;ZZZZI)Ljava/lang/String;

    .line 206
    .line 207
    .line 208
    move-result-object p0

    .line 209
    goto :goto_5

    .line 210
    :cond_8
    move-object p0, v4

    .line 211
    :goto_5
    iput-object p0, v0, Ladsr;->h:Ljava/lang/String;

    .line 212
    .line 213
    invoke-virtual {v0}, Ladsr;->toString()Ljava/lang/String;

    .line 214
    .line 215
    .line 216
    move-result-object p0

    .line 217
    :try_start_0
    new-instance v0, Ljava/net/URI;

    .line 218
    .line 219
    invoke-direct {v0, p0}, Ljava/net/URI;-><init>(Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/net/URISyntaxException; {:try_start_0 .. :try_end_0} :catch_0

    .line 220
    .line 221
    .line 222
    move-object v4, v0

    .line 223
    goto :goto_6

    .line 224
    :catch_0
    move-exception v0

    .line 225
    :try_start_1
    new-instance v1, Laday;

    .line 226
    .line 227
    const-string v3, "[\\u0000-\\u001F\\u007F-\\u009F\\p{javaWhitespace}]"

    .line 228
    .line 229
    invoke-direct {v1, v3}, Laday;-><init>(Ljava/lang/String;)V

    .line 230
    .line 231
    .line 232
    invoke-virtual {v1, p0, v2}, Laday;->a(Ljava/lang/CharSequence;Ljava/lang/String;)Ljava/lang/String;

    .line 233
    .line 234
    .line 235
    move-result-object p0

    .line 236
    invoke-static {p0}, Ljava/net/URI;->create(Ljava/lang/String;)Ljava/net/URI;

    .line 237
    .line 238
    .line 239
    move-result-object p0
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    .line 240
    if-nez p0, :cond_9

    .line 241
    .line 242
    invoke-static {}, Lacyo;->g()V

    .line 243
    .line 244
    .line 245
    goto :goto_6

    .line 246
    :cond_9
    move-object v4, p0

    .line 247
    :goto_6
    return-object v4

    .line 248
    :catch_1
    new-instance p0, Ljava/lang/RuntimeException;

    .line 249
    .line 250
    invoke-direct {p0, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/Throwable;)V

    .line 251
    .line 252
    .line 253
    throw p0
.end method

.method public final g()Ljava/net/URL;
    .locals 1

    .line 1
    :try_start_0
    new-instance v0, Ljava/net/URL;

    .line 2
    .line 3
    iget-object p0, p0, Ladss;->e:Ljava/lang/String;

    .line 4
    .line 5
    invoke-direct {v0, p0}, Ljava/net/URL;-><init>(Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/net/MalformedURLException; {:try_start_0 .. :try_end_0} :catch_0

    .line 6
    .line 7
    .line 8
    return-object v0

    .line 9
    :catch_0
    move-exception p0

    .line 10
    new-instance v0, Ljava/lang/RuntimeException;

    .line 11
    .line 12
    invoke-direct {v0, p0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/Throwable;)V

    .line 13
    .line 14
    .line 15
    throw v0
.end method

.method public final h()Ljava/util/List;
    .locals 6

    .line 1
    iget-object v0, p0, Ladss;->a:Ljava/lang/String;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    add-int/lit8 v0, v0, 0x3

    .line 8
    .line 9
    iget-object p0, p0, Ladss;->e:Ljava/lang/String;

    .line 10
    .line 11
    const/16 v1, 0x2f

    .line 12
    .line 13
    invoke-static {p0, v1, v0}, Lacyo;->as(Ljava/lang/CharSequence;CI)I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    sget v2, Ladto;->a:I

    .line 18
    .line 19
    move v2, v0

    .line 20
    :goto_0
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 21
    .line 22
    .line 23
    move-result v3

    .line 24
    if-ge v2, v3, :cond_0

    .line 25
    .line 26
    invoke-virtual {p0, v2}, Ljava/lang/String;->charAt(I)C

    .line 27
    .line 28
    .line 29
    move-result v3

    .line 30
    const-string v4, "?#"

    .line 31
    .line 32
    const/4 v5, 0x0

    .line 33
    invoke-static {v4, v3, v5}, Lacyo;->as(Ljava/lang/CharSequence;CI)I

    .line 34
    .line 35
    .line 36
    move-result v3

    .line 37
    if-gez v3, :cond_1

    .line 38
    .line 39
    add-int/lit8 v2, v2, 0x1

    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    move v2, v3

    .line 43
    :cond_1
    new-instance v3, Ljava/util/ArrayList;

    .line 44
    .line 45
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 46
    .line 47
    .line 48
    :goto_1
    if-ge v0, v2, :cond_4

    .line 49
    .line 50
    add-int/lit8 v0, v0, 0x1

    .line 51
    .line 52
    move v4, v0

    .line 53
    :goto_2
    if-ge v4, v2, :cond_2

    .line 54
    .line 55
    invoke-virtual {p0, v4}, Ljava/lang/String;->charAt(I)C

    .line 56
    .line 57
    .line 58
    move-result v5

    .line 59
    if-eq v5, v1, :cond_3

    .line 60
    .line 61
    add-int/lit8 v4, v4, 0x1

    .line 62
    .line 63
    goto :goto_2

    .line 64
    :cond_2
    move v4, v2

    .line 65
    :cond_3
    invoke-virtual {p0, v0, v4}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    const-string v5, "substring(...)"

    .line 70
    .line 71
    invoke-static {v0, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    invoke-interface {v3, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 75
    .line 76
    .line 77
    move v0, v4

    .line 78
    goto :goto_1

    .line 79
    :cond_4
    return-object v3
.end method

.method public final hashCode()I
    .locals 0

    .line 1
    iget-object p0, p0, Ladss;->e:Ljava/lang/String;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/lang/String;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final i(Ljava/lang/String;)Ladsr;
    .locals 1

    .line 1
    :try_start_0
    new-instance v0, Ladsr;

    .line 2
    .line 3
    invoke-direct {v0}, Ladsr;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {v0, p0, p1}, Ladsr;->c(Ladss;Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 7
    .line 8
    .line 9
    goto :goto_0

    .line 10
    :catch_0
    const/4 v0, 0x0

    .line 11
    :goto_0
    return-object v0
.end method

.method public final j()Z
    .locals 1

    .line 1
    iget-object p0, p0, Ladss;->a:Ljava/lang/String;

    .line 2
    .line 3
    const-string v0, "https"

    .line 4
    .line 5
    invoke-static {p0, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Ladss;->e:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method
