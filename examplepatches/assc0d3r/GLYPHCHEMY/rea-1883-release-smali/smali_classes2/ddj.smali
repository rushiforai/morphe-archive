.class public final Lddj;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ljava/lang/Object;

.field private static final b:Ljavax/xml/parsers/DocumentBuilderFactory;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Ljava/lang/Object;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lddj;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-static {}, Ljavax/xml/parsers/DocumentBuilderFactory;->newInstance()Ljavax/xml/parsers/DocumentBuilderFactory;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    const/4 v1, 0x1

    .line 13
    invoke-virtual {v0, v1}, Ljavax/xml/parsers/DocumentBuilderFactory;->setNamespaceAware(Z)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {v0, v1}, Ljavax/xml/parsers/DocumentBuilderFactory;->setIgnoringComments(Z)V

    .line 17
    .line 18
    .line 19
    const/4 v2, 0x0

    .line 20
    invoke-virtual {v0, v2}, Ljavax/xml/parsers/DocumentBuilderFactory;->setExpandEntityReferences(Z)V

    .line 21
    .line 22
    .line 23
    :try_start_0
    const-string v3, "http://apache.org/xml/features/disallow-doctype-decl"

    .line 24
    .line 25
    invoke-virtual {v0, v3, v1}, Ljavax/xml/parsers/DocumentBuilderFactory;->setFeature(Ljava/lang/String;Z)V

    .line 26
    .line 27
    .line 28
    const-string v1, "http://xml.org/sax/features/external-general-entities"

    .line 29
    .line 30
    invoke-virtual {v0, v1, v2}, Ljavax/xml/parsers/DocumentBuilderFactory;->setFeature(Ljava/lang/String;Z)V

    .line 31
    .line 32
    .line 33
    const-string v1, "http://xerces.apache.org/xerces2-j/features.html#disallow-doctype-decl"

    .line 34
    .line 35
    invoke-virtual {v0, v1, v2}, Ljavax/xml/parsers/DocumentBuilderFactory;->setFeature(Ljava/lang/String;Z)V

    .line 36
    .line 37
    .line 38
    const-string v1, "http://xml.org/sax/features/external-parameter-entities"

    .line 39
    .line 40
    invoke-virtual {v0, v1, v2}, Ljavax/xml/parsers/DocumentBuilderFactory;->setFeature(Ljava/lang/String;Z)V

    .line 41
    .line 42
    .line 43
    const-string v1, "http://xerces.apache.org/xerces2-j/features.html#external-parameter-entities"

    .line 44
    .line 45
    invoke-virtual {v0, v1, v2}, Ljavax/xml/parsers/DocumentBuilderFactory;->setFeature(Ljava/lang/String;Z)V

    .line 46
    .line 47
    .line 48
    const-string v1, "http://apache.org/xml/features/nonvalidating/load-external-dtd"

    .line 49
    .line 50
    invoke-virtual {v0, v1, v2}, Ljavax/xml/parsers/DocumentBuilderFactory;->setFeature(Ljava/lang/String;Z)V

    .line 51
    .line 52
    .line 53
    invoke-virtual {v0, v2}, Ljavax/xml/parsers/DocumentBuilderFactory;->setXIncludeAware(Z)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {v0, v2}, Ljavax/xml/parsers/DocumentBuilderFactory;->setExpandEntityReferences(Z)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 57
    .line 58
    .line 59
    :catchall_0
    sput-object v0, Lddj;->b:Ljavax/xml/parsers/DocumentBuilderFactory;

    .line 60
    .line 61
    return-void
.end method

