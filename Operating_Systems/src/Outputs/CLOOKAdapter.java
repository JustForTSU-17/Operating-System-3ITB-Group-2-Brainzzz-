package Outputs;

import java.util.ArrayList;
import java.util.List;
import shared.DiskResult;
import shared.DiskScheduler;

// Connect ung C-LOOK sa shared DiskScheduler interface.
public class CLOOKAdapter implements DiskScheduler {

    @Override
    public DiskResult schedule(List<Integer> requests, int head,
                               int diskSize, boolean right) {

        if (diskSize <= 0 || head < 0 || head >= diskSize ||
            requests == null || requests.isEmpty()) {
            throw new IllegalArgumentException("Invalid disk inputs.");
        }

        ArrayList<Integer> queue = new ArrayList<>();

        for (Integer track : requests) {
            if (track == null || track < 0 || track >= diskSize) {
                throw new IllegalArgumentException("Invalid track number.");
            }
            queue.add(track);
        }

        // Use the original C-LOOK algorithm (no second copy of the logic).
        ArrayList<Integer> order = CLOOKAlgorithm.calculate(queue, head, right);
        long total = CLOOKAlgorithm.totalMovement(order);

        // Head movement for each step.
        ArrayList<Integer> movements = new ArrayList<>();
        for (int i = 1; i < order.size(); i++) {
            movements.add(Math.abs(order.get(i) - order.get(i - 1)));
        }

        return new DiskResult(
            head,
            order,
            movements,
            total,
            (double) total / queue.size()
        );
    }
}