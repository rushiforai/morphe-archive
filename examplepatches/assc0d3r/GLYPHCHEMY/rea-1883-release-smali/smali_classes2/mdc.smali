.class public final Lmdc;
.super Llog;
.source "PG"


# static fields
.field public static final CREATOR:Landroid/os/Parcelable$Creator;


# instance fields
.field public a:Lmdd;

.field public b:Ljava/lang/String;

.field public c:Ljava/lang/String;

.field public d:Ljava/lang/String;

.field public e:Landroid/graphics/Bitmap;

.field public f:Ljava/lang/String;

.field public g:Landroid/app/PendingIntent;

.field public h:Ljava/lang/String;

.field public i:Landroid/graphics/Bitmap;

.field public final j:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Llsr;

    .line 2
    .line 3
    const/4 v1, 0x5

    .line 4
    invoke-direct {v0, v1}, Llsr;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lmdc;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 8
    .line 9
    return-void
.end method

.method private constructor <init>()V
    .locals 1

    .line 25
    invoke-direct {p0}, Llog;-><init>()V

    const v0, 0xdadce0

    iput v0, p0, Lmdc;->j:I

    return-void
.end method

.method public constructor <init>(Lmdd;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Landroid/graphics/Bitmap;Ljava/lang/String;Landroid/app/PendingIntent;Ljava/lang/String;Landroid/graphics/Bitmap;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Llog;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmdc;->a:Lmdd;

    .line 5
    .line 6
    iput-object p2, p0, Lmdc;->b:Ljava/lang/String;

    .line 7
    .line 8
    iput-object p3, p0, Lmdc;->c:Ljava/lang/String;

    .line 9
    .line 10
    iput-object p4, p0, Lmdc;->d:Ljava/lang/String;

    .line 11
    .line 12
    iput-object p5, p0, Lmdc;->e:Landroid/graphics/Bitmap;

    .line 13
    .line 14
    iput-object p6, p0, Lmdc;->f:Ljava/lang/String;

    .line 15
    .line 16
    iput-object p7, p0, Lmdc;->g:Landroid/app/PendingIntent;

    .line 17
    .line 18
    iput-object p8, p0, Lmdc;->h:Ljava/lang/String;

    .line 19
    .line 20
    iput-object p9, p0, Lmdc;->i:Landroid/graphics/Bitmap;

    .line 21
    .line 22
    iput p10, p0, Lmdc;->j:I

    .line 23
    .line 24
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
    instance-of v1, p1, Lmdc;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Lmdc;

    .line 10
    .line 11
    iget-object v1, p0, Lmdc;->a:Lmdd;

    .line 12
    .line 13
    iget-object v3, p1, Lmdc;->a:Lmdd;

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
    iget-object v1, p0, Lmdc;->b:Ljava/lang/String;

    .line 22
    .line 23
    iget-object v3, p1, Lmdc;->b:Ljava/lang/String;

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
    iget-object v1, p0, Lmdc;->c:Ljava/lang/String;

    .line 32
    .line 33
    iget-object v3, p1, Lmdc;->c:Ljava/lang/String;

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
    iget-object v1, p0, Lmdc;->d:Ljava/lang/String;

    .line 42
    .line 43
    iget-object v3, p1, Lmdc;->d:Ljava/lang/String;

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
    iget-object v1, p0, Lmdc;->e:Landroid/graphics/Bitmap;

    .line 52
    .line 53
    iget-object v3, p1, Lmdc;->e:Landroid/graphics/Bitmap;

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
    iget-object v1, p0, Lmdc;->f:Ljava/lang/String;

    .line 62
    .line 63
    iget-object v3, p1, Lmdc;->f:Ljava/lang/String;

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
    iget-object v1, p0, Lmdc;->g:Landroid/app/PendingIntent;

    .line 72
    .line 73
    iget-object v3, p1, Lmdc;->g:Landroid/app/PendingIntent;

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
    iget-object v1, p0, Lmdc;->h:Ljava/lang/String;

    .line 82
    .line 83
    iget-object v3, p1, Lmdc;->h:Ljava/lang/String;

    .line 84
    .line 85
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 86
    .line 87
    .line 88
    move-result v1

    .line 89
    if-eqz v1, :cond_0

    .line 90
    .line 91
    iget-object v1, p0, Lmdc;->i:Landroid/graphics/Bitmap;

    .line 92
    .line 93
    iget-object v3, p1, Lmdc;->i:Landroid/graphics/Bitmap;

    .line 94
    .line 95
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 96
    .line 97
    .line 98
    move-result v1

    .line 99
    if-eqz v1, :cond_0

    .line 100
    .line 101
    iget p0, p0, Lmdc;->j:I

    .line 102
    .line 103
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 104
    .line 105
    .line 106
    move-result-object p0

    .line 107
    iget p1, p1, Lmdc;->j:I

    .line 108
    .line 109
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 110
    .line 111
    .line 112
    move-result-object p1

    .line 113
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 114
    .line 115
    .line 116
    move-result p0

    .line 117
    if-nez p0, :cond_1

    .line 118
    .line 119
    :cond_0
    move v0, v2

    .line 120
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 11

    .line 1
    iget-object v0, p0, Lmdc;->a:Lmdd;

    .line 2
    .line 3
    iget-object v1, p0, Lmdc;->b:Ljava/lang/String;

    .line 4
    .line 5
    iget-object v2, p0, Lmdc;->c:Ljava/lang/String;

    .line 6
    .line 7
    iget-object v3, p0, Lmdc;->d:Ljava/lang/String;

    .line 8
    .line 9
    iget-object v4, p0, Lmdc;->e:Landroid/graphics/Bitmap;

    .line 10
    .line 11
    iget-object v5, p0, Lmdc;->f:Ljava/lang/String;

    .line 12
    .line 13
    iget-object v6, p0, Lmdc;->g:Landroid/app/PendingIntent;

    .line 14
    .line 15
    iget-object v7, p0, Lmdc;->h:Ljava/lang/String;

    .line 16
    .line 17
    iget-object v8, p0, Lmdc;->i:Landroid/graphics/Bitmap;

    .line 18
    .line 19
    iget p0, p0, Lmdc;->j:I

    .line 20
    .line 21
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    const/16 v9, 0xa

    .line 26
    .line 27
    new-array v9, v9, [Ljava/lang/Object;

    .line 28
    .line 29
    const/4 v10, 0x0

    .line 30
    aput-object v0, v9, v10

    .line 31
    .line 32
    const/4 v0, 0x1

    .line 33
    aput-object v1, v9, v0

    .line 34
    .line 35
    const/4 v0, 0x2

    .line 36
    aput-object v2, v9, v0

    .line 37
    .line 38
    const/4 v0, 0x3

    .line 39
    aput-object v3, v9, v0

    .line 40
    .line 41
    const/4 v0, 0x4

    .line 42
    aput-object v4, v9, v0

    .line 43
    .line 44
    const/4 v0, 0x5

    .line 45
    aput-object v5, v9, v0

    .line 46
    .line 47
    const/4 v0, 0x6

    .line 48
    aput-object v6, v9, v0

    .line 49
    .line 50
    const/4 v0, 0x7

    .line 51
    aput-object v7, v9, v0

    .line 52
    .line 53
    const/16 v0, 0x8

    .line 54
    .line 55
    aput-object v8, v9, v0

    .line 56
    .line 57
    const/16 v0, 0x9

    .line 58
    .line 59
    aput-object p0, v9, v0

    .line 60
    .line 61
    invoke-static {v9}, Lj$/util/Objects;->hash([Ljava/lang/Object;)I

    .line 62
    .line 63
    .line 64
    move-result p0

    .line 65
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
    iget-object v2, p0, Lmdc;->a:Lmdd;

    .line 9
    .line 10
    invoke-static {p1, v1, v2, p2}, Llqe;->F(Landroid/os/Parcel;ILandroid/os/Parcelable;I)V

    .line 11
    .line 12
    .line 13
    const/4 v1, 0x2

    .line 14
    iget-object v2, p0, Lmdc;->b:Ljava/lang/String;

    .line 15
    .line 16
    invoke-static {p1, v1, v2}, Llqe;->G(Landroid/os/Parcel;ILjava/lang/String;)V

    .line 17
    .line 18
    .line 19
    const/4 v1, 0x3

    .line 20
    iget-object v2, p0, Lmdc;->c:Ljava/lang/String;

    .line 21
    .line 22
    invoke-static {p1, v1, v2}, Llqe;->G(Landroid/os/Parcel;ILjava/lang/String;)V

    .line 23
    .line 24
    .line 25
    const/4 v1, 0x4

    .line 26
    iget-object v2, p0, Lmdc;->d:Ljava/lang/String;

    .line 27
    .line 28
    invoke-static {p1, v1, v2}, Llqe;->G(Landroid/os/Parcel;ILjava/lang/String;)V

    .line 29
    .line 30
    .line 31
    const/4 v1, 0x5

    .line 32
    iget-object v2, p0, Lmdc;->e:Landroid/graphics/Bitmap;

    .line 33
    .line 34
    invoke-static {p1, v1, v2, p2}, Llqe;->F(Landroid/os/Parcel;ILandroid/os/Parcelable;I)V

    .line 35
    .line 36
    .line 37
    const/4 v1, 0x6

    .line 38
    iget-object v2, p0, Lmdc;->f:Ljava/lang/String;

    .line 39
    .line 40
    invoke-static {p1, v1, v2}, Llqe;->G(Landroid/os/Parcel;ILjava/lang/String;)V

    .line 41
    .line 42
    .line 43
    const/4 v1, 0x7

    .line 44
    iget-object v2, p0, Lmdc;->g:Landroid/app/PendingIntent;

    .line 45
    .line 46
    invoke-static {p1, v1, v2, p2}, Llqe;->F(Landroid/os/Parcel;ILandroid/os/Parcelable;I)V

    .line 47
    .line 48
    .line 49
    const/16 v1, 0x8

    .line 50
    .line 51
    iget-object v2, p0, Lmdc;->h:Ljava/lang/String;

    .line 52
    .line 53
    invoke-static {p1, v1, v2}, Llqe;->G(Landroid/os/Parcel;ILjava/lang/String;)V

    .line 54
    .line 55
    .line 56
    const/16 v1, 0x9

    .line 57
    .line 58
    iget-object v2, p0, Lmdc;->i:Landroid/graphics/Bitmap;

    .line 59
    .line 60
    invoke-static {p1, v1, v2, p2}, Llqe;->F(Landroid/os/Parcel;ILandroid/os/Parcelable;I)V

    .line 61
    .line 62
    .line 63
    const/16 p2, 0xa

    .line 64
    .line 65
    iget p0, p0, Lmdc;->j:I

    .line 66
    .line 67
    invoke-static {p1, p2, p0}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 68
    .line 69
    .line 70
    invoke-static {p1, v0}, Llqe;->o(Landroid/os/Parcel;I)V

    .line 71
    .line 72
    .line 73
    return-void
.end method
