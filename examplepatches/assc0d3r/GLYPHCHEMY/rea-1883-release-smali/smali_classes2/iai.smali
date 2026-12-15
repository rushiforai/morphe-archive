.class public final synthetic Liai;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Liaj;

.field public final synthetic b:Lycb;

.field public final synthetic c:Ljava/lang/String;

.field public final synthetic d:Ljava/lang/String;

.field public final synthetic e:Z

.field public final synthetic f:Lxtv;

.field public final synthetic g:Z


# direct methods
.method public synthetic constructor <init>(Liaj;Lycb;Ljava/lang/String;Ljava/lang/String;ZLxtv;Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Liai;->a:Liaj;

    .line 5
    .line 6
    iput-object p2, p0, Liai;->b:Lycb;

    .line 7
    .line 8
    iput-object p3, p0, Liai;->c:Ljava/lang/String;

    .line 9
    .line 10
    iput-object p4, p0, Liai;->d:Ljava/lang/String;

    .line 11
    .line 12
    iput-boolean p5, p0, Liai;->e:Z

    .line 13
    .line 14
    iput-object p6, p0, Liai;->f:Lxtv;

    .line 15
    .line 16
    iput-boolean p7, p0, Liai;->g:Z

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 10

    .line 1
    iget-object v0, p0, Liai;->a:Liaj;

    .line 2
    .line 3
    iget-object v0, v0, Liaj;->f:Liaq;

    .line 4
    .line 5
    iget-object v1, p0, Liai;->b:Lycb;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Liaq;->M(Lycb;)Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    iget-boolean v8, p0, Liai;->g:Z

    .line 14
    .line 15
    iget-object v7, p0, Liai;->f:Lxtv;

    .line 16
    .line 17
    iget-boolean v6, p0, Liai;->e:Z

    .line 18
    .line 19
    iget-object v4, p0, Liai;->d:Ljava/lang/String;

    .line 20
    .line 21
    iget-object v2, p0, Liai;->c:Ljava/lang/String;

    .line 22
    .line 23
    sget-object v3, Lian;->f:Lian;

    .line 24
    .line 25
    const/4 v5, 0x0

    .line 26
    sget-object v9, Lxru;->a:Lxru;

    .line 27
    .line 28
    const/4 v1, 0x0

    .line 29
    invoke-virtual/range {v0 .. v9}, Liaq;->H(Ljava/lang/String;Ljava/lang/CharSequence;Lian;Ljava/lang/String;ZZLxtv;ZLxru;)V

    .line 30
    .line 31
    .line 32
    :cond_0
    return-void
.end method
