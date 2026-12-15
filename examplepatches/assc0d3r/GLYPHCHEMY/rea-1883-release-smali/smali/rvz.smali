.class public final Lrvz;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field static final a:Lomh;

.field public static final b:Lomh;


# instance fields
.field public c:Landroid/content/Context;

.field public d:Landroid/view/Window;

.field public e:Z

.field public f:Ljava/lang/Runnable;

.field public g:Landroid/view/inputmethod/EditorInfo;

.field public final h:Lrvw;

.field private i:Lj$/util/OptionalInt;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "transparent_nav_bar_in_floating"

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sput-object v0, Lrvz;->a:Lomh;

    .line 9
    .line 10
    const-string v0, "disable_hide_nav_bar"

    .line 11
    .line 12
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sput-object v0, Lrvz;->b:Lomh;

    .line 17
    .line 18
    return-void
.end method

.method public constructor <init>(Lrvw;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Leux;

    .line 5
    .line 6
    const/16 v1, 0xc

    .line 7
    .line 8
    invoke-direct {v0, v1}, Leux;-><init>(I)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Lrvz;->f:Ljava/lang/Runnable;

    .line 12
    .line 13
    invoke-static {}, Lj$/util/OptionalInt;->empty()Lj$/util/OptionalInt;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    iput-object v0, p0, Lrvz;->i:Lj$/util/OptionalInt;

    .line 18
    .line 19
    iput-object p1, p0, Lrvz;->h:Lrvw;

    .line 20
    .line 21
    return-void
.end method

.method public static a(Lnin;I)I
    .locals 1

    .line 1
    invoke-interface {p0, p1}, Lnin;->c(I)Landroid/content/res/ColorStateList;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    invoke-static {p0}, Landroid/graphics/Color;->alpha(I)I

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    const/16 v0, 0xff

    .line 16
    .line 17
    if-eq p1, v0, :cond_1

    .line 18
    .line 19
    :cond_0
    const/4 p0, 0x0

    .line 20
    :cond_1
    return p0
.end method

.method public static b(Landroid/view/inputmethod/EditorInfo;)I
    .locals 3

    .line 1
    iget-object v0, p0, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/16 v2, 0x1c

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    iget-object p0, p0, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 9
    .line 10
    const-string v0, "com.android.systemui"

    .line 11
    .line 12
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    if-eqz p0, :cond_0

    .line 17
    .line 18
    sget p0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 19
    .line 20
    if-eq p0, v2, :cond_2

    .line 21
    .line 22
    :cond_0
    sget p0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 23
    .line 24
    if-lt p0, v2, :cond_2

    .line 25
    .line 26
    sget p0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 27
    .line 28
    if-ne p0, v2, :cond_1

    .line 29
    .line 30
    const/4 v1, 0x1

    .line 31
    goto :goto_0

    .line 32
    :cond_1
    const/4 v1, 0x2

    .line 33
    :cond_2
    :goto_0
    return v1
.end method

.method public static h(Landroid/view/Window;Z)V
    .locals 2

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x22

    .line 4
    .line 5
    if-lt v0, v1, :cond_1

    .line 6
    .line 7
    invoke-virtual {p0}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/View;)Landroid/view/WindowInsetsController;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    if-eqz p0, :cond_1

    .line 16
    .line 17
    if-eqz p1, :cond_0

    .line 18
    .line 19
    invoke-static {}, La$$ExternalSyntheticApiModelOutline0;->m$6()I

    .line 20
    .line 21
    .line 22
    move-result p1

    .line 23
    invoke-static {p0, p1}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/WindowInsetsController;I)V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    sget-object p1, Lrvz;->b:Lomh;

    .line 28
    .line 29
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    check-cast p1, Ljava/lang/Boolean;

    .line 34
    .line 35
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 36
    .line 37
    .line 38
    move-result p1

    .line 39
    if-nez p1, :cond_1

    .line 40
    .line 41
    invoke-static {}, La$$ExternalSyntheticApiModelOutline0;->m$6()I

    .line 42
    .line 43
    .line 44
    move-result p1

    .line 45
    invoke-static {p0, p1}, Lqy$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/WindowInsetsController;I)V

    .line 46
    .line 47
    .line 48
    :cond_1
    :goto_0
    return-void
