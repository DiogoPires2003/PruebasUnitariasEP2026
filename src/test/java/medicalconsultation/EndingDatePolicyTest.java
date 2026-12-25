package medicalconsultation;

import exceptions.IncorrectEndingDateException;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class EndingDatePolicyTest {

    private static final long DAY = 24L * 60 * 60 * 1000;
    private static final Date NOW = new Date(1_800_000_000_000L);
    private static final long MIN = EndingDatePolicy.MIN_TREATMENT_DAYS * DAY;

    @Test
    void nullDate() {
        assertThrows(IncorrectEndingDateException.class, () -> EndingDatePolicy.check(null, NOW));
    }

    @Test
    void pastDate() {
        assertThrows(IncorrectEndingDateException.class,
                () -> EndingDatePolicy.check(new Date(NOW.getTime() - DAY), NOW));
    }

    @Test
    void sameMoment() {
        assertThrows(IncorrectEndingDateException.class, () -> EndingDatePolicy.check(NOW, NOW));
    }

    @Test
    void justBelowMinimum() {
        assertThrows(IncorrectEndingDateException.class,
                () -> EndingDatePolicy.check(new Date(NOW.getTime() + MIN - 1), NOW));
    }

    @Test
    void exactlyMinimum() throws Exception {
        EndingDatePolicy.check(new Date(NOW.getTime() + MIN), NOW);
    }
}
