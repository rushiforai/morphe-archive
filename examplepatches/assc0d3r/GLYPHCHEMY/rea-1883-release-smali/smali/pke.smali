.class final Lpke;
.super Lqco;
.source "PG"


# instance fields
.field final synthetic a:Lpki;


# direct methods
.method public constructor <init>(Lpki;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpke;->a:Lpki;

    .line 5
    .line 6
    invoke-direct {p0}, Lqco;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(I)V
    .locals 8

    .line 1
    sget-object v0, Lpki;->e:Locc;

    .line 2
    .line 3
    const-string v1, "onTrimMemory(), level=%s"

    .line 4
    .line 5
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    invoke-virtual {v0, v1, v2}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Lpke;->a:Lpki;

    .line 13
    .line 14
    iget-object v0, p0, Lpki;->j:Lppu;

    .line 15
    .line 16
    iget-object v1, v0, Lppu;->a:Ljava/util/Map;

    .line 17
    .line 18
    new-instance v2, Ljava/util/ArrayList;

    .line 19
    .line 20
    invoke-interface {v1}, Ljava/util/Map;->size()I

    .line 21
    .line 22
    .line 23
    move-result v3

    .line 24
    invoke-direct {v2, v3}, Ljava/util/ArrayList;-><init>(I)V

    .line 25
    .line 26
    .line 27
    invoke-interface {v1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 36
    .line 37
    .line 38
    move-result v3

    .line 39
    const/16 v4, 0x14

    .line 40
    .line 41
    if-eqz v3, :cond_5

    .line 42
    .line 43
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v3

    .line 47
    check-cast v3, Ljava/util/Map$Entry;

    .line 48
    .line 49
    invoke-interface {v3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v3

    .line 53
    check-cast v3, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 54
    .line 55
    iget-object v5, v0, Lppu;->b:Ljava/util/Map;

    .line 56
    .line 57
    invoke-interface {v5, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v6

    .line 61
    check-cast v6, Lpou;

    .line 62
    .line 63
    if-eqz v6, :cond_0

    .line 64
    .line 65
    iget-object v4, v6, Lpou;->e:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 66
    .line 67
    if-ne v4, v3, :cond_4

    .line 68
    .line 69
    if-eqz v3, :cond_4

    .line 70
    .line 71
    iget-object v4, v6, Lpou;->b:Lpot;

    .line 72
    .line 73
    iget-object v7, v6, Lpou;->a:Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 74
    .line 75
    invoke-interface {v4, p1, v7}, Lpot;->l(ILcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;)Z

    .line 76
    .line 77
    .line 78
    move-result v4

    .line 79
    if-eqz v4, :cond_4

    .line 80
    .line 81
    goto :goto_1

    .line 82
    :cond_0
    if-eq p1, v4, :cond_4

    .line 83
    .line 84
    invoke-virtual {v3}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->isShown()Z

    .line 85
    .line 86
    .line 87
    move-result v4

    .line 88
    if-nez v4, :cond_4

    .line 89
    .line 90
    :goto_1
    invoke-static {v6, v3}, Lppu;->b(Lpou;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V

    .line 91
    .line 92
    .line 93
    invoke-interface {v5, v3}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    invoke-interface {v1}, Ljava/util/Iterator;->remove()V

    .line 97
    .line 98
    .line 99
    invoke-virtual {v3}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getParent()Landroid/view/ViewParent;

    .line 100
    .line 101
    .line 102
    move-result-object v4

    .line 103
    instance-of v5, v4, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 104
    .line 105
    if-eqz v5, :cond_2

    .line 106
    .line 107
    check-cast v4, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 108
    .line 109
    iget-object v5, v4, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->b:Landroid/view/View;

    .line 110
    .line 111
    if-ne v5, v3, :cond_1

    .line 112
    .line 113
    invoke-virtual {v4}, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->removeAllViews()V

    .line 114
    .line 115
    .line 116
    goto :goto_2

    .line 117
    :cond_1
    invoke-virtual {v4, v3}, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->removeView(Landroid/view/View;)V

    .line 118
    .line 119
    .line 120
    goto :goto_2

    .line 121
    :cond_2
    invoke-virtual {v3}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getParent()Landroid/view/ViewParent;

    .line 122
    .line 123
    .line 124
    move-result-object v4

    .line 125
    instance-of v5, v4, Landroid/view/ViewGroup;

    .line 126
    .line 127
    if-eqz v5, :cond_3

    .line 128
    .line 129
    check-cast v4, Landroid/view/ViewGroup;

    .line 130
    .line 131
    invoke-virtual {v4, v3}, Landroid/view/ViewGroup;->removeView(Landroid/view/View;)V

    .line 132
    .line 133
    .line 134
    :cond_3
    :goto_2
    invoke-virtual {v2, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 135
    .line 136
    .line 137
    invoke-virtual {v3}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->J()V

    .line 138
    .line 139
    .line 140
    :cond_4
    goto :goto_0

    .line 141
    :cond_5
    if-eq p1, v4, :cond_6

    .line 142
    .line 143
    sget-object v0, Lpki;->d:Lxhg;

    .line 144
    .line 145
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 146
    .line 147
    .line 148
    move-result-object v0

    .line 149
    check-cast v0, Lxhd;

    .line 150
    .line 151
    const/16 v1, 0xd11

    .line 152
    .line 153
    const-string v2, "GoogleInputMethodService.java"

    .line 154
    .line 155
    const-string v3, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 156
    .line 157
    const-string v5, "trimMemory"

    .line 158
    .line 159
    invoke-interface {v0, v3, v5, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 160
    .line 161
    .line 162
    move-result-object v0

    .line 163
    check-cast v0, Lxhd;

    .line 164
    .line 165
    const-string v1, "onTrimMemory(): %d"

    .line 166
    .line 167
    invoke-interface {v0, v1, p1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 168
    .line 169
    .line 170
    iget-object v0, p0, Lpki;->I:Lokm;

    .line 171
    .line 172
    invoke-interface {v0, p1}, Lokm;->q(I)V

    .line 173
    .line 174
    .line 175
    goto :goto_3

    .line 176
    :cond_6
    move p1, v4

    .line 177
    :goto_3
    iget-object p0, p0, Lpki;->p:Lmqv;

    .line 178
    .line 179
    if-eqz p0, :cond_7

    .line 180
    .line 181
    if-eq p1, v4, :cond_7

    .line 182
    .line 183
    iget-object p0, p0, Lmqv;->b:Lycq;

    .line 184
    .line 185
    const/4 p1, 0x0

    .line 186
    iput-object p1, p0, Lycq;->b:Ljava/lang/Object;

    .line 187
    .line 188
    iput-object p1, p0, Lycq;->a:Ljava/lang/Object;

    .line 189
    .line 190
    :cond_7
    return-void
.end method

.method protected final c()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
