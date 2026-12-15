.class final Ldni;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:I

.field synthetic b:Ljava/lang/Object;

.field final synthetic c:Ldnk;

.field final synthetic d:Landroid/view/SurfaceControlViewHost$SurfacePackage;

.field final synthetic e:Ldlv;


# direct methods
.method public constructor <init>(Ldnk;Landroid/view/SurfaceControlViewHost$SurfacePackage;Ldlv;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ldni;->c:Ldnk;

    .line 2
    .line 3
    iput-object p2, p0, Ldni;->d:Landroid/view/SurfaceControlViewHost$SurfacePackage;

    .line 4
    .line 5
    iput-object p3, p0, Ldni;->e:Ldlv;

    .line 6
    .line 7
    const/4 p1, 0x2

    .line 8
    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ldlr;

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
    check-cast p0, Ldni;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Ldni;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 4

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Ldni;->a:I

    .line 4
    .line 5
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    if-nez v1, :cond_0

    .line 9
    .line 10
    iget-object p1, p0, Ldni;->b:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast p1, Ldlr;

    .line 13
    .line 14
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    iget-object v1, p0, Ldni;->c:Ldnk;

    .line 18
    .line 19
    iget-object v2, p0, Ldni;->d:Landroid/view/SurfaceControlViewHost$SurfacePackage;

    .line 20
    .line 21
    new-instance v3, Ldoa;

    .line 22
    .line 23
    invoke-direct {v3, v2}, Ldoa;-><init>(Landroid/view/SurfaceControlViewHost$SurfacePackage;)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {v1, v3}, Ldnk;->d(Ldoe;)V

    .line 27
    .line 28
    .line 29
    iget-object v1, p0, Ldni;->e:Ldlv;

    .line 30
    .line 31
    const/4 v2, 0x1

    .line 32
    iput v2, p0, Ldni;->a:I

    .line 33
    .line 34
    iget-object v1, v1, Ldlv;->a:Ldmf;

    .line 35
    .line 36
    invoke-virtual {v1, p1, p0}, Ldmf;->a(Ldlr;Lacvx;)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    if-eq p1, v0, :cond_1

    .line 41
    .line 42
    :cond_0
    iget-object p1, p0, Ldni;->c:Ldnk;

    .line 43
    .line 44
    iget-object p0, p0, Ldni;->d:Landroid/view/SurfaceControlViewHost$SurfacePackage;

    .line 45
    .line 46
    new-instance v0, Ldny;

    .line 47
    .line 48
    invoke-direct {v0, p0}, Ldny;-><init>(Landroid/view/SurfaceControlViewHost$SurfacePackage;)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {p1, v0}, Ldnk;->d(Ldoe;)V

    .line 52
    .line 53
    .line 54
    sget-object v0, Lactx;->a:Lactx;

    .line 55
    .line 56
    :cond_1
    return-object v0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 3

    .line 1
    new-instance v0, Ldni;

    .line 2
    .line 3
    iget-object v1, p0, Ldni;->c:Ldnk;

    .line 4
    .line 5
    iget-object v2, p0, Ldni;->d:Landroid/view/SurfaceControlViewHost$SurfacePackage;

    .line 6
    .line 7
    iget-object p0, p0, Ldni;->e:Ldlv;

    .line 8
    .line 9
    invoke-direct {v0, v1, v2, p0, p2}, Ldni;-><init>(Ldnk;Landroid/view/SurfaceControlViewHost$SurfacePackage;Ldlv;Lacvx;)V

    .line 10
    .line 11
    .line 12
    iput-object p1, v0, Ldni;->b:Ljava/lang/Object;

    .line 13
    .line 14
    return-object v0
.end method
