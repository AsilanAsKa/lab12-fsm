
package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExplorerTest {

    private static final int MAX_DEPTH = 5;

    private static final String[] EVENTS = {
            "insertCoin",
            "ejectCoin",
            "turnCrank",
            "refill(2)"
    };

    private static final List<String> violations = new ArrayList<>();
    private static String shortestCounterexample = null;
    private static int shortestDepth = MAX_DEPTH + 1;

    @Test
    void exploreAllSequencesAndCheckInvariants() {
        violations.clear();
        shortestCounterexample = null;
        shortestDepth = MAX_DEPTH + 1;

        int totalExecutions = 0;

        for (int initialGumballs : new int[]{0, 1, 3}) {
            for (int depth = 0; depth <= MAX_DEPTH; depth++) {
                totalExecutions += exploreDepth(initialGumballs, depth);
            }
        }

        System.out.println("Total executions: " + totalExecutions);
        System.out.println("Violation count: " + violations.size());
        if (!violations.isEmpty()) {
            System.out.println("Invariant violations:");
            violations.forEach(System.out::println);

            System.out.println("Shortest counterexample (depth "
                    + shortestDepth + "):");
            System.out.println(shortestCounterexample);
        }

        assertTrue(
                violations.isEmpty(),
                "Model checker found invariant violations"
        );
    }

    private int exploreDepth(int initialGumballs, int depth) {
        int[] count = {0};

        explore(
                new GumballMachine(initialGumballs),
                initialGumballs,
                new ArrayList<>(),
                depth,
                count
        );

        return count[0];
    }

    private void explore(
            GumballMachine machine,
            int initialGumballs,
            List<String> sequence,
            int remainingDepth,
            int[] count
    ) {
        if (remainingDepth == 0) {
            count[0]++;
            checkInvariants(machine, initialGumballs, sequence);
            return;
        }

        for (String event : EVENTS) {
            GumballMachine next = replay(initialGumballs, sequence);

            switch (event) {
                case "insertCoin":
                    next.insertCoin();
                    break;
                case "ejectCoin":
                    next.ejectCoin();
                    break;
                case "turnCrank":
                    next.turnCrank();
                    break;
                case "refill(2)":
                    next.refill(2);
                    break;
                default:
                    throw new IllegalStateException("Unknown event");
            }

            List<String> nextSequence = new ArrayList<>(sequence);
            nextSequence.add(event);

            explore(
                    next,
                    initialGumballs,
                    nextSequence,
                    remainingDepth - 1,
                    count
            );
        }
    }

    private GumballMachine replay(
            int initialGumballs,
            List<String> sequence
    ) {
        GumballMachine copy = new GumballMachine(initialGumballs);

        for (String event : sequence) {
            switch (event) {
                case "insertCoin":
                    copy.insertCoin();
                    break;
                case "ejectCoin":
                    copy.ejectCoin();
                    break;
                case "turnCrank":
                    copy.turnCrank();
                    break;
                case "refill(2)":
                    copy.refill(2);
                    break;
                default:
                    throw new IllegalStateException("Unknown event");
            }
        }

        return copy;
    }

    private void checkInvariants(
            GumballMachine machine,
            int initialGumballs,
            List<String> sequence
    ) {
        String prefix = "Initial=" + initialGumballs
                + ", sequence=" + sequence;

        if (machine.getGumballs() < 0) {
            recordViolation(prefix + " -> I1 violated", sequence);
        }

        boolean soldOut = machine.getState()
                == GumballMachine.State.SOLD_OUT;

        if (soldOut != (machine.getGumballs() == 0)) {
            recordViolation(prefix + " -> I2 violated", sequence);
        }

        if (machine.hasCoin()
                != (machine.getState() == GumballMachine.State.READY)) {
            recordViolation(prefix + " -> I3 violated", sequence);
        }
    }

    private void recordViolation(
            String message,
            List<String> sequence
    ) {
        violations.add(message);

        if (sequence.size() < shortestDepth) {
            shortestDepth = sequence.size();
            shortestCounterexample = message;
        }
    }
}