.end method

.method public static i(Landroid/view/Window;Z)V
    .locals 3

    .line 1
    invoke-virtual {p0}, Landroid/view/Window;->getAttributes()Landroid/view/WindowManager$LayoutParams;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget v0, v0, Landroid/view/WindowManager$LayoutParams;->flags:I

    .line 6
    .line 7
    const/high16 v1, -0x80000000

    .line 8
    .line 9
    and-int/2addr v0, v1

    .line 10
    const/4 v2, 0x1

    .line 11
    if-eq v2, p1, :cond_0

    .line 12
    .line 13
    const/4 p1, 0x0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    move p1, v1

    .line 16
    :goto_0
    if-eq v0, p1, :cond_1

    .line 17
    .line 18
    invoke-virtual {p0, p1, v1}, Landroid/view/Window;->setFlags(II)V

    .line 19
    .line 20
    .line 21
    :cond_1
    return-void
.end method


# virtual methods
.method public final c()V
    .locals 6

    .line 1
    iget-object v0, p0, Lrvz;->i:Lj$/util/OptionalInt;

    .line 2
    .line 3
    invoke-virtual {v0}, Lj$/util/OptionalInt;->isPresent()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    iget-object v0, p0, Lrvz;->i:Lj$/util/OptionalInt;

    .line 10
    .line 11
    invoke-virtual {v0}, Lj$/util/OptionalInt;->getAsInt()I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    iget-object v1, p0, Lrvz;->d:Landroid/view/Window;

    .line 16
    .line 17
    if-eqz v1, :cond_2

    .line 18
    .line 19
    invoke-static {v0}, Lk$$ExternalSyntheticApiModelOutline0;->m(I)F

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    const/high16 v3, 0x3f000000    # 0.5f

    .line 24
    .line 25
    cmpl-float v2, v2, v3

    .line 26
    .line 27
    const/4 v3, 0x1

    .line 28
    const/4 v4, 0x0

    .line 29
    if-lez v2, :cond_0

    .line 30
    .line 31
    move v2, v3

    .line 32
    goto :goto_0

    .line 33
    :cond_0
    move v2, v4

    .line 34
    :goto_0
    new-instance v5, Lrvx;

    .line 35
    .line 36
    invoke-direct {v5}, Lrvx;-><init>()V

    .line 37
    .line 38
    .line 39
    invoke-virtual {v5, v4}, Lrvx;->b(I)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {v5, v4}, Lrvx;->c(Z)V

    .line 43
    .line 44
    .line 45
    invoke-virtual {v5, v0}, Lrvx;->d(I)V

    .line 46
    .line 47
    .line 48
    invoke-virtual {v5, v2}, Lrvx;->c(Z)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {v5}, Lrvx;->a()Lrvy;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    invoke-virtual {p0, v1, v0}, Lrvz;->g(Landroid/view/Window;Lrvy;)V

    .line 56
    .line 57
    .line 58
    invoke-static {v1, v3}, Lrvz;->h(Landroid/view/Window;Z)V

    .line 59
    .line 60
    .line 61
    goto :goto_1

    .line 62
    :cond_1
    iget-object p0, p0, Lrvz;->f:Ljava/lang/Runnable;

    .line 63
    .line 64
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 65
    .line 66
    .line 67
    :cond_2
    :goto_1
    return-void
.end method

.method public final d()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lrvz;->e:Z

    .line 3
    .line 4
    return-void
.end method

