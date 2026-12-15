.class public final Leoa;
.super Llog;
.source "PG"

# interfaces
.implements Lemp;


# static fields
.field public static final CREATOR:Landroid/os/Parcelable$Creator;


# instance fields
.field public final a:Ljava/util/List;

.field public final b:Landroid/os/ParcelFileDescriptor;

.field public final c:I

.field public final d:Z

.field public final e:Ljava/lang/String;

.field private final f:Leni;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lenv;

    .line 2
    .line 3
    const/4 v1, 0x6

    .line 4
    invoke-direct {v0, v1}, Lenv;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Leoa;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Ljava/util/List;Landroid/os/ParcelFileDescriptor;ILandroid/os/IBinder;ZLjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Llog;-><init>()V

    .line 2
    .line 3
    .line 4
    if-nez p1, :cond_0

    .line 5
    .line 6
    sget-object p1, Lxed;->a:Lwyx;

    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    invoke-static {p1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    :goto_0
    iput-object p1, p0, Leoa;->a:Ljava/util/List;

    .line 14
    .line 15
    iput-object p2, p0, Leoa;->b:Landroid/os/ParcelFileDescriptor;

    .line 16
    .line 17
    if-nez p4, :cond_1

    .line 18
    .line 19
    const/4 p1, 0x0

    .line 20
    goto :goto_1

    .line 21
    :cond_1
    const-string p1, "com.google.android.apps.aicore.aidl.IInferenceStateCallback"

    .line 22
    .line 23
    invoke-interface {p4, p1}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    instance-of p2, p1, Leni;

    .line 28
    .line 29
    if-eqz p2, :cond_2

    .line 30
    .line 31
    check-cast p1, Leni;

    .line 32
    .line 33
    goto :goto_1

    .line 34
    :cond_2
    new-instance p1, Leni;

    .line 35
    .line 36
    invoke-direct {p1, p4}, Leni;-><init>(Landroid/os/IBinder;)V

    .line 37
    .line 38
    .line 39
    :goto_1
    iput-object p1, p0, Leoa;->f:Leni;

    .line 40
    .line 41
    iput-boolean p5, p0, Leoa;->d:Z

    .line 42
    .line 43
    iput p3, p0, Leoa;->c:I

    .line 44
    .line 45
    iput-object p6, p0, Leoa;->e:Ljava/lang/String;

    .line 46
    .line 47
    return-void
.end method


# virtual methods
.method public final writeToParcel(Landroid/os/Parcel;I)V
    .locals 3

    .line 1
    iget-object v0, p0, Leoa;->a:Ljava/util/List;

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
    iget-object v2, p0, Leoa;->b:Landroid/os/ParcelFileDescriptor;

    .line 15
    .line 16
    invoke-static {p1, v0, v2, p2}, Llqe;->F(Landroid/os/Parcel;ILandroid/os/Parcelable;I)V

    .line 17
    .line 18
    .line 19
    const/4 p2, 0x3

    .line 20
    iget v0, p0, Leoa;->c:I

    .line 21
    .line 22
    invoke-static {p1, p2, v0}, Llqe;->s(Landroid/os/Parcel;II)V

    .line 23
    .line 24
    .line 25
    iget-object p2, p0, Leoa;->f:Leni;

    .line 26
    .line 27
    if-nez p2, :cond_0

    .line 28
    .line 29
    const/4 p2, 0x0

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    iget-object p2, p2, Lemk;->a:Landroid/os/IBinder;

    .line 32
    .line 33
    :goto_0
    const/4 v0, 0x4

    .line 34
    invoke-static {p1, v0, p2}, Llqe;->A(Landroid/os/Parcel;ILandroid/os/IBinder;)V

    .line 35
    .line 36
    .line 37
    const/4 p2, 0x5

    .line 38
    iget-boolean v0, p0, Leoa;->d:Z

    .line 39
    .line 40
    invoke-static {p1, p2, v0}, Llqe;->p(Landroid/os/Parcel;IZ)V

    .line 41
    .line 42
    .line 43
    const/4 p2, 0x6

    .line 44
    iget-object p0, p0, Leoa;->e:Ljava/lang/String;

    .line 45
    .line 46
    invoke-static {p1, p2, p0}, Llqe;->G(Landroid/os/Parcel;ILjava/lang/String;)V

    .line 47
    .line 48
    .line 49
    invoke-static {p1, v1}, Llqe;->o(Landroid/os/Parcel;I)V

    .line 50
    .line 51
    .line 52
    return-void
.end method
