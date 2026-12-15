.class public final Libl;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Landroid/content/Context;

.field public c:Landroid/widget/Switch;

.field public d:Landroid/widget/ImageView;

.field public e:Z

.field public f:Ljava/lang/String;

.field public g:Lycb;

.field public h:Lacjv;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/prompt/PersonalizationDebugController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Libl;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const-string v0, ""

    .line 5
    .line 6
    iput-object v0, p0, Libl;->f:Ljava/lang/String;

    .line 7
    .line 8
    iput-object p1, p0, Libl;->b:Landroid/content/Context;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 3

    .line 1
    iget-object v0, p0, Libl;->c:Landroid/widget/Switch;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {v0, v1}, Landroid/widget/Switch;->setOnCheckedChangeListener(Landroid/widget/CompoundButton$OnCheckedChangeListener;)V

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Libl;->c:Landroid/widget/Switch;

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    invoke-virtual {v0, v2}, Landroid/widget/Switch;->setEnabled(Z)V

    .line 13
    .line 14
    .line 15
    iget-object v0, p0, Libl;->c:Landroid/widget/Switch;

    .line 16
    .line 17
    invoke-virtual {v0, v2}, Landroid/widget/Switch;->setChecked(Z)V

    .line 18
    .line 19
    .line 20
    iput-object v1, p0, Libl;->c:Landroid/widget/Switch;

    .line 21
    .line 22
    :cond_0
    iget-object v0, p0, Libl;->d:Landroid/widget/ImageView;

    .line 23
    .line 24
    if-eqz v0, :cond_1

    .line 25
    .line 26
    invoke-virtual {v0, v1}, Landroid/widget/ImageView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 27
    .line 28
    .line 29
    iput-object v1, p0, Libl;->d:Landroid/widget/ImageView;

    .line 30
    .line 31
    :cond_1
    return-void
.end method

.method public final b()V
    .locals 4

    .line 1
    iget-object v0, p0, Libl;->d:Landroid/widget/ImageView;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    iget-boolean v1, p0, Libl;->e:Z

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    if-eq v2, v1, :cond_0

    .line 9
    .line 10
    const v1, 0x7f08048f

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const v1, 0x7f08044e

    .line 15
    .line 16
    .line 17
    :goto_0
    iget-object v3, p0, Libl;->b:Landroid/content/Context;

    .line 18
    .line 19
    invoke-virtual {v3, v1}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    invoke-virtual {v0, v1}, Landroid/widget/ImageView;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 24
    .line 25
    .line 26
    iget-object v0, p0, Libl;->d:Landroid/widget/ImageView;

    .line 27
    .line 28
    iget-boolean p0, p0, Libl;->e:Z

    .line 29
    .line 30
    if-eq v2, p0, :cond_1

    .line 31
    .line 32
    const/16 p0, 0x66

    .line 33
    .line 34
    goto :goto_1

    .line 35
    :cond_1
    const/16 p0, 0xff

    .line 36
    .line 37
    :goto_1
    invoke-virtual {v0, p0}, Landroid/widget/ImageView;->setImageAlpha(I)V

    .line 38
    .line 39
    .line 40
    :cond_2
    return-void
.end method

.method public final c()V
    .locals 2

    .line 1
    iget-object v0, p0, Libl;->c:Landroid/widget/Switch;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-boolean v1, p0, Libl;->e:Z

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Landroid/widget/Switch;->setEnabled(Z)V

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Libl;->c:Landroid/widget/Switch;

    .line 11
    .line 12
    iget-boolean p0, p0, Libl;->e:Z

    .line 13
    .line 14
    const/4 v1, 0x0

    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    sget-object p0, Loum;->K:Lomh;

    .line 18
    .line 19
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    check-cast p0, Ljava/lang/Boolean;

    .line 24
    .line 25
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    if-eqz p0, :cond_0

    .line 30
    .line 31
    const/4 v1, 0x1

    .line 32
    :cond_0
    invoke-virtual {v0, v1}, Landroid/widget/Switch;->setChecked(Z)V

    .line 33
    .line 34
    .line 35
    :cond_1
    return-void
.end method
