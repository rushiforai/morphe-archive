.class public final Layl;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Landroid/view/SurfaceControl;

.field public final b:Landroid/view/SurfaceControl;

.field public final c:Landroid/view/Surface;

.field public d:I


# direct methods
.method public constructor <init>(Landroid/view/SurfaceView;II)V
    .locals 4

    .line 1
    const-string v0, "parent"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    new-instance v0, Landroid/view/SurfaceControl$Builder;

    .line 10
    .line 11
    invoke-direct {v0}, Landroid/view/SurfaceControl$Builder;-><init>()V

    .line 12
    .line 13
    .line 14
    const-string v1, "PreviewView-ContentRotation"

    .line 15
    .line 16
    invoke-static {v0, v1}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/SurfaceControl$Builder;Ljava/lang/String;)Landroid/view/SurfaceControl$Builder;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    const/4 v1, 0x2

    .line 21
    invoke-static {v0, v1}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/SurfaceControl$Builder;I)Landroid/view/SurfaceControl$Builder;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    invoke-static {v0, p2, p3}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/SurfaceControl$Builder;II)Landroid/view/SurfaceControl$Builder;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    invoke-static {p1}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/SurfaceView;)Landroid/view/SurfaceControl;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    invoke-static {v0, p1}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/SurfaceControl$Builder;Landroid/view/SurfaceControl;)Landroid/view/SurfaceControl$Builder;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    invoke-static {p1}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/SurfaceControl$Builder;)Landroid/view/SurfaceControl;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    const-string v0, "build(...)"

    .line 42
    .line 43
    invoke-static {p1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    iput-object p1, p0, Layl;->a:Landroid/view/SurfaceControl;

    .line 47
    .line 48
    new-instance v2, Landroid/view/SurfaceControl$Builder;

    .line 49
    .line 50
    invoke-direct {v2}, Landroid/view/SurfaceControl$Builder;-><init>()V

    .line 51
    .line 52
    .line 53
    const-string v3, "PreviewView-Content"

    .line 54
    .line 55
    invoke-static {v2, v3}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/SurfaceControl$Builder;Ljava/lang/String;)Landroid/view/SurfaceControl$Builder;

    .line 56
    .line 57
    .line 58
    move-result-object v2

    .line 59
    invoke-static {v2, v1}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/SurfaceControl$Builder;I)Landroid/view/SurfaceControl$Builder;

    .line 60
    .line 61
    .line 62
    move-result-object v1

    .line 63
    invoke-static {v1, p2, p3}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/SurfaceControl$Builder;II)Landroid/view/SurfaceControl$Builder;

    .line 64
    .line 65
    .line 66
    move-result-object p2

    .line 67
    invoke-static {p2, p1}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/SurfaceControl$Builder;Landroid/view/SurfaceControl;)Landroid/view/SurfaceControl$Builder;

    .line 68
    .line 69
    .line 70
    move-result-object p2

    .line 71
    invoke-static {p2}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/SurfaceControl$Builder;)Landroid/view/SurfaceControl;

    .line 72
    .line 73
    .line 74
    move-result-object p2

    .line 75
    invoke-static {p2, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    iput-object p2, p0, Layl;->b:Landroid/view/SurfaceControl;

    .line 79
    .line 80
    new-instance p3, Landroid/view/Surface;

    .line 81
    .line 82
    invoke-direct {p3, p2}, Landroid/view/Surface;-><init>(Landroid/view/SurfaceControl;)V

    .line 83
    .line 84
    .line 85
    iput-object p3, p0, Layl;->c:Landroid/view/Surface;

    .line 86
    .line 87
    const/4 p3, 0x1

    .line 88
    iput p3, p0, Layl;->d:I

    .line 89
    .line 90
    new-instance p0, Landroid/view/SurfaceControl$Transaction;

    .line 91
    .line 92
    invoke-direct {p0}, Landroid/view/SurfaceControl$Transaction;-><init>()V

    .line 93
    .line 94
    .line 95
    :try_start_0
    invoke-static {p0, p1, p3}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/SurfaceControl$Transaction;Landroid/view/SurfaceControl;Z)Landroid/view/SurfaceControl$Transaction;

    .line 96
    .line 97
    .line 98
    move-result-object p1

    .line 99
    invoke-static {p1, p2, p3}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/SurfaceControl$Transaction;Landroid/view/SurfaceControl;Z)Landroid/view/SurfaceControl$Transaction;

    .line 100
    .line 101
    .line 102
    move-result-object p1

    .line 103
    invoke-static {p1}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/SurfaceControl$Transaction;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 104
    .line 105
    .line 106
    const/4 p1, 0x0

    .line 107
    invoke-static {p0, p1}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 108
    .line 109
    .line 110
    return-void

    .line 111
    :catchall_0
    move-exception p1

    .line 112
    :try_start_1
    throw p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 113
    :catchall_1
    move-exception p2

    .line 114
    invoke-static {p0, p1}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 115
    .line 116
    .line 117
    throw p2
.end method


# virtual methods
.method public final a()V
    .locals 1

    .line 1
    iget v0, p0, Layl;->d:I

    .line 2
    .line 3
    if-lez v0, :cond_1

    .line 4
    .line 5
    add-int/lit8 v0, v0, -0x1

    .line 6
    .line 7
    iput v0, p0, Layl;->d:I

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Layl;->c:Landroid/view/Surface;

    .line 12
    .line 13
    invoke-virtual {v0}, Landroid/view/Surface;->release()V

    .line 14
    .line 15
    .line 16
    iget-object v0, p0, Layl;->b:Landroid/view/SurfaceControl;

    .line 17
    .line 18
    invoke-static {v0}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/SurfaceControl;)V

    .line 19
    .line 20
    .line 21
    iget-object p0, p0, Layl;->a:Landroid/view/SurfaceControl;

    .line 22
    .line 23
    invoke-static {p0}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/SurfaceControl;)V

    .line 24
    .line 25
    .line 26
    :cond_0
    return-void

    .line 27
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 28
    .line 29
    const-string v0, "Already released"

    .line 30
    .line 31
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    throw p0
.end method
