package android.graphics;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;

// Rasterize the production draw commands using Java2D on an opaque synthetic target.
public class Canvas {
    private final Bitmap bitmap;
    public Canvas(Bitmap bitmap) { this.bitmap = bitmap; }
    public void drawRect(float x,float y,float endX,float endY,Paint p) {
        draw(new Rectangle2D.Float(x,y,endX-x,endY-y),p);
    }
    public void drawCircle(float x,float y,float r,Paint p) {
        draw(new Ellipse2D.Float(x-r,y-r,2*r,2*r),p);
    }
    public void drawPath(Path path,Paint p) { draw(path,p); }
    public void drawLine(float x,float y,float endX,float endY,Paint p) { draw(new Line2D.Float(x,y,endX,endY),p); }
    private void draw(Shape shape, Paint p) {
        Rectangle bounds = shape.getBounds();
        bounds.grow(3,3);
        bounds = bounds.intersection(new Rectangle(bitmap.getWidth(),bitmap.getHeight()));
        if (bounds.isEmpty()) return;
        BufferedImage layer = new BufferedImage(bounds.width,bounds.height,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = layer.createGraphics();
        g.translate(-bounds.x,-bounds.y);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(p.color);
        g.setStroke(new BasicStroke(p.width,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        if (p.style == Paint.Style.FILL) g.fill(shape); else g.draw(shape);
        g.dispose();
        for (int y=0;y<bounds.height;y++) for (int x=0;x<bounds.width;x++) {
            int src = layer.getRGB(x,y);
            int index = (y+bounds.y)*bitmap.getWidth()+x+bounds.x;
            int dst = bitmap.pixels[index];
            float alpha = (src >>> 24)/255f;
            int rgb = 0xff000000;
            for (int shift=0;shift<=16;shift+=8) {
                int b = (dst >>> shift)&255;
                int s = (src >>> shift)&255;
                float value = s;
                if (p.blend == PorterDuff.Mode.SCREEN) value = 255-(255-b)*(255-s)/255f;
                if (p.blend == PorterDuff.Mode.OVERLAY) value = b<128 ? 2*b*s/255f : 255-2*(255-b)*(255-s)/255f;
                rgb |= Math.round(b+(value-b)*alpha) << shift;
            }
            bitmap.pixels[index] = rgb;
        }
    }
}
