.class public Lbov;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static a:Lbov;


# direct methods
.method public constructor <init>([B)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method static a(Landroid/view/View;Landroid/view/WindowInsets;)Landroid/view/WindowInsets;
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Landroid/view/View;->dispatchApplyWindowInsets(Landroid/view/WindowInsets;)Landroid/view/WindowInsets;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method static b(Landroid/view/View;)Ljava/lang/CharSequence;
    .locals 0

    .line 1
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/View;)Ljava/lang/CharSequence;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method static c(Landroid/view/View;Ljava/lang/CharSequence;)V
    .locals 0

    .line 1
    invoke-static {p0, p1}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static d(ZLbot;)V
    .locals 0

    .line 1
    invoke-virtual {p1, p0}, Lbot;->h(Z)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static e(ZLbot;)V
    .locals 0

    .line 1
    invoke-virtual {p1, p0}, Lbot;->i(Z)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static g(Lcjr;Lclq;)V
    .locals 0

    .line 1
    iget-object p1, p1, Lclq;->a:Lckz;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lcjr;->a(Lckz;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public static h(Landroid/opengl/EGLDisplay;I)Lcfw;
    .locals 4

    .line 1
    const-string v0, "eglDisplay"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object v0, Landroidx/opengl/EGLBindings;->Companion:Landroidx/opengl/EGLBindings$Companion;

    .line 7
    .line 8
    invoke-virtual {p0}, Landroid/opengl/EGLDisplay;->getNativeHandle()J

    .line 9
    .line 10
    .line 11
    move-result-wide v1

    .line 12
    const/4 p0, 0x0

    .line 13
    invoke-virtual {v0, v1, v2, p1, p0}, Landroidx/opengl/EGLBindings$Companion;->nCreateSyncKHR(JI[I)J

    .line 14
    .line 15
    .line 16
    move-result-wide v0

    .line 17
    const-wide/16 v2, 0x0

    .line 18
    .line 19
    cmp-long p1, v0, v2

    .line 20
    .line 21
    if-eqz p1, :cond_0

    .line 22
    .line 23
    new-instance p0, Lcfw;

    .line 24
    .line 25
    invoke-direct {p0, v0, v1}, Lcfw;-><init>(J)V

    .line 26
    .line 27
    .line 28
    :cond_0
    return-object p0
.end method

.method public static i(Landroid/view/View;Lcfl;)V
    .locals 1

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const v0, 0x7f0b2a26

    .line 7
    .line 8
    .line 9
    invoke-virtual {p0, v0, p1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public f(Ljava/lang/CharSequence;)Z
    .locals 0

    .line 1
    instance-of p0, p1, Lbmm;

    .line 2
    .line 3
    return p0
.end method
