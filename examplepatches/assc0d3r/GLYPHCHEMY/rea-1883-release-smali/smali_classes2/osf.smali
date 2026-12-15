.class public final synthetic Losf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Supplier;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Losk;

.field public final synthetic b:Ljava/lang/String;

.field public final synthetic c:Landroid/view/inputmethod/EditorInfo;

.field public final synthetic d:Landroid/content/Context;

.field public final synthetic e:Lrmc;

.field public final synthetic f:Lote;

.field public final synthetic g:Ljava/lang/Object;

.field public final synthetic h:Ljava/lang/Object;

.field public final synthetic i:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Losk;Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Landroid/view/inputmethod/EditorInfo;Lskw;Lyxf;Lrmc;Lote;I)V
    .locals 0

    .line 1
    iput p10, p0, Losf;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Losf;->a:Losk;

    .line 7
    .line 8
    iput-object p2, p0, Losf;->d:Landroid/content/Context;

    .line 9
    .line 10
    iput-object p3, p0, Losf;->h:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p4, p0, Losf;->b:Ljava/lang/String;

    .line 13
    .line 14
    iput-object p5, p0, Losf;->c:Landroid/view/inputmethod/EditorInfo;

    .line 15
    .line 16
    iput-object p6, p0, Losf;->g:Ljava/lang/Object;

    .line 17
    .line 18
    iput-object p7, p0, Losf;->i:Ljava/lang/Object;

    .line 19
    .line 20
    iput-object p8, p0, Losf;->e:Lrmc;

    .line 21
    .line 22
    iput-object p9, p0, Losf;->f:Lote;

    .line 23
    .line 24
    return-void
.end method

