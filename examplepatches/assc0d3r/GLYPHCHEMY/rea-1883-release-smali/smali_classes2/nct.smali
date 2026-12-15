.class public final Lnct;
.super Lnr;
.source "PG"


# instance fields
.field final synthetic a:Lncu;


# direct methods
.method public constructor <init>(Lncu;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lnct;->a:Lncu;

    .line 2
    .line 3
    invoke-direct {p0}, Lnr;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(ILnv;Ljava/lang/Object;)V
    .locals 7

    .line 1
    iget-object v0, p0, Lnct;->a:Lncu;

    .line 2
    .line 3
    iget-object v1, v0, Lncu;->b:Landroid/content/Context;

    .line 4
    .line 5
    invoke-virtual {p2, v1, p3}, Lnv;->c(Landroid/content/Context;Ljava/lang/Object;)Lsl;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    if-eqz v2, :cond_0

    .line 10
    .line 11
    iget-object p2, v0, Lncu;->c:Ljava/util/concurrent/Executor;

    .line 12
    .line 13
    new-instance p3, Lmp;

    .line 14
    .line 15
    const/16 v0, 0x12

    .line 16
    .line 17
    invoke-direct {p3, p0, p1, v2, v0}, Lmp;-><init>(Ljava/lang/Object;ILjava/lang/Object;I)V

    .line 18
    .line 19
    .line 20
    invoke-interface {p2, p3}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 21
    .line 22
    .line 23
    return-void

    .line 24
    :cond_0
    invoke-virtual {p2, v1, p3}, Lnv;->a(Landroid/content/Context;Ljava/lang/Object;)Landroid/content/Intent;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    invoke-static {v1, v2}, Lpna;->a(Landroid/content/Context;Landroid/content/Intent;)Z

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    const/4 v3, 0x0

    .line 33
    if-nez v2, :cond_1

    .line 34
    .line 35
    sget-object p3, Lncu;->a:Lxhg;

    .line 36
    .line 37
    invoke-virtual {p3}, Lxgw;->d()Lxhu;

    .line 38
    .line 39
    .line 40
    move-result-object p3

    .line 41
    const/16 v1, 0x4c

    .line 42
    .line 43
    const-string v2, "KeyboardActivityResultRegistry.kt"

    .line 44
    .line 45
    const-string v4, "com/google/android/libraries/inputmethod/activitytransition/KeyboardActivityResultRegistry$registry$<anonymous>"

    .line 46
    .line 47
    const-string v5, "onLaunch"

    .line 48
    .line 49
    invoke-interface {p3, v4, v5, v1, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object p3

    .line 53
    check-cast p3, Lxhd;

    .line 54
    .line 55
    const-string v1, "start activity is not valid for %s"

    .line 56
    .line 57
    invoke-interface {p3, v1, p2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    iget-object p2, v0, Lncu;->c:Ljava/util/concurrent/Executor;

    .line 61
    .line 62
    new-instance p3, Lncs;

    .line 63
    .line 64
    invoke-direct {p3, p0, p1, v3}, Lncs;-><init>(Ljava/lang/Object;II)V

    .line 65
    .line 66
    .line 67
    invoke-interface {p2, p3}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 68
    .line 69
    .line 70
    goto :goto_0

    .line 71
    :cond_1
    invoke-static {}, Lpmj;->a()Landroid/view/inputmethod/EditorInfo;

    .line 72
    .line 73
    .line 74
    move-result-object v2

    .line 75
    if-nez v2, :cond_2

    .line 76
    .line 77
    sget-object v2, Lodi;->a:Landroid/view/inputmethod/EditorInfo;

    .line 78
    .line 79
    const-string v4, "DUMMY_EDITOR_INFO"

    .line 80
    .line 81
    invoke-static {v2, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    :cond_2
    new-instance v4, Landroid/content/Intent;

    .line 85
    .line 86
    invoke-direct {v4}, Landroid/content/Intent;-><init>()V

    .line 87
    .line 88
    .line 89
    const-class v5, Lcom/google/android/libraries/inputmethod/activitytransition/KeyboardActivityResultTrampolineActivity;

    .line 90
    .line 91
    new-instance v6, Landroid/content/ComponentName;

    .line 92
    .line 93
    invoke-direct {v6, v1, v5}, Landroid/content/ComponentName;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 94
    .line 95
    .line 96
    invoke-virtual {v4, v6}, Landroid/content/Intent;->setComponent(Landroid/content/ComponentName;)Landroid/content/Intent;

    .line 97
    .line 98
    .line 99
    const-string v5, "EXTRA_REQUEST_CODE"

    .line 100
    .line 101
    invoke-virtual {v4, v5, p1}, Landroid/content/Intent;->putExtra(Ljava/lang/String;I)Landroid/content/Intent;

    .line 102
    .line 103
    .line 104
    invoke-static {v4, v2}, Lncx;->a(Landroid/content/Intent;Landroid/view/inputmethod/EditorInfo;)V

    .line 105
    .line 106
    .line 107
    const/high16 v2, 0x10000000

    .line 108
    .line 109
    invoke-virtual {v4, v2}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 110
    .line 111
    .line 112
    const v2, 0x8000

    .line 113
    .line 114
    .line 115
    invoke-virtual {v4, v2}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 116
    .line 117
    .line 118
    const/high16 v2, 0x800000

    .line 119
    .line 120
    invoke-virtual {v4, v2}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 121
    .line 122
    .line 123
    const/high16 v2, 0x10000

    .line 124
    .line 125
    invoke-virtual {v4, v2}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 126
    .line 127
    .line 128
    iget-object v2, v0, Lncu;->d:Ljava/util/Map;

    .line 129
    .line 130
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 131
    .line 132
    .line 133
    move-result-object v5

    .line 134
    new-instance v6, Lncr;

    .line 135
    .line 136
    invoke-direct {v6, p2, p3}, Lncr;-><init>(Lnv;Ljava/lang/Object;)V

    .line 137
    .line 138
    .line 139
    invoke-interface {v2, v5, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 140
    .line 141
    .line 142
    invoke-static {v1, v3, v3}, Landroid/app/ActivityOptions;->makeCustomAnimation(Landroid/content/Context;II)Landroid/app/ActivityOptions;

    .line 143
    .line 144
    .line 145
    move-result-object p2

    .line 146
    invoke-virtual {p2}, Landroid/app/ActivityOptions;->toBundle()Landroid/os/Bundle;

    .line 147
    .line 148
    .line 149
    move-result-object p2

    .line 150
    invoke-static {v1, v4, p2}, Lpmv;->a(Landroid/content/Context;Landroid/content/Intent;Landroid/os/Bundle;)Z

    .line 151
    .line 152
    .line 153
    move-result p2

    .line 154
    if-nez p2, :cond_3

    .line 155
    .line 156
    invoke-interface {v2, v5}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 157
    .line 158
    .line 159
    iget-object p2, v0, Lncu;->c:Ljava/util/concurrent/Executor;

    .line 160
    .line 161
    new-instance p3, Lncs;

    .line 162
    .line 163
    const/4 v0, 0x2

    .line 164
    invoke-direct {p3, p0, p1, v0}, Lncs;-><init>(Ljava/lang/Object;II)V

    .line 165
    .line 166
    .line 167
    invoke-interface {p2, p3}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 168
    .line 169
    .line 170
    :cond_3
    :goto_0
    return-void
.end method
