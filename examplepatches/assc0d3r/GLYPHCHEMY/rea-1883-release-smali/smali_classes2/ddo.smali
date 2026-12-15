.class public final Lddo;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field static final a:Ljava/util/Set;

.field public static final synthetic b:I


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Ljava/util/HashSet;

    .line 2
    .line 3
    const-string v1, "rdf:bagID"

    .line 4
    .line 5
    const-string v2, "rdf:nodeID"

    .line 6
    .line 7
    const-string v3, "xml:lang"

    .line 8
    .line 9
    const-string v4, "rdf:resource"

    .line 10
    .line 11
    const-string v5, "rdf:ID"

    .line 12
    .line 13
    filled-new-array {v3, v4, v5, v1, v2}, [Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    invoke-static {v1}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-direct {v0, v1}, Ljava/util/HashSet;-><init>(Ljava/util/Collection;)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Lddo;->a:Ljava/util/Set;

    .line 25
    .line 26
    return-void
.end method

.method public static final a(Lddl;Ljava/util/Set;ILddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)V
    .locals 11

    .line 1
    invoke-virtual {p0}, Lddl;->g()Lddu;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/high16 v1, -0x80000000

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Ldds;->g(I)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    iget-object v0, p0, Lddl;->b:Ljava/lang/String;

    .line 14
    .line 15
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    add-int/lit8 v1, v1, -0x1

    .line 20
    .line 21
    const/4 v2, 0x0

    .line 22
    invoke-virtual {v0, v2, v1}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    iget-object v1, p0, Lddl;->a:Ljava/lang/String;

    .line 27
    .line 28
    move-object v2, p1

    .line 29
    move v3, p2

    .line 30
    move-object v4, p3

    .line 31
    move-object v5, p4

    .line 32
    move-object/from16 v6, p5

    .line 33
    .line 34
    move-object/from16 v7, p6

    .line 35
    .line 36
    move/from16 v8, p7

    .line 37
    .line 38
    move/from16 v9, p8

    .line 39
    .line 40
    invoke-static/range {v0 .. v9}, Lddo;->l(Ljava/lang/String;Ljava/lang/String;Ljava/util/Set;ILddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)V

    .line 41
    .line 42
    .line 43
    goto :goto_1

    .line 44
    :cond_0
    invoke-virtual {p0}, Lddl;->g()Lddu;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    const/16 v1, 0x100

    .line 49
    .line 50
    invoke-virtual {v0, v1}, Ldds;->g(I)Z

    .line 51
    .line 52
    .line 53
    move-result v0

    .line 54
    if-eqz v0, :cond_1

    .line 55
    .line 56
    invoke-virtual {p0}, Lddl;->h()Ljava/util/Iterator;

    .line 57
    .line 58
    .line 59
    move-result-object v10

    .line 60
    :goto_0
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 61
    .line 62
    .line 63
    move-result v0

    .line 64
    if-eqz v0, :cond_1

    .line 65
    .line 66
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    check-cast v0, Lddl;

    .line 71
    .line 72
    iget-object v0, v0, Lddl;->a:Ljava/lang/String;

    .line 73
    .line 74
    const/4 v1, 0x0

    .line 75
    move-object v2, p1

    .line 76
    move v3, p2

    .line 77
    move-object v4, p3

    .line 78
    move-object v5, p4

    .line 79
    move-object/from16 v6, p5

    .line 80
    .line 81
    move-object/from16 v7, p6

    .line 82
    .line 83
    move/from16 v8, p7

    .line 84
    .line 85
    move/from16 v9, p8

    .line 86
    .line 87
    invoke-static/range {v0 .. v9}, Lddo;->l(Ljava/lang/String;Ljava/lang/String;Ljava/util/Set;ILddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)V

    .line 88
    .line 89
    .line 90
    goto :goto_0

    .line 91
    :cond_1
    :goto_1
    invoke-virtual {p0}, Lddl;->h()Ljava/util/Iterator;

    .line 92
    .line 93
    .line 94
    move-result-object v9

    .line 95
    :goto_2
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 96
    .line 97
    .line 98
    move-result v0

    .line 99
    if-eqz v0, :cond_2

    .line 100
    .line 101
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    move-result-object v0

    .line 105
    check-cast v0, Lddl;

    .line 106
    .line 107
    move-object v1, p1

    .line 108
    move v2, p2

    .line 109
    move-object v3, p3

    .line 110
    move-object v4, p4

    .line 111
    move-object/from16 v5, p5

    .line 112
    .line 113
    move-object/from16 v6, p6

    .line 114
    .line 115
    move/from16 v7, p7

    .line 116
    .line 117
    move/from16 v8, p8

    .line 118
    .line 119
    invoke-static/range {v0 .. v8}, Lddo;->a(Lddl;Ljava/util/Set;ILddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)V

    .line 120
    .line 121
    .line 122
    goto :goto_2

    .line 123
    :cond_2
    invoke-virtual {p0}, Lddl;->i()Ljava/util/Iterator;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    :goto_3
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 128
    .line 129
    .line 130
    move-result v0

    .line 131
    if-eqz v0, :cond_3

    .line 132
    .line 133
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 134
    .line 135
    .line 136
    move-result-object v0

    .line 137
    move-object v10, v0

    .line 138
    check-cast v10, Lddl;

    .line 139
    .line 140
    iget-object v0, v10, Lddl;->a:Ljava/lang/String;

    .line 141
    .line 142
    const/4 v1, 0x0

    .line 143
    move-object v2, p1

    .line 144
    move v3, p2

    .line 145
    move-object v4, p3

    .line 146
    move-object v5, p4

    .line 147
    move-object/from16 v6, p5

    .line 148
    .line 149
    move-object/from16 v7, p6

    .line 150
    .line 151
    move/from16 v8, p7

    .line 152
    .line 153
    move/from16 v9, p8

    .line 154
    .line 155
    invoke-static/range {v0 .. v9}, Lddo;->l(Ljava/lang/String;Ljava/lang/String;Ljava/util/Set;ILddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)V

    .line 156
    .line 157
    .line 158
    move-object v1, v2

    .line 159
    move v2, v3

    .line 160
    move-object v3, v4

    .line 161
    move-object v4, v5

    .line 162
    move-object v5, v6

    .line 163
    move-object v6, v7

    .line 164
    move v7, v8

    .line 165
    move v8, v9

    .line 166
    move-object v0, v10

    .line 167
    invoke-static/range {v0 .. v8}, Lddo;->a(Lddl;Ljava/util/Set;ILddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)V

    .line 168
    .line 169
    .line 170
    goto :goto_3

    .line 171
    :cond_3
    return-void
.end method

.method public static final b(Lddl;ZZILddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)V
    .locals 18

    move-object/from16 v0, p0

    move/from16 v1, p3

    move-object/from16 v6, p6

    move-object/from16 v7, p7

    .line 1
    iget-object v2, v0, Lddl;->a:Ljava/lang/String;

    if-eqz p2, :cond_0

    const-string v2, "rdf:value"

    goto :goto_0

    .line 2
    :cond_0
    const-string v3, "[]"

    invoke-virtual {v3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_1

    const-string v2, "rdf:li"

    :cond_1
    :goto_0
    move-object v12, v2

    .line 3
    invoke-static {v1, v6, v7}, Lddo;->i(ILjava/io/OutputStreamWriter;Lddv;)V

    const/16 v2, 0x3c

    .line 4
    invoke-virtual {v6, v2}, Ljava/io/OutputStreamWriter;->write(I)V

    .line 5
    invoke-virtual {v6, v12}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 6
    invoke-virtual {v0}, Lddl;->i()Ljava/util/Iterator;

    move-result-object v2

    const/4 v3, 0x0

    const/4 v4, 0x0

    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v5

    const/16 v8, 0x22

    const-string v9, "=\""

    const/16 v10, 0x20

    const/4 v14, 0x1

    if-eqz v5, :cond_4

    .line 7
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Lddl;

    sget-object v11, Lddo;->a:Ljava/util/Set;

    iget-object v15, v5, Lddl;->a:Ljava/lang/String;

    .line 8
    invoke-interface {v11, v15}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    move-result v11

    if-nez v11, :cond_2

    move v3, v14

    goto :goto_2

    :cond_2
    iget-object v4, v5, Lddl;->a:Ljava/lang/String;

    const-string v11, "rdf:resource"

    invoke-virtual {v11, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v4

    if-nez p2, :cond_3

    .line 9
    invoke-virtual {v6, v10}, Ljava/io/OutputStreamWriter;->write(I)V

    iget-object v10, v5, Lddl;->a:Ljava/lang/String;

    .line 10
    invoke-virtual {v6, v10}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 11
    invoke-virtual {v6, v9}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    iget-object v5, v5, Lddl;->b:Ljava/lang/String;

    .line 12
    invoke-static {v5, v14, v6}, Lddo;->m(Ljava/lang/String;ZLjava/io/OutputStreamWriter;)V

    .line 13
    invoke-virtual {v6, v8}, Ljava/io/OutputStreamWriter;->write(I)V

    :cond_3
    :goto_2
    goto :goto_1

    :cond_4
    const-string v11, "</rdf:Description>"

    const-string v2, "<rdf:Description"

    const-string v5, " rdf:parseType=\"Resource\">"

    const/16 v15, 0xca

    const/16 v13, 0x3e

    const-string v8, ">"

    if-eqz v3, :cond_9

    if-nez p2, :cond_9

    if-nez v4, :cond_8

    if-eqz p1, :cond_5

    add-int/lit8 v1, v1, 0x1

    .line 14
    invoke-virtual {v6, v8}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 15
    invoke-static/range {p6 .. p7}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 16
    invoke-static {v1, v6, v7}, Lddo;->i(ILjava/io/OutputStreamWriter;Lddv;)V

    .line 17
    invoke-virtual {v6, v2}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 18
    invoke-virtual {v6, v8}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    move v10, v1

    move v1, v14

    goto :goto_3

    .line 19
    :cond_5
    invoke-virtual {v6, v5}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    move v10, v1

    const/4 v1, 0x0

    .line 20
    :goto_3
    invoke-static/range {p6 .. p7}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    add-int/lit8 v3, v10, 0x1

    const/4 v2, 0x1

    move-object/from16 v4, p4

    move-object/from16 v5, p5

    move/from16 v8, p8

    move/from16 v9, p9

    .line 21
    invoke-static/range {v0 .. v9}, Lddo;->b(Lddl;ZZILddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)V

    .line 22
    invoke-virtual {v0}, Lddl;->i()Ljava/util/Iterator;

    move-result-object v15

    :goto_4
    invoke-interface {v15}, Ljava/util/Iterator;->hasNext()Z

    move-result v0

    if-eqz v0, :cond_7

    .line 23
    invoke-interface {v15}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Lddl;

    sget-object v2, Lddo;->a:Ljava/util/Set;

    iget-object v4, v0, Lddl;->a:Ljava/lang/String;

    .line 24
    invoke-interface {v2, v4}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :cond_6

    const/4 v2, 0x0

    move-object/from16 v4, p4

    move-object/from16 v5, p5

    move-object/from16 v6, p6

    move-object/from16 v7, p7

    move/from16 v8, p8

    move/from16 v9, p9

    .line 25
    invoke-static/range {v0 .. v9}, Lddo;->b(Lddl;ZZILddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)V

    :cond_6
    goto :goto_4

    :cond_7
    move-object/from16 v6, p6

    move-object/from16 v7, p7

    if-eqz v1, :cond_14

    .line 26
    invoke-static {v10, v6, v7}, Lddo;->i(ILjava/io/OutputStreamWriter;Lddv;)V

    .line 27
    invoke-virtual {v6, v11}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 28
    invoke-static/range {p6 .. p7}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    goto/16 :goto_a

    .line 29
    :cond_8
    new-instance v0, Ldda;

    const-string v1, "Can\'t mix rdf:resource and general qualifiers"

    .line 30
    invoke-direct {v0, v1, v15}, Ldda;-><init>(Ljava/lang/String;I)V

    throw v0

    .line 31
    :cond_9
    invoke-virtual {v0}, Lddl;->g()Lddu;

    move-result-object v3

    invoke-virtual {v3}, Lddu;->c()Z

    move-result v3

    const-string v15, "/>"

    if-nez v3, :cond_c

    .line 32
    invoke-virtual {v0}, Lddl;->g()Lddu;

    move-result-object v2

    const/4 v3, 0x2

    invoke-virtual {v2, v3}, Ldds;->g(I)Z

    move-result v2

    if-eqz v2, :cond_a

    const-string v2, " rdf:resource=\""

    .line 33
    invoke-virtual {v6, v2}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    iget-object v0, v0, Lddl;->b:Ljava/lang/String;

    .line 34
    invoke-static {v0, v14, v6}, Lddo;->m(Ljava/lang/String;ZLjava/io/OutputStreamWriter;)V

    const-string v0, "\"/>"

    .line 35
    invoke-virtual {v6, v0}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 36
    invoke-static/range {p6 .. p7}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    goto :goto_5

    :cond_a
    iget-object v2, v0, Lddl;->b:Ljava/lang/String;

    if-eqz v2, :cond_b

    const-string v3, ""

    invoke-virtual {v3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :cond_b

    .line 37
    invoke-virtual {v6, v13}, Ljava/io/OutputStreamWriter;->write(I)V

    iget-object v0, v0, Lddl;->b:Ljava/lang/String;

    const/4 v2, 0x0

    .line 38
    invoke-static {v0, v2, v6}, Lddo;->m(Ljava/lang/String;ZLjava/io/OutputStreamWriter;)V

    const/16 v16, 0x0

    goto/16 :goto_e

    .line 39
    :cond_b
    invoke-virtual {v6, v15}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 40
    invoke-static/range {p6 .. p7}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    :goto_5
    move/from16 v16, v14

    const/4 v14, 0x0

    goto/16 :goto_e

    .line 41
    :cond_c
    invoke-virtual {v0}, Lddl;->g()Lddu;

    move-result-object v3

    const/16 v10, 0x200

    invoke-virtual {v3, v10}, Ldds;->g(I)Z

    move-result v3

    if-eqz v3, :cond_f

    add-int/lit8 v15, v1, 0x1

    .line 42
    invoke-virtual {v6, v13}, Ljava/io/OutputStreamWriter;->write(I)V

    .line 43
    invoke-static/range {p6 .. p7}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 44
    invoke-static {v0, v14, v15, v6, v7}, Lddo;->n(Lddl;ZILjava/io/OutputStreamWriter;Lddv;)V

    .line 45
    invoke-virtual {v0}, Lddl;->g()Lddu;

    move-result-object v2

    const/16 v3, 0x1000

    invoke-virtual {v2, v3}, Ldds;->g(I)Z

    move-result v2

    if-eqz v2, :cond_d

    .line 46
    invoke-static {v0}, Lfhf;->aD(Lddl;)V

    .line 47
    :cond_d
    invoke-virtual {v0}, Lddl;->h()Ljava/util/Iterator;

    move-result-object v17

    :goto_6
    invoke-interface/range {v17 .. v17}, Ljava/util/Iterator;->hasNext()Z

    move-result v2

    if-eqz v2, :cond_e

    .line 48
    invoke-interface/range {v17 .. v17}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lddl;

    add-int/lit8 v5, v1, 0x2

    const/4 v4, 0x0

    move/from16 v3, p1

    move/from16 v10, p8

    move/from16 v11, p9

    move-object v8, v6

    move-object v9, v7

    move-object/from16 v6, p4

    move-object/from16 v7, p5

    .line 49
    invoke-static/range {v2 .. v11}, Lddo;->b(Lddl;ZZILddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)V

    move-object v6, v8

    move-object v7, v9

    goto :goto_6

    :cond_e
    const/4 v3, 0x0

    .line 50
    invoke-static {v0, v3, v15, v6, v7}, Lddo;->n(Lddl;ZILjava/io/OutputStreamWriter;Lddv;)V

    goto/16 :goto_b

    :cond_f
    const/4 v3, 0x0

    if-nez v4, :cond_15

    .line 51
    invoke-virtual {v0}, Lddl;->s()Z

    move-result v4

    if-nez v4, :cond_11

    if-eqz p1, :cond_10

    add-int/lit8 v0, v1, 0x1

    .line 52
    invoke-virtual {v6, v8}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 53
    invoke-static/range {p6 .. p7}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 54
    invoke-static {v0, v6, v7}, Lddo;->i(ILjava/io/OutputStreamWriter;Lddv;)V

    const-string v0, "<rdf:Description/>"

    .line 55
    invoke-virtual {v6, v0}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    move v3, v14

    goto :goto_7

    .line 56
    :cond_10
    const-string v0, " rdf:parseType=\"Resource\"/>"

    .line 57
    invoke-virtual {v6, v0}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 58
    :goto_7
    invoke-static/range {p6 .. p7}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    goto/16 :goto_d

    :cond_11
    if-eqz p1, :cond_12

    add-int/lit8 v1, v1, 0x1

    .line 59
    invoke-virtual {v6, v8}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 60
    invoke-static/range {p6 .. p7}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 61
    invoke-static {v1, v6, v7}, Lddo;->i(ILjava/io/OutputStreamWriter;Lddv;)V

    .line 62
    invoke-virtual {v6, v2}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 63
    invoke-virtual {v6, v8}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    move v10, v1

    move v1, v14

    goto :goto_8

    .line 64
    :cond_12
    invoke-virtual {v6, v5}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    move v10, v1

    move v1, v3

    .line 65
    :goto_8
    invoke-static/range {p6 .. p7}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 66
    invoke-virtual {v0}, Lddl;->h()Ljava/util/Iterator;

    move-result-object v15

    :goto_9
    invoke-interface {v15}, Ljava/util/Iterator;->hasNext()Z

    move-result v0

    if-eqz v0, :cond_13

    .line 67
    invoke-interface {v15}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Lddl;

    add-int/lit8 v3, v10, 0x1

    const/4 v2, 0x0

    move-object/from16 v4, p4

    move-object/from16 v5, p5

    move/from16 v8, p8

    move/from16 v9, p9

    .line 68
    invoke-static/range {v0 .. v9}, Lddo;->b(Lddl;ZZILddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)V

    goto :goto_9

    :cond_13
    if-eqz v1, :cond_14

    .line 69
    invoke-static {v10, v6, v7}, Lddo;->i(ILjava/io/OutputStreamWriter;Lddv;)V

    .line 70
    invoke-virtual {v6, v11}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 71
    invoke-static/range {p6 .. p7}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    :goto_a
    add-int/lit8 v0, v10, -0x1

    move v1, v0

    goto :goto_b

    :cond_14
    move v1, v10

    :goto_b
    move/from16 v16, v14

    goto :goto_e

    .line 72
    :cond_15
    invoke-virtual {v0}, Lddl;->h()Ljava/util/Iterator;

    move-result-object v0

    :goto_c
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    move-result v2

    if-eqz v2, :cond_17

    .line 73
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lddl;

    .line 74
    invoke-static {v2}, Lddo;->k(Lddl;)Z

    move-result v4

    if-eqz v4, :cond_16

    add-int/lit8 v4, v1, 0x1

    .line 75
    invoke-static/range {p6 .. p7}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 76
    invoke-static {v4, v6, v7}, Lddo;->i(ILjava/io/OutputStreamWriter;Lddv;)V

    const/16 v4, 0x20

    .line 77
    invoke-virtual {v6, v4}, Ljava/io/OutputStreamWriter;->write(I)V

    iget-object v5, v2, Lddl;->a:Ljava/lang/String;

    .line 78
    invoke-virtual {v6, v5}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 79
    invoke-virtual {v6, v9}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    iget-object v2, v2, Lddl;->b:Ljava/lang/String;

    .line 80
    invoke-static {v2, v14, v6}, Lddo;->m(Ljava/lang/String;ZLjava/io/OutputStreamWriter;)V

    const/16 v2, 0x22

    .line 81
    invoke-virtual {v6, v2}, Ljava/io/OutputStreamWriter;->write(I)V

    goto :goto_c

    .line 82
    :cond_16
    new-instance v0, Ldda;

    const-string v1, "Can\'t mix rdf:resource and complex fields"

    const/16 v2, 0xca

    .line 83
    invoke-direct {v0, v1, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    throw v0

    .line 84
    :cond_17
    invoke-virtual {v6, v15}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 85
    invoke-static/range {p6 .. p7}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    :goto_d
    move/from16 v16, v14

    move v14, v3

    :goto_e
    if-eqz v14, :cond_19

    if-eqz v16, :cond_18

    .line 86
    invoke-static {v1, v6, v7}, Lddo;->i(ILjava/io/OutputStreamWriter;Lddv;)V

    :cond_18
    const-string v0, "</"

    .line 87
    invoke-virtual {v6, v0}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 88
    invoke-virtual {v6, v12}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 89
    invoke-virtual {v6, v13}, Ljava/io/OutputStreamWriter;->write(I)V

    .line 90
    invoke-static/range {p6 .. p7}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    :cond_19
    return-void
.end method

.method public static final c(Lddl;ILddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)V
    .locals 17

    .line 1
    move/from16 v0, p1

    .line 2
    .line 3
    move-object/from16 v5, p4

    .line 4
    .line 5
    move-object/from16 v6, p5

    .line 6
    .line 7
    invoke-virtual/range {p0 .. p0}, Lddl;->h()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object v11

    .line 11
    :goto_0
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-eqz v1, :cond_12

    .line 16
    .line 17
    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lddl;

    .line 22
    .line 23
    invoke-static {v1}, Lddo;->k(Lddl;)Z

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    if-nez v2, :cond_11

    .line 28
    .line 29
    iget-object v2, v1, Lddl;->a:Ljava/lang/String;

    .line 30
    .line 31
    const-string v3, "[]"

    .line 32
    .line 33
    invoke-virtual {v3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    move-result v3

    .line 37
    const/4 v12, 0x1

    .line 38
    if-ne v12, v3, :cond_0

    .line 39
    .line 40
    const-string v2, "rdf:li"

    .line 41
    .line 42
    :cond_0
    move-object v13, v2

    .line 43
    invoke-static {v0, v5, v6}, Lddo;->i(ILjava/io/OutputStreamWriter;Lddv;)V

    .line 44
    .line 45
    .line 46
    const/16 v2, 0x3c

    .line 47
    .line 48
    invoke-virtual {v5, v2}, Ljava/io/OutputStreamWriter;->write(I)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {v5, v13}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {v1}, Lddl;->i()Ljava/util/Iterator;

    .line 55
    .line 56
    .line 57
    move-result-object v2

    .line 58
    const/4 v9, 0x0

    .line 59
    move v3, v9

    .line 60
    move v4, v3

    .line 61
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 62
    .line 63
    .line 64
    move-result v7

    .line 65
    if-eqz v7, :cond_2

    .line 66
    .line 67
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object v7

    .line 71
    check-cast v7, Lddl;

    .line 72
    .line 73
    sget-object v8, Lddo;->a:Ljava/util/Set;

    .line 74
    .line 75
    iget-object v10, v7, Lddl;->a:Ljava/lang/String;

    .line 76
    .line 77
    invoke-interface {v8, v10}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 78
    .line 79
    .line 80
    move-result v8

    .line 81
    if-nez v8, :cond_1

    .line 82
    .line 83
    move v3, v12

    .line 84
    goto :goto_2

    .line 85
    :cond_1
    iget-object v4, v7, Lddl;->a:Ljava/lang/String;

    .line 86
    .line 87
    const-string v8, "rdf:resource"

    .line 88
    .line 89
    invoke-virtual {v8, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 90
    .line 91
    .line 92
    move-result v4

    .line 93
    const/16 v8, 0x20

    .line 94
    .line 95
    invoke-virtual {v5, v8}, Ljava/io/OutputStreamWriter;->write(I)V

    .line 96
    .line 97
    .line 98
    iget-object v8, v7, Lddl;->a:Ljava/lang/String;

    .line 99
    .line 100
    invoke-virtual {v5, v8}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    const-string v8, "=\""

    .line 104
    .line 105
    invoke-virtual {v5, v8}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    iget-object v7, v7, Lddl;->b:Ljava/lang/String;

    .line 109
    .line 110
    invoke-static {v7, v12, v5}, Lddo;->m(Ljava/lang/String;ZLjava/io/OutputStreamWriter;)V

    .line 111
    .line 112
    .line 113
    const/16 v7, 0x22

    .line 114
    .line 115
    invoke-virtual {v5, v7}, Ljava/io/OutputStreamWriter;->write(I)V

    .line 116
    .line 117
    .line 118
    :goto_2
    goto :goto_1

    .line 119
    :cond_2
    const-string v10, " rdf:parseType=\"Resource\">"

    .line 120
    .line 121
    const/16 v14, 0x3e

    .line 122
    .line 123
    if-eqz v3, :cond_4

    .line 124
    .line 125
    add-int/lit8 v4, v0, 0x1

    .line 126
    .line 127
    invoke-virtual {v5, v10}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 128
    .line 129
    .line 130
    invoke-static/range {p4 .. p5}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 131
    .line 132
    .line 133
    const/4 v2, 0x0

    .line 134
    const/4 v3, 0x1

    .line 135
    move/from16 v9, p6

    .line 136
    .line 137
    move/from16 v10, p7

    .line 138
    .line 139
    move-object v7, v5

    .line 140
    move-object v8, v6

    .line 141
    move-object/from16 v5, p2

    .line 142
    .line 143
    move-object/from16 v6, p3

    .line 144
    .line 145
    invoke-static/range {v1 .. v10}, Lddo;->b(Lddl;ZZILddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)V

    .line 146
    .line 147
    .line 148
    invoke-virtual {v1}, Lddl;->i()Ljava/util/Iterator;

    .line 149
    .line 150
    .line 151
    move-result-object v15

    .line 152
    :goto_3
    invoke-interface {v15}, Ljava/util/Iterator;->hasNext()Z

    .line 153
    .line 154
    .line 155
    move-result v1

    .line 156
    if-eqz v1, :cond_3

    .line 157
    .line 158
    invoke-interface {v15}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 159
    .line 160
    .line 161
    move-result-object v1

    .line 162
    check-cast v1, Lddl;

    .line 163
    .line 164
    const/4 v2, 0x0

    .line 165
    const/4 v3, 0x0

    .line 166
    move-object/from16 v5, p2

    .line 167
    .line 168
    move-object/from16 v6, p3

    .line 169
    .line 170
    move-object/from16 v7, p4

    .line 171
    .line 172
    move-object/from16 v8, p5

    .line 173
    .line 174
    move/from16 v9, p6

    .line 175
    .line 176
    move/from16 v10, p7

    .line 177
    .line 178
    invoke-static/range {v1 .. v10}, Lddo;->b(Lddl;ZZILddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)V

    .line 179
    .line 180
    .line 181
    goto :goto_3

    .line 182
    :cond_3
    move-object/from16 v5, p4

    .line 183
    .line 184
    move-object/from16 v6, p5

    .line 185
    .line 186
    goto/16 :goto_5

    .line 187
    .line 188
    :cond_4
    invoke-virtual {v1}, Lddl;->g()Lddu;

    .line 189
    .line 190
    .line 191
    move-result-object v2

    .line 192
    invoke-virtual {v2}, Lddu;->c()Z

    .line 193
    .line 194
    .line 195
    move-result v2

    .line 196
    const-string v15, "/>"

    .line 197
    .line 198
    if-nez v2, :cond_7

    .line 199
    .line 200
    sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 201
    .line 202
    sget-object v3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 203
    .line 204
    invoke-virtual {v1}, Lddl;->g()Lddu;

    .line 205
    .line 206
    .line 207
    move-result-object v4

    .line 208
    const/4 v7, 0x2

    .line 209
    invoke-virtual {v4, v7}, Ldds;->g(I)Z

    .line 210
    .line 211
    .line 212
    move-result v4

    .line 213
    if-eqz v4, :cond_5

    .line 214
    .line 215
    const-string v2, " rdf:resource=\""

    .line 216
    .line 217
    invoke-virtual {v5, v2}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 218
    .line 219
    .line 220
    iget-object v1, v1, Lddl;->b:Ljava/lang/String;

    .line 221
    .line 222
    invoke-static {v1, v12, v5}, Lddo;->m(Ljava/lang/String;ZLjava/io/OutputStreamWriter;)V

    .line 223
    .line 224
    .line 225
    const-string v1, "\"/>"

    .line 226
    .line 227
    invoke-virtual {v5, v1}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 228
    .line 229
    .line 230
    invoke-static/range {p4 .. p5}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 231
    .line 232
    .line 233
    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 234
    .line 235
    goto :goto_4

    .line 236
    :cond_5
    iget-object v4, v1, Lddl;->b:Ljava/lang/String;

    .line 237
    .line 238
    if-eqz v4, :cond_6

    .line 239
    .line 240
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    .line 241
    .line 242
    .line 243
    move-result v4

    .line 244
    if-eqz v4, :cond_6

    .line 245
    .line 246
    invoke-virtual {v5, v14}, Ljava/io/OutputStreamWriter;->write(I)V

    .line 247
    .line 248
    .line 249
    iget-object v1, v1, Lddl;->b:Ljava/lang/String;

    .line 250
    .line 251
    invoke-static {v1, v9, v5}, Lddo;->m(Ljava/lang/String;ZLjava/io/OutputStreamWriter;)V

    .line 252
    .line 253
    .line 254
    sget-object v3, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 255
    .line 256
    goto :goto_4

    .line 257
    :cond_6
    invoke-virtual {v5, v15}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 258
    .line 259
    .line 260
    invoke-static/range {p4 .. p5}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 261
    .line 262
    .line 263
    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 264
    .line 265
    :goto_4
    new-array v1, v7, [Ljava/lang/Object;

    .line 266
    .line 267
    aput-object v2, v1, v9

    .line 268
    .line 269
    aput-object v3, v1, v12

    .line 270
    .line 271
    aget-object v2, v1, v9

    .line 272
    .line 273
    check-cast v2, Ljava/lang/Boolean;

    .line 274
    .line 275
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 276
    .line 277
    .line 278
    move-result v2

    .line 279
    aget-object v1, v1, v12

    .line 280
    .line 281
    check-cast v1, Ljava/lang/Boolean;

    .line 282
    .line 283
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 284
    .line 285
    .line 286
    move-result v12

    .line 287
    move v1, v12

    .line 288
    move v12, v2

    .line 289
    goto/16 :goto_9

    .line 290
    .line 291
    :cond_7
    invoke-virtual {v1}, Lddl;->g()Lddu;

    .line 292
    .line 293
    .line 294
    move-result-object v2

    .line 295
    const/16 v3, 0x200

    .line 296
    .line 297
    invoke-virtual {v2, v3}, Ldds;->g(I)Z

    .line 298
    .line 299
    .line 300
    move-result v2

    .line 301
    if-eqz v2, :cond_9

    .line 302
    .line 303
    add-int/lit8 v2, v0, 0x2

    .line 304
    .line 305
    add-int/lit8 v10, v0, 0x1

    .line 306
    .line 307
    invoke-virtual {v5, v14}, Ljava/io/OutputStreamWriter;->write(I)V

    .line 308
    .line 309
    .line 310
    invoke-static/range {p4 .. p5}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 311
    .line 312
    .line 313
    invoke-static {v1, v12, v10, v5, v6}, Lddo;->n(Lddl;ZILjava/io/OutputStreamWriter;Lddv;)V

    .line 314
    .line 315
    .line 316
    invoke-virtual {v1}, Lddl;->g()Lddu;

    .line 317
    .line 318
    .line 319
    move-result-object v3

    .line 320
    const/16 v4, 0x1000

    .line 321
    .line 322
    invoke-virtual {v3, v4}, Ldds;->g(I)Z

    .line 323
    .line 324
    .line 325
    move-result v3

    .line 326
    if-eqz v3, :cond_8

    .line 327
    .line 328
    invoke-static {v1}, Lfhf;->aD(Lddl;)V

    .line 329
    .line 330
    .line 331
    :cond_8
    move-object/from16 v3, p2

    .line 332
    .line 333
    move-object/from16 v4, p3

    .line 334
    .line 335
    move/from16 v7, p6

    .line 336
    .line 337
    move/from16 v8, p7

    .line 338
    .line 339
    invoke-static/range {v1 .. v8}, Lddo;->c(Lddl;ILddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)V

    .line 340
    .line 341
    .line 342
    invoke-static {v1, v9, v10, v5, v6}, Lddo;->n(Lddl;ZILjava/io/OutputStreamWriter;Lddv;)V

    .line 343
    .line 344
    .line 345
    :goto_5
    move v1, v12

    .line 346
    goto/16 :goto_9

    .line 347
    .line 348
    :cond_9
    invoke-virtual {v1}, Lddl;->h()Ljava/util/Iterator;

    .line 349
    .line 350
    .line 351
    move-result-object v2

    .line 352
    move v3, v9

    .line 353
    move v7, v3

    .line 354
    :goto_6
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 355
    .line 356
    .line 357
    move-result v8

    .line 358
    if-eqz v8, :cond_b

    .line 359
    .line 360
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 361
    .line 362
    .line 363
    move-result-object v8

    .line 364
    check-cast v8, Lddl;

    .line 365
    .line 366
    invoke-static {v8}, Lddo;->k(Lddl;)Z

    .line 367
    .line 368
    .line 369
    move-result v8

    .line 370
    xor-int/lit8 v16, v8, 0x1

    .line 371
    .line 372
    or-int v3, v16, v3

    .line 373
    .line 374
    or-int/2addr v7, v8

    .line 375
    if-eqz v7, :cond_a

    .line 376
    .line 377
    if-nez v3, :cond_b

    .line 378
    .line 379
    :cond_a
    goto :goto_6

    .line 380
    :cond_b
    move/from16 v16, v7

    .line 381
    .line 382
    if-eqz v4, :cond_c

    .line 383
    .line 384
    if-eqz v3, :cond_c

    .line 385
    .line 386
    new-instance v0, Ldda;

    .line 387
    .line 388
    const-string v1, "Can\'t mix rdf:resource qualifier and element fields"

    .line 389
    .line 390
    const/16 v2, 0xca

    .line 391
    .line 392
    invoke-direct {v0, v1, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 393
    .line 394
    .line 395
    throw v0

    .line 396
    :cond_c
    invoke-virtual {v1}, Lddl;->s()Z

    .line 397
    .line 398
    .line 399
    move-result v2

    .line 400
    if-nez v2, :cond_d

    .line 401
    .line 402
    const-string v1, " rdf:parseType=\"Resource\"/>"

    .line 403
    .line 404
    invoke-virtual {v5, v1}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 405
    .line 406
    .line 407
    invoke-static/range {p4 .. p5}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 408
    .line 409
    .line 410
    goto/16 :goto_8

    .line 411
    .line 412
    :cond_d
    add-int/lit8 v2, v0, 0x1

    .line 413
    .line 414
    if-nez v3, :cond_e

    .line 415
    .line 416
    move-object/from16 v3, p2

    .line 417
    .line 418
    move-object/from16 v4, p3

    .line 419
    .line 420
    move/from16 v7, p6

    .line 421
    .line 422
    move/from16 v8, p7

    .line 423
    .line 424
    invoke-static/range {v1 .. v8}, Lddo;->e(Lddl;ILddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)Z

    .line 425
    .line 426
    .line 427
    invoke-virtual {v5, v15}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 428
    .line 429
    .line 430
    invoke-static/range {p4 .. p5}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 431
    .line 432
    .line 433
    move-object/from16 v6, p5

    .line 434
    .line 435
    goto :goto_8

    .line 436
    :cond_e
    if-nez v16, :cond_f

    .line 437
    .line 438
    invoke-virtual {v5, v10}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 439
    .line 440
    .line 441
    invoke-static/range {p4 .. p5}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 442
    .line 443
    .line 444
    move-object/from16 v3, p2

    .line 445
    .line 446
    move-object/from16 v4, p3

    .line 447
    .line 448
    move-object/from16 v6, p5

    .line 449
    .line 450
    move/from16 v7, p6

    .line 451
    .line 452
    move/from16 v8, p7

    .line 453
    .line 454
    invoke-static/range {v1 .. v8}, Lddo;->c(Lddl;ILddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)V

    .line 455
    .line 456
    .line 457
    goto :goto_7

    .line 458
    :cond_f
    move-object/from16 v6, p5

    .line 459
    .line 460
    move v9, v2

    .line 461
    add-int/lit8 v2, v0, 0x2

    .line 462
    .line 463
    invoke-virtual {v5, v14}, Ljava/io/OutputStreamWriter;->write(I)V

    .line 464
    .line 465
    .line 466
    invoke-static/range {p4 .. p5}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 467
    .line 468
    .line 469
    invoke-static {v9, v5, v6}, Lddo;->i(ILjava/io/OutputStreamWriter;Lddv;)V

    .line 470
    .line 471
    .line 472
    const-string v3, "<rdf:Description"

    .line 473
    .line 474
    invoke-virtual {v5, v3}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 475
    .line 476
    .line 477
    move-object/from16 v3, p2

    .line 478
    .line 479
    move-object/from16 v4, p3

    .line 480
    .line 481
    move/from16 v7, p6

    .line 482
    .line 483
    move/from16 v8, p7

    .line 484
    .line 485
    invoke-static/range {v1 .. v8}, Lddo;->e(Lddl;ILddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)Z

    .line 486
    .line 487
    .line 488
    const-string v2, ">"

    .line 489
    .line 490
    invoke-virtual {v5, v2}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 491
    .line 492
    .line 493
    invoke-static/range {p4 .. p5}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 494
    .line 495
    .line 496
    move v2, v9

    .line 497
    invoke-static/range {v1 .. v8}, Lddo;->c(Lddl;ILddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)V

    .line 498
    .line 499
    .line 500
    invoke-static {v2, v5, v6}, Lddo;->i(ILjava/io/OutputStreamWriter;Lddv;)V

    .line 501
    .line 502
    .line 503
    const-string v1, "</rdf:Description>"

    .line 504
    .line 505
    invoke-virtual {v5, v1}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 506
    .line 507
    .line 508
    invoke-static/range {p4 .. p5}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 509
    .line 510
    .line 511
    :goto_7
    move v9, v12

    .line 512
    :goto_8
    move v1, v12

    .line 513
    move v12, v9

    .line 514
    :goto_9
    if-eqz v12, :cond_11

    .line 515
    .line 516
    if-eqz v1, :cond_10

    .line 517
    .line 518
    invoke-static {v0, v5, v6}, Lddo;->i(ILjava/io/OutputStreamWriter;Lddv;)V

    .line 519
    .line 520
    .line 521
    :cond_10
    const-string v1, "</"

    .line 522
    .line 523
    invoke-virtual {v5, v1}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 524
    .line 525
    .line 526
    invoke-virtual {v5, v13}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 527
    .line 528
    .line 529
    invoke-virtual {v5, v14}, Ljava/io/OutputStreamWriter;->write(I)V

    .line 530
    .line 531
    .line 532
    invoke-static/range {p4 .. p5}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 533
    .line 534
    .line 535
    :cond_11
    goto/16 :goto_0

    .line 536
    .line 537
    :cond_12
    return-void
.end method

.method public static final d(Lddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)V
    .locals 0

    .line 1
    const/16 p1, 0x22

    .line 2
    .line 3
    invoke-virtual {p2, p1}, Ljava/io/OutputStreamWriter;->write(I)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lddi;->a:Lddl;

    .line 7
    .line 8
    iget-object p0, p0, Lddl;->a:Ljava/lang/String;

    .line 9
    .line 10
    if-eqz p0, :cond_0

    .line 11
    .line 12
    const/4 p3, 0x1

    .line 13
    invoke-static {p0, p3, p2}, Lddo;->m(Ljava/lang/String;ZLjava/io/OutputStreamWriter;)V

    .line 14
    .line 15
    .line 16
    :cond_0
    invoke-virtual {p2, p1}, Ljava/io/OutputStreamWriter;->write(I)V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method public static final e(Lddl;ILddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)Z
    .locals 0

    .line 1
    invoke-virtual {p0}, Lddl;->h()Ljava/util/Iterator;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const/4 p2, 0x1

    .line 6
    move p3, p2

    .line 7
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 8
    .line 9
    .line 10
    move-result p6

    .line 11
    if-eqz p6, :cond_1

    .line 12
    .line 13
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p6

    .line 17
    check-cast p6, Lddl;

    .line 18
    .line 19
    invoke-static {p6}, Lddo;->k(Lddl;)Z

    .line 20
    .line 21
    .line 22
    move-result p7

    .line 23
    if-eqz p7, :cond_0

    .line 24
    .line 25
    invoke-static {p4, p5}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 26
    .line 27
    .line 28
    invoke-static {p1, p4, p5}, Lddo;->i(ILjava/io/OutputStreamWriter;Lddv;)V

    .line 29
    .line 30
    .line 31
    iget-object p7, p6, Lddl;->a:Ljava/lang/String;

    .line 32
    .line 33
    invoke-virtual {p4, p7}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    const-string p7, "=\""

    .line 37
    .line 38
    invoke-virtual {p4, p7}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    iget-object p6, p6, Lddl;->b:Ljava/lang/String;

    .line 42
    .line 43
    invoke-static {p6, p2, p4}, Lddo;->m(Ljava/lang/String;ZLjava/io/OutputStreamWriter;)V

    .line 44
    .line 45
    .line 46
    const/16 p6, 0x22

    .line 47
    .line 48
    invoke-virtual {p4, p6}, Ljava/io/OutputStreamWriter;->write(I)V

    .line 49
    .line 50
    .line 51
    goto :goto_1

    .line 52
    :cond_0
    const/4 p3, 0x0

    .line 53
    :goto_1
    goto :goto_0

    .line 54
    :cond_1
    return p3
.end method

.method public static final f(ILjava/io/OutputStreamWriter;)V
    .locals 0

    .line 1
    const/16 p0, 0x3e

    .line 2
    .line 3
    invoke-virtual {p1, p0}, Ljava/io/OutputStreamWriter;->write(I)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public static final g(Ljava/lang/String;Ljava/io/OutputStreamWriter;)V
    .locals 0

    .line 1
    invoke-virtual {p1, p0}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static final h(ILjava/io/OutputStreamWriter;)V
    .locals 1

    .line 1
    :goto_0
    if-lez p0, :cond_0

    .line 2
    .line 3
    const/16 v0, 0x20

    .line 4
    .line 5
    invoke-virtual {p1, v0}, Ljava/io/OutputStreamWriter;->write(I)V

    .line 6
    .line 7
    .line 8
    add-int/lit8 p0, p0, -0x1

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    return-void
.end method

.method public static final i(ILjava/io/OutputStreamWriter;Lddv;)V
    .locals 1

    .line 1
    :goto_0
    if-lez p0, :cond_0

    .line 2
    .line 3
    iget-object v0, p2, Lddv;->d:Ljava/lang/String;

    .line 4
    .line 5
    invoke-virtual {p1, v0}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    add-int/lit8 p0, p0, -0x1

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    return-void
.end method

.method public static final j(Ljava/io/OutputStreamWriter;Lddv;)V
    .locals 0

    .line 1
    iget-object p1, p1, Lddv;->c:Ljava/lang/String;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method private static final k(Lddl;)Z
    .locals 2

    .line 1
    invoke-virtual {p0}, Lddl;->t()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lddl;->g()Lddu;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const/4 v1, 0x2

    .line 12
    invoke-virtual {v0, v1}, Ldds;->g(I)Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-nez v0, :cond_0

    .line 17
    .line 18
    invoke-virtual {p0}, Lddl;->g()Lddu;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    invoke-virtual {v0}, Lddu;->c()Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-nez v0, :cond_0

    .line 27
    .line 28
    iget-object p0, p0, Lddl;->a:Ljava/lang/String;

    .line 29
    .line 30
    const-string v0, "[]"

    .line 31
    .line 32
    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 33
    .line 34
    .line 35
    move-result p0

    .line 36
    if-nez p0, :cond_0

    .line 37
    .line 38
    const/4 p0, 0x1

    .line 39
    goto :goto_0

    .line 40
    :cond_0
    const/4 p0, 0x0

    .line 41
    :goto_0
    return p0
.end method

.method private static final l(Ljava/lang/String;Ljava/lang/String;Ljava/util/Set;ILddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)V
    .locals 1

    .line 1
    if-nez p1, :cond_1

    .line 2
    .line 3
    const/16 p1, 0x3a

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Ljava/lang/String;->indexOf(I)I

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    if-ltz p1, :cond_0

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    invoke-virtual {p0, v0, p1}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    add-int/lit8 p1, p1, 0x1

    .line 17
    .line 18
    invoke-virtual {p0, p1}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-object p0, v0

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const-string p0, ""

    .line 24
    .line 25
    :goto_0
    if-eqz p0, :cond_2

    .line 26
    .line 27
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 28
    .line 29
    .line 30
    move-result p1

    .line 31
    if-lez p1, :cond_2

    .line 32
    .line 33
    const-string p1, ":"

    .line 34
    .line 35
    invoke-virtual {p0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    sget-object v0, Lddc;->a:Lcsv;

    .line 40
    .line 41
    invoke-virtual {v0, p1}, Lcsv;->k(Ljava/lang/String;)Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    invoke-static/range {p0 .. p9}, Lddo;->l(Ljava/lang/String;Ljava/lang/String;Ljava/util/Set;ILddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)V

    .line 46
    .line 47
    .line 48
    :cond_1
    invoke-interface {p2, p0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 49
    .line 50
    .line 51
    move-result p4

    .line 52
    if-nez p4, :cond_2

    .line 53
    .line 54
    invoke-static {p6, p7}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 55
    .line 56
    .line 57
    invoke-static {p3, p6, p7}, Lddo;->i(ILjava/io/OutputStreamWriter;Lddv;)V

    .line 58
    .line 59
    .line 60
    const-string p3, "xmlns:"

    .line 61
    .line 62
    invoke-virtual {p6, p3}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    invoke-virtual {p6, p0}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    const-string p3, "=\""

    .line 69
    .line 70
    invoke-virtual {p6, p3}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    invoke-virtual {p6, p1}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    const/16 p1, 0x22

    .line 77
    .line 78
    invoke-virtual {p6, p1}, Ljava/io/OutputStreamWriter;->write(I)V

    .line 79
    .line 80
    .line 81
    invoke-interface {p2, p0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 82
    .line 83
    .line 84
    :cond_2
    return-void
.end method

.method private static final m(Ljava/lang/String;ZLjava/io/OutputStreamWriter;)V
    .locals 12

    .line 1
    sget v0, Lddg;->a:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    move v1, v0

    .line 5
    :goto_0
    if-nez p0, :cond_0

    .line 6
    .line 7
    const-string v2, ""

    .line 8
    .line 9
    goto :goto_1

    .line 10
    :cond_0
    move-object v2, p0

    .line 11
    :goto_1
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 12
    .line 13
    .line 14
    move-result v3

    .line 15
    if-ge v1, v3, :cond_a

    .line 16
    .line 17
    invoke-virtual {v2, v1}, Ljava/lang/String;->charAt(I)C

    .line 18
    .line 19
    .line 20
    move-result v3

    .line 21
    const/16 v4, 0x22

    .line 22
    .line 23
    const/16 v5, 0xd

    .line 24
    .line 25
    const/16 v6, 0xa

    .line 26
    .line 27
    const/16 v7, 0x9

    .line 28
    .line 29
    const/16 v8, 0x26

    .line 30
    .line 31
    const/16 v9, 0x3e

    .line 32
    .line 33
    const/16 v10, 0x3c

    .line 34
    .line 35
    const/4 v11, 0x1

    .line 36
    if-eq v3, v10, :cond_2

    .line 37
    .line 38
    if-eq v3, v9, :cond_2

    .line 39
    .line 40
    if-eq v3, v8, :cond_2

    .line 41
    .line 42
    if-eq v3, v7, :cond_2

    .line 43
    .line 44
    if-eq v3, v6, :cond_2

    .line 45
    .line 46
    if-eq v3, v5, :cond_2

    .line 47
    .line 48
    if-eqz p1, :cond_1

    .line 49
    .line 50
    if-ne v3, v4, :cond_1

    .line 51
    .line 52
    move p1, v11

    .line 53
    goto :goto_2

    .line 54
    :cond_1
    add-int/lit8 v1, v1, 0x1

    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_2
    :goto_2
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 58
    .line 59
    .line 60
    move-result p0

    .line 61
    shl-int/lit8 p0, p0, 0x2

    .line 62
    .line 63
    new-instance v1, Ljava/lang/StringBuffer;

    .line 64
    .line 65
    div-int/lit8 p0, p0, 0x3

    .line 66
    .line 67
    invoke-direct {v1, p0}, Ljava/lang/StringBuffer;-><init>(I)V

    .line 68
    .line 69
    .line 70
    :goto_3
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 71
    .line 72
    .line 73
    move-result p0

    .line 74
    if-ge v0, p0, :cond_9

    .line 75
    .line 76
    invoke-virtual {v2, v0}, Ljava/lang/String;->charAt(I)C

    .line 77
    .line 78
    .line 79
    move-result p0

    .line 80
    if-eq p0, v7, :cond_8

    .line 81
    .line 82
    if-eq p0, v6, :cond_8

    .line 83
    .line 84
    if-eq p0, v5, :cond_8

    .line 85
    .line 86
    if-eq p0, v4, :cond_6

    .line 87
    .line 88
    if-eq p0, v8, :cond_5

    .line 89
    .line 90
    if-eq p0, v10, :cond_4

    .line 91
    .line 92
    if-eq p0, v9, :cond_3

    .line 93
    .line 94
    invoke-virtual {v1, p0}, Ljava/lang/StringBuffer;->append(C)Ljava/lang/StringBuffer;

    .line 95
    .line 96
    .line 97
    goto :goto_5

    .line 98
    :cond_3
    const-string p0, "&gt;"

    .line 99
    .line 100
    invoke-virtual {v1, p0}, Ljava/lang/StringBuffer;->append(Ljava/lang/String;)Ljava/lang/StringBuffer;

    .line 101
    .line 102
    .line 103
    goto :goto_5

    .line 104
    :cond_4
    const-string p0, "&lt;"

    .line 105
    .line 106
    invoke-virtual {v1, p0}, Ljava/lang/StringBuffer;->append(Ljava/lang/String;)Ljava/lang/StringBuffer;

    .line 107
    .line 108
    .line 109
    goto :goto_5

    .line 110
    :cond_5
    const-string p0, "&amp;"

    .line 111
    .line 112
    invoke-virtual {v1, p0}, Ljava/lang/StringBuffer;->append(Ljava/lang/String;)Ljava/lang/StringBuffer;

    .line 113
    .line 114
    .line 115
    goto :goto_5

    .line 116
    :cond_6
    if-eq v11, p1, :cond_7

    .line 117
    .line 118
    const-string p0, "\""

    .line 119
    .line 120
    goto :goto_4

    .line 121
    :cond_7
    const-string p0, "&quot;"

    .line 122
    .line 123
    :goto_4
    invoke-virtual {v1, p0}, Ljava/lang/StringBuffer;->append(Ljava/lang/String;)Ljava/lang/StringBuffer;

    .line 124
    .line 125
    .line 126
    goto :goto_5

    .line 127
    :cond_8
    const-string v3, "&#x"

    .line 128
    .line 129
    invoke-virtual {v1, v3}, Ljava/lang/StringBuffer;->append(Ljava/lang/String;)Ljava/lang/StringBuffer;

    .line 130
    .line 131
    .line 132
    invoke-static {p0}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 133
    .line 134
    .line 135
    move-result-object p0

    .line 136
    invoke-virtual {p0}, Ljava/lang/String;->toUpperCase()Ljava/lang/String;

    .line 137
    .line 138
    .line 139
    move-result-object p0

    .line 140
    invoke-virtual {v1, p0}, Ljava/lang/StringBuffer;->append(Ljava/lang/String;)Ljava/lang/StringBuffer;

    .line 141
    .line 142
    .line 143
    const/16 p0, 0x3b

    .line 144
    .line 145
    invoke-virtual {v1, p0}, Ljava/lang/StringBuffer;->append(C)Ljava/lang/StringBuffer;

    .line 146
    .line 147
    .line 148
    :goto_5
    add-int/lit8 v0, v0, 0x1

    .line 149
    .line 150
    goto :goto_3

    .line 151
    :cond_9
    invoke-virtual {v1}, Ljava/lang/StringBuffer;->toString()Ljava/lang/String;

    .line 152
    .line 153
    .line 154
    move-result-object v2

    .line 155
    :cond_a
    invoke-virtual {p2, v2}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 156
    .line 157
    .line 158
    return-void
.end method

.method private static final n(Lddl;ZILjava/io/OutputStreamWriter;Lddv;)V
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0}, Lddl;->s()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_5

    .line 8
    .line 9
    :cond_0
    invoke-static {p2, p3, p4}, Lddo;->i(ILjava/io/OutputStreamWriter;Lddv;)V

    .line 10
    .line 11
    .line 12
    const/4 p2, 0x1

    .line 13
    if-eq p2, p1, :cond_1

    .line 14
    .line 15
    const-string p2, "</rdf:"

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_1
    const-string p2, "<rdf:"

    .line 19
    .line 20
    :goto_0
    invoke-virtual {p3, p2}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {p0}, Lddl;->g()Lddu;

    .line 24
    .line 25
    .line 26
    move-result-object p2

    .line 27
    const/16 v0, 0x800

    .line 28
    .line 29
    invoke-virtual {p2, v0}, Ldds;->g(I)Z

    .line 30
    .line 31
    .line 32
    move-result p2

    .line 33
    if-eqz p2, :cond_2

    .line 34
    .line 35
    const-string p2, "Alt"

    .line 36
    .line 37
    invoke-virtual {p3, p2}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    goto :goto_1

    .line 41
    :cond_2
    invoke-virtual {p0}, Lddl;->g()Lddu;

    .line 42
    .line 43
    .line 44
    move-result-object p2

    .line 45
    const/16 v0, 0x400

    .line 46
    .line 47
    invoke-virtual {p2, v0}, Ldds;->g(I)Z

    .line 48
    .line 49
    .line 50
    move-result p2

    .line 51
    if-eqz p2, :cond_3

    .line 52
    .line 53
    const-string p2, "Seq"

    .line 54
    .line 55
    invoke-virtual {p3, p2}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    goto :goto_1

    .line 59
    :cond_3
    const-string p2, "Bag"

    .line 60
    .line 61
    invoke-virtual {p3, p2}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    :goto_1
    if-eqz p1, :cond_4

    .line 65
    .line 66
    invoke-virtual {p0}, Lddl;->s()Z

    .line 67
    .line 68
    .line 69
    move-result p0

    .line 70
    if-nez p0, :cond_4

    .line 71
    .line 72
    const-string p0, "/>"

    .line 73
    .line 74
    invoke-virtual {p3, p0}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 75
    .line 76
    .line 77
    goto :goto_2

    .line 78
    :cond_4
    const-string p0, ">"

    .line 79
    .line 80
    invoke-virtual {p3, p0}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    :goto_2
    invoke-static {p3, p4}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 84
    .line 85
    .line 86
    :cond_5
    return-void
.end method
