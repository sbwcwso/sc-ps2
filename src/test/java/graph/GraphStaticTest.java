/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Set;

import org.junit.Test;

/**
 * Tests for static methods of Graph.
 * 
 * To facilitate testing multiple implementations of Graph, instance methods are
 * tested in GraphInstanceTest.
 */
public class GraphStaticTest {

    // Testing strategy
    // empty()
    // no inputs, only output is empty graph
    // observe with vertices()

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    @Test
    public void testEmptyVerticesEmpty() {
        assertEquals("expected empty() graph to have no vertices",
                Collections.emptySet(), Graph.empty().vertices());
    }

    // test other vertex label types in Problem 3.2
    // add a few additional tests to the provided GraphStaticTest.java that create
    // and use Graph instances with a couple different types of (immutable) labels.
    @Test
    public void testEmptyWithIntegerLabels() {
        Graph<Integer> graph = Graph.empty();
        assertEquals("expected empty() graph to have no vertices",
                Collections.emptySet(), graph.vertices());
        assertTrue("expected adding vertex 1 to succeed", graph.add(1));
        assertTrue("expected adding vertex 2 to succeed", graph.add(2));
        assertEquals("expected vertices to contain 1 and 2",
                Set.of(1, 2), graph.vertices());
        assertEquals("expected setting edge 1->2 with weight 5 to return 0",
                0, graph.set(1, 2, 5));
    }

    @Test
    public void testEmptyWithCharacterLabels() {
        Graph<Character> graph = Graph.empty();
        assertEquals("expected empty() graph to have no vertices",
                Collections.emptySet(), graph.vertices());
        assertTrue("expected adding vertex 'A' to succeed", graph.add('A'));
        assertTrue("expected adding vertex 'B' to succeed", graph.add('B'));
        assertEquals("expected vertices to contain 'A' and 'B'",
                Set.of('A', 'B'), graph.vertices());
        assertEquals("expected setting edge 'A'->'B' with weight 3 to return 0",
                0, graph.set('A', 'B', 3));
    }

    @Test
    public void testEmptyWithDoubleLabels() {
        Graph<Double> graph = Graph.empty();
        assertEquals("expected empty() graph to have no vertices",
                Collections.emptySet(), graph.vertices());
        assertTrue("expected adding vertex 1.1 to succeed", graph.add(1.1));
        assertTrue("expected adding vertex 2.2 to succeed", graph.add(2.2));
        assertEquals("expected vertices to contain 1.1 and 2.2",
                Set.of(1.1, 2.2), graph.vertices());
        assertEquals("expected setting edge 1.1->2.2 with weight 7 to return 0",
                0, graph.set(1.1, 2.2, 7));
    }
}
