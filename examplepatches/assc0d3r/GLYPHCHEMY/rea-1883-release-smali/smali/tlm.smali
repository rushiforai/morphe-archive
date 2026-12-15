.class public final Ltlm;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;

.field private static final b:Lxaf;


# instance fields
.field private final c:Ljava/util/concurrent/atomic/AtomicBoolean;

.field private final d:Ljava/util/concurrent/atomic/AtomicBoolean;

.field private final e:Ltlk;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/voice/utils/DictationEventSender"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ltlm;->a:Lxhg;

    .line 8
    .line 9
    new-instance v0, Lxev;

    .line 10
    .line 11
    const-string v1, "com.google.android.googlequicksearchbox"

    .line 12
    .line 13
    invoke-direct {v0, v1}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    sput-object v0, Ltlm;->b:Lxaf;

    .line 17
    .line 18
    return-void
.end method

.method public constructor <init>(Ltlk;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Ltlm;->c:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 11
    .line 12
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 13
    .line 14
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Ltlm;->d:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 18
    .line 19
    iput-object p1, p0, Ltlm;->e:Ltlk;

    .line 20
    .line 21
    return-void
.end method

.method private final d(Ljava/lang/String;Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Landroid/os/Bundle;)V
    .locals 5

    .line 1
    const-string v0, "maybePerformPrivateCommand"

    .line 2
    .line 3
    const-string v1, "com/google/android/libraries/inputmethod/voice/utils/DictationEventSender"

    .line 4
    .line 5
    const-string v2, "DictationEventSender.java"

    .line 6
    .line 7
    if-eqz p2, :cond_3

    .line 8
    .line 9
    if-eqz p3, :cond_3

    .line 10
    .line 11
    sget-object v3, Ltlm;->b:Lxaf;

    .line 12
    .line 13
    invoke-static {p3}, Lodi;->n(Landroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v4

    .line 17
    invoke-virtual {v3, v4}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    move-result v3

    .line 21
    if-eqz v3, :cond_2

    .line 22
    .line 23
    const-string v3, "sendDictationEvents"

    .line 24
    .line 25
    invoke-static {p2, v3, p3}, Lodi;->w(Landroid/content/Context;Ljava/lang/String;Landroid/view/inputmethod/EditorInfo;)Z

    .line 26
    .line 27
    .line 28
    move-result p2

    .line 29
    if-nez p2, :cond_0

    .line 30
    .line 31
    sget-object p0, Ltlm;->a:Lxhg;

    .line 32
    .line 33
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    check-cast p0, Lxhd;

    .line 38
    .line 39
    const/16 p1, 0x97

    .line 40
    .line 41
    invoke-interface {p0, v1, v0, p1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    check-cast p0, Lxhd;

    .line 46
    .line 47
    const-string p1, "won\'t send dictation event: wasn\'t requested by the editor [SDG]"

    .line 48
    .line 49
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_0
    iget-object p0, p0, Ltlm;->e:Ltlk;

    .line 54
    .line 55
    invoke-interface {p0}, Ltlk;->a()Lpfg;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    sget-object p2, Ltlm;->a:Lxhg;

    .line 60
    .line 61
    if-nez p0, :cond_1

    .line 62
    .line 63
    invoke-virtual {p2}, Lxgw;->d()Lxhu;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    check-cast p0, Lxhd;

    .line 68
    .line 69
    const/16 p1, 0x9f

    .line 70
    .line 71
    invoke-interface {p0, v1, v0, p1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    check-cast p0, Lxhd;

    .line 76
    .line 77
    const-string p1, "cannot perform private command: operator is null [SDG]"

    .line 78
    .line 79
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    goto :goto_0

    .line 83
    :cond_1
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 84
    .line 85
    .line 86
    move-result-object p2

    .line 87
    check-cast p2, Lxhd;

    .line 88
    .line 89
    const/16 p3, 0xa2

    .line 90
    .line 91
    invoke-interface {p2, v1, v0, p3, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 92
    .line 93
    .line 94
    move-result-object p2

    .line 95
    check-cast p2, Lxhd;

    .line 96
    .line 97
    const-string p3, "performing private command: %s [SDG]"

    .line 98
    .line 99
    invoke-interface {p2, p3, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 100
    .line 101
    .line 102
    invoke-interface {p0, p1, p4}, Lpfg;->A(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 103
    .line 104
    .line 105
    goto :goto_0

    .line 106
    :cond_2
    sget-object p0, Ltlm;->a:Lxhg;

    .line 107
    .line 108
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 109
    .line 110
    .line 111
    move-result-object p0

    .line 112
    check-cast p0, Lxhd;

    .line 113
    .line 114
    const/16 p1, 0x91

    .line 115
    .line 116
    invoke-interface {p0, v1, v0, p1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 117
    .line 118
    .line 119
    move-result-object p0

    .line 120
    check-cast p0, Lxhd;

    .line 121
    .line 122
    invoke-static {p3}, Lodi;->n(Landroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 123
    .line 124
    .line 125
    move-result-object p1

    .line 126
    const-string p2, "won\'t send dictation event: package %s is not in the allowlist [SDG]"

    .line 127
    .line 128
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 129
    .line 130
    .line 131
    goto :goto_0

    .line 132
    :cond_3
    sget-object p0, Ltlm;->a:Lxhg;

    .line 133
    .line 134
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 135
    .line 136
    .line 137
    move-result-object p0

    .line 138
    check-cast p0, Lxhd;

    .line 139
    .line 140
    const/16 p1, 0x8c

    .line 141
    .line 142
    invoke-interface {p0, v1, v0, p1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 143
    .line 144
    .line 145
    move-result-object p0

    .line 146
    check-cast p0, Lxhd;

    .line 147
    .line 148
    const-string p1, "cannot perform private command: context=%s, editorInfo=%s [SDG]"

    .line 149
    .line 150
    invoke-interface {p0, p1, p2, p3}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 151
    .line 152
    .line 153
    :goto_0
    return-void
.end method


# virtual methods
.method public final a(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Ltlj;)V
    .locals 3

    .line 1
    iget-object v0, p0, Ltlm;->d:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Ltlm;->c:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-nez v1, :cond_0

    .line 14
    .line 15
    new-instance v1, Landroid/os/Bundle;

    .line 16
    .line 17
    invoke-direct {v1}, Landroid/os/Bundle;-><init>()V

    .line 18
    .line 19
    .line 20
    iget-object p3, p3, Ltlj;->d:Ljava/lang/String;

    .line 21
    .line 22
    const-string v2, "CLIENT_TYPE"

    .line 23
    .line 24
    invoke-virtual {v1, v2, p3}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    const-string p3, "com.google.android.inputmethod.DICTATION_ACTIVE"

    .line 28
    .line 29
    invoke-direct {p0, p3, p1, p2, v1}, Ltlm;->d(Ljava/lang/String;Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Landroid/os/Bundle;)V

    .line 30
    .line 31
    .line 32
    :cond_0
    const/4 p0, 0x1

    .line 33
    invoke-virtual {v0, p0}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 34
    .line 35
    .line 36
    return-void
.end method

.method public final b(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Ltll;)V
    .locals 3

    .line 1
    iget-object v0, p0, Ltlm;->c:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    new-instance v1, Landroid/os/Bundle;

    .line 10
    .line 11
    invoke-direct {v1}, Landroid/os/Bundle;-><init>()V

    .line 12
    .line 13
    .line 14
    iget-object p3, p3, Ltll;->d:Ljava/lang/String;

    .line 15
    .line 16
    const-string v2, "STOP_REASON"

    .line 17
    .line 18
    invoke-virtual {v1, v2, p3}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    const-string p3, "com.google.android.inputmethod.DICTATION_INACTIVE"

    .line 22
    .line 23
    invoke-direct {p0, p3, p1, p2, v1}, Ltlm;->d(Ljava/lang/String;Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Landroid/os/Bundle;)V

    .line 24
    .line 25
    .line 26
    :cond_0
    const/4 p0, 0x0

    .line 27
    invoke-virtual {v0, p0}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 28
    .line 29
    .line 30
    return-void
.end method

.method public final c(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)V
    .locals 2

    .line 1
    iget-object v0, p0, Ltlm;->d:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->getAndSet(Z)Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    sget-object v0, Landroid/os/Bundle;->EMPTY:Landroid/os/Bundle;

    .line 11
    .line 12
    const-string v1, "com.google.android.inputmethod.DICTATION_FIRST_TEXT"

    .line 13
    .line 14
    invoke-direct {p0, v1, p1, p2, v0}, Ltlm;->d(Ljava/lang/String;Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Landroid/os/Bundle;)V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method
