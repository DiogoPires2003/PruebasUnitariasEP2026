package medicalconsultation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PosologyAndGuidelineTest {

    @Nested
    class PosologyTest {
        private Posology posology;

        @BeforeEach
        void setUp() {
            posology = new Posology(1.5f, 8, FqUnit.HOUR);
        }

        @Test
        void constructorInitializesAttributes() {
            assertEquals(1.5f, posology.getDose());
            assertEquals(8, posology.getFreq());
            assertEquals(FqUnit.HOUR, posology.getFreqUnit());
        }

        @Test
        void settersModifyAttributes() {
            posology.setDose(2);
            posology.setFreq(1);
            posology.setFreqUnit(FqUnit.DAY);
            assertEquals(2, posology.getDose());
            assertEquals(1, posology.getFreq());
            assertEquals(FqUnit.DAY, posology.getFreqUnit());
        }
    }

    @Nested
    class TakingGuidelineTest {
        private TakingGuideline guideline;

        @BeforeEach
        void setUp() {
            guideline = new TakingGuideline(dayMoment.AFTERLUNCH, 30, 1, 24,
                    FqUnit.HOUR, "With a glass of water");
        }

        @Test
        void constructorInitializesAttributes() {
            assertEquals(dayMoment.AFTERLUNCH, guideline.getdMoment());
            assertEquals(30, guideline.getDuration());
            assertEquals("With a glass of water", guideline.getInstructions());
        }

        @Test
        void constructorCreatesPosology() {
            Posology p = guideline.getPosology();
            assertNotNull(p);
            assertEquals(1, p.getDose());
            assertEquals(24, p.getFreq());
            assertEquals(FqUnit.HOUR, p.getFreqUnit());
        }

        @Test
        void instructionsAreOptional() {
            TakingGuideline g = new TakingGuideline(dayMoment.BEFOREDINNER, 10, 2, 1,
                    FqUnit.DAY, null);
            assertNull(g.getInstructions());
        }

        @Test
        void settersModifyAttributes() {
            Posology other = new Posology(0.5f, 1, FqUnit.WEEK);
            guideline.setdMoment(dayMoment.DURINGMEALS);
            guideline.setDuration(60);
            guideline.setInstructions("Chew it");
            guideline.setPosology(other);
            assertEquals(dayMoment.DURINGMEALS, guideline.getdMoment());
            assertEquals(60, guideline.getDuration());
            assertEquals("Chew it", guideline.getInstructions());
            assertSame(other, guideline.getPosology());
        }

        @Test
        void doseModifiedThroughPosology() {
            guideline.getPosology().setDose(3);
            assertEquals(3, guideline.getPosology().getDose());
        }
    }
}
