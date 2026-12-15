.class final Lxcj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lxcb;


# static fields
.field public static final a:Lxcj;

.field public static final b:Lxcj;

.field public static final c:Lxcj;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lxcj;

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    invoke-direct {v0, v1}, Lxcj;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lxcj;->c:Lxcj;

    .line 8
    .line 9
    new-instance v0, Lxcj;

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    invoke-direct {v0, v1}, Lxcj;-><init>(I)V

    .line 13
    .line 14
    .line 15
    sput-object v0, Lxcj;->b:Lxcj;

    .line 16
    .line 17
    new-instance v0, Lxcj;

    .line 18
    .line 19
    const/4 v1, 0x0

    .line 20
    invoke-direct {v0, v1}, Lxcj;-><init>(I)V

    .line 21
    .line 22
    .line 23
    sput-object v0, Lxcj;->a:Lxcj;

    .line 24
    .line 25
    return-void
.end method

.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lxcj;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public static final g(Ljava/lang/Object;ILxcl;)Lxcl;
    .locals 1

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    new-instance p2, Lxcl;

    .line 4
    .line 5
    invoke-direct {p2, p0, p1}, Lxcl;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    new-instance v0, Lxck;

    .line 10
    .line 11
    invoke-direct {v0, p0, p1, p2}, Lxck;-><init>(Ljava/lang/Object;ILxcl;)V

    .line 12
    .line 13
    .line 14
    move-object p2, v0

    .line 15
    :goto_0
    return-object p2
.end method

.method public static final h(Ljava/lang/Object;ILxci;)Lxci;
    .locals 1

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    new-instance p2, Lxci;

    .line 4
    .line 5
    invoke-direct {p2, p0, p1}, Lxci;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    new-instance v0, Lxch;

    .line 10
    .line 11
    invoke-direct {v0, p0, p1, p2}, Lxch;-><init>(Ljava/lang/Object;ILxci;)V

    .line 12
    .line 13
    .line 14
    move-object p2, v0

    .line 15
    :goto_0
    return-object p2
.end method

.method public static final i(Lxcv;Ljava/lang/Object;ILxcu;)Lxcu;
    .locals 1

    .line 1
    iget-object p0, p0, Lxcv;->g:Ljava/lang/ref/ReferenceQueue;

    .line 2
    .line 3
    if-nez p3, :cond_0

    .line 4
    .line 5
    new-instance p3, Lxcu;

    .line 6
    .line 7
    invoke-direct {p3, p0, p1, p2}, Lxcu;-><init>(Ljava/lang/ref/ReferenceQueue;Ljava/lang/Object;I)V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    new-instance v0, Lxct;

    .line 12
    .line 13
    invoke-direct {v0, p0, p1, p2, p3}, Lxct;-><init>(Ljava/lang/ref/ReferenceQueue;Ljava/lang/Object;ILxcu;)V

    .line 14
    .line 15
    .line 16
    move-object p3, v0

    .line 17
    :goto_0
    return-object p3
.end method


# virtual methods
.method public final synthetic a(Lxce;Lxca;Lxca;)Lxca;
    .locals 2

    .line 1
    iget p0, p0, Lxcj;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eqz p0, :cond_1

    .line 5
    .line 6
    const/4 v1, 0x1

    .line 7
    if-eq p0, v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Lxcv;

    .line 10
    .line 11
    check-cast p2, Lxcu;

    .line 12
    .line 13
    check-cast p3, Lxcu;

    .line 14
    .line 15
    invoke-virtual {p2}, Lxbv;->get()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    if-eqz p0, :cond_2

    .line 20
    .line 21
    invoke-static {p2}, Lxce;->m(Lxca;)Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    if-nez v1, :cond_2

    .line 26
    .line 27
    iget v0, p2, Lxcu;->a:I

    .line 28
    .line 29
    invoke-static {p1, p0, v0, p3}, Lxcj;->i(Lxcv;Ljava/lang/Object;ILxcu;)Lxcu;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    iget-object p0, p2, Lxcu;->b:Lxcx;

    .line 34
    .line 35
    iget-object p1, p1, Lxcv;->h:Ljava/lang/ref/ReferenceQueue;

    .line 36
    .line 37
    invoke-interface {p0, p1, v0}, Lxcx;->b(Ljava/lang/ref/ReferenceQueue;Lxca;)Lxcx;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    iput-object p0, v0, Lxcu;->b:Lxcx;

    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_0
    check-cast p2, Lxci;

    .line 45
    .line 46
    check-cast p3, Lxci;

    .line 47
    .line 48
    iget-object p0, p2, Lxci;->a:Ljava/lang/Object;

    .line 49
    .line 50
    iget p1, p2, Lxci;->b:I

    .line 51
    .line 52
    invoke-static {p0, p1, p3}, Lxcj;->h(Ljava/lang/Object;ILxci;)Lxci;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    iget-object p0, p2, Lxci;->c:Ljava/lang/Object;

    .line 57
    .line 58
    iput-object p0, v0, Lxci;->c:Ljava/lang/Object;

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_1
    check-cast p1, Lxcm;

    .line 62
    .line 63
    check-cast p2, Lxcl;

    .line 64
    .line 65
    check-cast p3, Lxcl;

    .line 66
    .line 67
    invoke-static {p2}, Lxce;->m(Lxca;)Z

    .line 68
    .line 69
    .line 70
    move-result p0

    .line 71
    if-nez p0, :cond_2

    .line 72
    .line 73
    iget-object p0, p2, Lxcl;->a:Ljava/lang/Object;

    .line 74
    .line 75
    iget v0, p2, Lxcl;->b:I

    .line 76
    .line 77
    invoke-static {p0, v0, p3}, Lxcj;->g(Ljava/lang/Object;ILxcl;)Lxcl;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    iget-object p0, p2, Lxcl;->c:Lxcx;

    .line 82
    .line 83
    iget-object p1, p1, Lxcm;->g:Ljava/lang/ref/ReferenceQueue;

    .line 84
    .line 85
    invoke-interface {p0, p1, v0}, Lxcx;->b(Ljava/lang/ref/ReferenceQueue;Lxca;)Lxcx;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    iput-object p0, v0, Lxcl;->c:Lxcx;

    .line 90
    .line 91
    :cond_2
    :goto_0
    return-object v0
