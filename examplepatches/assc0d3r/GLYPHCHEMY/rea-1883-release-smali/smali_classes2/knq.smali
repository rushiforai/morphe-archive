.class public final synthetic Lknq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Lkns;

.field public final synthetic b:Landroid/content/Context;

.field public final synthetic c:Lqxf;

.field public final synthetic d:Z

.field public final synthetic e:Ljava/lang/String;

.field public final synthetic f:Z


# direct methods
.method public synthetic constructor <init>(Lkns;Landroid/content/Context;Lqxf;ZLjava/lang/String;Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lknq;->a:Lkns;

    .line 5
    .line 6
    iput-object p2, p0, Lknq;->b:Landroid/content/Context;

    .line 7
    .line 8
    iput-object p3, p0, Lknq;->c:Lqxf;

    .line 9
    .line 10
    iput-boolean p4, p0, Lknq;->d:Z

    .line 11
    .line 12
    iput-object p5, p0, Lknq;->e:Ljava/lang/String;

    .line 13
    .line 14
    iput-boolean p6, p0, Lknq;->f:Z

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 6

    .line 1
    iget-object v0, p0, Lknq;->a:Lkns;

    .line 2
    .line 3
    iget-object v1, p0, Lknq;->b:Landroid/content/Context;

    .line 4
    .line 5
    iget-object v2, p0, Lknq;->c:Lqxf;

    .line 6
    .line 7
    iget-boolean v3, p0, Lknq;->d:Z

    .line 8
    .line 9
    iget-object v4, p0, Lknq;->e:Ljava/lang/String;

    .line 10
    .line 11
    iget-boolean v5, p0, Lknq;->f:Z

    .line 12
    .line 13
    invoke-virtual/range {v0 .. v5}, Lkns;->d(Landroid/content/Context;Lqxf;ZLjava/lang/String;Z)V

    .line 14
    .line 15
    .line 16
    return-void
.end method
