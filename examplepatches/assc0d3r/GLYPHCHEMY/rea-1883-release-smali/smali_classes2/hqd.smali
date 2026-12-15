.class public final Lhqd;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final synthetic a:I

.field private static final b:Lj$/time/Duration;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-wide/16 v0, 0x3

    .line 2
    .line 3
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhqd;->b:Lj$/time/Duration;

    .line 8
    .line 9
    return-void
.end method

.method public static a(Lovw;Z)I
    .locals 4

    .line 1
    sget-object v0, Lovw;->c:Lovw;

    .line 2
    .line 3
    if-eq p0, v0, :cond_8

    .line 4
    .line 5
    sget-object v0, Lovw;->i:Lovw;

    .line 6
    .line 7
    if-eq p0, v0, :cond_8

    .line 8
    .line 9
    invoke-static {}, Losq;->c()Losq;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-virtual {v0}, Losq;->l()I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    const/4 v1, 0x1

    .line 18
    const v2, 0x7f140253

    .line 19
    .line 20
    .line 21
    const/4 v3, 0x4

    .line 22
    if-eq v0, v1, :cond_2

    .line 23
    .line 24
    sget-object p1, Lovu;->a:Lovu;

    .line 25
    .line 26
    invoke-virtual {p0}, Lovw;->ordinal()I

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    if-eq p0, v3, :cond_1

    .line 31
    .line 32
    const/16 p1, 0x15

    .line 33
    .line 34
    if-eq p0, p1, :cond_a

    .line 35
    .line 36
    const/16 p1, 0x12

    .line 37
    .line 38
    if-eq p0, p1, :cond_a

    .line 39
    .line 40
    const/16 p1, 0x13

    .line 41
    .line 42
    if-eq p0, p1, :cond_0

    .line 43
    .line 44
    const v2, 0x7f140070

    .line 45
    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_0
    const v2, 0x7f140072

    .line 49
    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_1
    const v2, 0x7f140076

    .line 53
    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_2
    sget-object v0, Lovu;->a:Lovu;

    .line 57
    .line 58
    invoke-virtual {p0}, Lovw;->ordinal()I

    .line 59
    .line 60
    .line 61
    move-result p0

    .line 62
    const/4 v0, 0x3

    .line 63
    if-eq p0, v0, :cond_7

    .line 64
    .line 65
    if-eq p0, v3, :cond_6

    .line 66
    .line 67
    const/4 v0, 0x7

    .line 68
    if-eq p0, v0, :cond_a

    .line 69
    .line 70
    const/16 v0, 0xc

    .line 71
    .line 72
    if-eq p0, v0, :cond_4

    .line 73
    .line 74
    if-eqz p1, :cond_3

    .line 75
    .line 76
    const v2, 0x7f14082d

    .line 77
    .line 78
    .line 79
    goto :goto_0

    .line 80
    :cond_3
    const v2, 0x7f14082c

    .line 81
    .line 82
    .line 83
    goto :goto_0

    .line 84
    :cond_4
    if-eqz p1, :cond_5

    .line 85
    .line 86
    const v2, 0x7f14115a

    .line 87
    .line 88
    .line 89
    goto :goto_0

    .line 90
    :cond_5
    const v2, 0x7f141159

    .line 91
    .line 92
    .line 93
    goto :goto_0

    .line 94
    :cond_6
    const v2, 0x7f140227

    .line 95
    .line 96
    .line 97
    goto :goto_0

    .line 98
    :cond_7
    const/4 v2, 0x0

    .line 99
    goto :goto_0

    .line 100
    :cond_8
    if-eqz p1, :cond_9

    .line 101
    .line 102
    const v2, 0x7f140828

    .line 103
    .line 104
    .line 105
    goto :goto_0

    .line 106
    :cond_9
    const v2, 0x7f140824

    .line 107
    .line 108
    .line 109
    :cond_a
    :goto_0
    return v2
.end method

