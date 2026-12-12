
package eg.edu.benha.ele331.services;

import eg.edu.benha.ele331.data.DataLoader;
import eg.edu.benha.ele331.model.Building;
import eg.edu.benha.ele331.model.Road;

import eg.edu.benha.ele331.structures.Edge;
import eg.edu.benha.ele331.structures.HashTable;
import eg.edu.benha.ele331.structures.UndirectedWeightedGraph;

import eg.edu.benha.ele331.algorithms.BFS;
import eg.edu.benha.ele331.algorithms.DFS;
import eg.edu.benha.ele331.algorithms.Dijkstra;
import eg.edu.benha.ele331.algorithms.ConnectedComponents;
import eg.edu.benha.ele331.algorithms.Kruskal;


public class CampusNavigationService {

    private final Building[] buildings;
    private final UndirectedWeightedGraph graph;
    private final HashTable<String, Integer> vertexMap;


    public CampusNavigationService() {

        Building[] loadedBuildings = DataLoader.buildings();
        Road[] loadedRoads = DataLoader.roads();

        if (loadedBuildings == null || loadedBuildings.length == 0) {
            throw new IllegalStateException(
                "Campus buildings have not been loaded."
            );
        }

        if (loadedRoads == null) {
            throw new IllegalStateException(
                "Campus roads have not been loaded."
            );
        }

        this.buildings = loadedBuildings.clone();

        this.graph = new UndirectedWeightedGraph(
            buildings.length
        );

        this.vertexMap = new HashTable<>();


        for (int i = 0; i < buildings.length; i++) {

            Building building = buildings[i];

            if (building == null ||
                building.buildingId() == null) {

                throw new IllegalArgumentException(
                    "Invalid building at index " + i
                );
            }

            String buildingId = building.buildingId();

            if (vertexMap.contains(buildingId)) {
                throw new IllegalArgumentException(
                    "Duplicate Building ID: " + buildingId
                );
            }

            vertexMap.put(buildingId, i);
        }


        for (Road road : loadedRoads) {

            if (road == null) {
                throw new IllegalArgumentException(
                    "Road cannot be null."
                );
            }

            int from = getVertex(road.fromBuildingId());

            int to = getVertex(road.toBuildingId());

            int distance = road.distance();

            if (distance <= 0) {
                throw new IllegalArgumentException(
                    "Road distance must be positive."
                );
            }

            Edge edge = new Edge(
                from,
                to,
                distance
            );

            graph.addEdge(edge);
        }
    }


    public int getVertex(String buildingId) {

        if (buildingId == null) {
            throw new IllegalArgumentException(
                "Building ID cannot be null."
            );
        }

        Integer vertex = vertexMap.get(buildingId);

        if (vertex == null) {
            throw new IllegalArgumentException(
                "Unknown Building ID: " + buildingId
            );
        }

        return vertex;
    }


    public Building getBuildingByVertex(int vertex) {

        if (vertex < 0 || vertex >= buildings.length) {
            throw new IllegalArgumentException(
                "Invalid vertex: " + vertex
            );
        }

        return buildings[vertex];
    }


    public Building getBuilding(String buildingId) {

        return getBuildingByVertex(
            getVertex(buildingId)
        );
    }


    public int[] shortestPath(
            String startBuildingId,
            String destinationBuildingId) {

        int source = getVertex(startBuildingId);

        int destination = getVertex(destinationBuildingId);

        Dijkstra dijkstra = new Dijkstra(
            graph,
            source
        );

        return dijkstra.pathTo(destination);
    }


    public double pathDistance(
            String startBuildingId,
            String destinationBuildingId) {

        int source = getVertex(startBuildingId);

        int destination = getVertex(destinationBuildingId);

        Dijkstra dijkstra = new Dijkstra(
            graph,
            source
        );

        return dijkstra.distTo(destination);
    }


    public int[] bfsPath(
            String startBuildingId,
            String destinationBuildingId) {

        int source = getVertex(startBuildingId);

        int destination = getVertex(destinationBuildingId);

        BFS bfs = new BFS(graph, source);

        return bfs.pathTo(destination);
    }


    public int[] dfsPath(
            String startBuildingId,
            String destinationBuildingId) {

        int source = getVertex(startBuildingId);

        int destination = getVertex(destinationBuildingId);

        DFS dfs = new DFS(graph, source);

        return dfs.pathTo(destination);
    }

    public int[] connectedComponents() {

        ConnectedComponents components =
            new ConnectedComponents();

        return components.components(graph);
    }


    public int connectedComponentsCount() {

        ConnectedComponents components =
            new ConnectedComponents();

        components.components(graph);

        return components.count();
    }

    public Edge[] minimumSpanningTree() {

        int V = graph.vertexCount();

        if (V <= 1) {
            return new Edge[0];
        }

        Kruskal kruskal = new Kruskal(graph);

        Edge[] result = new Edge[V - 1];

        int index = 0;

        for (Edge edge : kruskal.edges()) {

            result[index++] = edge;
        }

        return result;
    }


    public double minimumSpanningTreeWeight() {

        if (graph.vertexCount() <= 1) {
            return 0.0;
        }

        Kruskal kruskal = new Kruskal(graph);

        return kruskal.weight();
    }


    public int buildingCount() {

        return graph.vertexCount();
    }


    public int roadCount() {

        return graph.edgesCount();
    }

}
