.class public final synthetic Ljhg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljxa;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Ljhg;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljhg;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 5

    .line 1
    iget v0, p0, Ljhg;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    if-eqz v0, :cond_6

    .line 5
    .line 6
    const/4 v2, 0x1

    .line 7
    if-eq v0, v2, :cond_4

    .line 8
    .line 9
    const/4 v3, 0x0

    .line 10
    const/4 v4, 0x6

    .line 11
    if-eq v0, v1, :cond_1

    .line 12
    .line 13
    iget-object p0, p0, Ljhg;->a:Ljava/lang/Object;

    .line 14
    .line 15
    const/4 v1, 0x3

    .line 16
    if-eq v0, v1, :cond_0

    .line 17
    .line 18
    move-object v0, p0

    .line 19
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/keyboard/SearchKeyboard;

    .line 20
    .line 21
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/search/keyboard/SearchKeyboard;->i:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 22
    .line 23
    if-eqz v0, :cond_8

    .line 24
    .line 25
    new-instance v1, Ljnk;

    .line 26
    .line 27
    invoke-direct {v1, p0, v3}, Ljnk;-><init>(Ljava/lang/Object;I)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->post(Ljava/lang/Runnable;)Z

    .line 31
    .line 32
    .line 33
    return-void

    .line 34
    :cond_0
    check-cast p0, Ljlb;

    .line 35
    .line 36
    iget-object v0, p0, Ljlb;->b:Landroid/view/View;

    .line 37
    .line 38
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    new-instance v1, Ljhh;

    .line 42
    .line 43
    invoke-direct {v1, v0, v4}, Ljhh;-><init>(Ljava/lang/Object;I)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v0, v1}, Landroid/view/View;->post(Ljava/lang/Runnable;)Z

    .line 47
    .line 48
    .line 49
    invoke-virtual {p0}, Ljlb;->c()V

    .line 50
    .line 51
    .line 52
    return-void

    .line 53
    :cond_1
    iget-object p0, p0, Ljhg;->a:Ljava/lang/Object;

    .line 54
    .line 55
    check-cast p0, Ljlb;

    .line 56
    .line 57
    iget-object v0, p0, Ljlb;->c:Landroid/view/ViewGroup;

    .line 58
    .line 59
    const/16 v1, 0x8

    .line 60
    .line 61
    invoke-virtual {v0, v1}, Landroid/view/ViewGroup;->setVisibility(I)V

    .line 62
    .line 63
    .line 64
    iget-object v0, p0, Ljlb;->b:Landroid/view/View;

    .line 65
    .line 66
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    new-instance v1, Ljhh;

    .line 70
    .line 71
    invoke-direct {v1, v0, v4}, Ljhh;-><init>(Ljava/lang/Object;I)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {v0, v1}, Landroid/view/View;->post(Ljava/lang/Runnable;)Z

    .line 75
    .line 76
    .line 77
    iget-object p0, p0, Ljlb;->a:Ljla;

    .line 78
    .line 79
    check-cast p0, Ljlh;

    .line 80
    .line 81
    invoke-virtual {p0}, Ljlh;->e()V

    .line 82
    .line 83
    .line 84
    iget-object v0, p0, Ljlh;->j:Ljava/lang/Runnable;

    .line 85
    .line 86
    const/4 v1, 0x0

    .line 87
    if-eqz v0, :cond_2

    .line 88
    .line 89
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 90
    .line 91
    .line 92
    iput-object v1, p0, Ljlh;->j:Ljava/lang/Runnable;

    .line 93
    .line 94
    goto :goto_0

    .line 95
    :cond_2
    sget-boolean v0, Lmqs;->a:Z

    .line 96
    .line 97
    if-nez v0, :cond_3

    .line 98
    .line 99
    iget-object v0, p0, Ljlh;->b:Lpnq;

    .line 100
    .line 101
    invoke-interface {v0}, Lpnq;->dB()Lmrd;

    .line 102
    .line 103
    .line 104
    move-result-object v0

    .line 105
    const v4, 0x7f1403ba

    .line 106
    .line 107
    .line 108
    new-array v3, v3, [Ljava/lang/Object;

    .line 109
    .line 110
    invoke-interface {v0, v4, v3}, Lmrd;->e(I[Ljava/lang/Object;)V

    .line 111
    .line 112
    .line 113
    :cond_3
    :goto_0
    iput-object v1, p0, Ljlh;->i:Ljlb;

    .line 114
    .line 115
    iget-object v0, p0, Ljlh;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 116
    .line 117
    invoke-virtual {v0, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 118
    .line 119
    .line 120
    invoke-virtual {p0}, Ljlh;->d()Lreh;

    .line 121
    .line 122
    .line 123
    move-result-object v0

    .line 124
    invoke-virtual {p0}, Ljlh;->d()Lreh;

    .line 125
    .line 126
    .line 127
    move-result-object p0

    .line 128
    invoke-virtual {p0}, Lreh;->gJ()I

    .line 129
    .line 130
    .line 131
    move-result p0

    .line 132
    add-int/lit8 p0, p0, -0x1

    .line 133
    .line 134
    invoke-virtual {v0, p0}, Ljx;->gP(I)V

    .line 135
    .line 136
    .line 137
    goto :goto_1

    .line 138
    :cond_4
    iget-object p0, p0, Ljhg;->a:Ljava/lang/Object;

    .line 139
    .line 140
    move-object v0, p0

    .line 141
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/SearchKeyboardEmojiSpecializerM2;

    .line 142
    .line 143
    iget-object v2, v0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/SearchKeyboardEmojiSpecializerM2;->i:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 144
    .line 145
    if-eqz v2, :cond_5

    .line 146
    .line 147
    new-instance v3, Liup;

    .line 148
    .line 149
    const/16 v4, 0xe

    .line 150
    .line 151
    invoke-direct {v3, p0, v4}, Liup;-><init>(Ljava/lang/Object;I)V

    .line 152
    .line 153
    .line 154
    invoke-virtual {v2, v3}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->post(Ljava/lang/Runnable;)Z

    .line 155
    .line 156
    .line 157
    :cond_5
    invoke-virtual {v0, v1}, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/SearchKeyboardEmojiSpecializerM2;->R(I)V

    .line 158
    .line 159
    .line 160
    goto :goto_1

    .line 161
    :cond_6
    iget-object p0, p0, Ljhg;->a:Ljava/lang/Object;

    .line 162
    .line 163
    move-object v0, p0

    .line 164
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseSearchKeyboard;

    .line 165
    .line 166
    iget-object v2, v0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseSearchKeyboard;->i:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 167
    .line 168
    if-eqz v2, :cond_7

    .line 169
    .line 170
    new-instance v3, Ljhh;

    .line 171
    .line 172
    invoke-direct {v3, p0, v1}, Ljhh;-><init>(Ljava/lang/Object;I)V

    .line 173
    .line 174
    .line 175
    invoke-virtual {v2, v3}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->post(Ljava/lang/Runnable;)Z

    .line 176
    .line 177
    .line 178
    :cond_7
    invoke-virtual {v0, v1}, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseSearchKeyboard;->P(I)V

    .line 179
    .line 180
    .line 181
    :cond_8
    :goto_1
    return-void
.end method
