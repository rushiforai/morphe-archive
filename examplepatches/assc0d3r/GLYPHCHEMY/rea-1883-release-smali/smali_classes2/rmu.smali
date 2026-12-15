.class final Lrmu;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field final synthetic a:Ljava/util/concurrent/atomic/AtomicBoolean;

.field final synthetic b:Lrmv;

.field final synthetic c:I

.field final synthetic d:Landroid/view/SurfaceControlViewHost$SurfacePackage;

.field final synthetic e:I

.field final synthetic f:I

.field final synthetic g:Lkvz;


# direct methods
.method public constructor <init>(Ljava/util/concurrent/atomic/AtomicBoolean;Lrmv;Lkvz;ILandroid/view/SurfaceControlViewHost$SurfacePackage;IILacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lrmu;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    iput-object p2, p0, Lrmu;->b:Lrmv;

    .line 4
    .line 5
    iput-object p3, p0, Lrmu;->g:Lkvz;

    .line 6
    .line 7
    iput p4, p0, Lrmu;->c:I

    .line 8
    .line 9
    iput-object p5, p0, Lrmu;->d:Landroid/view/SurfaceControlViewHost$SurfacePackage;

    .line 10
    .line 11
    iput p6, p0, Lrmu;->e:I

    .line 12
    .line 13
    iput p7, p0, Lrmu;->f:I

    .line 14
    .line 15
    const/4 p1, 0x2

    .line 16
    invoke-direct {p0, p1, p8}, Lacws;-><init>(ILacvx;)V

    .line 17
    .line 18
    .line 19
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladci;

    .line 2
    .line 3
    check-cast p2, Lacvx;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object p1, Lactx;->a:Lactx;

    .line 10
    .line 11
    check-cast p0, Lrmu;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lrmu;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 11

    .line 1
    const-string v1, "onRendered$<anonymous>"

    .line 2
    .line 3
    const-string v2, "com/google/android/libraries/inputmethod/supericon/impl/RemoteSuperIconRenderService$RemoteSuperIconCallback"

    .line 4
    .line 5
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    iget-object p1, p0, Lrmu;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 9
    .line 10
    const-string v3, "RemoteSuperIconRenderService.kt"

    .line 11
    .line 12
    const/4 v0, 0x1

    .line 13
    const/4 v4, 0x0

    .line 14
    invoke-virtual {p1, v4, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 15
    .line 16
    .line 17
    move-result p1

    .line 18
    if-eqz p1, :cond_2

    .line 19
    .line 20
    :try_start_0
    iget-object p1, p0, Lrmu;->b:Lrmv;

    .line 21
    .line 22
    iget-object v0, p1, Lrmv;->e:Ljava/lang/ref/WeakReference;

    .line 23
    .line 24
    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    move-object v5, v0

    .line 29
    check-cast v5, Lrmf;

    .line 30
    .line 31
    if-eqz v5, :cond_1

    .line 32
    .line 33
    iget-object v0, p1, Lrmv;->b:Lacxh;

    .line 34
    .line 35
    invoke-interface {v0}, Lacxh;->a()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    check-cast v0, Ljava/lang/Boolean;

    .line 40
    .line 41
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 42
    .line 43
    .line 44
    move-result v0

    .line 45
    if-eqz v0, :cond_1

    .line 46
    .line 47
    new-instance v6, Lrmp;

    .line 48
    .line 49
    iget-object v0, p0, Lrmu;->g:Lkvz;

    .line 50
    .line 51
    iget v10, p0, Lrmu;->c:I

    .line 52
    .line 53
    new-instance v7, Lrmt;

    .line 54
    .line 55
    invoke-direct {v7, p1, v4}, Lrmt;-><init>(Ljava/lang/Object;I)V

    .line 56
    .line 57
    .line 58
    invoke-direct {v6, v0, v10, v7}, Lrmp;-><init>(Lkvz;ILacxw;)V

    .line 59
    .line 60
    .line 61
    iget-object v4, p1, Lrmv;->c:Lacxw;

    .line 62
    .line 63
    invoke-interface {v4, v0, v6}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object v4

    .line 67
    check-cast v4, Ljava/lang/Boolean;

    .line 68
    .line 69
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 70
    .line 71
    .line 72
    move-result v4

    .line 73
    if-nez v4, :cond_0

    .line 74
    .line 75
    sget-object v4, Lrnh;->a:Lxhg;

    .line 76
    .line 77
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 78
    .line 79
    .line 80
    move-result-object v4

    .line 81
    const/16 v5, 0x397

    .line 82
    .line 83
    invoke-interface {v4, v2, v1, v5, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 84
    .line 85
    .line 86
    move-result-object v4

    .line 87
    check-cast v4, Lxhd;

    .line 88
    .line 89
    const-string v5, "rendered view returns after the service connection is not bound any more"

    .line 90
    .line 91
    invoke-interface {v4, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    iget-object v4, p0, Lrmu;->d:Landroid/view/SurfaceControlViewHost$SurfacePackage;

    .line 95
    .line 96
    invoke-virtual {p1, v0, v10, v4}, Lrmv;->k(Lkvz;ILandroid/view/SurfaceControlViewHost$SurfacePackage;)V

    .line 97
    .line 98
    .line 99
    sget-object p0, Lactx;->a:Lactx;

    .line 100
    .line 101
    goto :goto_1

    .line 102
    :cond_0
    iget-object v7, p0, Lrmu;->d:Landroid/view/SurfaceControlViewHost$SurfacePackage;

    .line 103
    .line 104
    iget v8, p0, Lrmu;->e:I

    .line 105
    .line 106
    iget v9, p0, Lrmu;->f:I

    .line 107
    .line 108
    invoke-interface/range {v5 .. v10}, Lrmf;->h(Lrmp;Landroid/view/SurfaceControlViewHost$SurfacePackage;III)V

    .line 109
    .line 110
    .line 111
    goto :goto_0

    .line 112
    :cond_1
    iget-object v0, p0, Lrmu;->g:Lkvz;

    .line 113
    .line 114
    iget v4, p0, Lrmu;->c:I

    .line 115
    .line 116
    iget-object v5, p0, Lrmu;->d:Landroid/view/SurfaceControlViewHost$SurfacePackage;

    .line 117
    .line 118
    invoke-virtual {p1, v0, v4, v5}, Lrmv;->k(Lkvz;ILandroid/view/SurfaceControlViewHost$SurfacePackage;)V

    .line 119
    .line 120
    .line 121
    sget-object p0, Lactx;->a:Lactx;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 122
    .line 123
    goto :goto_1

    .line 124
    :catch_0
    move-exception v0

    .line 125
    move-object p1, v0

    .line 126
    sget-object v0, Lrnh;->a:Lxhg;

    .line 127
    .line 128
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 129
    .line 130
    .line 131
    move-result-object v0

    .line 132
    check-cast v0, Lxhd;

    .line 133
    .line 134
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 135
    .line 136
    .line 137
    move-result-object p1

    .line 138
    const/16 v0, 0x39d

    .line 139
    .line 140
    invoke-interface {p1, v2, v1, v0, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 141
    .line 142
    .line 143
    move-result-object p1

    .line 144
    check-cast p1, Lxhd;

    .line 145
    .line 146
    const-string v0, "Unhandled exception in onRendered"

    .line 147
    .line 148
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 149
    .line 150
    .line 151
    iget-object p1, p0, Lrmu;->b:Lrmv;

    .line 152
    .line 153
    iget-object v0, p0, Lrmu;->g:Lkvz;

    .line 154
    .line 155
    iget v1, p0, Lrmu;->c:I

    .line 156
    .line 157
    iget-object p0, p0, Lrmu;->d:Landroid/view/SurfaceControlViewHost$SurfacePackage;

    .line 158
    .line 159
    invoke-virtual {p1, v0, v1, p0}, Lrmv;->k(Lkvz;ILandroid/view/SurfaceControlViewHost$SurfacePackage;)V

    .line 160
    .line 161
    .line 162
    :cond_2
    :goto_0
    sget-object p0, Lactx;->a:Lactx;

    .line 163
    .line 164
    :goto_1
    return-object p0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 9

    .line 1
    new-instance v0, Lrmu;

    .line 2
    .line 3
    iget-object v1, p0, Lrmu;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 4
    .line 5
    iget-object v2, p0, Lrmu;->b:Lrmv;

    .line 6
    .line 7
    iget-object v3, p0, Lrmu;->g:Lkvz;

    .line 8
    .line 9
    iget v4, p0, Lrmu;->c:I

    .line 10
    .line 11
    iget-object v5, p0, Lrmu;->d:Landroid/view/SurfaceControlViewHost$SurfacePackage;

    .line 12
    .line 13
    iget v6, p0, Lrmu;->e:I

    .line 14
    .line 15
    iget v7, p0, Lrmu;->f:I

    .line 16
    .line 17
    move-object v8, p2

    .line 18
    invoke-direct/range {v0 .. v8}, Lrmu;-><init>(Ljava/util/concurrent/atomic/AtomicBoolean;Lrmv;Lkvz;ILandroid/view/SurfaceControlViewHost$SurfacePackage;IILacvx;)V

    .line 19
    .line 20
    .line 21
    return-object v0
.end method
