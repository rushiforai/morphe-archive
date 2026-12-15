.class public final Lmpx;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final synthetic a:I

.field private static final b:Lacbv;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    sget-object v0, Labeh;->a:Labeh;

    .line 2
    .line 3
    sget-object v1, Lacro;->a:Laawt;

    .line 4
    .line 5
    new-instance v1, Lacrn;

    .line 6
    .line 7
    invoke-direct {v1, v0}, Lacrn;-><init>(Laayi;)V

    .line 8
    .line 9
    .line 10
    sget v0, Lacbv;->d:I

    .line 11
    .line 12
    new-instance v0, Lacbs;

    .line 13
    .line 14
    const-string v2, "grpc-status-details-bin"

    .line 15
    .line 16
    invoke-direct {v0, v2, v1}, Lacbs;-><init>(Ljava/lang/String;Lacbt;)V

    .line 17
    .line 18
    .line 19
    sput-object v0, Lmpx;->b:Lacbv;

    .line 20
    .line 21
    return-void
.end method

.method public static a(Lacdg;Lacca;)Labeh;
    .locals 2

    .line 1
    const-string v0, "status"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lwcs;->bB(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    if-eqz p1, :cond_1

    .line 7
    .line 8
    sget-object v0, Lmpx;->b:Lacbv;

    .line 9
    .line 10
    invoke-virtual {p1, v0}, Lacca;->b(Lacbv;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    check-cast p1, Labeh;

    .line 15
    .line 16
    if-eqz p1, :cond_1

    .line 17
    .line 18
    iget-object p0, p0, Lacdg;->o:Lacdd;

    .line 19
    .line 20
    iget p0, p0, Lacdd;->r:I

    .line 21
    .line 22
    iget v0, p1, Labeh;->b:I

    .line 23
    .line 24
    if-ne p0, v0, :cond_0

    .line 25
    .line 26
    const/4 p0, 0x1

    .line 27
    goto :goto_0

    .line 28
    :cond_0
    const/4 p0, 0x0

    .line 29
    :goto_0
    const-string v0, "com.google.rpc.Status code must match gRPC status code"

    .line 30
    .line 31
    invoke-static {p0, v0}, Lwcs;->bi(ZLjava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    goto :goto_1

    .line 35
    :cond_1
    sget-object p1, Labeh;->a:Labeh;

    .line 36
    .line 37
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    iget-object v0, p0, Lacdg;->o:Lacdd;

    .line 42
    .line 43
    iget v0, v0, Lacdd;->r:I

    .line 44
    .line 45
    invoke-virtual {p1}, Laawz;->O()V

    .line 46
    .line 47
    .line 48
    iget-object v1, p1, Laawz;->b:Laaxe;

    .line 49
    .line 50
    check-cast v1, Labeh;

    .line 51
    .line 52
    iput v0, v1, Labeh;->b:I

    .line 53
    .line 54
    iget-object p0, p0, Lacdg;->p:Ljava/lang/String;

    .line 55
    .line 56
    if-eqz p0, :cond_2

    .line 57
    .line 58
    invoke-virtual {p1}, Laawz;->O()V

    .line 59
    .line 60
    .line 61
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 62
    .line 63
    check-cast v0, Labeh;

    .line 64
    .line 65
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    iput-object p0, v0, Labeh;->c:Ljava/lang/String;

    .line 69
    .line 70
    :cond_2
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    move-object p1, p0

    .line 75
    check-cast p1, Labeh;

    .line 76
    .line 77
    :goto_1
    return-object p1
.end method
