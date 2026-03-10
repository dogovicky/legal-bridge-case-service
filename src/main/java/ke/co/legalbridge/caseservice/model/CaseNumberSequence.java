package ke.co.legalbridge.caseservice.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "case_number_sequences")
@Data
public class CaseNumberSequence {

    @Id
    private String monthYear;
    private Integer lastCount;

}