.method public static b(Landroid/content/Context;Ljava/lang/String;IILandroid/view/View$OnClickListener;)V
    .locals 6

    .line 1
    invoke-virtual {p0, p2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v1

    .line 5
    if-eqz p4, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, 0x0

    .line 13
    :goto_0
    move-object v3, p0

    .line 14
    const/4 v5, 0x0

    .line 15
    move-object v2, v1

    .line 16
    move-object v0, p1

    .line 17
    move-object v4, p4

    .line 18
    invoke-static/range {v0 .. v5}, Lrxi;->b(Ljava/lang/String;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Landroid/view/View$OnClickListener;Landroid/view/View$OnClickListener;)Loyq;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    sget-object p1, Lhqd;->b:Lj$/time/Duration;

    .line 23
    .line 24
    invoke-virtual {p0, p1}, Loyq;->p(Lj$/time/Duration;)V

    .line 25
    .line 26
    .line 27
    const/4 p1, 0x1

    .line 28
    invoke-virtual {p0, p1}, Loyq;->r(Z)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {p0}, Loyq;->a()Loyz;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    sget-object p1, Lnqi;->b:Lnqi;

    .line 36
    .line 37
    new-instance p2, Lhnr;

    .line 38
    .line 39
    const/16 p3, 0xe

    .line 40
    .line 41
    invoke-direct {p2, p0, p3}, Lhnr;-><init>(Ljava/lang/Object;I)V

    .line 42
    .line 43
    .line 44
    invoke-interface {p1, p2}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 45
    .line 46
    .line 47
    return-void
.end method

.method public static c(I)Z
    .locals 1

    .line 1
    const v0, 0x7f140227

    .line 2
    .line 3
    .line 4
    if-ne p0, v0, :cond_0

    .line 5
    .line 6
    const/4 p0, 0x1

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x0

    .line 9
    :goto_0
    return p0
.end method

.method public static d(Lovw;Lovu;)I
    .locals 4

    .line 1
    sget-object v0, Lovw;->c:Lovw;

    .line 2
    .line 3
    if-eq p0, v0, :cond_7

    .line 4
    .line 5
    sget-object v0, Lovw;->i:Lovw;

    .line 6
    .line 7
    if-eq p0, v0, :cond_7

    .line 8
    .line 9
    sget-object p1, Lovw;->x:Lovw;

    .line 10
    .line 11
    if-ne p0, p1, :cond_0

    .line 12
    .line 13
    const p0, 0x7f1416fe

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    invoke-static {}, Losq;->c()Losq;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    invoke-virtual {p1}, Losq;->l()I

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    add-int/lit8 p1, p1, -0x1

    .line 26
    .line 27
    const/4 v0, 0x1

    .line 28
    if-eq p1, v0, :cond_6

    .line 29
    .line 30
    const/4 v0, 0x2

    .line 31
    const v1, 0x7f141715

    .line 32
    .line 33
    .line 34
    const v2, 0x7f140253

    .line 35
    .line 36
    .line 37
    const/4 v3, 0x7

    .line 38
    if-eq p1, v0, :cond_3

    .line 39
    .line 40
    invoke-virtual {p0}, Lovw;->ordinal()I

    .line 41
    .line 42
    .line 43
    move-result p0

    .line 44
    const/4 p1, 0x3

    .line 45
    if-eq p0, p1, :cond_2

    .line 46
    .line 47
    const/4 p1, 0x4

    .line 48
    if-eq p0, p1, :cond_4

    .line 49
    .line 50
    if-eq p0, v3, :cond_5

    .line 51
    .line 52
    const/16 p1, 0xc

    .line 53
    .line 54
    if-eq p0, p1, :cond_1

    .line 55
    .line 56
    const p0, 0x7f14082e

    .line 57
    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_1
    const p0, 0x7f141431

    .line 61
    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_2
    const/4 p0, 0x0

    .line 65
    goto :goto_0

    .line 66
    :cond_3
    invoke-virtual {p0}, Lovw;->ordinal()I

    .line 67
    .line 68
    .line 69
    move-result p1

    .line 70
    if-eq p1, v3, :cond_5

    .line 71
    .line 72
    const/16 v0, 0x18

    .line 73
    .line 74
    if-eq p1, v0, :cond_4

    .line 75
    .line 76
    const/16 v0, 0x19

    .line 77
    .line 78
    if-eq p1, v0, :cond_4

    .line 79
    .line 80
    invoke-static {p0}, Lhqd;->e(Lovw;)I

    .line 81
    .line 82
    .line 83
    move-result p0

    .line 84
    goto :goto_0

    .line 85
    :cond_4
    move p0, v1

    .line 86
    goto :goto_0

    .line 87
    :cond_5
    move p0, v2

    .line 88
    goto :goto_0

    .line 89
    :cond_6
    invoke-static {p0}, Lhqd;->e(Lovw;)I

    .line 90
    .line 91
    .line 92
    move-result p0

    .line 93
    goto :goto_0

    .line 94
    :cond_7
    invoke-virtual {p1}, Lovu;->ordinal()I

    .line 95
    .line 96
    .line 97
    move-result p0

    .line 98
    packed-switch p0, :pswitch_data_0

    .line 99
    .line 100
    .line 101
    const p0, 0x7f140824

    .line 102
    .line 103
    .line 104
    goto :goto_0

    .line 105
    :pswitch_0
    const p0, 0x7f140827

    .line 106
    .line 107
    .line 108
    goto :goto_0

    .line 109
    :pswitch_1
    const p0, 0x7f140821

    .line 110
    .line 111
    .line 112
    goto :goto_0

    .line 113
    :pswitch_2
    const p0, 0x7f140822

    .line 114
    .line 115
    .line 116
    goto :goto_0

    .line 117
    :pswitch_3
    const p0, 0x7f140823

    .line 118
    .line 119
    .line 120
    goto :goto_0

    .line 121
    :pswitch_4
    const p0, 0x7f140825

    .line 122
    .line 123
    .line 124
    goto :goto_0

    .line 125
    :pswitch_5
    const p0, 0x7f140826

    .line 126
    .line 127
    .line 128
    :goto_0
    return p0

    .line 129
    :pswitch_data_0
    .packed-switch 0x5
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method private static e(Lovw;)I
    .locals 1

    .line 1
    sget-object v0, Lovu;->a:Lovu;

    .line 2
    .line 3
    invoke-virtual {p0}, Lovw;->ordinal()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    const/4 v0, 0x4

    .line 8
    if-eq p0, v0, :cond_2

    .line 9
    .line 10
    const/16 v0, 0x15

    .line 11
    .line 12
    if-eq p0, v0, :cond_1

    .line 13
    .line 14
    const/16 v0, 0x12

    .line 15
    .line 16
    if-eq p0, v0, :cond_1

    .line 17
    .line 18
    const/16 v0, 0x13

    .line 19
    .line 20
    if-eq p0, v0, :cond_0

    .line 21
    .line 22
    const p0, 0x7f14082e

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    const p0, 0x7f140071

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_1
    const p0, 0x7f140253

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_2
    const p0, 0x7f141715

    .line 35
    .line 36
    .line 37
    :goto_0
    return p0
.end method
