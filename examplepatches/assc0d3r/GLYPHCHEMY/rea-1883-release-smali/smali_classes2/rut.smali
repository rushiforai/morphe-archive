.class final Lrut;
.super Landroid/graphics/drawable/Drawable$ConstantState;
.source "PG"


# instance fields
.field final a:Landroid/graphics/Bitmap;

.field final b:F

.field final c:Landroid/graphics/Paint;

.field final d:I

.field final e:I

.field final f:I

.field final g:I

.field final h:I

.field final i:Landroid/graphics/Shader$TileMode;

.field final j:Landroid/content/Context;

.field final k:F

.field final l:F

.field m:Landroid/content/res/ColorStateList;

.field n:Landroid/graphics/PorterDuff$Mode;


# direct methods
.method public constructor <init>(Landroid/graphics/Bitmap;IIIIILandroid/graphics/Shader$TileMode;Landroid/content/Context;F)V
    .locals 3

    .line 70
    invoke-direct {p0}, Landroid/graphics/drawable/Drawable$ConstantState;-><init>()V

    sget-object v0, Landroid/graphics/PorterDuff$Mode;->SRC_IN:Landroid/graphics/PorterDuff$Mode;

    iput-object v0, p0, Lrut;->n:Landroid/graphics/PorterDuff$Mode;

    iput-object p1, p0, Lrut;->a:Landroid/graphics/Bitmap;

    const/high16 v0, 0x3f800000    # 1.0f

    iput v0, p0, Lrut;->b:F

    new-instance v1, Landroid/graphics/Paint;

    const/4 v2, 0x6

    .line 71
    invoke-direct {v1, v2}, Landroid/graphics/Paint;-><init>(I)V

    iput-object v1, p0, Lrut;->c:Landroid/graphics/Paint;

    iput p2, p0, Lrut;->d:I

    iput p3, p0, Lrut;->e:I

    iput p4, p0, Lrut;->f:I

    iput p5, p0, Lrut;->g:I

    iput p6, p0, Lrut;->h:I

    iput-object p7, p0, Lrut;->i:Landroid/graphics/Shader$TileMode;

    iput-object p8, p0, Lrut;->j:Landroid/content/Context;

    iput p9, p0, Lrut;->k:F

    if-nez p5, :cond_0

    if-nez p6, :cond_0

    iput v0, p0, Lrut;->l:F

    goto :goto_0

    .line 72
    :cond_0
    invoke-virtual {p1}, Landroid/graphics/Bitmap;->getWidth()I

    move-result p2

    int-to-float p2, p2

    .line 73
    invoke-virtual {p1}, Landroid/graphics/Bitmap;->getHeight()I

    move-result p1

    int-to-float p1, p1

    float-to-int p2, p2

    float-to-int p1, p1

    .line 74
    invoke-static {p2, p1, p5, p6, p4}, Lruu;->a(IIIII)F

    move-result p1

    iput p1, p0, Lrut;->l:F

    :goto_0
    return-void
.end method

.method public constructor <init>(Lrut;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Landroid/graphics/drawable/Drawable$ConstantState;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Landroid/graphics/PorterDuff$Mode;->SRC_IN:Landroid/graphics/PorterDuff$Mode;

    .line 5
    .line 6
    iput-object v0, p0, Lrut;->n:Landroid/graphics/PorterDuff$Mode;

    .line 7
    .line 8
    iget-object v0, p1, Lrut;->a:Landroid/graphics/Bitmap;

    .line 9
    .line 10
    iput-object v0, p0, Lrut;->a:Landroid/graphics/Bitmap;

    .line 11
    .line 12
    iget v0, p1, Lrut;->b:F

    .line 13
    .line 14
    iput v0, p0, Lrut;->b:F

    .line 15
    .line 16
    new-instance v0, Landroid/graphics/Paint;

    .line 17
    .line 18
    iget-object v1, p1, Lrut;->c:Landroid/graphics/Paint;

    .line 19
    .line 20
    invoke-direct {v0, v1}, Landroid/graphics/Paint;-><init>(Landroid/graphics/Paint;)V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lrut;->c:Landroid/graphics/Paint;

    .line 24
    .line 25
    iget-object v0, p1, Lrut;->m:Landroid/content/res/ColorStateList;

    .line 26
    .line 27
    iput-object v0, p0, Lrut;->m:Landroid/content/res/ColorStateList;

    .line 28
    .line 29
    iget-object v0, p1, Lrut;->n:Landroid/graphics/PorterDuff$Mode;

    .line 30
    .line 31
    iput-object v0, p0, Lrut;->n:Landroid/graphics/PorterDuff$Mode;

    .line 32
    .line 33
    iget v0, p1, Lrut;->d:I

    .line 34
    .line 35
    iput v0, p0, Lrut;->d:I

    .line 36
    .line 37
    iget v0, p1, Lrut;->e:I

    .line 38
    .line 39
    iput v0, p0, Lrut;->e:I

    .line 40
    .line 41
    iget v0, p1, Lrut;->f:I

    .line 42
    .line 43
    iput v0, p0, Lrut;->f:I

    .line 44
    .line 45
    iget v0, p1, Lrut;->g:I

    .line 46
    .line 47
    iput v0, p0, Lrut;->g:I

    .line 48
    .line 49
    iget v0, p1, Lrut;->h:I

    .line 50
    .line 51
    iput v0, p0, Lrut;->h:I

    .line 52
    .line 53
    iget-object v0, p1, Lrut;->i:Landroid/graphics/Shader$TileMode;

    .line 54
    .line 55
    iput-object v0, p0, Lrut;->i:Landroid/graphics/Shader$TileMode;

    .line 56
    .line 57
    iget-object v0, p1, Lrut;->j:Landroid/content/Context;

    .line 58
    .line 59
    iput-object v0, p0, Lrut;->j:Landroid/content/Context;

    .line 60
    .line 61
    iget v0, p1, Lrut;->k:F

    .line 62
    .line 63
    iput v0, p0, Lrut;->k:F

    .line 64
    .line 65
    iget p1, p1, Lrut;->l:F

    .line 66
    .line 67
    iput p1, p0, Lrut;->l:F

    .line 68
    .line 69
    return-void
.end method


# virtual methods
.method public final getChangingConfigurations()I
    .locals 0

    .line 1
    iget-object p0, p0, Lrut;->m:Landroid/content/res/ColorStateList;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/content/res/ColorStateList;->getChangingConfigurations()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return p0
.end method

.method public final newDrawable()Landroid/graphics/drawable/Drawable;
    .locals 1

    .line 1
    new-instance v0, Lruu;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Lruu;-><init>(Lrut;)V

    .line 4
    .line 5
    .line 6
    return-object v0
.end method
