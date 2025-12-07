/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * An implementation of Graph.
 * 
 * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteVerticesGraph implements Graph<String> {
    
    private final List<Vertex> vertices = new ArrayList<>();
    
    // Abstraction function:
    //   AF(vertices) = a directed graph where the set of vertices is represented by the
    //                  list of `Vertex` objects in `vertices`. Each `Vertex` object
    //                  contains its label and maps of incoming and outgoing edges with weights.
    // Representation invariant:
    //   - `vertices` is non-null.
    //   - Every vertex in `vertices` is non-null.
    //   - No two vertices in `vertices` have the same label.
    //   - No edge in any vertex points to a non-existent vertex in the graph.
    //   - No edge in any vertex has non-positive weight (enforced by Vertex's RI).
    //   - All edges are represented in both source and target vertices.
    //   - No repeat edges between the same source and target vertices.
    // Safety from rep exposure:
    //   - The field `vertices` is private and final.
    //   - `vertices()` returns a new Set instance, not exposing any internal representation.
    //   - `sources()` and `targets()` return new Map instances, not exposing any
    //   - `vertices` and it's elements can only be changed by methods in this class.
    //   T
    
    public ConcreteVerticesGraph() {
        checkRep();
    }
    
    // checkRep
    void checkRep() {
        assert vertices != null : "vertices cannot be null";
        Set<String> labels = new java.util.HashSet<>();
        for (Vertex v : vertices) {
            assert v != null : "vertex cannot be null";
            String label = v.getLabel();
            assert !labels.contains(label) : "duplicate vertex label: " + label;
            labels.add(label);
        }
        // check that all edges point to existing vertices
        for (Vertex v : vertices) {
            for (String target : v.targets().keySet()) {
                assert labels.contains(target) : "edge points to non-existent vertex: " + target;
            }
            for (String source : v.sources().keySet()) {
                assert labels.contains(source) : "edge points from non-existent vertex: " + source;
            }
        }
    }
    
    @Override
    public boolean add(String vertex) {
        for (Vertex v : vertices) {
            if (v.getLabel().equals(vertex)) {
                checkRep();
                return false; // vertex already exists
            }
        }
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }
    
    @Override
    public int set(String source, String target, int weight) {
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be nonnegative");
        }

        Vertex sourceVertex = null;
        Vertex targetVertex = null;

        for (Vertex v : vertices) {
            if (v.getLabel().equals(source)) {
                sourceVertex = v;
            }
            if (v.getLabel().equals(target)) {
                targetVertex = v;
            }
            if (sourceVertex != null && targetVertex != null) {
                break;
            }
        }

        if (weight > 0) {
            if (sourceVertex == null) {
                sourceVertex = new Vertex(source);
                vertices.add(sourceVertex);
            }
            if (targetVertex == null) {
                if (target.equals(source)) {
                    targetVertex = sourceVertex;
                }
                else {
                    targetVertex = new Vertex(target);
                    vertices.add(targetVertex);
                }
            }
            int previousWeightFromSource = sourceVertex.addTarget(target, weight);
            int previousWeightFromTarget = targetVertex.addSource(source, weight);
            assert previousWeightFromSource == previousWeightFromTarget : "inconsistent edge weights";
            checkRep();
            return previousWeightFromSource;
        } else {
            // weight == 0, remove edge if it exists
            int previousWeight = 0;
            if (sourceVertex != null && targetVertex != null) {
                previousWeight = sourceVertex.removeTarget(target);
                int prev = targetVertex.removeSource(source);
                assert previousWeight == prev : "inconsistent edge weights on removal";
            }
            checkRep();
            return previousWeight;
        }
    }
    
    @Override
    public boolean remove(String vertex) {
        Vertex vertexToRemove = null;
        for (Vertex v : vertices) {
            if (v.getLabel().equals(vertex)) {
                vertexToRemove = v;
                break;
            }
        }
        if (vertexToRemove == null) {
            checkRep();
            return false; // vertex not found
        }

        vertices.remove(vertexToRemove);

        // Remove all edges to and from this vertex
        for (Vertex v : vertices) {
            if (!v.getLabel().equals(vertex)) {
                v.removeTarget(vertex);
                v.removeSource(vertex);
            }
        }

        checkRep();
        return true;

    }
    
    @Override
    public Set<String> vertices() {
        Set<String> vertexLabels = new java.util.HashSet<>();
        for (Vertex v : vertices) {
            checkRep();
            vertexLabels.add(v.getLabel());
        }
        checkRep();
        return vertexLabels;
    }
    
    @Override
    public Map<String, Integer> sources(String target) {
        for (Vertex v : vertices) {
            if (v.getLabel().equals(target)) {
                checkRep();
                return new HashMap<>(v.sources());
            }
        }
        checkRep();
        return new HashMap<>();
    }
    
    @Override
    public Map<String, Integer> targets(String source) {
        for (Vertex v : vertices) {
            if (v.getLabel().equals(source)) {
                checkRep();
                return new HashMap<>(v.targets());
            }
        }
        checkRep();
        return new HashMap<>();
    }
    
    // toString()
    /**
     * String representation of this graph.
     * Format:
     *   "Graph: X vertices
     *    [Vertex 1 toString]
     *    [Vertex 2 toString]
     *    ..."
     * where vertices are sorted alphabetically by label.
     * 
     * @return string representation of the graph
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Graph: %d vertices\n", vertices.size()));
        
        // Sort vertices by label for consistent output
        List<Vertex> sortedVertices = new ArrayList<>(vertices);
        sortedVertices.sort((v1, v2) -> v1.getLabel().compareTo(v2.getLabel()));
        
        // Use each vertex's toString() method
        for (Vertex v : sortedVertices) {
            sb.append(v.toString());
        }
        
        return sb.toString();
    }
    
}

/**
 * An Vertex in a graph.
 * 
 * Mutable.
 * This class is internal to the rep of ConcreteVerticesGraph.
 * 
 * <p>PS2 instructions: the specification and implementation of this class is
 * up to you.
 */
