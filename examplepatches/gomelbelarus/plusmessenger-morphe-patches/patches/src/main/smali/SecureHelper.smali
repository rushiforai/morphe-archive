.class public final Lapp/plus/extension/SecureHelper;
.super Ljava/lang/Object;

# Strips FLAG_SECURE (0x2000) from window flags.
.method public static strip(I)I
    .registers 2
    and-int/lit16 v0, p0, -0x2001
    return v0
.end method

.method public static addFlags(Landroid/view/Window;I)V
    .registers 3
    and-int/lit16 p1, p1, -0x2001
    if-eqz p1, :ret
    invoke-virtual {p0, p1}, Landroid/view/Window;->addFlags(I)V
    :ret
    return-void
.end method

.method public static setFlags(Landroid/view/Window;II)V
    .registers 4
    and-int/lit16 p1, p1, -0x2001
    invoke-virtual {p0, p1, p2}, Landroid/view/Window;->setFlags(II)V
    return-void
.end method

.method public static setSecure(Landroid/view/SurfaceView;Z)V
    .registers 3
    const/4 v0, 0x0
    invoke-virtual {p0, v0}, Landroid/view/SurfaceView;->setSecure(Z)V
    return-void
.end method
