.class public final Lprn;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Landroid/util/Property;


# instance fields
.field public final b:Lqxf;

.field public c:Landroid/view/View;

.field public d:Landroid/view/View;

.field public e:Landroid/view/View;

.field public f:Landroid/animation/Animator;

.field public g:Lbwe;

.field public h:Lbvx;

.field public i:Lprr;

.field public final j:Lacnd;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lprk;

    .line 2
    .line 3
    const-class v1, Ljava/lang/Float;

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lprk;-><init>(Ljava/lang/Class;)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Lprn;->a:Landroid/util/Property;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqxf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p2, p0, Lprn;->b:Lqxf;

    .line 5
    .line 6
    new-instance p2, Lacnd;

    .line 7
    .line 8
    invoke-direct {p2, p1}, Lacnd;-><init>(Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    iput-object p2, p0, Lprn;->j:Lacnd;

    .line 12
    .line 13
    return-void
.end method

.method public static a(Landroid/view/View;I)I
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/view/View;->getBackgroundTintList()Landroid/content/res/ColorStateList;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 10
    .line 11
    .line 12
    move-result p1

    .line 13
    :cond_0
    return p1
.end method


# virtual methods
.method final b()V
    .locals 4

    .line 1
    iget-object v0, p0, Lprn;->c:Landroid/view/View;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iget-object v2, p0, Lprn;->b:Lqxf;

    .line 7
    .line 8
    const/4 v3, 0x1

    .line 9
    invoke-interface {v2, v0, v1, v3}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 10
    .line 11
    .line 12
    iput-object v1, p0, Lprn;->c:Landroid/view/View;

    .line 13
    .line 14
    :cond_0
    iget-object v0, p0, Lprn;->j:Lacnd;

    .line 15
    .line 16
    invoke-virtual {v0}, Lacnd;->d()V

    .line 17
    .line 18
    .line 19
    iget-object v0, p0, Lprn;->f:Landroid/animation/Animator;

    .line 20
    .line 21
    if-eqz v0, :cond_1

    .line 22
    .line 23
    invoke-virtual {v0}, Landroid/animation/Animator;->cancel()V

    .line 24
    .line 25
    .line 26
    iput-object v1, p0, Lprn;->f:Landroid/animation/Animator;

    .line 27
    .line 28
    :cond_1
    iget-object v0, p0, Lprn;->g:Lbwe;

    .line 29
    .line 30
    if-eqz v0, :cond_2

    .line 31
    .line 32
    invoke-virtual {v0}, Lbvz;->d()V

    .line 33
    .line 34
    .line 35
    iput-object v1, p0, Lprn;->g:Lbwe;

    .line 36
    .line 37
    :cond_2
    iput-object v1, p0, Lprn;->d:Landroid/view/View;

    .line 38
    .line 39
    iput-object v1, p0, Lprn;->e:Landroid/view/View;

    .line 40
    .line 41
    return-void
.end method
