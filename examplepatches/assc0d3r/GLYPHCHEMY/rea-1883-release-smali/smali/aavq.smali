.class public abstract Laavq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laayo;


# static fields
.field private static final a:Laawt;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    sget-object v0, Laawt;->a:Laawt;

    .line 2
    .line 3
    sput-object v0, Laavq;->a:Laawt;

    .line 4
    .line 5
    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method private static final m(Laayi;)V
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    invoke-interface {p0}, Laayi;->Q()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    new-instance p0, Laazh;

    .line 10
    .line 11
    invoke-direct {p0}, Laazh;-><init>()V

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0}, Laazh;->a()Laaya;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    throw p0

    .line 19
    :cond_0
    return-void
.end method


# virtual methods
.method public final a(Laawg;Laawt;)Laayi;
    .locals 0

    .line 1
    invoke-virtual {p1}, Laawg;->g()Laawj;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-virtual {p0, p1, p2}, Laavq;->l(Laawj;Laawt;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const/4 p2, 0x0

    .line 10
    invoke-virtual {p1, p2}, Laawj;->z(I)V

    .line 11
    .line 12
    .line 13
    invoke-static {p0}, Laavq;->m(Laayi;)V

    .line 14
    .line 15
    .line 16
    return-object p0
.end method

.method public final b([BLaawt;)Laayi;
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    array-length v1, p1

    .line 3
    invoke-virtual {p0, p1, v0, v1, p2}, Laavq;->c([BIILaawt;)Laayi;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final c([BIILaawt;)Laayi;
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2, p3, p4}, Laavq;->d([BIILaawt;)Laayi;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Laavq;->m(Laayi;)V

    .line 6
    .line 7
    .line 8
    return-object p0
.end method

.method public d([BIILaawt;)Laayi;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final bridge synthetic e(Laawg;)Ljava/lang/Object;
    .locals 1

    .line 1
    sget-object v0, Laavq;->a:Laawt;

    .line 2
    .line 3
    invoke-virtual {p0, p1, v0}, Laavq;->a(Laawg;Laawt;)Laayi;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final bridge synthetic f([B)Ljava/lang/Object;
    .locals 1

    .line 1
    sget-object v0, Laavq;->a:Laawt;

    .line 2
    .line 3
    invoke-virtual {p0, p1, v0}, Laavq;->b([BLaawt;)Laayi;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final bridge synthetic g(Laawg;Laawt;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2}, Laavq;->a(Laawg;Laawt;)Laayi;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final bridge synthetic h(Laawj;Laawt;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2}, Laavq;->l(Laawj;Laawt;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Laavq;->m(Laayi;)V

    .line 6
    .line 7
    .line 8
    return-object p0
.end method

.method public final bridge synthetic i(Ljava/io/InputStream;Laawt;)Ljava/lang/Object;
    .locals 1

    .line 1
    const/16 v0, 0x1000

    .line 2
    .line 3
    invoke-static {p1, v0}, Laawj;->K(Ljava/io/InputStream;I)Laawj;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-virtual {p0, p1, p2}, Laavq;->l(Laawj;Laawt;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    const/4 p2, 0x0

    .line 12
    invoke-virtual {p1, p2}, Laawj;->z(I)V

    .line 13
    .line 14
    .line 15
    invoke-static {p0}, Laavq;->m(Laayi;)V

    .line 16
    .line 17
    .line 18
    return-object p0
.end method

.method public final bridge synthetic j([BLaawt;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2}, Laavq;->b([BLaawt;)Laayi;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final bridge synthetic k([BIILaawt;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2, p3, p4}, Laavq;->c([BIILaawt;)Laayi;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
