.class public final Liaq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Liba;
.implements Lqlj;


# static fields
.field public static final a:Lxhg;

.field static final b:Lrmc;

.field static final c:I

.field static final d:I

.field static final e:I


# instance fields
.field public A:Landroid/view/View;

.field public B:Landroid/view/View;

.field public final C:Lmrd;

.field public D:Lian;

.field public E:Z

.field public F:Louk;

.field public G:Lwyx;

.field public H:Ljava/lang/Integer;

.field public I:Lyxd;

.field public J:Lyxd;

.field public K:Z

.field public L:Z

.field public M:Z

.field public N:Z

.field public final O:Z

.field public final P:Z

.field public final Q:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public R:I

.field public S:Lju;

.field public T:Lhxt;

.field public U:Lycb;

.field public V:Lycb;

.field public W:Lycb;

.field public X:Lycb;

.field public Y:Z

.field public Z:Ljava/lang/CharSequence;

.field public final aa:Lycf;

.field public final ab:Lrjg;

.field public final ac:Lhzh;

.field public final ad:Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

.field public final ae:Lnyp;

.field private final af:Ljava/lang/Runnable;

.field private final ag:Lrfj;

.field private final ah:Lrfj;

.field private final ai:Lgqi;

.field public final f:Lqhw;

.field public final g:Lpnq;

.field public final h:Landroid/content/Context;

.field public final i:Libl;

.field public final j:Louy;

.field public k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

.field public l:Landroid/text/TextWatcher;

.field public m:Landroid/view/View;

.field public n:Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptFunctionView;

.field public o:Landroid/view/View;

.field public p:Landroid/view/View;

.field public q:Lcom/google/android/material/button/MaterialButton;

.field public r:Lpgo;

.field public s:Lhzs;

.field public t:Landroid/support/v7/widget/RecyclerView;

.field public u:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

.field public v:Landroid/view/View;

.field public w:Libd;

.field public x:Lreh;

.field public y:Landroid/widget/TextView;

