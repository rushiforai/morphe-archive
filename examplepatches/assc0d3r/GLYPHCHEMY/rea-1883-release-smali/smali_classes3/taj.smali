.class public final synthetic Ltaj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Z


# direct methods
.method public synthetic constructor <init>(ZI)V
    .locals 0

    .line 1
    iput p2, p0, Ltaj;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-boolean p1, p0, Ltaj;->a:Z

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Ltaj;->$cid:I

    .line 4
    .line 5
    const-string v2, "it"

    .line 6
    .line 7
    if-eqz v1, :cond_3

    .line 8
    .line 9
    const/4 v3, 0x1

    .line 10
    if-eq v1, v3, :cond_2

    .line 11
    .line 12
    const/4 v3, 0x2

    .line 13
    if-eq v1, v3, :cond_1

    .line 14
    .line 15
    move-object/from16 v3, p1

    .line 16
    .line 17
    check-cast v3, Ltaq;

    .line 18
    .line 19
    invoke-static {v3, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    new-instance v7, Ltao;

    .line 23
    .line 24
    const/4 v1, 0x0

    .line 25
    invoke-direct {v7, v1, v1, v1, v1}, Ltao;-><init>(ZZZZ)V

    .line 26
    .line 27
    .line 28
    iget-boolean v0, v0, Ltaj;->a:Z

    .line 29
    .line 30
    if-eqz v0, :cond_0

    .line 31
    .line 32
    new-instance v0, Ltan;

    .line 33
    .line 34
    const/4 v1, 0x0

    .line 35
    invoke-direct {v0, v1}, Ltan;-><init>([B)V

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    iget-object v0, v3, Ltaq;->i:Ltan;

    .line 40
    .line 41
    :goto_0
    move-object v12, v0

    .line 42
    const/16 v17, 0x0

    .line 43
    .line 44
    const/16 v18, 0x3ef3

    .line 45
    .line 46
    const/4 v4, 0x0

    .line 47
    const/4 v5, 0x0

    .line 48
    const/4 v6, 0x1

    .line 49
    const/4 v8, 0x0

    .line 50
    const/4 v9, 0x0

    .line 51
    const/4 v10, 0x0

    .line 52
    const/4 v11, 0x0

    .line 53
    const/4 v13, 0x0

    .line 54
    const/4 v14, 0x0

    .line 55
    const/4 v15, 0x0

    .line 56
    const/16 v16, 0x0

    .line 57
    .line 58
    invoke-static/range {v3 .. v18}, Ltaq;->f(Ltaq;Ltjn;Lycb;ZLtao;Lkyp;ILkxw;ZLtan;Lwyx;ZLkyi;Lj$/util/Optional;ZI)Ltaq;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    goto :goto_1

    .line 63
    :cond_1
    move-object/from16 v3, p1

    .line 64
    .line 65
    check-cast v3, Ltaq;

    .line 66
    .line 67
    invoke-static {v3, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    iget-object v4, v3, Ltaq;->i:Ltan;

    .line 71
    .line 72
    iget-boolean v5, v0, Ltaj;->a:Z

    .line 73
    .line 74
    const/4 v8, 0x0

    .line 75
    const/16 v9, 0xe

    .line 76
    .line 77
    const/4 v6, 0x0

    .line 78
    const/4 v7, 0x0

    .line 79
    invoke-static/range {v4 .. v9}, Ltan;->a(Ltan;ZZZLtar;I)Ltan;

    .line 80
    .line 81
    .line 82
    move-result-object v12

    .line 83
    const/16 v17, 0x0

    .line 84
    .line 85
    const/16 v18, 0x3eff

    .line 86
    .line 87
    const/4 v4, 0x0

    .line 88
    const/4 v5, 0x0

    .line 89
    const/4 v7, 0x0

    .line 90
    const/4 v9, 0x0

    .line 91
    const/4 v10, 0x0

    .line 92
    const/4 v11, 0x0

    .line 93
    const/4 v13, 0x0

    .line 94
    const/4 v14, 0x0

    .line 95
    const/4 v15, 0x0

    .line 96
    const/16 v16, 0x0

    .line 97
    .line 98
    invoke-static/range {v3 .. v18}, Ltaq;->f(Ltaq;Ltjn;Lycb;ZLtao;Lkyp;ILkxw;ZLtan;Lwyx;ZLkyi;Lj$/util/Optional;ZI)Ltaq;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    goto :goto_1

    .line 103
    :cond_2
    move-object/from16 v1, p1

    .line 104
    .line 105
    check-cast v1, Laae;

    .line 106
    .line 107
    const-string v2, "frameMetadata"

    .line 108
    .line 109
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    sget v2, Lqc;->a:I

    .line 113
    .line 114
    invoke-static {v1}, Lqc;->a(Laae;)Lapp;

    .line 115
    .line 116
    .line 117
    move-result-object v1

    .line 118
    iget-boolean v0, v0, Ltaj;->a:Z

    .line 119
    .line 120
    invoke-static {v1, v0}, Lara;->a(Lapp;Z)Z

    .line 121
    .line 122
    .line 123
    move-result v0

    .line 124
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 125
    .line 126
    .line 127
    move-result-object v0

    .line 128
    goto :goto_1

    .line 129
    :cond_3
    move-object/from16 v3, p1

    .line 130
    .line 131
    check-cast v3, Ltaq;

    .line 132
    .line 133
    invoke-static {v3, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 134
    .line 135
    .line 136
    iget-boolean v14, v0, Ltaj;->a:Z

    .line 137
    .line 138
    const/16 v17, 0x0

    .line 139
    .line 140
    const/16 v18, 0x3bff

    .line 141
    .line 142
    const/4 v4, 0x0

    .line 143
    const/4 v5, 0x0

    .line 144
    const/4 v6, 0x0

    .line 145
    const/4 v7, 0x0

    .line 146
    const/4 v8, 0x0

    .line 147
    const/4 v9, 0x0

    .line 148
    const/4 v10, 0x0

    .line 149
    const/4 v11, 0x0

    .line 150
    const/4 v12, 0x0

    .line 151
    const/4 v13, 0x0

    .line 152
    const/4 v15, 0x0

    .line 153
    const/16 v16, 0x0

    .line 154
    .line 155
    invoke-static/range {v3 .. v18}, Ltaq;->f(Ltaq;Ltjn;Lycb;ZLtao;Lkyp;ILkxw;ZLtan;Lwyx;ZLkyi;Lj$/util/Optional;ZI)Ltaq;

    .line 156
    .line 157
    .line 158
    move-result-object v0

    .line 159
    :goto_1
    return-object v0
.end method
