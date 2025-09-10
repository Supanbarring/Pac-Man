package graph;

import enums.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/**
 * Graph Class:
 * Represents a graph data structure where each node corresponds to a navigable cell in the maze
 * (represented by Vertex objects), and edges represent possible movements between cells.
 *
 * Key Features:
 * - Stores a set of vertices (V) without duplicates.
 * - Allows adding edges between points (cells in the maze).
 * - Implements a BFS-based shortest path search. Ghosts use this to find the shortest path to Pac-Man.
 * - Provides a method to reset BFS state for repeated path calculations.
 */
public class Graph {

    // The set of vertices in the graph. Each Vertex represents a cell in the maze.
    // Using a HashSet ensures no duplicates and allows efficient lookup.
    public Set<Vertex> V;

    /**
     * Constructor:
     * Initializes an empty graph with no vertices.
     * Vertices will be added as needed when edges are introduced or during BFS expansions.
     */
    public Graph() {
        V = new HashSet<>();
    }




    /**
     * addEdge(Point p, Point q):
     * Creates an undirected edge between the vertices at points p and q.
     *
     * Steps:
     * 1. Check if vertices for p and q already exist. If not, create and add them to the graph.
     * 2. Add each vertex to the other's neighbours set, forming an undirected edge.
     *
     * This method ensures that whenever a new edge is added, the necessary vertices are present.
     *
     * @param p The first point representing the coordinates of one maze cell.
     * @param q The second point representing another maze cell.
     */

    public void addEdge(Point p, Point q) {

        Vertex u = null, v = null;

        // when adding an edge you need to check if the vertices already exist.
        // A Hashset makes this efficient

        //find the vertices corresponding to points p and q
        for(Vertex w : V) {
            if(w.label.getX() == p.getX() && w.label.getY() == p.getY()) u = w;
            if(w.label.getX() == q.getX() && w.label.getY() == q.getY()) v = w;
        }

        //if a vertex does not exist, add it
        if(u == null) {
            u = new Vertex(p);
            V.add(u);
        }

        if(v == null) {
            v = new Vertex(q);
            V.add(v);
        }

        //add each vertex to the other's neighbours
        //When an edge is added, neighbours are updated
        u.neighbours.add(v);
        v.neighbours.add(u);

    }


    /**
     * BFSMethod(Point start):
     * Performs a Breadth-First Search (BFS) on the graph starting from the vertex that corresponds to 'start'.
     *
     * Steps:
     * 1. Find the start vertex 's'. If not found, throw an exception.
     * 2. Mark 's' as GRAY (discovered), set distance=0, and enqueue it.
     * 3. While the queue is not empty:
     *    - Dequeue a vertex 'u'.
     *    - For each neighbour 'v' of 'u':
     *        If 'v' is WHITE (unvisited), mark it GRAY, set distance=u.distance+1,
     *        set v.predecessor=u, and enqueue v.
     *    - Mark 'u' as BLACK (fully processed).
     *
     * BFS ensures shortest paths in an unweighted graph since we explore all vertices at a given distance
     * before moving on to vertices at a greater distance.
     *
     * @param start The starting point (coordinates) from which BFS begins.
     * @throws Exception if the start vertex is not found in the graph.
     */

    public void BFSMethod(Point start) throws Exception {

        ArrayList<Vertex> Q = new ArrayList<>(); //BFS using an ArrayList as a queue
        Vertex s = null, u;

        //Find the starting vertex
        for(Vertex v : V)
            if(v.label.getX() == start.getX() && v.label.getY() == start.getY()) s = v;

        if(s == null) throw new Exception("There is no such node in the graph");

        //Initialize the starting vertex
        s.color = Color.GRAY;
        s.distance = 0;
        Q.add(s);

        //BFS algorithm
        while(!Q.isEmpty()) {
            u = Q.getFirst();
            Q.remove(u); //Dequeue the next vertex

            for(Vertex v: u.neighbours) {
                if(v.color.equals(Color.WHITE)) { //If the neighbour is unvisited
                    v.color = Color.GRAY; //mark as discovered
                    v.distance = u.distance + 1; //Update distance
                    v.predecessor = u; //track the predecessor //v was discovered via u
                    Q.add(v); //Enqueue the neighbour
                }
            }

            u.color = Color.BLACK; //Mark the vertex as fully processed
        }

    }

    /**
     * shortestPath(Point start, Point end):
     * Uses BFS to find the shortest path between two points in the maze.
     *
     * Steps:
     * 1. Reset all vertices (restartBFS) to ensure a fresh BFS run.
     * 2. Run BFS from 'start' to populate distances and predecessors.
     * 3. Locate the 'end' vertex.
     * 4. Trace backwards from the 'end' vertex using the predecessor chain to reconstruct the shortest path.
     *
     * This method returns an ArrayList of Points that represent the cells along the shortest path from start to end,
     * including both endpoints.
     *
     * @param start The starting cell coordinate.
     * @param end   The target cell coordinate (e.g., Pac-Man's position).
     * @return An ArrayList of Points representing the shortest path, or null if no path is found.
     */
    public ArrayList<Point> shortestPath(Point start, Point end) {
        try {
            this.restartBFS(); //resets all vertices to their initial state
            BFSMethod(start); //starts BFS from start to populate distances and predecessors

            Vertex u;
            Vertex pre = null;
            ArrayList<Point> shortestPathList = new ArrayList<>();

            //Find the end vertex
            for(Vertex v : V) {
                if(v.label.getX() == end.getX() && v.label.getY() == end.getY())
                {
                    u = v;
                    pre = u.predecessor;
                }
            }
            shortestPathList.add(end);

            //Track back the path using predecessors
            while(pre != null && pre.predecessor != null) {
                shortestPathList.addFirst(pre.label);
                pre = pre.predecessor;
            }

            return shortestPathList;
        }
        catch(Exception e) {
            System.out.println(e.getMessage());
        }

        return null;
    }

    /**
     * restartBFS():
     * Resets all vertices in the graph to their initial state before a BFS run.
     * This method sets each vertex's color to WHITE, distance to 0, and predecessor to null.
     *
     * This ensures that repeated BFS calls can be done from scratch without stale data.
     */
    public void restartBFS() {
        for(Vertex v : V) {
            v.color = Color.WHITE;
            v.distance = 0;
            v.predecessor = null;
        }
    }

}