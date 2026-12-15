.class public final Leku;
.super Leks;
.source "PG"


# instance fields
.field final synthetic c:Lcom/caverock/androidsvg/SVGImageView;


# direct methods
.method public constructor <init>(Lcom/caverock/androidsvg/SVGImageView;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Leku;->c:Lcom/caverock/androidsvg/SVGImageView;

    .line 5
    .line 6
    invoke-direct {p0, p1}, Leks;-><init>(Lcom/caverock/androidsvg/SVGImageView;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method protected final bridge synthetic doInBackground([Ljava/lang/Object;)Ljava/lang/Object;
    .locals 8

    .line 1
    check-cast p1, [Ljava/lang/Integer;

    .line 2
    .line 3
    iget-object v0, p0, Leku;->c:Lcom/caverock/androidsvg/SVGImageView;

    .line 4
    .line 5
    invoke-virtual {v0}, Lcom/caverock/androidsvg/SVGImageView;->getResources()Landroid/content/res/Resources;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    const/4 v2, 0x0

    .line 10
    aget-object v3, p1, v2

    .line 11
    .line 12
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 13
    .line 14
    .line 15
    move-result v3

    .line 16
    invoke-virtual {p0, v1}, Leks;->a(Landroid/content/res/Resources;)F

    .line 17
    .line 18
    .line 19
    move-result v4

    .line 20
    sget-object v5, Leke;->f:Lgna;

    .line 21
    .line 22
    new-instance v6, Ljava/lang/StringBuilder;

    .line 23
    .line 24
    const-string v7, "res"

    .line 25
    .line 26
    invoke-direct {v6, v7}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v6, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 30
    .line 31
    .line 32
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    invoke-virtual {v5, v3, v4}, Lgna;->i(Ljava/lang/String;F)Leke;

    .line 37
    .line 38
    .line 39
    move-result-object v3

    .line 40
    if-nez v3, :cond_0

    .line 41
    .line 42
    :try_start_0
    invoke-virtual {v0}, Lcom/caverock/androidsvg/SVGImageView;->getContext()Landroid/content/Context;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    aget-object v3, p1, v2

    .line 47
    .line 48
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 49
    .line 50
    .line 51
    move-result v3

    .line 52
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    new-instance v4, Lele;

    .line 57
    .line 58
    invoke-direct {v4}, Lele;-><init>()V

    .line 59
    .line 60
    .line 61
    invoke-virtual {v0, v3}, Landroid/content/res/Resources;->openRawResource(I)Ljava/io/InputStream;

    .line 62
    .line 63
    .line 64
    move-result-object v0
    :try_end_0
    .catch Lekw; {:try_start_0 .. :try_end_0} :catch_2

    .line 65
    :try_start_1
    invoke-virtual {v4, v0}, Lele;->b(Ljava/io/InputStream;)Leke;

    .line 66
    .line 67
    .line 68
    move-result-object v3
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 69
    :try_start_2
    invoke-virtual {v0}, Ljava/io/InputStream;->close()V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0
    .catch Lekw; {:try_start_2 .. :try_end_2} :catch_2

    .line 70
    .line 71
    .line 72
    :catch_0
    :try_start_3
    invoke-virtual {p0, v3, v1}, Leks;->b(Leke;Landroid/content/res/Resources;)V

    .line 73
    .line 74
    .line 75
    aget-object p0, p1, v2

    .line 76
    .line 77
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 78
    .line 79
    .line 80
    move-result p0

    .line 81
    sget-object v0, Leke;->f:Lgna;

    .line 82
    .line 83
    invoke-static {p0, v7}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    invoke-virtual {v0, v3, p0}, Lgna;->j(Leke;Ljava/lang/String;)V
    :try_end_3
    .catch Lekw; {:try_start_3 .. :try_end_3} :catch_2

    .line 88
    .line 89
    .line 90
    goto :goto_0

    .line 91
    :catchall_0
    move-exception p0

    .line 92
    :try_start_4
    invoke-virtual {v0}, Ljava/io/InputStream;->close()V
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_1
    .catch Lekw; {:try_start_4 .. :try_end_4} :catch_2

    .line 93
    .line 94
    .line 95
    :catch_1
    :try_start_5
    throw p0
    :try_end_5
    .catch Lekw; {:try_start_5 .. :try_end_5} :catch_2

    .line 96
    :catch_2
    move-exception p0

    .line 97
    aget-object p1, p1, v2

    .line 98
    .line 99
    invoke-virtual {p0}, Lekw;->getMessage()Ljava/lang/String;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    const/4 v0, 0x2

    .line 104
    new-array v0, v0, [Ljava/lang/Object;

    .line 105
    .line 106
    aput-object p1, v0, v2

    .line 107
    .line 108
    const/4 p1, 0x1

    .line 109
    aput-object p0, v0, p1

    .line 110
    .line 111
    const-string p0, "Error loading resource 0x%x: %s"

    .line 112
    .line 113
    invoke-static {p0, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object p0

    .line 117
    const-string p1, "SVGImageView"

    .line 118
    .line 119
    invoke-static {p1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 120
    .line 121
    .line 122
    const/4 p0, 0x0

    .line 123
    move-object v3, p0

    .line 124
    :cond_0
    :goto_0
    return-object v3
.end method

.method protected final bridge synthetic onPostExecute(Ljava/lang/Object;)V
    .locals 2

    .line 1
    check-cast p1, Leke;

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    new-instance v0, Lekr;

    .line 6
    .line 7
    iget-object v1, p0, Leku;->b:Lfuc;

    .line 8
    .line 9
    invoke-direct {v0, p1, v1}, Lekr;-><init>(Leke;Lfuc;)V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Leku;->c:Lcom/caverock/androidsvg/SVGImageView;

    .line 13
    .line 14
    invoke-virtual {p0, v0}, Lcom/caverock/androidsvg/SVGImageView;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method
