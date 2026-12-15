.class public final Lfjk;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:I

.field public b:I

.field public c:I

.field public d:I

.field public final e:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/16 v0, 0x10

    .line 5
    .line 6
    new-array v0, v0, [F

    .line 7
    .line 8
    iput-object v0, p0, Lfjk;->e:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Ljava/util/Locale;)V
    .locals 0

    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfjk;->e:Ljava/lang/Object;

    return-void
.end method

.method static a(Ljava/lang/CharSequence;Ljava/util/Locale;)I
    .locals 0

    .line 1
    invoke-interface {p0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0, p1}, Lfjk;->e(Ljava/lang/String;Ljava/util/Locale;)Ljava/util/List;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-static {p0}, Lfjk;->d(Ljava/util/List;)I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method

.method private static d(Ljava/util/List;)I
    .locals 6

    .line 1
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const/4 v0, 0x0

    .line 6
    move v1, v0

    .line 7
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    if-eqz v2, :cond_2

    .line 12
    .line 13
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    check-cast v2, Ljava/lang/String;

    .line 18
    .line 19
    move v3, v0

    .line 20
    :goto_1
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 21
    .line 22
    .line 23
    move-result v4

    .line 24
    if-ge v3, v4, :cond_1

    .line 25
    .line 26
    invoke-virtual {v2, v3}, Ljava/lang/String;->codePointAt(I)I

    .line 27
    .line 28
    .line 29
    move-result v4

    .line 30
    const v5, 0xfe0f

    .line 31
    .line 32
    .line 33
    if-eq v4, v5, :cond_0

    .line 34
    .line 35
    const/16 v5, 0x20e3

    .line 36
    .line 37
    if-eq v4, v5, :cond_0

    .line 38
    .line 39
    const/16 v5, 0x3a

    .line 40
    .line 41
    invoke-static {v4, v5}, La$$ExternalSyntheticApiModelOutline1;->m(II)Z

    .line 42
    .line 43
    .line 44
    move-result v5

    .line 45
    if-nez v5, :cond_0

    .line 46
    .line 47
    invoke-static {v4}, Ljava/lang/Character;->charCount(I)I

    .line 48
    .line 49
    .line 50
    move-result v4

    .line 51
    add-int/2addr v3, v4

    .line 52
    goto :goto_1

    .line 53
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 54
    .line 55
    :cond_1
    goto :goto_0

    .line 56
    :cond_2
    return v1
.end method

.method private static e(Ljava/lang/String;Ljava/util/Locale;)Ljava/util/List;
    .locals 5

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    if-nez v1, :cond_0

    .line 11
    .line 12
    invoke-static {p1}, La$$ExternalSyntheticApiModelOutline1;->m$2(Ljava/util/Locale;)Landroid/icu/text/BreakIterator;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    invoke-static {p1, p0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    invoke-static {p1}, La$$ExternalSyntheticApiModelOutline1;->m$3(Landroid/icu/text/BreakIterator;)I

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    invoke-static {p1}, La$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/icu/text/BreakIterator;)I

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    move v4, v2

    .line 28
    move v2, v1

    .line 29
    move v1, v4

    .line 30
    :goto_0
    const/4 v3, -0x1

    .line 31
    if-eq v1, v3, :cond_0

    .line 32
    .line 33
    invoke-virtual {p0, v2, v1}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 38
    .line 39
    .line 40
    invoke-static {p1}, La$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/icu/text/BreakIterator;)I

    .line 41
    .line 42
    .line 43
    move-result v2

    .line 44
    move v4, v2

    .line 45
    move v2, v1

    .line 46
    move v1, v4

    .line 47
    goto :goto_0

    .line 48
    :cond_0
    return-object v0
.end method


