.class public final Lmjb;
.super Llog;
.source "PG"


# static fields
.field public static final CREATOR:Landroid/os/Parcelable$Creator;


# instance fields
.field public final a:Z

.field public final b:Z

.field public final c:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lmis;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, v1}, Lmis;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lmjb;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(ZZI)V
    .locals 0

    .line 1
    invoke-direct {p0}, Llog;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-boolean p1, p0, Lmjb;->a:Z

    .line 5
    .line 6
    iput-boolean p2, p0, Lmjb;->b:Z

    .line 7
    .line 8
    iput p3, p0, Lmjb;->c:I

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final writeToParcel(Landroid/os/Parcel;I)V
    .locals 2

    .line 1
    const/16 p2, 0x4f45

    .line 2
    .line 3
    invoke-static {p1, p2}, Llqe;->n(Landroid/os/Parcel;I)I

    .line 4
    .line 5
    .line 6
    move-result p2

    .line 7
    const/4 v0, 0x2

    .line 8
    iget-boolean v1, p0, Lmjb;->a:Z

    .line 9
    .line 10
    invoke-static {p1, v0, v1}, Llqe;->p(Landroid/os/Parcel;IZ)V

    .line 11
    .line 12
    .line 13
    const/4 v0, 0x3

    .line 14
    iget-boolean v1, p0, Lmjb;->b:Z

    .line 15
    .line 16
    invoke-static {p1, v0, v1}, Llqe;->p(Landroid/os/Parcel;IZ)V

    .line 17
    .line 18
    .line 19
    const/4 v0, 0x4

    .line 20
    iget p0, p0, Lmjb;->c:I

    .line 21
    .line 22
    invoke-static {p1, v0, p0}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 23
    .line 24
    .line 25
    invoke-static {p1, p2}, Llqe;->o(Landroid/os/Parcel;I)V

    .line 26
    .line 27
    .line 28
    return-void
.end method
