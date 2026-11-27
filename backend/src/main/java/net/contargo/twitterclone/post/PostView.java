package net.contargo.twitterclone.post;

import java.time.Instant;

public interface PostView {

    Long getId();

    UserView getAuthor();

    String getText();

    Instant getCreatedAt();
}
