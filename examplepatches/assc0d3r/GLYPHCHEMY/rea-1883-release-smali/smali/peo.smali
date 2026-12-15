.class public final Lpeo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lobz;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lbar;

.field public final c:Lbar;

.field public final d:Lbar;

.field public final e:Landroid/content/Context;

.field public final f:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

.field public final g:Lpeb;

.field public h:Z

.field public final i:Ljava/util/function/Consumer;

.field private final j:Lqfy;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/inputbundle/KeyboardManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lpeo;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lpeb;Lqfy;Ljava/util/function/Consumer;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lbar;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1}, Lbar;-><init>(I)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lpeo;->b:Lbar;

    .line 11
    .line 12
    new-instance v0, Lbar;

    .line 13
    .line 14
    invoke-direct {v0, v1}, Lbar;-><init>(I)V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Lpeo;->c:Lbar;

    .line 18
    .line 19
    new-instance v0, Lbar;

    .line 20
    .line 21
    invoke-direct {v0, v1}, Lbar;-><init>(I)V

    .line 22
    .line 23
    .line 24
    iput-object v0, p0, Lpeo;->d:Lbar;

    .line 25
    .line 26
    iput-object p1, p0, Lpeo;->e:Landroid/content/Context;

    .line 27
    .line 28
    iput-object p2, p0, Lpeo;->f:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 29
    .line 30
    iput-object p3, p0, Lpeo;->g:Lpeb;

    .line 31
    .line 32
    iput-object p4, p0, Lpeo;->j:Lqfy;

    .line 33
    .line 34
    iput-object p5, p0, Lpeo;->i:Ljava/util/function/Consumer;

    .line 35
    .line 36
    return-void
.end method

.method public static e(Lazq;Lpnp;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lqge;)V
    .locals 1

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    new-instance v0, Lazp;

    .line 4
    .line 5
    invoke-direct {v0, p0}, Lazp;-><init>(Lazq;)V

    .line 6
    .line 7
    .line 8
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    if-eqz p0, :cond_0

    .line 13
    .line 14
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    check-cast p0, Lpdx;

    .line 19
    .line 20
    invoke-interface {p0, p1, p2, p3}, Lpdx;->a(Lpnp;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lqge;)V

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    return-void
.end method


# virtual methods
.method final a(Lqge;)I
    .locals 2

    .line 1
    iget-object p0, p0, Lpeo;->d:Lbar;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Integer;

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    add-int/lit8 v0, v0, 0x1

    .line 18
    .line 19
    :goto_0
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    invoke-virtual {p0, p1, v1}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    return v0
.end method

.method public final b(Lqge;)Lpns;
    .locals 1

    .line 1
    iget-object v0, p0, Lpeo;->g:Lpeb;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Lpeb;->dH(Lqge;)Lpns;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-nez v0, :cond_1

    .line 8
    .line 9
    iget-object v0, p0, Lpeo;->f:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 10
    .line 11
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 12
    .line 13
    invoke-virtual {v0, p1}, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->c(Lqge;)Z

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    if-eqz p1, :cond_0

    .line 18
    .line 19
    new-instance v0, Lpen;

    .line 20
    .line 21
    invoke-direct {v0, p0}, Lpen;-><init>(Lpeo;)V

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    const/4 v0, 0x0

    .line 26
    :cond_1
    :goto_0
    return-object v0
.end method

.method public final c(Lqge;Lpnp;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;)Lpnv;
    .locals 2

    .line 1
    iget-object v0, p0, Lpeo;->f:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 2
    .line 3
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->a(Lqge;)J

    .line 6
    .line 7
    .line 8
    move-result-wide v0

    .line 9
    invoke-interface {p2, v0, v1}, Lpnp;->ae(J)V

    .line 10
    .line 11
    .line 12
    new-instance v0, Lpnv;

    .line 13
    .line 14
    invoke-direct {v0, p2, p3}, Lpnv;-><init>(Lpnp;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;)V

    .line 15
    .line 16
    .line 17
    iget-object p0, p0, Lpeo;->b:Lbar;

    .line 18
    .line 19
    invoke-virtual {p0, p1, v0}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    check-cast p0, Lpnv;

    .line 24
    .line 25
    return-object p0
