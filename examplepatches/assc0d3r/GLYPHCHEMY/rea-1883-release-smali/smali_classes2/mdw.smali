.class public final Lmdw;
.super Llog;
.source "PG"


# static fields
.field public static final CREATOR:Landroid/os/Parcelable$Creator;


# instance fields
.field public a:Ljava/lang/String;

.field public b:Ljava/lang/String;

.field public c:Ljava/lang/String;

.field public d:Landroid/app/PendingIntent;

.field public e:Ljava/lang/String;

.field public f:Landroid/app/PendingIntent;

.field public g:Landroid/graphics/Bitmap;

.field public h:[Landroid/graphics/Bitmap;

.field public i:Lmcd;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Llst;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, v1}, Llst;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lmdw;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 8
    .line 9
    return-void
.end method

.method private constructor <init>()V
    .locals 0

    .line 23
    invoke-direct {p0}, Llog;-><init>()V

    return-void
.end method

.method public constructor <init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Landroid/app/PendingIntent;Ljava/lang/String;Landroid/app/PendingIntent;Landroid/graphics/Bitmap;[Landroid/graphics/Bitmap;Lmcd;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Llog;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmdw;->a:Ljava/lang/String;

    .line 5
    .line 6
    iput-object p2, p0, Lmdw;->b:Ljava/lang/String;

    .line 7
    .line 8
    iput-object p3, p0, Lmdw;->c:Ljava/lang/String;

    .line 9
    .line 10
    iput-object p4, p0, Lmdw;->d:Landroid/app/PendingIntent;

    .line 11
    .line 12
    iput-object p5, p0, Lmdw;->e:Ljava/lang/String;

    .line 13
    .line 14
    iput-object p6, p0, Lmdw;->f:Landroid/app/PendingIntent;

    .line 15
    .line 16
    iput-object p7, p0, Lmdw;->g:Landroid/graphics/Bitmap;

    .line 17
    .line 18
    iput-object p8, p0, Lmdw;->h:[Landroid/graphics/Bitmap;

    .line 19
    .line 20
    iput-object p9, p0, Lmdw;->i:Lmcd;

    .line 21
    .line 22
    return-void
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Lmdw;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Lmdw;

    .line 10
    .line 11
    iget-object v1, p0, Lmdw;->a:Ljava/lang/String;

    .line 12
    .line 13
    iget-object v3, p1, Lmdw;->a:Ljava/lang/String;

    .line 14
    .line 15
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    iget-object v1, p0, Lmdw;->b:Ljava/lang/String;

    .line 22
    .line 23
    iget-object v3, p1, Lmdw;->b:Ljava/lang/String;

    .line 24
    .line 25
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    if-eqz v1, :cond_0

    .line 30
    .line 31
    iget-object v1, p0, Lmdw;->c:Ljava/lang/String;

    .line 32
    .line 33
    iget-object v3, p1, Lmdw;->c:Ljava/lang/String;

    .line 34
    .line 35
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    if-eqz v1, :cond_0

    .line 40
    .line 41
    iget-object v1, p0, Lmdw;->d:Landroid/app/PendingIntent;

    .line 42
    .line 43
    iget-object v3, p1, Lmdw;->d:Landroid/app/PendingIntent;

    .line 44
    .line 45
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 46
    .line 47
    .line 48
    move-result v1

    .line 49
    if-eqz v1, :cond_0

    .line 50
    .line 51
    iget-object v1, p0, Lmdw;->e:Ljava/lang/String;

    .line 52
    .line 53
    iget-object v3, p1, Lmdw;->e:Ljava/lang/String;

    .line 54
    .line 55
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 56
    .line 57
    .line 58
    move-result v1

    .line 59
    if-eqz v1, :cond_0

    .line 60
    .line 61
    iget-object v1, p0, Lmdw;->f:Landroid/app/PendingIntent;

    .line 62
    .line 63
    iget-object v3, p1, Lmdw;->f:Landroid/app/PendingIntent;

    .line 64
    .line 65
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 66
    .line 67
    .line 68
    move-result v1

    .line 69
    if-eqz v1, :cond_0

    .line 70
    .line 71
    iget-object v1, p0, Lmdw;->g:Landroid/graphics/Bitmap;

    .line 72
    .line 73
    iget-object v3, p1, Lmdw;->g:Landroid/graphics/Bitmap;

    .line 74
    .line 75
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 76
    .line 77
    .line 78
    move-result v1

    .line 79
    if-eqz v1, :cond_0

    .line 80
    .line 81
    iget-object v1, p0, Lmdw;->h:[Landroid/graphics/Bitmap;

    .line 82
    .line 83
    iget-object v3, p1, Lmdw;->h:[Landroid/graphics/Bitmap;

    .line 84
    .line 85
    invoke-static {v1, v3}, Ljava/util/Arrays;->equals([Ljava/lang/Object;[Ljava/lang/Object;)Z

    .line 86
    .line 87
    .line 88
    move-result v1

    .line 89
    if-eqz v1, :cond_0

    .line 90
    .line 91
    iget-object p0, p0, Lmdw;->i:Lmcd;

    .line 92
    .line 93
    iget-object p1, p1, Lmdw;->i:Lmcd;

    .line 94
    .line 95
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 96
    .line 97
    .line 98
    move-result p0

    .line 99
    if-nez p0, :cond_1

    .line 100
    .line 101
    :cond_0
    move v0, v2

    .line 102
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 10

    .line 1
    iget-object v0, p0, Lmdw;->a:Ljava/lang/String;

    .line 2
    .line 3
    iget-object v1, p0, Lmdw;->b:Ljava/lang/String;

    .line 4
    .line 5
    iget-object v2, p0, Lmdw;->c:Ljava/lang/String;

    .line 6
    .line 7
    iget-object v3, p0, Lmdw;->d:Landroid/app/PendingIntent;

    .line 8
    .line 9
    iget-object v4, p0, Lmdw;->e:Ljava/lang/String;

    .line 10
    .line 11
    iget-object v5, p0, Lmdw;->f:Landroid/app/PendingIntent;

    .line 12
    .line 13
    iget-object v6, p0, Lmdw;->g:Landroid/graphics/Bitmap;

    .line 14
    .line 15
    iget-object v7, p0, Lmdw;->h:[Landroid/graphics/Bitmap;

    .line 16
    .line 17
    invoke-static {v7}, Ljava/util/Arrays;->hashCode([Ljava/lang/Object;)I

    .line 18
    .line 19
    .line 20
    move-result v7

    .line 21
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 22
    .line 23
    .line 24
    move-result-object v7

    .line 25
    const/16 v8, 0x9

    .line 26
    .line 27
    new-array v8, v8, [Ljava/lang/Object;

    .line 28
    .line 29
    const/4 v9, 0x7

    .line 30
    aput-object v7, v8, v9

    .line 31
    .line 32
    iget-object p0, p0, Lmdw;->i:Lmcd;

    .line 33
    .line 34
    const/4 v7, 0x0

    .line 35
    aput-object v0, v8, v7

    .line 36
    .line 37
    const/4 v0, 0x1

    .line 38
    aput-object v1, v8, v0

    .line 39
    .line 40
    const/4 v0, 0x2

    .line 41
    aput-object v2, v8, v0

    .line 42
    .line 43
    const/4 v0, 0x3

    .line 44
    aput-object v3, v8, v0

    .line 45
    .line 46
    const/4 v0, 0x4

    .line 47
    aput-object v4, v8, v0

    .line 48
    .line 49
    const/4 v0, 0x5

    .line 50
    aput-object v5, v8, v0

    .line 51
    .line 52
    const/4 v0, 0x6

    .line 53
    aput-object v6, v8, v0

    .line 54
    .line 55
    const/16 v0, 0x8

    .line 56
    .line 57
    aput-object p0, v8, v0

    .line 58
    .line 59
    invoke-static {v8}, Lj$/util/Objects;->hash([Ljava/lang/Object;)I

    .line 60
    .line 61
    .line 62
    move-result p0

    .line 63
    return p0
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
    iget-object v2, p0, Lmdw;->a:Ljava/lang/String;

    .line 9
    .line 10
    invoke-static {p1, v1, v2}, Llqe;->G(Landroid/os/Parcel;ILjava/lang/String;)V

    .line 11
    .line 12
    .line 13
    const/4 v1, 0x2

    .line 14
    iget-object v2, p0, Lmdw;->b:Ljava/lang/String;

    .line 15
    .line 16
    invoke-static {p1, v1, v2}, Llqe;->G(Landroid/os/Parcel;ILjava/lang/String;)V

    .line 17
    .line 18
    .line 19
    const/4 v1, 0x3

    .line 20
    iget-object v2, p0, Lmdw;->c:Ljava/lang/String;

    .line 21
    .line 22
    invoke-static {p1, v1, v2}, Llqe;->G(Landroid/os/Parcel;ILjava/lang/String;)V

    .line 23
    .line 24
    .line 25
    const/4 v1, 0x4

    .line 26
    iget-object v2, p0, Lmdw;->d:Landroid/app/PendingIntent;

    .line 27
    .line 28
    invoke-static {p1, v1, v2, p2}, Llqe;->F(Landroid/os/Parcel;ILandroid/os/Parcelable;I)V

    .line 29
    .line 30
    .line 31
    const/4 v1, 0x5

    .line 32
    iget-object v2, p0, Lmdw;->e:Ljava/lang/String;

    .line 33
    .line 34
    invoke-static {p1, v1, v2}, Llqe;->G(Landroid/os/Parcel;ILjava/lang/String;)V

    .line 35
    .line 36
    .line 37
    const/4 v1, 0x6

    .line 38
    iget-object v2, p0, Lmdw;->f:Landroid/app/PendingIntent;

    .line 39
    .line 40
    invoke-static {p1, v1, v2, p2}, Llqe;->F(Landroid/os/Parcel;ILandroid/os/Parcelable;I)V

    .line 41
    .line 42
    .line 43
    const/4 v1, 0x7

    .line 44
    iget-object v2, p0, Lmdw;->g:Landroid/graphics/Bitmap;

    .line 45
    .line 46
    invoke-static {p1, v1, v2, p2}, Llqe;->F(Landroid/os/Parcel;ILandroid/os/Parcelable;I)V

    .line 47
    .line 48
    .line 49
    const/16 v1, 0x8

    .line 50
    .line 51
    iget-object v2, p0, Lmdw;->h:[Landroid/graphics/Bitmap;

    .line 52
    .line 53
    invoke-static {p1, v1, v2, p2}, Llqe;->J(Landroid/os/Parcel;I[Landroid/os/Parcelable;I)V

    .line 54
    .line 55
    .line 56
    const/16 v1, 0x9

    .line 57
    .line 58
    iget-object p0, p0, Lmdw;->i:Lmcd;

    .line 59
    .line 60
    invoke-static {p1, v1, p0, p2}, Llqe;->F(Landroid/os/Parcel;ILandroid/os/Parcelable;I)V

    .line 61
    .line 62
    .line 63
    invoke-static {p1, v0}, Llqe;->o(Landroid/os/Parcel;I)V

    .line 64
    .line 65
    .line 66
    return-void
.end method
