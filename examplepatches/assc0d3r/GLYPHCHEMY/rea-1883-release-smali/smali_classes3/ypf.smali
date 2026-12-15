.class public final Lypf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyde;


# static fields
.field static final a:Lylb;

.field static final b:Lylb;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Ljava/util/HashMap;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v1, Ljava/util/HashMap;

    .line 7
    .line 8
    invoke-direct {v1}, Ljava/util/HashMap;-><init>()V

    .line 9
    .line 10
    .line 11
    sget-object v2, Lypg;->a:Lypg;

    .line 12
    .line 13
    sget-object v3, Lyhs;->a:Lyhs;

    .line 14
    .line 15
    invoke-static {v2, v3, v0, v1}, Ltre;->D(Ljava/lang/Enum;Ljava/lang/Object;Ljava/util/Map;Ljava/util/Map;)V

    .line 16
    .line 17
    .line 18
    sget-object v2, Lypg;->b:Lypg;

    .line 19
    .line 20
    sget-object v3, Lyhs;->b:Lyhs;

    .line 21
    .line 22
    invoke-static {v2, v3, v0, v1}, Ltre;->D(Ljava/lang/Enum;Ljava/lang/Object;Ljava/util/Map;Ljava/util/Map;)V

    .line 23
    .line 24
    .line 25
    sget-object v2, Lypg;->c:Lypg;

    .line 26
    .line 27
    sget-object v3, Lyhs;->c:Lyhs;

    .line 28
    .line 29
    invoke-static {v2, v3, v0, v1}, Ltre;->D(Ljava/lang/Enum;Ljava/lang/Object;Ljava/util/Map;Ljava/util/Map;)V

    .line 30
    .line 31
    .line 32
    invoke-static {v0, v1}, Ltre;->G(Ljava/util/Map;Ljava/util/Map;)Lylb;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    sput-object v0, Lypf;->a:Lylb;

    .line 37
    .line 38
    new-instance v0, Ljava/util/HashMap;

    .line 39
    .line 40
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 41
    .line 42
    .line 43
    new-instance v1, Ljava/util/HashMap;

    .line 44
    .line 45
    invoke-direct {v1}, Ljava/util/HashMap;-><init>()V

    .line 46
    .line 47
    .line 48
    sget-object v2, Lyph;->a:Lyph;

    .line 49
    .line 50
    sget-object v3, Lyhu;->b:Lyhu;

    .line 51
    .line 52
    invoke-static {v2, v3, v0, v1}, Ltre;->D(Ljava/lang/Enum;Ljava/lang/Object;Ljava/util/Map;Ljava/util/Map;)V

    .line 53
    .line 54
    .line 55
    sget-object v2, Lyph;->b:Lyph;

    .line 56
    .line 57
    sget-object v3, Lyhu;->a:Lyhu;

    .line 58
    .line 59
    invoke-static {v2, v3, v0, v1}, Ltre;->D(Ljava/lang/Enum;Ljava/lang/Object;Ljava/util/Map;Ljava/util/Map;)V

    .line 60
    .line 61
    .line 62
    sget-object v2, Lyph;->c:Lyph;

    .line 63
    .line 64
    sget-object v3, Lyhu;->c:Lyhu;

    .line 65
    .line 66
    invoke-static {v2, v3, v0, v1}, Ltre;->D(Ljava/lang/Enum;Ljava/lang/Object;Ljava/util/Map;Ljava/util/Map;)V

    .line 67
    .line 68
    .line 69
    invoke-static {v0, v1}, Ltre;->G(Ljava/util/Map;Ljava/util/Map;)Lylb;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    sput-object v0, Lypf;->b:Lylb;

    .line 74
    .line 75
    return-void
.end method

