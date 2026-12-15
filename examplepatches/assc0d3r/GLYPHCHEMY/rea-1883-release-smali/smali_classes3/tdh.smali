.class final Ltdh;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:I

.field final synthetic b:Ltdk;

.field final synthetic c:Ljava/lang/String;

.field final synthetic d:Ltee;

.field final synthetic e:Lj$/time/Instant;

.field final synthetic f:Ljava/util/function/Consumer;


# direct methods
.method public constructor <init>(Ltdk;Ljava/lang/String;Ltee;Lj$/time/Instant;Ljava/util/function/Consumer;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ltdh;->b:Ltdk;

    .line 2
    .line 3
    iput-object p2, p0, Ltdh;->c:Ljava/lang/String;

    .line 4
    .line 5
    iput-object p3, p0, Ltdh;->d:Ltee;

    .line 6
    .line 7
    iput-object p4, p0, Ltdh;->e:Lj$/time/Instant;

    .line 8
    .line 9
    iput-object p5, p0, Ltdh;->f:Ljava/util/function/Consumer;

    .line 10
    .line 11
    const/4 p1, 0x2

    .line 12
    invoke-direct {p0, p1, p6}, Lacws;-><init>(ILacvx;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladci;

    .line 2
    .line 3
    check-cast p2, Lacvx;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object p1, Lactx;->a:Lactx;

    .line 10
    .line 11
    check-cast p0, Ltdh;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Ltdh;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 7

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Ltdh;->a:I

    .line 4
    .line 5
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    if-nez v1, :cond_0

    .line 9
    .line 10
    iget-object v1, p0, Ltdh;->b:Ltdk;

    .line 11
    .line 12
    iget-object v2, p0, Ltdh;->c:Ljava/lang/String;

    .line 13
    .line 14
    iget-object v3, p0, Ltdh;->d:Ltee;

    .line 15
    .line 16
    iget-object v4, p0, Ltdh;->e:Lj$/time/Instant;

    .line 17
    .line 18
    iget-object v5, p0, Ltdh;->f:Ljava/util/function/Consumer;

    .line 19
    .line 20
    const/4 p1, 0x1

    .line 21
    iput p1, p0, Ltdh;->a:I

    .line 22
    .line 23
    move-object v6, p0

    .line 24
    invoke-virtual/range {v1 .. v6}, Ltdk;->a(Ljava/lang/String;Ltee;Lj$/time/Instant;Ljava/util/function/Consumer;Lacvx;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    if-eq p0, v0, :cond_1

    .line 29
    .line 30
    :cond_0
    sget-object v0, Lactx;->a:Lactx;

    .line 31
    .line 32
    :cond_1
    return-object v0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 7

    .line 1
    new-instance v0, Ltdh;

    .line 2
    .line 3
    iget-object v1, p0, Ltdh;->b:Ltdk;

    .line 4
    .line 5
    iget-object v2, p0, Ltdh;->c:Ljava/lang/String;

    .line 6
    .line 7
    iget-object v3, p0, Ltdh;->d:Ltee;

    .line 8
    .line 9
    iget-object v4, p0, Ltdh;->e:Lj$/time/Instant;

    .line 10
    .line 11
    iget-object v5, p0, Ltdh;->f:Ljava/util/function/Consumer;

    .line 12
    .line 13
    move-object v6, p2

    .line 14
    invoke-direct/range {v0 .. v6}, Ltdh;-><init>(Ltdk;Ljava/lang/String;Ltee;Lj$/time/Instant;Ljava/util/function/Consumer;Lacvx;)V

    .line 15
    .line 16
    .line 17
    return-object v0
.end method
