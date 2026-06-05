package joggingloop;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import graphs.Edge;
import graphs.Graph;

/**
 * Depth-first-search implementation of {@link JoggingLoop} that finds a simple cycle through a
 * {@link Graph} whose total length is within tolerance of a target.
 *
 * <p>The search is an exhaustive depth-first traversal with backtracking. It extends a route one
 * edge at a time from the start vertex, marking each vertex visited as it descends and unmarking it
 * on backtrack, so that no vertex other than the start can repeat. A route succeeds when it returns
 * to the start with a total weight within tolerance of the target. {@link #generateLoop()} stores
 * the first such route it discovers, or leaves the route empty if none exists.
 *
 * <p>This class assumes edge weights are non-negative (as physical jogging distances are). The
 * pruning step below relies on that assumption; see {@link #exceedsBound(double)}.
 *
 * @param <V> the type of vertices.
 * @see JoggingLoop
 * @see Graph
 * @see Edge
 */
public class DfsJoggingLoop<V> implements JoggingLoop<V> {

    /**
     * The graph that every generated route traverses.
     */
    private final Graph<V> graph;
    /**
     * The vertex at which every route begins and ends, or {@code null} if not yet set.
     */
    private V start;
    /**
     * The desired total length of a route.
     */
    private double targetLength;
    /**
     * The largest amount by which a route's total length may deviate from {@link #targetLength}.
     */
    private double tolerance;
    /**
     * The current route, never {@code null}; empty when no route is stored.
     */
    private List<Edge<V>> route;

    /**
     * Constructs a planner over the given graph with no start vertex and no stored route.
     *
     * @param graph the graph that generated routes will traverse.
     */
    public DfsJoggingLoop(Graph<V> graph) {
        this.graph = graph;
        this.route = new ArrayList<>();
    }

    @Override
    public void setStart(V start) {
        this.start = start;
        this.route = new ArrayList<>();
    }

    @Override
    public void setTargetLength(double distance, double tolerance) {
        this.targetLength = distance;
        this.tolerance = tolerance;
        // Drop the stored route if its length no longer fits the new target/tolerance window.
        if (!route.isEmpty() && !withinTolerance(totalWeight(route))) {
            this.route = new ArrayList<>();
        }
    }

    @Override
    public void generateLoop() {
        // Begin with an empty route, which is also the result if no valid loop is found.
        this.route = new ArrayList<>();
        if (start == null) {
            return;
        }
        List<Edge<V>> path = new ArrayList<>();
        Set<V> visited = new HashSet<>();
        // Mark the start as visited so the search only ever returns to it to close the loop,
        // never passes through it in the middle of the route.
        visited.add(start);
        if (extend(start, 0.0, path, visited)) {
            this.route = new ArrayList<>(path);
        }
    }

    @Override
    public List<Edge<V>> currentRoute() {
        // Defensive copy so callers cannot mutate the stored route.
        return new ArrayList<>(route);
    }

    /**
     * Attempts to extend {@code path} into a valid loop by exploring the outgoing edges of
     * {@code current} in depth-first order, backtracking on failure.
     *
     * <p>On success, {@code path} holds the complete loop (including the closing edge back to the
     * start) and the method returns {@code true}. On failure, {@code path} and {@code visited} are
     * restored to exactly their state on entry and the method returns {@code false}.
     *
     * @param current     the vertex currently reached by {@code path}.
     * @param accumulated the total weight of the edges in {@code path}.
     * @param path        the edges traversed so far, in order; mutated during the search.
     * @param visited     the start vertex plus every intermediate vertex on {@code path}.
     * @return {@code true} if a valid loop was found and stored in {@code path}.
     */
    private boolean extend(V current, double accumulated, List<Edge<V>> path, Set<V> visited) {
        for (Edge<V> edge : graph.neighbors(current)) {
            V next = edge.to;
            double total = accumulated + edge.weight;

            if (next.equals(start)) {
                // Returning to the start closes the loop. Require at least one prior edge so the
                // result is a real cycle, and accept only if the total length is within tolerance.
                if (!path.isEmpty() && withinTolerance(total)) {
                    path.add(edge);
                    return true;
                }
                // Otherwise the start is off limits as an intermediate vertex: do not recurse.
                continue;
            }
            if (visited.contains(next)) {
                // Skip vertices already on the path so the cycle stays simple.
                continue;
            }
            if (exceedsBound(total)) {
                // Prune: with non-negative weights, extending further can only grow the total,
                // so this branch can never close within tolerance.
                continue;
            }

            visited.add(next);
            path.add(edge);
            if (extend(next, total, path, visited)) {
                return true;
            }
            // Backtrack: undo this edge and try the next neighbor.
            path.remove(path.size() - 1);
            visited.remove(next);
        }
        return false;
    }

    /**
     * Returns whether the given total length is an acceptable loop length.
     *
     * @param total a candidate total length.
     * @return {@code true} if {@code total} deviates from the target by no more than the tolerance.
     */
    private boolean withinTolerance(double total) {
        return Math.abs(total - targetLength) <= tolerance;
    }

    /**
     * Returns whether the given total length has passed the largest acceptable loop length.
     *
     * <p>The bound is {@code targetLength + tolerance}, the upper end of the acceptance window.
     * Because edge weights are non-negative, once a partial route's length exceeds this bound no
     * extension can bring it back into the window, so the branch may be pruned.
     *
     * @param total the total length of a partial route.
     * @return {@code true} if {@code total} exceeds the largest acceptable loop length.
     */
    private boolean exceedsBound(double total) {
        return total > targetLength + tolerance;
    }

    /**
     * Returns the sum of the weights of the given edges.
     *
     * @param edges the edges to total.
     * @return the sum of the edge weights.
     */
    private double totalWeight(List<Edge<V>> edges) {
        double sum = 0.0;
        for (Edge<V> edge : edges) {
            sum += edge.weight;
        }
        return sum;
    }
}
