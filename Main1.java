import java.io.*;
import java.util.*;

public class Main1 {
    static class P {
        int x, y;
        P(int x, int y) { this.x = x; this.y = y; }
        public boolean equals(Object o) {
            if (!(o instanceof P)) return false;
            P p = (P) o;
            return x == p.x && y == p.y;
        }
        public int hashCode() { return Objects.hash(x, y); }
    }
    static class Arm {
        int dx, dy; double len; boolean diag;
        Arm(int dx, int dy, double len, boolean diag) {
            this.dx = dx; this.dy = dy; this.len = len; this.diag = diag;
        }
    }
    static class Star {
        P c; List<Arm> a = new ArrayList<>();
        Star(P c) { this.c = c; }
    }
    static boolean on(int x1, int y1, int x2, int y2, int x, int y) {
        long cross = (long) (x2 - x1) * (y - y1) - (long) (y2 - y1) * (x - x1);
        if (cross != 0) return false;
        return Math.min(x1, x2) <= x && x <= Math.max(x1, x2)
            && Math.min(y1, y2) <= y && y <= Math.max(y1, y2);
    }
    static double d(P a, P b) { return Math.hypot(a.x - b.x, a.y - b.y); }
    static int[] dir(P a, P b) {
        int dx = b.x - a.x, dy = b.y - a.y;
        if (dx == 0 && dy == 0) return null;
        int sx = Integer.signum(dx), sy = Integer.signum(dy);
        if (dx == 0 || dy == 0) return new int[]{sx, sy};
        if (Math.abs(dx) == Math.abs(dy)) return new int[]{sx, sy};
        return null;
    }
    public static void main(String[] args) throws Exception {
        Fast f = new Fast(System.in);
        int n = f.n();
        int[][] seg = new int[n][4];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < 4; j++)
                seg[i][j] = f.n();
        P s = new P(f.n(), f.n());
        P t = new P(f.n(), f.n());
        List<P> pts = new ArrayList<>();
        for (int i = 0; i < n; i++)
            for (int j = i; j < n; j++) {
                P p = inter(seg[i], seg[j]);
                if (p != null) pts.add(p);
            }
        Map<P, List<Integer>> mp = new HashMap<>();
        for (int i = 0; i < n; i++)
            for (P p : pts)
                if (on(seg[i][0], seg[i][1], seg[i][2], seg[i][3], p.x, p.y))
                    mp.computeIfAbsent(p, k -> new ArrayList<>()).add(i);
        List<Star> stars = new ArrayList<>();
        for (var e : mp.entrySet())
            if (e.getValue().size() >= 2)
                stars.add(new Star(e.getKey()));
        for (Star st : stars) {
            for (int[] s1 : seg) {
                if (!on(s1[0], s1[1], s1[2], s1[3], st.c.x, st.c.y)) continue;
                addArm(st, s1[0], s1[1]);
                addArm(st, s1[2], s1[3]);
            }
        }
        int m = stars.size();
        List<List<Integer>> g = new ArrayList<>();
        for (int i = 0; i < m; i++) g.add(new ArrayList<>());
        for (int i = 0; i < m; i++)
            for (int j = i + 1; j < m; j++) {
                if (connect(stars.get(i), stars.get(j))) {
                    g.get(i).add(j);
                    g.get(j).add(i);
                }
            }
        List<Integer> src = new ArrayList<>(), dst = new ArrayList<>();
        for (int i = 0; i < m; i++) {
            if (reach(stars.get(i), s)) src.add(i);
            if (reach(stars.get(i), t)) dst.add(i);
        }
        int[] dist = new int[m];
        Arrays.fill(dist, 1 << 29);
        Queue<Integer> q = new ArrayDeque<>();
        for (int i : src) {
            dist[i] = 1;
            q.add(i);
        }
        while (!q.isEmpty()) {
            int u = q.poll();
            for (int v : g.get(u)) {
                if (dist[v] > dist[u] + 1) {
                    dist[v] = dist[u] + 1;
                    q.add(v);
                }
            }
        }
        int ans = 1 << 29;
        for (int i : dst) ans = Math.min(ans, dist[i]);
        if (ans < 1 << 29) {
            System.out.println(ans);
            return;
        }
        int best = Integer.MAX_VALUE;
        for (int i = 0; i < m; i++) if (dist[i] < 1 << 29) {
            Star st = stars.get(i);
            for (Arm a : st.a)
                for (int k = 0; k <= a.len + 1; k++) {
                    int px = st.c.x + a.dx * k, py = st.c.y + a.dy * k;
                    best = Math.min(best, Math.max(Math.abs(px - t.x), Math.abs(py - t.y)));
                }
        }
        System.out.println(best == Integer.MAX_VALUE ? 0 : best);
    }
    static void addArm(Star st, int x, int y) {
        if (x == st.c.x && y == st.c.y) return;
        int dx = Integer.signum(x - st.c.x), dy = Integer.signum(y - st.c.y);
        boolean diag = Math.abs(dx) == Math.abs(dy) && dx != 0;
        st.a.add(new Arm(dx, dy, Math.hypot(x - st.c.x, y - st.c.y), diag));
    }
    static boolean reach(Star st, P p) {
        int dx = p.x - st.c.x, dy = p.y - st.c.y;
        if (dx == 0 && dy == 0) return true;
        boolean diag = Math.abs(dx) == Math.abs(dy) && dx != 0;
        double dis = Math.hypot(dx, dy);
        for (Arm a : st.a)
            if (a.diag == diag && a.len + 1e-9 >= dis)
                return true;
        return false;
    }
    static boolean connect(Star a, Star b) {
        P A = a.c, B = b.c;
        int[] dr = dir(A, B);
        if (dr == null) return false;
        boolean diag = Math.abs(dr[0]) == Math.abs(dr[1]) && dr[0] != 0;
        double dis = d(A, B);
        for (Arm x : a.a)
            if (x.diag == diag && x.len + 1e-9 >= dis)
                return true;
        for (Arm y : b.a)
            if (y.diag == diag && y.len + 1e-9 >= dis)
                return true;
        return false;
    }
    static P inter(int[] a, int[] b) {
        long A1 = a[3] - a[1], B1 = a[0] - a[2], C1 = A1 * a[0] + B1 * a[1];
        long A2 = b[3] - b[1], B2 = b[0] - b[2], C2 = A2 * b[0] + B2 * b[1];
        long det = A1 * B2 - A2 * B1;
        if (det == 0) return null;
        double ix = (double) (B2 * C1 - B1 * C2) / det, iy = (double) (A1 * C2 - A2 * C1) / det;
        long rx = Math.round(ix), ry = Math.round(iy);
        if (Math.abs(ix - rx) > 1e-6 || Math.abs(iy - ry) > 1e-6) return null;
        if (on(a[0], a[1], a[2], a[3], (int) rx, (int) ry)
         && on(b[0], b[1], b[2], b[3], (int) rx, (int) ry))
            return new P((int) rx, (int) ry);
        return null;
    }
    static class Fast {
        InputStream in; byte[] b = new byte[1 << 16]; int p, l;
        Fast(InputStream in) { this.in = in; }
        int r() throws IOException {
            if (p >= l) { l = in.read(b); p = 0; if (l <= 0) return -1; }
            return b[p++];
        }
        int n() throws IOException {
            int c; while ((c = r()) <= 32 && c != -1);
            int s = 1; if (c == '-') { s = -1; c = r(); }
            int v = 0; while (c > 32 && c != -1) { v = v * 10 + (c - '0'); c = r(); }
            return v * s;
        }
    }
}
