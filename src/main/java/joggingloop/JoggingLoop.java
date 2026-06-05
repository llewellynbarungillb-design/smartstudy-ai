package joggingloop;

import java.util.List;

import graphs.Edge;
import graphs.Graph;

/**
 * Plans a closed "jogging loop" over a {@link Graph} whose vertices have type {@code V}.
 *
 * <p>A jogging loop is a route that departs from a chosen start vertex, travels along a
 * sequence of edges, and returns to that same start vertex, with a total length close to a
 * desired target.
 *
 * <p>An instance holds four pieces of state:
 * <ul>
 *   <li>the <b>start vertex</b> from which every loop departs and at which it returns;</li>
 *   <li>the <b>target length</b>, the desired total length of a loop;</li>
 *   <li>the <b>tolerance</b>, the largest amount by which a loop's total length may deviate
 *       from the target length;</li>
 *   <li>the <b>current loop</b>, the most recently generated route expressed as an ordered
 *       {@code List} of {@link Edge}.</li>
 * </ul>
 *
 * @param <V> the type of vertices.
 * @see Graph
 * @see Edge
 */
public interface JoggingLoop<V> {

    /**
     * Sets the origin vertex from which every generated loop departs and at which it returns,
     * and clears the current loop.
     *
     * @param start the vertex that every generated loop must begin and end at.
     */
    void setStart(V start);

    /**
     * Sets the desired total length of a loop and the largest amount by which a loop's total
     * length may deviate from that desired length. If the current loop's total length no longer
     * lies within the newly specified tolerance of the newly specified length, the current loop
     * is cleared.
     *
     * @param distance  the desired total length of a loop.
     * @param tolerance the largest amount by which a loop's total length may deviate from
     *                  {@code distance}.
     */
    void setTargetLength(double distance, double tolerance);

    /**
     * Produces a new jogging loop and stores it as the current loop, replacing any previously
     * stored loop.
     *
     * <p>The returned route is an ordered list of edges that, taken in order, describes a closed
     * loop with the following properties:
     * <ul>
     *   <li>the first edge departs from the start vertex and the last edge arrives at the start
     *       vertex (the loop begins and ends at the start vertex);</li>
     *   <li>the destination ({@code to}) of each edge equals the origin ({@code from}) of the
     *       next edge in the list, so the edges connect end to end into a single continuous
     *       route;</li>
     *   <li>the sum of the edge weights deviates from the target length by no more than the
     *       tolerance.</li>
     * </ul>
     *
     * <p>The generated loop becomes the current loop and can be retrieved with
     * {@link #currentRoute()}.
     */
    void generateLoop();

    /**
     * Returns the current loop: the most recently generated route, or no route if none has been
     * generated or the previously generated route has since been cleared.
     *
     * @return the current loop as an ordered list of edges that connect end to end and begin and
     *         end at the start vertex.
     */
    List<Edge<V>> currentRoute();
}