.method public final e()V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lrvz;->c:Landroid/content/Context;

    .line 3
    .line 4
    iput-object v0, p0, Lrvz;->d:Landroid/view/Window;

    .line 5
    .line 6
    new-instance v0, Leux;

    .line 7
    .line 8
    const/16 v1, 0xb

    .line 9
    .line 10
    invoke-direct {v0, v1}, Leux;-><init>(I)V

    .line 11
    .line 12
    .line 13
    iput-object v0, p0, Lrvz;->f:Ljava/lang/Runnable;

    .line 14
    .line 15
    invoke-static {}, Lj$/util/OptionalInt;->empty()Lj$/util/OptionalInt;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    iput-object v0, p0, Lrvz;->i:Lj$/util/OptionalInt;

    .line 20
    .line 21
    return-void
.end method

.method public final f()V
    .locals 1

    .line 1
    iget-object v0, p0, Lrvz;->d:Landroid/view/Window;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lrvz;->g:Landroid/view/inputmethod/EditorInfo;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-boolean v0, p0, Lrvz;->e:Z

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    const/4 v0, 0x1

    .line 14
    iput-boolean v0, p0, Lrvz;->e:Z

    .line 15
    .line 16
    invoke-virtual {p0}, Lrvz;->c()V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method final g(Landroid/view/Window;Lrvy;)V
    .locals 5

    .line 1
    iget v0, p2, Lrvy;->a:I

    .line 2
    .line 3
    invoke-virtual {p1}, Landroid/view/Window;->getNavigationBarColor()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eq v0, v1, :cond_0

    .line 8
    .line 9
    invoke-virtual {p1, v0}, Landroid/view/Window;->setNavigationBarColor(I)V

    .line 10
    .line 11
    .line 12
    :cond_0
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 13
    .line 14
    const/16 v2, 0x1c

    .line 15
    .line 16
    if-lt v1, v2, :cond_1

    .line 17
    .line 18
    iget v1, p2, Lrvy;->b:I

    .line 19
    .line 20
    invoke-static {p1}, Lojg$$ExternalSyntheticApiModelOutline6;->m(Landroid/view/Window;)I

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    if-eq v1, v2, :cond_1

    .line 25
    .line 26
    invoke-static {p1, v1}, Lojg$$ExternalSyntheticApiModelOutline6;->m(Landroid/view/Window;I)V

    .line 27
    .line 28
    .line 29
    :cond_1
    iget-object v1, p2, Lrvy;->c:Lj$/util/OptionalInt;

    .line 30
    .line 31
    iget-object p0, p0, Lrvz;->h:Lrvw;

    .line 32
    .line 33
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    new-instance v2, Lrvu;

    .line 37
    .line 38
    const/4 v3, 0x1

    .line 39
    invoke-direct {v2, p0, v3}, Lrvu;-><init>(Lrvw;I)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {v1, v2}, Lj$/util/OptionalInt;->ifPresent(Ljava/util/function/IntConsumer;)V

    .line 43
    .line 44
    .line 45
    iget-object v1, p2, Lrvy;->d:Lj$/util/OptionalInt;

    .line 46
    .line 47
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    new-instance v2, Lrvu;

    .line 51
    .line 52
    const/4 v4, 0x0

    .line 53
    invoke-direct {v2, p0, v4}, Lrvu;-><init>(Lrvw;I)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {v1, v2}, Lj$/util/OptionalInt;->ifPresent(Ljava/util/function/IntConsumer;)V

    .line 57
    .line 58
    .line 59
    invoke-static {p1, v3}, Lrvz;->i(Landroid/view/Window;Z)V

    .line 60
    .line 61
    .line 62
    iget-boolean p1, p2, Lrvy;->e:Z

    .line 63
    .line 64
    invoke-interface {p0, p1}, Lrvw;->H(Z)V

    .line 65
    .line 66
    .line 67
    invoke-interface {p0, v0}, Lrvw;->z(I)V

    .line 68
    .line 69
    .line 70
    return-void
.end method
