package example;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.State;

@State(Scope.Thread)
public class BitCountBenchmark {
    @Param({"42", "65535"})
    public int value;

    @Benchmark
    public int countSetBits() {
        return Integer.bitCount(value);
    }
}
