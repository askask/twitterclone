package net.contargo.twitterclone.post;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/post")
public class PostController {

    private final PostService postService;

    @PreAuthorize("permitAll()")
    @GetMapping("/timeline")
    @ApiResponse(responseCode = "200", content = {@Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = PostView.class)))})
    public List<PostView> getLatestPosts() {
        return postService.getLatestPosts();
    }

    @PreAuthorize("permitAll()")
    @GetMapping("/timeline/{id}")
    @ApiResponse(responseCode = "200", content = {@Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = PostView.class)))})
    public List<PostView> getPostsBeforeId(@PathVariable @NotNull Long id) {
        return postService.getPostsBeforeId(id);
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public void createPost(@RequestBody String text, @AuthenticationPrincipal @NotNull Jwt principal) {
        postService.createPost(text, principal);
    }
}
