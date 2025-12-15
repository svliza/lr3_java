public class Request { //клиентский запрос
    final Point from; //точка отправления
    final Point to; //точка назначения
    final long timestamp = System.currentTimeMillis(); //время создания запроса

    Request(Point from, Point to) {
        this.from = from;
        this.to = to;
    }
}