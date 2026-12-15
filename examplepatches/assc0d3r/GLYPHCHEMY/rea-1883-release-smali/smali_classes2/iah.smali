.class public final Liah;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/text/TextWatcher;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboard;I)V
    .locals 0

    .line 17
    iput p2, p0, Liah;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Liah;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;I)V
    .locals 0

    .line 18
    iput p2, p0, Liah;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Liah;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lcom/google/android/libraries/inputmethod/flag/preference/FlagEditorFragment;I)V
    .locals 0

    .line 12
    iput p2, p0, Liah;->$cid:I

    iput-object p1, p0, Liah;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;I)V
    .locals 0

    .line 1
    iput p2, p0, Liah;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Liah;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Lfbs;I)V
    .locals 0

    .line 13
    iput p2, p0, Liah;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Liah;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Liaq;I)V
    .locals 0

    .line 14
    iput p2, p0, Liah;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Liah;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Liaq;I[B)V
    .locals 0

    .line 16
    iput p2, p0, Liah;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Liah;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lvsb;I)V
    .locals 0

    .line 15
    iput p2, p0, Liah;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Liah;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final afterTextChanged(Landroid/text/Editable;)V
    .locals 6

    .line 1
    iget v0, p0, Liah;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_5

    .line 5
    .line 6
    if-eq v0, v1, :cond_3

    .line 7
    .line 8
    const/4 v2, 0x2

    .line 9
    if-eq v0, v2, :cond_2

    .line 10
    .line 11
    const/4 v2, 0x3

    .line 12
    if-eq v0, v2, :cond_1

    .line 13
    .line 14
    const/4 v2, 0x6

    .line 15
    if-ne v0, v2, :cond_a

    .line 16
    .line 17
    iget-object p0, p0, Liah;->a:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 20
    .line 21
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->h:Ljava/util/function/Consumer;

    .line 22
    .line 23
    if-eqz v0, :cond_a

    .line 24
    .line 25
    iget v2, p0, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->d:I

    .line 26
    .line 27
    if-nez v2, :cond_0

    .line 28
    .line 29
    invoke-static {v0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    return-void

    .line 33
    :cond_0
    iput-boolean v1, p0, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->i:Z

    .line 34
    .line 35
    return-void

    .line 36
    :cond_1
    iget-object p0, p0, Liah;->a:Ljava/lang/Object;

    .line 37
    .line 38
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboard;

    .line 39
    .line 40
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboard;->c:Ljava/util/function/Consumer;

    .line 41
    .line 42
    if-eqz p0, :cond_a

    .line 43
    .line 44
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    invoke-static {p0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    return-void

    .line 52
    :cond_2
    iget-object p0, p0, Liah;->a:Ljava/lang/Object;

    .line 53
    .line 54
    sget-object p1, Lyxd;->a:Lyxd;

    .line 55
    .line 56
    check-cast p0, Liaq;

    .line 57
    .line 58
    iput-object p1, p0, Liaq;->J:Lyxd;

    .line 59
    .line 60
    return-void

    .line 61
    :cond_3
    iget-object p0, p0, Liah;->a:Ljava/lang/Object;

    .line 62
    .line 63
    check-cast p0, Lfbs;

    .line 64
    .line 65
    iget-object p1, p0, Lfbs;->al:Landroid/widget/TextView;

    .line 66
    .line 67
    if-eqz p1, :cond_4

    .line 68
    .line 69
    const/16 v0, 0x8

    .line 70
    .line 71
    invoke-virtual {p1, v0}, Landroid/widget/TextView;->setVisibility(I)V

    .line 72
    .line 73
    .line 74
    :cond_4
    invoke-virtual {p0}, Lfbs;->aA()V

    .line 75
    .line 76
    .line 77
    invoke-virtual {p0}, Lfbs;->az()V

    .line 78
    .line 79
    .line 80
    goto :goto_1

    .line 81
    :cond_5
    iget-object v0, p0, Liah;->a:Ljava/lang/Object;

    .line 82
    .line 83
    sget-object v2, Lyxd;->a:Lyxd;

    .line 84
    .line 85
    check-cast v0, Liaq;

    .line 86
    .line 87
    iput-object v2, v0, Liaq;->I:Lyxd;

    .line 88
    .line 89
    iget-object v2, v0, Liaq;->k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 90
    .line 91
    const/4 v3, 0x0

    .line 92
    if-eqz v2, :cond_8

    .line 93
    .line 94
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 95
    .line 96
    .line 97
    move-result v2

    .line 98
    const/4 v4, 0x5

    .line 99
    if-nez v2, :cond_6

    .line 100
    .line 101
    iget-boolean v2, v0, Liaq;->P:Z

    .line 102
    .line 103
    if-nez v2, :cond_6

    .line 104
    .line 105
    iget-object v2, v0, Liaq;->k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 106
    .line 107
    const-string v5, ""

    .line 108
    .line 109
    invoke-virtual {v2, v5}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->setHint(Ljava/lang/CharSequence;)V

    .line 110
    .line 111
    .line 112
    iget-object v2, v0, Liaq;->k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 113
    .line 114
    invoke-virtual {v2, v4}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->setMaxLines(I)V

    .line 115
    .line 116
    .line 117
    iget-object v2, v0, Liaq;->k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 118
    .line 119
    invoke-virtual {v2, v3}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->setHorizontallyScrolling(Z)V

    .line 120
    .line 121
    .line 122
    iget-object v2, v0, Liaq;->k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 123
    .line 124
    sget-object v5, Landroid/text/TextUtils$TruncateAt;->END:Landroid/text/TextUtils$TruncateAt;

    .line 125
    .line 126
    invoke-virtual {v2, v5}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->setEllipsize(Landroid/text/TextUtils$TruncateAt;)V

    .line 127
    .line 128
    .line 129
    goto :goto_0

    .line 130
    :cond_6
    iget-object v2, v0, Liaq;->Z:Ljava/lang/CharSequence;

    .line 131
    .line 132
    if-eqz v2, :cond_7

    .line 133
    .line 134
    iget-object v5, v0, Liaq;->k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 135
    .line 136
    invoke-virtual {v5, v2}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->setHint(Ljava/lang/CharSequence;)V

    .line 137
    .line 138
    .line 139
    :cond_7
    iget-object v2, v0, Liaq;->k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 140
    .line 141
    invoke-virtual {v2, v1}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->setMaxLines(I)V

    .line 142
    .line 143
    .line 144
    iget-object v2, v0, Liaq;->k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 145
    .line 146
    invoke-virtual {v2, v1}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->setHorizontallyScrolling(Z)V

    .line 147
    .line 148
    .line 149
    iget-object v2, v0, Liaq;->k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 150
    .line 151
    sget-object v5, Landroid/text/TextUtils$TruncateAt;->END:Landroid/text/TextUtils$TruncateAt;

    .line 152
    .line 153
    invoke-virtual {v2, v5}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->setEllipsize(Landroid/text/TextUtils$TruncateAt;)V

    .line 154
    .line 155
    .line 156
    :goto_0
    iget-object v2, v0, Liaq;->k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 157
    .line 158
    invoke-virtual {v2}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->getLineCount()I

    .line 159
    .line 160
    .line 161
    move-result v2

    .line 162
    iget v5, v0, Liaq;->R:I

    .line 163
    .line 164
    if-eq v2, v5, :cond_8

    .line 165
    .line 166
    iput v2, v0, Liaq;->R:I

    .line 167
    .line 168
    iget-object v2, v0, Liaq;->k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 169
    .line 170
    new-instance v5, Lhzy;

    .line 171
    .line 172
    invoke-direct {v5, p0, v4}, Lhzy;-><init>(Ljava/lang/Object;I)V

    .line 173
    .line 174
    .line 175
    invoke-virtual {v2, v5}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->post(Ljava/lang/Runnable;)Z

    .line 176
    .line 177
    .line 178
    :cond_8
    iget-object p0, v0, Liaq;->v:Landroid/view/View;

    .line 179
    .line 180
    invoke-static {p1}, Landroid/text/TextUtils;->getTrimmedLength(Ljava/lang/CharSequence;)I

    .line 181
    .line 182
    .line 183
    move-result p1

    .line 184
    if-nez p1, :cond_9

    .line 185
    .line 186
    move v1, v3

    .line 187
    :cond_9
    invoke-virtual {v0, p0, v1}, Liaq;->y(Landroid/view/View;Z)V

    .line 188
    .line 189
    .line 190
    :cond_a
    :goto_1
    return-void
.end method

.method public final beforeTextChanged(Ljava/lang/CharSequence;III)V
    .locals 0

    .line 1
    return-void
.end method

.method public final onTextChanged(Ljava/lang/CharSequence;III)V
    .locals 1

    .line 1
    iget p2, p0, Liah;->$cid:I

    .line 2
    .line 3
    const/4 p3, 0x0

    .line 4
    const/4 p4, 0x1

    .line 5
    packed-switch p2, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Liah;->a:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast p0, Lvsb;

    .line 11
    .line 12
    iget-object p0, p0, Lvsb;->a:Lvsa;

    .line 13
    .line 14
    invoke-interface {p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    invoke-interface {p0, p1}, Lvsa;->a(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    return-void

    .line 26
    :pswitch_0
    iget-object p0, p0, Liah;->a:Ljava/lang/Object;

    .line 27
    .line 28
    check-cast p0, Lcom/google/android/libraries/inputmethod/flag/preference/FlagEditorFragment;

    .line 29
    .line 30
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/flag/preference/FlagEditorFragment;->n(Ljava/lang/CharSequence;)V

    .line 31
    .line 32
    .line 33
    return-void

    .line 34
    :pswitch_1
    iget-object p0, p0, Liah;->a:Ljava/lang/Object;

    .line 35
    .line 36
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;

    .line 37
    .line 38
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->k:Landroid/view/View;

    .line 39
    .line 40
    if-eqz p0, :cond_6

    .line 41
    .line 42
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 43
    .line 44
    .line 45
    move-result p1

    .line 46
    if-ne p4, p1, :cond_0

    .line 47
    .line 48
    const/4 p3, 0x4

    .line 49
    :cond_0
    invoke-virtual {p0, p3}, Landroid/view/View;->setVisibility(I)V

    .line 50
    .line 51
    .line 52
    goto :goto_0

    .line 53
    :pswitch_2
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 54
    .line 55
    .line 56
    move-result p1

    .line 57
    if-lez p1, :cond_1

    .line 58
    .line 59
    move p3, p4

    .line 60
    :cond_1
    iget-object p0, p0, Liah;->a:Ljava/lang/Object;

    .line 61
    .line 62
    if-eqz p3, :cond_2

    .line 63
    .line 64
    move-object p1, p0

    .line 65
    check-cast p1, Liaq;

    .line 66
    .line 67
    iget-object p2, p1, Liaq;->D:Lian;

    .line 68
    .line 69
    sget-object v0, Lian;->c:Lian;

    .line 70
    .line 71
    if-eq p2, v0, :cond_2

    .line 72
    .line 73
    iget-object p1, p1, Liaq;->Q:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 74
    .line 75
    invoke-virtual {p1, p4}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 76
    .line 77
    .line 78
    :cond_2
    check-cast p0, Liaq;

    .line 79
    .line 80
    iget-object p1, p0, Liaq;->Q:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 81
    .line 82
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 83
    .line 84
    .line 85
    move-result p2

    .line 86
    const/4 v0, 0x0

    .line 87
    if-eqz p2, :cond_3

    .line 88
    .line 89
    iget-object p2, p0, Liaq;->V:Lycb;

    .line 90
    .line 91
    invoke-static {p2}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 92
    .line 93
    .line 94
    iput-object v0, p0, Liaq;->V:Lycb;

    .line 95
    .line 96
    :cond_3
    sget-object p2, Loum;->ah:Lomh;

    .line 97
    .line 98
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object p2

    .line 102
    check-cast p2, Ljava/lang/Boolean;

    .line 103
    .line 104
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 105
    .line 106
    .line 107
    move-result p2

    .line 108
    if-eqz p2, :cond_6

    .line 109
    .line 110
    if-eqz p3, :cond_4

    .line 111
    .line 112
    invoke-virtual {p1, p4}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 113
    .line 114
    .line 115
    :cond_4
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 116
    .line 117
    .line 118
    move-result p1

    .line 119
    if-eqz p1, :cond_6

    .line 120
    .line 121
    iget-object p1, p0, Liaq;->D:Lian;

    .line 122
    .line 123
    sget-object p2, Lian;->c:Lian;

    .line 124
    .line 125
    if-ne p1, p2, :cond_5

    .line 126
    .line 127
    sget-object p0, Liaq;->a:Lxhg;

    .line 128
    .line 129
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    check-cast p0, Lxhd;

    .line 134
    .line 135
    const/16 p1, 0x4c1

    .line 136
    .line 137
    const-string p2, "JarvisPromptPanelController.java"

    .line 138
    .line 139
    const-string p3, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptPanelController"

    .line 140
    .line 141
    const-string p4, "maybeCancelOngoingZeroStateSuggestionFuture"

    .line 142
    .line 143
    invoke-interface {p0, p3, p4, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 144
    .line 145
    .line 146
    move-result-object p0

    .line 147
    check-cast p0, Lxhd;

    .line 148
    .line 149
    const-string p1, "Shouldn\'t be loading status when zero state suggestion is forbidden"

    .line 150
    .line 151
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 152
    .line 153
    .line 154
    goto :goto_0

    .line 155
    :cond_5
    iget-object p1, p0, Liaq;->U:Lycb;

    .line 156
    .line 157
    invoke-static {p1}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 158
    .line 159
    .line 160
    iput-object v0, p0, Liaq;->U:Lycb;

    .line 161
    .line 162
    :cond_6
    :goto_0
    :pswitch_3
    return-void

    .line 163
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_2
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_1
        :pswitch_0
        :pswitch_3
    .end packed-switch
.end method
