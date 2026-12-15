.class public final Lqdq;
.super Lqdm;
.source "PG"


# instance fields
.field private final c:Ljava/lang/Class;


# direct methods
.method public constructor <init>(Ljava/lang/Class;)V
    .locals 1

    const/4 v0, 0x0

    .line 16
    invoke-direct {p0, v0}, Lqdm;-><init>(Ljava/lang/Object;)V

    iput-object p1, p0, Lqdq;->c:Ljava/lang/Class;

    return-void
.end method

.method public constructor <init>(Ljava/lang/Enum;)V
    .locals 1

    .line 1
    invoke-direct {p0, p1}, Lqdm;-><init>(Ljava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1}, Ljava/lang/Enum;->getDeclaringClass()Ljava/lang/Class;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    const-string v0, "getDeclaringClass(...)"

    .line 9
    .line 10
    invoke-static {p1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    iput-object p1, p0, Lqdq;->c:Ljava/lang/Class;

    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Landroid/content/Context;Ljava/lang/String;Lwsg;)Ljava/lang/Object;
    .locals 3

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const-string p1, "attrValue"

    .line 4
    .line 5
    invoke-static {p1}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object p0, p0, Lqdq;->c:Ljava/lang/Class;

    .line 9
    .line 10
    invoke-static {p2, p0}, Lskk;->a(Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Enum;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    if-nez p0, :cond_1

    .line 15
    .line 16
    sget-object p1, Lqdy;->a:Lxhg;

    .line 17
    .line 18
    sget-object p3, Lood;->a:Lood;

    .line 19
    .line 20
    invoke-virtual {p1, p3}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    const/16 p3, 0x13e

    .line 25
    .line 26
    const-string v0, "AbstractTemplateBuilder.kt"

    .line 27
    .line 28
    const-string v1, "com/google/android/libraries/inputmethod/metadata/AbstractTemplateBuilder$EnumAttributeWrapper"

    .line 29
    .line 30
    const-string v2, "stringToValue"

    .line 31
    .line 32
    invoke-interface {p1, v1, v2, p3, v0}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    check-cast p1, Lxhd;

    .line 37
    .line 38
    const-string p3, "Invalid enum attribute: %s"

    .line 39
    .line 40
    invoke-interface {p1, p3, p2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 41
    .line 42
    .line 43
    :cond_1
    return-object p0
.end method
