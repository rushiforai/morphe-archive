.class public final Ledc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldyk;
.implements Ldyh;


# instance fields
.field private final synthetic $cid:I

.field private final a:Ljava/lang/Object;

.field private final b:Ljava/lang/Object;


# direct methods
.method private constructor <init>(Landroid/content/res/Resources;Ldyk;I)V
    .locals 0

    .line 21
    iput p3, p0, Ledc;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    invoke-static {p1}, Ldtk;->q(Ljava/lang/Object;)V

    iput-object p1, p0, Ledc;->a:Ljava/lang/Object;

    iput-object p2, p0, Ledc;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/graphics/Bitmap;Ldys;I)V
    .locals 0

    .line 1
    iput p3, p0, Ledc;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const-string p3, "Bitmap must not be null"

    .line 7
    .line 8
    invoke-static {p1, p3}, La;->al(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iput-object p1, p0, Ledc;->a:Ljava/lang/Object;

    .line 12
    .line 13
    const-string p1, "BitmapPool must not be null"

    .line 14
    .line 15
    invoke-static {p2, p1}, La;->al(Ljava/lang/Object;Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    iput-object p2, p0, Ledc;->b:Ljava/lang/Object;

    .line 19
    .line 20
    return-void
.end method

.method public static f(Landroid/content/res/Resources;Ldyk;)Ldyk;
    .locals 2

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x0

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    new-instance v0, Ledc;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    invoke-direct {v0, p0, p1, v1}, Ledc;-><init>(Landroid/content/res/Resources;Ldyk;I)V

    .line 9
    .line 10
    .line 11
    move-object p0, v0

    .line 12
    :goto_0
    return-object p0
.end method

.method public static g(Landroid/graphics/Bitmap;Ldys;)Ledc;
    .locals 2

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x0

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    new-instance v0, Ledc;

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    invoke-direct {v0, p0, p1, v1}, Ledc;-><init>(Landroid/graphics/Bitmap;Ldys;I)V

    .line 9
    .line 10
    .line 11
    move-object p0, v0

    .line 12
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final a()I
    .locals 1

    .line 1
    iget v0, p0, Ledc;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Ledc;->a:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast p0, Landroid/graphics/Bitmap;

    .line 8
    .line 9
    invoke-static {p0}, Lehk;->a(Landroid/graphics/Bitmap;)I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iget-object p0, p0, Ledc;->b:Ljava/lang/Object;

    .line 15
    .line 16
    invoke-interface {p0}, Ldyk;->a()I

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    :goto_0
    return p0
.end method

.method public final b()Ljava/lang/Class;
    .locals 0

    .line 1
    iget p0, p0, Ledc;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const-class p0, Landroid/graphics/Bitmap;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const-class p0, Landroid/graphics/drawable/BitmapDrawable;

    .line 9
    .line 10
    :goto_0
    return-object p0
.end method

.method public final synthetic c()Ljava/lang/Object;
    .locals 2

    .line 1
    iget v0, p0, Ledc;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Ledc;->a:Ljava/lang/Object;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    iget-object v0, p0, Ledc;->b:Ljava/lang/Object;

    .line 9
    .line 10
    new-instance v1, Landroid/graphics/drawable/BitmapDrawable;

    .line 11
    .line 12
    invoke-interface {v0}, Ldyk;->c()Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Landroid/graphics/Bitmap;

    .line 17
    .line 18
    iget-object p0, p0, Ledc;->a:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast p0, Landroid/content/res/Resources;

    .line 21
    .line 22
    invoke-direct {v1, p0, v0}, Landroid/graphics/drawable/BitmapDrawable;-><init>(Landroid/content/res/Resources;Landroid/graphics/Bitmap;)V

    .line 23
    .line 24
    .line 25
    move-object p0, v1

    .line 26
    :goto_0
    return-object p0
.end method

.method public final d()V
    .locals 1

    .line 1
    iget v0, p0, Ledc;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Ledc;->a:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast p0, Landroid/graphics/Bitmap;

    .line 8
    .line 9
    invoke-virtual {p0}, Landroid/graphics/Bitmap;->prepareToDraw()V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    iget-object p0, p0, Ledc;->b:Ljava/lang/Object;

    .line 14
    .line 15
    instance-of v0, p0, Ldyh;

    .line 16
    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    check-cast p0, Ldyh;

    .line 20
    .line 21
    invoke-interface {p0}, Ldyh;->d()V

    .line 22
    .line 23
    .line 24
    :cond_1
    :goto_0
    return-void
.end method

.method public final e()V
    .locals 2

    .line 1
    iget v0, p0, Ledc;->$cid:I

    .line 2
    .line 3
    iget-object v1, p0, Ledc;->b:Ljava/lang/Object;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Ledc;->a:Ljava/lang/Object;

    .line 8
    .line 9
    check-cast p0, Landroid/graphics/Bitmap;

    .line 10
    .line 11
    invoke-interface {v1, p0}, Ldys;->d(Landroid/graphics/Bitmap;)V

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    invoke-interface {v1}, Ldyk;->e()V

    .line 16
    .line 17
    .line 18
    :goto_0
    return-void
.end method
