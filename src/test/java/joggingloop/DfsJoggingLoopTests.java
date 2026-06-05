package joggingloop;

import net.jqwik.api.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import graphs.Edge;
import graphs.Graph;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the {@link DfsJoggingLoop} class.
 *
 * <p>The {@code @Example} cases build small graphs by hand whose correct loop can be determined by
 * inspection. Because {@link DfsJoggingLoop} explores neighbors in the order returned by
 * {@link Graph#neighbors}, and {@link #graphOf} preserves the insertion order of edges, each
 * hand-built graph has a single, predictable result.
 *
 * <p>The {@code @Property} cases generate arbitrary graphs and assert the structural invariants of
 * a jogging loop on whatever route is produced.
 *
 * @see DfsJoggingLoop
 */
public class DfsJoggingLoopTests {

    // ---------------------------------------------------------------------------------------------
    // Graph construction helpers
    // ---------------------------------------------------------------------------------------------

    /**
     * Returns a {@link Graph} whose adjacency lists are exactly the given edges, grouped by their
     * {@code from} vertex and kept in the order they appear in {@code edges}. A vertex with no
     * outgoing edges has an empty neighbor list.
     *
     * @param edges the directed, weighted edges of the graph, in the desired traversal order.
     * @param <V>   the type of vertices.
     * @return a graph backed by the given edges.
     */
    private static <V> Graph<V> graphOf(List<Edge<V>> edges) {
        Map<V, List<Edge<V>>> adjacency = new HashMap<>();
        for (Edge<V> edge : edges) {
            adjacency.computeIfAbsent(edge.from, key -> new ArrayList<>()).add(edge);
        }
        return vertex -> adjacency.getOrDefault(vertex, List.of());
    }

    /**
     * Returns a {@link DfsJoggingLoop} over the given edges with the given start, target, and
     * tolerance already configured.
     */
    private static DfsJoggingLoop<String> planner(
            List<Edge<String>> edges, String start, double target, double tolerance) {
        DfsJoggingLoop<String> loop = new DfsJoggingLoop<>(graphOf(edges));
        loop.setStart(start);
        loop.setTargetLength(target, tolerance);
        return loop;
    }

    /**
     * Returns the sum of the weights of the given edges.
     */
    private static double totalWeight(List<Edge<String>> edges) {
        double sum = 0.0;
        for (Edge<String> edge : edges) {
            sum += edge.weight;
        }
        return sum;
    }

    // ---------------------------------------------------------------------------------------------
    // Hand-constructed graphs (correct loop determinable by inspection)
    // ---------------------------------------------------------------------------------------------

    @Example
    void triangleHasSingleLoop() {
        List<Edge<String>> edges = List.of(
            new Edge<>("A", "B", 1.0),
            new Edge<>("B", "C", 1.0),
            new Edge<>("C", "A", 1.0));
        DfsJoggingLoop<String> loop = planner(edges, "A", 3.0, 0.0);
        loop.generateLoop();

        assertEquals(
            List.of(
                new Edge<>("A", "B", 1.0),
                new Edge<>("B", "C", 1.0),
                new Edge<>("C", "A", 1.0)),
            loop.currentRoute());
    }

    @Example
    void firstNeighborWins() {
        // Two valid loops of equal length; DFS explores A->B before A->C, so it returns A->B->A.
        List<Edge<String>> edges = List.of(
            new Edge<>("A", "B", 2.0),
            new Edge<>("A", "C", 2.0),
            new Edge<>("B", "A", 2.0),
            new Edge<>("C", "A", 2.0));
        DfsJoggingLoop<String> loop = planner(edges, "A", 4.0, 0.0);
        loop.generateLoop();

        assertEquals(
            List.of(
                new Edge<>("A", "B", 2.0),
                new Edge<>("B", "A", 2.0)),
            loop.currentRoute());
    }

    @Example
    void rejectsLoopOutsideToleranceAndPicksLongerOne() {
        // A->B->A totals 2 (rejected: far from target 20). A->C->A totals 20 (accepted).
        // Exercises the "return to start but not within tolerance" branch and a backtrack.
        List<Edge<String>> edges = List.of(
            new Edge<>("A", "B", 1.0),
            new Edge<>("A", "C", 10.0),
            new Edge<>("B", "A", 1.0),
            new Edge<>("C", "A", 10.0));
        DfsJoggingLoop<String> loop = planner(edges, "A", 20.0, 1.0);
        loop.generateLoop();

        assertEquals(
            List.of(
                new Edge<>("A", "C", 10.0),
                new Edge<>("C", "A", 10.0)),
            loop.currentRoute());
    }

    @Example
    void prunesBranchThatExceedsBound() {
        // A->B has weight 100, far beyond target+tolerance, so that branch is pruned before B is
        // ever entered. The accepted loop is the cheap A->C->A.
        List<Edge<String>> edges = List.of(
            new Edge<>("A", "B", 100.0),
            new Edge<>("A", "C", 1.0),
            new Edge<>("B", "A", 1.0),
            new Edge<>("C", "A", 2.0));
        DfsJoggingLoop<String> loop = planner(edges, "A", 3.0, 0.0);
        loop.generateLoop();

        assertEquals(
            List.of(
                new Edge<>("A", "C", 1.0),
                new Edge<>("C", "A", 2.0)),
            loop.currentRoute());
    }

    @Example
    void skipsAlreadyVisitedIntermediateVertex() {
        // At C, the first neighbor C->B leads to an already-visited vertex and is skipped to keep
        // the cycle simple; the search then takes C->A to close the loop.
        List<Edge<String>> edges = List.of(
            new Edge<>("A", "B", 1.0),
            new Edge<>("B", "C", 1.0),
            new Edge<>("C", "B", 1.0),
            new Edge<>("C", "A", 1.0));
        DfsJoggingLoop<String> loop = planner(edges, "A", 3.0, 0.0);
        loop.generateLoop();

        assertEquals(
            List.of(
                new Edge<>("A", "B", 1.0),
                new Edge<>("B", "C", 1.0),
                new Edge<>("C", "A", 1.0)),
            loop.currentRoute());
    }

    @Example
    void selfLoopAtStartIsNotAValidLoop() {
        // A lone self-loop A->A cannot form a loop, since a real cycle needs at least one edge
        // before returning to the start.
        List<Edge<String>> edges = List.of(new Edge<>("A", "A", 3.0));
        DfsJoggingLoop<String> loop = planner(edges, "A", 3.0, 0.0);
        loop.generateLoop();

        assertTrue(loop.currentRoute().isEmpty());
    }

    @Example
    void deadEndYieldsNoLoop() {
        List<Edge<String>> edges = List.of(new Edge<>("A", "B", 1.0));
        DfsJoggingLoop<String> loop = planner(edges, "A", 2.0, 0.0);
        loop.generateLoop();

        assertTrue(loop.currentRoute().isEmpty());
    }

    @Example
    void startWithNoOutgoingEdgesYieldsNoLoop() {
        List<Edge<String>> edges = List.of(new Edge<>("B", "A", 1.0));
        DfsJoggingLoop<String> loop = planner(edges, "A", 1.0, 0.0);
        loop.generateLoop();

        assertTrue(loop.currentRoute().isEmpty());
    }

    @Example
    void generateLoopWithoutStartYieldsNoLoop() {
        // Start is never set, so generateLoop has nowhere to begin.
        DfsJoggingLoop<String> loop = new DfsJoggingLoop<>(
            graphOf(List.of(new Edge<>("A", "B", 1.0), new Edge<>("B", "A", 1.0))));
        loop.setTargetLength(2.0, 0.0);
        loop.generateLoop();

        assertTrue(loop.currentRoute().isEmpty());
    }

    @Example
    void currentRouteIsADefensiveCopy() {
        List<Edge<String>> edges = List.of(
            new Edge<>("A", "B", 1.0),
            new Edge<>("B", "A", 1.0));
        DfsJoggingLoop<String> loop = planner(edges, "A", 2.0, 0.0);
        loop.generateLoop();

        List<Edge<String>> route = loop.currentRoute();
        assertFalse(route.isEmpty());
        route.clear();
        assertFalse(loop.currentRoute().isEmpty(), "mutating the returned list must not affect state");
    }

    // ---------------------------------------------------------------------------------------------
    // State behavior
    // ---------------------------------------------------------------------------------------------

    @Example
    void setStartClearsRoute() {
        List<Edge<String>> edges = List.of(
            new Edge<>("A", "B", 1.0),
            new Edge<>("B", "A", 1.0));
        DfsJoggingLoop<String> loop = planner(edges, "A", 2.0, 0.0);
        loop.generateLoop();
        assertFalse(loop.currentRoute().isEmpty());

        loop.setStart("B");
        assertTrue(loop.currentRoute().isEmpty());
    }

    @Example
    void setTargetLengthClearsRouteWhenNoLongerWithinTolerance() {
        List<Edge<String>> edges = List.of(
            new Edge<>("A", "B", 1.0),
            new Edge<>("B", "A", 1.0));
        DfsJoggingLoop<String> loop = planner(edges, "A", 2.0, 0.0);
        loop.generateLoop();
        assertFalse(loop.currentRoute().isEmpty());

        // The stored loop totals 2; a target of 100 with tolerance 0 no longer fits it.
        loop.setTargetLength(100.0, 0.0);
        assertTrue(loop.currentRoute().isEmpty());
    }

    @Example
    void setTargetLengthKeepsRouteWhenStillWithinTolerance() {
        List<Edge<String>> edges = List.of(
            new Edge<>("A", "B", 1.0),
            new Edge<>("B", "A", 1.0));
        DfsJoggingLoop<String> loop = planner(edges, "A", 2.0, 0.0);
        loop.generateLoop();
        assertFalse(loop.currentRoute().isEmpty());

        // The stored loop totals 2, which still lies within tolerance of the new target.
        loop.setTargetLength(2.5, 1.0);
        assertFalse(loop.currentRoute().isEmpty());
    }

    @Example
    void setTargetLengthOnEmptyRouteIsHarmless() {
        DfsJoggingLoop<String> loop = new DfsJoggingLoop<>(graphOf(List.of()));
        loop.setStart("A");
        loop.setTargetLength(5.0, 1.0);
        assertTrue(loop.currentRoute().isEmpty());
    }

    @Example
    void generateLoopWithNoValidLoopLeavesRouteEmpty() {
        // The only cycle (A->B->A, total 2) lies outside the tolerance window around 10.
        List<Edge<String>> edges = List.of(
            new Edge<>("A", "B", 1.0),
            new Edge<>("B", "A", 1.0));
        DfsJoggingLoop<String> loop = planner(edges, "A", 10.0, 0.0);
        loop.generateLoop();
        assertTrue(loop.currentRoute().isEmpty());
    }

    @Example
    void regeneratingReplacesPreviousRoute() {
        List<Edge<String>> edges = List.of(
            new Edge<>("A", "B", 1.0),
            new Edge<>("B", "A", 1.0));
        DfsJoggingLoop<String> loop = planner(edges, "A", 2.0, 0.0);
        loop.generateLoop();
        assertFalse(loop.currentRoute().isEmpty());

        // Re-running with a target that no graph loop satisfies must clear the stored route.
        loop.setStart("A");
        loop.setTargetLength(999.0, 0.0);
        loop.generateLoop();
        assertTrue(loop.currentRoute().isEmpty());
    }

    // ---------------------------------------------------------------------------------------------
    // Property-based invariants on any generated loop
    // ---------------------------------------------------------------------------------------------

    @Property
    void generatedLoopSatisfiesInvariants(@ForAll("scenarios") Scenario scenario) {
        DfsJoggingLoop<Integer> loop = new DfsJoggingLoop<>(graphOf(scenario.edges));
        loop.setStart(scenario.start);
        loop.setTargetLength(scenario.target, scenario.tolerance);
        loop.generateLoop();

        List<Edge<Integer>> route = loop.currentRoute();
        if (route.isEmpty()) {
            return;
        }

        // (1) The first edge departs from the start vertex.
        assertEquals(scenario.start, route.get(0).from);

        // (2) The last edge arrives at the start vertex.
        assertEquals(scenario.start, route.get(route.size() - 1).to);

        // (3) Each edge's destination equals the next edge's origin.
        for (int i = 0; i < route.size() - 1; i += 1) {
            assertEquals(route.get(i).to, route.get(i + 1).from);
        }

        // (4) No vertex repeats except the start. The origins of the edges are exactly the
        //     vertices in visiting order before returning to the start, so they must be distinct.
        Set<Integer> origins = new HashSet<>();
        double sum = 0.0;
        for (Edge<Integer> edge : route) {
            assertTrue(origins.add(edge.from), "vertex " + edge.from + " repeated in loop");
            sum += edge.weight;
        }

        // (5) The total weight is within tolerance of the target.
        assertTrue(
            Math.abs(sum - scenario.target) <= scenario.tolerance,
            "total weight " + sum + " not within " + scenario.tolerance + " of " + scenario.target);
    }

    /**
     * A randomly generated planning problem: a set of directed weighted edges among the vertices
     * {@code 0..5}, a start vertex, a target length, and a tolerance.
     */
    static final class Scenario {
        final List<Edge<Integer>> edges;
        final int start;
        final double target;
        final double tolerance;

        Scenario(List<Edge<Integer>> edges, int start, double target, double tolerance) {
            this.edges = edges;
            this.start = start;
            this.target = target;
            this.tolerance = tolerance;
        }

        @Override
        public String toString() {
            StringBuilder builder = new StringBuilder("start=" + start
                + " target=" + target + " tolerance=" + tolerance + " edges=[");
            for (Edge<Integer> edge : edges) {
                builder.append(edge.from).append("->").append(edge.to)
                    .append("(").append(edge.weight).append(") ");
            }
            return builder.append("]").toString();
        }
    }

    @Provide
    Arbitrary<Scenario> scenarios() {
        Arbitrary<Edge<Integer>> edge = Combinators.combine(
            Arbitraries.integers().between(0, 5),
            Arbitraries.integers().between(0, 5),
            Arbitraries.integers().between(1, 10).map(Integer::doubleValue)
        ).as((from, to, weight) -> new Edge<>(from, to, weight));

        Arbitrary<List<Edge<Integer>>> edges = edge.list().ofMaxSize(15);
        Arbitrary<Integer> start = Arbitraries.integers().between(0, 5);
        Arbitrary<Double> target = Arbitraries.doubles().between(0.0, 40.0);
        // A generous tolerance so loops are found often enough to exercise the invariants.
        Arbitrary<Double> tolerance = Arbitraries.doubles().between(0.0, 50.0);

        return Combinators.combine(edges, start, target, tolerance).as(Scenario::new);
    }
}
