// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.app;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A method of the app, by its name in the one build the patches support, which was the app's last. R8 chose most of
 * these names, so in another build one could name something else: each says what else tells that build apart, and both
 * editions check that ({@link #problem}) whenever they look one up. Literals of its own prove the method. A source file
 * or a literal beside it only proves its class: there, look at the method in the app before you name it.
 */
public final class AppMethod {
    /** The class, as smali writes a type. */
    public final String owner;
    public final String name;
    /** Parameters and return type, as smali writes them. */
    public final String prototype;
    // What proves the method: its class's source file, and literals that it, or any method of its class, loads.
    private final String sourceFile;
    private final List<String> literals;
    private final boolean inClass;

    private AppMethod(String smali, String sourceFile, boolean inClass, String... literals) {
        int arrow = smali.indexOf("->");
        int parameters = smali.indexOf('(');
        if (!smali.startsWith("L") || arrow < 0 || parameters < arrow || smali.indexOf(')') < 0) {
            throw new IllegalArgumentException("Not a method: " + smali);
        }
        this.owner = smali.substring(0, arrow);
        this.name = smali.substring(arrow + 2, parameters);
        this.prototype = smali.substring(parameters);
        this.sourceFile = sourceFile;
        this.inClass = inClass;
        this.literals = Collections.unmodifiableList(Arrays.asList(literals));
    }

    /** A method whose class and own name R8 kept: the name is the proof. */
    public static AppMethod kept(String smali) {
        return new AppMethod(smali, null, false);
    }

    /** A method that loads each of these literals, whatever patches change in it. */
    public static AppMethod holding(String smali, String literal, String... more) {
        return new AppMethod(smali, null, false, join(literal, more));
    }

    /** A method in a class whose methods load each of these literals, whatever patches change in them. */
    public static AppMethod beside(String smali, String literal, String... more) {
        return new AppMethod(smali, null, true, join(literal, more));
    }

    /** A method of the class compiled from this source file, which loads each of these literals, if any. */
    public static AppMethod from(String sourceFile, String smali, String... literals) {
        return new AppMethod(smali, sourceFile, false, literals);
    }

    /** A renamed method with no literal near it: what else the same patch looks up proves the build. */
    public static AppMethod unproven(String smali) {
        return new AppMethod(smali, null, false);
    }

    private static String[] join(String literal, String... more) {
        String[] all = new String[more.length + 1];
        all[0] = literal;
        System.arraycopy(more, 0, all, 1, more.length);
        return all;
    }

    /** An app method's code as a patcher reads it. */
    public interface Code {
        /** The SourceFile attribute of the method's class, or null. */
        String sourceFile();

        /** Literals loaded by this method, or by its whole class, read only until the proof is complete. */
        Iterable<String> literals(boolean inClass);
    }

    /** Why the app's method with this name isn't the one meant, or null if it is. */
    public String problem(Code code) {
        if (sourceFile != null && !sourceFile.equals(code.sourceFile())) return this + " isn't from " + sourceFile;
        if (literals.isEmpty()) return null;
        Set<String> missing = new HashSet<>(literals);
        for (String literal : code.literals(inClass)) {
            if (missing.remove(literal) && missing.isEmpty()) return null;
        }
        return (inClass ? owner : this) + " doesn't hold " + literals;
    }

    /** The method as smali names it in a call. */
    @Override
    public String toString() {
        return owner + "->" + name + prototype;
    }
}
