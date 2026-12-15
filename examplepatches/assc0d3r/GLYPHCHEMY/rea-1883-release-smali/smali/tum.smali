.class final Ltum;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ltuw;


# instance fields
.field public final a:Ljava/util/List;

.field private final b:Ljava/util/Map;

.field private final c:Lwze;

.field private final d:Ltuw;

.field private final e:Lwsj;

.field private f:Z

.field private final g:I


# direct methods
.method public constructor <init>(Lwze;Ljava/util/Map;ILtuw;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Ltum;->a:Ljava/util/List;

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput-boolean v0, p0, Ltum;->f:Z

    .line 13
    .line 14
    iput-object p2, p0, Ltum;->b:Ljava/util/Map;

    .line 15
    .line 16
    iput-object p4, p0, Ltum;->d:Ltuw;

    .line 17
    .line 18
    new-instance p2, Ltul;

    .line 19
    .line 20
    invoke-direct {p2, p0, p3}, Ltul;-><init>(Ltum;I)V

    .line 21
    .line 22
    .line 23
    invoke-static {p2}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 24
    .line 25
    .line 26
    move-result-object p2

    .line 27
    iput-object p2, p0, Ltum;->e:Lwsj;

    .line 28
    .line 29
    iput-object p1, p0, Ltum;->c:Lwze;

    .line 30
    .line 31
    iput p3, p0, Ltum;->g:I

    .line 32
    .line 33
    return-void
.end method

.method private final c(ILtux;)Z
    .locals 3

    .line 1
    new-instance v0, Ltum;

    .line 2
    .line 3
    iget-object v1, p0, Ltum;->c:Lwze;

    .line 4
    .line 5
    iget-object p0, p0, Ltum;->b:Ljava/util/Map;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    invoke-direct {v0, v1, p0, p1, v2}, Ltum;-><init>(Lwze;Ljava/util/Map;ILtuw;)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {p2, v0}, Ltux;->h(Ltuw;)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {v0}, Ltum;->b()Z

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    return p0
.end method


# virtual methods
.method public final a(Ltux;)V
    .locals 6

    .line 1
    invoke-virtual {p1}, Ltux;->c()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_9

    .line 6
    .line 7
    sget-object v1, Ltuo;->a:Lxaf;

    .line 8
    .line 9
    invoke-virtual {v1, v0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    const/4 v2, 0x0

    .line 14
    const/4 v3, 0x1

    .line 15
    if-eqz v1, :cond_6

    .line 16
    .line 17
    iget-boolean v1, p0, Ltum;->f:Z

    .line 18
    .line 19
    if-nez v1, :cond_5

    .line 20
    .line 21
    iget v1, p0, Ltum;->g:I

    .line 22
    .line 23
    iget-object v2, p0, Ltum;->a:Ljava/util/List;

    .line 24
    .line 25
    add-int/lit8 v4, v1, -0x1

    .line 26
    .line 27
    const/4 v5, 0x2

    .line 28
    if-eqz v4, :cond_2

    .line 29
    .line 30
    if-eq v4, v3, :cond_1

    .line 31
    .line 32
    if-ne v4, v5, :cond_0

    .line 33
    .line 34
    invoke-static {v1, v2}, Lvki;->aA(ILjava/util/List;)Z

    .line 35
    .line 36
    .line 37
    move-result v1

    .line 38
    if-nez v1, :cond_3

    .line 39
    .line 40
    return-void

    .line 41
    :cond_0
    new-instance p0, Ljava/lang/RuntimeException;

    .line 42
    .line 43
    const/4 p1, 0x0

    .line 44
    invoke-direct {p0, p1, p1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 45
    .line 46
    .line 47
    throw p0

    .line 48
    :cond_1
    invoke-static {v1, v2}, Lvki;->aA(ILjava/util/List;)Z

    .line 49
    .line 50
    .line 51
    move-result v1

    .line 52
    if-nez v1, :cond_3

    .line 53
    .line 54
    goto :goto_2

    .line 55
    :cond_2
    invoke-static {v1, v2}, Lvki;->aA(ILjava/util/List;)Z

    .line 56
    .line 57
    .line 58
    move-result v1

    .line 59
    if-nez v1, :cond_7

    .line 60
    .line 61
    :cond_3
    invoke-virtual {v0}, Ljava/lang/String;->hashCode()I

    .line 62
    .line 63
    .line 64
    move-result v1

    .line 65
    sparse-switch v1, :sswitch_data_0

    .line 66
    .line 67
    .line 68
    goto :goto_1

    .line 69
    :sswitch_0
    const-string v1, "none_of"

    .line 70
    .line 71
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 72
    .line 73
    .line 74
    move-result v1

    .line 75
    if-eqz v1, :cond_4

    .line 76
    .line 77
    const/4 v0, 0x3

    .line 78
    invoke-direct {p0, v0, p1}, Ltum;->c(ILtux;)Z

    .line 79
    .line 80
    .line 81
    move-result p0

    .line 82
    goto :goto_0

    .line 83
    :sswitch_1
    const-string v1, "cond"

    .line 84
    .line 85
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 86
    .line 87
    .line 88
    move-result v1

    .line 89
    if-eqz v1, :cond_4

    .line 90
    .line 91
    iget-object v0, p0, Ltum;->c:Lwze;

    .line 92
    .line 93
    iget-object p0, p0, Ltum;->b:Ljava/util/Map;

    .line 94
    .line 95
    invoke-static {p1, v0, p0}, Ltuo;->c(Ltux;Lwze;Ljava/util/Map;)Z

    .line 96
    .line 97
    .line 98
    move-result p0

    .line 99
    goto :goto_0

    .line 100
    :sswitch_2
    const-string v1, "any_of"

    .line 101
    .line 102
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 103
    .line 104
    .line 105
    move-result v1

    .line 106
    if-eqz v1, :cond_4

    .line 107
    .line 108
    invoke-direct {p0, v3, p1}, Ltum;->c(ILtux;)Z

    .line 109
    .line 110
    .line 111
    move-result p0

    .line 112
    goto :goto_0

    .line 113
    :sswitch_3
    const-string v1, "all_of"

    .line 114
    .line 115
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 116
    .line 117
    .line 118
    move-result v1

    .line 119
    if-eqz v1, :cond_4

    .line 120
    .line 121
    invoke-direct {p0, v5, p1}, Ltum;->c(ILtux;)Z

    .line 122
    .line 123
    .line 124
    move-result p0

    .line 125
    :goto_0
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 126
    .line 127
    .line 128
    move-result-object p0

    .line 129
    invoke-interface {v2, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 130
    .line 131
    .line 132
    goto :goto_2

    .line 133
    :cond_4
    :goto_1
    const-string p0, " is not expected here"

    .line 134
    .line 135
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 136
    .line 137
    .line 138
    move-result-object p0

    .line 139
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 140
    .line 141
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 142
    .line 143
    .line 144
    throw p1

    .line 145
    :cond_5
    new-array p0, v3, [Ljava/lang/Object;

    .line 146
    .line 147
    aput-object v0, p0, v2

    .line 148
    .line 149
    const-string v0, "Conditional tags like <%s> must be placed right after <if> or <else_if> tags"

    .line 150
    .line 151
    invoke-virtual {p1, v0, p0}, Ltux;->f(Ljava/lang/String;[Ljava/lang/Object;)Lorg/xmlpull/v1/XmlPullParserException;

    .line 152
    .line 153
    .line 154
    move-result-object p0

    .line 155
    throw p0

    .line 156
    :cond_6
    iget-object v1, p0, Ltum;->d:Ltuw;

    .line 157
    .line 158
    if-eqz v1, :cond_8

    .line 159
    .line 160
    iput-boolean v3, p0, Ltum;->f:Z

    .line 161
    .line 162
    invoke-virtual {p0}, Ltum;->b()Z

    .line 163
    .line 164
    .line 165
    move-result p0

    .line 166
    if-eqz p0, :cond_7

    .line 167
    .line 168
    invoke-interface {v1, p1}, Ltuw;->a(Ltux;)V

    .line 169
    .line 170
    .line 171
    :cond_7
    :goto_2
    return-void

    .line 172
    :cond_8
    new-array p0, v3, [Ljava/lang/Object;

    .line 173
    .line 174
    aput-object v0, p0, v2

    .line 175
    .line 176
    const-string v0, "Conditional tags like <%s> must have only conditional tags as children"

    .line 177
    .line 178
    invoke-virtual {p1, v0, p0}, Ltux;->f(Ljava/lang/String;[Ljava/lang/Object;)Lorg/xmlpull/v1/XmlPullParserException;

    .line 179
    .line 180
    .line 181
    move-result-object p0

    .line 182
    throw p0

    .line 183
    :cond_9
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 184
    .line 185
    const-string v0, "Tagname is not available"

    .line 186
    .line 187
    invoke-virtual {p1, v0}, Ltux;->e(Ljava/lang/String;)Lorg/xmlpull/v1/XmlPullParserException;

    .line 188
    .line 189
    .line 190
    move-result-object p1

    .line 191
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/Throwable;)V

    .line 192
    .line 193
    .line 194
    throw p0

    .line 195
    :sswitch_data_0
    .sparse-switch
        -0x545576cb -> :sswitch_3
        -0x54335ef6 -> :sswitch_2
        0x2eaf22 -> :sswitch_1
        0x7e94d83e -> :sswitch_0
    .end sparse-switch
.end method

.method final b()Z
    .locals 0

    .line 1
    iget-object p0, p0, Ltum;->e:Lwsj;

    .line 2
    .line 3
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method
