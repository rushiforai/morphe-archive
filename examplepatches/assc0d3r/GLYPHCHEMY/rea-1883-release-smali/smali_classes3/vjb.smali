.class public final synthetic Lvjb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lamw;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lvjf;Laaqm;I)V
    .locals 0

    .line 1
    iput p3, p0, Lvjb;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lvjb;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lvjb;->a:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Lvjf;Landroid/view/TextureView;I)V
    .locals 0

    .line 11
    iput p3, p0, Lvjb;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lvjb;->a:Ljava/lang/Object;

    iput-object p2, p0, Lvjb;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Lanq;)V
    .locals 7

    .line 1
    iget v0, p0, Lvjb;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_7

    .line 4
    .line 5
    iget-object v0, p0, Lvjb;->a:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast v0, Laaqm;

    .line 8
    .line 9
    iget-object v1, v0, Laaqm;->a:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast v1, Lzwh;

    .line 12
    .line 13
    iget-object v2, v1, Lzwh;->a:Landroid/graphics/SurfaceTexture;

    .line 14
    .line 15
    if-eqz v2, :cond_0

    .line 16
    .line 17
    iget-object v1, v1, Lzwh;->a:Landroid/graphics/SurfaceTexture;

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    iget-object v1, v1, Lzwh;->b:Landroid/graphics/SurfaceTexture;

    .line 21
    .line 22
    :goto_0
    if-nez v1, :cond_1

    .line 23
    .line 24
    invoke-virtual {p1}, Lanq;->e()Z

    .line 25
    .line 26
    .line 27
    return-void

    .line 28
    :cond_1
    iget-object p0, p0, Lvjb;->b:Ljava/lang/Object;

    .line 29
    .line 30
    iget-object v2, p1, Lanq;->b:Landroid/util/Size;

    .line 31
    .line 32
    invoke-virtual {v2}, Landroid/util/Size;->getWidth()I

    .line 33
    .line 34
    .line 35
    move-result v3

    .line 36
    invoke-virtual {v2}, Landroid/util/Size;->getHeight()I

    .line 37
    .line 38
    .line 39
    move-result v2

    .line 40
    invoke-virtual {v1, v3, v2}, Landroid/graphics/SurfaceTexture;->setDefaultBufferSize(II)V

    .line 41
    .line 42
    .line 43
    check-cast p0, Lvjf;

    .line 44
    .line 45
    iget v4, p0, Lvjf;->n:I

    .line 46
    .line 47
    const/4 v5, 0x1

    .line 48
    if-eq v4, v5, :cond_6

    .line 49
    .line 50
    const/4 v5, 0x3

    .line 51
    if-ne v4, v5, :cond_2

    .line 52
    .line 53
    move v4, v5

    .line 54
    goto :goto_2

    .line 55
    :cond_2
    iget-object v5, p0, Lvjf;->t:Landroid/content/Context;

    .line 56
    .line 57
    if-eqz v5, :cond_3

    .line 58
    .line 59
    invoke-virtual {v5}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 60
    .line 61
    .line 62
    move-result-object v5

    .line 63
    invoke-virtual {v5}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 64
    .line 65
    .line 66
    move-result-object v5

    .line 67
    goto :goto_1

    .line 68
    :cond_3
    iget-object v5, p0, Lvjf;->c:Landroid/view/TextureView;

    .line 69
    .line 70
    if-eqz v5, :cond_4

    .line 71
    .line 72
    invoke-virtual {v5}, Landroid/view/TextureView;->getResources()Landroid/content/res/Resources;

    .line 73
    .line 74
    .line 75
    move-result-object v5

    .line 76
    invoke-virtual {v5}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 77
    .line 78
    .line 79
    move-result-object v5

    .line 80
    goto :goto_1

    .line 81
    :cond_4
    invoke-static {}, Landroid/content/res/Resources;->getSystem()Landroid/content/res/Resources;

    .line 82
    .line 83
    .line 84
    move-result-object v5

    .line 85
    invoke-virtual {v5}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 86
    .line 87
    .line 88
    move-result-object v5

    .line 89
    :goto_1
    if-eqz v5, :cond_5

    .line 90
    .line 91
    iget v6, v5, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 92
    .line 93
    iget v5, v5, Landroid/util/DisplayMetrics;->heightPixels:I

    .line 94
    .line 95
    if-ge v6, v5, :cond_5

    .line 96
    .line 97
    invoke-virtual {v0, v2, v3}, Laaqm;->b(II)V

    .line 98
    .line 99
    .line 100
    goto :goto_3

    .line 101
    :cond_5
    invoke-virtual {v0, v3, v2}, Laaqm;->b(II)V

    .line 102
    .line 103
    .line 104
    goto :goto_3

    .line 105
    :cond_6
    :goto_2
    invoke-virtual {v0, v3, v2}, Laaqm;->b(II)V

    .line 106
    .line 107
    .line 108
    :goto_3
    iget-object v0, v0, Laaqm;->a:Ljava/lang/Object;

    .line 109
    .line 110
    check-cast v0, Lzwh;

    .line 111
    .line 112
    iget-object v0, v0, Lzwh;->g:Lzwn;

    .line 113
    .line 114
    iput v4, v0, Lzwn;->l:I

    .line 115
    .line 116
    new-instance v0, Landroid/view/Surface;

    .line 117
    .line 118
    invoke-direct {v0, v1}, Landroid/view/Surface;-><init>(Landroid/graphics/SurfaceTexture;)V

    .line 119
    .line 120
    .line 121
    iget-object p0, p0, Lvjf;->k:Ljava/util/concurrent/Executor;

    .line 122
    .line 123
    new-instance v1, Lgw;

    .line 124
    .line 125
    const/16 v2, 0xb

    .line 126
    .line 127
    invoke-direct {v1, v0, v2}, Lgw;-><init>(Ljava/lang/Object;I)V

    .line 128
    .line 129
    .line 130
    invoke-virtual {p1, v0, p0, v1}, Lanq;->c(Landroid/view/Surface;Ljava/util/concurrent/Executor;Lbmr;)V

    .line 131
    .line 132
    .line 133
    goto :goto_4

    .line 134
    :cond_7
    iget-object v4, p1, Lanq;->b:Landroid/util/Size;

    .line 135
    .line 136
    iget-object v0, p0, Lvjb;->b:Ljava/lang/Object;

    .line 137
    .line 138
    iget-object p0, p0, Lvjb;->a:Ljava/lang/Object;

    .line 139
    .line 140
    move-object v1, v0

    .line 141
    new-instance v0, Lhpa;

    .line 142
    .line 143
    check-cast p0, Lvjf;

    .line 144
    .line 145
    move-object v2, v1

    .line 146
    check-cast v2, Landroid/view/TextureView;

    .line 147
    .line 148
    const/16 v5, 0x12

    .line 149
    .line 150
    move-object v1, p0

    .line 151
    move-object v3, p1

    .line 152
    invoke-direct/range {v0 .. v5}, Lhpa;-><init>(Lvjf;Landroid/view/TextureView;Lanq;Landroid/util/Size;I)V

    .line 153
    .line 154
    .line 155
    iget-object p0, v1, Lvjf;->k:Ljava/util/concurrent/Executor;

    .line 156
    .line 157
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 158
    .line 159
    .line 160
    :goto_4
    return-void
.end method
