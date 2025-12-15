import java.util.Random;
import java.util.concurrent.BlockingQueue;

public class ClientGenerator implements Runnable { //генератор клиентов с запросами
    static final int MAP_SIZE = 20; //размер карты (координаты точек генерируются в выбранном интервале)
    static final int MIN_REQUEST_INTERVAL_MS = 1000; //минимальное время, которое должно пройти между генерациями новых запросов
    static final int MAX_REQUEST_INTERVAL_MS = 4000; //максимальное добавление к минимальному времени

    private final BlockingQueue<Request> queue; //очередь запросов
    private volatile boolean running = true; //флаг работы генератора
    private final Random random = new Random();

    ClientGenerator(BlockingQueue<Request> queue) {
        this.queue = queue;
    }

    void stop() { //остановка генератора
        running = false;
    }

    @Override
    public void run() { //точка входа для потока генератора. Работает, пока не остановлен (running)
        while (running) {
            try {
                queue.put(new Request(randomPoint(), randomPoint()));
                Thread.sleep(MIN_REQUEST_INTERVAL_MS + random.nextInt(MAX_REQUEST_INTERVAL_MS));
            }
            catch (InterruptedException e) {
                break;
            }
        }
    }

    private Point randomPoint() { //генерация точки с рандомными координатами
        return new Point(random.nextInt(MAP_SIZE), random.nextInt(MAP_SIZE));
    }
}
