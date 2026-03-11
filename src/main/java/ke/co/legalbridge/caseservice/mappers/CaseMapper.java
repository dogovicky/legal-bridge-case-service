package ke.co.legalbridge.caseservice.mappers;

import ke.co.legalbridge.caseservice.dto.request.CreateCaseDTO;
import ke.co.legalbridge.caseservice.dto.response.CaseViewDTO;
import ke.co.legalbridge.caseservice.model.Case;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface CaseMapper {

    // Map CreateCaseDTO to Case

    @Mapping(target = "id",ignore = true)
    @Mapping(target = "clientId", ignore = true)
    @Mapping(target = "caseNumber", ignore = true)
    @Mapping(target = "caseStatus", ignore = true)
    @Mapping(target = "urgencyLevel", ignore = true)
    @Mapping(target = "publishedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "caseAssignment", ignore = true)
    @Mapping(target = "caseDocuments", ignore = true)
    @Mapping(target = "caseApplications", ignore = true)
    @Mapping(target = "caseStatusHistory", ignore = true)
    @Mapping(target = "caseActivityLogs", ignore = true)
    Case createCaseDtoToCase(CreateCaseDTO caseDTO);

    CaseViewDTO createCaseViewFronCase(Case caseEntity);

}
