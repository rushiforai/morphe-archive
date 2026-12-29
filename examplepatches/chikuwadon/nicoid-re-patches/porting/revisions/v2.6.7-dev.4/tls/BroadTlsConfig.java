import com.reandroid.arsc.chunk.xml.ResXmlDocument;
import com.reandroid.arsc.chunk.xml.ResXmlElement;
import com.reandroid.arsc.chunk.xml.ResXmlTextNode;
import com.reandroid.arsc.value.DataType;
import java.io.File;
import java.util.*;

/** Only regroup the reviewed dev.3 XML rule; no duplicate table generation. */
public final class BroadTlsConfig {
 static final String ROOT="nicovideo.jp", GADGET="api.gadget.nicovideo.jp", BLOG="blog.nicovideo.jp";
 static String text(ResXmlElement element) {
  Iterator<ResXmlTextNode> t=element.getTexts();ResourceTool.need(t.hasNext(),"domain lacks text");
  String result=t.next().getText();ResourceTool.need(!t.hasNext(),"ambiguous domain text");return result;
 }
 public static void main(String[] args)throws Exception {
  if(args.length!=5)throw new IllegalArgumentException("oldTable oldXml newTable intermediateXml newXml");
  // Reuse the exact already validated API 0/26/34 resource table edit, root
  // qualifier and dev.3 scoped XML source from the public locked parent.
  ResourceTool.make(args[0],args[1],args[2],args[3]);
  ResXmlDocument doc=new ResXmlDocument();doc.readBytes(new File(args[3]));
  doc.setPackageBlock(ResourceTool.one(ResourceTool.table(args[2])));
  ResXmlElement root=doc.getDocumentElement();
  List<ResXmlElement> groups=root.listElements("domain-config");
  ResourceTool.need(groups.size()==2,"unexpected staged domain-config groups");
  ResXmlElement other=groups.get(0),blog=groups.get(1);
  ResourceTool.need(other.getElementsCount("domain")==12&&blog.getElementsCount("domain")==1&&
      BLOG.equals(text(blog.getElement("domain"))),"unexpected staged host inventory");
  List<ResXmlElement> selected=new ArrayList<>();
  for(ResXmlElement d:other.listElements("domain"))if(ROOT.equals(text(d))||GADGET.equals(text(d)))selected.add(d);
  ResourceTool.need(selected.size()==2&&ROOT.equals(text(selected.get(0)))&&GADGET.equals(text(selected.get(1))),"domain split exact order");
  // Unlink the two selected old nodes. ARSCLib detach releases string-pool
  // references, so reconstruct these reviewed typed domain definitions rather
  // than attempting to reattach detached XML nodes. The other ten are intact.
  for(ResXmlElement d:selected)ResourceTool.need(other.remove(d),"remove reviewed domain");
  ResourceTool.need(other.getElementsCount("domain")==10,"out-of-scope domain group changed");
  ResourceTool.need(root.remove(blog),"remove previously verified exact blog group");
  ResXmlElement broad=root.newElement("domain-config");broad.newAttribute("cleartextTrafficPermitted",0).setValueAsBoolean(true);
  for(String h:List.of(ROOT,GADGET)){
   ResXmlElement d=broad.newElement("domain");d.newAttribute("includeSubdomains",0).setValueAsBoolean(true);d.newText().setText(h);
  }
  ResXmlElement anchors=broad.newElement("trust-anchors");
  ResXmlElement system=anchors.newElement("certificates");system.newAttribute("src",0).setDataAsString("system");system.newAttribute("overridePins",0).setValueAsBoolean(false);
  ResXmlElement bundled=anchors.newElement("certificates");bundled.newAttribute("src",0).setTypeAndData(DataType.REFERENCE,0x7f0e0001);bundled.newAttribute("overridePins",0).setValueAsBoolean(false);
  // Keep dev.3 exact blog HTTP prohibition; inherit the scoped trust only.
  ResXmlElement blogChild=broad.newElement("domain-config");blogChild.newAttribute("cleartextTrafficPermitted",0).setValueAsBoolean(false);
  ResXmlElement d=blogChild.newElement("domain");d.newAttribute("includeSubdomains",0).setValueAsBoolean(false);d.newText().setText(BLOG);
  doc.refreshFull();doc.writeBytes(new File(args[4]));
 }
}