.end method

.method public final synthetic b(Lxce;Ljava/lang/Object;ILxca;)Lxca;
    .locals 1

    .line 1
    iget p0, p0, Lxcj;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_0

    .line 7
    .line 8
    check-cast p1, Lxcv;

    .line 9
    .line 10
    check-cast p4, Lxcu;

    .line 11
    .line 12
    invoke-static {p1, p2, p3, p4}, Lxcj;->i(Lxcv;Ljava/lang/Object;ILxcu;)Lxcu;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    check-cast p4, Lxci;

    .line 18
    .line 19
    invoke-static {p2, p3, p4}, Lxcj;->h(Ljava/lang/Object;ILxci;)Lxci;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    goto :goto_0

    .line 24
    :cond_1
    check-cast p1, Lxcm;

    .line 25
    .line 26
    check-cast p4, Lxcl;

    .line 27
    .line 28
    invoke-static {p2, p3, p4}, Lxcj;->g(Ljava/lang/Object;ILxcl;)Lxcl;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    :goto_0
    return-object p0
.end method

.method public final synthetic c(Lxda;I)Lxce;
    .locals 1

    .line 1
    iget p0, p0, Lxcj;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_0

    .line 7
    .line 8
    new-instance p0, Lxcv;

    .line 9
    .line 10
    invoke-direct {p0, p1, p2}, Lxcv;-><init>(Lxda;I)V

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    new-instance p0, Lxce;

    .line 15
    .line 16
    const/4 v0, 0x0

    .line 17
    invoke-direct {p0, p1, p2, v0}, Lxce;-><init>(Lxda;I[B)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_1
    new-instance p0, Lxcm;

    .line 22
    .line 23
    invoke-direct {p0, p1, p2}, Lxcm;-><init>(Lxda;I)V

    .line 24
    .line 25
    .line 26
    :goto_0
    return-object p0
.end method

.method public final d()Lxcg;
    .locals 1

    .line 1
    iget p0, p0, Lxcj;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_0

    .line 7
    .line 8
    sget-object p0, Lxcg;->b:Lxcg;

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    sget-object p0, Lxcg;->a:Lxcg;

    .line 12
    .line 13
    :goto_0
    return-object p0
.end method

.method public final e()Lxcg;
    .locals 1

    .line 1
    iget p0, p0, Lxcj;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-ne p0, v0, :cond_0

    .line 7
    .line 8
    sget-object p0, Lxcg;->a:Lxcg;

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    sget-object p0, Lxcg;->b:Lxcg;

    .line 12
    .line 13
    :goto_0
    return-object p0
.end method

.method public final synthetic f(Lxce;Lxca;Ljava/lang/Object;)V
    .locals 1

    .line 1
    iget p0, p0, Lxcj;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_0

    .line 7
    .line 8
    check-cast p1, Lxcv;

    .line 9
    .line 10
    check-cast p2, Lxcu;

    .line 11
    .line 12
    iget-object p0, p2, Lxcu;->b:Lxcx;

    .line 13
    .line 14
    iget-object p1, p1, Lxcv;->h:Ljava/lang/ref/ReferenceQueue;

    .line 15
    .line 16
    new-instance v0, Lxcy;

    .line 17
    .line 18
    invoke-direct {v0, p1, p3, p2}, Lxcy;-><init>(Ljava/lang/ref/ReferenceQueue;Ljava/lang/Object;Lxca;)V

    .line 19
    .line 20
    .line 21
    iput-object v0, p2, Lxcu;->b:Lxcx;

    .line 22
    .line 23
    invoke-interface {p0}, Lxcx;->clear()V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    check-cast p2, Lxci;

    .line 28
    .line 29
    iput-object p3, p2, Lxci;->c:Ljava/lang/Object;

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_1
    check-cast p1, Lxcm;

    .line 33
    .line 34
    check-cast p2, Lxcl;

    .line 35
    .line 36
    iget-object p0, p2, Lxcl;->c:Lxcx;

    .line 37
    .line 38
    iget-object p1, p1, Lxcm;->g:Ljava/lang/ref/ReferenceQueue;

    .line 39
    .line 40
    new-instance v0, Lxcy;

    .line 41
    .line 42
    invoke-direct {v0, p1, p3, p2}, Lxcy;-><init>(Ljava/lang/ref/ReferenceQueue;Ljava/lang/Object;Lxca;)V

    .line 43
    .line 44
    .line 45
    iput-object v0, p2, Lxcl;->c:Lxcx;

    .line 46
    .line 47
    invoke-interface {p0}, Lxcx;->clear()V

    .line 48
    .line 49
    .line 50
    :goto_0
    return-void
.end method