.method private constructor <init>(Ljava/security/interfaces/ECPublicKey;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-interface {p1}, Ljava/security/interfaces/ECPublicKey;->getW()Ljava/security/spec/ECPoint;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    invoke-interface {p1}, Ljava/security/interfaces/ECPublicKey;->getParams()Ljava/security/spec/ECParameterSpec;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    invoke-virtual {p1}, Ljava/security/spec/ECParameterSpec;->getCurve()Ljava/security/spec/EllipticCurve;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    invoke-static {p0, p1}, Lyjz;->f(Ljava/security/spec/ECPoint;Ljava/security/spec/EllipticCurve;)V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method public static a(Lyhy;)Lyde;
    .locals 6

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-static {v0}, Lsxc;->i(I)Z

    .line 3
    .line 4
    .line 5
    move-result v1

    .line 6
    if-eqz v1, :cond_1

    .line 7
    .line 8
    iget-object v1, p0, Lyhy;->a:Lyhw;

    .line 9
    .line 10
    sget-object v2, Lypf;->a:Lylb;

    .line 11
    .line 12
    iget-object v3, v1, Lyhw;->b:Lyhs;

    .line 13
    .line 14
    invoke-virtual {v2, v3}, Lylb;->a(Ljava/lang/Object;)Ljava/lang/Enum;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    check-cast v2, Lypg;

    .line 19
    .line 20
    iget-object v3, p0, Lyhy;->b:Ljava/security/spec/ECPoint;

    .line 21
    .line 22
    invoke-virtual {v3}, Ljava/security/spec/ECPoint;->getAffineX()Ljava/math/BigInteger;

    .line 23
    .line 24
    .line 25
    move-result-object v4

    .line 26
    invoke-virtual {v4}, Ljava/math/BigInteger;->toByteArray()[B

    .line 27
    .line 28
    .line 29
    move-result-object v4

    .line 30
    invoke-virtual {v3}, Ljava/security/spec/ECPoint;->getAffineY()Ljava/math/BigInteger;

    .line 31
    .line 32
    .line 33
    move-result-object v3

    .line 34
    invoke-virtual {v3}, Ljava/math/BigInteger;->toByteArray()[B

    .line 35
    .line 36
    .line 37
    move-result-object v3

    .line 38
    invoke-static {v2}, Ltri;->p(Lypg;)Ljava/security/spec/ECParameterSpec;

    .line 39
    .line 40
    .line 41
    move-result-object v2

    .line 42
    new-instance v5, Ljava/math/BigInteger;

    .line 43
    .line 44
    invoke-direct {v5, v0, v4}, Ljava/math/BigInteger;-><init>(I[B)V

    .line 45
    .line 46
    .line 47
    new-instance v4, Ljava/math/BigInteger;

    .line 48
    .line 49
    invoke-direct {v4, v0, v3}, Ljava/math/BigInteger;-><init>(I[B)V

    .line 50
    .line 51
    .line 52
    new-instance v0, Ljava/security/spec/ECPoint;

    .line 53
    .line 54
    invoke-direct {v0, v5, v4}, Ljava/security/spec/ECPoint;-><init>(Ljava/math/BigInteger;Ljava/math/BigInteger;)V

    .line 55
    .line 56
    .line 57
    invoke-virtual {v2}, Ljava/security/spec/ECParameterSpec;->getCurve()Ljava/security/spec/EllipticCurve;

    .line 58
    .line 59
    .line 60
    move-result-object v3

    .line 61
    invoke-static {v0, v3}, Lyjz;->f(Ljava/security/spec/ECPoint;Ljava/security/spec/EllipticCurve;)V

    .line 62
    .line 63
    .line 64
    new-instance v3, Ljava/security/spec/ECPublicKeySpec;

    .line 65
    .line 66
    invoke-direct {v3, v0, v2}, Ljava/security/spec/ECPublicKeySpec;-><init>(Ljava/security/spec/ECPoint;Ljava/security/spec/ECParameterSpec;)V

    .line 67
    .line 68
    .line 69
    sget-object v0, Lypj;->e:Lypj;

    .line 70
    .line 71
    const-string v2, "EC"

    .line 72
    .line 73
    invoke-virtual {v0, v2}, Lypj;->a(Ljava/lang/String;)Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    check-cast v0, Ljava/security/KeyFactory;

    .line 78
    .line 79
    invoke-virtual {v0, v3}, Ljava/security/KeyFactory;->generatePublic(Ljava/security/spec/KeySpec;)Ljava/security/PublicKey;

    .line 80
    .line 81
    .line 82
    move-result-object v0

    .line 83
    check-cast v0, Ljava/security/interfaces/ECPublicKey;

    .line 84
    .line 85
    iget-object v2, v1, Lyhw;->g:Lypt;

    .line 86
    .line 87
    if-eqz v2, :cond_0

    .line 88
    .line 89
    invoke-virtual {v2}, Lypt;->c()[B

    .line 90
    .line 91
    .line 92
    :cond_0
    iget-object v2, v1, Lyhw;->c:Lyht;

    .line 93
    .line 94
    new-instance v3, Lypf;

    .line 95
    .line 96
    invoke-static {v2}, Lypf;->b(Lyht;)Ljava/lang/String;

    .line 97
    .line 98
    .line 99
    iget-object v2, v1, Lyhw;->d:Lyhu;

    .line 100
    .line 101
    sget-object v4, Lypf;->b:Lylb;

    .line 102
    .line 103
    invoke-virtual {v4, v2}, Lylb;->a(Ljava/lang/Object;)Ljava/lang/Enum;

    .line 104
    .line 105
    .line 106
    move-result-object v2

    .line 107
    check-cast v2, Lyph;

    .line 108
    .line 109
    invoke-static {v1}, Lyiw;->a(Lyhw;)Lyiv;

    .line 110
    .line 111
    .line 112
    iget-object p0, p0, Lyhy;->d:Lypt;

    .line 113
    .line 114
    invoke-virtual {p0}, Lypt;->c()[B

    .line 115
    .line 116
    .line 117
    invoke-direct {v3, v0}, Lypf;-><init>(Ljava/security/interfaces/ECPublicKey;)V

    .line 118
    .line 119
    .line 120
    return-object v3

    .line 121
    :cond_1
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 122
    .line 123
    const-string v0, "Cannot use ECIES in FIPS-mode."

    .line 124
    .line 125
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    throw p0
.end method

.method static final b(Lyht;)Ljava/lang/String;
    .locals 2

    .line 1
    sget-object v0, Lyht;->a:Lyht;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    const-string p0, "HmacSha1"

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    sget-object v0, Lyht;->b:Lyht;

    .line 13
    .line 14
    invoke-virtual {p0, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    const-string p0, "HmacSha224"

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_1
    sget-object v0, Lyht;->c:Lyht;

    .line 24
    .line 25
    invoke-virtual {p0, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    if-eqz v0, :cond_2

    .line 30
    .line 31
    const-string p0, "HmacSha256"

    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_2
    sget-object v0, Lyht;->d:Lyht;

    .line 35
    .line 36
    invoke-virtual {p0, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    if-eqz v0, :cond_3

    .line 41
    .line 42
    const-string p0, "HmacSha384"

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_3
    sget-object v0, Lyht;->e:Lyht;

    .line 46
    .line 47
    invoke-virtual {p0, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    if-eqz v0, :cond_4

    .line 52
    .line 53
    const-string p0, "HmacSha512"

    .line 54
    .line 55
    :goto_0
    return-object p0

    .line 56
    :cond_4
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 57
    .line 58
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    const-string v1, "hash unsupported for EciesAeadHkdf: "

    .line 67
    .line 68
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    invoke-direct {v0, p0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    throw v0
.end method
