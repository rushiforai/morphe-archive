.class public final Llcj;
.super Leml;
.source "PG"

# interfaces
.implements Llck;


# instance fields
.field final synthetic a:Lcom/google/android/enterprise/connectedapps/CrossProfileConnector_Service;

.field private final b:Lkpp;


# direct methods
.method public constructor <init>(Lcom/google/android/enterprise/connectedapps/CrossProfileConnector_Service;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Llcj;->a:Lcom/google/android/enterprise/connectedapps/CrossProfileConnector_Service;

    .line 5
    .line 6
    const-string p1, "com.google.android.enterprise.connectedapps.ICrossProfileService"

    .line 7
    .line 8
    invoke-direct {p0, p1}, Leml;-><init>(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    new-instance p1, Lkpp;

    .line 12
    .line 13
    invoke-direct {p1}, Lkpp;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object p1, p0, Llcj;->b:Lkpp;

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method protected final B(ILandroid/os/Parcel;Landroid/os/Parcel;)Z
    .locals 10

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, v0, :cond_7

    .line 3
    .line 4
    const/4 v1, 0x2

    .line 5
    if-eq p1, v1, :cond_6

    .line 6
    .line 7
    const/4 v1, 0x3

    .line 8
    if-eq p1, v1, :cond_3

    .line 9
    .line 10
    const/4 v1, 0x4

    .line 11
    if-eq p1, v1, :cond_2

    .line 12
    .line 13
    const/4 v1, 0x5

    .line 14
    const/4 v2, 0x0

    .line 15
    if-eq p1, v1, :cond_0

    .line 16
    .line 17
    move v0, v2

    .line 18
    return v0

    .line 19
    :cond_0
    invoke-virtual {p2}, Landroid/os/Parcel;->readLong()J

    .line 20
    .line 21
    .line 22
    move-result-wide v3

    .line 23
    invoke-virtual {p2}, Landroid/os/Parcel;->readInt()I

    .line 24
    .line 25
    .line 26
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {p0, v3, v4}, Llcj;->h(J)Landroid/os/Bundle;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    invoke-virtual {p3}, Landroid/os/Parcel;->writeNoException()V

    .line 34
    .line 35
    .line 36
    if-nez p0, :cond_1

    .line 37
    .line 38
    invoke-virtual {p3, v2}, Landroid/os/Parcel;->writeInt(I)V

    .line 39
    .line 40
    .line 41
    return v0

    .line 42
    :cond_1
    invoke-virtual {p3, v0}, Landroid/os/Parcel;->writeInt(I)V

    .line 43
    .line 44
    .line 45
    invoke-interface {p0, p3, v0}, Landroid/os/Parcelable;->writeToParcel(Landroid/os/Parcel;I)V

    .line 46
    .line 47
    .line 48
    return v0

    .line 49
    :cond_2
    invoke-virtual {p2}, Landroid/os/Parcel;->readLong()J

    .line 50
    .line 51
    .line 52
    move-result-wide v1

    .line 53
    invoke-virtual {p2}, Landroid/os/Parcel;->readInt()I

    .line 54
    .line 55
    .line 56
    move-result p1

    .line 57
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {p0, v1, v2, p1}, Llcj;->g(JI)[B

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    invoke-virtual {p3}, Landroid/os/Parcel;->writeNoException()V

    .line 65
    .line 66
    .line 67
    invoke-virtual {p3, p0}, Landroid/os/Parcel;->writeByteArray([B)V

    .line 68
    .line 69
    .line 70
    goto :goto_2

    .line 71
    :cond_3
    invoke-virtual {p2}, Landroid/os/Parcel;->readLong()J

    .line 72
    .line 73
    .line 74
    move-result-wide v2

    .line 75
    invoke-virtual {p2}, Landroid/os/Parcel;->readInt()I

    .line 76
    .line 77
    .line 78
    move-result v4

    .line 79
    invoke-virtual {p2}, Landroid/os/Parcel;->readLong()J

    .line 80
    .line 81
    .line 82
    move-result-wide v5

    .line 83
    invoke-virtual {p2}, Landroid/os/Parcel;->readInt()I

    .line 84
    .line 85
    .line 86
    move-result v7

    .line 87
    invoke-virtual {p2}, Landroid/os/Parcel;->createByteArray()[B

    .line 88
    .line 89
    .line 90
    move-result-object v8

    .line 91
    invoke-virtual {p2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 92
    .line 93
    .line 94
    move-result-object p1

    .line 95
    if-nez p1, :cond_4

    .line 96
    .line 97
    const/4 p1, 0x0

    .line 98
    goto :goto_0

    .line 99
    :cond_4
    const-string v1, "com.google.android.enterprise.connectedapps.ICrossProfileCallback"

    .line 100
    .line 101
    invoke-interface {p1, v1}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 102
    .line 103
    .line 104
    move-result-object v1

    .line 105
    instance-of v9, v1, Llch;

    .line 106
    .line 107
    if-eqz v9, :cond_5

    .line 108
    .line 109
    move-object p1, v1

    .line 110
    check-cast p1, Llch;

    .line 111
    .line 112
    :goto_0
    move-object v9, p1

    .line 113
    goto :goto_1

    .line 114
    :cond_5
    new-instance v1, Llcf;

    .line 115
    .line 116
    invoke-direct {v1, p1}, Llcf;-><init>(Landroid/os/IBinder;)V

    .line 117
    .line 118
    .line 119
    move-object v9, v1

    .line 120
    :goto_1
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 121
    .line 122
    .line 123
    move-object v1, p0

    .line 124
    invoke-virtual/range {v1 .. v9}, Llcj;->f(JIJI[BLlch;)[B

    .line 125
    .line 126
    .line 127
    move-result-object p0

    .line 128
    invoke-virtual {p3}, Landroid/os/Parcel;->writeNoException()V

    .line 129
    .line 130
    .line 131
    invoke-virtual {p3, p0}, Landroid/os/Parcel;->writeByteArray([B)V

    .line 132
    .line 133
    .line 134
    goto :goto_2

    .line 135
    :cond_6
    move-object v1, p0

    .line 136
    invoke-virtual {p2}, Landroid/os/Parcel;->readLong()J

    .line 137
    .line 138
    .line 139
    move-result-wide p0

    .line 140
    invoke-virtual {p2}, Landroid/os/Parcel;->readInt()I

    .line 141
    .line 142
    .line 143
    sget-object v2, Landroid/os/Bundle;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 144
    .line 145
    invoke-static {p2, v2}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 146
    .line 147
    .line 148
    move-result-object v2

    .line 149
    check-cast v2, Landroid/os/Bundle;

    .line 150
    .line 151
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 152
    .line 153
    .line 154
    invoke-virtual {v1, p0, p1, v2}, Llcj;->i(JLandroid/os/Bundle;)V

    .line 155
    .line 156
    .line 157
    invoke-virtual {p3}, Landroid/os/Parcel;->writeNoException()V

    .line 158
    .line 159
    .line 160
    goto :goto_2

    .line 161
    :cond_7
    move-object v1, p0

    .line 162
    invoke-virtual {p2}, Landroid/os/Parcel;->readLong()J

    .line 163
    .line 164
    .line 165
    move-result-wide v2

    .line 166
    invoke-virtual {p2}, Landroid/os/Parcel;->readInt()I

    .line 167
    .line 168
    .line 169
    move-result v4

    .line 170
    invoke-virtual {p2}, Landroid/os/Parcel;->readInt()I

    .line 171
    .line 172
    .line 173
    move-result v5

    .line 174
    invoke-virtual {p2}, Landroid/os/Parcel;->createByteArray()[B

    .line 175
    .line 176
    .line 177
    move-result-object v6

    .line 178
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 179
    .line 180
    .line 181
    invoke-virtual/range {v1 .. v6}, Llcj;->e(JII[B)V

    .line 182
    .line 183
    .line 184
    invoke-virtual {p3}, Landroid/os/Parcel;->writeNoException()V

    .line 185
    .line 186
    .line 187
    :goto_2
    return v0
.end method

.method public final e(JII[B)V
    .locals 1

    .line 1
    iget-object v0, p0, Llcj;->a:Lcom/google/android/enterprise/connectedapps/CrossProfileConnector_Service;

    .line 2
    .line 3
    invoke-virtual {v0}, Lcom/google/android/enterprise/connectedapps/CrossProfileConnector_Service;->getApplicationContext()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Llcj;->b:Lkpp;

    .line 7
    .line 8
    iget-object p0, p0, Lkpp;->a:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast p0, Lcom/google/android/enterprise/connectedapps/internal/BundleCallReceiver;

    .line 11
    .line 12
    invoke-virtual/range {p0 .. p5}, Lcom/google/android/enterprise/connectedapps/internal/BundleCallReceiver;->a(JII[B)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final f(JIJI[BLlch;)[B
    .locals 11

    .line 1
    iget-object v0, p0, Llcj;->a:Lcom/google/android/enterprise/connectedapps/CrossProfileConnector_Service;

    .line 2
    .line 3
    iget-object v1, p0, Llcj;->b:Lkpp;

    .line 4
    .line 5
    invoke-virtual {v0}, Lcom/google/android/enterprise/connectedapps/CrossProfileConnector_Service;->getApplicationContext()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    move-wide v3, p1

    .line 10
    move v5, p3

    .line 11
    move-wide v6, p4

    .line 12
    move/from16 v8, p6

    .line 13
    .line 14
    move-object/from16 v9, p7

    .line 15
    .line 16
    move-object/from16 v10, p8

    .line 17
    .line 18
    invoke-virtual/range {v1 .. v10}, Lkpp;->d(Landroid/content/Context;JIJI[BLlch;)[B

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    return-object p0
.end method

.method public final g(JI)[B
    .locals 4

    .line 1
    iget-object v0, p0, Llcj;->a:Lcom/google/android/enterprise/connectedapps/CrossProfileConnector_Service;

    .line 2
    .line 3
    invoke-virtual {v0}, Lcom/google/android/enterprise/connectedapps/CrossProfileConnector_Service;->getApplicationContext()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Llcj;->b:Lkpp;

    .line 7
    .line 8
    iget-object p0, p0, Lkpp;->a:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast p0, Lcom/google/android/enterprise/connectedapps/internal/BundleCallReceiver;

    .line 11
    .line 12
    iget-object p0, p0, Lcom/google/android/enterprise/connectedapps/internal/BundleCallReceiver;->a:Ljava/util/Map;

    .line 13
    .line 14
    invoke-static {p1, p2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object p2

    .line 22
    check-cast p2, [B

    .line 23
    .line 24
    array-length v0, p2

    .line 25
    add-int/lit8 v1, p3, 0x1

    .line 26
    .line 27
    const v2, 0x3d090

    .line 28
    .line 29
    .line 30
    mul-int/2addr v1, v2

    .line 31
    invoke-static {v0, v1}, Ljava/lang/Math;->min(II)I

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    mul-int/2addr v2, p3

    .line 36
    invoke-static {p2, v2, v1}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 37
    .line 38
    .line 39
    move-result-object p2

    .line 40
    int-to-double v0, v0

    .line 41
    const-wide v2, 0x410e848000000000L    # 250000.0

    .line 42
    .line 43
    .line 44
    .line 45
    .line 46
    div-double/2addr v0, v2

    .line 47
    invoke-static {v0, v1}, Ljava/lang/Math;->ceil(D)D

    .line 48
    .line 49
    .line 50
    move-result-wide v0

    .line 51
    double-to-int v0, v0

    .line 52
    add-int/lit8 v0, v0, -0x1

    .line 53
    .line 54
    if-ne p3, v0, :cond_0

    .line 55
    .line 56
    invoke-interface {p0, p1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    :cond_0
    return-object p2
.end method

.method public final h(J)Landroid/os/Bundle;
    .locals 1

    .line 1
    iget-object v0, p0, Llcj;->a:Lcom/google/android/enterprise/connectedapps/CrossProfileConnector_Service;

    .line 2
    .line 3
    invoke-virtual {v0}, Lcom/google/android/enterprise/connectedapps/CrossProfileConnector_Service;->getApplicationContext()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Llcj;->b:Lkpp;

    .line 7
    .line 8
    iget-object p0, p0, Lkpp;->a:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast p0, Lcom/google/android/enterprise/connectedapps/internal/BundleCallReceiver;

    .line 11
    .line 12
    iget-object p0, p0, Lcom/google/android/enterprise/connectedapps/internal/BundleCallReceiver;->b:Ljava/util/Map;

    .line 13
    .line 14
    invoke-static {p1, p2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    invoke-interface {p0, p1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    check-cast p0, Landroid/os/Bundle;

    .line 23
    .line 24
    return-object p0
.end method

.method public final i(JLandroid/os/Bundle;)V
    .locals 1

    .line 1
    iget-object v0, p0, Llcj;->a:Lcom/google/android/enterprise/connectedapps/CrossProfileConnector_Service;

    .line 2
    .line 3
    invoke-virtual {v0}, Lcom/google/android/enterprise/connectedapps/CrossProfileConnector_Service;->getApplicationContext()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Llcj;->b:Lkpp;

    .line 7
    .line 8
    iget-object p0, p0, Lkpp;->a:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast p0, Lcom/google/android/enterprise/connectedapps/internal/BundleCallReceiver;

    .line 11
    .line 12
    invoke-virtual {p0, p1, p2, p3}, Lcom/google/android/enterprise/connectedapps/internal/BundleCallReceiver;->c(JLandroid/os/Bundle;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method
