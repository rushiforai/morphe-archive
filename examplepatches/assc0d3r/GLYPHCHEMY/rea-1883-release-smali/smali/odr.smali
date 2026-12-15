.class public final synthetic Lodr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field public final synthetic a:Lodt;

.field public final synthetic b:I

.field public final synthetic c:Lohs;

.field public final synthetic d:Ljava/lang/String;

.field public final synthetic e:Lyce;


# direct methods
.method public synthetic constructor <init>(Lodt;ILohs;Ljava/lang/String;Lyce;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lodr;->a:Lodt;

    .line 5
    .line 6
    iput p2, p0, Lodr;->b:I

    .line 7
    .line 8
    iput-object p3, p0, Lodr;->c:Lohs;

    .line 9
    .line 10
    iput-object p4, p0, Lodr;->d:Ljava/lang/String;

    .line 11
    .line 12
    iput-object p5, p0, Lodr;->e:Lyce;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 11

    .line 1
    iget-object v0, p0, Lodr;->a:Lodt;

    .line 2
    .line 3
    iget v1, p0, Lodr;->b:I

    .line 4
    .line 5
    iget-object v2, p0, Lodr;->c:Lohs;

    .line 6
    .line 7
    iget-object v5, p0, Lodr;->d:Ljava/lang/String;

    .line 8
    .line 9
    iget-object p0, p0, Lodr;->e:Lyce;

    .line 10
    .line 11
    check-cast p1, Lwyx;

    .line 12
    .line 13
    if-eqz p1, :cond_0

    .line 14
    .line 15
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 16
    .line 17
    .line 18
    move-result v3

    .line 19
    if-eqz v3, :cond_6

    .line 20
    .line 21
    :cond_0
    :try_start_0
    iget-object p1, v0, Lodt;->c:Landroid/content/Context;

    .line 22
    .line 23
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    invoke-virtual {p1, v1}, Landroid/content/res/Resources;->openRawResource(I)Ljava/io/InputStream;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    invoke-static {p1}, Lodt;->c(Ljava/io/InputStream;)Lwyx;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    invoke-static {}, Loia;->a()Loia;

    .line 36
    .line 37
    .line 38
    new-instance v1, Lwys;

    .line 39
    .line 40
    const/4 v3, 0x4

    .line 41
    invoke-direct {v1, v3}, Lwym;-><init>(I)V

    .line 42
    .line 43
    .line 44
    const/4 v3, 0x0

    .line 45
    invoke-virtual {p1, v3}, Lwyx;->E(I)Lxfp;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 50
    .line 51
    .line 52
    move-result v4

    .line 53
    if-eqz v4, :cond_5

    .line 54
    .line 55
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v4

    .line 59
    check-cast v4, Loea;

    .line 60
    .line 61
    iget-object v6, v4, Loea;->b:Lwyx;

    .line 62
    .line 63
    invoke-static {v6, v2}, Loia;->c(Lwyx;Lohs;)Lwyx;

    .line 64
    .line 65
    .line 66
    move-result-object v6

    .line 67
    iget-object v4, v4, Loea;->a:Ljava/lang/String;

    .line 68
    .line 69
    sget-object v7, Loia;->d:Ljava/lang/ThreadLocal;

    .line 70
    .line 71
    invoke-virtual {v7}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object v7

    .line 75
    check-cast v7, Lohx;

    .line 76
    .line 77
    invoke-static {v7, v4, v2}, Loia;->b(Lohx;Ljava/lang/String;Lohs;)Z

    .line 78
    .line 79
    .line 80
    move-result v7

    .line 81
    const/4 v8, 0x1

    .line 82
    if-eqz v7, :cond_2

    .line 83
    .line 84
    new-instance v7, Loea;

    .line 85
    .line 86
    move-object v9, v6

    .line 87
    check-cast v9, Lxed;

    .line 88
    .line 89
    iget v9, v9, Lxed;->d:I

    .line 90
    .line 91
    if-ne v9, v8, :cond_1

    .line 92
    .line 93
    sget-object v6, Lxed;->a:Lwyx;

    .line 94
    .line 95
    :cond_1
    invoke-direct {v7, v4, v6}, Loea;-><init>(Ljava/lang/String;Lwyx;)V

    .line 96
    .line 97
    .line 98
    invoke-virtual {v1, v7}, Lwys;->h(Ljava/lang/Object;)V

    .line 99
    .line 100
    .line 101
    goto :goto_1

    .line 102
    :cond_2
    move-object v4, v6

    .line 103
    check-cast v4, Lxed;

    .line 104
    .line 105
    iget v4, v4, Lxed;->d:I

    .line 106
    .line 107
    if-lez v4, :cond_4

    .line 108
    .line 109
    new-instance v7, Loea;

    .line 110
    .line 111
    invoke-virtual {v6, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    move-result-object v9

    .line 115
    check-cast v9, Ljava/lang/String;

    .line 116
    .line 117
    if-ne v4, v8, :cond_3

    .line 118
    .line 119
    sget-object v6, Lxed;->a:Lwyx;

    .line 120
    .line 121
    :cond_3
    invoke-direct {v7, v9, v6}, Loea;-><init>(Ljava/lang/String;Lwyx;)V

    .line 122
    .line 123
    .line 124
    invoke-virtual {v1, v7}, Lwys;->h(Ljava/lang/Object;)V

    .line 125
    .line 126
    .line 127
    :cond_4
    :goto_1
    goto :goto_0

    .line 128
    :cond_5
    invoke-virtual {v1}, Lwys;->g()Lwyx;

    .line 129
    .line 130
    .line 131
    move-result-object p1

    .line 132
    iget-object v0, v0, Lodt;->d:Lnja;

    .line 133
    .line 134
    invoke-virtual {v0, v5, p1, p0}, Lnja;->c(Ljava/lang/String;Ljava/lang/Object;Lyce;)Lycb;
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 135
    .line 136
    .line 137
    goto :goto_2

    .line 138
    :catch_0
    move-exception v0

    .line 139
    move-object p0, v0

    .line 140
    move-object v10, p0

    .line 141
    sget-object p0, Lodt;->a:Lxhg;

    .line 142
    .line 143
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 144
    .line 145
    .line 146
    move-result-object v3

    .line 147
    const/16 v8, 0xed

    .line 148
    .line 149
    const-string v9, "BundledEmojiListLoader.java"

    .line 150
    .line 151
    const-string v4, "error save to emoji cache file: %s"

    .line 152
    .line 153
    const-string v6, "com/google/android/libraries/inputmethod/emoji/data/BundledEmojiListLoader"

    .line 154
    .line 155
    const-string v7, "loadFromFile"

    .line 156
    .line 157
    invoke-static/range {v3 .. v10}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 158
    .line 159
    .line 160
    sget-object p1, Lxed;->a:Lwyx;

    .line 161
    .line 162
    :cond_6
    :goto_2
    return-object p1
.end method
