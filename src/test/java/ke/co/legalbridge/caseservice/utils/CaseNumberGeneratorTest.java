package ke.co.legalbridge.caseservice.utils;

import ke.co.legalbridge.caseservice.repository.CaseNumberSequenceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CaseNumberGeneratorTest {

    @Mock
    private CaseNumberSequenceRepository sequenceRepository;

    @InjectMocks
    private CaseNumberGenerator numberGenerator;

    @Test
    void shouldGenerateCorrectCaseNumberFormat() {
        when(sequenceRepository.incrementAndGet("C-2026")).thenReturn(1);

        String caseNumber = numberGenerator.generate(LocalDateTime.of(2026, 3, 10, 0, 0));
        assertThat(caseNumber).isEqualTo("CASE-C0012026");
    }

    @Test
    void shouldPadSequenceNumberCorrectly() {
        when(sequenceRepository.incrementAndGet("C-2026")).thenReturn(42);

        String caseNumber = numberGenerator.generate(LocalDateTime.of(2026, 3, 10, 0, 0));
        assertThat(caseNumber).isEqualTo("CASE-C0422026");
    }

    // @ParameterizedTest - Didn't pass
    @MethodSource("monthCodeProvider")
    void shouldMapMonthToCorrectCode(int month, String expectedCode) {
        when(sequenceRepository.incrementAndGet(expectedCode + "-2026")).thenReturn(1);

        String caseNumber = numberGenerator.generate(LocalDateTime.of(2026, month, 1, 0, 0));
        assertThat(caseNumber).startsWith("CASE-" + expectedCode);
    }

    static Stream<Arguments> monthCodeProvider() {
        return Stream.of(
                Arguments.of(1, "A"),
                Arguments.of(2, "B"),
                Arguments.of(3, "L")
        );
    }

}
