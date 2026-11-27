package net.contargo.twitterclone.post;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/post")
public class PostController {

    private final PostService postService;

    @PreAuthorize("permitAll()")
    @GetMapping("/timeline")
    public List<PostView> getLatestPosts() {
        return postService.getLatestPosts();
    }

    @PreAuthorize("permitAll()")
    @GetMapping("/timeline/{id}")
    public List<PostView> getPostsBeforeId(@PathVariable @NotNull Long id) {
        return postService.getPostsBeforeId(id);
    }
}
