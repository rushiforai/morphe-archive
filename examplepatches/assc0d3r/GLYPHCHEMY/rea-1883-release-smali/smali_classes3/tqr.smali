.class public final synthetic Ltqr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/ViewTreeObserver$OnDrawListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Ltqr;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ltqr;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final onDraw()V
    .locals 5

    .line 1
    iget v0, p0, Ltqr;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Ltqr;->a:Ljava/lang/Object;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    move-object v0, p0

    .line 8
    check-cast v0, Lmtg;

    .line 9
    .line 10
    iget-object v1, v0, Lmtg;->h:Landroid/view/View;

    .line 11
    .line 12
    if-eqz v1, :cond_4

    .line 13
    .line 14
    invoke-static {v1}, Ltrw;->L(Landroid/view/View;)Z

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    if-nez v2, :cond_4

    .line 19
    .line 20
    iget-object v2, v0, Lmtg;->l:Ljava/util/concurrent/Future;

    .line 21
    .line 22
    if-nez v2, :cond_4

    .line 23
    .line 24
    invoke-virtual {v1}, Landroid/view/View;->getId()I

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    sget-object v2, Lnqi;->b:Lnqi;

    .line 29
    .line 30
    new-instance v3, Lagi;

    .line 31
    .line 32
    const/16 v4, 0x14

    .line 33
    .line 34
    invoke-direct {v3, p0, v1, v4}, Lagi;-><init>(Ljava/lang/Object;II)V

    .line 35
    .line 36
    .line 37
    invoke-interface {v2, v3}, Lycf;->hV(Ljava/lang/Runnable;)Lycb;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    iput-object p0, v0, Lmtg;->l:Ljava/util/concurrent/Future;

    .line 42
    .line 43
    goto :goto_1

    .line 44
    :cond_0
    move-object v0, p0

    .line 45
    check-cast v0, Ltqv;

    .line 46
    .line 47
    invoke-virtual {v0}, Ltqv;->g()V

    .line 48
    .line 49
    .line 50
    iget-object v1, v0, Ltqv;->e:Landroid/view/SurfaceView;

    .line 51
    .line 52
    if-eqz v1, :cond_4

    .line 53
    .line 54
    iget-boolean v2, v0, Ltqv;->c:Z

    .line 55
    .line 56
    if-nez v2, :cond_1

    .line 57
    .line 58
    iget-boolean v0, v0, Ltqv;->d:Z

    .line 59
    .line 60
    if-eqz v0, :cond_4

    .line 61
    .line 62
    :cond_1
    invoke-static {v1}, Lrns;->s(Landroid/view/SurfaceView;)Lrns;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    if-eqz v0, :cond_3

    .line 67
    .line 68
    :try_start_0
    iget-object v2, v0, Lrns;->a:Landroid/graphics/Canvas;

    .line 69
    .line 70
    invoke-static {}, Ley$$ExternalSyntheticApiModelOutline0;->m$2()Landroid/graphics/BlendMode;

    .line 71
    .line 72
    .line 73
    move-result-object v3

    .line 74
    const/4 v4, 0x0

    .line 75
    invoke-static {v2, v4, v3}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Canvas;ILandroid/graphics/BlendMode;)V

    .line 76
    .line 77
    .line 78
    move-object v3, p0

    .line 79
    check-cast v3, Ltqv;

    .line 80
    .line 81
    iget-boolean v3, v3, Ltqv;->c:Z

    .line 82
    .line 83
    if-eqz v3, :cond_2

    .line 84
    .line 85
    move-object v3, p0

    .line 86
    check-cast v3, Ltqv;

    .line 87
    .line 88
    iget-object v3, v3, Ltqv;->f:Lcom/google/android/libraries/inputmethod/widgets/CopyImageSourceView;

    .line 89
    .line 90
    invoke-static {v2, v3, v1}, Lcom/google/android/libraries/inputmethod/widgets/CopyImageView;->c(Landroid/graphics/Canvas;Lcom/google/android/libraries/inputmethod/widgets/CopyImageSourceView;Landroid/view/View;)V

    .line 91
    .line 92
    .line 93
    :cond_2
    move-object v1, p0

    .line 94
    check-cast v1, Ltqv;

    .line 95
    .line 96
    iget-boolean v1, v1, Ltqv;->c:Z

    .line 97
    .line 98
    check-cast p0, Ltqv;

    .line 99
    .line 100
    iput-boolean v1, p0, Ltqv;->d:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 101
    .line 102
    goto :goto_0

    .line 103
    :catchall_0
    move-exception p0

    .line 104
    :try_start_1
    throw p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 105
    :catchall_1
    move-exception v1

    .line 106
    invoke-static {v0, p0}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 107
    .line 108
    .line 109
    throw v1

    .line 110
    :cond_3
    :goto_0
    const/4 p0, 0x0

    .line 111
    invoke-static {v0, p0}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 112
    .line 113
    .line 114
    :cond_4
    :goto_1
    return-void
.end method
