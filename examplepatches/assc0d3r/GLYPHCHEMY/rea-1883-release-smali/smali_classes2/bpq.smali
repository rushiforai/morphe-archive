.class public final Lbpq;
.super Lbpx;
.source "PG"


# static fields
.field private static a:Ljava/lang/reflect/Field; = null

.field private static e:Z = false

.field private static f:Ljava/lang/reflect/Constructor; = null

.field private static g:Z = false


# instance fields
.field private h:Landroid/view/WindowInsets;

.field private i:Lbkz;


# direct methods
.method static constructor <clinit>()V
    .locals 0

    .line 1
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lbpx;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Lbpq;->j()Landroid/view/WindowInsets;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    iput-object v0, p0, Lbpq;->h:Landroid/view/WindowInsets;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Lbqj;)V
    .locals 0

    .line 11
    invoke-direct {p0, p1}, Lbpx;-><init>(Lbqj;)V

    .line 12
    invoke-virtual {p1}, Lbqj;->e()Landroid/view/WindowInsets;

    move-result-object p1

    iput-object p1, p0, Lbpq;->h:Landroid/view/WindowInsets;

    return-void
.end method

.method private static j()Landroid/view/WindowInsets;
    .locals 7

    .line 1
    sget-boolean v0, Lbpq;->e:Z

    .line 2
    .line 3
    const-class v1, Landroid/view/WindowInsets;

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    const-string v3, "WindowInsetsCompat"

    .line 7
    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    :try_start_0
    const-string v0, "CONSUMED"

    .line 11
    .line 12
    invoke-virtual {v1, v0}, Ljava/lang/Class;->getDeclaredField(Ljava/lang/String;)Ljava/lang/reflect/Field;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sput-object v0, Lbpq;->a:Ljava/lang/reflect/Field;
    :try_end_0
    .catch Ljava/lang/ReflectiveOperationException; {:try_start_0 .. :try_end_0} :catch_0

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :catch_0
    move-exception v0

    .line 20
    const-string v4, "Could not retrieve WindowInsets.CONSUMED field"

    .line 21
    .line 22
    invoke-static {v3, v4, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 23
    .line 24
    .line 25
    :goto_0
    sput-boolean v2, Lbpq;->e:Z

    .line 26
    .line 27
    :cond_0
    sget-object v0, Lbpq;->a:Ljava/lang/reflect/Field;

    .line 28
    .line 29
    const/4 v4, 0x0

    .line 30
    if-eqz v0, :cond_1

    .line 31
    .line 32
    :try_start_1
    invoke-virtual {v0, v4}, Ljava/lang/reflect/Field;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    check-cast v0, Landroid/view/WindowInsets;

    .line 37
    .line 38
    if-eqz v0, :cond_1

    .line 39
    .line 40
    new-instance v5, Landroid/view/WindowInsets;

    .line 41
    .line 42
    invoke-direct {v5, v0}, Landroid/view/WindowInsets;-><init>(Landroid/view/WindowInsets;)V
    :try_end_1
    .catch Ljava/lang/ReflectiveOperationException; {:try_start_1 .. :try_end_1} :catch_1

    .line 43
    .line 44
    .line 45
    move-object v4, v5

    .line 46
    goto :goto_2

    .line 47
    :catch_1
    move-exception v0

    .line 48
    const-string v5, "Could not get value from WindowInsets.CONSUMED field"

    .line 49
    .line 50
    invoke-static {v3, v5, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 51
    .line 52
    .line 53
    :cond_1
    sget-boolean v0, Lbpq;->g:Z

    .line 54
    .line 55
    const/4 v5, 0x0

    .line 56
    if-nez v0, :cond_2

    .line 57
    .line 58
    :try_start_2
    new-array v0, v2, [Ljava/lang/Class;

    .line 59
    .line 60
    const-class v6, Landroid/graphics/Rect;

    .line 61
    .line 62
    aput-object v6, v0, v5

    .line 63
    .line 64
    invoke-virtual {v1, v0}, Ljava/lang/Class;->getConstructor([Ljava/lang/Class;)Ljava/lang/reflect/Constructor;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    sput-object v0, Lbpq;->f:Ljava/lang/reflect/Constructor;
    :try_end_2
    .catch Ljava/lang/ReflectiveOperationException; {:try_start_2 .. :try_end_2} :catch_2

    .line 69
    .line 70
    goto :goto_1

    .line 71
    :catch_2
    move-exception v0

    .line 72
    const-string v1, "Could not retrieve WindowInsets(Rect) constructor"

    .line 73
    .line 74
    invoke-static {v3, v1, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 75
    .line 76
    .line 77
    :goto_1
    sput-boolean v2, Lbpq;->g:Z

    .line 78
    .line 79
    :cond_2
    sget-object v0, Lbpq;->f:Ljava/lang/reflect/Constructor;

    .line 80
    .line 81
    if-eqz v0, :cond_3

    .line 82
    .line 83
    :try_start_3
    new-instance v1, Landroid/graphics/Rect;

    .line 84
    .line 85
    invoke-direct {v1}, Landroid/graphics/Rect;-><init>()V

    .line 86
    .line 87
    .line 88
    new-array v2, v2, [Ljava/lang/Object;

    .line 89
    .line 90
    aput-object v1, v2, v5

    .line 91
    .line 92
    invoke-virtual {v0, v2}, Ljava/lang/reflect/Constructor;->newInstance([Ljava/lang/Object;)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object v0

    .line 96
    check-cast v0, Landroid/view/WindowInsets;
    :try_end_3
    .catch Ljava/lang/ReflectiveOperationException; {:try_start_3 .. :try_end_3} :catch_3

    .line 97
    .line 98
    move-object v4, v0

    .line 99
    goto :goto_2

    .line 100
    :catch_3
    move-exception v0

    .line 101
    const-string v1, "Could not invoke WindowInsets(Rect) constructor"

    .line 102
    .line 103
    invoke-static {v3, v1, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 104
    .line 105
    .line 106
    :cond_3
    :goto_2
    return-object v4
.end method


# virtual methods
.method public a()Lbqj;
    .locals 3

    .line 1
    invoke-virtual {p0}, Lbpx;->i()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lbpq;->h:Landroid/view/WindowInsets;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-static {v0, v1}, Lbqj;->n(Landroid/view/WindowInsets;Landroid/view/View;)Lbqj;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    iget-object v1, p0, Lbpq;->b:[Lbkz;

    .line 12
    .line 13
    invoke-virtual {v0, v1}, Lbqj;->p([Lbkz;)V

    .line 14
    .line 15
    .line 16
    iget-object v1, v0, Lbqj;->b:Lbqg;

    .line 17
    .line 18
    iget-object v2, p0, Lbpq;->i:Lbkz;

    .line 19
    .line 20
    invoke-virtual {v1, v2}, Lbqg;->w(Lbkz;)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v0}, Lbqj;->u()V

    .line 24
    .line 25
    .line 26
    iget-object v1, p0, Lbpq;->c:[[Landroid/graphics/Rect;

    .line 27
    .line 28
    invoke-virtual {v0, v1}, Lbqj;->r([[Landroid/graphics/Rect;)V

    .line 29
    .line 30
    .line 31
    iget-object p0, p0, Lbpq;->d:[[Landroid/graphics/Rect;

    .line 32
    .line 33
    invoke-virtual {v0, p0}, Lbqj;->s([[Landroid/graphics/Rect;)V

    .line 34
    .line 35
    .line 36
    return-object v0
.end method

.method public b(Lbkz;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lbpq;->i:Lbkz;

    .line 2
    .line 3
    return-void
.end method

.method public c(Lbkz;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lbpq;->h:Landroid/view/WindowInsets;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget v1, p1, Lbkz;->b:I

    .line 6
    .line 7
    iget v2, p1, Lbkz;->c:I

    .line 8
    .line 9
    iget v3, p1, Lbkz;->d:I

    .line 10
    .line 11
    iget p1, p1, Lbkz;->e:I

    .line 12
    .line 13
    invoke-virtual {v0, v1, v2, v3, p1}, Landroid/view/WindowInsets;->replaceSystemWindowInsets(IIII)Landroid/view/WindowInsets;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    iput-object p1, p0, Lbpq;->h:Landroid/view/WindowInsets;

    .line 18
    .line 19
    :cond_0
    return-void
.end method
