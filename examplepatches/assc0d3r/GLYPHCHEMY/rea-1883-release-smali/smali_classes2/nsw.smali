.class public final synthetic Lnsw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field public final synthetic a:Landroid/icu/text/BreakIterator;

.field public final synthetic b:Loen;

.field public final synthetic c:Ljava/lang/String;

.field public final synthetic d:Z


# direct methods
.method public synthetic constructor <init>(Landroid/icu/text/BreakIterator;Loen;Ljava/lang/String;Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnsw;->a:Landroid/icu/text/BreakIterator;

    .line 5
    .line 6
    iput-object p2, p0, Lnsw;->b:Loen;

    .line 7
    .line 8
    iput-object p3, p0, Lnsw;->c:Ljava/lang/String;

    .line 9
    .line 10
    iput-boolean p4, p0, Lnsw;->d:Z

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 11

    .line 1
    check-cast p1, Lxaf;

    .line 2
    .line 3
    sget-object v0, Lnsx;->a:Lxhg;

    .line 4
    .line 5
    new-instance v0, Ljava/util/ArrayList;

    .line 6
    .line 7
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 8
    .line 9
    .line 10
    iget-object v1, p0, Lnsw;->a:Landroid/icu/text/BreakIterator;

    .line 11
    .line 12
    iget-object v2, p0, Lnsw;->c:Ljava/lang/String;

    .line 13
    .line 14
    invoke-static {v1, v2}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    invoke-static {v1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;)I

    .line 18
    .line 19
    .line 20
    move-result v3

    .line 21
    invoke-static {v1}, La$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/icu/text/BreakIterator;)I

    .line 22
    .line 23
    .line 24
    move-result v4

    .line 25
    move v10, v4

    .line 26
    move v4, v3

    .line 27
    move v3, v10

    .line 28
    :goto_0
    iget-boolean v5, p0, Lnsw;->d:Z

    .line 29
    .line 30
    const/4 v6, 0x3

    .line 31
    const/4 v7, 0x2

    .line 32
    const/4 v8, 0x1

    .line 33
    if-eq v8, v5, :cond_0

    .line 34
    .line 35
    move v5, v7

    .line 36
    goto :goto_1

    .line 37
    :cond_0
    move v5, v6

    .line 38
    :goto_1
    const/4 v9, -0x1

    .line 39
    if-eq v3, v9, :cond_1

    .line 40
    .line 41
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 42
    .line 43
    .line 44
    move-result v9

    .line 45
    if-ge v9, v5, :cond_1

    .line 46
    .line 47
    invoke-virtual {v2, v3, v4}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object v4

    .line 51
    invoke-virtual {p1, v4}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 52
    .line 53
    .line 54
    move-result v9

    .line 55
    if-eqz v9, :cond_1

    .line 56
    .line 57
    iget-object v5, p0, Lnsw;->b:Loen;

    .line 58
    .line 59
    check-cast v5, Lhac;

    .line 60
    .line 61
    invoke-virtual {v5}, Lhac;->d()Loee;

    .line 62
    .line 63
    .line 64
    move-result-object v5

    .line 65
    invoke-interface {v5, v4}, Loem;->j(Ljava/lang/String;)Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object v4

    .line 69
    invoke-interface {v0, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 70
    .line 71
    .line 72
    invoke-static {v1}, La$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/icu/text/BreakIterator;)I

    .line 73
    .line 74
    .line 75
    move-result v4

    .line 76
    move v10, v4

    .line 77
    move v4, v3

    .line 78
    move v3, v10

    .line 79
    goto :goto_0

    .line 80
    :cond_1
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    invoke-virtual {p0}, Lwyx;->size()I

    .line 85
    .line 86
    .line 87
    move-result p1

    .line 88
    if-le p1, v5, :cond_2

    .line 89
    .line 90
    sget-object p0, Lnsx;->a:Lxhg;

    .line 91
    .line 92
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    check-cast p0, Lxhd;

    .line 97
    .line 98
    const/16 p1, 0x90

    .line 99
    .line 100
    const-string v0, "ContentSuggestionUtils.java"

    .line 101
    .line 102
    const-string v1, "com/google/android/libraries/inputmethod/contentsuggestion/common/ContentSuggestionUtils"

    .line 103
    .line 104
    const-string v2, "extractContentSuggestionQueries"

    .line 105
    .line 106
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    check-cast p0, Lxhd;

    .line 111
    .line 112
    const-string p1, "Unexpectedly extracted more than %d emojis from text before cursor"

    .line 113
    .line 114
    invoke-interface {p0, p1, v5}, Lxhd;->u(Ljava/lang/String;I)V

    .line 115
    .line 116
    .line 117
    sget-object p0, Lwpr;->a:Lwpr;

    .line 118
    .line 119
    goto :goto_3

    .line 120
    :cond_2
    sget-object p1, Lnsu;->a:Lnsu;

    .line 121
    .line 122
    invoke-virtual {p0}, Lwyx;->size()I

    .line 123
    .line 124
    .line 125
    move-result p1

    .line 126
    if-eqz p1, :cond_6

    .line 127
    .line 128
    const-string v0, ""

    .line 129
    .line 130
    const/4 v1, 0x0

    .line 131
    if-eq p1, v8, :cond_5

    .line 132
    .line 133
    if-eq p1, v7, :cond_4

    .line 134
    .line 135
    if-ne p1, v6, :cond_3

    .line 136
    .line 137
    invoke-virtual {p0, v1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 138
    .line 139
    .line 140
    move-result-object p1

    .line 141
    check-cast p1, Ljava/lang/String;

    .line 142
    .line 143
    invoke-virtual {p0, v8}, Lwyx;->get(I)Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    move-result-object v0

    .line 147
    check-cast v0, Ljava/lang/String;

    .line 148
    .line 149
    invoke-virtual {p0, v7}, Lwyx;->get(I)Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    move-result-object p0

    .line 153
    check-cast p0, Ljava/lang/String;

    .line 154
    .line 155
    invoke-static {p1, v0, p0}, Lnsu;->a(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lnsu;

    .line 156
    .line 157
    .line 158
    move-result-object p0

    .line 159
    goto :goto_2

    .line 160
    :cond_3
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 161
    .line 162
    const-string p1, "Expected a list of size 0, 1, 2 or 3"

    .line 163
    .line 164
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 165
    .line 166
    .line 167
    throw p0

    .line 168
    :cond_4
    invoke-virtual {p0, v1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 169
    .line 170
    .line 171
    move-result-object p1

    .line 172
    check-cast p1, Ljava/lang/String;

    .line 173
    .line 174
    invoke-virtual {p0, v8}, Lwyx;->get(I)Ljava/lang/Object;

    .line 175
    .line 176
    .line 177
    move-result-object p0

    .line 178
    check-cast p0, Ljava/lang/String;

    .line 179
    .line 180
    invoke-static {p1, p0, v0}, Lnsu;->a(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lnsu;

    .line 181
    .line 182
    .line 183
    move-result-object p0

    .line 184
    goto :goto_2

    .line 185
    :cond_5
    invoke-virtual {p0, v1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 186
    .line 187
    .line 188
    move-result-object p0

    .line 189
    check-cast p0, Ljava/lang/String;

    .line 190
    .line 191
    invoke-static {p0, v0, v0}, Lnsu;->a(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lnsu;

    .line 192
    .line 193
    .line 194
    move-result-object p0

    .line 195
    goto :goto_2

    .line 196
    :cond_6
    sget-object p0, Lnsu;->a:Lnsu;

    .line 197
    .line 198
    :goto_2
    invoke-static {p0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 199
    .line 200
    .line 201
    move-result-object p0

    .line 202
    :goto_3
    return-object p0
.end method
