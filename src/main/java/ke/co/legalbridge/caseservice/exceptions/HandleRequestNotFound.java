package ke.co.legalbridge.caseservice.exceptions;

import ke.co.legalbridge.sharedlibraries.enums.ErrorCode;
import ke.co.legalbridge.sharedlibraries.exceptions.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class HandleRequestNotFound extends BusinessException {
    public HandleRequestNotFound(String message) {
        super(ErrorCode.NO_MATCHES_FOUND, message);
    }
}
