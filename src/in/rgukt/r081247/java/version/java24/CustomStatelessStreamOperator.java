package in.rgukt.r081247.java.version.java24;

import java.util.stream.Gatherer;
import java.util.stream.Stream;

public class CustomStatelessStreamOperator {
    public static void main(String[] args) {
        Stream.of(1, 2, 3, 4, 5)
                .gather(Gatherer.of(new SquareIntegrator()))
                .forEach(System.out::println);

        Stream.of(1, 2, 3, 4, 5)
                .gather(square())
                .forEach(System.out::println);
    }

    private static class SquareIntegrator implements Gatherer.Integrator<Void, Integer, Integer> {

        @Override
        public boolean integrate(Void state, Integer element, Gatherer.Downstream<? super Integer> downstream) {
            downstream.push(element * element);
            return true;
        }
    }

    private static Gatherer<Integer, Void, Integer> square() {
        return Gatherer.of((Void state, Integer element, Gatherer.Downstream<? super Integer> downstream) -> {
            downstream.push(element * element);
            return true;
        });
    }
}
