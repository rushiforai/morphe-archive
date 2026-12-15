.class public final Lvqv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/os/Parcelable;


# static fields
.field public static final CREATOR:Landroid/os/Parcelable$Creator;


# instance fields
.field public final a:Ljava/lang/String;

.field public final b:Labfp;

.field public final c:Labge;

.field public final d:Ljava/lang/String;

.field public final e:J

.field public final f:Lwyx;

.field private final g:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Ltsr;

    .line 2
    .line 3
    const/16 v1, 0x9

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ltsr;-><init>(I)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Lvqv;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Landroid/os/Parcel;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    iput-object v0, p0, Lvqv;->a:Ljava/lang/String;

    .line 9
    .line 10
    invoke-virtual {p1}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    iput-object v0, p0, Lvqv;->g:Ljava/lang/String;

    .line 15
    .line 16
    invoke-virtual {p1}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    iput-object v0, p0, Lvqv;->d:Ljava/lang/String;

    .line 21
    .line 22
    invoke-virtual {p1}, Landroid/os/Parcel;->readLong()J

    .line 23
    .line 24
    .line 25
    move-result-wide v0

    .line 26
    iput-wide v0, p0, Lvqv;->e:J

    .line 27
    .line 28
    sget-object v0, Lxed;->a:Lwyx;

    .line 29
    .line 30
    iput-object v0, p0, Lvqv;->f:Lwyx;

    .line 31
    .line 32
    invoke-virtual {p1, v0}, Landroid/os/Parcel;->readStringList(Ljava/util/List;)V

    .line 33
    .line 34
    .line 35
    sget-object v0, Labfp;->a:Labfp;

    .line 36
    .line 37
    sget-object v1, Laawt;->a:Laawt;

    .line 38
    .line 39
    invoke-static {p1, v0, v1}, Lzzb;->a(Landroid/os/Parcel;Laayi;Laawt;)Laayi;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    check-cast v0, Labfp;

    .line 44
    .line 45
    iput-object v0, p0, Lvqv;->b:Labfp;

    .line 46
    .line 47
    sget-object v0, Labge;->a:Labge;

    .line 48
    .line 49
    invoke-static {p1, v0, v1}, Lzzb;->a(Landroid/os/Parcel;Laayi;Laawt;)Laayi;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    check-cast p1, Labge;

    .line 54
    .line 55
    iput-object p1, p0, Lvqv;->c:Labge;

    .line 56
    .line 57
    return-void
.end method

.method public constructor <init>(Ljava/lang/String;Ljava/lang/String;JLabge;Labfp;Ljava/lang/String;Lwyx;)V
    .locals 0

    .line 58
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lvqv;->a:Ljava/lang/String;

    iput-object p2, p0, Lvqv;->g:Ljava/lang/String;

    iput-wide p3, p0, Lvqv;->e:J

    iput-object p7, p0, Lvqv;->d:Ljava/lang/String;

    iput-object p8, p0, Lvqv;->f:Lwyx;

    iput-object p6, p0, Lvqv;->b:Labfp;

    iput-object p5, p0, Lvqv;->c:Labge;

    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lvqv;->c:Labge;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Labge;->b:Ljava/lang/String;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x0

    .line 9
    :goto_0
    return-object p0
.end method

.method public final b()V
    .locals 0

    .line 1
    iget-object p0, p0, Lvqv;->b:Labfp;

    .line 2
    .line 3
    invoke-static {p0}, Lvrk;->l(Labfp;)Z

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final describeContents()I
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final writeToParcel(Landroid/os/Parcel;I)V
    .locals 2

    .line 1
    iget-object p2, p0, Lvqv;->a:Ljava/lang/String;

    .line 2
    .line 3
    invoke-virtual {p1, p2}, Landroid/os/Parcel;->writeString(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p2, p0, Lvqv;->g:Ljava/lang/String;

    .line 7
    .line 8
    invoke-virtual {p1, p2}, Landroid/os/Parcel;->writeString(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iget-object p2, p0, Lvqv;->d:Ljava/lang/String;

    .line 12
    .line 13
    invoke-virtual {p1, p2}, Landroid/os/Parcel;->writeString(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    iget-wide v0, p0, Lvqv;->e:J

    .line 17
    .line 18
    invoke-virtual {p1, v0, v1}, Landroid/os/Parcel;->writeLong(J)V

    .line 19
    .line 20
    .line 21
    iget-object p2, p0, Lvqv;->f:Lwyx;

    .line 22
    .line 23
    invoke-virtual {p1, p2}, Landroid/os/Parcel;->writeStringList(Ljava/util/List;)V

    .line 24
    .line 25
    .line 26
    iget-object p2, p0, Lvqv;->b:Labfp;

    .line 27
    .line 28
    invoke-static {p1, p2}, Lzzb;->b(Landroid/os/Parcel;Laayi;)V

    .line 29
    .line 30
    .line 31
    iget-object p0, p0, Lvqv;->c:Labge;

    .line 32
    .line 33
    invoke-static {p1, p0}, Lzzb;->b(Landroid/os/Parcel;Laayi;)V

    .line 34
    .line 35
    .line 36
    return-void
.end method
