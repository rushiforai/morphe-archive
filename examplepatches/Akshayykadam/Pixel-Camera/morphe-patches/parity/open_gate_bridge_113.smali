.class public final Lcom/google/android/patch/cameralooks/TomteOpenGateBridge;
.super Ljava/lang/Object;


# Static bridge connecting obfuscated Pixel Camera 11.3.038 video classes
# to TomteOpenGate without coupling TomteOpenGate.java to obfuscated names.

.field private static sVideoModuleRef:Ljava/lang/ref/WeakReference;
.field private static sStripRef:Ljava/lang/ref/WeakReference;
.field private static sInternalSwitch:Z


.method private constructor <init>()V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


.method public static registerVideoModule(Loxy;)V
    .locals 1

    if-eqz p0, :cond_done

    new-instance v0, Ljava/lang/ref/WeakReference;

    invoke-direct {v0, p0}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    sput-object v0, Lcom/google/android/patch/cameralooks/TomteOpenGateBridge;->sVideoModuleRef:Ljava/lang/ref/WeakReference;

    :cond_done
    return-void
.end method


.method public static performSmoothSwitch()Z
    .locals 6

    const/4 v1, 0x0

    # Check if VideoModule (Loxy) is currently open (Lixd;->t == true).
    sget-object v0, Lcom/google/android/patch/cameralooks/TomteOpenGateBridge;->sVideoModuleRef:Ljava/lang/ref/WeakReference;

    if-eqz v0, :cond_try_mode_switch

    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Loxy;

    if-eqz v0, :cond_try_mode_switch

    iget-boolean v2, v0, Lixd;->t:Z

    if-eqz v2, :cond_try_mode_switch

    # Already inside Video module: slide pill + in-place ViewfinderCover session swap!
    sget-object v2, Lcom/google/android/patch/cameralooks/TomteOpenGateBridge;->sStripRef:Ljava/lang/ref/WeakReference;

    if-eqz v2, :cond_skip_strip

    invoke-virtual {v2}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lsst;

    if-eqz v2, :cond_skip_strip

    sget-object v3, Ltfc;->c:Ltfc;

    const/4 v4, 0x1

    invoke-virtual {v2, v3, v4}, Lsst;->c(Ltfc;Z)V

    :cond_skip_strip
    sget-object v2, Ljfv;->e:Ljfv;

    invoke-virtual {v0, v2}, Loxy;->e(Ljfv;)V

    const/4 v0, 0x1

    return v0

    :cond_try_mode_switch
    # Coming from Slow Motion / Time Lapse / Portrait / Pan: use ModeSwitcher.l(...)!
    sget-object v2, Lcom/google/android/patch/cameralooks/TomteOpenGateBridge;->sStripRef:Ljava/lang/ref/WeakReference;

    if-nez v2, :cond_has_strip

    return v1

    :cond_has_strip
    invoke-virtual {v2}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lsst;

    if-nez v2, :cond_strip_ok

    return v1

    :cond_strip_ok
    invoke-virtual {v2}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    move-result-object v3

    instance-of v4, v3, Lcom/google/android/apps/camera/ui/modeswitcher/ModeSwitcher;

    if-nez v4, :cond_has_ms

    return v1

    :cond_has_ms
    check-cast v3, Lcom/google/android/apps/camera/ui/modeswitcher/ModeSwitcher;

    iget-object v4, v3, Lcom/google/android/apps/camera/ui/modeswitcher/ModeSwitcher;->h:Ltfc;

    sget-object v5, Ltfc;->c:Ltfc;

    if-nez v4, :cond_prev_ok

    move-object v4, v5

    :cond_prev_ok
    const/4 v0, 0x1

    sput-boolean v0, Lcom/google/android/patch/cameralooks/TomteOpenGateBridge;->sInternalSwitch:Z

    :try_start_0
    const/4 v2, 0x2

    invoke-virtual {v3, v2, v4, v5, v0}, Lcom/google/android/apps/camera/ui/modeswitcher/ModeSwitcher;->l(ILtfc;Ltfc;Z)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    const/4 v2, 0x0

    sput-boolean v2, Lcom/google/android/patch/cameralooks/TomteOpenGateBridge;->sInternalSwitch:Z

    return v0

    :catchall_0
    move-exception v0

    const/4 v2, 0x0

    sput-boolean v2, Lcom/google/android/patch/cameralooks/TomteOpenGateBridge;->sInternalSwitch:Z

    throw v0
.end method


