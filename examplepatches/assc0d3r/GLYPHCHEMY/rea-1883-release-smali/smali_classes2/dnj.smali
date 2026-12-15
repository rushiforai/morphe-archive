.class public final Ldnj;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxx;


# instance fields
.field a:I

.field synthetic b:Ljava/lang/Object;

.field final synthetic c:Ldnk;

.field final synthetic d:Ldlr;

.field final synthetic e:Ladby;

.field private synthetic f:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ladby;Ldnk;Ldlr;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ldnj;->e:Ladby;

    .line 2
    .line 3
    iput-object p2, p0, Ldnj;->c:Ldnk;

    .line 4
    .line 5
    iput-object p3, p0, Ldnj;->d:Ldlr;

    .line 6
    .line 7
    const/4 p1, 0x3

    .line 8
    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 3

    .line 1
    check-cast p1, Ldlv;

    .line 2
    .line 3
    invoke-static {p2}, La$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/view/SurfaceControlViewHost$SurfacePackage;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    check-cast p3, Lacvx;

    .line 8
    .line 9
    new-instance v0, Ldnj;

    .line 10
    .line 11
    iget-object v1, p0, Ldnj;->e:Ladby;

    .line 12
    .line 13
    iget-object v2, p0, Ldnj;->c:Ldnk;

    .line 14
    .line 15
    iget-object p0, p0, Ldnj;->d:Ldlr;

    .line 16
    .line 17
    invoke-direct {v0, v1, v2, p0, p3}, Ldnj;-><init>(Ladby;Ldnk;Ldlr;Lacvx;)V

    .line 18
    .line 19
    .line 20
    iput-object p1, v0, Ldnj;->f:Ljava/lang/Object;

    .line 21
    .line 22
    iput-object p2, v0, Ldnj;->b:Ljava/lang/Object;

    .line 23
    .line 24
    sget-object p0, Lactx;->a:Lactx;

    .line 25
    .line 26
    invoke-virtual {v0, p0}, Ldnj;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 9

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Ldnj;->a:I

    .line 4
    .line 5
    const/4 v2, 0x2

    .line 6
    const/4 v3, 0x1

    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    if-eq v1, v3, :cond_0

    .line 10
    .line 11
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    if-ne v1, v2, :cond_2

    .line 15
    .line 16
    goto :goto_1

    .line 17
    :cond_0
    iget-object v1, p0, Ldnj;->b:Ljava/lang/Object;

    .line 18
    .line 19
    iget-object v3, p0, Ldnj;->f:Ljava/lang/Object;

    .line 20
    .line 21
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_1
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    iget-object p1, p0, Ldnj;->f:Ljava/lang/Object;

    .line 29
    .line 30
    iget-object v1, p0, Ldnj;->b:Ljava/lang/Object;

    .line 31
    .line 32
    iget-object v4, p0, Ldnj;->e:Ladby;

    .line 33
    .line 34
    iput v3, p0, Ldnj;->a:I

    .line 35
    .line 36
    invoke-virtual {v4, p0}, Ladef;->C(Lacvx;)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v3

    .line 40
    if-eq v3, v0, :cond_3

    .line 41
    .line 42
    move-object v3, p1

    .line 43
    :goto_0
    iget-object p1, p0, Ldnj;->c:Ldnk;

    .line 44
    .line 45
    new-instance v4, Ldny;

    .line 46
    .line 47
    invoke-static {v1}, La$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/view/SurfaceControlViewHost$SurfacePackage;

    .line 48
    .line 49
    .line 50
    move-result-object v5

    .line 51
    invoke-direct {v4, v5}, Ldny;-><init>(Landroid/view/SurfaceControlViewHost$SurfacePackage;)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {p1, v4}, Ldnk;->d(Ldoe;)V

    .line 55
    .line 56
    .line 57
    iget-object v4, p0, Ldnj;->d:Ldlr;

    .line 58
    .line 59
    new-instance v5, Laco;

    .line 60
    .line 61
    const/4 v6, 0x4

    .line 62
    const/4 v7, 0x0

    .line 63
    invoke-direct {v5, v4, v7, v6}, Laco;-><init>(Ldlr;Lacvx;I)V

    .line 64
    .line 65
    .line 66
    iget-object v4, p1, Ldnk;->b:Ladil;

    .line 67
    .line 68
    new-instance v6, Ladhm;

    .line 69
    .line 70
    const/4 v8, 0x0

    .line 71
    invoke-direct {v6, v5, v4, v8}, Ladhm;-><init>(Lacxw;Ladhd;I)V

    .line 72
    .line 73
    .line 74
    invoke-static {v6}, Ladhi;->a(Ladhd;)Ladhd;

    .line 75
    .line 76
    .line 77
    move-result-object v4

    .line 78
    new-instance v5, Lbsx;

    .line 79
    .line 80
    const/16 v6, 0xe

    .line 81
    .line 82
    invoke-direct {v5, v4, v6}, Lbsx;-><init>(Ljava/lang/Object;I)V

    .line 83
    .line 84
    .line 85
    new-instance v4, Ldni;

    .line 86
    .line 87
    invoke-static {v1}, La$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/view/SurfaceControlViewHost$SurfacePackage;

    .line 88
    .line 89
    .line 90
    move-result-object v1

    .line 91
    check-cast v3, Ldlv;

    .line 92
    .line 93
    invoke-direct {v4, p1, v1, v3, v7}, Ldni;-><init>(Ldnk;Landroid/view/SurfaceControlViewHost$SurfacePackage;Ldlv;Lacvx;)V

    .line 94
    .line 95
    .line 96
    iput-object v7, p0, Ldnj;->f:Ljava/lang/Object;

    .line 97
    .line 98
    iput-object v7, p0, Ldnj;->b:Ljava/lang/Object;

    .line 99
    .line 100
    iput v2, p0, Ldnj;->a:I

    .line 101
    .line 102
    invoke-static {v5, v4, p0}, Laegz;->A(Ladhd;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object p1

    .line 106
    if-eq p1, v0, :cond_3

    .line 107
    .line 108
    :goto_1
    const/4 p1, 0x3

    .line 109
    iput p1, p0, Ldnj;->a:I

    .line 110
    .line 111
    invoke-static {p0}, Lacyo;->aS(Lacvx;)Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    move-result-object p0

    .line 115
    if-eq p0, v0, :cond_3

    .line 116
    .line 117
    :cond_2
    new-instance p0, Lactg;

    .line 118
    .line 119
    invoke-direct {p0}, Lactg;-><init>()V

    .line 120
    .line 121
    .line 122
    throw p0

    .line 123
    :cond_3
    return-object v0
.end method
