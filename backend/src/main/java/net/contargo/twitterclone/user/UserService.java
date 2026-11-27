package net.contargo.twitterclone.user;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
public class UserService {

    private UserRepository userRepository;

    public User getOrCreateUser(String username) {
        Optional<User> user = userRepository.findByName(username);
        return user.orElseGet(() -> userRepository.save(new User(null, username)));
    }
}
