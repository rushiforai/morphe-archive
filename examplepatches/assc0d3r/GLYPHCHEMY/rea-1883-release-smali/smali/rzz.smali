.class public final Lrzz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lrde;


# static fields
.field public static final a:Lrzz;

.field private static final b:Lwze;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lrzz;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lrzz;->a:Lrzz;

    .line 7
    .line 8
    sget-object v0, Lxei;->b:Lwze;

    .line 9
    .line 10
    sput-object v0, Lrzz;->b:Lwze;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a([B)Lrdd;
    .locals 2

    .line 1
    new-instance p0, Lsaa;

    .line 2
    .line 3
    invoke-static {}, Laawt;->a()Laawt;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sget-object v1, Lsid;->a:Lsid;

    .line 8
    .line 9
    invoke-static {v1, p1, v0}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    check-cast p1, Lsid;

    .line 14
    .line 15
    const/4 v0, 0x1

    .line 16
    invoke-direct {p0, p1, v0}, Lsaa;-><init>(Laaxe;I)V

    .line 17
    .line 18
    .line 19
    return-object p0
.end method

.method public final b(Laayi;)Lrdd;
    .locals 1

    .line 1
    instance-of p0, p1, Lsid;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    new-instance p0, Lsaa;

    .line 6
    .line 7
    check-cast p1, Lsid;

    .line 8
    .line 9
    const/4 v0, 0x1

    .line 10
    invoke-direct {p0, p1, v0}, Lsaa;-><init>(Laaxe;I)V

    .line 11
    .line 12
    .line 13
    return-object p0

    .line 14
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 15
    .line 16
    const-string p1, "Message is not instance of com.google.android.libraries.inputmethod.userfeaturecache.P13nFeatureProto.ACTThreshold"

    .line 17
    .line 18
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    throw p0
.end method

.method public final c(Ljava/lang/String;)Laayc;
    .locals 0

    .line 1
    sget-object p0, Lrzz;->b:Lwze;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Laayc;

    .line 8
    .line 9
    return-object p0
.end method

.method public final d()Ljava/util/Collection;
    .locals 0

    .line 1
    sget-object p0, Lrzz;->b:Lwze;

    .line 2
    .line 3
    invoke-virtual {p0}, Lwze;->f()Lxaf;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
