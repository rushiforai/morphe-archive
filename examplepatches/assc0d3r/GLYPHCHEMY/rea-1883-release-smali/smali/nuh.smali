.class public final synthetic Lnuh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field public final synthetic a:J

.field public final synthetic b:Lorm;

.field public final synthetic c:Lorm;

.field public final synthetic d:Lntk;

.field public final synthetic e:I


# direct methods
.method public synthetic constructor <init>(JLorm;Lorm;Lntk;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-wide p1, p0, Lnuh;->a:J

    .line 5
    .line 6
    iput-object p3, p0, Lnuh;->b:Lorm;

    .line 7
    .line 8
    iput-object p4, p0, Lnuh;->c:Lorm;

    .line 9
    .line 10
    iput-object p5, p0, Lnuh;->d:Lntk;

    .line 11
    .line 12
    iput p6, p0, Lnuh;->e:I

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    sget-object v1, Lnul;->a:Lxhg;

    .line 4
    .line 5
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 6
    .line 7
    .line 8
    move-result-wide v1

    .line 9
    iget-wide v3, v0, Lnuh;->a:J

    .line 10
    .line 11
    sub-long/2addr v1, v3

    .line 12
    invoke-static {v1, v2}, Lj$/time/Duration;->ofNanos(J)Lj$/time/Duration;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    invoke-virtual {v1}, Lj$/time/Duration;->toMillis()J

    .line 17
    .line 18
    .line 19
    move-result-wide v1

    .line 20
    iget-object v3, v0, Lnuh;->b:Lorm;

    .line 21
    .line 22
    const/4 v4, 0x0

    .line 23
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 24
    .line 25
    .line 26
    move-result-object v5

    .line 27
    invoke-virtual {v3, v5}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    check-cast v3, Ljava/lang/Integer;

    .line 32
    .line 33
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 34
    .line 35
    .line 36
    move-result v6

    .line 37
    iget-object v7, v0, Lnuh;->c:Lorm;

    .line 38
    .line 39
    invoke-virtual {v7, v5}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v5

    .line 43
    check-cast v5, Ljava/lang/Integer;

    .line 44
    .line 45
    invoke-virtual {v5}, Ljava/lang/Integer;->intValue()I

    .line 46
    .line 47
    .line 48
    move-result v7

    .line 49
    iget-object v8, v0, Lnuh;->d:Lntk;

    .line 50
    .line 51
    iget v9, v8, Lntk;->c:I

    .line 52
    .line 53
    iget v8, v8, Lntk;->d:I

    .line 54
    .line 55
    const/4 v10, 0x1

    .line 56
    if-ne v6, v9, :cond_0

    .line 57
    .line 58
    if-ne v7, v8, :cond_0

    .line 59
    .line 60
    move v11, v10

    .line 61
    goto :goto_0

    .line 62
    :cond_0
    move v11, v4

    .line 63
    :goto_0
    const-string v12, "validateEmojiKitchenDatabase"

    .line 64
    .line 65
    const-string v13, "com/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataMddDownloader"

    .line 66
    .line 67
    const-string v14, "EmojiKitchenDataMddDownloader.java"

    .line 68
    .line 69
    if-eq v6, v9, :cond_1

    .line 70
    .line 71
    sget-object v15, Lnul;->a:Lxhg;

    .line 72
    .line 73
    invoke-virtual {v15}, Lxgw;->d()Lxhu;

    .line 74
    .line 75
    .line 76
    move-result-object v15

    .line 77
    check-cast v15, Lxhd;

    .line 78
    .line 79
    move/from16 v16, v4

    .line 80
    .line 81
    const/16 v4, 0x20b

    .line 82
    .line 83
    invoke-interface {v15, v13, v12, v4, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 84
    .line 85
    .line 86
    move-result-object v4

    .line 87
    check-cast v4, Lxhd;

    .line 88
    .line 89
    const-string v15, "The number of emoji kitchen images is not the same as expected. Expected: %d, actual: %d"

    .line 90
    .line 91
    invoke-interface {v4, v15, v9, v6}, Lxhd;->z(Ljava/lang/String;II)V

    .line 92
    .line 93
    .line 94
    goto :goto_1

    .line 95
    :cond_1
    move/from16 v16, v4

    .line 96
    .line 97
    :goto_1
    if-eq v7, v8, :cond_2

    .line 98
    .line 99
    sget-object v4, Lnul;->a:Lxhg;

    .line 100
    .line 101
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 102
    .line 103
    .line 104
    move-result-object v4

    .line 105
    check-cast v4, Lxhd;

    .line 106
    .line 107
    const/16 v6, 0x211

    .line 108
    .line 109
    invoke-interface {v4, v13, v12, v6, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 110
    .line 111
    .line 112
    move-result-object v4

    .line 113
    check-cast v4, Lxhd;

    .line 114
    .line 115
    const-string v6, "The number of animated emoji images is not the same as expected. Expected: %d, actual: %d"

    .line 116
    .line 117
    invoke-interface {v4, v6, v8, v7}, Lxhd;->z(Ljava/lang/String;II)V

    .line 118
    .line 119
    .line 120
    :cond_2
    iget v0, v0, Lnuh;->e:I

    .line 121
    .line 122
    sget-object v4, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->m:Locc;

    .line 123
    .line 124
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 125
    .line 126
    .line 127
    move-result-object v0

    .line 128
    invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 129
    .line 130
    .line 131
    move-result-object v1

    .line 132
    invoke-static {v11}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 133
    .line 134
    .line 135
    move-result-object v2

    .line 136
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 137
    .line 138
    .line 139
    move-result-object v6

    .line 140
    const/4 v7, 0x5

    .line 141
    new-array v7, v7, [Ljava/lang/Object;

    .line 142
    .line 143
    const/4 v9, 0x2

    .line 144
    aput-object v6, v7, v9

    .line 145
    .line 146
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 147
    .line 148
    .line 149
    move-result-object v6

    .line 150
    aput-object v2, v7, v16

    .line 151
    .line 152
    aput-object v3, v7, v10

    .line 153
    .line 154
    const/4 v3, 0x3

    .line 155
    aput-object v5, v7, v3

    .line 156
    .line 157
    const/4 v3, 0x4

    .line 158
    aput-object v6, v7, v3

    .line 159
    .line 160
    const-string v3, "Validated database (dataVersion=%d) in %d ms: valid=%s (ekImages=%d/%d, aeImages=%d/%d)."

    .line 161
    .line 162
    invoke-virtual {v4, v3, v0, v1, v7}, Locc;->d(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 163
    .line 164
    .line 165
    return-object v2
.end method
