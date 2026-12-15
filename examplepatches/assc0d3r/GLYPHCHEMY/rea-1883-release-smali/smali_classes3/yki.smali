.class public final Lyki;
.super Lydf;
.source "PG"


# instance fields
.field public final a:Laalr;


# direct methods
.method public constructor <init>(Laalr;Lyeb;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lydf;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {p1, p2}, Lyki;->e(Laalr;Lyeb;)V

    .line 5
    .line 6
    .line 7
    iput-object p1, p0, Lyki;->a:Laalr;

    .line 8
    .line 9
    return-void
.end method

.method private static e(Laalr;Lyeb;)V
    .locals 1

    .line 1
    iget-object p0, p0, Laalr;->d:Ljava/lang/Object;

    .line 2
    .line 3
    sget-object v0, Lydu;->b:Lydu;

    .line 4
    .line 5
    invoke-virtual {p0, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    sget-object v0, Lydu;->c:Lydu;

    .line 12
    .line 13
    invoke-virtual {p0, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    if-eqz p0, :cond_1

    .line 18
    .line 19
    :cond_0
    if-eqz p1, :cond_2

    .line 20
    .line 21
    :cond_1
    return-void

    .line 22
    :cond_2
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 23
    .line 24
    const-string p1, "SecretKeyAccess is required"

    .line 25
    .line 26
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    throw p0
.end method


# virtual methods
.method public final a()Lyds;
    .locals 2

    .line 1
    new-instance v0, Lykh;

    .line 2
    .line 3
    iget-object p0, p0, Lyki;->a:Laalr;

    .line 4
    .line 5
    iget-object v1, p0, Laalr;->c:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast v1, Ljava/lang/String;

    .line 8
    .line 9
    iget-object p0, p0, Laalr;->a:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p0, Lydv;

    .line 12
    .line 13
    invoke-direct {v0, v1, p0}, Lykh;-><init>(Ljava/lang/String;Lydv;)V

    .line 14
    .line 15
    .line 16
    return-object v0
.end method

.method public final b()Ljava/lang/Integer;
    .locals 0

    .line 1
    iget-object p0, p0, Lyki;->a:Laalr;

    .line 2
    .line 3
    iget-object p0, p0, Laalr;->b:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast p0, Ljava/lang/Integer;

    .line 6
    .line 7
    return-object p0
.end method

.method public final c()Lypt;
    .locals 2

    .line 1
    iget-object p0, p0, Lyki;->a:Laalr;

    .line 2
    .line 3
    iget-object v0, p0, Laalr;->a:Ljava/lang/Object;

    .line 4
    .line 5
    sget-object v1, Lydv;->d:Lydv;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    new-array p0, p0, [B

    .line 15
    .line 16
    invoke-static {p0}, Lypt;->b([B)Lypt;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    sget-object v1, Lydv;->b:Lydv;

    .line 22
    .line 23
    invoke-virtual {v0, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    if-eqz v1, :cond_1

    .line 28
    .line 29
    iget-object p0, p0, Laalr;->b:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast p0, Ljava/lang/Integer;

    .line 32
    .line 33
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 34
    .line 35
    .line 36
    move-result p0

    .line 37
    invoke-static {p0}, Lyks;->b(I)Lypt;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    goto :goto_0

    .line 42
    :cond_1
    sget-object v1, Lydv;->c:Lydv;

    .line 43
    .line 44
    invoke-virtual {v0, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 45
    .line 46
    .line 47
    move-result v1

    .line 48
    if-nez v1, :cond_2

    .line 49
    .line 50
    sget-object v1, Lydv;->e:Lydv;

    .line 51
    .line 52
    invoke-virtual {v0, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    if-nez v0, :cond_2

    .line 57
    .line 58
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 59
    .line 60
    const-string v0, "Unknown output prefix type"

    .line 61
    .line 62
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    throw p0

    .line 66
    :cond_2
    iget-object p0, p0, Laalr;->b:Ljava/lang/Object;

    .line 67
    .line 68
    check-cast p0, Ljava/lang/Integer;

    .line 69
    .line 70
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 71
    .line 72
    .line 73
    move-result p0

    .line 74
    invoke-static {p0}, Lyks;->a(I)Lypt;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    :goto_0
    return-object p0
.end method

.method public final d(Lyeb;)Laalr;
    .locals 0

    .line 1
    iget-object p0, p0, Lyki;->a:Laalr;

    .line 2
    .line 3
    invoke-static {p0, p1}, Lyki;->e(Laalr;Lyeb;)V

    .line 4
    .line 5
    .line 6
    return-object p0
.end method
