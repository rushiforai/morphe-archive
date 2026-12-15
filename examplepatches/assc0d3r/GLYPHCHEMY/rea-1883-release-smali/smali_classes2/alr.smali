.class public final synthetic Lalr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbdk;


# instance fields
.field public final synthetic a:Lals;

.field public final synthetic b:Ljava/util/concurrent/Executor;

.field public final synthetic c:Lamm;

.field public final synthetic d:Landroid/graphics/Matrix;

.field public final synthetic e:Lamm;

.field public final synthetic f:Landroid/graphics/Rect;

.field public final synthetic g:Lall;


# direct methods
.method public synthetic constructor <init>(Lals;Ljava/util/concurrent/Executor;Lamm;Landroid/graphics/Matrix;Lamm;Landroid/graphics/Rect;Lall;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lalr;->a:Lals;

    .line 5
    .line 6
    iput-object p2, p0, Lalr;->b:Ljava/util/concurrent/Executor;

    .line 7
    .line 8
    iput-object p3, p0, Lalr;->c:Lamm;

    .line 9
    .line 10
    iput-object p4, p0, Lalr;->d:Landroid/graphics/Matrix;

    .line 11
    .line 12
    iput-object p5, p0, Lalr;->e:Lamm;

    .line 13
    .line 14
    iput-object p6, p0, Lalr;->f:Landroid/graphics/Rect;

    .line 15
    .line 16
    iput-object p7, p0, Lalr;->g:Lall;

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final a(Lbdi;)Ljava/lang/Object;
    .locals 8

    .line 1
    iget-object v0, p0, Lalr;->a:Lals;

    .line 2
    .line 3
    iget-object v1, p0, Lalr;->b:Ljava/util/concurrent/Executor;

    .line 4
    .line 5
    iget-object v2, p0, Lalr;->c:Lamm;

    .line 6
    .line 7
    iget-object v3, p0, Lalr;->d:Landroid/graphics/Matrix;

    .line 8
    .line 9
    iget-object v4, p0, Lalr;->e:Lamm;

    .line 10
    .line 11
    iget-object v5, p0, Lalr;->f:Landroid/graphics/Rect;

    .line 12
    .line 13
    iget-object v6, p0, Lalr;->g:Lall;

    .line 14
    .line 15
    move-object v7, p1

    .line 16
    invoke-virtual/range {v0 .. v7}, Lals;->c(Ljava/util/concurrent/Executor;Lamm;Landroid/graphics/Matrix;Lamm;Landroid/graphics/Rect;Lall;Lbdi;)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    return-object p0
.end method
