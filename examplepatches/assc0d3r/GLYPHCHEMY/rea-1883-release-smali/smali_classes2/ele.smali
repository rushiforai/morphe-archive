.class public final Lele;
.super Lorg/xml/sax/ext/DefaultHandler2;
.source "PG"


# instance fields
.field private a:Leke;

.field private b:Lejj;

.field private c:Z

.field private d:I

.field private e:Z

.field private f:Lelc;

.field private g:Ljava/lang/StringBuilder;

.field private h:Z

.field private i:Ljava/lang/StringBuilder;


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Lorg/xml/sax/ext/DefaultHandler2;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Lele;->a:Leke;

    .line 6
    .line 7
    iput-object v0, p0, Lele;->b:Lejj;

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    iput-boolean v1, p0, Lele;->c:Z

    .line 11
    .line 12
    iput-boolean v1, p0, Lele;->e:Z

    .line 13
    .line 14
    iput-object v0, p0, Lele;->f:Lelc;

    .line 15
    .line 16
    iput-object v0, p0, Lele;->g:Ljava/lang/StringBuilder;

    .line 17
    .line 18
    iput-boolean v1, p0, Lele;->h:Z

    .line 19
    .line 20
    iput-object v0, p0, Lele;->i:Ljava/lang/StringBuilder;

    .line 21
    .line 22
    return-void
.end method

