.class public final synthetic Lwc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field public final synthetic a:Lwk;

.field public final synthetic b:Ladco;

.field public final synthetic c:Lwe;

.field public final synthetic d:Lwu;

.field public final synthetic e:J


# direct methods
.method public synthetic constructor <init>(Lwk;Ladco;Lwe;Lwu;J)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lwc;->a:Lwk;

    .line 5
    .line 6
    iput-object p2, p0, Lwc;->b:Ladco;

    .line 7
    .line 8
    iput-object p3, p0, Lwc;->c:Lwe;

    .line 9
    .line 10
    iput-object p4, p0, Lwc;->d:Lwu;

    .line 11
    .line 12
    iput-wide p5, p0, Lwc;->e:J

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 9

    .line 1
    check-cast p1, Ljava/lang/Throwable;

    .line 2
    .line 3
    instance-of v0, p1, Lamf;

    .line 4
    .line 5
    iget-object v6, p0, Lwc;->c:Lwe;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    move-object v0, p1

    .line 10
    check-cast v0, Lamf;

    .line 11
    .line 12
    iget v0, v0, Lamf;->a:I

    .line 13
    .line 14
    const/4 v8, 0x3

    .line 15
    if-ne v0, v8, :cond_0

    .line 16
    .line 17
    iget-wide v4, p0, Lwc;->e:J

    .line 18
    .line 19
    iget-object v3, p0, Lwc;->d:Lwu;

    .line 20
    .line 21
    iget-object v2, p0, Lwc;->a:Lwk;

    .line 22
    .line 23
    iget-object p0, v2, Lwk;->f:Laalt;

    .line 24
    .line 25
    iget-object p0, p0, Laalt;->b:Ljava/lang/Object;

    .line 26
    .line 27
    new-instance v1, Lwg;

    .line 28
    .line 29
    const/4 v7, 0x0

    .line 30
    invoke-direct/range {v1 .. v7}, Lwg;-><init>(Lwk;Lwu;JLwe;Lacvx;)V

    .line 31
    .line 32
    .line 33
    const/4 p1, 0x0

    .line 34
    const/4 v0, 0x0

    .line 35
    invoke-static {p0, p1, v0, v1, v8}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    iget-object p0, p0, Lwc;->b:Ladco;

    .line 40
    .line 41
    iget-object v0, v6, Lwe;->d:Ladby;

    .line 42
    .line 43
    invoke-static {p0, v0, p1}, Ljz;->F(Ladco;Ladby;Ljava/lang/Throwable;)V

    .line 44
    .line 45
    .line 46
    :goto_0
    sget-object p0, Lactx;->a:Lactx;

    .line 47
    .line 48
    return-object p0
.end method
