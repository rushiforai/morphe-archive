.class public final Lalf;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lalf;

.field public static final b:Lalf;

.field public static final c:Lalf;

.field public static final d:Lalf;

.field public static final e:Lalf;

.field public static final f:Lalf;

.field public static final g:Lalf;

.field public static final h:Lalf;


# instance fields
.field public final i:I

.field public final j:I


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lalf;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1, v1}, Lalf;-><init>(II)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lalf;->a:Lalf;

    .line 8
    .line 9
    new-instance v0, Lalf;

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    const/16 v2, 0x8

    .line 13
    .line 14
    invoke-direct {v0, v1, v2}, Lalf;-><init>(II)V

    .line 15
    .line 16
    .line 17
    sput-object v0, Lalf;->b:Lalf;

    .line 18
    .line 19
    new-instance v0, Lalf;

    .line 20
    .line 21
    const/4 v1, 0x2

    .line 22
    const/16 v3, 0xa

    .line 23
    .line 24
    invoke-direct {v0, v1, v3}, Lalf;-><init>(II)V

    .line 25
    .line 26
    .line 27
    sput-object v0, Lalf;->c:Lalf;

    .line 28
    .line 29
    new-instance v0, Lalf;

    .line 30
    .line 31
    const/4 v1, 0x3

    .line 32
    invoke-direct {v0, v1, v3}, Lalf;-><init>(II)V

    .line 33
    .line 34
    .line 35
    sput-object v0, Lalf;->d:Lalf;

    .line 36
    .line 37
    new-instance v0, Lalf;

    .line 38
    .line 39
    const/4 v1, 0x4

    .line 40
    invoke-direct {v0, v1, v3}, Lalf;-><init>(II)V

    .line 41
    .line 42
    .line 43
    sput-object v0, Lalf;->e:Lalf;

    .line 44
    .line 45
    new-instance v0, Lalf;

    .line 46
    .line 47
    const/4 v1, 0x5

    .line 48
    invoke-direct {v0, v1, v3}, Lalf;-><init>(II)V

    .line 49
    .line 50
    .line 51
    sput-object v0, Lalf;->f:Lalf;

    .line 52
    .line 53
    new-instance v0, Lalf;

    .line 54
    .line 55
    const/4 v1, 0x6

    .line 56
    invoke-direct {v0, v1, v3}, Lalf;-><init>(II)V

    .line 57
    .line 58
    .line 59
    sput-object v0, Lalf;->g:Lalf;

    .line 60
    .line 61
    new-instance v0, Lalf;

    .line 62
    .line 63
    invoke-direct {v0, v1, v2}, Lalf;-><init>(II)V

    .line 64
    .line 65
    .line 66
    sput-object v0, Lalf;->h:Lalf;

    .line 67
    .line 68
    return-void
.end method

.method public constructor <init>(II)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput p1, p0, Lalf;->i:I

    .line 5
    .line 6
    iput p2, p0, Lalf;->j:I

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Z
    .locals 3

    .line 1
    invoke-virtual {p0}, Lalf;->b()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget v0, p0, Lalf;->i:I

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    if-eq v0, v1, :cond_0

    .line 11
    .line 12
    const/16 v2, 0x3e9

    .line 13
    .line 14
    if-eq v0, v2, :cond_0

    .line 15
    .line 16
    iget p0, p0, Lalf;->j:I

    .line 17
    .line 18
    const/16 v0, 0xa

    .line 19
    .line 20
    if-eq p0, v0, :cond_1

    .line 21
    .line 22
    :cond_0
    const/4 v1, 0x0

    .line 23
    :cond_1
    return v1
.end method

.method public final b()Z
    .locals 2

    .line 1
    iget v0, p0, Lalf;->i:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x2

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    iget p0, p0, Lalf;->j:I

    .line 9
    .line 10
    if-eqz p0, :cond_0

    .line 11
    .line 12
    const/4 p0, 0x1

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 p0, 0x0

    .line 15
    :goto_0
    return p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, p0, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Lalf;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Lalf;

    .line 10
    .line 11
    iget v1, p0, Lalf;->i:I

    .line 12
    .line 13
    iget v3, p1, Lalf;->i:I

    .line 14
    .line 15
    if-ne v1, v3, :cond_0

    .line 16
    .line 17
    iget p0, p0, Lalf;->j:I

    .line 18
    .line 19
    iget p1, p1, Lalf;->j:I

    .line 20
    .line 21
    if-eq p0, p1, :cond_1

    .line 22
    .line 23
    :cond_0
    move v0, v2

    .line 24
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 2

    .line 1
    iget v0, p0, Lalf;->i:I

    .line 2
    .line 3
    const v1, 0xf4243

    .line 4
    .line 5
    .line 6
    xor-int/2addr v0, v1

    .line 7
    mul-int/2addr v0, v1

    .line 8
    iget p0, p0, Lalf;->j:I

    .line 9
    .line 10
    xor-int/2addr v0, p0

    .line 11
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "DynamicRange{encoding="

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget v1, p0, Lalf;->i:I

    .line 9
    .line 10
    const/16 v2, 0x3e9

    .line 11
    .line 12
    if-eq v1, v2, :cond_0

    .line 13
    .line 14
    packed-switch v1, :pswitch_data_0

    .line 15
    .line 16
    .line 17
    const-string v1, "<Unknown>"

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :pswitch_0
    const-string v1, "HDR10_SMPTE_2094_50"

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :pswitch_1
    const-string v1, "HLG_SMPTE_2094_50"

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :pswitch_2
    const-string v1, "DOLBY_VISION"

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :pswitch_3
    const-string v1, "HDR10_PLUS"

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :pswitch_4
    const-string v1, "HDR10"

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :pswitch_5
    const-string v1, "HLG"

    .line 36
    .line 37
    goto :goto_0

    .line 38
    :pswitch_6
    const-string v1, "HDR_UNSPECIFIED"

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :pswitch_7
    const-string v1, "SDR"

    .line 42
    .line 43
    goto :goto_0

    .line 44
    :pswitch_8
    const-string v1, "UNSPECIFIED"

    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_0
    const-string v1, "SDR_SMPTE_2094_50"

    .line 48
    .line 49
    :goto_0
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 50
    .line 51
    .line 52
    const-string v1, ", bitDepth="

    .line 53
    .line 54
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 55
    .line 56
    .line 57
    iget p0, p0, Lalf;->j:I

    .line 58
    .line 59
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 60
    .line 61
    .line 62
    const/16 p0, 0x7d

    .line 63
    .line 64
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 65
    .line 66
    .line 67
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    return-object p0

    .line 72
    nop

    .line 73
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
