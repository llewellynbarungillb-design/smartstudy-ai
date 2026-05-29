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

        double[][] dp = new double[width][height];
        for (int y = 0; y < height; y++) {
            dp[0][y] = f.apply(picture, 0, y);
        }

        for (int x = 1; x < width; x++) {
            for (int y = 0; y < height; y++) {
                double best = dp[x - 1][y];
                if (y > 0) {
                    best = Math.min(best, dp[x - 1][y - 1]);
                }
                if (y < height - 1) {
                    best = Math.min(best, dp[x - 1][y + 1]);
                }
                dp[x][y] = f.apply(picture, x, y) + best;
            }
        }

        List<Integer> result = new ArrayList<>(width);
        int bestY = 0;
        for (int y = 1; y < height; y++) {
            if (dp[width - 1][y] < dp[width - 1][bestY]) {
                bestY = y;
            }
        }
        result.add(bestY);

        for (int x = width - 2; x >= 0; x--) {
            int prevY = bestY;
            if (prevY > 0 && dp[x][prevY - 1] < dp[x][bestY]) {
                bestY = prevY - 1;
            }
            if (prevY < height - 1 && dp[x][prevY + 1] < dp[x][bestY]) {
                bestY = prevY + 1;
            }
            result.add(bestY);
        }
        Collections.reverse(result);
        return result;
    }
}
