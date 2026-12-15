.class public final Ldmt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbvw;
.implements Lbvx;


# static fields
.field public static final synthetic a:[Laczx;


# instance fields
.field public final b:Ldmy;

.field public final c:Lacze;

.field public final d:Lbwc;

.field public final e:Lbwe;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    const/4 v0, 0x1

    .line 2
    new-array v0, v0, [Laczx;

    .line 3
    .line 4
    new-instance v1, Lacyp;

    .line 5
    .line 6
    const-string v2, "overlapZOrderOnTop"

    .line 7
    .line 8
    const-string v3, "getOverlapZOrderOnTop$third_party_java_android_app_personalcontext_java_com_android_personalcontext_ace_client_clientsdk_compat_compat()Z"

    .line 9
    .line 10
    const-class v4, Ldmt;

    .line 11
    .line 12
    invoke-direct {v1, v4, v2, v3}, Lacyp;-><init>(Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    const/4 v2, 0x0

    .line 16
    aput-object v1, v0, v2

    .line 17
    .line 18
    sput-object v0, Ldmt;->a:[Laczx;

    .line 19
    .line 20
    return-void
.end method

.method public constructor <init>(Ldmy;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ldmt;->b:Ldmy;

    .line 5
    .line 6
    sget-object p1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 7
    .line 8
    new-instance v0, Ldmu;

    .line 9
    .line 10
    const/4 v1, 0x1

    .line 11
    invoke-direct {v0, p0, v1}, Ldmu;-><init>(Ljava/lang/Object;I)V

    .line 12
    .line 13
    .line 14
    new-instance v1, Ldna;

    .line 15
    .line 16
    invoke-direct {v1, p1, v0}, Ldna;-><init>(Ljava/lang/Object;Lacxs;)V

    .line 17
    .line 18
    .line 19
    iput-object v1, p0, Ldmt;->c:Lacze;

    .line 20
    .line 21
    new-instance p1, Lbwc;

    .line 22
    .line 23
    const/high16 v0, 0x3f800000    # 1.0f

    .line 24
    .line 25
    invoke-direct {p1, v0}, Lbwc;-><init>(F)V

    .line 26
    .line 27
    .line 28
    iput-object p1, p0, Ldmt;->d:Lbwc;

    .line 29
    .line 30
    new-instance v1, Lbwe;

    .line 31
    .line 32
    invoke-direct {v1, p1}, Lbwe;-><init>(Lbwc;)V

    .line 33
    .line 34
    .line 35
    const/4 p1, 0x0

    .line 36
    iput p1, v1, Lbvz;->s:F

    .line 37
    .line 38
    iput v0, v1, Lbvz;->r:F

    .line 39
    .line 40
    const/high16 p1, 0x3b800000    # 0.00390625f

    .line 41
    .line 42
    invoke-virtual {v1, p1}, Lbvz;->n(F)V

    .line 43
    .line 44
    .line 45
    new-instance p1, Lbwf;

    .line 46
    .line 47
    invoke-direct {p1}, Lbwf;-><init>()V

    .line 48
    .line 49
    .line 50
    const/high16 v0, 0x43480000    # 200.0f

    .line 51
    .line 52
    invoke-virtual {p1, v0}, Lbwf;->e(F)V

    .line 53
    .line 54
    .line 55
    iput-object p1, v1, Lbwe;->t:Lbwf;

    .line 56
    .line 57
    invoke-virtual {v1, p0}, Lbvz;->m(Lbvx;)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {v1, p0}, Lbvz;->l(Lbvw;)V

    .line 61
    .line 62
    .line 63
    iput-object v1, p0, Ldmt;->e:Lbwe;

    .line 64
    .line 65
    return-void
.end method


# virtual methods
.method public final a(Lbvz;ZFF)V
    .locals 0

    .line 1
    iget-object p1, p0, Ldmt;->b:Ldmy;

    .line 2
    .line 3
    iget-object p2, p1, Ldmy;->n:Ldms;

    .line 4
    .line 5
    invoke-virtual {p2}, Ldms;->d()Z

    .line 6
    .line 7
    .line 8
    move-result p2

    .line 9
    invoke-virtual {p1}, Ldmy;->g()Ldoe;

    .line 10
    .line 11
    .line 12
    move-result-object p4

    .line 13
    invoke-virtual {p0, p4, p2}, Ldmt;->e(Ldoe;Z)Z

    .line 14
    .line 15
    .line 16
    move-result p4

    .line 17
    invoke-virtual {p1}, Ldmy;->g()Ldoe;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    invoke-virtual {p0, p1, p2}, Ldmt;->f(Ldoe;Z)Z

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    const/4 p2, 0x1

    .line 26
    if-eq p2, p4, :cond_0

    .line 27
    .line 28
    const/4 p4, 0x0

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    const/high16 p4, 0x3f800000    # 1.0f

    .line 31
    .line 32
    :goto_0
    if-nez p1, :cond_1

    .line 33
    .line 34
    cmpg-float p1, p3, p4

    .line 35
    .line 36
    if-nez p1, :cond_1

    .line 37
    .line 38
    invoke-virtual {p0, p2}, Ldmt;->d(Z)V

    .line 39
    .line 40
    .line 41
    :cond_1
    return-void
.end method

.method public final b(Lbvz;F)V
    .locals 0

    .line 1
    iget-object p1, p0, Ldmt;->d:Lbwc;

    .line 2
    .line 3
    iget p1, p1, Lbwc;->a:F

    .line 4
    .line 5
    iget-object p0, p0, Ldmt;->b:Ldmy;

    .line 6
    .line 7
    invoke-virtual {p0}, Ldmy;->invalidate()V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final c()V
    .locals 3

    .line 1
    iget-object v0, p0, Ldmt;->b:Ldmy;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/view/View;->isAttachedToWindow()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_2

    .line 8
    .line 9
    iget-object v1, v0, Ldmy;->n:Ldms;

    .line 10
    .line 11
    invoke-virtual {v1}, Ldms;->d()Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    invoke-virtual {v0}, Ldmy;->g()Ldoe;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    invoke-virtual {p0, v2, v1}, Ldmt;->e(Ldoe;Z)Z

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    invoke-virtual {v0}, Ldmy;->g()Ldoe;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    invoke-virtual {p0, v0, v1}, Ldmt;->f(Ldoe;Z)Z

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    const/4 v1, 0x1

    .line 32
    if-eq v1, v2, :cond_0

    .line 33
    .line 34
    const/4 v1, 0x0

    .line 35
    goto :goto_0

    .line 36
    :cond_0
    const/high16 v1, 0x3f800000    # 1.0f

    .line 37
    .line 38
    :goto_0
    if-eqz v0, :cond_1

    .line 39
    .line 40
    const/4 v0, 0x0

    .line 41
    invoke-virtual {p0, v0}, Ldmt;->d(Z)V

    .line 42
    .line 43
    .line 44
    :cond_1
    iget-object p0, p0, Ldmt;->e:Lbwe;

    .line 45
    .line 46
    invoke-virtual {p0, v1}, Lbwe;->p(F)V

    .line 47
    .line 48
    .line 49
    goto :goto_1

    .line 50
    :cond_2
    new-instance v1, Lbrm;

    .line 51
    .line 52
    const/4 v2, 0x3

    .line 53
    invoke-direct {v1, v0, p0, v2}, Lbrm;-><init>(Landroid/view/View;Ljava/lang/Object;I)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {v0, v1}, Landroid/view/View;->addOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 57
    .line 58
    .line 59
    :goto_1
    return-void
.end method

.method public final d(Z)V
    .locals 2

    .line 1
    sget-object v0, Ldmt;->a:[Laczx;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    aget-object v0, v0, v1

    .line 5
    .line 6
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    iget-object p0, p0, Ldmt;->c:Lacze;

    .line 11
    .line 12
    invoke-interface {p0, v0, p1}, Lacze;->b(Laczx;Ljava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final e(Ldoe;Z)Z
    .locals 2

    .line 1
    instance-of v0, p1, Ldob;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_2

    .line 5
    .line 6
    instance-of p1, p1, Ldoa;

    .line 7
    .line 8
    if-eqz p1, :cond_0

    .line 9
    .line 10
    iget-object p1, p0, Ldmt;->b:Ldmy;

    .line 11
    .line 12
    invoke-virtual {p1}, Ldmy;->r()Z

    .line 13
    .line 14
    .line 15
    move-result p1

    .line 16
    if-nez p1, :cond_2

    .line 17
    .line 18
    :cond_0
    iget-object p0, p0, Ldmt;->b:Ldmy;

    .line 19
    .line 20
    invoke-virtual {p0}, Ldmy;->f()Ldnf;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    instance-of p0, p0, Ldnd;

    .line 25
    .line 26
    const/4 p1, 0x0

    .line 27
    if-eqz p0, :cond_1

    .line 28
    .line 29
    if-nez p2, :cond_2

    .line 30
    .line 31
    :cond_1
    move v1, p1

    .line 32
    :cond_2
    return v1
.end method

.method public final f(Ldoe;Z)Z
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2}, Ldmt;->e(Ldoe;Z)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    if-nez p2, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x1

    .line 12
    :goto_0
    return p0
.end method
