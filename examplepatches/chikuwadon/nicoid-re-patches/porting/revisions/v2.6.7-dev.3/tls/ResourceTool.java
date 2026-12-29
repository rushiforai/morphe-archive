import com.reandroid.arsc.chunk.TableBlock;
import com.reandroid.arsc.chunk.PackageBlock;
import com.reandroid.arsc.model.ResourceEntry;
import com.reandroid.arsc.chunk.xml.ResXmlDocument;
import com.reandroid.arsc.chunk.xml.ResXmlElement;
import com.reandroid.arsc.value.DataType;
import com.reandroid.arsc.value.Entry;
import java.io.File;
import java.util.*;

public final class ResourceTool {
 static final String NSC="network_security_config", RAW="nicoid_tls_r46_legacy";
 static final String DEFAULT="res/xml/network_security_config.xml", V26="res/xml-v26/network_security_config.xml", V34="res/xml-v34/network_security_config.xml", CERT="res/raw-v26/nicoid_tls_r46_legacy.der";
 static void need(boolean ok,String label){if(!ok)throw new IllegalStateException(label);}
 static TableBlock table(String name)throws Exception {TableBlock t=new TableBlock();t.readBytes(new File(name));return t;}
 static PackageBlock one(TableBlock table){Iterator<PackageBlock> ps=table.iterator();PackageBlock p=ps.next();need(!ps.hasNext(),"multiple packages");need(p.getId()==127&&p.getName().equals("com.sauzask.nicoid.hls"),"unexpected package");return p;}
 static TreeMap<String,String> snapshot(TableBlock t){
  TreeMap<String,String> out=new TreeMap<>();Iterator<ResourceEntry> res=t.getResources();
  while(res.hasNext()){
   ResourceEntry r=res.next();Iterator<Entry> i=r.iterator();while(i.hasNext()){
    Entry e=i.next();if(e.isNull())continue;
    String k=String.format("%08x|%s/%s|%s",r.getResourceId(),r.getType(),r.getName(),e.getResConfig().getQualifiers());
    String json=e.toJson().toString();need(out.put(k,json)==null,"duplicate resource: "+k);
   }
  }
  return out;
 }
 static void make(String oldTable,String oldXml,String newTable,String newXml)throws Exception{
  TableBlock t=table(oldTable);PackageBlock p=one(t);ResourceEntry ns=p.getResource("xml",NSC);need(ns!=null&&ns.getConfigsCount()==1,"NSC parent not unqualified");
  Entry base=ns.iterator().next();need(base.isDefault()&&DEFAULT.equals(base.getDataAsString()),"NSC path unexpected");need(p.getResource("raw",RAW)==null,"raw name collision");
  ns.getOrCreate("v26").setDataAsString(V26);ns.getOrCreate("v34").setDataAsString(V34);
  Entry raw=p.getOrCreate("v26","raw",RAW);raw.setDataAsString(CERT);int rid=raw.getResourceId();
  t.refreshFull();t.writeBytes(new File(newTable));
  ResXmlDocument doc=new ResXmlDocument();doc.readBytes(new File(oldXml));doc.setPackageBlock(p);
  ResXmlElement root=doc.getDocumentElement();need("network-security-config".equals(root.getName()),"wrong NSC root");
  // Existing broader domain config remains identical. A more-specific top-level
  // rule selects the exact blog domain; public WebView is HTTPS-only already.
  ResXmlElement config=root.newElement("domain-config");config.newAttribute("cleartextTrafficPermitted",0).setValueAsBoolean(false);
  ResXmlElement domain=config.newElement("domain");domain.newAttribute("includeSubdomains",0).setValueAsBoolean(false);domain.newText().setText("blog.nicovideo.jp");
  ResXmlElement anchors=config.newElement("trust-anchors");
  ResXmlElement system=anchors.newElement("certificates");system.newAttribute("src",0).setDataAsString("system");system.newAttribute("overridePins",0).setValueAsBoolean(false);
  ResXmlElement bundled=anchors.newElement("certificates");bundled.newAttribute("src",0).setTypeAndData(DataType.REFERENCE,rid);bundled.newAttribute("overridePins",0).setValueAsBoolean(false);
  doc.refreshFull();doc.writeBytes(new File(newXml));
  System.out.printf("NSC=%08x CA=%08x%n",ns.getResourceId(),rid);
 }
 static void verify(String oldTable,String newTable,String oldXml,String newXml)throws Exception {
  TableBlock before=table(oldTable),after=table(newTable);PackageBlock p=one(after);ResourceEntry ns=p.getResource("xml",NSC),raw=p.getResource("raw",RAW);need(ns!=null&&raw!=null,"missing NSC or raw");
  TreeMap<String,String> b=snapshot(before),a=snapshot(after);need(a.size()==b.size()+3,"wrong config delta "+b.size()+" -> "+a.size());int changed=0;
  for(var e:b.entrySet()){if(!e.getValue().equals(a.get(e.getKey()))){if(changed<10)System.err.println("DELTA "+e.getKey()+"\n"+e.getValue()+"\n"+a.get(e.getKey()));changed++;}}
  need(changed==0,"preexisting resource value/id changes: "+changed);
  Map<Integer,String> path=new TreeMap<>();for(Entry e:ns){need(path.put(e.getResConfig().getSdkVersion(),e.getDataAsString())==null,"duplicate qualifier");}
  need(path.equals(Map.of(0,DEFAULT,26,V26,34,V34)),"unexpected qualifier map "+path);
  for(Entry e:raw){need(e.getResConfig().getSdkVersion()==26&&CERT.equals(e.getDataAsString()),"certificate resource mapping");}
  need(raw.getConfigsCount()==1,"unexpected additional cert entries");
  ResXmlDocument doc=new ResXmlDocument();doc.readBytes(new File(newXml));doc.setPackageBlock(p);
  ResXmlDocument original=new ResXmlDocument();original.readBytes(new File(oldXml));original.setPackageBlock(one(before));
  System.out.println("OLD " + original.toJson().toString());
  System.out.println("NEW " + doc.toJson().toString());
  System.out.printf("Existing resource config values %d/%d equal; new paths qualifier 0/26/34; raw=%08x%n",b.size(),b.size(),raw.getResourceId());
 }
 public static void main(String[] args)throws Exception{if(args.length!=5)throw new IllegalArgumentException("make|verify old.arsc old.xml new.arsc new.xml");if(args[0].equals("make"))make(args[1],args[2],args[3],args[4]);else if(args[0].equals("verify"))verify(args[1],args[3],args[2],args[4]);else throw new IllegalArgumentException(args[0]);}
}
