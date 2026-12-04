package mn.edu.must.sqat;

import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Хэсэг B: FSM-ийн шилжилтийн 100% хамралт.
 * Шилжилт бүрд НЭГ тест: бэлтгэл (төлөвт хүргэх) + event + assert
 * (очих төлөв, буцаах утга, үлдэгдэл/dispensed).
 */
class GumballMachineTest {

    // ---------- Бэлтгэлийн туслах функцууд ----------

    /** IDLE төлөвтэй, n бохьтой машин (n > 0). */
    private static GumballMachine idle(int n) {
        GumballMachine m = new GumballMachine(n);
        assertEquals(State.IDLE, m.getState());
        return m;
    }

    /** READY төлөвтэй, n бохьтой машин (n > 0). */
    private static GumballMachine ready(int n) {
        GumballMachine m = idle(n);
        assertTrue(m.insertCoin());
        assertEquals(State.READY, m.getState());
        return m;
    }

    /** SOLD_OUT төлөвтэй машин (0 бохь). */
    private static GumballMachine soldOut() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(State.SOLD_OUT, m.getState());
        return m;
    }

    // ---------- Эхлэлийн шилжилтүүд ----------

    @Test
    @DisplayName("S1: [*] -> IDLE : new GumballMachine(n) [n > 0]")
    void s1_init_positive_toIdle() {
        GumballMachine m = new GumballMachine(3);
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    @DisplayName("S2: [*] -> SOLD_OUT : new GumballMachine(n) [n == 0]")
    void s2_init_zero_toSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // ---------- IDLE (4) ----------

    @Test
    @DisplayName("T1: IDLE --insertCoin--> READY (true)")
    void t01_idle_insertCoin_toReady() {
        GumballMachine m = idle(3);
        assertTrue(m.insertCoin());
        assertEquals(State.READY, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    @DisplayName("T2: IDLE --ejectCoin--> IDLE (false, үл тоомсорлоно)")
    void t02_idle_ejectCoin_ignored() {
        GumballMachine m = idle(3);
        assertFalse(m.ejectCoin());
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    @DisplayName("T3: IDLE --turnCrank--> IDLE (false, үл тоомсорлоно)")
    void t03_idle_turnCrank_ignored() {
        GumballMachine m = idle(3);
        assertFalse(m.turnCrank());
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    @DisplayName("T4: IDLE --refill(n) [n > 0]--> IDLE (true, үлдэгдэл +n)")
    void t04_idle_refill_staysIdle() {
        GumballMachine m = idle(3);
        assertTrue(m.refill(2));
        assertEquals(State.IDLE, m.getState());
        assertEquals(5, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // ---------- READY (5) ----------

    @Test
    @DisplayName("T5: READY --insertCoin--> READY (false, илүү зоос буцаана)")
    void t05_ready_insertCoin_ignored() {
        GumballMachine m = ready(3);
        assertFalse(m.insertCoin());
        assertEquals(State.READY, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    @DisplayName("T6: READY --ejectCoin--> IDLE (true, зоос буцаана)")
    void t06_ready_ejectCoin_toIdle() {
        GumballMachine m = ready(3);
        assertTrue(m.ejectCoin());
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    @DisplayName("T7: READY --turnCrank [gumballs > 1]--> IDLE (true, бохь гаргана)")
    void t07_ready_turnCrank_manyLeft_toIdle() {
        GumballMachine m = ready(3);
        assertTrue(m.turnCrank());
        assertEquals(State.IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    @DisplayName("T8: READY --turnCrank [gumballs == 1]--> SOLD_OUT (true, сүүлийн бохь)")
    void t08_ready_turnCrank_lastOne_toSoldOut() {
        GumballMachine m = ready(1);
        assertTrue(m.turnCrank());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    @DisplayName("T9: READY --refill(n) [n > 0]--> READY (true, үлдэгдэл +n)")
    void t09_ready_refill_staysReady() {
        GumballMachine m = ready(3);
        assertTrue(m.refill(2));
        assertEquals(State.READY, m.getState());
        assertEquals(5, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // ---------- SOLD_OUT (4) ----------

    @Test
    @DisplayName("T10: SOLD_OUT --insertCoin--> SOLD_OUT (false, зоосыг шууд буцаана)")
    void t10_soldOut_insertCoin_rejected() {
        GumballMachine m = soldOut();
        assertFalse(m.insertCoin());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    @DisplayName("T11: SOLD_OUT --ejectCoin--> SOLD_OUT (false, үл тоомсорлоно)")
    void t11_soldOut_ejectCoin_ignored() {
        GumballMachine m = soldOut();
        assertFalse(m.ejectCoin());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    @DisplayName("T12: SOLD_OUT --turnCrank--> SOLD_OUT (false, үл тоомсорлоно)")
    void t12_soldOut_turnCrank_ignored() {
        GumballMachine m = soldOut();
        assertFalse(m.turnCrank());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    @DisplayName("T13: SOLD_OUT --refill(n) [n > 0]--> IDLE (true)")
    void t13_soldOut_refill_toIdle() {
        GumballMachine m = soldOut();
        assertTrue(m.refill(2));
        assertEquals(State.IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // ---------- refill(n <= 0) — дурын төлөвт өөрчлөлтгүй ----------

    @Test
    @DisplayName("R0: дурын --refill(n) [n <= 0]--> өөрчлөлтгүй (false)")
    void r0_refill_nonPositive_noChange() {
        GumballMachine i = idle(3);
        assertFalse(i.refill(0));
        assertFalse(i.refill(-1));
        assertEquals(State.IDLE, i.getState());
        assertEquals(3, i.getGumballs());

        GumballMachine r = ready(3);
        assertFalse(r.refill(0));
        assertEquals(State.READY, r.getState());
        assertEquals(3, r.getGumballs());

        GumballMachine s = soldOut();
        assertFalse(s.refill(0));
        assertEquals(State.SOLD_OUT, s.getState());
        assertEquals(0, s.getGumballs());
    }

    // ---------- Хэсэг D: регресс тест (checker-ийн сөрөг жишээ) ----------

    @Test
    @DisplayName("REG: new(1) -> insertCoin -> turnCrank : SOLD_OUT болоход hasCoin=false байх (I3)")
    void regression_lastGumball_mustClearCoin() {
        // Сөрөг жишээ: эхний бохь=1, [insertCoin, turnCrank]
        GumballMachine m = new GumballMachine(1);
        assertTrue(m.insertCoin());
        assertTrue(m.turnCrank());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertFalse(m.hasCoin(), "I3 зөрчигдлөө: SOLD_OUT төлөвт hasCoin=true үлдсэн");
    }
}
