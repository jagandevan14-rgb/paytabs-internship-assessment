import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class GeneratePasswordHash {

    public static void main(String[] args) throws Exception {

        BufferedReader reader = new BufferedReader(
            new InputStreamReader(
                System.in, StandardCharsets.UTF_8
            )
        );

        String password = reader.readLine();

        if (password == null || password.length() < 12
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                "Password must be at least 12 characters and at most 72 UTF-8 bytes"
            );
        }

        System.out.println(
            new BCryptPasswordEncoder(12).encode(password)
        );
    }
}
