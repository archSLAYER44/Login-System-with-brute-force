import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import org.apache.commons.codec.binary.Base32;

/**
 * TOTP (Time-based One-Time Password) helper — now standards-compliant.
 * Uses Base32-encoded secrets so it works with Google Authenticator, AWS, GitHub, etc.
 */
public class TOTPHelper {

    private static final Base32 base32 = new Base32();

    /**
     * Generates a random 20-byte secret and returns it as a Base32 string.
     * This is called once during user registration.
     */
    public static String generateSecret() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[20]; // 160 bits — standard for TOTP
        random.nextBytes(bytes);
        return base32.encodeToString(bytes);
    }

    /**
     * Generates a 6-digit TOTP code for a given Base32 secret and time step.
     * This follows RFC 6238 (TOTP) and RFC 4226 (HOTP) standards.
     */
    public static String generateTOTP(String base32Secret, long timeStep) {
        try {
            // Decode the Base32 secret into raw bytes
            byte[] key = base32.decode(base32Secret);
            // Convert the time step counter into an 8-byte big-endian array
            byte[] data = ByteBuffer.allocate(8).putLong(timeStep).array();

            // Create HMAC-SHA1 hash of the time step using the secret key
            SecretKeySpec signKey = new SecretKeySpec(key, "HmacSHA1");
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(signKey);
            byte[] hash = mac.doFinal(data);

            // Dynamic truncation — extract a 4-byte segment from the hash
            int offset = hash[hash.length - 1] & 0xf;
            long truncatedHash = (hash[offset] & 0x7f) << 24 |
                                 (hash[offset + 1] & 0xff) << 16 |
                                 (hash[offset + 2] & 0xff) << 8 |
                                 (hash[offset + 3] & 0xff);

            // Take the last 6 digits
            truncatedHash %= 1000000;
            return String.format("%06d", truncatedHash);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            e.printStackTrace();
            return "000000";
        }
    }

    /**
     * Verifies a 2FA code against a specific user's Base32 secret.
     * Checks both the current and previous 30-second window for leniency.
     */
    public static boolean verifyCode(String base32Secret, String code) {
        long timeStep = System.currentTimeMillis() / 30000L;
        String currentCode = generateTOTP(base32Secret, timeStep);
        String previousCode = generateTOTP(base32Secret, timeStep - 1);
        return code.equals(currentCode) || code.equals(previousCode);
    }
}
