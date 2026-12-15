.class public Lhza;
.super Lhdy;
.source "PG"

# interfaces
.implements Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/IJarvisPromptExtension;


# static fields
.field public static final l:Lxhg;


# instance fields
.field public final m:Liaz;

.field public n:I

.field private final o:Lhem;

.field private final p:Landroid/content/Context;

.field private final q:Loug;

.field private final r:Lqhs;

.field private final s:Lqhw;

.field private t:Lqhv;

.field private u:Lqhv;

.field private v:Ljava/lang/Boolean;

.field private w:Lqpl;

.field private final x:Lmtp;

.field private y:Lhzh;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptExtension"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhza;->l:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Loug;Lhem;Lqhs;Lqhw;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Lhdy;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Liaz;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lhza;->m:Liaz;

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput v0, p0, Lhza;->n:I

    .line 13
    .line 14
    new-instance v0, Lhyz;

    .line 15
    .line 16
    invoke-direct {v0, p0}, Lhyz;-><init>(Lhza;)V

    .line 17
    .line 18
    .line 19
    iput-object v0, p0, Lhza;->x:Lmtp;

    .line 20
    .line 21
    iput-object p1, p0, Lhza;->p:Landroid/content/Context;

    .line 22
    .line 23
    iput-object p2, p0, Lhza;->q:Loug;

    .line 24
    .line 25
    iput-object p3, p0, Lhza;->o:Lhem;

    .line 26
    .line 27
    iput-object p4, p0, Lhza;->r:Lqhs;

    .line 28
    .line 29
    iput-object p5, p0, Lhza;->s:Lqhw;

    .line 30
    .line 31
    return-void
.end method


# virtual methods
.method public final synthetic G()Lxaf;
    .locals 0

    .line 1
    sget-object p0, Lpvg;->gi:Lxaf;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final T()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lhza;->c()Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    invoke-virtual {p0, v0}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->K(Loki;)V

    .line 9
    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method protected final U()V
    .locals 2

    .line 1
    invoke-super {p0}, Lhdy;->U()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lhza;->c()Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    invoke-virtual {v0, p0}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->K(Loki;)V

    .line 15
    .line 16
    .line 17
    sget-object p0, Lqgi;->a:Lqgi;

    .line 18
    .line 19
    invoke-virtual {v0, p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->eW(Lqgi;)Landroid/view/View;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    invoke-virtual {v0, p0, v1}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->u(Lqgi;Landroid/view/View;)V

    .line 24
    .line 25
    .line 26
    :cond_0
    return-void
.end method

.method public final Y()Z
    .locals 0

    .line 1
    invoke-virtual {p0}, Lhec;->E()Lpnq;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0}, Lpnq;->ay()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    sget-object p0, Lpvn;->m:Lomh;

    .line 12
    .line 13
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    check-cast p0, Ljava/lang/Boolean;

    .line 18
    .line 19
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    if-eqz p0, :cond_0

    .line 24
    .line 25
    const/4 p0, 0x0

    .line 26
    goto :goto_0

    .line 27
    :cond_0
    const/4 p0, 0x1

    .line 28
    :goto_0
    return p0
.end method

