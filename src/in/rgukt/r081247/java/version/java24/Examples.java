package in.rgukt.r081247.java.version.java24;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Supplier;
import java.util.stream.Gatherer;

public class Examples {
    public static void main(String[] args) {
        //mapExample();
        //limitExample();
       // fixedWindowExample();
        countExample();

    }

    public static void mapExample() {
        List<String> strs = List.of("One", "two", "THREE", "four", "five");

        Gatherer<String, Void, String> mapper = Gatherer.<String, String>of((_, element, downstream) -> {
            downstream.push(element.toUpperCase());
            return true;
        });

        strs.stream()
                .gather(mapper)
                .forEach(System.out::println);
    }

    public static void limitExample() {
        List<String> strs = List.of("One", "two", "THREE", "four", "five");
        strs.stream()
                .gather(limit(3))
                .forEach(System.out::println);
    }

    public static void fixedWindowExample() {
        List<Integer> ints = List.of(1, 2, 3, 4, 5);
        List<List<Integer>> result = ints.stream()
                .gather(fixedWindow(2))
                .toList();
        System.out.println(result);
    }

    public static void countExample() {
        List<Integer> ints = List.of(1, 2, 3, 1, 2, 3, 1, 2, 4, 5, 6);
        ints.stream()
                .gather(count())
                .sorted(Map.Entry.comparingByValue())
                .forEach(System.out::println);
    }

    public static <T> Gatherer<T, ?, T> limit(long limit) {
        class Counter {int count; }

        return Gatherer.ofSequential(
                Counter::new,
                (state, element, downstream) -> {
                    if(downstream.isRejecting())
                        return false;
                    if(state.count++ < limit)
                        downstream.push(element);
                    return state.count < limit;
                }
        );
    }

    public static <T> Gatherer<T, ?, List<T>> fixedWindow(int size) {
        class FixedWindow {
            List<T> window = new ArrayList<>(size);
        }

        return Gatherer.ofSequential(
                FixedWindow::new,
                (state, element, downstream) -> {
                    if(downstream.isRejecting())
                        return false;
                    state.window.add(element);
                    if(state.window.size() == size) {
                        downstream.push(List.copyOf(state.window));
                        state.window.clear();
                    }
                    return true;
                },
                (state, downstream) -> {
                    if(!downstream.isRejecting() && !state.window.isEmpty())
                        downstream.push(List.copyOf(state.window));
                }
        );
    }

    public static <T> Gatherer<T, ?, Map.Entry<T, Long>> count() {
        class Counter {
            long count;
        }

        Supplier<Map<T, Counter>> supplier = HashMap::new;

        Gatherer.Integrator<Map<T, Counter>, T, Map.Entry<T, Long>> integrator =
                (state, element, downstream) -> {
            if(downstream.isRejecting())
                return false;
            else
                state.computeIfAbsent(element, _ -> new Counter()).count++;
            return true;
        };

        BiConsumer<Map<T, Counter>, Gatherer.Downstream<? super Map.Entry<T, Long>>>
                finisher = (map, downstream) -> {
                if(!downstream.isRejecting()) {
                    map.entrySet().stream()
                            .map(e -> Map.entry(e.getKey(), e.getValue().count))
                            .takeWhile( _ -> !downstream.isRejecting())
                            .forEach(downstream::push);

                }
        };

        BinaryOperator<Map<T, Counter>> combiner = (map1, map2) -> {
            map2.forEach((key, counter) -> {
                        map1.merge(key, counter, (counter1, counter2) -> {
                            counter1.count += counter2.count;
                            return counter1;
                        });
            });
            return map1;

        };

        return Gatherer.<T, Map<T, Counter>, Map.Entry<T, Long>>of(supplier, integrator, combiner, finisher);
    }

}
