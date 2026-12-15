.class public final Lfje;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:Lrqs;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/agenticdictation/extension/AgenticDictationTextEditor"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfje;->a:Lxhg;

    .line 8
    .line 9
    new-instance v0, Lrqs;

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    invoke-direct {v0, v1}, Lrqs;-><init>(Z)V

    .line 13
    .line 14
    .line 15
    sput-object v0, Lfje;->b:Lrqs;

    .line 16
    .line 17
    return-void
.end method

.method static a(Ljava/lang/CharSequence;I)I
    .locals 3

    .line 1
    if-lez p1, :cond_1

    .line 2
    .line 3
    invoke-static {p0, p1}, Ljava/lang/Character;->codePointBefore(Ljava/lang/CharSequence;I)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    invoke-static {v0}, Ljava/lang/Character;->isWhitespace(I)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_1

    .line 12
    .line 13
    :goto_0
    invoke-interface {p0}, Ljava/lang/CharSequence;->length()I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-ge p1, v0, :cond_1

    .line 18
    .line 19
    invoke-static {p0, p1}, Ljava/lang/Character;->codePointAt(Ljava/lang/CharSequence;I)I

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    invoke-static {v0}, Ljava/lang/Character;->getType(I)I

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    const/16 v2, 0x16

    .line 28
    .line 29
    if-eq v1, v2, :cond_0

    .line 30
    .line 31
    const/16 v2, 0x18

    .line 32
    .line 33
    if-eq v1, v2, :cond_0

    .line 34
    .line 35
    const/16 v2, 0x1e

    .line 36
    .line 37
    if-ne v1, v2, :cond_1

    .line 38
    .line 39
    :cond_0
    invoke-static {v0}, Ljava/lang/Character;->charCount(I)I

    .line 40
    .line 41
    .line 42
    move-result v0

    .line 43
    add-int/2addr p1, v0

    .line 44
    goto :goto_0

    .line 45
    :cond_1
    return p1
.end method

.method public static b(Ljava/util/List;I)I
    .locals 3

    .line 1
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const/4 v0, 0x0

    .line 6
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    if-eqz v1, :cond_2

    .line 11
    .line 12
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    check-cast v1, Lfik;

    .line 17
    .line 18
    iget v2, v1, Lfik;->b:I

    .line 19
    .line 20
    if-gez v2, :cond_0

    .line 21
    .line 22
    iget v1, v1, Lfik;->a:I

    .line 23
    .line 24
    add-int/2addr v1, v2

    .line 25
    if-le p1, v1, :cond_1

    .line 26
    .line 27
    sub-int/2addr v1, p1

    .line 28
    invoke-static {v2, v1}, Ljava/lang/Math;->max(II)I

    .line 29
    .line 30
    .line 31
    move-result v1

    .line 32
    add-int/2addr v0, v1

    .line 33
    goto :goto_1

    .line 34
    :cond_0
    iget v1, v1, Lfik;->a:I

    .line 35
    .line 36
    if-gt v1, p1, :cond_1

    .line 37
    .line 38
    add-int/2addr v0, v2

    .line 39
    :cond_1
    :goto_1
    goto :goto_0

    .line 40
    :cond_2
    return v0
.end method

