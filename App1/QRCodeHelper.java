import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.awt.image.BufferedImage;
import java.net.URLEncoder;
import java.io.UnsupportedEncodingException;

/**
 * Generates QR codes for TOTP setup.
 * Uses ZXing library to render the standard otpauth:// URI as a QR image.
 * Users scan this QR with Google Authenticator, Authy, or our upgraded App2.
 */
public class QRCodeHelper {

    // The issuer name that appears in authenticator apps
    private static final String ISSUER = "LoginSystem";

    /**
     * Builds the standard otpauth:// URI used by all authenticator apps.
     * Format: otpauth://totp/Issuer:username?secret=BASE32SECRET&issuer=Issuer
     */
    public static String buildOtpAuthUri(String username, String base32Secret) {
        try {
            String encodedIssuer = URLEncoder.encode(ISSUER, "UTF-8");
            String encodedUser = URLEncoder.encode(username, "UTF-8");
            return String.format("otpauth://totp/%s:%s?secret=%s&issuer=%s",
                    encodedIssuer, encodedUser, base32Secret, encodedIssuer);
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Generates a QR code image from the otpauth URI.
     * Returns a BufferedImage that can be displayed in a Swing JLabel.
     */
    public static BufferedImage generateQRCodeImage(String username, String base32Secret,
                                                     int width, int height) {
        String uri = buildOtpAuthUri(username, base32Secret);
        try {
            QRCodeWriter qrWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrWriter.encode(uri, BarcodeFormat.QR_CODE, width, height);

            // Convert the bit matrix to a BufferedImage (black and white)
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    image.setRGB(x, y, bitMatrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF);
                }
            }
            return image;
        } catch (WriterException e) {
            e.printStackTrace();
            return null;
        }
    }
}
