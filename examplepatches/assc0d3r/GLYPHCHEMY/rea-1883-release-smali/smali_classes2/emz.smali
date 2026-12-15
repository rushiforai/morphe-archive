.class public final Lemz;
.super Llog;
.source "PG"


# static fields
.field public static final CREATOR:Landroid/os/Parcelable$Creator;


# instance fields
.field public final a:Lemn;

.field public final b:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lenv;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, v1}, Lenv;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lemz;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lemn;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Llog;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lemz;->a:Lemn;

    .line 5
    .line 6
    iput p2, p0, Lemz;->b:I

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final writeToParcel(Landroid/os/Parcel;I)V
    .locals 3

    .line 1
    iget-object v0, p0, Lemz;->a:Lemn;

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
    const/4 p2, 0x2

    .line 14
    iget p0, p0, Lemz;->b:I

    .line 15
    .line 16
    invoke-static {p1, p2, p0}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 17
    .line 18
    .line 19
    invoke-static {p1, v1}, Llqe;->o(Landroid/os/Parcel;I)V

    .line 20
    .line 21
    .line 22
    return-void
.end method
