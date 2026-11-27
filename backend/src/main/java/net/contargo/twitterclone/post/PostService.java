package net.contargo.twitterclone.post;

import lombok.AllArgsConstructor;
import net.contargo.twitterclone.user.UserService;
import org.springframework.stereotype.Service;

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
}
