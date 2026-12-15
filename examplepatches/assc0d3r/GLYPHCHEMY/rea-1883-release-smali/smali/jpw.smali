.class public final Ljpw;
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
    const v1, 0x7f14042e

    .line 6
    .line 7
    .line 8
    invoke-virtual {v0, v1}, Lojq;->e(I)V

    .line 9
    .line 10
    .line 11
    sget-object v1, Lhab;->a:Lqge;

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
    sget-object v1, Lhab;->a:Lqge;

    .line 20
    .line 21
    invoke-virtual {v0, v1}, Lojq;->b(Lqge;)V

    .line 22
    .line 23
    .line 24
    const v1, 0x7f080524

    .line 25
    .line 26
    .line 27
    invoke-virtual {v0, v1}, Lojq;->c(I)V

    .line 28
    .line 29
    .line 30
    const-class v1, Lcom/google/android/apps/inputmethod/libs/expression/extension/RichSymbolExtension;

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
    sput-object v0, Ljpw;->a:Lojs;

    .line 43
    .line 44
    return-void
.end method


# virtual methods
.method public final a(Landroid/content/Context;Lqhw;Landroid/view/inputmethod/EditorInfo;Z)Lwrk;
    .locals 0

    .line 1
    sget-object p0, Ljpw;->a:Lojs;

    .line 2
    .line 3
    invoke-static {p0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
