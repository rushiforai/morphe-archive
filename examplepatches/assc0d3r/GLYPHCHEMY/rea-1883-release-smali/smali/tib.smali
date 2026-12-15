.class public final Ltib;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ltfe;


# instance fields
.field private final synthetic $cid:I

.field private final a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Ltib;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ltib;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/String;Lesx;Ljava/util/Locale;Lacjv;Ltli;Lkyd;)Ltff;
    .locals 14

    .line 1
    iget v0, p0, Ltib;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Ltib;->a:Ljava/lang/Object;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p0, Lvon;

    .line 8
    .line 9
    iget-object v0, p0, Lvon;->d:Ljava/lang/Object;

    .line 10
    .line 11
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    move-object v6, v0

    .line 16
    check-cast v6, Ladci;

    .line 17
    .line 18
    iget-object v0, p0, Lvon;->b:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast v0, Labuc;

    .line 21
    .line 22
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 23
    .line 24
    move-object v7, v0

    .line 25
    check-cast v7, Lucg;

    .line 26
    .line 27
    iget-object v0, p0, Lvon;->f:Ljava/lang/Object;

    .line 28
    .line 29
    check-cast v0, Labuc;

    .line 30
    .line 31
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 32
    .line 33
    move-object v8, v0

    .line 34
    check-cast v8, Lucg;

    .line 35
    .line 36
    iget-object v0, p0, Lvon;->e:Ljava/lang/Object;

    .line 37
    .line 38
    new-instance v9, Lswy;

    .line 39
    .line 40
    invoke-direct {v9}, Ljava/lang/Object;-><init>()V

    .line 41
    .line 42
    .line 43
    iget-object v0, p0, Lvon;->c:Ljava/lang/Object;

    .line 44
    .line 45
    check-cast v0, Luch;

    .line 46
    .line 47
    invoke-virtual {v0}, Luch;->a()Landroid/content/Context;

    .line 48
    .line 49
    .line 50
    move-result-object v10

    .line 51
    iget-object p0, p0, Lvon;->a:Ljava/lang/Object;

    .line 52
    .line 53
    invoke-static {}, Lppx;->a()Lqhw;

    .line 54
    .line 55
    .line 56
    move-result-object v11

    .line 57
    new-instance v0, Ltgv;

    .line 58
    .line 59
    move-object v1, p1

    .line 60
    move-object/from16 v2, p2

    .line 61
    .line 62
    move-object/from16 v3, p3

    .line 63
    .line 64
    move-object/from16 v4, p4

    .line 65
    .line 66
    move-object/from16 v5, p5

    .line 67
    .line 68
    invoke-direct/range {v0 .. v11}, Ltgv;-><init>(Ljava/lang/String;Lesx;Ljava/util/Locale;Lacjv;Ltli;Ladci;Lucg;Lucg;Lswy;Landroid/content/Context;Lqhw;)V

    .line 69
    .line 70
    .line 71
    goto :goto_0

    .line 72
    :cond_0
    check-cast p0, Ltia;

    .line 73
    .line 74
    iget-object v0, p0, Ltia;->a:Labug;

    .line 75
    .line 76
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    move-object v7, v0

    .line 81
    check-cast v7, Ltea;

    .line 82
    .line 83
    iget-object v0, p0, Ltia;->b:Labug;

    .line 84
    .line 85
    check-cast v0, Labuc;

    .line 86
    .line 87
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 88
    .line 89
    move-object v8, v0

    .line 90
    check-cast v8, Lucg;

    .line 91
    .line 92
    iget-object v0, p0, Ltia;->c:Labug;

    .line 93
    .line 94
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    check-cast v0, Lvki;

    .line 99
    .line 100
    iget-object v0, p0, Ltia;->d:Labug;

    .line 101
    .line 102
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object v0

    .line 106
    move-object v9, v0

    .line 107
    check-cast v9, Ltil;

    .line 108
    .line 109
    iget-object v0, p0, Ltia;->e:Labug;

    .line 110
    .line 111
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    move-result-object v0

    .line 115
    move-object v10, v0

    .line 116
    check-cast v10, Ltip;

    .line 117
    .line 118
    iget-object v0, p0, Ltia;->f:Labug;

    .line 119
    .line 120
    invoke-static {v0}, Labua;->a(Labug;)Labso;

    .line 121
    .line 122
    .line 123
    move-result-object v11

    .line 124
    iget-object v0, p0, Ltia;->g:Labug;

    .line 125
    .line 126
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 127
    .line 128
    .line 129
    move-result-object v0

    .line 130
    move-object v12, v0

    .line 131
    check-cast v12, Ltjc;

    .line 132
    .line 133
    iget-object p0, p0, Ltia;->h:Labug;

    .line 134
    .line 135
    invoke-static {}, Lnqj;->c()Lycf;

    .line 136
    .line 137
    .line 138
    move-result-object v13

    .line 139
    new-instance v0, Lthz;

    .line 140
    .line 141
    move-object v1, p1

    .line 142
    move-object/from16 v2, p2

    .line 143
    .line 144
    move-object/from16 v3, p3

    .line 145
    .line 146
    move-object/from16 v4, p4

    .line 147
    .line 148
    move-object/from16 v5, p5

    .line 149
    .line 150
    move-object/from16 v6, p6

    .line 151
    .line 152
    invoke-direct/range {v0 .. v13}, Lthz;-><init>(Ljava/lang/String;Lesx;Ljava/util/Locale;Lacjv;Ltli;Lkyd;Ltea;Lucg;Ltil;Ltip;Labso;Ltjc;Lycf;)V

    .line 153
    .line 154
    .line 155
    :goto_0
    return-object v0
.end method
