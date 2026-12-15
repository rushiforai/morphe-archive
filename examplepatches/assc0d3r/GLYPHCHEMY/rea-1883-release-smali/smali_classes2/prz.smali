.class public final Lprz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpsu;


# instance fields
.field private final a:I

.field private final b:I

.field private final c:I

.field private d:Z

.field private final e:Landroid/content/Context;


# direct methods
.method public constructor <init>(Landroid/content/Context;IIIZ)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lprz;->e:Landroid/content/Context;

    .line 5
    .line 6
    iput p2, p0, Lprz;->a:I

    .line 7
    .line 8
    iput p4, p0, Lprz;->c:I

    .line 9
    .line 10
    iput p3, p0, Lprz;->b:I

    .line 11
    .line 12
    iput-boolean p5, p0, Lprz;->d:Z

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a(Landroid/graphics/Rect;)Landroid/graphics/Rect;
    .locals 5

    .line 1
    new-instance v0, Landroid/graphics/Rect;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 4
    .line 5
    .line 6
    iget v1, p0, Lprz;->a:I

    .line 7
    .line 8
    iget v2, p1, Landroid/graphics/Rect;->top:I

    .line 9
    .line 10
    if-lez v1, :cond_0

    .line 11
    .line 12
    sub-int/2addr v2, v1

    .line 13
    :cond_0
    iget v1, p1, Landroid/graphics/Rect;->left:I

    .line 14
    .line 15
    iget v3, p1, Landroid/graphics/Rect;->right:I

    .line 16
    .line 17
    iget v4, p1, Landroid/graphics/Rect;->bottom:I

    .line 18
    .line 19
    invoke-virtual {v0, v1, v2, v3, v4}, Landroid/graphics/Rect;->set(IIII)V

    .line 20
    .line 21
    .line 22
    iget-object v1, p0, Lprz;->e:Landroid/content/Context;

    .line 23
    .line 24
    invoke-static {v1}, Lskm;->g(Landroid/content/Context;)Z

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    if-eqz v1, :cond_1

    .line 29
    .line 30
    iget p1, p1, Landroid/graphics/Rect;->left:I

    .line 31
    .line 32
    const/4 v1, 0x0

    .line 33
    invoke-virtual {v0, p1, v1}, Landroid/graphics/Rect;->offset(II)V

    .line 34
    .line 35
    .line 36
    :cond_1
    iget p1, v0, Landroid/graphics/Rect;->bottom:I

    .line 37
    .line 38
    iget v1, p0, Lprz;->c:I

    .line 39
    .line 40
    sub-int/2addr p1, v1

    .line 41
    iput p1, v0, Landroid/graphics/Rect;->bottom:I

    .line 42
    .line 43
    iget-boolean p1, p0, Lprz;->d:Z

    .line 44
    .line 45
    if-eqz p1, :cond_2

    .line 46
    .line 47
    iget p1, v0, Landroid/graphics/Rect;->bottom:I

    .line 48
    .line 49
    iget p0, p0, Lprz;->b:I

    .line 50
    .line 51
    add-int/2addr p1, p0

    .line 52
    iput p1, v0, Landroid/graphics/Rect;->bottom:I

    .line 53
    .line 54
    :cond_2
    return-object v0
.end method

.method public final b(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lprz;->d:Z

    .line 2
    .line 3
    return-void
.end method
