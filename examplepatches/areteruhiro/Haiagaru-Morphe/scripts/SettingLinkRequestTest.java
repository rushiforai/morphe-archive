package app.morphe.extension.chmate;
public final class SettingLinkRequestTest {
 static int n;static void ok(boolean b,String s){if(!b)throw new AssertionError(s);n++;}
 static void bad(String text){try{SettingLinkRequest.parse(text);throw new AssertionError("accepted: "+text);}catch(IllegalArgumentException expected){n++;}}
 static void badBatch(String input){
  try{SettingLinkBatch.parse(input);throw new AssertionError("accepted batch: "+input);}
  catch(IllegalArgumentException expected){n++;}
 }
 static void batch(){
  String id=SettingLinkBatch.settingId("threadSearchIncludeId");
  String name=SettingLinkBatch.settingId("threadSearchIncludeName");
  SettingLinkRequest on=new SettingLinkRequest(id,"DISPLAY",true);
  SettingLinkRequest off=new SettingLinkRequest(name,"DISPLAY",false);
  SettingLinkBatch link=new SettingLinkBatch(java.util.Arrays.asList(on,off));
  String url=link.url();
  SettingLinkBatch parsed=SettingLinkBatch.parse(url);
  ok(id.matches("[0-9a-f]{12}")&&!id.equals(name),"short distinct settings IDs");
  ok(url.length()<100&&!url.contains("threadSearchInclude"),"URL uses short IDs");
  ok(parsed.url().equals(url)&&parsed.changes.get(0).value&&!parsed.changes.get(1).value,"mixed changes round trip");
  badBatch(url.replace("batch=1","batch=2"));
  badBatch(url.replace("DISPLAY:1:","DISPLAY:open:"));
  badBatch(url.replace("DISPLAY","UNKNOWN"));
  badBatch(url.replace(name,id));
  badBatch(url.replace(id,"short"));
  badBatch(url.substring(0,url.lastIndexOf("&set=")));
  badBatch(url+"&unexpected=true");
  badBatch(url+"#fragment");
  badBatch(url.replace("haiagaru://","https://"));
  badBatch(url+"&set=DISPLAY:1:"+"0".repeat(4097));
  bad(url);
 }
 static void profile() throws java.io.IOException {
  String json="{\"format\":\"haiagaru-settings\",\"settings\":{\"表示\":true,\"検索\":false}}";
  String url=SettingsProfileLink.encode(json,4096);
  ok(SettingsProfileLink.isProfile(url)&&SettingsProfileLink.hasLinkShape(url),"settings profile transport");
  ok(SettingsProfileLink.decode(url,4096).equals(json),"settings profile UTF-8 round trip");
  ok(!SettingsProfileLink.hasLinkShape(url+"&more=true"),"foreign query parameters rejected");
  ok(!SettingsProfileLink.hasLinkShape(url.replace("profile=1.","profile=2.")),"unknown profile version rejected");
  try{
   SettingsProfileLink.decode(url,2);throw new AssertionError("accepted oversized decoded payload");
  }catch(java.io.IOException expected){n++;}
  try{
   SettingsProfileLink.decode("haiagaru://settings?profile=1.bad",4096);
   throw new AssertionError("accepted invalid compressed payload");
  }catch(java.io.IOException expected){n++;}
 }
 public static void main(String[] args) throws Exception {
  ok(SettingLinkRequest.alias("chtoio").equals(SettingLinkRequest.normalize("5ch.netのリンクを5ch.ioに変換")),"legacy chtoio alias");
  ok(SettingLinkRequest.alias("全スレで赤いIDのレスを自動で非表示にする").equals("全スレで赤いIDのレスを自動であぼーん表示にする"),"old red ID setting link alias");
  for(Boolean value:new Boolean[]{null,Boolean.TRUE,Boolean.FALSE}){
   SettingLinkRequest made=new SettingLinkRequest("スレ内検索にIDを含める","DISPLAY",value),url=SettingLinkRequest.parse(made.url()),command=SettingLinkRequest.parse(made.command());
   ok(url.name.equals(made.name)&&url.category.equals("DISPLAY")&&java.util.Objects.equals(url.value,value),"URI round trip "+value);
   ok(command.name.equals(made.name)&&command.category.equals("DISPLAY")&&java.util.Objects.equals(command.value,value),"qualified command round trip "+value);
  }
  for(String action:new String[]{"true","false","open"}){SettingLinkRequest example=SettingLinkRequest.parse("Haiagaru.設定.スレ内にIDを含める."+action);ok(SettingLinkRequest.alias(example.name).equals("スレ内検索にIDを含める"),"requested example alias "+action);}
  SettingLinkRequest spaced=new SettingLinkRequest("A & B + C.テスト (任意)","",Boolean.FALSE);ok(SettingLinkRequest.parse(spaced.url()).name.equals(spaced.name),"query separators encoded, not interpreted as extra arguments");
  ok(SettingLinkRequest.parse("haiagaru://settings?name=abc").value==null,"omitted action opens only");
  ok(SettingLinkRequest.parse("Haiagaru.設定.名前に.を含む.true").name.equals("名前に.を含む"),"setting name may contain dots");
  for(String value:new String[]{null,"","Haiagaru.設定.abc","Haiagaru.設定..true","Haiagaru.設定.abc.toggle","Haiagaru.設定.abc.true.extra",
   "https://settings?name=abc&value=true","haiagaru://settings.evil/?name=abc","haiagaru://user@settings?name=abc","haiagaru://settings:443?name=abc","haiagaru://settings/path?name=abc","haiagaru://settings?name=abc#fragment",
   "haiagaru://settings?name=abc&value=true&value=false","haiagaru://settings?name=abc&name=def","haiagaru://settings?name=abc&key=hideAd","haiagaru://settings?name=abc&component=evil","haiagaru://settings?name=abc&category=INVALID","haiagaru://settings?name=%0Aabc","haiagaru://settings?name=","haiagaru://settings?name=abc&value=1","haiagaru://settings?name=%xx","haiagaru://settings?name=abc&value=TRUE"})bad(value);
  bad("Haiagaru.設定."+"a".repeat(161)+".true");bad("haiagaru://settings?name="+"a".repeat(5000));
  for(String category:SettingLinkRequest.CATEGORIES){
   SettingLinkRequest j=new SettingLinkRequest("日本語の設定名",category,null);ok(j.command().contains(SettingLinkRequest.categoryTitle(category))&&j.command().endsWith(".開く"),"Japanese command: "+category);ok(SettingLinkRequest.parse(j.command()).category.equals(category),"Japanese category alias: "+category);
  }
  ok(Boolean.TRUE.equals(SettingLinkRequest.parse("Haiagaru.設定.スレ内検索にIDを含める.オン").value),"Japanese ON alias");
  ok(Boolean.FALSE.equals(SettingLinkRequest.parse("Haiagaru.設定.スレ内検索にIDを含める.オフ").value),"Japanese OFF alias");
  ok(SettingLinkRequest.alias("使用する：けんも板の閲覧・板一覧").equals(SettingLinkRequest.normalize("使用する：オルグ板の閲覧・板一覧")),"renamed Org setting accepts its old qualified label");
  ok(SettingLinkRequest.alias("けんも板の閲覧・板一覧").equals("オルグ板の閲覧・板一覧"),"old history-toggle label alias");
  batch();
  profile();
  System.out.println("PASS "+n+" settings link parser/round-trip/invalid-input checks");
 }
}