.method public synthetic constructor <init>(Losk;Ljava/lang/String;Lwyx;Landroid/view/inputmethod/EditorInfo;Lyxf;Landroid/content/Context;Lrmc;Lwyx;Lote;I)V
    .locals 0

    .line 25
    iput p10, p0, Losf;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Losf;->a:Losk;

    iput-object p2, p0, Losf;->b:Ljava/lang/String;

    iput-object p3, p0, Losf;->g:Ljava/lang/Object;

    iput-object p4, p0, Losf;->c:Landroid/view/inputmethod/EditorInfo;

    iput-object p5, p0, Losf;->h:Ljava/lang/Object;

    iput-object p6, p0, Losf;->d:Landroid/content/Context;

    iput-object p7, p0, Losf;->e:Lrmc;

    iput-object p8, p0, Losf;->i:Ljava/lang/Object;

    iput-object p9, p0, Losf;->f:Lote;

    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 11

    .line 1
    iget v0, p0, Losf;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_1

    .line 7
    .line 8
    iget-object v1, p0, Losf;->a:Losk;

    .line 9
    .line 10
    const/4 v2, 0x2

    .line 11
    if-eq v0, v2, :cond_0

    .line 12
    .line 13
    iget-object v10, p0, Losf;->f:Lote;

    .line 14
    .line 15
    iget-object v9, p0, Losf;->e:Lrmc;

    .line 16
    .line 17
    iget-object v0, p0, Losf;->i:Ljava/lang/Object;

    .line 18
    .line 19
    iget-object v2, p0, Losf;->g:Ljava/lang/Object;

    .line 20
    .line 21
    iget-object v6, p0, Losf;->c:Landroid/view/inputmethod/EditorInfo;

    .line 22
    .line 23
    iget-object v5, p0, Losf;->b:Ljava/lang/String;

    .line 24
    .line 25
    iget-object v3, p0, Losf;->h:Ljava/lang/Object;

    .line 26
    .line 27
    move-object v4, v2

    .line 28
    iget-object v2, v1, Losk;->c:Lotg;

    .line 29
    .line 30
    move-object v1, v3

    .line 31
    iget-object v3, p0, Losf;->d:Landroid/content/Context;

    .line 32
    .line 33
    move-object p0, v1

    .line 34
    check-cast p0, Ljava/lang/String;

    .line 35
    .line 36
    move-object v7, v4

    .line 37
    check-cast v7, Lskw;

    .line 38
    .line 39
    move-object v8, v0

    .line 40
    check-cast v8, Lyxf;

    .line 41
    .line 42
    move-object v4, p0

    .line 43
    invoke-interface/range {v2 .. v10}, Lotg;->e(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Landroid/view/inputmethod/EditorInfo;Lskw;Lyxf;Lrmc;Lote;)Lycb;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    goto :goto_0

    .line 48
    :cond_0
    iget-object v10, p0, Losf;->f:Lote;

    .line 49
    .line 50
    iget-object v9, p0, Losf;->e:Lrmc;

    .line 51
    .line 52
    iget-object v0, p0, Losf;->i:Ljava/lang/Object;

    .line 53
    .line 54
    iget-object v2, p0, Losf;->g:Ljava/lang/Object;

    .line 55
    .line 56
    iget-object v6, p0, Losf;->c:Landroid/view/inputmethod/EditorInfo;

    .line 57
    .line 58
    iget-object v5, p0, Losf;->b:Ljava/lang/String;

    .line 59
    .line 60
    iget-object v3, p0, Losf;->h:Ljava/lang/Object;

    .line 61
    .line 62
    iget-object v1, v1, Losk;->b:Lotg;

    .line 63
    .line 64
    move-object v4, v3

    .line 65
    iget-object v3, p0, Losf;->d:Landroid/content/Context;

    .line 66
    .line 67
    check-cast v4, Ljava/lang/String;

    .line 68
    .line 69
    move-object v7, v2

    .line 70
    check-cast v7, Lskw;

    .line 71
    .line 72
    move-object v8, v0

    .line 73
    check-cast v8, Lyxf;

    .line 74
    .line 75
    move-object v2, v1

    .line 76
    invoke-interface/range {v2 .. v10}, Lotg;->e(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Landroid/view/inputmethod/EditorInfo;Lskw;Lyxf;Lrmc;Lote;)Lycb;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    goto :goto_0

    .line 81
    :cond_1
    iget-object v0, p0, Losf;->a:Losk;

    .line 82
    .line 83
    iget-object v9, p0, Losf;->f:Lote;

    .line 84
    .line 85
    iget-object v1, p0, Losf;->i:Ljava/lang/Object;

    .line 86
    .line 87
    iget-object v7, p0, Losf;->e:Lrmc;

    .line 88
    .line 89
    iget-object v6, p0, Losf;->d:Landroid/content/Context;

    .line 90
    .line 91
    iget-object v2, p0, Losf;->h:Ljava/lang/Object;

    .line 92
    .line 93
    iget-object v4, p0, Losf;->c:Landroid/view/inputmethod/EditorInfo;

    .line 94
    .line 95
    iget-object v3, p0, Losf;->g:Ljava/lang/Object;

    .line 96
    .line 97
    iget-object v0, v0, Losk;->b:Lotg;

    .line 98
    .line 99
    move-object v5, v2

    .line 100
    iget-object v2, p0, Losf;->b:Ljava/lang/String;

    .line 101
    .line 102
    check-cast v3, Lwyx;

    .line 103
    .line 104
    check-cast v5, Lyxf;

    .line 105
    .line 106
    move-object v8, v1

    .line 107
    check-cast v8, Lwyx;

    .line 108
    .line 109
    move-object v1, v0

    .line 110
    invoke-interface/range {v1 .. v9}, Lotg;->g(Ljava/lang/String;Lwyx;Landroid/view/inputmethod/EditorInfo;Lyxf;Landroid/content/Context;Lrmc;Lwyx;Lote;)Lycb;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    goto :goto_0

    .line 115
    :cond_2
    iget-object v0, p0, Losf;->a:Losk;

    .line 116
    .line 117
    iget-object v9, p0, Losf;->f:Lote;

    .line 118
    .line 119
    iget-object v1, p0, Losf;->i:Ljava/lang/Object;

    .line 120
    .line 121
    iget-object v7, p0, Losf;->e:Lrmc;

    .line 122
    .line 123
    iget-object v6, p0, Losf;->d:Landroid/content/Context;

    .line 124
    .line 125
    iget-object v2, p0, Losf;->h:Ljava/lang/Object;

    .line 126
    .line 127
    iget-object v4, p0, Losf;->c:Landroid/view/inputmethod/EditorInfo;

    .line 128
    .line 129
    iget-object v3, p0, Losf;->g:Ljava/lang/Object;

    .line 130
    .line 131
    iget-object v0, v0, Losk;->c:Lotg;

    .line 132
    .line 133
    iget-object p0, p0, Losf;->b:Ljava/lang/String;

    .line 134
    .line 135
    check-cast v3, Lwyx;

    .line 136
    .line 137
    move-object v5, v2

    .line 138
    check-cast v5, Lyxf;

    .line 139
    .line 140
    move-object v8, v1

    .line 141
    check-cast v8, Lwyx;

    .line 142
    .line 143
    move-object v2, p0

    .line 144
    move-object v1, v0

    .line 145
    invoke-interface/range {v1 .. v9}, Lotg;->g(Ljava/lang/String;Lwyx;Landroid/view/inputmethod/EditorInfo;Lyxf;Landroid/content/Context;Lrmc;Lwyx;Lote;)Lycb;

    .line 146
    .line 147
    .line 148
    move-result-object p0

    .line 149
    :goto_0
    return-object p0
.end method
