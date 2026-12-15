.class public final Lkfs;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lokn;


# static fields
.field public static final a:Lomh;


# instance fields
.field b:Z

.field public c:Landroid/widget/TextView;

.field public d:Z

.field public e:Z

.field public final f:Lpvx;

.field private final g:Lpgl;

.field private final h:Lmtp;

.field private i:Loki;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "text_preview_show_centered_text_around_cursor"

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sput-object v0, Lkfs;->a:Lomh;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lkfo;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Lkfo;-><init>(Lkfs;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lkfs;->f:Lpvx;

    .line 10
    .line 11
    new-instance v0, Lkfp;

    .line 12
    .line 13
    invoke-direct {v0, p0}, Lkfp;-><init>(Lkfs;)V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lkfs;->g:Lpgl;

    .line 17
    .line 18
    new-instance v0, Lkfq;

    .line 19
    .line 20
    invoke-direct {v0, p0}, Lkfq;-><init>(Lkfs;)V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lkfs;->h:Lmtp;

    .line 24
    .line 25
    return-void
.end method

.method public static b(Landroid/text/TextPaint;Ljava/lang/String;I)F
    .locals 1

    .line 1
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-ltz p2, :cond_0

    .line 12
    .line 13
    if-ge p2, v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {p1, p2}, Ljava/lang/String;->charAt(I)C

    .line 16
    .line 17
    .line 18
    move-result p1

    .line 19
    invoke-static {p1}, Ljava/lang/String;->valueOf(C)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    invoke-virtual {p0, p1}, Landroid/text/TextPaint;->measureText(Ljava/lang/String;)F

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    goto :goto_0

    .line 28
    :cond_0
    const/4 p0, 0x0

    .line 29
    :goto_0
    return p0
.end method

.method public static t(Landroid/widget/TextView;Ljava/lang/CharSequence;Z)V
    .locals 0

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    invoke-interface {p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    const-string p2, "."

    .line 8
    .line 9
    invoke-virtual {p1, p2, p2}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    :cond_0
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final D()Lpnp;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final R()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lkfs;->c()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final V(Ljava/util/Map;Lojw;)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lkfs;->e()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final W()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic Y()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final Z(Z)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final ac(Loki;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lkfs;->i:Loki;

    .line 2
    .line 3
    return-void
.end method

.method public final ae(IIII)V
    .locals 0

    .line 1
    invoke-static {}, Lpgm;->a()Lpfx;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-virtual {p0, p1}, Lkfs;->u(Lpfx;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final c()V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lkfs;->b:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    iput-boolean v0, p0, Lkfs;->b:Z

    .line 7
    .line 8
    invoke-virtual {p0}, Lkfs;->v()Loki;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    const/4 v0, 0x0

    .line 13
    const/4 v1, 0x1

    .line 14
    invoke-virtual {p0, v0, v1}, Loki;->ae(Landroid/view/View;Z)V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 2
    return-void
.end method

.method public final e()V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lkfs;->v()Loki;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Loki;->j()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-static {v0}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    new-instance v2, Landroid/widget/FrameLayout;

    .line 14
    .line 15
    invoke-direct {v2, v0}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 16
    .line 17
    .line 18
    const/4 v0, 0x0

    .line 19
    const v3, 0x7f0e07db

    .line 20
    .line 21
    .line 22
    invoke-virtual {v1, v3, v2, v0}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    const v1, 0x7f0b298e

    .line 27
    .line 28
    .line 29
    invoke-virtual {v0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    check-cast v1, Landroid/widget/TextView;

    .line 34
    .line 35
    iput-object v1, p0, Lkfs;->c:Landroid/widget/TextView;

    .line 36
    .line 37
    invoke-virtual {p0}, Lkfs;->v()Loki;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    const/4 v2, 0x1

    .line 42
    invoke-virtual {v1, v0, v2}, Loki;->ae(Landroid/view/View;Z)V

    .line 43
    .line 44
    .line 45
    iput-boolean v2, p0, Lkfs;->b:Z

    .line 46
    .line 47
    invoke-static {}, Lpgm;->a()Lpfx;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    invoke-virtual {p0, v0}, Lkfs;->u(Lpfx;)V

    .line 52
    .line 53
    .line 54
    return-void
.end method

.method public final fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 0

    .line 1
    invoke-static {p2}, Lodi;->Q(Landroid/view/inputmethod/EditorInfo;)Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    iput-boolean p1, p0, Lkfs;->d:Z

    .line 6
    .line 7
    iget-object p1, p0, Lkfs;->h:Lmtp;

    .line 8
    .line 9
    sget-object p2, Lnqi;->b:Lnqi;

    .line 10
    .line 11
    invoke-virtual {p1, p2}, Lmtp;->e(Ljava/util/concurrent/Executor;)V

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Lkfs;->g:Lpgl;

    .line 15
    .line 16
    invoke-virtual {p0, p2}, Lpgl;->i(Ljava/util/concurrent/Executor;)V

    .line 17
    .line 18
    .line 19
    const/4 p0, 0x1

    .line 20
    return p0
.end method

.method public final synthetic ga()V
    .locals 0

    .line 1
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 0

    .line 1
    const-string p0, "TextPreviewExtension.onCreate"

    .line 2
    .line 3
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string p0, "Must be created on the UI thread"

    .line 7
    .line 8
    :try_start_0
    invoke-static {p0}, Lpjh;->aC(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    .line 10
    .line 11
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 12
    .line 13
    .line 14
    return-void

    .line 15
    :catchall_0
    move-exception p0

    .line 16
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 17
    .line 18
    .line 19
    throw p0
.end method

.method public final gc()V
    .locals 1

    .line 1
    const-string v0, "TextPreviewExtension.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "Must be created on the UI thread"

    .line 7
    .line 8
    :try_start_0
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lkfs;->i:Loki;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {v0}, Loki;->aq()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    invoke-virtual {p0}, Lkfs;->hp()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 22
    .line 23
    .line 24
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 25
    .line 26
    .line 27
    return-void

    .line 28
    :catchall_0
    move-exception p0

    .line 29
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 30
    .line 31
    .line 32
    throw p0
.end method

.method public final synthetic gd(JJ)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic ge()V
    .locals 0

    .line 1
    return-void
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "TextPreviewExtension"

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic gk(Lpho;Landroid/view/inputmethod/EditorInfo;)J
    .locals 0

    .line 1
    const-wide/16 p0, 0x0

    .line 2
    .line 3
    return-wide p0
.end method

.method public final synthetic gy(Lqge;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic hD(Lpho;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic hE()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final synthetic hF()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final synthetic hG(Loki;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic hH()V
    .locals 0

    .line 1
    return-void
.end method

.method public final hp()V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lkfs;->c()V

    .line 2
    .line 3
    .line 4
    iget-boolean v0, p0, Lkfs;->e:Z

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0}, Lkfs;->v()Loki;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    invoke-virtual {v0}, Loki;->A()Lpvz;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    iget-object v1, p0, Lkfs;->f:Lpvx;

    .line 17
    .line 18
    sget-object v2, Lqgi;->d:Lqgi;

    .line 19
    .line 20
    check-cast v0, Lpwo;

    .line 21
    .line 22
    const/4 v3, 0x0

    .line 23
    invoke-virtual {v0, v3, v2, v1}, Lpwo;->C(Lqge;Lqgi;Lpvx;)V

    .line 24
    .line 25
    .line 26
    const/4 v0, 0x0

    .line 27
    iput-boolean v0, p0, Lkfs;->e:Z

    .line 28
    .line 29
    :cond_0
    iget-object v0, p0, Lkfs;->g:Lpgl;

    .line 30
    .line 31
    invoke-virtual {v0}, Lpgl;->j()V

    .line 32
    .line 33
    .line 34
    iget-object p0, p0, Lkfs;->h:Lmtp;

    .line 35
    .line 36
    invoke-virtual {p0}, Lmtp;->g()V

    .line 37
    .line 38
    .line 39
    return-void
.end method

.method public final synthetic k(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final u(Lpfx;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lkfs;->c:Landroid/widget/TextView;

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    iget-object v1, p0, Lkfs;->i:Loki;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    invoke-static {v1}, Lpjh;->G(Loki;)Lpfg;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    invoke-interface {v1}, Lpfg;->I()Landroid/view/inputmethod/ExtractedText;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    if-eqz v1, :cond_0

    .line 19
    .line 20
    iget-object v3, v1, Landroid/view/inputmethod/ExtractedText;->text:Ljava/lang/CharSequence;

    .line 21
    .line 22
    if-eqz v3, :cond_0

    .line 23
    .line 24
    new-instance p1, Lkfr;

    .line 25
    .line 26
    iget-object v3, v1, Landroid/view/inputmethod/ExtractedText;->text:Ljava/lang/CharSequence;

    .line 27
    .line 28
    iget v1, v1, Landroid/view/inputmethod/ExtractedText;->selectionEnd:I

    .line 29
    .line 30
    invoke-direct {p1, v3, v1}, Lkfr;-><init>(Ljava/lang/CharSequence;I)V

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_0
    if-eqz p1, :cond_1

    .line 35
    .line 36
    new-instance v1, Lkfr;

    .line 37
    .line 38
    invoke-virtual {p1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 39
    .line 40
    .line 41
    move-result-object v3

    .line 42
    invoke-virtual {p1}, Lpfx;->d()I

    .line 43
    .line 44
    .line 45
    move-result p1

    .line 46
    invoke-direct {v1, v3, p1}, Lkfr;-><init>(Ljava/lang/CharSequence;I)V

    .line 47
    .line 48
    .line 49
    move-object p1, v1

    .line 50
    goto :goto_0

    .line 51
    :cond_1
    move-object p1, v2

    .line 52
    :goto_0
    if-eqz p1, :cond_3

    .line 53
    .line 54
    sget-object v1, Lkfs;->a:Lomh;

    .line 55
    .line 56
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v1

    .line 60
    check-cast v1, Ljava/lang/Boolean;

    .line 61
    .line 62
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 63
    .line 64
    .line 65
    move-result v1

    .line 66
    if-eqz v1, :cond_2

    .line 67
    .line 68
    new-instance v1, Ljxh;

    .line 69
    .line 70
    const/4 v3, 0x6

    .line 71
    invoke-direct {v1, p0, p1, v3, v2}, Ljxh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->post(Ljava/lang/Runnable;)Z

    .line 75
    .line 76
    .line 77
    goto :goto_1

    .line 78
    :cond_2
    iget-object v1, p1, Lkfr;->a:Ljava/lang/CharSequence;

    .line 79
    .line 80
    iget p1, p1, Lkfr;->b:I

    .line 81
    .line 82
    invoke-interface {v1}, Ljava/lang/CharSequence;->length()I

    .line 83
    .line 84
    .line 85
    move-result v2

    .line 86
    const/4 v3, 0x0

    .line 87
    invoke-static {p1, v3, v2}, Lbou;->r(III)I

    .line 88
    .line 89
    .line 90
    move-result p1

    .line 91
    invoke-interface {v1, v3, p1}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 92
    .line 93
    .line 94
    move-result-object p1

    .line 95
    iget-boolean p0, p0, Lkfs;->d:Z

    .line 96
    .line 97
    invoke-static {v0, p1, p0}, Lkfs;->t(Landroid/widget/TextView;Ljava/lang/CharSequence;Z)V

    .line 98
    .line 99
    .line 100
    :cond_3
    :goto_1
    return-void
.end method

.method public final v()Loki;
    .locals 1

    .line 1
    iget-object p0, p0, Lkfs;->i:Loki;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    return-object p0

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 7
    .line 8
    const-string v0, "Delegate is null! Openable extensions must not be interacted with unless they have a non-null delegate."

    .line 9
    .line 10
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final y()V
    .locals 0

    .line 1
    return-void
.end method
