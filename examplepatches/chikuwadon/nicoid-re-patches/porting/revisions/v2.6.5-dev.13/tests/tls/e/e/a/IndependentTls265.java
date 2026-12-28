package e.e.a;
final class IndependentTls265 {
 static int ordinary=0,issues=0;
 static void require(boolean b,String name){ordinary++;if(!b){System.out.println("FAIL "+name);issues++;}}
 static final String A="https://blog.nicovideo.jp/niconews/?fixture_secret=owner",B="https://koken.nicovideo.jp/page?opaque_session=fake",C="https://koken.nicovideo.jp/another",S="https://ads.example.invalid/resource?private_access=fake";
 static WebTls265.State fresh(String url){WebTls265.State s=new WebTls265.State();s.expect(url);require(s.started(url),"start "+(url==A?"A":"other"));return s;}
 public static void main(String[] args) {
  require(WebTls265.key("https://BLOG.nicovideo.jp:443/#x").equals(WebTls265.key("https://blog.nicovideo.jp/")),"canonical HTTPS authority + path/fragment");
  require(!WebTls265.key(A).equals(WebTls265.key(A.replace("owner","different"))),"query equality without disclosure");
  require(WebTls265.key("https://user@blog.nicovideo.jp/")==null,"userinfo reject");require(WebTls265.key("http://blog.nicovideo.jp")==null,"HTTP reject");
  require(WebTls265.key("https://blog.nicovideo.jp:81/")==null,"unexpected port reject");
  WebTls265.State normal=fresh(A);
  require(normal.classify(S)==WebTls265.UNKNOWN,"unknown phase before commit");
  normal.request(S,false);require(normal.ssl(S)==WebTls265.SUB,"known additional SSL failure");
  require(normal.candidate(A)&&normal.commit(A),"normal committed despite known sub failure");normal.note(false,3,-6);
  require(normal.report(false,0).contains("network failures 1 (last -6)"),"note connect distinct and bounded");
  require(normal.report(false,0).contains("Required API: unverified"),"not implying required APIs successful");
  require(!normal.report(false,0).contains("private_access")&&!normal.report(false,0).contains("fixture_secret"),"no raw query");
  normal.request(A,false);
  require(WebTls265.fatal(normal.ssl(A))&&!normal.candidate(A),"same URL frame uncertain denied after commit");
  WebTls265.State missing=fresh(A);
  require(WebTls265.fatal(missing.ssl(null))&&!missing.candidate(A),"missing SSL URL fatal");
  WebTls265.State redir=fresh(A);
  redir.request(B,true);
  require(WebTls265.fatal(redir.ssl(B))&&!redir.candidate(A),"known main redirect fatal");
  WebTls265.State old=fresh(A);require(old.commit(A),"first commit");old.expect(B);
  require(!old.candidate(A),"old surface can't commit active B");
  require(old.started(B)&&old.commit(B),"new commit");
  require(old.classify(A)==WebTls265.STALE,"late prior document on new committed page");
  WebTls265.State oldRedirect=fresh(A);require(oldRedirect.commit(A),"old commit for redirect");
  oldRedirect.expect(B);oldRedirect.started(B);
  // SSL may arrive before onPageStarted if redirect target reuses an older URI;
  // a URL history alone is no proof that this callback is stale.
  require(WebTls265.fatal(oldRedirect.ssl(A)),"active redirect into prior document unknown before commit");
  require(!oldRedirect.candidate(B),"failed pending navigation must not be marked committed");
  WebTls265.State errored=fresh(A);require(errored.commit(A),"old commit for error");
  errored.expect(B);errored.started(B);
  require(errored.mainError(A),"explicit current MAIN callback cannot be dropped on potential redirect");
  require(!errored.candidate(B),"redirect failure does not permit false commit");
  WebTls265.State revisit=fresh(A);require(revisit.commit(A),"commit before explicit revisit");
  revisit.expect(A);require(!revisit.candidate(A),"same URL explicit navigation invalidates previous commit");
  require(revisit.started(A)&&revisit.commit(A),"same URL new load resumes");
  revisit.expect(B);require(revisit.started(B)&&revisit.commit(B),"normal second document");
  revisit.expect(A);require(revisit.started(A)&&revisit.commit(A),"explicit back to prior URL");
  WebTls265.State shared=fresh(A);shared.request(S,false);require(shared.commit(A),"commit with shared additional resource");
  shared.expect(B);require(shared.started(B),"second document shares resource");
  shared.request(S,false);require(shared.ssl(S)==WebTls265.SUB,"known current shared SUB frame should not be fatal");
  require(shared.candidate(B)&&shared.commit(B),"same shared resource failure keeps valid new document");
  WebTls265.State owner=fresh(A);WebTls265.State other=fresh(B);owner.close();
  require(owner.classify(A)==WebTls265.STALE&&!owner.candidate(A)&&!owner.commit(A)&&!owner.started(A),"closed owner callbacks rejected");
  require(other.commit(B),"other owner still alive");
  WebTls265.State ledger=fresh(A);
  for(int i=0;i<200;i++)ledger.request("https://static.example.invalid/"+i,false);
  require(ledger.classify("https://static.example.invalid/0")==WebTls265.UNKNOWN,"evicted old resource becomes unknown, not trusted");
  require(ledger.classify("https://static.example.invalid/199")==WebTls265.SUB,"bounded recent evidence retained");
  for(int i=0;i<30;i++)ledger.event(WebTls265.SUB,3,63,"[external origin]","leaf issuer: other/unknown",i);
  String report=ledger.report(false,30);
  require(report.contains("SSL primary UNTRUSTED (3)")&&report.contains("NOTYETVALID EXPIRED IDMISMATCH UNTRUSTED DATE_INVALID INVALID"),"all reason bits");
  require(report.split("SSL primary ",-1).length-1==8,"event log bounded");
  require(!ledger.report(false,120030).contains("SSL primary "), "expiry");
  System.out.println("Production State independent checks="+ordinary+" failed="+issues);
  if(issues!=0)throw new AssertionError(issues+" independent failures");
 }
}
