package net.contargo.twitterclone.post;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends CrudRepository<Post, Long> {
    List<PostView> findTop20ByOrderByIdDesc();

    List<PostView> findTop20ByIdLessThanOrderByIdDesc(Long lastSeenId);
}
