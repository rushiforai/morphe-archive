// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.patches.messenger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

public final class MessengerManifest {
    private static final String STOCK = "com.facebook.orca";
    private static final String CLONE = STOCK + ".x0r";
    private static final String NAME = "android:name";
    private static final String AUTHORITIES = "android:authorities";

    private MessengerManifest() {}

    private static List<Element> children(Element parent) {
        List<Element> result = new ArrayList<>();
        for (Node child = parent.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child instanceof Element) result.add((Element) child);
        }
        return result;
    }

    static void remove(Element root, String permission, String retain) {
        String pkg = root.getAttribute("package");
        if (!STOCK.equals(pkg) && !CLONE.equals(pkg)) throw new IllegalArgumentException("Unexpected package");
        Element match = null;
        int retained = 0;
        for (Element node : children(root)) {
            if (!node.getTagName().startsWith("uses-permission")) continue;
            String name = node.getAttribute(NAME);
            if (name.equals(retain)) retained++;
            if (!permission.equals(name)) continue;
            if (match != null || !"uses-permission".equals(node.getTagName())) {
                throw new IllegalArgumentException("Ambiguous declaration for " + permission);
            }
            match = node;
        }
        if (match == null || (retain != null && retained != 1)) {
            throw new IllegalArgumentException("Unexpected permission layout for " + permission);
        }
        root.removeChild(match);
    }

    private static final String ENABLED = "android:enabled";
    private static final List<String> COMPONENTS = List.of("activity", "activity-alias", "service", "receiver", "provider");

    private static Element application(Element root) {
        for (Element node : children(root)) {
            if ("application".equals(node.getTagName())) return node;
        }
        throw new IllegalArgumentException("Missing application element");
    }

    private static List<Element> components(Element root) {
        List<Element> result = new ArrayList<>();
        for (Element node : children(application(root))) {
            if (COMPONENTS.contains(node.getTagName())) result.add(node);
        }
        return result;
    }

    /** Drops the fixed portrait lock from every activity that declares it. Returns the count. */
    static int allowLandscape(Element root) {
        List<Element> locked = new ArrayList<>();
        for (Element node : components(root)) {
            if ("activity".equals(node.getTagName()) && "portrait".equals(node.getAttribute("android:screenOrientation"))) {
                locked.add(node);
            }
        }
        if (locked.isEmpty()) throw new IllegalArgumentException("No portrait-locked activities found");
        for (Element node : locked) node.removeAttribute("android:screenOrientation");
        return locked.size();
    }

    /** Disables every component whose android:name contains the fragment. Fails if none match. */
    static int disableByName(Element root, String fragment) {
        List<Element> hits = new ArrayList<>();
        for (Element node : components(root)) {
            if (node.getAttribute(NAME).contains(fragment)) hits.add(node);
        }
        return disable(hits, "component named " + fragment);
    }

    /** Disables every component that has an intent-filter action equal to the given one. */
    static int disableByAction(Element root, String action) {
        List<Element> hits = new ArrayList<>();
        for (Element node : components(root)) {
            org.w3c.dom.NodeList actions = node.getElementsByTagName("action");
            for (int i = 0; i < actions.getLength(); i++) {
                if (action.equals(((Element) actions.item(i)).getAttribute(NAME))) {
                    hits.add(node);
                    break;
                }
            }
        }
        return disable(hits, "component handling " + action);
    }

    private static int disable(List<Element> hits, String what) {
        if (hits.isEmpty()) throw new IllegalArgumentException("No " + what);
        for (Element node : hits) node.setAttribute(ENABLED, "false");
        return hits.size();
    }

    /** Removes each permission declaration. All must be present exactly once or nothing changes. */
    static void removeAll(Element root, String... permissions) {
        Element dry = (Element) root.cloneNode(true);
        for (String permission : permissions) remove(dry, permission, null);
        for (String permission : permissions) remove(root, permission, null);
    }

    static void spoofVersion(Element root, String name, String code) {
        if (!STOCK.equals(root.getAttribute("package"))) throw new IllegalArgumentException("Unexpected package");
        if (name == null || !name.matches("[0-9A-Za-z._-]{1,40}")) throw new IllegalArgumentException("Invalid version name");
        if (code == null || !code.matches("[1-9][0-9]{0,9}") || Long.parseLong(code) > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Invalid version code");
        }
        root.setAttribute("android:versionName", name);
        root.setAttribute("android:versionCode", code);
    }

    /** Removes permission declarations Messenger does not own. Uses of those permissions stay. */
    static void dropSharedDeclarations(Element root) {
        if (!STOCK.equals(root.getAttribute("package"))) throw new IllegalArgumentException("Unexpected package");
        List<Element> shared = new ArrayList<>();
        for (Element node : children(root)) {
            if ("permission".equals(node.getTagName()) && !node.getAttribute(NAME).startsWith(STOCK + ".")) shared.add(node);
        }
        if (shared.size() != 2) throw new IllegalArgumentException("Expected two shared permission declarations, found " + shared.size());
        for (Element node : shared) root.removeChild(node);
    }

    static void isolate(Element root) {
        if (!STOCK.equals(root.getAttribute("package")) || root.hasAttribute("split") || root.hasAttribute("android:sharedUserId")) {
            throw new IllegalArgumentException("Expected a stock standalone Messenger manifest");
        }
        Map<String, String> permissions = new HashMap<>();
        Map<Element, String> providers = new HashMap<>();
        Set<String> unique = new HashSet<>();
        for (Element node : children(root)) {
            if ("permission".equals(node.getTagName())) {
                String name = node.getAttribute(NAME);
                if (!name.startsWith("com.facebook.") || permissions.put(name, CLONE + ".private." + name) != null) {
                    throw new IllegalArgumentException("Unexpected permission owner or duplicate");
                }
            }
            if (!"application".equals(node.getTagName())) continue;
            for (Element child : children(node)) {
                if (!"provider".equals(child.getTagName())) continue;
                List<String> renamed = new ArrayList<>();
                for (String raw : child.getAttribute(AUTHORITIES).split(";", -1)) {
                    String authority = raw.trim();
                    if (!authority.startsWith(STOCK + ".") || !unique.add(authority)) {
                        throw new IllegalArgumentException("Unexpected or duplicate provider authority");
                    }
                    renamed.add(CLONE + authority.substring(STOCK.length()));
                }
                providers.put(child, String.join(";", renamed));
            }
        }
        if (permissions.size() != 7 || providers.size() != 23 || unique.size() != 24) {
            throw new IllegalArgumentException("Expected seven permissions and 24 authorities across 23 providers");
        }
        providers.forEach((node, value) -> node.setAttribute(AUTHORITIES, value));
        rewrite(root, permissions);
        root.setAttribute("package", CLONE);
    }

    private static void rewrite(Element node, Map<String, String> permissions) {
        String tag = node.getTagName();
        if (tag.equals("permission") || tag.startsWith("uses-permission")) rename(node, NAME, permissions);
        rename(node, "android:permission", permissions);
        rename(node, "android:readPermission", permissions);
        rename(node, "android:writePermission", permissions);
        String affinity = node.getAttribute("android:taskAffinity");
        if (!affinity.isEmpty() && !affinity.startsWith(":")) node.setAttribute("android:taskAffinity", CLONE + "." + affinity);
        for (Element child : children(node)) rewrite(child, permissions);
    }

    private static void rename(Element node, String attr, Map<String, String> permissions) {
        String replacement = permissions.get(node.getAttribute(attr));
        if (replacement != null) node.setAttribute(attr, replacement);
    }
}
