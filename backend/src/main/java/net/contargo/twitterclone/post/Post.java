package net.contargo.twitterclone.post;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import net.contargo.twitterclone.user.User;

import java.time.Instant;

@Entity(name = "Post")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Post {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne
    User author;

    String text;

    @Column(name = "created_at_utc")
    Instant createdAt;
}
