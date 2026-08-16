package com.dinesync.backend.session;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class PinGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int MAX_ATTEMPTS_PER_LENGTH = 20;

    private final int preferredLength;

    public PinGenerator(@Value("${dinesync.session.pin-length}") int preferredLength) {
        this.preferredLength = preferredLength;
    }

    /** Generates a numeric PIN not currently in use, preferring {@code preferredLength} digits and falling back to 6. */
    public String generateUnique(TableSessionRepository repository) {
        String pin = tryGenerate(preferredLength, repository);
        if (pin != null) {
            return pin;
        }
        pin = tryGenerate(6, repository);
        if (pin != null) {
            return pin;
        }
        throw new IllegalStateException("Could not generate a unique table PIN. Too many active sessions.");
    }

    private String tryGenerate(int length, TableSessionRepository repository) {
        int lowerBound = (int) Math.pow(10, length - 1);
        int upperBound = (int) Math.pow(10, length) - 1;
        for (int attempt = 0; attempt < MAX_ATTEMPTS_PER_LENGTH; attempt++) {
            int candidate = lowerBound + RANDOM.nextInt(upperBound - lowerBound + 1);
            String pin = String.valueOf(candidate);
            if (!repository.pinExists(pin)) {
                return pin;
            }
        }
        return null;
    }
}
