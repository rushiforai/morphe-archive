.class public final Llfa;
.super Llog;
.source "PG"


# static fields
.field public static final CREATOR:Landroid/os/Parcelable$Creator;


# instance fields
.field public final a:Llfc;

.field public final b:Ljava/lang/String;

.field public final c:Ljava/util/List;

.field public final d:Ljava/util/List;

.field public final e:Ljava/util/List;

.field public final f:Ljava/util/List;

.field public final g:I

.field public final h:Ljava/lang/String;

.field public final i:Z

.field public final j:[B

.field public final k:Ljava/lang/String;

.field public final l:Z

.field public final m:Landroid/net/Network;

.field public final n:Z

.field public final o:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Leow;

    .line 2
    .line 3
    const/16 v1, 0x14

    .line 4
    .line 5
    invoke-direct {v0, v1}, Leow;-><init>(I)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Llfa;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Llfc;Ljava/lang/String;Ljava/util/List;Ljava/util/List;Ljava/util/List;Ljava/util/List;ILjava/lang/String;Z[BLjava/lang/String;ZLandroid/net/Network;ZI)V
    .locals 0

    .line 1
    invoke-direct {p0}, Llog;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Llfa;->a:Llfc;

    .line 5
    .line 6
    iput-object p2, p0, Llfa;->b:Ljava/lang/String;

    .line 7
    .line 8
    iput-object p3, p0, Llfa;->c:Ljava/util/List;

    .line 9
    .line 10
    iput-object p4, p0, Llfa;->d:Ljava/util/List;

    .line 11
    .line 12
    iput-object p5, p0, Llfa;->e:Ljava/util/List;

    .line 13
    .line 14
    iput-object p6, p0, Llfa;->f:Ljava/util/List;

    .line 15
    .line 16
    iput p7, p0, Llfa;->g:I

    .line 17
    .line 18
    iput-object p8, p0, Llfa;->h:Ljava/lang/String;

    .line 19
    .line 20
    iput-boolean p9, p0, Llfa;->i:Z

    .line 21
    .line 22
    iput-object p10, p0, Llfa;->j:[B

    .line 23
    .line 24
    iput-object p11, p0, Llfa;->k:Ljava/lang/String;

    .line 25
    .line 26
    iput-boolean p12, p0, Llfa;->l:Z

    .line 27
    .line 28
    iput-object p13, p0, Llfa;->m:Landroid/net/Network;

    .line 29
    .line 30
    iput-boolean p14, p0, Llfa;->n:Z

    .line 31
    .line 32
    iput p15, p0, Llfa;->o:I

    .line 33
    .line 34
    return-void
.end method

.method public static a()Llez;
    .locals 2

    .line 1
    new-instance v0, Llez;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-byte v1, v0, Llez;->h:B

    .line 7
    .line 8
    or-int/lit8 v1, v1, 0x2

    .line 9
    .line 10
    int-to-byte v1, v1

    .line 11
    iput-byte v1, v0, Llez;->h:B

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-virtual {v0, v1}, Llez;->c(I)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0, v1}, Llez;->d(Z)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {v0, v1}, Llez;->e(Z)V

    .line 21
    .line 22
    .line 23
    const/4 v1, 0x1

    .line 24
    iput v1, v0, Llez;->g:I

    .line 25
    .line 26
    iget-byte v1, v0, Llez;->h:B

    .line 27
    .line 28
    or-int/lit8 v1, v1, 0x10

    .line 29
    .line 30
    int-to-byte v1, v1

    .line 31
    iput-byte v1, v0, Llez;->h:B

    .line 32
    .line 33
    return-object v0
.end method


# virtual methods
.method public final writeToParcel(Landroid/os/Parcel;I)V
    .locals 3

    .line 1
    iget-object v0, p0, Llfa;->a:Llfc;

    .line 2
    .line 3
    const/16 v1, 0x4f45

    .line 4
    .line 5
    invoke-static {p1, v1}, Llqe;->n(Landroid/os/Parcel;I)I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const/4 v2, 0x1

    .line 10
    invoke-static {p1, v2, v0, p2}, Llqe;->F(Landroid/os/Parcel;ILandroid/os/Parcelable;I)V

    .line 11
    .line 12
    .line 13
    const/4 v0, 0x2

    .line 14
    iget-object v2, p0, Llfa;->b:Ljava/lang/String;

    .line 15
    .line 16
    invoke-static {p1, v0, v2}, Llqe;->G(Landroid/os/Parcel;ILjava/lang/String;)V

    .line 17
    .line 18
    .line 19
    const/4 v0, 0x3

    .line 20
    iget-object v2, p0, Llfa;->c:Ljava/util/List;

    .line 21
    .line 22
    invoke-static {p1, v0, v2}, Llqe;->I(Landroid/os/Parcel;ILjava/util/List;)V

    .line 23
    .line 24
    .line 25
    const/4 v0, 0x4

    .line 26
    iget-object v2, p0, Llfa;->d:Ljava/util/List;

    .line 27
    .line 28
    invoke-static {p1, v0, v2}, Llqe;->I(Landroid/os/Parcel;ILjava/util/List;)V

    .line 29
    .line 30
    .line 31
    const/4 v0, 0x5

    .line 32
    iget-object v2, p0, Llfa;->e:Ljava/util/List;

    .line 33
    .line 34
    invoke-static {p1, v0, v2}, Llqe;->I(Landroid/os/Parcel;ILjava/util/List;)V

    .line 35
    .line 36
    .line 37
    const/4 v0, 0x6

    .line 38
    iget-object v2, p0, Llfa;->f:Ljava/util/List;

    .line 39
    .line 40
    invoke-static {p1, v0, v2}, Llqe;->I(Landroid/os/Parcel;ILjava/util/List;)V

    .line 41
    .line 42
    .line 43
    const/4 v0, 0x7

    .line 44
    iget v2, p0, Llfa;->g:I

    .line 45
    .line 46
    invoke-static {p1, v0, v2}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 47
    .line 48
    .line 49
    const/16 v0, 0x8

    .line 50
    .line 51
    iget-object v2, p0, Llfa;->h:Ljava/lang/String;

    .line 52
    .line 53
    invoke-static {p1, v0, v2}, Llqe;->G(Landroid/os/Parcel;ILjava/lang/String;)V

    .line 54
    .line 55
    .line 56
    const/16 v0, 0x9

    .line 57
    .line 58
    iget-boolean v2, p0, Llfa;->i:Z

    .line 59
    .line 60
    invoke-static {p1, v0, v2}, Llqe;->p(Landroid/os/Parcel;IZ)V

    .line 61
    .line 62
    .line 63
    const/16 v0, 0xa

    .line 64
    .line 65
    iget-object v2, p0, Llfa;->j:[B

    .line 66
    .line 67
    invoke-static {p1, v0, v2}, Llqe;->x(Landroid/os/Parcel;I[B)V

    .line 68
    .line 69
    .line 70
    const/16 v0, 0xb

    .line 71
    .line 72
    iget-object v2, p0, Llfa;->k:Ljava/lang/String;

    .line 73
    .line 74
    invoke-static {p1, v0, v2}, Llqe;->G(Landroid/os/Parcel;ILjava/lang/String;)V

    .line 75
    .line 76
    .line 77
    const/16 v0, 0xc

    .line 78
    .line 79
    iget-boolean v2, p0, Llfa;->l:Z

    .line 80
    .line 81
    invoke-static {p1, v0, v2}, Llqe;->p(Landroid/os/Parcel;IZ)V

    .line 82
    .line 83
    .line 84
    const/16 v0, 0xd

    .line 85
    .line 86
    iget-object v2, p0, Llfa;->m:Landroid/net/Network;

    .line 87
    .line 88
    invoke-static {p1, v0, v2, p2}, Llqe;->F(Landroid/os/Parcel;ILandroid/os/Parcelable;I)V

    .line 89
    .line 90
    .line 91
    const/16 p2, 0xe

    .line 92
    .line 93
    iget-boolean v0, p0, Llfa;->n:Z

    .line 94
    .line 95
    invoke-static {p1, p2, v0}, Llqe;->p(Landroid/os/Parcel;IZ)V

    .line 96
    .line 97
    .line 98
    const/16 p2, 0xf

    .line 99
    .line 100
    iget p0, p0, Llfa;->o:I

    .line 101
    .line 102
    invoke-static {p1, p2, p0}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 103
    .line 104
    .line 105
    invoke-static {p1, v1}, Llqe;->o(Landroid/os/Parcel;I)V

    .line 106
    .line 107
    .line 108
    return-void
.end method
