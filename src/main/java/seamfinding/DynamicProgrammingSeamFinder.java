package seamfinding;

import seamfinding.energy.EnergyFunction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


/**
 * Dynamic programming implementation of the {@link SeamFinder} interface.
 *
 * @see SeamFinder
 */
public class DynamicProgrammingSeamFinder implements SeamFinder {

    @Override
    public List<Integer> findHorizontal(Picture picture, EnergyFunction f) {
        int width = picture.width();
        int height = picture.height();
        double[][] table = new double[width][height];

        // Fill leftmost column with raw energy values
        for (int y = 0; y < height; y++) {
            table[0][y] = f.apply(picture, 0, y);
        }

        // Fill remaining columns left to right
        for (int x = 1; x < width; x++) {
            for (int y = 0; y < height; y++) {
                double best = table[x - 1][y]; // left-middle
                if (y > 0) {
                    best = Math.min(best, table[x - 1][y - 1]); // left-up
                }
                if (y < height - 1) {
                    best = Math.min(best, table[x - 1][y + 1]); // left-down
                }
                table[x][y] = f.apply(picture, x, y) + best;
            }
        }

        // Find minimum in rightmost column
        List<Integer> result = new ArrayList<>();
        int minY = 0;
        for (int y = 1; y < height; y++) {
            if (table[width - 1][y] < table[width - 1][minY]) {
                minY = y;
            }
        }
        result.add(minY);

        // Trace back left to right
        for (int x = width - 2; x >= 0; x--) {
            int prevY = minY;
            if (prevY > 0 && table[x][prevY - 1] < table[x][minY]) {
                minY = prevY - 1;
            }
            if (prevY < height - 1 && table[x][prevY + 1] < table[x][minY]) {
                minY = prevY + 1;
            }
            result.add(minY);
        }

        Collections.reverse(result);
        return result;
    }
}
