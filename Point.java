public class Point { //точка с координатами места
    final int x;
    final int y;

    Point(int x, int y) {
        this.x = x;
        this.y = y;
    }

    double distance(Point other) { //поиск расстояния между двумя точками
        return Math.hypot(x - other.x, y - other.y);
    }
}