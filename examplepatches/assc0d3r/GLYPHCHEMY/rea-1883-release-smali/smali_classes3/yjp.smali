.class public final Lyjp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyde;


# static fields
.field public static final a:[B


# instance fields
.field public final b:Ljava/security/PublicKey;

.field public final c:Ljava/lang/String;

.field public final d:I

.field public final e:[B


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    new-array v0, v0, [B

    .line 3
    .line 4
    sput-object v0, Lyjp;->a:[B

    .line 5
    .line 6
    return-void
.end method

.method public constructor <init>(Ljava/security/PublicKey;Ljava/lang/String;I[B)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lyjp;->b:Ljava/security/PublicKey;

    .line 5
    .line 6
    iput-object p2, p0, Lyjp;->c:Ljava/lang/String;

    .line 7
    .line 8
    iput p3, p0, Lyjp;->d:I

    .line 9
    .line 10
    iput-object p4, p0, Lyjp;->e:[B

    .line 11
    .line 12
    return-void
.end method

.method public static a(Lyih;)Lyde;
    .locals 5

    .line 1
    invoke-static {}, Lyjp;->b()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    invoke-static {}, Lyjw;->a()Ljava/security/Provider;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    iget-object v1, p0, Lyih;->a:Lyie;

    .line 14
    .line 15
    iget-object v2, p0, Lyih;->b:Lypt;

    .line 16
    .line 17
    invoke-static {v1}, Lyiw;->b(Lyie;)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v3

    .line 21
    const-string v4, "XWING"

    .line 22
    .line 23
    invoke-static {v4, v0}, Ljava/security/KeyFactory;->getInstance(Ljava/lang/String;Ljava/security/Provider;)Ljava/security/KeyFactory;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    new-instance v4, Lyjo;

    .line 28
    .line 29
    invoke-virtual {v2}, Lypt;->c()[B

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    invoke-direct {v4, v2}, Ljava/security/spec/EncodedKeySpec;-><init>([B)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {v0, v4}, Ljava/security/KeyFactory;->generatePublic(Ljava/security/spec/KeySpec;)Ljava/security/PublicKey;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    iget-object p0, p0, Lyih;->c:Lypt;

    .line 41
    .line 42
    iget-object v1, v1, Lyie;->a:Lyic;

    .line 43
    .line 44
    new-instance v2, Lyjp;

    .line 45
    .line 46
    invoke-static {v1}, Lyje;->a(Lyic;)I

    .line 47
    .line 48
    .line 49
    move-result v1

    .line 50
    invoke-virtual {p0}, Lypt;->c()[B

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    invoke-direct {v2, v0, v3, v1, p0}, Lyjp;-><init>(Ljava/security/PublicKey;Ljava/lang/String;I[B)V

    .line 55
    .line 56
    .line 57
    return-object v2

    .line 58
    :cond_0
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 59
    .line 60
    const-string v0, "Can\'t use X-Wing as Conscrypt is not available"

    .line 61
    .line 62
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    throw p0

    .line 66
    :cond_1
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 67
    .line 68
    const-string v0, "Can\'t use X-Wing, as we might be in FIPS mode, Conscrypt is not available, or platform does not support X-Wing."

    .line 69
    .line 70
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    throw p0
.end method

.method public static b()Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-static {v0}, Lsxc;->i(I)Z

    .line 3
    .line 4
    .line 5
    move-result v1

    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 10
    .line 11
    const/16 v3, 0x25

    .line 12
    .line 13
    if-ge v1, v3, :cond_0

    .line 14
    .line 15
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 16
    .line 17
    const/16 v3, 0x1f

    .line 18
    .line 19
    if-lt v1, v3, :cond_1

    .line 20
    .line 21
    invoke-static {v3}, La$$ExternalSyntheticApiModelOutline0;->m(I)I

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    const/16 v3, 0x16

    .line 26
    .line 27
    if-lt v1, v3, :cond_1

    .line 28
    .line 29
    :cond_0
    invoke-static {}, Lyjw;->a()Ljava/security/Provider;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    if-eqz v1, :cond_1

    .line 34
    .line 35
    :try_start_0
    const-string v3, "XWING"

    .line 36
    .line 37
    invoke-static {v3, v1}, Ljava/security/KeyFactory;->getInstance(Ljava/lang/String;Ljava/security/Provider;)Ljava/security/KeyFactory;
    :try_end_0
    .catch Ljava/security/GeneralSecurityException; {:try_start_0 .. :try_end_0} :catch_0

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :catch_0
    :cond_1
    move v0, v2

    .line 42
    :goto_0
    return v0
.end method
