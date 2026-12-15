.class public final synthetic Lpfk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Lwsj;

.field public final synthetic b:Landroid/view/inputmethod/InputConnection;

.field public final synthetic c:I

.field public final synthetic d:I

.field public final synthetic e:Ljava/lang/CharSequence;

.field public final synthetic f:Z

.field public final synthetic g:Z

.field public final synthetic h:I

.field public final synthetic i:I

.field public final synthetic j:Z


# direct methods
.method public synthetic constructor <init>(Lwsj;Landroid/view/inputmethod/InputConnection;IILjava/lang/CharSequence;ZZIIZ)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpfk;->a:Lwsj;

    .line 5
    .line 6
    iput-object p2, p0, Lpfk;->b:Landroid/view/inputmethod/InputConnection;

    .line 7
    .line 8
    iput p3, p0, Lpfk;->c:I

    .line 9
    .line 10
    iput p4, p0, Lpfk;->d:I

    .line 11
    .line 12
    iput-object p5, p0, Lpfk;->e:Ljava/lang/CharSequence;

    .line 13
    .line 14
    iput-boolean p6, p0, Lpfk;->f:Z

    .line 15
    .line 16
    iput-boolean p7, p0, Lpfk;->g:Z

    .line 17
    .line 18
    iput p8, p0, Lpfk;->h:I

    .line 19
    .line 20
    iput p9, p0, Lpfk;->i:I

    .line 21
    .line 22
    iput-boolean p10, p0, Lpfk;->j:Z

    .line 23
    .line 24
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 10

    .line 1
    sget-object v0, Lpfp;->a:Lxhg;

    .line 2
    .line 3
    iget-object v0, p0, Lpfk;->a:Lwsj;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    check-cast v0, Ljava/lang/Boolean;

    .line 13
    .line 14
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    move v0, v1

    .line 20
    :goto_0
    iget-boolean v2, p0, Lpfk;->f:Z

    .line 21
    .line 22
    iget-object v6, p0, Lpfk;->e:Ljava/lang/CharSequence;

    .line 23
    .line 24
    iget v5, p0, Lpfk;->d:I

    .line 25
    .line 26
    iget v4, p0, Lpfk;->c:I

    .line 27
    .line 28
    iget-object v3, p0, Lpfk;->b:Landroid/view/inputmethod/InputConnection;

    .line 29
    .line 30
    sget-object v7, Lpfu;->a:Lxhg;

    .line 31
    .line 32
    const-string v7, "InputConnectionUtil.replaceText"

    .line 33
    .line 34
    invoke-static {v7}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    const/4 v7, 0x1

    .line 38
    if-ne v4, v5, :cond_1

    .line 39
    .line 40
    :try_start_0
    invoke-static {v6}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 41
    .line 42
    .line 43
    move-result v8

    .line 44
    if-nez v8, :cond_1

    .line 45
    .line 46
    invoke-interface {v3}, Landroid/view/inputmethod/InputConnection;->finishComposingText()Z

    .line 47
    .line 48
    .line 49
    invoke-interface {v3, v5, v5}, Landroid/view/inputmethod/InputConnection;->setSelection(II)Z

    .line 50
    .line 51
    .line 52
    invoke-interface {v3, v6, v7}, Landroid/view/inputmethod/InputConnection;->commitText(Ljava/lang/CharSequence;I)Z

    .line 53
    .line 54
    .line 55
    goto :goto_1

    .line 56
    :cond_1
    sget v8, Landroid/os/Build$VERSION;->SDK_INT:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 57
    .line 58
    const/16 v9, 0x22

    .line 59
    .line 60
    if-lt v8, v9, :cond_4

    .line 61
    .line 62
    if-eqz v0, :cond_4

    .line 63
    .line 64
    iget-boolean v0, p0, Lpfk;->g:Z

    .line 65
    .line 66
    if-eqz v0, :cond_3

    .line 67
    .line 68
    iget v0, p0, Lpfk;->h:I

    .line 69
    .line 70
    if-ne v0, v5, :cond_2

    .line 71
    .line 72
    iget v0, p0, Lpfk;->i:I

    .line 73
    .line 74
    if-eq v0, v5, :cond_3

    .line 75
    .line 76
    :cond_2
    :try_start_1
    invoke-interface {v3, v5, v5}, Landroid/view/inputmethod/InputConnection;->setSelection(II)Z

    .line 77
    .line 78
    .line 79
    :cond_3
    const/4 v7, 0x1

    .line 80
    const/4 v8, 0x0

    .line 81
    invoke-static/range {v3 .. v8}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/InputConnection;IILjava/lang/CharSequence;ILandroid/view/inputmethod/TextAttribute;)Z

    .line 82
    .line 83
    .line 84
    move-result v0

    .line 85
    sget-object v1, Lpfu;->b:Locc;

    .line 86
    .line 87
    const-string v2, "replaceTextUsingApi(<start>, <end>, <text>, <newCursorPosition>), %s"

    .line 88
    .line 89
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    invoke-virtual {v1, v2, v0}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 94
    .line 95
    .line 96
    goto :goto_1

    .line 97
    :cond_4
    sget-object v0, Lpfu;->b:Locc;

    .line 98
    .line 99
    const-string v8, "replaceText(<start>, <end>, <text>, <newCursorPosition>)"

    .line 100
    .line 101
    invoke-virtual {v0, v8}, Locc;->a(Ljava/lang/String;)V

    .line 102
    .line 103
    .line 104
    invoke-interface {v3}, Landroid/view/inputmethod/InputConnection;->finishComposingText()Z

    .line 105
    .line 106
    .line 107
    invoke-static {v6}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 108
    .line 109
    .line 110
    move-result v0

    .line 111
    if-nez v0, :cond_5

    .line 112
    .line 113
    if-nez v2, :cond_5

    .line 114
    .line 115
    invoke-interface {v3, v4, v5}, Landroid/view/inputmethod/InputConnection;->setComposingRegion(II)Z

    .line 116
    .line 117
    .line 118
    invoke-interface {v3, v6, v7}, Landroid/view/inputmethod/InputConnection;->commitText(Ljava/lang/CharSequence;I)Z

    .line 119
    .line 120
    .line 121
    goto :goto_1

    .line 122
    :cond_5
    invoke-interface {v3, v5, v5}, Landroid/view/inputmethod/InputConnection;->setSelection(II)Z

    .line 123
    .line 124
    .line 125
    sub-int/2addr v5, v4

    .line 126
    invoke-interface {v3, v5, v1}, Landroid/view/inputmethod/InputConnection;->deleteSurroundingText(II)Z

    .line 127
    .line 128
    .line 129
    if-nez v0, :cond_6

    .line 130
    .line 131
    invoke-interface {v3, v6, v7}, Landroid/view/inputmethod/InputConnection;->commitText(Ljava/lang/CharSequence;I)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 132
    .line 133
    .line 134
    :cond_6
    :goto_1
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 135
    .line 136
    .line 137
    iget-boolean p0, p0, Lpfk;->j:Z

    .line 138
    .line 139
    if-eqz p0, :cond_7

    .line 140
    .line 141
    new-instance p0, Landroid/view/inputmethod/CorrectionInfo;

    .line 142
    .line 143
    const-string v0, ""

    .line 144
    .line 145
    invoke-direct {p0, v4, v0, v6}, Landroid/view/inputmethod/CorrectionInfo;-><init>(ILjava/lang/CharSequence;Ljava/lang/CharSequence;)V

    .line 146
    .line 147
    .line 148
    invoke-static {v3, p0}, Lpfu;->e(Landroid/view/inputmethod/InputConnection;Landroid/view/inputmethod/CorrectionInfo;)V

    .line 149
    .line 150
    .line 151
    :cond_7
    return-void

    .line 152
    :catchall_0
    move-exception v0

    .line 153
    move-object p0, v0

    .line 154
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 155
    .line 156
    .line 157
    throw p0
.end method
