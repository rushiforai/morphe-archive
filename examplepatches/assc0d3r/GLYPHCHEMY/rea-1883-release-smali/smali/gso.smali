.class public final synthetic Lgso;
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
    iput-object p1, p0, Lgso;->a:Lwyx;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Luci;)V
    .locals 11

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    iget-object v1, p0, Lgso;->a:Lwyx;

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
    check-cast v1, Lgss;

    .line 16
    .line 17
    iget-object v3, v1, Lgss;->a:Ljava/lang/String;

    .line 18
    .line 19
    iget-object v4, v1, Lgss;->b:Ljava/lang/String;

    .line 20
    .line 21
    iget-wide v5, v1, Lgss;->d:J

    .line 22
    .line 23
    iget-wide v7, v1, Lgss;->c:J

    .line 24
    .line 25
    iget v1, v1, Lgss;->e:I

    .line 26
    .line 27
    int-to-long v9, v1

    .line 28
    move-object v2, p1

    .line 29
    invoke-static/range {v2 .. v10}, Lgsq;->e(Luci;Ljava/lang/String;Ljava/lang/String;JJJ)V

    .line 30
    .line 31
    .line 32
    add-int/lit8 v0, v0, 0x1

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    return-void
.end method
