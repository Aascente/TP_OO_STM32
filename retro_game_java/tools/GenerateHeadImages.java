import javax.imageio.ImageIO;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class GenerateHeadImages {
    public static void main(String[] args) {
        try {
            String inputPath = "assets/snake/snake_head.png";
            BufferedImage original = ImageIO.read(new File(inputPath));
            
            int width = original.getWidth();
            int height = original.getHeight();
            
            // RIGHT: originale (tête vers la droite)
            saveImage(original, "assets/snake/snake_head_right.png");
            
            // LEFT: flip horizontal (tête vers la gauche)
            BufferedImage left = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            AffineTransform txLeft = AffineTransform.getScaleInstance(-1, 1);
            txLeft.translate(-width, 0);
            AffineTransformOp opLeft = new AffineTransformOp(txLeft, AffineTransformOp.TYPE_NEAREST_NEIGHBOR);
            left = opLeft.filter(original, left);
            saveImage(left, "assets/snake/snake_head_left.png");
            
            // UP: rotate -90° (tête vers le haut)
            // Pour pointer vers le haut, on tourne l'image originale (droite) de -90°
            BufferedImage up = new BufferedImage(height, width, BufferedImage.TYPE_INT_ARGB);
            AffineTransform txUp = new AffineTransform();
            txUp.translate(0, width);  // Translation pour centrer la rotation
            txUp.rotate(-Math.PI / 2);  // -90 degrés
            AffineTransformOp opUp = new AffineTransformOp(txUp, AffineTransformOp.TYPE_NEAREST_NEIGHBOR);
            up = opUp.filter(original, up);
            saveImage(up, "assets/snake/snake_head_up.png");
            
            // DOWN: rotate +90° (tête vers le bas)
            BufferedImage down = new BufferedImage(height, width, BufferedImage.TYPE_INT_ARGB);
            AffineTransform txDown = new AffineTransform();
            txDown.translate(height, 0);  // Translation pour centrer la rotation
            txDown.rotate(Math.PI / 2);   // +90 degrés
            AffineTransformOp opDown = new AffineTransformOp(txDown, AffineTransformOp.TYPE_NEAREST_NEIGHBOR);
            down = opDown.filter(original, down);
            saveImage(down, "assets/snake/snake_head_down.png");
            
            System.out.println("All head images regenerated successfully!");
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void saveImage(BufferedImage image, String outputPath) throws IOException {
        ImageIO.write(image, "png", new File(outputPath));
        System.out.println("Saved: " + outputPath);
    }
}
