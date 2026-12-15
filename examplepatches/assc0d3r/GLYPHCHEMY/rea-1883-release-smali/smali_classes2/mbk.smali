.class public final Lmbk;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static f:Ljava/lang/ref/SoftReference;


# instance fields
.field public final a:Ljava/lang/Object;

.field public final b:Ljava/lang/Object;

.field public final c:Ljava/lang/Object;

.field public final d:Ljava/lang/Object;

.field public final e:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lacxs;Lacxw;)V
    .locals 2

    .line 96
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lmbk;->b:Ljava/lang/Object;

    iput-object p2, p0, Lmbk;->d:Ljava/lang/Object;

    sget-object p1, Ladbh;->a:Ladbh;

    new-instance p2, Ladbd;

    const/4 v0, 0x0

    invoke-direct {p2, v0, p1}, Ladbd;-><init>(ZLacyz;)V

    iput-object p2, p0, Lmbk;->e:Ljava/lang/Object;

    new-instance p1, Ladp;

    const/4 p2, 0x2

    invoke-direct {p1, p0, p2}, Ladp;-><init>(Ljava/lang/Object;I)V

    const v1, 0x7fffffff

    .line 97
    invoke-static {v1, v0, p1, p2}, Lacyz;->x(IILacxs;I)Ladgf;

    move-result-object p1

    iput-object p1, p0, Lmbk;->a:Ljava/lang/Object;

    new-instance p1, Lacul;

    .line 98
    invoke-direct {p1}, Lacul;-><init>()V

    iput-object p1, p0, Lmbk;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lacwc;Lgui;Lgwq;Lgna;)V
    .locals 1

    .line 106
    const-string v0, "backgroundContext"

    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lmbk;->d:Ljava/lang/Object;

    iput-object p2, p0, Lmbk;->a:Ljava/lang/Object;

    iput-object p3, p0, Lmbk;->c:Ljava/lang/Object;

    iput-object p4, p0, Lmbk;->e:Ljava/lang/Object;

    iput-object p5, p0, Lmbk;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ljava/util/List;Llug;Llty;Luey;)V
    .locals 8

    .line 136
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lmbk;->a:Ljava/lang/Object;

    new-instance p1, Ljava/util/ArrayList;

    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 137
    invoke-interface {p2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object p2

    :goto_0
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    move-result v0

    if-eqz v0, :cond_2

    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Lltz;

    iget-object v1, v0, Lltz;->b:[B

    if-eqz v1, :cond_1

    .line 138
    invoke-static {v1}, Lzqh;->b([B)Laavs;

    move-result-object v1

    if-eqz v1, :cond_0

    iget-object v3, v0, Lltz;->a:Ljava/lang/String;

    .line 139
    invoke-virtual {v1}, Laavp;->j()[B

    move-result-object v4

    iget v5, v0, Lltz;->c:I

    iget-object v6, v0, Lltz;->d:[B

    iget-object v7, v0, Lltz;->e:[B

    new-instance v2, Lltz;

    .line 140
    invoke-direct/range {v2 .. v7}, Lltz;-><init>(Ljava/lang/String;[BI[B[B)V

    .line 141
    invoke-interface {p1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_1

    .line 142
    :cond_0
    invoke-interface {p1, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_1

    .line 143
    :cond_1
    invoke-interface {p1, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :goto_1
    goto :goto_0

    :cond_2
    iput-object p1, p0, Lmbk;->b:Ljava/lang/Object;

    iput-object p3, p0, Lmbk;->c:Ljava/lang/Object;

    iput-object p4, p0, Lmbk;->d:Ljava/lang/Object;

    iput-object p5, p0, Lmbk;->e:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lnyp;Lkpp;Llqp;Llqw;)V
    .locals 0

    .line 92
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lmbk;->c:Ljava/lang/Object;

    iput-object p2, p0, Lmbk;->a:Ljava/lang/Object;

    iput-object p3, p0, Lmbk;->d:Ljava/lang/Object;

    iput-object p4, p0, Lmbk;->e:Ljava/lang/Object;

    iput-object p5, p0, Lmbk;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;)V
    .locals 1

    .line 99
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    iput-object v0, p0, Lmbk;->b:Ljava/lang/Object;

    iput-object p1, p0, Lmbk;->c:Ljava/lang/Object;

    iput-object p2, p0, Lmbk;->d:Ljava/lang/Object;

    new-instance p2, Lskr;

    invoke-direct {p2, p1}, Lskr;-><init>(Landroid/content/Context;)V

    iput-object p2, p0, Lmbk;->e:Ljava/lang/Object;

    .line 100
    invoke-static {}, Lnqa;->a()Lnqa;

    move-result-object p1

    iget-object p1, p1, Lnqa;->d:Lycf;

    iput-object p1, p0, Lmbk;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lzqn;Llug;Llty;Luey;)V
    .locals 9

    .line 126
    iget-object v0, p2, Lzqn;->b:Lzrj;

    if-nez v0, :cond_0

    sget-object v0, Lzrj;->a:Lzrj;

    :cond_0
    move-object v1, p2

    new-instance p2, Ljava/util/ArrayList;

    .line 127
    invoke-direct {p2}, Ljava/util/ArrayList;-><init>()V

    iget-object v1, v1, Lzqn;->c:Laaxu;

    .line 128
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v1

    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    move-result v2

    if-eqz v2, :cond_2

    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lzrl;

    .line 129
    invoke-virtual {v0}, Laavp;->j()[B

    move-result-object v8

    iget-object v3, v2, Lzrl;->c:Ljava/lang/String;

    .line 130
    invoke-static {v3}, Lmbk;->B(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v4

    iget-object v3, v2, Lzrl;->d:Laavs;

    if-nez v3, :cond_1

    .line 131
    sget-object v3, Laavs;->a:Laavs;

    .line 132
    :cond_1
    invoke-virtual {v3}, Laavp;->j()[B

    move-result-object v5

    iget v6, v2, Lzrl;->e:I

    new-instance v3, Lltz;

    const/4 v7, 0x0

    .line 133
    invoke-direct/range {v3 .. v8}, Lltz;-><init>(Ljava/lang/String;[BI[B[B)V

    .line 134
    invoke-interface {p2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_0

    .line 135
    :cond_2
    invoke-direct/range {p0 .. p5}, Lmbk;-><init>(Landroid/content/Context;Ljava/util/List;Llug;Llty;Luey;)V

    return-void
.end method

.method public constructor <init>(Landroid/os/Handler;Llna;Llrd;)V
    .locals 2

    .line 101
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Ljava/util/concurrent/atomic/AtomicInteger;

    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>()V

    iput-object v0, p0, Lmbk;->b:Ljava/lang/Object;

    new-instance v0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 102
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>()V

    iput-object v0, p0, Lmbk;->e:Ljava/lang/Object;

    iget-object v0, p2, Llmj;->b:Landroid/os/Looper;

    .line 103
    invoke-virtual {p1}, Landroid/os/Handler;->getLooper()Landroid/os/Looper;

    move-result-object v1

    if-ne v0, v1, :cond_0

    const/4 v0, 0x1

    goto :goto_0

    :cond_0
    const/4 v0, 0x0

    :goto_0
    const-string v1, "GmsClient invokes callbacks is on an unexpected worker thread"

    .line 104
    invoke-static {v0, v1}, Llqe;->an(ZLjava/lang/Object;)V

    iput-object p1, p0, Lmbk;->c:Ljava/lang/Object;

    iput-object p2, p0, Lmbk;->a:Ljava/lang/Object;

    iput-object p3, p0, Lmbk;->d:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ldha;Ldhb;Ldhb;Ldhb;Ldhb;)V
    .locals 0

    .line 93
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lmbk;->a:Ljava/lang/Object;

    iput-object p2, p0, Lmbk;->c:Ljava/lang/Object;

    iput-object p3, p0, Lmbk;->b:Ljava/lang/Object;

    iput-object p4, p0, Lmbk;->d:Ljava/lang/Object;

    iput-object p5, p0, Lmbk;->e:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lgvf;Lacwc;Lcdh;)V
    .locals 1

    const-string v0, "favoriteEmojiKitchenDao"

    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "backgroundContext"

    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 110
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lmbk;->d:Ljava/lang/Object;

    iput-object p2, p0, Lmbk;->a:Ljava/lang/Object;

    iput-object p3, p0, Lmbk;->c:Ljava/lang/Object;

    invoke-interface {p3}, Lcdh;->M()Lcdc;

    move-result-object p1

    invoke-static {p2, p1}, Lrfl;->G(Lacwc;Lcdc;)Ladci;

    move-result-object p1

    iput-object p1, p0, Lmbk;->b:Ljava/lang/Object;

    .line 111
    invoke-static {}, Lnqa;->a()Lnqa;

    move-result-object p1

    iget-object p1, p1, Lnqa;->b:Lycf;

    iput-object p1, p0, Lmbk;->e:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/lang/String;[Ljava/lang/String;[Ljava/lang/String;[Ljava/lang/String;[Ljava/lang/String;)V
    .locals 4

    .line 105
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p2, p0, Lmbk;->b:Ljava/lang/Object;

    array-length v0, p2

    new-array v1, v0, [Z

    iput-object v1, p0, Lmbk;->a:Ljava/lang/Object;

    const/4 v1, 0x0

    :goto_0
    if-ge v1, v0, :cond_0

    iget-object v2, p0, Lmbk;->a:Ljava/lang/Object;

    aget-object v3, p2, v1

    invoke-virtual {v3, p1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v3

    check-cast v2, [Z

    aput-boolean v3, v2, v1

    add-int/lit8 v1, v1, 0x1

    goto :goto_0

    :cond_0
    iput-object p3, p0, Lmbk;->e:Ljava/lang/Object;

    iput-object p4, p0, Lmbk;->d:Ljava/lang/Object;

    iput-object p5, p0, Lmbk;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/util/List;[Ljava/lang/String;[ZLjava/util/List;[Ljava/lang/String;)V
    .locals 0

    .line 94
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lmbk;->d:Ljava/lang/Object;

    iput-object p2, p0, Lmbk;->b:Ljava/lang/Object;

    iput-object p3, p0, Lmbk;->a:Ljava/lang/Object;

    iput-object p4, p0, Lmbk;->e:Ljava/lang/Object;

    iput-object p5, p0, Lmbk;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/util/Map;Lzpm;Laik;)V
    .locals 1

    const-string v0, "cameraBackends"

    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "threads"

    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "cameraPipeLifetime"

    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 112
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lmbk;->e:Ljava/lang/Object;

    iput-object p2, p0, Lmbk;->b:Ljava/lang/Object;

    new-instance p2, Ljava/lang/Object;

    invoke-direct {p2}, Ljava/lang/Object;-><init>()V

    iput-object p2, p0, Lmbk;->d:Ljava/lang/Object;

    new-instance p2, Ljava/util/LinkedHashMap;

    invoke-direct {p2}, Ljava/util/LinkedHashMap;-><init>()V

    iput-object p2, p0, Lmbk;->c:Ljava/lang/Object;

    new-instance p2, Lms;

    const/16 v0, 0xc

    invoke-direct {p2, p0, v0}, Lms;-><init>(Ljava/lang/Object;I)V

    const/4 v0, 0x1

    .line 113
    invoke-virtual {p3, v0, p2}, Laik;->a(ILjava/lang/Runnable;)V

    .line 114
    invoke-virtual {p0}, Lmbk;->z()Laalt;

    move-result-object p2

    if-eqz p2, :cond_0

    iput-object p2, p0, Lmbk;->a:Ljava/lang/Object;

    return-void

    .line 115
    :cond_0
    invoke-interface {p1}, Ljava/util/Map;->keySet()Ljava/util/Set;

    move-result-object p0

    new-instance p1, Ljava/lang/StringBuilder;

    const-string p2, "Failed to load the default backend for CameraBackendId(value=CXCP-Camera2)! Available backends are "

    invoke-direct {p1, p2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    new-instance p1, Ljava/lang/IllegalStateException;

    .line 116
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw p1
.end method

.method public constructor <init>(Lqxf;Lmrd;Landroid/view/View;)V
    .locals 1

    .line 1
    const-string v0, "popupViewManager"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "accessibilityHelper"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "anchorView"

    .line 12
    .line 13
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 17
    .line 18
    .line 19
    iput-object p1, p0, Lmbk;->a:Ljava/lang/Object;

    .line 20
    .line 21
    iput-object p2, p0, Lmbk;->c:Ljava/lang/Object;

    .line 22
    .line 23
    iput-object p3, p0, Lmbk;->d:Ljava/lang/Object;

    .line 24
    .line 25
    const p2, 0x7f0e0174

    .line 26
    .line 27
    .line 28
    invoke-interface {p1, p2}, Lqxf;->c(I)Landroid/view/View;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    const-string p2, "null cannot be cast to non-null type com.google.android.apps.inputmethod.libs.expression.imagefeedback.ui.ImageFeedbackTypeSelectorView"

    .line 33
    .line 34
    invoke-static {p1, p2}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/expression/imagefeedback/ui/ImageFeedbackTypeSelectorView;

    .line 38
    .line 39
    iput-object p1, p0, Lmbk;->b:Ljava/lang/Object;

    .line 40
    .line 41
    new-instance p2, Landroid/view/View;

    .line 42
    .line 43
    move-object p3, p1

    .line 44
    check-cast p3, Lcom/google/android/apps/inputmethod/libs/expression/imagefeedback/ui/ImageFeedbackTypeSelectorView;

    .line 45
    .line 46
    invoke-virtual {p1}, Lcom/google/android/apps/inputmethod/libs/expression/imagefeedback/ui/ImageFeedbackTypeSelectorView;->getContext()Landroid/content/Context;

    .line 47
    .line 48
    .line 49
    move-result-object p3

    .line 50
    invoke-direct {p2, p3}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    .line 51
    .line 52
    .line 53
    new-instance p3, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 54
    .line 55
    const/4 v0, -0x1

    .line 56
    invoke-direct {p3, v0, v0}, Landroid/view/ViewGroup$MarginLayoutParams;-><init>(II)V

    .line 57
    .line 58
    .line 59
    invoke-virtual {p2, p3}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 60
    .line 61
    .line 62
    move-object p3, p1

    .line 63
    check-cast p3, Lcom/google/android/apps/inputmethod/libs/expression/imagefeedback/ui/ImageFeedbackTypeSelectorView;

    .line 64
    .line 65
    invoke-virtual {p1}, Lcom/google/android/apps/inputmethod/libs/expression/imagefeedback/ui/ImageFeedbackTypeSelectorView;->getContext()Landroid/content/Context;

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    const p3, 0x7f1404ec

    .line 70
    .line 71
    .line 72
    invoke-virtual {p1, p3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 73
    .line 74
    .line 75
    move-result-object p1

    .line 76
    invoke-virtual {p2, p1}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 77
    .line 78
    .line 79
    new-instance p1, Lghs;

    .line 80
    .line 81
    const/16 p3, 0x14

    .line 82
    .line 83
    invoke-direct {p1, p0, p3}, Lghs;-><init>(Ljava/lang/Object;I)V

    .line 84
    .line 85
    .line 86
    invoke-virtual {p2, p1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 87
    .line 88
    .line 89
    iput-object p2, p0, Lmbk;->e:Ljava/lang/Object;

    .line 90
    .line 91
    return-void
.end method

.method public constructor <init>(Lzk;)V
    .locals 1

    .line 107
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lmbk;->a:Ljava/lang/Object;

    const-string v0, "OutputSizesCorrector"

    iput-object v0, p0, Lmbk;->c:Ljava/lang/Object;

    sget-object v0, Lro;->a:Lya;

    const-class v0, Landroidx/camera/camera2/compat/quirk/ExcludedSupportedSizesQuirk;

    invoke-static {v0}, Lro;->a(Ljava/lang/Class;)Lase;

    move-result-object v0

    check-cast v0, Landroidx/camera/camera2/compat/quirk/ExcludedSupportedSizesQuirk;

    iput-object v0, p0, Lmbk;->d:Ljava/lang/Object;

    const-class v0, Landroidx/camera/camera2/compat/quirk/ExtraSupportedOutputSizeQuirk;

    .line 108
    invoke-static {v0}, Lro;->a(Ljava/lang/Class;)Lase;

    move-result-object v0

    check-cast v0, Landroidx/camera/camera2/compat/quirk/ExtraSupportedOutputSizeQuirk;

    iput-object v0, p0, Lmbk;->e:Ljava/lang/Object;

    new-instance v0, Laxn;

    .line 109
    invoke-direct {v0, p1}, Laxn;-><init>(Lzk;)V

    iput-object v0, p0, Lmbk;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lzpm;Laik;Ladds;)V
    .locals 2

    const-string v0, "threads"

    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "cameraPipeLifetime"

    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "cameraPipeJob"

    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 117
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Ladfb;

    invoke-direct {v0, p3}, Laddu;-><init>(Ladds;)V

    iget-object p1, p1, Lzpm;->f:Ljava/lang/Object;

    new-instance p3, Ladch;

    const-string v1, "CXCP-AudioRestrictionControllerImpl"

    .line 118
    invoke-direct {p3, v1}, Ladch;-><init>(Ljava/lang/String;)V

    check-cast p1, Lacvs;

    .line 119
    invoke-virtual {p1, p3}, Lacvs;->plus(Lacwc;)Lacwc;

    move-result-object p1

    .line 120
    invoke-static {v0, p1}, Lzws;->G(Lacwa;Lacwc;)Lacwc;

    move-result-object p1

    .line 121
    invoke-static {p1}, Ladcl;->g(Lacwc;)Ladci;

    move-result-object p1

    iput-object p1, p0, Lmbk;->c:Ljava/lang/Object;

    new-instance p1, Lsl;

    const/4 p3, 0x0

    .line 122
    invoke-direct {p1, p3, p3}, Lsl;-><init>([B[B)V

    iput-object p1, p0, Lmbk;->d:Ljava/lang/Object;

    new-instance p1, Ljava/lang/Object;

    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lmbk;->e:Ljava/lang/Object;

    new-instance p1, Ljava/util/LinkedHashMap;

    .line 123
    invoke-direct {p1}, Ljava/util/LinkedHashMap;-><init>()V

    iput-object p1, p0, Lmbk;->b:Ljava/lang/Object;

    new-instance p1, Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 124
    invoke-direct {p1}, Ljava/util/concurrent/CopyOnWriteArrayList;-><init>()V

    iput-object p1, p0, Lmbk;->a:Ljava/lang/Object;

    new-instance p1, Lms;

    const/4 p3, 0x7

    invoke-direct {p1, p0, p3}, Lms;-><init>(Ljava/lang/Object;I)V

    const/4 p0, 0x2

    .line 125
    invoke-virtual {p2, p0, p1}, Laik;->a(ILjava/lang/Runnable;)V

    return-void
.end method

.method public constructor <init>(Lzpm;Lzb;Laih;Laef;Ljz;)V
    .locals 1

    .line 95
    const-string v0, "threads"

    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "quirks"

    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "strictMode"

    invoke-static {p5, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lmbk;->e:Ljava/lang/Object;

    iput-object p2, p0, Lmbk;->c:Ljava/lang/Object;

    iput-object p3, p0, Lmbk;->a:Ljava/lang/Object;

    iput-object p4, p0, Lmbk;->d:Ljava/lang/Object;

    iput-object p5, p0, Lmbk;->b:Ljava/lang/Object;

    return-void
.end method

.method private static B(Ljava/lang/String;)Ljava/lang/String;
    .locals 2

    .line 1
    const-string v0, "Invalid collection uri."

    .line 2
    .line 3
    :try_start_0
    new-instance v1, Ljava/net/URI;

    .line 4
    .line 5
    invoke-direct {v1, p0}, Ljava/net/URI;-><init>(Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/net/URISyntaxException; {:try_start_0 .. :try_end_0} :catch_0

    .line 6
    .line 7
    .line 8
    invoke-virtual {v1}, Ljava/net/URI;->getRawPath()Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    if-eqz p0, :cond_0

    .line 13
    .line 14
    return-object p0

    .line 15
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 16
    .line 17
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    throw p0

    .line 21
    :catch_0
    move-exception p0

    .line 22
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 23
    .line 24
    invoke-direct {v1, v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 25
    .line 26
    .line 27
    throw v1
.end method

.method private final C(Ljava/io/File;)Z
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    :try_start_0
    iget-object p0, p0, Lmbk;->e:Ljava/lang/Object;

    .line 3
    .line 4
    invoke-virtual {p1}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 5
    .line 6
    .line 7
    move-result-object v1
    :try_end_0
    .catch Ljava/security/GeneralSecurityException; {:try_start_0 .. :try_end_0} :catch_3

    .line 8
    :try_start_1
    invoke-static {v1}, Lfhf;->aj(Ljava/lang/String;)[[Ljava/security/cert/X509Certificate;

    .line 9
    .line 10
    .line 11
    move-result-object v1
    :try_end_1
    .catch Ldll; {:try_start_1 .. :try_end_1} :catch_2
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0
    .catch Ljava/security/GeneralSecurityException; {:try_start_1 .. :try_end_1} :catch_3

    .line 12
    :try_start_2
    array-length v2, v1

    .line 13
    const/4 v3, 0x1

    .line 14
    if-ne v2, v3, :cond_1

    .line 15
    .line 16
    aget-object v1, v1, v0

    .line 17
    .line 18
    aget-object v1, v1, v0

    .line 19
    .line 20
    const-string v2, "SHA-256"

    .line 21
    .line 22
    invoke-static {v2}, Ljava/security/MessageDigest;->getInstance(Ljava/lang/String;)Ljava/security/MessageDigest;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    invoke-virtual {v1}, Ljava/security/cert/X509Certificate;->getEncoded()[B

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    invoke-virtual {v2, v1}, Ljava/security/MessageDigest;->digest([B)[B

    .line 31
    .line 32
    .line 33
    move-result-object v1

    .line 34
    move-object v2, p0

    .line 35
    check-cast v2, Llqq;

    .line 36
    .line 37
    iget-object v2, v2, Llqq;->d:[B

    .line 38
    .line 39
    invoke-static {v2, v1}, Ljava/util/Arrays;->equals([B[B)Z

    .line 40
    .line 41
    .line 42
    move-result v2

    .line 43
    if-nez v2, :cond_0

    .line 44
    .line 45
    const-string v2, "user"

    .line 46
    .line 47
    sget-object v4, Landroid/os/Build;->TYPE:Ljava/lang/String;

    .line 48
    .line 49
    invoke-virtual {v2, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 50
    .line 51
    .line 52
    move-result v2

    .line 53
    if-nez v2, :cond_2

    .line 54
    .line 55
    check-cast p0, Llqq;

    .line 56
    .line 57
    iget-object p0, p0, Llqq;->c:[B

    .line 58
    .line 59
    invoke-static {p0, v1}, Ljava/util/Arrays;->equals([B[B)Z

    .line 60
    .line 61
    .line 62
    move-result p0

    .line 63
    if-eqz p0, :cond_2

    .line 64
    .line 65
    :cond_0
    move v0, v3

    .line 66
    goto :goto_1

    .line 67
    :cond_1
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 68
    .line 69
    const-string v1, "APK has more than one signature."

    .line 70
    .line 71
    invoke-direct {p0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    throw p0

    .line 75
    :catch_0
    move-exception p0

    .line 76
    goto :goto_0

    .line 77
    :catch_1
    move-exception p0

    .line 78
    :goto_0
    new-instance v1, Ljava/security/GeneralSecurityException;

    .line 79
    .line 80
    const-string v2, "Failed to verify signatures"

    .line 81
    .line 82
    invoke-direct {v1, v2, p0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 83
    .line 84
    .line 85
    throw v1

    .line 86
    :catch_2
    move-exception p0

    .line 87
    new-instance v1, Ljava/security/GeneralSecurityException;

    .line 88
    .line 89
    const-string v2, "Package is not signed"

    .line 90
    .line 91
    invoke-direct {v1, v2, p0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 92
    .line 93
    .line 94
    throw v1
    :try_end_2
    .catch Ljava/security/GeneralSecurityException; {:try_start_2 .. :try_end_2} :catch_3

    .line 95
    :catch_3
    move-exception p0

    .line 96
    invoke-virtual {p1}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 97
    .line 98
    .line 99
    move-result-object p1

    .line 100
    new-instance v1, Ljava/lang/StringBuilder;

    .line 101
    .line 102
    const-string v2, "APK at "

    .line 103
    .line 104
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 105
    .line 106
    .line 107
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 108
    .line 109
    .line 110
    const-string p1, " failed signature verification"

    .line 111
    .line 112
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 113
    .line 114
    .line 115
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 116
    .line 117
    .line 118
    move-result-object p1

    .line 119
    const-string v1, "DG"

    .line 120
    .line 121
    invoke-static {v1, p1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 122
    .line 123
    .line 124
    :cond_2
    :goto_1
    return v0
.end method

.method public static synthetic b(Landroid/os/IBinder;Landroid/os/IBinder$DeathRecipient;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    :try_start_0
    invoke-interface {p0, p1, v0}, Landroid/os/IBinder;->unlinkToDeath(Landroid/os/IBinder$DeathRecipient;I)Z
    :try_end_0
    .catch Ljava/util/NoSuchElementException; {:try_start_0 .. :try_end_0} :catch_0

    .line 3
    .line 4
    .line 5
    :catch_0
    return-void
.end method

.method public static declared-synchronized f(Landroid/content/Context;Llqw;)Lmbk;
    .locals 8

    .line 1
    const-class v1, Lmbk;

    .line 2
    .line 3
    monitor-enter v1

    .line 4
    :try_start_0
    sget-object v0, Lmbk;->f:Ljava/lang/ref/SoftReference;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {v0}, Ljava/lang/ref/SoftReference;->get()Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    check-cast v0, Lmbk;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 13
    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    monitor-exit v1

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    :try_start_1
    new-instance v2, Lmbk;

    .line 19
    .line 20
    new-instance v4, Lnyp;

    .line 21
    .line 22
    const/4 v0, 0x0

    .line 23
    invoke-direct {v4, p0, v0, v0}, Lnyp;-><init>(Landroid/content/Context;[B[B)V

    .line 24
    .line 25
    .line 26
    sget-object v3, Lkpp;->b:Lkpp;

    .line 27
    .line 28
    if-nez v3, :cond_1

    .line 29
    .line 30
    new-instance v3, Lkpp;

    .line 31
    .line 32
    invoke-direct {v3, v0}, Lkpp;-><init>([C)V

    .line 33
    .line 34
    .line 35
    sput-object v3, Lkpp;->b:Lkpp;

    .line 36
    .line 37
    :cond_1
    sget-object v5, Lkpp;->b:Lkpp;

    .line 38
    .line 39
    new-instance v6, Llqq;

    .line 40
    .line 41
    invoke-direct {v6}, Llqq;-><init>()V

    .line 42
    .line 43
    .line 44
    move-object v3, p0

    .line 45
    move-object v7, p1

    .line 46
    invoke-direct/range {v2 .. v7}, Lmbk;-><init>(Landroid/content/Context;Lnyp;Lkpp;Llqp;Llqw;)V

    .line 47
    .line 48
    .line 49
    new-instance p0, Ljava/lang/ref/SoftReference;

    .line 50
    .line 51
    invoke-direct {p0, v2}, Ljava/lang/ref/SoftReference;-><init>(Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    sput-object p0, Lmbk;->f:Ljava/lang/ref/SoftReference;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 55
    .line 56
    monitor-exit v1

    .line 57
    move-object v0, v2

    .line 58
    :goto_0
    return-object v0

    .line 59
    :goto_1
    :try_start_2
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 60
    throw p0

    .line 61
    :catchall_0
    move-exception v0

    .line 62
    move-object p0, v0

    .line 63
    goto :goto_1
.end method

.method public static q(Llrb;Llna;Llhc;)V
    .locals 0

    .line 1
    :try_start_0
    invoke-interface {p0, p1}, Llrb;->a(Llna;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0
    :try_end_0
    .catch Lljf; {:try_start_0 .. :try_end_0} :catch_0

    .line 5
    invoke-virtual {p2, p0}, Llhc;->l(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :catch_0
    move-exception p0

    .line 10
    invoke-virtual {p2, p0}, Llhc;->k(Ljava/lang/Exception;)V

    .line 11
    .line 12
    .line 13
    :goto_0
    return-void
.end method


# virtual methods
.method public final declared-synchronized A(Llqs;Landroid/os/Parcelable;Ljava/io/FileInputStream;)Lnyp;
    .locals 16

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    monitor-enter p0

    .line 6
    :try_start_0
    invoke-virtual/range {p0 .. p1}, Lmbk;->e(Llqs;)Z

    .line 7
    .line 8
    .line 9
    move-result v2

    .line 10
    const/4 v3, 0x0

    .line 11
    if-nez v2, :cond_d

    .line 12
    .line 13
    iget-object v2, v1, Lmbk;->a:Ljava/lang/Object;

    .line 14
    .line 15
    invoke-static {}, Ljava/util/UUID;->randomUUID()Ljava/util/UUID;

    .line 16
    .line 17
    .line 18
    move-result-object v4

    .line 19
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object v4

    .line 23
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object v4

    .line 27
    new-instance v5, Ljava/io/File;

    .line 28
    .line 29
    sget-object v6, Lmbm;->a:Lkvl;

    .line 30
    .line 31
    move-object v6, v2

    .line 32
    check-cast v6, Lnyp;

    .line 33
    .line 34
    invoke-virtual {v6}, Lnyp;->q()Ljava/io/File;

    .line 35
    .line 36
    .line 37
    move-result-object v6

    .line 38
    sget v7, Lmbp;->a:I

    .line 39
    .line 40
    const-string v7, ".apk"

    .line 41
    .line 42
    invoke-virtual {v4, v7}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object v4

    .line 46
    invoke-static {v6, v4}, Lkvl;->k(Ljava/io/File;Ljava/lang/String;)Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object v4

    .line 50
    invoke-direct {v5, v4}, Ljava/io/File;-><init>(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_9

    .line 51
    .line 52
    .line 53
    :try_start_1
    new-instance v4, Ljava/io/FileOutputStream;

    .line 54
    .line 55
    invoke-direct {v4, v5}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_8

    .line 56
    .line 57
    .line 58
    :try_start_2
    invoke-virtual/range {p3 .. p3}, Ljava/io/FileInputStream;->getChannel()Ljava/nio/channels/FileChannel;

    .line 59
    .line 60
    .line 61
    move-result-object v6

    .line 62
    invoke-static {v6}, Lj$/nio/channels/DesugarChannels;->convertMaybeLegacyFileChannelFromLibrary(Ljava/nio/channels/FileChannel;)Ljava/nio/channels/FileChannel;

    .line 63
    .line 64
    .line 65
    move-result-object v7
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_6

    .line 66
    :try_start_3
    invoke-virtual {v4}, Ljava/io/FileOutputStream;->getChannel()Ljava/nio/channels/FileChannel;

    .line 67
    .line 68
    .line 69
    move-result-object v6

    .line 70
    invoke-static {v6}, Lj$/nio/channels/DesugarChannels;->convertMaybeLegacyFileChannelFromLibrary(Ljava/nio/channels/FileChannel;)Ljava/nio/channels/FileChannel;

    .line 71
    .line 72
    .line 73
    move-result-object v6
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_4

    .line 74
    :try_start_4
    invoke-virtual {v7}, Ljava/nio/channels/FileChannel;->size()J

    .line 75
    .line 76
    .line 77
    move-result-wide v10

    .line 78
    const-wide/16 v8, 0x0

    .line 79
    .line 80
    invoke-virtual/range {v6 .. v11}, Ljava/nio/channels/FileChannel;->transferFrom(Ljava/nio/channels/ReadableByteChannel;JJ)J
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 81
    .line 82
    .line 83
    if-eqz v6, :cond_0

    .line 84
    .line 85
    :try_start_5
    invoke-virtual {v6}, Ljava/nio/channels/FileChannel;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_4

    .line 86
    .line 87
    .line 88
    :cond_0
    if-eqz v7, :cond_1

    .line 89
    .line 90
    :try_start_6
    invoke-virtual {v7}, Ljava/nio/channels/FileChannel;->close()V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_6

    .line 91
    .line 92
    .line 93
    :cond_1
    :try_start_7
    invoke-virtual {v4}, Ljava/io/FileOutputStream;->close()V

    .line 94
    .line 95
    .line 96
    move-object v4, v2

    .line 97
    check-cast v4, Lnyp;

    .line 98
    .line 99
    iget-object v4, v4, Lnyp;->b:Ljava/lang/Object;

    .line 100
    .line 101
    monitor-enter v4
    :try_end_7
    .catch Ljava/lang/Exception; {:try_start_7 .. :try_end_7} :catch_1
    .catchall {:try_start_7 .. :try_end_7} :catchall_8

    .line 102
    :try_start_8
    move-object v6, v2

    .line 103
    check-cast v6, Lnyp;

    .line 104
    .line 105
    invoke-virtual {v6}, Lnyp;->n()Llqn;

    .line 106
    .line 107
    .line 108
    move-result-object v6

    .line 109
    invoke-virtual {v6}, Llqn;->a()Ljava/io/File;

    .line 110
    .line 111
    .line 112
    move-result-object v7

    .line 113
    invoke-interface {v4, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 114
    .line 115
    .line 116
    invoke-virtual {v6}, Llqn;->a()Ljava/io/File;

    .line 117
    .line 118
    .line 119
    move-result-object v7

    .line 120
    invoke-virtual {v7}, Ljava/io/File;->exists()Z

    .line 121
    .line 122
    .line 123
    move-result v8

    .line 124
    if-nez v8, :cond_2

    .line 125
    .line 126
    invoke-virtual {v7}, Ljava/io/File;->mkdirs()Z

    .line 127
    .line 128
    .line 129
    move-result v7

    .line 130
    if-eqz v7, :cond_a

    .line 131
    .line 132
    :cond_2
    iget-object v7, v6, Llqn;->b:Ljava/io/File;

    .line 133
    .line 134
    invoke-virtual {v7}, Ljava/io/File;->exists()Z

    .line 135
    .line 136
    .line 137
    move-result v8

    .line 138
    if-nez v8, :cond_3

    .line 139
    .line 140
    invoke-virtual {v7}, Ljava/io/File;->mkdirs()Z

    .line 141
    .line 142
    .line 143
    move-result v7
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_0

    .line 144
    if-eqz v7, :cond_a

    .line 145
    .line 146
    :cond_3
    :try_start_9
    iget-object v7, v6, Llqn;->c:Ljava/io/File;

    .line 147
    .line 148
    invoke-virtual {v7}, Ljava/io/File;->exists()Z

    .line 149
    .line 150
    .line 151
    move-result v8

    .line 152
    if-nez v8, :cond_4

    .line 153
    .line 154
    invoke-virtual {v7}, Ljava/io/File;->createNewFile()Z

    .line 155
    .line 156
    .line 157
    move-result v7
    :try_end_9
    .catch Ljava/io/IOException; {:try_start_9 .. :try_end_9} :catch_0
    .catchall {:try_start_9 .. :try_end_9} :catchall_0

    .line 158
    if-eqz v7, :cond_a

    .line 159
    .line 160
    :cond_4
    :try_start_a
    iget-object v7, v6, Llqn;->a:Ljava/io/File;

    .line 161
    .line 162
    invoke-static {v5, v7}, Lnyp;->s(Ljava/io/File;Ljava/io/File;)V

    .line 163
    .line 164
    .line 165
    iget-object v8, v0, Llqs;->a:Ljava/lang/String;

    .line 166
    .line 167
    move-object v9, v2

    .line 168
    check-cast v9, Lnyp;

    .line 169
    .line 170
    invoke-virtual {v9, v8}, Lnyp;->o(Ljava/lang/String;)Llqn;

    .line 171
    .line 172
    .line 173
    move-result-object v8

    .line 174
    invoke-virtual {v8}, Llqn;->a()Ljava/io/File;

    .line 175
    .line 176
    .line 177
    move-result-object v9

    .line 178
    invoke-virtual {v9}, Ljava/io/File;->exists()Z

    .line 179
    .line 180
    .line 181
    move-result v9

    .line 182
    if-eqz v9, :cond_5

    .line 183
    .line 184
    move-object v9, v2

    .line 185
    check-cast v9, Lnyp;

    .line 186
    .line 187
    invoke-virtual {v9}, Lnyp;->n()Llqn;

    .line 188
    .line 189
    .line 190
    move-result-object v9

    .line 191
    move-object v10, v2

    .line 192
    check-cast v10, Lnyp;

    .line 193
    .line 194
    iget-object v10, v10, Lnyp;->b:Ljava/lang/Object;

    .line 195
    .line 196
    invoke-virtual {v9}, Llqn;->a()Ljava/io/File;

    .line 197
    .line 198
    .line 199
    move-result-object v11

    .line 200
    invoke-interface {v10, v11}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 201
    .line 202
    .line 203
    invoke-virtual {v8}, Llqn;->a()Ljava/io/File;

    .line 204
    .line 205
    .line 206
    move-result-object v10

    .line 207
    invoke-virtual {v9}, Llqn;->a()Ljava/io/File;

    .line 208
    .line 209
    .line 210
    move-result-object v9

    .line 211
    invoke-static {v10, v9}, Lnyp;->s(Ljava/io/File;Ljava/io/File;)V

    .line 212
    .line 213
    .line 214
    :cond_5
    invoke-static {v6}, Lnyp;->u(Llqn;)V

    .line 215
    .line 216
    .line 217
    invoke-static {}, Llqe;->j()Z

    .line 218
    .line 219
    .line 220
    move-result v9

    .line 221
    if-eqz v9, :cond_6

    .line 222
    .line 223
    invoke-virtual {v7, v3, v3}, Ljava/io/File;->setWritable(ZZ)Z

    .line 224
    .line 225
    .line 226
    :cond_6
    invoke-virtual {v6}, Llqn;->a()Ljava/io/File;

    .line 227
    .line 228
    .line 229
    move-result-object v6

    .line 230
    invoke-virtual {v8}, Llqn;->a()Ljava/io/File;

    .line 231
    .line 232
    .line 233
    move-result-object v7

    .line 234
    invoke-static {v6, v7}, Lnyp;->s(Ljava/io/File;Ljava/io/File;)V

    .line 235
    .line 236
    .line 237
    move-object v6, v2

    .line 238
    check-cast v6, Lnyp;

    .line 239
    .line 240
    invoke-virtual {v6}, Lnyp;->q()Ljava/io/File;

    .line 241
    .line 242
    .line 243
    move-result-object v6

    .line 244
    invoke-virtual {v6}, Ljava/io/File;->list()[Ljava/lang/String;

    .line 245
    .line 246
    .line 247
    move-result-object v6

    .line 248
    invoke-static {v6}, Lwcs;->bb(Ljava/lang/Object;)V

    .line 249
    .line 250
    .line 251
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 252
    .line 253
    .line 254
    move-result-wide v7

    .line 255
    array-length v9, v6

    .line 256
    move v10, v3

    .line 257
    :goto_0
    if-ge v10, v9, :cond_9

    .line 258
    .line 259
    aget-object v11, v6, v10

    .line 260
    .line 261
    move-object v12, v2

    .line 262
    check-cast v12, Lnyp;

    .line 263
    .line 264
    invoke-virtual {v12, v11}, Lnyp;->o(Ljava/lang/String;)Llqn;

    .line 265
    .line 266
    .line 267
    move-result-object v11

    .line 268
    invoke-virtual {v11}, Llqn;->b()Z

    .line 269
    .line 270
    .line 271
    move-result v12

    .line 272
    if-eqz v12, :cond_8

    .line 273
    .line 274
    iget-object v12, v11, Llqn;->c:Ljava/io/File;

    .line 275
    .line 276
    invoke-virtual {v12}, Ljava/io/File;->exists()Z

    .line 277
    .line 278
    .line 279
    move-result v13

    .line 280
    if-eqz v13, :cond_7

    .line 281
    .line 282
    invoke-virtual {v12}, Ljava/io/File;->lastModified()J

    .line 283
    .line 284
    .line 285
    move-result-wide v12

    .line 286
    const-wide/32 v14, 0x48190800

    .line 287
    .line 288
    .line 289
    add-long/2addr v12, v14

    .line 290
    cmp-long v12, v7, v12

    .line 291
    .line 292
    if-ltz v12, :cond_8

    .line 293
    .line 294
    :cond_7
    invoke-static {v11}, Lnyp;->t(Llqn;)V
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_0

    .line 295
    .line 296
    .line 297
    :cond_8
    add-int/lit8 v10, v10, 0x1

    .line 298
    .line 299
    goto :goto_0

    .line 300
    :cond_9
    :try_start_b
    check-cast v2, Lnyp;

    .line 301
    .line 302
    invoke-virtual {v2}, Lnyp;->r()V

    .line 303
    .line 304
    .line 305
    monitor-exit v4
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_1

    .line 306
    :try_start_c
    invoke-virtual {v5}, Ljava/io/File;->delete()Z

    .line 307
    .line 308
    .line 309
    iget-object v2, v1, Lmbk;->b:Ljava/lang/Object;

    .line 310
    .line 311
    sget-object v4, Llqv;->c:Llqv;

    .line 312
    .line 313
    check-cast v2, Llqw;

    .line 314
    .line 315
    const/4 v5, 0x6

    .line 316
    invoke-virtual {v2, v5, v4}, Llqw;->c(ILlqv;)V
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_9

    .line 317
    .line 318
    .line 319
    goto :goto_5

    .line 320
    :catch_0
    :cond_a
    :try_start_d
    new-instance v0, Llqm;

    .line 321
    .line 322
    const-string v3, "Failed to make directories for "

    .line 323
    .line 324
    const/16 v7, 0x2e

    .line 325
    .line 326
    invoke-static {v7, v6, v3}, Ldkc;->e(BLjava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    .line 327
    .line 328
    .line 329
    move-result-object v3

    .line 330
    invoke-direct {v0, v3}, Llqm;-><init>(Ljava/lang/String;)V

    .line 331
    .line 332
    .line 333
    throw v0
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_0

    .line 334
    :catchall_0
    move-exception v0

    .line 335
    :try_start_e
    check-cast v2, Lnyp;

    .line 336
    .line 337
    invoke-virtual {v2}, Lnyp;->r()V

    .line 338
    .line 339
    .line 340
    throw v0

    .line 341
    :goto_1
    monitor-exit v4
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_1

    .line 342
    :try_start_f
    throw v0
    :try_end_f
    .catch Ljava/lang/Exception; {:try_start_f .. :try_end_f} :catch_1
    .catchall {:try_start_f .. :try_end_f} :catchall_8

    .line 343
    :catchall_1
    move-exception v0

    .line 344
    goto :goto_1

    .line 345
    :catchall_2
    move-exception v0

    .line 346
    move-object v2, v0

    .line 347
    if-eqz v6, :cond_b

    .line 348
    .line 349
    :try_start_10
    invoke-virtual {v6}, Ljava/nio/channels/FileChannel;->close()V
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_3

    .line 350
    .line 351
    .line 352
    goto :goto_2

    .line 353
    :catchall_3
    move-exception v0

    .line 354
    :try_start_11
    invoke-virtual {v2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 355
    .line 356
    .line 357
    :cond_b
    :goto_2
    throw v2
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_4

    .line 358
    :catchall_4
    move-exception v0

    .line 359
    move-object v2, v0

    .line 360
    if-eqz v7, :cond_c

    .line 361
    .line 362
    :try_start_12
    invoke-virtual {v7}, Ljava/nio/channels/FileChannel;->close()V
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_5

    .line 363
    .line 364
    .line 365
    goto :goto_3

    .line 366
    :catchall_5
    move-exception v0

    .line 367
    :try_start_13
    invoke-virtual {v2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 368
    .line 369
    .line 370
    :cond_c
    :goto_3
    throw v2
    :try_end_13
    .catchall {:try_start_13 .. :try_end_13} :catchall_6

    .line 371
    :catchall_6
    move-exception v0

    .line 372
    move-object v2, v0

    .line 373
    :try_start_14
    invoke-virtual {v4}, Ljava/io/FileOutputStream;->close()V
    :try_end_14
    .catchall {:try_start_14 .. :try_end_14} :catchall_7

    .line 374
    .line 375
    .line 376
    goto :goto_4

    .line 377
    :catchall_7
    move-exception v0

    .line 378
    :try_start_15
    invoke-virtual {v2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 379
    .line 380
    .line 381
    :goto_4
    throw v2
    :try_end_15
    .catch Ljava/lang/Exception; {:try_start_15 .. :try_end_15} :catch_1
    .catchall {:try_start_15 .. :try_end_15} :catchall_8

    .line 382
    :catch_1
    move-exception v0

    .line 383
    :try_start_16
    new-instance v2, Llqt;

    .line 384
    .line 385
    invoke-direct {v2, v0}, Llqt;-><init>(Ljava/lang/Throwable;)V

    .line 386
    .line 387
    .line 388
    throw v2
    :try_end_16
    .catchall {:try_start_16 .. :try_end_16} :catchall_8

    .line 389
    :catchall_8
    move-exception v0

    .line 390
    :try_start_17
    invoke-virtual {v5}, Ljava/io/File;->delete()Z

    .line 391
    .line 392
    .line 393
    throw v0
    :try_end_17
    .catchall {:try_start_17 .. :try_end_17} :catchall_9

    .line 394
    :cond_d
    :goto_5
    :try_start_18
    iget-object v2, v1, Lmbk;->d:Ljava/lang/Object;

    .line 395
    .line 396
    check-cast v2, Lkpp;

    .line 397
    .line 398
    invoke-virtual {v2, v0}, Lkpp;->m(Llqs;)Ljava/lang/Class;

    .line 399
    .line 400
    .line 401
    move-result-object v2
    :try_end_18
    .catch Llqm; {:try_start_18 .. :try_end_18} :catch_5
    .catch Ljava/lang/ClassNotFoundException; {:try_start_18 .. :try_end_18} :catch_4
    .catchall {:try_start_18 .. :try_end_18} :catchall_9

    .line 402
    if-eqz v2, :cond_e

    .line 403
    .line 404
    :try_start_19
    iget-object v3, v1, Lmbk;->a:Ljava/lang/Object;

    .line 405
    .line 406
    iget-object v0, v0, Llqs;->a:Ljava/lang/String;

    .line 407
    .line 408
    check-cast v3, Lnyp;

    .line 409
    .line 410
    invoke-virtual {v3, v0}, Lnyp;->o(Ljava/lang/String;)Llqn;

    .line 411
    .line 412
    .line 413
    move-result-object v0

    .line 414
    invoke-static {v0}, Lnyp;->u(Llqn;)V
    :try_end_19
    .catch Llqm; {:try_start_19 .. :try_end_19} :catch_2
    .catch Ljava/lang/ClassNotFoundException; {:try_start_19 .. :try_end_19} :catch_4
    .catchall {:try_start_19 .. :try_end_19} :catchall_9

    .line 415
    .line 416
    .line 417
    goto :goto_6

    .line 418
    :cond_e
    :try_start_1a
    iget-object v2, v1, Lmbk;->a:Ljava/lang/Object;

    .line 419
    .line 420
    check-cast v2, Lnyp;

    .line 421
    .line 422
    invoke-virtual {v2, v0}, Lnyp;->p(Llqs;)Llqn;

    .line 423
    .line 424
    .line 425
    move-result-object v2

    .line 426
    if-eqz v2, :cond_11

    .line 427
    .line 428
    invoke-static {}, Llqe;->j()Z

    .line 429
    .line 430
    .line 431
    move-result v4

    .line 432
    if-eqz v4, :cond_f

    .line 433
    .line 434
    iget-object v4, v2, Llqn;->a:Ljava/io/File;

    .line 435
    .line 436
    invoke-virtual {v4, v3, v3}, Ljava/io/File;->setWritable(ZZ)Z

    .line 437
    .line 438
    .line 439
    :cond_f
    iget-object v3, v2, Llqn;->a:Ljava/io/File;

    .line 440
    .line 441
    invoke-direct {v1, v3}, Lmbk;->C(Ljava/io/File;)Z

    .line 442
    .line 443
    .line 444
    move-result v4

    .line 445
    if-eqz v4, :cond_10

    .line 446
    .line 447
    iget-object v4, v1, Lmbk;->b:Ljava/lang/Object;

    .line 448
    .line 449
    sget-object v5, Llqv;->c:Llqv;

    .line 450
    .line 451
    check-cast v4, Llqw;

    .line 452
    .line 453
    const/4 v6, 0x7

    .line 454
    invoke-virtual {v4, v6, v5}, Llqw;->c(ILlqv;)V
    :try_end_1a
    .catch Llqm; {:try_start_1a .. :try_end_1a} :catch_5
    .catch Ljava/lang/ClassNotFoundException; {:try_start_1a .. :try_end_1a} :catch_4
    .catchall {:try_start_1a .. :try_end_1a} :catchall_9

    .line 455
    .line 456
    .line 457
    :try_start_1b
    new-instance v4, Ldalvik/system/DexClassLoader;

    .line 458
    .line 459
    invoke-virtual {v3}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 460
    .line 461
    .line 462
    move-result-object v3

    .line 463
    iget-object v5, v2, Llqn;->b:Ljava/io/File;

    .line 464
    .line 465
    invoke-virtual {v5}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 466
    .line 467
    .line 468
    move-result-object v5

    .line 469
    iget-object v6, v1, Lmbk;->c:Ljava/lang/Object;

    .line 470
    .line 471
    check-cast v6, Landroid/content/Context;

    .line 472
    .line 473
    invoke-virtual {v6}, Landroid/content/Context;->getClassLoader()Ljava/lang/ClassLoader;

    .line 474
    .line 475
    .line 476
    move-result-object v6

    .line 477
    const/4 v7, 0x0

    .line 478
    invoke-direct {v4, v3, v5, v7, v6}, Ldalvik/system/DexClassLoader;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/ClassLoader;)V
    :try_end_1b
    .catch Ljava/lang/SecurityException; {:try_start_1b .. :try_end_1b} :catch_3
    .catch Llqm; {:try_start_1b .. :try_end_1b} :catch_5
    .catch Ljava/lang/ClassNotFoundException; {:try_start_1b .. :try_end_1b} :catch_4
    .catchall {:try_start_1b .. :try_end_1b} :catchall_9

    .line 479
    .line 480
    .line 481
    :try_start_1c
    iget-object v2, v1, Lmbk;->b:Ljava/lang/Object;

    .line 482
    .line 483
    sget-object v3, Llqv;->c:Llqv;

    .line 484
    .line 485
    check-cast v2, Llqw;

    .line 486
    .line 487
    const/16 v5, 0x8

    .line 488
    .line 489
    invoke-virtual {v2, v5, v3}, Llqw;->c(ILlqv;)V

    .line 490
    .line 491
    .line 492
    const-string v2, "com.google.ccc.abuse.droidguard.DroidGuard"

    .line 493
    .line 494
    invoke-virtual {v4, v2}, Ldalvik/system/DexClassLoader;->loadClass(Ljava/lang/String;)Ljava/lang/Class;

    .line 495
    .line 496
    .line 497
    move-result-object v2

    .line 498
    iget-object v3, v1, Lmbk;->d:Ljava/lang/Object;

    .line 499
    .line 500
    check-cast v3, Lkpp;

    .line 501
    .line 502
    iget-object v3, v3, Lkpp;->a:Ljava/lang/Object;

    .line 503
    .line 504
    invoke-interface {v3, v0, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_1c
    .catch Llqm; {:try_start_1c .. :try_end_1c} :catch_5
    .catch Ljava/lang/ClassNotFoundException; {:try_start_1c .. :try_end_1c} :catch_4
    .catchall {:try_start_1c .. :try_end_1c} :catchall_9

    .line 505
    .line 506
    .line 507
    :catch_2
    :goto_6
    :try_start_1d
    iget-object v0, v1, Lmbk;->b:Ljava/lang/Object;

    .line 508
    .line 509
    sget-object v3, Llqv;->c:Llqv;

    .line 510
    .line 511
    check-cast v0, Llqw;

    .line 512
    .line 513
    const/16 v4, 0x9

    .line 514
    .line 515
    invoke-virtual {v0, v4, v3}, Llqw;->c(ILlqv;)V

    .line 516
    .line 517
    .line 518
    iget-object v0, v1, Lmbk;->c:Ljava/lang/Object;

    .line 519
    .line 520
    new-instance v3, Lnyp;

    .line 521
    .line 522
    check-cast v0, Landroid/content/Context;

    .line 523
    .line 524
    move-object/from16 v4, p2

    .line 525
    .line 526
    invoke-direct {v3, v2, v0, v4}, Lnyp;-><init>(Ljava/lang/Class;Landroid/content/Context;Landroid/os/Parcelable;)V
    :try_end_1d
    .catchall {:try_start_1d .. :try_end_1d} :catchall_9

    .line 527
    .line 528
    .line 529
    monitor-exit p0

    .line 530
    return-object v3

    .line 531
    :catch_3
    move-exception v0

    .line 532
    :try_start_1e
    const-string v3, "DG"

    .line 533
    .line 534
    iget-object v2, v2, Llqn;->a:Ljava/io/File;

    .line 535
    .line 536
    invoke-virtual {v2}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 537
    .line 538
    .line 539
    move-result-object v2

    .line 540
    const-string v4, "Failed to load APK at "

    .line 541
    .line 542
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 543
    .line 544
    .line 545
    move-result-object v2

    .line 546
    invoke-virtual {v4, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 547
    .line 548
    .line 549
    move-result-object v2

    .line 550
    invoke-static {v3, v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 551
    .line 552
    .line 553
    new-instance v2, Ljava/lang/ClassNotFoundException;

    .line 554
    .line 555
    const-string v3, "Failed to create ClassLoader"

    .line 556
    .line 557
    invoke-direct {v2, v3, v0}, Ljava/lang/ClassNotFoundException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 558
    .line 559
    .line 560
    throw v2

    .line 561
    :cond_10
    invoke-static {v2}, Lnyp;->t(Llqn;)V

    .line 562
    .line 563
    .line 564
    new-instance v0, Ljava/lang/ClassNotFoundException;

    .line 565
    .line 566
    const-string v2, "APK signature verification failed"

    .line 567
    .line 568
    invoke-direct {v0, v2}, Ljava/lang/ClassNotFoundException;-><init>(Ljava/lang/String;)V

    .line 569
    .line 570
    .line 571
    throw v0

    .line 572
    :cond_11
    new-instance v2, Llqr;

    .line 573
    .line 574
    iget-object v0, v0, Llqs;->a:Ljava/lang/String;

    .line 575
    .line 576
    const-string v3, "VM key "

    .line 577
    .line 578
    const-string v4, " not found in the cache"

    .line 579
    .line 580
    invoke-static {v0, v3, v4}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 581
    .line 582
    .line 583
    move-result-object v0

    .line 584
    invoke-direct {v2, v0}, Llqr;-><init>(Ljava/lang/String;)V

    .line 585
    .line 586
    .line 587
    throw v2
    :try_end_1e
    .catch Llqm; {:try_start_1e .. :try_end_1e} :catch_5
    .catch Ljava/lang/ClassNotFoundException; {:try_start_1e .. :try_end_1e} :catch_4
    .catchall {:try_start_1e .. :try_end_1e} :catchall_9

    .line 588
    :catch_4
    move-exception v0

    .line 589
    :try_start_1f
    new-instance v2, Llqr;

    .line 590
    .line 591
    const-string v3, "Couldn\'t load VM class"

    .line 592
    .line 593
    invoke-direct {v2, v3, v0}, Llqr;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 594
    .line 595
    .line 596
    throw v2

    .line 597
    :catch_5
    move-exception v0

    .line 598
    new-instance v2, Llqr;

    .line 599
    .line 600
    const-string v3, "Exception in VM cache lookup"

    .line 601
    .line 602
    invoke-direct {v2, v3, v0}, Llqr;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 603
    .line 604
    .line 605
    throw v2

    .line 606
    :goto_7
    monitor-exit p0
    :try_end_1f
    .catchall {:try_start_1f .. :try_end_1f} :catchall_9

    .line 607
    throw v0

    .line 608
    :catchall_9
    move-exception v0

    .line 609
    goto :goto_7
.end method

.method public final a(Ljava/lang/String;Llxp;[BZ)I
    .locals 16

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    move-object/from16 v2, p3

    .line 6
    .line 7
    new-instance v3, Lyco;

    .line 8
    .line 9
    invoke-direct {v3}, Lyco;-><init>()V

    .line 10
    .line 11
    .line 12
    new-instance v4, Lmbi;

    .line 13
    .line 14
    invoke-direct {v4, v1, v3}, Lmbi;-><init>(Lmbk;Lyco;)V

    .line 15
    .line 16
    .line 17
    invoke-static {v0}, Landroid/net/Uri;->encode(Ljava/lang/String;)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v5

    .line 21
    new-instance v6, Landroid/content/Intent;

    .line 22
    .line 23
    invoke-direct {v6}, Landroid/content/Intent;-><init>()V

    .line 24
    .line 25
    .line 26
    iget-object v7, v1, Lmbk;->a:Ljava/lang/Object;

    .line 27
    .line 28
    check-cast v7, Landroid/content/Context;

    .line 29
    .line 30
    invoke-virtual {v7}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v8

    .line 34
    const-string v9, "com.google.android.gms"

    .line 35
    .line 36
    invoke-virtual {v9, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 37
    .line 38
    .line 39
    move-result v8

    .line 40
    const/4 v10, 0x1

    .line 41
    const/4 v11, 0x0

    .line 42
    const/4 v12, 0x2

    .line 43
    if-eqz v8, :cond_0

    .line 44
    .line 45
    iget-object v5, v1, Lmbk;->b:Ljava/lang/Object;

    .line 46
    .line 47
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    .line 48
    .line 49
    .line 50
    move-result v8

    .line 51
    if-nez v8, :cond_f

    .line 52
    .line 53
    invoke-interface {v5, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v5

    .line 57
    check-cast v5, Lltz;

    .line 58
    .line 59
    iget-object v5, v5, Lltz;->a:Ljava/lang/String;

    .line 60
    .line 61
    invoke-static {v5}, Lmbg;->d(Ljava/lang/String;)Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v5

    .line 65
    new-array v8, v10, [Ljava/lang/Object;

    .line 66
    .line 67
    aput-object v5, v8, v11

    .line 68
    .line 69
    const-string v5, "com.google.android.gms.learning.%s.COMPUTATION_RESULT"

    .line 70
    .line 71
    invoke-static {v5, v8}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    move-result-object v5

    .line 75
    invoke-virtual {v6, v5}, Landroid/content/Intent;->setAction(Ljava/lang/String;)Landroid/content/Intent;

    .line 76
    .line 77
    .line 78
    move-result-object v5

    .line 79
    new-instance v8, Landroid/content/ComponentName;

    .line 80
    .line 81
    const-string v13, "com.google.android.gms.chimera.GmsInternalBoundBrokerService"

    .line 82
    .line 83
    invoke-direct {v8, v9, v13}, Landroid/content/ComponentName;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    invoke-virtual {v5, v8}, Landroid/content/Intent;->setComponent(Landroid/content/ComponentName;)Landroid/content/Intent;

    .line 87
    .line 88
    .line 89
    goto :goto_0

    .line 90
    :cond_0
    invoke-virtual {v7}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    move-result-object v8

    .line 94
    invoke-virtual {v6, v8}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;

    .line 95
    .line 96
    .line 97
    move-result-object v8

    .line 98
    const-string v9, "com.google.android.gms.learning.COMPUTATION_RESULT"

    .line 99
    .line 100
    invoke-virtual {v8, v9}, Landroid/content/Intent;->setAction(Ljava/lang/String;)Landroid/content/Intent;

    .line 101
    .line 102
    .line 103
    move-result-object v8

    .line 104
    new-instance v9, Landroid/net/Uri$Builder;

    .line 105
    .line 106
    invoke-direct {v9}, Landroid/net/Uri$Builder;-><init>()V

    .line 107
    .line 108
    .line 109
    const-string v13, "app"

    .line 110
    .line 111
    invoke-virtual {v9, v13}, Landroid/net/Uri$Builder;->scheme(Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 112
    .line 113
    .line 114
    move-result-object v9

    .line 115
    invoke-virtual {v7}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 116
    .line 117
    .line 118
    move-result-object v13

    .line 119
    invoke-virtual {v9, v13}, Landroid/net/Uri$Builder;->authority(Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 120
    .line 121
    .line 122
    move-result-object v9

    .line 123
    invoke-virtual {v9, v5}, Landroid/net/Uri$Builder;->path(Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 124
    .line 125
    .line 126
    move-result-object v5

    .line 127
    invoke-virtual {v5}, Landroid/net/Uri$Builder;->build()Landroid/net/Uri;

    .line 128
    .line 129
    .line 130
    move-result-object v5

    .line 131
    invoke-virtual {v8, v5}, Landroid/content/Intent;->setData(Landroid/net/Uri;)Landroid/content/Intent;

    .line 132
    .line 133
    .line 134
    :goto_0
    invoke-virtual {v7}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 135
    .line 136
    .line 137
    move-result-object v5

    .line 138
    const/4 v7, 0x0

    .line 139
    :try_start_0
    invoke-virtual {v5, v6, v4, v10}, Landroid/content/Context;->bindService(Landroid/content/Intent;Landroid/content/ServiceConnection;I)Z

    .line 140
    .line 141
    .line 142
    move-result v6

    .line 143
    if-nez v6, :cond_1

    .line 144
    .line 145
    iget-object v0, v1, Lmbk;->c:Ljava/lang/Object;

    .line 146
    .line 147
    sget-object v2, Lufj;->dv:Lufj;

    .line 148
    .line 149
    invoke-interface {v0, v2}, Llug;->e(Lufj;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 150
    .line 151
    .line 152
    goto/16 :goto_d

    .line 153
    .line 154
    :cond_1
    :try_start_1
    iget-object v6, v1, Lmbk;->d:Ljava/lang/Object;

    .line 155
    .line 156
    invoke-interface {v6}, Llty;->R()J

    .line 157
    .line 158
    .line 159
    move-result-wide v8

    .line 160
    sget-object v6, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 161
    .line 162
    invoke-virtual {v3, v8, v9, v6}, Lxzq;->s(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;

    .line 163
    .line 164
    .line 165
    move-result-object v3

    .line 166
    check-cast v3, Landroid/os/IBinder;
    :try_end_1
    .catch Ljava/util/concurrent/TimeoutException; {:try_start_1 .. :try_end_1} :catch_b
    .catch Ljava/lang/InterruptedException; {:try_start_1 .. :try_end_1} :catch_a
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_1 .. :try_end_1} :catch_c
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 167
    .line 168
    if-nez v3, :cond_2

    .line 169
    .line 170
    move-object v6, v7

    .line 171
    goto :goto_1

    .line 172
    :cond_2
    :try_start_2
    const-string v6, "com.google.android.gms.learning.internal.training.IInAppResultHandler"

    .line 173
    .line 174
    invoke-interface {v3, v6}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 175
    .line 176
    .line 177
    move-result-object v6

    .line 178
    instance-of v8, v6, Llzk;

    .line 179
    .line 180
    if-eqz v8, :cond_3

    .line 181
    .line 182
    check-cast v6, Llzk;

    .line 183
    .line 184
    goto :goto_1

    .line 185
    :cond_3
    new-instance v6, Llzi;

    .line 186
    .line 187
    invoke-direct {v6, v3}, Llzi;-><init>(Landroid/os/IBinder;)V

    .line 188
    .line 189
    .line 190
    :goto_1
    new-instance v8, Lyco;

    .line 191
    .line 192
    invoke-direct {v8}, Lyco;-><init>()V

    .line 193
    .line 194
    .line 195
    new-instance v9, Lmbj;

    .line 196
    .line 197
    invoke-direct {v9, v1, v8}, Lmbj;-><init>(Lmbk;Lyco;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 198
    .line 199
    .line 200
    :try_start_3
    new-instance v13, Lmbh;

    .line 201
    .line 202
    invoke-direct {v13, v1, v8}, Lmbh;-><init>(Lmbk;Lyco;)V

    .line 203
    .line 204
    .line 205
    invoke-interface {v3, v13, v11}, Landroid/os/IBinder;->linkToDeath(Landroid/os/IBinder$DeathRecipient;I)V

    .line 206
    .line 207
    .line 208
    new-instance v14, Llxj;

    .line 209
    .line 210
    const/4 v15, 0x4

    .line 211
    invoke-direct {v14, v3, v13, v15, v7}, Llxj;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    :try_end_3
    .catch Landroid/os/RemoteException; {:try_start_3 .. :try_end_3} :catch_9
    .catch Ljava/lang/InterruptedException; {:try_start_3 .. :try_end_3} :catch_8
    .catch Ljava/util/concurrent/TimeoutException; {:try_start_3 .. :try_end_3} :catch_7
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_3 .. :try_end_3} :catch_6
    .catch Ljava/lang/IllegalStateException; {:try_start_3 .. :try_end_3} :catch_5
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 212
    .line 213
    .line 214
    :try_start_4
    invoke-interface {v6}, Llzk;->e()I

    .line 215
    .line 216
    .line 217
    move-result v3

    .line 218
    const/4 v13, 0x3

    .line 219
    if-lez v3, :cond_b

    .line 220
    .line 221
    invoke-virtual/range {p2 .. p2}, Llxp;->b()I

    .line 222
    .line 223
    .line 224
    move-result v3

    .line 225
    add-int/lit8 v3, v3, -0x1

    .line 226
    .line 227
    const v7, 0x7fffffff

    .line 228
    .line 229
    .line 230
    if-eqz v3, :cond_8

    .line 231
    .line 232
    invoke-virtual/range {p2 .. p2}, Llxp;->c()Lufi;

    .line 233
    .line 234
    .line 235
    move-result-object v3

    .line 236
    new-instance v11, Llud;

    .line 237
    .line 238
    invoke-direct {v11}, Llud;-><init>()V

    .line 239
    .line 240
    .line 241
    iput v7, v11, Llud;->a:I

    .line 242
    .line 243
    invoke-virtual {v11, v0}, Llud;->e(Ljava/lang/String;)V

    .line 244
    .line 245
    .line 246
    iget-object v0, v3, Lufi;->f:Lufl;

    .line 247
    .line 248
    if-nez v0, :cond_4

    .line 249
    .line 250
    sget-object v0, Lufl;->a:Lufl;

    .line 251
    .line 252
    :cond_4
    invoke-static {v0}, Llqe;->b(Lufl;)Llui;

    .line 253
    .line 254
    .line 255
    move-result-object v0

    .line 256
    iput-object v0, v11, Llud;->f:Llui;

    .line 257
    .line 258
    invoke-virtual {v11, v2}, Llud;->b([B)V

    .line 259
    .line 260
    .line 261
    iget-object v0, v3, Lufi;->h:Laaxu;

    .line 262
    .line 263
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 264
    .line 265
    .line 266
    move-result v0

    .line 267
    if-eqz v0, :cond_5

    .line 268
    .line 269
    iget-object v0, v3, Lufi;->c:Ljava/lang/String;

    .line 270
    .line 271
    invoke-static {v0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 272
    .line 273
    .line 274
    move-result-object v0

    .line 275
    iget-object v2, v3, Lufi;->g:Ljava/lang/String;

    .line 276
    .line 277
    invoke-static {v2}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 278
    .line 279
    .line 280
    move-result-object v2

    .line 281
    iget-object v3, v3, Lufi;->e:Ljava/lang/String;

    .line 282
    .line 283
    invoke-static {v3}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 284
    .line 285
    .line 286
    move-result-object v3

    .line 287
    invoke-virtual {v11, v0, v2, v3}, Llud;->d(Landroid/net/Uri;Landroid/net/Uri;Landroid/net/Uri;)V

    .line 288
    .line 289
    .line 290
    invoke-virtual {v11}, Llud;->a()Llue;

    .line 291
    .line 292
    .line 293
    move-result-object v0

    .line 294
    goto/16 :goto_4

    .line 295
    .line 296
    :cond_5
    new-instance v0, Ljava/util/HashMap;

    .line 297
    .line 298
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 299
    .line 300
    .line 301
    iget-object v2, v3, Lufi;->h:Laaxu;

    .line 302
    .line 303
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 304
    .line 305
    .line 306
    move-result-object v2

    .line 307
    :goto_2
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 308
    .line 309
    .line 310
    move-result v7

    .line 311
    if-eqz v7, :cond_6

    .line 312
    .line 313
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 314
    .line 315
    .line 316
    move-result-object v7

    .line 317
    check-cast v7, Lufh;

    .line 318
    .line 319
    iget-object v15, v7, Lufh;->b:Ljava/lang/String;

    .line 320
    .line 321
    iget-object v7, v7, Lufh;->c:Ljava/lang/String;

    .line 322
    .line 323
    invoke-static {v7}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 324
    .line 325
    .line 326
    move-result-object v7

    .line 327
    invoke-interface {v0, v15, v7}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 328
    .line 329
    .line 330
    goto :goto_2

    .line 331
    :cond_6
    iget-object v2, v3, Lufi;->c:Ljava/lang/String;

    .line 332
    .line 333
    invoke-static {v2}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 334
    .line 335
    .line 336
    move-result-object v2

    .line 337
    iget-object v3, v3, Lufi;->e:Ljava/lang/String;

    .line 338
    .line 339
    invoke-static {v3}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 340
    .line 341
    .line 342
    move-result-object v3

    .line 343
    invoke-static {v2}, Llue;->a(Landroid/net/Uri;)V

    .line 344
    .line 345
    .line 346
    invoke-interface {v0}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 347
    .line 348
    .line 349
    move-result-object v7

    .line 350
    invoke-interface {v7}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 351
    .line 352
    .line 353
    move-result-object v7

    .line 354
    :goto_3
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 355
    .line 356
    .line 357
    move-result v15

    .line 358
    if-eqz v15, :cond_7

    .line 359
    .line 360
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 361
    .line 362
    .line 363
    move-result-object v15

    .line 364
    check-cast v15, Landroid/net/Uri;

    .line 365
    .line 366
    invoke-static {v15}, Llue;->a(Landroid/net/Uri;)V

    .line 367
    .line 368
    .line 369
    goto :goto_3

    .line 370
    :cond_7
    invoke-static {v3}, Llue;->a(Landroid/net/Uri;)V

    .line 371
    .line 372
    .line 373
    iput v13, v11, Llud;->b:I

    .line 374
    .line 375
    iput-object v2, v11, Llud;->c:Landroid/net/Uri;

    .line 376
    .line 377
    iput-object v0, v11, Llud;->g:Ljava/util/Map;

    .line 378
    .line 379
    iput-object v3, v11, Llud;->d:Landroid/net/Uri;

    .line 380
    .line 381
    invoke-virtual {v11}, Llud;->a()Llue;

    .line 382
    .line 383
    .line 384
    move-result-object v0

    .line 385
    goto :goto_4

    .line 386
    :cond_8
    invoke-virtual/range {p2 .. p2}, Llxp;->a()Lufg;

    .line 387
    .line 388
    .line 389
    move-result-object v3

    .line 390
    new-instance v11, Llud;

    .line 391
    .line 392
    invoke-direct {v11}, Llud;-><init>()V

    .line 393
    .line 394
    .line 395
    iput v7, v11, Llud;->a:I

    .line 396
    .line 397
    iget-object v7, v3, Lufg;->c:Ljava/lang/String;

    .line 398
    .line 399
    invoke-virtual {v11, v7}, Llud;->c(Ljava/lang/String;)V

    .line 400
    .line 401
    .line 402
    invoke-virtual {v11, v0}, Llud;->e(Ljava/lang/String;)V

    .line 403
    .line 404
    .line 405
    invoke-virtual {v11, v2}, Llud;->b([B)V

    .line 406
    .line 407
    .line 408
    iget v0, v3, Lufg;->b:I

    .line 409
    .line 410
    and-int/2addr v0, v10

    .line 411
    if-eqz v0, :cond_a

    .line 412
    .line 413
    iget-object v0, v3, Lufg;->e:Lufl;

    .line 414
    .line 415
    if-nez v0, :cond_9

    .line 416
    .line 417
    sget-object v0, Lufl;->a:Lufl;

    .line 418
    .line 419
    :cond_9
    invoke-static {v0}, Llqe;->b(Lufl;)Llui;

    .line 420
    .line 421
    .line 422
    move-result-object v0

    .line 423
    iput-object v0, v11, Llud;->f:Llui;

    .line 424
    .line 425
    :cond_a
    invoke-virtual {v11}, Llud;->a()Llue;

    .line 426
    .line 427
    .line 428
    move-result-object v0

    .line 429
    :goto_4
    iget-object v2, v1, Lmbk;->b:Ljava/lang/Object;

    .line 430
    .line 431
    move/from16 v3, p4

    .line 432
    .line 433
    invoke-interface {v6, v0, v3, v2, v9}, Llzk;->f(Llue;ZLjava/util/List;Llli;)V

    .line 434
    .line 435
    .line 436
    iget-object v0, v1, Lmbk;->d:Ljava/lang/Object;

    .line 437
    .line 438
    invoke-interface {v0}, Llty;->S()J

    .line 439
    .line 440
    .line 441
    move-result-wide v2

    .line 442
    sget-object v0, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 443
    .line 444
    invoke-virtual {v8, v2, v3, v0}, Lxzq;->s(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;

    .line 445
    .line 446
    .line 447
    move-result-object v0

    .line 448
    check-cast v0, Lcom/google/android/gms/common/api/Status;

    .line 449
    .line 450
    goto :goto_5

    .line 451
    :cond_b
    new-instance v0, Lcom/google/android/gms/common/api/Status;

    .line 452
    .line 453
    invoke-direct {v0, v11, v7, v7, v7}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 454
    .line 455
    .line 456
    iget-object v2, v1, Lmbk;->c:Ljava/lang/Object;

    .line 457
    .line 458
    sget-object v3, Lufj;->dB:Lufj;

    .line 459
    .line 460
    invoke-interface {v2, v3}, Llug;->e(Lufj;)V

    .line 461
    .line 462
    .line 463
    :goto_5
    if-eqz v0, :cond_d

    .line 464
    .line 465
    iget v0, v0, Lcom/google/android/gms/common/api/Status;->f:I

    .line 466
    .line 467
    if-eqz v0, :cond_c

    .line 468
    .line 469
    const/16 v2, 0x61aa

    .line 470
    .line 471
    if-ne v0, v2, :cond_d

    .line 472
    .line 473
    iget-object v0, v1, Lmbk;->c:Ljava/lang/Object;

    .line 474
    .line 475
    sget-object v2, Lufd;->aO:Lufd;

    .line 476
    .line 477
    invoke-interface {v0, v2}, Llug;->d(Lufd;)V

    .line 478
    .line 479
    .line 480
    move v10, v13

    .line 481
    goto :goto_6

    .line 482
    :cond_c
    iget-object v0, v1, Lmbk;->c:Ljava/lang/Object;

    .line 483
    .line 484
    sget-object v2, Lufd;->aO:Lufd;

    .line 485
    .line 486
    invoke-interface {v0, v2}, Llug;->d(Lufd;)V

    .line 487
    .line 488
    .line 489
    goto :goto_6

    .line 490
    :cond_d
    iget-object v0, v1, Lmbk;->c:Ljava/lang/Object;

    .line 491
    .line 492
    sget-object v2, Lufj;->du:Lufj;

    .line 493
    .line 494
    invoke-interface {v0, v2}, Llug;->e(Lufj;)V
    :try_end_4
    .catch Landroid/os/RemoteException; {:try_start_4 .. :try_end_4} :catch_4
    .catch Ljava/lang/InterruptedException; {:try_start_4 .. :try_end_4} :catch_3
    .catch Ljava/util/concurrent/TimeoutException; {:try_start_4 .. :try_end_4} :catch_2
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_4 .. :try_end_4} :catch_1
    .catch Ljava/lang/IllegalStateException; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 495
    .line 496
    .line 497
    move v10, v12

    .line 498
    :goto_6
    invoke-interface {v14}, Ljava/lang/Runnable;->run()V

    .line 499
    .line 500
    .line 501
    move v12, v10

    .line 502
    goto/16 :goto_d

    .line 503
    .line 504
    :catchall_0
    move-exception v0

    .line 505
    move-object v7, v14

    .line 506
    goto/16 :goto_f

    .line 507
    .line 508
    :catch_0
    move-exception v0

    .line 509
    goto :goto_7

    .line 510
    :catch_1
    move-exception v0

    .line 511
    :goto_7
    move-object v7, v14

    .line 512
    goto :goto_8

    .line 513
    :catch_2
    move-object v7, v14

    .line 514
    goto :goto_9

    .line 515
    :catch_3
    move-object v7, v14

    .line 516
    goto :goto_a

    .line 517
    :catch_4
    move-object v7, v14

    .line 518
    goto :goto_b

    .line 519
    :catch_5
    move-exception v0

    .line 520
    goto :goto_8

    .line 521
    :catch_6
    move-exception v0

    .line 522
    :goto_8
    :try_start_5
    iget-object v2, v1, Lmbk;->e:Ljava/lang/Object;

    .line 523
    .line 524
    const-string v3, "An exception was thrown during result handling."

    .line 525
    .line 526
    check-cast v2, Luey;

    .line 527
    .line 528
    invoke-virtual {v2, v0, v3}, Luey;->j(Ljava/lang/Throwable;Ljava/lang/String;)V

    .line 529
    .line 530
    .line 531
    iget-object v0, v1, Lmbk;->c:Ljava/lang/Object;

    .line 532
    .line 533
    sget-object v2, Lufj;->dC:Lufj;

    .line 534
    .line 535
    invoke-interface {v0, v2}, Llug;->e(Lufj;)V

    .line 536
    .line 537
    .line 538
    goto :goto_c

    .line 539
    :catch_7
    :goto_9
    iget-object v0, v1, Lmbk;->c:Ljava/lang/Object;

    .line 540
    .line 541
    sget-object v2, Lufj;->dz:Lufj;

    .line 542
    .line 543
    invoke-interface {v0, v2}, Llug;->e(Lufj;)V

    .line 544
    .line 545
    .line 546
    goto :goto_c

    .line 547
    :catch_8
    :goto_a
    iget-object v0, v1, Lmbk;->c:Ljava/lang/Object;

    .line 548
    .line 549
    sget-object v2, Lufj;->dA:Lufj;

    .line 550
    .line 551
    invoke-interface {v0, v2}, Llug;->e(Lufj;)V

    .line 552
    .line 553
    .line 554
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 555
    .line 556
    .line 557
    move-result-object v0

    .line 558
    invoke-virtual {v0}, Ljava/lang/Thread;->interrupt()V

    .line 559
    .line 560
    .line 561
    goto :goto_c

    .line 562
    :catch_9
    :goto_b
    iget-object v0, v1, Lmbk;->c:Ljava/lang/Object;

    .line 563
    .line 564
    sget-object v2, Lufj;->dy:Lufj;

    .line 565
    .line 566
    invoke-interface {v0, v2}, Llug;->e(Lufj;)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 567
    .line 568
    .line 569
    :goto_c
    if-eqz v7, :cond_e

    .line 570
    .line 571
    invoke-interface {v7}, Ljava/lang/Runnable;->run()V

    .line 572
    .line 573
    .line 574
    goto :goto_d

    .line 575
    :catch_a
    :try_start_6
    iget-object v0, v1, Lmbk;->c:Ljava/lang/Object;

    .line 576
    .line 577
    sget-object v2, Lufj;->dx:Lufj;

    .line 578
    .line 579
    invoke-interface {v0, v2}, Llug;->e(Lufj;)V

    .line 580
    .line 581
    .line 582
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 583
    .line 584
    .line 585
    move-result-object v0

    .line 586
    invoke-virtual {v0}, Ljava/lang/Thread;->interrupt()V

    .line 587
    .line 588
    .line 589
    goto :goto_d

    .line 590
    :catch_b
    iget-object v0, v1, Lmbk;->c:Ljava/lang/Object;

    .line 591
    .line 592
    sget-object v2, Lufj;->dw:Lufj;

    .line 593
    .line 594
    invoke-interface {v0, v2}, Llug;->e(Lufj;)V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 595
    .line 596
    .line 597
    :catch_c
    :cond_e
    :goto_d
    :try_start_7
    invoke-virtual {v5, v4}, Landroid/content/Context;->unbindService(Landroid/content/ServiceConnection;)V
    :try_end_7
    .catch Ljava/lang/IllegalArgumentException; {:try_start_7 .. :try_end_7} :catch_d

    .line 598
    .line 599
    .line 600
    goto :goto_e

    .line 601
    :catch_d
    iget-object v0, v1, Lmbk;->c:Ljava/lang/Object;

    .line 602
    .line 603
    sget-object v1, Lufj;->dD:Lufj;

    .line 604
    .line 605
    invoke-interface {v0, v1}, Llug;->e(Lufj;)V

    .line 606
    .line 607
    .line 608
    :cond_f
    :goto_e
    return v12

    .line 609
    :catchall_1
    move-exception v0

    .line 610
    :goto_f
    if-eqz v7, :cond_10

    .line 611
    .line 612
    invoke-interface {v7}, Ljava/lang/Runnable;->run()V

    .line 613
    .line 614
    .line 615
    :cond_10
    :try_start_8
    invoke-virtual {v5, v4}, Landroid/content/Context;->unbindService(Landroid/content/ServiceConnection;)V
    :try_end_8
    .catch Ljava/lang/IllegalArgumentException; {:try_start_8 .. :try_end_8} :catch_e

    .line 616
    .line 617
    .line 618
    goto :goto_10

    .line 619
    :catch_e
    iget-object v1, v1, Lmbk;->c:Ljava/lang/Object;

    .line 620
    .line 621
    sget-object v2, Lufj;->dD:Lufj;

    .line 622
    .line 623
    invoke-interface {v1, v2}, Llug;->e(Lufj;)V

    .line 624
    .line 625
    .line 626
    :goto_10
    throw v0
.end method

.method public final c()I
    .locals 0

    .line 1
    iget-object p0, p0, Lmbk;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 4
    .line 5
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final d(IILlrb;)Lmgt;
    .locals 6

    .line 1
    iget-object v0, p0, Lmbk;->e:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 4
    .line 5
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 6
    .line 7
    .line 8
    new-instance v4, Llhc;

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    invoke-direct {v4, v0, v0}, Llhc;-><init>([B[B)V

    .line 12
    .line 13
    .line 14
    new-instance v0, Ldt;

    .line 15
    .line 16
    const/4 v5, 0x4

    .line 17
    move-object v1, p0

    .line 18
    move v2, p1

    .line 19
    move-object v3, p3

    .line 20
    invoke-direct/range {v0 .. v5}, Ldt;-><init>(Ljava/lang/Object;ILjava/lang/Object;Ljava/lang/Object;I)V

    .line 21
    .line 22
    .line 23
    iget-object p0, v1, Lmbk;->c:Ljava/lang/Object;

    .line 24
    .line 25
    invoke-static {}, Landroid/os/Looper;->myLooper()Landroid/os/Looper;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    move-object p3, p0

    .line 30
    check-cast p3, Landroid/os/Handler;

    .line 31
    .line 32
    invoke-virtual {p3}, Landroid/os/Handler;->getLooper()Landroid/os/Looper;

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    if-ne p1, v2, :cond_0

    .line 37
    .line 38
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    invoke-virtual {p3, v0}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    .line 43
    .line 44
    .line 45
    :goto_0
    iget-object p1, v4, Llhc;->a:Ljava/lang/Object;

    .line 46
    .line 47
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    new-instance p3, Lbxd;

    .line 51
    .line 52
    const/4 v0, 0x3

    .line 53
    invoke-direct {p3, p0, v0}, Lbxd;-><init>(Ljava/lang/Object;I)V

    .line 54
    .line 55
    .line 56
    new-instance p0, Llra;

    .line 57
    .line 58
    invoke-direct {p0, v1, p2}, Llra;-><init>(Lmbk;I)V

    .line 59
    .line 60
    .line 61
    check-cast p1, Lmgt;

    .line 62
    .line 63
    invoke-virtual {p1, p3, p0}, Lmgt;->i(Ljava/util/concurrent/Executor;Lmgm;)V

    .line 64
    .line 65
    .line 66
    return-object p1
.end method

.method public final declared-synchronized e(Llqs;)Z
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    const/4 v0, 0x0

    .line 3
    :try_start_0
    iget-object v1, p0, Lmbk;->d:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast v1, Lkpp;

    .line 6
    .line 7
    invoke-virtual {v1, p1}, Lkpp;->m(Llqs;)Ljava/lang/Class;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    iget-object v1, p0, Lmbk;->a:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast v1, Lnyp;

    .line 16
    .line 17
    invoke-virtual {v1, p1}, Lnyp;->p(Llqs;)Llqn;

    .line 18
    .line 19
    .line 20
    move-result-object p1
    :try_end_0
    .catch Llqm; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 21
    if-eqz p1, :cond_1

    .line 22
    .line 23
    :cond_0
    monitor-exit p0

    .line 24
    const/4 v0, 0x1

    .line 25
    goto :goto_1

    .line 26
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 27
    throw p1

    .line 28
    :catchall_0
    move-exception p1

    .line 29
    goto :goto_0

    .line 30
    :catch_0
    :cond_1
    monitor-exit p0

    .line 31
    :goto_1
    return v0
.end method

.method public final g(Ljava/util/List;)Lycb;
    .locals 3

    .line 1
    new-instance v0, Lwi;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/16 v2, 0xe

    .line 5
    .line 6
    invoke-direct {v0, p0, p1, v1, v2}, Lwi;-><init>(Lmbk;Ljava/util/List;Lacvx;I)V

    .line 7
    .line 8
    .line 9
    iget-object p1, p0, Lmbk;->b:Ljava/lang/Object;

    .line 10
    .line 11
    invoke-static {p1, v0}, Lqua;->j(Ladci;Lacxw;)Lorm;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    new-instance v0, Lmot;

    .line 16
    .line 17
    const/4 v1, 0x1

    .line 18
    invoke-direct {v0, v1}, Lmot;-><init>(I)V

    .line 19
    .line 20
    .line 21
    new-instance v1, Ljfh;

    .line 22
    .line 23
    const/4 v2, 0x7

    .line 24
    invoke-direct {v1, v0, v2}, Ljfh;-><init>(Ljava/lang/Object;I)V

    .line 25
    .line 26
    .line 27
    iget-object p0, p0, Lmbk;->e:Ljava/lang/Object;

    .line 28
    .line 29
    invoke-virtual {p1, v1, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    return-object p0
.end method

.method public final h(Lozf;)Lycb;
    .locals 3

    .line 1
    new-instance v0, Lwi;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/16 v2, 0xf

    .line 5
    .line 6
    invoke-direct {v0, p1, p0, v1, v2}, Lwi;-><init>(Lozf;Lmbk;Lacvx;I)V

    .line 7
    .line 8
    .line 9
    iget-object p1, p0, Lmbk;->b:Ljava/lang/Object;

    .line 10
    .line 11
    invoke-static {p1, v0}, Lqua;->j(Ladci;Lacxw;)Lorm;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    new-instance v0, Lext;

    .line 16
    .line 17
    const/16 v1, 0x14

    .line 18
    .line 19
    invoke-direct {v0, v1}, Lext;-><init>(I)V

    .line 20
    .line 21
    .line 22
    new-instance v1, Ljfh;

    .line 23
    .line 24
    const/4 v2, 0x6

    .line 25
    invoke-direct {v1, v0, v2}, Ljfh;-><init>(Ljava/lang/Object;I)V

    .line 26
    .line 27
    .line 28
    iget-object p0, p0, Lmbk;->e:Ljava/lang/Object;

    .line 29
    .line 30
    invoke-virtual {p1, v1, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    return-object p0
.end method

.method public final i(Ljava/lang/String;)Lycb;
    .locals 3

    .line 1
    const-string v0, "id"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance v0, Lwi;

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    const/16 v2, 0x10

    .line 10
    .line 11
    invoke-direct {v0, p0, p1, v1, v2}, Lwi;-><init>(Lmbk;Ljava/lang/String;Lacvx;I)V

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Lmbk;->b:Ljava/lang/Object;

    .line 15
    .line 16
    invoke-static {p0, v0}, Lqua;->j(Ladci;Lacxw;)Lorm;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    return-object p0
.end method

.method public final j(Lacvx;)Ljava/lang/Object;
    .locals 4

    .line 1
    instance-of v0, p1, Ljhm;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Ljhm;

    .line 7
    .line 8
    iget v1, v0, Ljhm;->b:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Ljhm;->b:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Ljhm;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1}, Ljhm;-><init>(Lmbk;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p1, v0, Ljhm;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Ljhm;->b:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    if-ne v2, v3, :cond_1

    .line 35
    .line 36
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    goto :goto_1

    .line 40
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 41
    .line 42
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 43
    .line 44
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    throw p0

    .line 48
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    iget-object p0, p0, Lmbk;->d:Ljava/lang/Object;

    .line 52
    .line 53
    iput v3, v0, Ljhm;->b:I

    .line 54
    .line 55
    check-cast p0, Lgvf;

    .line 56
    .line 57
    invoke-virtual {p0, v0}, Lgvf;->b(Lacvx;)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    if-eq p1, v1, :cond_6

    .line 62
    .line 63
    :goto_1
    check-cast p1, Ljava/lang/Iterable;

    .line 64
    .line 65
    new-instance p0, Ljava/util/ArrayList;

    .line 66
    .line 67
    const/16 v0, 0xa

    .line 68
    .line 69
    invoke-static {p1, v0}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 70
    .line 71
    .line 72
    move-result v0

    .line 73
    invoke-direct {p0, v0}, Ljava/util/ArrayList;-><init>(I)V

    .line 74
    .line 75
    .line 76
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 77
    .line 78
    .line 79
    move-result-object p1

    .line 80
    :goto_2
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 81
    .line 82
    .line 83
    move-result v0

    .line 84
    if-eqz v0, :cond_5

    .line 85
    .line 86
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object v0

    .line 90
    check-cast v0, Lgvj;

    .line 91
    .line 92
    iget-object v1, v0, Lgvj;->a:Ljava/lang/String;

    .line 93
    .line 94
    invoke-static {}, Lozf;->a()Loze;

    .line 95
    .line 96
    .line 97
    move-result-object v2

    .line 98
    invoke-virtual {v2, v1}, Loze;->k(Ljava/lang/String;)V

    .line 99
    .line 100
    .line 101
    iget-object v1, v0, Lgvj;->d:Landroid/net/Uri;

    .line 102
    .line 103
    invoke-virtual {v2, v1}, Loze;->l(Landroid/net/Uri;)V

    .line 104
    .line 105
    .line 106
    iget-object v1, v0, Lgvj;->e:Ljava/lang/String;

    .line 107
    .line 108
    if-nez v1, :cond_3

    .line 109
    .line 110
    const-string v1, ""

    .line 111
    .line 112
    :cond_3
    invoke-virtual {v2, v1}, Loze;->s(Ljava/lang/String;)V

    .line 113
    .line 114
    .line 115
    iget-object v1, v0, Lgvj;->c:Lxri;

    .line 116
    .line 117
    invoke-virtual {v2, v1}, Loze;->g(Lxri;)V

    .line 118
    .line 119
    .line 120
    iget-object v1, v0, Lgvj;->f:Ljava/lang/String;

    .line 121
    .line 122
    iput-object v1, v2, Loze;->e:Ljava/lang/String;

    .line 123
    .line 124
    iget-object v0, v0, Lgvj;->g:Ljava/util/List;

    .line 125
    .line 126
    if-nez v0, :cond_4

    .line 127
    .line 128
    sget-object v0, Lacuo;->a:Lacuo;

    .line 129
    .line 130
    :cond_4
    invoke-static {v0}, Lwcs;->aL(Ljava/util/Collection;)Lwyx;

    .line 131
    .line 132
    .line 133
    move-result-object v0

    .line 134
    invoke-virtual {v2, v0}, Loze;->t(Lwyx;)V

    .line 135
    .line 136
    .line 137
    invoke-virtual {v2}, Loze;->a()Lozf;

    .line 138
    .line 139
    .line 140
    move-result-object v0

    .line 141
    invoke-interface {p0, v0}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 142
    .line 143
    .line 144
    goto :goto_2

    .line 145
    :cond_5
    invoke-static {p0}, Lwcs;->aL(Ljava/util/Collection;)Lwyx;

    .line 146
    .line 147
    .line 148
    move-result-object v1

    .line 149
    :cond_6
    return-object v1
.end method

.method public final k()Lycb;
    .locals 4

    .line 1
    iget-object v0, p0, Lmbk;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 4
    .line 5
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Lzzx;

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    new-instance v0, Ldef;

    .line 19
    .line 20
    const/16 v1, 0x12

    .line 21
    .line 22
    invoke-direct {v0, p0, v1}, Ldef;-><init>(Ljava/lang/Object;I)V

    .line 23
    .line 24
    .line 25
    iget-object v1, p0, Lmbk;->a:Ljava/lang/Object;

    .line 26
    .line 27
    invoke-static {v0, v1}, Lxku;->am(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    new-instance v2, Lisx;

    .line 32
    .line 33
    const/4 v3, 0x1

    .line 34
    invoke-direct {v2, p0, v3}, Lisx;-><init>(Ljava/lang/Object;I)V

    .line 35
    .line 36
    .line 37
    invoke-static {v0, v2, v1}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    :goto_0
    return-object p0
.end method

.method public final l(Lkzd;)Lycb;
    .locals 3

    .line 1
    invoke-virtual {p0}, Lmbk;->m()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lacdg;->l:Lacdg;

    .line 8
    .line 9
    const-string p1, "Not the default keyboard."

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    new-instance p1, Lacdh;

    .line 16
    .line 17
    const/4 v0, 0x0

    .line 18
    invoke-direct {p1, p0, v0}, Lacdh;-><init>(Lacdg;Lacca;)V

    .line 19
    .line 20
    .line 21
    invoke-static {p1}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    invoke-virtual {p0}, Lmbk;->k()Lycb;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    new-instance v1, Lgtn;

    .line 35
    .line 36
    const/16 v2, 0x12

    .line 37
    .line 38
    invoke-direct {v1, p1, v2}, Lgtn;-><init>(Ljava/lang/Object;I)V

    .line 39
    .line 40
    .line 41
    iget-object p0, p0, Lmbk;->a:Ljava/lang/Object;

    .line 42
    .line 43
    invoke-virtual {v0, v1, p0}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    invoke-static {p1}, Lybv;->v(Lycb;)Lybv;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    new-instance v0, Limw;

    .line 52
    .line 53
    const/4 v1, 0x5

    .line 54
    invoke-direct {v0, v1}, Limw;-><init>(I)V

    .line 55
    .line 56
    .line 57
    invoke-virtual {p1, v0, p0}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    new-instance v0, Limw;

    .line 62
    .line 63
    const/4 v1, 0x6

    .line 64
    invoke-direct {v0, v1}, Limw;-><init>(I)V

    .line 65
    .line 66
    .line 67
    const-class v1, Ljava/lang/Throwable;

    .line 68
    .line 69
    invoke-virtual {p1, v1, v0, p0}, Lybv;->t(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    :goto_0
    return-object p0
.end method

.method public final m()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lmbk;->e:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lskr;

    .line 4
    .line 5
    invoke-virtual {p0}, Lskr;->q()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final n()V
    .locals 2

    .line 1
    iget-object v0, p0, Lmbk;->e:Ljava/lang/Object;

    .line 2
    .line 3
    iget-object v1, p0, Lmbk;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast v0, Landroid/view/View;

    .line 6
    .line 7
    invoke-interface {v1, v0}, Lqxf;->h(Landroid/view/View;)V

    .line 8
    .line 9
    .line 10
    iget-object p0, p0, Lmbk;->b:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast p0, Landroid/view/View;

    .line 13
    .line 14
    invoke-interface {v1, p0}, Lqxf;->h(Landroid/view/View;)V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final o(Ljava/util/List;Lgxh;)V
    .locals 4

    .line 1
    new-instance v0, Lgxf;

    .line 2
    .line 3
    invoke-direct {v0, p2, p0}, Lgxf;-><init>(Lgxh;Lmbk;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lmbk;->b:Ljava/lang/Object;

    .line 7
    .line 8
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/expression/imagefeedback/ui/ImageFeedbackTypeSelectorView;

    .line 9
    .line 10
    iput-object v0, p0, Lcom/google/android/apps/inputmethod/libs/expression/imagefeedback/ui/ImageFeedbackTypeSelectorView;->c:Lgxh;

    .line 11
    .line 12
    iget-object p2, p0, Lcom/google/android/apps/inputmethod/libs/expression/imagefeedback/ui/ImageFeedbackTypeSelectorView;->a:Lcom/google/android/material/button/MaterialButton;

    .line 13
    .line 14
    const/4 v0, 0x0

    .line 15
    const-string v1, "badGenerationBtn"

    .line 16
    .line 17
    if-nez p2, :cond_0

    .line 18
    .line 19
    invoke-static {v1}, Lacyo;->j(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    move-object p2, v0

    .line 23
    :cond_0
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    const/4 v3, 0x0

    .line 28
    if-nez v2, :cond_1

    .line 29
    .line 30
    sget-object v2, Lgxe;->a:Lgxe;

    .line 31
    .line 32
    invoke-interface {p1, v2}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 33
    .line 34
    .line 35
    move-result p1

    .line 36
    if-nez p1, :cond_1

    .line 37
    .line 38
    const/16 v3, 0x8

    .line 39
    .line 40
    :cond_1
    invoke-virtual {p2, v3}, Lcom/google/android/material/button/MaterialButton;->setVisibility(I)V

    .line 41
    .line 42
    .line 43
    new-instance p1, Lacvd;

    .line 44
    .line 45
    const/16 p2, 0xa

    .line 46
    .line 47
    invoke-direct {p1, p2}, Lacvd;-><init>(I)V

    .line 48
    .line 49
    .line 50
    iget-object p2, p0, Lcom/google/android/apps/inputmethod/libs/expression/imagefeedback/ui/ImageFeedbackTypeSelectorView;->a:Lcom/google/android/material/button/MaterialButton;

    .line 51
    .line 52
    if-nez p2, :cond_2

    .line 53
    .line 54
    invoke-static {v1}, Lacyo;->j(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    move-object p2, v0

    .line 58
    :cond_2
    invoke-virtual {p2}, Landroid/view/View;->getVisibility()I

    .line 59
    .line 60
    .line 61
    move-result p2

    .line 62
    if-nez p2, :cond_4

    .line 63
    .line 64
    iget-object p2, p0, Lcom/google/android/apps/inputmethod/libs/expression/imagefeedback/ui/ImageFeedbackTypeSelectorView;->a:Lcom/google/android/material/button/MaterialButton;

    .line 65
    .line 66
    if-nez p2, :cond_3

    .line 67
    .line 68
    invoke-static {v1}, Lacyo;->j(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    goto :goto_0

    .line 72
    :cond_3
    move-object v0, p2

    .line 73
    :goto_0
    invoke-interface {p1, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 74
    .line 75
    .line 76
    :cond_4
    invoke-virtual {p1}, Lacvd;->f()Ljava/util/List;

    .line 77
    .line 78
    .line 79
    move-result-object p1

    .line 80
    iput-object p1, p0, Lcom/google/android/apps/inputmethod/libs/expression/imagefeedback/ui/ImageFeedbackTypeSelectorView;->b:Ljava/util/List;

    .line 81
    .line 82
    return-void
.end method

.method public final p()V
    .locals 4

    .line 1
    invoke-static {}, Lqyi;->v()Lqye;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, p0, Lmbk;->e:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast v1, Landroid/view/View;

    .line 8
    .line 9
    invoke-virtual {v0, v1}, Lqye;->F(Landroid/view/View;)V

    .line 10
    .line 11
    .line 12
    iget-object v1, p0, Lmbk;->d:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast v1, Landroid/view/View;

    .line 15
    .line 16
    invoke-virtual {v0, v1}, Lqye;->e(Landroid/view/View;)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {v0}, Lqye;->N()V

    .line 20
    .line 21
    .line 22
    sget-object v2, Lqyd;->c:Lqyd;

    .line 23
    .line 24
    iput-object v2, v0, Lqye;->k:Lqyd;

    .line 25
    .line 26
    const/4 v2, 0x0

    .line 27
    invoke-virtual {v0, v2}, Lqye;->K(I)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {v0, v2}, Lqye;->L(I)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {v0}, Lqye;->c()Lqyi;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    iget-object v3, p0, Lmbk;->a:Ljava/lang/Object;

    .line 38
    .line 39
    invoke-interface {v3, v0}, Lqxf;->v(Lqyi;)V

    .line 40
    .line 41
    .line 42
    invoke-static {}, Lqyi;->v()Lqye;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    invoke-virtual {v0, v1}, Lqye;->e(Landroid/view/View;)V

    .line 47
    .line 48
    .line 49
    iget-object v1, p0, Lmbk;->b:Ljava/lang/Object;

    .line 50
    .line 51
    check-cast v1, Landroid/view/View;

    .line 52
    .line 53
    invoke-virtual {v0, v1}, Lqye;->F(Landroid/view/View;)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {v0}, Lqye;->U()V

    .line 57
    .line 58
    .line 59
    invoke-virtual {v0}, Lqye;->S()V

    .line 60
    .line 61
    .line 62
    const/4 v1, 0x1

    .line 63
    invoke-virtual {v0, v1}, Lqye;->z(Z)V

    .line 64
    .line 65
    .line 66
    invoke-virtual {v0, v1}, Lqye;->o(Z)V

    .line 67
    .line 68
    .line 69
    invoke-virtual {v0, v1}, Lqye;->B(Z)V

    .line 70
    .line 71
    .line 72
    new-instance v1, Lgxg;

    .line 73
    .line 74
    invoke-direct {v1, p0, v2}, Lgxg;-><init>(Lmbk;I)V

    .line 75
    .line 76
    .line 77
    iput-object v1, v0, Lqye;->d:Lqxc;

    .line 78
    .line 79
    invoke-virtual {v0}, Lqye;->c()Lqyi;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    invoke-interface {v3, p0}, Lqxf;->v(Lqyi;)V

    .line 84
    .line 85
    .line 86
    return-void
.end method

.method public final r(Llrb;Llhc;)V
    .locals 6

    .line 1
    new-instance v0, Lgnr;

    .line 2
    .line 3
    const/16 v4, 0xc

    .line 4
    .line 5
    const/4 v5, 0x0

    .line 6
    move-object v1, p0

    .line 7
    move-object v2, p1

    .line 8
    move-object v3, p2

    .line 9
    invoke-direct/range {v0 .. v5}, Lgnr;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V

    .line 10
    .line 11
    .line 12
    iget-object p0, v1, Lmbk;->d:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast p0, Llrd;

    .line 15
    .line 16
    iget-object p0, p0, Llrd;->a:Ljava/util/Queue;

    .line 17
    .line 18
    invoke-interface {p0, v0}, Ljava/util/Queue;->add(Ljava/lang/Object;)Z

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final s(Lj$/nio/file/Path;)Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase;
    .locals 3

    .line 1
    iget-object v0, p0, Lmbk;->d:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Landroid/content/Context;

    .line 4
    .line 5
    const-string v1, "backup-image-file-database.db"

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Landroid/content/Context;->deleteDatabase(Ljava/lang/String;)Z

    .line 8
    .line 9
    .line 10
    new-instance v0, Lewh;

    .line 11
    .line 12
    const/16 v2, 0x14

    .line 13
    .line 14
    invoke-direct {v0, p1, v2}, Lewh;-><init>(Ljava/lang/Object;I)V

    .line 15
    .line 16
    .line 17
    const/4 p1, 0x0

    .line 18
    invoke-virtual {p0, v1, p1, v0}, Lmbk;->t(Ljava/lang/String;ZLacxs;)Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    return-object p0
.end method

.method public final t(Ljava/lang/String;ZLacxs;)Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase;
    .locals 5

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    iget-object v1, p0, Lmbk;->d:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast v1, Landroid/content/Context;

    .line 6
    .line 7
    const-class v2, Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase;

    .line 8
    .line 9
    invoke-static {v1, v2, p1}, Lccz;->i(Landroid/content/Context;Ljava/lang/Class;Ljava/lang/String;)Lcib;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    invoke-interface {p3, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    const/4 p3, 0x1

    .line 17
    new-array p3, p3, [Lcjs;

    .line 18
    .line 19
    iget-object v1, p0, Lmbk;->e:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast v1, Lcjs;

    .line 22
    .line 23
    const/4 v2, 0x0

    .line 24
    aput-object v1, p3, v2

    .line 25
    .line 26
    invoke-virtual {p1, p3}, Lcib;->b([Lcjs;)V

    .line 27
    .line 28
    .line 29
    iget-object p3, p0, Lmbk;->a:Ljava/lang/Object;

    .line 30
    .line 31
    const-string v1, "context"

    .line 32
    .line 33
    invoke-static {p3, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    iget-object v1, p1, Lcib;->c:Ljava/util/concurrent/Executor;

    .line 37
    .line 38
    if-nez v1, :cond_5

    .line 39
    .line 40
    iget-object v1, p1, Lcib;->d:Ljava/util/concurrent/Executor;

    .line 41
    .line 42
    if-nez v1, :cond_5

    .line 43
    .line 44
    sget-object v1, Lacvy;->b:Lcin;

    .line 45
    .line 46
    invoke-interface {p3, v1}, Lacwc;->get(Lacwb;)Lacwa;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    if-eqz v1, :cond_4

    .line 51
    .line 52
    iput-object p3, p1, Lcib;->j:Lacwc;

    .line 53
    .line 54
    iget-object p3, p0, Lmbk;->c:Ljava/lang/Object;

    .line 55
    .line 56
    iget-object v1, p1, Lcib;->b:Ljava/util/List;

    .line 57
    .line 58
    invoke-interface {v1, p3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 59
    .line 60
    .line 61
    invoke-virtual {p1}, Lcib;->a()Lcig;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase;

    .line 66
    .line 67
    if-eqz p2, :cond_3

    .line 68
    .line 69
    invoke-virtual {p1}, Lcig;->b()Lchs;

    .line 70
    .line 71
    .line 72
    move-result-object p2

    .line 73
    iget-object p0, p0, Lmbk;->b:Ljava/lang/Object;

    .line 74
    .line 75
    iget-object p3, p2, Lchs;->b:Lcjd;

    .line 76
    .line 77
    move-object v1, p0

    .line 78
    check-cast v1, Lgna;

    .line 79
    .line 80
    iget-object v2, v1, Lgna;->b:Ljava/lang/Object;

    .line 81
    .line 82
    check-cast v2, [Ljava/lang/String;

    .line 83
    .line 84
    invoke-virtual {p3, v2}, Lcjd;->f([Ljava/lang/String;)Lactk;

    .line 85
    .line 86
    .line 87
    move-result-object p3

    .line 88
    iget-object v2, p3, Lactk;->a:Ljava/lang/Object;

    .line 89
    .line 90
    iget-object p3, p3, Lactk;->b:Ljava/lang/Object;

    .line 91
    .line 92
    check-cast v2, [Ljava/lang/String;

    .line 93
    .line 94
    check-cast p3, [I

    .line 95
    .line 96
    new-instance v3, Lcsv;

    .line 97
    .line 98
    invoke-direct {v3, v1, p3, v2}, Lcsv;-><init>(Lgna;[I[Ljava/lang/String;)V

    .line 99
    .line 100
    .line 101
    iget-object v1, p2, Lchs;->d:Ljava/util/concurrent/locks/ReentrantLock;

    .line 102
    .line 103
    invoke-virtual {v1}, Ljava/util/concurrent/locks/ReentrantLock;->lock()V

    .line 104
    .line 105
    .line 106
    :try_start_0
    iget-object v2, p2, Lchs;->c:Ljava/util/Map;

    .line 107
    .line 108
    invoke-interface {v2, p0}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 109
    .line 110
    .line 111
    move-result v4

    .line 112
    if-eqz v4, :cond_2

    .line 113
    .line 114
    if-nez v2, :cond_0

    .line 115
    .line 116
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 117
    .line 118
    .line 119
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 120
    .line 121
    .line 122
    :cond_0
    invoke-interface {v2, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    move-result-object v0

    .line 126
    if-nez v0, :cond_1

    .line 127
    .line 128
    invoke-interface {v2, p0}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 129
    .line 130
    .line 131
    move-result v2

    .line 132
    if-nez v2, :cond_1

    .line 133
    .line 134
    new-instance p1, Ljava/util/NoSuchElementException;

    .line 135
    .line 136
    const-string p2, "Key "

    .line 137
    .line 138
    const-string p3, " is missing in the map."

    .line 139
    .line 140
    invoke-static {p0, p2, p3}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 141
    .line 142
    .line 143
    move-result-object p0

    .line 144
    invoke-direct {p1, p0}, Ljava/util/NoSuchElementException;-><init>(Ljava/lang/String;)V

    .line 145
    .line 146
    .line 147
    throw p1

    .line 148
    :cond_1
    check-cast v0, Lcsv;

    .line 149
    .line 150
    goto :goto_0

    .line 151
    :cond_2
    invoke-interface {v2, p0, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 152
    .line 153
    .line 154
    move-result-object p0

    .line 155
    move-object v0, p0

    .line 156
    check-cast v0, Lcsv;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 157
    .line 158
    :goto_0
    invoke-virtual {v1}, Ljava/util/concurrent/locks/ReentrantLock;->unlock()V

    .line 159
    .line 160
    .line 161
    if-nez v0, :cond_3

    .line 162
    .line 163
    iget-object p0, p2, Lchs;->b:Lcjd;

    .line 164
    .line 165
    const-string v0, "tableIds"

    .line 166
    .line 167
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 168
    .line 169
    .line 170
    iget-object p0, p0, Lcjd;->c:Lchv;

    .line 171
    .line 172
    invoke-virtual {p0, p3}, Lchv;->a([I)Z

    .line 173
    .line 174
    .line 175
    move-result p0

    .line 176
    if-eqz p0, :cond_3

    .line 177
    .line 178
    new-instance p0, Laha;

    .line 179
    .line 180
    const/4 p3, 0x0

    .line 181
    const/16 v0, 0xa

    .line 182
    .line 183
    invoke-direct {p0, p2, p3, v0}, Laha;-><init>(Lchs;Lacvx;I)V

    .line 184
    .line 185
    .line 186
    invoke-static {p0}, Lcii;->o(Lacxw;)Ljava/lang/Object;

    .line 187
    .line 188
    .line 189
    goto :goto_1

    .line 190
    :catchall_0
    move-exception p0

    .line 191
    invoke-virtual {v1}, Ljava/util/concurrent/locks/ReentrantLock;->unlock()V

    .line 192
    .line 193
    .line 194
    throw p0

    .line 195
    :cond_3
    :goto_1
    return-object p1

    .line 196
    :cond_4
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 197
    .line 198
    const-string p1, "It is required that the coroutine context contain a dispatcher."

    .line 199
    .line 200
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 201
    .line 202
    .line 203
    throw p0

    .line 204
    :cond_5
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 205
    .line 206
    const-string p1, "This builder has already been configured with an Executor. A RoomDatabase canonly be configured with either an Executor or a CoroutineContext."

    .line 207
    .line 208
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 209
    .line 210
    .line 211
    throw p0
.end method

.method public final u(Lacvx;)Ljava/lang/Object;
    .locals 7

    .line 1
    instance-of v0, p1, Lags;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Lags;

    .line 7
    .line 8
    iget v1, v0, Lags;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lags;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lags;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1}, Lags;-><init>(Lmbk;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p1, v0, Lags;->b:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lags;->c:I

    .line 30
    .line 31
    const/4 v3, 0x2

    .line 32
    const/4 v4, 0x1

    .line 33
    if-eqz v2, :cond_3

    .line 34
    .line 35
    if-eq v2, v4, :cond_2

    .line 36
    .line 37
    if-ne v2, v3, :cond_1

    .line 38
    .line 39
    iget v2, v0, Lags;->a:I

    .line 40
    .line 41
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 42
    .line 43
    .line 44
    goto :goto_5

    .line 45
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 46
    .line 47
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 48
    .line 49
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    throw p0

    .line 53
    :cond_2
    :try_start_1
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 54
    .line 55
    .line 56
    goto :goto_2

    .line 57
    :cond_3
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    :goto_1
    :try_start_2
    iget-object p1, p0, Lmbk;->a:Ljava/lang/Object;

    .line 61
    .line 62
    iput v4, v0, Lags;->c:I

    .line 63
    .line 64
    invoke-interface {p1, v0}, Ladgf;->d(Lacvx;)Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object p1

    .line 68
    if-eq p1, v1, :cond_6

    .line 69
    .line 70
    :goto_2
    iget-object v2, p0, Lmbk;->c:Ljava/lang/Object;

    .line 71
    .line 72
    check-cast v2, Lacul;

    .line 73
    .line 74
    invoke-virtual {v2, p1}, Lacul;->addLast(Ljava/lang/Object;)V

    .line 75
    .line 76
    .line 77
    :goto_3
    iget-object p1, p0, Lmbk;->c:Ljava/lang/Object;

    .line 78
    .line 79
    invoke-interface {p1}, Ljava/util/Collection;->isEmpty()Z

    .line 80
    .line 81
    .line 82
    move-result v2

    .line 83
    if-nez v2, :cond_5

    .line 84
    .line 85
    iget-object v2, p0, Lmbk;->a:Ljava/lang/Object;

    .line 86
    .line 87
    invoke-interface {v2}, Ladgf;->i()Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object v5

    .line 91
    :goto_4
    invoke-static {v5}, Ladgj;->c(Ljava/lang/Object;)Z

    .line 92
    .line 93
    .line 94
    move-result v6

    .line 95
    if-eqz v6, :cond_4

    .line 96
    .line 97
    invoke-static {v5}, Ladgj;->d(Ljava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    move-object v6, p1

    .line 101
    check-cast v6, Lacul;

    .line 102
    .line 103
    invoke-virtual {v6, v5}, Lacul;->addLast(Ljava/lang/Object;)V

    .line 104
    .line 105
    .line 106
    invoke-interface {v2}, Ladgf;->i()Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    move-result-object v5

    .line 110
    goto :goto_4

    .line 111
    :cond_4
    move-object v2, p1

    .line 112
    check-cast v2, Lacul;

    .line 113
    .line 114
    iget v2, v2, Lacul;->a:I

    .line 115
    .line 116
    iget-object v5, p0, Lmbk;->d:Ljava/lang/Object;

    .line 117
    .line 118
    iput v2, v0, Lags;->a:I

    .line 119
    .line 120
    iput v3, v0, Lags;->c:I

    .line 121
    .line 122
    invoke-interface {v5, p1, v0}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    move-result-object p1

    .line 126
    if-eq p1, v1, :cond_6

    .line 127
    .line 128
    :goto_5
    iget-object p1, p0, Lmbk;->c:Ljava/lang/Object;

    .line 129
    .line 130
    check-cast p1, Lacul;

    .line 131
    .line 132
    iget p1, p1, Lacul;->a:I
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 133
    .line 134
    if-eq v2, p1, :cond_5

    .line 135
    .line 136
    goto :goto_3

    .line 137
    :cond_5
    goto :goto_1

    .line 138
    :cond_6
    return-object v1

    .line 139
    :catchall_0
    move-exception p1

    .line 140
    invoke-virtual {p0, p1}, Lmbk;->v(Ljava/lang/Throwable;)V

    .line 141
    .line 142
    .line 143
    throw p1
.end method

.method public final v(Ljava/lang/Throwable;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lmbk;->a:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Ladgf;->u(Ljava/lang/Throwable;)Z

    .line 4
    .line 5
    .line 6
    move-result p1

    .line 7
    if-eqz p1, :cond_1

    .line 8
    .line 9
    invoke-interface {v0}, Ladgf;->i()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    :goto_0
    invoke-static {p1}, Ladgj;->c(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    iget-object v2, p0, Lmbk;->c:Ljava/lang/Object;

    .line 18
    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    invoke-static {p1}, Ladgj;->d(Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    check-cast v2, Lacul;

    .line 25
    .line 26
    invoke-virtual {v2, p1}, Lacul;->addLast(Ljava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    invoke-interface {v0}, Ladgf;->i()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    goto :goto_0

    .line 34
    :cond_0
    invoke-interface {v2}, Ljava/util/Collection;->isEmpty()Z

    .line 35
    .line 36
    .line 37
    move-result p1

    .line 38
    if-nez p1, :cond_1

    .line 39
    .line 40
    iget-object p0, p0, Lmbk;->b:Ljava/lang/Object;

    .line 41
    .line 42
    invoke-static {v2}, Lzws;->bf(Ljava/util/Collection;)Ljava/util/List;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    check-cast v2, Lacul;

    .line 50
    .line 51
    invoke-virtual {v2}, Lacul;->clear()V

    .line 52
    .line 53
    .line 54
    :cond_1
    return-void
.end method

.method public final w(Ljava/lang/Object;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lmbk;->a:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ladgf;->j(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-static {p0}, Ladgj;->c(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final x()Lyi;
    .locals 3

    .line 1
    new-instance v0, Lyi;

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    invoke-direct {v0, v1}, Lyi;-><init>(I)V

    .line 5
    .line 6
    .line 7
    iget-object v2, p0, Lmbk;->b:Ljava/lang/Object;

    .line 8
    .line 9
    invoke-interface {v2, v0}, Ljava/util/Map;->containsValue(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0}, Lmbk;->y()V

    .line 16
    .line 17
    .line 18
    new-instance v0, Lyi;

    .line 19
    .line 20
    const/4 v1, 0x1

    .line 21
    invoke-direct {v0, v1}, Lyi;-><init>(I)V

    .line 22
    .line 23
    .line 24
    invoke-interface {v2, v0}, Ljava/util/Map;->containsValue(Ljava/lang/Object;)Z

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    if-nez v0, :cond_0

    .line 29
    .line 30
    invoke-virtual {p0}, Lmbk;->y()V

    .line 31
    .line 32
    .line 33
    new-instance v0, Lyi;

    .line 34
    .line 35
    const/4 v1, 0x0

    .line 36
    invoke-direct {v0, v1}, Lyi;-><init>(I)V

    .line 37
    .line 38
    .line 39
    invoke-interface {v2, v0}, Ljava/util/Map;->containsValue(Ljava/lang/Object;)Z

    .line 40
    .line 41
    .line 42
    move-result v0

    .line 43
    if-nez v0, :cond_0

    .line 44
    .line 45
    invoke-virtual {p0}, Lmbk;->y()V

    .line 46
    .line 47
    .line 48
    const/4 p0, 0x0

    .line 49
    goto :goto_0

    .line 50
    :cond_0
    new-instance p0, Lyi;

    .line 51
    .line 52
    invoke-direct {p0, v1}, Lyi;-><init>(I)V

    .line 53
    .line 54
    .line 55
    :goto_0
    return-object p0
.end method

.method public final y()V
    .locals 0

    .line 1
    iget-object p0, p0, Lmbk;->e:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter p0

    .line 4
    monitor-exit p0

    .line 5
    return-void
.end method

.method public final z()Laalt;
    .locals 5

    .line 1
    const-string v0, "CXCP-Camera2"

    .line 2
    .line 3
    iget-object v1, p0, Lmbk;->d:Ljava/lang/Object;

    .line 4
    .line 5
    monitor-enter v1

    .line 6
    :try_start_0
    iget-object v2, p0, Lmbk;->c:Ljava/lang/Object;

    .line 7
    .line 8
    new-instance v3, Lyk;

    .line 9
    .line 10
    invoke-direct {v3}, Lyk;-><init>()V

    .line 11
    .line 12
    .line 13
    invoke-interface {v2, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v3

    .line 17
    check-cast v3, Laalt;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 18
    .line 19
    if-eqz v3, :cond_0

    .line 20
    .line 21
    monitor-exit v1

    .line 22
    goto :goto_2

    .line 23
    :cond_0
    :try_start_1
    iget-object v3, p0, Lmbk;->e:Ljava/lang/Object;

    .line 24
    .line 25
    new-instance v4, Lyk;

    .line 26
    .line 27
    invoke-direct {v4}, Lyk;-><init>()V

    .line 28
    .line 29
    .line 30
    invoke-interface {v3, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v3

    .line 34
    check-cast v3, Lacjv;

    .line 35
    .line 36
    if-eqz v3, :cond_1

    .line 37
    .line 38
    new-instance v4, Laij;

    .line 39
    .line 40
    iget-object p0, p0, Lmbk;->b:Ljava/lang/Object;

    .line 41
    .line 42
    check-cast p0, Lzpm;

    .line 43
    .line 44
    invoke-direct {v4, p0}, Laij;-><init>(Lzpm;)V

    .line 45
    .line 46
    .line 47
    iget-object p0, v3, Lacjv;->a:Ljava/lang/Object;

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_1
    const/4 p0, 0x0

    .line 51
    :goto_0
    if-eqz p0, :cond_3

    .line 52
    .line 53
    const-string v3, "CXCP-Camera2"

    .line 54
    .line 55
    invoke-static {v0, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 56
    .line 57
    .line 58
    move-result v0

    .line 59
    if-eqz v0, :cond_2

    .line 60
    .line 61
    new-instance v0, Lyk;

    .line 62
    .line 63
    invoke-direct {v0}, Lyk;-><init>()V

    .line 64
    .line 65
    .line 66
    invoke-interface {v2, v0, p0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    goto :goto_1

    .line 70
    :cond_2
    const-string p0, "CameraBackendId(value=CXCP-Camera2)"

    .line 71
    .line 72
    const-string v0, "CameraBackendId(value=CXCP-Camera2)"

    .line 73
    .line 74
    const-string v2, "Unexpected backend id! Expected "

    .line 75
    .line 76
    const-string v3, " but it was actually "

    .line 77
    .line 78
    invoke-static {v0, p0, v2, v3}, La;->cu(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 83
    .line 84
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 85
    .line 86
    .line 87
    throw v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 88
    :cond_3
    :goto_1
    monitor-exit v1

    .line 89
    move-object v3, p0

    .line 90
    check-cast v3, Laalt;

    .line 91
    .line 92
    :goto_2
    return-object v3

    .line 93
    :catchall_0
    move-exception p0

    .line 94
    monitor-exit v1

    .line 95
    throw p0
.end method
