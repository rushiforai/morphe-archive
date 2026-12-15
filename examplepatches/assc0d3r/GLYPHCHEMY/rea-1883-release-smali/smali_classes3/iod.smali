.class public final Liod;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;

.field private static final b:Laebf;

.field private static final c:Laebf;

.field private static final d:Ljava/util/regex/Pattern;

.field private static final e:Ljava/util/regex/Pattern;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/news3/recognition/PhoneticTextUtils"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Liod;->a:Lxhg;

    .line 8
    .line 9
    new-instance v0, Laebf;

    .line 10
    .line 11
    invoke-direct {v0}, Laebf;-><init>()V

    .line 12
    .line 13
    .line 14
    sput-object v0, Liod;->b:Laebf;

    .line 15
    .line 16
    new-instance v0, Laebf;

    .line 17
    .line 18
    invoke-direct {v0}, Laebf;-><init>()V

    .line 19
    .line 20
    .line 21
    const/16 v1, 0x20

    .line 22
    .line 23
    iput v1, v0, Laebf;->e:I

    .line 24
    .line 25
    sput-object v0, Liod;->c:Laebf;

    .line 26
    .line 27
    const-string v0, "\\p{P}+"

    .line 28
    .line 29
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    sput-object v0, Liod;->d:Ljava/util/regex/Pattern;

    .line 34
    .line 35
    const-string v0, "\\S+"

    .line 36
    .line 37
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    sput-object v0, Liod;->e:Ljava/util/regex/Pattern;

    .line 42
    .line 43
    return-void
.end method

.method public static a(Ljava/lang/String;Ljava/lang/String;)I
    .locals 1

    .line 1
    sget-object v0, Liod;->c:Laebf;

    .line 2
    .line 3
    invoke-static {p0, p1, v0}, Liod;->k(Ljava/lang/String;Ljava/lang/String;Laebf;)I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method static b(Ljava/lang/String;Ljava/util/List;)Lwyx;
    .locals 10

    .line 1
    new-instance v0, Lwys;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 5
    .line 6
    .line 7
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    const/4 v2, 0x0

    .line 12
    move v3, v2

    .line 13
    move v4, v3

    .line 14
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 15
    .line 16
    .line 17
    move-result v5

    .line 18
    if-eqz v5, :cond_2

    .line 19
    .line 20
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v5

    .line 24
    check-cast v5, Liob;

    .line 25
    .line 26
    iget v6, v5, Liob;->a:I

    .line 27
    .line 28
    invoke-virtual {p0, v4, v6}, Ljava/lang/String;->codePointCount(II)I

    .line 29
    .line 30
    .line 31
    move-result v4

    .line 32
    add-int/2addr v3, v4

    .line 33
    move v4, v2

    .line 34
    :goto_1
    iget-object v6, v5, Liob;->d:Lwyx;

    .line 35
    .line 36
    invoke-virtual {v6}, Lwyx;->size()I

    .line 37
    .line 38
    .line 39
    move-result v7

    .line 40
    if-ge v4, v7, :cond_1

    .line 41
    .line 42
    invoke-virtual {v6, v4}, Lwyx;->get(I)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v6

    .line 46
    check-cast v6, Ljava/lang/String;

    .line 47
    .line 48
    if-lez v4, :cond_0

    .line 49
    .line 50
    add-int/lit8 v3, v3, 0x1

    .line 51
    .line 52
    :cond_0
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 53
    .line 54
    .line 55
    move-result v7

    .line 56
    invoke-virtual {v6, v2, v7}, Ljava/lang/String;->codePointCount(II)I

    .line 57
    .line 58
    .line 59
    move-result v6

    .line 60
    sget-object v7, Labhz;->a:Labhz;

    .line 61
    .line 62
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 63
    .line 64
    .line 65
    move-result-object v7

    .line 66
    invoke-virtual {v7}, Laawz;->O()V

    .line 67
    .line 68
    .line 69
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 70
    .line 71
    check-cast v8, Labhz;

    .line 72
    .line 73
    iget v9, v8, Labhz;->b:I

    .line 74
    .line 75
    or-int/lit8 v9, v9, 0x1

    .line 76
    .line 77
    iput v9, v8, Labhz;->b:I

    .line 78
    .line 79
    iput v3, v8, Labhz;->c:I

    .line 80
    .line 81
    add-int/2addr v3, v6

    .line 82
    invoke-virtual {v7}, Laawz;->O()V

    .line 83
    .line 84
    .line 85
    iget-object v6, v7, Laawz;->b:Laaxe;

    .line 86
    .line 87
    check-cast v6, Labhz;

    .line 88
    .line 89
    iget v8, v6, Labhz;->b:I

    .line 90
    .line 91
    or-int/lit8 v8, v8, 0x2

    .line 92
    .line 93
    iput v8, v6, Labhz;->b:I

    .line 94
    .line 95
    iput v3, v6, Labhz;->d:I

    .line 96
    .line 97
    sget-object v6, Labhy;->i:Labhy;

    .line 98
    .line 99
    invoke-virtual {v7}, Laawz;->O()V

    .line 100
    .line 101
    .line 102
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 103
    .line 104
    check-cast v8, Labhz;

    .line 105
    .line 106
    iget v6, v6, Labhy;->p:I

    .line 107
    .line 108
    iput v6, v8, Labhz;->e:I

    .line 109
    .line 110
    iget v6, v8, Labhz;->b:I

    .line 111
    .line 112
    or-int/2addr v6, v1

    .line 113
    iput v6, v8, Labhz;->b:I

    .line 114
    .line 115
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 116
    .line 117
    .line 118
    move-result-object v6

    .line 119
    check-cast v6, Labhz;

    .line 120
    .line 121
    invoke-virtual {v0, v6}, Lwys;->h(Ljava/lang/Object;)V

    .line 122
    .line 123
    .line 124
    add-int/lit8 v4, v4, 0x1

    .line 125
    .line 126
    goto :goto_1

    .line 127
    :cond_1
    iget v4, v5, Liob;->b:I

    .line 128
    .line 129
    goto :goto_0

    .line 130
    :cond_2
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 131
    .line 132
    .line 133
    move-result-object p0

    .line 134
    return-object p0
.end method

.method public static c(Ljava/lang/String;)Ljava/lang/String;
    .locals 2

    .line 1
    sget-object v0, Liod;->c:Laebf;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-static {p0, v0, v1}, Liod;->l(Ljava/lang/String;Laebf;Z)Ljava/lang/String;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    return-object p0
.end method

.method static d(Ljava/lang/String;Ljava/util/List;)Ljava/lang/String;
    .locals 4

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    const/4 v1, 0x0

    .line 11
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    if-eqz v2, :cond_0

    .line 16
    .line 17
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    check-cast v2, Liob;

    .line 22
    .line 23
    iget v3, v2, Liob;->a:I

    .line 24
    .line 25
    invoke-virtual {v0, p0, v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;II)Ljava/lang/StringBuilder;

    .line 26
    .line 27
    .line 28
    iget-object v1, v2, Liob;->c:Ljava/lang/String;

    .line 29
    .line 30
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 31
    .line 32
    .line 33
    iget v1, v2, Liob;->b:I

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_0
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 37
    .line 38
    .line 39
    move-result p1

    .line 40
    invoke-virtual {v0, p0, v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;II)Ljava/lang/StringBuilder;

    .line 41
    .line 42
    .line 43
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    return-object p0
.end method

.method static e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;II)Ljava/lang/String;
    .locals 2

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    sget-object v0, Liod;->d:Ljava/util/regex/Pattern;

    .line 10
    .line 11
    invoke-virtual {v0, p1}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 16
    .line 17
    .line 18
    move-result p1

    .line 19
    add-int/lit8 p1, p1, -0x1

    .line 20
    .line 21
    invoke-virtual {v0, p1}, Ljava/util/regex/Matcher;->find(I)Z

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    if-nez p1, :cond_6

    .line 26
    .line 27
    :cond_0
    :goto_0
    invoke-virtual {p2}, Ljava/lang/String;->length()I

    .line 28
    .line 29
    .line 30
    move-result p1

    .line 31
    const/16 v0, 0xd

    .line 32
    .line 33
    const/16 v1, 0xa

    .line 34
    .line 35
    if-ge p4, p1, :cond_2

    .line 36
    .line 37
    invoke-virtual {p2, p4}, Ljava/lang/String;->charAt(I)C

    .line 38
    .line 39
    .line 40
    move-result p1

    .line 41
    if-eq p1, v1, :cond_3

    .line 42
    .line 43
    if-eq p1, v0, :cond_3

    .line 44
    .line 45
    invoke-static {p1}, Ljava/lang/Character;->isWhitespace(C)Z

    .line 46
    .line 47
    .line 48
    move-result v0

    .line 49
    if-nez v0, :cond_1

    .line 50
    .line 51
    invoke-static {p1}, Liod;->m(C)Z

    .line 52
    .line 53
    .line 54
    move-result p1

    .line 55
    if-nez p1, :cond_3

    .line 56
    .line 57
    goto :goto_3

    .line 58
    :cond_1
    add-int/lit8 p4, p4, 0x1

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_2
    add-int/lit8 p3, p3, -0x1

    .line 62
    .line 63
    :goto_1
    if-ltz p3, :cond_6

    .line 64
    .line 65
    invoke-virtual {p2, p3}, Ljava/lang/String;->charAt(I)C

    .line 66
    .line 67
    .line 68
    move-result p1

    .line 69
    if-eq p1, v1, :cond_3

    .line 70
    .line 71
    if-eq p1, v0, :cond_3

    .line 72
    .line 73
    invoke-static {p1}, Liod;->m(C)Z

    .line 74
    .line 75
    .line 76
    move-result p4

    .line 77
    if-nez p4, :cond_3

    .line 78
    .line 79
    invoke-static {p1}, Ljava/lang/Character;->isWhitespace(C)Z

    .line 80
    .line 81
    .line 82
    move-result p1

    .line 83
    if-eqz p1, :cond_6

    .line 84
    .line 85
    add-int/lit8 p3, p3, -0x1

    .line 86
    .line 87
    goto :goto_1

    .line 88
    :cond_3
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 89
    .line 90
    .line 91
    move-result p1

    .line 92
    :goto_2
    if-lez p1, :cond_5

    .line 93
    .line 94
    add-int/lit8 p2, p1, -0x1

    .line 95
    .line 96
    invoke-virtual {p0, p2}, Ljava/lang/String;->charAt(I)C

    .line 97
    .line 98
    .line 99
    move-result p3

    .line 100
    const/16 p4, 0x2c

    .line 101
    .line 102
    if-eq p3, p4, :cond_4

    .line 103
    .line 104
    const/16 p4, 0x3b

    .line 105
    .line 106
    if-ne p3, p4, :cond_5

    .line 107
    .line 108
    :cond_4
    move p1, p2

    .line 109
    goto :goto_2

    .line 110
    :cond_5
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 111
    .line 112
    .line 113
    move-result p2

    .line 114
    if-ge p1, p2, :cond_6

    .line 115
    .line 116
    const/4 p2, 0x0

    .line 117
    invoke-virtual {p0, p2, p1}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 118
    .line 119
    .line 120
    move-result-object p0

    .line 121
    :cond_6
    :goto_3
    return-object p0
