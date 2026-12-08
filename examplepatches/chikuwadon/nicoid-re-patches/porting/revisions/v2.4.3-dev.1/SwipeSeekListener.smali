.class public Le/e/a/d1;
.super Ljava/lang/Object;
.source ""

# interfaces
.implements Landroid/view/View$OnTouchListener;


# instance fields
.field public a:F

.field public b:F

.field public c:F

.field public d:F

.field public e:F

.field public f:Z

.field public g:Z

.field public final synthetic i:Lcom/sauzask/nicoid/NicoidVideoFragment;


.method public onTouch(Landroid/view/View;Landroid/view/MotionEvent;)Z
    .registers 12

    iget-object p1, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 1
    iget-object p1, p1, Lcom/sauzask/nicoid/NicoidVideoFragment;->g1:Le/e/a/v;

    .line 2
    iget-boolean p1, p1, Le/e/a/v;->b:Z

    const/4 v0, 0x0

    if-eqz p1, :cond_0

    return v0

    :cond_0
    const/4 p1, 0x1

    :try_start_0
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getAction()I

    move-result v1

    const/4 v2, 0x4

    const/4 v3, 0x2

    if-nez v1, :cond_4

    iget-object v1, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 3
    iget-boolean v4, v1, Lcom/sauzask/nicoid/NicoidVideoFragment;->x0:Z

    if-eqz v4, :cond_1

    goto :goto_1

    :cond_1
    iget-object v4, v1, Lcom/sauzask/nicoid/NicoidVideoFragment;->a0:Lcom/devbrackets/android/exomedia/ui/widget/VideoView;

    if-eqz v4, :cond_3

    .line 4
    iget-boolean v4, v1, Lcom/sauzask/nicoid/NicoidVideoFragment;->Q1:Z

    if-eqz v4, :cond_2

    const/4 v4, 0x4

    goto :goto_0

    :cond_2
    const/4 v4, 0x2

    .line 5
    :goto_0
    invoke-virtual {v1, v4}, Lcom/sauzask/nicoid/NicoidVideoFragment;->j(I)V

    goto :goto_1

    :cond_3
    invoke-virtual {v1, p1}, Lcom/sauzask/nicoid/NicoidVideoFragment;->l(Z)V

    invoke-virtual {v1}, Lcom/sauzask/nicoid/NicoidVideoFragment;->c0()V

    .line 6
    :cond_4
    :goto_1
    iget-object v1, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 7
    iget v1, v1, Lcom/sauzask/nicoid/NicoidVideoFragment;->n0:I

    if-ne v1, v3, :cond_18

    .line 8
    iget-object v1, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    iget-object v1, v1, Lcom/sauzask/nicoid/NicoidVideoFragment;->a0:Lcom/devbrackets/android/exomedia/ui/widget/VideoView;

    if-eqz v1, :cond_18

    iget-object v1, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 9
    iget-object v1, v1, Lcom/sauzask/nicoid/NicoidVideoFragment;->g1:Le/e/a/v;

    if-eqz v1, :cond_18

    .line 10
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getAction()I

    move-result v1

    if-eqz v1, :cond_14

    const/4 v4, 0x0

    const/high16 v5, 0x447a0000    # 1000.0f

    if-eq v1, p1, :cond_c

    if-eq v1, v3, :cond_5

    const/4 p2, 0x3

    if-eq v1, p2, :cond_c

    goto/16 :goto_5

    :cond_5
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getX()F

    move-result v1

    iget v6, p0, Le/e/a/d1;->a:F

    sub-float/2addr v1, v6

    iget v6, p0, Le/e/a/d1;->e:F

    div-float/2addr v1, v6

    const v6, 0x461c4000    # 10000.0f

    mul-float v1, v1, v6

    iget v6, p0, Le/e/a/d1;->d:F

    iget-object v7, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 11
    iget v7, v7, Lcom/sauzask/nicoid/NicoidVideoFragment;->g0:I

    int-to-float v7, v7

    div-float/2addr v6, v7

    mul-float v6, v6, v1

    .line 12
    iget-boolean v1, p0, Le/e/a/d1;->g:Z

    if-nez v1, :cond_9

    const v1, 0x459c4000    # 5000.0f

    cmpl-float v1, v6, v1

    if-gtz v1, :cond_6

    const v1, -0x3a63c000    # -5000.0f

    cmpg-float v1, v6, v1

    if-gez v1, :cond_9

    :cond_6
    iget-object v1, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;
    iget-object v1, v1, Lcom/sauzask/nicoid/NicoidVideoFragment;->a0:Lcom/devbrackets/android/exomedia/ui/widget/VideoView;
    invoke-virtual {v1}, Landroid/view/View;->getContext()Landroid/content/Context;
    move-result-object v1
    invoke-static {v1}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;
    move-result-object v1
    const-string v7, "gesture_horizontal_seek"
    invoke-interface {v1, v7, p1}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
    move-result v1
    if-eqz v1, :cond_18

    invoke-virtual {p2}, Landroid/view/MotionEvent;->getX()F

    move-result p2

    iput p2, p0, Le/e/a/d1;->a:F

    iput-boolean p1, p0, Le/e/a/d1;->g:Z

    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 13
    iput-boolean p1, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->H0:Z

    .line 14
    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    iget-object p2, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->a0:Lcom/devbrackets/android/exomedia/ui/widget/VideoView;

    if-eqz p2, :cond_7

    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    iget-object p2, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->a0:Lcom/devbrackets/android/exomedia/ui/widget/VideoView;

    invoke-virtual {p2}, Lcom/devbrackets/android/exomedia/ui/widget/VideoView;->getCurrentPosition()J

    move-result-wide v0

    long-to-float p2, v0

    iput p2, p0, Le/e/a/d1;->c:F

    :cond_7
    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 15
    iget-boolean p2, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->Q1:Z

    if-nez p2, :cond_8

    .line 16
    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    const/4 v0, 0x5

    .line 17
    invoke-virtual {p2, v0}, Lcom/sauzask/nicoid/NicoidVideoFragment;->j(I)V

    .line 18
    :cond_8
    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 19
    iget-object p2, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->k1:Landroid/widget/Button;

    .line 20
    invoke-virtual {p2, v2}, Landroid/widget/Button;->setVisibility(I)V

    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 21
    iget-object p2, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->m1:Landroid/widget/Button;

    .line 22
    invoke-virtual {p2, v2}, Landroid/widget/Button;->setVisibility(I)V

    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 23
    iget-object p2, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->l1:Landroid/widget/Button;

    .line 24
    invoke-virtual {p2, v2}, Landroid/widget/Button;->setVisibility(I)V

    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    iget-object p2, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->a0:Lcom/devbrackets/android/exomedia/ui/widget/VideoView;

    if-eqz p2, :cond_18

    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    iget-object p2, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->a0:Lcom/devbrackets/android/exomedia/ui/widget/VideoView;

    invoke-virtual {p2}, Lcom/devbrackets/android/exomedia/ui/widget/VideoView;->pause()V

    goto/16 :goto_5

    :cond_9
    iget-boolean p2, p0, Le/e/a/d1;->g:Z

    if-eqz p2, :cond_18

    iget p2, p0, Le/e/a/d1;->c:F

    add-float/2addr v6, p2

    iput v6, p0, Le/e/a/d1;->b:F

    iget p2, p0, Le/e/a/d1;->b:F

    cmpg-float p2, p2, v4

    if-gez p2, :cond_a

    iput v4, p0, Le/e/a/d1;->b:F

    goto :goto_2

    :cond_a
    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 25
    iget-wide v1, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->h0:J

    long-to-float p2, v1

    .line 26
    iget v1, p0, Le/e/a/d1;->b:F

    cmpg-float p2, p2, v1

    if-gez p2, :cond_b

    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 27
    iget-wide v1, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->h0:J

    long-to-float p2, v1

    .line 28
    iput p2, p0, Le/e/a/d1;->b:F

    :cond_b
    :goto_2
    new-array p2, v3, [Ljava/lang/String;

    iget-object v1, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    iget v2, p0, Le/e/a/d1;->b:F

    div-float/2addr v2, v5

    float-to-int v2, v2

    invoke-static {v1, v2}, Lcom/sauzask/nicoid/NicoidVideoFragment;->a(Lcom/sauzask/nicoid/NicoidVideoFragment;I)Ljava/lang/CharSequence;

    move-result-object v1

    check-cast v1, Ljava/lang/String;

    aput-object v1, p2, v0

    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    const-string v1, "["

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    iget-object v1, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    iget v2, p0, Le/e/a/d1;->b:F

    div-float/2addr v2, v5

    float-to-int v2, v2

    iget v3, p0, Le/e/a/d1;->c:F

    div-float/2addr v3, v5

    float-to-int v3, v3

    sub-int/2addr v2, v3

    .line 29
    invoke-virtual {v1, v2, p1}, Lcom/sauzask/nicoid/NicoidVideoFragment;->a(IZ)Ljava/lang/CharSequence;

    move-result-object v1

    .line 30
    check-cast v1, Ljava/lang/String;

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v1, "]"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    aput-object v0, p2, p1

    iget-object v0, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 31
    iget-object v0, v0, Lcom/sauzask/nicoid/NicoidVideoFragment;->g1:Le/e/a/v;

    .line 32
    iget-object v0, v0, Le/e/a/v;->c:Le/e/a/l3/b;

    invoke-interface {v0, p2}, Le/e/a/l3/b;->setSeekTimeText([Ljava/lang/String;)V

    .line 33
    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 34
    iget-object p2, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->Z:Landroid/widget/SeekBar;

    if-eqz p2, :cond_18

    .line 35
    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 36
    iget-wide v0, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->h0:J

    long-to-float p2, v0

    .line 37
    iget v0, p0, Le/e/a/d1;->b:F

    cmpl-float p2, p2, v0

    if-lez p2, :cond_18

    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 38
    iget-object p2, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->Z:Landroid/widget/SeekBar;

    .line 39
    iget v0, p0, Le/e/a/d1;->b:F

    float-to-int v0, v0

    invoke-virtual {p2, v0}, Landroid/widget/SeekBar;->setProgress(I)V

    goto/16 :goto_5

    :cond_c
    iget-boolean p2, p0, Le/e/a/d1;->g:Z

    if-eqz p2, :cond_18

    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    iget-object p2, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->a0:Lcom/devbrackets/android/exomedia/ui/widget/VideoView;

    if-eqz p2, :cond_18

    iget-boolean p2, p0, Le/e/a/d1;->f:Z

    if-eqz p2, :cond_d

    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    iget-object p2, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->a0:Lcom/devbrackets/android/exomedia/ui/widget/VideoView;

    if-eqz p2, :cond_d

    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    iget-object p2, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->a0:Lcom/devbrackets/android/exomedia/ui/widget/VideoView;

    invoke-virtual {p2}, Lcom/devbrackets/android/exomedia/ui/widget/VideoView;->start()V

    :cond_d
    iget p2, p0, Le/e/a/d1;->b:F

    float-to-int p2, p2

    iget v1, p0, Le/e/a/d1;->b:F

    div-float/2addr v1, v5

    float-to-int v1, v1

    iget v3, p0, Le/e/a/d1;->c:F

    div-float/2addr v3, v5

    float-to-int v3, v3

    sub-int/2addr v1, v3

    if-nez v1, :cond_e

    goto :goto_3

    :cond_e
    if-lez p2, :cond_f

    iget-object v1, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    iget-object v1, v1, Lcom/sauzask/nicoid/NicoidVideoFragment;->a0:Lcom/devbrackets/android/exomedia/ui/widget/VideoView;

    if-eqz v1, :cond_11

    iget-object v1, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    iget-object v1, v1, Lcom/sauzask/nicoid/NicoidVideoFragment;->a0:Lcom/devbrackets/android/exomedia/ui/widget/VideoView;

    int-to-long v5, p2

    invoke-virtual {v1, v5, v6}, Lcom/devbrackets/android/exomedia/ui/widget/VideoView;->seekTo(J)V

    goto :goto_3

    :cond_f
    iget-object v1, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 40
    iget-wide v5, v1, Lcom/sauzask/nicoid/NicoidVideoFragment;->h0:J

    int-to-long v7, p2

    cmp-long p2, v5, v7

    if-gez p2, :cond_10

    .line 41
    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    iget-object p2, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->a0:Lcom/devbrackets/android/exomedia/ui/widget/VideoView;

    if-eqz p2, :cond_11

    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    iget-object p2, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->a0:Lcom/devbrackets/android/exomedia/ui/widget/VideoView;

    iget-object v1, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 42
    iget-wide v5, v1, Lcom/sauzask/nicoid/NicoidVideoFragment;->h0:J

    .line 43
    invoke-virtual {p2, v5, v6}, Lcom/devbrackets/android/exomedia/ui/widget/VideoView;->seekTo(J)V

    goto :goto_3

    :cond_10
    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    iget-object p2, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->a0:Lcom/devbrackets/android/exomedia/ui/widget/VideoView;

    if-eqz p2, :cond_11

    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    iget-object p2, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->a0:Lcom/devbrackets/android/exomedia/ui/widget/VideoView;

    const-wide/16 v5, 0x0

    invoke-virtual {p2, v5, v6}, Lcom/devbrackets/android/exomedia/ui/widget/VideoView;->seekTo(J)V

    :cond_11
    :goto_3
    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 44
    iget-object p2, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->g1:Le/e/a/v;

    .line 45
    iget-object p2, p2, Le/e/a/v;->c:Le/e/a/l3/b;

    invoke-interface {p2}, Le/e/a/l3/b;->h()V

    .line 46
    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 47
    iget-object p2, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->k1:Landroid/widget/Button;

    .line 48
    invoke-virtual {p2, v0}, Landroid/widget/Button;->setVisibility(I)V

    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 49
    iget-object p2, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->C1:Ljava/util/ArrayList;

    if-eqz p2, :cond_12

    .line 50
    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 51
    iget-object p2, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->m1:Landroid/widget/Button;

    .line 52
    invoke-virtual {p2, v0}, Landroid/widget/Button;->setVisibility(I)V

    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 53
    iget-object p2, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->l1:Landroid/widget/Button;

    .line 54
    invoke-virtual {p2, v0}, Landroid/widget/Button;->setVisibility(I)V

    :cond_12
    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 55
    iget-boolean p2, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->Q1:Z

    if-eqz p2, :cond_13

    .line 56
    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 57
    invoke-virtual {p2, v2}, Lcom/sauzask/nicoid/NicoidVideoFragment;->j(I)V

    .line 58
    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 59
    iput p1, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->i0:I

    .line 60
    :cond_13
    iput-boolean v0, p0, Le/e/a/d1;->g:Z

    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 61
    iput-boolean v0, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->H0:Z

    .line 62
    iput v4, p0, Le/e/a/d1;->a:F

    iput v4, p0, Le/e/a/d1;->b:F

    goto :goto_5

    :cond_14
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getX()F

    move-result p2

    iput p2, p0, Le/e/a/d1;->a:F

    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    iget-object p2, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->a0:Lcom/devbrackets/android/exomedia/ui/widget/VideoView;

    if-eqz p2, :cond_15

    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    iget-object p2, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->a0:Lcom/devbrackets/android/exomedia/ui/widget/VideoView;

    invoke-virtual {p2}, Lcom/devbrackets/android/exomedia/ui/widget/VideoView;->isPlaying()Z

    move-result p2

    iput-boolean p2, p0, Le/e/a/d1;->f:Z

    :cond_15
    iget p2, p0, Le/e/a/d1;->d:F

    const/high16 v0, 0x3f800000    # 1.0f

    cmpl-float p2, p2, v0

    if-nez p2, :cond_17

    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 63
    iget p2, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->f0:I

    .line 64
    iget-object v1, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 65
    iget v1, v1, Lcom/sauzask/nicoid/NicoidVideoFragment;->g0:I

    if-le p2, v1, :cond_16

    .line 66
    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 67
    iget p2, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->f0:I

    goto :goto_4

    .line 68
    :cond_16
    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 69
    iget p2, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->g0:I

    :goto_4
    int-to-float p2, p2

    .line 70
    iput p2, p0, Le/e/a/d1;->d:F

    :cond_17
    iget p2, p0, Le/e/a/d1;->e:F

    cmpl-float p2, p2, v0

    if-nez p2, :cond_18

    iget-object p2, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;

    .line 71
    iget-object p2, p2, Lcom/sauzask/nicoid/NicoidVideoFragment;->A1:Lcom/sauzask/nicoid/NicoidVideoActivity;

    .line 72
    invoke-virtual {p2}, Landroidx/appcompat/app/AppCompatActivity;->getResources()Landroid/content/res/Resources;

    move-result-object p2

    invoke-virtual {p2}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object p2

    iget p2, p2, Landroid/util/DisplayMetrics;->densityDpi:I
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    int-to-double v0, p2

    const-wide v2, 0x400451eb851eb852L    # 2.54

    invoke-static {v0, v1}, Ljava/lang/Double;->isNaN(D)Z

    invoke-static {v0, v1}, Ljava/lang/Double;->isNaN(D)Z

    div-double/2addr v0, v2

    double-to-float p2, v0

    :try_start_1
    iput p2, p0, Le/e/a/d1;->e:F
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    goto :goto_5

    :catch_0
    move-exception p2

    invoke-virtual {p2}, Ljava/lang/Exception;->printStackTrace()V

    :cond_18
    :goto_5
    return p1
.end method
