package ke.co.legalbridge.caseservice.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "case_number_sequences")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CaseNumberSequence {

    @Id
    private String monthYear;
    private Integer lastCount;

}
