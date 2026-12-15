import java.io.*;
import java.lang.reflect.*;
public class Probe {
    public static void main(String[] a) throws Exception {
        BufferedReader r = new BufferedReader(new FileReader(a[0]));
        String l;
        while ((l = r.readLine()) != null) {
            l = l.trim(); if (l.isEmpty()) continue;
            try {
                Class<?> c = Class.forName(l, false, Probe.class.getClassLoader());
                StringBuilder s = new StringBuilder();
                for (Method m : c.getDeclaredMethods()) s.append(m.getName()).append(' ');
                System.out.println("FOUND " + l + " (" + c.getClassLoader() + ") methods: " + s);
            } catch (Throwable t) { System.out.println("missing " + l); }
        }
    }
}
