.class public final Linj;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/news3/grpc/S3ConnectionUtil"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Linj;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public static a(Lini;)Lacca;
    .locals 4

    .line 1
    new-instance v0, Lacca;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sget-object v1, Lacca;->c:Lacbr;

    .line 7
    .line 8
    sget v2, Lacbv;->d:I

    .line 9
    .line 10
    new-instance v2, Lacbq;

    .line 11
    .line 12
    const-string v3, "X-Goog-Api-Key"

    .line 13
    .line 14
    invoke-direct {v2, v3, v1}, Lacbq;-><init>(Ljava/lang/String;Lacbr;)V

    .line 15
    .line 16
    .line 17
    iget-object v3, p0, Lini;->a:Ljava/lang/String;

    .line 18
    .line 19
    invoke-virtual {v0, v2, v3}, Lacca;->f(Lacbv;Ljava/lang/Object;)V

    .line 20
    .line 21
    .line 22
    new-instance v2, Lacbq;

    .line 23
    .line 24
    const-string v3, "X-Android-Package"

    .line 25
    .line 26
    invoke-direct {v2, v3, v1}, Lacbq;-><init>(Ljava/lang/String;Lacbr;)V

    .line 27
    .line 28
    .line 29
    iget-object v3, p0, Lini;->b:Ljava/lang/String;

    .line 30
    .line 31
    invoke-virtual {v0, v2, v3}, Lacca;->f(Lacbv;Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    new-instance v2, Lacbq;

    .line 35
    .line 36
    const-string v3, "X-Android-Cert"

    .line 37
    .line 38
    invoke-direct {v2, v3, v1}, Lacbq;-><init>(Ljava/lang/String;Lacbr;)V

    .line 39
    .line 40
    .line 41
    iget-object p0, p0, Lini;->c:Ljava/lang/String;

    .line 42
    .line 43
    invoke-virtual {v0, v2, p0}, Lacca;->f(Lacbv;Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    return-object v0
.end method

.method public static b(Lacsc;Labjo;Lini;)Lacsc;
    .locals 5

    .line 1
    invoke-static {p2}, Linj;->a(Lini;)Lacca;

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    new-instance v0, Ltis;

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    new-array v2, v1, [Labzc;

    .line 9
    .line 10
    new-instance v3, Lacsb;

    .line 11
    .line 12
    const/4 v4, 0x0

    .line 13
    invoke-direct {v3, p2, v4}, Lacsb;-><init>(Ljava/lang/Object;I)V

    .line 14
    .line 15
    .line 16
    aput-object v3, v2, v4

    .line 17
    .line 18
    invoke-virtual {p1, v2}, Lacrs;->g([Labzc;)Lacrs;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    check-cast p1, Labjo;

    .line 23
    .line 24
    sget-object p2, Lyvh;->a:Labyy;

    .line 25
    .line 26
    new-instance v2, Lyvh;

    .line 27
    .line 28
    const/4 v3, 0x0

    .line 29
    invoke-direct {v2, v3}, Lyvh;-><init>([B)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {p1, p2, v2}, Lacrs;->h(Labyy;Ljava/lang/Object;)Lacrs;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    check-cast p1, Labjo;

    .line 37
    .line 38
    invoke-virtual {p1, p0}, Labjo;->b(Lacsc;)Lacsc;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    invoke-direct {v0, p0, v1}, Ltis;-><init>(Ljava/lang/Object;I)V

    .line 43
    .line 44
    .line 45
    return-object v0
.end method
