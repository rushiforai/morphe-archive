.class public final Ligl;
.super Ligh;
.source "PG"


# static fields
.field private static final s:Lxhg;


# instance fields
.field private final t:Landroid/content/Context;

.field private final u:Ligi;

.field private v:Landroid/graphics/drawable/Drawable;

.field private w:I

.field private x:I

.field private y:I

.field private z:I


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/languageselection/LanguageDraggableViewHolder"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ligl;->s:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lcom/google/android/apps/inputmethod/libs/languageselection/LanguageDraggableView;Ligi;)V
    .locals 0

    .line 1
    invoke-direct {p0, p2, p3}, Ligh;-><init>(Landroid/view/View;Ligi;)V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ligl;->t:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p3, p0, Ligl;->u:Ligi;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final F()V
    .locals 5

    .line 1
    iget-object v0, p0, Ligl;->v:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v1, p0, Ligl;->a:Landroid/view/View;

    .line 6
    .line 7
    invoke-virtual {v1, v0}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 8
    .line 9
    .line 10
    instance-of v0, v1, Ltqp;

    .line 11
    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    move-object v0, v1

    .line 15
    check-cast v0, Ltqp;

    .line 16
    .line 17
    invoke-virtual {p0}, Lku;->b()I

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    const/4 v3, -0x1

    .line 22
    if-eq v2, v3, :cond_0

    .line 23
    .line 24
    iget-object v3, p0, Ligl;->u:Ligi;

    .line 25
    .line 26
    invoke-virtual {v3}, Ligi;->gJ()I

    .line 27
    .line 28
    .line 29
    move-result v3

    .line 30
    invoke-interface {v0, v3, v2}, Ltqp;->a(II)V

    .line 31
    .line 32
    .line 33
    :cond_0
    iget v0, p0, Ligl;->w:I

    .line 34
    .line 35
    iget v2, p0, Ligl;->x:I

    .line 36
    .line 37
    iget v3, p0, Ligl;->y:I

    .line 38
    .line 39
    iget v4, p0, Ligl;->z:I

    .line 40
    .line 41
    invoke-virtual {v1, v0, v2, v3, v4}, Landroid/view/View;->setPadding(IIII)V

    .line 42
    .line 43
    .line 44
    const/4 v0, 0x0

    .line 45
    iput-object v0, p0, Ligl;->v:Landroid/graphics/drawable/Drawable;

    .line 46
    .line 47
    :cond_1
    return-void
.end method

.method public final G()V
    .locals 7

    .line 1
    iget-object v0, p0, Ligl;->v:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-nez v0, :cond_2

    .line 4
    .line 5
    :try_start_0
    iget-object v0, p0, Ligl;->t:Landroid/content/Context;

    .line 6
    .line 7
    invoke-virtual {v0}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const v1, 0x1010054

    .line 12
    .line 13
    .line 14
    const v2, 0x1010031

    .line 15
    .line 16
    .line 17
    filled-new-array {v1, v2}, [I

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-virtual {v0, v1}, Landroid/content/res/Resources$Theme;->obtainStyledAttributes([I)Landroid/content/res/TypedArray;

    .line 22
    .line 23
    .line 24
    move-result-object v1
    :try_end_0
    .catch Landroid/content/res/Resources$NotFoundException; {:try_start_0 .. :try_end_0} :catch_1

    .line 25
    iget-object v0, p0, Ligl;->a:Landroid/view/View;

    .line 26
    .line 27
    invoke-virtual {v0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    iput-object v2, p0, Ligl;->v:Landroid/graphics/drawable/Drawable;

    .line 32
    .line 33
    invoke-virtual {v0}, Landroid/view/View;->getPaddingLeft()I

    .line 34
    .line 35
    .line 36
    move-result v2

    .line 37
    iput v2, p0, Ligl;->w:I

    .line 38
    .line 39
    invoke-virtual {v0}, Landroid/view/View;->getPaddingTop()I

    .line 40
    .line 41
    .line 42
    move-result v2

    .line 43
    iput v2, p0, Ligl;->x:I

    .line 44
    .line 45
    invoke-virtual {v0}, Landroid/view/View;->getPaddingRight()I

    .line 46
    .line 47
    .line 48
    move-result v2

    .line 49
    iput v2, p0, Ligl;->y:I

    .line 50
    .line 51
    invoke-virtual {v0}, Landroid/view/View;->getPaddingBottom()I

    .line 52
    .line 53
    .line 54
    move-result v2

    .line 55
    iput v2, p0, Ligl;->z:I

    .line 56
    .line 57
    invoke-virtual {v1}, Landroid/content/res/TypedArray;->getIndexCount()I

    .line 58
    .line 59
    .line 60
    move-result p0

    .line 61
    const/4 v2, 0x0

    .line 62
    move v3, v2

    .line 63
    :goto_0
    if-ge v3, p0, :cond_1

    .line 64
    .line 65
    :try_start_1
    invoke-virtual {v1, v3, v2}, Landroid/content/res/TypedArray;->getColor(II)I

    .line 66
    .line 67
    .line 68
    move-result v4

    .line 69
    if-eqz v4, :cond_0

    .line 70
    .line 71
    new-instance v5, Landroid/graphics/drawable/ColorDrawable;

    .line 72
    .line 73
    invoke-direct {v5, v4}, Landroid/graphics/drawable/ColorDrawable;-><init>(I)V

    .line 74
    .line 75
    .line 76
    invoke-virtual {v0, v5}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 77
    .line 78
    .line 79
    goto :goto_1

    .line 80
    :catchall_0
    move-exception v0

    .line 81
    move-object p0, v0

    .line 82
    invoke-virtual {v1}, Landroid/content/res/TypedArray;->recycle()V

    .line 83
    .line 84
    .line 85
    throw p0

    .line 86
    :catch_0
    :cond_0
    :goto_1
    add-int/lit8 v3, v3, 0x1

    .line 87
    .line 88
    goto :goto_0

    .line 89
    :cond_1
    invoke-virtual {v1}, Landroid/content/res/TypedArray;->recycle()V

    .line 90
    .line 91
    .line 92
    goto :goto_2

    .line 93
    :catch_1
    move-exception v0

    .line 94
    move-object p0, v0

    .line 95
    move-object v6, p0

    .line 96
    sget-object p0, Ligl;->s:Lxhg;

    .line 97
    .line 98
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    const/16 v4, 0x4c

    .line 103
    .line 104
    const-string v5, "LanguageDraggableViewHolder.java"

    .line 105
    .line 106
    const-string v1, "Failed to obtain styled attributes"

    .line 107
    .line 108
    const-string v2, "com/google/android/apps/inputmethod/libs/languageselection/LanguageDraggableViewHolder"

    .line 109
    .line 110
    const-string v3, "onItemSelected"

    .line 111
    .line 112
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 113
    .line 114
    .line 115
    :cond_2
    :goto_2
    return-void
.end method
