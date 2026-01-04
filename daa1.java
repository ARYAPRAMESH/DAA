package DAAAA;

import java.util.*;
import java.io.*;

public class Module1 {
    static class Edge {
        int to, weight;
        Edge(int to, int weight) {
            this.to = to;
            this.weight = weight;
        }
    }

    static class State {
        int room, time;
        boolean[] visited;
        boolean keyCollected;

        State(int room, int time, boolean[] visited, boolean keyCollected) {
            this.room = room;
            this.time = time;
            this.visited = Arrays.copyOf(visited, visited.length);
            this.keyCollected = keyCollected;
        }
    }

    static int n;
    static List<List<Edge>> graph = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        // Prompt user for input format
        System.out.println("Enter n (rooms), m (edges), q (number of scenarios):");
        String[] line = br.readLine().trim().split(" ");
        n = Integer.parseInt(line[0]);
        int m = Integer.parseInt(line[1]);
        int q = Integer.parseInt(line[2]);

        for (int i = 0; i <= n; i++) graph.add(new ArrayList<>());

        System.out.println("Enter " + m + " edges in format: u v weight");
        for (int i = 0; i < m; i++) {
            String[] edgeInput = br.readLine().trim().split(" ");
            int u = Integer.parseInt(edgeInput[0]);
            int v = Integer.parseInt(edgeInput[1]);
            int w = Integer.parseInt(edgeInput[2]);
            graph.get(u).add(new Edge(v, w));
            graph.get(v).add(new Edge(u, w));
        }

        System.out.println("Enter scenario in format: start keyRoom trapRoom");
        String[] scenario = br.readLine().trim().split(" ");
        int start = Integer.parseInt(scenario[0]);
        int keyRoom = Integer.parseInt(scenario[1]);
        int trapRoom = Integer.parseInt(scenario[2]);

        int result = solve(start, keyRoom, trapRoom);
        System.out.println(result == Integer.MAX_VALUE ? "impossible" : result);
    }

    static int solve(int start, int keyRoom, int trapRoom) {
        PriorityQueue<State> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a.time));
        boolean[] initialVisited = new boolean[n + 1];
        initialVisited[start] = true;
        pq.offer(new State(start, 0, initialVisited, start == keyRoom));

        Set<String> seen = new HashSet<>();

        while (!pq.isEmpty()) {
            State curr = pq.poll();
            String stateId = curr.room + Arrays.toString(curr.visited) + curr.keyCollected;
            if (seen.contains(stateId)) continue;
            seen.add(stateId);

            // Check if all rooms visited
            boolean allVisited = true;
            for (int i = 1; i <= n; i++) {
                if (!curr.visited[i]) {
                    allVisited = false;
                    break;
                }
            }
            if (allVisited && curr.keyCollected) return curr.time;

            for (Edge e : graph.get(curr.room)) {
                int nextRoom = e.to;
                // Cannot enter trap before collecting key
                if (nextRoom == trapRoom && !curr.keyCollected) continue;

                boolean[] newVisited = Arrays.copyOf(curr.visited, n + 1);
                newVisited[nextRoom] = true;
                boolean keyNowCollected = curr.keyCollected || nextRoom == keyRoom;
                pq.offer(new State(nextRoom, curr.time + e.weight, newVisited, keyNowCollected));
            }
        }

        return Integer.MAX_VALUE;
    }
}

TEST CASE - 1

Enter 6 edges in format: u v weight
1 2 1
1 3 1
1 4 1
1 5 1
1 6 1
1 7 1
Enter scenario in format: start keyRoom trapRoom
2 4 5
10

TEST CASE - 2

Enter n (rooms), m (edges), q (number of scenarios):
5 4 1
Enter 4 edges in format: u v weight
1 2 3
1 3 1
3 4 4
3 5 2
Enter scenario in format: start keyRoom trapRoom
5 2 1
impossible