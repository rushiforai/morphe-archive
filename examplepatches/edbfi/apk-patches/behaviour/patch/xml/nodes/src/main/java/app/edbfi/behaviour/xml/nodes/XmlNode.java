// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.xml.nodes;

import java.util.ArrayList;
import java.util.List;

/**
 * An element of one of the app's XML files. Each edition wraps the element its patcher reads. Attribute names carry
 * their prefix, as in {@code android:key}.
 */
public interface XmlNode {
    String tag();

    /** Null for the file's root. */
    XmlNode parent();

    List<XmlNode> children();

    /** Null for an attribute the element doesn't have. */
    String get(String attribute);

    void set(String attribute, String value);

    /** Sets a boolean, which compiled XML holds as one and Android doesn't read from text. */
    void setBoolean(String attribute, boolean value);

    void removeAttribute(String attribute);

    /** Moves an attribute's value to another name. A reference to a resource stays one. */
    void rename(String from, String to);

    void remove();

    /** This element and all below it, in the file's order. */
    default List<XmlNode> all() {
        List<XmlNode> all = new ArrayList<>();
        all.add(this);
        for (XmlNode child : children()) all.addAll(child.all());
        return all;
    }

    /** The one element, of this and all below it, whose attribute has this value; it must have this tag. */
    default XmlNode only(String attribute, String value, String tag) {
        List<XmlNode> found = new ArrayList<>();
        for (XmlNode node : all()) {
            if (value.equals(node.get(attribute))) found.add(node);
        }
        String what = "element with " + attribute + "=" + value;
        if (found.size() != 1) throw new IllegalStateException("Expected one " + what + ", found " + found.size());
        String actual = found.get(0).tag();
        if (!actual.equals(tag)) throw new IllegalStateException("Expected " + tag + " for the " + what + ", found " + actual);
        return found.get(0);
    }
}
