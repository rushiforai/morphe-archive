.class public final Lpye;
.super Lojv;
.source "PG"

# interfaces
.implements Lojl;


# instance fields
.field private final a:Lskr;

.field private final b:Lqhw;


# direct methods
.method public constructor <init>(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    iput-object v0, p0, Lpye;->b:Lqhw;

    .line 9
    .line 10
    new-instance v0, Lskr;

    .line 11
    .line 12
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    invoke-direct {v0, p1}, Lskr;-><init>(Landroid/content/Context;)V

    .line 17
    .line 18
    .line 19
    iput-object v0, p0, Lpye;->a:Lskr;

    .line 20
    .line 21
    return-void
.end method

.method private final e(Lqey;Z)V
    .locals 4

    .line 1
    iget-object p1, p1, Lqey;->e:Ljava/lang/Object;

    .line 2
    .line 3
    instance-of v0, p1, Ljava/lang/String;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p1, Ljava/lang/String;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p1, 0x0

    .line 11
    :goto_0
    iget-object v0, p0, Lpye;->b:Lqhw;

    .line 12
    .line 13
    sget-object v1, Lqir;->g:Lqir;

    .line 14
    .line 15
    const/4 v2, 0x1

    .line 16
    new-array v2, v2, [Ljava/lang/Object;

    .line 17
    .line 18
    const/4 v3, 0x0

    .line 19
    aput-object p1, v2, v3

    .line 20
    .line 21
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    invoke-static {p0}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    sget-object p1, Lqju;->f:Lqju;

    .line 33
    .line 34
    invoke-static {p1}, Lqju;->c(Lqju;)V

    .line 35
    .line 36
    .line 37
    sget-object p1, Lpib;->d:Lpib;

    .line 38
    .line 39
    invoke-interface {p0, p2, p1}, Lphq;->u(ZLpib;)Z

    .line 40
    .line 41
    .line 42
    move-result p0

    .line 43
    if-nez p0, :cond_1

    .line 44
    .line 45
    invoke-static {}, Lqju;->a()V

    .line 46
    .line 47
    .line 48
    :cond_1
    return-void
.end method


# virtual methods
.method public final gk(Lpho;Landroid/view/inputmethod/EditorInfo;)J
    .locals 0

    .line 1
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const/4 p1, 0x1

    .line 10
    invoke-interface {p0, p1}, Lphq;->p(Z)Z

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    if-eqz p0, :cond_0

    .line 15
    .line 16
    const-wide/16 p0, 0x0

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const-wide p0, 0x10000000000L

    .line 20
    .line 21
    .line 22
    .line 23
    .line 24
    :goto_0
    return-wide p0
.end method

.method public final m(Lojj;)Z
    .locals 10

    .line 1
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    const/4 v0, 0x0

    .line 6
    if-eqz p1, :cond_9

    .line 7
    .line 8
    iget v1, p1, Lqey;->c:I

    .line 9
    .line 10
    const/16 v2, -0x2726

    .line 11
    .line 12
    const/4 v3, 0x1

    .line 13
    if-ne v1, v2, :cond_6

    .line 14
    .line 15
    iget-object p1, p1, Lqey;->e:Ljava/lang/Object;

    .line 16
    .line 17
    instance-of v1, p1, Ljava/lang/String;

    .line 18
    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    check-cast p1, Ljava/lang/String;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    const/4 p1, 0x0

    .line 25
    :goto_0
    iget-object v8, p0, Lpye;->b:Lqhw;

    .line 26
    .line 27
    sget-object v1, Lqir;->f:Lqir;

    .line 28
    .line 29
    new-array v2, v3, [Ljava/lang/Object;

    .line 30
    .line 31
    aput-object p1, v2, v0

    .line 32
    .line 33
    invoke-interface {v8, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    invoke-static {v0}, Lroc;->a(Landroid/content/Context;)Z

    .line 41
    .line 42
    .line 43
    move-result v0

    .line 44
    if-eqz v0, :cond_2

    .line 45
    .line 46
    const-string v0, "floating_globe"

    .line 47
    .line 48
    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 49
    .line 50
    .line 51
    move-result v0

    .line 52
    if-eqz v0, :cond_2

    .line 53
    .line 54
    iget-object p1, p0, Lpye;->a:Lskr;

    .line 55
    .line 56
    invoke-virtual {p1}, Lskr;->l()Z

    .line 57
    .line 58
    .line 59
    move-result v0

    .line 60
    if-nez v0, :cond_1

    .line 61
    .line 62
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    invoke-static {p0}, Lroc;->a(Landroid/content/Context;)Z

    .line 67
    .line 68
    .line 69
    move-result p0

    .line 70
    if-eqz p0, :cond_8

    .line 71
    .line 72
    :cond_1
    invoke-virtual {p1}, Lskr;->j()V

    .line 73
    .line 74
    .line 75
    goto :goto_2

    .line 76
    :cond_2
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    invoke-static {v0}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 81
    .line 82
    .line 83
    move-result-object v5

    .line 84
    invoke-static {}, Laakf;->l()Lpho;

    .line 85
    .line 86
    .line 87
    move-result-object v6

    .line 88
    if-eqz v6, :cond_8

    .line 89
    .line 90
    invoke-interface {v5}, Lphq;->o()Z

    .line 91
    .line 92
    .line 93
    move-result v0

    .line 94
    if-nez v0, :cond_3

    .line 95
    .line 96
    iget-object v0, p0, Lpye;->a:Lskr;

    .line 97
    .line 98
    invoke-virtual {v0}, Lskr;->l()Z

    .line 99
    .line 100
    .line 101
    move-result v0

    .line 102
    if-eqz v0, :cond_8

    .line 103
    .line 104
    :cond_3
    const-string v0, "space"

    .line 105
    .line 106
    invoke-static {v0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 107
    .line 108
    .line 109
    move-result p1

    .line 110
    if-eqz p1, :cond_4

    .line 111
    .line 112
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 113
    .line 114
    .line 115
    move-result-object p1

    .line 116
    const-class v0, Lsgi;

    .line 117
    .line 118
    invoke-static {p1, v0}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object p1

    .line 122
    check-cast p1, Lsgi;

    .line 123
    .line 124
    invoke-interface {p1}, Lsgi;->bh()Lsgf;

    .line 125
    .line 126
    .line 127
    move-result-object p1

    .line 128
    const-string v0, "space_long_press_ime_picker"

    .line 129
    .line 130
    invoke-virtual {p1, v0}, Lsgf;->c(Ljava/lang/String;)Lycb;

    .line 131
    .line 132
    .line 133
    :cond_4
    iget-object v7, p0, Lpye;->a:Lskr;

    .line 134
    .line 135
    new-instance v4, Lpya;

    .line 136
    .line 137
    new-instance v9, Lpyg;

    .line 138
    .line 139
    invoke-direct {v9, p0, v3}, Lpyg;-><init>(Ljava/lang/Object;I)V

    .line 140
    .line 141
    .line 142
    invoke-direct/range {v4 .. v9}, Lpya;-><init>(Lphq;Lpho;Lskr;Lqhw;Ljava/lang/Runnable;)V

    .line 143
    .line 144
    .line 145
    invoke-static {}, Lpyi;->b()Z

    .line 146
    .line 147
    .line 148
    move-result p0

    .line 149
    if-eq v3, p0, :cond_5

    .line 150
    .line 151
    const p0, 0x7f150413

    .line 152
    .line 153
    .line 154
    goto :goto_1

    .line 155
    :cond_5
    const p0, 0x7f150414

    .line 156
    .line 157
    .line 158
    :goto_1
    iget-object p1, v4, Lpya;->d:Lpho;

    .line 159
    .line 160
    sget-object v0, Lnds;->a:Lndt;

    .line 161
    .line 162
    invoke-interface {p1}, Lpho;->a()Landroid/content/Context;

    .line 163
    .line 164
    .line 165
    move-result-object p1

    .line 166
    const-string v1, "LanguagePicker"

    .line 167
    .line 168
    invoke-interface {v0, p1, v1, p0}, Lndt;->b(Landroid/content/Context;Ljava/lang/String;I)V

    .line 169
    .line 170
    .line 171
    goto :goto_2

    .line 172
    :cond_6
    const/16 v2, -0x271b

    .line 173
    .line 174
    if-ne v1, v2, :cond_7

    .line 175
    .line 176
    invoke-direct {p0, p1, v3}, Lpye;->e(Lqey;Z)V

    .line 177
    .line 178
    .line 179
    goto :goto_2

    .line 180
    :cond_7
    const/16 v2, -0x27d5

    .line 181
    .line 182
    if-ne v1, v2, :cond_9

    .line 183
    .line 184
    invoke-direct {p0, p1, v0}, Lpye;->e(Lqey;Z)V

    .line 185
    .line 186
    .line 187
    :cond_8
    :goto_2
    move v0, v3

    .line 188
    :cond_9
    return v0
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