.method public static attachAfterSlowMotion(Landroid/widget/LinearLayout;Ltfc;)V
    .locals 1

    sget-object v0, Ltfc;->f:Ltfc;

    if-ne p1, v0, :cond_skip

    instance-of v0, p0, Lsst;

    if-eqz v0, :cond_skip_ref

    new-instance v0, Ljava/lang/ref/WeakReference;

    invoke-direct {v0, p0}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    sput-object v0, Lcom/google/android/patch/cameralooks/TomteOpenGateBridge;->sStripRef:Ljava/lang/ref/WeakReference;

    :cond_skip_ref
    invoke-static {p0}, Lcom/google/android/patch/cameralooks/TomteOpenGate;->attachTabAfterSlowMotion(Landroid/widget/LinearLayout;)V

    :cond_skip
    return-void
.end method


.method public static resolveSelectedTab(Landroid/widget/LinearLayout;Landroid/view/View;Ltfc;)Landroid/view/View;
    .locals 1

    if-nez p2, :cond_ok

    return-object p1

    :cond_ok
    invoke-virtual {p2}, Ltfc;->ordinal()I

    move-result v0

    invoke-static {p0, p1, v0}, Lcom/google/android/patch/cameralooks/TomteOpenGate;->maybeSubstituteSelectedTab(Landroid/widget/LinearLayout;Landroid/view/View;I)Landroid/view/View;

    move-result-object v0

    return-object v0
.end method


.method public static onUserSwitchingMode(ILtfc;)Z
    .locals 2

    sget-boolean v0, Lcom/google/android/patch/cameralooks/TomteOpenGateBridge;->sInternalSwitch:Z

    if-eqz v0, :cond_check_prog

    const/4 v0, 0x0

    return v0

    :cond_check_prog
    # Reason 1 = programmatic ModeSwitcher.i(Ltfc, Z) sync from ssx.smali.
    # Ignore it when syncing to VIDEO while Open Gate is opening/active.
    const/4 v0, 0x1

    if-ne p0, v0, :cond_check_null

    sget-object v0, Ltfc;->c:Ltfc;

    if-ne p1, v0, :cond_check_null

    const/4 v0, 0x0

    return v0

    :cond_check_null
    if-nez p1, :cond_ok

    const/4 v0, 0x0

    return v0

    :cond_ok
    invoke-virtual {p1}, Ltfc;->ordinal()I

    move-result v0

    invoke-static {v0}, Lcom/google/android/patch/cameralooks/TomteOpenGate;->onUserSwitchingToStockMode(I)Z

    move-result v0

    return v0
.end method


.method public static isOpenGateEnum(Luwu;)Z
    .locals 1

    sget-object v0, Luwu;->p:Luwu;

    if-eq p0, v0, :cond_yes

    sget-object v0, Luwu;->q:Luwu;

    if-eq p0, v0, :cond_yes

    sget-object v0, Luwu;->r:Luwu;

    if-eq p0, v0, :cond_yes

    sget-object v0, Luwu;->s:Luwu;

    if-eq p0, v0, :cond_yes

    const/4 v0, 0x0

    return v0

    :cond_yes
    const/4 v0, 0x1

    return v0
.end method


.method public static resolveResolution(Lvkq;Luws;Luwu;Ltfc;)Luwu;
    .locals 2

    if-eqz p0, :cond_keep

    if-eqz p1, :cond_keep

    if-eqz p3, :cond_keep

    sget-object v0, Ltfc;->c:Ltfc;

    if-ne p3, v0, :cond_keep

    iget-object v0, p0, Lvkq;->a:Ljava/lang/String;

    iget v1, p1, Luws;->k:I

    invoke-static {v0, v1}, Lcom/google/android/patch/cameralooks/TomteOpenGate;->selectResolution(Ljava/lang/String;I)I

    move-result v0

    const/4 v1, 0x1

    if-ne v0, v1, :cond_chk2

    sget-object p2, Luwu;->p:Luwu;

    return-object p2

    :cond_chk2
    const/4 v1, 0x2

    if-ne v0, v1, :cond_chk3

    sget-object p2, Luwu;->q:Luwu;

    return-object p2

    :cond_chk3
    const/4 v1, 0x3

    if-ne v0, v1, :cond_chk4

    sget-object p2, Luwu;->r:Luwu;

    return-object p2

    :cond_chk4
    const/4 v1, 0x4

    if-ne v0, v1, :cond_keep

    sget-object p2, Luwu;->s:Luwu;

    :cond_keep
    return-object p2
.end method


