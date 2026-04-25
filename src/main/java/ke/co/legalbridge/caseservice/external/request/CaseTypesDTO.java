package ke.co.legalbridge.caseservice.external.request;

import java.io.Serializable;
import java.util.Set;

public record CaseTypesDTO(
        Set<CaseTypeDTO> caseTypes
) implements Serializable {}
