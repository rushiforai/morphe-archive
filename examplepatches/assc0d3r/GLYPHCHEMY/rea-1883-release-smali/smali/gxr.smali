.class public final Lgxr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpnn;


# instance fields
.field private final synthetic $cid:I

.field private final a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lgxr;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lgxr;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final synthetic a(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;)Lpnp;
    .locals 9

    .line 1
    iget v0, p0, Lgxr;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    iget-object p0, p0, Lgxr;->a:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast p0, Lluk;

    .line 11
    .line 12
    iget-object v0, p0, Lluk;->c:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast v0, Labuc;

    .line 15
    .line 16
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 17
    .line 18
    move-object v6, v0

    .line 19
    check-cast v6, Llut;

    .line 20
    .line 21
    iget-object v0, p0, Lluk;->a:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast v0, Labuc;

    .line 24
    .line 25
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 26
    .line 27
    move-object v7, v0

    .line 28
    check-cast v7, Llut;

    .line 29
    .line 30
    iget-object p0, p0, Lluk;->b:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast p0, Ljdu;

    .line 33
    .line 34
    invoke-virtual {p0}, Ljdu;->a()Ljdt;

    .line 35
    .line 36
    .line 37
    move-result-object v8

    .line 38
    new-instance v0, Lcom/google/android/apps/inputmethod/libs/search/customsticker/ui/CustomStickerTabKeyboard;

    .line 39
    .line 40
    move-object v1, p1

    .line 41
    move-object v2, p2

    .line 42
    move-object v3, p3

    .line 43
    move-object v4, p4

    .line 44
    move-object v5, p5

    .line 45
    invoke-direct/range {v0 .. v8}, Lcom/google/android/apps/inputmethod/libs/search/customsticker/ui/CustomStickerTabKeyboard;-><init>(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Llut;Llut;Ljdn;)V

    .line 46
    .line 47
    .line 48
    goto :goto_1

    .line 49
    :cond_0
    new-instance p0, Lcom/google/android/apps/inputmethod/libs/expression/keyboard/ExpressionKeyboard;

    .line 50
    .line 51
    invoke-direct/range {p0 .. p5}, Lcom/google/android/apps/inputmethod/libs/expression/keyboard/BaseExpressionKeyboard;-><init>(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;)V

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_1
    new-instance p0, Lcom/google/android/apps/inputmethod/libs/expression/keyboard/QueryableExpressionKeyboard;

    .line 56
    .line 57
    invoke-direct/range {p0 .. p5}, Lcom/google/android/apps/inputmethod/libs/expression/keyboard/BaseExpressionKeyboard;-><init>(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;)V

    .line 58
    .line 59
    .line 60
    :goto_0
    move-object v0, p0

    .line 61
    :goto_1
    return-object v0
.end method
