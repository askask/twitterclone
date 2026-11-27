package net.contargo.twitterclone.post;

import lombok.AllArgsConstructor;
import net.contargo.twitterclone.user.User;
import net.contargo.twitterclone.user.UserService;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@AllArgsConstructor
public class PostService {

    private PostRepository postRepository;
    private UserService userService;

    List<PostView> getLatestPosts() {
        return postRepository.findTop20ByOrderByIdDesc();
    }

    List<PostView> getPostsBeforeId(Long id) {
        return postRepository.findTop20ByIdLessThanOrderByIdDesc(id);
    }

    void createPost(String text, Jwt principal) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Post cannot be null or blank");
        }
        if (text.length() > 280) {
            throw new PostTooLongException();
        }
        User user = userService.getOrCreateUser(principal.getClaim("preferred_username"));
        Post post = new Post(null, user, text, Instant.now());
        postRepository.save(post);
    }
}