.method private static final A(Lejl;Lorg/xml/sax/Attributes;)V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    invoke-interface {p1}, Lorg/xml/sax/Attributes;->getLength()I

    .line 3
    .line 4
    .line 5
    move-result v1

    .line 6
    if-ge v0, v1, :cond_4

    .line 7
    .line 8
    invoke-interface {p1, v0}, Lorg/xml/sax/Attributes;->getQName(I)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    const-string v2, "id"

    .line 13
    .line 14
    invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    if-nez v2, :cond_3

    .line 19
    .line 20
    const-string v2, "xml:id"

    .line 21
    .line 22
    invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    if-nez v2, :cond_3

    .line 27
    .line 28
    const-string v2, "xml:space"

    .line 29
    .line 30
    invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 31
    .line 32
    .line 33
    move-result v1

    .line 34
    if-eqz v1, :cond_2

    .line 35
    .line 36
    invoke-interface {p1, v0}, Lorg/xml/sax/Attributes;->getValue(I)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    const-string v0, "default"

    .line 45
    .line 46
    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 47
    .line 48
    .line 49
    move-result v0

    .line 50
    if-eqz v0, :cond_0

    .line 51
    .line 52
    sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 53
    .line 54
    goto :goto_1

    .line 55
    :cond_0
    const-string v0, "preserve"

    .line 56
    .line 57
    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 58
    .line 59
    .line 60
    move-result v0

    .line 61
    if-eqz v0, :cond_1

    .line 62
    .line 63
    sget-object p1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 64
    .line 65
    :goto_1
    iput-object p1, p0, Lejl;->p:Ljava/lang/Boolean;

    .line 66
    .line 67
    goto :goto_2

    .line 68
    :cond_1
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    new-instance p1, Lorg/xml/sax/SAXException;

    .line 73
    .line 74
    const-string v0, "Invalid value for \"xml:space\" attribute: "

    .line 75
    .line 76
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    invoke-direct {p1, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    throw p1

    .line 84
    :cond_2
    add-int/lit8 v0, v0, 0x1

    .line 85
    .line 86
    goto :goto_0

    .line 87
    :cond_3
    invoke-interface {p1, v0}, Lorg/xml/sax/Attributes;->getValue(I)Ljava/lang/String;

    .line 88
    .line 89
    .line 90
    move-result-object p1

    .line 91
    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 92
    .line 93
    .line 94
    move-result-object p1

    .line 95
    iput-object p1, p0, Lejl;->o:Ljava/lang/String;

    .line 96
    .line 97
    :cond_4
    :goto_2
    return-void
.end method

.method private static final B(Leiz;Lorg/xml/sax/Attributes;Ljava/lang/String;)V
    .locals 9

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    :goto_0
    invoke-interface {p1}, Lorg/xml/sax/Attributes;->getLength()I

    .line 4
    .line 5
    .line 6
    move-result v2

    .line 7
    if-ge v1, v2, :cond_4

    .line 8
    .line 9
    invoke-interface {p1, v1}, Lorg/xml/sax/Attributes;->getLocalName(I)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    invoke-static {v2}, Lelb;->a(Ljava/lang/String;)Lelb;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    sget-object v3, Lelb;->V:Lelb;

    .line 18
    .line 19
    if-ne v2, v3, :cond_3

    .line 20
    .line 21
    new-instance v2, Leld;

    .line 22
    .line 23
    invoke-interface {p1, v1}, Lorg/xml/sax/Attributes;->getValue(I)Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object v3

    .line 27
    invoke-direct {v2, v3}, Leld;-><init>(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    new-instance v3, Ljava/util/ArrayList;

    .line 31
    .line 32
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 33
    .line 34
    .line 35
    invoke-virtual {v2}, Leld;->j()V

    .line 36
    .line 37
    .line 38
    :goto_1
    invoke-virtual {v2}, Leld;->m()Z

    .line 39
    .line 40
    .line 41
    move-result v4

    .line 42
    if-nez v4, :cond_2

    .line 43
    .line 44
    invoke-virtual {v2}, Leld;->b()F

    .line 45
    .line 46
    .line 47
    move-result v4

    .line 48
    invoke-static {v4}, Ljava/lang/Float;->isNaN(F)Z

    .line 49
    .line 50
    .line 51
    move-result v5

    .line 52
    const-string v6, "Invalid <"

    .line 53
    .line 54
    if-nez v5, :cond_1

    .line 55
    .line 56
    invoke-virtual {v2}, Leld;->o()Z

    .line 57
    .line 58
    .line 59
    invoke-virtual {v2}, Leld;->b()F

    .line 60
    .line 61
    .line 62
    move-result v5

    .line 63
    invoke-static {v5}, Ljava/lang/Float;->isNaN(F)Z

    .line 64
    .line 65
    .line 66
    move-result v7

    .line 67
    if-nez v7, :cond_0

    .line 68
    .line 69
    invoke-virtual {v2}, Leld;->o()Z

    .line 70
    .line 71
    .line 72
    invoke-static {v4}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 73
    .line 74
    .line 75
    move-result-object v4

    .line 76
    invoke-interface {v3, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 77
    .line 78
    .line 79
    invoke-static {v5}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 80
    .line 81
    .line 82
    move-result-object v4

    .line 83
    invoke-interface {v3, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 84
    .line 85
    .line 86
    goto :goto_1

    .line 87
    :cond_0
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 88
    .line 89
    const-string p1, "> points attribute. There should be an even number of coordinates."

    .line 90
    .line 91
    invoke-static {p2, v6, p1}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 92
    .line 93
    .line 94
    move-result-object p1

    .line 95
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 96
    .line 97
    .line 98
    throw p0

    .line 99
    :cond_1
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 100
    .line 101
    const-string p1, "> points attribute. Non-coordinate content found in list."

    .line 102
    .line 103
    invoke-static {p2, v6, p1}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 104
    .line 105
    .line 106
    move-result-object p1

    .line 107
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 108
    .line 109
    .line 110
    throw p0

    .line 111
    :cond_2
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 112
    .line 113
    .line 114
    move-result v2

    .line 115
    new-array v2, v2, [F

    .line 116
    .line 117
    iput-object v2, p0, Leiz;->a:[F

    .line 118
    .line 119
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 120
    .line 121
    .line 122
    move-result v2

    .line 123
    move v4, v0

    .line 124
    move v5, v4

    .line 125
    :goto_2
    if-ge v4, v2, :cond_3

    .line 126
    .line 127
    invoke-interface {v3, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    move-result-object v6

    .line 131
    check-cast v6, Ljava/lang/Float;

    .line 132
    .line 133
    invoke-virtual {v6}, Ljava/lang/Float;->floatValue()F

    .line 134
    .line 135
    .line 136
    move-result v6

    .line 137
    iget-object v7, p0, Leiz;->a:[F

    .line 138
    .line 139
    add-int/lit8 v8, v5, 0x1

    .line 140
    .line 141
    aput v6, v7, v5

    .line 142
    .line 143
    add-int/lit8 v4, v4, 0x1

    .line 144
    .line 145
    move v5, v8

    .line 146
    goto :goto_2

    .line 147
    :cond_3
    add-int/lit8 v1, v1, 0x1

    .line 148
    .line 149
    goto/16 :goto_0

    .line 150
    .line 151
    :cond_4
    return-void
.end method

.method private static final C(Lejl;Lorg/xml/sax/Attributes;)V
    .locals 6

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    invoke-interface {p1}, Lorg/xml/sax/Attributes;->getLength()I

    .line 3
    .line 4
    .line 5
    move-result v1

    .line 6
    if-ge v0, v1, :cond_a

    .line 7
    .line 8
    invoke-interface {p1, v0}, Lorg/xml/sax/Attributes;->getValue(I)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    invoke-virtual {v1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    if-eqz v2, :cond_9

    .line 21
    .line 22
    invoke-interface {p1, v0}, Lorg/xml/sax/Attributes;->getLocalName(I)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    invoke-static {v2}, Lelb;->a(Ljava/lang/String;)Lelb;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    invoke-virtual {v2}, Lelb;->ordinal()I

    .line 31
    .line 32
    .line 33
    move-result v2

    .line 34
    if-eqz v2, :cond_5

    .line 35
    .line 36
    const/16 v3, 0x48

    .line 37
    .line 38
    if-eq v2, v3, :cond_1

    .line 39
    .line 40
    iget-object v1, p0, Lejl;->q:Leje;

    .line 41
    .line 42
    if-nez v1, :cond_0

    .line 43
    .line 44
    new-instance v1, Leje;

    .line 45
    .line 46
    invoke-direct {v1}, Leje;-><init>()V

    .line 47
    .line 48
    .line 49
    iput-object v1, p0, Lejl;->q:Leje;

    .line 50
    .line 51
    :cond_0
    iget-object v1, p0, Lejl;->q:Leje;

    .line 52
    .line 53
    invoke-interface {p1, v0}, Lorg/xml/sax/Attributes;->getLocalName(I)Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object v2

    .line 57
    invoke-interface {p1, v0}, Lorg/xml/sax/Attributes;->getValue(I)Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object v3

    .line 61
    invoke-virtual {v3}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v3

    .line 65
    invoke-static {v1, v2, v3}, Lele;->c(Leje;Ljava/lang/String;Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    goto/16 :goto_3

    .line 69
    .line 70
    :cond_1
    new-instance v2, Leld;

    .line 71
    .line 72
    const-string v3, "/\\*.*?\\*/"

    .line 73
    .line 74
    const-string v4, ""

    .line 75
    .line 76
    invoke-virtual {v1, v3, v4}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object v1

    .line 80
    invoke-direct {v2, v1}, Leld;-><init>(Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    :goto_1
    const/16 v1, 0x3a

    .line 84
    .line 85
    invoke-virtual {v2, v1}, Leld;->i(C)Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object v3

    .line 89
    invoke-virtual {v2}, Leld;->j()V

    .line 90
    .line 91
    .line 92
    invoke-virtual {v2, v1}, Leld;->k(C)Z

    .line 93
    .line 94
    .line 95
    move-result v1

    .line 96
    if-eqz v1, :cond_9

    .line 97
    .line 98
    invoke-virtual {v2}, Leld;->j()V

    .line 99
    .line 100
    .line 101
    const/16 v1, 0x3b

    .line 102
    .line 103
    invoke-virtual {v2, v1}, Leld;->i(C)Ljava/lang/String;

    .line 104
    .line 105
    .line 106
    move-result-object v4

    .line 107
    if-eqz v4, :cond_9

    .line 108
    .line 109
    invoke-virtual {v2}, Leld;->j()V

    .line 110
    .line 111
    .line 112
    invoke-virtual {v2}, Leld;->m()Z

    .line 113
    .line 114
    .line 115
    move-result v5

    .line 116
    if-nez v5, :cond_2

    .line 117
    .line 118
    invoke-virtual {v2, v1}, Leld;->k(C)Z

    .line 119
    .line 120
    .line 121
    move-result v1

    .line 122
    if-eqz v1, :cond_4

    .line 123
    .line 124
    :cond_2
    iget-object v1, p0, Lejl;->r:Leje;

    .line 125
    .line 126
    if-nez v1, :cond_3

    .line 127
    .line 128
    new-instance v1, Leje;

    .line 129
    .line 130
    invoke-direct {v1}, Leje;-><init>()V

    .line 131
    .line 132
    .line 133
    iput-object v1, p0, Lejl;->r:Leje;

    .line 134
    .line 135
    :cond_3
    iget-object v1, p0, Lejl;->r:Leje;

    .line 136
    .line 137
    invoke-static {v1, v3, v4}, Lele;->c(Leje;Ljava/lang/String;Ljava/lang/String;)V

    .line 138
    .line 139
    .line 140
    invoke-virtual {v2}, Leld;->j()V

    .line 141
    .line 142
    .line 143
    :cond_4
    goto :goto_1

    .line 144
    :cond_5
    new-instance v2, Leld;

    .line 145
    .line 146
    const/4 v3, 0x0

    .line 147
    invoke-direct {v2, v1, v3}, Leld;-><init>(Ljava/lang/String;[B)V

    .line 148
    .line 149
    .line 150
    :goto_2
    invoke-virtual {v2}, Leld;->m()Z

    .line 151
    .line 152
    .line 153
    move-result v4

    .line 154
    if-nez v4, :cond_8

    .line 155
    .line 156
    invoke-virtual {v2}, Leld;->q()Ljava/lang/String;

    .line 157
    .line 158
    .line 159
    move-result-object v4

    .line 160
    if-eqz v4, :cond_7

    .line 161
    .line 162
    if-nez v3, :cond_6

    .line 163
    .line 164
    new-instance v3, Ljava/util/ArrayList;

    .line 165
    .line 166
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 167
    .line 168
    .line 169
    :cond_6
    invoke-interface {v3, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 170
    .line 171
    .line 172
    invoke-virtual {v2}, Leld;->j()V

    .line 173
    .line 174
    .line 175
    goto :goto_2

    .line 176
    :cond_7
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 177
    .line 178
    .line 179
    move-result-object p0

    .line 180
    new-instance p1, Lorg/xml/sax/SAXException;

    .line 181
    .line 182
    const-string v0, "Invalid value for \"class\" attribute: "

    .line 183
    .line 184
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 185
    .line 186
    .line 187
    move-result-object p0

    .line 188
    invoke-direct {p1, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 189
    .line 190
    .line 191
    throw p1

    .line 192
    :cond_8
    iput-object v3, p0, Lejl;->s:Ljava/util/List;

    .line 193
    .line 194
    :cond_9
    :goto_3
    add-int/lit8 v0, v0, 0x1

    .line 195
    .line 196
    goto/16 :goto_0

    .line 197
    .line 198
    :cond_a
    return-void
.end method

.method private static final D(Leka;Lorg/xml/sax/Attributes;)V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    invoke-interface {p1}, Lorg/xml/sax/Attributes;->getLength()I

    .line 3
    .line 4
    .line 5
    move-result v1

    .line 6
    if-ge v0, v1, :cond_4

    .line 7
    .line 8
    invoke-interface {p1, v0}, Lorg/xml/sax/Attributes;->getValue(I)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    invoke-virtual {v1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    invoke-interface {p1, v0}, Lorg/xml/sax/Attributes;->getLocalName(I)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    invoke-static {v2}, Lelb;->a(Ljava/lang/String;)Lelb;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    invoke-virtual {v2}, Lelb;->ordinal()I

    .line 25
    .line 26
    .line 27
    move-result v2

    .line 28
    const/16 v3, 0x9

    .line 29
    .line 30
    if-eq v2, v3, :cond_2

    .line 31
    .line 32
    const/16 v3, 0xa

    .line 33
    .line 34
    if-eq v2, v3, :cond_1

    .line 35
    .line 36
    const/16 v3, 0x52

    .line 37
    .line 38
    if-eq v2, v3, :cond_0

    .line 39
    .line 40
    const/16 v3, 0x53

    .line 41
    .line 42
    if-ne v2, v3, :cond_3

    .line 43
    .line 44
    invoke-static {v1}, Lele;->n(Ljava/lang/String;)Ljava/util/List;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    iput-object v1, p0, Leka;->c:Ljava/util/List;

    .line 49
    .line 50
    goto :goto_1

    .line 51
    :cond_0
    invoke-static {v1}, Lele;->n(Ljava/lang/String;)Ljava/util/List;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    iput-object v1, p0, Leka;->b:Ljava/util/List;

    .line 56
    .line 57
    goto :goto_1

    .line 58
    :cond_1
    invoke-static {v1}, Lele;->n(Ljava/lang/String;)Ljava/util/List;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    iput-object v1, p0, Leka;->e:Ljava/util/List;

    .line 63
    .line 64
    goto :goto_1

    .line 65
    :cond_2
    invoke-static {v1}, Lele;->n(Ljava/lang/String;)Ljava/util/List;

    .line 66
    .line 67
    .line 68
    move-result-object v1

    .line 69
    iput-object v1, p0, Leka;->d:Ljava/util/List;

    .line 70
    .line 71
    :cond_3
    :goto_1
    add-int/lit8 v0, v0, 0x1

    .line 72
    .line 73
    goto :goto_0

    .line 74
    :cond_4
    return-void
.end method

.method private static final E(Lejr;Lorg/xml/sax/Attributes;)V
    .locals 7

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    invoke-interface {p1}, Lorg/xml/sax/Attributes;->getLength()I

    .line 3
    .line 4
    .line 5
    move-result v1

    .line 6
    if-ge v0, v1, :cond_5

    .line 7
    .line 8
    invoke-interface {p1, v0}, Lorg/xml/sax/Attributes;->getValue(I)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    invoke-virtual {v1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    invoke-interface {p1, v0}, Lorg/xml/sax/Attributes;->getLocalName(I)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    invoke-static {v2}, Lelb;->a(Ljava/lang/String;)Lelb;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    invoke-virtual {v2}, Lelb;->ordinal()I

    .line 25
    .line 26
    .line 27
    move-result v2

    .line 28
    const/16 v3, 0x30

    .line 29
    .line 30
    if-eq v2, v3, :cond_3

    .line 31
    .line 32
    const/16 v3, 0x50

    .line 33
    .line 34
    if-ne v2, v3, :cond_4

    .line 35
    .line 36
    new-instance v2, Leld;

    .line 37
    .line 38
    invoke-direct {v2, v1}, Leld;-><init>(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {v2}, Leld;->j()V

    .line 42
    .line 43
    .line 44
    invoke-virtual {v2}, Leld;->b()F

    .line 45
    .line 46
    .line 47
    move-result v1

    .line 48
    invoke-virtual {v2}, Leld;->o()Z

    .line 49
    .line 50
    .line 51
    invoke-virtual {v2}, Leld;->b()F

    .line 52
    .line 53
    .line 54
    move-result v3

    .line 55
    invoke-virtual {v2}, Leld;->o()Z

    .line 56
    .line 57
    .line 58
    invoke-virtual {v2}, Leld;->b()F

    .line 59
    .line 60
    .line 61
    move-result v4

    .line 62
    invoke-virtual {v2}, Leld;->o()Z

    .line 63
    .line 64
    .line 65
    invoke-virtual {v2}, Leld;->b()F

    .line 66
    .line 67
    .line 68
    move-result v2

    .line 69
    invoke-static {v1}, Ljava/lang/Float;->isNaN(F)Z

    .line 70
    .line 71
    .line 72
    move-result v5

    .line 73
    if-nez v5, :cond_2

    .line 74
    .line 75
    invoke-static {v3}, Ljava/lang/Float;->isNaN(F)Z

    .line 76
    .line 77
    .line 78
    move-result v5

    .line 79
    if-nez v5, :cond_2

    .line 80
    .line 81
    invoke-static {v4}, Ljava/lang/Float;->isNaN(F)Z

    .line 82
    .line 83
    .line 84
    move-result v5

    .line 85
    if-nez v5, :cond_2

    .line 86
    .line 87
    invoke-static {v2}, Ljava/lang/Float;->isNaN(F)Z

    .line 88
    .line 89
    .line 90
    move-result v5

    .line 91
    if-nez v5, :cond_2

    .line 92
    .line 93
    const/4 v5, 0x0

    .line 94
    cmpg-float v6, v4, v5

    .line 95
    .line 96
    if-ltz v6, :cond_1

    .line 97
    .line 98
    cmpg-float v5, v2, v5

    .line 99
    .line 100
    if-ltz v5, :cond_0

    .line 101
    .line 102
    new-instance v5, Leid;

    .line 103
    .line 104
    invoke-direct {v5, v1, v3, v4, v2}, Leid;-><init>(FFFF)V

    .line 105
    .line 106
    .line 107
    iput-object v5, p0, Lejr;->w:Leid;

    .line 108
    .line 109
    goto :goto_1

    .line 110
    :cond_0
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 111
    .line 112
    const-string p1, "Invalid viewBox. height cannot be negative"

    .line 113
    .line 114
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 115
    .line 116
    .line 117
    throw p0

    .line 118
    :cond_1
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 119
    .line 120
    const-string p1, "Invalid viewBox. width cannot be negative"

    .line 121
    .line 122
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 123
    .line 124
    .line 125
    throw p0

    .line 126
    :cond_2
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 127
    .line 128
    const-string p1, "Invalid viewBox definition - should have four numbers"

    .line 129
    .line 130
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 131
    .line 132
    .line 133
    throw p0

    .line 134
    :cond_3
    invoke-static {p0, v1}, Lele;->w(Lejp;Ljava/lang/String;)V

    .line 135
    .line 136
    .line 137
    :cond_4
    :goto_1
    add-int/lit8 v0, v0, 0x1

    .line 138
    .line 139
    goto/16 :goto_0

    .line 140
    .line 141
    :cond_5
    return-void
.end method

.method private static F(Ljava/lang/String;I)F
    .locals 2

    .line 1
    new-instance v0, Lehz;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-virtual {v0, p0, v1, p1}, Lehz;->a(Ljava/lang/String;II)F

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    invoke-static {p1}, Ljava/lang/Float;->isNaN(F)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-nez v0, :cond_0

    .line 16
    .line 17
    return p1

    .line 18
    :cond_0
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    new-instance p1, Lorg/xml/sax/SAXException;

    .line 23
    .line 24
    const-string v0, "Invalid float value: "

    .line 25
    .line 26
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    invoke-direct {p1, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    throw p1
.end method

.method private static final G(Ljava/lang/String;)Landroid/graphics/Matrix;
    .locals 13

    .line 1
    new-instance v0, Landroid/graphics/Matrix;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/graphics/Matrix;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v1, Leld;

    .line 7
    .line 8
    invoke-direct {v1, p0}, Leld;-><init>(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {v1}, Leld;->j()V

    .line 12
    .line 13
    .line 14
    :goto_0
    invoke-virtual {v1}, Leld;->m()Z

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    if-nez v2, :cond_17

    .line 19
    .line 20
    invoke-virtual {v1}, Leld;->m()Z

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    const/4 v3, 0x1

    .line 25
    const/4 v4, 0x0

    .line 26
    if-nez v2, :cond_5

    .line 27
    .line 28
    iget v2, v1, Leld;->b:I

    .line 29
    .line 30
    iget-object v5, v1, Leld;->a:Ljava/lang/String;

    .line 31
    .line 32
    invoke-virtual {v5, v2}, Ljava/lang/String;->charAt(I)C

    .line 33
    .line 34
    .line 35
    move-result v5

    .line 36
    :goto_1
    const/16 v6, 0x61

    .line 37
    .line 38
    if-lt v5, v6, :cond_0

    .line 39
    .line 40
    const/16 v6, 0x7a

    .line 41
    .line 42
    if-le v5, v6, :cond_1

    .line 43
    .line 44
    :cond_0
    const/16 v6, 0x41

    .line 45
    .line 46
    if-lt v5, v6, :cond_2

    .line 47
    .line 48
    const/16 v6, 0x5a

    .line 49
    .line 50
    if-gt v5, v6, :cond_2

    .line 51
    .line 52
    :cond_1
    invoke-virtual {v1}, Leld;->d()I

    .line 53
    .line 54
    .line 55
    move-result v5

    .line 56
    goto :goto_1

    .line 57
    :cond_2
    iget v6, v1, Leld;->b:I

    .line 58
    .line 59
    :goto_2
    invoke-static {v5}, Leld;->r(I)Z

    .line 60
    .line 61
    .line 62
    move-result v7

    .line 63
    if-eqz v7, :cond_3

    .line 64
    .line 65
    invoke-virtual {v1}, Leld;->d()I

    .line 66
    .line 67
    .line 68
    move-result v5

    .line 69
    goto :goto_2

    .line 70
    :cond_3
    const/16 v7, 0x28

    .line 71
    .line 72
    if-ne v5, v7, :cond_4

    .line 73
    .line 74
    iget v4, v1, Leld;->b:I

    .line 75
    .line 76
    add-int/2addr v4, v3

    .line 77
    iput v4, v1, Leld;->b:I

    .line 78
    .line 79
    iget-object v4, v1, Leld;->a:Ljava/lang/String;

    .line 80
    .line 81
    invoke-virtual {v4, v2, v6}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 82
    .line 83
    .line 84
    move-result-object v4

    .line 85
    goto :goto_3

    .line 86
    :cond_4
    iput v2, v1, Leld;->b:I

    .line 87
    .line 88
    :cond_5
    :goto_3
    if-eqz v4, :cond_16

    .line 89
    .line 90
    const-string v2, "matrix"

    .line 91
    .line 92
    invoke-virtual {v4, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 93
    .line 94
    .line 95
    move-result v2

    .line 96
    const/4 v5, 0x0

    .line 97
    const/16 v6, 0x29

    .line 98
    .line 99
    const-string v7, "Invalid transform list: "

    .line 100
    .line 101
    if-eqz v2, :cond_7

    .line 102
    .line 103
    invoke-virtual {v1}, Leld;->j()V

    .line 104
    .line 105
    .line 106
    invoke-virtual {v1}, Leld;->b()F

    .line 107
    .line 108
    .line 109
    move-result v2

    .line 110
    invoke-virtual {v1}, Leld;->o()Z

    .line 111
    .line 112
    .line 113
    invoke-virtual {v1}, Leld;->b()F

    .line 114
    .line 115
    .line 116
    move-result v4

    .line 117
    invoke-virtual {v1}, Leld;->o()Z

    .line 118
    .line 119
    .line 120
    invoke-virtual {v1}, Leld;->b()F

    .line 121
    .line 122
    .line 123
    move-result v8

    .line 124
    invoke-virtual {v1}, Leld;->o()Z

    .line 125
    .line 126
    .line 127
    invoke-virtual {v1}, Leld;->b()F

    .line 128
    .line 129
    .line 130
    move-result v9

    .line 131
    invoke-virtual {v1}, Leld;->o()Z

    .line 132
    .line 133
    .line 134
    invoke-virtual {v1}, Leld;->b()F

    .line 135
    .line 136
    .line 137
    move-result v10

    .line 138
    invoke-virtual {v1}, Leld;->o()Z

    .line 139
    .line 140
    .line 141
    invoke-virtual {v1}, Leld;->b()F

    .line 142
    .line 143
    .line 144
    move-result v11

    .line 145
    invoke-virtual {v1}, Leld;->j()V

    .line 146
    .line 147
    .line 148
    invoke-static {v11}, Ljava/lang/Float;->isNaN(F)Z

    .line 149
    .line 150
    .line 151
    move-result v12

    .line 152
    if-nez v12, :cond_6

    .line 153
    .line 154
    invoke-virtual {v1, v6}, Leld;->k(C)Z

    .line 155
    .line 156
    .line 157
    move-result v6

    .line 158
    if-eqz v6, :cond_6

    .line 159
    .line 160
    new-instance v6, Landroid/graphics/Matrix;

    .line 161
    .line 162
    invoke-direct {v6}, Landroid/graphics/Matrix;-><init>()V

    .line 163
    .line 164
    .line 165
    const/16 v7, 0x9

    .line 166
    .line 167
    new-array v7, v7, [F

    .line 168
    .line 169
    const/4 v12, 0x0

    .line 170
    aput v2, v7, v12

    .line 171
    .line 172
    aput v8, v7, v3

    .line 173
    .line 174
    const/4 v2, 0x2

    .line 175
    aput v10, v7, v2

    .line 176
    .line 177
    const/4 v2, 0x3

    .line 178
    aput v4, v7, v2

    .line 179
    .line 180
    const/4 v2, 0x4

    .line 181
    aput v9, v7, v2

    .line 182
    .line 183
    const/4 v2, 0x5

    .line 184
    aput v11, v7, v2

    .line 185
    .line 186
    const/4 v2, 0x6

    .line 187
    aput v5, v7, v2

    .line 188
    .line 189
    const/4 v2, 0x7

    .line 190
    aput v5, v7, v2

    .line 191
    .line 192
    const/high16 v2, 0x3f800000    # 1.0f

    .line 193
    .line 194
    const/16 v3, 0x8

    .line 195
    .line 196
    aput v2, v7, v3

    .line 197
    .line 198
    invoke-virtual {v6, v7}, Landroid/graphics/Matrix;->setValues([F)V

    .line 199
    .line 200
    .line 201
    invoke-virtual {v0, v6}, Landroid/graphics/Matrix;->preConcat(Landroid/graphics/Matrix;)Z

    .line 202
    .line 203
    .line 204
    goto/16 :goto_4

    .line 205
    .line 206
    :cond_6
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 207
    .line 208
    .line 209
    move-result-object p0

    .line 210
    new-instance v0, Lorg/xml/sax/SAXException;

    .line 211
    .line 212
    invoke-virtual {v7, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 213
    .line 214
    .line 215
    move-result-object p0

    .line 216
    invoke-direct {v0, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 217
    .line 218
    .line 219
    throw v0

    .line 220
    :cond_7
    const-string v2, "translate"

    .line 221
    .line 222
    invoke-virtual {v4, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 223
    .line 224
    .line 225
    move-result v2

    .line 226
    if-eqz v2, :cond_a

    .line 227
    .line 228
    invoke-virtual {v1}, Leld;->j()V

    .line 229
    .line 230
    .line 231
    invoke-virtual {v1}, Leld;->b()F

    .line 232
    .line 233
    .line 234
    move-result v2

    .line 235
    invoke-virtual {v1}, Leld;->c()F

    .line 236
    .line 237
    .line 238
    move-result v3

    .line 239
    invoke-virtual {v1}, Leld;->j()V

    .line 240
    .line 241
    .line 242
    invoke-static {v2}, Ljava/lang/Float;->isNaN(F)Z

    .line 243
    .line 244
    .line 245
    move-result v4

    .line 246
    if-nez v4, :cond_9

    .line 247
    .line 248
    invoke-virtual {v1, v6}, Leld;->k(C)Z

    .line 249
    .line 250
    .line 251
    move-result v4

    .line 252
    if-eqz v4, :cond_9

    .line 253
    .line 254
    invoke-static {v3}, Ljava/lang/Float;->isNaN(F)Z

    .line 255
    .line 256
    .line 257
    move-result v4

    .line 258
    if-eqz v4, :cond_8

    .line 259
    .line 260
    invoke-virtual {v0, v2, v5}, Landroid/graphics/Matrix;->preTranslate(FF)Z

    .line 261
    .line 262
    .line 263
    goto/16 :goto_4

    .line 264
    .line 265
    :cond_8
    invoke-virtual {v0, v2, v3}, Landroid/graphics/Matrix;->preTranslate(FF)Z

    .line 266
    .line 267
    .line 268
    goto/16 :goto_4

    .line 269
    .line 270
    :cond_9
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 271
    .line 272
    .line 273
    move-result-object p0

    .line 274
    new-instance v0, Lorg/xml/sax/SAXException;

    .line 275
    .line 276
    invoke-virtual {v7, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 277
    .line 278
    .line 279
    move-result-object p0

    .line 280
    invoke-direct {v0, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 281
    .line 282
    .line 283
    throw v0

    .line 284
    :cond_a
    const-string v2, "scale"

    .line 285
    .line 286
    invoke-virtual {v4, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 287
    .line 288
    .line 289
    move-result v2

    .line 290
    if-eqz v2, :cond_d

    .line 291
    .line 292
    invoke-virtual {v1}, Leld;->j()V

    .line 293
    .line 294
    .line 295
    invoke-virtual {v1}, Leld;->b()F

    .line 296
    .line 297
    .line 298
    move-result v2

    .line 299
    invoke-virtual {v1}, Leld;->c()F

    .line 300
    .line 301
    .line 302
    move-result v3

    .line 303
    invoke-virtual {v1}, Leld;->j()V

    .line 304
    .line 305
    .line 306
    invoke-static {v2}, Ljava/lang/Float;->isNaN(F)Z

    .line 307
    .line 308
    .line 309
    move-result v4

    .line 310
    if-nez v4, :cond_c

    .line 311
    .line 312
    invoke-virtual {v1, v6}, Leld;->k(C)Z

    .line 313
    .line 314
    .line 315
    move-result v4

    .line 316
    if-eqz v4, :cond_c

    .line 317
    .line 318
    invoke-static {v3}, Ljava/lang/Float;->isNaN(F)Z

    .line 319
    .line 320
    .line 321
    move-result v4

    .line 322
    if-eqz v4, :cond_b

    .line 323
    .line 324
    invoke-virtual {v0, v2, v2}, Landroid/graphics/Matrix;->preScale(FF)Z

    .line 325
    .line 326
    .line 327
    goto/16 :goto_4

    .line 328
    .line 329
    :cond_b
    invoke-virtual {v0, v2, v3}, Landroid/graphics/Matrix;->preScale(FF)Z

    .line 330
    .line 331
    .line 332
    goto/16 :goto_4

    .line 333
    .line 334
    :cond_c
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 335
    .line 336
    .line 337
    move-result-object p0

    .line 338
    new-instance v0, Lorg/xml/sax/SAXException;

    .line 339
    .line 340
    invoke-virtual {v7, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 341
    .line 342
    .line 343
    move-result-object p0

    .line 344
    invoke-direct {v0, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 345
    .line 346
    .line 347
    throw v0

    .line 348
    :cond_d
    const-string v2, "rotate"

    .line 349
    .line 350
    invoke-virtual {v4, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 351
    .line 352
    .line 353
    move-result v2

    .line 354
    if-eqz v2, :cond_11

    .line 355
    .line 356
    invoke-virtual {v1}, Leld;->j()V

    .line 357
    .line 358
    .line 359
    invoke-virtual {v1}, Leld;->b()F

    .line 360
    .line 361
    .line 362
    move-result v2

    .line 363
    invoke-virtual {v1}, Leld;->c()F

    .line 364
    .line 365
    .line 366
    move-result v3

    .line 367
    invoke-virtual {v1}, Leld;->c()F

    .line 368
    .line 369
    .line 370
    move-result v4

    .line 371
    invoke-virtual {v1}, Leld;->j()V

    .line 372
    .line 373
    .line 374
    invoke-static {v2}, Ljava/lang/Float;->isNaN(F)Z

    .line 375
    .line 376
    .line 377
    move-result v5

    .line 378
    if-nez v5, :cond_10

    .line 379
    .line 380
    invoke-virtual {v1, v6}, Leld;->k(C)Z

    .line 381
    .line 382
    .line 383
    move-result v5

    .line 384
    if-eqz v5, :cond_10

    .line 385
    .line 386
    invoke-static {v3}, Ljava/lang/Float;->isNaN(F)Z

    .line 387
    .line 388
    .line 389
    move-result v5

    .line 390
    if-eqz v5, :cond_e

    .line 391
    .line 392
    invoke-virtual {v0, v2}, Landroid/graphics/Matrix;->preRotate(F)Z

    .line 393
    .line 394
    .line 395
    goto/16 :goto_4

    .line 396
    .line 397
    :cond_e
    invoke-static {v4}, Ljava/lang/Float;->isNaN(F)Z

    .line 398
    .line 399
    .line 400
    move-result v5

    .line 401
    if-nez v5, :cond_f

    .line 402
    .line 403
    invoke-virtual {v0, v2, v3, v4}, Landroid/graphics/Matrix;->preRotate(FFF)Z

    .line 404
    .line 405
    .line 406
    goto/16 :goto_4

    .line 407
    .line 408
    :cond_f
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 409
    .line 410
    .line 411
    move-result-object p0

    .line 412
    new-instance v0, Lorg/xml/sax/SAXException;

    .line 413
    .line 414
    invoke-virtual {v7, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 415
    .line 416
    .line 417
    move-result-object p0

    .line 418
    invoke-direct {v0, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 419
    .line 420
    .line 421
    throw v0

    .line 422
    :cond_10
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 423
    .line 424
    .line 425
    move-result-object p0

    .line 426
    new-instance v0, Lorg/xml/sax/SAXException;

    .line 427
    .line 428
    invoke-virtual {v7, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 429
    .line 430
    .line 431
    move-result-object p0

    .line 432
    invoke-direct {v0, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 433
    .line 434
    .line 435
    throw v0

    .line 436
    :cond_11
    const-string v2, "skewX"

    .line 437
    .line 438
    invoke-virtual {v4, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 439
    .line 440
    .line 441
    move-result v2

    .line 442
    if-eqz v2, :cond_13

    .line 443
    .line 444
    invoke-virtual {v1}, Leld;->j()V

    .line 445
    .line 446
    .line 447
    invoke-virtual {v1}, Leld;->b()F

    .line 448
    .line 449
    .line 450
    move-result v2

    .line 451
    invoke-virtual {v1}, Leld;->j()V

    .line 452
    .line 453
    .line 454
    invoke-static {v2}, Ljava/lang/Float;->isNaN(F)Z

    .line 455
    .line 456
    .line 457
    move-result v3

    .line 458
    if-nez v3, :cond_12

    .line 459
    .line 460
    invoke-virtual {v1, v6}, Leld;->k(C)Z

    .line 461
    .line 462
    .line 463
    move-result v3

    .line 464
    if-eqz v3, :cond_12

    .line 465
    .line 466
    float-to-double v2, v2

    .line 467
    invoke-static {v2, v3}, Ljava/lang/Math;->toRadians(D)D

    .line 468
    .line 469
    .line 470
    move-result-wide v2

    .line 471
    invoke-static {v2, v3}, Ljava/lang/Math;->tan(D)D

    .line 472
    .line 473
    .line 474
    move-result-wide v2

    .line 475
    double-to-float v2, v2

    .line 476
    invoke-virtual {v0, v2, v5}, Landroid/graphics/Matrix;->preSkew(FF)Z

    .line 477
    .line 478
    .line 479
    goto :goto_4

    .line 480
    :cond_12
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 481
    .line 482
    .line 483
    move-result-object p0

    .line 484
    new-instance v0, Lorg/xml/sax/SAXException;

    .line 485
    .line 486
    invoke-virtual {v7, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 487
    .line 488
    .line 489
    move-result-object p0

    .line 490
    invoke-direct {v0, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 491
    .line 492
    .line 493
    throw v0

    .line 494
    :cond_13
    const-string v2, "skewY"

    .line 495
    .line 496
    invoke-virtual {v4, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 497
    .line 498
    .line 499
    move-result v2

    .line 500
    if-eqz v2, :cond_15

    .line 501
    .line 502
    invoke-virtual {v1}, Leld;->j()V

    .line 503
    .line 504
    .line 505
    invoke-virtual {v1}, Leld;->b()F

    .line 506
    .line 507
    .line 508
    move-result v2

    .line 509
    invoke-virtual {v1}, Leld;->j()V

    .line 510
    .line 511
    .line 512
    invoke-static {v2}, Ljava/lang/Float;->isNaN(F)Z

    .line 513
    .line 514
    .line 515
    move-result v3

    .line 516
    if-nez v3, :cond_14

    .line 517
    .line 518
    invoke-virtual {v1, v6}, Leld;->k(C)Z

    .line 519
    .line 520
    .line 521
    move-result v3

    .line 522
    if-eqz v3, :cond_14

    .line 523
    .line 524
    float-to-double v2, v2

    .line 525
    invoke-static {v2, v3}, Ljava/lang/Math;->toRadians(D)D

    .line 526
    .line 527
    .line 528
    move-result-wide v2

    .line 529
    invoke-static {v2, v3}, Ljava/lang/Math;->tan(D)D

    .line 530
    .line 531
    .line 532
    move-result-wide v2

    .line 533
    double-to-float v2, v2

    .line 534
    invoke-virtual {v0, v5, v2}, Landroid/graphics/Matrix;->preSkew(FF)Z

    .line 535
    .line 536
    .line 537
    :goto_4
    invoke-virtual {v1}, Leld;->m()Z

    .line 538
    .line 539
    .line 540
    move-result v2

    .line 541
    if-nez v2, :cond_17

    .line 542
    .line 543
    invoke-virtual {v1}, Leld;->o()Z

    .line 544
    .line 545
    .line 546
    goto/16 :goto_0

    .line 547
    .line 548
    :cond_14
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 549
    .line 550
    .line 551
    move-result-object p0

    .line 552
    new-instance v0, Lorg/xml/sax/SAXException;

    .line 553
    .line 554
    invoke-virtual {v7, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 555
    .line 556
    .line 557
    move-result-object p0

    .line 558
    invoke-direct {v0, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 559
    .line 560
    .line 561
    throw v0

    .line 562
    :cond_15
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 563
    .line 564
    const-string v0, "Invalid transform list fn: "

    .line 565
    .line 566
    invoke-static {v6, v4, v0}, La;->ci(BLjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 567
    .line 568
    .line 569
    move-result-object v0

    .line 570
    invoke-direct {p0, v0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 571
    .line 572
    .line 573
    throw p0

    .line 574
    :cond_16
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 575
    .line 576
    .line 577
    move-result-object p0

    .line 578
    new-instance v0, Lorg/xml/sax/SAXException;

    .line 579
    .line 580
    const-string v1, "Bad transform function encountered in transform list: "

    .line 581
    .line 582
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 583
    .line 584
    .line 585
    move-result-object p0

    .line 586
    invoke-direct {v0, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 587
    .line 588
    .line 589
    throw v0

    .line 590
    :cond_17
    return-object v0
.end method

.method private static final H(Leik;Lorg/xml/sax/Attributes;)V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    invoke-interface {p1}, Lorg/xml/sax/Attributes;->getLength()I

    .line 3
    .line 4
    .line 5
    move-result v1

    .line 6
    if-ge v0, v1, :cond_9

    .line 7
    .line 8
    invoke-interface {p1, v0}, Lorg/xml/sax/Attributes;->getValue(I)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    invoke-virtual {v1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    invoke-interface {p1, v0}, Lorg/xml/sax/Attributes;->getLocalName(I)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    invoke-static {v2}, Lelb;->a(Ljava/lang/String;)Lelb;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    invoke-virtual {v2}, Lelb;->ordinal()I

    .line 25
    .line 26
    .line 27
    move-result v2

    .line 28
    const/16 v3, 0x17

    .line 29
    .line 30
    if-eq v2, v3, :cond_7

    .line 31
    .line 32
    const/16 v3, 0x18

    .line 33
    .line 34
    if-eq v2, v3, :cond_4

    .line 35
    .line 36
    const/16 v3, 0x1a

    .line 37
    .line 38
    if-eq v2, v3, :cond_3

    .line 39
    .line 40
    const/16 v3, 0x3c

    .line 41
    .line 42
    if-ne v2, v3, :cond_8

    .line 43
    .line 44
    :try_start_0
    invoke-virtual {v1}, Ljava/lang/String;->hashCode()I

    .line 45
    .line 46
    .line 47
    move-result v2
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 48
    const v3, -0x37b3d265

    .line 49
    .line 50
    .line 51
    if-eq v2, v3, :cond_1

    .line 52
    .line 53
    const v3, 0x1b093

    .line 54
    .line 55
    .line 56
    if-eq v2, v3, :cond_0

    .line 57
    .line 58
    const v3, 0x40afd6bd

    .line 59
    .line 60
    .line 61
    if-ne v2, v3, :cond_2

    .line 62
    .line 63
    const-string v2, "reflect"

    .line 64
    .line 65
    invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 66
    .line 67
    .line 68
    move-result v2

    .line 69
    if-eqz v2, :cond_2

    .line 70
    .line 71
    const/4 v2, 0x2

    .line 72
    goto :goto_1

    .line 73
    :cond_0
    const-string v2, "pad"

    .line 74
    .line 75
    invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 76
    .line 77
    .line 78
    move-result v2

    .line 79
    if-eqz v2, :cond_2

    .line 80
    .line 81
    const/4 v2, 0x1

    .line 82
    goto :goto_1

    .line 83
    :cond_1
    const-string v2, "repeat"

    .line 84
    .line 85
    invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 86
    .line 87
    .line 88
    move-result v2

    .line 89
    if-eqz v2, :cond_2

    .line 90
    .line 91
    const/4 v2, 0x3

    .line 92
    :goto_1
    :try_start_1
    iput v2, p0, Leik;->e:I

    .line 93
    .line 94
    goto :goto_2

    .line 95
    :cond_2
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 96
    .line 97
    invoke-direct {p0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 98
    .line 99
    .line 100
    throw p0
    :try_end_1
    .catch Ljava/lang/IllegalArgumentException; {:try_start_1 .. :try_end_1} :catch_0

    .line 101
    :catch_0
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 102
    .line 103
    const-string p1, "Invalid spreadMethod attribute. \""

    .line 104
    .line 105
    const-string v0, "\" is not a valid value."

    .line 106
    .line 107
    invoke-static {v1, p1, v0}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 108
    .line 109
    .line 110
    move-result-object p1

    .line 111
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 112
    .line 113
    .line 114
    throw p0

    .line 115
    :cond_3
    invoke-interface {p1, v0}, Lorg/xml/sax/Attributes;->getURI(I)Ljava/lang/String;

    .line 116
    .line 117
    .line 118
    move-result-object v2

    .line 119
    const-string v3, "http://www.w3.org/1999/xlink"

    .line 120
    .line 121
    invoke-virtual {v3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 122
    .line 123
    .line 124
    move-result v2

    .line 125
    if-eqz v2, :cond_8

    .line 126
    .line 127
    iput-object v1, p0, Leik;->d:Ljava/lang/String;

    .line 128
    .line 129
    goto :goto_2

    .line 130
    :cond_4
    const-string v2, "objectBoundingBox"

    .line 131
    .line 132
    invoke-virtual {v2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 133
    .line 134
    .line 135
    move-result v2

    .line 136
    if-eqz v2, :cond_5

    .line 137
    .line 138
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 139
    .line 140
    iput-object v1, p0, Leik;->b:Ljava/lang/Boolean;

    .line 141
    .line 142
    goto :goto_2

    .line 143
    :cond_5
    const-string v2, "userSpaceOnUse"

    .line 144
    .line 145
    invoke-virtual {v2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 146
    .line 147
    .line 148
    move-result v1

    .line 149
    if-eqz v1, :cond_6

    .line 150
    .line 151
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 152
    .line 153
    iput-object v1, p0, Leik;->b:Ljava/lang/Boolean;

    .line 154
    .line 155
    goto :goto_2

    .line 156
    :cond_6
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 157
    .line 158
    const-string p1, "Invalid value for attribute gradientUnits"

    .line 159
    .line 160
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 161
    .line 162
    .line 163
    throw p0

    .line 164
    :cond_7
    invoke-static {v1}, Lele;->G(Ljava/lang/String;)Landroid/graphics/Matrix;

    .line 165
    .line 166
    .line 167
    move-result-object v1

    .line 168
    iput-object v1, p0, Leik;->c:Landroid/graphics/Matrix;

    .line 169
    .line 170
    :cond_8
    :goto_2
    add-int/lit8 v0, v0, 0x1

    .line 171
    .line 172
    goto/16 :goto_0

    .line 173
    .line 174
    :cond_9
    return-void
.end method

.method private static final I(Lein;Lorg/xml/sax/Attributes;)V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    invoke-interface {p1}, Lorg/xml/sax/Attributes;->getLength()I

    .line 3
    .line 4
    .line 5
    move-result v1

    .line 6
    if-ge v0, v1, :cond_1

    .line 7
    .line 8
    invoke-interface {p1, v0}, Lorg/xml/sax/Attributes;->getLocalName(I)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    invoke-static {v1}, Lelb;->a(Ljava/lang/String;)Lelb;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    sget-object v2, Lelb;->ay:Lelb;

    .line 17
    .line 18
    if-ne v1, v2, :cond_0

    .line 19
    .line 20
    invoke-interface {p1, v0}, Lorg/xml/sax/Attributes;->getValue(I)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    invoke-static {v1}, Lele;->G(Ljava/lang/String;)Landroid/graphics/Matrix;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    invoke-interface {p0, v1}, Lein;->a(Landroid/graphics/Matrix;)V

    .line 29
    .line 30
    .line 31
    :cond_0
    add-int/lit8 v0, v0, 0x1

    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_1
    return-void
.end method

.method protected static a(Ljava/lang/String;)Leip;
    .locals 4

    .line 1
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    add-int/lit8 v1, v0, -0x1

    .line 12
    .line 13
    invoke-virtual {p0, v1}, Ljava/lang/String;->charAt(I)C

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    const/16 v3, 0x25

    .line 18
    .line 19
    if-ne v2, v3, :cond_0

    .line 20
    .line 21
    const/16 v0, 0x9

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    const/4 v1, 0x2

    .line 25
    const/4 v3, 0x1

    .line 26
    if-le v0, v1, :cond_1

    .line 27
    .line 28
    invoke-static {v2}, Ljava/lang/Character;->isLetter(C)Z

    .line 29
    .line 30
    .line 31
    move-result v1

    .line 32
    if-eqz v1, :cond_1

    .line 33
    .line 34
    add-int/lit8 v1, v0, -0x2

    .line 35
    .line 36
    invoke-virtual {p0, v1}, Ljava/lang/String;->charAt(I)C

    .line 37
    .line 38
    .line 39
    move-result v2

    .line 40
    invoke-static {v2}, Ljava/lang/Character;->isLetter(C)Z

    .line 41
    .line 42
    .line 43
    move-result v2

    .line 44
    if-eqz v2, :cond_1

    .line 45
    .line 46
    invoke-virtual {p0, v1}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    :try_start_0
    sget-object v2, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 51
    .line 52
    invoke-virtual {v0, v2}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    invoke-static {v0}, Lfhf;->y(Ljava/lang/String;)I

    .line 57
    .line 58
    .line 59
    move-result v0
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 60
    :goto_0
    move v3, v0

    .line 61
    move v0, v1

    .line 62
    goto :goto_1

    .line 63
    :catch_0
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    new-instance v0, Lorg/xml/sax/SAXException;

    .line 68
    .line 69
    const-string v1, "Invalid length unit specifier: "

    .line 70
    .line 71
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    invoke-direct {v0, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    throw v0

    .line 79
    :cond_1
    :goto_1
    :try_start_1
    invoke-static {p0, v0}, Lele;->F(Ljava/lang/String;I)F

    .line 80
    .line 81
    .line 82
    move-result v0

    .line 83
    new-instance v1, Leip;

    .line 84
    .line 85
    invoke-direct {v1, v0, v3}, Leip;-><init>(FI)V
    :try_end_1
    .catch Ljava/lang/NumberFormatException; {:try_start_1 .. :try_end_1} :catch_1

    .line 86
    .line 87
    .line 88
    return-object v1

    .line 89
    :catch_1
    move-exception v0

    .line 90
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    move-result-object p0

    .line 94
    new-instance v1, Lorg/xml/sax/SAXException;

    .line 95
    .line 96
    const-string v2, "Invalid length value: "

    .line 97
    .line 98
    invoke-virtual {v2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    invoke-direct {v1, p0, v0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;Ljava/lang/Exception;)V

    .line 103
    .line 104
    .line 105
    throw v1

    .line 106
    :cond_2
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 107
    .line 108
    const-string v0, "Invalid length value (empty string)"

    .line 109
    .line 110
    invoke-direct {p0, v0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 111
    .line 112
    .line 113
    throw p0
.end method

.method public static c(Leje;Ljava/lang/String;Ljava/lang/String;)V
    .locals 11

    .line 1
    invoke-virtual {p2}, Ljava/lang/String;->length()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_3c

    .line 6
    .line 7
    const-string v0, "inherit"

    .line 8
    .line 9
    invoke-virtual {p2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_3c

    .line 14
    .line 15
    invoke-static {p1}, Lelb;->a(Ljava/lang/String;)Lelb;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    invoke-virtual {v0}, Lelb;->ordinal()I

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    const-string v1, "auto"

    .line 24
    .line 25
    const/4 v2, 0x5

    .line 26
    const/4 v3, 0x0

    .line 27
    const/4 v4, 0x1

    .line 28
    if-eq v0, v4, :cond_38

    .line 29
    .line 30
    const/4 v5, 0x2

    .line 31
    if-eq v0, v5, :cond_37

    .line 32
    .line 33
    const/4 v6, 0x4

    .line 34
    if-eq v0, v6, :cond_36

    .line 35
    .line 36
    if-eq v0, v2, :cond_35

    .line 37
    .line 38
    const/16 v7, 0x8

    .line 39
    .line 40
    if-eq v0, v7, :cond_32

    .line 41
    .line 42
    const/16 v7, 0x23

    .line 43
    .line 44
    if-eq v0, v7, :cond_31

    .line 45
    .line 46
    const/16 v7, 0x28

    .line 47
    .line 48
    if-eq v0, v7, :cond_30

    .line 49
    .line 50
    const/16 v7, 0x2a

    .line 51
    .line 52
    const-string v8, "visible"

    .line 53
    .line 54
    if-eq v0, v7, :cond_2d

    .line 55
    .line 56
    const/16 v1, 0x4e

    .line 57
    .line 58
    const-string v7, "none"

    .line 59
    .line 60
    if-eq v0, v1, :cond_2a

    .line 61
    .line 62
    const/16 v1, 0x3a

    .line 63
    .line 64
    const-string v9, "currentColor"

    .line 65
    .line 66
    if-eq v0, v1, :cond_28

    .line 67
    .line 68
    const/16 v1, 0x3b

    .line 69
    .line 70
    if-eq v0, v1, :cond_27

    .line 71
    .line 72
    const/16 v1, 0x4a

    .line 73
    .line 74
    const/4 v10, 0x3

    .line 75
    if-eq v0, v1, :cond_23

    .line 76
    .line 77
    const/16 v1, 0x4b

    .line 78
    .line 79
    if-eq v0, v1, :cond_1d

    .line 80
    .line 81
    const/4 v1, -0x1

    .line 82
    const-string v2, "|"

    .line 83
    .line 84
    const/16 v6, 0x7c

    .line 85
    .line 86
    packed-switch v0, :pswitch_data_0

    .line 87
    .line 88
    .line 89
    packed-switch v0, :pswitch_data_1

    .line 90
    .line 91
    .line 92
    const-string p1, "round"

    .line 93
    .line 94
    packed-switch v0, :pswitch_data_2

    .line 95
    .line 96
    .line 97
    packed-switch v0, :pswitch_data_3

    .line 98
    .line 99
    .line 100
    return-void

    .line 101
    :pswitch_0
    invoke-virtual {p2, v6}, Ljava/lang/String;->indexOf(I)I

    .line 102
    .line 103
    .line 104
    move-result p1

    .line 105
    if-gez p1, :cond_0

    .line 106
    .line 107
    new-instance p1, Ljava/lang/StringBuilder;

    .line 108
    .line 109
    invoke-direct {p1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 113
    .line 114
    .line 115
    invoke-virtual {p1, v6}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 116
    .line 117
    .line 118
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 119
    .line 120
    .line 121
    move-result-object p1

    .line 122
    const-string v0, "|visible|hidden|collapse|"

    .line 123
    .line 124
    invoke-virtual {v0, p1}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    .line 125
    .line 126
    .line 127
    move-result p1

    .line 128
    if-eq p1, v1, :cond_0

    .line 129
    .line 130
    invoke-virtual {p2, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 131
    .line 132
    .line 133
    move-result p1

    .line 134
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 135
    .line 136
    .line 137
    move-result-object p1

    .line 138
    iput-object p1, p0, Leje;->t:Ljava/lang/Boolean;

    .line 139
    .line 140
    iget-wide p1, p0, Leje;->a:J

    .line 141
    .line 142
    const-wide/32 v0, 0x2000000

    .line 143
    .line 144
    .line 145
    or-long/2addr p1, v0

    .line 146
    iput-wide p1, p0, Leje;->a:J

    .line 147
    .line 148
    return-void

    .line 149
    :cond_0
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 150
    .line 151
    .line 152
    move-result-object p0

    .line 153
    new-instance p1, Lorg/xml/sax/SAXException;

    .line 154
    .line 155
    const-string p2, "Invalid value for \"visibility\" attribute: "

    .line 156
    .line 157
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 158
    .line 159
    .line 160
    move-result-object p0

    .line 161
    invoke-direct {p1, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 162
    .line 163
    .line 164
    throw p1

    .line 165
    :pswitch_1
    invoke-static {p2}, Lele;->e(Ljava/lang/String;)F

    .line 166
    .line 167
    .line 168
    move-result p1

    .line 169
    invoke-static {p1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 170
    .line 171
    .line 172
    move-result-object p1

    .line 173
    iput-object p1, p0, Leje;->B:Ljava/lang/Float;

    .line 174
    .line 175
    iget-wide p1, p0, Leje;->a:J

    .line 176
    .line 177
    const-wide v0, 0x400000000L

    .line 178
    .line 179
    .line 180
    .line 181
    .line 182
    or-long/2addr p1, v0

    .line 183
    iput-wide p1, p0, Leje;->a:J

    .line 184
    .line 185
    return-void

    .line 186
    :pswitch_2
    invoke-virtual {p2, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 187
    .line 188
    .line 189
    move-result p1

    .line 190
    if-eqz p1, :cond_1

    .line 191
    .line 192
    sget-object p1, Leih;->a:Leih;

    .line 193
    .line 194
    iput-object p1, p0, Leje;->A:Lejo;

    .line 195
    .line 196
    goto :goto_0

    .line 197
    :cond_1
    invoke-static {p2}, Lele;->g(Ljava/lang/String;)Leig;

    .line 198
    .line 199
    .line 200
    move-result-object p1

    .line 201
    iput-object p1, p0, Leje;->A:Lejo;

    .line 202
    .line 203
    :goto_0
    iget-wide p1, p0, Leje;->a:J

    .line 204
    .line 205
    const-wide v0, 0x200000000L

    .line 206
    .line 207
    .line 208
    .line 209
    .line 210
    or-long/2addr p1, v0

    .line 211
    iput-wide p1, p0, Leje;->a:J

    .line 212
    .line 213
    return-void

    .line 214
    :pswitch_3
    invoke-static {p2}, Lele;->a(Ljava/lang/String;)Leip;

    .line 215
    .line 216
    .line 217
    move-result-object p1

    .line 218
    iput-object p1, p0, Leje;->f:Leip;

    .line 219
    .line 220
    iget-wide p1, p0, Leje;->a:J

    .line 221
    .line 222
    const-wide/16 v0, 0x20

    .line 223
    .line 224
    or-long/2addr p1, v0

    .line 225
    iput-wide p1, p0, Leje;->a:J

    .line 226
    .line 227
    return-void

    .line 228
    :pswitch_4
    invoke-static {p2}, Lele;->e(Ljava/lang/String;)F

    .line 229
    .line 230
    .line 231
    move-result p1

    .line 232
    invoke-static {p1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 233
    .line 234
    .line 235
    move-result-object p1

    .line 236
    iput-object p1, p0, Leje;->e:Ljava/lang/Float;

    .line 237
    .line 238
    iget-wide p1, p0, Leje;->a:J

    .line 239
    .line 240
    const-wide/16 v0, 0x10

    .line 241
    .line 242
    or-long/2addr p1, v0

    .line 243
    iput-wide p1, p0, Leje;->a:J

    .line 244
    .line 245
    return-void

    .line 246
    :pswitch_5
    invoke-static {p2}, Lele;->d(Ljava/lang/String;)F

    .line 247
    .line 248
    .line 249
    move-result p1

    .line 250
    invoke-static {p1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 251
    .line 252
    .line 253
    move-result-object p1

    .line 254
    iput-object p1, p0, Leje;->g:Ljava/lang/Float;

    .line 255
    .line 256
    iget-wide p1, p0, Leje;->a:J

    .line 257
    .line 258
    const-wide/16 v0, 0x100

    .line 259
    .line 260
    or-long/2addr p1, v0

    .line 261
    iput-wide p1, p0, Leje;->a:J

    .line 262
    .line 263
    return-void

    .line 264
    :pswitch_6
    const-string v0, "miter"

    .line 265
    .line 266
    invoke-virtual {v0, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 267
    .line 268
    .line 269
    move-result v0

    .line 270
    if-nez v0, :cond_3

    .line 271
    .line 272
    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 273
    .line 274
    .line 275
    move-result p1

    .line 276
    if-eqz p1, :cond_2

    .line 277
    .line 278
    move v4, v5

    .line 279
    goto :goto_1

    .line 280
    :cond_2
    const-string p1, "bevel"

    .line 281
    .line 282
    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 283
    .line 284
    .line 285
    move-result p1

    .line 286
    if-eqz p1, :cond_4

    .line 287
    .line 288
    move v4, v10

    .line 289
    :cond_3
    :goto_1
    iput v4, p0, Leje;->E:I

    .line 290
    .line 291
    iget-wide p1, p0, Leje;->a:J

    .line 292
    .line 293
    const-wide/16 v0, 0x80

    .line 294
    .line 295
    or-long/2addr p1, v0

    .line 296
    iput-wide p1, p0, Leje;->a:J

    .line 297
    .line 298
    return-void

    .line 299
    :cond_4
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 300
    .line 301
    .line 302
    move-result-object p0

    .line 303
    new-instance p1, Lorg/xml/sax/SAXException;

    .line 304
    .line 305
    const-string p2, "Invalid stroke-linejoin property: "

    .line 306
    .line 307
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 308
    .line 309
    .line 310
    move-result-object p0

    .line 311
    invoke-direct {p1, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 312
    .line 313
    .line 314
    throw p1

    .line 315
    :pswitch_7
    const-string v0, "butt"

    .line 316
    .line 317
    invoke-virtual {v0, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 318
    .line 319
    .line 320
    move-result v0

    .line 321
    if-nez v0, :cond_6

    .line 322
    .line 323
    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 324
    .line 325
    .line 326
    move-result p1

    .line 327
    if-eqz p1, :cond_5

    .line 328
    .line 329
    move v4, v5

    .line 330
    goto :goto_2

    .line 331
    :cond_5
    const-string p1, "square"

    .line 332
    .line 333
    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 334
    .line 335
    .line 336
    move-result p1

    .line 337
    if-eqz p1, :cond_7

    .line 338
    .line 339
    move v4, v10

    .line 340
    :cond_6
    :goto_2
    iput v4, p0, Leje;->D:I

    .line 341
    .line 342
    iget-wide p1, p0, Leje;->a:J

    .line 343
    .line 344
    const-wide/16 v0, 0x40

    .line 345
    .line 346
    or-long/2addr p1, v0

    .line 347
    iput-wide p1, p0, Leje;->a:J

    .line 348
    .line 349
    return-void

    .line 350
    :cond_7
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 351
    .line 352
    .line 353
    move-result-object p0

    .line 354
    new-instance p1, Lorg/xml/sax/SAXException;

    .line 355
    .line 356
    const-string p2, "Invalid stroke-linecap property: "

    .line 357
    .line 358
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 359
    .line 360
    .line 361
    move-result-object p0

    .line 362
    invoke-direct {p1, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 363
    .line 364
    .line 365
    throw p1

    .line 366
    :pswitch_8
    invoke-static {p2}, Lele;->a(Ljava/lang/String;)Leip;

    .line 367
    .line 368
    .line 369
    move-result-object p1

    .line 370
    iput-object p1, p0, Leje;->i:Leip;

    .line 371
    .line 372
    iget-wide p1, p0, Leje;->a:J

    .line 373
    .line 374
    const-wide/16 v0, 0x400

    .line 375
    .line 376
    or-long/2addr p1, v0

    .line 377
    iput-wide p1, p0, Leje;->a:J

    .line 378
    .line 379
    return-void

    .line 380
    :pswitch_9
    invoke-virtual {v7, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 381
    .line 382
    .line 383
    move-result p1

    .line 384
    if-eqz p1, :cond_8

    .line 385
    .line 386
    iput-object v3, p0, Leje;->h:[Leip;

    .line 387
    .line 388
    goto/16 :goto_4

    .line 389
    .line 390
    :cond_8
    new-instance p1, Leld;

    .line 391
    .line 392
    invoke-direct {p1, p2}, Leld;-><init>(Ljava/lang/String;)V

    .line 393
    .line 394
    .line 395
    invoke-virtual {p1}, Leld;->j()V

    .line 396
    .line 397
    .line 398
    invoke-virtual {p1}, Leld;->m()Z

    .line 399
    .line 400
    .line 401
    move-result v0

    .line 402
    if-nez v0, :cond_c

    .line 403
    .line 404
    invoke-virtual {p1}, Leld;->e()Leip;

    .line 405
    .line 406
    .line 407
    move-result-object v0

    .line 408
    if-eqz v0, :cond_c

    .line 409
    .line 410
    invoke-virtual {v0}, Leip;->e()Z

    .line 411
    .line 412
    .line 413
    move-result v1

    .line 414
    const-string v2, "Invalid stroke-dasharray. Dash segemnts cannot be negative: "

    .line 415
    .line 416
    if-nez v1, :cond_d

    .line 417
    .line 418
    iget v1, v0, Leip;->a:F

    .line 419
    .line 420
    new-instance v4, Ljava/util/ArrayList;

    .line 421
    .line 422
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 423
    .line 424
    .line 425
    invoke-interface {v4, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 426
    .line 427
    .line 428
    :goto_3
    invoke-virtual {p1}, Leld;->m()Z

    .line 429
    .line 430
    .line 431
    move-result v0

    .line 432
    if-nez v0, :cond_b

    .line 433
    .line 434
    invoke-virtual {p1}, Leld;->o()Z

    .line 435
    .line 436
    .line 437
    invoke-virtual {p1}, Leld;->e()Leip;

    .line 438
    .line 439
    .line 440
    move-result-object v0

    .line 441
    if-eqz v0, :cond_a

    .line 442
    .line 443
    invoke-virtual {v0}, Leip;->e()Z

    .line 444
    .line 445
    .line 446
    move-result v5

    .line 447
    if-nez v5, :cond_9

    .line 448
    .line 449
    invoke-interface {v4, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 450
    .line 451
    .line 452
    iget v0, v0, Leip;->a:F

    .line 453
    .line 454
    add-float/2addr v1, v0

    .line 455
    goto :goto_3

    .line 456
    :cond_9
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 457
    .line 458
    .line 459
    move-result-object p0

    .line 460
    new-instance p1, Lorg/xml/sax/SAXException;

    .line 461
    .line 462
    invoke-virtual {v2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 463
    .line 464
    .line 465
    move-result-object p0

    .line 466
    invoke-direct {p1, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 467
    .line 468
    .line 469
    throw p1

    .line 470
    :cond_a
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 471
    .line 472
    .line 473
    move-result-object p0

    .line 474
    new-instance p1, Lorg/xml/sax/SAXException;

    .line 475
    .line 476
    const-string p2, "Invalid stroke-dasharray. Non-Length content found: "

    .line 477
    .line 478
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 479
    .line 480
    .line 481
    move-result-object p0

    .line 482
    invoke-direct {p1, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 483
    .line 484
    .line 485
    throw p1

    .line 486
    :cond_b
    const/4 p1, 0x0

    .line 487
    cmpl-float p1, v1, p1

    .line 488
    .line 489
    if-eqz p1, :cond_c

    .line 490
    .line 491
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 492
    .line 493
    .line 494
    move-result p1

    .line 495
    new-array p1, p1, [Leip;

    .line 496
    .line 497
    invoke-interface {v4, p1}, Ljava/util/List;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 498
    .line 499
    .line 500
    move-result-object p1

    .line 501
    move-object v3, p1

    .line 502
    check-cast v3, [Leip;

    .line 503
    .line 504
    :cond_c
    iput-object v3, p0, Leje;->h:[Leip;

    .line 505
    .line 506
    :goto_4
    iget-wide p1, p0, Leje;->a:J

    .line 507
    .line 508
    const-wide/16 v0, 0x200

    .line 509
    .line 510
    or-long/2addr p1, v0

    .line 511
    iput-wide p1, p0, Leje;->a:J

    .line 512
    .line 513
    return-void

    .line 514
    :cond_d
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 515
    .line 516
    .line 517
    move-result-object p0

    .line 518
    new-instance p1, Lorg/xml/sax/SAXException;

    .line 519
    .line 520
    invoke-virtual {v2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 521
    .line 522
    .line 523
    move-result-object p0

    .line 524
    invoke-direct {p1, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 525
    .line 526
    .line 527
    throw p1

    .line 528
    :pswitch_a
    const-string p1, "stroke"

    .line 529
    .line 530
    invoke-static {p2, p1}, Lele;->k(Ljava/lang/String;Ljava/lang/String;)Lejo;

    .line 531
    .line 532
    .line 533
    move-result-object p1

    .line 534
    iput-object p1, p0, Leje;->d:Lejo;

    .line 535
    .line 536
    iget-wide p1, p0, Leje;->a:J

    .line 537
    .line 538
    const-wide/16 v0, 0x8

    .line 539
    .line 540
    or-long/2addr p1, v0

    .line 541
    iput-wide p1, p0, Leje;->a:J

    .line 542
    .line 543
    return-void

    .line 544
    :pswitch_b
    invoke-static {p2}, Lele;->e(Ljava/lang/String;)F

    .line 545
    .line 546
    .line 547
    move-result p1

    .line 548
    invoke-static {p1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 549
    .line 550
    .line 551
    move-result-object p1

    .line 552
    iput-object p1, p0, Leje;->v:Ljava/lang/Float;

    .line 553
    .line 554
    iget-wide p1, p0, Leje;->a:J

    .line 555
    .line 556
    const-wide/32 v0, 0x8000000

    .line 557
    .line 558
    .line 559
    or-long/2addr p1, v0

    .line 560
    iput-wide p1, p0, Leje;->a:J

    .line 561
    .line 562
    return-void

    .line 563
    :pswitch_c
    invoke-virtual {p2, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 564
    .line 565
    .line 566
    move-result p1

    .line 567
    if-eqz p1, :cond_e

    .line 568
    .line 569
    sget-object p1, Leih;->a:Leih;

    .line 570
    .line 571
    iput-object p1, p0, Leje;->u:Lejo;

    .line 572
    .line 573
    goto :goto_5

    .line 574
    :cond_e
    invoke-static {p2}, Lele;->g(Ljava/lang/String;)Leig;

    .line 575
    .line 576
    .line 577
    move-result-object p1

    .line 578
    iput-object p1, p0, Leje;->u:Lejo;

    .line 579
    .line 580
    :goto_5
    iget-wide p1, p0, Leje;->a:J

    .line 581
    .line 582
    const-wide/32 v0, 0x4000000

    .line 583
    .line 584
    .line 585
    or-long/2addr p1, v0

    .line 586
    iput-wide p1, p0, Leje;->a:J

    .line 587
    .line 588
    return-void

    .line 589
    :pswitch_d
    invoke-static {p2, p1}, Lele;->l(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 590
    .line 591
    .line 592
    move-result-object p1

    .line 593
    iput-object p1, p0, Leje;->r:Ljava/lang/String;

    .line 594
    .line 595
    iget-wide p1, p0, Leje;->a:J

    .line 596
    .line 597
    const-wide/32 v0, 0x800000

    .line 598
    .line 599
    .line 600
    or-long/2addr p1, v0

    .line 601
    iput-wide p1, p0, Leje;->a:J

    .line 602
    .line 603
    return-void

    .line 604
    :pswitch_e
    invoke-static {p2, p1}, Lele;->l(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 605
    .line 606
    .line 607
    move-result-object p1

    .line 608
    iput-object p1, p0, Leje;->q:Ljava/lang/String;

    .line 609
    .line 610
    iget-wide p1, p0, Leje;->a:J

    .line 611
    .line 612
    const-wide/32 v0, 0x400000

    .line 613
    .line 614
    .line 615
    or-long/2addr p1, v0

    .line 616
    iput-wide p1, p0, Leje;->a:J

    .line 617
    .line 618
    return-void

    .line 619
    :pswitch_f
    invoke-static {p2, p1}, Lele;->l(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 620
    .line 621
    .line 622
    move-result-object p1

    .line 623
    iput-object p1, p0, Leje;->p:Ljava/lang/String;

    .line 624
    .line 625
    iget-wide p1, p0, Leje;->a:J

    .line 626
    .line 627
    const-wide/32 v0, 0x200000

    .line 628
    .line 629
    .line 630
    or-long/2addr p1, v0

    .line 631
    iput-wide p1, p0, Leje;->a:J

    .line 632
    .line 633
    return-void

    .line 634
    :pswitch_10
    invoke-static {p2, p1}, Lele;->l(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 635
    .line 636
    .line 637
    move-result-object p1

    .line 638
    iput-object p1, p0, Leje;->p:Ljava/lang/String;

    .line 639
    .line 640
    iget-object p1, p0, Leje;->p:Ljava/lang/String;

    .line 641
    .line 642
    iput-object p1, p0, Leje;->q:Ljava/lang/String;

    .line 643
    .line 644
    iput-object p1, p0, Leje;->r:Ljava/lang/String;

    .line 645
    .line 646
    iget-wide p1, p0, Leje;->a:J

    .line 647
    .line 648
    const-wide/32 v0, 0xe00000

    .line 649
    .line 650
    .line 651
    or-long/2addr p1, v0

    .line 652
    iput-wide p1, p0, Leje;->a:J

    .line 653
    .line 654
    return-void

    .line 655
    :pswitch_11
    invoke-static {p2}, Lele;->y(Ljava/lang/String;)I

    .line 656
    .line 657
    .line 658
    move-result p1

    .line 659
    if-eqz p1, :cond_f

    .line 660
    .line 661
    iput p1, p0, Leje;->F:I

    .line 662
    .line 663
    iget-wide p1, p0, Leje;->a:J

    .line 664
    .line 665
    const-wide/32 v0, 0x10000

    .line 666
    .line 667
    .line 668
    or-long/2addr p1, v0

    .line 669
    iput-wide p1, p0, Leje;->a:J

    .line 670
    .line 671
    return-void

    .line 672
    :cond_f
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 673
    .line 674
    .line 675
    move-result-object p0

    .line 676
    new-instance p1, Lorg/xml/sax/SAXException;

    .line 677
    .line 678
    const-string p2, "Invalid font-style property: "

    .line 679
    .line 680
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 681
    .line 682
    .line 683
    move-result-object p0

    .line 684
    invoke-direct {p1, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 685
    .line 686
    .line 687
    throw p1

    .line 688
    :pswitch_12
    invoke-static {p2}, Lela;->a(Ljava/lang/String;)Ljava/lang/Integer;

    .line 689
    .line 690
    .line 691
    move-result-object p1

    .line 692
    if-eqz p1, :cond_10

    .line 693
    .line 694
    iput-object p1, p0, Leje;->n:Ljava/lang/Integer;

    .line 695
    .line 696
    iget-wide p1, p0, Leje;->a:J

    .line 697
    .line 698
    const-wide/32 v0, 0x8000

    .line 699
    .line 700
    .line 701
    or-long/2addr p1, v0

    .line 702
    iput-wide p1, p0, Leje;->a:J

    .line 703
    .line 704
    return-void

    .line 705
    :cond_10
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 706
    .line 707
    .line 708
    move-result-object p0

    .line 709
    new-instance p1, Lorg/xml/sax/SAXException;

    .line 710
    .line 711
    const-string p2, "Invalid font-weight property: "

    .line 712
    .line 713
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 714
    .line 715
    .line 716
    move-result-object p0

    .line 717
    invoke-direct {p1, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 718
    .line 719
    .line 720
    throw p1

    .line 721
    :pswitch_13
    invoke-static {p2}, Lele;->h(Ljava/lang/String;)Leip;

    .line 722
    .line 723
    .line 724
    move-result-object p1

    .line 725
    iput-object p1, p0, Leje;->m:Leip;

    .line 726
    .line 727
    iget-wide p1, p0, Leje;->a:J

    .line 728
    .line 729
    const-wide/16 v0, 0x4000

    .line 730
    .line 731
    or-long/2addr p1, v0

    .line 732
    iput-wide p1, p0, Leje;->a:J

    .line 733
    .line 734
    return-void

    .line 735
    :pswitch_14
    invoke-static {p2}, Lele;->m(Ljava/lang/String;)Ljava/util/List;

    .line 736
    .line 737
    .line 738
    move-result-object p1

    .line 739
    iput-object p1, p0, Leje;->l:Ljava/util/List;

    .line 740
    .line 741
    iget-wide p1, p0, Leje;->a:J

    .line 742
    .line 743
    const-wide/16 v0, 0x2000

    .line 744
    .line 745
    or-long/2addr p1, v0

    .line 746
    iput-wide p1, p0, Leje;->a:J

    .line 747
    .line 748
    return-void

    .line 749
    :pswitch_15
    new-instance p1, Ljava/lang/StringBuilder;

    .line 750
    .line 751
    invoke-direct {p1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 752
    .line 753
    .line 754
    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 755
    .line 756
    .line 757
    invoke-virtual {p1, v6}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 758
    .line 759
    .line 760
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 761
    .line 762
    .line 763
    move-result-object p1

    .line 764
    const-string v0, "|caption|icon|menu|message-box|small-caption|status-bar|"

    .line 765
    .line 766
    invoke-virtual {v0, p1}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    .line 767
    .line 768
    .line 769
    move-result p1

    .line 770
    if-ne p1, v1, :cond_3c

    .line 771
    .line 772
    new-instance p1, Leld;

    .line 773
    .line 774
    invoke-direct {p1, p2}, Leld;-><init>(Ljava/lang/String;)V

    .line 775
    .line 776
    .line 777
    const/4 p2, 0x0

    .line 778
    move v1, p2

    .line 779
    move-object v0, v3

    .line 780
    move-object v2, v0

    .line 781
    :goto_6
    const/16 v5, 0x2f

    .line 782
    .line 783
    invoke-virtual {p1, v5}, Leld;->i(C)Ljava/lang/String;

    .line 784
    .line 785
    .line 786
    move-result-object v6

    .line 787
    invoke-virtual {p1}, Leld;->j()V

    .line 788
    .line 789
    .line 790
    if-eqz v6, :cond_1b

    .line 791
    .line 792
    if-eqz v0, :cond_11

    .line 793
    .line 794
    if-nez v1, :cond_14

    .line 795
    .line 796
    move v7, p2

    .line 797
    goto :goto_7

    .line 798
    :cond_11
    move v7, v1

    .line 799
    :goto_7
    const-string v8, "normal"

    .line 800
    .line 801
    invoke-virtual {v6, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 802
    .line 803
    .line 804
    move-result v8

    .line 805
    if-nez v8, :cond_1a

    .line 806
    .line 807
    if-nez v0, :cond_12

    .line 808
    .line 809
    invoke-static {v6}, Lela;->a(Ljava/lang/String;)Ljava/lang/Integer;

    .line 810
    .line 811
    .line 812
    move-result-object v0

    .line 813
    if-nez v0, :cond_1a

    .line 814
    .line 815
    :cond_12
    if-nez v7, :cond_13

    .line 816
    .line 817
    invoke-static {v6}, Lele;->y(Ljava/lang/String;)I

    .line 818
    .line 819
    .line 820
    move-result v1

    .line 821
    if-nez v1, :cond_1a

    .line 822
    .line 823
    goto :goto_8

    .line 824
    :cond_13
    move v1, v7

    .line 825
    :goto_8
    if-nez v2, :cond_14

    .line 826
    .line 827
    const-string v2, "small-caps"

    .line 828
    .line 829
    invoke-virtual {v6, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 830
    .line 831
    .line 832
    move-result v2

    .line 833
    if-eqz v2, :cond_14

    .line 834
    .line 835
    move-object v2, v6

    .line 836
    goto :goto_b

    .line 837
    :cond_14
    invoke-static {v6}, Lele;->h(Ljava/lang/String;)Leip;

    .line 838
    .line 839
    .line 840
    move-result-object p2

    .line 841
    invoke-virtual {p1, v5}, Leld;->k(C)Z

    .line 842
    .line 843
    .line 844
    move-result v2

    .line 845
    if-eqz v2, :cond_16

    .line 846
    .line 847
    invoke-virtual {p1}, Leld;->j()V

    .line 848
    .line 849
    .line 850
    const/16 v2, 0x20

    .line 851
    .line 852
    invoke-virtual {p1, v2}, Leld;->i(C)Ljava/lang/String;

    .line 853
    .line 854
    .line 855
    move-result-object v2

    .line 856
    if-eqz v2, :cond_15

    .line 857
    .line 858
    invoke-static {v2}, Lele;->a(Ljava/lang/String;)Leip;

    .line 859
    .line 860
    .line 861
    invoke-virtual {p1}, Leld;->j()V

    .line 862
    .line 863
    .line 864
    goto :goto_9

    .line 865
    :cond_15
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 866
    .line 867
    const-string p1, "Invalid font style attribute: missing line-height"

    .line 868
    .line 869
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 870
    .line 871
    .line 872
    throw p0

    .line 873
    :cond_16
    :goto_9
    invoke-virtual {p1}, Leld;->m()Z

    .line 874
    .line 875
    .line 876
    move-result v2

    .line 877
    if-nez v2, :cond_17

    .line 878
    .line 879
    iget v2, p1, Leld;->b:I

    .line 880
    .line 881
    iget v3, p1, Leld;->c:I

    .line 882
    .line 883
    iput v3, p1, Leld;->b:I

    .line 884
    .line 885
    iget-object p1, p1, Leld;->a:Ljava/lang/String;

    .line 886
    .line 887
    invoke-virtual {p1, v2}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 888
    .line 889
    .line 890
    move-result-object v3

    .line 891
    :cond_17
    invoke-static {v3}, Lele;->m(Ljava/lang/String;)Ljava/util/List;

    .line 892
    .line 893
    .line 894
    move-result-object p1

    .line 895
    iput-object p1, p0, Leje;->l:Ljava/util/List;

    .line 896
    .line 897
    iput-object p2, p0, Leje;->m:Leip;

    .line 898
    .line 899
    if-nez v0, :cond_18

    .line 900
    .line 901
    const/16 p1, 0x190

    .line 902
    .line 903
    goto :goto_a

    .line 904
    :cond_18
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 905
    .line 906
    .line 907
    move-result p1

    .line 908
    :goto_a
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 909
    .line 910
    .line 911
    move-result-object p1

    .line 912
    iput-object p1, p0, Leje;->n:Ljava/lang/Integer;

    .line 913
    .line 914
    if-eqz v1, :cond_19

    .line 915
    .line 916
    move v4, v1

    .line 917
    :cond_19
    iput v4, p0, Leje;->F:I

    .line 918
    .line 919
    iget-wide p1, p0, Leje;->a:J

    .line 920
    .line 921
    const-wide/32 v0, 0x1e000

    .line 922
    .line 923
    .line 924
    or-long/2addr p1, v0

    .line 925
    iput-wide p1, p0, Leje;->a:J

    .line 926
    .line 927
    return-void

    .line 928
    :cond_1a
    :goto_b
    goto/16 :goto_6

    .line 929
    .line 930
    :cond_1b
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 931
    .line 932
    const-string p1, "Invalid font style attribute: missing font size and family"

    .line 933
    .line 934
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 935
    .line 936
    .line 937
    throw p0

    .line 938
    :pswitch_16
    invoke-static {p2}, Lele;->e(Ljava/lang/String;)F

    .line 939
    .line 940
    .line 941
    move-result p1

    .line 942
    invoke-static {p1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 943
    .line 944
    .line 945
    move-result-object p1

    .line 946
    iput-object p1, p0, Leje;->c:Ljava/lang/Float;

    .line 947
    .line 948
    iget-wide p1, p0, Leje;->a:J

    .line 949
    .line 950
    const-wide/16 v0, 0x4

    .line 951
    .line 952
    or-long/2addr p1, v0

    .line 953
    iput-wide p1, p0, Leje;->a:J

    .line 954
    .line 955
    return-void

    .line 956
    :pswitch_17
    invoke-static {p2}, Lele;->x(Ljava/lang/String;)I

    .line 957
    .line 958
    .line 959
    move-result p1

    .line 960
    iput p1, p0, Leje;->C:I

    .line 961
    .line 962
    iget-wide p1, p0, Leje;->a:J

    .line 963
    .line 964
    const-wide/16 v0, 0x2

    .line 965
    .line 966
    or-long/2addr p1, v0

    .line 967
    iput-wide p1, p0, Leje;->a:J

    .line 968
    .line 969
    return-void

    .line 970
    :pswitch_18
    const-string p1, "fill"

    .line 971
    .line 972
    invoke-static {p2, p1}, Lele;->k(Ljava/lang/String;Ljava/lang/String;)Lejo;

    .line 973
    .line 974
    .line 975
    move-result-object p1

    .line 976
    iput-object p1, p0, Leje;->b:Lejo;

    .line 977
    .line 978
    iget-wide p1, p0, Leje;->a:J

    .line 979
    .line 980
    const-wide/16 v0, 0x1

    .line 981
    .line 982
    or-long/2addr p1, v0

    .line 983
    iput-wide p1, p0, Leje;->a:J

    .line 984
    .line 985
    return-void

    .line 986
    :pswitch_19
    invoke-virtual {p2, v6}, Ljava/lang/String;->indexOf(I)I

    .line 987
    .line 988
    .line 989
    move-result p1

    .line 990
    if-gez p1, :cond_1c

    .line 991
    .line 992
    new-instance p1, Ljava/lang/StringBuilder;

    .line 993
    .line 994
    invoke-direct {p1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 995
    .line 996
    .line 997
    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 998
    .line 999
    .line 1000
    invoke-virtual {p1, v6}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 1001
    .line 1002
    .line 1003
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 1004
    .line 1005
    .line 1006
    move-result-object p1

    .line 1007
    const-string v0, "|inline|block|list-item|run-in|compact|marker|table|inline-table|table-row-group|table-header-group|table-footer-group|table-row|table-column-group|table-column|table-cell|table-caption|none|"

    .line 1008
    .line 1009
    invoke-virtual {v0, p1}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    .line 1010
    .line 1011
    .line 1012
    move-result p1

    .line 1013
    if-eq p1, v1, :cond_1c

    .line 1014
    .line 1015
    invoke-virtual {p2, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1016
    .line 1017
    .line 1018
    move-result p1

    .line 1019
    xor-int/2addr p1, v4

    .line 1020
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 1021
    .line 1022
    .line 1023
    move-result-object p1

    .line 1024
    iput-object p1, p0, Leje;->s:Ljava/lang/Boolean;

    .line 1025
    .line 1026
    iget-wide p1, p0, Leje;->a:J

    .line 1027
    .line 1028
    const-wide/32 v0, 0x1000000

    .line 1029
    .line 1030
    .line 1031
    or-long/2addr p1, v0

    .line 1032
    iput-wide p1, p0, Leje;->a:J

    .line 1033
    .line 1034
    return-void

    .line 1035
    :cond_1c
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1036
    .line 1037
    .line 1038
    move-result-object p0

    .line 1039
    new-instance p1, Lorg/xml/sax/SAXException;

    .line 1040
    .line 1041
    const-string p2, "Invalid value for \"display\" attribute: "

    .line 1042
    .line 1043
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1044
    .line 1045
    .line 1046
    move-result-object p0

    .line 1047
    invoke-direct {p1, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 1048
    .line 1049
    .line 1050
    throw p1

    .line 1051
    :cond_1d
    invoke-virtual {v7, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1052
    .line 1053
    .line 1054
    move-result p1

    .line 1055
    if-eqz p1, :cond_1e

    .line 1056
    .line 1057
    move v2, v4

    .line 1058
    goto :goto_c

    .line 1059
    :cond_1e
    const-string p1, "underline"

    .line 1060
    .line 1061
    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1062
    .line 1063
    .line 1064
    move-result p1

    .line 1065
    if-eqz p1, :cond_1f

    .line 1066
    .line 1067
    move v2, v5

    .line 1068
    goto :goto_c

    .line 1069
    :cond_1f
    const-string p1, "overline"

    .line 1070
    .line 1071
    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1072
    .line 1073
    .line 1074
    move-result p1

    .line 1075
    if-eqz p1, :cond_20

    .line 1076
    .line 1077
    move v2, v10

    .line 1078
    goto :goto_c

    .line 1079
    :cond_20
    const-string p1, "line-through"

    .line 1080
    .line 1081
    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1082
    .line 1083
    .line 1084
    move-result p1

    .line 1085
    if-eqz p1, :cond_21

    .line 1086
    .line 1087
    move v2, v6

    .line 1088
    goto :goto_c

    .line 1089
    :cond_21
    const-string p1, "blink"

    .line 1090
    .line 1091
    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1092
    .line 1093
    .line 1094
    move-result p1

    .line 1095
    if-eqz p1, :cond_22

    .line 1096
    .line 1097
    :goto_c
    iput v2, p0, Leje;->G:I

    .line 1098
    .line 1099
    iget-wide p1, p0, Leje;->a:J

    .line 1100
    .line 1101
    const-wide/32 v0, 0x20000

    .line 1102
    .line 1103
    .line 1104
    or-long/2addr p1, v0

    .line 1105
    iput-wide p1, p0, Leje;->a:J

    .line 1106
    .line 1107
    return-void

    .line 1108
    :cond_22
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1109
    .line 1110
    .line 1111
    move-result-object p0

    .line 1112
    new-instance p1, Lorg/xml/sax/SAXException;

    .line 1113
    .line 1114
    const-string p2, "Invalid text-decoration property: "

    .line 1115
    .line 1116
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1117
    .line 1118
    .line 1119
    move-result-object p0

    .line 1120
    invoke-direct {p1, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 1121
    .line 1122
    .line 1123
    throw p1

    .line 1124
    :cond_23
    const-string p1, "start"

    .line 1125
    .line 1126
    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1127
    .line 1128
    .line 1129
    move-result p1

    .line 1130
    if-nez p1, :cond_25

    .line 1131
    .line 1132
    const-string p1, "middle"

    .line 1133
    .line 1134
    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1135
    .line 1136
    .line 1137
    move-result p1

    .line 1138
    if-eqz p1, :cond_24

    .line 1139
    .line 1140
    move v4, v5

    .line 1141
    goto :goto_d

    .line 1142
    :cond_24
    const-string p1, "end"

    .line 1143
    .line 1144
    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1145
    .line 1146
    .line 1147
    move-result p1

    .line 1148
    if-eqz p1, :cond_26

    .line 1149
    .line 1150
    move v4, v10

    .line 1151
    :cond_25
    :goto_d
    iput v4, p0, Leje;->I:I

    .line 1152
    .line 1153
    iget-wide p1, p0, Leje;->a:J

    .line 1154
    .line 1155
    const-wide/32 v0, 0x40000

    .line 1156
    .line 1157
    .line 1158
    or-long/2addr p1, v0

    .line 1159
    iput-wide p1, p0, Leje;->a:J

    .line 1160
    .line 1161
    return-void

    .line 1162
    :cond_26
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1163
    .line 1164
    .line 1165
    move-result-object p0

    .line 1166
    new-instance p1, Lorg/xml/sax/SAXException;

    .line 1167
    .line 1168
    const-string p2, "Invalid text-anchor property: "

    .line 1169
    .line 1170
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1171
    .line 1172
    .line 1173
    move-result-object p0

    .line 1174
    invoke-direct {p1, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 1175
    .line 1176
    .line 1177
    throw p1

    .line 1178
    :cond_27
    invoke-static {p2}, Lele;->e(Ljava/lang/String;)F

    .line 1179
    .line 1180
    .line 1181
    move-result p1

    .line 1182
    invoke-static {p1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 1183
    .line 1184
    .line 1185
    move-result-object p1

    .line 1186
    iput-object p1, p0, Leje;->z:Ljava/lang/Float;

    .line 1187
    .line 1188
    iget-wide p1, p0, Leje;->a:J

    .line 1189
    .line 1190
    const-wide v0, 0x100000000L

    .line 1191
    .line 1192
    .line 1193
    .line 1194
    .line 1195
    or-long/2addr p1, v0

    .line 1196
    iput-wide p1, p0, Leje;->a:J

    .line 1197
    .line 1198
    return-void

    .line 1199
    :cond_28
    invoke-virtual {p2, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1200
    .line 1201
    .line 1202
    move-result p1

    .line 1203
    if-eqz p1, :cond_29

    .line 1204
    .line 1205
    sget-object p1, Leih;->a:Leih;

    .line 1206
    .line 1207
    iput-object p1, p0, Leje;->y:Lejo;

    .line 1208
    .line 1209
    goto :goto_e

    .line 1210
    :cond_29
    invoke-static {p2}, Lele;->g(Ljava/lang/String;)Leig;

    .line 1211
    .line 1212
    .line 1213
    move-result-object p1

    .line 1214
    iput-object p1, p0, Leje;->y:Lejo;

    .line 1215
    .line 1216
    :goto_e
    iget-wide p1, p0, Leje;->a:J

    .line 1217
    .line 1218
    const-wide v0, 0x80000000L

    .line 1219
    .line 1220
    .line 1221
    .line 1222
    .line 1223
    or-long/2addr p1, v0

    .line 1224
    iput-wide p1, p0, Leje;->a:J

    .line 1225
    .line 1226
    return-void

    .line 1227
    :cond_2a
    invoke-virtual {v7, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1228
    .line 1229
    .line 1230
    move-result p1

    .line 1231
    if-nez p1, :cond_2b

    .line 1232
    .line 1233
    const-string p1, "non-scaling-stroke"

    .line 1234
    .line 1235
    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1236
    .line 1237
    .line 1238
    move-result p1

    .line 1239
    if-eqz p1, :cond_2c

    .line 1240
    .line 1241
    move v4, v5

    .line 1242
    :cond_2b
    iput v4, p0, Leje;->K:I

    .line 1243
    .line 1244
    iget-wide p1, p0, Leje;->a:J

    .line 1245
    .line 1246
    const-wide v0, 0x800000000L

    .line 1247
    .line 1248
    .line 1249
    .line 1250
    .line 1251
    or-long/2addr p1, v0

    .line 1252
    iput-wide p1, p0, Leje;->a:J

    .line 1253
    .line 1254
    return-void

    .line 1255
    :cond_2c
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1256
    .line 1257
    .line 1258
    move-result-object p0

    .line 1259
    new-instance p1, Lorg/xml/sax/SAXException;

    .line 1260
    .line 1261
    const-string p2, "Invalid vector-effect property: "

    .line 1262
    .line 1263
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1264
    .line 1265
    .line 1266
    move-result-object p0

    .line 1267
    invoke-direct {p1, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 1268
    .line 1269
    .line 1270
    throw p1

    .line 1271
    :cond_2d
    invoke-virtual {v8, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1272
    .line 1273
    .line 1274
    move-result p1

    .line 1275
    if-nez p1, :cond_2f

    .line 1276
    .line 1277
    invoke-virtual {v1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1278
    .line 1279
    .line 1280
    move-result p1

    .line 1281
    if-nez p1, :cond_2f

    .line 1282
    .line 1283
    const-string p1, "hidden"

    .line 1284
    .line 1285
    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1286
    .line 1287
    .line 1288
    move-result p1

    .line 1289
    if-nez p1, :cond_2e

    .line 1290
    .line 1291
    const-string p1, "scroll"

    .line 1292
    .line 1293
    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1294
    .line 1295
    .line 1296
    move-result p1

    .line 1297
    if-nez p1, :cond_2e

    .line 1298
    .line 1299
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1300
    .line 1301
    .line 1302
    move-result-object p0

    .line 1303
    new-instance p1, Lorg/xml/sax/SAXException;

    .line 1304
    .line 1305
    const-string p2, "Invalid toverflow property: "

    .line 1306
    .line 1307
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1308
    .line 1309
    .line 1310
    move-result-object p0

    .line 1311
    invoke-direct {p1, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 1312
    .line 1313
    .line 1314
    throw p1

    .line 1315
    :cond_2e
    sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 1316
    .line 1317
    goto :goto_f

    .line 1318
    :cond_2f
    sget-object p1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 1319
    .line 1320
    :goto_f
    iput-object p1, p0, Leje;->o:Ljava/lang/Boolean;

    .line 1321
    .line 1322
    iget-wide p1, p0, Leje;->a:J

    .line 1323
    .line 1324
    const-wide/32 v0, 0x80000

    .line 1325
    .line 1326
    .line 1327
    or-long/2addr p1, v0

    .line 1328
    iput-wide p1, p0, Leje;->a:J

    .line 1329
    .line 1330
    return-void

    .line 1331
    :cond_30
    invoke-static {p2}, Lele;->e(Ljava/lang/String;)F

    .line 1332
    .line 1333
    .line 1334
    move-result p1

    .line 1335
    invoke-static {p1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 1336
    .line 1337
    .line 1338
    move-result-object p1

    .line 1339
    iput-object p1, p0, Leje;->j:Ljava/lang/Float;

    .line 1340
    .line 1341
    iget-wide p1, p0, Leje;->a:J

    .line 1342
    .line 1343
    const-wide/16 v0, 0x800

    .line 1344
    .line 1345
    or-long/2addr p1, v0

    .line 1346
    iput-wide p1, p0, Leje;->a:J

    .line 1347
    .line 1348
    return-void

    .line 1349
    :cond_31
    invoke-static {p2, p1}, Lele;->l(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 1350
    .line 1351
    .line 1352
    move-result-object p1

    .line 1353
    iput-object p1, p0, Leje;->x:Ljava/lang/String;

    .line 1354
    .line 1355
    iget-wide p1, p0, Leje;->a:J

    .line 1356
    .line 1357
    const-wide/32 v0, 0x40000000

    .line 1358
    .line 1359
    .line 1360
    or-long/2addr p1, v0

    .line 1361
    iput-wide p1, p0, Leje;->a:J

    .line 1362
    .line 1363
    return-void

    .line 1364
    :cond_32
    const-string p1, "ltr"

    .line 1365
    .line 1366
    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1367
    .line 1368
    .line 1369
    move-result p1

    .line 1370
    if-nez p1, :cond_33

    .line 1371
    .line 1372
    const-string p1, "rtl"

    .line 1373
    .line 1374
    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1375
    .line 1376
    .line 1377
    move-result p1

    .line 1378
    if-eqz p1, :cond_34

    .line 1379
    .line 1380
    move v4, v5

    .line 1381
    :cond_33
    iput v4, p0, Leje;->H:I

    .line 1382
    .line 1383
    iget-wide p1, p0, Leje;->a:J

    .line 1384
    .line 1385
    const-wide v0, 0x1000000000L

    .line 1386
    .line 1387
    .line 1388
    .line 1389
    .line 1390
    or-long/2addr p1, v0

    .line 1391
    iput-wide p1, p0, Leje;->a:J

    .line 1392
    .line 1393
    return-void

    .line 1394
    :cond_34
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1395
    .line 1396
    .line 1397
    move-result-object p0

    .line 1398
    new-instance p1, Lorg/xml/sax/SAXException;

    .line 1399
    .line 1400
    const-string p2, "Invalid direction property: "

    .line 1401
    .line 1402
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1403
    .line 1404
    .line 1405
    move-result-object p0

    .line 1406
    invoke-direct {p1, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 1407
    .line 1408
    .line 1409
    throw p1

    .line 1410
    :cond_35
    invoke-static {p2}, Lele;->g(Ljava/lang/String;)Leig;

    .line 1411
    .line 1412
    .line 1413
    move-result-object p1

    .line 1414
    iput-object p1, p0, Leje;->k:Leig;

    .line 1415
    .line 1416
    iget-wide p1, p0, Leje;->a:J

    .line 1417
    .line 1418
    const-wide/16 v0, 0x1000

    .line 1419
    .line 1420
    or-long/2addr p1, v0

    .line 1421
    iput-wide p1, p0, Leje;->a:J

    .line 1422
    .line 1423
    return-void

    .line 1424
    :cond_36
    invoke-static {p2}, Lele;->x(Ljava/lang/String;)I

    .line 1425
    .line 1426
    .line 1427
    move-result p1

    .line 1428
    iput p1, p0, Leje;->J:I

    .line 1429
    .line 1430
    iget-wide p1, p0, Leje;->a:J

    .line 1431
    .line 1432
    const-wide/32 v0, 0x20000000

    .line 1433
    .line 1434
    .line 1435
    or-long/2addr p1, v0

    .line 1436
    iput-wide p1, p0, Leje;->a:J

    .line 1437
    .line 1438
    goto :goto_10

    .line 1439
    :cond_37
    invoke-static {p2, p1}, Lele;->l(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 1440
    .line 1441
    .line 1442
    move-result-object p1

    .line 1443
    iput-object p1, p0, Leje;->w:Ljava/lang/String;

    .line 1444
    .line 1445
    iget-wide p1, p0, Leje;->a:J

    .line 1446
    .line 1447
    const-wide/32 v0, 0x10000000

    .line 1448
    .line 1449
    .line 1450
    or-long/2addr p1, v0

    .line 1451
    iput-wide p1, p0, Leje;->a:J

    .line 1452
    .line 1453
    goto :goto_10

    .line 1454
    :cond_38
    invoke-virtual {v1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1455
    .line 1456
    .line 1457
    move-result p1

    .line 1458
    if-nez p1, :cond_39

    .line 1459
    .line 1460
    sget-object p1, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 1461
    .line 1462
    invoke-virtual {p2, p1}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 1463
    .line 1464
    .line 1465
    move-result-object p1

    .line 1466
    const-string v0, "rect("

    .line 1467
    .line 1468
    invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 1469
    .line 1470
    .line 1471
    move-result p1

    .line 1472
    if-eqz p1, :cond_3b

    .line 1473
    .line 1474
    new-instance p1, Leld;

    .line 1475
    .line 1476
    invoke-virtual {p2, v2}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 1477
    .line 1478
    .line 1479
    move-result-object v0

    .line 1480
    invoke-direct {p1, v0}, Leld;-><init>(Ljava/lang/String;)V

    .line 1481
    .line 1482
    .line 1483
    invoke-virtual {p1}, Leld;->j()V

    .line 1484
    .line 1485
    .line 1486
    invoke-static {p1}, Lele;->i(Leld;)Leip;

    .line 1487
    .line 1488
    .line 1489
    move-result-object v0

    .line 1490
    invoke-virtual {p1}, Leld;->o()Z

    .line 1491
    .line 1492
    .line 1493
    invoke-static {p1}, Lele;->i(Leld;)Leip;

    .line 1494
    .line 1495
    .line 1496
    move-result-object v1

    .line 1497
    invoke-virtual {p1}, Leld;->o()Z

    .line 1498
    .line 1499
    .line 1500
    invoke-static {p1}, Lele;->i(Leld;)Leip;

    .line 1501
    .line 1502
    .line 1503
    move-result-object v2

    .line 1504
    invoke-virtual {p1}, Leld;->o()Z

    .line 1505
    .line 1506
    .line 1507
    invoke-static {p1}, Lele;->i(Leld;)Leip;

    .line 1508
    .line 1509
    .line 1510
    move-result-object v3

    .line 1511
    invoke-virtual {p1}, Leld;->j()V

    .line 1512
    .line 1513
    .line 1514
    const/16 v4, 0x29

    .line 1515
    .line 1516
    invoke-virtual {p1, v4}, Leld;->k(C)Z

    .line 1517
    .line 1518
    .line 1519
    move-result p1

    .line 1520
    if-eqz p1, :cond_3a

    .line 1521
    .line 1522
    new-instance p1, Lcsv;

    .line 1523
    .line 1524
    invoke-direct {p1, v0, v1, v2, v3}, Lcsv;-><init>(Leip;Leip;Leip;Leip;)V

    .line 1525
    .line 1526
    .line 1527
    move-object v3, p1

    .line 1528
    :cond_39
    iput-object v3, p0, Leje;->L:Lcsv;

    .line 1529
    .line 1530
    iget-wide p1, p0, Leje;->a:J

    .line 1531
    .line 1532
    const-wide/32 v0, 0x100000

    .line 1533
    .line 1534
    .line 1535
    or-long/2addr p1, v0

    .line 1536
    iput-wide p1, p0, Leje;->a:J

    .line 1537
    .line 1538
    goto :goto_10

    .line 1539
    :cond_3a
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1540
    .line 1541
    .line 1542
    move-result-object p0

    .line 1543
    new-instance p1, Lorg/xml/sax/SAXException;

    .line 1544
    .line 1545
    const-string p2, "Bad rect() clip definition: "

    .line 1546
    .line 1547
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1548
    .line 1549
    .line 1550
    move-result-object p0

    .line 1551
    invoke-direct {p1, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 1552
    .line 1553
    .line 1554
    throw p1

    .line 1555
    :cond_3b
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 1556
    .line 1557
    const-string p1, "Invalid clip attribute shape. Only rect() is supported."

    .line 1558
    .line 1559
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 1560
    .line 1561
    .line 1562
    throw p0

    .line 1563
    :cond_3c
    :goto_10
    return-void

    .line 1564
    nop

    .line 1565
    :pswitch_data_0
    .packed-switch 0xe
        :pswitch_19
        :pswitch_18
        :pswitch_17
        :pswitch_16
        :pswitch_15
        :pswitch_14
        :pswitch_13
        :pswitch_12
        :pswitch_11
    .end packed-switch

    .line 1566
    .line 1567
    .line 1568
    .line 1569
    .line 1570
    .line 1571
    .line 1572
    .line 1573
    .line 1574
    .line 1575
    .line 1576
    .line 1577
    .line 1578
    .line 1579
    .line 1580
    .line 1581
    .line 1582
    .line 1583
    .line 1584
    .line 1585
    .line 1586
    .line 1587
    :pswitch_data_1
    .packed-switch 0x1c
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
    .end packed-switch

    .line 1588
    .line 1589
    .line 1590
    .line 1591
    .line 1592
    .line 1593
    .line 1594
    .line 1595
    .line 1596
    .line 1597
    .line 1598
    .line 1599
    :pswitch_data_2
    .packed-switch 0x3e
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
    .end packed-switch

    .line 1600
    .line 1601
    .line 1602
    .line 1603
    .line 1604
    .line 1605
    .line 1606
    .line 1607
    .line 1608
    .line 1609
    .line 1610
    .line 1611
    .line 1612
    .line 1613
    .line 1614
    .line 1615
    .line 1616
    .line 1617
    .line 1618
    .line 1619
    .line 1620
    .line 1621
    .line 1622
    .line 1623
    :pswitch_data_3
    .packed-switch 0x58
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method private static d(Ljava/lang/String;)F
    .locals 1

    .line 1
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-static {p0, v0}, Lele;->F(Ljava/lang/String;I)F

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0

    .line 12
    :cond_0
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 13
    .line 14
    const-string v0, "Invalid float value (empty string)"

    .line 15
    .line 16
    invoke-direct {p0, v0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    throw p0
.end method

.method private static e(Ljava/lang/String;)F
    .locals 2

    .line 1
    invoke-static {p0}, Lele;->d(Ljava/lang/String;)F

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/4 v0, 0x0

    .line 6
    cmpg-float v1, p0, v0

    .line 7
    .line 8
    if-ltz v1, :cond_0

    .line 9
    .line 10
    const/high16 v0, 0x3f800000    # 1.0f

    .line 11
    .line 12
    cmpl-float v1, p0, v0

    .line 13
    .line 14
    if-lez v1, :cond_1

    .line 15
    .line 16
    :cond_0
    move p0, v0

    .line 17
    :cond_1
    return p0
.end method

.method private static f(F)I
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    cmpg-float v0, p0, v0

    .line 3
    .line 4
    if-gez v0, :cond_0

    .line 5
    .line 6
    const/4 p0, 0x0

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/high16 v0, 0x437f0000    # 255.0f

    .line 9
    .line 10
    cmpl-float v0, p0, v0

    .line 11
    .line 12
    if-lez v0, :cond_1

    .line 13
    .line 14
    const/16 p0, 0xff

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_1
    invoke-static {p0}, Ljava/lang/Math;->round(F)I

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    :goto_0
    return p0
.end method

.method private static g(Ljava/lang/String;)Leig;
    .locals 11

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Ljava/lang/String;->charAt(I)C

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    const/16 v1, 0x23

    .line 7
    .line 8
    const/4 v2, 0x4

    .line 9
    if-ne v0, v1, :cond_7

    .line 10
    .line 11
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    const/4 v1, 0x0

    .line 16
    const/4 v3, 0x1

    .line 17
    if-le v0, v3, :cond_3

    .line 18
    .line 19
    const-wide/16 v4, 0x0

    .line 20
    .line 21
    move v6, v3

    .line 22
    :goto_0
    if-ge v6, v0, :cond_2

    .line 23
    .line 24
    invoke-virtual {p0, v6}, Ljava/lang/String;->charAt(I)C

    .line 25
    .line 26
    .line 27
    move-result v7

    .line 28
    const/16 v8, 0x30

    .line 29
    .line 30
    if-lt v7, v8, :cond_0

    .line 31
    .line 32
    const/16 v8, 0x39

    .line 33
    .line 34
    if-gt v7, v8, :cond_0

    .line 35
    .line 36
    shl-long/2addr v4, v2

    .line 37
    add-int/lit8 v7, v7, -0x30

    .line 38
    .line 39
    int-to-long v7, v7

    .line 40
    add-long/2addr v4, v7

    .line 41
    goto :goto_2

    .line 42
    :cond_0
    const/16 v8, 0x41

    .line 43
    .line 44
    const-wide/16 v9, 0xa

    .line 45
    .line 46
    if-lt v7, v8, :cond_1

    .line 47
    .line 48
    const/16 v8, 0x46

    .line 49
    .line 50
    if-gt v7, v8, :cond_1

    .line 51
    .line 52
    shl-long/2addr v4, v2

    .line 53
    add-int/lit8 v7, v7, -0x41

    .line 54
    .line 55
    goto :goto_1

    .line 56
    :cond_1
    const/16 v8, 0x61

    .line 57
    .line 58
    if-lt v7, v8, :cond_2

    .line 59
    .line 60
    const/16 v8, 0x66

    .line 61
    .line 62
    if-gt v7, v8, :cond_2

    .line 63
    .line 64
    shl-long/2addr v4, v2

    .line 65
    add-int/lit8 v7, v7, -0x61

    .line 66
    .line 67
    :goto_1
    int-to-long v7, v7

    .line 68
    add-long/2addr v4, v7

    .line 69
    add-long/2addr v4, v9

    .line 70
    :goto_2
    const-wide v7, 0xffffffffL

    .line 71
    .line 72
    .line 73
    .line 74
    .line 75
    cmp-long v7, v4, v7

    .line 76
    .line 77
    if-gtz v7, :cond_3

    .line 78
    .line 79
    add-int/lit8 v6, v6, 0x1

    .line 80
    .line 81
    goto :goto_0

    .line 82
    :cond_2
    if-eq v6, v3, :cond_3

    .line 83
    .line 84
    new-instance v1, Lehy;

    .line 85
    .line 86
    invoke-direct {v1, v4, v5, v6}, Lehy;-><init>(JI)V

    .line 87
    .line 88
    .line 89
    :cond_3
    const-string v0, "Bad hex colour value: "

    .line 90
    .line 91
    if-eqz v1, :cond_6

    .line 92
    .line 93
    iget v3, v1, Lehy;->a:I

    .line 94
    .line 95
    const/4 v4, 0x7

    .line 96
    if-ne v3, v4, :cond_4

    .line 97
    .line 98
    new-instance p0, Leig;

    .line 99
    .line 100
    invoke-virtual {v1}, Lehy;->a()I

    .line 101
    .line 102
    .line 103
    move-result v0

    .line 104
    invoke-direct {p0, v0}, Leig;-><init>(I)V

    .line 105
    .line 106
    .line 107
    return-object p0

    .line 108
    :cond_4
    if-ne v3, v2, :cond_5

    .line 109
    .line 110
    invoke-virtual {v1}, Lehy;->a()I

    .line 111
    .line 112
    .line 113
    move-result p0

    .line 114
    and-int/lit16 v0, p0, 0xf00

    .line 115
    .line 116
    and-int/lit16 v1, p0, 0xf0

    .line 117
    .line 118
    and-int/lit8 p0, p0, 0xf

    .line 119
    .line 120
    shl-int/lit8 v3, v0, 0xc

    .line 121
    .line 122
    const/high16 v4, -0x1000000

    .line 123
    .line 124
    or-int/2addr v3, v4

    .line 125
    shl-int/lit8 v0, v0, 0x8

    .line 126
    .line 127
    shl-int/lit8 v4, v1, 0x8

    .line 128
    .line 129
    shl-int/2addr v1, v2

    .line 130
    shl-int/lit8 v2, p0, 0x4

    .line 131
    .line 132
    or-int/2addr v3, v0

    .line 133
    or-int/2addr v3, v4

    .line 134
    or-int/2addr v3, v1

    .line 135
    or-int/2addr v3, v2

    .line 136
    new-instance v0, Leig;

    .line 137
    .line 138
    or-int/2addr v3, p0

    .line 139
    invoke-direct {v0, v3}, Leig;-><init>(I)V

    .line 140
    .line 141
    .line 142
    move-object p0, v0

    .line 143
    return-object p0

    .line 144
    :cond_5
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 145
    .line 146
    .line 147
    move-result-object p0

    .line 148
    new-instance v1, Lorg/xml/sax/SAXException;

    .line 149
    .line 150
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 151
    .line 152
    .line 153
    move-result-object p0

    .line 154
    invoke-direct {v1, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 155
    .line 156
    .line 157
    throw v1

    .line 158
    :cond_6
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 159
    .line 160
    .line 161
    move-result-object p0

    .line 162
    new-instance v1, Lorg/xml/sax/SAXException;

    .line 163
    .line 164
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 165
    .line 166
    .line 167
    move-result-object p0

    .line 168
    invoke-direct {v1, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 169
    .line 170
    .line 171
    throw v1

    .line 172
    :cond_7
    sget-object v0, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 173
    .line 174
    invoke-virtual {p0, v0}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 175
    .line 176
    .line 177
    move-result-object v0

    .line 178
    const-string v1, "rgb("

    .line 179
    .line 180
    invoke-virtual {v0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 181
    .line 182
    .line 183
    move-result v0

    .line 184
    if-eqz v0, :cond_c

    .line 185
    .line 186
    new-instance v0, Leld;

    .line 187
    .line 188
    invoke-virtual {p0, v2}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 189
    .line 190
    .line 191
    move-result-object v1

    .line 192
    invoke-direct {v0, v1}, Leld;-><init>(Ljava/lang/String;)V

    .line 193
    .line 194
    .line 195
    invoke-virtual {v0}, Leld;->j()V

    .line 196
    .line 197
    .line 198
    invoke-virtual {v0}, Leld;->b()F

    .line 199
    .line 200
    .line 201
    move-result v1

    .line 202
    invoke-static {v1}, Ljava/lang/Float;->isNaN(F)Z

    .line 203
    .line 204
    .line 205
    move-result v2

    .line 206
    const/high16 v3, 0x42c80000    # 100.0f

    .line 207
    .line 208
    const/high16 v4, 0x43800000    # 256.0f

    .line 209
    .line 210
    const/16 v5, 0x25

    .line 211
    .line 212
    if-nez v2, :cond_8

    .line 213
    .line 214
    invoke-virtual {v0, v5}, Leld;->k(C)Z

    .line 215
    .line 216
    .line 217
    move-result v2

    .line 218
    if-eqz v2, :cond_8

    .line 219
    .line 220
    mul-float/2addr v1, v4

    .line 221
    div-float/2addr v1, v3

    .line 222
    :cond_8
    invoke-virtual {v0, v1}, Leld;->a(F)F

    .line 223
    .line 224
    .line 225
    move-result v2

    .line 226
    invoke-static {v2}, Ljava/lang/Float;->isNaN(F)Z

    .line 227
    .line 228
    .line 229
    move-result v6

    .line 230
    if-nez v6, :cond_9

    .line 231
    .line 232
    invoke-virtual {v0, v5}, Leld;->k(C)Z

    .line 233
    .line 234
    .line 235
    move-result v6

    .line 236
    if-eqz v6, :cond_9

    .line 237
    .line 238
    mul-float/2addr v2, v4

    .line 239
    div-float/2addr v2, v3

    .line 240
    :cond_9
    invoke-virtual {v0, v2}, Leld;->a(F)F

    .line 241
    .line 242
    .line 243
    move-result v6

    .line 244
    invoke-static {v6}, Ljava/lang/Float;->isNaN(F)Z

    .line 245
    .line 246
    .line 247
    move-result v7

    .line 248
    if-nez v7, :cond_a

    .line 249
    .line 250
    invoke-virtual {v0, v5}, Leld;->k(C)Z

    .line 251
    .line 252
    .line 253
    move-result v5

    .line 254
    if-eqz v5, :cond_a

    .line 255
    .line 256
    mul-float/2addr v6, v4

    .line 257
    div-float/2addr v6, v3

    .line 258
    :cond_a
    invoke-virtual {v0}, Leld;->j()V

    .line 259
    .line 260
    .line 261
    invoke-static {v6}, Ljava/lang/Float;->isNaN(F)Z

    .line 262
    .line 263
    .line 264
    move-result v3

    .line 265
    if-nez v3, :cond_b

    .line 266
    .line 267
    const/16 v3, 0x29

    .line 268
    .line 269
    invoke-virtual {v0, v3}, Leld;->k(C)Z

    .line 270
    .line 271
    .line 272
    move-result v0

    .line 273
    if-eqz v0, :cond_b

    .line 274
    .line 275
    new-instance p0, Leig;

    .line 276
    .line 277
    invoke-static {v1}, Lele;->f(F)I

    .line 278
    .line 279
    .line 280
    move-result v0

    .line 281
    shl-int/lit8 v0, v0, 0x10

    .line 282
    .line 283
    invoke-static {v2}, Lele;->f(F)I

    .line 284
    .line 285
    .line 286
    move-result v1

    .line 287
    shl-int/lit8 v1, v1, 0x8

    .line 288
    .line 289
    invoke-static {v6}, Lele;->f(F)I

    .line 290
    .line 291
    .line 292
    move-result v2

    .line 293
    or-int/2addr v0, v1

    .line 294
    or-int/2addr v0, v2

    .line 295
    invoke-direct {p0, v0}, Leig;-><init>(I)V

    .line 296
    .line 297
    .line 298
    goto :goto_3

    .line 299
    :cond_b
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 300
    .line 301
    .line 302
    move-result-object p0

    .line 303
    new-instance v0, Lorg/xml/sax/SAXException;

    .line 304
    .line 305
    const-string v1, "Bad rgb() colour value: "

    .line 306
    .line 307
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 308
    .line 309
    .line 310
    move-result-object p0

    .line 311
    invoke-direct {v0, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 312
    .line 313
    .line 314
    throw v0

    .line 315
    :cond_c
    sget-object v0, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 316
    .line 317
    invoke-virtual {p0, v0}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 318
    .line 319
    .line 320
    move-result-object v0

    .line 321
    sget-object v1, Leky;->a:Ljava/util/Map;

    .line 322
    .line 323
    invoke-interface {v1, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 324
    .line 325
    .line 326
    move-result-object v0

    .line 327
    check-cast v0, Ljava/lang/Integer;

    .line 328
    .line 329
    if-eqz v0, :cond_d

    .line 330
    .line 331
    new-instance p0, Leig;

    .line 332
    .line 333
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 334
    .line 335
    .line 336
    move-result v0

    .line 337
    invoke-direct {p0, v0}, Leig;-><init>(I)V

    .line 338
    .line 339
    .line 340
    :goto_3
    return-object p0

    .line 341
    :cond_d
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 342
    .line 343
    .line 344
    move-result-object p0

    .line 345
    new-instance v0, Lorg/xml/sax/SAXException;

    .line 346
    .line 347
    const-string v1, "Invalid colour keyword: "

    .line 348
    .line 349
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 350
    .line 351
    .line 352
    move-result-object p0

    .line 353
    invoke-direct {v0, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 354
    .line 355
    .line 356
    throw v0
.end method

.method private static h(Ljava/lang/String;)Leip;
    .locals 1

    .line 1
    sget-object v0, Lekz;->a:Ljava/util/Map;

    .line 2
    .line 3
    invoke-interface {v0, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Leip;

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    invoke-static {p0}, Lele;->a(Ljava/lang/String;)Leip;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    :cond_0
    return-object v0
.end method

.method private static i(Leld;)Leip;
    .locals 1

    .line 1
    const-string v0, "auto"

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Leld;->l(Ljava/lang/String;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    new-instance p0, Leip;

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    invoke-direct {p0, v0}, Leip;-><init>(F)V

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    invoke-virtual {p0}, Leld;->e()Leip;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    :goto_0
    return-object p0
.end method

.method private static j(Ljava/lang/String;)Lejo;
    .locals 1

    .line 1
    const-string v0, "none"

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const-string v0, "currentColor"

    .line 12
    .line 13
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    sget-object p0, Leih;->a:Leih;

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_1
    invoke-static {p0}, Lele;->g(Ljava/lang/String;)Leig;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    :goto_0
    return-object p0
.end method

.method private static k(Ljava/lang/String;Ljava/lang/String;)Lejo;
    .locals 2

    .line 1
    const-string v0, "url("

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_2

    .line 8
    .line 9
    const-string v0, ")"

    .line 10
    .line 11
    invoke-virtual {p0, v0}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    const/4 v1, -0x1

    .line 16
    if-eq v0, v1, :cond_1

    .line 17
    .line 18
    const/4 p1, 0x4

    .line 19
    invoke-virtual {p0, p1, v0}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    add-int/lit8 v0, v0, 0x1

    .line 28
    .line 29
    invoke-virtual {p0, v0}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    invoke-virtual {p0}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    if-lez v0, :cond_0

    .line 42
    .line 43
    invoke-static {p0}, Lele;->j(Ljava/lang/String;)Lejo;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    goto :goto_0

    .line 48
    :cond_0
    const/4 p0, 0x0

    .line 49
    :goto_0
    new-instance v0, Leiu;

    .line 50
    .line 51
    invoke-direct {v0, p1, p0}, Leiu;-><init>(Ljava/lang/String;Lejo;)V

    .line 52
    .line 53
    .line 54
    goto :goto_1

    .line 55
    :cond_1
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 56
    .line 57
    const-string v0, "Bad "

    .line 58
    .line 59
    const-string v1, " attribute. Unterminated url() reference"

    .line 60
    .line 61
    invoke-static {p1, v0, v1}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    throw p0

    .line 69
    :cond_2
    invoke-static {p0}, Lele;->j(Ljava/lang/String;)Lejo;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    :goto_1
    return-object v0
.end method

.method private static l(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    .locals 2

    .line 1
    const-string v0, "none"

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const-string v0, "url("

    .line 12
    .line 13
    invoke-virtual {p0, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    const-string v0, ")"

    .line 20
    .line 21
    invoke-virtual {p0, v0}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    if-eqz v0, :cond_1

    .line 26
    .line 27
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 28
    .line 29
    .line 30
    move-result p1

    .line 31
    add-int/lit8 p1, p1, -0x1

    .line 32
    .line 33
    const/4 v0, 0x4

    .line 34
    invoke-virtual {p0, v0, p1}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    invoke-virtual {p0}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    :goto_0
    return-object p0

    .line 43
    :cond_1
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 44
    .line 45
    const-string v0, "Bad "

    .line 46
    .line 47
    const-string v1, " attribute. Expected \"none\" or \"url()\" format"

    .line 48
    .line 49
    invoke-static {p1, v0, v1}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    throw p0
.end method

.method private static m(Ljava/lang/String;)Ljava/util/List;
    .locals 2

    .line 1
    new-instance v0, Leld;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Leld;-><init>(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 p0, 0x0

    .line 7
    :goto_0
    invoke-virtual {v0}, Leld;->h()Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    const/16 v1, 0x2c

    .line 14
    .line 15
    invoke-virtual {v0, v1}, Leld;->i(C)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    :cond_0
    if-eqz v1, :cond_2

    .line 20
    .line 21
    if-nez p0, :cond_1

    .line 22
    .line 23
    new-instance p0, Ljava/util/ArrayList;

    .line 24
    .line 25
    invoke-direct {p0}, Ljava/util/ArrayList;-><init>()V

    .line 26
    .line 27
    .line 28
    :cond_1
    invoke-interface {p0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 29
    .line 30
    .line 31
    invoke-virtual {v0}, Leld;->o()Z

    .line 32
    .line 33
    .line 34
    invoke-virtual {v0}, Leld;->m()Z

    .line 35
    .line 36
    .line 37
    move-result v1

    .line 38
    if-eqz v1, :cond_3

    .line 39
    .line 40
    :cond_2
    return-object p0

    .line 41
    :cond_3
    goto :goto_0
.end method

.method private static n(Ljava/lang/String;)Ljava/util/List;
    .locals 5

    .line 1
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_4

    .line 6
    .line 7
    new-instance v0, Ljava/util/ArrayList;

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    invoke-direct {v0, v1}, Ljava/util/ArrayList;-><init>(I)V

    .line 11
    .line 12
    .line 13
    new-instance v2, Leld;

    .line 14
    .line 15
    invoke-direct {v2, p0}, Leld;-><init>(Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {v2}, Leld;->j()V

    .line 19
    .line 20
    .line 21
    :goto_0
    invoke-virtual {v2}, Leld;->m()Z

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    if-nez p0, :cond_3

    .line 26
    .line 27
    invoke-virtual {v2}, Leld;->b()F

    .line 28
    .line 29
    .line 30
    move-result p0

    .line 31
    invoke-static {p0}, Ljava/lang/Float;->isNaN(F)Z

    .line 32
    .line 33
    .line 34
    move-result v3

    .line 35
    if-eqz v3, :cond_1

    .line 36
    .line 37
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 38
    .line 39
    iget v0, v2, Leld;->b:I

    .line 40
    .line 41
    :goto_1
    invoke-virtual {v2}, Leld;->m()Z

    .line 42
    .line 43
    .line 44
    move-result v3

    .line 45
    if-nez v3, :cond_0

    .line 46
    .line 47
    iget-object v3, v2, Leld;->a:Ljava/lang/String;

    .line 48
    .line 49
    iget v4, v2, Leld;->b:I

    .line 50
    .line 51
    invoke-virtual {v3, v4}, Ljava/lang/String;->charAt(I)C

    .line 52
    .line 53
    .line 54
    move-result v3

    .line 55
    invoke-static {v3}, Leld;->r(I)Z

    .line 56
    .line 57
    .line 58
    move-result v3

    .line 59
    if-nez v3, :cond_0

    .line 60
    .line 61
    iget v3, v2, Leld;->b:I

    .line 62
    .line 63
    add-int/2addr v3, v1

    .line 64
    iput v3, v2, Leld;->b:I

    .line 65
    .line 66
    goto :goto_1

    .line 67
    :cond_0
    iget-object v1, v2, Leld;->a:Ljava/lang/String;

    .line 68
    .line 69
    iget v3, v2, Leld;->b:I

    .line 70
    .line 71
    invoke-virtual {v1, v0, v3}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    move-result-object v1

    .line 75
    iput v0, v2, Leld;->b:I

    .line 76
    .line 77
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    const-string v1, "Invalid length list value: "

    .line 82
    .line 83
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    invoke-direct {p0, v0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 88
    .line 89
    .line 90
    throw p0

    .line 91
    :cond_1
    invoke-virtual {v2}, Leld;->p()I

    .line 92
    .line 93
    .line 94
    move-result v3

    .line 95
    if-nez v3, :cond_2

    .line 96
    .line 97
    move v3, v1

    .line 98
    :cond_2
    new-instance v4, Leip;

    .line 99
    .line 100
    invoke-direct {v4, p0, v3}, Leip;-><init>(FI)V

    .line 101
    .line 102
    .line 103
    invoke-interface {v0, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 104
    .line 105
    .line 106
    invoke-virtual {v2}, Leld;->o()Z

    .line 107
    .line 108
    .line 109
    goto :goto_0

    .line 110
    :cond_3
    return-object v0

    .line 111
    :cond_4
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 112
    .line 113
    const-string v0, "Invalid length list (empty string)"

    .line 114
    .line 115
    invoke-direct {p0, v0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 116
    .line 117
    .line 118
    throw p0
.end method

.method private final o(Lorg/xml/sax/Attributes;)V
    .locals 5

    .line 1
    iget-object v0, p0, Lele;->b:Lejj;

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    new-instance v1, Leie;

    .line 6
    .line 7
    invoke-direct {v1}, Leji;-><init>()V

    .line 8
    .line 9
    .line 10
    iget-object v2, p0, Lele;->a:Leke;

    .line 11
    .line 12
    iput-object v2, v1, Leie;->t:Leke;

    .line 13
    .line 14
    iput-object v0, v1, Leie;->u:Lejj;

    .line 15
    .line 16
    invoke-static {v1, p1}, Lele;->A(Lejl;Lorg/xml/sax/Attributes;)V

    .line 17
    .line 18
    .line 19
    invoke-static {v1, p1}, Lele;->C(Lejl;Lorg/xml/sax/Attributes;)V

    .line 20
    .line 21
    .line 22
    invoke-static {v1, p1}, Lele;->I(Lein;Lorg/xml/sax/Attributes;)V

    .line 23
    .line 24
    .line 25
    invoke-static {v1, p1}, Lele;->z(Lejg;Lorg/xml/sax/Attributes;)V

    .line 26
    .line 27
    .line 28
    const/4 v0, 0x0

    .line 29
    :goto_0
    invoke-interface {p1}, Lorg/xml/sax/Attributes;->getLength()I

    .line 30
    .line 31
    .line 32
    move-result v2

    .line 33
    if-ge v0, v2, :cond_3

    .line 34
    .line 35
    invoke-interface {p1, v0}, Lorg/xml/sax/Attributes;->getValue(I)Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    invoke-virtual {v2}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    invoke-interface {p1, v0}, Lorg/xml/sax/Attributes;->getLocalName(I)Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object v3

    .line 47
    invoke-static {v3}, Lelb;->a(Ljava/lang/String;)Lelb;

    .line 48
    .line 49
    .line 50
    move-result-object v3

    .line 51
    invoke-virtual {v3}, Lelb;->ordinal()I

    .line 52
    .line 53
    .line 54
    move-result v3

    .line 55
    const/4 v4, 0x6

    .line 56
    if-eq v3, v4, :cond_1

    .line 57
    .line 58
    const/4 v4, 0x7

    .line 59
    if-eq v3, v4, :cond_0

    .line 60
    .line 61
    const/16 v4, 0x31

    .line 62
    .line 63
    if-ne v3, v4, :cond_2

    .line 64
    .line 65
    invoke-static {v2}, Lele;->a(Ljava/lang/String;)Leip;

    .line 66
    .line 67
    .line 68
    move-result-object v2

    .line 69
    iput-object v2, v1, Leie;->c:Leip;

    .line 70
    .line 71
    iget-object v2, v1, Leie;->c:Leip;

    .line 72
    .line 73
    invoke-virtual {v2}, Leip;->e()Z

    .line 74
    .line 75
    .line 76
    move-result v2

    .line 77
    if-eqz v2, :cond_2

    .line 78
    .line 79
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 80
    .line 81
    const-string p1, "Invalid <circle> element. r cannot be negative"

    .line 82
    .line 83
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    throw p0

    .line 87
    :cond_0
    invoke-static {v2}, Lele;->a(Ljava/lang/String;)Leip;

    .line 88
    .line 89
    .line 90
    move-result-object v2

    .line 91
    iput-object v2, v1, Leie;->b:Leip;

    .line 92
    .line 93
    goto :goto_1

    .line 94
    :cond_1
    invoke-static {v2}, Lele;->a(Ljava/lang/String;)Leip;

    .line 95
    .line 96
    .line 97
    move-result-object v2

    .line 98
    iput-object v2, v1, Leie;->a:Leip;

    .line 99
    .line 100
    :cond_2
    :goto_1
    add-int/lit8 v0, v0, 0x1

    .line 101
    .line 102
    goto :goto_0

    .line 103
    :cond_3
    iget-object p0, p0, Lele;->b:Lejj;

    .line 104
    .line 105
    invoke-interface {p0, v1}, Lejj;->b(Lejn;)V

    .line 106
    .line 107
    .line 108
    return-void

    .line 109
    :cond_4
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 110
    .line 111
    const-string p1, "Invalid document. Root element must be <svg>"

    .line 112
    .line 113
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 114
    .line 115
    .line 116
    throw p0
.end method

.method private final p(Lorg/xml/sax/Attributes;)V
    .locals 5

    .line 1
    iget-object v0, p0, Lele;->b:Lejj;

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    new-instance v0, Leif;

    .line 6
    .line 7
    invoke-direct {v0}, Lejh;-><init>()V

    .line 8
    .line 9
    .line 10
    iget-object v1, p0, Lele;->a:Leke;

    .line 11
    .line 12
    iput-object v1, v0, Leif;->t:Leke;

    .line 13
    .line 14
    iget-object v1, p0, Lele;->b:Lejj;

    .line 15
    .line 16
    iput-object v1, v0, Leif;->u:Lejj;

    .line 17
    .line 18
    invoke-static {v0, p1}, Lele;->A(Lejl;Lorg/xml/sax/Attributes;)V

    .line 19
    .line 20
    .line 21
    invoke-static {v0, p1}, Lele;->C(Lejl;Lorg/xml/sax/Attributes;)V

    .line 22
    .line 23
    .line 24
    invoke-static {v0, p1}, Lele;->I(Lein;Lorg/xml/sax/Attributes;)V

    .line 25
    .line 26
    .line 27
    invoke-static {v0, p1}, Lele;->z(Lejg;Lorg/xml/sax/Attributes;)V

    .line 28
    .line 29
    .line 30
    const/4 v1, 0x0

    .line 31
    :goto_0
    invoke-interface {p1}, Lorg/xml/sax/Attributes;->getLength()I

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    if-ge v1, v2, :cond_3

    .line 36
    .line 37
    invoke-interface {p1, v1}, Lorg/xml/sax/Attributes;->getValue(I)Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object v2

    .line 41
    invoke-virtual {v2}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    invoke-interface {p1, v1}, Lorg/xml/sax/Attributes;->getLocalName(I)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object v3

    .line 49
    invoke-static {v3}, Lelb;->a(Ljava/lang/String;)Lelb;

    .line 50
    .line 51
    .line 52
    move-result-object v3

    .line 53
    invoke-virtual {v3}, Lelb;->ordinal()I

    .line 54
    .line 55
    .line 56
    move-result v3

    .line 57
    const/4 v4, 0x3

    .line 58
    if-ne v3, v4, :cond_1

    .line 59
    .line 60
    const-string v3, "objectBoundingBox"

    .line 61
    .line 62
    invoke-virtual {v3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 63
    .line 64
    .line 65
    move-result v3

    .line 66
    if-eqz v3, :cond_0

    .line 67
    .line 68
    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 69
    .line 70
    iput-object v2, v0, Leif;->a:Ljava/lang/Boolean;

    .line 71
    .line 72
    goto :goto_1

    .line 73
    :cond_0
    const-string v3, "userSpaceOnUse"

    .line 74
    .line 75
    invoke-virtual {v3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 76
    .line 77
    .line 78
    move-result v2

    .line 79
    if-eqz v2, :cond_2

    .line 80
    .line 81
    sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 82
    .line 83
    iput-object v2, v0, Leif;->a:Ljava/lang/Boolean;

    .line 84
    .line 85
    :cond_1
    :goto_1
    add-int/lit8 v1, v1, 0x1

    .line 86
    .line 87
    goto :goto_0

    .line 88
    :cond_2
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 89
    .line 90
    const-string p1, "Invalid value for attribute clipPathUnits"

    .line 91
    .line 92
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 93
    .line 94
    .line 95
    throw p0

    .line 96
    :cond_3
    iget-object p1, p0, Lele;->b:Lejj;

    .line 97
    .line 98
    invoke-interface {p1, v0}, Lejj;->b(Lejn;)V

    .line 99
    .line 100
    .line 101
    iput-object v0, p0, Lele;->b:Lejj;

    .line 102
    .line 103
    return-void

    .line 104
    :cond_4
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 105
    .line 106
    const-string p1, "Invalid document. Root element must be <svg>"

    .line 107
    .line 108
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    throw p0
.end method

.method private final q(Lorg/xml/sax/Attributes;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lele;->b:Lejj;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Leii;

    .line 6
    .line 7
    invoke-direct {v0}, Lejh;-><init>()V

    .line 8
    .line 9
    .line 10
    iget-object v1, p0, Lele;->a:Leke;

    .line 11
    .line 12
    iput-object v1, v0, Leii;->t:Leke;

    .line 13
    .line 14
    iget-object v1, p0, Lele;->b:Lejj;

    .line 15
    .line 16
    iput-object v1, v0, Leii;->u:Lejj;

    .line 17
    .line 18
    invoke-static {v0, p1}, Lele;->A(Lejl;Lorg/xml/sax/Attributes;)V

    .line 19
    .line 20
    .line 21
    invoke-static {v0, p1}, Lele;->C(Lejl;Lorg/xml/sax/Attributes;)V

    .line 22
    .line 23
    .line 24
    invoke-static {v0, p1}, Lele;->I(Lein;Lorg/xml/sax/Attributes;)V

    .line 25
    .line 26
    .line 27
    iget-object p1, p0, Lele;->b:Lejj;

    .line 28
    .line 29
    invoke-interface {p1, v0}, Lejj;->b(Lejn;)V

    .line 30
    .line 31
    .line 32
    iput-object v0, p0, Lele;->b:Lejj;

    .line 33
    .line 34
    return-void

    .line 35
    :cond_0
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 36
    .line 37
    const-string p1, "Invalid document. Root element must be <svg>"

    .line 38
    .line 39
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    throw p0
.end method

.method private final r(Lorg/xml/sax/Attributes;)V
    .locals 5

    .line 1
    iget-object v0, p0, Lele;->b:Lejj;

    .line 2
    .line 3
    if-eqz v0, :cond_5

    .line 4
    .line 5
    new-instance v1, Leij;

    .line 6
    .line 7
    invoke-direct {v1}, Leji;-><init>()V

    .line 8
    .line 9
    .line 10
    iget-object v2, p0, Lele;->a:Leke;

    .line 11
    .line 12
    iput-object v2, v1, Leij;->t:Leke;

    .line 13
    .line 14
    iput-object v0, v1, Leij;->u:Lejj;

    .line 15
    .line 16
    invoke-static {v1, p1}, Lele;->A(Lejl;Lorg/xml/sax/Attributes;)V

    .line 17
    .line 18
    .line 19
    invoke-static {v1, p1}, Lele;->C(Lejl;Lorg/xml/sax/Attributes;)V

    .line 20
    .line 21
    .line 22
    invoke-static {v1, p1}, Lele;->I(Lein;Lorg/xml/sax/Attributes;)V

    .line 23
    .line 24
    .line 25
    invoke-static {v1, p1}, Lele;->z(Lejg;Lorg/xml/sax/Attributes;)V

    .line 26
    .line 27
    .line 28
    const/4 v0, 0x0

    .line 29
    :goto_0
    invoke-interface {p1}, Lorg/xml/sax/Attributes;->getLength()I

    .line 30
    .line 31
    .line 32
    move-result v2

    .line 33
    if-ge v0, v2, :cond_4

    .line 34
    .line 35
    invoke-interface {p1, v0}, Lorg/xml/sax/Attributes;->getValue(I)Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    invoke-virtual {v2}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    invoke-interface {p1, v0}, Lorg/xml/sax/Attributes;->getLocalName(I)Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object v3

    .line 47
    invoke-static {v3}, Lelb;->a(Ljava/lang/String;)Lelb;

    .line 48
    .line 49
    .line 50
    move-result-object v3

    .line 51
    invoke-virtual {v3}, Lelb;->ordinal()I

    .line 52
    .line 53
    .line 54
    move-result v3

    .line 55
    const/4 v4, 0x6

    .line 56
    if-eq v3, v4, :cond_2

    .line 57
    .line 58
    const/4 v4, 0x7

    .line 59
    if-eq v3, v4, :cond_1

    .line 60
    .line 61
    const/16 v4, 0x38

    .line 62
    .line 63
    if-eq v3, v4, :cond_0

    .line 64
    .line 65
    const/16 v4, 0x39

    .line 66
    .line 67
    if-ne v3, v4, :cond_3

    .line 68
    .line 69
    invoke-static {v2}, Lele;->a(Ljava/lang/String;)Leip;

    .line 70
    .line 71
    .line 72
    move-result-object v2

    .line 73
    iput-object v2, v1, Leij;->d:Leip;

    .line 74
    .line 75
    iget-object v2, v1, Leij;->d:Leip;

    .line 76
    .line 77
    invoke-virtual {v2}, Leip;->e()Z

    .line 78
    .line 79
    .line 80
    move-result v2

    .line 81
    if-eqz v2, :cond_3

    .line 82
    .line 83
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 84
    .line 85
    const-string p1, "Invalid <ellipse> element. ry cannot be negative"

    .line 86
    .line 87
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 88
    .line 89
    .line 90
    throw p0

    .line 91
    :cond_0
    invoke-static {v2}, Lele;->a(Ljava/lang/String;)Leip;

    .line 92
    .line 93
    .line 94
    move-result-object v2

    .line 95
    iput-object v2, v1, Leij;->c:Leip;

    .line 96
    .line 97
    iget-object v2, v1, Leij;->c:Leip;

    .line 98
    .line 99
    invoke-virtual {v2}, Leip;->e()Z

    .line 100
    .line 101
    .line 102
    move-result v2

    .line 103
    if-eqz v2, :cond_3

    .line 104
    .line 105
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 106
    .line 107
    const-string p1, "Invalid <ellipse> element. rx cannot be negative"

    .line 108
    .line 109
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    throw p0

    .line 113
    :cond_1
    invoke-static {v2}, Lele;->a(Ljava/lang/String;)Leip;

    .line 114
    .line 115
    .line 116
    move-result-object v2

    .line 117
    iput-object v2, v1, Leij;->b:Leip;

    .line 118
    .line 119
    goto :goto_1

    .line 120
    :cond_2
    invoke-static {v2}, Lele;->a(Ljava/lang/String;)Leip;

    .line 121
    .line 122
    .line 123
    move-result-object v2

    .line 124
    iput-object v2, v1, Leij;->a:Leip;

    .line 125
    .line 126
    :cond_3
    :goto_1
    add-int/lit8 v0, v0, 0x1

    .line 127
    .line 128
    goto :goto_0

    .line 129
    :cond_4
    iget-object p0, p0, Lele;->b:Lejj;

    .line 130
    .line 131
    invoke-interface {p0, v1}, Lejj;->b(Lejn;)V

    .line 132
    .line 133
    .line 134
    return-void

    .line 135
    :cond_5
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 136
    .line 137
    const-string p1, "Invalid document. Root element must be <svg>"

    .line 138
    .line 139
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 140
    .line 141
    .line 142
    throw p0
.end method

.method private final s(Lorg/xml/sax/Attributes;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lele;->b:Lejj;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Leim;

    .line 6
    .line 7
    invoke-direct {v0}, Lejh;-><init>()V

    .line 8
    .line 9
    .line 10
    iget-object v1, p0, Lele;->a:Leke;

    .line 11
    .line 12
    iput-object v1, v0, Leim;->t:Leke;

    .line 13
    .line 14
    iget-object v1, p0, Lele;->b:Lejj;

    .line 15
    .line 16
    iput-object v1, v0, Leim;->u:Lejj;

    .line 17
    .line 18
    invoke-static {v0, p1}, Lele;->A(Lejl;Lorg/xml/sax/Attributes;)V

    .line 19
    .line 20
    .line 21
    invoke-static {v0, p1}, Lele;->C(Lejl;Lorg/xml/sax/Attributes;)V

    .line 22
    .line 23
    .line 24
    invoke-static {v0, p1}, Lele;->I(Lein;Lorg/xml/sax/Attributes;)V

    .line 25
    .line 26
    .line 27
    invoke-static {v0, p1}, Lele;->z(Lejg;Lorg/xml/sax/Attributes;)V

    .line 28
    .line 29
    .line 30
    iget-object p1, p0, Lele;->b:Lejj;

    .line 31
    .line 32
    invoke-interface {p1, v0}, Lejj;->b(Lejn;)V

    .line 33
    .line 34
    .line 35
    iput-object v0, p0, Lele;->b:Lejj;

    .line 36
    .line 37
    return-void

    .line 38
    :cond_0
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 39
    .line 40
    const-string p1, "Invalid document. Root element must be <svg>"

    .line 41
    .line 42
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    throw p0
.end method

.method private final t(Lorg/xml/sax/Attributes;)V
    .locals 5

    .line 1
    iget-object v0, p0, Lele;->b:Lejj;

    .line 2
    .line 3
    if-eqz v0, :cond_6

    .line 4
    .line 5
    new-instance v0, Leio;

    .line 6
    .line 7
    invoke-direct {v0}, Lejp;-><init>()V

    .line 8
    .line 9
    .line 10
    iget-object v1, p0, Lele;->a:Leke;

    .line 11
    .line 12
    iput-object v1, v0, Leio;->t:Leke;

    .line 13
    .line 14
    iget-object v1, p0, Lele;->b:Lejj;

    .line 15
    .line 16
    iput-object v1, v0, Leio;->u:Lejj;

    .line 17
    .line 18
    invoke-static {v0, p1}, Lele;->A(Lejl;Lorg/xml/sax/Attributes;)V

    .line 19
    .line 20
    .line 21
    invoke-static {v0, p1}, Lele;->C(Lejl;Lorg/xml/sax/Attributes;)V

    .line 22
    .line 23
    .line 24
    invoke-static {v0, p1}, Lele;->I(Lein;Lorg/xml/sax/Attributes;)V

    .line 25
    .line 26
    .line 27
    invoke-static {v0, p1}, Lele;->z(Lejg;Lorg/xml/sax/Attributes;)V

    .line 28
    .line 29
    .line 30
    const/4 v1, 0x0

    .line 31
    :goto_0
    invoke-interface {p1}, Lorg/xml/sax/Attributes;->getLength()I

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    if-ge v1, v2, :cond_5

    .line 36
    .line 37
    invoke-interface {p1, v1}, Lorg/xml/sax/Attributes;->getValue(I)Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object v2

    .line 41
    invoke-virtual {v2}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    invoke-interface {p1, v1}, Lorg/xml/sax/Attributes;->getLocalName(I)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object v3

    .line 49
    invoke-static {v3}, Lelb;->a(Ljava/lang/String;)Lelb;

    .line 50
    .line 51
    .line 52
    move-result-object v3

    .line 53
    invoke-virtual {v3}, Lelb;->ordinal()I

    .line 54
    .line 55
    .line 56
    move-result v3

    .line 57
    const/16 v4, 0x19

    .line 58
    .line 59
    if-eq v3, v4, :cond_2

    .line 60
    .line 61
    const/16 v4, 0x1a

    .line 62
    .line 63
    if-eq v3, v4, :cond_1

    .line 64
    .line 65
    const/16 v4, 0x30

    .line 66
    .line 67
    if-eq v3, v4, :cond_0

    .line 68
    .line 69
    packed-switch v3, :pswitch_data_0

    .line 70
    .line 71
    .line 72
    goto :goto_1

    .line 73
    :pswitch_0
    invoke-static {v2}, Lele;->a(Ljava/lang/String;)Leip;

    .line 74
    .line 75
    .line 76
    move-result-object v2

    .line 77
    iput-object v2, v0, Leio;->c:Leip;

    .line 78
    .line 79
    goto :goto_1

    .line 80
    :pswitch_1
    invoke-static {v2}, Lele;->a(Ljava/lang/String;)Leip;

    .line 81
    .line 82
    .line 83
    move-result-object v2

    .line 84
    iput-object v2, v0, Leio;->b:Leip;

    .line 85
    .line 86
    goto :goto_1

    .line 87
    :pswitch_2
    invoke-static {v2}, Lele;->a(Ljava/lang/String;)Leip;

    .line 88
    .line 89
    .line 90
    move-result-object v2

    .line 91
    iput-object v2, v0, Leio;->d:Leip;

    .line 92
    .line 93
    iget-object v2, v0, Leio;->d:Leip;

    .line 94
    .line 95
    invoke-virtual {v2}, Leip;->e()Z

    .line 96
    .line 97
    .line 98
    move-result v2

    .line 99
    if-eqz v2, :cond_3

    .line 100
    .line 101
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 102
    .line 103
    const-string p1, "Invalid <use> element. width cannot be negative"

    .line 104
    .line 105
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    throw p0

    .line 109
    :cond_0
    invoke-static {v0, v2}, Lele;->w(Lejp;Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    goto :goto_1

    .line 113
    :cond_1
    invoke-interface {p1, v1}, Lorg/xml/sax/Attributes;->getURI(I)Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object v3

    .line 117
    const-string v4, "http://www.w3.org/1999/xlink"

    .line 118
    .line 119
    invoke-virtual {v4, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 120
    .line 121
    .line 122
    move-result v3

    .line 123
    if-eqz v3, :cond_3

    .line 124
    .line 125
    iput-object v2, v0, Leio;->a:Ljava/lang/String;

    .line 126
    .line 127
    goto :goto_1

    .line 128
    :cond_2
    invoke-static {v2}, Lele;->a(Ljava/lang/String;)Leip;

    .line 129
    .line 130
    .line 131
    move-result-object v2

    .line 132
    iput-object v2, v0, Leio;->e:Leip;

    .line 133
    .line 134
    iget-object v2, v0, Leio;->e:Leip;

    .line 135
    .line 136
    invoke-virtual {v2}, Leip;->e()Z

    .line 137
    .line 138
    .line 139
    move-result v2

    .line 140
    if-nez v2, :cond_4

    .line 141
    .line 142
    :cond_3
    :goto_1
    add-int/lit8 v1, v1, 0x1

    .line 143
    .line 144
    goto :goto_0

    .line 145
    :cond_4
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 146
    .line 147
    const-string p1, "Invalid <use> element. height cannot be negative"

    .line 148
    .line 149
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 150
    .line 151
    .line 152
    throw p0

    .line 153
    :cond_5
    iget-object p1, p0, Lele;->b:Lejj;

    .line 154
    .line 155
    invoke-interface {p1, v0}, Lejj;->b(Lejn;)V

    .line 156
    .line 157
    .line 158
    iput-object v0, p0, Lele;->b:Lejj;

    .line 159
    .line 160
    return-void

    .line 161
    :cond_6
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 162
    .line 163
    const-string p1, "Invalid document. Root element must be <svg>"

    .line 164
    .line 165
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 166
    .line 167
    .line 168
    throw p0

    .line 169
    :pswitch_data_0
    .packed-switch 0x51
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method private final u(Lorg/xml/sax/Attributes;)V
    .locals 6

    .line 1
    iget-object v0, p0, Lele;->b:Lejj;

    .line 2
    .line 3
    if-eqz v0, :cond_8

    .line 4
    .line 5
    new-instance v0, Leir;

    .line 6
    .line 7
    invoke-direct {v0}, Lejp;-><init>()V

    .line 8
    .line 9
    .line 10
    iget-object v1, p0, Lele;->a:Leke;

    .line 11
    .line 12
    iput-object v1, v0, Leir;->t:Leke;

    .line 13
    .line 14
    iget-object v1, p0, Lele;->b:Lejj;

    .line 15
    .line 16
    iput-object v1, v0, Leir;->u:Lejj;

    .line 17
    .line 18
    invoke-static {v0, p1}, Lele;->A(Lejl;Lorg/xml/sax/Attributes;)V

    .line 19
    .line 20
    .line 21
    invoke-static {v0, p1}, Lele;->C(Lejl;Lorg/xml/sax/Attributes;)V

    .line 22
    .line 23
    .line 24
    invoke-static {v0, p1}, Lele;->z(Lejg;Lorg/xml/sax/Attributes;)V

    .line 25
    .line 26
    .line 27
    invoke-static {v0, p1}, Lele;->E(Lejr;Lorg/xml/sax/Attributes;)V

    .line 28
    .line 29
    .line 30
    const/4 v1, 0x0

    .line 31
    move v2, v1

    .line 32
    :goto_0
    invoke-interface {p1}, Lorg/xml/sax/Attributes;->getLength()I

    .line 33
    .line 34
    .line 35
    move-result v3

    .line 36
    if-ge v2, v3, :cond_7

    .line 37
    .line 38
    invoke-interface {p1, v2}, Lorg/xml/sax/Attributes;->getValue(I)Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object v3

    .line 42
    invoke-virtual {v3}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object v3

    .line 46
    invoke-interface {p1, v2}, Lorg/xml/sax/Attributes;->getLocalName(I)Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object v4

    .line 50
    invoke-static {v4}, Lelb;->a(Ljava/lang/String;)Lelb;

    .line 51
    .line 52
    .line 53
    move-result-object v4

    .line 54
    invoke-virtual {v4}, Lelb;->ordinal()I

    .line 55
    .line 56
    .line 57
    move-result v4

    .line 58
    const/16 v5, 0x29

    .line 59
    .line 60
    if-eq v4, v5, :cond_4

    .line 61
    .line 62
    const/16 v5, 0x32

    .line 63
    .line 64
    if-eq v4, v5, :cond_3

    .line 65
    .line 66
    const/16 v5, 0x33

    .line 67
    .line 68
    if-eq v4, v5, :cond_2

    .line 69
    .line 70
    packed-switch v4, :pswitch_data_0

    .line 71
    .line 72
    .line 73
    goto/16 :goto_1

    .line 74
    .line 75
    :pswitch_0
    invoke-static {v3}, Lele;->a(Ljava/lang/String;)Leip;

    .line 76
    .line 77
    .line 78
    move-result-object v3

    .line 79
    iput-object v3, v0, Leir;->d:Leip;

    .line 80
    .line 81
    iget-object v3, v0, Leir;->d:Leip;

    .line 82
    .line 83
    invoke-virtual {v3}, Leip;->e()Z

    .line 84
    .line 85
    .line 86
    move-result v3

    .line 87
    if-eqz v3, :cond_6

    .line 88
    .line 89
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 90
    .line 91
    const-string p1, "Invalid <marker> element. markerWidth cannot be negative"

    .line 92
    .line 93
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    throw p0

    .line 97
    :pswitch_1
    const-string v4, "strokeWidth"

    .line 98
    .line 99
    invoke-virtual {v4, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 100
    .line 101
    .line 102
    move-result v4

    .line 103
    if-eqz v4, :cond_0

    .line 104
    .line 105
    iput-boolean v1, v0, Leir;->a:Z

    .line 106
    .line 107
    goto :goto_1

    .line 108
    :cond_0
    const-string v4, "userSpaceOnUse"

    .line 109
    .line 110
    invoke-virtual {v4, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 111
    .line 112
    .line 113
    move-result v3

    .line 114
    if-eqz v3, :cond_1

    .line 115
    .line 116
    const/4 v3, 0x1

    .line 117
    iput-boolean v3, v0, Leir;->a:Z

    .line 118
    .line 119
    goto :goto_1

    .line 120
    :cond_1
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 121
    .line 122
    const-string p1, "Invalid value for attribute markerUnits"

    .line 123
    .line 124
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 125
    .line 126
    .line 127
    throw p0

    .line 128
    :pswitch_2
    invoke-static {v3}, Lele;->a(Ljava/lang/String;)Leip;

    .line 129
    .line 130
    .line 131
    move-result-object v3

    .line 132
    iput-object v3, v0, Leir;->e:Leip;

    .line 133
    .line 134
    iget-object v3, v0, Leir;->e:Leip;

    .line 135
    .line 136
    invoke-virtual {v3}, Leip;->e()Z

    .line 137
    .line 138
    .line 139
    move-result v3

    .line 140
    if-eqz v3, :cond_6

    .line 141
    .line 142
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 143
    .line 144
    const-string p1, "Invalid <marker> element. markerHeight cannot be negative"

    .line 145
    .line 146
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 147
    .line 148
    .line 149
    throw p0

    .line 150
    :cond_2
    invoke-static {v3}, Lele;->a(Ljava/lang/String;)Leip;

    .line 151
    .line 152
    .line 153
    move-result-object v3

    .line 154
    iput-object v3, v0, Leir;->c:Leip;

    .line 155
    .line 156
    goto :goto_1

    .line 157
    :cond_3
    invoke-static {v3}, Lele;->a(Ljava/lang/String;)Leip;

    .line 158
    .line 159
    .line 160
    move-result-object v3

    .line 161
    iput-object v3, v0, Leir;->b:Leip;

    .line 162
    .line 163
    goto :goto_1

    .line 164
    :cond_4
    const-string v4, "auto"

    .line 165
    .line 166
    invoke-virtual {v4, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 167
    .line 168
    .line 169
    move-result v4

    .line 170
    if-eqz v4, :cond_5

    .line 171
    .line 172
    const/high16 v3, 0x7fc00000    # Float.NaN

    .line 173
    .line 174
    invoke-static {v3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 175
    .line 176
    .line 177
    move-result-object v3

    .line 178
    iput-object v3, v0, Leir;->f:Ljava/lang/Float;

    .line 179
    .line 180
    goto :goto_1

    .line 181
    :cond_5
    invoke-static {v3}, Lele;->d(Ljava/lang/String;)F

    .line 182
    .line 183
    .line 184
    move-result v3

    .line 185
    invoke-static {v3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 186
    .line 187
    .line 188
    move-result-object v3

    .line 189
    iput-object v3, v0, Leir;->f:Ljava/lang/Float;

    .line 190
    .line 191
    :cond_6
    :goto_1
    add-int/lit8 v2, v2, 0x1

    .line 192
    .line 193
    goto/16 :goto_0

    .line 194
    .line 195
    :cond_7
    iget-object p1, p0, Lele;->b:Lejj;

    .line 196
    .line 197
    invoke-interface {p1, v0}, Lejj;->b(Lejn;)V

    .line 198
    .line 199
    .line 200
    iput-object v0, p0, Lele;->b:Lejj;

    .line 201
    .line 202
    return-void

    .line 203
    :cond_8
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 204
    .line 205
    const-string p1, "Invalid document. Root element must be <svg>"

    .line 206
    .line 207
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 208
    .line 209
    .line 210
    throw p0

    .line 211
    :pswitch_data_0
    .packed-switch 0x20
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method private final v(Lorg/xml/sax/Attributes;)V
    .locals 7

    .line 1
    iget-object v0, p0, Lele;->b:Lejj;

    .line 2
    .line 3
    if-eqz v0, :cond_6

    .line 4
    .line 5
    new-instance v0, Leis;

    .line 6
    .line 7
    invoke-direct {v0}, Lejh;-><init>()V

    .line 8
    .line 9
    .line 10
    iget-object v1, p0, Lele;->a:Leke;

    .line 11
    .line 12
    iput-object v1, v0, Leis;->t:Leke;

    .line 13
    .line 14
    iget-object v1, p0, Lele;->b:Lejj;

    .line 15
    .line 16
    iput-object v1, v0, Leis;->u:Lejj;

    .line 17
    .line 18
    invoke-static {v0, p1}, Lele;->A(Lejl;Lorg/xml/sax/Attributes;)V

    .line 19
    .line 20
    .line 21
    invoke-static {v0, p1}, Lele;->C(Lejl;Lorg/xml/sax/Attributes;)V

    .line 22
    .line 23
    .line 24
    invoke-static {v0, p1}, Lele;->z(Lejg;Lorg/xml/sax/Attributes;)V

    .line 25
    .line 26
    .line 27
    const/4 v1, 0x0

    .line 28
    :goto_0
    invoke-interface {p1}, Lorg/xml/sax/Attributes;->getLength()I

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    if-ge v1, v2, :cond_5

    .line 33
    .line 34
    invoke-interface {p1, v1}, Lorg/xml/sax/Attributes;->getValue(I)Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object v2

    .line 38
    invoke-virtual {v2}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object v2

    .line 42
    invoke-interface {p1, v1}, Lorg/xml/sax/Attributes;->getLocalName(I)Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object v3

    .line 46
    invoke-static {v3}, Lelb;->a(Ljava/lang/String;)Lelb;

    .line 47
    .line 48
    .line 49
    move-result-object v3

    .line 50
    invoke-virtual {v3}, Lelb;->ordinal()I

    .line 51
    .line 52
    .line 53
    move-result v3

    .line 54
    const/16 v4, 0x19

    .line 55
    .line 56
    if-eq v3, v4, :cond_2

    .line 57
    .line 58
    const/16 v4, 0x24

    .line 59
    .line 60
    const-string v5, "userSpaceOnUse"

    .line 61
    .line 62
    const-string v6, "objectBoundingBox"

    .line 63
    .line 64
    if-eq v3, v4, :cond_1

    .line 65
    .line 66
    const/16 v4, 0x25

    .line 67
    .line 68
    if-eq v3, v4, :cond_0

    .line 69
    .line 70
    packed-switch v3, :pswitch_data_0

    .line 71
    .line 72
    .line 73
    goto :goto_1

    .line 74
    :pswitch_0
    invoke-static {v2}, Lele;->a(Ljava/lang/String;)Leip;

    .line 75
    .line 76
    .line 77
    goto :goto_1

    .line 78
    :pswitch_1
    invoke-static {v2}, Lele;->a(Ljava/lang/String;)Leip;

    .line 79
    .line 80
    .line 81
    goto :goto_1

    .line 82
    :pswitch_2
    invoke-static {v2}, Lele;->a(Ljava/lang/String;)Leip;

    .line 83
    .line 84
    .line 85
    move-result-object v2

    .line 86
    iput-object v2, v0, Leis;->a:Leip;

    .line 87
    .line 88
    iget-object v2, v0, Leis;->a:Leip;

    .line 89
    .line 90
    invoke-virtual {v2}, Leip;->e()Z

    .line 91
    .line 92
    .line 93
    move-result v2

    .line 94
    if-eqz v2, :cond_3

    .line 95
    .line 96
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 97
    .line 98
    const-string p1, "Invalid <mask> element. width cannot be negative"

    .line 99
    .line 100
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    throw p0

    .line 104
    :cond_0
    invoke-virtual {v6, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 105
    .line 106
    .line 107
    move-result v3

    .line 108
    if-nez v3, :cond_3

    .line 109
    .line 110
    invoke-virtual {v5, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 111
    .line 112
    .line 113
    move-result v2

    .line 114
    if-nez v2, :cond_3

    .line 115
    .line 116
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 117
    .line 118
    const-string p1, "Invalid value for attribute maskUnits"

    .line 119
    .line 120
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 121
    .line 122
    .line 123
    throw p0

    .line 124
    :cond_1
    invoke-virtual {v6, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 125
    .line 126
    .line 127
    move-result v3

    .line 128
    if-nez v3, :cond_3

    .line 129
    .line 130
    invoke-virtual {v5, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 131
    .line 132
    .line 133
    move-result v2

    .line 134
    if-nez v2, :cond_3

    .line 135
    .line 136
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 137
    .line 138
    const-string p1, "Invalid value for attribute maskContentUnits"

    .line 139
    .line 140
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 141
    .line 142
    .line 143
    throw p0

    .line 144
    :cond_2
    invoke-static {v2}, Lele;->a(Ljava/lang/String;)Leip;

    .line 145
    .line 146
    .line 147
    move-result-object v2

    .line 148
    iput-object v2, v0, Leis;->b:Leip;

    .line 149
    .line 150
    iget-object v2, v0, Leis;->b:Leip;

    .line 151
    .line 152
    invoke-virtual {v2}, Leip;->e()Z

    .line 153
    .line 154
    .line 155
    move-result v2

    .line 156
    if-nez v2, :cond_4

    .line 157
    .line 158
    :cond_3
    :goto_1
    add-int/lit8 v1, v1, 0x1

    .line 159
    .line 160
    goto/16 :goto_0

    .line 161
    .line 162
    :cond_4
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 163
    .line 164
    const-string p1, "Invalid <mask> element. height cannot be negative"

    .line 165
    .line 166
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 167
    .line 168
    .line 169
    throw p0

    .line 170
    :cond_5
    iget-object p1, p0, Lele;->b:Lejj;

    .line 171
    .line 172
    invoke-interface {p1, v0}, Lejj;->b(Lejn;)V

    .line 173
    .line 174
    .line 175
    iput-object v0, p0, Lele;->b:Lejj;

    .line 176
    .line 177
    return-void

    .line 178
    :cond_6
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 179
    .line 180
    const-string p1, "Invalid document. Root element must be <svg>"

    .line 181
    .line 182
    invoke-direct {p0, p1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 183
    .line 184
    .line 185
    throw p0

    .line 186
    nop

    :pswitch_data_0
    .packed-switch 0x51
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method private static w(Lejp;Ljava/lang/String;)V
    .locals 4

    .line 1
    new-instance v0, Leld;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Leld;-><init>(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {v0}, Leld;->j()V

    .line 7
    .line 8
    .line 9
    const/16 v1, 0x20

    .line 10
    .line 11
    invoke-virtual {v0, v1}, Leld;->i(C)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    const-string v3, "defer"

    .line 16
    .line 17
    invoke-virtual {v3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    move-result v3

    .line 21
    if-eqz v3, :cond_0

    .line 22
    .line 23
    invoke-virtual {v0}, Leld;->j()V

    .line 24
    .line 25
    .line 26
    invoke-virtual {v0, v1}, Leld;->i(C)Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    :cond_0
    sget-object v3, Lekx;->a:Ljava/util/Map;

    .line 31
    .line 32
    invoke-interface {v3, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    check-cast v2, Leia;

    .line 37
    .line 38
    invoke-virtual {v0}, Leld;->j()V

    .line 39
    .line 40
    .line 41
    invoke-virtual {v0}, Leld;->m()Z

    .line 42
    .line 43
    .line 44
    move-result v3

    .line 45
    if-nez v3, :cond_3

    .line 46
    .line 47
    invoke-virtual {v0, v1}, Leld;->i(C)Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    const-string v1, "meet"

    .line 52
    .line 53
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 54
    .line 55
    .line 56
    move-result v1

    .line 57
    if-eqz v1, :cond_1

    .line 58
    .line 59
    const/4 p1, 0x1

    .line 60
    goto :goto_0

    .line 61
    :cond_1
    const-string v1, "slice"

    .line 62
    .line 63
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 64
    .line 65
    .line 66
    move-result v0

    .line 67
    if-eqz v0, :cond_2

    .line 68
    .line 69
    const/4 p1, 0x2

    .line 70
    goto :goto_0

    .line 71
    :cond_2
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    new-instance p1, Lorg/xml/sax/SAXException;

    .line 76
    .line 77
    const-string v0, "Invalid preserveAspectRatio definition: "

    .line 78
    .line 79
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    invoke-direct {p1, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    throw p1

    .line 87
    :cond_3
    const/4 p1, 0x0

    .line 88
    :goto_0
    new-instance v0, Leib;

    .line 89
    .line 90
    invoke-direct {v0, v2, p1}, Leib;-><init>(Leia;I)V

    .line 91
    .line 92
    .line 93
    iput-object v0, p0, Lejp;->v:Leib;

    .line 94
    .line 95
    return-void
.end method

.method private static x(Ljava/lang/String;)I
    .locals 2

    .line 1
    const-string v0, "nonzero"

    .line 2
    .line 3
    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const-string v0, "evenodd"

    .line 12
    .line 13
    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    const/4 p0, 0x2

    .line 20
    :goto_0
    return p0

    .line 21
    :cond_1
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    new-instance v0, Lorg/xml/sax/SAXException;

    .line 26
    .line 27
    const-string v1, "Invalid fill-rule property: "

    .line 28
    .line 29
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    invoke-direct {v0, p0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    throw v0
.end method

.method private static y(Ljava/lang/String;)I
    .locals 1

    .line 1
    const-string v0, "italic"

    .line 2
    .line 3
    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x2

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const-string v0, "normal"

    .line 12
    .line 13
    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    const/4 p0, 0x1

    .line 20
    goto :goto_0

    .line 21
    :cond_1
    const-string v0, "oblique"

    .line 22
    .line 23
    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    if-eqz p0, :cond_2

    .line 28
    .line 29
    const/4 p0, 0x3

    .line 30
    goto :goto_0

    .line 31
    :cond_2
    const/4 p0, 0x0

    .line 32
    :goto_0
    return p0
.end method

.method private static final z(Lejg;Lorg/xml/sax/Attributes;)V
    .locals 8

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    :goto_0
    invoke-interface {p1}, Lorg/xml/sax/Attributes;->getLength()I

    .line 4
    .line 5
    .line 6
    move-result v2

    .line 7
    if-ge v1, v2, :cond_7

    .line 8
    .line 9
    invoke-interface {p1, v1}, Lorg/xml/sax/Attributes;->getValue(I)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    invoke-virtual {v2}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    invoke-interface {p1, v1}, Lorg/xml/sax/Attributes;->getLocalName(I)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v3

    .line 21
    invoke-static {v3}, Lelb;->a(Ljava/lang/String;)Lelb;

    .line 22
    .line 23
    .line 24
    move-result-object v3

    .line 25
    invoke-virtual {v3}, Lelb;->ordinal()I

    .line 26
    .line 27
    .line 28
    move-result v3

    .line 29
    const/16 v4, 0x49

    .line 30
    .line 31
    const/16 v5, 0x20

    .line 32
    .line 33
    if-eq v3, v4, :cond_4

    .line 34
    .line 35
    packed-switch v3, :pswitch_data_0

    .line 36
    .line 37
    .line 38
    goto/16 :goto_6

    .line 39
    .line 40
    :pswitch_0
    invoke-static {v2}, Lele;->m(Ljava/lang/String;)Ljava/util/List;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    if-eqz v2, :cond_0

    .line 45
    .line 46
    new-instance v3, Ljava/util/HashSet;

    .line 47
    .line 48
    invoke-direct {v3, v2}, Ljava/util/HashSet;-><init>(Ljava/util/Collection;)V

    .line 49
    .line 50
    .line 51
    goto :goto_1

    .line 52
    :cond_0
    new-instance v3, Ljava/util/HashSet;

    .line 53
    .line 54
    invoke-direct {v3, v0}, Ljava/util/HashSet;-><init>(I)V

    .line 55
    .line 56
    .line 57
    :goto_1
    invoke-interface {p0, v3}, Lejg;->j(Ljava/util/Set;)V

    .line 58
    .line 59
    .line 60
    goto/16 :goto_6

    .line 61
    .line 62
    :pswitch_1
    new-instance v3, Leld;

    .line 63
    .line 64
    invoke-direct {v3, v2}, Leld;-><init>(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    new-instance v2, Ljava/util/HashSet;

    .line 68
    .line 69
    invoke-direct {v2}, Ljava/util/HashSet;-><init>()V

    .line 70
    .line 71
    .line 72
    :goto_2
    invoke-virtual {v3}, Leld;->m()Z

    .line 73
    .line 74
    .line 75
    move-result v4

    .line 76
    if-nez v4, :cond_1

    .line 77
    .line 78
    invoke-virtual {v3, v5}, Leld;->i(C)Ljava/lang/String;

    .line 79
    .line 80
    .line 81
    move-result-object v4

    .line 82
    invoke-virtual {v2, v4}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 83
    .line 84
    .line 85
    invoke-virtual {v3}, Leld;->j()V

    .line 86
    .line 87
    .line 88
    goto :goto_2

    .line 89
    :cond_1
    invoke-interface {p0, v2}, Lejg;->k(Ljava/util/Set;)V

    .line 90
    .line 91
    .line 92
    goto :goto_6

    .line 93
    :pswitch_2
    invoke-interface {p0, v2}, Lejg;->h(Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    goto :goto_6

    .line 97
    :pswitch_3
    new-instance v3, Leld;

    .line 98
    .line 99
    invoke-direct {v3, v2}, Leld;-><init>(Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    new-instance v2, Ljava/util/HashSet;

    .line 103
    .line 104
    invoke-direct {v2}, Ljava/util/HashSet;-><init>()V

    .line 105
    .line 106
    .line 107
    :goto_3
    invoke-virtual {v3}, Leld;->m()Z

    .line 108
    .line 109
    .line 110
    move-result v4

    .line 111
    if-nez v4, :cond_3

    .line 112
    .line 113
    invoke-virtual {v3, v5}, Leld;->i(C)Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object v4

    .line 117
    const-string v6, "http://www.w3.org/TR/SVG11/feature#"

    .line 118
    .line 119
    invoke-virtual {v4, v6}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 120
    .line 121
    .line 122
    move-result v6

    .line 123
    if-eqz v6, :cond_2

    .line 124
    .line 125
    const/16 v6, 0x23

    .line 126
    .line 127
    invoke-virtual {v4, v6}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 128
    .line 129
    .line 130
    move-result-object v4

    .line 131
    invoke-virtual {v2, v4}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 132
    .line 133
    .line 134
    goto :goto_4

    .line 135
    :cond_2
    const-string v4, "UNSUPPORTED"

    .line 136
    .line 137
    invoke-virtual {v2, v4}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 138
    .line 139
    .line 140
    :goto_4
    invoke-virtual {v3}, Leld;->j()V

    .line 141
    .line 142
    .line 143
    goto :goto_3

    .line 144
    :cond_3
    invoke-interface {p0, v2}, Lejg;->i(Ljava/util/Set;)V

    .line 145
    .line 146
    .line 147
    goto :goto_6

    .line 148
    :cond_4
    new-instance v3, Leld;

    .line 149
    .line 150
    invoke-direct {v3, v2}, Leld;-><init>(Ljava/lang/String;)V

    .line 151
    .line 152
    .line 153
    new-instance v2, Ljava/util/HashSet;

    .line 154
    .line 155
    invoke-direct {v2}, Ljava/util/HashSet;-><init>()V

    .line 156
    .line 157
    .line 158
    :goto_5
    invoke-virtual {v3}, Leld;->m()Z

    .line 159
    .line 160
    .line 161
    move-result v4

    .line 162
    if-nez v4, :cond_6

    .line 163
    .line 164
    invoke-virtual {v3, v5}, Leld;->i(C)Ljava/lang/String;

    .line 165
    .line 166
    .line 167
    move-result-object v4

    .line 168
    const/16 v6, 0x2d

    .line 169
    .line 170
    invoke-virtual {v4, v6}, Ljava/lang/String;->indexOf(I)I

    .line 171
    .line 172
    .line 173
    move-result v6

    .line 174
    const/4 v7, -0x1

    .line 175
    if-eq v6, v7, :cond_5

    .line 176
    .line 177
    invoke-virtual {v4, v0, v6}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 178
    .line 179
    .line 180
    move-result-object v4

    .line 181
    :cond_5
    new-instance v6, Ljava/util/Locale;

    .line 182
    .line 183
    const-string v7, ""

    .line 184
    .line 185
    invoke-direct {v6, v4, v7, v7}, Ljava/util/Locale;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 186
    .line 187
    .line 188
    invoke-virtual {v6}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;

    .line 189
    .line 190
    .line 191
    move-result-object v4

    .line 192
    invoke-virtual {v2, v4}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 193
    .line 194
    .line 195
    invoke-virtual {v3}, Leld;->j()V

    .line 196
    .line 197
    .line 198
    goto :goto_5

    .line 199
    :cond_6
    invoke-interface {p0, v2}, Lejg;->l(Ljava/util/Set;)V

    .line 200
    .line 201
    .line 202
    :goto_6
    add-int/lit8 v1, v1, 0x1

    .line 203
    .line 204
    goto/16 :goto_0

    .line 205
    .line 206
    :cond_7
    return-void

    .line 207
    :pswitch_data_0
    .packed-switch 0x34
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method


# virtual methods
.method protected final b(Ljava/io/InputStream;)Leke;
    .locals 6

    .line 1
    const-string v0, "Exception thrown closing input stream"

    .line 2
    .line 3
    const-string v1, "SVGParser"

    .line 4
    .line 5
    const-string v2, "SVG parse error: "

    .line 6
    .line 7
    invoke-virtual {p1}, Ljava/io/InputStream;->markSupported()Z

    .line 8
    .line 9
    .line 10
    move-result v3

    .line 11
    if-nez v3, :cond_0

    .line 12
    .line 13
    new-instance v3, Ljava/io/BufferedInputStream;

    .line 14
    .line 15
    invoke-direct {v3, p1}, Ljava/io/BufferedInputStream;-><init>(Ljava/io/InputStream;)V

    .line 16
    .line 17
    .line 18
    move-object p1, v3

    .line 19
    :cond_0
    const/4 v3, 0x3

    .line 20
    :try_start_0
    invoke-virtual {p1, v3}, Ljava/io/InputStream;->mark(I)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {p1}, Ljava/io/InputStream;->read()I

    .line 24
    .line 25
    .line 26
    move-result v3

    .line 27
    invoke-virtual {p1}, Ljava/io/InputStream;->read()I

    .line 28
    .line 29
    .line 30
    move-result v4

    .line 31
    shl-int/lit8 v4, v4, 0x8

    .line 32
    .line 33
    add-int/2addr v3, v4

    .line 34
    invoke-virtual {p1}, Ljava/io/InputStream;->reset()V

    .line 35
    .line 36
    .line 37
    const v4, 0x8b1f

    .line 38
    .line 39
    .line 40
    if-ne v3, v4, :cond_1

    .line 41
    .line 42
    new-instance v3, Ljava/util/zip/GZIPInputStream;

    .line 43
    .line 44
    invoke-direct {v3, p1}, Ljava/util/zip/GZIPInputStream;-><init>(Ljava/io/InputStream;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 45
    .line 46
    .line 47
    move-object p1, v3

    .line 48
    :catch_0
    :cond_1
    invoke-static {}, Ljavax/xml/parsers/SAXParserFactory;->newInstance()Ljavax/xml/parsers/SAXParserFactory;

    .line 49
    .line 50
    .line 51
    move-result-object v3

    .line 52
    const/4 v4, 0x1

    .line 53
    invoke-virtual {v3, v4}, Ljavax/xml/parsers/SAXParserFactory;->setNamespaceAware(Z)V

    .line 54
    .line 55
    .line 56
    :try_start_1
    invoke-virtual {v3}, Ljavax/xml/parsers/SAXParserFactory;->newSAXParser()Ljavax/xml/parsers/SAXParser;

    .line 57
    .line 58
    .line 59
    move-result-object v3

    .line 60
    invoke-virtual {v3}, Ljavax/xml/parsers/SAXParser;->getXMLReader()Lorg/xml/sax/XMLReader;

    .line 61
    .line 62
    .line 63
    move-result-object v3

    .line 64
    invoke-interface {v3, p0}, Lorg/xml/sax/XMLReader;->setContentHandler(Lorg/xml/sax/ContentHandler;)V

    .line 65
    .line 66
    .line 67
    const-string v4, "http://xml.org/sax/properties/lexical-handler"

    .line 68
    .line 69
    invoke-interface {v3, v4, p0}, Lorg/xml/sax/XMLReader;->setProperty(Ljava/lang/String;Ljava/lang/Object;)V

    .line 70
    .line 71
    .line 72
    new-instance v4, Lorg/xml/sax/InputSource;

    .line 73
    .line 74
    invoke-direct {v4, p1}, Lorg/xml/sax/InputSource;-><init>(Ljava/io/InputStream;)V

    .line 75
    .line 76
    .line 77
    invoke-interface {v3, v4}, Lorg/xml/sax/XMLReader;->parse(Lorg/xml/sax/InputSource;)V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_4
    .catch Ljavax/xml/parsers/ParserConfigurationException; {:try_start_1 .. :try_end_1} :catch_3
    .catch Lorg/xml/sax/SAXException; {:try_start_1 .. :try_end_1} :catch_2
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 78
    .line 79
    .line 80
    :try_start_2
    invoke-virtual {p1}, Ljava/io/InputStream;->close()V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_1

    .line 81
    .line 82
    .line 83
    goto :goto_0

    .line 84
    :catch_1
    invoke-static {v1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 85
    .line 86
    .line 87
    :goto_0
    iget-object p0, p0, Lele;->a:Leke;

    .line 88
    .line 89
    return-object p0

    .line 90
    :catch_2
    move-exception p0

    .line 91
    :try_start_3
    new-instance v3, Lekw;

    .line 92
    .line 93
    invoke-virtual {p0}, Lorg/xml/sax/SAXException;->getMessage()Ljava/lang/String;

    .line 94
    .line 95
    .line 96
    move-result-object v4

    .line 97
    new-instance v5, Ljava/lang/StringBuilder;

    .line 98
    .line 99
    invoke-direct {v5, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 103
    .line 104
    .line 105
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 106
    .line 107
    .line 108
    move-result-object v2

    .line 109
    invoke-direct {v3, v2, p0}, Lekw;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 110
    .line 111
    .line 112
    throw v3

    .line 113
    :catch_3
    move-exception p0

    .line 114
    new-instance v2, Lekw;

    .line 115
    .line 116
    const-string v3, "XML Parser problem"

    .line 117
    .line 118
    invoke-direct {v2, v3, p0}, Lekw;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 119
    .line 120
    .line 121
    throw v2

    .line 122
    :catch_4
    move-exception p0

    .line 123
    new-instance v2, Lekw;

    .line 124
    .line 125
    const-string v3, "File error"

    .line 126
    .line 127
    invoke-direct {v2, v3, p0}, Lekw;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 128
    .line 129
    .line 130
    throw v2
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 131
    :catchall_0
    move-exception p0

    .line 132
    :try_start_4
    invoke-virtual {p1}, Ljava/io/InputStream;->close()V
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_5

    .line 133
    .line 134
    .line 135
    goto :goto_1

    .line 136
    :catch_5
    invoke-static {v1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 137
    .line 138
    .line 139
    :goto_1
    throw p0
.end method

.method public final characters([CII)V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lele;->c:Z

    .line 2
    .line 3
    if-nez v0, :cond_6

    .line 4
    .line 5
    iget-boolean v0, p0, Lele;->e:Z

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    iget-object v0, p0, Lele;->g:Ljava/lang/StringBuilder;

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    new-instance v0, Ljava/lang/StringBuilder;

    .line 14
    .line 15
    invoke-direct {v0, p3}, Ljava/lang/StringBuilder;-><init>(I)V

    .line 16
    .line 17
    .line 18
    iput-object v0, p0, Lele;->g:Ljava/lang/StringBuilder;

    .line 19
    .line 20
    :cond_0
    invoke-virtual {v0, p1, p2, p3}, Ljava/lang/StringBuilder;->append([CII)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    goto :goto_1

    .line 24
    :cond_1
    iget-boolean v0, p0, Lele;->h:Z

    .line 25
    .line 26
    if-eqz v0, :cond_3

    .line 27
    .line 28
    iget-object v0, p0, Lele;->i:Ljava/lang/StringBuilder;

    .line 29
    .line 30
    if-nez v0, :cond_2

    .line 31
    .line 32
    new-instance v0, Ljava/lang/StringBuilder;

    .line 33
    .line 34
    invoke-direct {v0, p3}, Ljava/lang/StringBuilder;-><init>(I)V

    .line 35
    .line 36
    .line 37
    iput-object v0, p0, Lele;->i:Ljava/lang/StringBuilder;

    .line 38
    .line 39
    :cond_2
    invoke-virtual {v0, p1, p2, p3}, Ljava/lang/StringBuilder;->append([CII)Ljava/lang/StringBuilder;

    .line 40
    .line 41
    .line 42
    goto :goto_1

    .line 43
    :cond_3
    iget-object v0, p0, Lele;->b:Lejj;

    .line 44
    .line 45
    instance-of v1, v0, Lejy;

    .line 46
    .line 47
    if-eqz v1, :cond_6

    .line 48
    .line 49
    check-cast v0, Lejh;

    .line 50
    .line 51
    iget-object v1, v0, Lejh;->i:Ljava/util/List;

    .line 52
    .line 53
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 54
    .line 55
    .line 56
    move-result v1

    .line 57
    if-nez v1, :cond_4

    .line 58
    .line 59
    const/4 v0, 0x0

    .line 60
    goto :goto_0

    .line 61
    :cond_4
    iget-object v0, v0, Lejh;->i:Ljava/util/List;

    .line 62
    .line 63
    add-int/lit8 v1, v1, -0x1

    .line 64
    .line 65
    invoke-interface {v0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    check-cast v0, Lejn;

    .line 70
    .line 71
    :goto_0
    instance-of v1, v0, Lekb;

    .line 72
    .line 73
    if-eqz v1, :cond_5

    .line 74
    .line 75
    check-cast v0, Lekb;

    .line 76
    .line 77
    iget-object p0, v0, Lekb;->a:Ljava/lang/String;

    .line 78
    .line 79
    new-instance v1, Ljava/lang/String;

    .line 80
    .line 81
    invoke-direct {v1, p1, p2, p3}, Ljava/lang/String;-><init>([CII)V

    .line 82
    .line 83
    .line 84
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    invoke-virtual {p0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 89
    .line 90
    .line 91
    move-result-object p0

    .line 92
    iput-object p0, v0, Lekb;->a:Ljava/lang/String;

    .line 93
    .line 94
    goto :goto_1

    .line 95
    :cond_5
    iget-object p0, p0, Lele;->b:Lejj;

    .line 96
    .line 97
    check-cast p0, Lejh;

    .line 98
    .line 99
    new-instance v0, Lekb;

    .line 100
    .line 101
    new-instance v1, Ljava/lang/String;

    .line 102
    .line 103
    invoke-direct {v1, p1, p2, p3}, Ljava/lang/String;-><init>([CII)V

    .line 104
    .line 105
    .line 106
    invoke-direct {v0, v1}, Lekb;-><init>(Ljava/lang/String;)V

    .line 107
    .line 108
    .line 109
    invoke-virtual {p0, v0}, Lejh;->b(Lejn;)V

    .line 110
    .line 111
    .line 112
    :cond_6
    :goto_1
    return-void
.end method

.method public final comment([CII)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lele;->c:Z

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-boolean v0, p0, Lele;->h:Z

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    iget-object v0, p0, Lele;->i:Ljava/lang/StringBuilder;

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    new-instance v0, Ljava/lang/StringBuilder;

    .line 14
    .line 15
    invoke-direct {v0, p3}, Ljava/lang/StringBuilder;-><init>(I)V

    .line 16
    .line 17
    .line 18
    iput-object v0, p0, Lele;->i:Ljava/lang/StringBuilder;

    .line 19
    .line 20
    :cond_0
    invoke-virtual {v0, p1, p2, p3}, Ljava/lang/StringBuilder;->append([CII)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    :cond_1
    return-void
.end method

.method public final endDocument()V
    .locals 0

    .line 1
    return-void
.end method

.method public final endElement(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
    .locals 3

    .line 1
    iget-boolean p3, p0, Lele;->c:Z

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eqz p3, :cond_0

    .line 5
    .line 6
    iget p3, p0, Lele;->d:I

    .line 7
    .line 8
    add-int/lit8 p3, p3, -0x1

    .line 9
    .line 10
    iput p3, p0, Lele;->d:I

    .line 11
    .line 12
    if-nez p3, :cond_0

    .line 13
    .line 14
    iput-boolean v0, p0, Lele;->c:Z

    .line 15
    .line 16
    goto :goto_1

    .line 17
    :cond_0
    const-string p3, "http://www.w3.org/2000/svg"

    .line 18
    .line 19
    invoke-virtual {p3, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    move-result p3

    .line 23
    if-nez p3, :cond_1

    .line 24
    .line 25
    const-string p3, ""

    .line 26
    .line 27
    invoke-virtual {p3, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 28
    .line 29
    .line 30
    move-result p1

    .line 31
    if-eqz p1, :cond_4

    .line 32
    .line 33
    :cond_1
    invoke-static {p2}, Lelc;->a(Ljava/lang/String;)Lelc;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    invoke-virtual {p1}, Lelc;->ordinal()I

    .line 38
    .line 39
    .line 40
    move-result p1

    .line 41
    packed-switch p1, :pswitch_data_0

    .line 42
    .line 43
    .line 44
    :pswitch_0
    goto :goto_1

    .line 45
    :pswitch_1
    iget-object p1, p0, Lele;->i:Ljava/lang/StringBuilder;

    .line 46
    .line 47
    if-eqz p1, :cond_4

    .line 48
    .line 49
    iput-boolean v0, p0, Lele;->h:Z

    .line 50
    .line 51
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    new-instance p2, Lkur;

    .line 56
    .line 57
    sget-object p3, Leht;->h:Leht;

    .line 58
    .line 59
    invoke-direct {p2, p3}, Lkur;-><init>(Leht;)V

    .line 60
    .line 61
    .line 62
    iget-object p3, p0, Lele;->a:Leke;

    .line 63
    .line 64
    new-instance v1, Leld;

    .line 65
    .line 66
    const/4 v2, 0x0

    .line 67
    invoke-direct {v1, p1, v2}, Leld;-><init>(Ljava/lang/String;[B)V

    .line 68
    .line 69
    .line 70
    invoke-virtual {v1}, Leld;->j()V

    .line 71
    .line 72
    .line 73
    invoke-virtual {p2, v1}, Lkur;->d(Leld;)Lehv;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    iget-object p2, p3, Leke;->c:Lehv;

    .line 78
    .line 79
    invoke-virtual {p2, p1}, Lehv;->a(Lehv;)V

    .line 80
    .line 81
    .line 82
    iget-object p0, p0, Lele;->i:Ljava/lang/StringBuilder;

    .line 83
    .line 84
    invoke-virtual {p0, v0}, Ljava/lang/StringBuilder;->setLength(I)V

    .line 85
    .line 86
    .line 87
    goto :goto_1

    .line 88
    :pswitch_2
    iput-boolean v0, p0, Lele;->e:Z

    .line 89
    .line 90
    iget-object p1, p0, Lele;->f:Lelc;

    .line 91
    .line 92
    sget-object p2, Lelc;->A:Lelc;

    .line 93
    .line 94
    if-ne p1, p2, :cond_2

    .line 95
    .line 96
    iget-object p1, p0, Lele;->g:Ljava/lang/StringBuilder;

    .line 97
    .line 98
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 99
    .line 100
    .line 101
    goto :goto_0

    .line 102
    :cond_2
    sget-object p2, Lelc;->f:Lelc;

    .line 103
    .line 104
    if-ne p1, p2, :cond_3

    .line 105
    .line 106
    iget-object p1, p0, Lele;->g:Ljava/lang/StringBuilder;

    .line 107
    .line 108
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 109
    .line 110
    .line 111
    :cond_3
    :goto_0
    iget-object p0, p0, Lele;->g:Ljava/lang/StringBuilder;

    .line 112
    .line 113
    invoke-virtual {p0, v0}, Ljava/lang/StringBuilder;->setLength(I)V

    .line 114
    .line 115
    .line 116
    goto :goto_1

    .line 117
    :pswitch_3
    iget-object p1, p0, Lele;->b:Lejj;

    .line 118
    .line 119
    check-cast p1, Lejn;

    .line 120
    .line 121
    iget-object p1, p1, Lejn;->u:Lejj;

    .line 122
    .line 123
    iput-object p1, p0, Lele;->b:Lejj;

    .line 124
    .line 125
    :cond_4
    :goto_1
    return-void

    .line 126
    nop

    .line 127
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_3
        :pswitch_0
        :pswitch_0
        :pswitch_3
        :pswitch_3
        :pswitch_2
        :pswitch_0
        :pswitch_3
        :pswitch_3
        :pswitch_0
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_0
        :pswitch_3
        :pswitch_0
        :pswitch_0
        :pswitch_3
        :pswitch_0
        :pswitch_3
        :pswitch_3
        :pswitch_1
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_2
        :pswitch_0
        :pswitch_3
        :pswitch_3
        :pswitch_3
    .end packed-switch
.end method

.method public final startDocument()V
    .locals 1

    .line 1
    new-instance v0, Leke;

    .line 2
    .line 3
    invoke-direct {v0}, Leke;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object v0, p0, Lele;->a:Leke;

    .line 7
    .line 8
    return-void
.end method

.method public final startElement(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Lorg/xml/sax/Attributes;)V
    .locals 21

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    move-object/from16 v2, p4

    .line 1
    iget-boolean v3, v0, Lele;->c:Z

    const/4 v4, 0x1

    if-eqz v3, :cond_0

    iget v1, v0, Lele;->d:I

    add-int/2addr v1, v4

    iput v1, v0, Lele;->d:I

    return-void

    :cond_0
    const-string v3, "http://www.w3.org/2000/svg"

    invoke-virtual {v3, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-nez v3, :cond_1

    const-string v3, ""

    invoke-virtual {v3, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_6a

    :cond_1
    invoke-static/range {p2 .. p2}, Lelc;->a(Ljava/lang/String;)Lelc;

    move-result-object v1

    .line 2
    invoke-virtual {v1}, Lelc;->ordinal()I

    move-result v3

    const/16 v5, 0x4d

    const-string v6, "http://www.w3.org/1999/xlink"

    const/16 v7, 0x1a

    const/16 v8, 0x19

    const/4 v9, 0x0

    const/4 v10, 0x0

    const-string v11, "Invalid document. Root element must be <svg>"

    packed-switch v3, :pswitch_data_0

    .line 3
    iput-boolean v4, v0, Lele;->c:Z

    iput v4, v0, Lele;->d:I

    return-void

    .line 4
    :pswitch_0
    iget-object v1, v0, Lele;->b:Lejj;

    if-eqz v1, :cond_2

    .line 5
    new-instance v1, Lekd;

    .line 6
    invoke-direct {v1}, Lejp;-><init>()V

    iget-object v3, v0, Lele;->a:Leke;

    iput-object v3, v1, Lekd;->t:Leke;

    iget-object v3, v0, Lele;->b:Lejj;

    iput-object v3, v1, Lekd;->u:Lejj;

    .line 7
    invoke-static {v1, v2}, Lele;->A(Lejl;Lorg/xml/sax/Attributes;)V

    .line 8
    invoke-static {v1, v2}, Lele;->z(Lejg;Lorg/xml/sax/Attributes;)V

    .line 9
    invoke-static {v1, v2}, Lele;->E(Lejr;Lorg/xml/sax/Attributes;)V

    iget-object v2, v0, Lele;->b:Lejj;

    .line 10
    invoke-interface {v2, v1}, Lejj;->b(Lejn;)V

    iput-object v1, v0, Lele;->b:Lejj;

    return-void

    .line 11
    :cond_2
    new-instance v0, Lorg/xml/sax/SAXException;

    invoke-direct {v0, v11}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 12
    :pswitch_1
    iget-object v1, v0, Lele;->b:Lejj;

    if-eqz v1, :cond_8

    .line 13
    new-instance v1, Lekc;

    .line 14
    invoke-direct {v1}, Lejh;-><init>()V

    iget-object v3, v0, Lele;->a:Leke;

    iput-object v3, v1, Lekc;->t:Leke;

    iget-object v3, v0, Lele;->b:Lejj;

    iput-object v3, v1, Lekc;->u:Lejj;

    .line 15
    invoke-static {v1, v2}, Lele;->A(Lejl;Lorg/xml/sax/Attributes;)V

    .line 16
    invoke-static {v1, v2}, Lele;->C(Lejl;Lorg/xml/sax/Attributes;)V

    .line 17
    invoke-static {v1, v2}, Lele;->I(Lein;Lorg/xml/sax/Attributes;)V

    .line 18
    invoke-static {v1, v2}, Lele;->z(Lejg;Lorg/xml/sax/Attributes;)V

    .line 19
    :goto_0
    invoke-interface {v2}, Lorg/xml/sax/Attributes;->getLength()I

    move-result v3

    if-ge v9, v3, :cond_7

    .line 20
    invoke-interface {v2, v9}, Lorg/xml/sax/Attributes;->getValue(I)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v3}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v3

    .line 21
    invoke-interface {v2, v9}, Lorg/xml/sax/Attributes;->getLocalName(I)Ljava/lang/String;

    move-result-object v4

    invoke-static {v4}, Lelb;->a(Ljava/lang/String;)Lelb;

    move-result-object v4

    invoke-virtual {v4}, Lelb;->ordinal()I

    move-result v4

    if-eq v4, v8, :cond_4

    if-eq v4, v7, :cond_3

    packed-switch v4, :pswitch_data_1

    goto :goto_1

    .line 22
    :pswitch_2
    invoke-static {v3}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v3

    iput-object v3, v1, Lekc;->d:Leip;

    goto :goto_1

    .line 23
    :pswitch_3
    invoke-static {v3}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v3

    iput-object v3, v1, Lekc;->c:Leip;

    goto :goto_1

    .line 24
    :pswitch_4
    invoke-static {v3}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v3

    iput-object v3, v1, Lekc;->e:Leip;

    iget-object v3, v1, Lekc;->e:Leip;

    .line 25
    invoke-virtual {v3}, Leip;->e()Z

    move-result v3

    if-eqz v3, :cond_5

    .line 26
    new-instance v0, Lorg/xml/sax/SAXException;

    const-string v1, "Invalid <use> element. width cannot be negative"

    invoke-direct {v0, v1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 27
    :cond_3
    invoke-interface {v2, v9}, Lorg/xml/sax/Attributes;->getURI(I)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v6, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v4

    if-eqz v4, :cond_5

    iput-object v3, v1, Lekc;->a:Ljava/lang/String;

    goto :goto_1

    .line 28
    :cond_4
    invoke-static {v3}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v3

    iput-object v3, v1, Lekc;->f:Leip;

    iget-object v3, v1, Lekc;->f:Leip;

    .line 29
    invoke-virtual {v3}, Leip;->e()Z

    move-result v3

    if-nez v3, :cond_6

    :cond_5
    :goto_1
    add-int/lit8 v9, v9, 0x1

    goto :goto_0

    .line 30
    :cond_6
    new-instance v0, Lorg/xml/sax/SAXException;

    const-string v1, "Invalid <use> element. height cannot be negative"

    invoke-direct {v0, v1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    :cond_7
    iget-object v2, v0, Lele;->b:Lejj;

    .line 31
    invoke-interface {v2, v1}, Lejj;->b(Lejn;)V

    iput-object v1, v0, Lele;->b:Lejj;

    return-void

    .line 32
    :cond_8
    new-instance v0, Lorg/xml/sax/SAXException;

    invoke-direct {v0, v11}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 33
    :pswitch_5
    iget-object v1, v0, Lele;->b:Lejj;

    if-eqz v1, :cond_b

    .line 34
    instance-of v1, v1, Lejy;

    if-eqz v1, :cond_a

    .line 35
    new-instance v1, Lejv;

    .line 36
    invoke-direct {v1}, Lejh;-><init>()V

    iget-object v3, v0, Lele;->a:Leke;

    iput-object v3, v1, Lejv;->t:Leke;

    iget-object v3, v0, Lele;->b:Lejj;

    iput-object v3, v1, Lejv;->u:Lejj;

    .line 37
    invoke-static {v1, v2}, Lele;->A(Lejl;Lorg/xml/sax/Attributes;)V

    .line 38
    invoke-static {v1, v2}, Lele;->C(Lejl;Lorg/xml/sax/Attributes;)V

    .line 39
    invoke-static {v1, v2}, Lele;->z(Lejg;Lorg/xml/sax/Attributes;)V

    .line 40
    invoke-static {v1, v2}, Lele;->D(Leka;Lorg/xml/sax/Attributes;)V

    iget-object v2, v0, Lele;->b:Lejj;

    .line 41
    invoke-interface {v2, v1}, Lejj;->b(Lejn;)V

    iput-object v1, v0, Lele;->b:Lejj;

    iget-object v0, v1, Lejv;->u:Lejj;

    instance-of v2, v0, Lejw;

    if-eqz v2, :cond_9

    .line 42
    check-cast v0, Lejw;

    iput-object v0, v1, Lejv;->a:Lejw;

    return-void

    .line 43
    :cond_9
    check-cast v0, Lejx;

    invoke-interface {v0}, Lejx;->m()Lejw;

    move-result-object v0

    iput-object v0, v1, Lejv;->a:Lejw;

    return-void

    .line 44
    :cond_a
    new-instance v0, Lorg/xml/sax/SAXException;

    const-string v1, "Invalid document. <tspan> elements are only valid inside <text> or other <tspan> elements."

    invoke-direct {v0, v1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 45
    :cond_b
    new-instance v0, Lorg/xml/sax/SAXException;

    invoke-direct {v0, v11}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 46
    :pswitch_6
    iget-object v1, v0, Lele;->b:Lejj;

    if-eqz v1, :cond_10

    .line 47
    instance-of v1, v1, Lejy;

    if-eqz v1, :cond_f

    .line 48
    new-instance v1, Leju;

    .line 49
    invoke-direct {v1}, Lejh;-><init>()V

    iget-object v3, v0, Lele;->a:Leke;

    iput-object v3, v1, Leju;->t:Leke;

    iget-object v3, v0, Lele;->b:Lejj;

    iput-object v3, v1, Leju;->u:Lejj;

    .line 50
    invoke-static {v1, v2}, Lele;->A(Lejl;Lorg/xml/sax/Attributes;)V

    .line 51
    invoke-static {v1, v2}, Lele;->C(Lejl;Lorg/xml/sax/Attributes;)V

    .line 52
    invoke-static {v1, v2}, Lele;->z(Lejg;Lorg/xml/sax/Attributes;)V

    .line 53
    :goto_2
    invoke-interface {v2}, Lorg/xml/sax/Attributes;->getLength()I

    move-result v3

    if-ge v9, v3, :cond_d

    .line 54
    invoke-interface {v2, v9}, Lorg/xml/sax/Attributes;->getValue(I)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v3}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v3

    .line 55
    invoke-interface {v2, v9}, Lorg/xml/sax/Attributes;->getLocalName(I)Ljava/lang/String;

    move-result-object v4

    invoke-static {v4}, Lelb;->a(Ljava/lang/String;)Lelb;

    move-result-object v4

    invoke-virtual {v4}, Lelb;->ordinal()I

    move-result v4

    if-ne v4, v7, :cond_c

    .line 56
    invoke-interface {v2, v9}, Lorg/xml/sax/Attributes;->getURI(I)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v6, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v4

    if-eqz v4, :cond_c

    iput-object v3, v1, Leju;->a:Ljava/lang/String;

    :cond_c
    add-int/lit8 v9, v9, 0x1

    goto :goto_2

    :cond_d
    iget-object v0, v0, Lele;->b:Lejj;

    .line 57
    invoke-interface {v0, v1}, Lejj;->b(Lejn;)V

    iget-object v0, v1, Leju;->u:Lejj;

    instance-of v2, v0, Lejw;

    if-eqz v2, :cond_e

    .line 58
    check-cast v0, Lejw;

    iput-object v0, v1, Leju;->b:Lejw;

    return-void

    .line 59
    :cond_e
    check-cast v0, Lejx;

    invoke-interface {v0}, Lejx;->m()Lejw;

    move-result-object v0

    iput-object v0, v1, Leju;->b:Lejw;

    return-void

    .line 60
    :cond_f
    new-instance v0, Lorg/xml/sax/SAXException;

    const-string v1, "Invalid document. <tref> elements are only valid inside <text> or <tspan> elements."

    invoke-direct {v0, v1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 61
    :cond_10
    new-instance v0, Lorg/xml/sax/SAXException;

    invoke-direct {v0, v11}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 62
    :pswitch_7
    iget-object v1, v0, Lele;->b:Lejj;

    if-eqz v1, :cond_15

    .line 63
    new-instance v1, Lejz;

    .line 64
    invoke-direct {v1}, Lejh;-><init>()V

    iget-object v3, v0, Lele;->a:Leke;

    iput-object v3, v1, Lejz;->t:Leke;

    iget-object v3, v0, Lele;->b:Lejj;

    iput-object v3, v1, Lejz;->u:Lejj;

    .line 65
    invoke-static {v1, v2}, Lele;->A(Lejl;Lorg/xml/sax/Attributes;)V

    .line 66
    invoke-static {v1, v2}, Lele;->C(Lejl;Lorg/xml/sax/Attributes;)V

    .line 67
    invoke-static {v1, v2}, Lele;->z(Lejg;Lorg/xml/sax/Attributes;)V

    .line 68
    :goto_3
    invoke-interface {v2}, Lorg/xml/sax/Attributes;->getLength()I

    move-result v3

    if-ge v9, v3, :cond_13

    .line 69
    invoke-interface {v2, v9}, Lorg/xml/sax/Attributes;->getValue(I)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v3}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v3

    .line 70
    invoke-interface {v2, v9}, Lorg/xml/sax/Attributes;->getLocalName(I)Ljava/lang/String;

    move-result-object v4

    invoke-static {v4}, Lelb;->a(Ljava/lang/String;)Lelb;

    move-result-object v4

    invoke-virtual {v4}, Lelb;->ordinal()I

    move-result v4

    if-eq v4, v7, :cond_11

    const/16 v5, 0x3d

    if-ne v4, v5, :cond_12

    .line 71
    invoke-static {v3}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v3

    iput-object v3, v1, Lejz;->b:Leip;

    goto :goto_4

    .line 72
    :cond_11
    invoke-interface {v2, v9}, Lorg/xml/sax/Attributes;->getURI(I)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v6, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v4

    if-eqz v4, :cond_12

    iput-object v3, v1, Lejz;->a:Ljava/lang/String;

    :cond_12
    :goto_4
    add-int/lit8 v9, v9, 0x1

    goto :goto_3

    :cond_13
    iget-object v2, v0, Lele;->b:Lejj;

    .line 73
    invoke-interface {v2, v1}, Lejj;->b(Lejn;)V

    iput-object v1, v0, Lele;->b:Lejj;

    iget-object v0, v1, Lejz;->u:Lejj;

    instance-of v2, v0, Lejw;

    if-eqz v2, :cond_14

    .line 74
    check-cast v0, Lejw;

    iput-object v0, v1, Lejz;->c:Lejw;

    return-void

    .line 75
    :cond_14
    check-cast v0, Lejx;

    invoke-interface {v0}, Lejx;->m()Lejw;

    move-result-object v0

    iput-object v0, v1, Lejz;->c:Lejw;

    return-void

    .line 76
    :cond_15
    new-instance v0, Lorg/xml/sax/SAXException;

    invoke-direct {v0, v11}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 77
    :pswitch_8
    iget-object v1, v0, Lele;->b:Lejj;

    if-eqz v1, :cond_16

    .line 78
    new-instance v1, Lejw;

    .line 79
    invoke-direct {v1}, Lejh;-><init>()V

    iget-object v3, v0, Lele;->a:Leke;

    iput-object v3, v1, Lejw;->t:Leke;

    iget-object v3, v0, Lele;->b:Lejj;

    iput-object v3, v1, Lejw;->u:Lejj;

    .line 80
    invoke-static {v1, v2}, Lele;->A(Lejl;Lorg/xml/sax/Attributes;)V

    .line 81
    invoke-static {v1, v2}, Lele;->C(Lejl;Lorg/xml/sax/Attributes;)V

    .line 82
    invoke-static {v1, v2}, Lele;->I(Lein;Lorg/xml/sax/Attributes;)V

    .line 83
    invoke-static {v1, v2}, Lele;->z(Lejg;Lorg/xml/sax/Attributes;)V

    .line 84
    invoke-static {v1, v2}, Lele;->D(Leka;Lorg/xml/sax/Attributes;)V

    iget-object v2, v0, Lele;->b:Lejj;

    .line 85
    invoke-interface {v2, v1}, Lejj;->b(Lejn;)V

    iput-object v1, v0, Lele;->b:Lejj;

    return-void

    .line 86
    :cond_16
    new-instance v0, Lorg/xml/sax/SAXException;

    invoke-direct {v0, v11}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 87
    :pswitch_9
    iget-object v1, v0, Lele;->b:Lejj;

    if-eqz v1, :cond_17

    .line 88
    new-instance v1, Lejt;

    .line 89
    invoke-direct {v1}, Lejp;-><init>()V

    iget-object v3, v0, Lele;->a:Leke;

    iput-object v3, v1, Lejt;->t:Leke;

    iget-object v3, v0, Lele;->b:Lejj;

    iput-object v3, v1, Lejt;->u:Lejj;

    .line 90
    invoke-static {v1, v2}, Lele;->A(Lejl;Lorg/xml/sax/Attributes;)V

    .line 91
    invoke-static {v1, v2}, Lele;->C(Lejl;Lorg/xml/sax/Attributes;)V

    .line 92
    invoke-static {v1, v2}, Lele;->z(Lejg;Lorg/xml/sax/Attributes;)V

    .line 93
    invoke-static {v1, v2}, Lele;->E(Lejr;Lorg/xml/sax/Attributes;)V

    iget-object v2, v0, Lele;->b:Lejj;

    .line 94
    invoke-interface {v2, v1}, Lejj;->b(Lejn;)V

    iput-object v1, v0, Lele;->b:Lejj;

    return-void

    .line 95
    :cond_17
    new-instance v0, Lorg/xml/sax/SAXException;

    invoke-direct {v0, v11}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 96
    :pswitch_a
    iget-object v1, v0, Lele;->b:Lejj;

    if-eqz v1, :cond_18

    .line 97
    new-instance v1, Lejs;

    .line 98
    invoke-direct {v1}, Lejh;-><init>()V

    iget-object v3, v0, Lele;->a:Leke;

    iput-object v3, v1, Lejs;->t:Leke;

    iget-object v3, v0, Lele;->b:Lejj;

    iput-object v3, v1, Lejs;->u:Lejj;

    .line 99
    invoke-static {v1, v2}, Lele;->A(Lejl;Lorg/xml/sax/Attributes;)V

    .line 100
    invoke-static {v1, v2}, Lele;->C(Lejl;Lorg/xml/sax/Attributes;)V

    .line 101
    invoke-static {v1, v2}, Lele;->I(Lein;Lorg/xml/sax/Attributes;)V

    .line 102
    invoke-static {v1, v2}, Lele;->z(Lejg;Lorg/xml/sax/Attributes;)V

    iget-object v2, v0, Lele;->b:Lejj;

    .line 103
    invoke-interface {v2, v1}, Lejj;->b(Lejn;)V

    iput-object v1, v0, Lele;->b:Lejj;

    return-void

    .line 104
    :cond_18
    new-instance v0, Lorg/xml/sax/SAXException;

    invoke-direct {v0, v11}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 105
    :pswitch_b
    iget-object v1, v0, Lele;->b:Lejj;

    if-eqz v1, :cond_1e

    .line 106
    const-string v1, "all"

    move v3, v4

    .line 107
    :goto_5
    invoke-interface {v2}, Lorg/xml/sax/Attributes;->getLength()I

    move-result v6

    if-ge v9, v6, :cond_1b

    .line 108
    invoke-interface {v2, v9}, Lorg/xml/sax/Attributes;->getValue(I)Ljava/lang/String;

    move-result-object v6

    invoke-virtual {v6}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v6

    .line 109
    invoke-interface {v2, v9}, Lorg/xml/sax/Attributes;->getLocalName(I)Ljava/lang/String;

    move-result-object v7

    invoke-static {v7}, Lelb;->a(Ljava/lang/String;)Lelb;

    move-result-object v7

    invoke-virtual {v7}, Lelb;->ordinal()I

    move-result v7

    const/16 v8, 0x26

    if-eq v7, v8, :cond_19

    if-ne v7, v5, :cond_1a

    const-string v3, "text/css"

    .line 110
    invoke-virtual {v6, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    goto :goto_6

    :cond_19
    move-object v1, v6

    :cond_1a
    :goto_6
    add-int/lit8 v9, v9, 0x1

    goto :goto_5

    :cond_1b
    if-eqz v3, :cond_1d

    sget-object v2, Leht;->h:Leht;

    new-instance v3, Leld;

    const/4 v5, 0x0

    .line 111
    invoke-direct {v3, v1, v5}, Leld;-><init>(Ljava/lang/String;[B)V

    .line 112
    invoke-virtual {v3}, Leld;->j()V

    .line 113
    invoke-static {v3}, Lkur;->e(Leld;)Ljava/util/List;

    move-result-object v1

    invoke-virtual {v3}, Leld;->m()Z

    move-result v3

    if-eqz v3, :cond_1c

    .line 114
    invoke-static {v1, v2}, Lkur;->a(Ljava/util/List;Leht;)Z

    move-result v1

    if-eqz v1, :cond_1d

    iput-boolean v4, v0, Lele;->h:Z

    return-void

    .line 115
    :cond_1c
    new-instance v0, Lorg/xml/sax/SAXException;

    const-string v1, "Invalid @media type list"

    invoke-direct {v0, v1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 116
    :cond_1d
    iput-boolean v4, v0, Lele;->c:Z

    iput v4, v0, Lele;->d:I

    return-void

    .line 117
    :cond_1e
    new-instance v0, Lorg/xml/sax/SAXException;

    invoke-direct {v0, v11}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 118
    :pswitch_c
    iget-object v1, v0, Lele;->b:Lejj;

    if-eqz v1, :cond_27

    .line 119
    instance-of v3, v1, Leik;

    if-eqz v3, :cond_26

    .line 120
    new-instance v3, Lejd;

    invoke-direct {v3}, Lejl;-><init>()V

    iget-object v5, v0, Lele;->a:Leke;

    iput-object v5, v3, Lejd;->t:Leke;

    iput-object v1, v3, Lejd;->u:Lejj;

    .line 121
    invoke-static {v3, v2}, Lele;->A(Lejl;Lorg/xml/sax/Attributes;)V

    .line 122
    invoke-static {v3, v2}, Lele;->C(Lejl;Lorg/xml/sax/Attributes;)V

    move v1, v9

    .line 123
    :goto_7
    invoke-interface {v2}, Lorg/xml/sax/Attributes;->getLength()I

    move-result v5

    if-ge v1, v5, :cond_25

    .line 124
    invoke-interface {v2, v1}, Lorg/xml/sax/Attributes;->getValue(I)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v5}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v5

    .line 125
    invoke-interface {v2, v1}, Lorg/xml/sax/Attributes;->getLocalName(I)Ljava/lang/String;

    move-result-object v6

    invoke-static {v6}, Lelb;->a(Ljava/lang/String;)Lelb;

    move-result-object v6

    invoke-virtual {v6}, Lelb;->ordinal()I

    move-result v6

    const/16 v7, 0x27

    if-ne v6, v7, :cond_23

    .line 126
    invoke-virtual {v5}, Ljava/lang/String;->length()I

    move-result v6

    if-eqz v6, :cond_24

    .line 127
    invoke-virtual {v5}, Ljava/lang/String;->length()I

    move-result v6

    .line 128
    invoke-virtual {v5}, Ljava/lang/String;->length()I

    move-result v7

    add-int/lit8 v7, v7, -0x1

    invoke-virtual {v5, v7}, Ljava/lang/String;->charAt(I)C

    move-result v7

    const/16 v8, 0x25

    if-ne v7, v8, :cond_1f

    add-int/lit8 v6, v6, -0x1

    move v7, v4

    goto :goto_8

    :cond_1f
    move v7, v9

    .line 129
    :goto_8
    :try_start_0
    invoke-static {v5, v6}, Lele;->F(Ljava/lang/String;I)F

    move-result v6

    const/high16 v8, 0x42c80000    # 100.0f

    if-eqz v7, :cond_20

    div-float/2addr v6, v8

    :cond_20
    cmpg-float v7, v6, v10

    if-gez v7, :cond_21

    move v8, v10

    goto :goto_9

    :cond_21
    cmpl-float v7, v6, v8

    if-gtz v7, :cond_22

    move v8, v6

    .line 130
    :cond_22
    :goto_9
    invoke-static {v8}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v5
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    iput-object v5, v3, Lejd;->a:Ljava/lang/Float;

    :cond_23
    add-int/lit8 v1, v1, 0x1

    goto :goto_7

    :catch_0
    move-exception v0

    .line 131
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v1

    .line 132
    new-instance v2, Lorg/xml/sax/SAXException;

    const-string v3, "Invalid offset value in <stop>: "

    invoke-virtual {v3, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    invoke-direct {v2, v1, v0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;Ljava/lang/Exception;)V

    throw v2

    .line 133
    :cond_24
    new-instance v0, Lorg/xml/sax/SAXException;

    const-string v1, "Invalid offset value in <stop> (empty string)"

    invoke-direct {v0, v1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 134
    :cond_25
    iget-object v1, v0, Lele;->b:Lejj;

    .line 135
    invoke-interface {v1, v3}, Lejj;->b(Lejn;)V

    iput-object v3, v0, Lele;->b:Lejj;

    return-void

    .line 136
    :cond_26
    new-instance v0, Lorg/xml/sax/SAXException;

    const-string v1, "Invalid document. <stop> elements are only valid inside <linearGradiant> or <radialGradient> elements."

    invoke-direct {v0, v1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 137
    :cond_27
    new-instance v0, Lorg/xml/sax/SAXException;

    invoke-direct {v0, v11}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 138
    :pswitch_d
    iget-object v1, v0, Lele;->b:Lejj;

    if-eqz v1, :cond_28

    .line 139
    new-instance v3, Lejc;

    invoke-direct {v3}, Lejl;-><init>()V

    iget-object v4, v0, Lele;->a:Leke;

    iput-object v4, v3, Lejc;->t:Leke;

    iput-object v1, v3, Lejc;->u:Lejj;

    .line 140
    invoke-static {v3, v2}, Lele;->A(Lejl;Lorg/xml/sax/Attributes;)V

    .line 141
    invoke-static {v3, v2}, Lele;->C(Lejl;Lorg/xml/sax/Attributes;)V

    iget-object v1, v0, Lele;->b:Lejj;

    .line 142
    invoke-interface {v1, v3}, Lejj;->b(Lejn;)V

    iput-object v3, v0, Lele;->b:Lejj;

    return-void

    .line 143
    :cond_28
    new-instance v0, Lorg/xml/sax/SAXException;

    invoke-direct {v0, v11}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 144
    :pswitch_e
    iget-object v1, v0, Lele;->b:Lejj;

    if-eqz v1, :cond_2f

    .line 145
    new-instance v3, Lejb;

    invoke-direct {v3}, Leji;-><init>()V

    iget-object v4, v0, Lele;->a:Leke;

    iput-object v4, v3, Lejb;->t:Leke;

    iput-object v1, v3, Lejb;->u:Lejj;

    .line 146
    invoke-static {v3, v2}, Lele;->A(Lejl;Lorg/xml/sax/Attributes;)V

    .line 147
    invoke-static {v3, v2}, Lele;->C(Lejl;Lorg/xml/sax/Attributes;)V

    .line 148
    invoke-static {v3, v2}, Lele;->I(Lein;Lorg/xml/sax/Attributes;)V

    .line 149
    invoke-static {v3, v2}, Lele;->z(Lejg;Lorg/xml/sax/Attributes;)V

    .line 150
    :goto_a
    invoke-interface {v2}, Lorg/xml/sax/Attributes;->getLength()I

    move-result v1

    if-ge v9, v1, :cond_2e

    .line 151
    invoke-interface {v2, v9}, Lorg/xml/sax/Attributes;->getValue(I)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v1

    .line 152
    invoke-interface {v2, v9}, Lorg/xml/sax/Attributes;->getLocalName(I)Ljava/lang/String;

    move-result-object v4

    invoke-static {v4}, Lelb;->a(Ljava/lang/String;)Lelb;

    move-result-object v4

    invoke-virtual {v4}, Lelb;->ordinal()I

    move-result v4

    if-eq v4, v8, :cond_2b

    const/16 v5, 0x38

    if-eq v4, v5, :cond_2a

    const/16 v5, 0x39

    if-eq v4, v5, :cond_29

    packed-switch v4, :pswitch_data_2

    goto :goto_b

    .line 153
    :pswitch_f
    invoke-static {v1}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v1

    iput-object v1, v3, Lejb;->b:Leip;

    goto :goto_b

    .line 154
    :pswitch_10
    invoke-static {v1}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v1

    iput-object v1, v3, Lejb;->a:Leip;

    goto :goto_b

    .line 155
    :pswitch_11
    invoke-static {v1}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v1

    iput-object v1, v3, Lejb;->c:Leip;

    iget-object v1, v3, Lejb;->c:Leip;

    .line 156
    invoke-virtual {v1}, Leip;->e()Z

    move-result v1

    if-eqz v1, :cond_2c

    .line 157
    new-instance v0, Lorg/xml/sax/SAXException;

    const-string v1, "Invalid <rect> element. width cannot be negative"

    invoke-direct {v0, v1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 158
    :cond_29
    invoke-static {v1}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v1

    iput-object v1, v3, Lejb;->g:Leip;

    iget-object v1, v3, Lejb;->g:Leip;

    .line 159
    invoke-virtual {v1}, Leip;->e()Z

    move-result v1

    if-eqz v1, :cond_2c

    .line 160
    new-instance v0, Lorg/xml/sax/SAXException;

    const-string v1, "Invalid <rect> element. ry cannot be negative"

    invoke-direct {v0, v1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 161
    :cond_2a
    invoke-static {v1}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v1

    iput-object v1, v3, Lejb;->f:Leip;

    iget-object v1, v3, Lejb;->f:Leip;

    .line 162
    invoke-virtual {v1}, Leip;->e()Z

    move-result v1

    if-eqz v1, :cond_2c

    .line 163
    new-instance v0, Lorg/xml/sax/SAXException;

    const-string v1, "Invalid <rect> element. rx cannot be negative"

    invoke-direct {v0, v1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 164
    :cond_2b
    invoke-static {v1}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v1

    iput-object v1, v3, Lejb;->d:Leip;

    iget-object v1, v3, Lejb;->d:Leip;

    .line 165
    invoke-virtual {v1}, Leip;->e()Z

    move-result v1

    if-nez v1, :cond_2d

    :cond_2c
    :goto_b
    add-int/lit8 v9, v9, 0x1

    goto/16 :goto_a

    .line 166
    :cond_2d
    new-instance v0, Lorg/xml/sax/SAXException;

    const-string v1, "Invalid <rect> element. height cannot be negative"

    invoke-direct {v0, v1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    :cond_2e
    iget-object v0, v0, Lele;->b:Lejj;

    .line 167
    invoke-interface {v0, v3}, Lejj;->b(Lejn;)V

    return-void

    .line 168
    :cond_2f
    new-instance v0, Lorg/xml/sax/SAXException;

    invoke-direct {v0, v11}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 169
    :pswitch_12
    iget-object v1, v0, Lele;->b:Lejj;

    if-eqz v1, :cond_36

    .line 170
    new-instance v1, Lejq;

    .line 171
    invoke-direct {v1}, Leik;-><init>()V

    iget-object v3, v0, Lele;->a:Leke;

    iput-object v3, v1, Lejq;->t:Leke;

    iget-object v3, v0, Lele;->b:Lejj;

    iput-object v3, v1, Lejq;->u:Lejj;

    .line 172
    invoke-static {v1, v2}, Lele;->A(Lejl;Lorg/xml/sax/Attributes;)V

    .line 173
    invoke-static {v1, v2}, Lele;->C(Lejl;Lorg/xml/sax/Attributes;)V

    .line 174
    invoke-static {v1, v2}, Lele;->H(Leik;Lorg/xml/sax/Attributes;)V

    .line 175
    :goto_c
    invoke-interface {v2}, Lorg/xml/sax/Attributes;->getLength()I

    move-result v3

    if-ge v9, v3, :cond_35

    .line 176
    invoke-interface {v2, v9}, Lorg/xml/sax/Attributes;->getValue(I)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v3}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v3

    .line 177
    invoke-interface {v2, v9}, Lorg/xml/sax/Attributes;->getLocalName(I)Ljava/lang/String;

    move-result-object v4

    invoke-static {v4}, Lelb;->a(Ljava/lang/String;)Lelb;

    move-result-object v4

    invoke-virtual {v4}, Lelb;->ordinal()I

    move-result v4

    const/4 v5, 0x6

    if-eq v4, v5, :cond_33

    const/4 v5, 0x7

    if-eq v4, v5, :cond_32

    const/16 v5, 0xb

    if-eq v4, v5, :cond_31

    const/16 v5, 0xc

    if-eq v4, v5, :cond_30

    const/16 v5, 0x31

    if-ne v4, v5, :cond_34

    .line 178
    invoke-static {v3}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v3

    iput-object v3, v1, Lejq;->h:Leip;

    iget-object v3, v1, Lejq;->h:Leip;

    .line 179
    invoke-virtual {v3}, Leip;->e()Z

    move-result v3

    if-eqz v3, :cond_34

    .line 180
    new-instance v0, Lorg/xml/sax/SAXException;

    const-string v1, "Invalid <radialGradient> element. r cannot be negative"

    invoke-direct {v0, v1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 181
    :cond_30
    invoke-static {v3}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v3

    iput-object v3, v1, Lejq;->j:Leip;

    goto :goto_d

    .line 182
    :cond_31
    invoke-static {v3}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v3

    iput-object v3, v1, Lejq;->i:Leip;

    goto :goto_d

    .line 183
    :cond_32
    invoke-static {v3}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v3

    iput-object v3, v1, Lejq;->g:Leip;

    goto :goto_d

    .line 184
    :cond_33
    invoke-static {v3}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v3

    iput-object v3, v1, Lejq;->f:Leip;

    :cond_34
    :goto_d
    add-int/lit8 v9, v9, 0x1

    goto :goto_c

    :cond_35
    iget-object v2, v0, Lele;->b:Lejj;

    .line 185
    invoke-interface {v2, v1}, Lejj;->b(Lejn;)V

    iput-object v1, v0, Lele;->b:Lejj;

    return-void

    .line 186
    :cond_36
    new-instance v0, Lorg/xml/sax/SAXException;

    invoke-direct {v0, v11}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 187
    :pswitch_13
    iget-object v1, v0, Lele;->b:Lejj;

    if-eqz v1, :cond_37

    .line 188
    new-instance v3, Leiz;

    invoke-direct {v3}, Leji;-><init>()V

    iget-object v4, v0, Lele;->a:Leke;

    iput-object v4, v3, Leiz;->t:Leke;

    iput-object v1, v3, Leiz;->u:Lejj;

    .line 189
    invoke-static {v3, v2}, Lele;->A(Lejl;Lorg/xml/sax/Attributes;)V

    .line 190
    invoke-static {v3, v2}, Lele;->C(Lejl;Lorg/xml/sax/Attributes;)V

    .line 191
    invoke-static {v3, v2}, Lele;->I(Lein;Lorg/xml/sax/Attributes;)V

    .line 192
    invoke-static {v3, v2}, Lele;->z(Lejg;Lorg/xml/sax/Attributes;)V

    const-string v1, "polyline"

    .line 193
    invoke-static {v3, v2, v1}, Lele;->B(Leiz;Lorg/xml/sax/Attributes;Ljava/lang/String;)V

    iget-object v0, v0, Lele;->b:Lejj;

    .line 194
    invoke-interface {v0, v3}, Lejj;->b(Lejn;)V

    return-void

    .line 195
    :cond_37
    new-instance v0, Lorg/xml/sax/SAXException;

    invoke-direct {v0, v11}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 196
    :pswitch_14
    iget-object v1, v0, Lele;->b:Lejj;

    if-eqz v1, :cond_38

    .line 197
    new-instance v3, Leja;

    invoke-direct {v3}, Leji;-><init>()V

    iget-object v4, v0, Lele;->a:Leke;

    iput-object v4, v3, Leja;->t:Leke;

    iput-object v1, v3, Leja;->u:Lejj;

    .line 198
    invoke-static {v3, v2}, Lele;->A(Lejl;Lorg/xml/sax/Attributes;)V

    .line 199
    invoke-static {v3, v2}, Lele;->C(Lejl;Lorg/xml/sax/Attributes;)V

    .line 200
    invoke-static {v3, v2}, Lele;->I(Lein;Lorg/xml/sax/Attributes;)V

    .line 201
    invoke-static {v3, v2}, Lele;->z(Lejg;Lorg/xml/sax/Attributes;)V

    const-string v1, "polygon"

    .line 202
    invoke-static {v3, v2, v1}, Lele;->B(Leiz;Lorg/xml/sax/Attributes;Ljava/lang/String;)V

    iget-object v0, v0, Lele;->b:Lejj;

    .line 203
    invoke-interface {v0, v3}, Lejj;->b(Lejn;)V

    return-void

    .line 204
    :cond_38
    new-instance v0, Lorg/xml/sax/SAXException;

    invoke-direct {v0, v11}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 205
    :pswitch_15
    iget-object v1, v0, Lele;->b:Lejj;

    if-eqz v1, :cond_42

    .line 206
    new-instance v1, Leiy;

    .line 207
    invoke-direct {v1}, Lejp;-><init>()V

    iget-object v3, v0, Lele;->a:Leke;

    iput-object v3, v1, Leiy;->t:Leke;

    iget-object v3, v0, Lele;->b:Lejj;

    iput-object v3, v1, Leiy;->u:Lejj;

    .line 208
    invoke-static {v1, v2}, Lele;->A(Lejl;Lorg/xml/sax/Attributes;)V

    .line 209
    invoke-static {v1, v2}, Lele;->C(Lejl;Lorg/xml/sax/Attributes;)V

    .line 210
    invoke-static {v1, v2}, Lele;->z(Lejg;Lorg/xml/sax/Attributes;)V

    .line 211
    invoke-static {v1, v2}, Lele;->E(Lejr;Lorg/xml/sax/Attributes;)V

    .line 212
    :goto_e
    invoke-interface {v2}, Lorg/xml/sax/Attributes;->getLength()I

    move-result v3

    if-ge v9, v3, :cond_41

    .line 213
    invoke-interface {v2, v9}, Lorg/xml/sax/Attributes;->getValue(I)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v3}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v3

    .line 214
    invoke-interface {v2, v9}, Lorg/xml/sax/Attributes;->getLocalName(I)Ljava/lang/String;

    move-result-object v4

    invoke-static {v4}, Lelb;->a(Ljava/lang/String;)Lelb;

    move-result-object v4

    invoke-virtual {v4}, Lelb;->ordinal()I

    move-result v4

    if-eq v4, v8, :cond_3e

    if-eq v4, v7, :cond_3d

    const-string v5, "userSpaceOnUse"

    const-string v10, "objectBoundingBox"

    packed-switch v4, :pswitch_data_3

    packed-switch v4, :pswitch_data_4

    goto/16 :goto_f

    .line 215
    :pswitch_16
    invoke-static {v3}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v3

    iput-object v3, v1, Leiy;->e:Leip;

    goto/16 :goto_f

    .line 216
    :pswitch_17
    invoke-static {v3}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v3

    iput-object v3, v1, Leiy;->d:Leip;

    goto/16 :goto_f

    .line 217
    :pswitch_18
    invoke-static {v3}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v3

    iput-object v3, v1, Leiy;->f:Leip;

    iget-object v3, v1, Leiy;->f:Leip;

    .line 218
    invoke-virtual {v3}, Leip;->e()Z

    move-result v3

    if-eqz v3, :cond_3f

    .line 219
    new-instance v0, Lorg/xml/sax/SAXException;

    const-string v1, "Invalid <pattern> element. width cannot be negative"

    invoke-direct {v0, v1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    :pswitch_19
    invoke-virtual {v10, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v4

    if-eqz v4, :cond_39

    .line 220
    sget-object v3, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    iput-object v3, v1, Leiy;->a:Ljava/lang/Boolean;

    goto :goto_f

    :cond_39
    invoke-virtual {v5, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_3a

    .line 221
    sget-object v3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    iput-object v3, v1, Leiy;->a:Ljava/lang/Boolean;

    goto :goto_f

    .line 222
    :cond_3a
    new-instance v0, Lorg/xml/sax/SAXException;

    const-string v1, "Invalid value for attribute patternUnits"

    invoke-direct {v0, v1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 223
    :pswitch_1a
    invoke-static {v3}, Lele;->G(Ljava/lang/String;)Landroid/graphics/Matrix;

    move-result-object v3

    iput-object v3, v1, Leiy;->c:Landroid/graphics/Matrix;

    goto :goto_f

    :pswitch_1b
    invoke-virtual {v10, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v4

    if-eqz v4, :cond_3b

    .line 224
    sget-object v3, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    iput-object v3, v1, Leiy;->b:Ljava/lang/Boolean;

    goto :goto_f

    :cond_3b
    invoke-virtual {v5, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_3c

    .line 225
    sget-object v3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    iput-object v3, v1, Leiy;->b:Ljava/lang/Boolean;

    goto :goto_f

    .line 226
    :cond_3c
    new-instance v0, Lorg/xml/sax/SAXException;

    const-string v1, "Invalid value for attribute patternContentUnits"

    invoke-direct {v0, v1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 227
    :cond_3d
    invoke-interface {v2, v9}, Lorg/xml/sax/Attributes;->getURI(I)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v6, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v4

    if-eqz v4, :cond_3f

    iput-object v3, v1, Leiy;->h:Ljava/lang/String;

    goto :goto_f

    .line 228
    :cond_3e
    invoke-static {v3}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v3

    iput-object v3, v1, Leiy;->g:Leip;

    iget-object v3, v1, Leiy;->g:Leip;

    .line 229
    invoke-virtual {v3}, Leip;->e()Z

    move-result v3

    if-nez v3, :cond_40

    :cond_3f
    :goto_f
    add-int/lit8 v9, v9, 0x1

    goto/16 :goto_e

    .line 230
    :cond_40
    new-instance v0, Lorg/xml/sax/SAXException;

    const-string v1, "Invalid <pattern> element. height cannot be negative"

    invoke-direct {v0, v1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    :cond_41
    iget-object v2, v0, Lele;->b:Lejj;

    .line 231
    invoke-interface {v2, v1}, Lejj;->b(Lejn;)V

    iput-object v1, v0, Lele;->b:Lejj;

    return-void

    .line 232
    :cond_42
    new-instance v0, Lorg/xml/sax/SAXException;

    invoke-direct {v0, v11}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 233
    :pswitch_1c
    iget-object v1, v0, Lele;->b:Lejj;

    if-eqz v1, :cond_60

    .line 234
    new-instance v3, Leiv;

    invoke-direct {v3}, Leji;-><init>()V

    iget-object v4, v0, Lele;->a:Leke;

    iput-object v4, v3, Leiv;->t:Leke;

    iput-object v1, v3, Leiv;->u:Lejj;

    .line 235
    invoke-static {v3, v2}, Lele;->A(Lejl;Lorg/xml/sax/Attributes;)V

    .line 236
    invoke-static {v3, v2}, Lele;->C(Lejl;Lorg/xml/sax/Attributes;)V

    .line 237
    invoke-static {v3, v2}, Lele;->I(Lein;Lorg/xml/sax/Attributes;)V

    .line 238
    invoke-static {v3, v2}, Lele;->z(Lejg;Lorg/xml/sax/Attributes;)V

    .line 239
    :goto_10
    invoke-interface {v2}, Lorg/xml/sax/Attributes;->getLength()I

    move-result v1

    if-ge v9, v1, :cond_5f

    .line 240
    invoke-interface {v2, v9}, Lorg/xml/sax/Attributes;->getValue(I)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v1

    .line 241
    invoke-interface {v2, v9}, Lorg/xml/sax/Attributes;->getLocalName(I)Ljava/lang/String;

    move-result-object v4

    invoke-static {v4}, Lelb;->a(Ljava/lang/String;)Lelb;

    move-result-object v4

    invoke-virtual {v4}, Lelb;->ordinal()I

    move-result v4

    const/16 v6, 0xd

    if-eq v4, v6, :cond_45

    const/16 v6, 0x2b

    if-ne v4, v6, :cond_43

    .line 242
    invoke-static {v1}, Lele;->d(Ljava/lang/String;)F

    move-result v1

    invoke-static {v1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v1

    iput-object v1, v3, Leiv;->b:Ljava/lang/Float;

    iget-object v1, v3, Leiv;->b:Ljava/lang/Float;

    .line 243
    invoke-virtual {v1}, Ljava/lang/Float;->floatValue()F

    move-result v1

    cmpg-float v1, v1, v10

    if-ltz v1, :cond_44

    :cond_43
    move/from16 p2, v10

    goto/16 :goto_1b

    .line 244
    :cond_44
    new-instance v0, Lorg/xml/sax/SAXException;

    const-string v1, "Invalid <path> element. pathLength cannot be negative"

    invoke-direct {v0, v1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 245
    :cond_45
    new-instance v4, Leld;

    .line 246
    invoke-direct {v4, v1}, Leld;-><init>(Ljava/lang/String;)V

    new-instance v11, Leiw;

    invoke-direct {v11}, Leiw;-><init>()V

    invoke-virtual {v4}, Leld;->m()Z

    move-result v1

    if-nez v1, :cond_49

    .line 247
    invoke-virtual {v4}, Leld;->g()Ljava/lang/Integer;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    move-result v1

    const/16 v6, 0x6d

    if-eq v1, v5, :cond_46

    if-ne v1, v6, :cond_49

    :cond_46
    move v7, v10

    move v8, v7

    move v12, v8

    move v13, v12

    move/from16 v19, v13

    move/from16 v20, v19

    .line 248
    :goto_11
    invoke-virtual {v4}, Leld;->j()V

    int-to-char v14, v1

    const/16 v15, 0x6c

    const-string v5, "SVGParser"

    sparse-switch v1, :sswitch_data_0

    goto :goto_12

    :sswitch_0
    const/16 v5, 0x8

    .line 249
    invoke-virtual {v11, v5}, Leiw;->a(B)V

    move/from16 p2, v10

    move/from16 v8, v19

    move v12, v8

    move/from16 v7, v20

    goto/16 :goto_15

    .line 250
    :sswitch_1
    invoke-virtual {v4}, Leld;->b()F

    move-result v12

    .line 251
    invoke-static {v12}, Ljava/lang/Float;->isNaN(F)Z

    move-result v15

    if-eqz v15, :cond_47

    .line 252
    invoke-static {v14}, Lehu;->a(C)Ljava/lang/String;

    move-result-object v1

    .line 253
    invoke-static {v5, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    goto :goto_12

    :cond_47
    const/16 v5, 0x76

    if-ne v1, v5, :cond_48

    add-float/2addr v12, v8

    move v1, v5

    :cond_48
    move v8, v12

    .line 254
    invoke-virtual {v11, v7, v8}, Leiw;->f(FF)V

    move v12, v8

    goto :goto_13

    :sswitch_2
    add-float v15, v7, v7

    add-float v16, v8, v8

    sub-float v12, v16, v12

    sub-float v13, v15, v13

    .line 255
    invoke-virtual {v4}, Leld;->b()F

    move-result v15

    .line 256
    invoke-virtual {v4, v15}, Leld;->a(F)F

    move-result v16

    .line 257
    invoke-static/range {v16 .. v16}, Ljava/lang/Float;->isNaN(F)Z

    move-result v17

    if-eqz v17, :cond_4a

    .line 258
    invoke-static {v14}, Lehu;->a(C)Ljava/lang/String;

    move-result-object v1

    .line 259
    invoke-static {v5, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    :cond_49
    :goto_12
    move/from16 p2, v10

    goto/16 :goto_1a

    :cond_4a
    const/16 v5, 0x74

    if-ne v1, v5, :cond_4b

    add-float/2addr v15, v7

    add-float v16, v16, v8

    move v1, v5

    :cond_4b
    move v7, v15

    move/from16 v8, v16

    .line 260
    invoke-virtual {v11, v13, v12, v7, v8}, Leiw;->h(FFFF)V

    :goto_13
    move/from16 p2, v10

    goto/16 :goto_19

    :sswitch_3
    add-float v15, v7, v7

    add-float v16, v8, v8

    sub-float v16, v16, v12

    sub-float v12, v15, v13

    .line 261
    invoke-virtual {v4}, Leld;->b()F

    move-result v13

    .line 262
    invoke-virtual {v4, v13}, Leld;->a(F)F

    move-result v15

    move/from16 p2, v10

    .line 263
    invoke-virtual {v4, v15}, Leld;->a(F)F

    move-result v10

    .line 264
    invoke-virtual {v4, v10}, Leld;->a(F)F

    move-result v17

    .line 265
    invoke-static/range {v17 .. v17}, Ljava/lang/Float;->isNaN(F)Z

    move-result v18

    if-eqz v18, :cond_4c

    .line 266
    invoke-static {v14}, Lehu;->a(C)Ljava/lang/String;

    move-result-object v1

    .line 267
    invoke-static {v5, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    goto/16 :goto_1a

    :cond_4c
    const/16 v5, 0x73

    if-ne v1, v5, :cond_4d

    add-float/2addr v10, v7

    add-float v17, v17, v8

    add-float/2addr v13, v7

    add-float/2addr v15, v8

    move v1, v5

    :cond_4d
    move v14, v13

    move/from16 v13, v16

    move/from16 v16, v10

    .line 268
    invoke-virtual/range {v11 .. v17}, Leiw;->d(FFFFFF)V

    goto/16 :goto_16

    :sswitch_4
    move/from16 p2, v10

    .line 269
    invoke-virtual {v4}, Leld;->b()F

    move-result v10

    .line 270
    invoke-virtual {v4, v10}, Leld;->a(F)F

    move-result v12

    .line 271
    invoke-virtual {v4, v12}, Leld;->a(F)F

    move-result v13

    .line 272
    invoke-virtual {v4, v13}, Leld;->a(F)F

    move-result v15

    .line 273
    invoke-static {v15}, Ljava/lang/Float;->isNaN(F)Z

    move-result v16

    if-eqz v16, :cond_4e

    .line 274
    invoke-static {v14}, Lehu;->a(C)Ljava/lang/String;

    move-result-object v1

    .line 275
    invoke-static {v5, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    goto/16 :goto_1a

    :cond_4e
    const/16 v5, 0x71

    if-ne v1, v5, :cond_4f

    add-float/2addr v13, v7

    add-float/2addr v15, v8

    add-float/2addr v10, v7

    add-float/2addr v12, v8

    move v1, v5

    :cond_4f
    move v7, v13

    move v8, v15

    move v13, v10

    .line 276
    invoke-virtual {v11, v13, v12, v7, v8}, Leiw;->h(FFFF)V

    goto/16 :goto_19

    :sswitch_5
    move/from16 p2, v10

    .line 277
    invoke-virtual {v4}, Leld;->b()F

    move-result v10

    .line 278
    invoke-virtual {v4, v10}, Leld;->a(F)F

    move-result v12

    .line 279
    invoke-static {v12}, Ljava/lang/Float;->isNaN(F)Z

    move-result v13

    if-eqz v13, :cond_50

    .line 280
    invoke-static {v14}, Lehu;->a(C)Ljava/lang/String;

    move-result-object v1

    .line 281
    invoke-static {v5, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    goto/16 :goto_1a

    :cond_50
    if-ne v1, v6, :cond_52

    iget v1, v11, Leiw;->a:I

    if-eqz v1, :cond_51

    add-float/2addr v10, v7

    add-float/2addr v12, v8

    :cond_51
    move v1, v6

    :cond_52
    move v7, v10

    move v8, v12

    .line 282
    invoke-virtual {v11, v7, v8}, Leiw;->g(FF)V

    if-ne v1, v6, :cond_53

    move v1, v15

    goto :goto_14

    :cond_53
    const/16 v1, 0x4c

    :goto_14
    move v13, v7

    move/from16 v20, v13

    move v12, v8

    move/from16 v19, v12

    goto/16 :goto_19

    :sswitch_6
    move/from16 p2, v10

    .line 283
    invoke-virtual {v4}, Leld;->b()F

    move-result v10

    .line 284
    invoke-virtual {v4, v10}, Leld;->a(F)F

    move-result v12

    .line 285
    invoke-static {v12}, Ljava/lang/Float;->isNaN(F)Z

    move-result v13

    if-eqz v13, :cond_54

    .line 286
    invoke-static {v14}, Lehu;->a(C)Ljava/lang/String;

    move-result-object v1

    .line 287
    invoke-static {v5, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    goto/16 :goto_1a

    :cond_54
    if-ne v1, v15, :cond_55

    add-float/2addr v10, v7

    add-float/2addr v12, v8

    move v1, v15

    :cond_55
    move v7, v10

    move v8, v12

    .line 288
    invoke-virtual {v11, v7, v8}, Leiw;->f(FF)V

    move v13, v7

    goto/16 :goto_18

    :sswitch_7
    move/from16 p2, v10

    .line 289
    invoke-virtual {v4}, Leld;->b()F

    move-result v10

    .line 290
    invoke-static {v10}, Ljava/lang/Float;->isNaN(F)Z

    move-result v13

    if-eqz v13, :cond_56

    .line 291
    invoke-static {v14}, Lehu;->a(C)Ljava/lang/String;

    move-result-object v1

    .line 292
    invoke-static {v5, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    goto/16 :goto_1a

    :cond_56
    const/16 v5, 0x68

    if-ne v1, v5, :cond_57

    add-float/2addr v10, v7

    move v1, v5

    :cond_57
    move v7, v10

    .line 293
    invoke-virtual {v11, v7, v8}, Leiw;->f(FF)V

    :goto_15
    move v13, v7

    goto/16 :goto_19

    :sswitch_8
    move/from16 p2, v10

    .line 294
    invoke-virtual {v4}, Leld;->b()F

    move-result v10

    .line 295
    invoke-virtual {v4, v10}, Leld;->a(F)F

    move-result v12

    .line 296
    invoke-virtual {v4, v12}, Leld;->a(F)F

    move-result v13

    .line 297
    invoke-virtual {v4, v13}, Leld;->a(F)F

    move-result v15

    .line 298
    invoke-virtual {v4, v15}, Leld;->a(F)F

    move-result v6

    .line 299
    invoke-virtual {v4, v6}, Leld;->a(F)F

    move-result v16

    .line 300
    invoke-static/range {v16 .. v16}, Ljava/lang/Float;->isNaN(F)Z

    move-result v17

    if-eqz v17, :cond_58

    .line 301
    invoke-static {v14}, Lehu;->a(C)Ljava/lang/String;

    move-result-object v1

    .line 302
    invoke-static {v5, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    goto/16 :goto_1a

    :cond_58
    const/16 v5, 0x63

    if-ne v1, v5, :cond_59

    add-float/2addr v6, v7

    add-float v16, v16, v8

    add-float/2addr v10, v7

    add-float/2addr v12, v8

    add-float/2addr v13, v7

    add-float/2addr v15, v8

    move v1, v5

    :cond_59
    move v14, v13

    move/from16 v17, v16

    move/from16 v16, v6

    move v13, v12

    move v12, v10

    .line 303
    invoke-virtual/range {v11 .. v17}, Leiw;->d(FFFFFF)V

    :goto_16
    move v13, v14

    move v12, v15

    move/from16 v7, v16

    move/from16 v8, v17

    goto :goto_19

    :sswitch_9
    move/from16 p2, v10

    .line 304
    invoke-virtual {v4}, Leld;->b()F

    move-result v12

    .line 305
    invoke-virtual {v4, v12}, Leld;->a(F)F

    move-result v13

    move v6, v14

    .line 306
    invoke-virtual {v4, v13}, Leld;->a(F)F

    move-result v14

    .line 307
    invoke-static {v14}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v10

    invoke-virtual {v4, v10}, Leld;->f(Ljava/lang/Object;)Ljava/lang/Boolean;

    move-result-object v10

    .line 308
    invoke-virtual {v4, v10}, Leld;->f(Ljava/lang/Object;)Ljava/lang/Boolean;

    move-result-object v15

    if-nez v15, :cond_5a

    const/high16 v16, 0x7fc00000    # Float.NaN

    move/from16 v17, v16

    move/from16 v16, v6

    move/from16 v6, v17

    goto :goto_17

    :cond_5a
    move/from16 v16, v6

    .line 309
    invoke-virtual {v4}, Leld;->c()F

    move-result v6

    .line 310
    invoke-virtual {v4, v6}, Leld;->a(F)F

    move-result v17

    .line 311
    :goto_17
    invoke-static/range {v17 .. v17}, Ljava/lang/Float;->isNaN(F)Z

    move-result v18

    if-nez v18, :cond_5d

    cmpg-float v18, v12, p2

    if-ltz v18, :cond_5d

    cmpg-float v18, v13, p2

    if-ltz v18, :cond_5d

    const/16 v5, 0x61

    if-ne v1, v5, :cond_5b

    add-float/2addr v6, v7

    add-float v17, v17, v8

    move v1, v5

    :cond_5b
    move/from16 v18, v17

    move/from16 v17, v6

    .line 312
    invoke-virtual {v10}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v5

    invoke-virtual {v15}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v16

    move v15, v5

    invoke-virtual/range {v11 .. v18}, Leiw;->b(FFFZZFF)V

    move/from16 v7, v17

    move v13, v7

    move/from16 v8, v18

    :goto_18
    move v12, v8

    .line 313
    :goto_19
    invoke-virtual {v4}, Leld;->o()Z

    invoke-virtual {v4}, Leld;->m()Z

    move-result v5

    if-nez v5, :cond_5e

    .line 314
    invoke-virtual {v4}, Leld;->n()Z

    move-result v5

    if-eqz v5, :cond_5c

    .line 315
    invoke-virtual {v4}, Leld;->g()Ljava/lang/Integer;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    move-result v1

    :cond_5c
    move/from16 v10, p2

    const/16 v6, 0x6d

    goto/16 :goto_11

    .line 316
    :cond_5d
    invoke-static/range {v16 .. v16}, Lehu;->a(C)Ljava/lang/String;

    move-result-object v1

    .line 317
    invoke-static {v5, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 318
    :cond_5e
    :goto_1a
    iput-object v11, v3, Leiv;->a:Leiw;

    :goto_1b
    add-int/lit8 v9, v9, 0x1

    move/from16 v10, p2

    const/16 v5, 0x4d

    goto/16 :goto_10

    .line 319
    :cond_5f
    iget-object v0, v0, Lele;->b:Lejj;

    .line 320
    invoke-interface {v0, v3}, Lejj;->b(Lejn;)V

    return-void

    .line 321
    :cond_60
    new-instance v0, Lorg/xml/sax/SAXException;

    invoke-direct {v0, v11}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 322
    :pswitch_1d
    invoke-direct {v0, v2}, Lele;->v(Lorg/xml/sax/Attributes;)V

    return-void

    .line 323
    :pswitch_1e
    invoke-direct {v0, v2}, Lele;->u(Lorg/xml/sax/Attributes;)V

    return-void

    .line 324
    :pswitch_1f
    iget-object v1, v0, Lele;->b:Lejj;

    if-eqz v1, :cond_62

    .line 325
    new-instance v1, Lejm;

    .line 326
    invoke-direct {v1}, Leik;-><init>()V

    iget-object v3, v0, Lele;->a:Leke;

    iput-object v3, v1, Lejm;->t:Leke;

    iget-object v3, v0, Lele;->b:Lejj;

    iput-object v3, v1, Lejm;->u:Lejj;

    .line 327
    invoke-static {v1, v2}, Lele;->A(Lejl;Lorg/xml/sax/Attributes;)V

    .line 328
    invoke-static {v1, v2}, Lele;->C(Lejl;Lorg/xml/sax/Attributes;)V

    .line 329
    invoke-static {v1, v2}, Lele;->H(Leik;Lorg/xml/sax/Attributes;)V

    .line 330
    :goto_1c
    invoke-interface {v2}, Lorg/xml/sax/Attributes;->getLength()I

    move-result v3

    if-ge v9, v3, :cond_61

    .line 331
    invoke-interface {v2, v9}, Lorg/xml/sax/Attributes;->getValue(I)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v3}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v3

    .line 332
    invoke-interface {v2, v9}, Lorg/xml/sax/Attributes;->getLocalName(I)Ljava/lang/String;

    move-result-object v4

    invoke-static {v4}, Lelb;->a(Ljava/lang/String;)Lelb;

    move-result-object v4

    invoke-virtual {v4}, Lelb;->ordinal()I

    move-result v4

    packed-switch v4, :pswitch_data_5

    goto :goto_1d

    .line 333
    :pswitch_20
    invoke-static {v3}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v3

    iput-object v3, v1, Lejm;->i:Leip;

    goto :goto_1d

    .line 334
    :pswitch_21
    invoke-static {v3}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v3

    iput-object v3, v1, Lejm;->h:Leip;

    goto :goto_1d

    .line 335
    :pswitch_22
    invoke-static {v3}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v3

    iput-object v3, v1, Lejm;->g:Leip;

    goto :goto_1d

    .line 336
    :pswitch_23
    invoke-static {v3}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v3

    iput-object v3, v1, Lejm;->f:Leip;

    :goto_1d
    add-int/lit8 v9, v9, 0x1

    goto :goto_1c

    :cond_61
    iget-object v2, v0, Lele;->b:Lejj;

    .line 337
    invoke-interface {v2, v1}, Lejj;->b(Lejn;)V

    iput-object v1, v0, Lele;->b:Lejj;

    return-void

    .line 338
    :cond_62
    new-instance v0, Lorg/xml/sax/SAXException;

    invoke-direct {v0, v11}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 339
    :pswitch_24
    iget-object v1, v0, Lele;->b:Lejj;

    if-eqz v1, :cond_64

    .line 340
    new-instance v3, Leiq;

    invoke-direct {v3}, Leji;-><init>()V

    iget-object v4, v0, Lele;->a:Leke;

    iput-object v4, v3, Leiq;->t:Leke;

    iput-object v1, v3, Leiq;->u:Lejj;

    .line 341
    invoke-static {v3, v2}, Lele;->A(Lejl;Lorg/xml/sax/Attributes;)V

    .line 342
    invoke-static {v3, v2}, Lele;->C(Lejl;Lorg/xml/sax/Attributes;)V

    .line 343
    invoke-static {v3, v2}, Lele;->I(Lein;Lorg/xml/sax/Attributes;)V

    .line 344
    invoke-static {v3, v2}, Lele;->z(Lejg;Lorg/xml/sax/Attributes;)V

    .line 345
    :goto_1e
    invoke-interface {v2}, Lorg/xml/sax/Attributes;->getLength()I

    move-result v1

    if-ge v9, v1, :cond_63

    .line 346
    invoke-interface {v2, v9}, Lorg/xml/sax/Attributes;->getValue(I)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v1

    .line 347
    invoke-interface {v2, v9}, Lorg/xml/sax/Attributes;->getLocalName(I)Ljava/lang/String;

    move-result-object v4

    invoke-static {v4}, Lelb;->a(Ljava/lang/String;)Lelb;

    move-result-object v4

    invoke-virtual {v4}, Lelb;->ordinal()I

    move-result v4

    packed-switch v4, :pswitch_data_6

    goto :goto_1f

    .line 348
    :pswitch_25
    invoke-static {v1}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v1

    iput-object v1, v3, Leiq;->d:Leip;

    goto :goto_1f

    .line 349
    :pswitch_26
    invoke-static {v1}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v1

    iput-object v1, v3, Leiq;->c:Leip;

    goto :goto_1f

    .line 350
    :pswitch_27
    invoke-static {v1}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v1

    iput-object v1, v3, Leiq;->b:Leip;

    goto :goto_1f

    .line 351
    :pswitch_28
    invoke-static {v1}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v1

    iput-object v1, v3, Leiq;->a:Leip;

    :goto_1f
    add-int/lit8 v9, v9, 0x1

    goto :goto_1e

    :cond_63
    iget-object v0, v0, Lele;->b:Lejj;

    .line 352
    invoke-interface {v0, v3}, Lejj;->b(Lejn;)V

    return-void

    .line 353
    :cond_64
    new-instance v0, Lorg/xml/sax/SAXException;

    invoke-direct {v0, v11}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 354
    :pswitch_29
    invoke-direct {v0, v2}, Lele;->t(Lorg/xml/sax/Attributes;)V

    return-void

    .line 355
    :pswitch_2a
    invoke-direct {v0, v2}, Lele;->r(Lorg/xml/sax/Attributes;)V

    return-void

    :pswitch_2b
    iput-boolean v4, v0, Lele;->e:Z

    iput-object v1, v0, Lele;->f:Lelc;

    return-void

    .line 356
    :pswitch_2c
    invoke-direct {v0, v2}, Lele;->q(Lorg/xml/sax/Attributes;)V

    return-void

    .line 357
    :pswitch_2d
    invoke-direct {v0, v2}, Lele;->p(Lorg/xml/sax/Attributes;)V

    return-void

    .line 358
    :pswitch_2e
    invoke-direct {v0, v2}, Lele;->o(Lorg/xml/sax/Attributes;)V

    return-void

    .line 359
    :pswitch_2f
    invoke-direct {v0, v2}, Lele;->s(Lorg/xml/sax/Attributes;)V

    return-void

    .line 360
    :pswitch_30
    new-instance v1, Lejf;

    .line 361
    invoke-direct {v1}, Lejp;-><init>()V

    iget-object v3, v0, Lele;->a:Leke;

    iput-object v3, v1, Lejf;->t:Leke;

    iget-object v3, v0, Lele;->b:Lejj;

    iput-object v3, v1, Lejf;->u:Lejj;

    .line 362
    invoke-static {v1, v2}, Lele;->A(Lejl;Lorg/xml/sax/Attributes;)V

    .line 363
    invoke-static {v1, v2}, Lele;->C(Lejl;Lorg/xml/sax/Attributes;)V

    .line 364
    invoke-static {v1, v2}, Lele;->z(Lejg;Lorg/xml/sax/Attributes;)V

    .line 365
    invoke-static {v1, v2}, Lele;->E(Lejr;Lorg/xml/sax/Attributes;)V

    .line 366
    :goto_20
    invoke-interface {v2}, Lorg/xml/sax/Attributes;->getLength()I

    move-result v3

    if-ge v9, v3, :cond_68

    .line 367
    invoke-interface {v2, v9}, Lorg/xml/sax/Attributes;->getValue(I)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v3}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v3

    .line 368
    invoke-interface {v2, v9}, Lorg/xml/sax/Attributes;->getLocalName(I)Ljava/lang/String;

    move-result-object v4

    invoke-static {v4}, Lelb;->a(Ljava/lang/String;)Lelb;

    move-result-object v4

    invoke-virtual {v4}, Lelb;->ordinal()I

    move-result v4

    if-eq v4, v8, :cond_65

    packed-switch v4, :pswitch_data_7

    goto :goto_21

    .line 369
    :pswitch_31
    invoke-static {v3}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v3

    iput-object v3, v1, Lejf;->b:Leip;

    goto :goto_21

    .line 370
    :pswitch_32
    invoke-static {v3}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v3

    iput-object v3, v1, Lejf;->a:Leip;

    goto :goto_21

    .line 371
    :pswitch_33
    invoke-static {v3}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v3

    iput-object v3, v1, Lejf;->c:Leip;

    iget-object v3, v1, Lejf;->c:Leip;

    .line 372
    invoke-virtual {v3}, Leip;->e()Z

    move-result v3

    if-eqz v3, :cond_66

    .line 373
    new-instance v0, Lorg/xml/sax/SAXException;

    const-string v1, "Invalid <svg> element. width cannot be negative"

    invoke-direct {v0, v1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 374
    :cond_65
    invoke-static {v3}, Lele;->a(Ljava/lang/String;)Leip;

    move-result-object v3

    iput-object v3, v1, Lejf;->d:Leip;

    iget-object v3, v1, Lejf;->d:Leip;

    .line 375
    invoke-virtual {v3}, Leip;->e()Z

    move-result v3

    if-nez v3, :cond_67

    :cond_66
    :goto_21
    add-int/lit8 v9, v9, 0x1

    goto :goto_20

    .line 376
    :cond_67
    new-instance v0, Lorg/xml/sax/SAXException;

    const-string v1, "Invalid <svg> element. height cannot be negative"

    invoke-direct {v0, v1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    throw v0

    :cond_68
    iget-object v2, v0, Lele;->b:Lejj;

    if-nez v2, :cond_69

    iget-object v2, v0, Lele;->a:Leke;

    iput-object v1, v2, Leke;->a:Lejf;

    goto :goto_22

    .line 377
    :cond_69
    invoke-interface {v2, v1}, Lejj;->b(Lejn;)V

    .line 378
    :goto_22
    iput-object v1, v0, Lele;->b:Lejj;

    :cond_6a
    return-void

    nop

    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_30
        :pswitch_2f
        :pswitch_2e
        :pswitch_2d
        :pswitch_2c
        :pswitch_2b
        :pswitch_2a
        :pswitch_2f
        :pswitch_29
        :pswitch_24
        :pswitch_1f
        :pswitch_1e
        :pswitch_1d
        :pswitch_1c
        :pswitch_15
        :pswitch_14
        :pswitch_13
        :pswitch_12
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_2b
        :pswitch_6
        :pswitch_5
        :pswitch_1
        :pswitch_0
    .end packed-switch

    :pswitch_data_1
    .packed-switch 0x51
        :pswitch_4
        :pswitch_3
        :pswitch_2
    .end packed-switch

    :pswitch_data_2
    .packed-switch 0x51
        :pswitch_11
        :pswitch_10
        :pswitch_f
    .end packed-switch

    :pswitch_data_3
    .packed-switch 0x2c
        :pswitch_1b
        :pswitch_1a
        :pswitch_19
    .end packed-switch

    :pswitch_data_4
    .packed-switch 0x51
        :pswitch_18
        :pswitch_17
        :pswitch_16
    .end packed-switch

    :sswitch_data_0
    .sparse-switch
        0x41 -> :sswitch_9
        0x43 -> :sswitch_8
        0x48 -> :sswitch_7
        0x4c -> :sswitch_6
        0x4d -> :sswitch_5
        0x51 -> :sswitch_4
        0x53 -> :sswitch_3
        0x54 -> :sswitch_2
        0x56 -> :sswitch_1
        0x5a -> :sswitch_0
        0x61 -> :sswitch_9
        0x63 -> :sswitch_8
        0x68 -> :sswitch_7
        0x6c -> :sswitch_6
        0x6d -> :sswitch_5
        0x71 -> :sswitch_4
        0x73 -> :sswitch_3
        0x74 -> :sswitch_2
        0x76 -> :sswitch_1
        0x7a -> :sswitch_0
    .end sparse-switch

    :pswitch_data_5
    .packed-switch 0x54
        :pswitch_23
        :pswitch_22
        :pswitch_21
        :pswitch_20
    .end packed-switch

    :pswitch_data_6
    .packed-switch 0x54
        :pswitch_28
        :pswitch_27
        :pswitch_26
        :pswitch_25
    .end packed-switch

    :pswitch_data_7
    .packed-switch 0x51
        :pswitch_33
        :pswitch_32
        :pswitch_31
    .end packed-switch
.end method