.end method

.method public final d()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lpeo;->g:Lpeb;

    .line 2
    .line 3
    invoke-interface {p0}, Lpeb;->dM()Lrrc;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    const-string p0, ""

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    check-cast p0, Lrvr;

    .line 13
    .line 14
    iget-object p0, p0, Lrvr;->c:Ljava/lang/String;

    .line 15
    .line 16
    :goto_0
    return-object p0
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 10

    .line 1
    iget-boolean p2, p0, Lpeo;->h:Z

    .line 2
    .line 3
    new-instance v0, Ljava/lang/StringBuilder;

    .line 4
    .line 5
    const-string v1, "keyboardsClosed = "

    .line 6
    .line 7
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    iget-object p2, p0, Lpeo;->b:Lbar;

    .line 21
    .line 22
    iget v0, p2, Lbar;->d:I

    .line 23
    .line 24
    new-instance v1, Ljava/lang/StringBuilder;

    .line 25
    .line 26
    const-string v2, "cachedKeyboards size = "

    .line 27
    .line 28
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 32
    .line 33
    .line 34
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    const/4 v0, 0x0

    .line 42
    move v1, v0

    .line 43
    :goto_0
    iget v2, p2, Lbar;->d:I

    .line 44
    .line 45
    if-ge v1, v2, :cond_1

    .line 46
    .line 47
    invoke-virtual {p2, v1}, Lbar;->d(I)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v2

    .line 51
    check-cast v2, Lqge;

    .line 52
    .line 53
    invoke-virtual {p2, v1}, Lbar;->g(I)Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v3

    .line 57
    check-cast v3, Lpnv;

    .line 58
    .line 59
    iget-object v4, v3, Lpnv;->a:Lpnp;

    .line 60
    .line 61
    iget-object v3, v3, Lpnv;->b:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 62
    .line 63
    iget-object v5, v3, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->p:[Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 64
    .line 65
    if-eqz v5, :cond_0

    .line 66
    .line 67
    array-length v5, v5

    .line 68
    goto :goto_1

    .line 69
    :cond_0
    move v5, v0

    .line 70
    :goto_1
    sget-object v6, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 71
    .line 72
    invoke-virtual {v4}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 73
    .line 74
    .line 75
    move-result-object v7

    .line 76
    invoke-virtual {v7}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object v7

    .line 80
    const/4 v8, 0x7

    .line 81
    new-array v8, v8, [Ljava/lang/Object;

    .line 82
    .line 83
    const/4 v9, 0x1

    .line 84
    aput-object v7, v8, v9

    .line 85
    .line 86
    invoke-static {v4}, Ljava/lang/System;->identityHashCode(Ljava/lang/Object;)I

    .line 87
    .line 88
    .line 89
    move-result v7

    .line 90
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 91
    .line 92
    .line 93
    move-result-object v7

    .line 94
    const/4 v9, 0x2

    .line 95
    aput-object v7, v8, v9

    .line 96
    .line 97
    invoke-interface {v4}, Lpnp;->eJ()Z

    .line 98
    .line 99
    .line 100
    move-result v4

    .line 101
    invoke-static {v4}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 102
    .line 103
    .line 104
    move-result-object v4

    .line 105
    const/4 v7, 0x3

    .line 106
    aput-object v4, v8, v7

    .line 107
    .line 108
    iget-object v4, v3, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->e:Ljava/lang/String;

    .line 109
    .line 110
    invoke-static {v3}, Ljava/lang/System;->identityHashCode(Ljava/lang/Object;)I

    .line 111
    .line 112
    .line 113
    move-result v3

    .line 114
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 115
    .line 116
    .line 117
    move-result-object v3

    .line 118
    const/4 v7, 0x5

    .line 119
    aput-object v3, v8, v7

    .line 120
    .line 121
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 122
    .line 123
    .line 124
    move-result-object v3

    .line 125
    aput-object v2, v8, v0

    .line 126
    .line 127
    const/4 v2, 0x4

    .line 128
    aput-object v4, v8, v2

    .line 129
    .line 130
    const/4 v2, 0x6

    .line 131
    aput-object v3, v8, v2

    .line 132
    .line 133
    const-string v2, "  type=%s, keyboard=%s@%x, active=%b, defClass=%s, defHash=%x, viewDefs=%d"

    .line 134
    .line 135
    invoke-static {v6, v2, v8}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 136
    .line 137
    .line 138
    move-result-object v2

    .line 139
    invoke-interface {p1, v2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 140
    .line 141
    .line 142
    add-int/lit8 v1, v1, 0x1

    .line 143
    .line 144
    goto :goto_0

    .line 145
    :cond_1
    iget-object p0, p0, Lpeo;->c:Lbar;

    .line 146
    .line 147
    iget p0, p0, Lbar;->d:I

    .line 148
    .line 149
    new-instance p2, Ljava/lang/StringBuilder;

    .line 150
    .line 151
    const-string v0, "loadingKeyboards size = "

    .line 152
    .line 153
    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 154
    .line 155
    .line 156
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 157
    .line 158
    .line 159
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 160
    .line 161
    .line 162
    move-result-object p0

    .line 163
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 164
    .line 165
    .line 166
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 167
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method final f(Lqge;Lpdx;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpeo;->c:Lbar;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lazq;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0, p2}, Lazq;->remove(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final g(Lqge;Lpdx;Lpnq;Z)V
    .locals 10

    .line 1
    iget-boolean v0, p0, Lpeo;->h:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    sget-boolean v0, Lskm;->b:Z

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    new-instance p0, Lwsr;

    .line 10
    .line 11
    const-string p1, "requestKeyboard is called after all keyboards are closed."

    .line 12
    .line 13
    invoke-direct {p0, p1}, Lwsr;-><init>(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    throw p0

    .line 17
    :cond_0
    const/4 v0, 0x0

    .line 18
    if-eqz p4, :cond_1

    .line 19
    .line 20
    sget-object v1, Lqge;->b:Lqge;

    .line 21
    .line 22
    if-eq p1, v1, :cond_1

    .line 23
    .line 24
    sget-object v3, Lqge;->j:Lqge;

    .line 25
    .line 26
    if-eq p1, v3, :cond_1

    .line 27
    .line 28
    sget-object v3, Lqge;->i:Lqge;

    .line 29
    .line 30
    if-eq p1, v3, :cond_1

    .line 31
    .line 32
    iget-object v3, p0, Lpeo;->b:Lbar;

    .line 33
    .line 34
    invoke-virtual {v3, v1}, Lbar;->containsKey(Ljava/lang/Object;)Z

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    if-nez v3, :cond_1

    .line 39
    .line 40
    new-instance v3, Lpel;

    .line 41
    .line 42
    invoke-direct {v3, p0, p1, p2, p3}, Lpel;-><init>(Lpeo;Lqge;Lpdx;Lpnq;)V

    .line 43
    .line 44
    .line 45
    invoke-virtual {p0, v1, v3, p3, v0}, Lpeo;->g(Lqge;Lpdx;Lpnq;Z)V

    .line 46
    .line 47
    .line 48
    return-void

    .line 49
    :cond_1
    iget-object v1, p0, Lpeo;->g:Lpeb;

    .line 50
    .line 51
    invoke-interface {v1}, Lpeb;->dG()Lpho;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    const-string v3, "KeyboardManager.java"

    .line 56
    .line 57
    const-string v4, "requestKeyboard"

    .line 58
    .line 59
    const/4 v5, 0x0

    .line 60
    const-string v6, "com/google/android/libraries/inputmethod/inputbundle/KeyboardManager"

    .line 61
    .line 62
    if-nez v1, :cond_2

    .line 63
    .line 64
    sget-object p0, Lpeo;->a:Lxhg;

    .line 65
    .line 66
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    check-cast p0, Lxhd;

    .line 71
    .line 72
    const/16 v0, 0xef

    .line 73
    .line 74
    invoke-interface {p0, v6, v4, v0, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    check-cast p0, Lxhd;

    .line 79
    .line 80
    const-string v0, "current input method entry is null"

    .line 81
    .line 82
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 83
    .line 84
    .line 85
    invoke-interface {p2, v5, v5, p1}, Lpdx;->a(Lpnp;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lqge;)V

    .line 86
    .line 87
    .line 88
    return-void

    .line 89
    :cond_2
    invoke-virtual/range {p0 .. p1}, Lpeo;->b(Lqge;)Lpns;

    .line 90
    .line 91
    .line 92
    move-result-object v7

    .line 93
    if-nez v7, :cond_3

    .line 94
    .line 95
    sget-object p0, Lpeo;->a:Lxhg;

    .line 96
    .line 97
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 98
    .line 99
    .line 100
    move-result-object p0

    .line 101
    check-cast p0, Lxhd;

    .line 102
    .line 103
    const/16 v0, 0xf6

    .line 104
    .line 105
    invoke-interface {p0, v6, v4, v0, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 106
    .line 107
    .line 108
    move-result-object p0

    .line 109
    check-cast p0, Lxhd;

    .line 110
    .line 111
    const-string v0, "no keyboardProvider found for %s keyboard"

    .line 112
    .line 113
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 114
    .line 115
    .line 116
    invoke-interface {p2, v5, v5, p1}, Lpdx;->a(Lpnp;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lqge;)V

    .line 117
    .line 118
    .line 119
    goto :goto_1

    .line 120
    :cond_3
    iget-object v5, p0, Lpeo;->c:Lbar;

    .line 121
    .line 122
    invoke-virtual {v5, p1}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    move-result-object v8

    .line 126
    check-cast v8, Lazq;

    .line 127
    .line 128
    if-nez v8, :cond_4

    .line 129
    .line 130
    new-instance v8, Lazq;

    .line 131
    .line 132
    const/4 v9, 0x1

    .line 133
    invoke-direct {v8, v9}, Lazq;-><init>(I)V

    .line 134
    .line 135
    .line 136
    invoke-virtual {v8, p2}, Lazq;->add(Ljava/lang/Object;)Z

    .line 137
    .line 138
    .line 139
    invoke-virtual {v5, p1, v8}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 140
    .line 141
    .line 142
    goto :goto_0

    .line 143
    :cond_4
    invoke-virtual {v8, p2}, Lazq;->add(Ljava/lang/Object;)Z

    .line 144
    .line 145
    .line 146
    move-result v5

    .line 147
    if-nez v5, :cond_5

    .line 148
    .line 149
    sget-object v5, Lpeo;->a:Lxhg;

    .line 150
    .line 151
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 152
    .line 153
    .line 154
    move-result-object v5

    .line 155
    check-cast v5, Lxhd;

    .line 156
    .line 157
    const-string v8, "addReceiver"

    .line 158
    .line 159
    const/16 v9, 0x189

    .line 160
    .line 161
    invoke-interface {v5, v6, v8, v9, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 162
    .line 163
    .line 164
    move-result-object v5

    .line 165
    check-cast v5, Lxhd;

    .line 166
    .line 167
    const-string v8, "multiple calls of requestKeyboard() for the same keyboard %s from receiver %s"

    .line 168
    .line 169
    invoke-interface {v5, v8, p1, p2}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 170
    .line 171
    .line 172
    :cond_5
    :goto_0
    invoke-virtual {p0}, Lpeo;->d()Ljava/lang/String;

    .line 173
    .line 174
    .line 175
    move-result-object v5

    .line 176
    sget-object p2, Lpeo;->a:Lxhg;

    .line 177
    .line 178
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 179
    .line 180
    .line 181
    move-result-object p2

    .line 182
    check-cast p2, Lxhd;

    .line 183
    .line 184
    const/16 v8, 0xfd

    .line 185
    .line 186
    invoke-interface {p2, v6, v4, v8, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 187
    .line 188
    .line 189
    move-result-object p2

    .line 190
    check-cast p2, Lxhd;

    .line 191
    .line 192
    iget-object v3, p0, Lpeo;->f:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 193
    .line 194
    iget-object v4, v3, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->c:Ljava/lang/String;

    .line 195
    .line 196
    const-string v6, "Creating keyboard %s, imeId=%s, cacheKey=%s"

    .line 197
    .line 198
    invoke-interface {p2, v6, p1, v4, v5}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 199
    .line 200
    .line 201
    iget-object p2, p0, Lpeo;->e:Landroid/content/Context;

    .line 202
    .line 203
    invoke-virtual {p0, v1}, Lpeo;->h(Lpho;)Lysr;

    .line 204
    .line 205
    .line 206
    move-result-object v6

    .line 207
    invoke-virtual/range {p0 .. p1}, Lpeo;->a(Lqge;)I

    .line 208
    .line 209
    .line 210
    move-result v1

    .line 211
    move-object v4, v7

    .line 212
    new-instance v7, Lpem;

    .line 213
    .line 214
    invoke-direct {v7, p0, v1, v0}, Lpem;-><init>(Lpeo;IZ)V

    .line 215
    .line 216
    .line 217
    move-object v1, p2

    .line 218
    move-object v2, p3

    .line 219
    move-object v0, v4

    .line 220
    move-object v4, p1

    .line 221
    invoke-interface/range {v0 .. v7}, Lpns;->J(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)V

    .line 222
    .line 223
    .line 224
    :goto_1
    return-void
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final h(Lpho;)Lysr;
    .locals 1

    .line 1
    iget-object v0, p0, Lpeo;->g:Lpeb;

    .line 2
    .line 3
    iget-object p0, p0, Lpeo;->f:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 4
    .line 5
    invoke-interface {v0}, Lpeb;->b()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    invoke-interface {p1, p0, v0}, Lpho;->c(Lcom/google/android/libraries/inputmethod/metadata/ImeDef;I)Lysr;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method public final i(Lqge;Lysr;Lqfw;)V
    .locals 8

    .line 1
    iget-boolean v0, p0, Lpeo;->h:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    sget-boolean v0, Lskm;->b:Z

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    new-instance p0, Lwsr;

    .line 10
    .line 11
    const-string p1, "requestBuiltInKeyboardDef is called after all keyboards are closed."

    .line 12
    .line 13
    invoke-direct {p0, p1}, Lwsr;-><init>(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    throw p0

    .line 17
    :cond_0
    iget-object v0, p0, Lpeo;->f:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 18
    .line 19
    iget-object v6, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 20
    .line 21
    invoke-virtual {v6, p1}, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->c(Lqge;)Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    if-nez v1, :cond_1

    .line 26
    .line 27
    sget-object p0, Lpeo;->a:Lxhg;

    .line 28
    .line 29
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    check-cast p0, Lxhd;

    .line 34
    .line 35
    const/16 p2, 0x16f

    .line 36
    .line 37
    const-string p3, "KeyboardManager.java"

    .line 38
    .line 39
    const-string v1, "com/google/android/libraries/inputmethod/inputbundle/KeyboardManager"

    .line 40
    .line 41
    const-string v2, "requestBuiltInKeyboardDef"

    .line 42
    .line 43
    invoke-interface {p0, v1, v2, p2, p3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    check-cast p0, Lxhd;

    .line 48
    .line 49
    iget-object p2, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->c:Ljava/lang/String;

    .line 50
    .line 51
    new-instance p3, Lwrg;

    .line 52
    .line 53
    const-string v0, ","

    .line 54
    .line 55
    invoke-direct {p3, v0}, Lwrg;-><init>(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    iget-object v0, v6, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->n:Lwze;

    .line 59
    .line 60
    invoke-virtual {v0}, Lwze;->f()Lxaf;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    invoke-virtual {p3, v0}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object p3

    .line 68
    const-string v0, "KeyboardType %s not available from ime=%s (%s)"

    .line 69
    .line 70
    invoke-interface {p0, v0, p1, p2, p3}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 71
    .line 72
    .line 73
    goto :goto_0

    .line 74
    :cond_1
    invoke-virtual {p0}, Lpeo;->d()Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object v4

    .line 78
    iget-object v1, p0, Lpeo;->j:Lqfy;

    .line 79
    .line 80
    iget-object v2, p0, Lpeo;->e:Landroid/content/Context;

    .line 81
    .line 82
    move-object v7, p1

    .line 83
    move-object v5, p2

    .line 84
    move-object v3, p3

    .line 85
    invoke-virtual/range {v1 .. v7}, Lqfy;->b(Landroid/content/Context;Lqfw;Ljava/lang/String;Lysr;Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;Lqge;)V

    .line 86
    .line 87
    .line 88
    :goto_0
    return-void
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
