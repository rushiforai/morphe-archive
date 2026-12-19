package local.privatecar;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Convert a single UV-mapped OBJ into the triangle subset used by Waze. */
final class Mesh {
    private final List<double[]> vertices = new ArrayList<>(), uv = new ArrayList<>(), normals = new ArrayList<>();
    private final List<int[]> faces = new ArrayList<>();

    private static void require(boolean ok, String why) throws IOException {
        if (!ok) throw new IOException(why);
    }

    private static double[] vector(String[] fields, int count) throws IOException {
        require(fields.length > count, "Incomplete OBJ coordinate");
        double[] v = new double[count];
        for (int i = 0; i < count; i++) {
            v[i] = Double.parseDouble(fields[i+1]);
            require(Math.abs(v[i]) <= 1e7, "Invalid OBJ coordinate");
        }
        return v;
    }

    private static int index(String token, int count) throws IOException {
        int n = Integer.parseInt(token);
        if (n < 0) n += count + 1;
        require(n > 0 && n <= count, "OBJ face refers to a missing coordinate");
        return n;
    }

    private static double[] unit(double[] v) throws IOException {
        double len = Math.sqrt(v[0]*v[0] + v[1]*v[1] + v[2]*v[2]);
        require(len > 0, "Degenerate triangle or zero normal");
        for (int i=0; i<3; i++) v[i] /= len;
        return v;
    }

    private void face(String[] fields) throws IOException {
        require(fields.length == 4 || fields.length == 5, "Triangulate the OBJ before importing");
        int[][] corners = new int[fields.length-1][3];
        for (int i=0; i<corners.length; i++) {
            String[] ref = fields[i+1].split("/", -1);
            require(ref.length >= 2 && ref.length <= 3 && !ref[1].isEmpty(), "Export the OBJ with UV coordinates");
            corners[i][0] = index(ref[0], vertices.size());
            corners[i][1] = index(ref[1], uv.size());
            if (ref.length == 3 && !ref[2].isEmpty()) corners[i][2] = index(ref[2], normals.size());
        }
        for (int j=2; j<corners.length; j++) {
            require(faces.size() < 20000, "Limit the model to 20,000 triangles");
            int[] tri = new int[9];
            System.arraycopy(corners[0], 0, tri, 0, 3);
            System.arraycopy(corners[j-1], 0, tri, 3, 3);
            System.arraycopy(corners[j], 0, tri, 6, 3);
            faces.add(tri);
        }
    }

    private double[] edge(int start, int end) {
        double[] a = vertices.get(start-1), b = vertices.get(end-1);
        return new double[]{b[0]-a[0], b[1]-a[1], b[2]-a[2]};
    }

    private void completeNormals() throws IOException {
        for (int[] t : faces) {
            if (t[2] != 0 && t[5] != 0 && t[8] != 0) continue;
            double[] a = edge(t[0], t[3]), b = edge(t[0], t[6]);
            normals.add(unit(new double[]{a[1]*b[2]-a[2]*b[1], a[2]*b[0]-a[0]*b[2], a[0]*b[1]-a[1]*b[0]}));
            t[2] = t[5] = t[8] = normals.size();
        }
    }

    void convert(byte[] data, OutputStream out) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(data), StandardCharsets.UTF_8));
        String line;
        while ((line = in.readLine()) != null) {
            require(line.length() <= 4096, "OBJ line too long");
            int comment = line.indexOf('#');
            if (comment >= 0) line = line.substring(0, comment);
            String[] fields = line.trim().split("\\s+", 10);
            switch (fields[0]) {
                case "v": vertices.add(vector(fields, 3)); break;
                case "vt": uv.add(vector(fields, 2)); break;
                case "vn": normals.add(unit(vector(fields, 3))); break;
                case "f": face(fields); break;
                default: break; // Never follow mtllib paths or external files.
            }
            require(vertices.size() <= 60000 && uv.size() <= 60000 && normals.size() <= 60000, "OBJ too complex");
        }
        require(!faces.isEmpty(), "No textured faces found in OBJ");
        completeNormals();
        require(normals.size() <= 65535, "Too many normals");
        double[] low = vertices.get(0).clone(), high = low.clone();
        for (double[] v : vertices) for (int i=0; i<3; i++) {
            low[i] = Math.min(low[i], v[i]);
            high[i] = Math.max(high[i], v[i]);
        }
        double span = Math.max(high[0]-low[0], Math.max(high[1]-low[1], high[2]-low[2]));
        require(span > 1e-8, "OBJ has no usable size");
        for (double[] v : vertices) {
            for (int i=0; i<3; i++) v[i] = (v[i]-low[i] - (i==2 ? 0 : (high[i]-low[i])/2))*2/span;
        }
        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(out, StandardCharsets.US_ASCII));
        writer.write("o PrivateCar\n");
        write(writer, "v", vertices);
        write(writer, "vt", uv);
        write(writer, "vn", normals);
        for (int[] t : faces) {
            writer.write("f");
            for (int i=0; i<9; i+=3) writer.write(" "+t[i]+"/"+t[i+1]+"/"+t[i+2]);
            writer.write("\n");
        }
        writer.flush();
    }

    private static void write(Writer out, String tag, List<double[]> vectors) throws IOException {
        java.text.DecimalFormat fmt = new java.text.DecimalFormat("0.000000", java.text.DecimalFormatSymbols.getInstance(Locale.US));
        for (double[] row : vectors) {
            out.write(tag);
            for (double x : row) out.write(" " + fmt.format(x));
            out.write("\n");
        }
    }
}
