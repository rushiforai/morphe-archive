// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.xml.dom;

import app.edbfi.behaviour.xml.nodes.XmlNode;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/** A DOM element, as Morphe reads the app's XML. */
public final class DomNode implements XmlNode {
    private final Element element;

    public DomNode(Element element) {
        this.element = element;
    }

    @Override
    public String tag() {
        return element.getTagName();
    }

    @Override
    public XmlNode parent() {
        Node parent = element.getParentNode();
        return parent instanceof Element ? new DomNode((Element) parent) : null;
    }

    @Override
    public List<XmlNode> children() {
        List<XmlNode> children = new ArrayList<>();
        for (Node node = element.getFirstChild(); node != null; node = node.getNextSibling()) {
            if (node instanceof Element) children.add(new DomNode((Element) node));
        }
        return children;
    }

    @Override
    public String get(String attribute) {
        return element.hasAttribute(attribute) ? element.getAttribute(attribute) : null;
    }

    @Override
    public void set(String attribute, String value) {
        element.setAttribute(attribute, value);
    }

    @Override
    public void setBoolean(String attribute, boolean value) {
        element.setAttribute(attribute, Boolean.toString(value));
    }

    @Override
    public void removeAttribute(String attribute) {
        element.removeAttribute(attribute);
    }

    @Override
    public void rename(String from, String to) {
        if (!element.hasAttribute(from)) throw new IllegalStateException(tag() + " has no " + from);
        element.setAttribute(to, element.getAttribute(from));
        element.removeAttribute(from);
    }

    @Override
    public void remove() {
        element.getParentNode().removeChild(element);
    }
}
