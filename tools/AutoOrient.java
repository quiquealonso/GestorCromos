import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

public class AutoOrient {
    public static void main(String[] args) throws Exception {
        String base = "e:\\workspaceIG\\GestorCromos\\src\\resources\\images";
        boolean enforcePortrait = false;
        for (String a : args) {
            if ("portrait".equalsIgnoreCase(a) || "--portrait".equalsIgnoreCase(a)) enforcePortrait = true;
            if (a.startsWith("base=")) base = a.substring(5);
        }
        processDir(new File(base), enforcePortrait);
        System.out.println("Done.");
    }

    private static void processDir(File dir, boolean enforcePortrait) throws Exception {
        if (!dir.isDirectory()) return;
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.isDirectory()) {
                processDir(f, enforcePortrait);
                continue;
            }
            String name = f.getName().toLowerCase();
            if (name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png")) {
                try {
                    byte[] data = null;
                    int orient = 1;
                    boolean isJpeg = name.endsWith(".jpg") || name.endsWith(".jpeg");
                    if (isJpeg) {
                        try (InputStream is = new FileInputStream(f)) { data = is.readAllBytes(); orient = readExifOrientation(data); }
                    }
                    BufferedImage bi = ImageIO.read(f);
                    if (bi == null) {
                        System.out.println("Can't read image: " + f.getPath());
                        continue;
                    }
                    BufferedImage rotated = transformForOrientation(bi, orient);
                    if (rotated == null) {
                        // no EXIF-based transform needed
                        rotated = bi;
                    }

                    // If user requested portrait enforcement, rotate if landscape
                    if (enforcePortrait && rotated.getWidth() > rotated.getHeight()) {
                        BufferedImage p = rotate90CW(rotated);
                        if (p != null) rotated = p;
                    }

                    // If the final image is the same object as read and EXIF was 1 and no portrait change, skip
                    boolean needWrite = true;
                    if (isJpeg) {
                        if (orient == 1 && rotated == bi && !(enforcePortrait && bi.getWidth() > bi.getHeight())) {
                            System.out.println("Skipping (no change): " + f.getPath());
                            needWrite = false;
                        }
                    } else {
                        // PNG: if no change in dimensions and same object, skip
                        if (rotated == bi && !(enforcePortrait && bi.getWidth() > bi.getHeight())) {
                            System.out.println("Skipping (no change): " + f.getPath());
                            needWrite = false;
                        }
                    }

                    if (needWrite) {
                        String format = name.endsWith(".png") ? "png" : "jpg";
                        boolean ok = ImageIO.write(rotated, format, f);
                        System.out.println("Rewrote: " + f.getPath() + " (format=" + format + ", orient=" + orient + ") -> wrote=" + ok);
                    }
                } catch (Exception e) {
                    System.out.println("Error processing " + f.getPath() + ": " + e.getMessage());
                }
            }
        }
    }

    private static BufferedImage transformForOrientation(BufferedImage img, int orientation) {
        int w = img.getWidth();
        int h = img.getHeight();
        AffineTransform tx = new AffineTransform();
        int newW = w, newH = h;
        switch (orientation) {
            case 3: // 180
                tx.translate(w, h);
                tx.rotate(Math.toRadians(180));
                break;
            case 6: // 90 CW
                tx.translate(h, 0);
                tx.rotate(Math.toRadians(90));
                newW = h; newH = w;
                break;
            case 8: // 270 CW
                tx.translate(0, w);
                tx.rotate(Math.toRadians(270));
                newW = h; newH = w;
                break;
            default:
                return null;
        }
        AffineTransformOp op = new AffineTransformOp(tx, AffineTransformOp.TYPE_BICUBIC);
        int destType = img.getColorModel() != null && img.getColorModel().hasAlpha() ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB;
        BufferedImage dest = new BufferedImage(newW, newH, destType);
        op.filter(img, dest);
        return dest;
    }

    // Rotate 90 degrees clockwise
    private static BufferedImage rotate90CW(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        AffineTransform tx = new AffineTransform();
        tx.translate(h, 0);
        tx.rotate(Math.toRadians(90));
        AffineTransformOp op = new AffineTransformOp(tx, AffineTransformOp.TYPE_BICUBIC);
        int destType = img.getColorModel() != null && img.getColorModel().hasAlpha() ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB;
        BufferedImage dest = new BufferedImage(h, w, destType);
        op.filter(img, dest);
        return dest;
    }

    // Parse JPEG EXIF orientation tag (0x0112). Returns 1 if unknown or not present.
    private static int readExifOrientation(byte[] data) {
        if (data == null || data.length < 12) return 1;
        try {
            int i = 0;
            if ((data[0] & 0xFF) == 0xFF && (data[1] & 0xFF) == 0xD8) {
                i = 2;
                while (i + 4 < data.length) {
                    if ((data[i] & 0xFF) != 0xFF) break;
                    int marker = data[i+1] & 0xFF;
                    int length = ((data[i+2] & 0xFF) << 8) | (data[i+3] & 0xFF);
                    if (marker == 0xE1) {
                        int exifStart = i + 4;
                        if (exifStart + 6 < data.length && data[exifStart] == 'E' && data[exifStart+1] == 'x' && data[exifStart+2] == 'i' && data[exifStart+3] == 'f' && data[exifStart+4] == 0 && data[exifStart+5] == 0) {
                            int tiffStart = exifStart + 6;
                            boolean little = false;
                            if (tiffStart + 8 < data.length) {
                                if (data[tiffStart] == 'I' && data[tiffStart+1] == 'I') little = true;
                                else if (data[tiffStart] == 'M' && data[tiffStart+1] == 'M') little = false;
                                else return 1;
                                int ifdOffset = readInt(data, tiffStart+4, little);
                                int ifdStart = tiffStart + ifdOffset;
                                if (ifdStart + 2 < data.length) {
                                    int entries = readShort(data, ifdStart, little);
                                    int entryStart = ifdStart + 2;
                                    for (int e = 0; e < entries; e++) {
                                        int off = entryStart + e*12;
                                        if (off + 12 <= data.length) {
                                            int tag = readShort(data, off, little);
                                            if (tag == 0x0112) {
                                                int val = readInt(data, off+8, little);
                                                return val & 0xFFFF;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    i += 2 + length;
                }
            }
        } catch (Exception ignored) {}
        return 1;
    }

    private static int readShort(byte[] data, int off, boolean little) {
        if (little) return ((data[off] & 0xFF) | ((data[off+1] & 0xFF) << 8));
        return (((data[off] & 0xFF) << 8) | (data[off+1] & 0xFF));
    }

    private static int readInt(byte[] data, int off, boolean little) {
        if (little) return ((data[off] & 0xFF) | ((data[off+1] & 0xFF) << 8) | ((data[off+2] & 0xFF) << 16) | ((data[off+3] & 0xFF) << 24));
        return (((data[off] & 0xFF) << 24) | ((data[off+1] & 0xFF) << 16) | ((data[off+2] & 0xFF) << 8) | (data[off+3] & 0xFF));
    }
}