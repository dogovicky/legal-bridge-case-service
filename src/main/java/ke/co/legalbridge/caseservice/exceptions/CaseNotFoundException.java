package ke.co.legalbridge.caseservice.exceptions;

import ke.co.legalbridge.sharedlibraries.enums.ErrorCode;
import ke.co.legalbridge.sharedlibraries.exceptions.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class CaseNotFoundException extends BusinessException {
    public CaseNotFoundException(String message) {
        super(ErrorCode.CASE_NOT_FOUND, message);
    }
}
