.class public final Lnxw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lobz;


# static fields
.field public static final a:Lxhg;

.field public static final b:Locc;


# instance fields
.field public final c:Lrrd;

.field public final d:Lnxx;

.field public volatile e:Lnxv;

.field public volatile f:Lacjv;

.field private final g:Landroid/content/Context;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/context/KeyboardContextProvider"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lnxw;->a:Lxhg;

    .line 8
    .line 9
    new-instance v0, Locc;

    .line 10
    .line 11
    const-string v1, "KeyboardContextCache"

    .line 12
    .line 13
    invoke-direct {v0, v1}, Locc;-><init>(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    sput-object v0, Lnxw;->b:Locc;

    .line 17
    .line 18
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lrrd;Lnxx;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnxw;->g:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Lnxw;->c:Lrrd;

    .line 7
    .line 8
    iput-object p3, p0, Lnxw;->d:Lnxx;

    .line 9
    .line 10
    new-instance p2, Lnxv;

    .line 11
    .line 12
    invoke-direct {p2, p1}, Lnxv;-><init>(Landroid/content/Context;)V

    .line 13
    .line 14
    .line 15
    iput-object p2, p0, Lnxw;->e:Lnxv;

    .line 16
    .line 17
    sget-object p1, Lobw;->b:Lobw;

    .line 18
    .line 19
    invoke-virtual {p1, p0}, Lobw;->a(Lobz;)V

    .line 20
    .line 21
    .line 22
    return-void
.end method


# virtual methods
.method public final a(Landroid/content/Context;)V
    .locals 9

    .line 1
    new-instance v0, Lnxv;

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    move-object v1, p1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    iget-object v1, p0, Lnxw;->g:Landroid/content/Context;

    .line 8
    .line 9
    :goto_0
    invoke-direct {v0, v1}, Lnxv;-><init>(Landroid/content/Context;)V

    .line 10
    .line 11
    .line 12
    iput-object v0, p0, Lnxw;->e:Lnxv;

    .line 13
    .line 14
    iget-object v0, p0, Lnxw;->f:Lacjv;

    .line 15
    .line 16
    const/4 v1, 0x0

    .line 17
    const/4 v2, 0x0

    .line 18
    if-eqz v0, :cond_3

    .line 19
    .line 20
    iget-object v0, p0, Lnxw;->f:Lacjv;

    .line 21
    .line 22
    iget-object v0, v0, Lacjv;->a:Ljava/lang/Object;

    .line 23
    .line 24
    sget-object v3, Lpiq;->a:Lxhg;

    .line 25
    .line 26
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object v4

    .line 30
    check-cast v4, Lxhd;

    .line 31
    .line 32
    const/16 v5, 0x25f

    .line 33
    .line 34
    const-string v6, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 35
    .line 36
    const-string v7, "notifyCurrentInputMethodEntryOnContextChanged"

    .line 37
    .line 38
    const-string v8, "InputMethodEntryManager.java"

    .line 39
    .line 40
    invoke-interface {v4, v6, v7, v5, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 41
    .line 42
    .line 43
    move-result-object v4

    .line 44
    check-cast v4, Lxhd;

    .line 45
    .line 46
    const-string v5, "notifyCurrentInputMethodEntryOnContextChanged()"

    .line 47
    .line 48
    invoke-interface {v4, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    sget-object v4, Lpiq;->e:Lomh;

    .line 52
    .line 53
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v4

    .line 57
    check-cast v4, Ljava/lang/Boolean;

    .line 58
    .line 59
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 60
    .line 61
    .line 62
    move-result v4

    .line 63
    if-eqz v4, :cond_3

    .line 64
    .line 65
    check-cast v0, Lpiq;

    .line 66
    .line 67
    iget-object v0, v0, Lpiq;->D:Lpio;

    .line 68
    .line 69
    if-eqz v0, :cond_1

    .line 70
    .line 71
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    check-cast v0, Lxhd;

    .line 76
    .line 77
    const/16 v3, 0x264

    .line 78
    .line 79
    invoke-interface {v0, v6, v7, v3, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 80
    .line 81
    .line 82
    move-result-object v0

    .line 83
    check-cast v0, Lxhd;

    .line 84
    .line 85
    const-string v3, "Loading task is run, current entry is notified after the loading task"

    .line 86
    .line 87
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 88
    .line 89
    .line 90
    goto :goto_2

    .line 91
    :cond_1
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    const-class v4, Lphf;

    .line 96
    .line 97
    invoke-virtual {v0, v4}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    check-cast v0, Lphf;

    .line 102
    .line 103
    if-eqz v0, :cond_2

    .line 104
    .line 105
    iget-object v0, v0, Lphf;->a:Lpho;

    .line 106
    .line 107
    goto :goto_1

    .line 108
    :cond_2
    move-object v0, v2

    .line 109
    :goto_1
    if-eqz v0, :cond_3

    .line 110
    .line 111
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 112
    .line 113
    .line 114
    move-result-object v3

    .line 115
    check-cast v3, Lxhd;

    .line 116
    .line 117
    const/16 v4, 0x270

    .line 118
    .line 119
    invoke-interface {v3, v6, v7, v4, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 120
    .line 121
    .line 122
    move-result-object v3

    .line 123
    check-cast v3, Lxhd;

    .line 124
    .line 125
    const-string v4, "Notify current input method entry changed on context change"

    .line 126
    .line 127
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 128
    .line 129
    .line 130
    sget-object v3, Lpib;->a:Lpib;

    .line 131
    .line 132
    invoke-static {v0, v3, v1}, Lphf;->h(Lpho;Lpib;Z)V

    .line 133
    .line 134
    .line 135
    :cond_3
    :goto_2
    if-nez p1, :cond_4

    .line 136
    .line 137
    iget-object p0, p0, Lnxw;->c:Lrrd;

    .line 138
    .line 139
    sget-object v0, Lrrd;->a:Lxhg;

    .line 140
    .line 141
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 142
    .line 143
    .line 144
    move-result-object v0

    .line 145
    check-cast v0, Lxhd;

    .line 146
    .line 147
    const/16 v3, 0x27

    .line 148
    .line 149
    const-string v4, "KeyboardThemeProvider.java"

    .line 150
    .line 151
    const-string v5, "com/google/android/libraries/inputmethod/theme/core/KeyboardThemeProvider"

    .line 152
    .line 153
    const-string v6, "reset"

    .line 154
    .line 155
    invoke-interface {v0, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 156
    .line 157
    .line 158
    move-result-object v0

    .line 159
    check-cast v0, Lxhd;

    .line 160
    .line 161
    const-string v3, "Reset keyboard theme"

    .line 162
    .line 163
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 164
    .line 165
    .line 166
    iput-object v2, p0, Lrrd;->b:Lrrc;

    .line 167
    .line 168
    iput v1, p0, Lrrd;->c:I

    .line 169
    .line 170
    :cond_4
    sget-object p0, Lnxw;->a:Lxhg;

    .line 171
    .line 172
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 173
    .line 174
    .line 175
    move-result-object p0

    .line 176
    check-cast p0, Lxhd;

    .line 177
    .line 178
    const/16 v0, 0x70

    .line 179
    .line 180
    const-string v1, "KeyboardContextProvider.java"

    .line 181
    .line 182
    const-string v2, "com/google/android/libraries/inputmethod/context/KeyboardContextProvider"

    .line 183
    .line 184
    const-string v3, "updateBaseContextAndInvalidateKeyboardContextCache"

    .line 185
    .line 186
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 187
    .line 188
    .line 189
    move-result-object p0

    .line 190
    check-cast p0, Lxhd;

    .line 191
    .line 192
    const-string v0, "updateBaseContextAndInvalidateKeyboardContextCache(): %s"

    .line 193
    .line 194
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 195
    .line 196
    .line 197
    sget-object p0, Lnxw;->b:Locc;

    .line 198
    .line 199
    const-string p1, "updateBaseContextAndInvalidateKeyboardContextCache()"

    .line 200
    .line 201
    invoke-virtual {p0, p1}, Locc;->a(Ljava/lang/String;)V

    .line 202
    .line 203
    .line 204
    return-void
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 2

    .line 1
    new-instance p2, Loca;

    .line 2
    .line 3
    invoke-direct {p2, p1}, Loca;-><init>(Landroid/util/Printer;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lnxw;->e:Lnxv;

    .line 7
    .line 8
    invoke-virtual {p0}, Lnxv;->b()Ljava/util/Map;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-interface {p0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 21
    .line 22
    .line 23
    move-result p1

    .line 24
    if-eqz p1, :cond_0

    .line 25
    .line 26
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    check-cast p1, Ljava/util/Map$Entry;

    .line 31
    .line 32
    invoke-interface {p1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    check-cast v0, Lskw;

    .line 37
    .line 38
    iget-object v0, v0, Lskw;->n:Ljava/lang/String;

    .line 39
    .line 40
    invoke-virtual {p2, v0}, Loca;->println(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    new-instance v0, Loca;

    .line 44
    .line 45
    invoke-direct {v0, p2}, Loca;-><init>(Landroid/util/Printer;)V

    .line 46
    .line 47
    .line 48
    invoke-interface {p1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    check-cast p1, Landroid/content/Context;

    .line 53
    .line 54
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    invoke-virtual {v0, v1}, Loca;->println(Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    invoke-virtual {p1}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    invoke-virtual {p1}, Landroid/content/res/Configuration;->toString()Ljava/lang/String;

    .line 70
    .line 71
    .line 72
    move-result-object p1

    .line 73
    invoke-virtual {v0, p1}, Loca;->println(Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_0
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 78
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "KeyboardContextProvider"

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
