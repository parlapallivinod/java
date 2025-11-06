package in.rgukt.r081247.java.version.java24;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Gatherers;
import java.util.stream.IntStream;

public class StreamGatherersDemo {
    public static void main(String[] args) {
        // Gatherers.fold -> collapse elements into a single result.
        // Gatherers.scan(seed, op) -> running total/accumulation (like reduce, but you see every step).
        // Gatherers.windowFixed(size) -> split the stream into fixed-size batches.
        // Gatherers.windowSliding(size) -> create overlapping sliding windows
        // Gatherers.mapConcurrent(size) -> run mapping functions concurrently (great for IO/network tasks)


        /*
        // Gatherers.fold -> collapse elements into a single result.
        List<Integer> numbers = List.of(10, 25, 40, 15);
        Integer total = numbers.stream()
                .reduce(0, Integer::sum);
        System.out.println("sum using stream: " + total);
        Integer totalSum = numbers.stream()
                .gather(Gatherers.fold(() -> 0, Integer::sum))
                .findFirst()
                .orElse(0);
        System.out.println("sum using gatherers: " + totalSum);

        Gatherer<Integer, ?, Integer> sum = Gatherers.fold(() -> 0, Integer::sum);
        totalSum = numbers.stream()
                .gather(sum)
                .findFirst()
                .orElse(0);
        System.out.println("sum using gatherers: " + totalSum);
         */

        /*
        // Gatherers.scan(seed, op) -> running total/accumulation (like reduce, but you see every step).
        List<Integer> transactions = List.of(1000, -200, -500, 200, -300);

        AtomicInteger runningTotal = new AtomicInteger(0);
        List<Integer> balanceHist = transactions.stream()
                .map(runningTotal::addAndGet)
                .toList();
        System.out.println("using stream: " + balanceHist);

        List<Integer> balanceHistory = transactions.stream()
                .gather(Gatherers.scan(() -> 0, Integer::sum))
                .toList();
        System.out.println("using gatherers " + balanceHistory);
         */

        /*
        // Gatherers.windowFixed(size) -> split the stream into fixed-size batches.
        List<Integer> orders = List.of(101, 102, 103, 104, 105, 106, 107);
        // [101, 102, 103], [104, 105, 106], [107]
        int batchSize = 3;
        int batches = orders.size() % batchSize == 0 ? orders.size()/batchSize: (orders.size()/batchSize) + 1;
        List<List<Integer>> list = IntStream.range(0, batches)
                        .mapToObj(i -> orders.subList(i * batchSize, Math.min((i + 1) * batchSize, orders.size())))
                                .toList();
        System.out.println(list);
        List<List<Integer>> orderIdsInBatch = orders.stream()
                .gather(Gatherers.windowFixed(3))
                .toList();
        System.out.println(orderIdsInBatch);
         */

        /*
        // Gatherers.windowSliding(size) -> create overlapping sliding windows
        List<Integer> orderIds = List.of(101, 102, 103, 104, 105, 106);
        int windowSize = 3;
        int batches= orderIds.size() - windowSize;
        List<List<Integer>> lists = IntStream.rangeClosed(0, batches)
                .mapToObj(i -> orderIds.subList(i, i+windowSize))
                .toList();
        System.out.println(lists);

        List<List<Integer>> lists2 = orderIds.stream()
                .gather(Gatherers.windowSliding(3))
                .toList();
        System.out.println(lists2);
         */


        // Gatherers.mapConcurrent(size) -> run mapping functions concurrently (great for IO/network tasks)
        List<Integer> userIds = IntStream.rangeClosed(1, 10)
                .boxed()
                .toList();
        List<CompletableFuture<String>> futures = userIds.stream()
                .map(id -> CompletableFuture.supplyAsync(
                        () -> fetchUserProfile(id)
                ))
                .toList();
        List<String> results = futures.stream()
                .map(CompletableFuture::join)
                .toList();
        results.forEach(System.out::println);

        userIds.stream()
                .gather(Gatherers.mapConcurrent(3, StreamGatherersDemo::fetchUserProfile ))
                .forEach(System.out::println);


    }

    private static String fetchUserProfile(Integer id) {
        try {
            TimeUnit.SECONDS.sleep(1);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        String threadName = Thread.currentThread().getName();
        return "Processed UserProfile -" + id + " by " + threadName + "(" + Thread.currentThread() + ")";
    }
}
