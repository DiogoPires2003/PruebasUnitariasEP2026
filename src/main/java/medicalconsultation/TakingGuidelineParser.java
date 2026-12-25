package medicalconsultation;

import exceptions.IncorrectTakingGuidelinesException;

/**
 * Builds a TakingGuideline from the items typed by the doctor:
 * {dayMoment, duration, dose, freq, freqUnit[, instructions]}
 */
final class TakingGuidelineParser {

    private TakingGuidelineParser() { }

    static TakingGuideline parse(String[] instruct)
            throws IncorrectTakingGuidelinesException {
        if (instruct == null || instruct.length < 5 || instruct.length > 6)
            throw new IncorrectTakingGuidelinesException("incomplete taking guidelines");
        // The first five items are mandatory (the sixth, the instructions, is optional)
        for (int i = 0; i < 5; i++) {
            if (instruct[i] == null)
                throw new IncorrectTakingGuidelinesException("taking guidelines item " + i + " is null");
        }
        try {
            dayMoment moment = dayMoment.valueOf(instruct[0].trim().toUpperCase());
            float duration = Float.parseFloat(instruct[1].trim());
            float dose = Float.parseFloat(instruct[2].trim());
            float freq = Float.parseFloat(instruct[3].trim());
            FqUnit unit = FqUnit.valueOf(instruct[4].trim().toUpperCase());
            if (duration <= 0 || dose <= 0 || freq <= 0)
                throw new IncorrectTakingGuidelinesException("values must be positive");
            String instructions = instruct.length == 6 ? instruct[5] : null;
            return new TakingGuideline(moment, duration, dose, freq, unit, instructions);
        } catch (IllegalArgumentException e) {
            // NumberFormatException is an IllegalArgumentException
            throw new IncorrectTakingGuidelinesException("wrong taking guidelines format");
        }
    }
}
