.class public final Lnpi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkl;


# static fields
.field public static final a:Lqge;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    sget-object v0, Lqge;->a:Lxhg;

    .line 2
    .line 3
    const-string v0, "composing_text_consumer"

    .line 4
    .line 5
    invoke-static {v0}, Lqev;->p(Ljava/lang/String;)Lqge;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Lnpi;->a:Lqge;

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)Lqkk;
    .locals 0

    .line 1
    new-instance p0, Lnph;

    .line 2
    .line 3
    invoke-direct {p0}, Lnph;-><init>()V

    .line 4
    .line 5
    .line 6
    return-object p0
.end method

.method public final getModuleDef(Landroid/content/Context;)Lqkv;
    .locals 2

    .line 1
    const-class p0, Lnph;

    .line 2
    .line 3
    sget-object p1, Lqku;->b:Lqku;

    .line 4
    .line 5
    new-instance v0, Lqkt;

    .line 6
    .line 7
    const/16 v1, 0x18

    .line 8
    .line 9
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 10
    .line 11
    .line 12
    sget-object p0, Lnpi;->a:Lqge;

    .line 13
    .line 14
    invoke-virtual {v0, p0}, Lqkt;->a(Lqge;)V

    .line 15
    .line 16
    .line 17
    new-instance p0, Lqkv;

    .line 18
    .line 19
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 20
    .line 21
    .line 22
    return-object p0
.end method
