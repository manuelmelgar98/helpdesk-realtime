package io.github.manuelmelgar98.helpdesk.tickets;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TicketStatusTest {

    @ParameterizedTest(name = "{0} -> {1} = {2}")
    @CsvSource({
            "OPEN,        OPEN,        false",
            "OPEN,        IN_PROGRESS, true",
            "OPEN,        RESOLVED,    false",
            "OPEN,        CLOSED,      false",
            "IN_PROGRESS, OPEN,        false",
            "IN_PROGRESS, IN_PROGRESS, false",
            "IN_PROGRESS, RESOLVED,    true",
            "IN_PROGRESS, CLOSED,      false",
            "RESOLVED,    OPEN,        false",
            "RESOLVED,    IN_PROGRESS, true",
            "RESOLVED,    RESOLVED,    false",
            "RESOLVED,    CLOSED,      true",
            "CLOSED,      OPEN,        false",
            "CLOSED,      IN_PROGRESS, false",
            "CLOSED,      RESOLVED,    false",
            "CLOSED,      CLOSED,      false",
    })
    void followsTransitionTable(TicketStatus from, TicketStatus to, boolean expected) {
        assertEquals(expected, from.canTransitionTo(to));
    }
}
