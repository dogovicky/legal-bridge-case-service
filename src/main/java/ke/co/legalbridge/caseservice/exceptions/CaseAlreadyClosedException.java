package ke.co.legalbridge.caseservice.exceptions;

import ke.co.legalbridge.sharedlibraries.enums.ErrorCode;
import ke.co.legalbridge.sharedlibraries.exceptions.BusinessException;

public class CaseAlreadyClosedException extends BusinessException {
    public CaseAlreadyClosedException(String message) {
        super(ErrorCode.CASE_CLOSED, message);
    }
}
