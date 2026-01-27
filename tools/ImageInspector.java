import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

public class ImageInspector {
    public static void main(String[] args) throws Exception {
        String base = "e:\\workspaceIG\\GestorCromos\\src\\resources\\images";
        String[] folders = new String[] {"athletic", "real_madrid"};
        for (String f : folders) {
            File dir = new File(base + File.separator + f);
            if (!dir.exists() || !dir.isDirectory()) {
                System.out.println("Folder not found: " + dir.getAbsolutePath());
                continue;
            }
            System.out.println("--- Folder: " + f + " ---");
            File[] files = dir.listFiles();
            if (files == null) continue;
            for (File img : files) {
                try {
                    BufferedImage bi = ImageIO.read(img);
                    long size = img.length();
                    String name = img.getName();
                    int orient = 1;
                    if (name.toLowerCase().endsWith(".jpg") || name.toLowerCase().endsWith(".jpeg")) {
                        try (InputStream is = new FileInputStream(img)) {
                            byte[] data = is.readAllBytes();
                            orient = readExifOrientation(data);
                        } catch (Exception ignored) {}
                    }
                    System.out.printf("%s -> %s, size=%d, w=%d, h=%d, exifOrient=%d\n", f, img.getName(), size, bi.getWidth(), bi.getHeight(), orient);
                } catch (Exception e) {
                    System.out.println("ERROR reading: " + img.getName() + " -> " + e.getMessage());
                }
            }
        }
    }

    // Parse JPEG EXIF orientation tag (0x0112). Returns 1 if unknown or not present.
    private static int readExifOrientation(byte[] data) {
        if (data == null || data.length < 12) return 1;
        try {
            int i = 0;
            // check JPEG SOI
            if ((data[0] & 0xFF) == 0xFF && (data[1] & 0xFF) == 0xD8) {
                i = 2;
                while (i + 4 < data.length) {
                    if ((data[i] & 0xFF) != 0xFF) break;
                    int marker = data[i+1] & 0xFF;
                    int length = ((data[i+2] & 0xFF) << 8) | (data[i+3] & 0xFF);
                    if (marker == 0xE1) { // APP1 - may contain Exif
                        // check Exif header
                        int exifStart = i + 4;
                        if (exifStart + 6 < data.length && data[exifStart] == 'E' && data[exifStart+1] == 'x' && data[exifStart+2] == 'i' && data[exifStart+3] == 'f' && data[exifStart+4] == 0 && data[exifStart+5] == 0) {
                            int tiffStart = exifStart + 6;
                            // determine endianness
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