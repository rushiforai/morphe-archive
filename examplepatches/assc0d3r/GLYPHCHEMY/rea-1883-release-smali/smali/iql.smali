.class public final Liql;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lsml;


# static fields
.field public static final a:Lxhg;

.field private static final f:Lsmk;


# instance fields
.field public b:Liqp;

.field public c:Lirj;

.field public d:Lsml;

.field public final e:Loki;

.field private final g:Lwsj;

.field private final h:Litc;

.field private final i:Liqm;

.field private final j:Lkpa;

.field private final k:Lirw;

.field private final l:Lity;

.field private final m:Llut;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/nga/impl/NgaInputHandlerFactory"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Liql;->a:Lxhg;

    .line 8
    .line 9
    new-instance v0, Liqk;

    .line 10
    .line 11
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    sput-object v0, Liql;->f:Lsmk;

    .line 15
    .line 16
    return-void
.end method

.method public constructor <init>(Loki;Lwsj;Llut;Litc;Liqm;Lity;Lkpa;Lirw;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Liql;->e:Loki;

    .line 5
    .line 6
    iput-object p2, p0, Liql;->g:Lwsj;

    .line 7
    .line 8
    iput-object p3, p0, Liql;->m:Llut;

    .line 9
    .line 10
    iput-object p4, p0, Liql;->h:Litc;

    .line 11
    .line 12
    iput-object p5, p0, Liql;->i:Liqm;

    .line 13
    .line 14
    iput-object p6, p0, Liql;->l:Lity;

    .line 15
    .line 16
    iput-object p7, p0, Liql;->j:Lkpa;

    .line 17
    .line 18
    iput-object p8, p0, Liql;->k:Lirw;

    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final a(Landroid/content/Context;Lsmh;Lsmo;Lwsj;)Lsmk;
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v2, p1

    .line 4
    .line 5
    move-object/from16 v11, p3

    .line 6
    .line 7
    move-object/from16 v12, p4

    .line 8
    .line 9
    iget-object v1, v0, Liql;->c:Lirj;

    .line 10
    .line 11
    invoke-static {v1}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 12
    .line 13
    .line 14
    if-eqz v11, :cond_0

    .line 15
    .line 16
    invoke-interface {v11}, Lsmo;->a()Lsmn;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    instance-of v3, v1, Lkny;

    .line 21
    .line 22
    if-eqz v3, :cond_0

    .line 23
    .line 24
    iget-object v3, v0, Liql;->l:Lity;

    .line 25
    .line 26
    check-cast v1, Lkny;

    .line 27
    .line 28
    iput-object v1, v3, Lity;->a:Lkny;

    .line 29
    .line 30
    iget-object v1, v3, Lity;->a:Lkny;

    .line 31
    .line 32
    iget-object v3, v3, Lity;->g:Lkpa;

    .line 33
    .line 34
    iput-object v3, v1, Lkny;->e:Lkpa;

    .line 35
    .line 36
    :cond_0
    iget-object v13, v0, Liql;->d:Lsml;

    .line 37
    .line 38
    sget-object v1, Lsnk;->Q:Lomh;

    .line 39
    .line 40
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    check-cast v1, Ljava/lang/Boolean;

    .line 45
    .line 46
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 47
    .line 48
    .line 49
    move-result v1

    .line 50
    const/4 v14, 0x0

    .line 51
    if-nez v1, :cond_2

    .line 52
    .line 53
    if-nez v13, :cond_1

    .line 54
    .line 55
    sget-object v0, Liql;->a:Lxhg;

    .line 56
    .line 57
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    check-cast v0, Lxhd;

    .line 62
    .line 63
    const/16 v1, 0x9f

    .line 64
    .line 65
    const-string v2, "NgaInputHandlerFactory.java"

    .line 66
    .line 67
    const-string v3, "com/google/android/apps/inputmethod/libs/nga/impl/NgaInputHandlerFactory"

    .line 68
    .line 69
    const-string v4, "create"

    .line 70
    .line 71
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    check-cast v0, Lxhd;

    .line 76
    .line 77
    const-string v1, "missing fallback factory [SDG]"

    .line 78
    .line 79
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    sget-object v0, Liql;->f:Lsmk;

    .line 83
    .line 84
    goto :goto_1

    .line 85
    :cond_1
    iget-object v1, v0, Liql;->m:Llut;

    .line 86
    .line 87
    invoke-virtual {v1}, Llut;->H()Z

    .line 88
    .line 89
    .line 90
    move-result v1

    .line 91
    if-nez v1, :cond_2

    .line 92
    .line 93
    iput-object v14, v0, Liql;->c:Lirj;

    .line 94
    .line 95
    iput-object v14, v0, Liql;->b:Liqp;

    .line 96
    .line 97
    move-object/from16 v4, p2

    .line 98
    .line 99
    invoke-interface {v13, v2, v4, v11, v12}, Lsml;->a(Landroid/content/Context;Lsmh;Lsmo;Lwsj;)Lsmk;

    .line 100
    .line 101
    .line 102
    move-result-object v0

    .line 103
    goto :goto_1

    .line 104
    :cond_2
    iget-object v6, v0, Liql;->h:Litc;

    .line 105
    .line 106
    iget-object v1, v0, Liql;->e:Loki;

    .line 107
    .line 108
    invoke-virtual {v1}, Loki;->dB()Lmrd;

    .line 109
    .line 110
    .line 111
    move-result-object v1

    .line 112
    new-instance v3, Lkrn;

    .line 113
    .line 114
    const/4 v5, 0x1

    .line 115
    invoke-direct {v3, v0, v1, v12, v5}, Lkrn;-><init>(Liql;Lmrd;Lwsj;I)V

    .line 116
    .line 117
    .line 118
    iget-object v5, v0, Liql;->m:Llut;

    .line 119
    .line 120
    iget-object v7, v0, Liql;->g:Lwsj;

    .line 121
    .line 122
    iget-object v9, v0, Liql;->j:Lkpa;

    .line 123
    .line 124
    iget-object v10, v0, Liql;->k:Lirw;

    .line 125
    .line 126
    new-instance v4, Lkrl;

    .line 127
    .line 128
    invoke-direct {v4, v2}, Lkrl;-><init>(Landroid/content/Context;)V

    .line 129
    .line 130
    .line 131
    new-instance v1, Lirj;

    .line 132
    .line 133
    move-object/from16 v8, p2

    .line 134
    .line 135
    invoke-direct/range {v1 .. v10}, Lirj;-><init>(Landroid/content/Context;Lsmi;Lkrl;Llut;Litc;Lwsj;Lsmh;Lkpa;Lirw;)V

    .line 136
    .line 137
    .line 138
    move-object v8, v6

    .line 139
    move-object v9, v7

    .line 140
    iput-object v1, v0, Liql;->c:Lirj;

    .line 141
    .line 142
    invoke-virtual {v1}, Lirj;->b()V

    .line 143
    .line 144
    .line 145
    iget-object v10, v0, Liql;->i:Liqm;

    .line 146
    .line 147
    new-instance v15, Liqp;

    .line 148
    .line 149
    iget-object v1, v0, Liql;->c:Lirj;

    .line 150
    .line 151
    move-object v3, v1

    .line 152
    if-nez v13, :cond_3

    .line 153
    .line 154
    move-object v4, v14

    .line 155
    goto :goto_0

    .line 156
    :cond_3
    new-instance v1, Ltzs;

    .line 157
    .line 158
    const/4 v7, 0x1

    .line 159
    move-object/from16 v4, p2

    .line 160
    .line 161
    move-object v5, v11

    .line 162
    move-object v6, v12

    .line 163
    move-object v2, v13

    .line 164
    move-object v11, v3

    .line 165
    move-object/from16 v3, p1

    .line 166
    .line 167
    invoke-direct/range {v1 .. v7}, Ltzs;-><init>(Lsml;Landroid/content/Context;Lsmh;Lsmo;Lwsj;I)V

    .line 168
    .line 169
    .line 170
    move-object v4, v1

    .line 171
    move-object v3, v11

    .line 172
    :goto_0
    move-object v6, v8

    .line 173
    move-object v5, v9

    .line 174
    move-object v2, v10

    .line 175
    move-object v1, v15

    .line 176
    invoke-direct/range {v1 .. v6}, Liqp;-><init>(Liqm;Lirj;Lwsj;Lwsj;Litc;)V

    .line 177
    .line 178
    .line 179
    iput-object v1, v0, Liql;->b:Liqp;

    .line 180
    .line 181
    move-object v0, v1

    .line 182
    :goto_1
    return-object v0
.end method

.method public final b()V
    .locals 5

    .line 1
    iget-object p0, p0, Liql;->b:Liqp;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    sget-object v0, Liql;->a:Lxhg;

    .line 6
    .line 7
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lxhd;

    .line 12
    .line 13
    const/16 v1, 0x85

    .line 14
    .line 15
    const-string v2, "NgaInputHandlerFactory.java"

    .line 16
    .line 17
    const-string v3, "com/google/android/apps/inputmethod/libs/nga/impl/NgaInputHandlerFactory"

    .line 18
    .line 19
    const-string v4, "switchToFallback"

    .line 20
    .line 21
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    check-cast v0, Lxhd;

    .line 26
    .line 27
    const-string v1, "switching to fallback [SDG]"

    .line 28
    .line 29
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {p0}, Liqp;->n()V

    .line 33
    .line 34
    .line 35
    :cond_0
    return-void
.end method
