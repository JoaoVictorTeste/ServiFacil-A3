import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Hash de senhas.
 *
 * Formato novo (com sal aleatório):  pbkdf2$ITERACOES$SAL$HASH
 * Formato antigo (SHA-256 em hexadecimal, sem sal) continua sendo aceito no login
 * e é regravado no formato novo automaticamente (veja precisaAtualizar).
 */
public final class SenhaUtil {

    private static final String PREFIXO = "pbkdf2";
    private static final int ITERACOES = 120_000;
    private static final int SAL_BYTES = 16;
    private static final int HASH_BITS = 256;

    private SenhaUtil() {}

    public static String gerarHash(String senha) {
        byte[] sal = new byte[SAL_BYTES];
        new SecureRandom().nextBytes(sal);
        byte[] hash = pbkdf2(senha.toCharArray(), sal, ITERACOES);
        return PREFIXO + "$" + ITERACOES + "$" + b64(sal) + "$" + b64(hash);
    }

    public static boolean verificar(String senha, String guardado) {
        if (senha == null || guardado == null) return false;

        if (guardado.startsWith(PREFIXO + "$")) {
            String[] p = guardado.split("\\$");
            if (p.length != 4) return false;
            try {
                int iteracoes = Integer.parseInt(p[1]);
                byte[] sal = Base64.getDecoder().decode(p[2]);
                byte[] esperado = Base64.getDecoder().decode(p[3]);
                byte[] calculado = pbkdf2(senha.toCharArray(), sal, iteracoes);
                return MessageDigest.isEqual(calculado, esperado);
            } catch (IllegalArgumentException e) {
                return false;
            }
        }

        // formato antigo: SHA-256 em hexadecimal
        byte[] a = sha256Hex(senha).getBytes(StandardCharsets.UTF_8);
        byte[] b = guardado.trim().toLowerCase().getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(a, b);
    }

    /** true quando o hash salvo ainda está no formato antigo e deve ser regravado. */
    public static boolean precisaAtualizar(String guardado) {
        return guardado == null || !guardado.startsWith(PREFIXO + "$");
    }

    // ------------------------------------------------------------------
    private static byte[] pbkdf2(char[] senha, byte[] sal, int iteracoes) {
        try {
            PBEKeySpec spec = new PBEKeySpec(senha, sal, iteracoes, HASH_BITS);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao gerar hash da senha", e);
        }
    }

    private static String sha256Hex(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte x : bytes) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static String b64(byte[] b) {
        return Base64.getEncoder().encodeToString(b);
    }
}
