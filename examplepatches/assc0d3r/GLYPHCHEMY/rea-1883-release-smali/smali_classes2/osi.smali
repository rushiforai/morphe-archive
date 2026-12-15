.class public final synthetic Losi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Supplier;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Losk;

.field public final synthetic b:Ljava/lang/String;

.field public final synthetic c:Lwyx;

.field public final synthetic d:Landroid/view/inputmethod/EditorInfo;

.field public final synthetic e:Lyxf;

.field public final synthetic f:Landroid/content/Context;

.field public final synthetic g:Lrmc;

.field public final synthetic h:Lote;


# direct methods
.method public synthetic constructor <init>(Losk;Ljava/lang/String;Lwyx;Landroid/view/inputmethod/EditorInfo;Lyxf;Landroid/content/Context;Lrmc;Lote;I)V
    .locals 0

    .line 1
    iput p9, p0, Losi;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Losi;->a:Losk;

    .line 7
    .line 8
    iput-object p2, p0, Losi;->b:Ljava/lang/String;

    .line 9
    .line 10
    iput-object p3, p0, Losi;->c:Lwyx;

    .line 11
    .line 12
    iput-object p4, p0, Losi;->d:Landroid/view/inputmethod/EditorInfo;

    .line 13
    .line 14
    iput-object p5, p0, Losi;->e:Lyxf;

    .line 15
    .line 16
    iput-object p6, p0, Losi;->f:Landroid/content/Context;

    .line 17
    .line 18
    iput-object p7, p0, Losi;->g:Lrmc;

    .line 19
    .line 20
    iput-object p8, p0, Losi;->h:Lote;

    .line 21
    .line 22
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 10

    .line 1
    iget v0, p0, Losi;->$cid:I

    .line 2
    .line 3
    iget-object v1, p0, Losi;->a:Losk;

    .line 4
    .line 5
    iget-object v9, p0, Losi;->h:Lote;

    .line 6
    .line 7
    iget-object v8, p0, Losi;->g:Lrmc;

    .line 8
    .line 9
    iget-object v7, p0, Losi;->f:Landroid/content/Context;

    .line 10
    .line 11
    iget-object v6, p0, Losi;->e:Lyxf;

    .line 12
    .line 13
    iget-object v5, p0, Losi;->d:Landroid/view/inputmethod/EditorInfo;

    .line 14
    .line 15
    iget-object v4, p0, Losi;->c:Lwyx;

    .line 16
    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    iget-object v2, v1, Losk;->b:Lotg;

    .line 20
    .line 21
    iget-object v3, p0, Losi;->b:Ljava/lang/String;

    .line 22
    .line 23
    invoke-interface/range {v2 .. v9}, Lotg;->f(Ljava/lang/String;Lwyx;Landroid/view/inputmethod/EditorInfo;Lyxf;Landroid/content/Context;Lrmc;Lote;)Lycb;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    goto :goto_0

    .line 28
    :cond_0
    iget-object v2, v1, Losk;->c:Lotg;

    .line 29
    .line 30
    iget-object v3, p0, Losi;->b:Ljava/lang/String;

    .line 31
    .line 32
    invoke-interface/range {v2 .. v9}, Lotg;->f(Ljava/lang/String;Lwyx;Landroid/view/inputmethod/EditorInfo;Lyxf;Landroid/content/Context;Lrmc;Lote;)Lycb;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    :goto_0
    return-object p0
.end method
