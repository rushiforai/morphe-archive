.class public final Llhx;
.super Llog;
.source "PG"


# static fields
.field public static final CREATOR:Landroid/os/Parcelable$Creator;

.field public static final a:Llhx;


# instance fields
.field public final b:I

.field public final c:I

.field public final d:Ljava/lang/String;

.field public final e:Ljava/lang/Integer;

.field public final f:Landroid/os/Bundle;

.field private final g:Landroid/app/PendingIntent;


# direct methods
.method static constructor <clinit>()V
    .locals 7

    .line 1
    new-instance v0, Llhx;

    .line 2
    .line 3
    const/4 v5, 0x0

    .line 4
    const/4 v6, 0x0

    .line 5
    const/4 v1, 0x1

    .line 6
    const/4 v2, 0x0

    .line 7
    const/4 v3, 0x0

    .line 8
    const/4 v4, 0x0

    .line 9
    invoke-direct/range {v0 .. v6}, Llhx;-><init>(IILandroid/app/PendingIntent;Ljava/lang/String;Ljava/lang/Integer;Landroid/os/Bundle;)V

    .line 10
    .line 11
    .line 12
    sput-object v0, Llhx;->a:Llhx;

    .line 13
    .line 14
    new-instance v0, Lley;

    .line 15
    .line 16
    const/4 v1, 0x7

    .line 17
    invoke-direct {v0, v1}, Lley;-><init>(I)V

    .line 18
    .line 19
    .line 20
    sput-object v0, Llhx;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 21
    .line 22
    return-void
.end method

