.class public final Llnz;
.super Llog;
.source "PG"


# static fields
.field public static final CREATOR:Landroid/os/Parcelable$Creator;


# instance fields
.field final a:I

.field final b:Landroid/os/IBinder;

.field public final c:Llhx;

.field public final d:Z

.field public final e:Z


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Llff;

    .line 2
    .line 3
    const/16 v1, 0x14

    .line 4
    .line 5
    invoke-direct {v0, v1}, Llff;-><init>(I)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Llnz;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(ILandroid/os/IBinder;Llhx;ZZ)V
    .locals 0

    .line 1
    invoke-direct {p0}, Llog;-><init>()V

    .line 2
    .line 3
    .line 4
    iput p1, p0, Llnz;->a:I

    .line 5
    .line 6
    iput-object p2, p0, Llnz;->b:Landroid/os/IBinder;

    .line 7
    .line 8
    iput-object p3, p0, Llnz;->c:Llhx;

    .line 9
    .line 10
    iput-boolean p4, p0, Llnz;->d:Z

    .line 11
    .line 12
    iput-boolean p5, p0, Llnz;->e:Z

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a()Llnl;
    .locals 2

    .line 1
    iget-object p0, p0, Llnz;->b:Landroid/os/IBinder;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const-string v0, "com.google.android.gms.common.internal.IAccountAccessor"

    .line 8
    .line 9
    invoke-interface {p0, v0}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    instance-of v1, v0, Llnl;

    .line 14
    .line 15
    if-eqz v1, :cond_1

    .line 16
    .line 17
    move-object p0, v0

    .line 18
    check-cast p0, Llnl;

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_1
    new-instance v0, Llnl;

    .line 22
    .line 23
    invoke-direct {v0, p0}, Llnl;-><init>(Landroid/os/IBinder;)V

    .line 24
    .line 25
    .line 26
    move-object p0, v0

    .line 27
    :goto_0
    return-object p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_1

    .line 3
    .line 4
    const/4 v1, 0x1

    .line 5
    if-eq p0, p1, :cond_0

    .line 6
    .line 7
    instance-of v2, p1, Llnz;

    .line 8
    .line 9
    if-eqz v2, :cond_1

    .line 10
    .line 11
    check-cast p1, Llnz;

    .line 12
    .line 13
    iget-object v2, p0, Llnz;->c:Llhx;

    .line 14
    .line 15
    iget-object v3, p1, Llnz;->c:Llhx;

    .line 16
    .line 17
    invoke-virtual {v2, v3}, Llhx;->equals(Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    if-eqz v2, :cond_1

    .line 22
    .line 23
    invoke-virtual {p0}, Llnz;->a()Llnl;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    invoke-virtual {p1}, Llnz;->a()Llnl;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    if-eqz p0, :cond_1

    .line 36
    .line 37
    :cond_0
    move v0, v1

    .line 38
    :cond_1
    return v0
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
    iget v2, p0, Llnz;->a:I

    .line 9
    .line 10
    invoke-static {p1, v1, v2}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 11
    .line 12
    .line 13
    const/4 v1, 0x2

    .line 14
    iget-object v2, p0, Llnz;->b:Landroid/os/IBinder;

    .line 15
    .line 16
    invoke-static {p1, v1, v2}, Llqe;->A(Landroid/os/Parcel;ILandroid/os/IBinder;)V

    .line 17
    .line 18
    .line 19
    const/4 v1, 0x3

    .line 20
    iget-object v2, p0, Llnz;->c:Llhx;

    .line 21
    .line 22
    invoke-static {p1, v1, v2, p2}, Llqe;->F(Landroid/os/Parcel;ILandroid/os/Parcelable;I)V

    .line 23
    .line 24
    .line 25
    const/4 p2, 0x4

    .line 26
    iget-boolean v1, p0, Llnz;->d:Z

    .line 27
    .line 28
    invoke-static {p1, p2, v1}, Llqe;->p(Landroid/os/Parcel;IZ)V

    .line 29
    .line 30
    .line 31
    const/4 p2, 0x5

    .line 32
    iget-boolean p0, p0, Llnz;->e:Z

    .line 33
    .line 34
    invoke-static {p1, p2, p0}, Llqe;->p(Landroid/os/Parcel;IZ)V

    .line 35
    .line 36
    .line 37
    invoke-static {p1, v0}, Llqe;->o(Landroid/os/Parcel;I)V

    .line 38
    .line 39
    .line 40
    return-void
.end method
