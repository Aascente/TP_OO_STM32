import javax.imageio.ImageIO;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class GenerateSnakeImages {
    public static void main(String[] args) {
        try {
            // Générer les images pour la tête (déjà fait, mais on les refait pour être sûr)
            generateDirectionalImages("assets/snake/snake_head.png", "snake_head");
            
            // Générer les images pour le corps
            generateDirectionalImages("assets/snake/snake_body.png", "snake_body");
            
            // Générer les images pour la queue
            generateDirectionalImages("assets/snake/snake_tail.png", "snake_tail");
            
            System.out.println("All snake images generated successfully!");
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void generateDirectionalImages(String inputPath, String baseName) throws IOException {
        BufferedImage original = ImageIO.read(new File(inputPath));
        int width = original.getWidth();
        int height = original.getHeight();
        
        // RIGHT: originale
        saveImage(original, "assets/snake/" + baseName + "_right.png");
        
        // LEFT: flip horizontal
        BufferedImage left = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        AffineTransform txLeft = AffineTransform.getScaleInstance(-1, 1);
        txLeft.translate(-width, 0);
        AffineTransformOp opLeft = new AffineTransformOp(txLeft, AffineTransformOp.TYPE_NEAREST_NEIGHBOR);
        left = opLeft.filter(original, left);
        saveImage(left, "assets/snake/" + baseName + "_left.png");
        
        // UP: rotate -90°
        BufferedImage up = new BufferedImage(height, width, BufferedImage.TYPE_INT_ARGB);
        AffineTransform txUp = new AffineTransform();
        txUp.translate(0, width);
        txUp.rotate(-Math.PI / 2);
        AffineTransformOp opUp = new AffineTransformOp(txUp, AffineTransformOp.TYPE_NEAREST_NEIGHBOR);
        up = opUp.filter(original, up);
        saveImage(up, "assets/snake/" + baseName + "_up.png");
        
        // DOWN: rotate +90°
        BufferedImage down = new BufferedImage(height, width, BufferedImage.TYPE_INT_ARGB);
        AffineTransform txDown = new AffineTransform();
        txDown.translate(height, 0);
        txDown.rotate(Math.PI / 2);
        AffineTransformOp opDown = new AffineTransformOp(txDown, AffineTransformOp.TYPE_NEAREST_NEIGHBOR);
        down = opDown.filter(original, down);
        saveImage(down, "assets/snake/" + baseName + "_down.png");
    }
    
    private static void saveImage(BufferedImage image, String outputPath) throws IOException {
        ImageIO.write(image, "png", new File(outputPath));
        System.out.println("Saved: " + outputPath);
    }
}
