.class public final Laape;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Object;

.field public final b:Ljava/lang/Object;

.field public final c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Laavh;)V
    .locals 1

    .line 21
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iget-object v0, p1, Laavh;->b:Ljava/lang/Object;

    iput-object v0, p0, Laape;->a:Ljava/lang/Object;

    iget-object v0, p1, Laavh;->a:Ljava/lang/Object;

    iput-object v0, p0, Laape;->b:Ljava/lang/Object;

    iget-object p1, p1, Laavh;->c:Ljava/lang/Object;

    iput-object p1, p0, Laape;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/lang/String;Ljava/lang/reflect/Field;Labqz;)V
    .locals 1

    .line 1
    const-string v0, "name"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "field"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Laape;->a:Ljava/lang/Object;

    .line 15
    .line 16
    iput-object p2, p0, Laape;->c:Ljava/lang/Object;

    .line 17
    .line 18
    iput-object p3, p0, Laape;->b:Ljava/lang/Object;

    .line 19
    .line 20
    return-void
.end method
