package net.contargo.twitterclone.post;

import net.contargo.twitterclone.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
public class PostRepositoryTest {
    @Autowired
    PostRepository postRepository;

    @Autowired
    TestEntityManager entityManager;

    @Test
    void findTop20ByOrderByIdDesc_noPostsAvailable() {
        assertEquals(List.of(), postRepository.findTop20ByOrderByIdDesc());
    }

    @Test
    void findTop20ByOrderByIdDesc_onePostAvailable() {
        var author = new User(null, "a");
        entityManager.persist(author);
        var post = new Post(null, author, "asdf", Instant.now());
        entityManager.persist(post);

        var result = postRepository.findTop20ByOrderByIdDesc();

        assertEquals(1, result.size());
        assertEquals(post.id, result.getFirst().getId());
    }

    @Test
    void findTop20ByOrderByIdDesc_twentyPostsAvailable_returnAll() {
        var author = new User(null, "a");
        entityManager.persist(author);
        for (int i = 0; i < 20; i++) {
            var asdf = new Post(null, author, "asdf", Instant.now());
            entityManager.persist(asdf);
        }
        assertEquals(20, postRepository.findTop20ByOrderByIdDesc().size());
    }

    @Test
    void findTop20ByOrderByIdDesc_twentyOnePostsAvailable_returnTwenty() {
        var author = new User(null, "a");
        entityManager.persist(author);
        for (int i = 0; i < 21; i++) {
            var post = new Post(null, author, "asdf", Instant.now());
            entityManager.persist(post);
        }
        assertEquals(20, postRepository.findTop20ByOrderByIdDesc().size());
    }

    @Test
    void findTop20ByIdLessThanOrderByIdDesc_returnOnlyPostsBeforeGivenId() {
        var author = new User(null, "a");
        entityManager.persist(author);
        Long id = null;
        for (int i = 0; i < 5; i++) {
            var post = new Post(null, author, "asdf", Instant.now());
            entityManager.persist(post);
            id = post.id;
        }
        for (int i = 0; i < 5; i++) {
            var post = new Post(null, author, "asdf", Instant.now());
            entityManager.persist(post);
        }

        var result = postRepository.findTop20ByIdLessThanOrderByIdDesc(id);

        assertEquals(4, result.size());
        assert result.stream().map(PostView::getId).noneMatch(id::equals);
    }
}
