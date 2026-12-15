.class public final Laaql;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Laaxb;)V
    .locals 0

    .line 9
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Laaql;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Labql;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iget-object p1, p1, Labql;->a:Ljava/lang/Object;

    .line 5
    .line 6
    iput-object p1, p0, Laaql;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final synthetic a()Labjf;
    .locals 1

    .line 1
    iget-object p0, p0, Laaql;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Laawz;

    .line 4
    .line 5
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const-string v0, "build(...)"

    .line 10
    .line 11
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    check-cast p0, Labjf;

    .line 15
    .line 16
    return-object p0
.end method

.method public final synthetic b(Laegx;Ljava/lang/Object;)V
    .locals 1

    .line 1
    const-string v0, "extension"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "value"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Laaql;->a:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast p0, Laaxb;

    .line 14
    .line 15
    invoke-virtual {p0, p1, p2}, Laaxb;->h(Laegx;Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    return-void
.end method