# virtual methods
.method final b(Ljava/lang/CharSequence;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lfjk;->e:Ljava/lang/Object;

    .line 2
    .line 3
    iget v1, p0, Lfjk;->a:I

    .line 4
    .line 5
    check-cast v0, Ljava/util/Locale;

    .line 6
    .line 7
    invoke-static {p1, v0}, Lfjk;->a(Ljava/lang/CharSequence;Ljava/util/Locale;)I

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    add-int/2addr v1, p1

    .line 12
    iput v1, p0, Lfjk;->a:I

    .line 13
    .line 14
    return-void
.end method

.method final c(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lfjk;->e:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-interface {p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    check-cast v0, Ljava/util/Locale;

    .line 8
    .line 9
    invoke-static {p1, v0}, Lfjk;->e(Ljava/lang/String;Ljava/util/Locale;)Ljava/util/List;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    invoke-interface {p2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    invoke-static {p2, v0}, Lfjk;->e(Ljava/lang/String;Ljava/util/Locale;)Ljava/util/List;

    .line 18
    .line 19
    .line 20
    move-result-object p2

    .line 21
    const/4 v0, 0x0

    .line 22
    move v1, v0

    .line 23
    :goto_0
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    if-ge v1, v2, :cond_0

    .line 28
    .line 29
    invoke-interface {p2}, Ljava/util/List;->size()I

    .line 30
    .line 31
    .line 32
    move-result v2

    .line 33
    if-ge v1, v2, :cond_0

    .line 34
    .line 35
    invoke-interface {p1, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    check-cast v2, Ljava/lang/String;

    .line 40
    .line 41
    invoke-interface {p2, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v3

    .line 45
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 46
    .line 47
    .line 48
    move-result v2

    .line 49
    if-eqz v2, :cond_0

    .line 50
    .line 51
    add-int/lit8 v1, v1, 0x1

    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_0
    :goto_1
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 55
    .line 56
    .line 57
    move-result v2

    .line 58
    sub-int/2addr v2, v1

    .line 59
    if-ge v0, v2, :cond_1

    .line 60
    .line 61
    invoke-interface {p2}, Ljava/util/List;->size()I

    .line 62
    .line 63
    .line 64
    move-result v2

    .line 65
    sub-int/2addr v2, v1

    .line 66
    if-ge v0, v2, :cond_1

    .line 67
    .line 68
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 69
    .line 70
    .line 71
    move-result v2

    .line 72
    add-int/lit8 v2, v2, -0x1

    .line 73
    .line 74
    sub-int/2addr v2, v0

    .line 75
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object v2

    .line 79
    check-cast v2, Ljava/lang/String;

    .line 80
    .line 81
    invoke-interface {p2}, Ljava/util/List;->size()I

    .line 82
    .line 83
    .line 84
    move-result v3

    .line 85
    add-int/lit8 v3, v3, -0x1

    .line 86
    .line 87
    sub-int/2addr v3, v0

    .line 88
    invoke-interface {p2, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object v3

    .line 92
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 93
    .line 94
    .line 95
    move-result v2

    .line 96
    if-eqz v2, :cond_1

    .line 97
    .line 98
    add-int/lit8 v0, v0, 0x1

    .line 99
    .line 100
    goto :goto_1

    .line 101
    :cond_1
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 102
    .line 103
    .line 104
    move-result v2

    .line 105
    sub-int/2addr v2, v0

    .line 106
    invoke-interface {p1, v1, v2}, Ljava/util/List;->subList(II)Ljava/util/List;

    .line 107
    .line 108
    .line 109
    move-result-object p1

    .line 110
    invoke-interface {p2}, Ljava/util/List;->size()I

    .line 111
    .line 112
    .line 113
    move-result v2

    .line 114
    sub-int/2addr v2, v0

    .line 115
    invoke-interface {p2, v1, v2}, Ljava/util/List;->subList(II)Ljava/util/List;

    .line 116
    .line 117
    .line 118
    move-result-object p2

    .line 119
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 120
    .line 121
    .line 122
    move-result v0

    .line 123
    if-eqz v0, :cond_2

    .line 124
    .line 125
    iget p1, p0, Lfjk;->a:I

    .line 126
    .line 127
    invoke-static {p2}, Lfjk;->d(Ljava/util/List;)I

    .line 128
    .line 129
    .line 130
    move-result p2

    .line 131
    add-int/2addr p1, p2

    .line 132
    iput p1, p0, Lfjk;->a:I

    .line 133
    .line 134
    goto :goto_2

    .line 135
    :cond_2
    invoke-interface {p2}, Ljava/util/List;->isEmpty()Z

    .line 136
    .line 137
    .line 138
    move-result v0

    .line 139
    if-eqz v0, :cond_3

    .line 140
    .line 141
    iget p2, p0, Lfjk;->b:I

    .line 142
    .line 143
    invoke-static {p1}, Lfjk;->d(Ljava/util/List;)I

    .line 144
    .line 145
    .line 146
    move-result p1

    .line 147
    add-int/2addr p2, p1

    .line 148
    iput p2, p0, Lfjk;->b:I

    .line 149
    .line 150
    goto :goto_2

    .line 151
    :cond_3
    iget v0, p0, Lfjk;->c:I

    .line 152
    .line 153
    invoke-static {p1}, Lfjk;->d(Ljava/util/List;)I

    .line 154
    .line 155
    .line 156
    move-result p1

    .line 157
    add-int/2addr v0, p1

    .line 158
    iput v0, p0, Lfjk;->c:I

    .line 159
    .line 160
    iget p1, p0, Lfjk;->d:I

    .line 161
    .line 162
    invoke-static {p2}, Lfjk;->d(Ljava/util/List;)I

    .line 163
    .line 164
    .line 165
    move-result p2

    .line 166
    add-int/2addr p1, p2

    .line 167
    iput p1, p0, Lfjk;->d:I

    .line 168
    .line 169
    :goto_2
    return-void
.end method
