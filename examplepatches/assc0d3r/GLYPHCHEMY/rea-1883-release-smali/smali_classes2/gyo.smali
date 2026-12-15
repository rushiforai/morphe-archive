.class public final Lgyo;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/metrics/ExpressionMetricsUtils"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgyo;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public static a(Lojw;)I
    .locals 3

    .line 1
    invoke-virtual {p0}, Lojw;->ordinal()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/4 v0, 0x4

    .line 6
    const/4 v1, 0x1

    .line 7
    if-eq p0, v1, :cond_2

    .line 8
    .line 9
    const/4 v2, 0x3

    .line 10
    if-eq p0, v2, :cond_1

    .line 11
    .line 12
    if-eq p0, v0, :cond_0

    .line 13
    .line 14
    move v0, v1

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const/4 v0, 0x5

    .line 17
    goto :goto_0

    .line 18
    :cond_1
    const/4 v0, 0x2

    .line 19
    :cond_2
    :goto_0
    return v0
.end method

.method public static b(Lgni;)I
    .locals 2

    .line 1
    invoke-virtual {p0}, Lgni;->ordinal()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/4 v0, 0x1

    .line 6
    if-lez p0, :cond_0

    .line 7
    .line 8
    const/4 v1, 0x4

    .line 9
    if-gt p0, v1, :cond_0

    .line 10
    .line 11
    add-int/2addr v0, p0

    .line 12
    :cond_0
    return v0
.end method

.method public static c(Lzeg;)I
    .locals 6

    .line 1
    iget v0, p0, Lzeg;->p:I

    .line 2
    .line 3
    invoke-static {v0}, Lzdp;->b(I)Lzdp;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    sget-object v0, Lzdp;->a:Lzdp;

    .line 10
    .line 11
    :cond_0
    invoke-virtual {v0}, Lzdp;->ordinal()I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    const/4 v1, 0x1

    .line 16
    if-lez v0, :cond_1

    .line 17
    .line 18
    const/4 v2, 0x6

    .line 19
    if-gt v0, v2, :cond_1

    .line 20
    .line 21
    add-int/2addr v1, v0

    .line 22
    goto :goto_0

    .line 23
    :cond_1
    const/16 v2, 0x8

    .line 24
    .line 25
    packed-switch v0, :pswitch_data_0

    .line 26
    .line 27
    .line 28
    iget v0, p0, Lzeg;->i:I

    .line 29
    .line 30
    and-int/2addr v0, v2

    .line 31
    if-lez v0, :cond_2

    .line 32
    .line 33
    const/16 v1, 0x9

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :pswitch_0
    move v1, v2

    .line 37
    goto :goto_0

    .line 38
    :pswitch_1
    const/16 v1, 0xd

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :pswitch_2
    const/16 v1, 0xc

    .line 42
    .line 43
    goto :goto_0

    .line 44
    :pswitch_3
    const/16 v1, 0xb

    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_2
    sget-object v0, Lgyo;->a:Lxhg;

    .line 48
    .line 49
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    check-cast v0, Lxhd;

    .line 54
    .line 55
    const/16 v2, 0x67

    .line 56
    .line 57
    const-string v3, "ExpressionMetricsUtils.java"

    .line 58
    .line 59
    const-string v4, "com/google/android/apps/inputmethod/libs/expression/metrics/ExpressionMetricsUtils"

    .line 60
    .line 61
    const-string v5, "getModelType"

    .line 62
    .line 63
    invoke-interface {v0, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    check-cast v0, Lxhd;

    .line 68
    .line 69
    iget p0, p0, Lzeg;->d:I

    .line 70
    .line 71
    invoke-static {p0}, Lzdq;->b(I)Lzdq;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    if-nez p0, :cond_3

    .line 76
    .line 77
    sget-object p0, Lzdq;->a:Lzdq;

    .line 78
    .line 79
    :cond_3
    const-string v2, "Failed to find model type for candidate %s"

    .line 80
    .line 81
    iget p0, p0, Lzdq;->J:I

    .line 82
    .line 83
    invoke-interface {v0, v2, p0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 84
    .line 85
    .line 86
    :goto_0
    return v1

    .line 87
    :pswitch_data_0
    .packed-switch 0x7
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