class Vertex {
    
    private final String label;
    private final Map<String, Integer> sources = new HashMap<>();
    private final Map<String, Integer> targets = new HashMap<>();
    
    // Abstraction function:
    //   vertex with label `label`, incoming edges `sources`, outgoing edges `targets`
    // Representation invariant:
    //   `label` != null
    //   `sources` != null
    //   `targets` != null
    //    all weights in `sources` and `targets` > 0
    // Safety from rep exposure:
    //    `label` are private and final, String is immutable.
    //    `sources` and `targets` are private and are defensive copied in sources() and target().
    //    `sources` and `targets` can only be changed by methods in this class.
    
    // constructor
    public Vertex(String label) {
        this.label = label;
        checkRep();
    }
    
    void checkRep() {
        assert label != null : "label cannot be null";
        assert sources != null : "sources cannot be null";
        assert targets != null : "targets cannot be null";
        for (int weight : sources.values()) {
            assert weight > 0 : "source edge weight must be positive";
        }
        for (int weight : targets.values()) {
            assert weight > 0 : "target edge weight must be positive";
        }
    }

    /**
     * Add a source edge to this vertex.
     * @param source the label of the source vertex
     * @param weight the weight of the edge
     * @return previous weight of the edge, or 0 if there was no such edge
     */
    public int addSource(String source, int weight) {
        Integer previousWeight = sources.put(source, weight);
        checkRep();
        return previousWeight == null ? 0 : previousWeight;
    }

    /**
     * Add a target edge to this vertex.
     * @param target the label of the target vertex
     * @param weight the weight of the edge
     * @return previous weight of the edge, or 0 if there was no such edge
     */
    public int addTarget(String target, int weight) {
        Integer previousWeight = targets.put(target, weight);
        checkRep();
        return previousWeight == null ? 0 : previousWeight;
    }

    /**
     * Remove a source edge from this vertex.
     * @param source the label of the source vertex
     * @return previous weight of the edge, or 0 if there was no such edge
     */
    public int removeSource(String source) {
        Integer previousWeight = sources.remove(source);
        checkRep();
        return previousWeight == null ? 0 : previousWeight;
    }

    /**
     * Remove a target edge from this vertex.
     * @param target the label of the target vertex
     * @return previous weight of the edge, or 0 if there was no such edge
     */
    public int removeTarget(String target) {
        Integer previousWeight = targets.remove(target);
        checkRep();
        return previousWeight == null ? 0 : previousWeight;
    }
    
    /**
     * Get the label of this vertex.
     * @return the label
     */
    public String getLabel() {
        return label;
    }

    /** 
     * Get a copy of the sources map.
     * @return a map of source labels to weights
     */
    public Map<String, Integer> sources() {
        return new HashMap<>(sources);
    }

    /**
     * Get a copy of the targets map.
     * @return a map of target labels to weights
     */
    public Map<String, Integer> targets() {
        return new HashMap<>(targets);
    }

    
    /**
     * String representation of this vertex.
     * Format:
     *   Vertex [label]:
     *     Incoming edges: source1 --(weight1)--> [label], source2 --(weight2)--> [label], ...
     *     Outgoing edges: [label] --(weight1)--> target1, [label] --(weight2)--> target2, ...
     * Sources and targets are sorted alphabetically.
     * 
     * @return string representation
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Vertex [").append(label).append("]:\n");
        
        // Incoming edges (sources)
        List<String> sortedSources = new ArrayList<>(sources.keySet());
        sortedSources.sort(String::compareTo);
        sb.append("  Incoming edges: ");
        if (sortedSources.isEmpty()) {
            sb.append("(none)");
        } else {
            List<String> incomingEdges = new ArrayList<>();
            for (String source : sortedSources) {
                incomingEdges.add(String.format("%s --(%d)--> %s", 
                                               source, sources.get(source), label));
            }
            sb.append(String.join(", ", incomingEdges));
        }
        sb.append("\n");
        
        // Outgoing edges (targets)
        List<String> sortedTargets = new ArrayList<>(targets.keySet());
        sortedTargets.sort(String::compareTo);
        sb.append("  Outgoing edges: ");
        if (sortedTargets.isEmpty()) {
            sb.append("(none)");
        } else {
            List<String> outgoingEdges = new ArrayList<>();
            for (String target : sortedTargets) {
                outgoingEdges.add(String.format("%s --(%d)--> %s", 
                                               label, targets.get(target), target));
            }
            sb.append(String.join(", ", outgoingEdges));
        }
        sb.append("\n");
        
        return sb.toString();
    }
}
