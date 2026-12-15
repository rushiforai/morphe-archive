.class public final synthetic Lhdz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field public final synthetic a:Lhec;

.field public final synthetic b:Lqge;

.field public final synthetic c:Ljava/util/Map;

.field public final synthetic d:Lojw;

.field public final synthetic e:J


# direct methods
.method public synthetic constructor <init>(Lhec;Lqge;Ljava/util/Map;Lojw;J)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhdz;->a:Lhec;

    .line 5
    .line 6
    iput-object p2, p0, Lhdz;->b:Lqge;

    .line 7
    .line 8
    iput-object p3, p0, Lhdz;->c:Ljava/util/Map;

    .line 9
    .line 10
    iput-object p4, p0, Lhdz;->d:Lojw;

    .line 11
    .line 12
    iput-wide p5, p0, Lhdz;->e:J

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lhdz;->a:Lhec;

    .line 4
    .line 5
    move-object/from16 v6, p1

    .line 6
    .line 7
    check-cast v6, Lheh;

    .line 8
    .line 9
    const-string v2, "switchToKeyboard"

    .line 10
    .line 11
    const-string v3, "com/google/android/apps/inputmethod/libs/extension/AbstractOpenableExtension"

    .line 12
    .line 13
    const-string v4, "AbstractOpenableExtension.java"

    .line 14
    .line 15
    if-eqz v6, :cond_3

    .line 16
    .line 17
    iget-wide v7, v0, Lhdz;->e:J

    .line 18
    .line 19
    iget-object v5, v0, Lhdz;->d:Lojw;

    .line 20
    .line 21
    iget-object v9, v0, Lhdz;->c:Ljava/util/Map;

    .line 22
    .line 23
    iget-object v10, v0, Lhdz;->b:Lqge;

    .line 24
    .line 25
    sget-object v0, Lhec;->b:Lxhg;

    .line 26
    .line 27
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    check-cast v0, Lxhd;

    .line 32
    .line 33
    const/16 v11, 0xfc

    .line 34
    .line 35
    invoke-interface {v0, v3, v2, v11, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    check-cast v0, Lxhd;

    .line 40
    .line 41
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    const-string v3, "requesting keyboard when keyboardGroupManager is ready in %s"

    .line 46
    .line 47
    invoke-virtual {v2}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object v2

    .line 51
    invoke-interface {v0, v3, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {v1}, Lhec;->B()Landroid/content/Context;

    .line 55
    .line 56
    .line 57
    move-result-object v11

    .line 58
    new-instance v0, Lheb;

    .line 59
    .line 60
    move-object v3, v5

    .line 61
    move-wide v4, v7

    .line 62
    move-object v2, v9

    .line 63
    invoke-direct/range {v0 .. v5}, Lheb;-><init>(Lhec;Ljava/util/Map;Lojw;J)V

    .line 64
    .line 65
    .line 66
    iget-object v2, v6, Lheh;->f:Lbar;

    .line 67
    .line 68
    invoke-virtual {v2, v10}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v2

    .line 72
    check-cast v2, Lpnv;

    .line 73
    .line 74
    if-eqz v2, :cond_0

    .line 75
    .line 76
    iget-object v1, v2, Lpnv;->a:Lpnp;

    .line 77
    .line 78
    const/4 v2, 0x1

    .line 79
    invoke-virtual {v0, v1, v10, v2}, Lheb;->a(Lpnp;Lqge;Z)V

    .line 80
    .line 81
    .line 82
    goto :goto_1

    .line 83
    :cond_0
    iget-object v15, v6, Lheh;->c:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 84
    .line 85
    invoke-virtual {v15, v10}, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->c(Lqge;)Z

    .line 86
    .line 87
    .line 88
    move-result v2

    .line 89
    if-nez v2, :cond_1

    .line 90
    .line 91
    invoke-virtual {v1}, Lhec;->ab()Loki;

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    invoke-virtual {v0}, Loki;->L()V

    .line 96
    .line 97
    .line 98
    goto :goto_1

    .line 99
    :cond_1
    iget-object v1, v6, Lheh;->e:Lheg;

    .line 100
    .line 101
    invoke-interface {v1}, Lheg;->E()Lpnq;

    .line 102
    .line 103
    .line 104
    move-result-object v2

    .line 105
    invoke-interface {v2}, Lpnq;->F()Lrrc;

    .line 106
    .line 107
    .line 108
    move-result-object v2

    .line 109
    iget-object v3, v6, Lheh;->b:Landroid/content/Context;

    .line 110
    .line 111
    sget-object v4, Lqfy;->a:Lxhg;

    .line 112
    .line 113
    invoke-static {v3}, Lqev;->E(Landroid/content/Context;)Lqfy;

    .line 114
    .line 115
    .line 116
    move-result-object v3

    .line 117
    new-instance v12, Lhef;

    .line 118
    .line 119
    invoke-direct {v12, v6, v0, v11, v10}, Lhef;-><init>(Lheh;Lheb;Landroid/content/Context;Lqge;)V

    .line 120
    .line 121
    .line 122
    if-nez v2, :cond_2

    .line 123
    .line 124
    const-string v0, ""

    .line 125
    .line 126
    goto :goto_0

    .line 127
    :cond_2
    check-cast v2, Lrvr;

    .line 128
    .line 129
    iget-object v0, v2, Lrvr;->c:Ljava/lang/String;

    .line 130
    .line 131
    :goto_0
    move-object v13, v0

    .line 132
    invoke-interface {v1}, Lheg;->af()Lysr;

    .line 133
    .line 134
    .line 135
    move-result-object v14

    .line 136
    move-object/from16 v16, v10

    .line 137
    .line 138
    move-object v10, v3

    .line 139
    invoke-virtual/range {v10 .. v16}, Lqfy;->b(Landroid/content/Context;Lqfw;Ljava/lang/String;Lysr;Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;Lqge;)V

    .line 140
    .line 141
    .line 142
    goto :goto_1

    .line 143
    :cond_3
    sget-object v0, Lhec;->b:Lxhg;

    .line 144
    .line 145
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 146
    .line 147
    .line 148
    move-result-object v0

    .line 149
    check-cast v0, Lxhd;

    .line 150
    .line 151
    const/16 v5, 0x104

    .line 152
    .line 153
    invoke-interface {v0, v3, v2, v5, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 154
    .line 155
    .line 156
    move-result-object v0

    .line 157
    check-cast v0, Lxhd;

    .line 158
    .line 159
    const-string v2, "create keyboardGroupManager failed."

    .line 160
    .line 161
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 162
    .line 163
    .line 164
    invoke-virtual {v1}, Lhec;->ab()Loki;

    .line 165
    .line 166
    .line 167
    move-result-object v0

    .line 168
    invoke-virtual {v0}, Loki;->L()V

    .line 169
    .line 170
    .line 171
    :goto_1
    const/4 v0, 0x0

    .line 172
    return-object v0
.end method
