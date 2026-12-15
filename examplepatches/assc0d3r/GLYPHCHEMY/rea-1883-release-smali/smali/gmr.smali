.class public final synthetic Lgmr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field public final synthetic a:Lgmu;

.field public final synthetic b:I

.field public final synthetic c:Z

.field public final synthetic d:Ljava/lang/String;


# direct methods
.method public synthetic constructor <init>(Lgmu;IZLjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgmr;->a:Lgmu;

    .line 5
    .line 6
    iput p2, p0, Lgmr;->b:I

    .line 7
    .line 8
    iput-boolean p3, p0, Lgmr;->c:Z

    .line 9
    .line 10
    iput-object p4, p0, Lgmr;->d:Ljava/lang/String;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 11

    .line 1
    check-cast p1, Lfyv;

    .line 2
    .line 3
    invoke-virtual {p1}, Lfyv;->i()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget-boolean v1, p0, Lgmr;->c:Z

    .line 8
    .line 9
    iget-object v2, p0, Lgmr;->a:Lgmu;

    .line 10
    .line 11
    iget v3, p0, Lgmr;->b:I

    .line 12
    .line 13
    const-string v4, "bundled_emoji"

    .line 14
    .line 15
    const/4 v5, 0x1

    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    if-eqz v1, :cond_4

    .line 19
    .line 20
    iget-object v0, v2, Lgmu;->j:Ljava/util/Map;

    .line 21
    .line 22
    invoke-interface {v0, v4}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-nez v0, :cond_4

    .line 27
    .line 28
    move v1, v5

    .line 29
    :cond_0
    iget-object v0, v2, Lgmu;->l:Locc;

    .line 30
    .line 31
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 32
    .line 33
    .line 34
    move-result-object v3

    .line 35
    invoke-virtual {p1}, Lfyv;->d()Luld;

    .line 36
    .line 37
    .line 38
    move-result-object v6

    .line 39
    const-string v7, "triggerSync success: #=%s, name=%s"

    .line 40
    .line 41
    invoke-virtual {v0, v7, v3, v6}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    sget-object v0, Lgmu;->a:Lxhg;

    .line 45
    .line 46
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 47
    .line 48
    .line 49
    move-result-object v3

    .line 50
    check-cast v3, Lxhd;

    .line 51
    .line 52
    const/16 v6, 0x28b

    .line 53
    .line 54
    const-string v7, "com/google/android/apps/inputmethod/libs/expression/data/emoji/search/EmojiSuperpacksManager"

    .line 55
    .line 56
    const-string v8, "processPackSet"

    .line 57
    .line 58
    const-string v9, "EmojiSuperpacksManager.java"

    .line 59
    .line 60
    invoke-interface {v3, v7, v8, v6, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 61
    .line 62
    .line 63
    move-result-object v3

    .line 64
    check-cast v3, Lxhd;

    .line 65
    .line 66
    const-string v6, "processPackSet() : isBundled = %s"

    .line 67
    .line 68
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 69
    .line 70
    .line 71
    move-result-object v10

    .line 72
    invoke-interface {v3, v6, v10}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    iget-object v3, v2, Lgmu;->j:Ljava/util/Map;

    .line 76
    .line 77
    if-eq v5, v1, :cond_1

    .line 78
    .line 79
    const-string v4, "emoji"

    .line 80
    .line 81
    :cond_1
    invoke-interface {v3, v4, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    move-result-object v1

    .line 85
    check-cast v1, Lfyv;

    .line 86
    .line 87
    if-eqz v1, :cond_2

    .line 88
    .line 89
    invoke-virtual {v1}, Lfyv;->close()V

    .line 90
    .line 91
    .line 92
    :cond_2
    iget-object v1, v2, Lgmu;->h:Ljava/util/concurrent/atomic/AtomicReference;

    .line 93
    .line 94
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object v1

    .line 98
    check-cast v1, Ladxy;

    .line 99
    .line 100
    if-eqz v1, :cond_3

    .line 101
    .line 102
    invoke-virtual {p1}, Lfyv;->h()Ljava/util/Set;

    .line 103
    .line 104
    .line 105
    move-result-object v3

    .line 106
    invoke-interface {v3}, Ljava/util/Set;->isEmpty()Z

    .line 107
    .line 108
    .line 109
    move-result v3

    .line 110
    if-nez v3, :cond_3

    .line 111
    .line 112
    iget-object v0, v1, Ladxy;->a:Ljava/lang/Object;

    .line 113
    .line 114
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 115
    .line 116
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->u()V

    .line 117
    .line 118
    .line 119
    goto :goto_0

    .line 120
    :cond_3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 121
    .line 122
    .line 123
    move-result-object v0

    .line 124
    check-cast v0, Lxhd;

    .line 125
    .line 126
    const/16 v1, 0x298

    .line 127
    .line 128
    invoke-interface {v0, v7, v8, v1, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 129
    .line 130
    .line 131
    move-result-object v0

    .line 132
    check-cast v0, Lxhd;

    .line 133
    .line 134
    const-string v1, "processPackSet() : listener is null."

    .line 135
    .line 136
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 137
    .line 138
    .line 139
    goto :goto_0

    .line 140
    :cond_4
    iget-object v0, v2, Lgmu;->l:Locc;

    .line 141
    .line 142
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 143
    .line 144
    .line 145
    move-result-object v1

    .line 146
    invoke-virtual {p1}, Lfyv;->d()Luld;

    .line 147
    .line 148
    .line 149
    move-result-object v3

    .line 150
    const-string v4, "triggerSync empty pack set: #=%s, name=%s"

    .line 151
    .line 152
    invoke-virtual {v0, v4, v1, v3}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 153
    .line 154
    .line 155
    invoke-virtual {p1}, Lfyv;->close()V

    .line 156
    .line 157
    .line 158
    :goto_0
    iget-object p0, p0, Lgmr;->d:Ljava/lang/String;

    .line 159
    .line 160
    iget-object v0, v2, Lgmu;->k:Ljava/util/Map;

    .line 161
    .line 162
    invoke-interface {v0, p0}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 163
    .line 164
    .line 165
    return-object p1
.end method
