.class public final Lmcu;
.super Llog;
.source "PG"


# static fields
.field public static final CREATOR:Landroid/os/Parcelable$Creator;


# instance fields
.field public a:[Lmdv;

.field public b:Landroid/graphics/Bitmap;

.field public c:Landroid/graphics/Bitmap;

.field public d:[Lmdy;

.field public e:Lmcv;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Llsf;

    .line 2
    .line 3
    const/16 v1, 0x11

    .line 4
    .line 5
    invoke-direct {v0, v1}, Llsf;-><init>(I)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Lmcu;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 9
    .line 10
    return-void
.end method

.method private constructor <init>()V
    .locals 0

    .line 15
    invoke-direct {p0}, Llog;-><init>()V

    return-void
.end method

.method public constructor <init>([Lmdv;Landroid/graphics/Bitmap;Landroid/graphics/Bitmap;[Lmdy;Lmcv;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Llog;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmcu;->a:[Lmdv;

    .line 5
    .line 6
    iput-object p2, p0, Lmcu;->b:Landroid/graphics/Bitmap;

    .line 7
    .line 8
    iput-object p3, p0, Lmcu;->c:Landroid/graphics/Bitmap;

    .line 9
    .line 10
    iput-object p4, p0, Lmcu;->d:[Lmdy;

    .line 11
    .line 12
    iput-object p5, p0, Lmcu;->e:Lmcv;

    .line 13
    .line 14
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
    instance-of v1, p1, Lmcu;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Lmcu;

    .line 10
    .line 11
    iget-object v1, p0, Lmcu;->a:[Lmdv;

    .line 12
    .line 13
    iget-object v3, p1, Lmcu;->a:[Lmdv;

    .line 14
    .line 15
    invoke-static {v1, v3}, Ljava/util/Arrays;->equals([Ljava/lang/Object;[Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    iget-object v1, p0, Lmcu;->b:Landroid/graphics/Bitmap;

    .line 22
    .line 23
    iget-object v3, p1, Lmcu;->b:Landroid/graphics/Bitmap;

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
    iget-object v1, p0, Lmcu;->c:Landroid/graphics/Bitmap;

    .line 32
    .line 33
    iget-object v3, p1, Lmcu;->c:Landroid/graphics/Bitmap;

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
    iget-object v1, p0, Lmcu;->d:[Lmdy;

    .line 42
    .line 43
    iget-object v3, p1, Lmcu;->d:[Lmdy;

    .line 44
    .line 45
    invoke-static {v1, v3}, Ljava/util/Arrays;->equals([Ljava/lang/Object;[Ljava/lang/Object;)Z

    .line 46
    .line 47
    .line 48
    move-result v1

    .line 49
    if-eqz v1, :cond_0

    .line 50
    .line 51
    iget-object p0, p0, Lmcu;->e:Lmcv;

    .line 52
    .line 53
    iget-object p1, p1, Lmcu;->e:Lmcv;

    .line 54
    .line 55
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 56
    .line 57
    .line 58
    move-result p0

    .line 59
    if-nez p0, :cond_1

    .line 60
    .line 61
    :cond_0
    move v0, v2

    .line 62
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 5

    .line 1
    iget-object v0, p0, Lmcu;->a:[Lmdv;

    .line 2
    .line 3
    invoke-static {v0}, Ljava/util/Arrays;->hashCode([Ljava/lang/Object;)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const/4 v1, 0x5

    .line 12
    new-array v1, v1, [Ljava/lang/Object;

    .line 13
    .line 14
    const/4 v2, 0x0

    .line 15
    aput-object v0, v1, v2

    .line 16
    .line 17
    iget-object v0, p0, Lmcu;->b:Landroid/graphics/Bitmap;

    .line 18
    .line 19
    iget-object v2, p0, Lmcu;->c:Landroid/graphics/Bitmap;

    .line 20
    .line 21
    iget-object v3, p0, Lmcu;->d:[Lmdy;

    .line 22
    .line 23
    invoke-static {v3}, Ljava/util/Arrays;->hashCode([Ljava/lang/Object;)I

    .line 24
    .line 25
    .line 26
    move-result v3

    .line 27
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    const/4 v4, 0x3

    .line 32
    aput-object v3, v1, v4

    .line 33
    .line 34
    iget-object p0, p0, Lmcu;->e:Lmcv;

    .line 35
    .line 36
    const/4 v3, 0x1

    .line 37
    aput-object v0, v1, v3

    .line 38
    .line 39
    const/4 v0, 0x2

    .line 40
    aput-object v2, v1, v0

    .line 41
    .line 42
    const/4 v0, 0x4

    .line 43
    aput-object p0, v1, v0

    .line 44
    .line 45
    invoke-static {v1}, Lj$/util/Objects;->hash([Ljava/lang/Object;)I

    .line 46
    .line 47
    .line 48
    move-result p0

    .line 49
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
    iget-object v2, p0, Lmcu;->a:[Lmdv;

    .line 9
    .line 10
    invoke-static {p1, v1, v2, p2}, Llqe;->J(Landroid/os/Parcel;I[Landroid/os/Parcelable;I)V

    .line 11
    .line 12
    .line 13
    const/4 v1, 0x2

    .line 14
    iget-object v2, p0, Lmcu;->b:Landroid/graphics/Bitmap;

    .line 15
    .line 16
    invoke-static {p1, v1, v2, p2}, Llqe;->F(Landroid/os/Parcel;ILandroid/os/Parcelable;I)V

    .line 17
    .line 18
    .line 19
    const/4 v1, 0x3

    .line 20
    iget-object v2, p0, Lmcu;->c:Landroid/graphics/Bitmap;

    .line 21
    .line 22
    invoke-static {p1, v1, v2, p2}, Llqe;->F(Landroid/os/Parcel;ILandroid/os/Parcelable;I)V

    .line 23
    .line 24
    .line 25
    const/4 v1, 0x4

    .line 26
    iget-object v2, p0, Lmcu;->d:[Lmdy;

    .line 27
    .line 28
    invoke-static {p1, v1, v2, p2}, Llqe;->J(Landroid/os/Parcel;I[Landroid/os/Parcelable;I)V

    .line 29
    .line 30
    .line 31
    const/4 v1, 0x5

    .line 32
    iget-object p0, p0, Lmcu;->e:Lmcv;

    .line 33
    .line 34
    invoke-static {p1, v1, p0, p2}, Llqe;->F(Landroid/os/Parcel;ILandroid/os/Parcelable;I)V

    .line 35
    .line 36
    .line 37
    invoke-static {p1, v0}, Llqe;->o(Landroid/os/Parcel;I)V

    .line 38
    .line 39
    .line 40
    return-void
.end method