.method public final Z(Z)Z
    .locals 5

    .line 1
    iget-object p0, p0, Lhza;->m:Liaz;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eqz p1, :cond_1

    .line 5
    .line 6
    iget-object p1, p0, Liaz;->b:Ljava/util/Map;

    .line 7
    .line 8
    if-eqz p1, :cond_1

    .line 9
    .line 10
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    const-class v1, Lpvp;

    .line 15
    .line 16
    invoke-virtual {p1, v1}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    check-cast p1, Lpvp;

    .line 21
    .line 22
    const/4 v1, 0x1

    .line 23
    if-eqz p1, :cond_0

    .line 24
    .line 25
    iget-boolean v2, p1, Lpvp;->a:Z

    .line 26
    .line 27
    if-nez v2, :cond_0

    .line 28
    .line 29
    iget p1, p1, Lpvp;->c:I

    .line 30
    .line 31
    const/4 v2, 0x5

    .line 32
    if-eq p1, v2, :cond_0

    .line 33
    .line 34
    sget-object p1, Liaz;->a:Lxhg;

    .line 35
    .line 36
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    const/16 v1, 0xa0

    .line 41
    .line 42
    const-string v2, "JarvisPromptRestoreCache.kt"

    .line 43
    .line 44
    const-string v3, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptRestoreCache"

    .line 45
    .line 46
    const-string v4, "shouldRestore"

    .line 47
    .line 48
    invoke-interface {p1, v3, v4, v1, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    check-cast p1, Lxhd;

    .line 53
    .line 54
    const-string v1, "shouldRestore: false because keyboard mode change is in progress."

    .line 55
    .line 56
    invoke-interface {p1, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    invoke-virtual {p0}, Liaz;->a()V

    .line 60
    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_0
    move v0, v1

    .line 64
    goto :goto_0

    .line 65
    :cond_1
    invoke-virtual {p0}, Liaz;->a()V

    .line 66
    .line 67
    .line 68
    :goto_0
    return v0
.end method

.method protected final b()I
    .locals 1

    .line 1
    invoke-static {}, Lmtq;->y()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Lpvn;->m:Lomh;

    .line 8
    .line 9
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Ljava/lang/Boolean;

    .line 14
    .line 15
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    const p0, 0x7f170057

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    iget-object p0, p0, Lhza;->v:Ljava/lang/Boolean;

    .line 26
    .line 27
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 28
    .line 29
    invoke-static {p0, v0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    if-nez p0, :cond_1

    .line 34
    .line 35
    invoke-static {}, Lhqa;->d()Z

    .line 36
    .line 37
    .line 38
    move-result p0

    .line 39
    if-nez p0, :cond_1

    .line 40
    .line 41
    const p0, 0x7f170055

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_1
    const p0, 0x7f170056

    .line 46
    .line 47
    .line 48
    :goto_0
    return p0
.end method

.method final c()Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;
    .locals 1

    .line 1
    iget-object p0, p0, Lhec;->e:Lpnp;

    .line 2
    .line 3
    instance-of v0, p0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return-object p0
.end method

.method public final dump(Loby;Landroid/util/Printer;Z)V
    .locals 2

    .line 1
    const/4 p1, 0x0

    .line 2
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    .line 3
    .line 4
    .line 5
    iget-object p0, p0, Lhza;->y:Lhzh;

    .line 6
    .line 7
    if-eqz p0, :cond_1

    .line 8
    .line 9
    const-string p1, "JarvisPromptHandlerImpl:"

    .line 10
    .line 11
    invoke-interface {p2, p1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    const-string p1, "  Consent History (Gboard side):"

    .line 15
    .line 16
    invoke-interface {p2, p1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    iget-object p1, p0, Lhzh;->h:Ljava/lang/Object;

    .line 20
    .line 21
    monitor-enter p1

    .line 22
    :try_start_0
    iget-object p0, p0, Lhzh;->p:Ljava/util/List;

    .line 23
    .line 24
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 29
    .line 30
    .line 31
    move-result p3

    .line 32
    if-eqz p3, :cond_0

    .line 33
    .line 34
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p3

    .line 38
    check-cast p3, Ljava/lang/String;

    .line 39
    .line 40
    new-instance v0, Ljava/lang/StringBuilder;

    .line 41
    .line 42
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 43
    .line 44
    .line 45
    const-string v1, "    "

    .line 46
    .line 47
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 48
    .line 49
    .line 50
    invoke-virtual {v0, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 51
    .line 52
    .line 53
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object p3

    .line 57
    invoke-interface {p2, p3}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_0
    monitor-exit p1

    .line 62
    goto :goto_2

    .line 63
    :goto_1
    monitor-exit p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 64
    throw p0

    .line 65
    :catchall_0
    move-exception p0

    .line 66
    goto :goto_1

    .line 67
    :cond_1
    :goto_2
    return-void
.end method

.method public final declared-synchronized fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 16

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    move-object/from16 v2, p4

    .line 6
    .line 7
    monitor-enter p0

    .line 8
    :try_start_0
    invoke-virtual {v1}, Lhec;->ab()Loki;

    .line 9
    .line 10
    .line 11
    move-result-object v3

    .line 12
    invoke-virtual {v3}, Loki;->ay()Z

    .line 13
    .line 14
    .line 15
    move-result v3

    .line 16
    invoke-static {v3}, Lhwk;->a(Z)Z

    .line 17
    .line 18
    .line 19
    move-result v3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 20
    const/4 v4, 0x0

    .line 21
    if-nez v3, :cond_0

    .line 22
    .line 23
    monitor-exit p0

    .line 24
    return v4

    .line 25
    :cond_0
    :try_start_1
    iget-object v3, v1, Lhza;->m:Liaz;

    .line 26
    .line 27
    const/4 v5, 0x0

    .line 28
    const/4 v6, 0x1

    .line 29
    if-eqz v2, :cond_1

    .line 30
    .line 31
    iput-object v2, v3, Liaz;->b:Ljava/util/Map;

    .line 32
    .line 33
    iput-boolean v4, v3, Liaz;->d:Z

    .line 34
    .line 35
    iput-object v0, v3, Liaz;->c:Lpho;

    .line 36
    .line 37
    move-object v7, v2

    .line 38
    goto :goto_0

    .line 39
    :cond_1
    iget-object v7, v3, Liaz;->b:Ljava/util/Map;

    .line 40
    .line 41
    if-nez v7, :cond_2

    .line 42
    .line 43
    move-object v7, v5

    .line 44
    goto :goto_0

    .line 45
    :cond_2
    iput-boolean v6, v3, Liaz;->d:Z

    .line 46
    .line 47
    iput-object v0, v3, Liaz;->c:Lpho;

    .line 48
    .line 49
    :goto_0
    if-nez v7, :cond_3

    .line 50
    .line 51
    sget-object v0, Lhza;->l:Lxhg;

    .line 52
    .line 53
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    check-cast v0, Lxhd;

    .line 58
    .line 59
    const-string v2, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptExtension"

    .line 60
    .line 61
    const-string v3, "onActivate"

    .line 62
    .line 63
    const-string v5, "JarvisPromptExtension.java"

    .line 64
    .line 65
    const/16 v6, 0xb3

    .line 66
    .line 67
    invoke-interface {v0, v2, v3, v6, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    check-cast v0, Lxhd;

    .line 72
    .line 73
    const-string v2, "JarvisPromptExtension.onActivate: params is null and no cached params."

    .line 74
    .line 75
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 76
    .line 77
    .line 78
    monitor-exit p0

    .line 79
    return v4

    .line 80
    :cond_3
    :try_start_2
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 81
    .line 82
    .line 83
    move-result-object v4

    .line 84
    const-class v8, Lpvp;

    .line 85
    .line 86
    invoke-virtual {v4, v8}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 87
    .line 88
    .line 89
    move-result-object v4

    .line 90
    check-cast v4, Lpvp;

    .line 91
    .line 92
    if-eqz v4, :cond_4

    .line 93
    .line 94
    iget v4, v4, Lpvp;->c:I

    .line 95
    .line 96
    goto :goto_1

    .line 97
    :cond_4
    invoke-virtual {v1}, Lhec;->ab()Loki;

    .line 98
    .line 99
    .line 100
    move-result-object v4

    .line 101
    const-string v9, "Expected in UI thread, but not."

    .line 102
    .line 103
    invoke-static {v9}, Lpjh;->aC(Ljava/lang/String;)V

    .line 104
    .line 105
    .line 106
    invoke-interface {v4}, Lpnq;->f()I

    .line 107
    .line 108
    .line 109
    move-result v4

    .line 110
    :goto_1
    iput v4, v1, Lhza;->n:I

    .line 111
    .line 112
    const-string v4, "writing_tools_use_v2_landscape_layout"

    .line 113
    .line 114
    invoke-interface {v7, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object v4

    .line 118
    instance-of v9, v4, Ljava/lang/Boolean;

    .line 119
    .line 120
    if-eqz v9, :cond_5

    .line 121
    .line 122
    check-cast v4, Ljava/lang/Boolean;

    .line 123
    .line 124
    iput-object v4, v1, Lhza;->v:Ljava/lang/Boolean;

    .line 125
    .line 126
    :cond_5
    invoke-virtual {v1}, Lhec;->Q()V

    .line 127
    .line 128
    .line 129
    iget-object v4, v1, Lhza;->w:Lqpl;

    .line 130
    .line 131
    if-nez v4, :cond_6

    .line 132
    .line 133
    new-instance v4, Lhod;

    .line 134
    .line 135
    const/4 v9, 0x3

    .line 136
    invoke-direct {v4, v1, v9}, Lhod;-><init>(Ljava/lang/Object;I)V

    .line 137
    .line 138
    .line 139
    iput-object v4, v1, Lhza;->w:Lqpl;

    .line 140
    .line 141
    :cond_6
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 142
    .line 143
    .line 144
    move-result-object v4

    .line 145
    iget-object v9, v1, Lhza;->w:Lqpl;

    .line 146
    .line 147
    sget-object v10, Lnqi;->a:Lnqi;

    .line 148
    .line 149
    invoke-virtual {v4, v9, v8, v10}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 150
    .line 151
    .line 152
    invoke-virtual {v1}, Lhec;->ab()Loki;

    .line 153
    .line 154
    .line 155
    move-result-object v4

    .line 156
    const-string v8, "Expected in UI thread, but not."

    .line 157
    .line 158
    invoke-static {v8}, Lpjh;->aC(Ljava/lang/String;)V

    .line 159
    .line 160
    .line 161
    invoke-interface {v4}, Lpnq;->D()Lqhw;

    .line 162
    .line 163
    .line 164
    move-result-object v4

    .line 165
    iput-object v4, v1, Lhza;->j:Lqhw;

    .line 166
    .line 167
    iget-object v4, v1, Lhza;->y:Lhzh;

    .line 168
    .line 169
    if-nez v4, :cond_7

    .line 170
    .line 171
    iget-object v9, v1, Lhza;->p:Landroid/content/Context;

    .line 172
    .line 173
    iget-object v10, v1, Lhza;->q:Loug;

    .line 174
    .line 175
    iget-object v11, v1, Lhza;->o:Lhem;

    .line 176
    .line 177
    invoke-virtual {v1}, Lhec;->ab()Loki;

    .line 178
    .line 179
    .line 180
    move-result-object v12

    .line 181
    iget-object v13, v1, Lhza;->j:Lqhw;

    .line 182
    .line 183
    invoke-virtual {v1}, Lhec;->L()Lskw;

    .line 184
    .line 185
    .line 186
    move-result-object v14

    .line 187
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 188
    .line 189
    .line 190
    new-instance v8, Lhzh;

    .line 191
    .line 192
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 193
    .line 194
    .line 195
    move-result-object v4

    .line 196
    iget-object v15, v4, Lnqa;->b:Lycf;

    .line 197
    .line 198
    invoke-direct/range {v8 .. v15}, Lhzh;-><init>(Landroid/content/Context;Loug;Lhem;Loki;Lqhw;Lskw;Ljava/util/concurrent/Executor;)V

    .line 199
    .line 200
    .line 201
    iput-object v8, v1, Lhza;->y:Lhzh;

    .line 202
    .line 203
    :cond_7
    invoke-static/range {p2 .. p2}, Lodi;->n(Landroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 204
    .line 205
    .line 206
    iget-object v4, v1, Lhza;->y:Lhzh;

    .line 207
    .line 208
    move-object/from16 v8, p2

    .line 209
    .line 210
    move/from16 v9, p3

    .line 211
    .line 212
    invoke-virtual {v4, v8, v9}, Lhzh;->o(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 213
    .line 214
    .line 215
    iget-object v4, v1, Lhza;->y:Lhzh;

    .line 216
    .line 217
    invoke-virtual {v3, v2}, Liaz;->b(Ljava/util/Map;)Z

    .line 218
    .line 219
    .line 220
    move-result v3

    .line 221
    const-string v10, "handler"

    .line 222
    .line 223
    invoke-static {v4, v10}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 224
    .line 225
    .line 226
    const-string v10, "trigger_info"

    .line 227
    .line 228
    invoke-interface {v7, v10}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 229
    .line 230
    .line 231
    move-result-object v7

    .line 232
    instance-of v10, v7, Lrco;

    .line 233
    .line 234
    if-eqz v10, :cond_8

    .line 235
    .line 236
    move-object v5, v7

    .line 237
    check-cast v5, Lrco;

    .line 238
    .line 239
    :cond_8
    if-eqz v5, :cond_9

    .line 240
    .line 241
    invoke-virtual {v4, v5}, Lhzh;->s(Lrco;)V

    .line 242
    .line 243
    .line 244
    if-eqz v3, :cond_9

    .line 245
    .line 246
    iget-object v3, v5, Lrco;->h:Lwyx;

    .line 247
    .line 248
    invoke-interface {v3}, Ljava/util/Collection;->isEmpty()Z

    .line 249
    .line 250
    .line 251
    move-result v5

    .line 252
    if-nez v5, :cond_9

    .line 253
    .line 254
    invoke-static {v3}, Lzws;->aM(Ljava/util/List;)Ljava/lang/Object;

    .line 255
    .line 256
    .line 257
    move-result-object v3

    .line 258
    check-cast v3, Landroid/graphics/Bitmap;

    .line 259
    .line 260
    invoke-virtual {v4, v3}, Lhzh;->v(Landroid/graphics/Bitmap;)V

    .line 261
    .line 262
    .line 263
    :cond_9
    if-eqz v2, :cond_b

    .line 264
    .line 265
    const-string v3, "writing_tool_style"

    .line 266
    .line 267
    invoke-interface {v2, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 268
    .line 269
    .line 270
    move-result-object v3

    .line 271
    check-cast v3, Lovu;

    .line 272
    .line 273
    const-string v4, "cuj_transition"

    .line 274
    .line 275
    invoke-interface {v2, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 276
    .line 277
    .line 278
    move-result-object v4

    .line 279
    instance-of v5, v4, Ljava/lang/Integer;

    .line 280
    .line 281
    if-eqz v5, :cond_b

    .line 282
    .line 283
    check-cast v4, Ljava/lang/Integer;

    .line 284
    .line 285
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 286
    .line 287
    .line 288
    move-result v4

    .line 289
    invoke-static {v4}, Lxrt;->b(I)Lxrt;

    .line 290
    .line 291
    .line 292
    move-result-object v4

    .line 293
    if-eqz v4, :cond_b

    .line 294
    .line 295
    iget-object v5, v1, Lhza;->y:Lhzh;

    .line 296
    .line 297
    if-eqz v5, :cond_b

    .line 298
    .line 299
    if-nez v3, :cond_a

    .line 300
    .line 301
    sget-object v3, Lxrt;->b:Lxrt;

    .line 302
    .line 303
    if-ne v4, v3, :cond_b

    .line 304
    .line 305
    :cond_a
    sget-object v3, Lhza;->l:Lxhg;

    .line 306
    .line 307
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 308
    .line 309
    .line 310
    move-result-object v3

    .line 311
    check-cast v3, Lxhd;

    .line 312
    .line 313
    const-string v5, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptExtension"

    .line 314
    .line 315
    const-string v7, "processPredefinedStyleToOpenPromptTransition"

    .line 316
    .line 317
    const-string v10, "JarvisPromptExtension.java"

    .line 318
    .line 319
    const/16 v11, 0xf3

    .line 320
    .line 321
    invoke-interface {v3, v5, v7, v11, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 322
    .line 323
    .line 324
    move-result-object v3

    .line 325
    check-cast v3, Lxhd;

    .line 326
    .line 327
    invoke-virtual {v4}, Lxrt;->name()Ljava/lang/String;

    .line 328
    .line 329
    .line 330
    move-result-object v5

    .line 331
    const-string v7, "CUJ transition occurring: %s"

    .line 332
    .line 333
    invoke-interface {v3, v7, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 334
    .line 335
    .line 336
    iget-object v3, v1, Lhza;->y:Lhzh;

    .line 337
    .line 338
    iput-object v4, v3, Lhzh;->o:Lxrt;

    .line 339
    .line 340
    :cond_b
    invoke-super/range {p0 .. p5}, Lhdy;->fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 341
    .line 342
    .line 343
    monitor-exit p0

    .line 344
    move v4, v6

    .line 345
    return v4

    .line 346
    :goto_2
    :try_start_3
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 347
    throw v0

    .line 348
    :catchall_0
    move-exception v0

    .line 349
    goto :goto_2
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 1

    .line 1
    const-string v0, "JarvisPromptExtension.onCreate"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-super {p0, p1, p2}, Lhdy;->gb(Landroid/content/Context;Lqkv;)V

    .line 7
    .line 8
    .line 9
    new-instance p2, Licb;

    .line 10
    .line 11
    iget-object v0, p0, Lhza;->r:Lqhs;

    .line 12
    .line 13
    invoke-direct {p2, p1, v0}, Licb;-><init>(Landroid/content/Context;Lqhs;)V

    .line 14
    .line 15
    .line 16
    iput-object p2, p0, Lhza;->t:Lqhv;

    .line 17
    .line 18
    new-instance p2, Lice;

    .line 19
    .line 20
    invoke-direct {p2, p1}, Lice;-><init>(Landroid/content/Context;)V

    .line 21
    .line 22
    .line 23
    iput-object p2, p0, Lhza;->u:Lqhv;

    .line 24
    .line 25
    iget-object p1, p0, Lhza;->s:Lqhw;

    .line 26
    .line 27
    iget-object v0, p0, Lhza;->t:Lqhv;

    .line 28
    .line 29
    invoke-static {v0, p2}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 30
    .line 31
    .line 32
    move-result-object p2

    .line 33
    invoke-interface {p1, p2}, Lqhw;->b(Ljava/util/Collection;)Lqhw;

    .line 34
    .line 35
    .line 36
    iget-object p0, p0, Lhza;->x:Lmtp;

    .line 37
    .line 38
    sget-object p1, Lnqi;->a:Lnqi;

    .line 39
    .line 40
    invoke-virtual {p0, p1}, Lmtp;->e(Ljava/util/concurrent/Executor;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 41
    .line 42
    .line 43
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 44
    .line 45
    .line 46
    return-void

    .line 47
    :catchall_0
    move-exception p0

    .line 48
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 49
    .line 50
    .line 51
    throw p0
.end method

.method public final gc()V
    .locals 3

    .line 1
    const-string v0, "JarvisPromptExtension.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lhza;->t:Lqhv;

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object v2, p0, Lhza;->s:Lqhw;

    .line 12
    .line 13
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-static {v0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    invoke-interface {v2, v0}, Lqhw;->d(Ljava/util/Collection;)Lqhw;

    .line 22
    .line 23
    .line 24
    iput-object v1, p0, Lhza;->t:Lqhv;

    .line 25
    .line 26
    :cond_0
    iget-object v0, p0, Lhza;->u:Lqhv;

    .line 27
    .line 28
    if-eqz v0, :cond_1

    .line 29
    .line 30
    iget-object v2, p0, Lhza;->s:Lqhw;

    .line 31
    .line 32
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    invoke-static {v0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    invoke-interface {v2, v0}, Lqhw;->d(Ljava/util/Collection;)Lqhw;

    .line 41
    .line 42
    .line 43
    iput-object v1, p0, Lhza;->u:Lqhv;

    .line 44
    .line 45
    :cond_1
    iget-object v0, p0, Lhza;->x:Lmtp;

    .line 46
    .line 47
    invoke-virtual {v0}, Lmtp;->g()V

    .line 48
    .line 49
    .line 50
    iget-object v0, p0, Lhza;->m:Liaz;

    .line 51
    .line 52
    invoke-virtual {v0}, Liaz;->a()V

    .line 53
    .line 54
    .line 55
    const/4 v0, 0x0

    .line 56
    iput v0, p0, Lhza;->n:I

    .line 57
    .line 58
    invoke-super {p0}, Lhdy;->gc()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 59
    .line 60
    .line 61
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 62
    .line 63
    .line 64
    return-void

    .line 65
    :catchall_0
    move-exception p0

    .line 66
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 67
    .line 68
    .line 69
    throw p0
.end method

.method public final m(Lojj;)Z
    .locals 3

    .line 1
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    iget v1, v0, Lqey;->c:I

    .line 8
    .line 9
    const v2, -0x9c4e

    .line 10
    .line 11
    .line 12
    if-ne v1, v2, :cond_1

    .line 13
    .line 14
    iget-object v0, v0, Lqey;->e:Ljava/lang/Object;

    .line 15
    .line 16
    instance-of v1, v0, Landroid/graphics/Bitmap;

    .line 17
    .line 18
    if-eqz v1, :cond_1

    .line 19
    .line 20
    check-cast v0, Landroid/graphics/Bitmap;

    .line 21
    .line 22
    iget-object p0, p0, Lhza;->y:Lhzh;

    .line 23
    .line 24
    if-eqz p0, :cond_0

    .line 25
    .line 26
    invoke-virtual {p0, v0}, Lhzh;->v(Landroid/graphics/Bitmap;)V

    .line 27
    .line 28
    .line 29
    :cond_0
    const/4 p0, 0x1

    .line 30
    goto :goto_0

    .line 31
    :cond_1
    invoke-super {p0, p1}, Lhdy;->m(Lojj;)Z

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    :goto_0
    return p0
.end method

.method protected final bridge synthetic t()Ljava/lang/CharSequence;
    .locals 1

    .line 1
    invoke-virtual {p0}, Lhec;->B()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const v0, 0x7f14054d

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method protected final u(Ljava/util/Map;Lojw;)V
    .locals 26

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    iget-object v2, v1, Lhza;->m:Liaz;

    .line 6
    .line 7
    invoke-virtual {v2, v0}, Liaz;->b(Ljava/util/Map;)Z

    .line 8
    .line 9
    .line 10
    move-result v6

    .line 11
    iget-object v10, v1, Lhza;->y:Lhzh;

    .line 12
    .line 13
    const-string v3, "handler"

    .line 14
    .line 15
    invoke-static {v10, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    iget-object v3, v2, Liaz;->b:Ljava/util/Map;

    .line 21
    .line 22
    if-ne v0, v3, :cond_1

    .line 23
    .line 24
    :cond_0
    invoke-virtual {v2, v10}, Liaz;->c(Lhzh;)V

    .line 25
    .line 26
    .line 27
    iget-object v0, v2, Liaz;->b:Ljava/util/Map;

    .line 28
    .line 29
    :cond_1
    move-object v7, v0

    .line 30
    iget-object v0, v10, Lhzh;->l:Landroid/view/inputmethod/EditorInfo;

    .line 31
    .line 32
    if-eqz v0, :cond_2

    .line 33
    .line 34
    invoke-static {v0}, Lodi;->n(Landroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    :cond_2
    sget-object v0, Lxtw;->a:Lxtw;

    .line 38
    .line 39
    iget-object v3, v1, Lhza;->e:Lpnp;

    .line 40
    .line 41
    instance-of v4, v3, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

    .line 42
    .line 43
    const/16 v17, 0x0

    .line 44
    .line 45
    const/4 v8, 0x1

    .line 46
    if-eqz v4, :cond_c

    .line 47
    .line 48
    move-object v12, v3

    .line 49
    check-cast v12, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

    .line 50
    .line 51
    const/4 v9, 0x0

    .line 52
    if-eqz v7, :cond_a

    .line 53
    .line 54
    const-string v3, "trigger_info"

    .line 55
    .line 56
    invoke-interface {v7, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v4

    .line 60
    check-cast v4, Lrco;

    .line 61
    .line 62
    if-eqz v4, :cond_8

    .line 63
    .line 64
    if-nez v6, :cond_7

    .line 65
    .line 66
    iget-object v0, v1, Lhza;->o:Lhem;

    .line 67
    .line 68
    if-eqz v0, :cond_3

    .line 69
    .line 70
    sget-object v5, Loum;->h:Lomh;

    .line 71
    .line 72
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object v5

    .line 76
    check-cast v5, Ljava/lang/Long;

    .line 77
    .line 78
    invoke-virtual {v5}, Ljava/lang/Long;->intValue()I

    .line 79
    .line 80
    .line 81
    move-result v25

    .line 82
    sget-object v5, Lhwk;->k:Lomh;

    .line 83
    .line 84
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v5

    .line 88
    check-cast v5, Ljava/lang/Boolean;

    .line 89
    .line 90
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 91
    .line 92
    .line 93
    move-result v23

    .line 94
    sget-object v5, Lhwk;->m:Lomh;

    .line 95
    .line 96
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object v5

    .line 100
    check-cast v5, Ljava/lang/Boolean;

    .line 101
    .line 102
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 103
    .line 104
    .line 105
    move-result v24

    .line 106
    iget-object v5, v10, Lhzh;->l:Landroid/view/inputmethod/EditorInfo;

    .line 107
    .line 108
    const/16 v21, 0x0

    .line 109
    .line 110
    iget-object v11, v4, Lrco;->f:Lj$/util/Optional;

    .line 111
    .line 112
    const/16 v20, 0x1

    .line 113
    .line 114
    move-object/from16 v18, v0

    .line 115
    .line 116
    move-object/from16 v19, v5

    .line 117
    .line 118
    move-object/from16 v22, v11

    .line 119
    .line 120
    invoke-static/range {v18 .. v25}, Lhpd;->b(Lhem;Landroid/view/inputmethod/EditorInfo;ZZLj$/util/Optional;ZZI)Lpgo;

    .line 121
    .line 122
    .line 123
    move-result-object v0

    .line 124
    iget-object v5, v1, Lhza;->p:Landroid/content/Context;

    .line 125
    .line 126
    invoke-static {}, Lpmj;->a()Landroid/view/inputmethod/EditorInfo;

    .line 127
    .line 128
    .line 129
    move-result-object v11

    .line 130
    invoke-static {v5, v11}, Lotv;->a(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Loue;

    .line 131
    .line 132
    .line 133
    invoke-static {v4}, Lrco;->r(Lrco;)Lrcm;

    .line 134
    .line 135
    .line 136
    move-result-object v4

    .line 137
    invoke-virtual {v4, v0}, Lrcm;->g(Lpgo;)V

    .line 138
    .line 139
    .line 140
    invoke-virtual {v4}, Lrcm;->a()Lrco;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    goto :goto_0

    .line 145
    :cond_3
    iget-object v0, v4, Lrco;->c:Lpgo;

    .line 146
    .line 147
    iget-object v5, v10, Lhzh;->l:Landroid/view/inputmethod/EditorInfo;

    .line 148
    .line 149
    invoke-static {v0, v5}, Lhpo;->b(Lpgo;Landroid/view/inputmethod/EditorInfo;)Lpgo;

    .line 150
    .line 151
    .line 152
    move-result-object v0

    .line 153
    invoke-static {v4}, Lrco;->r(Lrco;)Lrcm;

    .line 154
    .line 155
    .line 156
    move-result-object v4

    .line 157
    invoke-virtual {v4, v0}, Lrcm;->g(Lpgo;)V

    .line 158
    .line 159
    .line 160
    invoke-virtual {v4}, Lrcm;->a()Lrco;

    .line 161
    .line 162
    .line 163
    move-result-object v0

    .line 164
    :goto_0
    iget-object v4, v0, Lrco;->b:Lj$/util/Optional;

    .line 165
    .line 166
    invoke-virtual {v4}, Lj$/util/Optional;->isPresent()Z

    .line 167
    .line 168
    .line 169
    move-result v4

    .line 170
    if-nez v4, :cond_4

    .line 171
    .line 172
    invoke-static {v0}, Lrco;->r(Lrco;)Lrcm;

    .line 173
    .line 174
    .line 175
    move-result-object v0

    .line 176
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 177
    .line 178
    .line 179
    move-result-wide v4

    .line 180
    invoke-static {v4, v5}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 181
    .line 182
    .line 183
    move-result-object v4

    .line 184
    invoke-virtual {v0, v4}, Lrcm;->f(Lj$/time/Duration;)V

    .line 185
    .line 186
    .line 187
    invoke-virtual {v0}, Lrcm;->a()Lrco;

    .line 188
    .line 189
    .line 190
    move-result-object v0

    .line 191
    :cond_4
    iget-object v4, v2, Liaz;->b:Ljava/util/Map;

    .line 192
    .line 193
    if-eqz v4, :cond_5

    .line 194
    .line 195
    new-instance v5, Lactk;

    .line 196
    .line 197
    invoke-direct {v5, v3, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 198
    .line 199
    .line 200
    invoke-static {v4, v5}, Lzws;->ad(Ljava/util/Map;Lactk;)Ljava/util/Map;

    .line 201
    .line 202
    .line 203
    move-result-object v3

    .line 204
    iput-object v3, v2, Liaz;->b:Ljava/util/Map;

    .line 205
    .line 206
    :cond_5
    invoke-virtual {v10, v0}, Lhzh;->s(Lrco;)V

    .line 207
    .line 208
    .line 209
    iget-object v2, v0, Lrco;->c:Lpgo;

    .line 210
    .line 211
    iput-object v2, v12, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->f:Lpgo;

    .line 212
    .line 213
    iget-object v3, v0, Lrco;->e:Lj$/util/Optional;

    .line 214
    .line 215
    invoke-static {v12}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 216
    .line 217
    .line 218
    new-instance v4, Lgpw;

    .line 219
    .line 220
    const/16 v5, 0xd

    .line 221
    .line 222
    invoke-direct {v4, v12, v5}, Lgpw;-><init>(Ljava/lang/Object;I)V

    .line 223
    .line 224
    .line 225
    invoke-virtual {v3}, Lj$/util/Optional;->isPresent()Z

    .line 226
    .line 227
    .line 228
    move-result v5

    .line 229
    if-ne v8, v5, :cond_6

    .line 230
    .line 231
    invoke-virtual {v3}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 232
    .line 233
    .line 234
    move-result-object v3

    .line 235
    iget-object v4, v4, Lgpw;->a:Ljava/lang/Object;

    .line 236
    .line 237
    check-cast v4, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

    .line 238
    .line 239
    check-cast v3, Ljava/lang/String;

    .line 240
    .line 241
    iput-object v3, v4, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->g:Ljava/lang/String;

    .line 242
    .line 243
    :cond_6
    iget-object v3, v1, Lhza;->j:Lqhw;

    .line 244
    .line 245
    sget-object v4, Louz;->c:Louz;

    .line 246
    .line 247
    invoke-virtual {v2}, Lpgo;->toString()Ljava/lang/String;

    .line 248
    .line 249
    .line 250
    move-result-object v2

    .line 251
    new-array v5, v8, [Ljava/lang/Object;

    .line 252
    .line 253
    aput-object v2, v5, v17

    .line 254
    .line 255
    invoke-interface {v3, v4, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 256
    .line 257
    .line 258
    move-object v4, v0

    .line 259
    :cond_7
    iget-object v0, v4, Lrco;->a:Lxtw;

    .line 260
    .line 261
    :cond_8
    const-string v2, "writing_tool_style"

    .line 262
    .line 263
    invoke-interface {v7, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 264
    .line 265
    .line 266
    move-result-object v2

    .line 267
    instance-of v3, v2, Lovu;

    .line 268
    .line 269
    if-eqz v3, :cond_9

    .line 270
    .line 271
    check-cast v2, Lovu;

    .line 272
    .line 273
    move-object/from16 v18, v0

    .line 274
    .line 275
    move-object v3, v2

    .line 276
    move-object v2, v4

    .line 277
    goto :goto_1

    .line 278
    :cond_9
    move-object/from16 v18, v0

    .line 279
    .line 280
    move-object v2, v4

    .line 281
    move-object v3, v9

    .line 282
    goto :goto_1

    .line 283
    :cond_a
    move-object/from16 v18, v0

    .line 284
    .line 285
    move-object v2, v9

    .line 286
    move-object v3, v2

    .line 287
    :goto_1
    new-instance v0, Lhrg;

    .line 288
    .line 289
    const/4 v4, 0x4

    .line 290
    const/4 v5, 0x0

    .line 291
    invoke-direct/range {v0 .. v5}, Lhrg;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 292
    .line 293
    .line 294
    iget-object v2, v1, Lhza;->v:Ljava/lang/Boolean;

    .line 295
    .line 296
    sget-object v3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 297
    .line 298
    invoke-static {v2, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 299
    .line 300
    .line 301
    move-result v2

    .line 302
    iput-object v10, v12, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->v:Lhzh;

    .line 303
    .line 304
    iput-boolean v2, v12, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->u:Z

    .line 305
    .line 306
    move-object v3, v7

    .line 307
    new-instance v7, Liaq;

    .line 308
    .line 309
    move v4, v8

    .line 310
    iget-object v8, v12, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->b:Lqhw;

    .line 311
    .line 312
    iget-object v11, v12, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->z:Lpnq;

    .line 313
    .line 314
    sget-object v5, Lnxq;->a:Lnxr;

    .line 315
    .line 316
    iget-object v13, v12, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->y:Landroid/content/Context;

    .line 317
    .line 318
    invoke-interface {v5, v13}, Lnxr;->a(Landroid/content/Context;)Landroid/content/Context;

    .line 319
    .line 320
    .line 321
    move-result-object v13

    .line 322
    invoke-virtual {v12}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->J()Z

    .line 323
    .line 324
    .line 325
    move-result v14

    .line 326
    invoke-static {v13}, Lhqm;->g(Landroid/content/Context;)Z

    .line 327
    .line 328
    .line 329
    move-result v5

    .line 330
    if-eqz v5, :cond_b

    .line 331
    .line 332
    invoke-static {v13}, Loum;->a(Landroid/content/Context;)Z

    .line 333
    .line 334
    .line 335
    move-result v5

    .line 336
    if-nez v5, :cond_b

    .line 337
    .line 338
    new-instance v9, Libl;

    .line 339
    .line 340
    invoke-direct {v9, v13}, Libl;-><init>(Landroid/content/Context;)V

    .line 341
    .line 342
    .line 343
    :cond_b
    move/from16 v16, v2

    .line 344
    .line 345
    move-object v15, v9

    .line 346
    move-object v9, v0

    .line 347
    invoke-direct/range {v7 .. v16}, Liaq;-><init>(Lqhw;Ljava/lang/Runnable;Lhzh;Lpnq;Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;Landroid/content/Context;ZLibl;Z)V

    .line 348
    .line 349
    .line 350
    iput-object v7, v12, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->e:Liaq;

    .line 351
    .line 352
    move-object/from16 v0, v18

    .line 353
    .line 354
    goto :goto_2

    .line 355
    :cond_c
    move-object v3, v7

    .line 356
    move v4, v8

    .line 357
    :goto_2
    iget-object v2, v1, Lhza;->j:Lqhw;

    .line 358
    .line 359
    if-eqz v2, :cond_d

    .line 360
    .line 361
    if-nez v6, :cond_d

    .line 362
    .line 363
    sget-object v5, Louz;->a:Louz;

    .line 364
    .line 365
    new-array v4, v4, [Ljava/lang/Object;

    .line 366
    .line 367
    aput-object v0, v4, v17

    .line 368
    .line 369
    invoke-interface {v2, v5, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 370
    .line 371
    .line 372
    :cond_d
    move-object/from16 v0, p2

    .line 373
    .line 374
    invoke-super {v1, v3, v0}, Lhdy;->u(Ljava/util/Map;Lojw;)V

    .line 375
    .line 376
    .line 377
    return-void
.end method

.method protected final v()V
    .locals 10

    .line 1
    invoke-super {p0}, Lhdy;->v()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lhza;->y:Lhzh;

    .line 5
    .line 6
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    const-class v3, Lphf;

    .line 15
    .line 16
    invoke-virtual {v2, v3}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    check-cast v2, Lphf;

    .line 21
    .line 22
    const-string v3, "Expected in UI thread, but not."

    .line 23
    .line 24
    invoke-static {v3}, Lpjh;->aC(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    invoke-interface {v1}, Lpnq;->y()Lpho;

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    const/4 v4, 0x0

    .line 32
    if-nez v3, :cond_1

    .line 33
    .line 34
    if-eqz v2, :cond_0

    .line 35
    .line 36
    iget-object v3, v2, Lphf;->a:Lpho;

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    move-object v3, v4

    .line 40
    :cond_1
    :goto_0
    iget-object v5, p0, Lhza;->m:Liaz;

    .line 41
    .line 42
    iget-object v6, v5, Liaz;->c:Lpho;

    .line 43
    .line 44
    invoke-virtual {v1}, Loki;->ay()Z

    .line 45
    .line 46
    .line 47
    move-result v1

    .line 48
    const/4 v7, 0x0

    .line 49
    const/4 v8, 0x1

    .line 50
    if-ne v1, v8, :cond_2

    .line 51
    .line 52
    if-eqz v3, :cond_2

    .line 53
    .line 54
    if-eq v6, v3, :cond_2

    .line 55
    .line 56
    if-eqz v2, :cond_3

    .line 57
    .line 58
    iget-boolean v1, v2, Lphf;->c:Z

    .line 59
    .line 60
    if-nez v1, :cond_3

    .line 61
    .line 62
    :cond_2
    if-eqz v6, :cond_3

    .line 63
    .line 64
    invoke-interface {v6, v3}, Lpho;->y(Lpho;)Z

    .line 65
    .line 66
    .line 67
    move-result v1

    .line 68
    if-ne v1, v8, :cond_3

    .line 69
    .line 70
    sget-object v1, Liaz;->a:Lxhg;

    .line 71
    .line 72
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 73
    .line 74
    .line 75
    move-result-object v1

    .line 76
    const/16 v2, 0x7a

    .line 77
    .line 78
    const-string v3, "JarvisPromptRestoreCache.kt"

    .line 79
    .line 80
    const-string v6, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptRestoreCache"

    .line 81
    .line 82
    const-string v9, "onDeactivate"

    .line 83
    .line 84
    invoke-interface {v1, v6, v9, v2, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 85
    .line 86
    .line 87
    move-result-object v1

    .line 88
    check-cast v1, Lxhd;

    .line 89
    .line 90
    const-string v2, "onDeactivate: clearing cache as language and variant did not change."

    .line 91
    .line 92
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 93
    .line 94
    .line 95
    invoke-virtual {v5}, Liaz;->a()V

    .line 96
    .line 97
    .line 98
    goto :goto_1

    .line 99
    :cond_3
    iput-boolean v7, v5, Liaz;->d:Z

    .line 100
    .line 101
    invoke-virtual {v5, v0}, Liaz;->c(Lhzh;)V

    .line 102
    .line 103
    .line 104
    :goto_1
    iget-object v1, p0, Lhza;->j:Lqhw;

    .line 105
    .line 106
    if-eqz v1, :cond_5

    .line 107
    .line 108
    invoke-virtual {v0}, Lhzh;->c()Lrco;

    .line 109
    .line 110
    .line 111
    move-result-object v2

    .line 112
    invoke-static {v2}, Lrco;->x(Lrco;)Lj$/time/Duration;

    .line 113
    .line 114
    .line 115
    move-result-object v2

    .line 116
    if-nez v2, :cond_4

    .line 117
    .line 118
    sget-object v2, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 119
    .line 120
    goto :goto_2

    .line 121
    :cond_4
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 122
    .line 123
    .line 124
    move-result-wide v5

    .line 125
    invoke-static {v5, v6}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 126
    .line 127
    .line 128
    move-result-object v3

    .line 129
    invoke-virtual {v3, v2}, Lj$/time/Duration;->minus(Lj$/time/Duration;)Lj$/time/Duration;

    .line 130
    .line 131
    .line 132
    move-result-object v2

    .line 133
    :goto_2
    sget-object v3, Louz;->b:Louz;

    .line 134
    .line 135
    invoke-virtual {v0}, Lhzh;->a()Louu;

    .line 136
    .line 137
    .line 138
    move-result-object v5

    .line 139
    const/4 v6, 0x2

    .line 140
    new-array v6, v6, [Ljava/lang/Object;

    .line 141
    .line 142
    aput-object v2, v6, v7

    .line 143
    .line 144
    aput-object v5, v6, v8

    .line 145
    .line 146
    invoke-interface {v1, v3, v6}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 147
    .line 148
    .line 149
    :cond_5
    invoke-virtual {v0}, Lhzh;->p()V

    .line 150
    .line 151
    .line 152
    iget-object v0, p0, Lhza;->w:Lqpl;

    .line 153
    .line 154
    if-eqz v0, :cond_6

    .line 155
    .line 156
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 157
    .line 158
    .line 159
    move-result-object v0

    .line 160
    iget-object v1, p0, Lhza;->w:Lqpl;

    .line 161
    .line 162
    const-class v2, Lpvp;

    .line 163
    .line 164
    invoke-virtual {v0, v1, v2}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 165
    .line 166
    .line 167
    iput-object v4, p0, Lhza;->w:Lqpl;

    .line 168
    .line 169
    :cond_6
    return-void
.end method

.method protected final w()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
