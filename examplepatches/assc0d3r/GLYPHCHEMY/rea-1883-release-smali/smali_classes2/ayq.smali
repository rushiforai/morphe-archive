.class public final synthetic Layq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lanp;


# instance fields
.field public final synthetic a:Layr;

.field public final synthetic b:Laqf;

.field public final synthetic c:Lanq;


# direct methods
.method public synthetic constructor <init>(Layr;Laqf;Lanq;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Layq;->a:Layr;

    .line 5
    .line 6
    iput-object p2, p0, Layq;->b:Laqf;

    .line 7
    .line 8
    iput-object p3, p0, Layq;->c:Lanq;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Lano;)V
    .locals 6

    .line 1
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    const-string v0, "PreviewView"

    .line 5
    .line 6
    const/4 v1, 0x3

    .line 7
    invoke-static {v0, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Layq;->b:Laqf;

    .line 11
    .line 12
    invoke-interface {v0}, Laqf;->d()Laqd;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    invoke-interface {v0}, Laqd;->b()I

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 25
    .line 26
    .line 27
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    iget-object v2, p0, Layq;->c:Lanq;

    .line 31
    .line 32
    iget-object v2, v2, Lanq;->b:Landroid/util/Size;

    .line 33
    .line 34
    invoke-static {v2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    const/4 v3, 0x0

    .line 38
    const/4 v4, 0x1

    .line 39
    if-eq v0, v4, :cond_0

    .line 40
    .line 41
    move v0, v4

    .line 42
    goto :goto_0

    .line 43
    :cond_0
    move v0, v3

    .line 44
    :goto_0
    const-string v5, "PreviewTransform"

    .line 45
    .line 46
    invoke-static {v5, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 47
    .line 48
    .line 49
    iget-object v1, p1, Lano;->a:Landroid/graphics/Rect;

    .line 50
    .line 51
    iget-object p0, p0, Layq;->a:Layr;

    .line 52
    .line 53
    iget-object p0, p0, Layr;->a:Landroidx/camera/view/PreviewView;

    .line 54
    .line 55
    iget-object v5, p0, Landroidx/camera/view/PreviewView;->c:Layp;

    .line 56
    .line 57
    iput-object v1, v5, Layp;->b:Landroid/graphics/Rect;

    .line 58
    .line 59
    iget v1, p1, Lano;->b:I

    .line 60
    .line 61
    iput v1, v5, Layp;->c:I

    .line 62
    .line 63
    iget v1, p1, Lano;->c:I

    .line 64
    .line 65
    iput v1, v5, Layp;->e:I

    .line 66
    .line 67
    iput-object v2, v5, Layp;->a:Landroid/util/Size;

    .line 68
    .line 69
    iput-boolean v0, v5, Layp;->f:Z

    .line 70
    .line 71
    iget-boolean v0, p1, Lano;->f:Z

    .line 72
    .line 73
    iput-boolean v0, v5, Layp;->g:Z

    .line 74
    .line 75
    iget-boolean v0, p1, Lano;->d:Z

    .line 76
    .line 77
    iput-boolean v0, v5, Layp;->h:Z

    .line 78
    .line 79
    iget-object p1, p1, Lano;->e:Landroid/graphics/Matrix;

    .line 80
    .line 81
    iput-object p1, v5, Layp;->d:Landroid/graphics/Matrix;

    .line 82
    .line 83
    iput-boolean v3, v5, Layp;->i:Z

    .line 84
    .line 85
    const/4 p1, -0x1

    .line 86
    if-eq v1, p1, :cond_1

    .line 87
    .line 88
    iget-object p1, p0, Landroidx/camera/view/PreviewView;->a:Layu;

    .line 89
    .line 90
    if-eqz p1, :cond_2

    .line 91
    .line 92
    instance-of p1, p1, Laza;

    .line 93
    .line 94
    if-eqz p1, :cond_2

    .line 95
    .line 96
    :cond_1
    move v3, v4

    .line 97
    :cond_2
    iput-boolean v3, p0, Landroidx/camera/view/PreviewView;->d:Z

    .line 98
    .line 99
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->b()V

    .line 100
    .line 101
    .line 102
    return-void
.end method
