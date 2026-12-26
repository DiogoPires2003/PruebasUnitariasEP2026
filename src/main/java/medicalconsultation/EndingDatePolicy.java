package medicalconsultation;

import exceptions.IncorrectEndingDateException;

import java.util.Date;

final class EndingDatePolicy {

    static final int MIN_TREATMENT_DAYS = 7;

    private static final long DAY_MILLIS = 24L * 60 * 60 * 1000;

    private EndingDatePolicy() { }

    static void check(Date endDate, Date now) throws IncorrectEndingDateException {
        if (endDate == null) throw new IncorrectEndingDateException("Ending date is null");
        if (endDate.getTime() < now.getTime() + MIN_TREATMENT_DAYS * DAY_MILLIS)
            throw new IncorrectEndingDateException(
                    "Ending date must be at least " + MIN_TREATMENT_DAYS + " days from today");
    }
}
