//я вывела все числа, которые можно менять, в отдельные переменные, а не в ввод пользователем в консоли.
//То, что цифры нужно менять в коде, - это задумка такая, а не баг. Потому что цифр слишком много, каждый раз это всё прописывать перед началом работы симуляции неохота

public class taxiSystem {
    static final int TAXI_COUNT = 5; //количество машин, среди которых будут распределяться запросы
    static final long SIMULATION_TIME_MS = 30000; //время работы симуляции
    public static void main(String[] args) throws InterruptedException {
        var orderQueue = new java.util.concurrent.LinkedBlockingQueue<Request>();
        Dispatcher dispatcher = new Dispatcher(orderQueue);
        Taxi[] taxis = new Taxi[TAXI_COUNT]; // массив для хранения такси

        for (int i = 0; i < TAXI_COUNT; ++i) { //создаем такси и запускаем их потоки
            taxis[i] = new Taxi(i + 1, dispatcher);
            dispatcher.registerTaxi(taxis[i]);
            new Thread(taxis[i], "Taxi-" + (i + 1)).start();
        }

        new Thread(dispatcher, "Dispatcher").start(); //создаем и запускаем поток диспетчера
        ClientGenerator generator = new ClientGenerator(orderQueue); //создаем генератор клиентов
        new Thread(generator, "ClientGenerator").start(); //создаем и запускаем поток генератора
        Thread.sleep(SIMULATION_TIME_MS);

        generator.stop();
        dispatcher.stop();
        for (Taxi taxi : taxis) {
            taxi.stop(); // остановка потока каждого такси
        }

        System.out.println("Симуляция завершена, новые запросы больше не создаются, уже существующие запросы выполнятся");
    }
    
}
