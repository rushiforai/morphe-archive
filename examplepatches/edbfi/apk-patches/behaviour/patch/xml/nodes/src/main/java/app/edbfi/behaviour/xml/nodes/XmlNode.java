// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.xml.nodes;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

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

    /** The one matching element anywhere in this tree, including its root. */
    default XmlNode only(String what, Predicate<XmlNode> matches) {
        List<XmlNode> found = new ArrayList<>();
        collect(matches, found);
        if (found.size() != 1) throw new IllegalStateException("Expected one " + what + ", found " + found.size());
        return found.get(0);
    }

    private void collect(Predicate<XmlNode> matches, List<XmlNode> found) {
        if (matches.test(this)) found.add(this);
        for (XmlNode child : children()) child.collect(matches, found);
    }

    /** The one element, of this and all below it, whose attribute has this value. It must have this tag. */
    default XmlNode only(String attribute, String value, String tag) {
        String what = "element with " + attribute + "=" + value;
        XmlNode found = only(what, node -> value.equals(node.get(attribute)));
        String actual = found.tag();
        if (!actual.equals(tag)) throw new IllegalStateException("Expected " + tag + " for the " + what + ", found " + actual);
        return found;
    }
}
