package net.contargo.twitterclone.post;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_ACCEPTABLE, reason = "Post cannot be longer than 280 characters")
public class PostTooLongException extends RuntimeException {
}
