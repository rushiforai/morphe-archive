.class public final Lcjw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lclc;


# instance fields
.field private final a:Ljava/io/File;

.field private final b:Ljava/util/concurrent/Callable;

.field private final c:Lclc;


# direct methods
.method public constructor <init>(Ljava/io/File;Ljava/util/concurrent/Callable;Lclc;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lcjw;->a:Ljava/io/File;

    .line 5
    .line 6
    iput-object p2, p0, Lcjw;->b:Ljava/util/concurrent/Callable;

    .line 7
    .line 8
    iput-object p3, p0, Lcjw;->c:Lclc;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Lqkp;)Lcld;
    .locals 7

    .line 1
    iget-object v0, p1, Lqkp;->e:Ljava/lang/Object;

    .line 2
    .line 3
    new-instance v1, Lcjv;

    .line 4
    .line 5
    iget-object v2, p0, Lcjw;->c:Lclc;

    .line 6
    .line 7
    invoke-interface {v2, p1}, Lclc;->a(Lqkp;)Lcld;

    .line 8
    .line 9
    .line 10
    move-result-object v6

    .line 11
    check-cast v0, Lcla;

    .line 12
    .line 13
    iget v5, v0, Lcla;->b:I

    .line 14
    .line 15
    iget-object p1, p1, Lqkp;->d:Ljava/lang/Object;

    .line 16
    .line 17
    move-object v2, p1

    .line 18
    check-cast v2, Landroid/content/Context;

    .line 19
    .line 20
    iget-object v3, p0, Lcjw;->a:Ljava/io/File;

    .line 21
    .line 22
    iget-object v4, p0, Lcjw;->b:Ljava/util/concurrent/Callable;

    .line 23
    .line 24
    invoke-direct/range {v1 .. v6}, Lcjv;-><init>(Landroid/content/Context;Ljava/io/File;Ljava/util/concurrent/Callable;ILcld;)V

    .line 25
    .line 26
    .line 27
    return-object v1
.end method