.end method

.method public static f(Ljava/lang/String;)Ljava/lang/String;
    .locals 2

    .line 1
    sget-object v0, Liod;->c:Laebf;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {p0, v0, v1}, Liod;->l(Ljava/lang/String;Laebf;Z)Ljava/lang/String;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    return-object p0
.end method

.method public static g(Ljava/lang/String;)Ljava/lang/String;
    .locals 2

    .line 1
    const-string v0, ""

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    sget-object v1, Liod;->d:Ljava/util/regex/Pattern;

    .line 6
    .line 7
    invoke-virtual {v1, p0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-virtual {p0, v0}, Ljava/util/regex/Matcher;->replaceAll(Ljava/lang/String;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    :cond_0
    return-object v0
.end method

.method static h(Ljava/lang/String;)Ljava/util/List;
    .locals 6

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    sget-object v1, Liod;->e:Ljava/util/regex/Pattern;

    .line 7
    .line 8
    invoke-virtual {v1, p0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    :goto_0
    invoke-virtual {p0}, Ljava/util/regex/Matcher;->find()Z

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    if-eqz v1, :cond_2

    .line 17
    .line 18
    invoke-virtual {p0}, Ljava/util/regex/Matcher;->group()Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    const/4 v2, 0x0

    .line 23
    :goto_1
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 24
    .line 25
    .line 26
    move-result v3

    .line 27
    if-ge v2, v3, :cond_1

    .line 28
    .line 29
    invoke-virtual {v1, v2}, Ljava/lang/String;->codePointAt(I)I

    .line 30
    .line 31
    .line 32
    move-result v3

    .line 33
    invoke-static {v3}, Ljava/lang/Character;->isLetterOrDigit(I)Z

    .line 34
    .line 35
    .line 36
    move-result v4

    .line 37
    if-eqz v4, :cond_0

    .line 38
    .line 39
    new-instance v2, Lioc;

    .line 40
    .line 41
    invoke-static {v1}, Liod;->g(Ljava/lang/String;)Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v3

    .line 45
    invoke-virtual {p0}, Ljava/util/regex/Matcher;->start()I

    .line 46
    .line 47
    .line 48
    move-result v4

    .line 49
    invoke-virtual {p0}, Ljava/util/regex/Matcher;->end()I

    .line 50
    .line 51
    .line 52
    move-result v5

    .line 53
    invoke-direct {v2, v1, v3, v4, v5}, Lioc;-><init>(Ljava/lang/String;Ljava/lang/String;II)V

    .line 54
    .line 55
    .line 56
    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 57
    .line 58
    .line 59
    goto :goto_2

    .line 60
    :cond_0
    invoke-static {v3}, Ljava/lang/Character;->charCount(I)I

    .line 61
    .line 62
    .line 63
    move-result v3

    .line 64
    add-int/2addr v2, v3

    .line 65
    goto :goto_1

    .line 66
    :cond_1
    :goto_2
    goto :goto_0

    .line 67
    :cond_2
    return-object v0
.end method

.method static i(Ljava/lang/String;Ljava/lang/String;)Z
    .locals 1

    .line 1
    invoke-static {p0}, Liod;->g(Ljava/lang/String;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p1}, Liod;->g(Ljava/lang/String;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0, p1}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    if-eqz p0, :cond_0

    .line 20
    .line 21
    const/4 p0, 0x1

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 p0, 0x0

    .line 24
    :goto_0
    return p0
.end method

.method static j(Ljava/lang/String;Ljava/lang/String;)Z
    .locals 5

    .line 1
    sget-object v0, Liod;->b:Laebf;

    .line 2
    .line 3
    invoke-static {p0, p1, v0}, Liod;->k(Ljava/lang/String;Ljava/lang/String;Laebf;)I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    const p1, 0x7fffffff

    .line 8
    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    if-eq p0, p1, :cond_1

    .line 12
    .line 13
    const/4 p1, 0x1

    .line 14
    if-eqz p0, :cond_0

    .line 15
    .line 16
    sget-object v1, Linh;->i:Lomh;

    .line 17
    .line 18
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    check-cast v1, Ljava/lang/Long;

    .line 23
    .line 24
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 25
    .line 26
    .line 27
    move-result-wide v1

    .line 28
    const-wide/16 v3, 0x0

    .line 29
    .line 30
    cmp-long v3, v1, v3

    .line 31
    .line 32
    if-lez v3, :cond_1

    .line 33
    .line 34
    int-to-long v3, p0

    .line 35
    cmp-long p0, v3, v1

    .line 36
    .line 37
    if-gtz p0, :cond_1

    .line 38
    .line 39
    :cond_0
    move v0, p1

    .line 40
    :cond_1
    return v0
.end method

.method private static k(Ljava/lang/String;Ljava/lang/String;Laebf;)I
    .locals 10

    .line 1
    invoke-static {p0}, Liod;->g(Ljava/lang/String;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p1}, Liod;->g(Ljava/lang/String;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_5

    .line 14
    .line 15
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-nez v0, :cond_5

    .line 20
    .line 21
    invoke-virtual {p0, p1}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    const/4 v1, 0x0

    .line 26
    if-nez v0, :cond_6

    .line 27
    .line 28
    invoke-static {p0, p2, v1}, Liod;->l(Ljava/lang/String;Laebf;Z)Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    invoke-static {p1, p2, v1}, Liod;->l(Ljava/lang/String;Laebf;Z)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 37
    .line 38
    .line 39
    move-result p2

    .line 40
    const/4 v0, 0x1

    .line 41
    add-int/2addr p2, v0

    .line 42
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 43
    .line 44
    .line 45
    move-result v2

    .line 46
    add-int/2addr v2, v0

    .line 47
    const/4 v3, 0x2

    .line 48
    new-array v3, v3, [I

    .line 49
    .line 50
    aput v2, v3, v0

    .line 51
    .line 52
    aput p2, v3, v1

    .line 53
    .line 54
    sget-object p2, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 55
    .line 56
    invoke-static {p2, v3}, Ljava/lang/reflect/Array;->newInstance(Ljava/lang/Class;[I)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object p2

    .line 60
    check-cast p2, [[I

    .line 61
    .line 62
    move v2, v1

    .line 63
    :goto_0
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 64
    .line 65
    .line 66
    move-result v3

    .line 67
    if-gt v2, v3, :cond_0

    .line 68
    .line 69
    aget-object v3, p2, v2

    .line 70
    .line 71
    aput v2, v3, v1

    .line 72
    .line 73
    add-int/lit8 v2, v2, 0x1

    .line 74
    .line 75
    goto :goto_0

    .line 76
    :cond_0
    move v2, v1

    .line 77
    :goto_1
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 78
    .line 79
    .line 80
    move-result v3

    .line 81
    if-gt v2, v3, :cond_1

    .line 82
    .line 83
    aget-object v3, p2, v1

    .line 84
    .line 85
    aput v2, v3, v2

    .line 86
    .line 87
    add-int/lit8 v2, v2, 0x1

    .line 88
    .line 89
    goto :goto_1

    .line 90
    :cond_1
    move v2, v0

    .line 91
    :goto_2
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 92
    .line 93
    .line 94
    move-result v3

    .line 95
    if-gt v2, v3, :cond_4

    .line 96
    .line 97
    move v3, v0

    .line 98
    :goto_3
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 99
    .line 100
    .line 101
    move-result v4

    .line 102
    if-gt v3, v4, :cond_3

    .line 103
    .line 104
    add-int/lit8 v4, v2, -0x1

    .line 105
    .line 106
    invoke-virtual {p0, v4}, Ljava/lang/String;->charAt(I)C

    .line 107
    .line 108
    .line 109
    move-result v5

    .line 110
    add-int/lit8 v6, v3, -0x1

    .line 111
    .line 112
    invoke-virtual {p1, v6}, Ljava/lang/String;->charAt(I)C

    .line 113
    .line 114
    .line 115
    move-result v7

    .line 116
    if-ne v5, v7, :cond_2

    .line 117
    .line 118
    move v5, v1

    .line 119
    goto :goto_4

    .line 120
    :cond_2
    move v5, v0

    .line 121
    :goto_4
    aget-object v7, p2, v2

    .line 122
    .line 123
    aget-object v8, p2, v4

    .line 124
    .line 125
    aget v8, v8, v3

    .line 126
    .line 127
    add-int/2addr v8, v0

    .line 128
    aget v9, v7, v6

    .line 129
    .line 130
    add-int/2addr v9, v0

    .line 131
    invoke-static {v8, v9}, Ljava/lang/Math;->min(II)I

    .line 132
    .line 133
    .line 134
    move-result v8

    .line 135
    aget-object v4, p2, v4

    .line 136
    .line 137
    aget v4, v4, v6

    .line 138
    .line 139
    add-int/2addr v4, v5

    .line 140
    invoke-static {v8, v4}, Ljava/lang/Math;->min(II)I

    .line 141
    .line 142
    .line 143
    move-result v4

    .line 144
    aput v4, v7, v3

    .line 145
    .line 146
    add-int/lit8 v3, v3, 0x1

    .line 147
    .line 148
    goto :goto_3

    .line 149
    :cond_3
    add-int/lit8 v2, v2, 0x1

    .line 150
    .line 151
    goto :goto_2

    .line 152
    :cond_4
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 153
    .line 154
    .line 155
    move-result p0

    .line 156
    aget-object p0, p2, p0

    .line 157
    .line 158
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 159
    .line 160
    .line 161
    move-result p1

    .line 162
    aget v1, p0, p1

    .line 163
    .line 164
    goto :goto_5

    .line 165
    :cond_5
    const v1, 0x7fffffff

    .line 166
    .line 167
    .line 168
    :cond_6
    :goto_5
    return v1
.end method

.method private static l(Ljava/lang/String;Laebf;Z)Ljava/lang/String;
    .locals 23

    move-object/from16 v0, p1

    .line 1
    invoke-static/range {p0 .. p0}, Liod;->g(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    .line 2
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    move-result v2

    if-nez v2, :cond_76

    if-eqz v1, :cond_0

    .line 3
    :try_start_0
    invoke-virtual {v1}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v2

    .line 4
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    move-result v3

    if-eqz v3, :cond_1

    :cond_0
    const/4 v2, 0x0

    goto :goto_0

    :cond_1
    sget-object v3, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 5
    invoke-virtual {v2, v3}, Ljava/lang/String;->toUpperCase(Ljava/util/Locale;)Ljava/lang/String;

    move-result-object v2

    :goto_0
    if-nez v2, :cond_2

    const/4 v0, 0x0

    goto/16 :goto_1c

    :cond_2
    const/16 v3, 0x57

    .line 6
    invoke-virtual {v2, v3}, Ljava/lang/String;->indexOf(I)I

    move-result v3

    const/16 v4, 0x4b

    if-gez v3, :cond_3

    invoke-virtual {v2, v4}, Ljava/lang/String;->indexOf(I)I

    move-result v3

    if-gez v3, :cond_3

    const-string v3, "CZ"

    .line 7
    invoke-virtual {v2, v3}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v3

    if-nez v3, :cond_3

    const-string v3, "WITZ"

    invoke-virtual {v2, v3}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v3

    if-nez v3, :cond_3

    const/4 v3, 0x0

    goto :goto_1

    :cond_3
    const/4 v3, 0x1

    :goto_1
    sget-object v7, Laebf;->a:[Ljava/lang/String;

    const/4 v8, 0x0

    :goto_2
    const/4 v9, 0x5

    if-ge v8, v9, :cond_5

    aget-object v10, v7, v8

    .line 8
    invoke-virtual {v2, v10}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v10

    if-eqz v10, :cond_4

    const/4 v7, 0x1

    goto :goto_3

    :cond_4
    add-int/lit8 v8, v8, 0x1

    goto :goto_2

    :cond_5
    const/4 v7, 0x0

    :goto_3
    iget v8, v0, Laebf;->e:I

    .line 9
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    new-instance v10, Ljava/lang/StringBuilder;

    iget v11, v0, Laebf;->e:I

    .line 10
    invoke-direct {v10, v11}, Ljava/lang/StringBuilder;-><init>(I)V

    new-instance v11, Ljava/lang/StringBuilder;

    iget v0, v0, Laebf;->e:I

    .line 11
    invoke-direct {v11, v0}, Ljava/lang/StringBuilder;-><init>(I)V

    .line 12
    :goto_4
    invoke-virtual {v10}, Ljava/lang/StringBuilder;->length()I

    move-result v0

    if-lt v0, v8, :cond_6

    invoke-virtual {v11}, Ljava/lang/StringBuilder;->length()I

    move-result v0

    if-ge v0, v8, :cond_73

    :cond_6
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    move-result v0

    add-int/lit8 v0, v0, -0x1

    if-gt v7, v0, :cond_73

    .line 13
    invoke-virtual {v2, v7}, Ljava/lang/String;->charAt(I)C

    move-result v0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    const/16 v12, 0xc7

    const/16 v13, 0x53

    if-eq v0, v12, :cond_71

    const/16 v12, 0xd1

    if-eq v0, v12, :cond_70

    const-string v15, "I"

    const/16 v14, 0x54

    const-string v4, "E"

    const/16 v9, 0x48

    const/16 v5, 0x4a

    const/4 v12, 0x3

    const/4 v6, 0x2

    packed-switch v0, :pswitch_data_0

    goto/16 :goto_1a

    :pswitch_0
    add-int/lit8 v0, v7, 0x1

    .line 14
    :try_start_1
    invoke-static {v2, v0}, Laebf;->b(Ljava/lang/String;I)C

    move-result v4

    if-ne v4, v9, :cond_7

    .line 15
    invoke-static {v5, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_17

    :cond_7
    const-string v4, "ZO"

    const-string v5, "ZI"

    const-string v9, "ZA"

    filled-new-array {v4, v5, v9}, [Ljava/lang/String;

    move-result-object v4

    .line 16
    invoke-static {v2, v0, v6, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v4

    if-nez v4, :cond_9

    if-eqz v3, :cond_8

    if-lez v7, :cond_8

    add-int/lit8 v4, v7, -0x1

    .line 17
    invoke-static {v2, v4}, Laebf;->b(Ljava/lang/String;I)C

    move-result v4

    if-ne v4, v14, :cond_9

    .line 18
    :cond_8
    invoke-static {v13, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto :goto_5

    .line 19
    :cond_9
    const-string v4, "S"

    const-string v5, "TS"

    .line 20
    invoke-static {v4, v5, v10, v11, v8}, Lzzr;->g(Ljava/lang/String;Ljava/lang/String;Ljava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    .line 21
    :goto_5
    invoke-static {v2, v0}, Laebf;->b(Ljava/lang/String;I)C

    move-result v4

    const/16 v5, 0x5a

    if-ne v4, v5, :cond_6e

    goto/16 :goto_17

    :pswitch_1
    if-nez v7, :cond_a

    .line 22
    invoke-static {v13, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_7

    :cond_a
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    move-result v0

    add-int/lit8 v0, v0, -0x1

    if-ne v7, v0, :cond_b

    add-int/lit8 v0, v7, -0x3

    const-string v4, "IAU"

    const-string v5, "EAU"

    filled-new-array {v4, v5}, [Ljava/lang/String;

    move-result-object v4

    .line 23
    invoke-static {v2, v0, v12, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_c

    add-int/lit8 v0, v7, -0x2

    const-string v4, "AU"

    const-string v5, "OU"

    filled-new-array {v4, v5}, [Ljava/lang/String;

    move-result-object v4

    .line 24
    invoke-static {v2, v0, v6, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_c

    :cond_b
    const-string v0, "KS"

    .line 25
    invoke-static {v0, v10, v11, v8}, Lzzr;->h(Ljava/lang/String;Ljava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    :cond_c
    add-int/lit8 v0, v7, 0x1

    const-string v4, "C"

    const-string v5, "X"

    filled-new-array {v4, v5}, [Ljava/lang/String;

    move-result-object v4

    const/4 v5, 0x1

    .line 26
    invoke-static {v2, v0, v5, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v4

    if-eqz v4, :cond_6e

    goto/16 :goto_17

    .line 27
    :pswitch_2
    const-string v0, "WR"

    filled-new-array {v0}, [Ljava/lang/String;

    move-result-object v0

    .line 28
    invoke-static {v2, v7, v6, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_d

    const/16 v0, 0x52

    .line 29
    invoke-static {v0, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_17

    :cond_d
    if-nez v7, :cond_10

    const/4 v5, 0x1

    .line 30
    invoke-static {v2, v5}, Laebf;->b(Ljava/lang/String;I)C

    move-result v0

    invoke-static {v0}, Laebf;->c(C)Z

    move-result v0

    if-nez v0, :cond_e

    const-string v0, "WH"

    filled-new-array {v0}, [Ljava/lang/String;

    move-result-object v0

    const/4 v4, 0x0

    .line 31
    invoke-static {v2, v4, v6, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_e

    const/4 v7, 0x0

    goto :goto_6

    :cond_e
    const/4 v5, 0x1

    .line 32
    invoke-static {v2, v5}, Laebf;->b(Ljava/lang/String;I)C

    move-result v0

    invoke-static {v0}, Laebf;->c(C)Z

    move-result v0

    if-eqz v0, :cond_f

    const/16 v0, 0x41

    const/16 v4, 0x46

    .line 33
    invoke-static {v0, v4, v10, v11, v8}, Lzzr;->i(CCLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_7

    :cond_f
    const/16 v0, 0x41

    .line 34
    invoke-static {v0, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_7

    :cond_10
    :goto_6
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    move-result v0

    add-int/lit8 v0, v0, -0x1

    if-ne v7, v0, :cond_11

    add-int/lit8 v0, v7, -0x1

    .line 35
    invoke-static {v2, v0}, Laebf;->b(Ljava/lang/String;I)C

    move-result v0

    invoke-static {v0}, Laebf;->c(C)Z

    move-result v0

    if-nez v0, :cond_12

    :cond_11
    add-int/lit8 v0, v7, -0x1

    const-string v4, "EWSKI"

    const-string v5, "EWSKY"

    const-string v6, "OWSKI"

    const-string v9, "OWSKY"

    filled-new-array {v4, v5, v6, v9}, [Ljava/lang/String;

    move-result-object v4

    const/4 v5, 0x5

    .line 36
    invoke-static {v2, v0, v5, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_12

    const-string v0, "SCH"

    filled-new-array {v0}, [Ljava/lang/String;

    move-result-object v0

    const/4 v4, 0x0

    .line 37
    invoke-static {v2, v4, v12, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_12

    .line 38
    const-string v0, "WICZ"

    const-string v4, "WITZ"

    filled-new-array {v0, v4}, [Ljava/lang/String;

    move-result-object v0

    const/4 v4, 0x4

    .line 39
    invoke-static {v2, v7, v4, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_72

    const-string v0, "TS"

    const-string v4, "FX"

    .line 40
    invoke-static {v0, v4, v10, v11, v8}, Lzzr;->g(Ljava/lang/String;Ljava/lang/String;Ljava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    add-int/lit8 v7, v7, 0x4

    goto/16 :goto_1b

    :cond_12
    const/16 v4, 0x46

    .line 41
    invoke-static {v4, v11, v8}, Lzzr;->b(CLjava/lang/StringBuilder;I)V

    goto/16 :goto_1a

    :pswitch_3
    const/16 v4, 0x46

    .line 42
    invoke-static {v4, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    add-int/lit8 v0, v7, 0x1

    .line 43
    invoke-static {v2, v0}, Laebf;->b(Ljava/lang/String;I)C

    move-result v4

    const/16 v5, 0x56

    if-ne v4, v5, :cond_6e

    goto/16 :goto_17

    .line 44
    :pswitch_4
    const-string v0, "TION"

    filled-new-array {v0}, [Ljava/lang/String;

    move-result-object v0

    const/4 v4, 0x4

    .line 45
    invoke-static {v2, v7, v4, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_15

    const-string v0, "TIA"

    const-string v4, "TCH"

    filled-new-array {v0, v4}, [Ljava/lang/String;

    move-result-object v0

    invoke-static {v2, v7, v12, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_15

    .line 46
    const-string v0, "TH"

    filled-new-array {v0}, [Ljava/lang/String;

    move-result-object v0

    .line 47
    invoke-static {v2, v7, v6, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_13

    const-string v0, "TTH"

    filled-new-array {v0}, [Ljava/lang/String;

    move-result-object v0

    invoke-static {v2, v7, v12, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_13

    .line 48
    invoke-static {v14, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    add-int/lit8 v0, v7, 0x1

    const-string v4, "T"

    const-string v5, "D"

    filled-new-array {v4, v5}, [Ljava/lang/String;

    move-result-object v4

    const/4 v5, 0x1

    .line 49
    invoke-static {v2, v0, v5, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v4

    if-eqz v4, :cond_6e

    goto/16 :goto_17

    :cond_13
    add-int/lit8 v7, v7, 0x2

    .line 50
    const-string v0, "OM"

    const-string v4, "AM"

    filled-new-array {v0, v4}, [Ljava/lang/String;

    move-result-object v0

    .line 51
    invoke-static {v2, v7, v6, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_14

    const-string v0, "VAN "

    const-string v4, "VON "

    filled-new-array {v0, v4}, [Ljava/lang/String;

    move-result-object v0

    const/4 v4, 0x4

    const/4 v5, 0x0

    .line 52
    invoke-static {v2, v5, v4, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_14

    const-string v0, "SCH"

    filled-new-array {v0}, [Ljava/lang/String;

    move-result-object v0

    .line 53
    invoke-static {v2, v5, v12, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_14

    const/16 v0, 0x30

    .line 54
    invoke-static {v0, v14, v10, v11, v8}, Lzzr;->i(CCLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_1b

    .line 55
    :cond_14
    invoke-static {v14, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_1b

    :cond_15
    const/16 v0, 0x58

    .line 56
    invoke-static {v0, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_16

    :pswitch_5
    add-int/lit8 v0, v7, -0x1

    .line 57
    const-string v5, "ISL"

    const-string v14, "YSL"

    filled-new-array {v5, v14}, [Ljava/lang/String;

    move-result-object v5

    .line 58
    invoke-static {v2, v0, v12, v5}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_72

    if-nez v7, :cond_17

    const-string v0, "SUGAR"

    filled-new-array {v0}, [Ljava/lang/String;

    move-result-object v0

    const/4 v5, 0x5

    const/4 v7, 0x0

    .line 59
    invoke-static {v2, v7, v5, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_16

    const/16 v0, 0x58

    .line 60
    invoke-static {v0, v13, v10, v11, v8}, Lzzr;->i(CCLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    :goto_7
    const/4 v7, 0x1

    goto/16 :goto_1b

    :cond_16
    const/4 v7, 0x0

    :cond_17
    const-string v0, "SH"

    filled-new-array {v0}, [Ljava/lang/String;

    move-result-object v0

    .line 61
    invoke-static {v2, v7, v6, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_19

    add-int/lit8 v0, v7, 0x1

    const-string v4, "HEIM"

    const-string v5, "HOEK"

    const-string v6, "HOLM"

    const-string v9, "HOLZ"

    filled-new-array {v4, v5, v6, v9}, [Ljava/lang/String;

    move-result-object v4

    const/4 v5, 0x4

    .line 62
    invoke-static {v2, v0, v5, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_18

    .line 63
    invoke-static {v13, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_17

    :cond_18
    const/16 v0, 0x58

    .line 64
    invoke-static {v0, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_17

    :cond_19
    const-string v0, "SIO"

    const-string v5, "SIA"

    filled-new-array {v0, v5}, [Ljava/lang/String;

    move-result-object v0

    .line 65
    invoke-static {v2, v7, v12, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_25

    const-string v0, "SIAN"

    filled-new-array {v0}, [Ljava/lang/String;

    move-result-object v0

    const/4 v5, 0x4

    invoke-static {v2, v7, v5, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_25

    if-nez v7, :cond_1a

    .line 66
    const-string v0, "M"

    const-string v5, "N"

    const-string v7, "L"

    const-string v14, "W"

    filled-new-array {v0, v5, v7, v14}, [Ljava/lang/String;

    move-result-object v0

    const/4 v5, 0x1

    .line 67
    invoke-static {v2, v5, v5, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    const/4 v7, 0x0

    if-nez v0, :cond_1b

    :cond_1a
    add-int/lit8 v0, v7, 0x1

    const-string v5, "Z"

    filled-new-array {v5}, [Ljava/lang/String;

    move-result-object v5

    const/4 v14, 0x1

    .line 68
    invoke-static {v2, v0, v14, v5}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v5

    if-eqz v5, :cond_1c

    :cond_1b
    const/16 v0, 0x58

    .line 69
    invoke-static {v13, v0, v10, v11, v8}, Lzzr;->i(CCLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    add-int/lit8 v0, v7, 0x1

    const-string v4, "Z"

    filled-new-array {v4}, [Ljava/lang/String;

    move-result-object v4

    const/4 v5, 0x1

    .line 70
    invoke-static {v2, v0, v5, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v4

    if-eqz v4, :cond_6e

    goto/16 :goto_17

    :cond_1c
    const-string v5, "SC"

    filled-new-array {v5}, [Ljava/lang/String;

    move-result-object v5

    .line 71
    invoke-static {v2, v7, v6, v5}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v5

    if-eqz v5, :cond_23

    add-int/lit8 v0, v7, 0x2

    .line 72
    invoke-static {v2, v0}, Laebf;->b(Ljava/lang/String;I)C

    move-result v5

    if-ne v5, v9, :cond_21

    add-int/lit8 v0, v7, 0x3

    const-string v17, "OO"

    const-string v18, "ER"

    const-string v19, "EN"

    const-string v20, "UY"

    const-string v21, "ED"

    const-string v22, "EM"

    filled-new-array/range {v17 .. v22}, [Ljava/lang/String;

    move-result-object v4

    .line 73
    invoke-static {v2, v0, v6, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v4

    if-eqz v4, :cond_1e

    const-string v4, "ER"

    const-string v5, "EN"

    filled-new-array {v4, v5}, [Ljava/lang/String;

    move-result-object v4

    .line 74
    invoke-static {v2, v0, v6, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_1d

    const-string v0, "X"

    const-string v4, "SK"

    .line 75
    invoke-static {v0, v4, v10, v11, v8}, Lzzr;->g(Ljava/lang/String;Ljava/lang/String;Ljava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_14

    :cond_1d
    const-string v0, "SK"

    .line 76
    invoke-static {v0, v10, v11, v8}, Lzzr;->h(Ljava/lang/String;Ljava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_14

    :cond_1e
    if-nez v7, :cond_20

    .line 77
    invoke-static {v2, v12}, Laebf;->b(Ljava/lang/String;I)C

    move-result v0

    invoke-static {v0}, Laebf;->c(C)Z

    move-result v0

    if-nez v0, :cond_1f

    invoke-static {v2, v12}, Laebf;->b(Ljava/lang/String;I)C

    move-result v0

    const/16 v4, 0x57

    if-eq v0, v4, :cond_1f

    const/16 v0, 0x58

    .line 78
    invoke-static {v0, v13, v10, v11, v8}, Lzzr;->i(CCLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    const/4 v7, 0x0

    goto/16 :goto_14

    :cond_1f
    const/16 v0, 0x58

    const/4 v7, 0x0

    goto :goto_8

    :cond_20
    const/16 v0, 0x58

    .line 79
    :goto_8
    invoke-static {v0, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_14

    :cond_21
    const-string v5, "Y"

    filled-new-array {v15, v4, v5}, [Ljava/lang/String;

    move-result-object v4

    const/4 v5, 0x1

    .line 80
    invoke-static {v2, v0, v5, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_22

    .line 81
    invoke-static {v13, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_14

    :cond_22
    const-string v0, "SK"

    .line 82
    invoke-static {v0, v10, v11, v8}, Lzzr;->h(Ljava/lang/String;Ljava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_14

    :cond_23
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    move-result v4

    add-int/lit8 v4, v4, -0x1

    if-ne v7, v4, :cond_24

    add-int/lit8 v4, v7, -0x2

    const-string v5, "AI"

    const-string v9, "OI"

    filled-new-array {v5, v9}, [Ljava/lang/String;

    move-result-object v5

    .line 83
    invoke-static {v2, v4, v6, v5}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v4

    if-eqz v4, :cond_24

    .line 84
    invoke-static {v13, v11, v8}, Lzzr;->b(CLjava/lang/StringBuilder;I)V

    goto :goto_9

    .line 85
    :cond_24
    invoke-static {v13, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    .line 86
    :goto_9
    const-string v4, "S"

    const-string v5, "Z"

    filled-new-array {v4, v5}, [Ljava/lang/String;

    move-result-object v4

    const/4 v5, 0x1

    .line 87
    invoke-static {v2, v0, v5, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v4

    if-eqz v4, :cond_6e

    goto/16 :goto_17

    :cond_25
    if-eqz v3, :cond_26

    .line 88
    invoke-static {v13, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_16

    :cond_26
    const/16 v0, 0x58

    .line 89
    invoke-static {v13, v0, v10, v11, v8}, Lzzr;->i(CCLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_16

    .line 90
    :pswitch_6
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    move-result v0

    add-int/lit8 v0, v0, -0x1

    if-ne v7, v0, :cond_27

    if-nez v3, :cond_27

    add-int/lit8 v0, v7, -0x2

    const-string v4, "IE"

    filled-new-array {v4}, [Ljava/lang/String;

    move-result-object v4

    .line 91
    invoke-static {v2, v0, v6, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_27

    add-int/lit8 v0, v7, -0x4

    const-string v4, "ME"

    const-string v5, "MA"

    filled-new-array {v4, v5}, [Ljava/lang/String;

    move-result-object v4

    .line 92
    invoke-static {v2, v0, v6, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_27

    const/16 v0, 0x52

    .line 93
    invoke-static {v0, v11, v8}, Lzzr;->b(CLjava/lang/StringBuilder;I)V

    const/16 v0, 0x52

    goto :goto_a

    :cond_27
    const/16 v0, 0x52

    .line 94
    invoke-static {v0, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    :goto_a
    add-int/lit8 v4, v7, 0x1

    .line 95
    invoke-static {v2, v4}, Laebf;->b(Ljava/lang/String;I)C

    move-result v5

    if-ne v5, v0, :cond_2e

    goto/16 :goto_17

    :pswitch_7
    const/16 v0, 0x4b

    .line 96
    invoke-static {v0, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    add-int/lit8 v0, v7, 0x1

    .line 97
    invoke-static {v2, v0}, Laebf;->b(Ljava/lang/String;I)C

    move-result v4

    const/16 v5, 0x51

    if-ne v4, v5, :cond_6e

    goto/16 :goto_17

    :pswitch_8
    add-int/lit8 v0, v7, 0x1

    .line 98
    invoke-static {v2, v0}, Laebf;->b(Ljava/lang/String;I)C

    move-result v4

    if-ne v4, v9, :cond_28

    const/16 v4, 0x46

    .line 99
    invoke-static {v4, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_17

    :cond_28
    const/16 v4, 0x50

    .line 100
    invoke-static {v4, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    const-string v4, "P"

    const-string v5, "B"

    filled-new-array {v4, v5}, [Ljava/lang/String;

    move-result-object v4

    const/4 v5, 0x1

    .line 101
    invoke-static {v2, v0, v5, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v4

    if-eqz v4, :cond_6e

    goto/16 :goto_17

    :pswitch_9
    const/16 v0, 0x4e

    .line 102
    invoke-static {v0, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    add-int/lit8 v4, v7, 0x1

    .line 103
    invoke-static {v2, v4}, Laebf;->b(Ljava/lang/String;I)C

    move-result v5

    if-ne v5, v0, :cond_2e

    goto/16 :goto_17

    :pswitch_a
    const/16 v0, 0x4d

    .line 104
    invoke-static {v0, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    add-int/lit8 v0, v7, 0x1

    .line 105
    invoke-static {v2, v0}, Laebf;->b(Ljava/lang/String;I)C

    move-result v4

    const/16 v5, 0x4d

    if-eq v4, v5, :cond_6d

    add-int/lit8 v4, v7, -0x1

    const-string v5, "UMB"

    filled-new-array {v5}, [Ljava/lang/String;

    move-result-object v5

    .line 106
    invoke-static {v2, v4, v12, v5}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v4

    if-eqz v4, :cond_6e

    invoke-virtual {v2}, Ljava/lang/String;->length()I

    move-result v4

    add-int/lit8 v5, v7, 0x2

    add-int/lit8 v4, v4, -0x1

    if-eq v0, v4, :cond_6d

    const-string v4, "ER"

    filled-new-array {v4}, [Ljava/lang/String;

    move-result-object v4

    .line 107
    invoke-static {v2, v5, v6, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v4

    if-nez v4, :cond_6d

    goto/16 :goto_18

    :pswitch_b
    add-int/lit8 v0, v7, 0x1

    .line 108
    invoke-static {v2, v0}, Laebf;->b(Ljava/lang/String;I)C

    move-result v4

    const/16 v5, 0x4c

    if-eq v4, v5, :cond_29

    .line 109
    invoke-static {v5, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_18

    :cond_29
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    move-result v0

    add-int/lit8 v0, v0, -0x3

    if-ne v7, v0, :cond_2a

    add-int/lit8 v0, v7, -0x1

    const-string v4, "ILLO"

    const-string v9, "ILLA"

    const-string v12, "ALLE"

    filled-new-array {v4, v9, v12}, [Ljava/lang/String;

    move-result-object v4

    const/4 v9, 0x4

    .line 110
    invoke-static {v2, v0, v9, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_2d

    .line 111
    :cond_2a
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    move-result v0

    add-int/lit8 v0, v0, -0x2

    const-string v4, "AS"

    const-string v9, "OS"

    filled-new-array {v4, v9}, [Ljava/lang/String;

    move-result-object v4

    .line 112
    invoke-static {v2, v0, v6, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_2b

    invoke-virtual {v2}, Ljava/lang/String;->length()I

    move-result v0

    add-int/lit8 v0, v0, -0x1

    const-string v4, "A"

    const-string v6, "O"

    filled-new-array {v4, v6}, [Ljava/lang/String;

    move-result-object v4

    const/4 v14, 0x1

    .line 113
    invoke-static {v2, v0, v14, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_2c

    :cond_2b
    add-int/lit8 v0, v7, -0x1

    const-string v4, "ALLE"

    filled-new-array {v4}, [Ljava/lang/String;

    move-result-object v4

    const/4 v9, 0x4

    .line 114
    invoke-static {v2, v0, v9, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_2d

    .line 115
    :cond_2c
    invoke-static {v5, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_17

    .line 116
    :cond_2d
    invoke-static {v5, v10, v8}, Lzzr;->d(CLjava/lang/StringBuilder;I)V

    goto/16 :goto_17

    :pswitch_c
    const/16 v0, 0x4b

    .line 117
    invoke-static {v0, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    add-int/lit8 v4, v7, 0x1

    .line 118
    invoke-static {v2, v4}, Laebf;->b(Ljava/lang/String;I)C

    move-result v5

    if-eq v5, v0, :cond_6d

    :cond_2e
    move v7, v4

    goto/16 :goto_1b

    .line 119
    :pswitch_d
    const-string v0, "JOSE"

    filled-new-array {v0}, [Ljava/lang/String;

    move-result-object v0

    const/4 v4, 0x4

    .line 120
    invoke-static {v2, v7, v4, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_35

    const-string v0, "SAN "

    filled-new-array {v0}, [Ljava/lang/String;

    move-result-object v0

    const/4 v6, 0x0

    invoke-static {v2, v6, v4, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_35

    if-nez v7, :cond_30

    .line 121
    const-string v0, "JOSE"

    filled-new-array {v0}, [Ljava/lang/String;

    move-result-object v0

    .line 122
    invoke-static {v2, v6, v4, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_2f

    const/16 v0, 0x41

    .line 123
    invoke-static {v5, v0, v10, v11, v8}, Lzzr;->i(CCLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    const/4 v7, 0x0

    goto :goto_b

    :cond_2f
    const/4 v7, 0x0

    :cond_30
    add-int/lit8 v0, v7, -0x1

    .line 124
    invoke-static {v2, v0}, Laebf;->b(Ljava/lang/String;I)C

    move-result v4

    invoke-static {v4}, Laebf;->c(C)Z

    move-result v4

    if-eqz v4, :cond_32

    if-nez v3, :cond_32

    add-int/lit8 v4, v7, 0x1

    .line 125
    invoke-static {v2, v4}, Laebf;->b(Ljava/lang/String;I)C

    move-result v6

    const/16 v12, 0x41

    if-eq v6, v12, :cond_31

    invoke-static {v2, v4}, Laebf;->b(Ljava/lang/String;I)C

    move-result v4

    const/16 v6, 0x4f

    if-ne v4, v6, :cond_32

    .line 126
    :cond_31
    invoke-static {v5, v9, v10, v11, v8}, Lzzr;->i(CCLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto :goto_b

    :cond_32
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    move-result v4

    add-int/lit8 v4, v4, -0x1

    if-ne v7, v4, :cond_33

    const/16 v0, 0x20

    .line 127
    invoke-static {v5, v0, v10, v11, v8}, Lzzr;->i(CCLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto :goto_b

    :cond_33
    add-int/lit8 v4, v7, 0x1

    sget-object v6, Laebf;->d:[Ljava/lang/String;

    const/4 v14, 0x1

    .line 128
    invoke-static {v2, v4, v14, v6}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v4

    if-nez v4, :cond_34

    const-string v4, "S"

    const-string v6, "K"

    const-string v9, "L"

    filled-new-array {v4, v6, v9}, [Ljava/lang/String;

    move-result-object v4

    .line 129
    invoke-static {v2, v0, v14, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_34

    .line 130
    invoke-static {v5, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    :cond_34
    :goto_b
    add-int/lit8 v0, v7, 0x1

    .line 131
    invoke-static {v2, v0}, Laebf;->b(Ljava/lang/String;I)C

    move-result v4

    if-ne v4, v5, :cond_6e

    goto/16 :goto_17

    :cond_35
    if-nez v7, :cond_36

    const/4 v4, 0x4

    .line 132
    invoke-static {v2, v4}, Laebf;->b(Ljava/lang/String;I)C

    move-result v0

    const/16 v6, 0x20

    const/4 v7, 0x0

    if-eq v0, v6, :cond_37

    goto :goto_c

    :cond_36
    const/4 v4, 0x4

    :goto_c
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    move-result v0

    if-eq v0, v4, :cond_37

    const-string v0, "SAN "

    filled-new-array {v0}, [Ljava/lang/String;

    move-result-object v0

    const/4 v6, 0x0

    .line 133
    invoke-static {v2, v6, v4, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_37

    .line 134
    invoke-static {v5, v9, v10, v11, v8}, Lzzr;->i(CCLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_19

    .line 135
    :cond_37
    invoke-static {v9, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_19

    :pswitch_e
    if-eqz v7, :cond_38

    add-int/lit8 v0, v7, -0x1

    .line 136
    invoke-static {v2, v0}, Laebf;->b(Ljava/lang/String;I)C

    move-result v0

    invoke-static {v0}, Laebf;->c(C)Z

    move-result v0

    if-eqz v0, :cond_72

    :cond_38
    add-int/lit8 v0, v7, 0x1

    .line 137
    invoke-static {v2, v0}, Laebf;->b(Ljava/lang/String;I)C

    move-result v0

    invoke-static {v0}, Laebf;->c(C)Z

    move-result v0

    if-eqz v0, :cond_72

    .line 138
    invoke-static {v9, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_17

    :pswitch_f
    add-int/lit8 v0, v7, 0x1

    .line 139
    invoke-static {v2, v0}, Laebf;->b(Ljava/lang/String;I)C

    move-result v13

    if-ne v13, v9, :cond_40

    if-lez v7, :cond_39

    add-int/lit8 v0, v7, -0x1

    .line 140
    invoke-static {v2, v0}, Laebf;->b(Ljava/lang/String;I)C

    move-result v0

    invoke-static {v0}, Laebf;->c(C)Z

    move-result v0

    if-nez v0, :cond_39

    const/16 v0, 0x4b

    .line 141
    invoke-static {v0, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_17

    :cond_39
    if-nez v7, :cond_3b

    .line 142
    invoke-static {v2, v6}, Laebf;->b(Ljava/lang/String;I)C

    move-result v0

    const/16 v4, 0x49

    if-ne v0, v4, :cond_3a

    .line 143
    invoke-static {v5, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_11

    :cond_3a
    const/16 v0, 0x4b

    .line 144
    invoke-static {v0, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_11

    :cond_3b
    const/4 v5, 0x1

    if-le v7, v5, :cond_3c

    add-int/lit8 v0, v7, -0x2

    const-string v4, "B"

    const-string v9, "H"

    const-string v13, "D"

    filled-new-array {v4, v9, v13}, [Ljava/lang/String;

    move-result-object v4

    .line 145
    invoke-static {v2, v0, v5, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_6d

    :cond_3c
    if-le v7, v6, :cond_3d

    add-int/lit8 v0, v7, -0x3

    const-string v4, "B"

    const-string v5, "H"

    const-string v9, "D"

    filled-new-array {v4, v5, v9}, [Ljava/lang/String;

    move-result-object v4

    const/4 v5, 0x1

    .line 146
    invoke-static {v2, v0, v5, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_6d

    :cond_3d
    if-le v7, v12, :cond_3e

    add-int/lit8 v0, v7, -0x4

    const-string v4, "B"

    const-string v5, "H"

    filled-new-array {v4, v5}, [Ljava/lang/String;

    move-result-object v4

    const/4 v5, 0x1

    .line 147
    invoke-static {v2, v0, v5, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_6d

    :cond_3e
    if-le v7, v6, :cond_3f

    add-int/lit8 v0, v7, -0x1

    .line 148
    invoke-static {v2, v0}, Laebf;->b(Ljava/lang/String;I)C

    move-result v0

    const/16 v4, 0x55

    if-ne v0, v4, :cond_3f

    add-int/lit8 v0, v7, -0x3

    const-string v4, "C"

    const-string v5, "G"

    const-string v6, "L"

    const-string v9, "R"

    const-string v12, "T"

    filled-new-array {v4, v5, v6, v9, v12}, [Ljava/lang/String;

    move-result-object v4

    const/4 v5, 0x1

    .line 149
    invoke-static {v2, v0, v5, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_3f

    const/16 v4, 0x46

    .line 150
    invoke-static {v4, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_17

    :cond_3f
    if-lez v7, :cond_6d

    add-int/lit8 v0, v7, -0x1

    .line 151
    invoke-static {v2, v0}, Laebf;->b(Ljava/lang/String;I)C

    move-result v0

    const/16 v4, 0x49

    if-eq v0, v4, :cond_6d

    const/16 v0, 0x4b

    .line 152
    invoke-static {v0, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_17

    .line 153
    :cond_40
    invoke-static {v2, v0}, Laebf;->b(Ljava/lang/String;I)C

    move-result v9

    const/16 v13, 0x4e

    if-ne v9, v13, :cond_45

    const/4 v14, 0x1

    if-ne v7, v14, :cond_43

    const/4 v4, 0x0

    .line 154
    invoke-static {v2, v4}, Laebf;->b(Ljava/lang/String;I)C

    move-result v0

    invoke-static {v0}, Laebf;->c(C)Z

    move-result v0

    if-eqz v0, :cond_42

    if-nez v3, :cond_41

    const-string v0, "KN"

    const-string v4, "N"

    .line 155
    invoke-static {v0, v4, v10, v11, v8}, Lzzr;->g(Ljava/lang/String;Ljava/lang/String;Ljava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    const/4 v7, 0x1

    goto :goto_f

    :cond_41
    const/4 v0, 0x1

    goto :goto_d

    :cond_42
    move v0, v3

    :goto_d
    const/4 v7, 0x1

    goto :goto_e

    :cond_43
    move v0, v3

    :goto_e
    add-int/lit8 v4, v7, 0x2

    const-string v5, "EY"

    filled-new-array {v5}, [Ljava/lang/String;

    move-result-object v5

    .line 156
    invoke-static {v2, v4, v6, v5}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v4

    if-nez v4, :cond_44

    add-int/lit8 v4, v7, 0x1

    .line 157
    invoke-static {v2, v4}, Laebf;->b(Ljava/lang/String;I)C

    move-result v4

    const/16 v5, 0x59

    if-eq v4, v5, :cond_44

    if-nez v0, :cond_44

    const-string v0, "N"

    const-string v4, "KN"

    .line 158
    invoke-static {v0, v4, v10, v11, v8}, Lzzr;->g(Ljava/lang/String;Ljava/lang/String;Ljava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto :goto_f

    :cond_44
    const-string v0, "KN"

    .line 159
    invoke-static {v0, v10, v11, v8}, Lzzr;->h(Ljava/lang/String;Ljava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    :goto_f
    add-int/2addr v7, v6

    goto/16 :goto_1b

    :cond_45
    const-string v9, "LI"

    filled-new-array {v9}, [Ljava/lang/String;

    move-result-object v9

    .line 160
    invoke-static {v2, v0, v6, v9}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_46

    if-nez v3, :cond_46

    const-string v0, "KL"

    const-string v4, "L"

    .line 161
    invoke-static {v0, v4, v10, v11, v8}, Lzzr;->g(Ljava/lang/String;Ljava/lang/String;Ljava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_17

    :cond_46
    if-nez v7, :cond_48

    const/4 v14, 0x1

    .line 162
    invoke-static {v2, v14}, Laebf;->b(Ljava/lang/String;I)C

    move-result v0

    const/16 v7, 0x59

    if-eq v0, v7, :cond_47

    sget-object v0, Laebf;->c:[Ljava/lang/String;

    .line 163
    invoke-static {v2, v14, v6, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_47

    const/4 v7, 0x0

    goto :goto_10

    :cond_47
    const/16 v0, 0x4b

    .line 164
    invoke-static {v0, v5, v10, v11, v8}, Lzzr;->i(CCLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_11

    :cond_48
    :goto_10
    add-int/lit8 v0, v7, 0x1

    const-string v9, "ER"

    filled-new-array {v9}, [Ljava/lang/String;

    move-result-object v9

    .line 165
    invoke-static {v2, v0, v6, v9}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v9

    if-nez v9, :cond_49

    .line 166
    invoke-static {v2, v0}, Laebf;->b(Ljava/lang/String;I)C

    move-result v9

    const/16 v13, 0x59

    if-ne v9, v13, :cond_4a

    :cond_49
    const-string v9, "DANGER"

    const-string v13, "RANGER"

    const-string v14, "MANGER"

    filled-new-array {v9, v13, v14}, [Ljava/lang/String;

    move-result-object v9

    const/4 v13, 0x6

    const/4 v14, 0x0

    .line 167
    invoke-static {v2, v14, v13, v9}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v9

    if-nez v9, :cond_4a

    add-int/lit8 v9, v7, -0x1

    filled-new-array {v4, v15}, [Ljava/lang/String;

    move-result-object v13

    const/4 v14, 0x1

    .line 168
    invoke-static {v2, v9, v14, v13}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v13

    if-nez v13, :cond_4a

    const-string v13, "RGY"

    const-string v14, "OGY"

    filled-new-array {v13, v14}, [Ljava/lang/String;

    move-result-object v13

    .line 169
    invoke-static {v2, v9, v12, v13}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v9

    if-nez v9, :cond_4a

    const/16 v9, 0x4b

    .line 170
    invoke-static {v9, v5, v10, v11, v8}, Lzzr;->i(CCLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_17

    :cond_4a
    const-string v9, "Y"

    filled-new-array {v4, v15, v9}, [Ljava/lang/String;

    move-result-object v4

    const/4 v14, 0x1

    .line 171
    invoke-static {v2, v0, v14, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v4

    if-nez v4, :cond_4c

    add-int/lit8 v4, v7, -0x1

    const-string v9, "AGGI"

    const-string v13, "OGGI"

    filled-new-array {v9, v13}, [Ljava/lang/String;

    move-result-object v9

    const/4 v13, 0x4

    .line 172
    invoke-static {v2, v4, v13, v9}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v4

    if-nez v4, :cond_4c

    .line 173
    invoke-static {v2, v0}, Laebf;->b(Ljava/lang/String;I)C

    move-result v4

    const/16 v5, 0x47

    if-ne v4, v5, :cond_4b

    add-int/lit8 v0, v7, 0x2

    :cond_4b
    const/16 v9, 0x4b

    .line 174
    invoke-static {v9, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_18

    .line 175
    :cond_4c
    const-string v4, "VAN "

    const-string v9, "VON "

    filled-new-array {v4, v9}, [Ljava/lang/String;

    move-result-object v4

    const/4 v9, 0x4

    const/4 v14, 0x0

    .line 176
    invoke-static {v2, v14, v9, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v4

    if-nez v4, :cond_4e

    const-string v4, "SCH"

    filled-new-array {v4}, [Ljava/lang/String;

    move-result-object v4

    .line 177
    invoke-static {v2, v14, v12, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v4

    if-nez v4, :cond_4e

    const-string v4, "ET"

    filled-new-array {v4}, [Ljava/lang/String;

    move-result-object v4

    .line 178
    invoke-static {v2, v0, v6, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v4

    if-nez v4, :cond_4e

    .line 179
    const-string v4, "IER"

    filled-new-array {v4}, [Ljava/lang/String;

    move-result-object v4

    .line 180
    invoke-static {v2, v0, v12, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_4d

    .line 181
    invoke-static {v5, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_17

    :cond_4d
    const/16 v0, 0x4b

    .line 182
    invoke-static {v5, v0, v10, v11, v8}, Lzzr;->i(CCLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_17

    :cond_4e
    const/16 v0, 0x4b

    .line 183
    invoke-static {v0, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_17

    :pswitch_10
    const/16 v4, 0x46

    .line 184
    invoke-static {v4, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    add-int/lit8 v0, v7, 0x1

    .line 185
    invoke-static {v2, v0}, Laebf;->b(Ljava/lang/String;I)C

    move-result v5

    if-ne v5, v4, :cond_6e

    goto/16 :goto_17

    .line 186
    :pswitch_11
    const-string v0, "DG"

    filled-new-array {v0}, [Ljava/lang/String;

    move-result-object v0

    .line 187
    invoke-static {v2, v7, v6, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_50

    add-int/lit8 v0, v7, 0x2

    const-string v6, "Y"

    filled-new-array {v15, v4, v6}, [Ljava/lang/String;

    move-result-object v4

    const/4 v14, 0x1

    .line 188
    invoke-static {v2, v0, v14, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v4

    if-eqz v4, :cond_4f

    .line 189
    invoke-static {v5, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_16

    :cond_4f
    const-string v4, "TK"

    .line 190
    invoke-static {v4, v10, v11, v8}, Lzzr;->h(Ljava/lang/String;Ljava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_18

    :cond_50
    const-string v0, "DT"

    const-string v4, "DD"

    filled-new-array {v0, v4}, [Ljava/lang/String;

    move-result-object v0

    .line 191
    invoke-static {v2, v7, v6, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_51

    .line 192
    invoke-static {v14, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_17

    .line 193
    :cond_51
    invoke-static {v14, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_1a

    .line 194
    :pswitch_12
    const-string v0, "CHIA"

    filled-new-array {v0}, [Ljava/lang/String;

    move-result-object v0

    const/4 v9, 0x4

    .line 195
    invoke-static {v2, v7, v9, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_53

    const/4 v5, 0x1

    if-le v7, v5, :cond_54

    add-int/lit8 v0, v7, -0x2

    .line 196
    invoke-static {v2, v0}, Laebf;->b(Ljava/lang/String;I)C

    move-result v5

    invoke-static {v5}, Laebf;->c(C)Z

    move-result v5

    if-nez v5, :cond_54

    add-int/lit8 v5, v7, -0x1

    const-string v9, "ACH"

    filled-new-array {v9}, [Ljava/lang/String;

    move-result-object v9

    .line 197
    invoke-static {v2, v5, v12, v9}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v5

    if-eqz v5, :cond_54

    add-int/lit8 v5, v7, 0x2

    .line 198
    invoke-static {v2, v5}, Laebf;->b(Ljava/lang/String;I)C

    move-result v5

    const/16 v9, 0x49

    if-eq v5, v9, :cond_52

    const/16 v9, 0x45

    if-ne v5, v9, :cond_53

    :cond_52
    const-string v5, "BACHER"

    const-string v9, "MACHER"

    filled-new-array {v5, v9}, [Ljava/lang/String;

    move-result-object v5

    const/4 v9, 0x6

    .line 199
    invoke-static {v2, v0, v9, v5}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_54

    :cond_53
    const/16 v0, 0x4b

    .line 200
    invoke-static {v0, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_17

    :cond_54
    if-nez v7, :cond_56

    const-string v0, "CAESAR"

    filled-new-array {v0}, [Ljava/lang/String;

    move-result-object v0

    const/4 v5, 0x6

    const/4 v14, 0x0

    .line 201
    invoke-static {v2, v14, v5, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_55

    .line 202
    invoke-static {v13, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto :goto_11

    :cond_55
    const/4 v7, 0x0

    :cond_56
    const-string v0, "CH"

    filled-new-array {v0}, [Ljava/lang/String;

    move-result-object v0

    .line 203
    invoke-static {v2, v7, v6, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_5f

    if-lez v7, :cond_57

    const-string v0, "CHAE"

    filled-new-array {v0}, [Ljava/lang/String;

    move-result-object v0

    const/4 v9, 0x4

    .line 204
    invoke-static {v2, v7, v9, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_57

    const/16 v0, 0x58

    const/16 v9, 0x4b

    .line 205
    invoke-static {v9, v0, v10, v11, v8}, Lzzr;->i(CCLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_17

    :cond_57
    if-nez v7, :cond_59

    .line 206
    const-string v0, "HARAC"

    const-string v5, "HARIS"

    filled-new-array {v0, v5}, [Ljava/lang/String;

    move-result-object v0

    const/4 v5, 0x5

    const/4 v14, 0x1

    .line 207
    invoke-static {v2, v14, v5, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_58

    const-string v0, "HOR"

    const-string v5, "HYM"

    const-string v9, "HIA"

    const-string v13, "HEM"

    filled-new-array {v0, v5, v9, v13}, [Ljava/lang/String;

    move-result-object v0

    const/4 v5, 0x1

    .line 208
    invoke-static {v2, v5, v12, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_59

    :cond_58
    const-string v0, "CHORE"

    filled-new-array {v0}, [Ljava/lang/String;

    move-result-object v0

    const/4 v5, 0x5

    const/4 v14, 0x0

    .line 209
    invoke-static {v2, v14, v5, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_59

    const/16 v0, 0x4b

    .line 210
    invoke-static {v0, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    :goto_11
    move v7, v6

    goto/16 :goto_1b

    .line 211
    :cond_59
    const-string v0, "VAN "

    const-string v5, "VON "

    filled-new-array {v0, v5}, [Ljava/lang/String;

    move-result-object v0

    const/4 v9, 0x4

    const/4 v14, 0x0

    .line 212
    invoke-static {v2, v14, v9, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_5e

    const-string v0, "SCH"

    filled-new-array {v0}, [Ljava/lang/String;

    move-result-object v0

    invoke-static {v2, v14, v12, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_5e

    add-int/lit8 v0, v7, -0x2

    const-string v5, "ORCHES"

    const-string v9, "ARCHIT"

    const-string v12, "ORCHID"

    filled-new-array {v5, v9, v12}, [Ljava/lang/String;

    move-result-object v5

    const/4 v9, 0x6

    .line 213
    invoke-static {v2, v0, v9, v5}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_5e

    add-int/lit8 v0, v7, 0x2

    const-string v5, "T"

    const-string v9, "S"

    filled-new-array {v5, v9}, [Ljava/lang/String;

    move-result-object v5

    const/4 v14, 0x1

    .line 214
    invoke-static {v2, v0, v14, v5}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v5

    if-nez v5, :cond_5e

    add-int/lit8 v5, v7, -0x1

    const-string v9, "A"

    const-string v12, "O"

    const-string v13, "U"

    filled-new-array {v9, v12, v13, v4}, [Ljava/lang/String;

    move-result-object v4

    const/4 v14, 0x1

    .line 215
    invoke-static {v2, v5, v14, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v4

    if-nez v4, :cond_5a

    if-nez v7, :cond_5b

    const/4 v4, 0x0

    goto :goto_12

    :cond_5a
    move v4, v7

    :goto_12
    add-int/lit8 v5, v4, 0x2

    sget-object v9, Laebf;->b:[Ljava/lang/String;

    .line 216
    invoke-static {v2, v5, v14, v9}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v5

    if-nez v5, :cond_5e

    add-int/lit8 v4, v4, 0x1

    invoke-virtual {v2}, Ljava/lang/String;->length()I

    move-result v5

    add-int/lit8 v5, v5, -0x1

    if-eq v4, v5, :cond_5e

    :cond_5b
    if-lez v7, :cond_5d

    .line 217
    const-string v4, "MC"

    filled-new-array {v4}, [Ljava/lang/String;

    move-result-object v4

    const/4 v14, 0x0

    .line 218
    invoke-static {v2, v14, v6, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v4

    if-eqz v4, :cond_5c

    const/16 v9, 0x4b

    .line 219
    invoke-static {v9, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_18

    :cond_5c
    const/16 v4, 0x58

    const/16 v9, 0x4b

    .line 220
    invoke-static {v4, v9, v10, v11, v8}, Lzzr;->i(CCLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_18

    :cond_5d
    const/16 v4, 0x58

    .line 221
    invoke-static {v4, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_18

    :cond_5e
    const/16 v0, 0x4b

    .line 222
    invoke-static {v0, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_17

    .line 223
    :cond_5f
    const-string v0, "CZ"

    filled-new-array {v0}, [Ljava/lang/String;

    move-result-object v0

    .line 224
    invoke-static {v2, v7, v6, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_60

    add-int/lit8 v0, v7, -0x2

    const-string v5, "WICZ"

    filled-new-array {v5}, [Ljava/lang/String;

    move-result-object v5

    const/4 v9, 0x4

    .line 225
    invoke-static {v2, v0, v9, v5}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_60

    const/16 v0, 0x58

    .line 226
    invoke-static {v13, v0, v10, v11, v8}, Lzzr;->i(CCLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_17

    :cond_60
    add-int/lit8 v0, v7, 0x1

    const-string v5, "CIA"

    filled-new-array {v5}, [Ljava/lang/String;

    move-result-object v5

    .line 227
    invoke-static {v2, v0, v12, v5}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v5

    if-eqz v5, :cond_61

    const/16 v5, 0x58

    .line 228
    invoke-static {v5, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_16

    :cond_61
    const-string v5, "CC"

    filled-new-array {v5}, [Ljava/lang/String;

    move-result-object v5

    .line 229
    invoke-static {v2, v7, v6, v5}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v5

    if-eqz v5, :cond_68

    const/4 v5, 0x1

    if-ne v7, v5, :cond_63

    const/4 v14, 0x0

    .line 230
    invoke-static {v2, v14}, Laebf;->b(Ljava/lang/String;I)C

    move-result v5

    const/16 v7, 0x4d

    if-eq v5, v7, :cond_62

    const/4 v7, 0x1

    goto :goto_13

    :cond_62
    const/4 v7, 0x1

    goto :goto_15

    :cond_63
    :goto_13
    add-int/lit8 v0, v7, 0x2

    const-string v5, "H"

    filled-new-array {v15, v4, v5}, [Ljava/lang/String;

    move-result-object v4

    const/4 v5, 0x1

    .line 231
    invoke-static {v2, v0, v5, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v4

    if-eqz v4, :cond_67

    const-string v4, "HU"

    filled-new-array {v4}, [Ljava/lang/String;

    move-result-object v4

    .line 232
    invoke-static {v2, v0, v6, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v4

    if-nez v4, :cond_67

    if-ne v7, v5, :cond_64

    const/4 v14, 0x0

    .line 233
    invoke-static {v2, v14}, Laebf;->b(Ljava/lang/String;I)C

    move-result v0

    const/16 v4, 0x41

    const/4 v7, 0x1

    if-eq v0, v4, :cond_65

    :cond_64
    add-int/lit8 v0, v7, -0x1

    const-string v4, "UCCEE"

    const-string v5, "UCCES"

    filled-new-array {v4, v5}, [Ljava/lang/String;

    move-result-object v4

    const/4 v5, 0x5

    .line 234
    invoke-static {v2, v0, v5, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_66

    :cond_65
    const-string v0, "KS"

    .line 235
    invoke-static {v0, v10, v11, v8}, Lzzr;->h(Ljava/lang/String;Ljava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto :goto_14

    :cond_66
    const/16 v0, 0x58

    .line 236
    invoke-static {v0, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    :goto_14
    add-int/2addr v7, v12

    goto/16 :goto_1b

    :cond_67
    const/16 v9, 0x4b

    .line 237
    invoke-static {v9, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_18

    :cond_68
    :goto_15
    const-string v4, "CK"

    const-string v9, "CG"

    const-string v15, "CQ"

    filled-new-array {v4, v9, v15}, [Ljava/lang/String;

    move-result-object v4

    .line 238
    invoke-static {v2, v7, v6, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v4

    if-eqz v4, :cond_69

    const/16 v9, 0x4b

    .line 239
    invoke-static {v9, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto/16 :goto_17

    :cond_69
    const-string v4, "CI"

    const-string v9, "CE"

    const-string v15, "CY"

    filled-new-array {v4, v9, v15}, [Ljava/lang/String;

    move-result-object v4

    .line 240
    invoke-static {v2, v7, v6, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v4

    if-eqz v4, :cond_6b

    const-string v0, "CIO"

    const-string v4, "CIE"

    const-string v6, "CIA"

    filled-new-array {v0, v4, v6}, [Ljava/lang/String;

    move-result-object v0

    .line 241
    invoke-static {v2, v7, v12, v0}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_6a

    const/16 v0, 0x58

    .line 242
    invoke-static {v13, v0, v10, v11, v8}, Lzzr;->i(CCLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto :goto_17

    .line 243
    :cond_6a
    invoke-static {v13, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto :goto_17

    :cond_6b
    const/16 v9, 0x4b

    .line 244
    invoke-static {v9, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    const-string v4, " C"

    const-string v12, " Q"

    const-string v13, " G"

    filled-new-array {v4, v12, v13}, [Ljava/lang/String;

    move-result-object v4

    .line 245
    invoke-static {v2, v0, v6, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v4

    if-eqz v4, :cond_6c

    :goto_16
    add-int/lit8 v7, v7, 0x3

    goto :goto_1b

    :cond_6c
    const-string v4, "C"

    const-string v12, "K"

    const-string v13, "Q"

    filled-new-array {v4, v12, v13}, [Ljava/lang/String;

    move-result-object v4

    const/4 v12, 0x1

    .line 246
    invoke-static {v2, v0, v12, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v4

    if-eqz v4, :cond_6e

    const-string v4, "CE"

    const-string v12, "CI"

    filled-new-array {v4, v12}, [Ljava/lang/String;

    move-result-object v4

    .line 247
    invoke-static {v2, v0, v6, v4}, Laebf;->a(Ljava/lang/String;II[Ljava/lang/String;)Z

    move-result v4

    if-nez v4, :cond_6e

    goto :goto_17

    :pswitch_13
    const/16 v0, 0x50

    .line 248
    invoke-static {v0, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    add-int/lit8 v0, v7, 0x1

    .line 249
    invoke-static {v2, v0}, Laebf;->b(Ljava/lang/String;I)C

    move-result v4

    const/16 v6, 0x42

    if-ne v4, v6, :cond_6e

    :cond_6d
    :goto_17
    add-int/lit8 v7, v7, 0x2

    goto :goto_1b

    :cond_6e
    :goto_18
    move v7, v0

    goto :goto_1b

    :pswitch_14
    const/4 v14, 0x0

    if-nez v7, :cond_6f

    const/16 v0, 0x41

    .line 250
    invoke-static {v0, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    move v7, v14

    :cond_6f
    :goto_19
    const/16 v16, 0x1

    add-int/lit8 v7, v7, 0x1

    goto :goto_1b

    :cond_70
    const/16 v13, 0x4e

    .line 251
    invoke-static {v13, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    goto :goto_1a

    .line 252
    :cond_71
    invoke-static {v13, v10, v11, v8}, Lzzr;->f(CLjava/lang/StringBuilder;Ljava/lang/StringBuilder;I)V

    :cond_72
    :goto_1a
    add-int/lit8 v7, v7, 0x1

    :goto_1b
    goto/16 :goto_4

    :cond_73
    if-eqz p2, :cond_74

    .line 253
    invoke-virtual {v11}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    goto :goto_1c

    :cond_74
    invoke-virtual {v10}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    :goto_1c
    if-eqz v0, :cond_75

    .line 254
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    move-result v2

    if-nez v2, :cond_75

    sget-object v2, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 255
    invoke-virtual {v0, v2}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    move-result-object v0
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0

    goto :goto_1d

    :catch_0
    move-exception v0

    move-object v8, v0

    .line 256
    sget-object v0, Liod;->a:Lxhg;

    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    move-result-object v2

    const/16 v6, 0xc7

    const-string v7, "PhoneticTextUtils.java"

    .line 257
    const-string v3, "DoubleMetaphone failed [news3]"

    const-string v4, "com/google/android/apps/inputmethod/libs/news3/recognition/PhoneticTextUtils"

    const-string v5, "phoneticKey"

    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 258
    :cond_75
    sget-object v0, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 259
    invoke-virtual {v1, v0}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    move-result-object v0

    goto :goto_1d

    .line 260
    :cond_76
    const-string v0, ""

    :goto_1d
    return-object v0

    nop

    :pswitch_data_0
    .packed-switch 0x41
        :pswitch_14
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_14
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_14
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_14
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_14
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_14
        :pswitch_0
    .end packed-switch
.end method

.method private static m(C)Z
    .locals 1

    .line 1
    const/16 v0, 0x2d

    .line 2
    .line 3
    if-eq p0, v0, :cond_0

    .line 4
    .line 5
    const/16 v0, 0x2a

    .line 6
    .line 7
    if-eq p0, v0, :cond_0

    .line 8
    .line 9
    const/16 v0, 0x2022

    .line 10
    .line 11
    if-eq p0, v0, :cond_0

    .line 12
    .line 13
    const/16 v0, 0x2014

    .line 14
    .line 15
    if-eq p0, v0, :cond_0

    .line 16
    .line 17
    const/16 v0, 0x2013

    .line 18
    .line 19
    if-eq p0, v0, :cond_0

    .line 20
    .line 21
    const/4 p0, 0x0

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 p0, 0x1

    .line 24
    :goto_0
    return p0
.end method
