.class public final Ljiq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Loju;


# static fields
.field public static final a:Lojs;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    invoke-static {}, Lojs;->a()Lojq;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const v1, 0x7f140421

    .line 6
    .line 7
    .line 8
    invoke-virtual {v0, v1}, Lojq;->e(I)V

    .line 9
    .line 10
    .line 11
    sget-object v1, Lqge;->f:Lqge;

    .line 12
    .line 13
    invoke-static {v1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    iput-object v1, v0, Lojq;->a:Lwyx;

    .line 18
    .line 19
    sget-object v1, Lqge;->f:Lqge;

    .line 20
    .line 21
    invoke-virtual {v0, v1}, Lojq;->b(Lqge;)V

    .line 22
    .line 23
    .line 24
    const v1, 0x7f080522

    .line 25
    .line 26
    .line 27
    invoke-virtual {v0, v1}, Lojq;->c(I)V

    .line 28
    .line 29
    .line 30
    const-class v1, Lcom/google/android/apps/inputmethod/libs/expression/extension/IEmoticonExtension;

    .line 31
    .line 32
    iput-object v1, v0, Lojq;->c:Ljava/lang/Class;

    .line 33
    .line 34
    const/4 v1, 0x1

    .line 35
    invoke-virtual {v0, v1}, Lojq;->f(Z)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {v0}, Lojq;->a()Lojs;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    sput-object v0, Ljiq;->a:Lojs;

    .line 43
    .line 44
    return-void
.end method


# virtual methods
.method public final a(Landroid/content/Context;Lqhw;Landroid/view/inputmethod/EditorInfo;Z)Lwrk;
    .locals 0

    .line 1
    invoke-static {p1, p3}, Lojo;->b(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    sget-object p1, Ljiq;->a:Lojs;

    .line 6
    .line 7
    new-instance p2, Lojq;

    .line 8
    .line 9
    invoke-direct {p2, p1}, Lojq;-><init>(Lojs;)V

    .line 10
    .line 11
    .line 12
    if-eqz p0, :cond_0

    .line 13
    .line 14
    sget-object p0, Lojr;->a:Lojr;

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    sget-object p0, Lojr;->b:Lojr;

    .line 18
    .line 19
    :goto_0
    iput-object p0, p2, Lojq;->b:Lojr;

    .line 20
    .line 21
    invoke-virtual {p2}, Lojq;->a()Lojs;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    invoke-static {p0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    return-object p0
.end method
