
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class Main {

    public static void main(String[] args) {

        try {
            File inputFile = new File("original.jpg").getAbsoluteFile();

            System.out.println("===== IMAGE FILTER PROGRAM =====");
            System.out.println("Looking for: " + inputFile);
            System.out.println("File exists: " + inputFile.exists());
            System.out.println("File size: " + inputFile.length() + " bytes");

            System.out.println("\nAvailable JPG readers:");

            ImageIO.getImageReadersBySuffix("jpg")
                    .forEachRemaining(reader ->
                            System.out.println(reader.getClass().getName()));

            BufferedImage original = ImageIO.read(inputFile);

            if (original == null) {
                System.out.println("\nJava found no reader for this image.");
                return;
            }

            System.out.println("\nImage loaded successfully!");
            System.out.println("Width: " + original.getWidth());
            System.out.println("Height: " + original.getHeight());

            File outputFolder = new File("output");
            outputFolder.mkdirs();

            saveImage(grayscale(original), "output/grayscale.png");
            saveImage(inverted(original), "output/inverted.png");
            saveImage(brightened(original), "output/brightened.png");
            saveImage(darkened(original), "output/darkened.png");

            System.out.println("\nAll four filtered images saved!");
            System.out.println("Check your output folder.");

        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static BufferedImage grayscale(BufferedImage image) {

        BufferedImage result = new BufferedImage(
                image.getWidth(), image.getHeight(),
                BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {

                int rgb = image.getRGB(x, y);

                int red = (rgb >> 16) & 255;
                int green = (rgb >> 8) & 255;
                int blue = rgb & 255;

                int gray = (red + green + blue) / 3;

                result.setRGB(x, y,
                        (gray << 16) | (gray << 8) | gray);
            }
        }

        return result;
    }

    public static BufferedImage inverted(BufferedImage image) {

        BufferedImage result = new BufferedImage(
                image.getWidth(), image.getHeight(),
                BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {

                int rgb = image.getRGB(x, y);

                int red = 255 - ((rgb >> 16) & 255);
                int green = 255 - ((rgb >> 8) & 255);
                int blue = 255 - (rgb & 255);

                result.setRGB(x, y,
                        (red << 16) | (green << 8) | blue);
            }
        }

        return result;
    }

    public static BufferedImage brightened(BufferedImage image) {
        return adjustBrightness(image, 40);
    }

    public static BufferedImage darkened(BufferedImage image) {
        return adjustBrightness(image, -40);
    }

    public static BufferedImage adjustBrightness(
            BufferedImage image, int amount) {

        BufferedImage result = new BufferedImage(
                image.getWidth(), image.getHeight(),
                BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {

                int rgb = image.getRGB(x, y);

                int red = Math.max(0, Math.min(255,
                        ((rgb >> 16) & 255) + amount));

                int green = Math.max(0, Math.min(255,
                        ((rgb >> 8) & 255) + amount));

                int blue = Math.max(0, Math.min(255,
                        (rgb & 255) + amount));

                result.setRGB(x, y,
                        (red << 16) | (green << 8) | blue);
            }
        }

        return result;
    }

    public static void saveImage(BufferedImage image, String path)
            throws IOException {

        ImageIO.write(image, "png", new File(path));
    }
}
