.class public final Lnhi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lwzp;

.field public c:J

.field public d:Z

.field private final e:Ljava/io/OutputStream;

.field private f:Ljava/util/zip/ZipOutputStream;

.field private final g:Laawz;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/backup/FileBackupFunction"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lnhi;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Ljava/io/OutputStream;J)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lnhv;->a:Lnhv;

    .line 5
    .line 6
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iput-object v0, p0, Lnhi;->g:Laawz;

    .line 11
    .line 12
    new-instance v0, Lwzp;

    .line 13
    .line 14
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Lnhi;->b:Lwzp;

    .line 18
    .line 19
    iput-object p1, p0, Lnhi;->e:Ljava/io/OutputStream;

    .line 20
    .line 21
    iput-wide p2, p0, Lnhi;->c:J

    .line 22
    .line 23
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;Ljava/lang/String;Ljava/io/File;)Z
    .locals 9

    .line 1
    invoke-virtual {p3}, Ljava/io/File;->exists()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const-string v1, "performBackup"

    .line 6
    .line 7
    const-string v2, "com/google/android/libraries/inputmethod/backup/FileBackupFunction"

    .line 8
    .line 9
    const/4 v3, 0x0

    .line 10
    const-string v4, "FileBackupFunction.java"

    .line 11
    .line 12
    if-nez v0, :cond_0

    .line 13
    .line 14
    sget-object p0, Lnhi;->a:Lxhg;

    .line 15
    .line 16
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    check-cast p0, Lxhd;

    .line 21
    .line 22
    const/16 p3, 0x3b

    .line 23
    .line 24
    invoke-interface {p0, v2, v1, p3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Lxhd;

    .line 29
    .line 30
    const-string p3, "The file(%s) of provider(%s) doesn\'t exist."

    .line 31
    .line 32
    invoke-interface {p0, p3, p2, p1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 33
    .line 34
    .line 35
    return v3

    .line 36
    :cond_0
    invoke-virtual {p3}, Ljava/io/File;->length()J

    .line 37
    .line 38
    .line 39
    move-result-wide v5

    .line 40
    iget-wide v7, p0, Lnhi;->c:J

    .line 41
    .line 42
    cmp-long v0, v5, v7

    .line 43
    .line 44
    const/4 v7, 0x1

    .line 45
    if-gtz v0, :cond_3

    .line 46
    .line 47
    iget-object v0, p0, Lnhi;->f:Ljava/util/zip/ZipOutputStream;

    .line 48
    .line 49
    if-nez v0, :cond_1

    .line 50
    .line 51
    iget-object v0, p0, Lnhi;->e:Ljava/io/OutputStream;

    .line 52
    .line 53
    new-instance v1, Ljava/util/zip/ZipOutputStream;

    .line 54
    .line 55
    invoke-direct {v1, v0}, Ljava/util/zip/ZipOutputStream;-><init>(Ljava/io/OutputStream;)V

    .line 56
    .line 57
    .line 58
    iput-object v1, p0, Lnhi;->f:Ljava/util/zip/ZipOutputStream;

    .line 59
    .line 60
    const/16 v0, 0x9

    .line 61
    .line 62
    invoke-virtual {v1, v0}, Ljava/util/zip/ZipOutputStream;->setLevel(I)V

    .line 63
    .line 64
    .line 65
    :cond_1
    iget-object v0, p0, Lnhi;->f:Ljava/util/zip/ZipOutputStream;

    .line 66
    .line 67
    new-instance v1, Ljava/util/zip/ZipEntry;

    .line 68
    .line 69
    invoke-static {p1, p2}, La;->T(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 70
    .line 71
    .line 72
    move-result-object v2

    .line 73
    invoke-direct {v1, v2}, Ljava/util/zip/ZipEntry;-><init>(Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    invoke-virtual {v0, v1}, Ljava/util/zip/ZipOutputStream;->putNextEntry(Ljava/util/zip/ZipEntry;)V

    .line 77
    .line 78
    .line 79
    new-instance v2, Ljava/io/FileInputStream;

    .line 80
    .line 81
    invoke-direct {v2, p3}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V

    .line 82
    .line 83
    .line 84
    const/16 p3, 0x400

    .line 85
    .line 86
    :try_start_0
    new-array v4, p3, [B

    .line 87
    .line 88
    :goto_0
    invoke-virtual {v2, v4, v3, p3}, Ljava/io/FileInputStream;->read([BII)I

    .line 89
    .line 90
    .line 91
    move-result v8

    .line 92
    if-lez v8, :cond_2

    .line 93
    .line 94
    invoke-virtual {v0, v4, v3, v8}, Ljava/io/OutputStream;->write([BII)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 95
    .line 96
    .line 97
    goto :goto_0

    .line 98
    :cond_2
    invoke-virtual {v2}, Ljava/io/FileInputStream;->close()V

    .line 99
    .line 100
    .line 101
    invoke-virtual {v0}, Ljava/util/zip/ZipOutputStream;->closeEntry()V

    .line 102
    .line 103
    .line 104
    iget-wide v2, p0, Lnhi;->c:J

    .line 105
    .line 106
    invoke-virtual {v1}, Ljava/util/zip/ZipEntry;->getCompressedSize()J

    .line 107
    .line 108
    .line 109
    move-result-wide v0

    .line 110
    sub-long/2addr v2, v0

    .line 111
    iput-wide v2, p0, Lnhi;->c:J

    .line 112
    .line 113
    iget-object p3, p0, Lnhi;->b:Lwzp;

    .line 114
    .line 115
    iget-object p0, p0, Lnhi;->g:Laawz;

    .line 116
    .line 117
    invoke-virtual {p0}, Laawz;->R()V

    .line 118
    .line 119
    .line 120
    invoke-virtual {p0}, Laawz;->O()V

    .line 121
    .line 122
    .line 123
    iget-object v0, p0, Laawz;->b:Laaxe;

    .line 124
    .line 125
    check-cast v0, Lnhv;

    .line 126
    .line 127
    sget-object v1, Lnhv;->a:Lnhv;

    .line 128
    .line 129
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 130
    .line 131
    .line 132
    iget v1, v0, Lnhv;->b:I

    .line 133
    .line 134
    or-int/2addr v1, v7

    .line 135
    iput v1, v0, Lnhv;->b:I

    .line 136
    .line 137
    iput-object p2, v0, Lnhv;->c:Ljava/lang/String;

    .line 138
    .line 139
    invoke-virtual {p0}, Laawz;->O()V

    .line 140
    .line 141
    .line 142
    iget-object p2, p0, Laawz;->b:Laaxe;

    .line 143
    .line 144
    check-cast p2, Lnhv;

    .line 145
    .line 146
    iget v0, p2, Lnhv;->b:I

    .line 147
    .line 148
    or-int/lit8 v0, v0, 0x2

    .line 149
    .line 150
    iput v0, p2, Lnhv;->b:I

    .line 151
    .line 152
    iput-wide v5, p2, Lnhv;->d:J

    .line 153
    .line 154
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 155
    .line 156
    .line 157
    move-result-object p0

    .line 158
    check-cast p0, Lnhv;

    .line 159
    .line 160
    invoke-virtual {p3, p1, p0}, Lwzp;->g(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 161
    .line 162
    .line 163
    move v3, v7

    .line 164
    goto :goto_2

    .line 165
    :catchall_0
    move-exception p0

    .line 166
    :try_start_1
    invoke-virtual {v2}, Ljava/io/FileInputStream;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 167
    .line 168
    .line 169
    goto :goto_1

    .line 170
    :catchall_1
    move-exception p1

    .line 171
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 172
    .line 173
    .line 174
    :goto_1
    throw p0

    .line 175
    :cond_3
    sget-object p3, Lnhi;->a:Lxhg;

    .line 176
    .line 177
    invoke-virtual {p3}, Lxgw;->d()Lxhu;

    .line 178
    .line 179
    .line 180
    move-result-object p3

    .line 181
    check-cast p3, Lxhd;

    .line 182
    .line 183
    const/16 v0, 0x43

    .line 184
    .line 185
    invoke-interface {p3, v2, v1, v0, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 186
    .line 187
    .line 188
    move-result-object p3

    .line 189
    check-cast p3, Lxhd;

    .line 190
    .line 191
    const-string v0, "The file(%s) of provider(%s) may exceed the backup quota"

    .line 192
    .line 193
    invoke-interface {p3, v0, p2, p1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 194
    .line 195
    .line 196
    iput-boolean v7, p0, Lnhi;->d:Z

    .line 197
    .line 198
    :goto_2
    return v3
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-object v0, p0, Lnhi;->f:Ljava/util/zip/ZipOutputStream;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Ljava/util/zip/ZipOutputStream;->close()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lnhi;->f:Ljava/util/zip/ZipOutputStream;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    iget-object p0, p0, Lnhi;->e:Ljava/io/OutputStream;

    .line 13
    .line 14
    invoke-virtual {p0}, Ljava/io/OutputStream;->close()V

    .line 15
    .line 16
    .line 17
    :goto_0
    return-void
.end method
