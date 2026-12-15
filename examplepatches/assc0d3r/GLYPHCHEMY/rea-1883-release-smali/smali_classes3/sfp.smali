.class public final Lsfp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Llcs;


# static fields
.field public static final CREATOR:Landroid/os/Parcelable$Creator;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lmis;

    .line 2
    .line 3
    const/16 v1, 0x14

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lmis;-><init>(I)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Lsfp;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Landroid/os/Bundle;Ljava/lang/String;Llct;)Ljava/lang/Object;
    .locals 0

    .line 1
    const-string p0, "result"

    .line 2
    .line 3
    invoke-static {p1, p0, p3}, Lqev;->I(Landroid/os/Bundle;Ljava/lang/String;Llct;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final b(Landroid/os/Parcel;Llct;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-static {p1, p2}, Lqev;->J(Landroid/os/Parcel;Llct;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final c(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Object;Llct;)V
    .locals 0

    .line 1
    const-string p0, "result"

    .line 2
    .line 3
    invoke-static {p1, p0, p3, p4}, Lqev;->K(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Object;Llct;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final d(Landroid/os/Parcel;Ljava/lang/Object;Llct;I)V
    .locals 0

    .line 1
    invoke-static {p1, p2, p3, p4}, Lqev;->L(Landroid/os/Parcel;Ljava/lang/Object;Llct;I)V

    .line 2
    .line 3
    .line 4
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
    .locals 0

    .line 1
    return-void
.end method
