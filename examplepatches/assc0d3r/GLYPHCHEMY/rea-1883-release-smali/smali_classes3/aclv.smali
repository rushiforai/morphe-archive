.class public final synthetic Laclv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Laclv;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget p0, p0, Laclv;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    check-cast p1, Landroid/content/Context;

    .line 6
    .line 7
    sget-object p0, Labxg;->a:Ljava/lang/String;

    .line 8
    .line 9
    if-nez p0, :cond_2

    .line 10
    .line 11
    const-class v0, Labxg;

    .line 12
    .line 13
    monitor-enter v0

    .line 14
    :try_start_0
    sget-object p0, Labxg;->a:Ljava/lang/String;

    .line 15
    .line 16
    if-nez p0, :cond_0

    .line 17
    .line 18
    const-string p0, "com.google.android.libraries.surveys"

    .line 19
    .line 20
    invoke-static {p1, p0}, Lvcw;->e(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    sput-object p0, Labxg;->a:Ljava/lang/String;

    .line 25
    .line 26
    :cond_0
    monitor-exit v0

    .line 27
    goto :goto_1

    .line 28
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 29
    throw p0

    .line 30
    :catchall_0
    move-exception p0

    .line 31
    goto :goto_0

    .line 32
    :cond_1
    check-cast p1, Lacmb;

    .line 33
    .line 34
    sget-object p0, Lacmc;->f:Ljava/util/logging/Logger;

    .line 35
    .line 36
    iget-object p0, p1, Lacmb;->a:Labzv;

    .line 37
    .line 38
    :cond_2
    :goto_1
    return-object p0
.end method
