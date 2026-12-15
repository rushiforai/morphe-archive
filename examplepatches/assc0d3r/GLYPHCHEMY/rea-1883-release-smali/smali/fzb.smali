.class public final synthetic Lfzb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwrm;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lfzb;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    iget p0, p0, Lfzb;->$cid:I

    .line 2
    .line 3
    const/16 v0, 0xd

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    const/4 v2, 0x1

    .line 7
    packed-switch p0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    check-cast p1, Ljava/lang/Integer;

    .line 11
    .line 12
    sget p0, Lunb;->n:I

    .line 13
    .line 14
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 15
    .line 16
    .line 17
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    if-lez p0, :cond_6

    .line 22
    .line 23
    goto/16 :goto_5

    .line 24
    .line 25
    :pswitch_0
    check-cast p1, Lpgt;

    .line 26
    .line 27
    iget-boolean v1, p1, Lpgt;->f:Z

    .line 28
    .line 29
    return v1

    .line 30
    :pswitch_1
    check-cast p1, Loki;

    .line 31
    .line 32
    iget-boolean v1, p1, Loki;->l:Z

    .line 33
    .line 34
    return v1

    .line 35
    :pswitch_2
    check-cast p1, Loeq;

    .line 36
    .line 37
    iget p0, p1, Loeq;->b:I

    .line 38
    .line 39
    if-ne p0, v2, :cond_6

    .line 40
    .line 41
    goto/16 :goto_5

    .line 42
    .line 43
    :pswitch_3
    check-cast p1, Loeq;

    .line 44
    .line 45
    iget p0, p1, Loeq;->b:I

    .line 46
    .line 47
    const/4 p1, 0x2

    .line 48
    if-ne p0, p1, :cond_6

    .line 49
    .line 50
    goto/16 :goto_5

    .line 51
    .line 52
    :pswitch_4
    check-cast p1, Loeq;

    .line 53
    .line 54
    iget p0, p1, Loeq;->b:I

    .line 55
    .line 56
    if-ne p0, v2, :cond_6

    .line 57
    .line 58
    goto/16 :goto_5

    .line 59
    .line 60
    :pswitch_5
    check-cast p1, Ljava/lang/String;

    .line 61
    .line 62
    const-string p0, "dynamic_language."

    .line 63
    .line 64
    invoke-virtual {p1, p0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 65
    .line 66
    .line 67
    move-result v1

    .line 68
    return v1

    .line 69
    :pswitch_6
    check-cast p1, Lufm;

    .line 70
    .line 71
    iget p0, p1, Lufm;->c:I

    .line 72
    .line 73
    if-ne p0, v0, :cond_6

    .line 74
    .line 75
    if-ne p0, v0, :cond_0

    .line 76
    .line 77
    iget-object p0, p1, Lufm;->d:Ljava/lang/Object;

    .line 78
    .line 79
    check-cast p0, Lufi;

    .line 80
    .line 81
    goto :goto_0

    .line 82
    :cond_0
    sget-object p0, Lufi;->a:Lufi;

    .line 83
    .line 84
    :goto_0
    iget-object p0, p0, Lufi;->e:Ljava/lang/String;

    .line 85
    .line 86
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    .line 87
    .line 88
    .line 89
    move-result p0

    .line 90
    if-nez p0, :cond_5

    .line 91
    .line 92
    iget p0, p1, Lufm;->c:I

    .line 93
    .line 94
    if-ne p0, v0, :cond_1

    .line 95
    .line 96
    iget-object p0, p1, Lufm;->d:Ljava/lang/Object;

    .line 97
    .line 98
    check-cast p0, Lufi;

    .line 99
    .line 100
    goto :goto_1

    .line 101
    :cond_1
    sget-object p0, Lufi;->a:Lufi;

    .line 102
    .line 103
    :goto_1
    iget-object p0, p0, Lufi;->d:Ljava/lang/String;

    .line 104
    .line 105
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    .line 106
    .line 107
    .line 108
    move-result p0

    .line 109
    if-eqz p0, :cond_5

    .line 110
    .line 111
    iget p0, p1, Lufm;->c:I

    .line 112
    .line 113
    if-ne p0, v0, :cond_2

    .line 114
    .line 115
    iget-object p0, p1, Lufm;->d:Ljava/lang/Object;

    .line 116
    .line 117
    check-cast p0, Lufi;

    .line 118
    .line 119
    goto :goto_2

    .line 120
    :cond_2
    sget-object p0, Lufi;->a:Lufi;

    .line 121
    .line 122
    :goto_2
    iget-object p0, p0, Lufi;->h:Laaxu;

    .line 123
    .line 124
    invoke-interface {p0}, Ljava/util/List;->isEmpty()Z

    .line 125
    .line 126
    .line 127
    move-result p0

    .line 128
    if-eqz p0, :cond_6

    .line 129
    .line 130
    iget p0, p1, Lufm;->c:I

    .line 131
    .line 132
    if-ne p0, v0, :cond_3

    .line 133
    .line 134
    iget-object p0, p1, Lufm;->d:Ljava/lang/Object;

    .line 135
    .line 136
    check-cast p0, Lufi;

    .line 137
    .line 138
    goto :goto_3

    .line 139
    :cond_3
    sget-object p0, Lufi;->a:Lufi;

    .line 140
    .line 141
    :goto_3
    iget-object p0, p0, Lufi;->g:Ljava/lang/String;

    .line 142
    .line 143
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    .line 144
    .line 145
    .line 146
    move-result p0

    .line 147
    if-nez p0, :cond_5

    .line 148
    .line 149
    goto :goto_6

    .line 150
    :pswitch_7
    check-cast p1, Lufm;

    .line 151
    .line 152
    iget p0, p1, Lufm;->c:I

    .line 153
    .line 154
    if-ne p0, v0, :cond_4

    .line 155
    .line 156
    iget-object p0, p1, Lufm;->d:Ljava/lang/Object;

    .line 157
    .line 158
    check-cast p0, Lufi;

    .line 159
    .line 160
    goto :goto_4

    .line 161
    :cond_4
    sget-object p0, Lufi;->a:Lufi;

    .line 162
    .line 163
    :goto_4
    iget-object p0, p0, Lufi;->d:Ljava/lang/String;

    .line 164
    .line 165
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    .line 166
    .line 167
    .line 168
    move-result p0

    .line 169
    if-nez p0, :cond_6

    .line 170
    .line 171
    goto :goto_5

    .line 172
    :pswitch_8
    check-cast p1, Ljava/util/Map$Entry;

    .line 173
    .line 174
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/expression/contentcache/ContentDownloadWorker;->d:Lxhg;

    .line 175
    .line 176
    sget-object p0, Lskp;->b:Lskp;

    .line 177
    .line 178
    invoke-interface {p1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 179
    .line 180
    .line 181
    move-result-object p1

    .line 182
    check-cast p1, Lozf;

    .line 183
    .line 184
    invoke-virtual {p1}, Lozf;->r()Ljava/io/File;

    .line 185
    .line 186
    .line 187
    move-result-object p1

    .line 188
    invoke-virtual {p0, p1}, Lskp;->f(Ljava/io/File;)Z

    .line 189
    .line 190
    .line 191
    move-result v1

    .line 192
    goto :goto_6

    .line 193
    :pswitch_9
    check-cast p1, Lorm;

    .line 194
    .line 195
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/expression/contentcache/ContentDownloadWorker;->d:Lxhg;

    .line 196
    .line 197
    invoke-static {p1}, Lory;->e(Ljava/util/concurrent/Future;)Z

    .line 198
    .line 199
    .line 200
    move-result p0

    .line 201
    if-nez p0, :cond_6

    .line 202
    .line 203
    goto :goto_5

    .line 204
    :pswitch_a
    check-cast p1, Lukl;

    .line 205
    .line 206
    invoke-virtual {p1}, Lukl;->b()Z

    .line 207
    .line 208
    .line 209
    move-result v1

    .line 210
    goto :goto_6

    .line 211
    :pswitch_b
    check-cast p1, Lukl;

    .line 212
    .line 213
    sget-object p0, Lfzq;->d:Lxhg;

    .line 214
    .line 215
    invoke-virtual {p1}, Lukl;->b()Z

    .line 216
    .line 217
    .line 218
    move-result p0

    .line 219
    if-nez p0, :cond_6

    .line 220
    .line 221
    :cond_5
    :goto_5
    move v1, v2

    .line 222
    :cond_6
    :goto_6
    return v1

    .line 223
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
