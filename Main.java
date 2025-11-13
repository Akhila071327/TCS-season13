import java.util.*;

public class Main {
    static class Point {
        double x, y;
        Point(double x, double y) { this.x = x; this.y = y; }
    }

    static double area(List<Point> p) {
        double a = 0;
        int n = p.size();
        for (int i = 0; i < n; i++) {
            Point p1 = p.get(i), p2 = p.get((i + 1) % n);
            a += p1.x * p2.y - p2.x * p1.y;
        }
        return 0.5 * a;
    }

    static double[] shift(Point p, Point q, double h) {
        double dx = q.x - p.x, dy = q.y - p.y;
        double nx = -dy, ny = dx;
        double len = Math.hypot(nx, ny);
        if (len == 0) return null;
        nx /= len; ny /= len;
        double sx1 = p.x + nx * h, sy1 = p.y + ny * h;
        double sx2 = q.x + nx * h, sy2 = q.y + ny * h;
        double A = sy2 - sy1, B = -(sx2 - sx1), C = -(A * sx1 + B * sy1);
        return new double[]{A, B, C};
    }

    static Point intersect(double[] L1, double[] L2) {
        double A1 = L1[0], B1 = L1[1], C1 = L1[2];
        double A2 = L2[0], B2 = L2[1], C2 = L2[2];
        double det = A1 * B2 - A2 * B1;
        if (Math.abs(det) < 1e-9) return null;
        double x = (B1 * C2 - B2 * C1) / det;
        double y = (C1 * A2 - C2 * A1) / det;
        return new Point(x, y);
    }

    static double solve(List<Point> pts) {
        if (area(pts) < 0) Collections.reverse(pts);
        int n = pts.size();
        double[] len = new double[n];
        for (int i = 0; i < n; i++) {
            Point p1 = pts.get(i), p2 = pts.get((i + 1) % n);
            len[i] = Math.hypot(p2.x - p1.x, p2.y - p1.y);
        }
        double maxH = Double.POSITIVE_INFINITY;
        for (double L : len) maxH = Math.min(maxH, (L - 0.1) / 2);
        if (maxH < 0) return 0;
        double best = 0;
        for (int step = 1; step <= Math.floor(maxH * 10 + 1e-9); step++) {
            double h = step * 0.1;
            boolean ok = true;
            for (double L : len) if (L - 2 * h < 0.1 - 1e-12) ok = false;
            if (!ok) continue;
            double[][] lines = new double[n][];
            for (int i = 0; i < n; i++) {
                lines[i] = shift(pts.get(i), pts.get((i + 1) % n), h);
                if (lines[i] == null) { ok = false; break; }
            }
            if (!ok) continue;
            List<Point> np = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                Point ip = intersect(lines[(i - 1 + n) % n], lines[i]);
                if (ip == null) { ok = false; break; }
                np.add(ip);
            }
            if (!ok) continue;
            double A = Math.abs(area(np));
            if (A < 1e-12) continue;
            double vol = A * h;
            if (vol > best + 1e-12) best = vol;
        }
        return best;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        List<Point> pts = new ArrayList<>();
        for (int i = 0; i < n; i++) pts.add(new Point(sc.nextDouble(), sc.nextDouble()));
        double res = solve(pts);
        System.out.printf("%.2f", res);
    }
}
