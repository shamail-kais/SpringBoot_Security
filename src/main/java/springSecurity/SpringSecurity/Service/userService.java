package springSecurity.SpringSecurity.Service;

import lombok.RequiredArgsConstructor;
import springSecurity.SpringSecurity.Entity.user;
import springSecurity.SpringSecurity.Repository.userRepository;

import java.util.List;
import java.util.Optional;

@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class userService {

    private final userRepository userRepository;

    public List<user> getAllUsers() {
        return userRepository.findAll();
    }

    public user createuser(user newUser){
      return userRepository.save(newUser);
    };

    public Optional<user> findByEmail(String email){
        return userRepository.findByEmail(email);
    }
}
