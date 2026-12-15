.class public final synthetic Lhnd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lhnf;


# instance fields
.field public final synthetic a:Lhnh;

.field public final synthetic b:Lwyx;

.field public final synthetic c:Ljava/lang/String;

.field public final synthetic d:Landroid/view/inputmethod/EditorInfo;

.field public final synthetic e:Lyxf;

.field public final synthetic f:Landroid/content/Context;

.field public final synthetic g:Lrmc;


# direct methods
.method public synthetic constructor <init>(Lhnh;Lwyx;Ljava/lang/String;Landroid/view/inputmethod/EditorInfo;Lyxf;Landroid/content/Context;Lrmc;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhnd;->a:Lhnh;

    .line 5
    .line 6
    iput-object p2, p0, Lhnd;->b:Lwyx;

    .line 7
    .line 8
    iput-object p3, p0, Lhnd;->c:Ljava/lang/String;

    .line 9
    .line 10
    iput-object p4, p0, Lhnd;->d:Landroid/view/inputmethod/EditorInfo;

    .line 11
    .line 12
    iput-object p5, p0, Lhnd;->e:Lyxf;

    .line 13
    .line 14
    iput-object p6, p0, Lhnd;->f:Landroid/content/Context;

    .line 15
    .line 16
    iput-object p7, p0, Lhnd;->g:Lrmc;

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final a(Lote;)Lycb;
    .locals 9

    .line 1
    iget-object v2, p0, Lhnd;->b:Lwyx;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-virtual {v2, v0}, Lwyx;->get(I)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Lovu;

    .line 9
    .line 10
    sget-object v1, Lovu;->a:Lovu;

    .line 11
    .line 12
    invoke-virtual {v0}, Lovu;->ordinal()I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    packed-switch v0, :pswitch_data_0

    .line 17
    .line 18
    .line 19
    sget-object v0, Lota;->u:Lota;

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :pswitch_0
    sget-object v0, Lota;->v:Lota;

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :pswitch_1
    sget-object v0, Lota;->s:Lota;

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :pswitch_2
    sget-object v0, Lota;->w:Lota;

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :pswitch_3
    sget-object v0, Lota;->r:Lota;

    .line 32
    .line 33
    goto :goto_0

    .line 34
    :pswitch_4
    sget-object v0, Lota;->t:Lota;

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :pswitch_5
    sget-object v0, Lota;->u:Lota;

    .line 38
    .line 39
    :goto_0
    iget-object v1, p0, Lhnd;->a:Lhnh;

    .line 40
    .line 41
    iget-object v6, p0, Lhnd;->g:Lrmc;

    .line 42
    .line 43
    iget-object v5, p0, Lhnd;->f:Landroid/content/Context;

    .line 44
    .line 45
    iget-object v4, p0, Lhnd;->e:Lyxf;

    .line 46
    .line 47
    iget-object v3, p0, Lhnd;->d:Landroid/view/inputmethod/EditorInfo;

    .line 48
    .line 49
    iget-object p0, p0, Lhnd;->c:Ljava/lang/String;

    .line 50
    .line 51
    iget-object v7, v1, Lhnh;->g:Lqhw;

    .line 52
    .line 53
    invoke-interface {v7, v0}, Lqhw;->e(Lqif;)Lqib;

    .line 54
    .line 55
    .line 56
    move-result-object v8

    .line 57
    iget-object v0, v1, Lhnh;->e:Liur;

    .line 58
    .line 59
    move-object v1, p0

    .line 60
    move-object v7, p1

    .line 61
    invoke-virtual/range {v0 .. v7}, Liur;->f(Ljava/lang/String;Lwyx;Landroid/view/inputmethod/EditorInfo;Lyxf;Landroid/content/Context;Lrmc;Lote;)Lycb;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    new-instance p1, Lhex;

    .line 69
    .line 70
    const/16 v0, 0x14

    .line 71
    .line 72
    invoke-direct {p1, v8, v0}, Lhex;-><init>(Ljava/lang/Object;I)V

    .line 73
    .line 74
    .line 75
    sget-object v0, Lyav;->a:Lyav;

    .line 76
    .line 77
    invoke-interface {p0, p1, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 78
    .line 79
    .line 80
    return-object p0

    .line 81
    :pswitch_data_0
    .packed-switch 0x5
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