.field public z:Landroid/view/View;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptPanelController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Liaq;->a:Lxhg;

    .line 8
    .line 9
    const-wide/16 v0, 0x3

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    new-instance v0, Lrmc;

    .line 15
    .line 16
    sget-object v1, Lxed;->a:Lwyx;

    .line 17
    .line 18
    const/4 v2, 0x0

    .line 19
    invoke-direct {v0, v1, v2}, Lrmc;-><init>(Ljava/util/List;Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    sput-object v0, Liaq;->b:Lrmc;

    .line 23
    .line 24
    const v0, 0x7f140565

    .line 25
    .line 26
    .line 27
    sput v0, Liaq;->c:I

    .line 28
    .line 29
    const v0, 0x7f141715

    .line 30
    .line 31
    .line 32
    sput v0, Liaq;->d:I

    .line 33
    .line 34
    const v0, 0x7f140253

    .line 35
    .line 36
    .line 37
    sput v0, Liaq;->e:I

    .line 38
    .line 39
    return-void
.end method

.method public constructor <init>(Lqhw;Ljava/lang/Runnable;Lhzh;Lpnq;Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;Landroid/content/Context;ZLibl;Z)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Loum;->U:Lomh;

    .line 5
    .line 6
    invoke-static {v0}, Lrfj;->a(Lomh;)Lrfj;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iput-object v0, p0, Liaq;->ag:Lrfj;

    .line 11
    .line 12
    sget-object v0, Loum;->o:Lomh;

    .line 13
    .line 14
    invoke-static {v0}, Lrfj;->a(Lomh;)Lrfj;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    iput-object v0, p0, Liaq;->ah:Lrfj;

    .line 19
    .line 20
    const/4 v0, 0x0

    .line 21
    iput-boolean v0, p0, Liaq;->E:Z

    .line 22
    .line 23
    const/4 v1, 0x0

    .line 24
    iput-object v1, p0, Liaq;->F:Louk;

    .line 25
    .line 26
    sget-object v1, Lxed;->a:Lwyx;

    .line 27
    .line 28
    iput-object v1, p0, Liaq;->G:Lwyx;

    .line 29
    .line 30
    sget-object v1, Lyxd;->a:Lyxd;

    .line 31
    .line 32
    iput-object v1, p0, Liaq;->I:Lyxd;

    .line 33
    .line 34
    iput-object v1, p0, Liaq;->J:Lyxd;

    .line 35
    .line 36
    iput-boolean v0, p0, Liaq;->K:Z

    .line 37
    .line 38
    iput-boolean v0, p0, Liaq;->L:Z

    .line 39
    .line 40
    iput-boolean v0, p0, Liaq;->M:Z

    .line 41
    .line 42
    iput-boolean v0, p0, Liaq;->N:Z

    .line 43
    .line 44
    new-instance v1, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 45
    .line 46
    invoke-direct {v1, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 47
    .line 48
    .line 49
    iput-object v1, p0, Liaq;->Q:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 50
    .line 51
    iput v0, p0, Liaq;->R:I

    .line 52
    .line 53
    const/4 v0, 0x1

    .line 54
    iput-boolean v0, p0, Liaq;->Y:Z

    .line 55
    .line 56
    new-instance v0, Lnyp;

    .line 57
    .line 58
    new-instance v1, Lhzy;

    .line 59
    .line 60
    const/4 v2, 0x3

    .line 61
    invoke-direct {v1, p0, v2}, Lhzy;-><init>(Ljava/lang/Object;I)V

    .line 62
    .line 63
    .line 64
    invoke-direct {v0, v1}, Lnyp;-><init>(Ljava/lang/Runnable;)V

    .line 65
    .line 66
    .line 67
    iput-object v0, p0, Liaq;->ae:Lnyp;

    .line 68
    .line 69
    new-instance v0, Liaf;

    .line 70
    .line 71
    invoke-direct {v0, p0}, Liaf;-><init>(Liaq;)V

    .line 72
    .line 73
    .line 74
    iput-object v0, p0, Liaq;->ab:Lrjg;

    .line 75
    .line 76
    iput-object p1, p0, Liaq;->f:Lqhw;

    .line 77
    .line 78
    iput-object p2, p0, Liaq;->af:Ljava/lang/Runnable;

    .line 79
    .line 80
    iput-object p3, p0, Liaq;->ac:Lhzh;

    .line 81
    .line 82
    iput-object p4, p0, Liaq;->g:Lpnq;

    .line 83
    .line 84
    iput-object p5, p0, Liaq;->ad:Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

    .line 85
    .line 86
    iput-object p6, p0, Liaq;->h:Landroid/content/Context;

    .line 87
    .line 88
    new-instance p1, Lgqi;

    .line 89
    .line 90
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 91
    .line 92
    .line 93
    iput-object p1, p0, Liaq;->ai:Lgqi;

    .line 94
    .line 95
    invoke-interface {p4}, Lpnq;->dB()Lmrd;

    .line 96
    .line 97
    .line 98
    move-result-object p1

    .line 99
    iput-object p1, p0, Liaq;->C:Lmrd;

    .line 100
    .line 101
    iput-object p8, p0, Liaq;->i:Libl;

    .line 102
    .line 103
    invoke-static {}, Loum;->c()Louy;

    .line 104
    .line 105
    .line 106
    move-result-object p1

    .line 107
    iput-object p1, p0, Liaq;->j:Louy;

    .line 108
    .line 109
    iput-boolean p7, p0, Liaq;->O:Z

    .line 110
    .line 111
    iput-boolean p9, p0, Liaq;->P:Z

    .line 112
    .line 113
    sget-object p1, Lnqi;->a:Lnqi;

    .line 114
    .line 115
    iput-object p1, p0, Liaq;->aa:Lycf;

    .line 116
    .line 117
    return-void
.end method

.method public static N(Lian;)Z
    .locals 1

    .line 1
    sget-object v0, Lian;->c:Lian;

    .line 2
    .line 3
    if-eq p0, v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Lian;->d:Lian;

    .line 6
    .line 7
    if-eq p0, v0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x1

    .line 12
    :goto_0
    return p0
.end method

.method public static O()Z
    .locals 1

    .line 1
    sget-object v0, Loum;->ag:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    return v0
.end method

.method private final P(Ljava/lang/String;Ljava/lang/String;)Lycb;
    .locals 2

    .line 1
    sget-object v0, Lxtw;->t:Lxtw;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {p2, v1}, Lpgo;->i(Ljava/lang/CharSequence;I)Lpgo;

    .line 5
    .line 6
    .line 7
    move-result-object p2

    .line 8
    invoke-static {v0, p2}, Lrco;->s(Lxtw;Lpgo;)Lrcm;

    .line 9
    .line 10
    .line 11
    move-result-object p2

    .line 12
    invoke-static {p1}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    invoke-virtual {p2, p1}, Lrcm;->i(Lj$/util/Optional;)V

    .line 17
    .line 18
    .line 19
    iget-object p1, p0, Liaq;->i:Libl;

    .line 20
    .line 21
    if-eqz p1, :cond_1

    .line 22
    .line 23
    iget-boolean v0, p1, Libl;->e:Z

    .line 24
    .line 25
    if-eqz v0, :cond_0

    .line 26
    .line 27
    iget-object v0, p1, Libl;->c:Landroid/widget/Switch;

    .line 28
    .line 29
    if-eqz v0, :cond_0

    .line 30
    .line 31
    invoke-virtual {v0}, Landroid/widget/Switch;->isChecked()Z

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    if-eqz v0, :cond_0

    .line 36
    .line 37
    iget-object p1, p1, Libl;->f:Ljava/lang/String;

    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_0
    const-string p1, ""

    .line 41
    .line 42
    :goto_0
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    if-nez v0, :cond_1

    .line 47
    .line 48
    invoke-static {p1}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    invoke-virtual {p2, p1}, Lrcm;->d(Lj$/util/Optional;)V

    .line 53
    .line 54
    .line 55
    :cond_1
    invoke-virtual {p2}, Lrcm;->a()Lrco;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    iget-object p0, p0, Liaq;->h:Landroid/content/Context;

    .line 60
    .line 61
    invoke-static {p0}, Lhqm;->g(Landroid/content/Context;)Z

    .line 62
    .line 63
    .line 64
    move-result p2

    .line 65
    if-eqz p2, :cond_2

    .line 66
    .line 67
    invoke-static {p0}, Loum;->a(Landroid/content/Context;)Z

    .line 68
    .line 69
    .line 70
    move-result p2

    .line 71
    if-eqz p2, :cond_2

    .line 72
    .line 73
    invoke-static {p0, p1}, Lhqm;->b(Landroid/content/Context;Lrco;)Lycb;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    goto :goto_1

    .line 78
    :cond_2
    invoke-static {p1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    :goto_1
    return-object p0
.end method

.method private final Q(Lian;IZLxtv;)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p3, p4}, Liaq;->D(Lian;ZLxtv;)V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Liaq;->w:Libd;

    .line 5
    .line 6
    if-eqz p0, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0, p2}, Libd;->B(I)V

    .line 9
    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public static i(Z)Ljava/lang/String;
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    sget-object p0, Loum;->J:Lomh;

    .line 4
    .line 5
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    check-cast p0, Ljava/lang/String;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    sget-object p0, Loum;->k:Lomh;

    .line 13
    .line 14
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    check-cast p0, Ljava/lang/String;

    .line 19
    .line 20
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final A()V
    .locals 4

    .line 1
    iget-object p0, p0, Liaq;->s:Lhzs;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    sget-object p0, Liaq;->a:Lxhg;

    .line 6
    .line 7
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lxhd;

    .line 12
    .line 13
    const/16 v0, 0x41e

    .line 14
    .line 15
    const-string v1, "JarvisPromptPanelController.java"

    .line 16
    .line 17
    const-string v2, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptPanelController"

    .line 18
    .line 19
    const-string v3, "showReportContentPopup"

    .line 20
    .line 21
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lxhd;

    .line 26
    .line 27
    const-string v0, "report popup view is null"

    .line 28
    .line 29
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    invoke-virtual {p0}, Lhzs;->d()V

    .line 34
    .line 35
    .line 36
    :goto_0
    return-void
.end method

.method public final B(ZZLxtv;)V
    .locals 8

    .line 1
    sget-object v0, Lxtv;->b:Lxtv;

    .line 2
    .line 3
    iget-object v1, p0, Liaq;->D:Lian;

    .line 4
    .line 5
    sget-object v2, Lian;->g:Lian;

    .line 6
    .line 7
    iget-object v3, p0, Liaq;->o:Landroid/view/View;

    .line 8
    .line 9
    const/4 v4, 0x1

    .line 10
    const/4 v5, 0x0

    .line 11
    if-ne p3, v0, :cond_0

    .line 12
    .line 13
    move v0, v4

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    move v0, v5

    .line 16
    :goto_0
    if-ne v1, v2, :cond_1

    .line 17
    .line 18
    move v1, v4

    .line 19
    goto :goto_1

    .line 20
    :cond_1
    move v1, v5

    .line 21
    :goto_1
    if-eqz v3, :cond_3

    .line 22
    .line 23
    if-eqz v0, :cond_2

    .line 24
    .line 25
    if-nez v1, :cond_2

    .line 26
    .line 27
    move v6, v4

    .line 28
    goto :goto_2

    .line 29
    :cond_2
    move v6, v5

    .line 30
    :goto_2
    invoke-virtual {v3, v6}, Landroid/view/View;->setActivated(Z)V

    .line 31
    .line 32
    .line 33
    iget-object v3, p0, Liaq;->o:Landroid/view/View;

    .line 34
    .line 35
    invoke-virtual {v3, v6}, Landroid/view/View;->setEnabled(Z)V

    .line 36
    .line 37
    .line 38
    iget-object v3, p0, Liaq;->o:Landroid/view/View;

    .line 39
    .line 40
    invoke-virtual {p0, v3}, Liaq;->C(Landroid/view/View;)V

    .line 41
    .line 42
    .line 43
    iget-object v3, p0, Liaq;->o:Landroid/view/View;

    .line 44
    .line 45
    invoke-static {v3, v6}, Lpjh;->bk(Landroid/view/View;Z)V

    .line 46
    .line 47
    .line 48
    :cond_3
    iget-object v3, p0, Liaq;->q:Lcom/google/android/material/button/MaterialButton;

    .line 49
    .line 50
    if-eqz v3, :cond_4

    .line 51
    .line 52
    invoke-virtual {v3, v0}, Lcom/google/android/material/button/MaterialButton;->setActivated(Z)V

    .line 53
    .line 54
    .line 55
    iget-object v3, p0, Liaq;->q:Lcom/google/android/material/button/MaterialButton;

    .line 56
    .line 57
    invoke-virtual {v3, v0}, Lcom/google/android/material/button/MaterialButton;->setEnabled(Z)V

    .line 58
    .line 59
    .line 60
    iget-object v3, p0, Liaq;->q:Lcom/google/android/material/button/MaterialButton;

    .line 61
    .line 62
    invoke-virtual {p0, v3}, Liaq;->F(Lcom/google/android/material/button/MaterialButton;)V

    .line 63
    .line 64
    .line 65
    iget-object v3, p0, Liaq;->q:Lcom/google/android/material/button/MaterialButton;

    .line 66
    .line 67
    invoke-static {v3, v0}, Lpjh;->bk(Landroid/view/View;Z)V

    .line 68
    .line 69
    .line 70
    :cond_4
    iget-object v0, p0, Liaq;->ad:Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

    .line 71
    .line 72
    iget-object v3, p0, Liaq;->D:Lian;

    .line 73
    .line 74
    if-ne v3, v2, :cond_5

    .line 75
    .line 76
    move v3, v4

    .line 77
    goto :goto_3

    .line 78
    :cond_5
    move v3, v5

    .line 79
    :goto_3
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->J()Z

    .line 80
    .line 81
    .line 82
    move-result v6

    .line 83
    if-eqz v6, :cond_6

    .line 84
    .line 85
    iget-boolean v6, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->t:Z

    .line 86
    .line 87
    if-eq v3, v6, :cond_6

    .line 88
    .line 89
    iput-boolean v3, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->t:Z

    .line 90
    .line 91
    iget-object v3, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->z:Lpnq;

    .line 92
    .line 93
    new-instance v6, Lpvj;

    .line 94
    .line 95
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->eC()Ljava/lang/String;

    .line 96
    .line 97
    .line 98
    move-result-object v7

    .line 99
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->ez()Lwze;

    .line 100
    .line 101
    .line 102
    move-result-object v0

    .line 103
    invoke-direct {v6, v7, v0, v4}, Lpvj;-><init>(Ljava/lang/String;Lwze;Z)V

    .line 104
    .line 105
    .line 106
    invoke-interface {v3, v6}, Lpnq;->ao(Lpvj;)V

    .line 107
    .line 108
    .line 109
    :cond_6
    iget-object v0, p0, Liaq;->y:Landroid/widget/TextView;

    .line 110
    .line 111
    if-eqz v0, :cond_8

    .line 112
    .line 113
    iget-object v3, p0, Liaq;->D:Lian;

    .line 114
    .line 115
    if-ne v3, v2, :cond_7

    .line 116
    .line 117
    const v2, 0x7f140541

    .line 118
    .line 119
    .line 120
    goto :goto_4

    .line 121
    :cond_7
    const v2, 0x7f140542

    .line 122
    .line 123
    .line 124
    :goto_4
    invoke-virtual {v0, v2}, Landroid/widget/TextView;->setText(I)V

    .line 125
    .line 126
    .line 127
    :cond_8
    iget-object v0, p0, Liaq;->z:Landroid/view/View;

    .line 128
    .line 129
    if-eqz v0, :cond_9

    .line 130
    .line 131
    invoke-virtual {p0, v0, v1}, Liaq;->z(Landroid/view/View;Z)V

    .line 132
    .line 133
    .line 134
    :cond_9
    iget-object v0, p0, Liaq;->A:Landroid/view/View;

    .line 135
    .line 136
    if-eqz v0, :cond_a

    .line 137
    .line 138
    invoke-virtual {p0, v0, v1}, Liaq;->z(Landroid/view/View;Z)V

    .line 139
    .line 140
    .line 141
    :cond_a
    iget-object v0, p0, Liaq;->p:Landroid/view/View;

    .line 142
    .line 143
    if-eqz v0, :cond_c

    .line 144
    .line 145
    sget-object v2, Lxtv;->r:Lxtv;

    .line 146
    .line 147
    if-eq p3, v2, :cond_b

    .line 148
    .line 149
    sget-object v2, Lxtv;->I:Lxtv;

    .line 150
    .line 151
    if-eq p3, v2, :cond_b

    .line 152
    .line 153
    if-nez v1, :cond_b

    .line 154
    .line 155
    move p3, v4

    .line 156
    goto :goto_5

    .line 157
    :cond_b
    move p3, v5

    .line 158
    :goto_5
    invoke-virtual {v0, p3}, Landroid/view/View;->setActivated(Z)V

    .line 159
    .line 160
    .line 161
    iget-object v0, p0, Liaq;->p:Landroid/view/View;

    .line 162
    .line 163
    invoke-virtual {v0, p3}, Landroid/view/View;->setEnabled(Z)V

    .line 164
    .line 165
    .line 166
    iget-object v0, p0, Liaq;->p:Landroid/view/View;

    .line 167
    .line 168
    invoke-virtual {p0, v0}, Liaq;->E(Landroid/view/View;)V

    .line 169
    .line 170
    .line 171
    iget-object v0, p0, Liaq;->p:Landroid/view/View;

    .line 172
    .line 173
    invoke-static {v0, p3}, Lpjh;->bk(Landroid/view/View;Z)V

    .line 174
    .line 175
    .line 176
    :cond_c
    iget-object p3, p0, Liaq;->n:Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptFunctionView;

    .line 177
    .line 178
    const/16 v0, 0x8

    .line 179
    .line 180
    if-eqz p3, :cond_e

    .line 181
    .line 182
    iput-boolean p1, p3, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptFunctionView;->a:Z

    .line 183
    .line 184
    if-eq v4, p1, :cond_d

    .line 185
    .line 186
    move v2, v0

    .line 187
    goto :goto_6

    .line 188
    :cond_d
    move v2, v5

    .line 189
    :goto_6
    invoke-virtual {p3, v2}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptFunctionView;->setVisibility(I)V

    .line 190
    .line 191
    .line 192
    :cond_e
    iget-object p3, p0, Liaq;->B:Landroid/view/View;

    .line 193
    .line 194
    if-eqz p3, :cond_10

    .line 195
    .line 196
    if-ne v4, v1, :cond_f

    .line 197
    .line 198
    move v5, v0

    .line 199
    :cond_f
    invoke-virtual {p3, v5}, Landroid/view/View;->setVisibility(I)V

    .line 200
    .line 201
    .line 202
    :cond_10
    iget-object p3, p0, Liaq;->s:Lhzs;

    .line 203
    .line 204
    if-eqz p3, :cond_11

    .line 205
    .line 206
    invoke-virtual {p3, p1}, Lhzs;->b(Z)V

    .line 207
    .line 208
    .line 209
    :cond_11
    if-eqz p2, :cond_13

    .line 210
    .line 211
    iget-object p0, p0, Liaq;->T:Lhxt;

    .line 212
    .line 213
    if-eqz p0, :cond_13

    .line 214
    .line 215
    if-eqz p1, :cond_12

    .line 216
    .line 217
    invoke-virtual {p0}, Lhxt;->ad()V

    .line 218
    .line 219
    .line 220
    goto :goto_7

    .line 221
    :cond_12
    invoke-virtual {p0}, Lhxt;->af()V

    .line 222
    .line 223
    .line 224
    :cond_13
    :goto_7
    return-void
.end method

.method public final C(Landroid/view/View;)V
    .locals 2

    .line 1
    invoke-virtual {p1}, Landroid/view/View;->getVisibility()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p1}, Landroid/view/View;->isActivated()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    new-instance v0, Lhzi;

    .line 14
    .line 15
    const/16 v1, 0x8

    .line 16
    .line 17
    invoke-direct {v0, p0, v1}, Lhzi;-><init>(Ljava/lang/Object;I)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p1, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    const/4 p0, 0x0

    .line 25
    invoke-virtual {p1, p0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 26
    .line 27
    .line 28
    :goto_0
    return-void
.end method

.method public final D(Lian;ZLxtv;)V
    .locals 8

    .line 1
    iget-boolean v0, p0, Liaq;->P:Z

    .line 2
    .line 3
    iget-object v1, p0, Liaq;->D:Lian;

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    if-ne p1, v1, :cond_0

    .line 7
    .line 8
    sget-object v1, Lian;->b:Lian;

    .line 9
    .line 10
    if-ne p1, v1, :cond_13

    .line 11
    .line 12
    if-eqz v0, :cond_13

    .line 13
    .line 14
    move v0, v2

    .line 15
    :cond_0
    sget-object v1, Lian;->a:Lian;

    .line 16
    .line 17
    const/4 v3, 0x0

    .line 18
    if-ne p1, v1, :cond_1

    .line 19
    .line 20
    iput-boolean v3, p0, Liaq;->E:Z

    .line 21
    .line 22
    sget-object v4, Lxed;->a:Lwyx;

    .line 23
    .line 24
    iput-object v4, p0, Liaq;->G:Lwyx;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_1
    sget-object v4, Lian;->d:Lian;

    .line 28
    .line 29
    if-ne p1, v4, :cond_2

    .line 30
    .line 31
    iput-boolean v2, p0, Liaq;->E:Z

    .line 32
    .line 33
    :cond_2
    :goto_0
    iget-object v4, p0, Liaq;->D:Lian;

    .line 34
    .line 35
    sget-object v5, Lian;->c:Lian;

    .line 36
    .line 37
    if-ne v4, v5, :cond_3

    .line 38
    .line 39
    if-ne p1, v1, :cond_3

    .line 40
    .line 41
    move v5, v2

    .line 42
    goto :goto_1

    .line 43
    :cond_3
    move v5, v3

    .line 44
    :goto_1
    invoke-static {p1}, Liaq;->N(Lian;)Z

    .line 45
    .line 46
    .line 47
    move-result v6

    .line 48
    const/16 v7, 0x8

    .line 49
    .line 50
    if-nez v6, :cond_6

    .line 51
    .line 52
    if-nez v5, :cond_6

    .line 53
    .line 54
    if-eq v4, v1, :cond_4

    .line 55
    .line 56
    invoke-static {v4}, Liaq;->N(Lian;)Z

    .line 57
    .line 58
    .line 59
    move-result v4

    .line 60
    if-eqz v4, :cond_6

    .line 61
    .line 62
    if-nez v0, :cond_6

    .line 63
    .line 64
    :cond_4
    iget-object v4, p0, Liaq;->ad:Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

    .line 65
    .line 66
    iget-object v5, v4, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->c:Landroid/view/View;

    .line 67
    .line 68
    if-eqz v5, :cond_6

    .line 69
    .line 70
    invoke-virtual {v4, v3}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->I(I)V

    .line 71
    .line 72
    .line 73
    iget-object v5, v4, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->p:Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptNotice;

    .line 74
    .line 75
    if-eqz v5, :cond_5

    .line 76
    .line 77
    invoke-virtual {v5}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptNotice;->getVisibility()I

    .line 78
    .line 79
    .line 80
    move-result v5

    .line 81
    if-nez v5, :cond_5

    .line 82
    .line 83
    iget-object v5, v4, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->p:Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptNotice;

    .line 84
    .line 85
    invoke-virtual {v5, v7}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptNotice;->setVisibility(I)V

    .line 86
    .line 87
    .line 88
    :cond_5
    iget-object v5, v4, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->y:Landroid/content/Context;

    .line 89
    .line 90
    invoke-virtual {v5}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 91
    .line 92
    .line 93
    move-result-object v5

    .line 94
    const v6, 0x7f0703a4

    .line 95
    .line 96
    .line 97
    invoke-virtual {v5, v6}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 98
    .line 99
    .line 100
    move-result v5

    .line 101
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 102
    .line 103
    .line 104
    move-result-object v6

    .line 105
    invoke-virtual {v4, v5, v2, v6}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->E(IZLj$/util/Optional;)V

    .line 106
    .line 107
    .line 108
    :cond_6
    sget-object v4, Lian;->b:Lian;

    .line 109
    .line 110
    if-ne p1, v4, :cond_7

    .line 111
    .line 112
    move v5, v3

    .line 113
    goto :goto_2

    .line 114
    :cond_7
    move v5, v2

    .line 115
    :goto_2
    if-ne p1, v4, :cond_8

    .line 116
    .line 117
    if-eqz v0, :cond_8

    .line 118
    .line 119
    iget-object v0, p0, Liaq;->ad:Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

    .line 120
    .line 121
    invoke-virtual {v0, v2}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->G(Z)V

    .line 122
    .line 123
    .line 124
    :cond_8
    invoke-static {p1}, Liaq;->N(Lian;)Z

    .line 125
    .line 126
    .line 127
    move-result v0

    .line 128
    iget-object v6, p0, Liaq;->u:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 129
    .line 130
    if-eqz v6, :cond_b

    .line 131
    .line 132
    if-nez v0, :cond_9

    .line 133
    .line 134
    invoke-virtual {v6, v7}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->setVisibility(I)V

    .line 135
    .line 136
    .line 137
    goto :goto_3

    .line 138
    :cond_9
    iget-object v0, p0, Liaq;->D:Lian;

    .line 139
    .line 140
    sget-object v1, Lian;->e:Lian;

    .line 141
    .line 142
    if-eq v0, v1, :cond_a

    .line 143
    .line 144
    sget-object v1, Lian;->f:Lian;

    .line 145
    .line 146
    if-eq v0, v1, :cond_a

    .line 147
    .line 148
    if-eq v0, v4, :cond_a

    .line 149
    .line 150
    iget-object v0, p0, Liaq;->h:Landroid/content/Context;

    .line 151
    .line 152
    new-instance v1, Liao;

    .line 153
    .line 154
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 155
    .line 156
    .line 157
    move-result-object v0

    .line 158
    const v6, 0x7f0703ad

    .line 159
    .line 160
    .line 161
    invoke-virtual {v0, v6}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 162
    .line 163
    .line 164
    move-result v0

    .line 165
    new-instance v6, Lhzy;

    .line 166
    .line 167
    invoke-direct {v6, p0, v3}, Lhzy;-><init>(Ljava/lang/Object;I)V

    .line 168
    .line 169
    .line 170
    invoke-direct {v1, v0, v6}, Liao;-><init>(ILjava/lang/Runnable;)V

    .line 171
    .line 172
    .line 173
    invoke-static {v1}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 174
    .line 175
    .line 176
    move-result-object v0

    .line 177
    invoke-virtual {p0, v3, v0}, Liaq;->s(ILj$/util/Optional;)V

    .line 178
    .line 179
    .line 180
    goto :goto_4

    .line 181
    :cond_a
    invoke-virtual {v6, v3}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->setVisibility(I)V

    .line 182
    .line 183
    .line 184
    goto :goto_4

    .line 185
    :cond_b
    if-nez v0, :cond_c

    .line 186
    .line 187
    :goto_3
    if-eq p1, v1, :cond_c

    .line 188
    .line 189
    iget-object v0, p0, Liaq;->U:Lycb;

    .line 190
    .line 191
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 192
    .line 193
    .line 194
    const/4 v0, 0x0

    .line 195
    iput-object v0, p0, Liaq;->U:Lycb;

    .line 196
    .line 197
    iget-object v1, p0, Liaq;->V:Lycb;

    .line 198
    .line 199
    invoke-static {v1}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 200
    .line 201
    .line 202
    iput-object v0, p0, Liaq;->V:Lycb;

    .line 203
    .line 204
    :cond_c
    :goto_4
    iput-object p1, p0, Liaq;->D:Lian;

    .line 205
    .line 206
    iget-object v0, p0, Liaq;->ad:Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

    .line 207
    .line 208
    sget-object v1, Lian;->e:Lian;

    .line 209
    .line 210
    if-eq p1, v1, :cond_d

    .line 211
    .line 212
    sget-object v6, Lian;->f:Lian;

    .line 213
    .line 214
    if-eq p1, v6, :cond_d

    .line 215
    .line 216
    if-eq p1, v4, :cond_d

    .line 217
    .line 218
    move v4, v2

    .line 219
    goto :goto_5

    .line 220
    :cond_d
    move v4, v3

    .line 221
    :goto_5
    iput-boolean v4, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->i:Z

    .line 222
    .line 223
    if-eqz v4, :cond_e

    .line 224
    .line 225
    iget-object v4, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->y:Landroid/content/Context;

    .line 226
    .line 227
    const v6, 0x7f14054e

    .line 228
    .line 229
    .line 230
    invoke-virtual {v4, v6}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 231
    .line 232
    .line 233
    move-result-object v4

    .line 234
    invoke-virtual {v0, v4}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->i(Ljava/lang/CharSequence;)V

    .line 235
    .line 236
    .line 237
    goto :goto_6

    .line 238
    :cond_e
    iget-object v4, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->y:Landroid/content/Context;

    .line 239
    .line 240
    const v6, 0x7f14054d

    .line 241
    .line 242
    .line 243
    invoke-virtual {v4, v6}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 244
    .line 245
    .line 246
    move-result-object v4

    .line 247
    invoke-virtual {v0, v4}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->i(Ljava/lang/CharSequence;)V

    .line 248
    .line 249
    .line 250
    :goto_6
    if-eq p1, v1, :cond_f

    .line 251
    .line 252
    sget-object v0, Lian;->f:Lian;

    .line 253
    .line 254
    if-eq p1, v0, :cond_f

    .line 255
    .line 256
    sget-object v0, Lian;->g:Lian;

    .line 257
    .line 258
    if-ne p1, v0, :cond_10

    .line 259
    .line 260
    :cond_f
    if-nez p2, :cond_10

    .line 261
    .line 262
    move p2, v2

    .line 263
    goto :goto_7

    .line 264
    :cond_10
    move p2, v3

    .line 265
    :goto_7
    invoke-virtual {p0, p2, v2, p3}, Liaq;->B(ZZLxtv;)V

    .line 266
    .line 267
    .line 268
    iget-object p2, p0, Liaq;->w:Libd;

    .line 269
    .line 270
    if-eqz p2, :cond_11

    .line 271
    .line 272
    xor-int/2addr v5, v2

    .line 273
    iput-boolean v5, p2, Libd;->l:Z

    .line 274
    .line 275
    iget-object p3, p2, Libd;->j:Ljava/util/List;

    .line 276
    .line 277
    invoke-interface {p3}, Ljava/util/List;->isEmpty()Z

    .line 278
    .line 279
    .line 280
    move-result v0

    .line 281
    if-nez v0, :cond_11

    .line 282
    .line 283
    invoke-interface {p3}, Ljava/util/List;->size()I

    .line 284
    .line 285
    .line 286
    move-result p3

    .line 287
    add-int/lit8 p3, p3, -0x1

    .line 288
    .line 289
    invoke-virtual {p2, p3}, Ljx;->gP(I)V

    .line 290
    .line 291
    .line 292
    :cond_11
    iget-object p0, p0, Liaq;->t:Landroid/support/v7/widget/RecyclerView;

    .line 293
    .line 294
    if-eqz p0, :cond_13

    .line 295
    .line 296
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 297
    .line 298
    if-eqz p0, :cond_13

    .line 299
    .line 300
    instance-of p2, p0, Liap;

    .line 301
    .line 302
    if-eqz p2, :cond_13

    .line 303
    .line 304
    check-cast p0, Liap;

    .line 305
    .line 306
    if-eq p1, v1, :cond_12

    .line 307
    .line 308
    sget-object p2, Lian;->f:Lian;

    .line 309
    .line 310
    if-eq p1, p2, :cond_12

    .line 311
    .line 312
    sget-object p2, Lian;->g:Lian;

    .line 313
    .line 314
    if-eq p1, p2, :cond_12

    .line 315
    .line 316
    move v2, v3

    .line 317
    :cond_12
    iput-boolean v2, p0, Liap;->a:Z

    .line 318
    .line 319
    :cond_13
    return-void
.end method

.method public final E(Landroid/view/View;)V
    .locals 2

    .line 1
    invoke-virtual {p1}, Landroid/view/View;->getVisibility()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p1}, Landroid/view/View;->isActivated()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    new-instance v0, Lhzi;

    .line 14
    .line 15
    const/4 v1, 0x7

    .line 16
    invoke-direct {v0, p0, v1}, Lhzi;-><init>(Ljava/lang/Object;I)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {p1, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 p0, 0x0

    .line 24
    invoke-virtual {p1, p0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 25
    .line 26
    .line 27
    :goto_0
    return-void
.end method

.method public final F(Lcom/google/android/material/button/MaterialButton;)V
    .locals 4

    .line 1
    iget-object v0, p0, Liaq;->D:Lian;

    .line 2
    .line 3
    sget-object v1, Lian;->g:Lian;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    if-ne v0, v1, :cond_0

    .line 8
    .line 9
    move v0, v3

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    move v0, v2

    .line 12
    :goto_0
    if-eqz v0, :cond_1

    .line 13
    .line 14
    const v1, 0x7f141707

    .line 15
    .line 16
    .line 17
    goto :goto_1

    .line 18
    :cond_1
    const v1, 0x7f141704

    .line 19
    .line 20
    .line 21
    :goto_1
    invoke-static {p1, v1}, Ltrw;->A(Landroid/widget/TextView;I)V

    .line 22
    .line 23
    .line 24
    if-eqz v0, :cond_4

    .line 25
    .line 26
    invoke-virtual {p0}, Liaq;->a()Liay;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    if-eqz v1, :cond_2

    .line 31
    .line 32
    iget-object v1, v1, Liay;->b:Ljava/lang/CharSequence;

    .line 33
    .line 34
    if-eqz v1, :cond_2

    .line 35
    .line 36
    invoke-interface {v1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    invoke-virtual {v1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    .line 45
    .line 46
    .line 47
    move-result v1

    .line 48
    if-eqz v1, :cond_3

    .line 49
    .line 50
    :cond_2
    move v2, v3

    .line 51
    :cond_3
    xor-int/2addr v2, v3

    .line 52
    invoke-virtual {p1, v2}, Lcom/google/android/material/button/MaterialButton;->setActivated(Z)V

    .line 53
    .line 54
    .line 55
    invoke-virtual {p1, v2}, Lcom/google/android/material/button/MaterialButton;->setEnabled(Z)V

    .line 56
    .line 57
    .line 58
    :cond_4
    invoke-virtual {p1}, Lcom/google/android/material/button/MaterialButton;->getVisibility()I

    .line 59
    .line 60
    .line 61
    move-result v1

    .line 62
    if-nez v1, :cond_5

    .line 63
    .line 64
    invoke-virtual {p1}, Lcom/google/android/material/button/MaterialButton;->isActivated()Z

    .line 65
    .line 66
    .line 67
    move-result v1

    .line 68
    if-eqz v1, :cond_5

    .line 69
    .line 70
    new-instance v1, Lhzz;

    .line 71
    .line 72
    invoke-direct {v1, p0, v0}, Lhzz;-><init>(Liaq;Z)V

    .line 73
    .line 74
    .line 75
    invoke-virtual {p1, v1}, Lcom/google/android/material/button/MaterialButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 76
    .line 77
    .line 78
    goto :goto_2

    .line 79
    :cond_5
    const/4 p0, 0x0

    .line 80
    invoke-virtual {p1, p0}, Lcom/google/android/material/button/MaterialButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 81
    .line 82
    .line 83
    :goto_2
    return-void
.end method

.method public final G(Z)V
    .locals 6

    .line 1
    iget-object v0, p0, Liaq;->w:Libd;

    .line 2
    .line 3
    if-eqz v0, :cond_a

    .line 4
    .line 5
    iget-object v1, p0, Liaq;->t:Landroid/support/v7/widget/RecyclerView;

    .line 6
    .line 7
    if-eqz v1, :cond_a

    .line 8
    .line 9
    iput-boolean p1, p0, Liaq;->N:Z

    .line 10
    .line 11
    iget v0, v0, Libd;->k:I

    .line 12
    .line 13
    invoke-virtual {v1, v0}, Landroid/support/v7/widget/RecyclerView;->im(I)Lku;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Libc;

    .line 18
    .line 19
    const/4 v1, 0x0

    .line 20
    if-nez v0, :cond_0

    .line 21
    .line 22
    move-object v2, v1

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    iget-object v2, v0, Libc;->t:Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptDraftEditText;

    .line 25
    .line 26
    :goto_0
    const/4 v3, 0x1

    .line 27
    if-eqz v0, :cond_3

    .line 28
    .line 29
    if-eqz v2, :cond_3

    .line 30
    .line 31
    iget-object v0, p0, Liaq;->ad:Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

    .line 32
    .line 33
    if-eqz p1, :cond_1

    .line 34
    .line 35
    invoke-virtual {v0, v2}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->F(Landroid/view/View;)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->J()Z

    .line 39
    .line 40
    .line 41
    move-result v1

    .line 42
    if-nez v1, :cond_2

    .line 43
    .line 44
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->k:Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptExtensionView;

    .line 45
    .line 46
    if-eqz v1, :cond_2

    .line 47
    .line 48
    invoke-virtual {v1}, Ltrb;->f()V

    .line 49
    .line 50
    .line 51
    goto :goto_1

    .line 52
    :cond_1
    invoke-virtual {v2, v1}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 53
    .line 54
    .line 55
    :cond_2
    :goto_1
    invoke-virtual {v2, p1}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptDraftEditText;->d(Z)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->J()Z

    .line 59
    .line 60
    .line 61
    move-result v1

    .line 62
    if-eqz v1, :cond_3

    .line 63
    .line 64
    iget-boolean v1, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->s:Z

    .line 65
    .line 66
    if-eq v1, p1, :cond_3

    .line 67
    .line 68
    iput-boolean p1, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->s:Z

    .line 69
    .line 70
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->z:Lpnq;

    .line 71
    .line 72
    new-instance v4, Lpvj;

    .line 73
    .line 74
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->eC()Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object v5

    .line 78
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->ez()Lwze;

    .line 79
    .line 80
    .line 81
    move-result-object v0

    .line 82
    invoke-direct {v4, v5, v0, v3}, Lpvj;-><init>(Ljava/lang/String;Lwze;Z)V

    .line 83
    .line 84
    .line 85
    invoke-interface {v1, v4}, Lpnq;->ao(Lpvj;)V

    .line 86
    .line 87
    .line 88
    :cond_3
    if-eqz p1, :cond_5

    .line 89
    .line 90
    iget-object p1, p0, Liaq;->k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 91
    .line 92
    if-eqz p1, :cond_4

    .line 93
    .line 94
    const/4 v0, 0x0

    .line 95
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->setCursorVisible(Z)V

    .line 96
    .line 97
    .line 98
    iget-object p1, p0, Liaq;->k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 99
    .line 100
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->clearFocus()V

    .line 101
    .line 102
    .line 103
    iget-boolean p1, p0, Liaq;->O:Z

    .line 104
    .line 105
    if-eqz p1, :cond_4

    .line 106
    .line 107
    iget-object p1, p0, Liaq;->k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 108
    .line 109
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->setVisibility(I)V

    .line 110
    .line 111
    .line 112
    :cond_4
    if-eqz v2, :cond_a

    .line 113
    .line 114
    invoke-virtual {v2}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptDraftEditText;->requestFocus()Z

    .line 115
    .line 116
    .line 117
    iget-object p0, p0, Liaq;->ad:Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

    .line 118
    .line 119
    invoke-virtual {p0, v2}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->H(Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;)V

    .line 120
    .line 121
    .line 122
    goto :goto_3

    .line 123
    :cond_5
    if-eqz v2, :cond_6

    .line 124
    .line 125
    invoke-virtual {v2}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptDraftEditText;->clearFocus()V

    .line 126
    .line 127
    .line 128
    :cond_6
    iget-object p1, p0, Liaq;->k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 129
    .line 130
    if-eqz p1, :cond_7

    .line 131
    .line 132
    invoke-virtual {p1, v3}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->setCursorVisible(Z)V

    .line 133
    .line 134
    .line 135
    iget-object p1, p0, Liaq;->k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 136
    .line 137
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->requestFocus()Z

    .line 138
    .line 139
    .line 140
    :cond_7
    iget-object p1, p0, Liaq;->J:Lyxd;

    .line 141
    .line 142
    sget-object v0, Lyxd;->a:Lyxd;

    .line 143
    .line 144
    invoke-virtual {p1, v0}, Laaxe;->equals(Ljava/lang/Object;)Z

    .line 145
    .line 146
    .line 147
    move-result p1

    .line 148
    if-eqz p1, :cond_8

    .line 149
    .line 150
    invoke-static {}, Lgqi;->t()Lyxd;

    .line 151
    .line 152
    .line 153
    move-result-object p1

    .line 154
    iput-object p1, p0, Liaq;->J:Lyxd;

    .line 155
    .line 156
    :cond_8
    iget-object p0, p0, Liaq;->J:Lyxd;

    .line 157
    .line 158
    iget-object p0, p0, Lyxd;->d:Laaxu;

    .line 159
    .line 160
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 161
    .line 162
    .line 163
    move-result-object p0

    .line 164
    :goto_2
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 165
    .line 166
    .line 167
    move-result p1

    .line 168
    if-eqz p1, :cond_a

    .line 169
    .line 170
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 171
    .line 172
    .line 173
    move-result-object p1

    .line 174
    check-cast p1, Lyxe;

    .line 175
    .line 176
    iget v0, p1, Lyxe;->c:I

    .line 177
    .line 178
    iget v0, p1, Lyxe;->d:I

    .line 179
    .line 180
    iget p1, p1, Lyxe;->e:I

    .line 181
    .line 182
    invoke-static {p1}, Lyxf;->b(I)Lyxf;

    .line 183
    .line 184
    .line 185
    move-result-object p1

    .line 186
    if-nez p1, :cond_9

    .line 187
    .line 188
    sget-object p1, Lyxf;->a:Lyxf;

    .line 189
    .line 190
    :cond_9
    invoke-virtual {p1}, Lyxf;->name()Ljava/lang/String;

    .line 191
    .line 192
    .line 193
    goto :goto_2

    .line 194
    :cond_a
    :goto_3
    return-void
.end method

.method public final H(Ljava/lang/String;Ljava/lang/CharSequence;Lian;Ljava/lang/String;ZZLxtv;ZLxru;)V
    .locals 11

    .line 1
    sget-object v10, Louk;->a:Louk;

    .line 2
    .line 3
    move-object v0, p0

    .line 4
    move-object v1, p1

    .line 5
    move-object v2, p2

    .line 6
    move-object v3, p3

    .line 7
    move-object v4, p4

    .line 8
    move/from16 v5, p5

    .line 9
    .line 10
    move/from16 v6, p6

    .line 11
    .line 12
    move-object/from16 v7, p7

    .line 13
    .line 14
    move/from16 v8, p8

    .line 15
    .line 16
    move-object/from16 v9, p9

    .line 17
    .line 18
    invoke-virtual/range {v0 .. v10}, Liaq;->I(Ljava/lang/String;Ljava/lang/CharSequence;Lian;Ljava/lang/String;ZZLxtv;ZLxru;Louk;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final I(Ljava/lang/String;Ljava/lang/CharSequence;Lian;Ljava/lang/String;ZZLxtv;ZLxru;Louk;)V
    .locals 11

    .line 1
    sget-object v0, Liaq;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x947

    .line 10
    .line 11
    const-string v2, "JarvisPromptPanelController.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptPanelController"

    .line 14
    .line 15
    const-string v4, "updateResultInternal"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "Open prompt Gen AI generation: %s."

    .line 24
    .line 25
    invoke-interface {v0, v1, p3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    iget-object v0, p0, Liaq;->w:Libd;

    .line 29
    .line 30
    if-eqz v0, :cond_2

    .line 31
    .line 32
    sget-object v0, Lian;->e:Lian;

    .line 33
    .line 34
    if-ne p3, v0, :cond_0

    .line 35
    .line 36
    const/4 v0, 0x1

    .line 37
    goto :goto_0

    .line 38
    :cond_0
    const/4 v0, 0x0

    .line 39
    :goto_0
    move v3, v0

    .line 40
    iget-object v10, p0, Liaq;->H:Ljava/lang/Integer;

    .line 41
    .line 42
    move-object v0, p1

    .line 43
    move-object v1, p2

    .line 44
    move-object v2, p4

    .line 45
    move/from16 v4, p5

    .line 46
    .line 47
    move/from16 v5, p6

    .line 48
    .line 49
    move-object/from16 v6, p7

    .line 50
    .line 51
    move/from16 v7, p8

    .line 52
    .line 53
    move-object/from16 v8, p9

    .line 54
    .line 55
    move-object/from16 v9, p10

    .line 56
    .line 57
    invoke-static/range {v0 .. v10}, Lfhf;->bt(Ljava/lang/String;Ljava/lang/CharSequence;Ljava/lang/CharSequence;ZZZLxtv;ZLxru;Louk;Ljava/lang/Integer;)Liay;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    iget-object p2, p0, Liaq;->w:Libd;

    .line 62
    .line 63
    invoke-virtual {p2}, Libd;->gJ()I

    .line 64
    .line 65
    .line 66
    move-result p2

    .line 67
    add-int/lit8 p2, p2, -0x1

    .line 68
    .line 69
    iget-object v0, p0, Liaq;->w:Libd;

    .line 70
    .line 71
    if-ltz p2, :cond_1

    .line 72
    .line 73
    invoke-virtual {v0, p2, p1}, Libd;->C(ILiay;)V

    .line 74
    .line 75
    .line 76
    goto :goto_1

    .line 77
    :cond_1
    invoke-virtual {v0, p1}, Libd;->y(Liay;)I

    .line 78
    .line 79
    .line 80
    move-result p2

    .line 81
    :goto_1
    iget-object p1, p1, Liay;->g:Lxtv;

    .line 82
    .line 83
    move/from16 v4, p5

    .line 84
    .line 85
    invoke-direct {p0, p3, p2, v4, p1}, Liaq;->Q(Lian;IZLxtv;)V

    .line 86
    .line 87
    .line 88
    :cond_2
    return-void
.end method

.method public final J()V
    .locals 2

    .line 1
    iget-object v0, p0, Liaq;->I:Lyxd;

    .line 2
    .line 3
    sget-object v1, Lyxd;->a:Lyxd;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Laaxe;->equals(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-static {}, Lgqi;->t()Lyxd;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    iput-object v0, p0, Liaq;->I:Lyxd;

    .line 16
    .line 17
    :cond_0
    iget-object p0, p0, Liaq;->I:Lyxd;

    .line 18
    .line 19
    iget-object p0, p0, Lyxd;->d:Laaxu;

    .line 20
    .line 21
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    if-eqz v0, :cond_2

    .line 30
    .line 31
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    check-cast v0, Lyxe;

    .line 36
    .line 37
    iget v1, v0, Lyxe;->c:I

    .line 38
    .line 39
    iget v1, v0, Lyxe;->d:I

    .line 40
    .line 41
    iget v0, v0, Lyxe;->e:I

    .line 42
    .line 43
    invoke-static {v0}, Lyxf;->b(I)Lyxf;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    if-nez v0, :cond_1

    .line 48
    .line 49
    sget-object v0, Lyxf;->a:Lyxf;

    .line 50
    .line 51
    :cond_1
    invoke-virtual {v0}, Lyxf;->name()Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_2
    return-void
.end method

.method public final K()Z
    .locals 0

    .line 1
    iget-object p0, p0, Liaq;->ac:Lhzh;

    .line 2
    .line 3
    iget-object p0, p0, Lhzh;->l:Landroid/view/inputmethod/EditorInfo;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const-string p0, ""

    .line 11
    .line 12
    :goto_0
    invoke-static {p0}, Lrme;->a(Ljava/lang/String;)Z

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    return p0
.end method

.method public final L()Z
    .locals 0

    .line 1
    iget-object p0, p0, Liaq;->h:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {p0}, Lrme;->b(Landroid/content/Context;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final M(Lycb;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Liaq;->X:Lycb;

    .line 2
    .line 3
    if-ne p1, p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public final a()Liay;
    .locals 2

    .line 1
    iget-object p0, p0, Liaq;->w:Libd;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget v0, p0, Libd;->k:I

    .line 6
    .line 7
    if-ltz v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Libd;->j:Ljava/util/List;

    .line 10
    .line 11
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-ge v0, v1, :cond_0

    .line 16
    .line 17
    invoke-interface {p0, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    check-cast p0, Liay;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    const/4 p0, 0x0

    .line 25
    :goto_0
    return-object p0
.end method

.method public final b()Lrmc;
    .locals 1

    .line 1
    iget-object p0, p0, Liaq;->ac:Lhzh;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lhzh;->c()Lrco;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lrco;->g:Lj$/util/Optional;

    .line 12
    .line 13
    invoke-virtual {p0}, Lj$/util/Optional;->isPresent()Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    invoke-virtual {p0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    check-cast p0, Lrmc;

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    sget-object p0, Liaq;->b:Lrmc;

    .line 27
    .line 28
    :goto_0
    return-object p0
.end method

.method public final c(Ljava/lang/String;)Lycb;
    .locals 6

    .line 1
    iget-object v0, p0, Liaq;->w:Libd;

    .line 2
    .line 3
    const-string v1, ""

    .line 4
    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Liaq;->a:Lxhg;

    .line 8
    .line 9
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Lxhd;

    .line 14
    .line 15
    const/16 v2, 0x7f7

    .line 16
    .line 17
    const-string v3, "JarvisPromptPanelController.java"

    .line 18
    .line 19
    const-string v4, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptPanelController"

    .line 20
    .line 21
    const-string v5, "getLastSuccessfulDraft"

    .line 22
    .line 23
    invoke-interface {v0, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Lxhd;

    .line 28
    .line 29
    const-string v2, "jarvisResultAdapter is null"

    .line 30
    .line 31
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    goto :goto_1

    .line 35
    :cond_0
    iget v2, v0, Libd;->k:I

    .line 36
    .line 37
    :goto_0
    if-ltz v2, :cond_2

    .line 38
    .line 39
    iget-object v3, v0, Libd;->j:Ljava/util/List;

    .line 40
    .line 41
    invoke-interface {v3, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v3

    .line 45
    check-cast v3, Liay;

    .line 46
    .line 47
    iget-boolean v4, v3, Liay;->d:Z

    .line 48
    .line 49
    if-eqz v4, :cond_1

    .line 50
    .line 51
    iget-object v0, v3, Liay;->b:Ljava/lang/CharSequence;

    .line 52
    .line 53
    if-eqz v0, :cond_2

    .line 54
    .line 55
    invoke-interface {v0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object v1

    .line 59
    goto :goto_1

    .line 60
    :cond_1
    add-int/lit8 v2, v2, -0x1

    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_2
    :goto_1
    invoke-direct {p0, p1, v1}, Liaq;->P(Ljava/lang/String;Ljava/lang/String;)Lycb;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    return-object p0
.end method

.method public final synthetic close()V
    .locals 0

    .line 1
    invoke-static {p0}, Lpjh;->cn(Lqlj;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final d()Lj$/time/Duration;
    .locals 2

    .line 1
    iget-object p0, p0, Liaq;->ac:Lhzh;

    .line 2
    .line 3
    invoke-virtual {p0}, Lhzh;->c()Lrco;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-static {p0}, Lrco;->x(Lrco;)Lj$/time/Duration;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    if-nez p0, :cond_0

    .line 12
    .line 13
    sget-object p0, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 17
    .line 18
    .line 19
    move-result-wide v0

    .line 20
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    invoke-virtual {v0, p0}, Lj$/time/Duration;->minus(Lj$/time/Duration;)Lj$/time/Duration;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    :goto_0
    return-object p0
.end method

.method public final e()Ljava/lang/String;
    .locals 1

    .line 1
    iget-object p0, p0, Liaq;->ac:Lhzh;

    .line 2
    .line 3
    const-string v0, ""

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lhzh;->c()Lrco;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    iget-object p0, p0, Lrco;->i:Lj$/util/Optional;

    .line 14
    .line 15
    invoke-virtual {p0, v0}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    move-object v0, p0

    .line 20
    check-cast v0, Ljava/lang/String;

    .line 21
    .line 22
    :cond_0
    return-object v0
.end method

.method public final f()Ljava/lang/String;
    .locals 3

    .line 1
    iget-object v0, p0, Liaq;->w:Libd;

    .line 2
    .line 3
    const-string v1, ""

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Liaq;->D:Lian;

    .line 8
    .line 9
    sget-object v2, Lian;->f:Lian;

    .line 10
    .line 11
    if-eq p0, v2, :cond_0

    .line 12
    .line 13
    invoke-virtual {v0}, Libd;->z()Libc;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    iget-object p0, p0, Libc;->t:Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptDraftEditText;

    .line 20
    .line 21
    invoke-virtual {p0}, Lgx;->getText()Landroid/text/Editable;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    if-eqz v0, :cond_0

    .line 26
    .line 27
    invoke-virtual {p0}, Lgx;->getText()Landroid/text/Editable;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    :cond_0
    return-object v1
.end method

.method public final g(Lj$/util/Optional;)Ljava/lang/String;
    .locals 1

    .line 1
    invoke-virtual {p1}, Lj$/util/Optional;->isPresent()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    invoke-virtual {p1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    check-cast p1, Lxtv;

    .line 12
    .line 13
    invoke-virtual {p1}, Lxtv;->ordinal()I

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    const/4 v0, 0x7

    .line 18
    if-eq p1, v0, :cond_1

    .line 19
    .line 20
    const/16 v0, 0x11

    .line 21
    .line 22
    if-eq p1, v0, :cond_0

    .line 23
    .line 24
    const/16 v0, 0x22

    .line 25
    .line 26
    if-eq p1, v0, :cond_0

    .line 27
    .line 28
    sget-object p1, Loum;->a:Lomh;

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    iget-object p0, p0, Liaq;->h:Landroid/content/Context;

    .line 32
    .line 33
    sget p1, Liaq;->e:I

    .line 34
    .line 35
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    goto :goto_1

    .line 40
    :cond_1
    iget-object p0, p0, Liaq;->h:Landroid/content/Context;

    .line 41
    .line 42
    sget p1, Liaq;->d:I

    .line 43
    .line 44
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    goto :goto_1

    .line 49
    :cond_2
    :goto_0
    iget-object p0, p0, Liaq;->h:Landroid/content/Context;

    .line 50
    .line 51
    sget p1, Liaq;->c:I

    .line 52
    .line 53
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    :goto_1
    return-object p0
.end method

.method public final h(ZZ)Ljava/lang/String;
    .locals 1

    .line 1
    iget-object p0, p0, Liaq;->ac:Lhzh;

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-eqz p2, :cond_1

    .line 5
    .line 6
    if-eq v0, p1, :cond_0

    .line 7
    .line 8
    const/4 p1, 0x5

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p1, 0x6

    .line 11
    :goto_0
    invoke-virtual {p0, p1}, Lhzh;->y(I)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_2

    .line 16
    :cond_1
    if-eq v0, p1, :cond_2

    .line 17
    .line 18
    const/4 p1, 0x3

    .line 19
    goto :goto_1

    .line 20
    :cond_2
    const/4 p1, 0x4

    .line 21
    :goto_1
    invoke-virtual {p0, p1}, Lhzh;->y(I)Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    :goto_2
    if-nez p0, :cond_3

    .line 26
    .line 27
    const-string p0, ""

    .line 28
    .line 29
    :cond_3
    return-object p0
.end method

.method public final j()V
    .locals 1

    .line 1
    iget-object v0, p0, Liaq;->k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    invoke-virtual {v0}, Lgx;->getText()Landroid/text/Editable;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-interface {v0}, Landroid/text/Editable;->clear()V

    .line 12
    .line 13
    .line 14
    :cond_0
    invoke-static {}, Lgqi;->t()Lyxd;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    iput-object v0, p0, Liaq;->I:Lyxd;

    .line 19
    .line 20
    :cond_1
    return-void
.end method

.method public final k(Z)V
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Liaq;->K:Z

    .line 3
    .line 4
    new-instance v0, Lqey;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    const v2, 0x7fffffff

    .line 8
    .line 9
    .line 10
    const/16 v3, -0x274c

    .line 11
    .line 12
    invoke-direct {v0, v3, v1, v1, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 13
    .line 14
    .line 15
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    iget-object v1, p0, Liaq;->g:Lpnq;

    .line 20
    .line 21
    invoke-interface {v1, v0}, Lpnq;->O(Lojj;)V

    .line 22
    .line 23
    .line 24
    if-eqz p1, :cond_0

    .line 25
    .line 26
    iget-object p0, p0, Liaq;->af:Ljava/lang/Runnable;

    .line 27
    .line 28
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 29
    .line 30
    .line 31
    :cond_0
    return-void
.end method

.method public final l(Lrco;Lxaf;)V
    .locals 7

    .line 1
    sget-object v0, Liaq;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x325

    .line 10
    .line 11
    const-string v2, "JarvisPromptPanelController.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptPanelController"

    .line 14
    .line 15
    const-string v4, "fetchZeroStateSuggestions"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "Fetching zero state suggestions"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    iget-object v0, p0, Liaq;->ac:Lhzh;

    .line 29
    .line 30
    invoke-virtual {v0, p1, p2}, Lhzh;->x(Lrco;Lxaf;)Z

    .line 31
    .line 32
    .line 33
    move-result v1

    .line 34
    if-eqz v1, :cond_1

    .line 35
    .line 36
    iget-object v1, p0, Liaq;->D:Lian;

    .line 37
    .line 38
    sget-object v2, Lian;->a:Lian;

    .line 39
    .line 40
    if-ne v1, v2, :cond_1

    .line 41
    .line 42
    iget-object v1, p0, Liaq;->x:Lreh;

    .line 43
    .line 44
    if-eqz v1, :cond_1

    .line 45
    .line 46
    sget-object v1, Loum;->ae:Lomh;

    .line 47
    .line 48
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object v1

    .line 52
    check-cast v1, Ljava/lang/Boolean;

    .line 53
    .line 54
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 55
    .line 56
    .line 57
    move-result v1

    .line 58
    if-eqz v1, :cond_1

    .line 59
    .line 60
    iget-object v1, p0, Liaq;->x:Lreh;

    .line 61
    .line 62
    sget-object v2, Loum;->af:Lomh;

    .line 63
    .line 64
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v2

    .line 68
    check-cast v2, Ljava/lang/Boolean;

    .line 69
    .line 70
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 71
    .line 72
    .line 73
    move-result v2

    .line 74
    invoke-static {}, Liaq;->O()Z

    .line 75
    .line 76
    .line 77
    move-result v3

    .line 78
    const/4 v4, 0x3

    .line 79
    const/4 v5, 0x0

    .line 80
    if-eqz v3, :cond_0

    .line 81
    .line 82
    invoke-static {v5, v4}, Lj$/util/stream/IntStream$-CC;->range(II)Lj$/util/stream/IntStream;

    .line 83
    .line 84
    .line 85
    move-result-object v3

    .line 86
    new-instance v4, Liad;

    .line 87
    .line 88
    const/4 v6, 0x1

    .line 89
    invoke-direct {v4, v2, v6}, Liad;-><init>(ZI)V

    .line 90
    .line 91
    .line 92
    invoke-interface {v3, v4}, Lj$/util/stream/IntStream;->mapToObj(Ljava/util/function/IntFunction;)Lj$/util/stream/Stream;

    .line 93
    .line 94
    .line 95
    move-result-object v2

    .line 96
    sget-object v3, Lwwd;->a:Lj$/util/stream/Collector;

    .line 97
    .line 98
    invoke-interface {v2, v3}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object v2

    .line 102
    check-cast v2, Ljava/util/Collection;

    .line 103
    .line 104
    const-class v3, Libp;

    .line 105
    .line 106
    invoke-virtual {v1, v3, v2}, Lreh;->T(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 107
    .line 108
    .line 109
    goto :goto_0

    .line 110
    :cond_0
    invoke-static {v5, v4}, Lj$/util/stream/IntStream$-CC;->range(II)Lj$/util/stream/IntStream;

    .line 111
    .line 112
    .line 113
    move-result-object v3

    .line 114
    new-instance v4, Liad;

    .line 115
    .line 116
    invoke-direct {v4, v2, v5}, Liad;-><init>(ZI)V

    .line 117
    .line 118
    .line 119
    invoke-interface {v3, v4}, Lj$/util/stream/IntStream;->mapToObj(Ljava/util/function/IntFunction;)Lj$/util/stream/Stream;

    .line 120
    .line 121
    .line 122
    move-result-object v2

    .line 123
    sget-object v3, Lwwd;->a:Lj$/util/stream/Collector;

    .line 124
    .line 125
    invoke-interface {v2, v3}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 126
    .line 127
    .line 128
    move-result-object v2

    .line 129
    check-cast v2, Ljava/util/Collection;

    .line 130
    .line 131
    const-class v3, Lovg;

    .line 132
    .line 133
    invoke-virtual {v1, v3, v2}, Lreh;->T(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 134
    .line 135
    .line 136
    :goto_0
    sget-object v1, Lian;->c:Lian;

    .line 137
    .line 138
    const/4 v2, 0x0

    .line 139
    invoke-virtual {p0, v1, v5, v2}, Liaq;->D(Lian;ZLxtv;)V

    .line 140
    .line 141
    .line 142
    :cond_1
    invoke-virtual {v0, p1, p2}, Lhzh;->j(Lrco;Lxaf;)Lycb;

    .line 143
    .line 144
    .line 145
    move-result-object p1

    .line 146
    new-instance p2, Liae;

    .line 147
    .line 148
    invoke-direct {p2, p0}, Liae;-><init>(Liaq;)V

    .line 149
    .line 150
    .line 151
    invoke-virtual {p0, p1, p2}, Liaq;->q(Lycb;Ljava/util/function/Function;)V

    .line 152
    .line 153
    .line 154
    return-void
.end method

.method public final m(Ljava/lang/String;)V
    .locals 6

    .line 1
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    iget-object p1, p0, Liaq;->k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 8
    .line 9
    const-string v0, ""

    .line 10
    .line 11
    if-eqz p1, :cond_2

    .line 12
    .line 13
    invoke-virtual {p1}, Lgx;->getText()Landroid/text/Editable;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    if-eqz p1, :cond_0

    .line 18
    .line 19
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    if-eqz v1, :cond_0

    .line 24
    .line 25
    iget-object v1, p0, Liaq;->I:Lyxd;

    .line 26
    .line 27
    sget-object v2, Lyxd;->a:Lyxd;

    .line 28
    .line 29
    invoke-virtual {v1, v2}, Laaxe;->equals(Ljava/lang/Object;)Z

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    if-eqz v1, :cond_0

    .line 34
    .line 35
    invoke-virtual {p0}, Liaq;->J()V

    .line 36
    .line 37
    .line 38
    :cond_0
    if-eqz p1, :cond_1

    .line 39
    .line 40
    new-instance v0, Liam;

    .line 41
    .line 42
    invoke-interface {p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    iget-object v1, p0, Liaq;->I:Lyxd;

    .line 51
    .line 52
    invoke-direct {v0, p1, v1}, Liam;-><init>(Ljava/lang/String;Lyxd;)V

    .line 53
    .line 54
    .line 55
    goto :goto_1

    .line 56
    :cond_1
    new-instance p1, Liam;

    .line 57
    .line 58
    sget-object v1, Lyxd;->a:Lyxd;

    .line 59
    .line 60
    invoke-direct {p1, v0, v1}, Liam;-><init>(Ljava/lang/String;Lyxd;)V

    .line 61
    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_2
    new-instance p1, Liam;

    .line 65
    .line 66
    sget-object v1, Lyxd;->a:Lyxd;

    .line 67
    .line 68
    invoke-direct {p1, v0, v1}, Liam;-><init>(Ljava/lang/String;Lyxd;)V

    .line 69
    .line 70
    .line 71
    :goto_0
    move-object v3, p1

    .line 72
    goto :goto_2

    .line 73
    :cond_3
    new-instance v0, Liam;

    .line 74
    .line 75
    sget-object v1, Lyxd;->a:Lyxd;

    .line 76
    .line 77
    invoke-direct {v0, p1, v1}, Liam;-><init>(Ljava/lang/String;Lyxd;)V

    .line 78
    .line 79
    .line 80
    :goto_1
    move-object v3, v0

    .line 81
    :goto_2
    iget-object v2, v3, Liam;->a:Ljava/lang/String;

    .line 82
    .line 83
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 84
    .line 85
    .line 86
    move-result p1

    .line 87
    if-nez p1, :cond_9

    .line 88
    .line 89
    invoke-virtual {p0}, Liaq;->a()Liay;

    .line 90
    .line 91
    .line 92
    move-result-object p1

    .line 93
    if-nez p1, :cond_4

    .line 94
    .line 95
    sget-object p1, Lxru;->a:Lxru;

    .line 96
    .line 97
    goto :goto_3

    .line 98
    :cond_4
    iget-object p1, p1, Liay;->i:Lxru;

    .line 99
    .line 100
    :goto_3
    sget-object v0, Lxru;->b:Lxru;

    .line 101
    .line 102
    if-ne p1, v0, :cond_5

    .line 103
    .line 104
    sget-object p1, Liaq;->a:Lxhg;

    .line 105
    .line 106
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 107
    .line 108
    .line 109
    move-result-object p1

    .line 110
    check-cast p1, Lxhd;

    .line 111
    .line 112
    const/16 v0, 0x6bb

    .line 113
    .line 114
    const-string v1, "JarvisPromptPanelController.java"

    .line 115
    .line 116
    const-string v4, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptPanelController"

    .line 117
    .line 118
    const-string v5, "getGenAiResponseWithUserCommand"

    .line 119
    .line 120
    invoke-interface {p1, v4, v5, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 121
    .line 122
    .line 123
    move-result-object p1

    .line 124
    check-cast p1, Lxhd;

    .line 125
    .line 126
    const-string v0, "CUJ transition: Smart Reply --> Open Prompt"

    .line 127
    .line 128
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 129
    .line 130
    .line 131
    iget-object p1, p0, Liaq;->ac:Lhzh;

    .line 132
    .line 133
    sget-object v0, Lxrt;->b:Lxrt;

    .line 134
    .line 135
    iput-object v0, p1, Lhzh;->o:Lxrt;

    .line 136
    .line 137
    :cond_5
    const/4 p1, 0x0

    .line 138
    invoke-virtual {p0, p1}, Liaq;->r(Z)V

    .line 139
    .line 140
    .line 141
    iget-object v0, p0, Liaq;->k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 142
    .line 143
    if-eqz v0, :cond_6

    .line 144
    .line 145
    const/4 v1, 0x2

    .line 146
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->setMaxLines(I)V

    .line 147
    .line 148
    .line 149
    :cond_6
    iget-boolean v0, p0, Liaq;->P:Z

    .line 150
    .line 151
    if-nez v0, :cond_7

    .line 152
    .line 153
    iget-object v0, p0, Liaq;->h:Landroid/content/Context;

    .line 154
    .line 155
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 156
    .line 157
    .line 158
    move-result-object v0

    .line 159
    const v1, 0x7f140a97

    .line 160
    .line 161
    .line 162
    invoke-virtual {v0, v1, p1}, Lcgm;->x(IZ)Z

    .line 163
    .line 164
    .line 165
    move-result p1

    .line 166
    if-eqz p1, :cond_8

    .line 167
    .line 168
    :cond_7
    iget-object p1, p0, Liaq;->g:Lpnq;

    .line 169
    .line 170
    new-instance v0, Lqey;

    .line 171
    .line 172
    const/16 v1, -0x2752

    .line 173
    .line 174
    const v4, 0x7fffffff

    .line 175
    .line 176
    .line 177
    const/4 v5, 0x0

    .line 178
    invoke-direct {v0, v1, v5, v5, v4}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 179
    .line 180
    .line 181
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 182
    .line 183
    .line 184
    move-result-object v0

    .line 185
    invoke-interface {p1, v0}, Lpnq;->O(Lojj;)V

    .line 186
    .line 187
    .line 188
    :cond_8
    invoke-virtual {p0, v2}, Liaq;->c(Ljava/lang/String;)Lycb;

    .line 189
    .line 190
    .line 191
    move-result-object p1

    .line 192
    new-instance v0, Lgnr;

    .line 193
    .line 194
    const/4 v4, 0x4

    .line 195
    const/4 v5, 0x0

    .line 196
    move-object v1, p0

    .line 197
    invoke-direct/range {v0 .. v5}, Lgnr;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 198
    .line 199
    .line 200
    invoke-virtual {v1, p1, v0}, Liaq;->u(Lycb;Ljava/util/function/Consumer;)V

    .line 201
    .line 202
    .line 203
    :cond_9
    return-void
.end method

.method public final n(Ljava/lang/String;)V
    .locals 5

    .line 1
    sget-object v0, Loux;->a:Loux;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Loux;

    .line 13
    .line 14
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    iget v2, v1, Loux;->b:I

    .line 18
    .line 19
    or-int/lit8 v2, v2, 0x1

    .line 20
    .line 21
    iput v2, v1, Loux;->b:I

    .line 22
    .line 23
    iput-object p1, v1, Loux;->c:Ljava/lang/String;

    .line 24
    .line 25
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    check-cast p1, Loux;

    .line 30
    .line 31
    sget-object v0, Lhzh;->a:Lxhg;

    .line 32
    .line 33
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    check-cast v0, Lxhd;

    .line 38
    .line 39
    const/16 v1, 0x338

    .line 40
    .line 41
    const-string v2, "JarvisPromptHandlerImpl.java"

    .line 42
    .line 43
    const-string v3, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptHandlerImpl"

    .line 44
    .line 45
    const-string v4, "getExternalDraftSuggestion"

    .line 46
    .line 47
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    check-cast v0, Lxhd;

    .line 52
    .line 53
    const-string v1, "Get external draft suggested instructions"

    .line 54
    .line 55
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    iget-object v0, p0, Liaq;->ac:Lhzh;

    .line 59
    .line 60
    invoke-virtual {v0}, Lhzh;->b()Lovb;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    if-nez v0, :cond_0

    .line 65
    .line 66
    sget-object p1, Lxed;->a:Lwyx;

    .line 67
    .line 68
    invoke-static {p1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 69
    .line 70
    .line 71
    move-result-object p1

    .line 72
    goto :goto_0

    .line 73
    :cond_0
    sget-object v1, Lich;->c:Ljava/lang/String;

    .line 74
    .line 75
    iget-object p1, p1, Loux;->c:Ljava/lang/String;

    .line 76
    .line 77
    const-string v2, "{DRAFT}"

    .line 78
    .line 79
    invoke-virtual {v1, v2, p1}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    invoke-static {p1}, Lurl;->e(Ljava/lang/String;)Lurl;

    .line 84
    .line 85
    .line 86
    move-result-object p1

    .line 87
    invoke-static {p1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 88
    .line 89
    .line 90
    move-result-object p1

    .line 91
    check-cast v0, Lich;

    .line 92
    .line 93
    iget-object v1, v0, Lich;->d:Landroid/content/Context;

    .line 94
    .line 95
    iget-object v0, v0, Lich;->f:Lotf;

    .line 96
    .line 97
    const/4 v2, 0x0

    .line 98
    invoke-interface {v0, v1, p1, v2, v2}, Lotf;->c(Landroid/content/Context;Lwyx;Landroid/view/inputmethod/EditorInfo;Lotd;)Lycb;

    .line 99
    .line 100
    .line 101
    move-result-object p1

    .line 102
    invoke-static {p1}, Lorm;->i(Lycb;)Lorm;

    .line 103
    .line 104
    .line 105
    move-result-object p1

    .line 106
    new-instance v0, Lhyt;

    .line 107
    .line 108
    const/4 v1, 0x6

    .line 109
    invoke-direct {v0, v1}, Lhyt;-><init>(I)V

    .line 110
    .line 111
    .line 112
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 113
    .line 114
    .line 115
    move-result-object v1

    .line 116
    iget-object v1, v1, Lnqa;->c:Lycf;

    .line 117
    .line 118
    invoke-virtual {p1, v0, v1}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 119
    .line 120
    .line 121
    move-result-object p1

    .line 122
    :goto_0
    new-instance v0, Liab;

    .line 123
    .line 124
    const/4 v1, 0x4

    .line 125
    invoke-direct {v0, v1}, Liab;-><init>(I)V

    .line 126
    .line 127
    .line 128
    invoke-virtual {p0, p1, v0}, Liaq;->q(Lycb;Ljava/util/function/Function;)V

    .line 129
    .line 130
    .line 131
    return-void
.end method

.method public final o(Lrco;)V
    .locals 13

    .line 1
    iget-boolean v0, p0, Liaq;->L:Z

    .line 2
    .line 3
    if-nez v0, :cond_4

    .line 4
    .line 5
    iget-object v0, p0, Liaq;->ac:Lhzh;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object v1, v0, Lhzh;->o:Lxrt;

    .line 10
    .line 11
    sget-object v2, Lxrt;->b:Lxrt;

    .line 12
    .line 13
    if-eq v1, v2, :cond_4

    .line 14
    .line 15
    :cond_0
    iget-object v1, p0, Liaq;->Q:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 16
    .line 17
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    if-nez v1, :cond_4

    .line 22
    .line 23
    new-instance v1, Lxad;

    .line 24
    .line 25
    invoke-direct {v1}, Lxad;-><init>()V

    .line 26
    .line 27
    .line 28
    iget-object v2, p0, Liaq;->ag:Lrfj;

    .line 29
    .line 30
    invoke-virtual {v2}, Lrfj;->m()Z

    .line 31
    .line 32
    .line 33
    move-result v2

    .line 34
    if-eqz v2, :cond_1

    .line 35
    .line 36
    sget-object v2, Lova;->b:Lova;

    .line 37
    .line 38
    invoke-virtual {v1, v2}, Lxad;->h(Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    :cond_1
    invoke-virtual {v1}, Lxad;->g()Lxaf;

    .line 42
    .line 43
    .line 44
    move-result-object v5

    .line 45
    iget-object v1, p0, Liaq;->V:Lycb;

    .line 46
    .line 47
    invoke-static {v1}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 48
    .line 49
    .line 50
    const/4 v1, 0x0

    .line 51
    iput-object v1, p0, Liaq;->V:Lycb;

    .line 52
    .line 53
    iget-object v1, p0, Liaq;->ah:Lrfj;

    .line 54
    .line 55
    invoke-virtual {v1}, Lrfj;->m()Z

    .line 56
    .line 57
    .line 58
    move-result v1

    .line 59
    if-eqz v1, :cond_2

    .line 60
    .line 61
    iget-object v0, p0, Liaq;->h:Landroid/content/Context;

    .line 62
    .line 63
    invoke-static {v0, p1}, Lhqm;->b(Landroid/content/Context;Lrco;)Lycb;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    new-instance v1, Lepo;

    .line 68
    .line 69
    const/16 v2, 0x10

    .line 70
    .line 71
    invoke-direct {v1, p0, v5, v2}, Lepo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 72
    .line 73
    .line 74
    sget-object v2, Lnqi;->a:Lnqi;

    .line 75
    .line 76
    invoke-static {v0, v1, v2}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    goto :goto_0

    .line 81
    :cond_2
    invoke-virtual {v0, p1, v5}, Lhzh;->f(Lrco;Lxaf;)Lycb;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    :goto_0
    move-object v4, v0

    .line 86
    invoke-interface {v4}, Lycb;->isDone()Z

    .line 87
    .line 88
    .line 89
    move-result v0

    .line 90
    const-string v11, "JarvisPromptPanelController.java"

    .line 91
    .line 92
    if-eqz v0, :cond_3

    .line 93
    .line 94
    :try_start_0
    invoke-static {v4}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    check-cast v0, Lrco;
    :try_end_0
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_0

    .line 99
    .line 100
    move-object p1, v0

    .line 101
    goto :goto_2

    .line 102
    :catch_0
    move-exception v0

    .line 103
    goto :goto_1

    .line 104
    :catch_1
    move-exception v0

    .line 105
    :goto_1
    move-object v12, v0

    .line 106
    sget-object v0, Liaq;->a:Lxhg;

    .line 107
    .line 108
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 109
    .line 110
    .line 111
    move-result-object v6

    .line 112
    const-string v9, "maybeFetchZeroStateSuggestions"

    .line 113
    .line 114
    const/16 v10, 0x2f8

    .line 115
    .line 116
    const-string v7, "Failed to resolve zero state context"

    .line 117
    .line 118
    const-string v8, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptPanelController"

    .line 119
    .line 120
    invoke-static/range {v6 .. v12}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 121
    .line 122
    .line 123
    :goto_2
    invoke-virtual {p0, p1, v5}, Liaq;->l(Lrco;Lxaf;)V

    .line 124
    .line 125
    .line 126
    goto :goto_3

    .line 127
    :cond_3
    sget-object v0, Liaq;->a:Lxhg;

    .line 128
    .line 129
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 130
    .line 131
    .line 132
    move-result-object v0

    .line 133
    check-cast v0, Lxhd;

    .line 134
    .line 135
    const-string v1, "maybeFetchZeroStateSuggestions"

    .line 136
    .line 137
    const/16 v2, 0x2fe

    .line 138
    .line 139
    const-string v3, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptPanelController"

    .line 140
    .line 141
    invoke-interface {v0, v3, v1, v2, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 142
    .line 143
    .line 144
    move-result-object v0

    .line 145
    check-cast v0, Lxhd;

    .line 146
    .line 147
    const-string v1, "Waiting for zero state context (screenshot) before fetching suggestions"

    .line 148
    .line 149
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 150
    .line 151
    .line 152
    iput-object v4, p0, Liaq;->V:Lycb;

    .line 153
    .line 154
    new-instance v1, Lezi;

    .line 155
    .line 156
    const/4 v6, 0x4

    .line 157
    move-object v2, p0

    .line 158
    move-object v3, p1

    .line 159
    invoke-direct/range {v1 .. v6}, Lezi;-><init>(Liaq;Lrco;Lycb;Lxaf;I)V

    .line 160
    .line 161
    .line 162
    sget-object p0, Lnqi;->a:Lnqi;

    .line 163
    .line 164
    invoke-static {v4, v1, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 165
    .line 166
    .line 167
    :cond_4
    :goto_3
    return-void
.end method

.method public final onClosing()V
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    sget-object v1, Liaq;->a:Lxhg;

    .line 4
    .line 5
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    check-cast v2, Lxhd;

    .line 10
    .line 11
    const-string v3, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptPanelController"

    .line 12
    .line 13
    const-string v4, "onDeactivate"

    .line 14
    .line 15
    const/16 v5, 0x9b8

    .line 16
    .line 17
    const-string v6, "JarvisPromptPanelController.java"

    .line 18
    .line 19
    invoke-interface {v2, v3, v4, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    check-cast v2, Lxhd;

    .line 24
    .line 25
    invoke-interface {v2, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    iget-object v2, v0, Liaq;->X:Lycb;

    .line 29
    .line 30
    invoke-static {v2}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 31
    .line 32
    .line 33
    const/4 v2, 0x0

    .line 34
    iput-object v2, v0, Liaq;->X:Lycb;

    .line 35
    .line 36
    iget-object v4, v0, Liaq;->W:Lycb;

    .line 37
    .line 38
    invoke-static {v4}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 39
    .line 40
    .line 41
    iput-object v2, v0, Liaq;->W:Lycb;

    .line 42
    .line 43
    iget-object v4, v0, Liaq;->V:Lycb;

    .line 44
    .line 45
    invoke-static {v4}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 46
    .line 47
    .line 48
    iput-object v2, v0, Liaq;->V:Lycb;

    .line 49
    .line 50
    const/4 v4, 0x0

    .line 51
    iput-boolean v4, v0, Liaq;->E:Z

    .line 52
    .line 53
    iput-object v2, v0, Liaq;->F:Louk;

    .line 54
    .line 55
    sget-object v5, Lxed;->a:Lwyx;

    .line 56
    .line 57
    iput-object v5, v0, Liaq;->G:Lwyx;

    .line 58
    .line 59
    iput-object v2, v0, Liaq;->H:Ljava/lang/Integer;

    .line 60
    .line 61
    iput-boolean v4, v0, Liaq;->L:Z

    .line 62
    .line 63
    new-instance v5, Liab;

    .line 64
    .line 65
    const/4 v7, 0x2

    .line 66
    invoke-direct {v5, v7}, Liab;-><init>(I)V

    .line 67
    .line 68
    .line 69
    invoke-static {v5}, Lipw;->c(Ljava/util/function/Function;)V

    .line 70
    .line 71
    .line 72
    iget-object v5, v0, Liaq;->ab:Lrjg;

    .line 73
    .line 74
    invoke-virtual {v5}, Lrjg;->h()V

    .line 75
    .line 76
    .line 77
    iget-object v5, v0, Liaq;->ac:Lhzh;

    .line 78
    .line 79
    const-string v8, ""

    .line 80
    .line 81
    if-eqz v5, :cond_0

    .line 82
    .line 83
    invoke-virtual {v5}, Lhzh;->l()Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object v10

    .line 87
    const-string v11, "maybeSaveJarvisPromptSessionState"

    .line 88
    .line 89
    if-nez v10, :cond_1

    .line 90
    .line 91
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 92
    .line 93
    .line 94
    move-result-object v1

    .line 95
    check-cast v1, Lxhd;

    .line 96
    .line 97
    const/16 v5, 0xa39

    .line 98
    .line 99
    invoke-interface {v1, v3, v11, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 100
    .line 101
    .line 102
    move-result-object v1

    .line 103
    check-cast v1, Lxhd;

    .line 104
    .line 105
    const-string v3, "Cannot save Jarvis Prompt session state: Session ID is null"

    .line 106
    .line 107
    invoke-interface {v1, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 108
    .line 109
    .line 110
    :cond_0
    const/16 v17, 0x1

    .line 111
    .line 112
    goto/16 :goto_9

    .line 113
    .line 114
    :cond_1
    sget-object v12, Louo;->a:Louo;

    .line 115
    .line 116
    invoke-virtual {v12}, Laaxe;->n()Laawz;

    .line 117
    .line 118
    .line 119
    move-result-object v13

    .line 120
    iget-object v14, v0, Liaq;->w:Libd;

    .line 121
    .line 122
    if-eqz v14, :cond_2

    .line 123
    .line 124
    invoke-virtual {v14}, Libd;->z()Libc;

    .line 125
    .line 126
    .line 127
    move-result-object v14

    .line 128
    if-eqz v14, :cond_2

    .line 129
    .line 130
    iget-object v14, v14, Libc;->s:Lcom/google/android/libraries/inputmethod/widgets/text/TransformationTextView;

    .line 131
    .line 132
    invoke-virtual {v14}, Lcom/google/android/libraries/inputmethod/widgets/text/TransformationTextView;->getText()Ljava/lang/CharSequence;

    .line 133
    .line 134
    .line 135
    move-result-object v15

    .line 136
    if-nez v15, :cond_3

    .line 137
    .line 138
    :cond_2
    move-object v14, v8

    .line 139
    goto :goto_0

    .line 140
    :cond_3
    invoke-virtual {v14}, Lcom/google/android/libraries/inputmethod/widgets/text/TransformationTextView;->getText()Ljava/lang/CharSequence;

    .line 141
    .line 142
    .line 143
    move-result-object v14

    .line 144
    invoke-interface {v14}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 145
    .line 146
    .line 147
    move-result-object v14

    .line 148
    :goto_0
    iget-object v15, v0, Liaq;->k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 149
    .line 150
    if-eqz v15, :cond_4

    .line 151
    .line 152
    invoke-virtual {v15}, Lgx;->getText()Landroid/text/Editable;

    .line 153
    .line 154
    .line 155
    move-result-object v15

    .line 156
    if-eqz v15, :cond_4

    .line 157
    .line 158
    invoke-virtual {v15}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 159
    .line 160
    .line 161
    move-result-object v15

    .line 162
    move/from16 v16, v7

    .line 163
    .line 164
    goto :goto_1

    .line 165
    :cond_4
    move/from16 v16, v7

    .line 166
    .line 167
    move-object v15, v8

    .line 168
    :goto_1
    invoke-virtual {v0}, Liaq;->f()Ljava/lang/String;

    .line 169
    .line 170
    .line 171
    move-result-object v7

    .line 172
    const/16 v17, 0x1

    .line 173
    .line 174
    iget-object v9, v0, Liaq;->D:Lian;

    .line 175
    .line 176
    sget-object v2, Lian;->a:Lian;

    .line 177
    .line 178
    if-eq v9, v2, :cond_5

    .line 179
    .line 180
    invoke-static {v9}, Liaq;->N(Lian;)Z

    .line 181
    .line 182
    .line 183
    move-result v2

    .line 184
    if-eqz v2, :cond_6

    .line 185
    .line 186
    :cond_5
    invoke-virtual {v15}, Ljava/lang/String;->isEmpty()Z

    .line 187
    .line 188
    .line 189
    move-result v2

    .line 190
    if-nez v2, :cond_6

    .line 191
    .line 192
    move/from16 v2, v17

    .line 193
    .line 194
    goto :goto_2

    .line 195
    :cond_6
    move v2, v4

    .line 196
    :goto_2
    invoke-virtual {v14}, Ljava/lang/String;->isEmpty()Z

    .line 197
    .line 198
    .line 199
    move-result v9

    .line 200
    if-eqz v9, :cond_7

    .line 201
    .line 202
    invoke-virtual {v7}, Ljava/lang/String;->isEmpty()Z

    .line 203
    .line 204
    .line 205
    move-result v9

    .line 206
    if-eqz v9, :cond_7

    .line 207
    .line 208
    invoke-virtual {v15}, Ljava/lang/String;->isEmpty()Z

    .line 209
    .line 210
    .line 211
    move-result v9

    .line 212
    if-eqz v9, :cond_7

    .line 213
    .line 214
    move v9, v4

    .line 215
    goto :goto_3

    .line 216
    :cond_7
    move/from16 v9, v17

    .line 217
    .line 218
    :goto_3
    iget-boolean v4, v0, Liaq;->K:Z

    .line 219
    .line 220
    move-object/from16 v18, v1

    .line 221
    .line 222
    if-nez v4, :cond_d

    .line 223
    .line 224
    if-eqz v9, :cond_d

    .line 225
    .line 226
    invoke-virtual {v13}, Laawz;->O()V

    .line 227
    .line 228
    .line 229
    iget-object v4, v13, Laawz;->b:Laaxe;

    .line 230
    .line 231
    check-cast v4, Louo;

    .line 232
    .line 233
    invoke-static {v15}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 234
    .line 235
    .line 236
    const/16 v19, 0x4

    .line 237
    .line 238
    iget v1, v4, Louo;->b:I

    .line 239
    .line 240
    or-int/lit8 v1, v1, 0x2

    .line 241
    .line 242
    iput v1, v4, Louo;->b:I

    .line 243
    .line 244
    iput-object v15, v4, Louo;->d:Ljava/lang/String;

    .line 245
    .line 246
    invoke-virtual {v13}, Laawz;->O()V

    .line 247
    .line 248
    .line 249
    iget-object v1, v13, Laawz;->b:Laaxe;

    .line 250
    .line 251
    check-cast v1, Louo;

    .line 252
    .line 253
    invoke-static {v14}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 254
    .line 255
    .line 256
    iget v4, v1, Louo;->b:I

    .line 257
    .line 258
    or-int/lit8 v4, v4, 0x20

    .line 259
    .line 260
    iput v4, v1, Louo;->b:I

    .line 261
    .line 262
    iput-object v14, v1, Louo;->g:Ljava/lang/String;

    .line 263
    .line 264
    invoke-virtual {v13}, Laawz;->O()V

    .line 265
    .line 266
    .line 267
    iget-object v1, v13, Laawz;->b:Laaxe;

    .line 268
    .line 269
    check-cast v1, Louo;

    .line 270
    .line 271
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 272
    .line 273
    .line 274
    iget v4, v1, Louo;->b:I

    .line 275
    .line 276
    or-int/lit8 v4, v4, 0x4

    .line 277
    .line 278
    iput v4, v1, Louo;->b:I

    .line 279
    .line 280
    iput-object v7, v1, Louo;->e:Ljava/lang/String;

    .line 281
    .line 282
    invoke-virtual {v0}, Liaq;->a()Liay;

    .line 283
    .line 284
    .line 285
    move-result-object v1

    .line 286
    if-eqz v1, :cond_8

    .line 287
    .line 288
    iget-boolean v4, v1, Liay;->h:Z

    .line 289
    .line 290
    if-eqz v4, :cond_8

    .line 291
    .line 292
    move/from16 v4, v17

    .line 293
    .line 294
    goto :goto_4

    .line 295
    :cond_8
    const/4 v4, 0x0

    .line 296
    :goto_4
    invoke-virtual {v13}, Laawz;->O()V

    .line 297
    .line 298
    .line 299
    iget-object v7, v13, Laawz;->b:Laaxe;

    .line 300
    .line 301
    check-cast v7, Louo;

    .line 302
    .line 303
    iget v15, v7, Louo;->b:I

    .line 304
    .line 305
    or-int/lit16 v15, v15, 0x80

    .line 306
    .line 307
    iput v15, v7, Louo;->b:I

    .line 308
    .line 309
    iput-boolean v4, v7, Louo;->i:Z

    .line 310
    .line 311
    iget-object v4, v0, Liaq;->h:Landroid/content/Context;

    .line 312
    .line 313
    const v7, 0x7f14056a

    .line 314
    .line 315
    .line 316
    invoke-virtual {v4, v7}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 317
    .line 318
    .line 319
    move-result-object v4

    .line 320
    invoke-virtual {v14, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 321
    .line 322
    .line 323
    move-result v4

    .line 324
    invoke-virtual {v13}, Laawz;->O()V

    .line 325
    .line 326
    .line 327
    iget-object v7, v13, Laawz;->b:Laaxe;

    .line 328
    .line 329
    check-cast v7, Louo;

    .line 330
    .line 331
    iget v14, v7, Louo;->b:I

    .line 332
    .line 333
    or-int/lit16 v14, v14, 0x200

    .line 334
    .line 335
    iput v14, v7, Louo;->b:I

    .line 336
    .line 337
    iput-boolean v4, v7, Louo;->k:Z

    .line 338
    .line 339
    if-nez v1, :cond_9

    .line 340
    .line 341
    if-eqz v2, :cond_a

    .line 342
    .line 343
    :cond_9
    invoke-virtual {v13}, Laawz;->O()V

    .line 344
    .line 345
    .line 346
    iget-object v4, v13, Laawz;->b:Laaxe;

    .line 347
    .line 348
    check-cast v4, Louo;

    .line 349
    .line 350
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 351
    .line 352
    .line 353
    iget v7, v4, Louo;->b:I

    .line 354
    .line 355
    or-int/lit8 v7, v7, 0x1

    .line 356
    .line 357
    iput v7, v4, Louo;->b:I

    .line 358
    .line 359
    iput-object v10, v4, Louo;->c:Ljava/lang/String;

    .line 360
    .line 361
    :cond_a
    iget-object v4, v0, Liaq;->D:Lian;

    .line 362
    .line 363
    sget-object v7, Lian;->b:Lian;

    .line 364
    .line 365
    if-ne v4, v7, :cond_b

    .line 366
    .line 367
    sget-object v1, Lxtv;->f:Lxtv;

    .line 368
    .line 369
    invoke-virtual {v13}, Laawz;->O()V

    .line 370
    .line 371
    .line 372
    iget-object v4, v13, Laawz;->b:Laaxe;

    .line 373
    .line 374
    check-cast v4, Louo;

    .line 375
    .line 376
    iget v1, v1, Lxtv;->Q:I

    .line 377
    .line 378
    iput v1, v4, Louo;->h:I

    .line 379
    .line 380
    iget v1, v4, Louo;->b:I

    .line 381
    .line 382
    or-int/lit8 v1, v1, 0x40

    .line 383
    .line 384
    iput v1, v4, Louo;->b:I

    .line 385
    .line 386
    goto :goto_6

    .line 387
    :cond_b
    if-eqz v1, :cond_c

    .line 388
    .line 389
    iget-object v1, v1, Liay;->g:Lxtv;

    .line 390
    .line 391
    goto :goto_5

    .line 392
    :cond_c
    sget-object v1, Lxtv;->e:Lxtv;

    .line 393
    .line 394
    :goto_5
    invoke-virtual {v13}, Laawz;->O()V

    .line 395
    .line 396
    .line 397
    iget-object v4, v13, Laawz;->b:Laaxe;

    .line 398
    .line 399
    check-cast v4, Louo;

    .line 400
    .line 401
    iget v1, v1, Lxtv;->Q:I

    .line 402
    .line 403
    iput v1, v4, Louo;->h:I

    .line 404
    .line 405
    iget v1, v4, Louo;->b:I

    .line 406
    .line 407
    or-int/lit8 v1, v1, 0x40

    .line 408
    .line 409
    iput v1, v4, Louo;->b:I

    .line 410
    .line 411
    :goto_6
    invoke-static {}, Lhqa;->a()Ljava/lang/String;

    .line 412
    .line 413
    .line 414
    move-result-object v1

    .line 415
    invoke-virtual {v13}, Laawz;->O()V

    .line 416
    .line 417
    .line 418
    iget-object v4, v13, Laawz;->b:Laaxe;

    .line 419
    .line 420
    check-cast v4, Louo;

    .line 421
    .line 422
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 423
    .line 424
    .line 425
    iget v7, v4, Louo;->b:I

    .line 426
    .line 427
    or-int/lit16 v7, v7, 0x100

    .line 428
    .line 429
    iput v7, v4, Louo;->b:I

    .line 430
    .line 431
    iput-object v1, v4, Louo;->j:Ljava/lang/String;

    .line 432
    .line 433
    goto :goto_7

    .line 434
    :cond_d
    const/16 v19, 0x4

    .line 435
    .line 436
    :goto_7
    if-eqz v9, :cond_10

    .line 437
    .line 438
    iget-object v1, v13, Laawz;->b:Laaxe;

    .line 439
    .line 440
    check-cast v1, Louo;

    .line 441
    .line 442
    iget v1, v1, Louo;->h:I

    .line 443
    .line 444
    invoke-static {v1}, Lxtv;->b(I)Lxtv;

    .line 445
    .line 446
    .line 447
    move-result-object v1

    .line 448
    if-nez v1, :cond_e

    .line 449
    .line 450
    sget-object v1, Lxtv;->a:Lxtv;

    .line 451
    .line 452
    :cond_e
    sget-object v4, Lxtv;->b:Lxtv;

    .line 453
    .line 454
    if-eq v1, v4, :cond_10

    .line 455
    .line 456
    if-nez v2, :cond_10

    .line 457
    .line 458
    iget-boolean v1, v0, Liaq;->K:Z

    .line 459
    .line 460
    if-nez v1, :cond_10

    .line 461
    .line 462
    invoke-virtual/range {v18 .. v18}, Lxgw;->b()Lxhu;

    .line 463
    .line 464
    .line 465
    move-result-object v1

    .line 466
    check-cast v1, Lxhd;

    .line 467
    .line 468
    const/16 v2, 0xa65

    .line 469
    .line 470
    invoke-interface {v1, v3, v11, v2, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 471
    .line 472
    .line 473
    move-result-object v1

    .line 474
    check-cast v1, Lxhd;

    .line 475
    .line 476
    iget-object v2, v13, Laawz;->b:Laaxe;

    .line 477
    .line 478
    check-cast v2, Louo;

    .line 479
    .line 480
    iget v2, v2, Louo;->h:I

    .line 481
    .line 482
    invoke-static {v2}, Lxtv;->b(I)Lxtv;

    .line 483
    .line 484
    .line 485
    move-result-object v2

    .line 486
    if-nez v2, :cond_f

    .line 487
    .line 488
    sget-object v2, Lxtv;->a:Lxtv;

    .line 489
    .line 490
    :cond_f
    iget-boolean v3, v0, Liaq;->K:Z

    .line 491
    .line 492
    const-string v4, "Not saving Jarvis Prompt session state: %s, %b"

    .line 493
    .line 494
    invoke-interface {v1, v4, v2, v3}, Lxhd;->J(Ljava/lang/String;Ljava/lang/Object;Z)V

    .line 495
    .line 496
    .line 497
    goto/16 :goto_9

    .line 498
    .line 499
    :cond_10
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 500
    .line 501
    .line 502
    move-result-object v1

    .line 503
    check-cast v1, Louo;

    .line 504
    .line 505
    iget-boolean v2, v0, Liaq;->K:Z

    .line 506
    .line 507
    if-nez v2, :cond_11

    .line 508
    .line 509
    invoke-virtual {v1, v12}, Laaxe;->equals(Ljava/lang/Object;)Z

    .line 510
    .line 511
    .line 512
    move-result v2

    .line 513
    if-nez v2, :cond_11

    .line 514
    .line 515
    move/from16 v2, v17

    .line 516
    .line 517
    goto :goto_8

    .line 518
    :cond_11
    const/4 v2, 0x0

    .line 519
    :goto_8
    sget-object v3, Lhzh;->a:Lxhg;

    .line 520
    .line 521
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 522
    .line 523
    .line 524
    move-result-object v3

    .line 525
    check-cast v3, Lxhd;

    .line 526
    .line 527
    const/16 v4, 0x2a7

    .line 528
    .line 529
    const-string v6, "JarvisPromptHandlerImpl.java"

    .line 530
    .line 531
    const-string v7, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptHandlerImpl"

    .line 532
    .line 533
    const-string v9, "saveSessionState"

    .line 534
    .line 535
    invoke-interface {v3, v7, v9, v4, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 536
    .line 537
    .line 538
    move-result-object v3

    .line 539
    check-cast v3, Lxhd;

    .line 540
    .line 541
    const-string v4, "Saving Jarvis Prompt session state"

    .line 542
    .line 543
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 544
    .line 545
    .line 546
    iget v3, v5, Lhzh;->n:I

    .line 547
    .line 548
    invoke-virtual {v1, v12}, Laaxe;->equals(Ljava/lang/Object;)Z

    .line 549
    .line 550
    .line 551
    move-result v4

    .line 552
    if-nez v4, :cond_12

    .line 553
    .line 554
    if-ltz v3, :cond_12

    .line 555
    .line 556
    invoke-virtual {v1}, Laaxe;->q()Laawz;

    .line 557
    .line 558
    .line 559
    move-result-object v1

    .line 560
    invoke-virtual {v1}, Laawz;->O()V

    .line 561
    .line 562
    .line 563
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 564
    .line 565
    check-cast v4, Louo;

    .line 566
    .line 567
    iget v6, v4, Louo;->b:I

    .line 568
    .line 569
    or-int/lit16 v6, v6, 0x400

    .line 570
    .line 571
    iput v6, v4, Louo;->b:I

    .line 572
    .line 573
    iput v3, v4, Louo;->l:I

    .line 574
    .line 575
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 576
    .line 577
    .line 578
    move-result-object v1

    .line 579
    check-cast v1, Louo;

    .line 580
    .line 581
    :cond_12
    iget-object v3, v5, Lhzh;->q:Libk;

    .line 582
    .line 583
    invoke-virtual {v1, v12}, Laaxe;->equals(Ljava/lang/Object;)Z

    .line 584
    .line 585
    .line 586
    move-result v4

    .line 587
    if-nez v4, :cond_13

    .line 588
    .line 589
    invoke-virtual {v1}, Laaxe;->q()Laawz;

    .line 590
    .line 591
    .line 592
    move-result-object v1

    .line 593
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 594
    .line 595
    .line 596
    move-result-object v4

    .line 597
    invoke-static {v4}, Laatr;->g(Lj$/time/Instant;)Laazg;

    .line 598
    .line 599
    .line 600
    move-result-object v4

    .line 601
    invoke-virtual {v1}, Laawz;->O()V

    .line 602
    .line 603
    .line 604
    iget-object v5, v1, Laawz;->b:Laaxe;

    .line 605
    .line 606
    check-cast v5, Louo;

    .line 607
    .line 608
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 609
    .line 610
    .line 611
    iput-object v4, v5, Louo;->f:Laazg;

    .line 612
    .line 613
    iget v4, v5, Louo;->b:I

    .line 614
    .line 615
    or-int/lit8 v4, v4, 0x10

    .line 616
    .line 617
    iput v4, v5, Louo;->b:I

    .line 618
    .line 619
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 620
    .line 621
    .line 622
    move-result-object v1

    .line 623
    check-cast v1, Louo;

    .line 624
    .line 625
    :cond_13
    iget-object v4, v3, Libk;->c:Lluk;

    .line 626
    .line 627
    new-instance v5, Lfld;

    .line 628
    .line 629
    move/from16 v6, v19

    .line 630
    .line 631
    invoke-direct {v5, v1, v6}, Lfld;-><init>(Ljava/lang/Object;I)V

    .line 632
    .line 633
    .line 634
    invoke-virtual {v4, v5}, Lluk;->i(Lbms;)Lycb;

    .line 635
    .line 636
    .line 637
    move-result-object v1

    .line 638
    new-instance v4, Lhyt;

    .line 639
    .line 640
    const/4 v5, 0x5

    .line 641
    invoke-direct {v4, v5}, Lhyt;-><init>(I)V

    .line 642
    .line 643
    .line 644
    iget-object v3, v3, Libk;->b:Ljava/util/concurrent/Executor;

    .line 645
    .line 646
    invoke-static {v1, v4, v3}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 647
    .line 648
    .line 649
    move-result-object v1

    .line 650
    new-instance v3, Lial;

    .line 651
    .line 652
    invoke-direct {v3, v0, v2}, Lial;-><init>(Liaq;Z)V

    .line 653
    .line 654
    .line 655
    sget-object v2, Lnqi;->a:Lnqi;

    .line 656
    .line 657
    invoke-static {v1, v3, v2}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 658
    .line 659
    .line 660
    :goto_9
    sget-object v1, Lian;->a:Lian;

    .line 661
    .line 662
    const/4 v2, 0x0

    .line 663
    const/4 v3, 0x0

    .line 664
    invoke-virtual {v0, v1, v3, v2}, Liaq;->D(Lian;ZLxtv;)V

    .line 665
    .line 666
    .line 667
    invoke-virtual {v0, v3}, Liaq;->G(Z)V

    .line 668
    .line 669
    .line 670
    iget-object v1, v0, Liaq;->i:Libl;

    .line 671
    .line 672
    if-eqz v1, :cond_14

    .line 673
    .line 674
    iget-object v4, v1, Libl;->g:Lycb;

    .line 675
    .line 676
    invoke-static {v4}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 677
    .line 678
    .line 679
    iput-object v2, v1, Libl;->g:Lycb;

    .line 680
    .line 681
    invoke-virtual {v1}, Libl;->a()V

    .line 682
    .line 683
    .line 684
    iput-object v2, v1, Libl;->h:Lacjv;

    .line 685
    .line 686
    iput-object v8, v1, Libl;->f:Ljava/lang/String;

    .line 687
    .line 688
    iput-boolean v3, v1, Libl;->e:Z

    .line 689
    .line 690
    :cond_14
    iget-object v1, v0, Liaq;->k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 691
    .line 692
    if-eqz v1, :cond_16

    .line 693
    .line 694
    move/from16 v1, v17

    .line 695
    .line 696
    invoke-virtual {v0, v1}, Liaq;->x(Z)V

    .line 697
    .line 698
    .line 699
    iget-object v1, v0, Liaq;->k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 700
    .line 701
    invoke-virtual {v1, v3}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->setActivated(Z)V

    .line 702
    .line 703
    .line 704
    iget-object v1, v0, Liaq;->k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 705
    .line 706
    invoke-virtual {v1, v2}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->setOnEditorActionListener(Landroid/widget/TextView$OnEditorActionListener;)V

    .line 707
    .line 708
    .line 709
    iget-object v1, v0, Liaq;->l:Landroid/text/TextWatcher;

    .line 710
    .line 711
    if-eqz v1, :cond_15

    .line 712
    .line 713
    iget-object v3, v0, Liaq;->k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 714
    .line 715
    invoke-virtual {v3, v1}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->removeTextChangedListener(Landroid/text/TextWatcher;)V

    .line 716
    .line 717
    .line 718
    :cond_15
    invoke-virtual {v0}, Liaq;->j()V

    .line 719
    .line 720
    .line 721
    iput-object v2, v0, Liaq;->k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 722
    .line 723
    :cond_16
    iget-object v1, v0, Liaq;->z:Landroid/view/View;

    .line 724
    .line 725
    if-eqz v1, :cond_17

    .line 726
    .line 727
    invoke-virtual {v1, v2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 728
    .line 729
    .line 730
    iput-object v2, v0, Liaq;->z:Landroid/view/View;

    .line 731
    .line 732
    :cond_17
    iget-object v1, v0, Liaq;->A:Landroid/view/View;

    .line 733
    .line 734
    if-eqz v1, :cond_18

    .line 735
    .line 736
    invoke-virtual {v1, v2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 737
    .line 738
    .line 739
    iput-object v2, v0, Liaq;->A:Landroid/view/View;

    .line 740
    .line 741
    :cond_18
    iget-object v1, v0, Liaq;->q:Lcom/google/android/material/button/MaterialButton;

    .line 742
    .line 743
    if-eqz v1, :cond_19

    .line 744
    .line 745
    invoke-virtual {v1, v2}, Lcom/google/android/material/button/MaterialButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 746
    .line 747
    .line 748
    iput-object v2, v0, Liaq;->q:Lcom/google/android/material/button/MaterialButton;

    .line 749
    .line 750
    :cond_19
    iget-object v1, v0, Liaq;->o:Landroid/view/View;

    .line 751
    .line 752
    if-eqz v1, :cond_1a

    .line 753
    .line 754
    invoke-virtual {v1, v2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 755
    .line 756
    .line 757
    iput-object v2, v0, Liaq;->o:Landroid/view/View;

    .line 758
    .line 759
    :cond_1a
    iget-object v1, v0, Liaq;->p:Landroid/view/View;

    .line 760
    .line 761
    if-eqz v1, :cond_1b

    .line 762
    .line 763
    invoke-virtual {v1, v2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 764
    .line 765
    .line 766
    iput-object v2, v0, Liaq;->p:Landroid/view/View;

    .line 767
    .line 768
    :cond_1b
    iget-object v1, v0, Liaq;->B:Landroid/view/View;

    .line 769
    .line 770
    if-eqz v1, :cond_1c

    .line 771
    .line 772
    invoke-virtual {v1, v2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 773
    .line 774
    .line 775
    iput-object v2, v0, Liaq;->B:Landroid/view/View;

    .line 776
    .line 777
    :cond_1c
    iget-object v1, v0, Liaq;->t:Landroid/support/v7/widget/RecyclerView;

    .line 778
    .line 779
    if-eqz v1, :cond_1e

    .line 780
    .line 781
    invoke-virtual {v1, v2}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 782
    .line 783
    .line 784
    iget-object v1, v0, Liaq;->T:Lhxt;

    .line 785
    .line 786
    if-eqz v1, :cond_1d

    .line 787
    .line 788
    iget-object v3, v0, Liaq;->t:Landroid/support/v7/widget/RecyclerView;

    .line 789
    .line 790
    invoke-virtual {v3, v1}, Landroid/support/v7/widget/RecyclerView;->aF(Ljz;)V

    .line 791
    .line 792
    .line 793
    :cond_1d
    iget-object v1, v0, Liaq;->t:Landroid/support/v7/widget/RecyclerView;

    .line 794
    .line 795
    invoke-virtual {v1}, Landroid/support/v7/widget/RecyclerView;->A()V

    .line 796
    .line 797
    .line 798
    iput-object v2, v0, Liaq;->t:Landroid/support/v7/widget/RecyclerView;

    .line 799
    .line 800
    :cond_1e
    iget-object v1, v0, Liaq;->w:Libd;

    .line 801
    .line 802
    if-eqz v1, :cond_1f

    .line 803
    .line 804
    invoke-virtual {v1}, Libd;->A()V

    .line 805
    .line 806
    .line 807
    iput-object v2, v0, Liaq;->w:Libd;

    .line 808
    .line 809
    :cond_1f
    iget-object v1, v0, Liaq;->u:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 810
    .line 811
    if-eqz v1, :cond_20

    .line 812
    .line 813
    invoke-virtual {v1, v2}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 814
    .line 815
    .line 816
    iput-object v2, v0, Liaq;->u:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 817
    .line 818
    :cond_20
    iget-object v1, v0, Liaq;->x:Lreh;

    .line 819
    .line 820
    if-eqz v1, :cond_21

    .line 821
    .line 822
    invoke-virtual {v1}, Lreh;->J()V

    .line 823
    .line 824
    .line 825
    iput-object v2, v0, Liaq;->x:Lreh;

    .line 826
    .line 827
    :cond_21
    iget-object v1, v0, Liaq;->ae:Lnyp;

    .line 828
    .line 829
    iget-object v1, v1, Lnyp;->b:Ljava/lang/Object;

    .line 830
    .line 831
    check-cast v1, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 832
    .line 833
    const/4 v3, 0x0

    .line 834
    invoke-virtual {v1, v3}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 835
    .line 836
    .line 837
    iget-object v1, v0, Liaq;->U:Lycb;

    .line 838
    .line 839
    invoke-static {v1}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 840
    .line 841
    .line 842
    iput-object v2, v0, Liaq;->U:Lycb;

    .line 843
    .line 844
    iget-object v1, v0, Liaq;->Q:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 845
    .line 846
    invoke-virtual {v1, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 847
    .line 848
    .line 849
    iput-object v2, v0, Liaq;->T:Lhxt;

    .line 850
    .line 851
    iget-object v1, v0, Liaq;->S:Lju;

    .line 852
    .line 853
    if-eqz v1, :cond_22

    .line 854
    .line 855
    invoke-virtual {v1, v2}, Lkg;->e(Landroid/support/v7/widget/RecyclerView;)V

    .line 856
    .line 857
    .line 858
    iput-object v2, v0, Liaq;->S:Lju;

    .line 859
    .line 860
    :cond_22
    sget-object v1, Lyxd;->a:Lyxd;

    .line 861
    .line 862
    iput-object v1, v0, Liaq;->I:Lyxd;

    .line 863
    .line 864
    iput-object v1, v0, Liaq;->J:Lyxd;

    .line 865
    .line 866
    iput-object v2, v0, Liaq;->m:Landroid/view/View;

    .line 867
    .line 868
    iput-object v2, v0, Liaq;->v:Landroid/view/View;

    .line 869
    .line 870
    const/4 v3, 0x0

    .line 871
    iput-boolean v3, v0, Liaq;->M:Z

    .line 872
    .line 873
    iput-boolean v3, v0, Liaq;->N:Z

    .line 874
    .line 875
    const/4 v1, -0x1

    .line 876
    iput v1, v0, Liaq;->R:I

    .line 877
    .line 878
    iput-object v2, v0, Liaq;->r:Lpgo;

    .line 879
    .line 880
    iget-object v1, v0, Liaq;->s:Lhzs;

    .line 881
    .line 882
    if-eqz v1, :cond_23

    .line 883
    .line 884
    invoke-virtual {v1, v3}, Lhzs;->a(Z)V

    .line 885
    .line 886
    .line 887
    iput-object v2, v0, Liaq;->s:Lhzs;

    .line 888
    .line 889
    :cond_23
    return-void
.end method

.method public final p(Lycb;Lj$/time/Instant;Ljava/lang/String;ZZ)V
    .locals 15

    .line 1
    iget-object v1, p0, Liaq;->D:Lian;

    .line 2
    .line 3
    move-object/from16 v2, p1

    .line 4
    .line 5
    sget-object v3, Lian;->f:Lian;

    .line 6
    .line 7
    iget-object v4, p0, Liaq;->w:Libd;

    .line 8
    .line 9
    if-eqz v4, :cond_1

    .line 10
    .line 11
    sget-object v12, Lxru;->a:Lxru;

    .line 12
    .line 13
    sget-object v13, Louk;->a:Louk;

    .line 14
    .line 15
    sget-object v10, Lxtv;->b:Lxtv;

    .line 16
    .line 17
    iget-object v14, p0, Liaq;->H:Ljava/lang/Integer;

    .line 18
    .line 19
    const/4 v8, 0x0

    .line 20
    const/4 v9, 0x0

    .line 21
    const/4 v4, 0x0

    .line 22
    const-string v5, ""

    .line 23
    .line 24
    const/4 v7, 0x0

    .line 25
    move-object/from16 v6, p3

    .line 26
    .line 27
    move/from16 v11, p5

    .line 28
    .line 29
    invoke-static/range {v4 .. v14}, Lfhf;->bt(Ljava/lang/String;Ljava/lang/CharSequence;Ljava/lang/CharSequence;ZZZLxtv;ZLxru;Louk;Ljava/lang/Integer;)Liay;

    .line 30
    .line 31
    .line 32
    move-result-object v4

    .line 33
    iget-object v5, p0, Liaq;->w:Libd;

    .line 34
    .line 35
    invoke-virtual {v5}, Libd;->gJ()I

    .line 36
    .line 37
    .line 38
    move-result v6

    .line 39
    add-int/lit8 v6, v6, -0x1

    .line 40
    .line 41
    if-ne v1, v3, :cond_0

    .line 42
    .line 43
    invoke-virtual {v5, v6, v4}, Libd;->C(ILiay;)V

    .line 44
    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_0
    invoke-virtual {v5, v4}, Libd;->y(Liay;)I

    .line 48
    .line 49
    .line 50
    move-result v6

    .line 51
    :goto_0
    sget-object v1, Lian;->b:Lian;

    .line 52
    .line 53
    const/4 v4, 0x0

    .line 54
    const/4 v5, 0x0

    .line 55
    invoke-direct {p0, v1, v6, v4, v5}, Liaq;->Q(Lian;IZLxtv;)V

    .line 56
    .line 57
    .line 58
    :cond_1
    if-nez v2, :cond_2

    .line 59
    .line 60
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 61
    .line 62
    .line 63
    move-result-object v1

    .line 64
    invoke-virtual {p0, v1}, Liaq;->g(Lj$/util/Optional;)Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object v2

    .line 68
    sget-object v7, Lxtv;->e:Lxtv;

    .line 69
    .line 70
    sget-object v9, Lxru;->a:Lxru;

    .line 71
    .line 72
    const/4 v1, 0x0

    .line 73
    const/4 v5, 0x0

    .line 74
    move-object v0, p0

    .line 75
    move-object/from16 v4, p3

    .line 76
    .line 77
    move/from16 v6, p4

    .line 78
    .line 79
    move/from16 v8, p5

    .line 80
    .line 81
    invoke-virtual/range {v0 .. v9}, Liaq;->H(Ljava/lang/String;Ljava/lang/CharSequence;Lian;Ljava/lang/String;ZZLxtv;ZLxru;)V

    .line 82
    .line 83
    .line 84
    goto :goto_1

    .line 85
    :cond_2
    iput-object v2, p0, Liaq;->X:Lycb;

    .line 86
    .line 87
    new-instance v0, Liaj;

    .line 88
    .line 89
    move-object v1, p0

    .line 90
    move-object/from16 v4, p3

    .line 91
    .line 92
    move/from16 v5, p4

    .line 93
    .line 94
    move/from16 v6, p5

    .line 95
    .line 96
    move-object v3, v2

    .line 97
    move-object/from16 v2, p2

    .line 98
    .line 99
    invoke-direct/range {v0 .. v6}, Liaj;-><init>(Liaq;Lj$/time/Instant;Lycb;Ljava/lang/String;ZZ)V

    .line 100
    .line 101
    .line 102
    sget-object v1, Lnqi;->a:Lnqi;

    .line 103
    .line 104
    invoke-static {v3, v0, v1}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 105
    .line 106
    .line 107
    :goto_1
    return-void
.end method

.method public final q(Lycb;Ljava/util/function/Function;)V
    .locals 5

    .line 1
    iget-object v0, p0, Liaq;->U:Lycb;

    .line 2
    .line 3
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput-object v0, p0, Liaq;->U:Lycb;

    .line 8
    .line 9
    if-eqz p1, :cond_0

    .line 10
    .line 11
    iput-object p1, p0, Liaq;->U:Lycb;

    .line 12
    .line 13
    sget-object v0, Liaq;->a:Lxhg;

    .line 14
    .line 15
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Lxhd;

    .line 20
    .line 21
    const/16 v1, 0x975

    .line 22
    .line 23
    const-string v2, "JarvisPromptPanelController.java"

    .line 24
    .line 25
    const-string v3, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptPanelController"

    .line 26
    .line 27
    const-string v4, "maybeUpdateSuggestedInstructions"

    .line 28
    .line 29
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    check-cast v0, Lxhd;

    .line 34
    .line 35
    const-string v1, "Fetching suggested instructions result"

    .line 36
    .line 37
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    new-instance v0, Liak;

    .line 41
    .line 42
    invoke-direct {v0, p0, p2}, Liak;-><init>(Liaq;Ljava/util/function/Function;)V

    .line 43
    .line 44
    .line 45
    sget-object p0, Lnqi;->a:Lnqi;

    .line 46
    .line 47
    invoke-static {p1, v0, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 48
    .line 49
    .line 50
    :cond_0
    return-void
.end method

.method public final r(Z)V
    .locals 13

    .line 1
    invoke-virtual {p0}, Liaq;->f()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    if-nez p1, :cond_0

    .line 10
    .line 11
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    if-nez p1, :cond_6

    .line 16
    .line 17
    :cond_0
    iget-object p1, p0, Liaq;->w:Libd;

    .line 18
    .line 19
    if-eqz p1, :cond_6

    .line 20
    .line 21
    iget-object v11, p1, Libd;->j:Ljava/util/List;

    .line 22
    .line 23
    invoke-interface {v11}, Ljava/util/List;->isEmpty()Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-nez v0, :cond_1

    .line 28
    .line 29
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    add-int/lit8 v0, v0, -0x1

    .line 34
    .line 35
    invoke-interface {v11, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    check-cast v2, Liay;

    .line 40
    .line 41
    iget-boolean v2, v2, Liay;->d:Z

    .line 42
    .line 43
    if-nez v2, :cond_1

    .line 44
    .line 45
    invoke-interface {v11, v0}, Ljava/util/List;->remove(I)Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    invoke-virtual {p1, v0}, Ljx;->n(I)V

    .line 49
    .line 50
    .line 51
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 52
    .line 53
    .line 54
    move-result v0

    .line 55
    add-int/lit8 v0, v0, -0x1

    .line 56
    .line 57
    invoke-virtual {p1, v0}, Libd;->B(I)V

    .line 58
    .line 59
    .line 60
    :cond_1
    invoke-virtual {p0}, Liaq;->a()Liay;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    if-eqz v0, :cond_2

    .line 65
    .line 66
    iget-object v2, v0, Liay;->b:Ljava/lang/CharSequence;

    .line 67
    .line 68
    invoke-interface {v2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object v2

    .line 72
    invoke-virtual {v2}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 73
    .line 74
    .line 75
    move-result-object v2

    .line 76
    goto :goto_0

    .line 77
    :cond_2
    const-string v2, ""

    .line 78
    .line 79
    :goto_0
    invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 80
    .line 81
    .line 82
    move-result v3

    .line 83
    if-nez v3, :cond_6

    .line 84
    .line 85
    iget-object v3, p0, Liaq;->f:Lqhw;

    .line 86
    .line 87
    sget-object v4, Louz;->f:Louz;

    .line 88
    .line 89
    iget-object v5, p0, Liaq;->J:Lyxd;

    .line 90
    .line 91
    invoke-virtual {p0}, Liaq;->b()Lrmc;

    .line 92
    .line 93
    .line 94
    move-result-object v6

    .line 95
    const/4 v7, 0x7

    .line 96
    new-array v7, v7, [Ljava/lang/Object;

    .line 97
    .line 98
    const/4 v8, 0x3

    .line 99
    aput-object v6, v7, v8

    .line 100
    .line 101
    invoke-virtual {p0}, Liaq;->L()Z

    .line 102
    .line 103
    .line 104
    move-result v6

    .line 105
    invoke-static {v6}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 106
    .line 107
    .line 108
    move-result-object v6

    .line 109
    const/4 v8, 0x4

    .line 110
    aput-object v6, v7, v8

    .line 111
    .line 112
    invoke-virtual {p0}, Liaq;->K()Z

    .line 113
    .line 114
    .line 115
    move-result v6

    .line 116
    invoke-static {v6}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 117
    .line 118
    .line 119
    move-result-object v6

    .line 120
    const/4 v8, 0x5

    .line 121
    aput-object v6, v7, v8

    .line 122
    .line 123
    invoke-virtual {p0}, Liaq;->e()Ljava/lang/String;

    .line 124
    .line 125
    .line 126
    move-result-object v6

    .line 127
    const/4 v12, 0x0

    .line 128
    aput-object v1, v7, v12

    .line 129
    .line 130
    const/4 v8, 0x1

    .line 131
    aput-object v2, v7, v8

    .line 132
    .line 133
    const/4 v2, 0x2

    .line 134
    aput-object v5, v7, v2

    .line 135
    .line 136
    const/4 v2, 0x6

    .line 137
    aput-object v6, v7, v2

    .line 138
    .line 139
    invoke-interface {v3, v4, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 140
    .line 141
    .line 142
    const/4 v2, 0x0

    .line 143
    if-eqz v0, :cond_3

    .line 144
    .line 145
    iget-object v3, v0, Liay;->a:Ljava/lang/String;

    .line 146
    .line 147
    goto :goto_1

    .line 148
    :cond_3
    move-object v3, v2

    .line 149
    :goto_1
    iget-object v4, p0, Liaq;->h:Landroid/content/Context;

    .line 150
    .line 151
    const v5, 0x7f14056a

    .line 152
    .line 153
    .line 154
    invoke-virtual {v4, v5}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 155
    .line 156
    .line 157
    move-result-object v4

    .line 158
    sget-object v6, Lxtv;->b:Lxtv;

    .line 159
    .line 160
    if-eqz v0, :cond_4

    .line 161
    .line 162
    iget-boolean v5, v0, Liay;->h:Z

    .line 163
    .line 164
    if-eqz v5, :cond_4

    .line 165
    .line 166
    move v7, v8

    .line 167
    goto :goto_2

    .line 168
    :cond_4
    move v7, v12

    .line 169
    :goto_2
    if-eqz v0, :cond_5

    .line 170
    .line 171
    iget-object v2, v0, Liay;->i:Lxru;

    .line 172
    .line 173
    iget-object v5, v0, Liay;->j:Louk;

    .line 174
    .line 175
    iget-object v0, v0, Liay;->k:Ljava/lang/Integer;

    .line 176
    .line 177
    move-object v10, v0

    .line 178
    move-object v8, v2

    .line 179
    goto :goto_3

    .line 180
    :cond_5
    sget-object v0, Lxru;->a:Lxru;

    .line 181
    .line 182
    sget-object v5, Louk;->a:Louk;

    .line 183
    .line 184
    move-object v8, v0

    .line 185
    move-object v10, v2

    .line 186
    :goto_3
    move-object v2, v4

    .line 187
    move-object v9, v5

    .line 188
    const/4 v4, 0x0

    .line 189
    const/4 v5, 0x0

    .line 190
    move-object v0, v3

    .line 191
    const/4 v3, 0x1

    .line 192
    invoke-static/range {v0 .. v10}, Lfhf;->bt(Ljava/lang/String;Ljava/lang/CharSequence;Ljava/lang/CharSequence;ZZZLxtv;ZLxru;Louk;Ljava/lang/Integer;)Liay;

    .line 193
    .line 194
    .line 195
    move-result-object v0

    .line 196
    iget v1, p1, Libd;->k:I

    .line 197
    .line 198
    invoke-virtual {p1, v0}, Libd;->y(Liay;)I

    .line 199
    .line 200
    .line 201
    move-result v0

    .line 202
    sget-object v2, Lian;->e:Lian;

    .line 203
    .line 204
    invoke-direct {p0, v2, v0, v12, v6}, Liaq;->Q(Lian;IZLxtv;)V

    .line 205
    .line 206
    .line 207
    if-ltz v1, :cond_6

    .line 208
    .line 209
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 210
    .line 211
    .line 212
    move-result p0

    .line 213
    if-ge v1, p0, :cond_6

    .line 214
    .line 215
    invoke-virtual {p1, v1}, Ljx;->gP(I)V

    .line 216
    .line 217
    .line 218
    :cond_6
    return-void
.end method

.method public final s(ILj$/util/Optional;)V
    .locals 1

    .line 1
    iget-object p0, p0, Liaq;->ad:Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    invoke-virtual {p0, p1, v0, p2}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->E(IZLj$/util/Optional;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final t(Z)V
    .locals 6

    .line 1
    invoke-virtual {p0}, Liaq;->a()Liay;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_5

    .line 6
    .line 7
    iget-object v0, v0, Liay;->c:Ljava/lang/CharSequence;

    .line 8
    .line 9
    if-eqz v0, :cond_5

    .line 10
    .line 11
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-nez v1, :cond_5

    .line 16
    .line 17
    invoke-virtual {p0}, Liaq;->j()V

    .line 18
    .line 19
    .line 20
    invoke-interface {v0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    const/4 v1, 0x0

    .line 25
    invoke-virtual {p0, v1}, Liaq;->r(Z)V

    .line 26
    .line 27
    .line 28
    if-eqz p1, :cond_0

    .line 29
    .line 30
    iget-object p1, p0, Liaq;->f:Lqhw;

    .line 31
    .line 32
    sget-object v2, Louz;->i:Louz;

    .line 33
    .line 34
    invoke-virtual {p0}, Liaq;->f()Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object v3

    .line 38
    const/4 v4, 0x6

    .line 39
    new-array v4, v4, [Ljava/lang/Object;

    .line 40
    .line 41
    const/4 v5, 0x1

    .line 42
    aput-object v3, v4, v5

    .line 43
    .line 44
    invoke-virtual {p0}, Liaq;->b()Lrmc;

    .line 45
    .line 46
    .line 47
    move-result-object v3

    .line 48
    const/4 v5, 0x2

    .line 49
    aput-object v3, v4, v5

    .line 50
    .line 51
    invoke-virtual {p0}, Liaq;->L()Z

    .line 52
    .line 53
    .line 54
    move-result v3

    .line 55
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 56
    .line 57
    .line 58
    move-result-object v3

    .line 59
    const/4 v5, 0x3

    .line 60
    aput-object v3, v4, v5

    .line 61
    .line 62
    invoke-virtual {p0}, Liaq;->K()Z

    .line 63
    .line 64
    .line 65
    move-result v3

    .line 66
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 67
    .line 68
    .line 69
    move-result-object v3

    .line 70
    const/4 v5, 0x4

    .line 71
    aput-object v3, v4, v5

    .line 72
    .line 73
    invoke-virtual {p0}, Liaq;->e()Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object v3

    .line 77
    aput-object v0, v4, v1

    .line 78
    .line 79
    const/4 v1, 0x5

    .line 80
    aput-object v3, v4, v1

    .line 81
    .line 82
    invoke-interface {p1, v2, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 83
    .line 84
    .line 85
    :cond_0
    iget-object p1, p0, Liaq;->w:Libd;

    .line 86
    .line 87
    const-string v1, ""

    .line 88
    .line 89
    if-nez p1, :cond_1

    .line 90
    .line 91
    sget-object p1, Liaq;->a:Lxhg;

    .line 92
    .line 93
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 94
    .line 95
    .line 96
    move-result-object p1

    .line 97
    check-cast p1, Lxhd;

    .line 98
    .line 99
    const/16 v2, 0x805

    .line 100
    .line 101
    const-string v3, "JarvisPromptPanelController.java"

    .line 102
    .line 103
    const-string v4, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptPanelController"

    .line 104
    .line 105
    const-string v5, "getLastUserConfirmedDraft"

    .line 106
    .line 107
    invoke-interface {p1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 108
    .line 109
    .line 110
    move-result-object p1

    .line 111
    check-cast p1, Lxhd;

    .line 112
    .line 113
    const-string v2, "jarvisResultAdapter is null"

    .line 114
    .line 115
    invoke-interface {p1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 116
    .line 117
    .line 118
    goto :goto_2

    .line 119
    :cond_1
    iget v2, p1, Libd;->k:I

    .line 120
    .line 121
    :goto_0
    if-ltz v2, :cond_4

    .line 122
    .line 123
    add-int/lit8 v3, v2, -0x1

    .line 124
    .line 125
    iget-object v4, p1, Libd;->j:Ljava/util/List;

    .line 126
    .line 127
    invoke-interface {v4, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    move-result-object v2

    .line 131
    check-cast v2, Liay;

    .line 132
    .line 133
    iget-boolean v5, v2, Liay;->f:Z

    .line 134
    .line 135
    if-nez v5, :cond_3

    .line 136
    .line 137
    iget-boolean v2, v2, Liay;->d:Z

    .line 138
    .line 139
    if-eqz v2, :cond_3

    .line 140
    .line 141
    :goto_1
    if-ltz v3, :cond_4

    .line 142
    .line 143
    invoke-interface {v4, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    move-result-object p1

    .line 147
    check-cast p1, Liay;

    .line 148
    .line 149
    iget-boolean v2, p1, Liay;->d:Z

    .line 150
    .line 151
    if-eqz v2, :cond_2

    .line 152
    .line 153
    iget-object p1, p1, Liay;->b:Ljava/lang/CharSequence;

    .line 154
    .line 155
    if-eqz p1, :cond_4

    .line 156
    .line 157
    invoke-interface {p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 158
    .line 159
    .line 160
    move-result-object v1

    .line 161
    goto :goto_2

    .line 162
    :cond_2
    add-int/lit8 v3, v3, -0x1

    .line 163
    .line 164
    goto :goto_1

    .line 165
    :cond_3
    move v2, v3

    .line 166
    goto :goto_0

    .line 167
    :cond_4
    :goto_2
    invoke-direct {p0, v0, v1}, Liaq;->P(Ljava/lang/String;Ljava/lang/String;)Lycb;

    .line 168
    .line 169
    .line 170
    move-result-object p1

    .line 171
    new-instance v1, Lght;

    .line 172
    .line 173
    const/16 v2, 0xc

    .line 174
    .line 175
    const/4 v3, 0x0

    .line 176
    invoke-direct {v1, p0, v0, v2, v3}, Lght;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 177
    .line 178
    .line 179
    invoke-virtual {p0, p1, v1}, Liaq;->u(Lycb;Ljava/util/function/Consumer;)V

    .line 180
    .line 181
    .line 182
    :cond_5
    return-void
.end method

.method public final u(Lycb;Ljava/util/function/Consumer;)V
    .locals 3

    .line 1
    iget-object v0, p0, Liaq;->W:Lycb;

    .line 2
    .line 3
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Liaq;->W:Lycb;

    .line 7
    .line 8
    new-instance v0, Lorv;

    .line 9
    .line 10
    invoke-direct {v0}, Lorv;-><init>()V

    .line 11
    .line 12
    .line 13
    sget-object v1, Lnqi;->a:Lnqi;

    .line 14
    .line 15
    iput-object v1, v0, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 16
    .line 17
    new-instance v1, Liac;

    .line 18
    .line 19
    invoke-direct {v1, p0, p1, p2}, Liac;-><init>(Liaq;Lycb;Ljava/util/function/Consumer;)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {v0, v1}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 23
    .line 24
    .line 25
    new-instance p2, Lght;

    .line 26
    .line 27
    const/16 v1, 0xb

    .line 28
    .line 29
    const/4 v2, 0x0

    .line 30
    invoke-direct {p2, p0, p1, v1, v2}, Lght;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {v0, p2}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {v0}, Lorv;->a()Lorh;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    invoke-interface {p0, p1}, Lorh;->c(Lycb;)V

    .line 41
    .line 42
    .line 43
    return-void
.end method

.method public final v()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Liaq;->G(Z)V

    .line 3
    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    invoke-virtual {p0, v0}, Liaq;->r(Z)V

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Liaq;->k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    iget-object p0, p0, Liaq;->ad:Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

    .line 14
    .line 15
    invoke-virtual {p0, v0}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->H(Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;)V

    .line 16
    .line 17
    .line 18
    :cond_0
    return-void
.end method

.method public final w(Z)V
    .locals 1

    .line 1
    iget-object p0, p0, Liaq;->t:Landroid/support/v7/widget/RecyclerView;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getChildCount()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    add-int/lit8 v0, v0, -0x1

    .line 10
    .line 11
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->getChildAt(I)Landroid/view/View;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    const v0, 0x7f0b045a

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    if-eqz p0, :cond_0

    .line 25
    .line 26
    invoke-virtual {p0, p1}, Landroid/view/View;->setVerticalScrollBarEnabled(Z)V

    .line 27
    .line 28
    .line 29
    :cond_0
    return-void
.end method

.method public final x(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Liaq;->k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->setEnabled(Z)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final y(Landroid/view/View;Z)V
    .locals 4

    .line 1
    iget-object v0, p0, Liaq;->k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    if-eq v1, p2, :cond_0

    .line 7
    .line 8
    move v2, v1

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 v2, 0x2

    .line 11
    :goto_0
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->getImeOptions()I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eq v0, v2, :cond_1

    .line 16
    .line 17
    iget-object v0, p0, Liaq;->k:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 18
    .line 19
    invoke-virtual {v0, v2}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->setImeOptions(I)V

    .line 20
    .line 21
    .line 22
    iget-object v0, p0, Liaq;->ac:Lhzh;

    .line 23
    .line 24
    const-string v3, "Expected in UI thread, but not."

    .line 25
    .line 26
    invoke-static {v3}, Lpjh;->aC(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    iget-object v0, v0, Lhzh;->r:Loki;

    .line 30
    .line 31
    iget-object v3, v0, Loki;->j:Lpfs;

    .line 32
    .line 33
    if-eqz v3, :cond_1

    .line 34
    .line 35
    iget-object v0, v0, Loki;->e:Lokd;

    .line 36
    .line 37
    invoke-interface {v0, v3, v2}, Lokd;->k(Lpfs;I)V

    .line 38
    .line 39
    .line 40
    :cond_1
    if-eqz p1, :cond_4

    .line 41
    .line 42
    if-eq v1, p2, :cond_2

    .line 43
    .line 44
    const/16 v0, 0x8

    .line 45
    .line 46
    goto :goto_1

    .line 47
    :cond_2
    const/4 v0, 0x0

    .line 48
    :goto_1
    invoke-virtual {p1, v0}, Landroid/view/View;->setVisibility(I)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {p1, p2}, Landroid/view/View;->setActivated(Z)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {p1, p2}, Landroid/view/View;->setEnabled(Z)V

    .line 55
    .line 56
    .line 57
    if-eqz p2, :cond_3

    .line 58
    .line 59
    new-instance p2, Lhzi;

    .line 60
    .line 61
    const/4 v0, 0x6

    .line 62
    invoke-direct {p2, p0, v0}, Lhzi;-><init>(Ljava/lang/Object;I)V

    .line 63
    .line 64
    .line 65
    invoke-virtual {p1, p2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 66
    .line 67
    .line 68
    goto :goto_2

    .line 69
    :cond_3
    const/4 p0, 0x0

    .line 70
    invoke-virtual {p1, p0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 71
    .line 72
    .line 73
    :cond_4
    :goto_2
    return-void
.end method

.method public final z(Landroid/view/View;Z)V
    .locals 2

    .line 1
    iget-object v0, p0, Liaq;->h:Landroid/content/Context;

    .line 2
    .line 3
    if-eqz p2, :cond_0

    .line 4
    .line 5
    const v1, 0x7f140530

    .line 6
    .line 7
    .line 8
    invoke-virtual {v0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    invoke-static {p1, v0}, Ltrw;->x(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const v1, 0x7f140536

    .line 17
    .line 18
    .line 19
    invoke-virtual {v0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    invoke-static {p1, v0}, Ltrw;->x(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 24
    .line 25
    .line 26
    :goto_0
    invoke-static {p1}, Lpjh;->bj(Landroid/view/View;)V

    .line 27
    .line 28
    .line 29
    new-instance v0, Lrkk;

    .line 30
    .line 31
    const/4 v1, 0x1

    .line 32
    invoke-direct {v0, p0, p2, v1}, Lrkk;-><init>(Liaq;ZI)V

    .line 33
    .line 34
    .line 35
    invoke-virtual {p1, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 36
    .line 37
    .line 38
    return-void
.end method
