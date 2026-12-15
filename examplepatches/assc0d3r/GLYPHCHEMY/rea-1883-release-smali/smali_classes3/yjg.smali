.class public final Lyjg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyde;


# direct methods
.method private constructor <init>(Lypt;Lypt;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1}, Lypt;->c()[B

    .line 5
    .line 6
    .line 7
    invoke-virtual {p2}, Lypt;->c()[B

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public static a(Lyih;)Lyde;
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-static {v0}, Lsxc;->i(I)Z

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    if-eqz v0, :cond_1

    .line 7
    .line 8
    iget-object v0, p0, Lyih;->a:Lyie;

    .line 9
    .line 10
    iget-object v1, v0, Lyie;->a:Lyic;

    .line 11
    .line 12
    sget-object v2, Lyic;->g:Lyic;

    .line 13
    .line 14
    if-ne v1, v2, :cond_0

    .line 15
    .line 16
    invoke-static {p0}, Lyjp;->a(Lyih;)Lyde;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    iget-object v2, p0, Lyih;->b:Lypt;

    .line 22
    .line 23
    new-instance v3, Lyjg;

    .line 24
    .line 25
    invoke-static {v1}, Lsxc;->e(Lyic;)Lyjb;

    .line 26
    .line 27
    .line 28
    iget-object v1, v0, Lyie;->b:Lyib;

    .line 29
    .line 30
    invoke-static {v1}, Lsxc;->j(Lyib;)Lwin;

    .line 31
    .line 32
    .line 33
    iget-object v0, v0, Lyie;->c:Lyhz;

    .line 34
    .line 35
    invoke-static {v0}, Lsxc;->d(Lyhz;)Lyiy;

    .line 36
    .line 37
    .line 38
    iget-object p0, p0, Lyih;->c:Lypt;

    .line 39
    .line 40
    invoke-direct {v3, v2, p0}, Lyjg;-><init>(Lypt;Lypt;)V

    .line 41
    .line 42
    .line 43
    move-object p0, v3

    .line 44
    :goto_0
    return-object p0

    .line 45
    :cond_1
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 46
    .line 47
    const-string v0, "Cannot use HPKE in FIPS-mode."

    .line 48
    .line 49
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    throw p0
.end method
