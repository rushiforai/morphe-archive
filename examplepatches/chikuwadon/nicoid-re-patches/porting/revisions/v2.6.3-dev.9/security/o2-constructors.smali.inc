.method public constructor <init>(Landroid/content/Context;Le/e/a/d0;Lorg/apache/http/client/CookieStore;)V
    .registers 8

    invoke-direct {p0}, Ljava/lang/Thread;-><init>()V

    const/4 v0, 0x0

    iput-object v0, p0, Le/e/a/o2;->b:Ljava/lang/String;

    const-wide/16 v1, 0x0

    iput-wide v1, p0, Le/e/a/o2;->c:J

    const/4 v3, 0x0

    iput-boolean v3, p0, Le/e/a/o2;->d:Z

    iput-object v0, p0, Le/e/a/o2;->e:Ljava/lang/String;

    iput-boolean v3, p0, Le/e/a/o2;->f:Z

    iput-boolean v3, p0, Le/e/a/o2;->g:Z

    iput-boolean v3, p0, Le/e/a/o2;->i:Z

    iput-boolean v3, p0, Le/e/a/o2;->j:Z

    iput-boolean v3, p0, Le/e/a/o2;->k:Z

    iput v3, p0, Le/e/a/o2;->l:I

    iput-object v0, p0, Le/e/a/o2;->m:Ljava/net/ServerSocket;

    iput-object v0, p0, Le/e/a/o2;->n:Le/e/a/l3/m;

    iput-object v0, p0, Le/e/a/o2;->o:[Ljava/lang/String;

    iput-object v0, p0, Le/e/a/o2;->q:Ljava/lang/String;

    iput-wide v1, p0, Le/e/a/o2;->r:J

    iput-wide v1, p0, Le/e/a/o2;->s:J

    iput-object p1, p0, Le/e/a/o2;->p:Landroid/content/Context;

    iput-boolean v3, p0, Le/e/a/o2;->j:Z

    invoke-static {p3}, Le/e/a/v0;->a(Lorg/apache/http/client/CookieStore;)Ljava/lang/String;

    move-result-object p1

    iput-object p1, p0, Le/e/a/o2;->a:Ljava/lang/String;

    sput-boolean v3, Le/e/a/o2;->v:Z

    if-nez p2, :cond_36

    goto :goto_42

    :cond_36
    iget-object p1, p2, Le/e/a/d0;->U:Ljava/lang/String;

    iget-object p3, p2, Le/e/a/d0;->V:Ljava/lang/String;

    iput-object p1, p0, Le/e/a/o2;->t:Ljava/lang/String;

    iput-object p3, p0, Le/e/a/o2;->u:Ljava/lang/String;

    iget-object p1, p2, Le/e/a/d0;->L:[Ljava/lang/String;

    iput-object p1, p0, Le/e/a/o2;->o:[Ljava/lang/String;

    :goto_42
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Le/e/a/d0;Lorg/apache/http/client/CookieStore;Z)V
    .registers 9

    invoke-direct {p0}, Ljava/lang/Thread;-><init>()V

    const/4 v0, 0x0

    iput-object v0, p0, Le/e/a/o2;->b:Ljava/lang/String;

    const-wide/16 v1, 0x0

    iput-wide v1, p0, Le/e/a/o2;->c:J

    const/4 v3, 0x0

    iput-boolean v3, p0, Le/e/a/o2;->d:Z

    iput-object v0, p0, Le/e/a/o2;->e:Ljava/lang/String;

    iput-boolean v3, p0, Le/e/a/o2;->f:Z

    iput-boolean v3, p0, Le/e/a/o2;->g:Z

    iput-boolean v3, p0, Le/e/a/o2;->i:Z

    iput-boolean v3, p0, Le/e/a/o2;->j:Z

    iput-boolean v3, p0, Le/e/a/o2;->k:Z

    iput v3, p0, Le/e/a/o2;->l:I

    iput-object v0, p0, Le/e/a/o2;->m:Ljava/net/ServerSocket;

    iput-object v0, p0, Le/e/a/o2;->n:Le/e/a/l3/m;

    iput-object v0, p0, Le/e/a/o2;->o:[Ljava/lang/String;

    iput-object v0, p0, Le/e/a/o2;->q:Ljava/lang/String;

    iput-wide v1, p0, Le/e/a/o2;->r:J

    iput-wide v1, p0, Le/e/a/o2;->s:J

    iput-boolean p4, p0, Le/e/a/o2;->j:Z

    iput-object p1, p0, Le/e/a/o2;->p:Landroid/content/Context;

    invoke-static {p3}, Le/e/a/v0;->a(Lorg/apache/http/client/CookieStore;)Ljava/lang/String;

    move-result-object p1

    iput-object p1, p0, Le/e/a/o2;->a:Ljava/lang/String;

    sput-boolean v3, Le/e/a/o2;->v:Z

    if-nez p2, :cond_36

    goto :goto_42

    :cond_36
    iget-object p1, p2, Le/e/a/d0;->U:Ljava/lang/String;

    iget-object p3, p2, Le/e/a/d0;->V:Ljava/lang/String;

    iput-object p1, p0, Le/e/a/o2;->t:Ljava/lang/String;

    iput-object p3, p0, Le/e/a/o2;->u:Ljava/lang/String;

    iget-object p1, p2, Le/e/a/d0;->L:[Ljava/lang/String;

    iput-object p1, p0, Le/e/a/o2;->o:[Ljava/lang/String;

    :goto_42
    return-void
.end method
