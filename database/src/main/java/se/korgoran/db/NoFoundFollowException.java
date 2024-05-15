package se.korgoran.db;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.NOT_FOUND, reason = "No following found")
public class NoFoundFollowException extends RuntimeException{

    NoFoundFollowException(String userId, Integer runnerPatchNumber){super("The user " + userId + " does not follow runner with patch " + runnerPatchNumber);}
}
