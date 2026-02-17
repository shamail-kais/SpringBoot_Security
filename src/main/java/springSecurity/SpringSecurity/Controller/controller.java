package springSecurity.SpringSecurity.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import springSecurity.SpringSecurity.Entity.user;
import springSecurity.SpringSecurity.Repository.userRepository;
import springSecurity.SpringSecurity.Service.userService;
import springSecurity.SpringSecurity.Utils.JWTUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping // optional base path
public class controller {

    private final userService userService;
    private final userRepository userRepository;
    private final JWTUtils jwtUtils;
    private final PasswordEncoder passwordEncoder;

    // Constructor injection
    public controller(userService userService,
                      userRepository userRepository,
                      JWTUtils jwtUtils,
                      PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.jwtUtils = jwtUtils;
        this.passwordEncoder = passwordEncoder;
    }

    // Simple hello endpoint
    @GetMapping("/hello")
    public String hello() {
        return "Hello world";
    }

    // Get all users
    @GetMapping("/users")
    public List<user> getAllUsers() {
        return userService.getAllUsers();
    }

    // Register user
    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@RequestBody Map<String, String> body) {
        String name = body.get("name");
        String email = body.get("email");
        String password = body.get("password");

        // Check if email already exists
        if (userRepository.findByEmail(email).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Email already exists");
        }

        // Encode password before saving
        String encodedPassword = passwordEncoder.encode(password);

        // Save user
        userService.createuser(user.builder()
                .name(name)
                .email(email)
                .password(encodedPassword)
                .build());

        return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully");
    }

    // Login user
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String password = body.get("password");

        // Find user by email
        Optional<user> userOptional = userRepository.findByEmail(email);
        if (userOptional.isEmpty()) {
            return new ResponseEntity<>("User not registered", HttpStatus.UNAUTHORIZED);
        }

        user existingUser = userOptional.get();

        // Verify password
        if (!passwordEncoder.matches(password, existingUser.getPassword())) {
            return new ResponseEntity<>("Invalid password", HttpStatus.UNAUTHORIZED);
        }

        // Generate JWT token
        String token = jwtUtils.generateToken(email);

        // Return token and email
        return ResponseEntity.ok(Map.of(
                "email", email,
                "token", token
        ));
    }
}
