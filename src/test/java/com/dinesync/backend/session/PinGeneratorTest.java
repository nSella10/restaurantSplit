package com.dinesync.backend.session;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PinGeneratorTest {

    @Test
    void returnsAFourDigitPinWhenNoneAreTaken() {
        PinGenerator generator = new PinGenerator(4);
        TableSessionRepository repository = mock(TableSessionRepository.class);
        when(repository.pinExists(org.mockito.ArgumentMatchers.anyString())).thenReturn(false);

        String pin = generator.generateUnique(repository);

        assertThat(pin).hasSize(4);
        assertThat(Integer.parseInt(pin)).isBetween(1000, 9999);
    }

    @Test
    void fallsBackToSixDigitsWhenAllFourDigitAttemptsCollide() {
        PinGenerator generator = new PinGenerator(4);
        TableSessionRepository repository = mock(TableSessionRepository.class);
        when(repository.pinExists(argThat(p -> p != null && p.length() == 4))).thenReturn(true);
        when(repository.pinExists(argThat(p -> p != null && p.length() == 6))).thenReturn(false);

        String pin = generator.generateUnique(repository);

        assertThat(pin).hasSize(6);
    }

    @Test
    void throwsWhenNoUniquePinCanBeFound() {
        PinGenerator generator = new PinGenerator(4);
        TableSessionRepository repository = mock(TableSessionRepository.class);
        when(repository.pinExists(org.mockito.ArgumentMatchers.anyString())).thenReturn(true);

        assertThatThrownBy(() -> generator.generateUnique(repository))
                .isInstanceOf(IllegalStateException.class);
    }
}
