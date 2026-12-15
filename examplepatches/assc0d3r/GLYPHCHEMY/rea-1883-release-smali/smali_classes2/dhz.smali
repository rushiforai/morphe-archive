.class public final Ldhz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldho;


# instance fields
.field public final a:Landroid/graphics/Path$FillType;

.field public final b:Ljava/lang/String;

.field public final c:Ldha;

.field public final d:Ldhd;

.field public final e:Z

.field private final f:Z


# direct methods
.method public constructor <init>(Ljava/lang/String;ZLandroid/graphics/Path$FillType;Ldha;Ldhd;Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ldhz;->b:Ljava/lang/String;

    .line 5
    .line 6
    iput-boolean p2, p0, Ldhz;->f:Z

    .line 7
    .line 8
    iput-object p3, p0, Ldhz;->a:Landroid/graphics/Path$FillType;

    .line 9
    .line 10
    iput-object p4, p0, Ldhz;->c:Ldha;

    .line 11
    .line 12
    iput-object p5, p0, Ldhz;->d:Ldhd;

    .line 13
    .line 14
    iput-boolean p6, p0, Ldhz;->e:Z

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final a(Lden;Ldec;Ldif;)Ldfb;
    .locals 0

    .line 1
    new-instance p2, Ldff;

    .line 2
    .line 3
    invoke-direct {p2, p1, p3, p0}, Ldff;-><init>(Lden;Ldif;Ldhz;)V

    .line 4
    .line 5
    .line 6
    return-object p2
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "ShapeFill{color=, fillEnabled="

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-boolean p0, p0, Ldhz;->f:Z

    .line 9
    .line 10
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    const/16 p0, 0x7d

    .line 14
    .line 15
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 16
    .line 17
    .line 18
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    return-object p0
.end method