.method public static resolveFps(Luws;)Luws;
    .locals 1

    invoke-static {}, Lcom/google/android/patch/cameralooks/TomteOpenGate;->consumeStepDownTo30()Z

    move-result v0

    if-eqz v0, :cond_keep

    sget-object p0, Luws;->c:Luws;

    :cond_keep
    return-object p0
.end method


.method public static resolvePreviewSize(Luwu;Landroid/util/Size;)Landroid/util/Size;
    .locals 1

    if-eqz p0, :cond_keep

    invoke-static {p0}, Lcom/google/android/patch/cameralooks/TomteOpenGateBridge;->isOpenGateEnum(Luwu;)Z

    move-result v0

    if-eqz v0, :cond_keep

    invoke-virtual {p0}, Luwu;->b()Landroid/util/Size;

    move-result-object p0

    invoke-static {p0, p1}, Lcom/google/android/patch/cameralooks/TomteOpenGate;->resolvePreviewSize(Landroid/util/Size;Landroid/util/Size;)Landroid/util/Size;

    move-result-object p0

    if-eqz p0, :cond_keep

    return-object p0

    :cond_keep
    return-object p1
.end method


.method public static pickViewfinderSize(Ljava/util/List;Landroid/util/Size;)Landroid/util/Size;
    .locals 2

    if-eqz p1, :cond_keep

    if-eqz p0, :cond_keep

    invoke-virtual {p1}, Landroid/util/Size;->getWidth()I

    move-result v0

    invoke-virtual {p1}, Landroid/util/Size;->getHeight()I

    move-result v1

    invoke-static {v0, v1}, Lcom/google/android/patch/cameralooks/TomteOpenGate;->isOpenGateSize(II)Z

    move-result v0

    if-eqz v0, :cond_keep

    invoke-virtual {p1}, Landroid/util/Size;->getWidth()I

    move-result v0

    invoke-virtual {p1}, Landroid/util/Size;->getHeight()I

    move-result v1

    invoke-static {p0, v0, v1}, Lcom/google/android/patch/cameralooks/TomteOpenGate;->pickPreviewFromList(Ljava/util/List;II)Landroid/util/Size;

    move-result-object v0

    if-eqz v0, :cond_keep

    return-object v0

    :cond_keep
    return-object p1
.end method


.method public static mapProfileResolution(Luwu;)Luwu;
    .locals 1

    if-nez p0, :cond_ok

    return-object p0

    :cond_ok
    sget-object v0, Luwu;->p:Luwu;

    if-ne p0, v0, :cond_4k

    sget-object p0, Luwu;->i:Luwu;

    return-object p0

    :cond_4k
    sget-object v0, Luwu;->q:Luwu;

    if-eq p0, v0, :cond_map4k

    sget-object v0, Luwu;->r:Luwu;

    if-eq p0, v0, :cond_map4k

    sget-object v0, Luwu;->s:Luwu;

    if-ne p0, v0, :cond_done

    :cond_map4k
    sget-object p0, Luwu;->k:Luwu;

    :cond_done
    return-object p0
.end method


.method public static filterEis(Z)Z
    .locals 1

    invoke-static {}, Lcom/google/android/patch/cameralooks/TomteOpenGate;->isActiveForSession()Z

    move-result v0

    if-eqz v0, :cond_keep

    const/4 p0, 0x0

    :cond_keep
    return p0
.end method


.method public static isAllowedSizeForProfile(ILuwu;)Z
    .locals 2

    if-nez p1, :cond_ok

    const/4 v0, 0x0

    return v0

    :cond_ok
    const/4 v0, 0x6

    if-eq p0, v0, :cond_1080

    const/16 v0, 0x7d4

    if-ne p0, v0, :cond_chk4k

    :cond_1080
    sget-object v0, Luwu;->p:Luwu;

    if-ne p1, v0, :cond_no

    const/4 v0, 0x1

    return v0

    :cond_chk4k
    const/16 v0, 0x8

    if-eq p0, v0, :cond_4k

    const/16 v0, 0x7d5

    if-ne p0, v0, :cond_no

    :cond_4k
    sget-object v0, Luwu;->q:Luwu;

    if-eq p1, v0, :cond_yes

    sget-object v0, Luwu;->r:Luwu;

    if-eq p1, v0, :cond_yes

    sget-object v0, Luwu;->s:Luwu;

    if-ne p1, v0, :cond_no

    :cond_yes
    const/4 v0, 0x1

    return v0

    :cond_no
    const/4 v0, 0x0

    return v0
.end method
