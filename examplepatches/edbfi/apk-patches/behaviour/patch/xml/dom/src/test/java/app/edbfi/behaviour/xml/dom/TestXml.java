// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.xml.dom;

import app.edbfi.behaviour.xml.nodes.XmlNode;
import java.io.StringReader;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.ls.DOMImplementationLS;
import org.xml.sax.InputSource;

/** A file for the tests of the XML rules. */
public final class TestXml {
    private final Document document;

    public TestXml(String xml) throws Exception {
        document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
    }

    public XmlNode root() {
        return new DomNode(document.getDocumentElement());
    }

    /** The file as it is now. */
    @Override
    public String toString() {
        return ((DOMImplementationLS) document.getImplementation()).createLSSerializer().writeToString(document);
    }
}
