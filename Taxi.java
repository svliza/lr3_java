import java.util.concurrent.locks.ReentrantLock;

public class Taxi implements Runnable { //описание одного объекта такси
    static final long DRIVE_TO_CLIENT_MS = 3000; //время - симуляция поездки до клиента
    static final long SPEED_COEFFICIENT_MS = 500; //коэффициент для расчета времени поездки от точки старта до точки финиша
    static final long IDLE_SLEEP_MS = 50; //задержка между попытками найти заказ

    private final int id;
    private final Dispatcher dispatcher;
    private final ReentrantLock lock = new ReentrantLock();
    private volatile boolean running = true; //флаг работы такси
    private volatile boolean free = true; //флаг, свободна ли машина
    private Request currentRequest; //текущий обрабатываемый запрос
    private Point location = new Point(0, 0); //текущее местоположение такси. По дефолту имеет значение (0;0)

    Taxi(int id, Dispatcher dispatcher) {
        this.id = id;
        this.dispatcher = dispatcher;
    }

    boolean isFree() {
        return free;
    }

    Point getLocation() {
        return location;
    }

    void stop() {
        running = false;
    }

    boolean tryAssign(Request order) { //назначение заказа
        lock.lock();
        try {
            if (!free) { return false; }
            currentRequest = order;
            free = false;
            return true;
        }
        finally {
            lock.unlock();
        }
    }

    @Override
    public void run() { //точка входа в поток
        while (running || currentRequest != null) {
            if (currentRequest == null) {
                sleep(IDLE_SLEEP_MS);
                continue;
            }
            processRequest();
        }
        log("Поток завершён");
    }

    private void processRequest() { //процесс выполнения заказа
        log("Едет к клиенту");
        sleep(DRIVE_TO_CLIENT_MS);
        double distance = currentRequest.from.distance(currentRequest.to);
        log("Везёт пассажира, расстояние: " + distance);
        sleep((long) (distance * SPEED_COEFFICIENT_MS)); //время задержки (симуляция поездки) зависит от расстояния
        lock.lock();
        try {
            location = currentRequest.to;
            currentRequest = null;
            free = true;
        }
        finally {
            lock.unlock();
        }
        log("Заказ завершён!");
        dispatcher.onTripFinished(this); //уведомление диспетчеру, что машина свободна
    }

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        }
        catch (InterruptedException ignored) {}
    }

    private void log(String msg) { //для вывода сообщения в консоль
        System.out.println("Taxi-" + id + ": " + msg);
    }
}
