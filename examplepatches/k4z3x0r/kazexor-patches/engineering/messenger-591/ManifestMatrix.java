// Copyright (C) 2026 KazeXor contributors
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.patches.messenger;

import java.io.File;
import java.util.HashSet;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;

/** Offline integration check. Input is the locally decoded, unmodified base manifest. */
public final class ManifestMatrix {
    private static final String[] REMOVE = {"android.permission.WRITE_CONTACTS", "android.permission.ACCESS_FINE_LOCATION", "com.google.android.gms.permission.AD_ID"};
    private static final String[] KEEP = {"android.permission.READ_CONTACTS", "android.permission.ACCESS_COARSE_LOCATION", null};

    private static void check(boolean condition) {
        if (!condition) throw new AssertionError();
    }

    public static void main(String[] args) throws Exception {
        var factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        var original = factory.newDocumentBuilder().parse(new File(args[0])).getDocumentElement();
        for (int mask = 0; mask < 16; mask++) {
            for (int order = 0; order < 2; order++) {
                var root = (Element) original.cloneNode(true);
                boolean clone = (mask & 8) != 0;
                if (clone && order == 0) MessengerManifest.isolate(root);
                for (int i = 0; i < 3; i++) {
                    if ((mask & (1 << i)) != 0) MessengerManifest.remove(root, REMOVE[i], KEEP[i]);
                }
                if (clone && order == 1) MessengerManifest.isolate(root);
                var names = new HashSet<String>();
                var uses = root.getElementsByTagName("uses-permission");
                for (int i = 0; i < uses.getLength(); i++) names.add(((Element) uses.item(i)).getAttribute("android:name"));
                for (int i = 0; i < 3; i++) {
                    check(names.contains(REMOVE[i]) == ((mask & (1 << i)) == 0));
                    check(KEEP[i] == null || names.contains(KEEP[i]));
                }
                check(root.getAttribute("package").equals(clone ? "com.facebook.orca.x0r" : "com.facebook.orca"));
                var providers = ((Element) root.getElementsByTagName("application").item(0)).getElementsByTagName("provider");
                var authorities = new HashSet<String>();
                for (int i = 0; i < providers.getLength(); i++) {
                    for (String authority : ((Element) providers.item(i)).getAttribute("android:authorities").split(";")) {
                        check(authority.trim().startsWith("com.facebook.orca.x0r.") == clone);
                        check(authorities.add(authority.trim()));
                    }
                }
                check(authorities.size() == 24);
                var declarations = root.getElementsByTagName("permission");
                for (int i = 0; i < declarations.getLength(); i++) {
                    var permission = (Element) declarations.item(i);
                    check(permission.getAttribute("android:name").startsWith("com.facebook.orca.x0r.") == clone);
                    check(permission.getAttribute("android:protectionLevel").equals(((Element) original.getElementsByTagName("permission").item(i)).getAttribute("android:protectionLevel")));
                }
                check(mask != 0 || original.isEqualNode(root));
            }
        }
        System.out.println("16 selections x 2 orders passed");
    }
}
