.class public final synthetic Lgsu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lvpx;


# instance fields
.field public final synthetic a:Lwyx;


# direct methods
.method public synthetic constructor <init>(Lwyx;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgsu;->a:Lwyx;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Luci;)V
    .locals 10

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    iget-object v1, p0, Lgsu;->a:Lwyx;

    .line 3
    .line 4
    move-object v2, v1

    .line 5
    check-cast v2, Lxed;

    .line 6
    .line 7
    iget v2, v2, Lxed;->d:I

    .line 8
    .line 9
    if-ge v0, v2, :cond_0

    .line 10
    .line 11
    invoke-interface {v1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    check-cast v1, Lgsw;

    .line 16
    .line 17
    iget-object v3, v1, Lgsw;->a:Ljava/lang/String;

    .line 18
    .line 19
    iget-wide v4, v1, Lgsw;->c:J

    .line 20
    .line 21
    iget-wide v6, v1, Lgsw;->b:J

    .line 22
    .line 23
    iget v1, v1, Lgsw;->d:I

    .line 24
    .line 25
    int-to-long v8, v1

    .line 26
    move-object v2, p1

    .line 27
    invoke-static/range {v2 .. v9}, Lgsv;->c(Luci;Ljava/lang/String;JJJ)V

    .line 28
    .line 29
    .line 30
    add-int/lit8 v0, v0, 0x1

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    return-void
.end method
