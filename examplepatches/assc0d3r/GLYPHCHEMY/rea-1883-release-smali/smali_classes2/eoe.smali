.class public final Leoe;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lloi;
.implements Lemp;


# static fields
.field public static final CREATOR:Landroid/os/Parcelable$Creator;


# instance fields
.field public final a:Lwyx;

.field public final b:Lenw;

.field public final c:Leof;

.field public final d:Lwyx;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lenv;

    .line 2
    .line 3
    const/16 v1, 0x8

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lenv;-><init>(I)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Leoe;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Ljava/util/List;Lenw;Leof;Ljava/util/List;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {p1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    iput-object p1, p0, Leoe;->a:Lwyx;

    .line 9
    .line 10
    iput-object p2, p0, Leoe;->b:Lenw;

    .line 11
    .line 12
    iput-object p3, p0, Leoe;->c:Leof;

    .line 13
    .line 14
    if-nez p4, :cond_0

    .line 15
    .line 16
    sget-object p1, Lxed;->a:Lwyx;

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    invoke-static {p4}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    :goto_0
    iput-object p1, p0, Leoe;->d:Lwyx;

    .line 24
    .line 25
    return-void
.end method


# virtual methods
.method public final describeContents()I
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final writeToParcel(Landroid/os/Parcel;I)V
    .locals 3

    .line 1
    iget-object v0, p0, Leoe;->a:Lwyx;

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
    iget-object v2, p0, Leoe;->b:Lenw;

    .line 15
    .line 16
    invoke-static {p1, v0, v2, p2}, Llqe;->F(Landroid/os/Parcel;ILandroid/os/Parcelable;I)V

    .line 17
    .line 18
    .line 19
    const/4 v0, 0x3

    .line 20
    iget-object v2, p0, Leoe;->c:Leof;

    .line 21
    .line 22
    invoke-static {p1, v0, v2, p2}, Llqe;->F(Landroid/os/Parcel;ILandroid/os/Parcelable;I)V

    .line 23
    .line 24
    .line 25
    const/4 p2, 0x4

    .line 26
    iget-object p0, p0, Leoe;->d:Lwyx;

    .line 27
    .line 28
    invoke-static {p1, p2, p0}, Llqe;->K(Landroid/os/Parcel;ILjava/util/List;)V

    .line 29
    .line 30
    .line 31
    invoke-static {p1, v1}, Llqe;->o(Landroid/os/Parcel;I)V

    .line 32
    .line 33
    .line 34
    return-void
.end method