.method public static c(Lwyx;I)I
    .locals 10

    .line 1
    const/4 v0, 0x0

    .line 2
    if-lez p1, :cond_3

    .line 3
    .line 4
    add-int/lit8 v1, p1, -0x1

    .line 5
    .line 6
    invoke-virtual {p0, v1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object v2

    .line 10
    check-cast v2, Lrqn;

    .line 11
    .line 12
    iget-object v2, v2, Lrqn;->a:Lrqm;

    .line 13
    .line 14
    sget-object v3, Lrqm;->c:Lrqm;

    .line 15
    .line 16
    if-ne v2, v3, :cond_3

    .line 17
    .line 18
    invoke-virtual {p0, v1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    check-cast v1, Lrqn;

    .line 23
    .line 24
    iget-object v1, v1, Lrqn;->b:Ljava/lang/CharSequence;

    .line 25
    .line 26
    invoke-virtual {p0, p1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    check-cast v2, Lrqn;

    .line 31
    .line 32
    iget-object v2, v2, Lrqn;->b:Ljava/lang/CharSequence;

    .line 33
    .line 34
    invoke-interface {v1}, Ljava/lang/CharSequence;->length()I

    .line 35
    .line 36
    .line 37
    move-result v4

    .line 38
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    .line 39
    .line 40
    .line 41
    move-result v5

    .line 42
    const/4 v6, 0x1

    .line 43
    add-int/2addr p1, v6

    .line 44
    move-object v7, p0

    .line 45
    check-cast v7, Lxed;

    .line 46
    .line 47
    iget v7, v7, Lxed;->d:I

    .line 48
    .line 49
    if-ge p1, v7, :cond_3

    .line 50
    .line 51
    invoke-virtual {p0, p1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v7

    .line 55
    check-cast v7, Lrqn;

    .line 56
    .line 57
    iget-object v7, v7, Lrqn;->a:Lrqm;

    .line 58
    .line 59
    if-ne v7, v3, :cond_3

    .line 60
    .line 61
    invoke-virtual {p0, p1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    move-result-object v3

    .line 65
    check-cast v3, Lrqn;

    .line 66
    .line 67
    iget-object v3, v3, Lrqn;->b:Ljava/lang/CharSequence;

    .line 68
    .line 69
    invoke-interface {v3}, Ljava/lang/CharSequence;->length()I

    .line 70
    .line 71
    .line 72
    move-result v3

    .line 73
    if-lez v3, :cond_3

    .line 74
    .line 75
    invoke-virtual {p0, p1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    check-cast p0, Lrqn;

    .line 80
    .line 81
    iget-object p0, p0, Lrqn;->b:Ljava/lang/CharSequence;

    .line 82
    .line 83
    invoke-interface {p0, v0}, Ljava/lang/CharSequence;->charAt(I)C

    .line 84
    .line 85
    .line 86
    move-result p0

    .line 87
    const/16 p1, 0xa

    .line 88
    .line 89
    if-eq p0, p1, :cond_3

    .line 90
    .line 91
    invoke-interface {v2, v0}, Ljava/lang/CharSequence;->charAt(I)C

    .line 92
    .line 93
    .line 94
    move-result p0

    .line 95
    if-eq p0, p1, :cond_3

    .line 96
    .line 97
    move p0, v0

    .line 98
    :goto_0
    if-ge p0, v5, :cond_0

    .line 99
    .line 100
    add-int/lit8 v3, v5, -0x1

    .line 101
    .line 102
    sub-int/2addr v3, p0

    .line 103
    invoke-interface {v2, v3}, Ljava/lang/CharSequence;->charAt(I)C

    .line 104
    .line 105
    .line 106
    move-result v3

    .line 107
    if-eq v3, p1, :cond_0

    .line 108
    .line 109
    add-int/lit8 p0, p0, 0x1

    .line 110
    .line 111
    goto :goto_0

    .line 112
    :cond_0
    move v3, v0

    .line 113
    :goto_1
    if-ge v3, v4, :cond_1

    .line 114
    .line 115
    if-ge v3, v5, :cond_1

    .line 116
    .line 117
    add-int/lit8 v7, v5, -0x1

    .line 118
    .line 119
    add-int/lit8 v8, v4, -0x1

    .line 120
    .line 121
    sub-int/2addr v8, v3

    .line 122
    invoke-interface {v1, v8}, Ljava/lang/CharSequence;->charAt(I)C

    .line 123
    .line 124
    .line 125
    move-result v8

    .line 126
    sub-int/2addr v7, v3

    .line 127
    invoke-interface {v2, v7}, Ljava/lang/CharSequence;->charAt(I)C

    .line 128
    .line 129
    .line 130
    move-result v7

    .line 131
    if-ne v8, v7, :cond_1

    .line 132
    .line 133
    add-int/lit8 v3, v3, 0x1

    .line 134
    .line 135
    goto :goto_1

    .line 136
    :cond_1
    if-lt v3, p0, :cond_3

    .line 137
    .line 138
    sub-int v3, v5, v3

    .line 139
    .line 140
    invoke-static {v6, v3}, Ljava/lang/Math;->max(II)I

    .line 141
    .line 142
    .line 143
    move-result v3

    .line 144
    sub-int v6, v5, p0

    .line 145
    .line 146
    move v7, v6

    .line 147
    :goto_2
    if-le v7, v3, :cond_2

    .line 148
    .line 149
    add-int/lit8 v8, v7, -0x1

    .line 150
    .line 151
    invoke-interface {v2, v8}, Ljava/lang/CharSequence;->charAt(I)C

    .line 152
    .line 153
    .line 154
    move-result v9

    .line 155
    if-ne v9, p1, :cond_2

    .line 156
    .line 157
    move v7, v8

    .line 158
    goto :goto_2

    .line 159
    :cond_2
    if-eq v7, v6, :cond_3

    .line 160
    .line 161
    sub-int v0, v5, v7

    .line 162
    .line 163
    if-le v4, v0, :cond_3

    .line 164
    .line 165
    sub-int/2addr v4, v0

    .line 166
    add-int/lit8 v4, v4, -0x1

    .line 167
    .line 168
    invoke-interface {v1, v4}, Ljava/lang/CharSequence;->charAt(I)C

    .line 169
    .line 170
    .line 171
    move-result v1

    .line 172
    if-ne v1, p1, :cond_3

    .line 173
    .line 174
    move v0, p0

    .line 175
    :cond_3
    return v0
.end method

.method public static d(Lpgo;Ljava/lang/String;IILjava/util/List;)Lfjd;
    .locals 3

    .line 1
    iget v0, p0, Lpgo;->e:I

    .line 2
    .line 3
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x0

    .line 8
    if-nez v0, :cond_2

    .line 9
    .line 10
    if-nez p2, :cond_1

    .line 11
    .line 12
    invoke-static {p1}, Lfix;->g(Ljava/lang/String;)Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object p2

    .line 16
    invoke-virtual {p2}, Ljava/lang/String;->isEmpty()Z

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-nez v0, :cond_0

    .line 21
    .line 22
    invoke-virtual {p2}, Ljava/lang/String;->length()I

    .line 23
    .line 24
    .line 25
    move-result p2

    .line 26
    sub-int/2addr v1, p2

    .line 27
    new-instance v0, Lfik;

    .line 28
    .line 29
    invoke-direct {v0, p3, p2}, Lfik;-><init>(II)V

    .line 30
    .line 31
    .line 32
    invoke-interface {p4, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 33
    .line 34
    .line 35
    move p3, p2

    .line 36
    move p2, v2

    .line 37
    move v0, p2

    .line 38
    goto :goto_0

    .line 39
    :cond_0
    move p2, v2

    .line 40
    move p3, p2

    .line 41
    move v0, p3

    .line 42
    goto :goto_0

    .line 43
    :cond_1
    move p3, p2

    .line 44
    move v0, v2

    .line 45
    goto :goto_0

    .line 46
    :cond_2
    move p3, p2

    .line 47
    :goto_0
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 48
    .line 49
    .line 50
    move-result p4

    .line 51
    add-int/2addr p2, p4

    .line 52
    iget-object p4, p0, Lpgo;->b:Ljava/lang/CharSequence;

    .line 53
    .line 54
    invoke-interface {p4}, Ljava/lang/CharSequence;->length()I

    .line 55
    .line 56
    .line 57
    move-result p4

    .line 58
    add-int/2addr v0, p4

    .line 59
    if-ne p2, v0, :cond_3

    .line 60
    .line 61
    iget-boolean p0, p0, Lpgo;->g:Z

    .line 62
    .line 63
    if-nez p0, :cond_3

    .line 64
    .line 65
    invoke-static {p1}, Lfix;->h(Ljava/lang/String;)Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    .line 70
    .line 71
    .line 72
    move-result p1

    .line 73
    if-nez p1, :cond_3

    .line 74
    .line 75
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 76
    .line 77
    .line 78
    move-result p0

    .line 79
    sub-int/2addr v1, p0

    .line 80
    :cond_3
    new-instance p0, Lfjd;

    .line 81
    .line 82
    invoke-static {v2, v1}, Ljava/lang/Math;->max(II)I

    .line 83
    .line 84
    .line 85
    move-result p1

    .line 86
    invoke-direct {p0, p3, p1}, Lfjd;-><init>(II)V

    .line 87
    .line 88
    .line 89
    return-object p0
.end method

.method public static e(Lpfg;IILjava/lang/CharSequence;)V
    .locals 0

    .line 1
    invoke-interface {p0, p1, p1}, Lpfg;->F(II)V

    .line 2
    .line 3
    .line 4
    const/4 p1, 0x0

    .line 5
    invoke-interface {p0, p1, p2, p3}, Lpfg;->i(IILjava/lang/CharSequence;)Z

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public static f(Lpfg;ILabiz;Ljava/util/List;)V
    .locals 2

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    const/4 v0, -0x1

    .line 4
    if-eq p1, v0, :cond_0

    .line 5
    .line 6
    iget-object v0, p2, Labiz;->c:Ljava/lang/String;

    .line 7
    .line 8
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    iget-object p2, p2, Labiz;->d:Ljava/lang/String;

    .line 13
    .line 14
    invoke-virtual {p2}, Ljava/lang/String;->length()I

    .line 15
    .line 16
    .line 17
    move-result p2

    .line 18
    add-int/2addr p2, v0

    .line 19
    invoke-static {p3, v0}, Lfje;->b(Ljava/util/List;I)I

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    invoke-static {p3, p2}, Lfje;->b(Ljava/util/List;I)I

    .line 24
    .line 25
    .line 26
    move-result p3

    .line 27
    add-int/2addr v1, p1

    .line 28
    add-int/2addr v1, v0

    .line 29
    add-int/2addr p1, p3

    .line 30
    const/4 p3, 0x0

    .line 31
    invoke-static {p3, v1}, Ljava/lang/Math;->max(II)I

    .line 32
    .line 33
    .line 34
    move-result p3

    .line 35
    add-int/2addr p1, p2

    .line 36
    invoke-static {p3, p1}, Ljava/lang/Math;->max(II)I

    .line 37
    .line 38
    .line 39
    move-result p1

    .line 40
    invoke-interface {p0, p3, p1}, Lpfg;->F(II)V

    .line 41
    .line 42
    .line 43
    :cond_0
    return-void
.end method

.method public static g(Lfjk;Ljava/lang/CharSequence;Ljava/lang/CharSequence;)V
    .locals 2

    .line 1
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-static {p2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    if-nez p1, :cond_2

    .line 12
    .line 13
    invoke-virtual {p0, p2}, Lfjk;->b(Ljava/lang/CharSequence;)V

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    invoke-static {p2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-eqz v0, :cond_1

    .line 22
    .line 23
    iget p2, p0, Lfjk;->b:I

    .line 24
    .line 25
    iget-object v0, p0, Lfjk;->e:Ljava/lang/Object;

    .line 26
    .line 27
    check-cast v0, Ljava/util/Locale;

    .line 28
    .line 29
    invoke-static {p1, v0}, Lfjk;->a(Ljava/lang/CharSequence;Ljava/util/Locale;)I

    .line 30
    .line 31
    .line 32
    move-result p1

    .line 33
    add-int/2addr p2, p1

    .line 34
    iput p2, p0, Lfjk;->b:I

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_1
    iget v0, p0, Lfjk;->c:I

    .line 38
    .line 39
    iget-object v1, p0, Lfjk;->e:Ljava/lang/Object;

    .line 40
    .line 41
    check-cast v1, Ljava/util/Locale;

    .line 42
    .line 43
    invoke-static {p1, v1}, Lfjk;->a(Ljava/lang/CharSequence;Ljava/util/Locale;)I

    .line 44
    .line 45
    .line 46
    move-result p1

    .line 47
    add-int/2addr v0, p1

    .line 48
    iput v0, p0, Lfjk;->c:I

    .line 49
    .line 50
    iget p1, p0, Lfjk;->d:I

    .line 51
    .line 52
    invoke-static {p2, v1}, Lfjk;->a(Ljava/lang/CharSequence;Ljava/util/Locale;)I

    .line 53
    .line 54
    .line 55
    move-result p2

    .line 56
    add-int/2addr p1, p2

    .line 57
    iput p1, p0, Lfjk;->d:I

    .line 58
    .line 59
    :cond_2
    :goto_0
    return-void
.end method

.method public static h(Ljava/lang/String;)Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Lwqj;->b:Lwqk;

    .line 8
    .line 9
    invoke-virtual {v0, p0}, Lwqk;->g(Ljava/lang/CharSequence;)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    const-string v0, "\n"

    .line 16
    .line 17
    invoke-virtual {p0, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    if-eqz p0, :cond_0

    .line 22
    .line 23
    const/4 p0, 0x1

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    const/4 p0, 0x0

    .line 26
    :goto_0
    return p0
.end method

.method public static i(Ljava/lang/CharSequence;ILgna;Ljava/util/Locale;Ljava/util/List;)Ljava/lang/CharSequence;
    .locals 0

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    invoke-virtual {p2, p0, p3, p1, p4}, Lgna;->e(Ljava/lang/CharSequence;Ljava/util/Locale;ILjava/util/List;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    :cond_0
    return-object p0
.end method

.method public static j(Lpfg;Ljava/lang/String;ILpgo;Lpgo;Labiz;Lgna;Ljava/util/Locale;Lfjk;)V
    .locals 4

    .line 1
    invoke-interface {p0}, Lpfg;->n()V

    .line 2
    .line 3
    .line 4
    :try_start_0
    invoke-interface {p0}, Lpfg;->b()V

    .line 5
    .line 6
    .line 7
    new-instance v0, Ljava/util/ArrayList;

    .line 8
    .line 9
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 10
    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    invoke-static {p1, v1, p6, p7, v0}, Lfje;->i(Ljava/lang/CharSequence;ILgna;Ljava/util/Locale;Ljava/util/List;)Ljava/lang/CharSequence;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    const/4 p6, 0x1

    .line 18
    if-eqz p3, :cond_0

    .line 19
    .line 20
    invoke-virtual {p3}, Lpgo;->p()Z

    .line 21
    .line 22
    .line 23
    move-result p7

    .line 24
    if-nez p7, :cond_1

    .line 25
    .line 26
    :cond_0
    invoke-virtual {p4}, Lpgo;->p()Z

    .line 27
    .line 28
    .line 29
    move-result p7

    .line 30
    if-eqz p7, :cond_2

    .line 31
    .line 32
    :cond_1
    sget-object p7, Lndf;->T:Lomh;

    .line 33
    .line 34
    invoke-interface {p7}, Lomh;->g()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p7

    .line 38
    check-cast p7, Ljava/lang/Boolean;

    .line 39
    .line 40
    invoke-virtual {p7}, Ljava/lang/Boolean;->booleanValue()Z

    .line 41
    .line 42
    .line 43
    move-result p7

    .line 44
    if-eqz p7, :cond_2

    .line 45
    .line 46
    move p7, p6

    .line 47
    goto :goto_0

    .line 48
    :cond_2
    move p7, v1

    .line 49
    :goto_0
    if-eqz p7, :cond_3

    .line 50
    .line 51
    invoke-interface {p0, v1, v1, p1}, Lpfg;->i(IILjava/lang/CharSequence;)Z

    .line 52
    .line 53
    .line 54
    invoke-virtual {p4}, Lpgo;->m()Ljava/lang/CharSequence;

    .line 55
    .line 56
    .line 57
    move-result-object v2

    .line 58
    invoke-virtual {p8, v2, p1}, Lfjk;->c(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)V

    .line 59
    .line 60
    .line 61
    goto :goto_1

    .line 62
    :cond_3
    invoke-virtual {p4}, Lpgo;->o()Ljava/lang/CharSequence;

    .line 63
    .line 64
    .line 65
    move-result-object v2

    .line 66
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    .line 67
    .line 68
    .line 69
    move-result v2

    .line 70
    invoke-virtual {p4}, Lpgo;->n()Ljava/lang/CharSequence;

    .line 71
    .line 72
    .line 73
    move-result-object v3

    .line 74
    invoke-interface {v3}, Ljava/lang/CharSequence;->length()I

    .line 75
    .line 76
    .line 77
    move-result v3

    .line 78
    invoke-interface {p0, v2, v3, p1}, Lpfg;->i(IILjava/lang/CharSequence;)Z

    .line 79
    .line 80
    .line 81
    iget-object v2, p4, Lpgo;->b:Ljava/lang/CharSequence;

    .line 82
    .line 83
    invoke-virtual {p8, v2, p1}, Lfjk;->c(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)V

    .line 84
    .line 85
    .line 86
    :goto_1
    if-eqz p3, :cond_4

    .line 87
    .line 88
    invoke-virtual {p3, p4}, Lpgo;->equals(Ljava/lang/Object;)Z

    .line 89
    .line 90
    .line 91
    move-result p3

    .line 92
    if-eqz p3, :cond_5

    .line 93
    .line 94
    :cond_4
    move v1, p6

    .line 95
    :cond_5
    if-eqz p7, :cond_7

    .line 96
    .line 97
    invoke-virtual {p4}, Lpgo;->p()Z

    .line 98
    .line 99
    .line 100
    move-result p3

    .line 101
    if-eqz p3, :cond_7

    .line 102
    .line 103
    if-eqz v1, :cond_7

    .line 104
    .line 105
    sget-object p3, Lndf;->U:Lomh;

    .line 106
    .line 107
    invoke-interface {p3}, Lomh;->g()Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object p3

    .line 111
    check-cast p3, Ljava/lang/Boolean;

    .line 112
    .line 113
    invoke-virtual {p3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 114
    .line 115
    .line 116
    move-result p3

    .line 117
    if-eqz p3, :cond_7

    .line 118
    .line 119
    iget p3, p4, Lpgo;->e:I

    .line 120
    .line 121
    if-ltz p3, :cond_6

    .line 122
    .line 123
    invoke-virtual {p4}, Lpgo;->c()I

    .line 124
    .line 125
    .line 126
    move-result p2

    .line 127
    :cond_6
    if-ltz p2, :cond_8

    .line 128
    .line 129
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 130
    .line 131
    .line 132
    move-result p1

    .line 133
    add-int/2addr p1, p2

    .line 134
    invoke-interface {p0, p2, p1}, Lpfg;->F(II)V

    .line 135
    .line 136
    .line 137
    goto :goto_2

    .line 138
    :cond_7
    invoke-static {p0, p2, p5, v0}, Lfje;->f(Lpfg;ILabiz;Ljava/util/List;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 139
    .line 140
    .line 141
    :cond_8
    :goto_2
    invoke-interface {p0}, Lpfg;->u()V

    .line 142
    .line 143
    .line 144
    return-void

    .line 145
    :catchall_0
    move-exception p1

    .line 146
    invoke-interface {p0}, Lpfg;->u()V

    .line 147
    .line 148
    .line 149
    throw p1
.end method
