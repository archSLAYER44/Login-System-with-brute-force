import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import org.apache.commons.codec.binary.Base32;

/**
 * Core logic for 2FA token sequence generation.
 * Upgraded to accept per-account Base32 secrets instead of a global shared one.
 */
public class TOTPGenerator {

    private static final Base32 base32 = new Base32();

    /**
     * Generates a 6-digit TOTP code for the current 30s window using the given Base32 secret.
     * Matches the exact algorithm in App1's TOTPHelper to ensure sync.
     */
    public static String generateCurrentTOTP(String base32Secret) {
        if (base32Secret == null || base32Secret.isEmpty()) return "000000";
        
        long timeStep = System.currentTimeMillis() / 30000L;
        try {
            // Decode standard Base32 string to raw bytes
            byte[] key = base32.decode(base32Secret);
            byte[] data = ByteBuffer.allocate(8).putLong(timeStep).array();

            SecretKeySpec signKey = new SecretKeySpec(key, "HmacSHA1");
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(signKey);
            byte[] hash = mac.doFinal(data);

            // Dynamic truncation (RFC 4226)
            int offset = hash[hash.length - 1] & 0xf;
            long truncatedHash = (hash[offset] & 0x7f) << 24 |
                                 (hash[offset + 1] & 0xff) << 16 |
                                 (hash[offset + 2] & 0xff) << 8 |
                                 (hash[offset + 3] & 0xff);

            truncatedHash %= 1000000;
            return String.format("%06d", truncatedHash);
        } catch (NoSuchAlgorithmException | InvalidKeyException | IllegalArgumentException e) {
            e.printStackTrace();
            return "ERROR ";
        }
    }
    
    /**
     * Returns seconds remaining (0-30) until the current time step expires.
     */
    public static int getRemainingSeconds() {
        long currentTimeMillis = System.currentTimeMillis();
        long elapsedInWindow = currentTimeMillis % 30000;
        return (int) (30 - (elapsedInWindow / 1000));
    }
}
