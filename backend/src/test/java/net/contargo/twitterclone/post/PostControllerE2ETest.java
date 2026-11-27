package net.contargo.twitterclone.post;

import net.contargo.twitterclone.user.User;
import net.contargo.twitterclone.user.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PostControllerE2ETest {

    private static final String USERNAME = "ada";

    @Autowired
    MockMvc mockMvc;

    @Autowired
    PostRepository postRepository;

    @Autowired
    UserRepository userRepository;

    @BeforeEach
    @AfterEach
    void clearDatabase() {
        postRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void createPost_persistsPostAndCreatesUser() throws Exception {
        String text = "A post to publish";

        createPost(text, USERNAME);

        assertEquals(1, userRepository.count());
        assertEquals(1, postRepository.count());
        userRepository.findByName(USERNAME).orElseThrow();
        Post post = postRepository.findAll().iterator().next();
        assertEquals(text, post.text);
        assertNotNull(post.author);
        assertNotNull(post.createdAt);
    }

    @Test
    void createPost_reusesExistingUserForMultiplePosts() throws Exception {
        userRepository.save(new User(null, USERNAME));

        createPost("First post", USERNAME);
        createPost("Second post", USERNAME);

        assertEquals(1, userRepository.count());
        assertEquals(2, postRepository.count());
    }

    @Test
    void createPost_anonymousRequestIsRejectedWithoutPersistence() throws Exception {
        mockMvc.perform(post("/post")
                        .with(csrf())
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("A post to publish"))
                .andExpect(status().isForbidden());

        assertEquals(0, userRepository.count());
        assertEquals(0, postRepository.count());
    }

    @Test
    void createPost_emptyRequestIsRejectedWithoutPersistence() throws Exception {
        mockMvc.perform(post("/post")
                        .with(authentication(authenticatedPrincipal(USERNAME)))
                        .with(csrf())
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(""))
                .andExpect(status().isBadRequest());

        assertEquals(0, userRepository.count());
        assertEquals(0, postRepository.count());
    }

    @Test
    void createPost_tooLongRequestIsRejectedWithoutPersistence() throws Exception {
        String text = "abcdefghijklmnopqrstuvwxyz. abcdefghijklmnopqrstuvwxyz. abcdefghijklmnopqrstuvwxyz. " +
                "abcdefghijklmnopqrstuvwxyz. abcdefghijklmnopqrstuvwxyz. abcdefghijklmnopqrstuvwxyz. " +
                "abcdefghijklmnopqrstuvwxyz. abcdefghijklmnopqrstuvwxyz. abcdefghijklmnopqrstuvwxyz. " +
                "abcdefghijklmnopqrstuvwxyz. x";

        mockMvc.perform(post("/post")
                        .with(authentication(authenticatedPrincipal(USERNAME)))
                        .with(csrf())
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(text))
                .andExpect(status().isNotAcceptable());

        assertEquals(0, userRepository.count());
        assertEquals(0, postRepository.count());
    }

    @Test
    void createPost_authenticatedRequestWithoutCsrfIsRejectedWithoutPersistence() throws Exception {
        mockMvc.perform(post("/post")
                        .with(authentication(authenticatedPrincipal(USERNAME)))
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("A post to publish"))
                .andExpect(status().isForbidden());

        assertEquals(0, userRepository.count());
        assertEquals(0, postRepository.count());
    }

    @Test
    void createPost_postAppearsInTimeline() throws Exception {
        String text = "Visible in the timeline";
        createPost(text, USERNAME);

        mockMvc.perform(get("/post/timeline"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].text").value(text))
                .andExpect(jsonPath("$[0].author.name").value(USERNAME))
                .andExpect(jsonPath("$[0].createdAt").exists());
    }

    private void createPost(String text, String username) throws Exception {
        mockMvc.perform(post("/post")
                        .with(authentication(authenticatedPrincipal(username)))
                        .with(csrf())
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(text))
                .andExpect(status().isOk());
    }

    private UsernamePasswordAuthenticationToken authenticatedPrincipal(String username) {
        Jwt principal = Jwt.withTokenValue("test-token")
                .header("alg", "none")
                .claim("preferred_username", username)
                .build();
        return new UsernamePasswordAuthenticationToken(principal, null, List.of());
    }
}