.method public constructor <init>(IILandroid/app/PendingIntent;Ljava/lang/String;Ljava/lang/Integer;Landroid/os/Bundle;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Llog;-><init>()V

    .line 2
    .line 3
    .line 4
    iput p1, p0, Llhx;->b:I

    .line 5
    .line 6
    iput p2, p0, Llhx;->c:I

    .line 7
    .line 8
    iput-object p3, p0, Llhx;->g:Landroid/app/PendingIntent;

    .line 9
    .line 10
    iput-object p4, p0, Llhx;->d:Ljava/lang/String;

    .line 11
    .line 12
    iput-object p5, p0, Llhx;->e:Ljava/lang/Integer;

    .line 13
    .line 14
    iput-object p6, p0, Llhx;->f:Landroid/os/Bundle;

    .line 15
    .line 16
    return-void
.end method

.method public static b(I)Ljava/lang/String;
    .locals 2

    .line 1
    const/16 v0, 0x63

    .line 2
    .line 3
    if-eq p0, v0, :cond_1

    .line 4
    .line 5
    const/16 v0, 0x5dc

    .line 6
    .line 7
    if-eq p0, v0, :cond_0

    .line 8
    .line 9
    packed-switch p0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    packed-switch p0, :pswitch_data_1

    .line 13
    .line 14
    .line 15
    const/16 v0, 0x29

    .line 16
    .line 17
    const-string v1, "UNKNOWN_ERROR_CODE("

    .line 18
    .line 19
    invoke-static {v0, p0, v1}, La;->cm(BILjava/lang/String;)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    goto :goto_0

    .line 24
    :pswitch_0
    const-string p0, "FEATURE_MISSING_OR_NEEDS_UPDATE"

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :pswitch_1
    const-string p0, "API_INSTALL_REQUIRED"

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :pswitch_2
    const-string p0, "API_DISABLED_FOR_CONNECTION"

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :pswitch_3
    const-string p0, "API_DISABLED"

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :pswitch_4
    const-string p0, "RESOLUTION_ACTIVITY_NOT_FOUND"

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :pswitch_5
    const-string p0, "API_VERSION_UPDATE_REQUIRED"

    .line 40
    .line 41
    goto :goto_0

    .line 42
    :pswitch_6
    const-string p0, "RESTRICTED_PROFILE"

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :pswitch_7
    const-string p0, "SERVICE_MISSING_PERMISSION"

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :pswitch_8
    const-string p0, "SERVICE_UPDATING"

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :pswitch_9
    const-string p0, "SIGN_IN_FAILED"

    .line 52
    .line 53
    goto :goto_0

    .line 54
    :pswitch_a
    const-string p0, "API_UNAVAILABLE"

    .line 55
    .line 56
    goto :goto_0

    .line 57
    :pswitch_b
    const-string p0, "INTERRUPTED"

    .line 58
    .line 59
    goto :goto_0

    .line 60
    :pswitch_c
    const-string p0, "TIMEOUT"

    .line 61
    .line 62
    goto :goto_0

    .line 63
    :pswitch_d
    const-string p0, "CANCELED"

    .line 64
    .line 65
    goto :goto_0

    .line 66
    :pswitch_e
    const-string p0, "LICENSE_CHECK_FAILED"

    .line 67
    .line 68
    goto :goto_0

    .line 69
    :pswitch_f
    const-string p0, "DEVELOPER_ERROR"

    .line 70
    .line 71
    goto :goto_0

    .line 72
    :pswitch_10
    const-string p0, "SERVICE_INVALID"

    .line 73
    .line 74
    goto :goto_0

    .line 75
    :pswitch_11
    const-string p0, "INTERNAL_ERROR"

    .line 76
    .line 77
    goto :goto_0

    .line 78
    :pswitch_12
    const-string p0, "NETWORK_ERROR"

    .line 79
    .line 80
    goto :goto_0

    .line 81
    :pswitch_13
    const-string p0, "RESOLUTION_REQUIRED"

    .line 82
    .line 83
    goto :goto_0

    .line 84
    :pswitch_14
    const-string p0, "INVALID_ACCOUNT"

    .line 85
    .line 86
    goto :goto_0

    .line 87
    :pswitch_15
    const-string p0, "SIGN_IN_REQUIRED"

    .line 88
    .line 89
    goto :goto_0

    .line 90
    :pswitch_16
    const-string p0, "SERVICE_DISABLED"

    .line 91
    .line 92
    goto :goto_0

    .line 93
    :pswitch_17
    const-string p0, "SERVICE_VERSION_UPDATE_REQUIRED"

    .line 94
    .line 95
    goto :goto_0

    .line 96
    :pswitch_18
    const-string p0, "SERVICE_MISSING"

    .line 97
    .line 98
    goto :goto_0

    .line 99
    :pswitch_19
    const-string p0, "SUCCESS"

    .line 100
    .line 101
    goto :goto_0

    .line 102
    :pswitch_1a
    const-string p0, "UNKNOWN"

    .line 103
    .line 104
    goto :goto_0

    .line 105
    :cond_0
    const-string p0, "DRIVE_EXTERNAL_STORAGE_REQUIRED"

    .line 106
    .line 107
    goto :goto_0

    .line 108
    :cond_1
    const-string p0, "UNFINISHED"

    .line 109
    .line 110
    :goto_0
    return-object p0

    .line 111
    :pswitch_data_0
    .packed-switch -0x1
        :pswitch_1a
        :pswitch_19
        :pswitch_18
        :pswitch_17
        :pswitch_16
        :pswitch_15
        :pswitch_14
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
    .end packed-switch

    .line 112
    .line 113
    .line 114
    .line 115
    .line 116
    .line 117
    .line 118
    .line 119
    .line 120
    .line 121
    .line 122
    .line 123
    .line 124
    .line 125
    .line 126
    .line 127
    .line 128
    .line 129
    .line 130
    .line 131
    .line 132
    .line 133
    .line 134
    .line 135
    .line 136
    .line 137
    .line 138
    .line 139
    .line 140
    .line 141
    :pswitch_data_1
    .packed-switch 0xd
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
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


# virtual methods
.method public final a()Landroid/app/PendingIntent;
    .locals 3

    .line 1
    iget-object v0, p0, Llhx;->f:Landroid/os/Bundle;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const-string v1, "pendingIntent"

    .line 6
    .line 7
    const-class v2, Landroid/app/PendingIntent;

    .line 8
    .line 9
    invoke-static {v0, v1, v2}, Lbon;->t(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Landroid/app/PendingIntent;

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const/4 v0, 0x0

    .line 17
    :goto_0
    if-nez v0, :cond_1

    .line 18
    .line 19
    iget-object v0, p0, Llhx;->g:Landroid/app/PendingIntent;

    .line 20
    .line 21
    :cond_1
    return-object v0
.end method

.method public final c()Z
    .locals 1

    .line 1
    iget v0, p0, Llhx;->c:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Llhx;->a()Landroid/app/PendingIntent;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method public final d()Z
    .locals 0

    .line 1
    iget p0, p0, Llhx;->c:I

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 5

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, p0, :cond_2

    .line 3
    .line 4
    instance-of v1, p1, Llhx;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    check-cast p1, Llhx;

    .line 10
    .line 11
    iget v1, p0, Llhx;->c:I

    .line 12
    .line 13
    iget v3, p1, Llhx;->c:I

    .line 14
    .line 15
    if-ne v1, v3, :cond_1

    .line 16
    .line 17
    iget-object v1, p0, Llhx;->g:Landroid/app/PendingIntent;

    .line 18
    .line 19
    iget-object v3, p1, Llhx;->g:Landroid/app/PendingIntent;

    .line 20
    .line 21
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    if-eqz v1, :cond_1

    .line 26
    .line 27
    iget-object v1, p0, Llhx;->d:Ljava/lang/String;

    .line 28
    .line 29
    iget-object v3, p1, Llhx;->d:Ljava/lang/String;

    .line 30
    .line 31
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    if-eqz v1, :cond_1

    .line 36
    .line 37
    iget-object v1, p0, Llhx;->e:Ljava/lang/Integer;

    .line 38
    .line 39
    iget-object v3, p1, Llhx;->e:Ljava/lang/Integer;

    .line 40
    .line 41
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 42
    .line 43
    .line 44
    move-result v1

    .line 45
    if-eqz v1, :cond_1

    .line 46
    .line 47
    iget-object p0, p0, Llhx;->f:Landroid/os/Bundle;

    .line 48
    .line 49
    iget-object p1, p1, Llhx;->f:Landroid/os/Bundle;

    .line 50
    .line 51
    if-eqz p0, :cond_0

    .line 52
    .line 53
    if-eqz p1, :cond_0

    .line 54
    .line 55
    invoke-virtual {p0}, Landroid/os/Bundle;->size()I

    .line 56
    .line 57
    .line 58
    move-result v1

    .line 59
    invoke-virtual {p1}, Landroid/os/Bundle;->size()I

    .line 60
    .line 61
    .line 62
    move-result v3

    .line 63
    if-ne v1, v3, :cond_1

    .line 64
    .line 65
    invoke-virtual {p0}, Landroid/os/Bundle;->keySet()Ljava/util/Set;

    .line 66
    .line 67
    .line 68
    move-result-object v1

    .line 69
    invoke-virtual {p1}, Landroid/os/Bundle;->keySet()Ljava/util/Set;

    .line 70
    .line 71
    .line 72
    move-result-object v3

    .line 73
    invoke-interface {v1, v3}, Ljava/util/Set;->containsAll(Ljava/util/Collection;)Z

    .line 74
    .line 75
    .line 76
    move-result v3

    .line 77
    if-eqz v3, :cond_1

    .line 78
    .line 79
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 80
    .line 81
    .line 82
    move-result-object v1

    .line 83
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 84
    .line 85
    .line 86
    move-result v3

    .line 87
    if-eqz v3, :cond_2

    .line 88
    .line 89
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object v3

    .line 93
    check-cast v3, Ljava/lang/String;

    .line 94
    .line 95
    invoke-virtual {p0, v3}, Landroid/os/Bundle;->get(Ljava/lang/String;)Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object v4

    .line 99
    invoke-virtual {p1, v3}, Landroid/os/Bundle;->get(Ljava/lang/String;)Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object v3

    .line 103
    invoke-static {v4, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 104
    .line 105
    .line 106
    move-result v3

    .line 107
    if-eqz v3, :cond_1

    .line 108
    .line 109
    goto :goto_0

    .line 110
    :cond_0
    if-eq p0, p1, :cond_2

    .line 111
    .line 112
    :cond_1
    move v0, v2

    .line 113
    :cond_2
    return v0
.end method

.method public final hashCode()I
    .locals 7

    .line 1
    iget v0, p0, Llhx;->c:I

    .line 2
    .line 3
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object v1, p0, Llhx;->g:Landroid/app/PendingIntent;

    .line 8
    .line 9
    iget-object v2, p0, Llhx;->d:Ljava/lang/String;

    .line 10
    .line 11
    iget-object v3, p0, Llhx;->e:Ljava/lang/Integer;

    .line 12
    .line 13
    iget-object p0, p0, Llhx;->f:Landroid/os/Bundle;

    .line 14
    .line 15
    const/4 v4, 0x1

    .line 16
    const/4 v5, 0x0

    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    move p0, v4

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    move p0, v5

    .line 22
    :goto_0
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    const/4 v6, 0x5

    .line 27
    new-array v6, v6, [Ljava/lang/Object;

    .line 28
    .line 29
    aput-object v0, v6, v5

    .line 30
    .line 31
    aput-object v1, v6, v4

    .line 32
    .line 33
    const/4 v0, 0x2

    .line 34
    aput-object v2, v6, v0

    .line 35
    .line 36
    const/4 v0, 0x3

    .line 37
    aput-object v3, v6, v0

    .line 38
    .line 39
    const/4 v0, 0x4

    .line 40
    aput-object p0, v6, v0

    .line 41
    .line 42
    invoke-static {v6}, Lj$/util/Objects;->hash([Ljava/lang/Object;)I

    .line 43
    .line 44
    .line 45
    move-result p0

    .line 46
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    iget v1, p0, Llhx;->c:I

    .line 7
    .line 8
    const-string v2, "statusCode"

    .line 9
    .line 10
    invoke-static {v1}, Llhx;->b(I)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    invoke-static {v2, v1, v0}, Llqe;->ay(Ljava/lang/String;Ljava/lang/Object;Ljava/util/List;)V

    .line 15
    .line 16
    .line 17
    const-string v1, "resolution"

    .line 18
    .line 19
    iget-object v2, p0, Llhx;->g:Landroid/app/PendingIntent;

    .line 20
    .line 21
    invoke-static {v1, v2, v0}, Llqe;->ay(Ljava/lang/String;Ljava/lang/Object;Ljava/util/List;)V

    .line 22
    .line 23
    .line 24
    const-string v1, "message"

    .line 25
    .line 26
    iget-object v2, p0, Llhx;->d:Ljava/lang/String;

    .line 27
    .line 28
    invoke-static {v1, v2, v0}, Llqe;->ay(Ljava/lang/String;Ljava/lang/Object;Ljava/util/List;)V

    .line 29
    .line 30
    .line 31
    const-string v1, "clientMethodKey"

    .line 32
    .line 33
    iget-object v2, p0, Llhx;->e:Ljava/lang/Integer;

    .line 34
    .line 35
    invoke-static {v1, v2, v0}, Llqe;->ay(Ljava/lang/String;Ljava/lang/Object;Ljava/util/List;)V

    .line 36
    .line 37
    .line 38
    const-string v1, "errorResolutionInfo"

    .line 39
    .line 40
    iget-object v2, p0, Llhx;->f:Landroid/os/Bundle;

    .line 41
    .line 42
    invoke-static {v1, v2, v0}, Llqe;->ay(Ljava/lang/String;Ljava/lang/Object;Ljava/util/List;)V

    .line 43
    .line 44
    .line 45
    invoke-static {v0, p0}, Llqe;->ax(Ljava/util/List;Ljava/lang/Object;)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    return-object p0
.end method

.method public final writeToParcel(Landroid/os/Parcel;I)V
    .locals 3

    .line 1
    const/16 v0, 0x4f45

    .line 2
    .line 3
    invoke-static {p1, v0}, Llqe;->n(Landroid/os/Parcel;I)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x1

    .line 8
    iget v2, p0, Llhx;->b:I

    .line 9
    .line 10
    invoke-static {p1, v1, v2}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 11
    .line 12
    .line 13
    const/4 v1, 0x2

    .line 14
    iget v2, p0, Llhx;->c:I

    .line 15
    .line 16
    invoke-static {p1, v1, v2}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 17
    .line 18
    .line 19
    const/4 v1, 0x3

    .line 20
    invoke-virtual {p0}, Llhx;->a()Landroid/app/PendingIntent;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    invoke-static {p1, v1, v2, p2}, Llqe;->F(Landroid/os/Parcel;ILandroid/os/Parcelable;I)V

    .line 25
    .line 26
    .line 27
    const/4 p2, 0x4

    .line 28
    iget-object v1, p0, Llhx;->d:Ljava/lang/String;

    .line 29
    .line 30
    invoke-static {p1, p2, v1}, Llqe;->G(Landroid/os/Parcel;ILjava/lang/String;)V

    .line 31
    .line 32
    .line 33
    const/4 p2, 0x5

    .line 34
    iget-object v1, p0, Llhx;->e:Ljava/lang/Integer;

    .line 35
    .line 36
    invoke-static {p1, p2, v1}, Llqe;->C(Landroid/os/Parcel;ILjava/lang/Integer;)V

    .line 37
    .line 38
    .line 39
    const/4 p2, 0x6

    .line 40
    iget-object p0, p0, Llhx;->f:Landroid/os/Bundle;

    .line 41
    .line 42
    invoke-static {p1, p2, p0}, Llqe;->w(Landroid/os/Parcel;ILandroid/os/Bundle;)V

    .line 43
    .line 44
    .line 45
    invoke-static {p1, v0}, Llqe;->o(Landroid/os/Parcel;I)V

    .line 46
    .line 47
    .line 48
    return-void
.end method
