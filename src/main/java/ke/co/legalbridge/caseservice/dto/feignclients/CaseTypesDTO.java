package ke.co.legalbridge.caseservice.dto.feignclients;

import java.io.Serializable;
import java.util.Set;

public record CaseTypesDTO(
        Set<CaseTypeDTO> caseTypes
) implements Serializable {}
