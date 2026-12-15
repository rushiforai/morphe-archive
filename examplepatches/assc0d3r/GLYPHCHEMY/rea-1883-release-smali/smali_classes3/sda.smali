.class public final Lsda;
.super Lscd;
.source "PG"


# static fields
.field public static final a:Lznc;

.field public static final b:Lxaf;

.field public static final c:Lwsg;

.field public static final d:Lwrg;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    sget-object v0, Lznc;->a:Lznc;

    .line 2
    .line 3
    sput-object v0, Lsda;->a:Lznc;

    .line 4
    .line 5
    sget-object v0, Lznd;->j:Lznd;

    .line 6
    .line 7
    sget-object v1, Lznd;->i:Lznd;

    .line 8
    .line 9
    invoke-static {v0, v1}, Lxaf;->q(Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    sput-object v0, Lsda;->b:Lxaf;

    .line 14
    .line 15
    const/16 v0, 0x2c

    .line 16
    .line 17
    invoke-static {v0}, Lwsg;->b(C)Lwsg;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    sput-object v1, Lsda;->c:Lwsg;

    .line 22
    .line 23
    invoke-static {v0}, Lwrg;->d(C)Lwrg;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sput-object v0, Lsda;->d:Lwrg;

    .line 28
    .line 29
    return-void
.end method


# virtual methods
.method public final b()Lrxn;
    .locals 1

    .line 1
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const-class v0, Lphd;

    .line 6
    .line 7
    invoke-virtual {p0, v0}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lphd;

    .line 12
    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    iget-object p0, p0, Lphd;->a:Lwze;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    sget-object p0, Lxei;->b:Lwze;

    .line 19
    .line 20
    :goto_0
    new-instance v0, Lscz;

    .line 21
    .line 22
    invoke-direct {v0, p0}, Lscz;-><init>(Lwze;)V

    .line 23
    .line 24
    .line 25
    return-object v0
.end method
