.class public final Lgon;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lrfc;


# static fields
.field public static final a:Lgol;


# instance fields
.field private final b:Lmrd;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    invoke-static {}, Lgol;->a()Lgok;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-virtual {v0, v1}, Lgok;->c(Z)V

    .line 7
    .line 8
    .line 9
    invoke-virtual {v0, v1}, Lgok;->f(I)V

    .line 10
    .line 11
    .line 12
    const v1, 0x7f0e00f3

    .line 13
    .line 14
    .line 15
    invoke-virtual {v0, v1}, Lgok;->i(I)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {v0}, Lgok;->a()Lgol;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    sput-object v0, Lgon;->a:Lgol;

    .line 23
    .line 24
    return-void
.end method

.method public constructor <init>(Lmrd;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgon;->b:Lmrd;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;)I
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final synthetic b()I
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final bridge synthetic c(Ljava/lang/Object;)I
    .locals 0

    .line 1
    check-cast p1, Lgol;

    .line 2
    .line 3
    const/4 p0, -0x1

    .line 4
    return p0
.end method

.method public final d(Landroid/content/Context;Landroid/view/ViewGroup;I)Lrek;
    .locals 3

    .line 1
    new-instance p3, Lgom;

    .line 2
    .line 3
    invoke-static {p1}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const v1, 0x7f0e00f1

    .line 8
    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    invoke-virtual {v0, v1, p2, v2}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Landroid/view/ViewGroup;

    .line 16
    .line 17
    iget-object p0, p0, Lgon;->b:Lmrd;

    .line 18
    .line 19
    invoke-direct {p3, p1, p2, v0, p0}, Lgom;-><init>(Landroid/content/Context;Landroid/view/ViewGroup;Landroid/view/ViewGroup;Lmrd;)V

    .line 20
    .line 21
    .line 22
    return-object p3
.end method
