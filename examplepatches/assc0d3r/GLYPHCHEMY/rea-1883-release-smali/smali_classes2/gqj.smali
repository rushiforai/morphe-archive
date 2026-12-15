.class public final synthetic Lgqj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnFocusChangeListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lgqj;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lgqj;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final onFocusChange(Landroid/view/View;Z)V
    .locals 2

    .line 1
    iget p1, p0, Lgqj;->$cid:I

    .line 2
    .line 3
    if-eqz p1, :cond_7

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p1, v0, :cond_6

    .line 7
    .line 8
    const/4 v0, 0x2

    .line 9
    if-eq p1, v0, :cond_3

    .line 10
    .line 11
    const/4 v0, 0x3

    .line 12
    if-eq p1, v0, :cond_2

    .line 13
    .line 14
    const/4 v0, 0x4

    .line 15
    const/4 v1, 0x0

    .line 16
    if-eq p1, v0, :cond_1

    .line 17
    .line 18
    iget-object p0, p0, Lgqj;->a:Ljava/lang/Object;

    .line 19
    .line 20
    const/4 v0, 0x5

    .line 21
    if-eq p1, v0, :cond_0

    .line 22
    .line 23
    move-object p1, p0

    .line 24
    check-cast p1, Lwfj;

    .line 25
    .line 26
    iput-boolean p2, p1, Lwfj;->b:Z

    .line 27
    .line 28
    check-cast p0, Lwfo;

    .line 29
    .line 30
    invoke-virtual {p0}, Lwfo;->x()V

    .line 31
    .line 32
    .line 33
    if-nez p2, :cond_8

    .line 34
    .line 35
    invoke-virtual {p1, v1}, Lwfj;->k(Z)V

    .line 36
    .line 37
    .line 38
    iput-boolean v1, p1, Lwfj;->c:Z

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_0
    check-cast p0, Lwfb;

    .line 42
    .line 43
    invoke-virtual {p0}, Lwfb;->k()Z

    .line 44
    .line 45
    .line 46
    move-result p1

    .line 47
    invoke-virtual {p0, p1}, Lwfb;->f(Z)V

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_1
    sget p1, Lpyi;->a:I

    .line 52
    .line 53
    if-eqz p2, :cond_8

    .line 54
    .line 55
    iget-object p0, p0, Lgqj;->a:Ljava/lang/Object;

    .line 56
    .line 57
    new-instance p1, Lpyg;

    .line 58
    .line 59
    invoke-direct {p1, p0, v1}, Lpyg;-><init>(Ljava/lang/Object;I)V

    .line 60
    .line 61
    .line 62
    check-cast p0, Landroid/widget/AdapterView;

    .line 63
    .line 64
    invoke-virtual {p0, p1}, Landroid/widget/AdapterView;->post(Ljava/lang/Runnable;)Z

    .line 65
    .line 66
    .line 67
    goto :goto_0

    .line 68
    :cond_2
    iget-object p0, p0, Lgqj;->a:Ljava/lang/Object;

    .line 69
    .line 70
    check-cast p0, Ldmy;

    .line 71
    .line 72
    invoke-virtual {p0}, Ldmy;->getContext()Landroid/content/Context;

    .line 73
    .line 74
    .line 75
    move-result-object p1

    .line 76
    invoke-static {p1, p2}, Lixf;->a(Landroid/content/Context;Z)I

    .line 77
    .line 78
    .line 79
    move-result p1

    .line 80
    invoke-virtual {p0, p1}, Ldmy;->n(I)V

    .line 81
    .line 82
    .line 83
    goto :goto_0

    .line 84
    :cond_3
    iget-object p0, p0, Lgqj;->a:Ljava/lang/Object;

    .line 85
    .line 86
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

    .line 87
    .line 88
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->d:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 89
    .line 90
    if-eqz p1, :cond_8

    .line 91
    .line 92
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->e:Liaq;

    .line 93
    .line 94
    if-eqz p2, :cond_5

    .line 95
    .line 96
    if-eqz v0, :cond_4

    .line 97
    .line 98
    iget-boolean p2, v0, Liaq;->N:Z

    .line 99
    .line 100
    if-eqz p2, :cond_4

    .line 101
    .line 102
    iget-object p2, p0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->h:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 103
    .line 104
    instance-of p2, p2, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptDraftEditText;

    .line 105
    .line 106
    if-eqz p2, :cond_4

    .line 107
    .line 108
    invoke-virtual {v0}, Liaq;->v()V

    .line 109
    .line 110
    .line 111
    goto :goto_0

    .line 112
    :cond_4
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->H(Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;)V

    .line 113
    .line 114
    .line 115
    goto :goto_0

    .line 116
    :cond_5
    if-eqz v0, :cond_8

    .line 117
    .line 118
    invoke-virtual {v0}, Liaq;->J()V

    .line 119
    .line 120
    .line 121
    goto :goto_0

    .line 122
    :cond_6
    iget-object p0, p0, Lgqj;->a:Ljava/lang/Object;

    .line 123
    .line 124
    check-cast p0, Lfbs;

    .line 125
    .line 126
    invoke-virtual {p0}, Lfbs;->aA()V

    .line 127
    .line 128
    .line 129
    goto :goto_0

    .line 130
    :cond_7
    sget p1, Lrfb;->s:I

    .line 131
    .line 132
    if-eqz p2, :cond_8

    .line 133
    .line 134
    iget-object p0, p0, Lgqj;->a:Ljava/lang/Object;

    .line 135
    .line 136
    check-cast p0, Landroid/view/View;

    .line 137
    .line 138
    invoke-virtual {p0}, Landroid/view/View;->requestFocus()Z

    .line 139
    .line 140
    .line 141
    :cond_8
    :goto_0
    return-void
.end method
