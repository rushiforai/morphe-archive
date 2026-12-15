.class public final synthetic Lqwu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/ViewTreeObserver$OnPreDrawListener;


# instance fields
.field public final synthetic a:Lqxa;

.field public final synthetic b:Landroid/view/View;

.field public final synthetic c:Landroid/graphics/Rect;

.field public final synthetic d:Lqwy;

.field public final synthetic e:Lwex;


# direct methods
.method public synthetic constructor <init>(Lqxa;Landroid/view/View;Landroid/graphics/Rect;Lwex;Lqwy;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqwu;->a:Lqxa;

    .line 5
    .line 6
    iput-object p2, p0, Lqwu;->b:Landroid/view/View;

    .line 7
    .line 8
    iput-object p3, p0, Lqwu;->c:Landroid/graphics/Rect;

    .line 9
    .line 10
    iput-object p4, p0, Lqwu;->e:Lwex;

    .line 11
    .line 12
    iput-object p5, p0, Lqwu;->d:Lqwy;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final onPreDraw()Z
    .locals 3

    .line 1
    iget-object v0, p0, Lqwu;->b:Landroid/view/View;

    .line 2
    .line 3
    iget-object v1, p0, Lqwu;->c:Landroid/graphics/Rect;

    .line 4
    .line 5
    invoke-static {v0, v1}, Ltrw;->H(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lqwu;->a:Lqxa;

    .line 9
    .line 10
    iget-object v2, p0, Lqwu;->e:Lwex;

    .line 11
    .line 12
    iget-object p0, p0, Lqwu;->d:Lqwy;

    .line 13
    .line 14
    invoke-virtual {v0, v2, v1, p0}, Lqxa;->U(Lwex;Landroid/graphics/Rect;Lqwy;)V

    .line 15
    .line 16
    .line 17
    const/4 p0, 0x1

    .line 18
    return p0
.end method
