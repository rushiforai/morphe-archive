.class public final Lbre;
.super Landroid/view/inputmethod/InputConnectionWrapper;
.source "PG"


# instance fields
.field final synthetic a:Lacjv;


# direct methods
.method public constructor <init>(Landroid/view/inputmethod/InputConnection;Lacjv;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lbre;->a:Lacjv;

    .line 2
    .line 3
    const/4 p2, 0x0

    .line 4
    invoke-direct {p0, p1, p2}, Landroid/view/inputmethod/InputConnectionWrapper;-><init>(Landroid/view/inputmethod/InputConnection;Z)V

    .line 5
    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final commitContent(Landroid/view/inputmethod/InputContentInfo;ILandroid/os/Bundle;)Z
    .locals 7

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_0

    .line 3
    .line 4
    new-instance v1, Lcdy;

    .line 5
    .line 6
    new-instance v2, Lbrf;

    .line 7
    .line 8
    invoke-direct {v2, p1}, Lbrf;-><init>(Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {v1, v2, v0}, Lcdy;-><init>(Ljava/lang/Object;[B)V

    .line 12
    .line 13
    .line 14
    move-object v0, v1

    .line 15
    :cond_0
    iget-object v1, p0, Lbre;->a:Lacjv;

    .line 16
    .line 17
    and-int/lit8 v2, p2, 0x1

    .line 18
    .line 19
    if-eqz v2, :cond_2

    .line 20
    .line 21
    :try_start_0
    iget-object v2, v0, Lcdy;->a:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast v2, Lbrf;

    .line 24
    .line 25
    iget-object v2, v2, Lbrf;->a:Landroid/view/inputmethod/InputContentInfo;

    .line 26
    .line 27
    invoke-static {v2}, Lgx$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/InputContentInfo;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 28
    .line 29
    .line 30
    invoke-virtual {v0}, Lcdy;->f()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    if-nez p3, :cond_1

    .line 35
    .line 36
    new-instance v3, Landroid/os/Bundle;

    .line 37
    .line 38
    invoke-direct {v3}, Landroid/os/Bundle;-><init>()V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_1
    new-instance v3, Landroid/os/Bundle;

    .line 43
    .line 44
    invoke-direct {v3, p3}, Landroid/os/Bundle;-><init>(Landroid/os/Bundle;)V

    .line 45
    .line 46
    .line 47
    :goto_0
    const-string v4, "androidx.core.view.extra.INPUT_CONTENT_INFO"

    .line 48
    .line 49
    invoke-virtual {v3, v4, v2}, Landroid/os/Bundle;->putParcelable(Ljava/lang/String;Landroid/os/Parcelable;)V

    .line 50
    .line 51
    .line 52
    goto :goto_1

    .line 53
    :catch_0
    move-exception v0

    .line 54
    const-string v1, "InputConnectionCompat"

    .line 55
    .line 56
    const-string v2, "Can\'t insert content from IME; requestPermission() failed"

    .line 57
    .line 58
    invoke-static {v1, v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 59
    .line 60
    .line 61
    goto :goto_3

    .line 62
    :cond_2
    move-object v3, p3

    .line 63
    :goto_1
    iget-object v1, v1, Lacjv;->a:Ljava/lang/Object;

    .line 64
    .line 65
    iget-object v0, v0, Lcdy;->a:Ljava/lang/Object;

    .line 66
    .line 67
    check-cast v0, Lbrf;

    .line 68
    .line 69
    iget-object v0, v0, Lbrf;->a:Landroid/view/inputmethod/InputContentInfo;

    .line 70
    .line 71
    new-instance v2, Landroid/content/ClipData;

    .line 72
    .line 73
    invoke-static {v0}, Lgx$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/InputContentInfo;)Landroid/content/ClipDescription;

    .line 74
    .line 75
    .line 76
    move-result-object v4

    .line 77
    new-instance v5, Landroid/content/ClipData$Item;

    .line 78
    .line 79
    invoke-static {v0}, Lgx$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/InputContentInfo;)Landroid/net/Uri;

    .line 80
    .line 81
    .line 82
    move-result-object v6

    .line 83
    invoke-direct {v5, v6}, Landroid/content/ClipData$Item;-><init>(Landroid/net/Uri;)V

    .line 84
    .line 85
    .line 86
    invoke-direct {v2, v4, v5}, Landroid/content/ClipData;-><init>(Landroid/content/ClipDescription;Landroid/content/ClipData$Item;)V

    .line 87
    .line 88
    .line 89
    sget v4, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 90
    .line 91
    const/16 v5, 0x1f

    .line 92
    .line 93
    const/4 v6, 0x2

    .line 94
    if-lt v4, v5, :cond_3

    .line 95
    .line 96
    new-instance v4, Lbnc;

    .line 97
    .line 98
    invoke-direct {v4, v2, v6}, Lbnc;-><init>(Landroid/content/ClipData;I)V

    .line 99
    .line 100
    .line 101
    goto :goto_2

    .line 102
    :cond_3
    new-instance v4, Lbne;

    .line 103
    .line 104
    invoke-direct {v4, v2, v6}, Lbne;-><init>(Landroid/content/ClipData;I)V

    .line 105
    .line 106
    .line 107
    :goto_2
    invoke-static {v0}, Lgx$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/view/inputmethod/InputContentInfo;)Landroid/net/Uri;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    invoke-interface {v4, v0}, Lbnd;->d(Landroid/net/Uri;)V

    .line 112
    .line 113
    .line 114
    invoke-interface {v4, v3}, Lbnd;->b(Landroid/os/Bundle;)V

    .line 115
    .line 116
    .line 117
    invoke-interface {v4}, Lbnd;->a()Lbni;

    .line 118
    .line 119
    .line 120
    move-result-object v0

    .line 121
    check-cast v1, Landroid/view/View;

    .line 122
    .line 123
    invoke-static {v1, v0}, Lboz;->d(Landroid/view/View;Lbni;)Lbni;

    .line 124
    .line 125
    .line 126
    move-result-object v0

    .line 127
    if-nez v0, :cond_4

    .line 128
    .line 129
    const/4 p0, 0x1

    .line 130
    goto :goto_4

    .line 131
    :cond_4
    :goto_3
    invoke-super {p0, p1, p2, p3}, Landroid/view/inputmethod/InputConnectionWrapper;->commitContent(Landroid/view/inputmethod/InputContentInfo;ILandroid/os/Bundle;)Z

    .line 132
    .line 133
    .line 134
    move-result p0

    .line 135
    :goto_4
    return p0
.end method
