.class public final Leos;
.super Llog;
.source "PG"


# static fields
.field public static final CREATOR:Landroid/os/Parcelable$Creator;


# instance fields
.field public final a:Lwyx;

.field public final b:I

.field public final c:Leop;

.field public final d:Ljava/lang/Integer;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lenv;

    .line 2
    .line 3
    const/16 v1, 0x13

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lenv;-><init>(I)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Leos;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Ljava/util/List;ILeop;Ljava/lang/Integer;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Llog;-><init>()V

    .line 2
    .line 3
    .line 4
    const-string v0, "messages cannot be null"

    .line 5
    .line 6
    invoke-static {p1, v0}, Lwcs;->bB(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 7
    .line 8
    .line 9
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    xor-int/lit8 v0, v0, 0x1

    .line 14
    .line 15
    const-string v1, "messages cannot be empty"

    .line 16
    .line 17
    invoke-static {v0, v1}, Lwcs;->bi(ZLjava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    invoke-static {p1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    iput-object p1, p0, Leos;->a:Lwyx;

    .line 25
    .line 26
    iput p2, p0, Leos;->b:I

    .line 27
    .line 28
    iput-object p3, p0, Leos;->c:Leop;

    .line 29
    .line 30
    iput-object p4, p0, Leos;->d:Ljava/lang/Integer;

    .line 31
    .line 32
    return-void
.end method


# virtual methods
.method public final writeToParcel(Landroid/os/Parcel;I)V
    .locals 3

    .line 1
    iget-object v0, p0, Leos;->a:Lwyx;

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
    invoke-static {p1, v2, v0}, Llqe;->K(Landroid/os/Parcel;ILjava/util/List;)V

    .line 11
    .line 12
    .line 13
    const/4 v0, 0x2

    .line 14
    iget v2, p0, Leos;->b:I

    .line 15
    .line 16
    invoke-static {p1, v0, v2}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 17
    .line 18
    .line 19
    const/4 v0, 0x3

    .line 20
    iget-object v2, p0, Leos;->c:Leop;

    .line 21
    .line 22
    invoke-static {p1, v0, v2, p2}, Llqe;->F(Landroid/os/Parcel;ILandroid/os/Parcelable;I)V

    .line 23
    .line 24
    .line 25
    const/4 p2, 0x4

    .line 26
    iget-object p0, p0, Leos;->d:Ljava/lang/Integer;

    .line 27
    .line 28
    invoke-static {p1, p2, p0}, Llqe;->C(Landroid/os/Parcel;ILjava/lang/Integer;)V

    .line 29
    .line 30
    .line 31
    invoke-static {p1, v1}, Llqe;->o(Landroid/os/Parcel;I)V

    .line 32
    .line 33
    .line 34
    return-void
.end method
