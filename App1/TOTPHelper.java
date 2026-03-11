import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

// Helper to manually calculate standard TOTP tokens
public class TOTPHelper {
    // Must be identical globally to establish standard sync
    public static final String SECRET = "JAVAPROJECT2026SECRET";

    // Revolve standard 30s tokens based on standard unix time format
    public static String generateTOTP(long timeStep) {
        try {
            byte[] key = SECRET.getBytes(); // Simple raw string byte encoding
            byte[] data = ByteBuffer.allocate(8).putLong(timeStep).array();

            SecretKeySpec signKey = new SecretKeySpec(key, "HmacSHA1");
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(signKey);
            byte[] hash = mac.doFinal(data);

            int offset = hash[19] & 0xf;
            long truncatedHash = (hash[offset] & 0x7f) << 24 |
                                 (hash[offset + 1] & 0xff) << 16 |
                                 (hash[offset + 2] & 0xff) << 8 |
                                 (hash[offset + 3] & 0xff);

            truncatedHash %= 1000000;
            return String.format("%06d", truncatedHash);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            e.printStackTrace();
            return "000000";
        }
    }

    // Accepts given passcode logic across a time-window scope
    public static boolean verifyCode(String code) {
        long timeStep = System.currentTimeMillis() / 30000L;
        String currentCode = generateTOTP(timeStep);
        String previousCode = generateTOTP(timeStep - 1);
        
        // Return valid if entered token mirrors what it should be
        return code.equals(currentCode) || code.equals(previousCode);
    }
}
