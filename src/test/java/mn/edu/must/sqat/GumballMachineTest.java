
package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GumballMachineTest {

    // 1. IDLE + insertCoin -> READY
    @Test
    void idleInsertCoinToReady() {
        GumballMachine m = new GumballMachine(3);

        assertTrue(m.insertCoin());
        assertEquals(GumballMachine.State.READY, m.getState());
        assertTrue(m.hasCoin());
    }

    // 2. IDLE + ejectCoin -> IDLE
    @Test
    void idleEjectCoinIgnored() {
        GumballMachine m = new GumballMachine(3);

        assertFalse(m.ejectCoin());
        assertEquals(GumballMachine.State.IDLE, m.getState());
    }

    // 3. IDLE + turnCrank -> IDLE
    @Test
    void idleTurnCrankIgnored() {
        GumballMachine m = new GumballMachine(3);

        assertFalse(m.turnCrank());
        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
    }

    // 4. IDLE + refill(n > 0) -> IDLE
    @Test
    void idleRefillStaysIdle() {
        GumballMachine m = new GumballMachine(3);

        assertTrue(m.refill(2));
        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertEquals(5, m.getGumballs());
    }

    // 5. READY + insertCoin -> READY
    @Test
    void readyInsertCoinIgnored() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();

        assertFalse(m.insertCoin());
        assertEquals(GumballMachine.State.READY, m.getState());
        assertTrue(m.hasCoin());
    }

    // 6. READY + ejectCoin -> IDLE
    @Test
    void readyEjectCoinToIdle() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();

        assertTrue(m.ejectCoin());
        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertFalse(m.hasCoin());
    }

    // 7. READY + turnCrank [gumballs > 1] -> IDLE
    @Test
    void readyTurnCrankWithMoreThanOneToIdle() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();

        assertTrue(m.turnCrank());
        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    // 8. READY + turnCrank [gumballs == 1] -> SOLD_OUT
    @Test
    void readyTurnCrankLastGumballToSoldOut() {
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();

        assertTrue(m.turnCrank());
        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    // 9. READY + refill(n > 0) -> READY
    @Test
    void readyRefillStaysReady() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();

        assertTrue(m.refill(2));
        assertEquals(GumballMachine.State.READY, m.getState());
        assertEquals(5, m.getGumballs());
        assertTrue(m.hasCoin());
    }

    // 10. SOLD_OUT + insertCoin -> SOLD_OUT
    @Test
    void soldOutInsertCoinIgnored() {
        GumballMachine m = new GumballMachine(0);

        assertFalse(m.insertCoin());
        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
    }

    // 11. SOLD_OUT + ejectCoin -> SOLD_OUT
    @Test
    void soldOutEjectCoinIgnored() {
        GumballMachine m = new GumballMachine(0);

        assertFalse(m.ejectCoin());
        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
    }

    // 12. SOLD_OUT + turnCrank -> SOLD_OUT
    @Test
    void soldOutTurnCrankIgnored() {
        GumballMachine m = new GumballMachine(0);

        assertFalse(m.turnCrank());
        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
    }

    // 13. SOLD_OUT + refill(n > 0) -> IDLE
    @Test
    void soldOutRefillToIdle() {
        GumballMachine m = new GumballMachine(0);

        assertTrue(m.refill(2));
        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertEquals(2, m.getGumballs());
    }

    // Initial transition 1: n > 0 -> IDLE
    @Test
    void initialPositiveGumballsToIdle() {
        GumballMachine m = new GumballMachine(3);

        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(3, m.getGumballs());
    }

    // Initial transition 2: n == 0 -> SOLD_OUT
    @Test
    void initialZeroGumballsToSoldOut() {
        GumballMachine m = new GumballMachine(0);

        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(0, m.getGumballs());
    }

    // refill(n <= 0): false, no state change
    @Test
    void refillWithZeroOrNegativeValueIgnored() {
        GumballMachine m = new GumballMachine(3);

        assertFalse(m.refill(0));
        assertFalse(m.refill(-1));
        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
    }
    @Test
    void regressionFinalGumballClearsCoin() {
    GumballMachine machine = new GumballMachine(1);

    machine.insertCoin();
    machine.turnCrank();

    assertFalse(machine.hasCoin());
    assertEquals(
            GumballMachine.State.SOLD_OUT,
            machine.getState()
    );
 }
}
