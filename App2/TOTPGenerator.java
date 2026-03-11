import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

// Core logic for 2FA token sequence generation 
public class TOTPGenerator {
    // Same hardcoded secret utilized in App1's TOTPHelper
    private static final String SECRET = "JAVAPROJECT2026SECRET";

    // Revolve standard 30s tokens based on standard unix time format
    public static String generateCurrentTOTP() {
        long timeStep = System.currentTimeMillis() / 30000L;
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
    
    // Check timing boundaries
    public static int getRemainingSeconds() {
        long currentTimeMillis = System.currentTimeMillis();
        long elapsedInWindow = currentTimeMillis % 30000;
        return (int) (30 - (elapsedInWindow / 1000));
    }
}
