import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

public class Dispatcher implements Runnable { //диспетчер, распределяющий заказы по машинам
    static final long QUEUE_POLL_TIMEOUT_MS = 200; //время для попытки найти запрос
    static final long QUEUE_OFFER_TIMEOUT_MS = 200; //время между попытками положить запрос в очередь для выполнения

    private final BlockingQueue<Request> queue; //очередь запросов
    private final List<Taxi> taxis = new ArrayList<>(); //список всех такси
    private volatile boolean running = true; //флаг работы диспетчера

    Dispatcher(BlockingQueue<Request> queue) {
        this.queue = queue;
    }

    void registerTaxi(Taxi taxi) { //добавить такси в систему
        taxis.add(taxi);
    }

    void stop() { //остановить работу диспетчера
        running = false;
    }

    void onTripFinished(Taxi taxi) { //уведомление о завершении поездки
        assignNextOrder(taxi);
    }

    @Override
    public void run() { //точка входа потока диспетчера
        while (running || !queue.isEmpty()) { //пока running или в очереди есть заказы
            try {
                Request order = queue.poll(QUEUE_POLL_TIMEOUT_MS, TimeUnit.MILLISECONDS);
                if (order == null) { continue; } //очередь пуста
                Taxi taxi = findTaxi(order);
                if (taxi != null && taxi.tryAssign(order)) {
                    continue;
                }
                queue.offer(order, QUEUE_OFFER_TIMEOUT_MS, TimeUnit.MILLISECONDS);
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.println("Диспетчер завершил работу");
    }

    private void assignNextOrder(Taxi taxi) { //попытка выдать новый заказ освободившемуся такси, не дожидаясь, когда running начнет искать запрос
        Request order = queue.poll();
        if (order != null) {
            taxi.tryAssign(order);
        }
    }

    private Taxi findTaxi(Request order) { //найти подходящую машину для заказа
        Taxi best = null;
        double bestDist = Double.MAX_VALUE; //выбираем лучшее такси по расстоянию от машины до точки старта
        for (Taxi taxi : taxis) {
            if (taxi.isFree()) {
                double d = taxi.getLocation().distance(order.from);
                if (d < bestDist) {
                    bestDist = d;
                    best = taxi;
                }
            }
        }
        return best;
    }
}
