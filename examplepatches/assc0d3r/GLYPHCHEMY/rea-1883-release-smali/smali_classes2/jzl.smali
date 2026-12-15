.class public final Ljzl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# instance fields
.field public final a:Lskw;

.field public final b:Ljzi;

.field public volatile c:Lfyw;

.field final synthetic d:Ljzn;

.field private final e:Lulo;

.field private final f:Ljava/lang/String;

.field private volatile g:Z


# direct methods
.method public constructor <init>(Ljzn;Lulo;)V
    .locals 2

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljzl;->d:Ljzn;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    const/4 p1, 0x0

    .line 10
    iput-object p1, p0, Ljzl;->c:Lfyw;

    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    iput-boolean v0, p0, Ljzl;->g:Z

    .line 14
    .line 15
    iput-object p2, p0, Ljzl;->e:Lulo;

    .line 16
    .line 17
    invoke-static {p2}, Lkvl;->L(Lulo;)Lskw;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    if-nez v0, :cond_0

    .line 22
    .line 23
    sget-object v0, Lskw;->d:Lskw;

    .line 24
    .line 25
    :cond_0
    iput-object v0, p0, Ljzl;->a:Lskw;

    .line 26
    .line 27
    invoke-static {p2}, Lkvl;->K(Lulo;)Ljzi;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    iput-object v0, p0, Ljzl;->b:Ljzi;

    .line 32
    .line 33
    invoke-virtual {p2}, Lulo;->n()Lukc;

    .line 34
    .line 35
    .line 36
    move-result-object p2

    .line 37
    const-string v0, "subtype"

    .line 38
    .line 39
    const-string v1, ""

    .line 40
    .line 41
    invoke-virtual {p2, v0, v1}, Lukc;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object p2

    .line 45
    const/4 v0, 0x1

    .line 46
    invoke-static {p2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 47
    .line 48
    .line 49
    move-result v1

    .line 50
    if-eq v0, v1, :cond_1

    .line 51
    .line 52
    move-object p1, p2

    .line 53
    :cond_1
    iput-object p1, p0, Ljzl;->f:Ljava/lang/String;

    .line 54
    .line 55
    return-void
.end method


# virtual methods
.method final a()Ljava/lang/String;
    .locals 3

    .line 1
    sget-object v0, Ljzi;->a:Ljzi;

    .line 2
    .line 3
    iget-object v0, p0, Ljzl;->b:Ljzi;

    .line 4
    .line 5
    invoke-virtual {v0}, Ljzi;->ordinal()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    const/4 v1, 0x1

    .line 10
    if-eq v0, v1, :cond_4

    .line 11
    .line 12
    const/4 v1, 0x2

    .line 13
    const-string v2, "translation_model.pb"

    .line 14
    .line 15
    if-eq v0, v1, :cond_3

    .line 16
    .line 17
    const/4 v1, 0x3

    .line 18
    if-eq v0, v1, :cond_1

    .line 19
    .line 20
    const/4 v1, 0x4

    .line 21
    if-eq v0, v1, :cond_0

    .line 22
    .line 23
    const/4 v1, 0x5

    .line 24
    if-ne v0, v1, :cond_2

    .line 25
    .line 26
    new-instance v0, Ljava/io/File;

    .line 27
    .line 28
    iget-object p0, p0, Ljzl;->c:Lfyw;

    .line 29
    .line 30
    invoke-virtual {p0}, Lfyw;->b()Ljava/io/File;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    const-string v1, "language_model.tflite"

    .line 35
    .line 36
    invoke-direct {v0, p0, v1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    invoke-virtual {v0}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    return-object p0

    .line 44
    :cond_0
    new-instance v0, Ljava/io/File;

    .line 45
    .line 46
    iget-object p0, p0, Ljzl;->c:Lfyw;

    .line 47
    .line 48
    invoke-virtual {p0}, Lfyw;->b()Ljava/io/File;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    const-string v1, "post_processor_config.binarypb"

    .line 53
    .line 54
    invoke-direct {v0, p0, v1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    invoke-virtual {v0}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    goto :goto_2

    .line 62
    :cond_1
    iget-object v0, p0, Ljzl;->f:Ljava/lang/String;

    .line 63
    .line 64
    if-eqz v0, :cond_2

    .line 65
    .line 66
    invoke-virtual {v0}, Ljava/lang/String;->hashCode()I

    .line 67
    .line 68
    .line 69
    move-result v1

    .line 70
    sparse-switch v1, :sswitch_data_0

    .line 71
    .line 72
    .line 73
    goto :goto_1

    .line 74
    :sswitch_0
    const-string v1, "gemma_odml"

    .line 75
    .line 76
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 77
    .line 78
    .line 79
    move-result v0

    .line 80
    if-eqz v0, :cond_2

    .line 81
    .line 82
    goto :goto_0

    .line 83
    :sswitch_1
    const-string v1, "edit"

    .line 84
    .line 85
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 86
    .line 87
    .line 88
    move-result v0

    .line 89
    if-eqz v0, :cond_2

    .line 90
    .line 91
    new-instance v0, Ljava/io/File;

    .line 92
    .line 93
    iget-object p0, p0, Ljzl;->c:Lfyw;

    .line 94
    .line 95
    invoke-virtual {p0}, Lfyw;->b()Ljava/io/File;

    .line 96
    .line 97
    .line 98
    move-result-object p0

    .line 99
    invoke-direct {v0, p0, v2}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    invoke-virtual {v0}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    goto :goto_2

    .line 107
    :sswitch_2
    const-string v1, "ulm_odml"

    .line 108
    .line 109
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 110
    .line 111
    .line 112
    move-result v0

    .line 113
    if-eqz v0, :cond_2

    .line 114
    .line 115
    new-instance v0, Ljava/io/File;

    .line 116
    .line 117
    iget-object p0, p0, Ljzl;->c:Lfyw;

    .line 118
    .line 119
    invoke-virtual {p0}, Lfyw;->b()Ljava/io/File;

    .line 120
    .line 121
    .line 122
    move-result-object p0

    .line 123
    const-string v1, "model.tflite"

    .line 124
    .line 125
    invoke-direct {v0, p0, v1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    invoke-virtual {v0}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 129
    .line 130
    .line 131
    move-result-object p0

    .line 132
    goto :goto_2

    .line 133
    :sswitch_3
    const-string v1, "ulm_ggml"

    .line 134
    .line 135
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 136
    .line 137
    .line 138
    move-result v0

    .line 139
    if-eqz v0, :cond_2

    .line 140
    .line 141
    :goto_0
    iget-object p0, p0, Ljzl;->c:Lfyw;

    .line 142
    .line 143
    invoke-virtual {p0}, Lfyw;->b()Ljava/io/File;

    .line 144
    .line 145
    .line 146
    move-result-object p0

    .line 147
    invoke-virtual {p0}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 148
    .line 149
    .line 150
    move-result-object p0

    .line 151
    goto :goto_2

    .line 152
    :cond_2
    :goto_1
    const-string p0, ""

    .line 153
    .line 154
    goto :goto_2

    .line 155
    :cond_3
    new-instance v0, Ljava/io/File;

    .line 156
    .line 157
    iget-object p0, p0, Ljzl;->c:Lfyw;

    .line 158
    .line 159
    invoke-virtual {p0}, Lfyw;->b()Ljava/io/File;

    .line 160
    .line 161
    .line 162
    move-result-object p0

    .line 163
    invoke-direct {v0, p0, v2}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 164
    .line 165
    .line 166
    invoke-virtual {v0}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 167
    .line 168
    .line 169
    move-result-object p0

    .line 170
    goto :goto_2

    .line 171
    :cond_4
    iget-object p0, p0, Ljzl;->c:Lfyw;

    .line 172
    .line 173
    invoke-virtual {p0}, Lfyw;->b()Ljava/io/File;

    .line 174
    .line 175
    .line 176
    move-result-object p0

    .line 177
    invoke-virtual {p0}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 178
    .line 179
    .line 180
    move-result-object p0

    .line 181
    :goto_2
    return-object p0

    .line 182
    nop

    .line 183
    :sswitch_data_0
    .sparse-switch
        -0x758a2798 -> :sswitch_3
        -0x75868fe3 -> :sswitch_2
        0x2f6e0a -> :sswitch_1
        0x34686bd0 -> :sswitch_0
    .end sparse-switch
.end method

.method final b()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Ljzl;->e:Lulo;

    .line 2
    .line 3
    invoke-virtual {p0}, Lulo;->i()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final c()Ljava/lang/String;
    .locals 9

    .line 1
    iget-boolean v0, p0, Ljzl;->g:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    iget-object v0, p0, Ljzl;->c:Lfyw;

    .line 12
    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    invoke-virtual {p0}, Ljzl;->a()Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    goto :goto_0

    .line 24
    :cond_1
    iget-object v0, p0, Ljzl;->d:Ljzn;

    .line 25
    .line 26
    invoke-virtual {p0}, Ljzl;->b()Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    iget-object v0, v0, Ljzn;->g:Ljzq;

    .line 31
    .line 32
    iget-object v3, v0, Ljzq;->d:Lfza;

    .line 33
    .line 34
    iget-object v4, v0, Ljzq;->c:Ljava/lang/String;

    .line 35
    .line 36
    invoke-interface {v3, v4}, Lfza;->f(Ljava/lang/String;)Lycb;

    .line 37
    .line 38
    .line 39
    move-result-object v3

    .line 40
    new-instance v4, Lied;

    .line 41
    .line 42
    const/16 v5, 0x10

    .line 43
    .line 44
    invoke-direct {v4, v2, v5}, Lied;-><init>(Ljava/lang/Object;I)V

    .line 45
    .line 46
    .line 47
    iget-object v0, v0, Ljzq;->e:Ljava/util/concurrent/ExecutorService;

    .line 48
    .line 49
    invoke-static {v3, v4, v0}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    new-instance v2, Ljzj;

    .line 58
    .line 59
    const/4 v3, 0x3

    .line 60
    invoke-direct {v2, p0, v3}, Ljzj;-><init>(Ljava/lang/Object;I)V

    .line 61
    .line 62
    .line 63
    sget-object p0, Lyav;->a:Lyav;

    .line 64
    .line 65
    invoke-virtual {v0, v2, p0}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    new-instance v2, Ljtz;

    .line 70
    .line 71
    const/16 v3, 0xf

    .line 72
    .line 73
    invoke-direct {v2, v3}, Ljtz;-><init>(I)V

    .line 74
    .line 75
    .line 76
    const-class v3, Ljava/lang/Throwable;

    .line 77
    .line 78
    invoke-virtual {v0, v3, v2, p0}, Lybv;->t(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    :goto_0
    :try_start_0
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 83
    .line 84
    const-wide/16 v2, 0x64

    .line 85
    .line 86
    invoke-interface {p0, v2, v3, v0}, Lycb;->get(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    check-cast p0, Ljava/lang/String;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 91
    .line 92
    move-object v1, p0

    .line 93
    goto :goto_1

    .line 94
    :catch_0
    move-exception v0

    .line 95
    move-object p0, v0

    .line 96
    move-object v8, p0

    .line 97
    sget-object p0, Ljzn;->a:Lxhg;

    .line 98
    .line 99
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 100
    .line 101
    .line 102
    move-result-object v2

    .line 103
    const/16 v6, 0xc9

    .line 104
    .line 105
    const-string v7, "SpellCheckerDataManager.java"

    .line 106
    .line 107
    const-string v3, "Failed to get model path."

    .line 108
    .line 109
    const-string v4, "com/google/android/apps/inputmethod/libs/spellchecker/superpacks/SpellCheckerDataManager$DataModel"

    .line 110
    .line 111
    const-string v5, "getModelAbsolutePath"

    .line 112
    .line 113
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 114
    .line 115
    .line 116
    :goto_1
    return-object v1
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-object v0, p0, Ljzl;->c:Lfyw;

    .line 2
    .line 3
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x1

    .line 7
    iput-boolean v0, p0, Ljzl;->g:Z

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Ljzl;->c:Lfyw;

    .line 11
    .line 12
    return-void
.end method
