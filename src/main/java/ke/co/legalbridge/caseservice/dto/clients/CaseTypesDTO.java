package ke.co.legalbridge.caseservice.dto.clients;

import java.io.Serializable;
import java.util.Set;

public record CaseTypesDTO(
        Set<CaseTypeDTO> caseTypes
) implements Serializable {}
