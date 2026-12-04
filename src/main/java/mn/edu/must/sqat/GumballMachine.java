package mn.edu.must.sqat;

/**
 * Бохь зарагч машин — Лекц 12-ын төлөвийн машины хэрэгжүүлэлт.
 *
 * ТӨЛӨВҮҮД: IDLE (зоосгүй), READY (зоос орсон), SOLD_OUT (бохь дууссан).
 *
 * СПЕЦИФИКАЦИ (шилжилтүүд):
 *   IDLE     + insertCoin          -> READY   (зоос хүлээж авна, true)
 *   IDLE     + ejectCoin/turnCrank -> үл тоомсорлоно (false)
 *   READY    + insertCoin          -> үл тоомсорлоно, илүү зоосыг буцаана (false)
 *   READY    + ejectCoin           -> зоос буцааж IDLE (true)
 *   READY    + turnCrank           -> бохь гаргана; үлдэгдэл >0 бол IDLE,
 *                                     0 болбол SOLD_OUT (true)
 *   SOLD_OUT + insertCoin          -> зоосыг шууд буцаана (false)
 *   SOLD_OUT + ejectCoin/turnCrank -> үл тоомсорлоно (false)
 *   дурын    + refill(n>0)         -> үлдэгдэл n-ээр нэмэгдэнэ;
 *                                     SOLD_OUT байсан бол IDLE болно (true)
 *
 * ИНВАРИАНТУУД (ямар ч үед үнэн байх ёстой):
 *   I1: gumballs >= 0
 *   I2: state == SOLD_OUT  <=>  gumballs == 0
 *   I3: hasCoin == true  <=>  state == READY
 */
public class GumballMachine {

    public enum State { IDLE, READY, SOLD_OUT }

    private State state;
    private boolean hasCoin;
    private int gumballs;
    private int dispensed = 0;

    public GumballMachine(int initialGumballs) {
        if (initialGumballs < 0) throw new IllegalArgumentException("Сөрөг тоо байж болохгүй");
        this.gumballs = initialGumballs;
        this.state = (initialGumballs == 0) ? State.SOLD_OUT : State.IDLE;
        this.hasCoin = false;
    }

    public boolean insertCoin() {
        if (state == State.IDLE) {
            hasCoin = true;
            state = State.READY;
            return true;
        }
        return false;   // READY: илүү зоос буцаана; SOLD_OUT: шууд буцаана
    }

    public boolean ejectCoin() {
        if (state == State.READY) {
            hasCoin = false;
            state = State.IDLE;
            return true;
        }
        return false;
    }

    public boolean turnCrank() {
        if (state != State.READY) return false;
        gumballs--;
        dispensed++;
        hasCoin = false;          // зоос аль ч салбарт зарцуулагдана (I3)
        if (gumballs > 0) {
            state = State.IDLE;
        } else {
            state = State.SOLD_OUT;
        }
        return true;
    }

    public boolean refill(int n) {
        if (n <= 0) return false;
        gumballs += n;
        if (state == State.SOLD_OUT) {
            state = State.IDLE;
        }
        return true;
    }

    public State getState()     { return state; }
    public boolean hasCoin()    { return hasCoin; }
    public int getGumballs()    { return gumballs; }
    public int getDispensed()   { return dispensed; }
}
