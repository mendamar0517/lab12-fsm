package mn.edu.must.sqat;

import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Хэсэг C: Мини bounded model checker.
 * 4 event-ийн гүн 0..MAX_DEPTH хүртэлх БҮХ дарааллыг 3 эхлэлээс гүйцэтгэж,
 * I1–I3 инвариантуудыг шалгана. Гүнийг 0,1,2,... гэж өсгөдөг тул (iterative
 * deepening) эхний олдсон зөрчил нь ХАМГИЙН БОГИНО сөрөг жишээ байна.
 */
class ExplorerTest {

    static final int MAX_DEPTH = 5;
    static final int[] INITIAL_GUMBALLS = {0, 1, 3};

    static final String[] NAMES = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    static final List<Consumer<GumballMachine>> EVENTS = List.of(
            GumballMachine::insertCoin,
            GumballMachine::ejectCoin,
            GumballMachine::turnCrank,
            m -> m.refill(2));

    /** Зөрчигдсөн инвариантуудын жагсаалт (хоосон бол зөрчилгүй). */
    static List<String> violatedInvariants(GumballMachine m) {
        List<String> v = new ArrayList<>();
        if (!(m.getGumballs() >= 0))
            v.add("I1 (gumballs >= 0)");
        if ((m.getState() == State.SOLD_OUT) != (m.getGumballs() == 0))
            v.add("I2 (SOLD_OUT <=> gumballs == 0)");
        if (m.hasCoin() != (m.getState() == State.READY))
            v.add("I3 (hasCoin <=> READY)");
        return v;
    }

    @Test
    void allSequencesUpToDepth5_satisfyInvariants() {
        long executions = 0;          // хоосон дарааллыг оролцуулсан нийт гүйцэтгэл
        long nonEmpty = 0;            // хоосон бус дараалал
        long violations = 0;          // зөрчилтэй дараалал
        String shortest = null;       // хамгийн богино сөрөг жишээ

        for (int depth = 0; depth <= MAX_DEPTH; depth++) {
            long perDepthViolations = 0;
            int combos = (int) Math.pow(EVENTS.size(), depth);
            for (int init : INITIAL_GUMBALLS) {
                for (int code = 0; code < combos; code++) {
                    int[] seq = decode(code, depth);
                    GumballMachine m = new GumballMachine(init);
                    for (int e : seq) EVENTS.get(e).accept(m);

                    executions++;
                    if (depth > 0) nonEmpty++;

                    List<String> bad = violatedInvariants(m);
                    if (!bad.isEmpty()) {
                        violations++;
                        perDepthViolations++;
                        if (shortest == null) {
                            shortest = "эхний бохь=" + init
                                    + ", дараалал=" + describe(seq)
                                    + " (урт " + depth + ")"
                                    + ", зөрчсөн: " + String.join(", ", bad)
                                    + ", төгсгөлийн төлөв: state=" + m.getState()
                                    + " hasCoin=" + m.hasCoin()
                                    + " gumballs=" + m.getGumballs();
                        }
                    }
                }
            }
            System.out.printf("[checker] гүн %d: %d дараалал x %d эхлэл = %d, зөрчилтэй %d%n",
                    depth, combos, INITIAL_GUMBALLS.length,
                    (long) combos * INITIAL_GUMBALLS.length, perDepthViolations);
        }

        System.out.println("[checker] Нийт шалгасан гүйцэтгэл (гүн 0.." + MAX_DEPTH + "): " + executions);
        System.out.println("[checker] Хоосон бус дараалал: " + nonEmpty);
        System.out.println("[checker] Зөрчилтэй дараалал: " + violations);
        System.out.println("[checker] Хамгийн богино сөрөг жишээ: "
                + (shortest == null ? "байхгүй (гүн " + MAX_DEPTH + " хүртэл зөрчилгүй)" : shortest));

        assertEquals(4095, executions, "Бүх дарааллыг шалгаагүй байна");
        assertEquals(0, violations,
                "Инвариант зөрчигдлөө: " + violations + " дараалал. Хамгийн богино: " + shortest);
    }

    /** code-ийг 4-тын тоолол болгож depth урттай event-ийн индексийн дараалал гаргана. */
    private static int[] decode(int code, int depth) {
        int[] seq = new int[depth];
        for (int i = depth - 1; i >= 0; i--) {
            seq[i] = code % EVENTS.size();
            code /= EVENTS.size();
        }
        return seq;
    }

    private static String describe(int[] seq) {
        if (seq.length == 0) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < seq.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(NAMES[seq[i]]);
        }
        return sb.append("]").toString();
    }
}