.method public static a(Lorg/xml/sax/InputSource;)Lorg/w3c/dom/Document;
    .locals 3

    .line 1
    :try_start_0
    sget-object v0, Lddj;->b:Ljavax/xml/parsers/DocumentBuilderFactory;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljavax/xml/parsers/DocumentBuilderFactory;->newDocumentBuilder()Ljavax/xml/parsers/DocumentBuilder;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/4 v1, 0x0

    .line 8
    invoke-virtual {v0, v1}, Ljavax/xml/parsers/DocumentBuilder;->setErrorHandler(Lorg/xml/sax/ErrorHandler;)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0, p0}, Ljavax/xml/parsers/DocumentBuilder;->parse(Lorg/xml/sax/InputSource;)Lorg/w3c/dom/Document;

    .line 12
    .line 13
    .line 14
    move-result-object p0
    :try_end_0
    .catch Lorg/xml/sax/SAXException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljavax/xml/parsers/ParserConfigurationException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 15
    return-object p0

    .line 16
    :catch_0
    move-exception p0

    .line 17
    new-instance v0, Ldda;

    .line 18
    .line 19
    const-string v1, "Error reading the XML-file"

    .line 20
    .line 21
    const/16 v2, 0xcc

    .line 22
    .line 23
    invoke-direct {v0, v1, v2, p0}, Ldda;-><init>(Ljava/lang/String;ILjava/lang/Throwable;)V

    .line 24
    .line 25
    .line 26
    throw v0

    .line 27
    :catch_1
    move-exception p0

    .line 28
    new-instance v0, Ldda;

    .line 29
    .line 30
    const-string v1, "XML Parser not correctly configured"

    .line 31
    .line 32
    const/4 v2, 0x0

    .line 33
    invoke-direct {v0, v1, v2, p0}, Ldda;-><init>(Ljava/lang/String;ILjava/lang/Throwable;)V

    .line 34
    .line 35
    .line 36
    throw v0

    .line 37
    :catch_2
    move-exception p0

    .line 38
    new-instance v0, Ldda;

    .line 39
    .line 40
    const-string v1, "XML parsing failure"

    .line 41
    .line 42
    const/16 v2, 0xc9

    .line 43
    .line 44
    invoke-direct {v0, v1, v2, p0}, Ldda;-><init>(Ljava/lang/String;ILjava/lang/Throwable;)V

    .line 45
    .line 46
    .line 47
    throw v0
.end method

