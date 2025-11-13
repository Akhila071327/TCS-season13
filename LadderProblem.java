import java.util.*;

public class LadderProblem {

    static int rows, cols, ladderLength;
    static char[][] grid = new char[20][20];
    static int[] moveX = {-1, 0, 1, 0};
    static int[] moveY = {0, 1, 0, -1};
    static int[][][] visited = new int[20][20][2];

    static class Node {
        int x, y, orientation, steps;
        Node(int x, int y, int orientation, int steps) {
            this.x = x;
            this.y = y;
            this.orientation = orientation;
            this.steps = steps;
        }
    }

    static boolean isInside(int x, int y) {
        return x >= 0 && x < rows && y >= 0 && y < cols;
    }

    static boolean canMove(int x, int y, int orientation) {
        for (int i = 0; i < ladderLength; i++) {
            int nx = x + (orientation == 1 ? 0 : i);
            int ny = y + (orientation == 1 ? i : 0);
            if (!isInside(nx, ny) || grid[nx][ny] == 'B') return false;
        }
        return true;
    }

    static boolean canRotate(int x, int y, int orientation) {
        for (int i = 0; i < ladderLength; i++) {
            for (int j = 0; j < ladderLength; j++) {
                int nx = x + (orientation == 1 ? j : i);
                int ny = y + (orientation == 1 ? i : j);
                if (!isInside(nx, ny) || grid[nx][ny] == 'B') return false;
            }
        }
        return true;
    }

    static int findMinSteps(int startX, int startY, int startOrientation, int endX, int endY, int endOrientation) {
        Queue<Node> queue = new LinkedList<>();
        for (int[][] layer : visited)
            for (int[] row : layer)
                Arrays.fill(row, -1);

        queue.add(new Node(startX, startY, startOrientation, 0));
        visited[startX][startY][startOrientation] = 0;

        while (!queue.isEmpty()) {
            Node current = queue.poll();
            int x = current.x, y = current.y, orientation = current.orientation, steps = current.steps;

            if (x == endX && y == endY && orientation == endOrientation)
                return steps;

            for (int i = 0; i < 4; i++) {
                int nx = x + moveX[i], ny = y + moveY[i];
                if (canMove(nx, ny, orientation) && visited[nx][ny][orientation] == -1) {
                    visited[nx][ny][orientation] = steps + 1;
                    queue.add(new Node(nx, ny, orientation, steps + 1));
                }
            }

            int newOrientation = 1 - orientation;
            if (canRotate(x, y, orientation) && visited[x][y][newOrientation] == -1) {
                visited[x][y][newOrientation] = steps + 1;
                queue.add(new Node(x, y, newOrientation, steps + 1));
            }
        }
        return -1;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        rows = sc.nextInt();
        cols = sc.nextInt();

        List<int[]> sourceCells = new ArrayList<>();
        List<int[]> destinationCells = new ArrayList<>();

        for (int i = 0; i < rows; i++) {
            String line = sc.next();
            for (int j = 0; j < cols; j++) {
                grid[i][j] = line.charAt(j);
                if (grid[i][j] == 'l') sourceCells.add(new int[]{i, j});
                if (grid[i][j] == 'L') destinationCells.add(new int[]{i, j});
            }
        }

        ladderLength = sourceCells.size();

        int startX = sourceCells.get(0)[0];
        int startY = sourceCells.get(0)[1];
        int startOrientation = 0;
        if (ladderLength > 1 && sourceCells.get(1)[0] == startX) {
            startOrientation = 1;
            startY = sourceCells.get(1)[1];
        }

        int endX = destinationCells.get(0)[0];
        int endY = destinationCells.get(0)[1];
        int endOrientation = 0;
        if (ladderLength > 1 && destinationCells.get(1)[0] == endX) {
            endOrientation = 1;
            endY = destinationCells.get(1)[1];
        }

        int result = findMinSteps(startX, startY, startOrientation, endX, endY, endOrientation);
        System.out.println(result < 0 ? "Impossible" : result);
    }
}
