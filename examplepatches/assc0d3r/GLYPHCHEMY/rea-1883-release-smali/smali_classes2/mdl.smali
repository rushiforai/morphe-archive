.class public final Lmdl;
.super Llog;
.source "PG"


# static fields
.field public static final CREATOR:Landroid/os/Parcelable$Creator;


# instance fields
.field public a:I

.field public b:Ljava/lang/String;

.field public c:Landroid/graphics/Bitmap;

.field public d:Ljava/lang/String;

.field public e:Ljava/lang/String;

.field public f:Ljava/lang/String;

.field public g:Landroid/graphics/Bitmap;

.field public h:Landroid/app/PendingIntent;

.field public i:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Llsr;

    .line 2
    .line 3
    const/16 v1, 0xa

    .line 4
    .line 5
    invoke-direct {v0, v1}, Llsr;-><init>(I)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Lmdl;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 9
    .line 10
    return-void
.end method

.method private constructor <init>()V
    .locals 0

    .line 23
    invoke-direct {p0}, Llog;-><init>()V

    return-void
.end method

.method public constructor <init>(ILjava/lang/String;Landroid/graphics/Bitmap;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Landroid/graphics/Bitmap;Landroid/app/PendingIntent;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Llog;-><init>()V

    .line 2
    .line 3
    .line 4
    iput p1, p0, Lmdl;->a:I

    .line 5
    .line 6
    iput-object p2, p0, Lmdl;->b:Ljava/lang/String;

    .line 7
    .line 8
    iput-object p3, p0, Lmdl;->c:Landroid/graphics/Bitmap;

    .line 9
    .line 10
    iput-object p4, p0, Lmdl;->d:Ljava/lang/String;

    .line 11
    .line 12
    iput-object p5, p0, Lmdl;->e:Ljava/lang/String;

    .line 13
    .line 14
    iput-object p6, p0, Lmdl;->f:Ljava/lang/String;

    .line 15
    .line 16
    iput-object p7, p0, Lmdl;->g:Landroid/graphics/Bitmap;

    .line 17
    .line 18
    iput-object p8, p0, Lmdl;->h:Landroid/app/PendingIntent;

    .line 19
    .line 20
    iput p9, p0, Lmdl;->i:I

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
    instance-of v1, p1, Lmdl;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Lmdl;

    .line 10
    .line 11
    iget v1, p0, Lmdl;->a:I

    .line 12
    .line 13
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    iget v3, p1, Lmdl;->a:I

    .line 18
    .line 19
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    if-eqz v1, :cond_0

    .line 28
    .line 29
    iget-object v1, p0, Lmdl;->b:Ljava/lang/String;

    .line 30
    .line 31
    iget-object v3, p1, Lmdl;->b:Ljava/lang/String;

    .line 32
    .line 33
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    move-result v1

    .line 37
    if-eqz v1, :cond_0

    .line 38
    .line 39
    iget-object v1, p0, Lmdl;->c:Landroid/graphics/Bitmap;

    .line 40
    .line 41
    iget-object v3, p1, Lmdl;->c:Landroid/graphics/Bitmap;

    .line 42
    .line 43
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 44
    .line 45
    .line 46
    move-result v1

    .line 47
    if-eqz v1, :cond_0

    .line 48
    .line 49
    iget-object v1, p0, Lmdl;->d:Ljava/lang/String;

    .line 50
    .line 51
    iget-object v3, p1, Lmdl;->d:Ljava/lang/String;

    .line 52
    .line 53
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 54
    .line 55
    .line 56
    move-result v1

    .line 57
    if-eqz v1, :cond_0

    .line 58
    .line 59
    iget-object v1, p0, Lmdl;->e:Ljava/lang/String;

    .line 60
    .line 61
    iget-object v3, p1, Lmdl;->e:Ljava/lang/String;

    .line 62
    .line 63
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 64
    .line 65
    .line 66
    move-result v1

    .line 67
    if-eqz v1, :cond_0

    .line 68
    .line 69
    iget-object v1, p0, Lmdl;->f:Ljava/lang/String;

    .line 70
    .line 71
    iget-object v3, p1, Lmdl;->f:Ljava/lang/String;

    .line 72
    .line 73
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 74
    .line 75
    .line 76
    move-result v1

    .line 77
    if-eqz v1, :cond_0

    .line 78
    .line 79
    iget-object v1, p0, Lmdl;->g:Landroid/graphics/Bitmap;

    .line 80
    .line 81
    iget-object v3, p1, Lmdl;->g:Landroid/graphics/Bitmap;

    .line 82
    .line 83
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 84
    .line 85
    .line 86
    move-result v1

    .line 87
    if-eqz v1, :cond_0

    .line 88
    .line 89
    iget-object v1, p0, Lmdl;->h:Landroid/app/PendingIntent;

    .line 90
    .line 91
    iget-object v3, p1, Lmdl;->h:Landroid/app/PendingIntent;

    .line 92
    .line 93
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 94
    .line 95
    .line 96
    move-result v1

    .line 97
    if-eqz v1, :cond_0

    .line 98
    .line 99
    iget p0, p0, Lmdl;->i:I

    .line 100
    .line 101
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    iget p1, p1, Lmdl;->i:I

    .line 106
    .line 107
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 108
    .line 109
    .line 110
    move-result-object p1

    .line 111
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 112
    .line 113
    .line 114
    move-result p0

    .line 115
    if-nez p0, :cond_1

    .line 116
    .line 117
    :cond_0
    move v0, v2

    .line 118
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 9

    .line 1
    iget v0, p0, Lmdl;->a:I

    .line 2
    .line 3
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/16 v1, 0x9

    .line 8
    .line 9
    new-array v1, v1, [Ljava/lang/Object;

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    aput-object v0, v1, v2

    .line 13
    .line 14
    iget-object v0, p0, Lmdl;->b:Ljava/lang/String;

    .line 15
    .line 16
    iget-object v2, p0, Lmdl;->c:Landroid/graphics/Bitmap;

    .line 17
    .line 18
    iget-object v3, p0, Lmdl;->d:Ljava/lang/String;

    .line 19
    .line 20
    iget-object v4, p0, Lmdl;->e:Ljava/lang/String;

    .line 21
    .line 22
    iget-object v5, p0, Lmdl;->f:Ljava/lang/String;

    .line 23
    .line 24
    iget-object v6, p0, Lmdl;->g:Landroid/graphics/Bitmap;

    .line 25
    .line 26
    iget-object v7, p0, Lmdl;->h:Landroid/app/PendingIntent;

    .line 27
    .line 28
    iget p0, p0, Lmdl;->i:I

    .line 29
    .line 30
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    const/4 v8, 0x1

    .line 35
    aput-object v0, v1, v8

    .line 36
    .line 37
    const/4 v0, 0x2

    .line 38
    aput-object v2, v1, v0

    .line 39
    .line 40
    const/4 v0, 0x3

    .line 41
    aput-object v3, v1, v0

    .line 42
    .line 43
    const/4 v0, 0x4

    .line 44
    aput-object v4, v1, v0

    .line 45
    .line 46
    const/4 v0, 0x5

    .line 47
    aput-object v5, v1, v0

    .line 48
    .line 49
    const/4 v0, 0x6

    .line 50
    aput-object v6, v1, v0

    .line 51
    .line 52
    const/4 v0, 0x7

    .line 53
    aput-object v7, v1, v0

    .line 54
    .line 55
    const/16 v0, 0x8

    .line 56
    .line 57
    aput-object p0, v1, v0

    .line 58
    .line 59
    invoke-static {v1}, Lj$/util/Objects;->hash([Ljava/lang/Object;)I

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
    iget v2, p0, Lmdl;->a:I

    .line 9
    .line 10
    invoke-static {p1, v1, v2}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 11
    .line 12
    .line 13
    const/4 v1, 0x2

    .line 14
    iget-object v2, p0, Lmdl;->b:Ljava/lang/String;

    .line 15
    .line 16
    invoke-static {p1, v1, v2}, Llqe;->G(Landroid/os/Parcel;ILjava/lang/String;)V

    .line 17
    .line 18
    .line 19
    const/4 v1, 0x3

    .line 20
    iget-object v2, p0, Lmdl;->c:Landroid/graphics/Bitmap;

    .line 21
    .line 22
    invoke-static {p1, v1, v2, p2}, Llqe;->F(Landroid/os/Parcel;ILandroid/os/Parcelable;I)V

    .line 23
    .line 24
    .line 25
    const/4 v1, 0x4

    .line 26
    iget-object v2, p0, Lmdl;->d:Ljava/lang/String;

    .line 27
    .line 28
    invoke-static {p1, v1, v2}, Llqe;->G(Landroid/os/Parcel;ILjava/lang/String;)V

    .line 29
    .line 30
    .line 31
    const/4 v1, 0x5

    .line 32
    iget-object v2, p0, Lmdl;->e:Ljava/lang/String;

    .line 33
    .line 34
    invoke-static {p1, v1, v2}, Llqe;->G(Landroid/os/Parcel;ILjava/lang/String;)V

    .line 35
    .line 36
    .line 37
    const/4 v1, 0x6

    .line 38
    iget-object v2, p0, Lmdl;->g:Landroid/graphics/Bitmap;

    .line 39
    .line 40
    invoke-static {p1, v1, v2, p2}, Llqe;->F(Landroid/os/Parcel;ILandroid/os/Parcelable;I)V

    .line 41
    .line 42
    .line 43
    const/4 v1, 0x7

    .line 44
    iget-object v2, p0, Lmdl;->h:Landroid/app/PendingIntent;

    .line 45
    .line 46
    invoke-static {p1, v1, v2, p2}, Llqe;->F(Landroid/os/Parcel;ILandroid/os/Parcelable;I)V

    .line 47
    .line 48
    .line 49
    const/16 p2, 0x8

    .line 50
    .line 51
    iget-object v1, p0, Lmdl;->f:Ljava/lang/String;

    .line 52
    .line 53
    invoke-static {p1, p2, v1}, Llqe;->G(Landroid/os/Parcel;ILjava/lang/String;)V

    .line 54
    .line 55
    .line 56
    const/16 p2, 0x9

    .line 57
    .line 58
    iget p0, p0, Lmdl;->i:I

    .line 59
    .line 60
    invoke-static {p1, p2, p0}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 61
    .line 62
    .line 63
    invoke-static {p1, v0}, Llqe;->o(Landroid/os/Parcel;I)V

    .line 64
    .line 65
    .line 66
    return-void
.end method