.method public static b(Lorg/w3c/dom/Node;Z[Ljava/lang/Object;)[Ljava/lang/Object;
    .locals 7

    .line 1
    invoke-interface {p0}, Lorg/w3c/dom/Node;->getChildNodes()Lorg/w3c/dom/NodeList;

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
    invoke-interface {p0}, Lorg/w3c/dom/NodeList;->getLength()I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    if-ge v1, v2, :cond_5

    .line 12
    .line 13
    invoke-interface {p0, v1}, Lorg/w3c/dom/NodeList;->item(I)Lorg/w3c/dom/Node;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    invoke-interface {v2}, Lorg/w3c/dom/Node;->getNodeType()S

    .line 18
    .line 19
    .line 20
    move-result v3

    .line 21
    const/4 v4, 0x7

    .line 22
    if-ne v3, v4, :cond_0

    .line 23
    .line 24
    move-object v3, v2

    .line 25
    check-cast v3, Lorg/w3c/dom/ProcessingInstruction;

    .line 26
    .line 27
    invoke-interface {v3}, Lorg/w3c/dom/ProcessingInstruction;->getTarget()Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object v5

    .line 31
    const-string v6, "xpacket"

    .line 32
    .line 33
    invoke-virtual {v6, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    move-result v5

    .line 37
    if-eqz v5, :cond_0

    .line 38
    .line 39
    const/4 v2, 0x2

    .line 40
    invoke-interface {v3}, Lorg/w3c/dom/ProcessingInstruction;->getData()Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v3

    .line 44
    aput-object v3, p2, v2

    .line 45
    .line 46
    goto :goto_1

    .line 47
    :cond_0
    invoke-interface {v2}, Lorg/w3c/dom/Node;->getNodeType()S

    .line 48
    .line 49
    .line 50
    move-result v3

    .line 51
    const/4 v5, 0x3

    .line 52
    if-eq v3, v5, :cond_4

    .line 53
    .line 54
    invoke-interface {v2}, Lorg/w3c/dom/Node;->getNodeType()S

    .line 55
    .line 56
    .line 57
    move-result v3

    .line 58
    if-eq v3, v4, :cond_4

    .line 59
    .line 60
    invoke-interface {v2}, Lorg/w3c/dom/Node;->getNamespaceURI()Ljava/lang/String;

    .line 61
    .line 62
    .line 63
    move-result-object v3

    .line 64
    invoke-interface {v2}, Lorg/w3c/dom/Node;->getLocalName()Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object v4

    .line 68
    const-string v5, "xmpmeta"

    .line 69
    .line 70
    invoke-virtual {v5, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 71
    .line 72
    .line 73
    move-result v5

    .line 74
    if-nez v5, :cond_1

    .line 75
    .line 76
    const-string v5, "xapmeta"

    .line 77
    .line 78
    invoke-virtual {v5, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 79
    .line 80
    .line 81
    move-result v5

    .line 82
    if-eqz v5, :cond_2

    .line 83
    .line 84
    :cond_1
    const-string v5, "adobe:ns:meta/"

    .line 85
    .line 86
    invoke-virtual {v5, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 87
    .line 88
    .line 89
    move-result v5

    .line 90
    if-eqz v5, :cond_2

    .line 91
    .line 92
    invoke-static {v2, v0, p2}, Lddj;->b(Lorg/w3c/dom/Node;Z[Ljava/lang/Object;)[Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    return-object p0

    .line 97
    :cond_2
    if-nez p1, :cond_3

    .line 98
    .line 99
    const-string v5, "RDF"

    .line 100
    .line 101
    invoke-virtual {v5, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 102
    .line 103
    .line 104
    move-result v4

    .line 105
    if-eqz v4, :cond_3

    .line 106
    .line 107
    const-string v4, "http://www.w3.org/1999/02/22-rdf-syntax-ns#"

    .line 108
    .line 109
    invoke-virtual {v4, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 110
    .line 111
    .line 112
    move-result v3

    .line 113
    if-eqz v3, :cond_3

    .line 114
    .line 115
    aput-object v2, p2, v0

    .line 116
    .line 117
    sget-object p0, Lddj;->a:Ljava/lang/Object;

    .line 118
    .line 119
    const/4 p1, 0x1

    .line 120
    aput-object p0, p2, p1

    .line 121
    .line 122
    return-object p2

    .line 123
    :cond_3
    invoke-static {v2, p1, p2}, Lddj;->b(Lorg/w3c/dom/Node;Z[Ljava/lang/Object;)[Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    move-result-object v2

    .line 127
    if-eqz v2, :cond_4

    .line 128
    .line 129
    return-object v2

    .line 130
    :cond_4
    :goto_1
    add-int/lit8 v1, v1, 0x1

    .line 131
    .line 132
    goto :goto_0

    .line 133
    :cond_5
    const/4 p0, 0x0

    .line 134
    return-object p0
.end method

.method public static c(Lqhe;Lddt;)Lorg/w3c/dom/Document;
    .locals 14

    .line 1
    :try_start_0
    new-instance v0, Lorg/xml/sax/InputSource;

    .line 2
    .line 3
    invoke-virtual {p0}, Lqhe;->c()Ljava/io/InputStream;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-direct {v0, v1}, Lorg/xml/sax/InputSource;-><init>(Ljava/io/InputStream;)V
    :try_end_0
    .catch Ljava/io/UnsupportedEncodingException; {:try_start_0 .. :try_end_0} :catch_1

    .line 8
    .line 9
    .line 10
    const/16 v1, 0x40

    .line 11
    .line 12
    const/4 v2, 0x1

    .line 13
    :try_start_1
    invoke-virtual {p1, v1}, Ldds;->g(I)Z

    .line 14
    .line 15
    .line 16
    move-result v1
    :try_end_1
    .catch Ldda; {:try_start_1 .. :try_end_1} :catch_0
    .catch Ljava/io/UnsupportedEncodingException; {:try_start_1 .. :try_end_1} :catch_1

    .line 17
    if-eqz v1, :cond_0

    .line 18
    .line 19
    :try_start_2
    sget-object v1, Lddj;->b:Ljavax/xml/parsers/DocumentBuilderFactory;

    .line 20
    .line 21
    const-string v3, "http://apache.org/xml/features/disallow-doctype-decl"

    .line 22
    .line 23
    invoke-virtual {v1, v3, v2}, Ljavax/xml/parsers/DocumentBuilderFactory;->setFeature(Ljava/lang/String;Z)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 24
    .line 25
    .line 26
    :catchall_0
    :cond_0
    :try_start_3
    invoke-static {v0}, Lddj;->a(Lorg/xml/sax/InputSource;)Lorg/w3c/dom/Document;

    .line 27
    .line 28
    .line 29
    move-result-object p0
    :try_end_3
    .catch Ldda; {:try_start_3 .. :try_end_3} :catch_0
    .catch Ljava/io/UnsupportedEncodingException; {:try_start_3 .. :try_end_3} :catch_1

    .line 30
    return-object p0

    .line 31
    :catch_0
    move-exception v0

    .line 32
    :try_start_4
    const-string v1, "DOCTYPE is disallowed"

    .line 33
    .line 34
    invoke-virtual {v0}, Ldda;->getCause()Ljava/lang/Throwable;

    .line 35
    .line 36
    .line 37
    move-result-object v3

    .line 38
    invoke-virtual {v3}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object v3

    .line 42
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 43
    .line 44
    .line 45
    move-result v1

    .line 46
    const/16 v3, 0xc9

    .line 47
    .line 48
    if-nez v1, :cond_d

    .line 49
    .line 50
    iget v1, v0, Ldda;->a:I

    .line 51
    .line 52
    if-eq v1, v3, :cond_1

    .line 53
    .line 54
    const/16 v3, 0xcc

    .line 55
    .line 56
    if-eq v1, v3, :cond_1

    .line 57
    .line 58
    throw v0

    .line 59
    :cond_1
    const/16 v0, 0x10

    .line 60
    .line 61
    invoke-virtual {p1, v0}, Ldds;->g(I)Z

    .line 62
    .line 63
    .line 64
    move-result v0

    .line 65
    const/16 v1, 0x8

    .line 66
    .line 67
    if-eqz v0, :cond_b

    .line 68
    .line 69
    const-string v0, "UTF-8"

    .line 70
    .line 71
    invoke-virtual {p0}, Lqhe;->d()Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    move-result-object v3

    .line 75
    invoke-virtual {v0, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 76
    .line 77
    .line 78
    move-result v0

    .line 79
    if-eqz v0, :cond_b

    .line 80
    .line 81
    new-array v0, v1, [B

    .line 82
    .line 83
    new-instance v3, Lqhe;

    .line 84
    .line 85
    iget v4, p0, Lqhe;->a:I

    .line 86
    .line 87
    shl-int/lit8 v4, v4, 0x2

    .line 88
    .line 89
    div-int/lit8 v4, v4, 0x3

    .line 90
    .line 91
    invoke-direct {v3, v4}, Lqhe;-><init>(I)V

    .line 92
    .line 93
    .line 94
    const/4 v4, 0x0

    .line 95
    move v5, v4

    .line 96
    move v6, v5

    .line 97
    move v7, v6

    .line 98
    move v8, v7

    .line 99
    :goto_0
    iget v9, p0, Lqhe;->a:I

    .line 100
    .line 101
    const/16 v10, 0xb

    .line 102
    .line 103
    if-ge v5, v9, :cond_9

    .line 104
    .line 105
    if-ge v5, v9, :cond_8

    .line 106
    .line 107
    iget-object v9, p0, Lqhe;->b:Ljava/lang/Object;

    .line 108
    .line 109
    check-cast v9, [B

    .line 110
    .line 111
    aget-byte v9, v9, v5

    .line 112
    .line 113
    and-int/lit16 v11, v9, 0xff

    .line 114
    .line 115
    const/16 v12, 0x80

    .line 116
    .line 117
    if-eq v6, v10, :cond_5

    .line 118
    .line 119
    const/16 v9, 0x7f

    .line 120
    .line 121
    if-ge v11, v9, :cond_2

    .line 122
    .line 123
    iget v9, v3, Lqhe;->a:I

    .line 124
    .line 125
    add-int/2addr v9, v2

    .line 126
    invoke-virtual {v3, v9}, Lqhe;->f(I)V

    .line 127
    .line 128
    .line 129
    iget-object v9, v3, Lqhe;->b:Ljava/lang/Object;

    .line 130
    .line 131
    iget v10, v3, Lqhe;->a:I

    .line 132
    .line 133
    add-int/lit8 v12, v10, 0x1

    .line 134
    .line 135
    iput v12, v3, Lqhe;->a:I

    .line 136
    .line 137
    check-cast v9, [B

    .line 138
    .line 139
    int-to-byte v11, v11

    .line 140
    aput-byte v11, v9, v10

    .line 141
    .line 142
    goto :goto_3

    .line 143
    :cond_2
    const/16 v9, 0xc0

    .line 144
    .line 145
    if-lt v11, v9, :cond_4

    .line 146
    .line 147
    add-int/lit8 v6, v8, 0x1

    .line 148
    .line 149
    const/4 v7, -0x1

    .line 150
    move v9, v11

    .line 151
    :goto_1
    if-ge v7, v1, :cond_3

    .line 152
    .line 153
    and-int/lit16 v13, v9, 0x80

    .line 154
    .line 155
    if-ne v13, v12, :cond_3

    .line 156
    .line 157
    add-int/lit8 v7, v7, 0x1

    .line 158
    .line 159
    shl-int/lit8 v9, v9, 0x1

    .line 160
    .line 161
    goto :goto_1

    .line 162
    :cond_3
    int-to-byte v9, v11

    .line 163
    aput-byte v9, v0, v8

    .line 164
    .line 165
    move v8, v6

    .line 166
    move v6, v10

    .line 167
    goto :goto_3

    .line 168
    :cond_4
    int-to-byte v9, v11

    .line 169
    invoke-static {v9}, Lfhf;->aH(B)[B

    .line 170
    .line 171
    .line 172
    move-result-object v9

    .line 173
    invoke-virtual {v3, v9}, Lqhe;->e([B)V

    .line 174
    .line 175
    .line 176
    goto :goto_3

    .line 177
    :cond_5
    if-lez v7, :cond_7

    .line 178
    .line 179
    and-int/lit16 v9, v9, 0xc0

    .line 180
    .line 181
    if-ne v9, v12, :cond_7

    .line 182
    .line 183
    add-int/lit8 v9, v8, 0x1

    .line 184
    .line 185
    int-to-byte v10, v11

    .line 186
    aput-byte v10, v0, v8

    .line 187
    .line 188
    add-int/lit8 v7, v7, -0x1

    .line 189
    .line 190
    if-nez v7, :cond_6

    .line 191
    .line 192
    invoke-virtual {v3, v0, v9}, Lqhe;->g([BI)V

    .line 193
    .line 194
    .line 195
    goto :goto_2

    .line 196
    :cond_6
    move v8, v9

    .line 197
    goto :goto_3

    .line 198
    :cond_7
    aget-byte v6, v0, v4

    .line 199
    .line 200
    invoke-static {v6}, Lfhf;->aH(B)[B

    .line 201
    .line 202
    .line 203
    move-result-object v6

    .line 204
    invoke-virtual {v3, v6}, Lqhe;->e([B)V

    .line 205
    .line 206
    .line 207
    sub-int/2addr v5, v8

    .line 208
    :goto_2
    move v6, v4

    .line 209
    move v8, v6

    .line 210
    :goto_3
    add-int/2addr v5, v2

    .line 211
    goto :goto_0

    .line 212
    :cond_8
    new-instance p0, Ljava/lang/IndexOutOfBoundsException;

    .line 213
    .line 214
    const-string p1, "The index exceeds the valid buffer area"

    .line 215
    .line 216
    invoke-direct {p0, p1}, Ljava/lang/IndexOutOfBoundsException;-><init>(Ljava/lang/String;)V

    .line 217
    .line 218
    .line 219
    throw p0

    .line 220
    :cond_9
    if-ne v6, v10, :cond_a

    .line 221
    .line 222
    :goto_4
    if-ge v4, v8, :cond_a

    .line 223
    .line 224
    aget-byte p0, v0, v4

    .line 225
    .line 226
    invoke-static {p0}, Lfhf;->aH(B)[B

    .line 227
    .line 228
    .line 229
    move-result-object p0

    .line 230
    invoke-virtual {v3, p0}, Lqhe;->e([B)V

    .line 231
    .line 232
    .line 233
    add-int/lit8 v4, v4, 0x1

    .line 234
    .line 235
    goto :goto_4

    .line 236
    :cond_a
    move-object p0, v3

    .line 237
    :cond_b
    invoke-virtual {p1, v1}, Ldds;->g(I)Z

    .line 238
    .line 239
    .line 240
    move-result p1

    .line 241
    if-eqz p1, :cond_c

    .line 242
    .line 243
    invoke-virtual {p0}, Lqhe;->d()Ljava/lang/String;

    .line 244
    .line 245
    .line 246
    move-result-object p1

    .line 247
    new-instance v0, Ldde;

    .line 248
    .line 249
    new-instance v1, Ljava/io/InputStreamReader;

    .line 250
    .line 251
    invoke-virtual {p0}, Lqhe;->c()Ljava/io/InputStream;

    .line 252
    .line 253
    .line 254
    move-result-object p0

    .line 255
    invoke-direct {v1, p0, p1}, Ljava/io/InputStreamReader;-><init>(Ljava/io/InputStream;Ljava/lang/String;)V

    .line 256
    .line 257
    .line 258
    invoke-direct {v0, v1}, Ldde;-><init>(Ljava/io/Reader;)V

    .line 259
    .line 260
    .line 261
    new-instance p0, Lorg/xml/sax/InputSource;

    .line 262
    .line 263
    invoke-direct {p0, v0}, Lorg/xml/sax/InputSource;-><init>(Ljava/io/Reader;)V

    .line 264
    .line 265
    .line 266
    invoke-static {p0}, Lddj;->a(Lorg/xml/sax/InputSource;)Lorg/w3c/dom/Document;

    .line 267
    .line 268
    .line 269
    move-result-object p0

    .line 270
    goto :goto_5

    .line 271
    :cond_c
    new-instance p1, Lorg/xml/sax/InputSource;

    .line 272
    .line 273
    invoke-virtual {p0}, Lqhe;->c()Ljava/io/InputStream;

    .line 274
    .line 275
    .line 276
    move-result-object p0

    .line 277
    invoke-direct {p1, p0}, Lorg/xml/sax/InputSource;-><init>(Ljava/io/InputStream;)V

    .line 278
    .line 279
    .line 280
    invoke-static {p1}, Lddj;->a(Lorg/xml/sax/InputSource;)Lorg/w3c/dom/Document;

    .line 281
    .line 282
    .line 283
    move-result-object p0

    .line 284
    :goto_5
    return-object p0

    .line 285
    :cond_d
    new-instance p0, Ldda;

    .line 286
    .line 287
    invoke-virtual {v0}, Ldda;->getCause()Ljava/lang/Throwable;

    .line 288
    .line 289
    .line 290
    move-result-object p1

    .line 291
    invoke-virtual {p1}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 292
    .line 293
    .line 294
    move-result-object p1

    .line 295
    invoke-direct {p0, p1, v3}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 296
    .line 297
    .line 298
    throw p0
    :try_end_4
    .catch Ljava/io/UnsupportedEncodingException; {:try_start_4 .. :try_end_4} :catch_1

    .line 299
    :catch_1
    move-exception p0

    .line 300
    new-instance p1, Ldda;

    .line 301
    .line 302
    const-string v0, "Unsupported Encoding"

    .line 303
    .line 304
    const/16 v1, 0x9

    .line 305
    .line 306
    invoke-direct {p1, v0, v1, p0}, Ldda;-><init>(Ljava/lang/String;ILjava/lang/Throwable;)V

    .line 307
    .line 308
    .line 309
    throw p1
.end method
