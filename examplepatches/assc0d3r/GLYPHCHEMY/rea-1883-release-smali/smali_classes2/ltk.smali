.class public final Lltk;
.super Lltq;
.source "PG"


# instance fields
.field final synthetic a:Landroid/content/Intent;

.field final synthetic b:Ljava/lang/ref/WeakReference;

.field final synthetic c:Lppj;


# direct methods
.method public constructor <init>(Lltn;Landroid/content/Intent;Ljava/lang/ref/WeakReference;Lppj;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lltk;->a:Landroid/content/Intent;

    .line 2
    .line 3
    iput-object p3, p0, Lltk;->b:Ljava/lang/ref/WeakReference;

    .line 4
    .line 5
    iput-object p4, p0, Lltk;->c:Lppj;

    .line 6
    .line 7
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    invoke-direct {p0}, Lltq;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final d(Lcom/google/android/gms/googlehelp/GoogleHelp;)V
    .locals 9

    .line 1
    iget-object v0, p0, Lltk;->a:Landroid/content/Intent;

    .line 2
    .line 3
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 4
    .line 5
    .line 6
    move-result-wide v5

    .line 7
    const-string v1, "EXTRA_START_TICK"

    .line 8
    .line 9
    invoke-virtual {v0, v1, v5, v6}, Landroid/content/Intent;->putExtra(Ljava/lang/String;J)Landroid/content/Intent;

    .line 10
    .line 11
    .line 12
    iget-object v1, p0, Lltk;->b:Ljava/lang/ref/WeakReference;

    .line 13
    .line 14
    invoke-virtual {v1}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    move-object v8, v1

    .line 19
    check-cast v8, Landroid/app/Activity;

    .line 20
    .line 21
    if-eqz v8, :cond_6

    .line 22
    .line 23
    iget-object v4, p0, Lltk;->c:Lppj;

    .line 24
    .line 25
    if-eqz v4, :cond_0

    .line 26
    .line 27
    invoke-virtual {v8}, Landroid/app/Activity;->getApplicationContext()Landroid/content/Context;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    const/4 p0, 0x1

    .line 32
    iput-boolean p0, p1, Lcom/google/android/gms/googlehelp/GoogleHelp;->B:Z

    .line 33
    .line 34
    new-instance v1, Lltf;

    .line 35
    .line 36
    const/4 v7, 0x1

    .line 37
    move-object v3, p1

    .line 38
    invoke-direct/range {v1 .. v7}, Lltf;-><init>(Landroid/content/Context;Lcom/google/android/gms/googlehelp/GoogleHelp;Lppj;JI)V

    .line 39
    .line 40
    .line 41
    invoke-static {v1}, Lqua;->v(Ljava/lang/Runnable;)V

    .line 42
    .line 43
    .line 44
    new-instance v1, Lltf;

    .line 45
    .line 46
    const/4 v7, 0x0

    .line 47
    invoke-direct/range {v1 .. v7}, Lltf;-><init>(Landroid/content/Context;Lcom/google/android/gms/googlehelp/GoogleHelp;Lppj;JI)V

    .line 48
    .line 49
    .line 50
    invoke-static {v1}, Lqua;->v(Ljava/lang/Runnable;)V

    .line 51
    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_0
    move-object v3, p1

    .line 55
    :goto_0
    sget p0, Llic;->b:I

    .line 56
    .line 57
    iput p0, v3, Lcom/google/android/gms/googlehelp/GoogleHelp;->z:I

    .line 58
    .line 59
    iget-object p0, v3, Lcom/google/android/gms/googlehelp/GoogleHelp;->w:Lcom/google/android/gms/googlehelp/internal/common/TogglingData;

    .line 60
    .line 61
    if-eqz p0, :cond_3

    .line 62
    .line 63
    invoke-virtual {v8}, Landroid/app/Activity;->getTitle()Ljava/lang/CharSequence;

    .line 64
    .line 65
    .line 66
    move-result-object p1

    .line 67
    invoke-interface {p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    invoke-virtual {v8}, Landroid/app/Activity;->getResources()Landroid/content/res/Resources;

    .line 72
    .line 73
    .line 74
    move-result-object v1

    .line 75
    invoke-virtual {v8}, Landroid/app/Activity;->getPackageName()Ljava/lang/String;

    .line 76
    .line 77
    .line 78
    move-result-object v2

    .line 79
    const-string v4, "action_bar"

    .line 80
    .line 81
    const-string v5, "id"

    .line 82
    .line 83
    invoke-virtual {v1, v4, v5, v2}, Landroid/content/res/Resources;->getIdentifier(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)I

    .line 84
    .line 85
    .line 86
    move-result v1

    .line 87
    if-eqz v1, :cond_2

    .line 88
    .line 89
    invoke-virtual {v8, v1}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;

    .line 90
    .line 91
    .line 92
    move-result-object v1

    .line 93
    check-cast v1, Landroid/view/ViewGroup;

    .line 94
    .line 95
    if-eqz v1, :cond_2

    .line 96
    .line 97
    const/4 v2, 0x0

    .line 98
    :goto_1
    invoke-virtual {v1}, Landroid/view/ViewGroup;->getChildCount()I

    .line 99
    .line 100
    .line 101
    move-result v4

    .line 102
    if-ge v2, v4, :cond_2

    .line 103
    .line 104
    invoke-virtual {v1, v2}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 105
    .line 106
    .line 107
    move-result-object v4

    .line 108
    instance-of v5, v4, Landroid/widget/TextView;

    .line 109
    .line 110
    if-eqz v5, :cond_1

    .line 111
    .line 112
    check-cast v4, Landroid/widget/TextView;

    .line 113
    .line 114
    invoke-virtual {v4}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;

    .line 115
    .line 116
    .line 117
    move-result-object p1

    .line 118
    invoke-interface {p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 119
    .line 120
    .line 121
    move-result-object p1

    .line 122
    goto :goto_2

    .line 123
    :cond_1
    add-int/lit8 v2, v2, 0x1

    .line 124
    .line 125
    goto :goto_1

    .line 126
    :cond_2
    :goto_2
    iput-object p1, p0, Lcom/google/android/gms/googlehelp/internal/common/TogglingData;->c:Ljava/lang/String;

    .line 127
    .line 128
    :cond_3
    const-string p0, "EXTRA_GOOGLE_HELP"

    .line 129
    .line 130
    invoke-virtual {v0, p0}, Landroid/content/Intent;->hasExtra(Ljava/lang/String;)Z

    .line 131
    .line 132
    .line 133
    move-result p1

    .line 134
    if-eqz p1, :cond_4

    .line 135
    .line 136
    invoke-virtual {v0, p0, v3}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Landroid/os/Parcelable;)Landroid/content/Intent;

    .line 137
    .line 138
    .line 139
    goto :goto_3

    .line 140
    :cond_4
    const-string p0, "EXTRA_IN_PRODUCT_HELP"

    .line 141
    .line 142
    invoke-virtual {v0, p0}, Landroid/content/Intent;->hasExtra(Ljava/lang/String;)Z

    .line 143
    .line 144
    .line 145
    move-result p1

    .line 146
    if-eqz p1, :cond_5

    .line 147
    .line 148
    sget-object p1, Lltd;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 149
    .line 150
    invoke-static {v0, p0, p1}, Llqe;->l(Landroid/content/Intent;Ljava/lang/String;Landroid/os/Parcelable$Creator;)Lloi;

    .line 151
    .line 152
    .line 153
    move-result-object p1

    .line 154
    check-cast p1, Lltd;

    .line 155
    .line 156
    iput-object v3, p1, Lltd;->a:Lcom/google/android/gms/googlehelp/GoogleHelp;

    .line 157
    .line 158
    invoke-static {p1}, Llqe;->m(Lloi;)[B

    .line 159
    .line 160
    .line 161
    move-result-object p1

    .line 162
    invoke-virtual {v0, p0, p1}, Landroid/content/Intent;->putExtra(Ljava/lang/String;[B)Landroid/content/Intent;

    .line 163
    .line 164
    .line 165
    :cond_5
    :goto_3
    new-instance p0, Lmbs;

    .line 166
    .line 167
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 168
    .line 169
    .line 170
    move-result-object p1

    .line 171
    invoke-direct {p0, p1}, Lmbs;-><init>(Landroid/os/Looper;)V

    .line 172
    .line 173
    .line 174
    new-instance p1, Lkru;

    .line 175
    .line 176
    const/16 v1, 0x11

    .line 177
    .line 178
    invoke-direct {p1, v8, v0, v1}, Lkru;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 179
    .line 180
    .line 181
    invoke-virtual {p0, p1}, Lmbs;->post(Ljava/lang/Runnable;)Z

    .line 182
    .line 183
    .line 184
    :cond_6
    return-void
.end method
