.class public synthetic Lppj;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static a:Landroid/content/Context;

.field private static b:Ljava/lang/Boolean;


# direct methods
.method public synthetic constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public constructor <init>([C[B[B)V
    .locals 0

    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static A()Ljava/lang/String;
    .locals 5
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation

    .line 1
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    new-instance v2, Ljava/security/SecureRandom;

    .line 6
    .line 7
    invoke-direct {v2}, Ljava/security/SecureRandom;-><init>()V

    .line 8
    .line 9
    .line 10
    invoke-virtual {v2}, Ljava/security/SecureRandom;->nextLong()J

    .line 11
    .line 12
    .line 13
    move-result-wide v2

    .line 14
    invoke-static {v2, v3}, Ljava/lang/Math;->abs(J)J

    .line 15
    .line 16
    .line 17
    move-result-wide v2

    .line 18
    new-instance v4, Ljava/lang/StringBuilder;

    .line 19
    .line 20
    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v4, v0, v1}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 24
    .line 25
    .line 26
    const/16 v0, 0x2d

    .line 27
    .line 28
    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 29
    .line 30
    .line 31
    invoke-virtual {v4, v2, v3}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 32
    .line 33
    .line 34
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    return-object v0
.end method

.method public static B(Landroid/os/Bundle;)V
    .locals 3

    .line 1
    sget-object v0, Llsy;->c:Lmkh;

    .line 2
    .line 3
    invoke-virtual {v0}, Lmkh;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    invoke-static {}, Landroid/os/Parcel;->obtain()Landroid/os/Parcel;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    invoke-virtual {v0, p0}, Landroid/os/Parcel;->writeBundle(Landroid/os/Bundle;)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {v0}, Landroid/os/Parcel;->dataSize()I

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    invoke-virtual {v0}, Landroid/os/Parcel;->recycle()V

    .line 29
    .line 30
    .line 31
    sget-object v0, Llsy;->b:Lmkh;

    .line 32
    .line 33
    invoke-virtual {v0}, Lmkh;->a()Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    check-cast v1, Ljava/lang/Integer;

    .line 38
    .line 39
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 40
    .line 41
    .line 42
    move-result v1

    .line 43
    if-le p0, v1, :cond_0

    .line 44
    .line 45
    invoke-virtual {v0}, Lmkh;->a()Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    new-instance v1, Ljava/lang/StringBuilder;

    .line 54
    .line 55
    const-string v2, "Max allowed bundle size of "

    .line 56
    .line 57
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 61
    .line 62
    .line 63
    const-string v0, " exceeded, you are passing in a bundle of "

    .line 64
    .line 65
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 66
    .line 67
    .line 68
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 69
    .line 70
    .line 71
    const-string p0, " size."

    .line 72
    .line 73
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 74
    .line 75
    .line 76
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 81
    .line 82
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 83
    .line 84
    .line 85
    throw v0

    .line 86
    :cond_0
    return-void
.end method

.method public static C(Llsm;)V
    .locals 3

    .line 1
    sget-object v0, Llsy;->c:Lmkh;

    .line 2
    .line 3
    invoke-virtual {v0}, Lmkh;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-static {}, Landroid/os/Parcel;->obtain()Landroid/os/Parcel;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    const/4 v1, 0x0

    .line 20
    invoke-static {p0, v0, v1}, Llsn;->a(Llsm;Landroid/os/Parcel;I)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v0}, Landroid/os/Parcel;->dataSize()I

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    invoke-virtual {v0}, Landroid/os/Parcel;->recycle()V

    .line 28
    .line 29
    .line 30
    sget-object v0, Llsy;->b:Lmkh;

    .line 31
    .line 32
    invoke-virtual {v0}, Lmkh;->a()Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    check-cast v1, Ljava/lang/Integer;

    .line 37
    .line 38
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 39
    .line 40
    .line 41
    move-result v1

    .line 42
    if-le p0, v1, :cond_0

    .line 43
    .line 44
    invoke-virtual {v0}, Lmkh;->a()Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    new-instance v1, Ljava/lang/StringBuilder;

    .line 53
    .line 54
    const-string v2, "Max allowed feedback options size of "

    .line 55
    .line 56
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 60
    .line 61
    .line 62
    const-string v0, " exceeded, you are passing in feedback options of "

    .line 63
    .line 64
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 65
    .line 66
    .line 67
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 68
    .line 69
    .line 70
    const-string p0, " size."

    .line 71
    .line 72
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 73
    .line 74
    .line 75
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 80
    .line 81
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    throw v0

    .line 85
    :cond_0
    return-void
.end method

.method public static D(Ljava/lang/Runnable;)V
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/Thread;

    .line 2
    .line 3
    const-string v1, "Feedback"

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Ljava/lang/Thread;-><init>(Ljava/lang/Runnable;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    const/4 p0, 0x4

    .line 9
    invoke-virtual {v0, p0}, Ljava/lang/Thread;->setPriority(I)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v0}, Ljava/lang/Thread;->start()V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public static E(Landroid/content/Context;[BLwpl;)Lwpm;
    .locals 4

    .line 1
    sget-object v0, Lwpm;->a:Lwpm;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {p1}, Laawg;->s([B)Laawg;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    invoke-virtual {v0}, Laawz;->O()V

    .line 12
    .line 13
    .line 14
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 15
    .line 16
    check-cast v1, Lwpm;

    .line 17
    .line 18
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    iget v2, v1, Lwpm;->b:I

    .line 22
    .line 23
    or-int/lit8 v2, v2, 0x2

    .line 24
    .line 25
    iput v2, v1, Lwpm;->b:I

    .line 26
    .line 27
    iput-object p1, v1, Lwpm;->d:Laawg;

    .line 28
    .line 29
    invoke-virtual {v0}, Laawz;->O()V

    .line 30
    .line 31
    .line 32
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 33
    .line 34
    check-cast p1, Lwpm;

    .line 35
    .line 36
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    iput-object p2, p1, Lwpm;->e:Lwpl;

    .line 40
    .line 41
    iget p2, p1, Lwpm;->b:I

    .line 42
    .line 43
    or-int/lit8 p2, p2, 0x4

    .line 44
    .line 45
    iput p2, p1, Lwpm;->b:I

    .line 46
    .line 47
    :try_start_0
    const-string p1, "dg_shared_preferences"

    .line 48
    .line 49
    const/4 p2, 0x0

    .line 50
    invoke-virtual {p0, p1, p2}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    .line 51
    .line 52
    .line 53
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_0

    .line 54
    const-string p1, ""

    .line 55
    .line 56
    const-string p2, "client_uuid"

    .line 57
    .line 58
    invoke-interface {p0, p2, p1}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object p1

    .line 62
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 63
    .line 64
    .line 65
    move-result v1

    .line 66
    if-eqz v1, :cond_0

    .line 67
    .line 68
    invoke-static {}, Ljava/util/UUID;->randomUUID()Ljava/util/UUID;

    .line 69
    .line 70
    .line 71
    move-result-object p1

    .line 72
    invoke-interface {p0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    invoke-virtual {p1}, Ljava/util/UUID;->toString()Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object v1

    .line 80
    invoke-interface {p0, p2, v1}, Landroid/content/SharedPreferences$Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    invoke-interface {p0}, Landroid/content/SharedPreferences$Editor;->apply()V

    .line 85
    .line 86
    .line 87
    invoke-static {p1}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    goto :goto_0

    .line 92
    :cond_0
    invoke-static {p1}, Ljava/util/UUID;->fromString(Ljava/lang/String;)Ljava/util/UUID;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    invoke-static {p0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    goto :goto_0

    .line 101
    :catch_0
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    :goto_0
    invoke-virtual {p0}, Lj$/util/Optional;->isPresent()Z

    .line 106
    .line 107
    .line 108
    move-result p1

    .line 109
    const/16 p2, 0x10

    .line 110
    .line 111
    const/4 v1, 0x1

    .line 112
    if-ne v1, p1, :cond_1

    .line 113
    .line 114
    invoke-virtual {p0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object p0

    .line 118
    new-array p1, p2, [B

    .line 119
    .line 120
    invoke-static {p1}, Ljava/nio/ByteBuffer;->wrap([B)Ljava/nio/ByteBuffer;

    .line 121
    .line 122
    .line 123
    move-result-object p1

    .line 124
    sget-object v2, Ljava/nio/ByteOrder;->BIG_ENDIAN:Ljava/nio/ByteOrder;

    .line 125
    .line 126
    invoke-virtual {p1, v2}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;

    .line 127
    .line 128
    .line 129
    move-result-object p1

    .line 130
    check-cast p0, Ljava/util/UUID;

    .line 131
    .line 132
    invoke-virtual {p0}, Ljava/util/UUID;->getMostSignificantBits()J

    .line 133
    .line 134
    .line 135
    move-result-wide v2

    .line 136
    invoke-virtual {p1, v2, v3}, Ljava/nio/ByteBuffer;->putLong(J)Ljava/nio/ByteBuffer;

    .line 137
    .line 138
    .line 139
    move-result-object p1

    .line 140
    invoke-virtual {p0}, Ljava/util/UUID;->getLeastSignificantBits()J

    .line 141
    .line 142
    .line 143
    move-result-wide v2

    .line 144
    invoke-virtual {p1, v2, v3}, Ljava/nio/ByteBuffer;->putLong(J)Ljava/nio/ByteBuffer;

    .line 145
    .line 146
    .line 147
    move-result-object p0

    .line 148
    invoke-virtual {p0}, Ljava/nio/ByteBuffer;->array()[B

    .line 149
    .line 150
    .line 151
    move-result-object p0

    .line 152
    invoke-static {p0}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 153
    .line 154
    .line 155
    move-result-object p0

    .line 156
    :cond_1
    new-instance p1, Liqz;

    .line 157
    .line 158
    const/4 v2, 0x6

    .line 159
    invoke-direct {p1, v0, v2}, Liqz;-><init>(Ljava/lang/Object;I)V

    .line 160
    .line 161
    .line 162
    invoke-virtual {p0}, Lj$/util/Optional;->isPresent()Z

    .line 163
    .line 164
    .line 165
    move-result v2

    .line 166
    if-ne v1, v2, :cond_2

    .line 167
    .line 168
    invoke-virtual {p0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 169
    .line 170
    .line 171
    move-result-object p0

    .line 172
    iget-object p1, p1, Liqz;->a:Ljava/lang/Object;

    .line 173
    .line 174
    check-cast p0, [B

    .line 175
    .line 176
    invoke-static {p0}, Laawg;->s([B)Laawg;

    .line 177
    .line 178
    .line 179
    move-result-object p0

    .line 180
    check-cast p1, Laawz;

    .line 181
    .line 182
    invoke-virtual {p1}, Laawz;->O()V

    .line 183
    .line 184
    .line 185
    iget-object p1, p1, Laawz;->b:Laaxe;

    .line 186
    .line 187
    check-cast p1, Lwpm;

    .line 188
    .line 189
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 190
    .line 191
    .line 192
    iget v1, p1, Lwpm;->b:I

    .line 193
    .line 194
    or-int/2addr v1, p2

    .line 195
    iput v1, p1, Lwpm;->b:I

    .line 196
    .line 197
    iput-object p0, p1, Lwpm;->f:Laawg;

    .line 198
    .line 199
    :cond_2
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 200
    .line 201
    .line 202
    move-result-object p0

    .line 203
    check-cast p0, Lwpm;

    .line 204
    .line 205
    return-object p0
.end method

.method public static F(Lwpm;)[B
    .locals 6

    .line 1
    :try_start_0
    new-instance v0, Ljava/io/ByteArrayOutputStream;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/io/ByteArrayOutputStream;-><init>()V

    .line 4
    .line 5
    .line 6
    const/16 v1, 0x8

    .line 7
    .line 8
    new-array v2, v1, [B

    .line 9
    .line 10
    new-instance v3, Ljava/util/Random;

    .line 11
    .line 12
    invoke-direct {v3}, Ljava/util/Random;-><init>()V

    .line 13
    .line 14
    .line 15
    invoke-virtual {v3, v2}, Ljava/util/Random;->nextBytes([B)V

    .line 16
    .line 17
    .line 18
    const/16 v3, 0xa

    .line 19
    .line 20
    const/4 v4, 0x0

    .line 21
    aput-byte v3, v2, v4

    .line 22
    .line 23
    const/4 v3, 0x6

    .line 24
    const/4 v5, 0x1

    .line 25
    aput-byte v3, v2, v5

    .line 26
    .line 27
    const/4 v3, 0x3

    .line 28
    :goto_0
    if-ge v4, v1, :cond_0

    .line 29
    .line 30
    aget-byte v5, v2, v4

    .line 31
    .line 32
    xor-int/2addr v3, v5

    .line 33
    add-int/lit8 v4, v4, 0x1

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_0
    const/4 v1, 0x2

    .line 37
    aget-byte v4, v2, v1

    .line 38
    .line 39
    int-to-byte v3, v3

    .line 40
    xor-int/2addr v4, v3

    .line 41
    int-to-byte v3, v4

    .line 42
    aput-byte v3, v2, v1

    .line 43
    .line 44
    invoke-virtual {v0, v2}, Ljava/io/ByteArrayOutputStream;->write([B)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {p0}, Laaxe;->q()Laawz;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    invoke-virtual {p0}, Laawz;->O()V

    .line 52
    .line 53
    .line 54
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 55
    .line 56
    check-cast v1, Lwpm;

    .line 57
    .line 58
    iget v2, v1, Lwpm;->b:I

    .line 59
    .line 60
    and-int/lit8 v2, v2, -0x2

    .line 61
    .line 62
    iput v2, v1, Lwpm;->b:I

    .line 63
    .line 64
    sget-object v2, Lwpm;->a:Lwpm;

    .line 65
    .line 66
    iget-object v2, v2, Lwpm;->c:Laawg;

    .line 67
    .line 68
    iput-object v2, v1, Lwpm;->c:Laawg;

    .line 69
    .line 70
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    check-cast p0, Lwpm;

    .line 75
    .line 76
    invoke-virtual {p0, v0}, Laavp;->i(Ljava/io/OutputStream;)V

    .line 77
    .line 78
    .line 79
    invoke-virtual {v0}, Ljava/io/ByteArrayOutputStream;->toByteArray()[B

    .line 80
    .line 81
    .line 82
    move-result-object p0
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 83
    return-object p0

    .line 84
    :catch_0
    move-exception p0

    .line 85
    new-instance v0, Ljava/lang/RuntimeException;

    .line 86
    .line 87
    invoke-direct {v0, p0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/Throwable;)V

    .line 88
    .line 89
    .line 90
    throw v0
.end method

.method public static declared-synchronized G(Landroid/content/Context;)Z
    .locals 3

    .line 1
    const-class v0, Lppj;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    sget-object v1, Lppj;->a:Landroid/content/Context;

    .line 9
    .line 10
    if-eqz v1, :cond_0

    .line 11
    .line 12
    sget-object v2, Lppj;->b:Ljava/lang/Boolean;

    .line 13
    .line 14
    if-eqz v2, :cond_0

    .line 15
    .line 16
    if-ne v1, p0, :cond_0

    .line 17
    .line 18
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 19
    .line 20
    .line 21
    move-result p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 22
    monitor-exit v0

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    const/4 v1, 0x0

    .line 25
    :try_start_1
    sput-object v1, Lppj;->b:Ljava/lang/Boolean;

    .line 26
    .line 27
    invoke-virtual {p0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    invoke-static {v1}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/pm/PackageManager;)Z

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    sput-object v1, Lppj;->b:Ljava/lang/Boolean;

    .line 40
    .line 41
    sput-object p0, Lppj;->a:Landroid/content/Context;

    .line 42
    .line 43
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 44
    .line 45
    .line 46
    move-result p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 47
    monitor-exit v0

    .line 48
    :goto_0
    return p0

    .line 49
    :goto_1
    :try_start_2
    monitor-exit v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 50
    throw p0

    .line 51
    :catchall_0
    move-exception p0

    .line 52
    goto :goto_1
.end method

.method private static H(DDD)D
    .locals 16

    .line 1
    const/4 v0, 0x0

    .line 2
    const-wide/high16 v1, -0x4010000000000000L    # -1.0

    .line 3
    .line 4
    const-wide v3, 0x408f400000000000L    # 1000.0

    .line 5
    .line 6
    .line 7
    .line 8
    .line 9
    move-wide v5, v1

    .line 10
    move-wide v7, v3

    .line 11
    move-wide v3, v5

    .line 12
    :goto_0
    const/16 v9, 0x64

    .line 13
    .line 14
    if-gt v0, v9, :cond_2

    .line 15
    .line 16
    int-to-double v13, v0

    .line 17
    move-wide/from16 v9, p0

    .line 18
    .line 19
    move-wide/from16 v11, p2

    .line 20
    .line 21
    invoke-static/range {v9 .. v14}, Labpj;->a(DDD)Labpj;

    .line 22
    .line 23
    .line 24
    move-result-object v15

    .line 25
    iget-wide v9, v15, Labpj;->b:D

    .line 26
    .line 27
    cmpl-double v11, v9, v3

    .line 28
    .line 29
    if-lez v11, :cond_0

    .line 30
    .line 31
    move-wide v3, v9

    .line 32
    move-wide v5, v13

    .line 33
    :cond_0
    const-wide/high16 v11, -0x4020000000000000L    # -0.5

    .line 34
    .line 35
    add-double v11, p2, v11

    .line 36
    .line 37
    cmpl-double v9, v9, v11

    .line 38
    .line 39
    if-ltz v9, :cond_1

    .line 40
    .line 41
    sub-double v9, v13, p4

    .line 42
    .line 43
    invoke-static {v9, v10}, Ljava/lang/Math;->abs(D)D

    .line 44
    .line 45
    .line 46
    move-result-wide v9

    .line 47
    cmpg-double v11, v9, v7

    .line 48
    .line 49
    if-gez v11, :cond_1

    .line 50
    .line 51
    move-wide v7, v9

    .line 52
    move-wide v1, v13

    .line 53
    :cond_1
    add-int/lit8 v0, v0, 0x1

    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_2
    const-wide/16 v3, 0x0

    .line 57
    .line 58
    cmpg-double v0, v1, v3

    .line 59
    .line 60
    if-gez v0, :cond_3

    .line 61
    .line 62
    move-wide v1, v5

    .line 63
    :cond_3
    return-wide v1
.end method

.method public static c(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;
    .locals 2

    .line 1
    new-instance v0, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;-><init>(Landroid/content/Context;)V

    .line 4
    .line 5
    .line 6
    new-instance p0, Landroid/view/ViewGroup$LayoutParams;

    .line 7
    .line 8
    const/4 v1, -0x2

    .line 9
    invoke-direct {p0, v1, v1}, Landroid/view/ViewGroup$LayoutParams;-><init>(II)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v0, p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 13
    .line 14
    .line 15
    const/4 p0, 0x0

    .line 16
    invoke-virtual {v0, p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->setClipChildren(Z)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {v0, p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->setClipToPadding(Z)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {v0, p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->i(Z)V

    .line 23
    .line 24
    .line 25
    return-object v0
.end method

.method public static d(Ljava/util/List;)Z
    .locals 2

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/util/List;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    new-instance v0, Lnuz;

    .line 14
    .line 15
    const/16 v1, 0xf

    .line 16
    .line 17
    invoke-direct {v0, v1}, Lnuz;-><init>(I)V

    .line 18
    .line 19
    .line 20
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    if-eqz p0, :cond_0

    .line 25
    .line 26
    const/4 p0, 0x1

    .line 27
    goto :goto_0

    .line 28
    :cond_0
    const/4 p0, 0x0

    .line 29
    :goto_0
    return p0
.end method

.method public static e(Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;J)Z
    .locals 6

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p0, :cond_1

    .line 3
    .line 4
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->q:[I

    .line 5
    .line 6
    if-eqz v1, :cond_1

    .line 7
    .line 8
    iget-wide v1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->r:J

    .line 9
    .line 10
    const-wide/16 v3, 0x0

    .line 11
    .line 12
    cmp-long p0, v1, v3

    .line 13
    .line 14
    const/4 v5, 0x1

    .line 15
    if-nez p0, :cond_0

    .line 16
    .line 17
    const-wide/16 v1, 0x1d

    .line 18
    .line 19
    and-long/2addr p1, v1

    .line 20
    cmp-long p0, p1, v3

    .line 21
    .line 22
    if-nez p0, :cond_1

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    and-long/2addr p1, v1

    .line 26
    cmp-long p0, p1, v1

    .line 27
    .line 28
    if-nez p0, :cond_1

    .line 29
    .line 30
    :goto_0
    move v0, v5

    .line 31
    :cond_1
    return v0
.end method

.method public static f(Landroid/content/Context;Lrfu;)Z
    .locals 1

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    invoke-static {}, Lrjp;->a()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-static {}, Lskh;->a()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-static {}, Lrjb;->d()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    new-instance v0, Lskr;

    .line 22
    .line 23
    invoke-direct {v0, p0}, Lskr;-><init>(Landroid/content/Context;)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {v0}, Lskr;->g()Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    if-eqz v0, :cond_0

    .line 31
    .line 32
    invoke-virtual {p1, p0, v0}, Lrfu;->setClassName(Landroid/content/Context;Ljava/lang/String;)Landroid/content/Intent;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    invoke-virtual {p0, p1}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V

    .line 37
    .line 38
    .line 39
    const/4 p0, 0x1

    .line 40
    goto :goto_0

    .line 41
    :cond_0
    const/4 p0, 0x0

    .line 42
    :goto_0
    return p0
.end method

.method public static g(Landroid/content/Context;Lphq;Lskw;)Ljava/lang/CharSequence;
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    invoke-interface {p1, p2}, Lphq;->n(Lskw;)Z

    .line 4
    .line 5
    .line 6
    move-result p1

    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    invoke-virtual {p2, p0, p2}, Lskw;->n(Landroid/content/Context;Lskw;)Ljava/lang/CharSequence;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    invoke-virtual {p2, p0}, Lskw;->m(Landroid/content/Context;)Ljava/lang/CharSequence;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    :goto_0
    return-object p0
.end method

.method public static h(Lphq;Lpho;)V
    .locals 1

    .line 1
    sget-object v0, Lpib;->a:Lpib;

    .line 2
    .line 3
    invoke-interface {p0, p1, v0}, Lphq;->l(Lpho;Lpib;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public static synthetic i(J)I
    .locals 2

    .line 1
    const/16 v0, 0x20

    .line 2
    .line 3
    ushr-long v0, p0, v0

    .line 4
    .line 5
    xor-long/2addr p0, v0

    .line 6
    long-to-int p0, p0

    .line 7
    return p0
.end method

.method public static j()Loyq;
    .locals 3

    .line 1
    invoke-static {}, Loyz;->a()Loyq;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Loyw;->b:Loyw;

    .line 6
    .line 7
    iput-object v1, v0, Loyq;->a:Loyw;

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    invoke-virtual {v0, v1}, Loyq;->x(Z)V

    .line 11
    .line 12
    .line 13
    sget-object v2, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 14
    .line 15
    invoke-virtual {v0, v2}, Loyq;->p(Lj$/time/Duration;)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {v0, v1}, Loyq;->r(Z)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {v0, v1}, Loyq;->y(Z)V

    .line 22
    .line 23
    .line 24
    const v1, 0x7f0e0070

    .line 25
    .line 26
    .line 27
    invoke-virtual {v0, v1}, Loyq;->A(I)V

    .line 28
    .line 29
    .line 30
    return-object v0
.end method

.method public static k(Landroid/view/View;IILandroid/view/View;)V
    .locals 2

    .line 1
    if-eqz p1, :cond_1

    .line 2
    .line 3
    const v0, 0x7f0b03c6

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    check-cast v0, Landroid/widget/ImageView;

    .line 11
    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    const/4 v1, 0x0

    .line 15
    invoke-virtual {v0, v1}, Landroid/widget/ImageView;->setVisibility(I)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {v0, p1}, Landroid/widget/ImageView;->setImageResource(I)V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 23
    .line 24
    const-string p1, "There is no icon view defined in the tooltip view"

    .line 25
    .line 26
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    throw p0

    .line 30
    :cond_1
    :goto_0
    const p1, 0x7f0b29cd

    .line 31
    .line 32
    .line 33
    invoke-virtual {p0, p1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    check-cast p1, Landroid/widget/TextView;

    .line 38
    .line 39
    invoke-virtual {p1, p2}, Landroid/widget/TextView;->setText(I)V

    .line 40
    .line 41
    .line 42
    if-eqz p3, :cond_2

    .line 43
    .line 44
    instance-of p1, p0, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;

    .line 45
    .line 46
    if-eqz p1, :cond_2

    .line 47
    .line 48
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;

    .line 49
    .line 50
    new-instance p1, Landroid/graphics/Rect;

    .line 51
    .line 52
    invoke-direct {p1}, Landroid/graphics/Rect;-><init>()V

    .line 53
    .line 54
    .line 55
    invoke-static {p1}, Ltsh;->A(Landroid/graphics/Rect;)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {p0, p3, p1}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->b(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 59
    .line 60
    .line 61
    :cond_2
    return-void
.end method

.method public static l(Landroid/content/Intent;)Loxj;
    .locals 3

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "SCRIBE_STROKE_LIST"

    .line 7
    .line 8
    invoke-virtual {p0, v0}, Landroid/content/Intent;->getParcelableExtra(Ljava/lang/String;)Landroid/os/Parcelable;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    check-cast v0, Lmqo;

    .line 13
    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    new-instance v1, Loxj;

    .line 17
    .line 18
    const-string v2, "SCRIBE_LABEL"

    .line 19
    .line 20
    invoke-virtual {p0, v2}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    invoke-direct {v1, p0, v0}, Loxj;-><init>(Ljava/lang/String;Lmqo;)V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    const/4 v1, 0x0

    .line 32
    :goto_0
    return-object v1
.end method

.method public static m(Landroid/content/Context;I)Loxj;
    .locals 12

    .line 1
    const-string v0, "context"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance v1, Ljava/util/zip/InflaterInputStream;

    .line 7
    .line 8
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-virtual {p0, p1}, Landroid/content/res/Resources;->openRawResource(I)Ljava/io/InputStream;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    invoke-direct {v1, p0}, Ljava/util/zip/InflaterInputStream;-><init>(Ljava/io/InputStream;)V

    .line 17
    .line 18
    .line 19
    :try_start_0
    sget-object p0, Loxl;->a:Loxl;

    .line 20
    .line 21
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    invoke-virtual {p0, v1}, Laavo;->E(Ljava/io/InputStream;)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    const-string p1, "build(...)"

    .line 33
    .line 34
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    check-cast p0, Loxl;

    .line 38
    .line 39
    new-instance p1, Loxj;

    .line 40
    .line 41
    iget-object v0, p0, Loxl;->c:Ljava/lang/String;

    .line 42
    .line 43
    const-string v2, "getLabel(...)"

    .line 44
    .line 45
    invoke-static {v0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    iget-object p0, p0, Loxl;->b:Loxn;

    .line 49
    .line 50
    if-nez p0, :cond_0

    .line 51
    .line 52
    sget-object p0, Loxn;->a:Loxn;

    .line 53
    .line 54
    :cond_0
    const-string v2, "getStrokeList(...)"

    .line 55
    .line 56
    invoke-static {p0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    new-instance v2, Lmqo;

    .line 60
    .line 61
    iget-object v3, p0, Loxn;->b:Laaxu;

    .line 62
    .line 63
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 64
    .line 65
    .line 66
    move-result v3

    .line 67
    invoke-direct {v2, v3}, Lmqo;-><init>(I)V

    .line 68
    .line 69
    .line 70
    iget-object p0, p0, Loxn;->b:Laaxu;

    .line 71
    .line 72
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 77
    .line 78
    .line 79
    move-result v3

    .line 80
    if-eqz v3, :cond_2

    .line 81
    .line 82
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object v3

    .line 86
    check-cast v3, Loxm;

    .line 87
    .line 88
    invoke-static {v3}, Lacyo;->c(Ljava/lang/Object;)V

    .line 89
    .line 90
    .line 91
    new-instance v4, Lmqn;

    .line 92
    .line 93
    iget-object v5, v3, Loxm;->b:Laaxu;

    .line 94
    .line 95
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 96
    .line 97
    .line 98
    move-result v5

    .line 99
    invoke-direct {v4, v5}, Lmqn;-><init>(I)V

    .line 100
    .line 101
    .line 102
    iget-object v3, v3, Loxm;->b:Laaxu;

    .line 103
    .line 104
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 105
    .line 106
    .line 107
    move-result-object v3

    .line 108
    :goto_1
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 109
    .line 110
    .line 111
    move-result v5

    .line 112
    if-eqz v5, :cond_1

    .line 113
    .line 114
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object v5

    .line 118
    check-cast v5, Loxk;

    .line 119
    .line 120
    invoke-static {v5}, Lacyo;->c(Ljava/lang/Object;)V

    .line 121
    .line 122
    .line 123
    new-instance v6, Lmqm;

    .line 124
    .line 125
    iget v7, v5, Loxk;->b:F

    .line 126
    .line 127
    iget v8, v5, Loxk;->c:F

    .line 128
    .line 129
    iget-wide v9, v5, Loxk;->d:J

    .line 130
    .line 131
    iget v11, v5, Loxk;->e:F

    .line 132
    .line 133
    invoke-direct/range {v6 .. v11}, Lmqm;-><init>(FFJF)V

    .line 134
    .line 135
    .line 136
    invoke-virtual {v4, v6}, Lmqn;->e(Lmqm;)V

    .line 137
    .line 138
    .line 139
    goto :goto_1

    .line 140
    :cond_1
    invoke-virtual {v2, v4}, Lmqo;->add(Ljava/lang/Object;)Z

    .line 141
    .line 142
    .line 143
    goto :goto_0

    .line 144
    :cond_2
    invoke-direct {p1, v0, v2}, Loxj;-><init>(Ljava/lang/String;Lmqo;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 145
    .line 146
    .line 147
    const/4 p0, 0x0

    .line 148
    invoke-static {v1, p0}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 149
    .line 150
    .line 151
    return-object p1

    .line 152
    :catchall_0
    move-exception v0

    .line 153
    move-object p0, v0

    .line 154
    :try_start_1
    throw p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 155
    :catchall_1
    move-exception v0

    .line 156
    move-object p1, v0

    .line 157
    invoke-static {v1, p0}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 158
    .line 159
    .line 160
    throw p1
.end method

.method public static n(Lmqm;Lmqm;)Lmqm;
    .locals 7

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    if-eqz p1, :cond_0

    .line 7
    .line 8
    new-instance v0, Lmqm;

    .line 9
    .line 10
    iget v1, p0, Lmqm;->a:F

    .line 11
    .line 12
    iget v2, p1, Lmqm;->a:F

    .line 13
    .line 14
    add-float/2addr v1, v2

    .line 15
    iget v2, p0, Lmqm;->b:F

    .line 16
    .line 17
    iget v3, p1, Lmqm;->b:F

    .line 18
    .line 19
    add-float/2addr v2, v3

    .line 20
    iget-wide v3, p0, Lmqm;->c:J

    .line 21
    .line 22
    iget-wide v5, p1, Lmqm;->c:J

    .line 23
    .line 24
    add-long/2addr v3, v5

    .line 25
    iget p0, p0, Lmqm;->d:F

    .line 26
    .line 27
    iget p1, p1, Lmqm;->d:F

    .line 28
    .line 29
    add-float v5, p0, p1

    .line 30
    .line 31
    invoke-direct/range {v0 .. v5}, Lmqm;-><init>(FFJF)V

    .line 32
    .line 33
    .line 34
    move-object p0, v0

    .line 35
    :cond_0
    return-object p0
.end method

.method public static o(Landroid/graphics/PointF;Landroid/graphics/PointF;J)Lmqn;
    .locals 11

    .line 1
    new-instance v0, Lmqn;

    .line 2
    .line 3
    const/16 v1, 0xb

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lmqn;-><init>(I)V

    .line 6
    .line 7
    .line 8
    iget v1, p1, Landroid/graphics/PointF;->x:F

    .line 9
    .line 10
    iget v2, p0, Landroid/graphics/PointF;->x:F

    .line 11
    .line 12
    sub-float/2addr v1, v2

    .line 13
    iget p1, p1, Landroid/graphics/PointF;->y:F

    .line 14
    .line 15
    iget v2, p0, Landroid/graphics/PointF;->y:F

    .line 16
    .line 17
    sub-float/2addr p1, v2

    .line 18
    const/4 v2, 0x0

    .line 19
    :goto_0
    const/high16 v3, 0x41200000    # 10.0f

    .line 20
    .line 21
    div-float v4, p1, v3

    .line 22
    .line 23
    div-float v3, v1, v3

    .line 24
    .line 25
    new-instance v5, Lmqm;

    .line 26
    .line 27
    iget v6, p0, Landroid/graphics/PointF;->x:F

    .line 28
    .line 29
    int-to-float v7, v2

    .line 30
    mul-float/2addr v3, v7

    .line 31
    add-float/2addr v6, v3

    .line 32
    iget v3, p0, Landroid/graphics/PointF;->y:F

    .line 33
    .line 34
    mul-float/2addr v7, v4

    .line 35
    add-float/2addr v7, v3

    .line 36
    int-to-long v3, v2

    .line 37
    mul-long/2addr v3, p2

    .line 38
    const-wide/16 v8, 0xa

    .line 39
    .line 40
    div-long v8, v3, v8

    .line 41
    .line 42
    const v10, 0x3f19999a    # 0.6f

    .line 43
    .line 44
    .line 45
    invoke-direct/range {v5 .. v10}, Lmqm;-><init>(FFJF)V

    .line 46
    .line 47
    .line 48
    invoke-virtual {v0, v5}, Lmqn;->e(Lmqm;)V

    .line 49
    .line 50
    .line 51
    const/16 v3, 0xa

    .line 52
    .line 53
    if-eq v2, v3, :cond_0

    .line 54
    .line 55
    add-int/lit8 v2, v2, 0x1

    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_0
    return-object v0
.end method

.method public static p(IIIIII)[I
    .locals 58

    move/from16 v0, p5

    .line 1
    new-instance v1, Labpj;

    move/from16 v2, p0

    invoke-direct {v1, v2}, Labpj;-><init>(I)V

    new-instance v2, Labpj;

    move/from16 v3, p1

    .line 2
    invoke-direct {v2, v3}, Labpj;-><init>(I)V

    new-instance v3, Labpj;

    move/from16 v4, p2

    .line 3
    invoke-direct {v3, v4}, Labpj;-><init>(I)V

    new-instance v3, Labpj;

    move/from16 v4, p3

    .line 4
    invoke-direct {v3, v4}, Labpj;-><init>(I)V

    new-instance v4, Labpj;

    move/from16 v5, p4

    .line 5
    invoke-direct {v4, v5}, Labpj;-><init>(I)V

    iget-wide v5, v2, Labpj;->b:D

    const-wide/high16 v7, 0x4010000000000000L    # 4.0

    cmpg-double v5, v5, v7

    if-ltz v5, :cond_0

    iget-wide v10, v3, Labpj;->b:D

    cmpg-double v5, v10, v7

    if-ltz v5, :cond_0

    const/4 v5, 0x0

    goto :goto_0

    :cond_0
    const/4 v5, 0x1

    :goto_0
    iget-wide v10, v4, Labpj;->c:D

    const-wide/high16 v12, 0x4049000000000000L    # 50.0

    cmpg-double v4, v10, v12

    if-gtz v4, :cond_1

    const/4 v10, 0x1

    goto :goto_1

    :cond_1
    const/4 v10, 0x0

    :goto_1
    const/4 v11, 0x4

    if-ne v0, v11, :cond_2

    const/4 v12, 0x1

    goto :goto_2

    :cond_2
    const/4 v12, 0x0

    :goto_2
    iget-wide v13, v1, Labpj;->a:D

    const-wide v15, 0x4042800000000000L    # 37.0

    cmpg-double v15, v13, v15

    const-wide/high16 v16, 0x4064000000000000L    # 160.0

    move-wide/from16 p0, v7

    const/16 p2, 0x0

    const-wide v6, 0x4058400000000000L    # 97.0

    const-wide/high16 v18, 0x3ff0000000000000L    # 1.0

    if-gtz v15, :cond_3

    const-wide/high16 v20, 0x3ff8000000000000L    # 1.5

    goto :goto_3

    :cond_3
    cmpg-double v8, v13, v6

    const-wide/high16 v20, 0x3ff4000000000000L    # 1.25

    if-lez v8, :cond_7

    cmpg-double v8, v13, v16

    if-gtz v8, :cond_4

    const-wide v20, 0x3fdeb851eb851eb8L    # 0.48

    goto :goto_3

    :cond_4
    const-wide v22, 0x4069600000000000L    # 203.0

    cmpg-double v8, v13, v22

    if-gtz v8, :cond_5

    const-wide v20, 0x3ffdc28f5c28f5c3L    # 1.86

    goto :goto_3

    :cond_5
    const-wide v22, 0x4071500000000000L    # 277.0

    cmpg-double v8, v13, v22

    if-gtz v8, :cond_6

    const-wide v20, 0x3ff23d70a3d70a3dL    # 1.14

    goto :goto_3

    :cond_6
    const-wide v22, 0x4074c00000000000L    # 332.0

    cmpg-double v8, v13, v22

    if-gtz v8, :cond_7

    move/from16 p4, v10

    move-wide/from16 v20, v18

    goto :goto_4

    :cond_7
    :goto_3
    move/from16 p4, v10

    :goto_4
    const/16 p3, 0x1

    iget-wide v9, v2, Labpj;->a:D

    iget-wide v2, v3, Labpj;->a:D

    const-wide/high16 v22, 0x4035000000000000L    # 21.0

    mul-double v22, v22, v20

    const/4 v8, 0x3

    const-wide/high16 v24, -0x4010000000000000L    # -1.0

    if-eq v0, v8, :cond_8

    move-wide/from16 v26, v18

    goto :goto_5

    :cond_8
    move-wide/from16 v26, v24

    .line 6
    :goto_5
    invoke-static {v9, v10, v2, v3}, Lzzz;->b(DD)D

    move-result-wide v28

    .line 7
    invoke-static/range {v28 .. v29}, Ljava/lang/Math;->signum(D)D

    move-result-wide v28

    mul-double v28, v28, v26

    const-wide/high16 v26, 0x3fe8000000000000L    # 0.75

    const-wide/high16 v30, 0x4024000000000000L    # 10.0

    if-eqz v12, :cond_9

    const-wide/high16 v20, 0x402e000000000000L    # 15.0

    mul-double v28, v28, v20

    mul-double v20, v28, v26

    add-double v28, v9, v28

    add-double v20, v9, v20

    goto :goto_6

    :cond_9
    mul-double v20, v20, v30

    mul-double v20, v20, v28

    mul-double v22, v22, v28

    add-double v28, v13, v22

    add-double v20, v13, v20

    :goto_6
    move v15, v12

    iget-wide v11, v1, Labpj;->c:D

    invoke-static/range {v28 .. v29}, Lzzz;->c(D)D

    move-result-wide v32

    const-wide/high16 v22, 0x4034000000000000L    # 20.0

    cmpg-double v28, v11, v22

    move-wide/from16 v38, v9

    const-wide/high16 v40, 0x4044000000000000L    # 40.0

    const-wide/high16 v42, 0x4014000000000000L    # 5.0

    const-wide/high16 v44, -0x4020000000000000L    # -0.5

    const-wide/high16 v46, 0x4020000000000000L    # 8.0

    const-wide/high16 v48, 0x4008000000000000L    # 3.0

    if-gtz v28, :cond_b

    const-wide/high16 v6, 0x402a000000000000L    # 13.0

    cmpg-double v0, v11, v6

    if-gez v0, :cond_a

    const-wide v6, 0x404b800000000000L    # 55.0

    goto :goto_7

    :cond_a
    move-wide/from16 v6, v40

    :goto_7
    add-double/2addr v6, v11

    iget-wide v8, v1, Labpj;->b:D

    move/from16 v51, v4

    move/from16 v50, v5

    mul-double v4, v8, v48

    add-double v8, v8, v22

    .line 8
    invoke-static {v4, v5, v8, v9}, Ljava/lang/Math;->max(DD)D

    move-result-wide v4

    const-wide/high16 v8, 0x4054000000000000L    # 80.0

    .line 9
    invoke-static {v4, v5, v8, v9}, Ljava/lang/Math;->min(DD)D

    move-result-wide v4

    move/from16 v10, p4

    goto/16 :goto_c

    :cond_b
    move/from16 v51, v4

    move/from16 v50, v5

    const-wide v4, 0x4055800000000000L    # 86.0

    cmpg-double v4, v11, v4

    const-wide/high16 v8, 0x403c000000000000L    # 28.0

    if-gez v4, :cond_12

    const-wide/high16 v4, 0x4045000000000000L    # 42.0

    cmpg-double v0, v11, v4

    if-gez v0, :cond_c

    const-wide/high16 v4, 0x403e000000000000L    # 30.0

    goto :goto_8

    :cond_c
    move-wide/from16 v4, v40

    :goto_8
    add-double/2addr v4, v11

    .line 10
    invoke-static {v6, v7, v4, v5}, Ljava/lang/Math;->min(DD)D

    move-result-wide v36

    iget-wide v4, v1, Labpj;->b:D

    add-double/2addr v4, v4

    .line 11
    invoke-static {v8, v9, v4, v5}, Ljava/lang/Math;->max(DD)D

    move-result-wide v4

    const-wide/high16 v6, 0x404e000000000000L    # 60.0

    .line 12
    invoke-static {v4, v5, v6, v7}, Ljava/lang/Math;->min(DD)D

    move-result-wide v34

    .line 13
    invoke-static/range {v32 .. v37}, Labpj;->a(DDD)Labpj;

    move-result-object v0

    move-wide/from16 v4, v34

    iget-wide v6, v0, Labpj;->b:D

    add-double v34, v4, v44

    cmpg-double v0, v6, v34

    if-ltz v0, :cond_e

    if-eqz v50, :cond_d

    move/from16 v50, p3

    goto :goto_9

    :cond_d
    move/from16 v50, p2

    move/from16 v10, p4

    move-wide/from16 v6, v36

    goto :goto_c

    :cond_e
    :goto_9
    const-wide/high16 v34, 0x404e000000000000L    # 60.0

    .line 14
    invoke-static/range {v32 .. v37}, Lppj;->H(DDD)D

    move-result-wide v6

    if-eqz p4, :cond_f

    const-wide/high16 v8, -0x3fd0000000000000L    # -16.0

    add-double/2addr v8, v11

    move/from16 v0, p3

    goto :goto_a

    :cond_f
    const-wide/high16 v8, 0x4018000000000000L    # 6.0

    add-double/2addr v8, v11

    move/from16 v0, p2

    :goto_a
    move v10, v0

    .line 15
    invoke-static {v6, v7, v8, v9}, Ljava/lang/Math;->max(DD)D

    move-result-wide v6

    const-wide v8, 0x4052400000000000L    # 73.0

    cmpg-double v8, v11, v8

    if-gez v8, :cond_11

    if-eqz v0, :cond_10

    add-double v30, v11, v30

    goto :goto_b

    :cond_10
    add-double v30, v11, v46

    :goto_b
    move-wide/from16 v8, v30

    .line 16
    invoke-static {v6, v7, v8, v9}, Ljava/lang/Math;->max(DD)D

    move-result-wide v6

    :cond_11
    :goto_c
    move-wide/from16 v34, v4

    move-wide/from16 v36, v6

    move-wide/from16 v30, v11

    move/from16 v5, v50

    goto/16 :goto_11

    :cond_12
    add-double v4, v11, v42

    .line 17
    invoke-static {v6, v7, v4, v5}, Ljava/lang/Math;->min(DD)D

    move-result-wide v36

    iget-wide v4, v1, Labpj;->b:D

    add-double v6, v4, v22

    move-wide/from16 v30, v11

    add-double v10, v4, v4

    .line 18
    invoke-static {v6, v7, v10, v11}, Ljava/lang/Math;->max(DD)D

    move-result-wide v6

    invoke-static {v8, v9, v6, v7}, Ljava/lang/Math;->max(DD)D

    move-result-wide v6

    const/4 v10, 0x4

    if-ne v0, v10, :cond_13

    const-wide/high16 v6, 0x4040000000000000L    # 32.0

    mul-double v4, v4, v46

    .line 19
    invoke-static {v6, v7, v4, v5}, Ljava/lang/Math;->max(DD)D

    move-result-wide v6

    const/4 v0, 0x4

    :cond_13
    const-wide/high16 v8, 0x4054000000000000L    # 80.0

    .line 20
    invoke-static {v6, v7, v8, v9}, Ljava/lang/Math;->min(DD)D

    move-result-wide v34

    .line 21
    invoke-static/range {v32 .. v37}, Labpj;->a(DDD)Labpj;

    move-result-object v4

    iget-wide v4, v4, Labpj;->b:D

    add-double v6, v34, v44

    cmpg-double v4, v4, v6

    if-ltz v4, :cond_15

    if-eqz v50, :cond_14

    move/from16 v5, p3

    goto :goto_d

    :cond_14
    move/from16 v5, p2

    move/from16 v10, p4

    goto :goto_11

    :cond_15
    move/from16 v5, v50

    .line 22
    :goto_d
    invoke-static/range {v32 .. v37}, Lppj;->H(DDD)D

    move-result-wide v6

    const/4 v10, 0x4

    if-eq v0, v10, :cond_17

    if-eqz p4, :cond_16

    const-wide/high16 v8, -0x3fd4000000000000L    # -14.0

    add-double v11, v30, v8

    move/from16 v0, p3

    goto :goto_e

    :cond_16
    const-wide/high16 v8, -0x3fec000000000000L    # -5.0

    add-double v11, v30, v8

    move/from16 v0, p2

    .line 23
    :goto_e
    invoke-static {v6, v7, v11, v12}, Ljava/lang/Math;->max(DD)D

    move-result-wide v6

    goto :goto_10

    :cond_17
    if-eqz p4, :cond_18

    const-wide/high16 v8, -0x3fd4000000000000L    # -14.0

    add-double v11, v30, v8

    move/from16 v0, p3

    goto :goto_f

    :cond_18
    const-wide/high16 v8, -0x3fc8000000000000L    # -24.0

    add-double v11, v30, v8

    move/from16 v0, p2

    .line 24
    :goto_f
    invoke-static {v6, v7, v11, v12}, Ljava/lang/Math;->max(DD)D

    move-result-wide v6

    :goto_10
    move v10, v0

    move-wide/from16 v36, v6

    .line 25
    :goto_11
    invoke-static/range {v32 .. v37}, Labpj;->a(DDD)Labpj;

    move-result-object v0

    iget-wide v6, v0, Labpj;->a:D

    const-wide v8, 0x4066800000000000L    # 180.0

    cmpl-double v4, v6, v8

    if-ltz v4, :cond_19

    const-wide v8, 0x406a800000000000L    # 212.0

    cmpg-double v4, v6, v8

    if-gtz v4, :cond_19

    iget-wide v8, v0, Labpj;->b:D

    const-wide v11, 0x4046800000000000L    # 45.0

    cmpl-double v4, v8, v11

    if-lez v4, :cond_19

    const-wide v34, 0x4046800000000000L    # 45.0

    iget-wide v8, v0, Labpj;->c:D

    move-wide/from16 v32, v6

    move-wide/from16 v36, v8

    .line 26
    invoke-static/range {v32 .. v37}, Labpj;->a(DDD)Labpj;

    move-result-object v0

    :cond_19
    invoke-static/range {v20 .. v21}, Lzzz;->c(D)D

    move-result-wide v32

    iget-wide v6, v0, Labpj;->c:D

    sub-double v8, v6, v30

    .line 27
    invoke-static {v8, v9}, Ljava/lang/Math;->abs(D)D

    move-result-wide v8

    cmpl-double v4, v8, v22

    const-wide/high16 v11, 0x4000000000000000L    # 2.0

    if-lez v4, :cond_1a

    add-double v8, v30, v30

    div-double v8, v8, v48

    div-double v20, v6, v48

    goto :goto_12

    :cond_1a
    cmpg-double v4, v8, v46

    if-gez v4, :cond_1b

    div-double v8, v30, v48

    add-double v20, v6, v6

    div-double v20, v20, v48

    goto :goto_12

    :cond_1b
    div-double v8, v30, v11

    div-double v20, v6, v11

    :goto_12
    add-double v8, v8, v20

    move-wide/from16 v36, v8

    iget-wide v8, v1, Labpj;->b:D

    move-wide/from16 p4, v11

    iget-wide v11, v0, Labpj;->b:D

    add-double/2addr v8, v11

    div-double v34, v8, p4

    .line 28
    invoke-static/range {v32 .. v37}, Labpj;->a(DDD)Labpj;

    move-result-object v1

    new-instance v4, Ljava/util/ArrayList;

    .line 29
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 30
    invoke-interface {v4, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 31
    invoke-interface {v4, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    if-eqz v15, :cond_32

    move-wide/from16 v8, v38

    invoke-static {v8, v9, v2, v3}, Lzzz;->b(DD)D

    move-result-wide v2

    if-eqz v5, :cond_1f

    iget-wide v8, v0, Labpj;->a:D

    if-gtz v51, :cond_1c

    const/16 v0, 0xc

    goto :goto_13

    :cond_1c
    const/16 v0, 0x11

    :goto_13
    if-gtz v51, :cond_1d

    const/16 v10, 0x8

    goto :goto_14

    :cond_1d
    const/16 v10, 0xc

    :goto_14
    if-gtz v51, :cond_1e

    const/4 v15, 0x5

    goto :goto_15

    :cond_1e
    const/16 v15, -0xa

    :goto_15
    move-wide/from16 p4, v2

    int-to-double v2, v10

    add-double v20, v11, v2

    const-wide/16 v16, 0x0

    const-wide/high16 v18, 0x4059000000000000L    # 100.0

    invoke-static/range {v16 .. v21}, Lzzz;->a(DDD)D

    move-result-wide v18

    int-to-double v2, v15

    add-double v24, v6, v2

    const-wide/16 v20, 0x0

    const-wide/high16 v22, 0x4059000000000000L    # 100.0

    invoke-static/range {v20 .. v25}, Lzzz;->a(DDD)D

    move-result-wide v20

    int-to-double v2, v0

    add-double/2addr v8, v2

    invoke-static {v8, v9}, Lzzz;->c(D)D

    move-result-wide v16

    .line 32
    invoke-static/range {v16 .. v21}, Labpj;->a(DDD)Labpj;

    move-result-object v0

    goto/16 :goto_1a

    :cond_1f
    move-wide/from16 p4, v2

    const-wide/high16 v2, -0x3fc8000000000000L    # -24.0

    add-double v2, v30, v2

    .line 33
    iget-wide v8, v0, Labpj;->a:D

    invoke-static {v8, v9}, Lzzz;->c(D)D

    move-result-wide v20

    cmpg-double v0, v20, v40

    if-gtz v0, :cond_20

    const-wide v18, 0x3ff199999999999aL    # 1.1

    goto/16 :goto_16

    :cond_20
    const-wide/high16 v22, 0x404e000000000000L    # 60.0

    cmpg-double v0, v20, v22

    if-gtz v0, :cond_21

    const-wide v18, 0x3ff3333333333333L    # 1.2

    goto :goto_16

    :cond_21
    const-wide/high16 v28, 0x4054000000000000L    # 80.0

    cmpg-double v0, v20, v28

    if-lez v0, :cond_27

    const-wide v22, 0x4056800000000000L    # 90.0

    cmpg-double v0, v20, v22

    if-gtz v0, :cond_22

    const-wide v18, 0x3feb333333333333L    # 0.85

    goto :goto_16

    :cond_22
    const-wide v22, 0x405b800000000000L    # 110.0

    cmpg-double v0, v20, v22

    if-gtz v0, :cond_23

    move-wide/from16 v18, v26

    goto :goto_16

    :cond_23
    const-wide/high16 v22, 0x405e000000000000L    # 120.0

    cmpg-double v0, v20, v22

    const-wide v22, 0x3feccccccccccccdL    # 0.9

    if-lez v0, :cond_26

    const-wide v26, 0x4060400000000000L    # 130.0

    cmpg-double v0, v20, v26

    if-gtz v0, :cond_24

    const-wide/high16 v18, 0x3fe0000000000000L    # 0.5

    goto :goto_16

    :cond_24
    cmpg-double v0, v20, v16

    if-gtz v0, :cond_25

    const-wide v18, 0x3fe6666666666666L    # 0.7

    goto :goto_16

    :cond_25
    const-wide/high16 v15, 0x4069000000000000L    # 200.0

    cmpg-double v0, v20, v15

    if-lez v0, :cond_26

    const-wide v15, 0x4071800000000000L    # 280.0

    cmpg-double v0, v20, v15

    if-lez v0, :cond_27

    const-wide v15, 0x4074a00000000000L    # 330.0

    cmpg-double v0, v20, v15

    if-gtz v0, :cond_27

    :cond_26
    move-wide/from16 v18, v22

    :cond_27
    :goto_16
    if-eqz v10, :cond_28

    const-wide v15, 0x3ff199999999999aL    # 1.1

    mul-double v18, v18, v15

    :cond_28
    const-wide/high16 v15, 0x4038000000000000L    # 24.0

    mul-double v18, v18, v15

    mul-double v18, v18, p4

    add-double v8, v8, v18

    add-double v17, v11, v46

    invoke-static {v8, v9}, Lzzz;->c(D)D

    move-result-wide v15

    if-nez v10, :cond_2c

    const-wide/16 v8, 0x0

    .line 34
    invoke-static {v8, v9, v2, v3}, Ljava/lang/Math;->max(DD)D

    move-result-wide v2

    const-wide v8, 0x4058800000000000L    # 98.0

    move-wide/from16 v19, v8

    move-wide/from16 v8, v24

    :goto_17
    cmpl-double v0, v19, v2

    if-ltz v0, :cond_2b

    add-double v10, v17, v44

    .line 35
    invoke-static/range {v15 .. v20}, Labpj;->a(DDD)Labpj;

    move-result-object v0

    move-wide/from16 v21, v2

    iget-wide v2, v0, Labpj;->b:D

    cmpl-double v0, v2, v10

    if-ltz v0, :cond_29

    move-wide/from16 v32, v15

    move-wide/from16 v36, v19

    goto :goto_19

    :cond_29
    cmpl-double v0, v2, v8

    if-lez v0, :cond_2a

    move-wide v8, v2

    move-wide/from16 v6, v19

    :cond_2a
    add-double v19, v19, v24

    move-wide/from16 v2, v21

    goto :goto_17

    :cond_2b
    move-wide/from16 v36, v6

    move-wide/from16 v32, v15

    goto :goto_19

    :cond_2c
    add-double v2, v17, v44

    move-wide/from16 v56, v6

    move-wide/from16 v52, v15

    move-wide/from16 v54, v17

    .line 36
    invoke-static/range {v52 .. v57}, Labpj;->a(DDD)Labpj;

    move-result-object v0

    iget-wide v6, v0, Labpj;->b:D

    cmpl-double v0, v6, v2

    if-ltz v0, :cond_2d

    move-wide/from16 v32, v15

    move-wide/from16 v36, v56

    goto :goto_19

    :cond_2d
    move/from16 v0, p3

    move-wide/from16 v8, v56

    :goto_18
    const/4 v10, 0x5

    if-gt v0, v10, :cond_2f

    int-to-double v10, v0

    add-double v19, v56, v10

    const-wide/high16 v10, 0x4059000000000000L    # 100.0

    cmpl-double v10, v19, v10

    if-gtz v10, :cond_2f

    .line 37
    invoke-static/range {v15 .. v20}, Labpj;->a(DDD)Labpj;

    move-result-object v10

    move-wide/from16 v32, v15

    iget-wide v10, v10, Labpj;->b:D

    cmpl-double v12, v10, v6

    if-lez v12, :cond_2e

    move-wide v6, v10

    move-wide/from16 v8, v19

    :cond_2e
    cmpl-double v10, v10, v2

    if-gez v10, :cond_30

    add-int/lit8 v0, v0, 0x1

    move-wide/from16 v15, v32

    goto :goto_18

    :cond_2f
    move-wide/from16 v32, v15

    :cond_30
    move-wide/from16 v36, v8

    :goto_19
    const-wide/16 v15, 0x0

    move-wide/from16 v19, v17

    const-wide/high16 v17, 0x4059000000000000L    # 100.0

    .line 38
    invoke-static/range {v15 .. v20}, Lzzz;->a(DDD)D

    move-result-wide v34

    .line 39
    invoke-static/range {v32 .. v37}, Labpj;->a(DDD)Labpj;

    move-result-object v0

    move-wide/from16 v15, v32

    move-wide/from16 v16, v15

    move-wide/from16 v24, v36

    :goto_1a
    const-wide/16 v2, 0x0

    cmpl-double v2, p4, v2

    const-wide v6, 0x4076800000000000L    # 360.0

    if-ltz v2, :cond_31

    sub-double v16, v16, v13

    add-double v16, v16, v6

    rem-double v16, v16, v6

    goto :goto_1b

    :cond_31
    sub-double v2, v13, v16

    add-double/2addr v2, v6

    rem-double/2addr v2, v6

    neg-double v2, v2

    move-wide/from16 v16, v2

    :goto_1b
    mul-double v16, v16, v48

    div-double v16, v16, p0

    add-double v13, v13, v16

    .line 40
    iget-wide v1, v1, Labpj;->b:D

    add-double v10, v1, p0

    add-double v24, v24, v24

    div-double v24, v24, v42

    mul-double v1, v30, v48

    div-double v1, v1, v42

    const-wide/16 v6, 0x0

    const-wide/high16 v8, 0x4059000000000000L    # 100.0

    invoke-static/range {v6 .. v11}, Lzzz;->a(DDD)D

    move-result-wide v8

    add-double v19, v24, v1

    const-wide/16 v15, 0x0

    const-wide/high16 v17, 0x4059000000000000L    # 100.0

    invoke-static/range {v15 .. v20}, Lzzz;->a(DDD)D

    move-result-wide v10

    invoke-static {v13, v14}, Lzzz;->c(D)D

    move-result-wide v6

    .line 41
    invoke-static/range {v6 .. v11}, Labpj;->a(DDD)Labpj;

    move-result-object v1

    const/4 v2, 0x2

    new-array v2, v2, [Labpj;

    aput-object v1, v2, p2

    aput-object v0, v2, p3

    .line 42
    invoke-static {v2}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    move-result-object v0

    .line 43
    invoke-interface {v4, v0}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    :cond_32
    if-eqz v5, :cond_34

    new-instance v0, Ljava/util/ArrayList;

    .line 44
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 45
    invoke-interface {v4}, Ljava/util/List;->size()I

    move-result v1

    move/from16 v6, p2

    :goto_1c
    if-ge v6, v1, :cond_33

    invoke-interface {v4, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v2

    .line 46
    check-cast v2, Labpj;

    iget-wide v7, v2, Labpj;->a:D

    const-wide/16 v9, 0x0

    iget-wide v2, v2, Labpj;->c:D

    move-wide/from16 p4, v2

    move-wide/from16 p0, v7

    move-wide/from16 p2, v9

    .line 47
    invoke-static/range {p0 .. p5}, Labpj;->a(DDD)Labpj;

    move-result-object v2

    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    add-int/lit8 v6, v6, 0x1

    goto :goto_1c

    :cond_33
    move-object v4, v0

    .line 48
    :cond_34
    invoke-static {v4}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    move-result-object v0

    new-instance v1, Lgbz;

    const/16 v2, 0xd

    invoke-direct {v1, v2}, Lgbz;-><init>(I)V

    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->mapToInt(Ljava/util/function/ToIntFunction;)Lj$/util/stream/IntStream;

    move-result-object v0

    invoke-interface {v0}, Lj$/util/stream/IntStream;->toArray()[I

    move-result-object v0

    return-object v0
.end method

.method public static q(Landroid/content/Context;)I
    .locals 1

    .line 1
    invoke-static {p0}, Lpjh;->aD(Landroid/content/Context;)Lnin;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const v0, 0x7f0600a3

    .line 6
    .line 7
    .line 8
    invoke-interface {p0, v0}, Lnin;->c(I)Landroid/content/res/ColorStateList;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    if-eqz p0, :cond_0

    .line 13
    .line 14
    invoke-virtual {p0}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x0

    .line 20
    :goto_0
    return p0
.end method

.method public static r(Landroid/util/Size;Landroid/graphics/drawable/Drawable;)Landroid/util/Size;
    .locals 1

    .line 1
    invoke-virtual {p0}, Landroid/util/Size;->getHeight()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-lez v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Landroid/util/Size;->getWidth()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-gtz v0, :cond_2

    .line 12
    .line 13
    :cond_0
    const/16 p0, 0x64

    .line 14
    .line 15
    if-eqz p1, :cond_1

    .line 16
    .line 17
    invoke-virtual {p1}, Landroid/graphics/drawable/Drawable;->getIntrinsicWidth()I

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    invoke-virtual {p1}, Landroid/graphics/drawable/Drawable;->getIntrinsicHeight()I

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    if-lez p1, :cond_1

    .line 26
    .line 27
    if-lez v0, :cond_1

    .line 28
    .line 29
    move p0, v0

    .line 30
    goto :goto_0

    .line 31
    :cond_1
    move p1, p0

    .line 32
    :goto_0
    new-instance v0, Landroid/util/Size;

    .line 33
    .line 34
    invoke-direct {v0, p0, p1}, Landroid/util/Size;-><init>(II)V

    .line 35
    .line 36
    .line 37
    move-object p0, v0

    .line 38
    :cond_2
    return-object p0
.end method

.method public static s(Lnem;Lozf;Lnel;)V
    .locals 1

    .line 1
    sget-object v0, Lduk;->c:Lduk;

    .line 2
    .line 3
    invoke-interface {p0, p1, p2, v0}, Lnem;->b(Lozf;Lnel;Lduk;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public static t(Lnei;Landroid/content/Context;)Lwrk;
    .locals 6

    .line 1
    sget-object v0, Lgmg;->a:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const/4 v1, 0x0

    .line 14
    if-nez v0, :cond_0

    .line 15
    .line 16
    sget-object v0, Lxei;->b:Lwze;

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    move-object v0, p0

    .line 20
    check-cast v0, Lgmg;

    .line 21
    .line 22
    invoke-virtual {v0}, Lgmg;->a()Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    if-eqz v2, :cond_1

    .line 31
    .line 32
    sget-object v0, Lxei;->b:Lwze;

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_1
    new-instance v2, Lwza;

    .line 36
    .line 37
    const/4 v3, 0x4

    .line 38
    invoke-direct {v2, v3}, Lwza;-><init>(I)V

    .line 39
    .line 40
    .line 41
    iget-object v3, v0, Lgmg;->e:Lwze;

    .line 42
    .line 43
    invoke-virtual {v2, v3}, Lwza;->j(Ljava/util/Map;)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v0}, Lgmg;->a()Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    const-string v3, "X-Goog-Api-Key"

    .line 51
    .line 52
    invoke-virtual {v2, v3, v0}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    invoke-virtual {v2, v1}, Lwza;->f(Z)Lwze;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    :goto_0
    invoke-virtual {v0}, Lwze;->isEmpty()Z

    .line 60
    .line 61
    .line 62
    move-result v2

    .line 63
    sget-object v3, Lgmg;->b:Lomh;

    .line 64
    .line 65
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object v4

    .line 69
    check-cast v4, Ljava/lang/CharSequence;

    .line 70
    .line 71
    invoke-static {v4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 72
    .line 73
    .line 74
    move-result v4

    .line 75
    if-eqz v4, :cond_2

    .line 76
    .line 77
    sget-object v3, Lnei;->f:Lomh;

    .line 78
    .line 79
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object v3

    .line 83
    check-cast v3, Ljava/lang/String;

    .line 84
    .line 85
    goto :goto_1

    .line 86
    :cond_2
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object v3

    .line 90
    check-cast v3, Ljava/lang/String;

    .line 91
    .line 92
    :goto_1
    invoke-interface {p0}, Lnei;->a()Ljava/lang/String;

    .line 93
    .line 94
    .line 95
    move-result-object v4

    .line 96
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 97
    .line 98
    .line 99
    move-result v5

    .line 100
    if-nez v5, :cond_4

    .line 101
    .line 102
    invoke-static {v4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 103
    .line 104
    .line 105
    move-result v5

    .line 106
    if-nez v5, :cond_4

    .line 107
    .line 108
    const/4 v5, 0x2

    .line 109
    new-array v5, v5, [Ljava/lang/Object;

    .line 110
    .line 111
    aput-object v3, v5, v1

    .line 112
    .line 113
    const-string v1, "search"

    .line 114
    .line 115
    const/4 v3, 0x1

    .line 116
    aput-object v1, v5, v3

    .line 117
    .line 118
    const-string v1, "https://%s/v1/%s"

    .line 119
    .line 120
    invoke-static {v1, v5}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 121
    .line 122
    .line 123
    move-result-object v1

    .line 124
    invoke-static {v1}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 125
    .line 126
    .line 127
    move-result-object v1

    .line 128
    invoke-virtual {v1}, Landroid/net/Uri;->buildUpon()Landroid/net/Uri$Builder;

    .line 129
    .line 130
    .line 131
    move-result-object v1

    .line 132
    if-eqz v2, :cond_3

    .line 133
    .line 134
    const-string v2, "key"

    .line 135
    .line 136
    invoke-virtual {v1, v2, v4}, Landroid/net/Uri$Builder;->appendQueryParameter(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 137
    .line 138
    .line 139
    :cond_3
    const-string v2, "alt"

    .line 140
    .line 141
    const-string v3, "proto"

    .line 142
    .line 143
    invoke-virtual {v1, v2, v3}, Landroid/net/Uri$Builder;->appendQueryParameter(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 144
    .line 145
    .line 146
    const-string v2, "$ct"

    .line 147
    .line 148
    const-string v3, "application/x-protobuf"

    .line 149
    .line 150
    invoke-virtual {v1, v2, v3}, Landroid/net/Uri$Builder;->appendQueryParameter(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 151
    .line 152
    .line 153
    invoke-static {v1}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 154
    .line 155
    .line 156
    move-result-object v1

    .line 157
    goto :goto_2

    .line 158
    :cond_4
    sget-object v1, Lwpr;->a:Lwpr;

    .line 159
    .line 160
    :goto_2
    invoke-virtual {v1}, Lwrk;->f()Z

    .line 161
    .line 162
    .line 163
    move-result v2

    .line 164
    if-nez v2, :cond_5

    .line 165
    .line 166
    sget-object p0, Lwpr;->a:Lwpr;

    .line 167
    .line 168
    goto :goto_3

    .line 169
    :cond_5
    invoke-virtual {v1}, Lwrk;->b()Ljava/lang/Object;

    .line 170
    .line 171
    .line 172
    move-result-object v2

    .line 173
    check-cast p0, Lgmg;

    .line 174
    .line 175
    iget-object v3, p0, Lgmg;->c:Lywv;

    .line 176
    .line 177
    invoke-virtual {v3}, Laavp;->j()[B

    .line 178
    .line 179
    .line 180
    move-result-object v3

    .line 181
    const/16 v4, 0xb

    .line 182
    .line 183
    invoke-static {v3, v4}, Landroid/util/Base64;->encodeToString([BI)Ljava/lang/String;

    .line 184
    .line 185
    .line 186
    move-result-object v3

    .line 187
    check-cast v2, Landroid/net/Uri$Builder;

    .line 188
    .line 189
    const-string v4, "$req"

    .line 190
    .line 191
    invoke-virtual {v2, v4, v3}, Landroid/net/Uri$Builder;->appendQueryParameter(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 192
    .line 193
    .line 194
    invoke-static {p1}, Lqnu;->a(Landroid/content/Context;)Lqnr;

    .line 195
    .line 196
    .line 197
    move-result-object p1

    .line 198
    invoke-virtual {v1}, Lwrk;->b()Ljava/lang/Object;

    .line 199
    .line 200
    .line 201
    move-result-object v1

    .line 202
    check-cast v1, Landroid/net/Uri$Builder;

    .line 203
    .line 204
    invoke-virtual {v1}, Landroid/net/Uri$Builder;->build()Landroid/net/Uri;

    .line 205
    .line 206
    .line 207
    move-result-object v1

    .line 208
    invoke-virtual {p1, v1}, Lqnr;->g(Landroid/net/Uri;)V

    .line 209
    .line 210
    .line 211
    sget-object v1, Lqns;->a:Lqns;

    .line 212
    .line 213
    iput-object v1, p1, Lqnr;->a:Lqns;

    .line 214
    .line 215
    sget-object v1, Lqnu;->b:Lj$/time/Duration;

    .line 216
    .line 217
    invoke-virtual {p1, v1}, Lqnr;->c(Lj$/time/Duration;)V

    .line 218
    .line 219
    .line 220
    iget-object p0, p0, Lgmg;->d:Lqnz;

    .line 221
    .line 222
    invoke-virtual {p1, p0}, Lqnr;->e(Lqnz;)V

    .line 223
    .line 224
    .line 225
    sget-object p0, Lqnt;->e:Lqnt;

    .line 226
    .line 227
    invoke-virtual {p1, p0}, Lqnr;->f(Lqnt;)V

    .line 228
    .line 229
    .line 230
    invoke-virtual {p1, v0}, Lqnr;->h(Ljava/util/Map;)V

    .line 231
    .line 232
    .line 233
    invoke-virtual {p1}, Lqnr;->a()Lqnu;

    .line 234
    .line 235
    .line 236
    move-result-object p0

    .line 237
    invoke-static {p0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 238
    .line 239
    .line 240
    move-result-object p0

    .line 241
    :goto_3
    return-object p0
.end method

.method public static u(Landroid/app/Dialog;I)Landroid/widget/Button;
    .locals 1

    .line 1
    instance-of v0, p0, Landroid/app/AlertDialog;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p0, Landroid/app/AlertDialog;

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Landroid/app/AlertDialog;->getButton(I)Landroid/widget/Button;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    instance-of v0, p0, Lch;

    .line 13
    .line 14
    if-eqz v0, :cond_1

    .line 15
    .line 16
    check-cast p0, Lch;

    .line 17
    .line 18
    invoke-virtual {p0, p1}, Lch;->b(I)Landroid/widget/Button;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    goto :goto_0

    .line 23
    :cond_1
    const/4 p0, 0x0

    .line 24
    :goto_0
    return-object p0
.end method

.method public static v(Landroid/app/Dialog;)Landroid/widget/ListView;
    .locals 1

    .line 1
    instance-of v0, p0, Landroid/app/AlertDialog;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p0, Landroid/app/AlertDialog;

    .line 6
    .line 7
    invoke-virtual {p0}, Landroid/app/AlertDialog;->getListView()Landroid/widget/ListView;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    instance-of v0, p0, Lch;

    .line 13
    .line 14
    if-eqz v0, :cond_1

    .line 15
    .line 16
    check-cast p0, Lch;

    .line 17
    .line 18
    invoke-virtual {p0}, Lch;->c()Landroid/widget/ListView;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    goto :goto_0

    .line 23
    :cond_1
    const/4 p0, 0x0

    .line 24
    :goto_0
    return-object p0
.end method

.method public static synthetic w(Ljava/lang/Object;)I
    .locals 1

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const/4 p0, -0x1

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    instance-of v0, p0, Lnyr;

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_1
    instance-of v0, p0, Lnys;

    .line 12
    .line 13
    if-eqz v0, :cond_2

    .line 14
    .line 15
    const/4 p0, 0x1

    .line 16
    goto :goto_0

    .line 17
    :cond_2
    instance-of v0, p0, Lnyq;

    .line 18
    .line 19
    if-eqz v0, :cond_3

    .line 20
    .line 21
    const/4 p0, 0x2

    .line 22
    goto :goto_0

    .line 23
    :cond_3
    instance-of p0, p0, Lnyt;

    .line 24
    .line 25
    if-eqz p0, :cond_4

    .line 26
    .line 27
    const/4 p0, 0x3

    .line 28
    goto :goto_0

    .line 29
    :cond_4
    const/4 p0, -0x2

    .line 30
    :goto_0
    return p0
.end method

.method public static x(Llze;Llty;Llug;Lugf;Lxxl;)Lyqq;
    .locals 1

    .line 1
    :try_start_0
    invoke-interface {p1}, Llty;->aK()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    const/4 v0, 0x5

    .line 8
    invoke-interface {p2, v0, p4}, Llug;->j(ILxxl;)Lmab;

    .line 9
    .line 10
    .line 11
    move-result-object p4
    :try_end_0
    .catch Landroid/os/RemoteException; {:try_start_0 .. :try_end_0} :catch_0

    .line 12
    :try_start_1
    invoke-interface {p0}, Llze;->e()Z

    .line 13
    .line 14
    .line 15
    move-result v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 16
    :try_start_2
    invoke-virtual {p4}, Lmab;->close()V
    :try_end_2
    .catch Landroid/os/RemoteException; {:try_start_2 .. :try_end_2} :catch_0

    .line 17
    .line 18
    .line 19
    goto :goto_1

    .line 20
    :catchall_0
    move-exception p0

    .line 21
    :try_start_3
    invoke-virtual {p4}, Lmab;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :catchall_1
    move-exception p1

    .line 26
    :try_start_4
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 27
    .line 28
    .line 29
    :goto_0
    throw p0

    .line 30
    :cond_0
    invoke-interface {p0}, Llze;->e()Z

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    :goto_1
    if-nez v0, :cond_2

    .line 35
    .line 36
    invoke-interface {p0}, Llze;->d()Z

    .line 37
    .line 38
    .line 39
    move-result p0

    .line 40
    const/4 p3, 0x0

    .line 41
    if-eqz p0, :cond_1

    .line 42
    .line 43
    sget-object p0, Lufj;->fe:Lufj;

    .line 44
    .line 45
    check-cast p2, Llul;

    .line 46
    .line 47
    invoke-virtual {p2, p0, p3}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    invoke-interface {p1}, Llty;->Y()Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    new-instance p1, Llwr;

    .line 55
    .line 56
    invoke-direct {p1, p0}, Llwr;-><init>(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    goto :goto_2

    .line 60
    :cond_1
    sget-object p0, Lufj;->ff:Lufj;

    .line 61
    .line 62
    check-cast p2, Llul;

    .line 63
    .line 64
    invoke-virtual {p2, p0, p3}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    new-instance p1, Llwp;

    .line 68
    .line 69
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 70
    .line 71
    .line 72
    goto :goto_2

    .line 73
    :cond_2
    invoke-interface {p0}, Llze;->f()Z

    .line 74
    .line 75
    .line 76
    move-result p2

    .line 77
    invoke-virtual {p3, p2}, Lugf;->i(Z)V

    .line 78
    .line 79
    .line 80
    invoke-interface {p0}, Llze;->g()Z

    .line 81
    .line 82
    .line 83
    move-result p2

    .line 84
    if-nez p2, :cond_3

    .line 85
    .line 86
    const/4 p2, -0x1

    .line 87
    invoke-virtual {p3, p2}, Lugf;->c(I)V

    .line 88
    .line 89
    .line 90
    :cond_3
    invoke-interface {p1}, Llty;->bl()V

    .line 91
    .line 92
    .line 93
    const/4 p2, 0x0

    .line 94
    invoke-interface {p0, p2}, Llze;->c(Z)V
    :try_end_4
    .catch Landroid/os/RemoteException; {:try_start_4 .. :try_end_4} :catch_0

    .line 95
    .line 96
    .line 97
    new-instance p2, Llwq;

    .line 98
    .line 99
    invoke-direct {p2, p0, p1}, Llwq;-><init>(Llze;Llty;)V

    .line 100
    .line 101
    .line 102
    move-object p1, p2

    .line 103
    :goto_2
    return-object p1

    .line 104
    :catch_0
    move-exception p0

    .line 105
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 106
    .line 107
    const-string p2, "unexpected RemoteException"

    .line 108
    .line 109
    invoke-direct {p1, p2, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 110
    .line 111
    .line 112
    throw p1
.end method

.method public static y(Ljava/lang/String;Luff;)Llxp;
    .locals 2

    .line 1
    sget-object v0, Lufg;->a:Lufg;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Lufg;

    .line 13
    .line 14
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    iput-object p0, v1, Lufg;->c:Ljava/lang/String;

    .line 18
    .line 19
    invoke-virtual {v0}, Laawz;->O()V

    .line 20
    .line 21
    .line 22
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 23
    .line 24
    check-cast p0, Lufg;

    .line 25
    .line 26
    invoke-virtual {p1}, Luff;->a()I

    .line 27
    .line 28
    .line 29
    move-result p1

    .line 30
    iput p1, p0, Lufg;->d:I

    .line 31
    .line 32
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    check-cast p0, Lufg;

    .line 37
    .line 38
    invoke-static {p0}, Lqua;->t(Lufg;)Llxp;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    return-object p0
.end method

.method public static z(Ljava/util/List;)Landroid/os/Bundle;
    .locals 5

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x0

    .line 4
    goto :goto_1

    .line 5
    :cond_0
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    new-instance v1, Landroid/os/Bundle;

    .line 10
    .line 11
    invoke-direct {v1, v0}, Landroid/os/Bundle;-><init>(I)V

    .line 12
    .line 13
    .line 14
    const/4 v2, 0x0

    .line 15
    :goto_0
    if-ge v2, v0, :cond_1

    .line 16
    .line 17
    invoke-interface {p0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v3

    .line 21
    check-cast v3, Landroid/util/Pair;

    .line 22
    .line 23
    iget-object v4, v3, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast v4, Ljava/lang/String;

    .line 26
    .line 27
    iget-object v3, v3, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 28
    .line 29
    check-cast v3, Ljava/lang/String;

    .line 30
    .line 31
    invoke-virtual {v1, v4, v3}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    add-int/lit8 v2, v2, 0x1

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_1
    move-object p0, v1

    .line 38
    :goto_1
    return-object p0
.end method


# virtual methods
.method public a()Ljava/util/List;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public b()Ljava/util/List;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method
