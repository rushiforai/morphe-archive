.class public final Lenc;
.super Lemk;
.source "PG"

# interfaces
.implements Lene;


# direct methods
.method public constructor <init>(Landroid/os/IBinder;)V
    .locals 1

    .line 1
    const-string v0, "com.google.android.apps.aicore.aidl.ICancellationCallback"

    .line 2
    .line 3
    invoke-direct {p0, p1, v0}, Lemk;-><init>(Landroid/os/IBinder;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final e()V
    .locals 2

    .line 1
    const/4 v0, 0x2

    .line 2
    invoke-virtual {p0}, Lemk;->a()Landroid/os/Parcel;

    .line 3
    .line 4
    .line 5
    move-result-object v1

    .line 6
    invoke-virtual {p0, v0, v1}, Lemk;->D(ILandroid/os/Parcel;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method
