package me.jamieburns;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;

@ApplicationScoped 
@Named(FrequencyDistributionService6.VERSION)
public final class FrequencyDistributionService6 implements FrequencyDistributionService {

    public static final String VERSION = "FDS6";

    @Override
    public String version() {
        return VERSION;
    }

    @Override
    public List<Frequency> toFrequencyDistributionSortedByN(List<Integer> data) {
        return toSortedFrequencyDistribution(data, byN);
    }

    @Override
    public List<Frequency> toFrequencyDistributionSortedByF(List<Integer> data) {
        return toSortedFrequencyDistribution(data, byF);
    }

    private Comparator<Frequency> byN = (l, r) -> Integer.compare(l.n(), r.n());

    private Comparator<Frequency> byF = (l, r) -> {

            if (l.f() != r.f()) {
                return Integer.compare(r.f(), l.f());
            }
            return Integer.compare(l.n(), r.n());
        };

    private List<Frequency> toSortedFrequencyDistribution(List<Integer> data, Comparator<Frequency> by) {
        
        var fd = toFrequencyDistribution(data);

        var fl = toFrequencyList(fd);
    
        return toSortedFrequencyList(fl, by);
    }

    private Map<Integer, Integer> toFrequencyDistribution(List<Integer> data) {

        return data.stream()
            .collect(
                Collectors.groupingBy(
                    Function.identity(),
                    HashMap::new,
                    Collectors.summingInt(n -> 1)
                )
            );
    }

    private List<Frequency> toFrequencyList(Map<Integer, Integer> fd) {
        return fd.entrySet().stream()
            .map(e -> new Frequency(e.getKey(), e.getValue()))
            .toList();
    }

    // Stream Timsort - default provided by Stream
    private List<Frequency> toSortedFrequencyList(List<Frequency> list, Comparator<Frequency> by) {
        return list.stream()
            .sorted(by)
            .toList();
    }

    // Counting sort - could create many unused buckets if frequencies are clustered
    // around just a few n and we have many items in data
    public List<Frequency> toFrequencyDistributionSortedByF2(List<Integer> data) {
        var fd = toFrequencyDistribution(data);
        
        // Find max frequency to bound the counting sort
        int maxFreq = fd.values().stream().mapToInt(Integer::intValue).max().orElse(0);
        
        // Bucket by frequency
        List<List<Frequency>> buckets = new ArrayList<>();
        for (int i = 0; i <= maxFreq; i++) {
            buckets.add(new ArrayList<>());
        }
        
        // O(m) - distribute items into frequency buckets
        fd.entrySet().forEach(e -> {
            buckets.get(e.getValue()).add(new Frequency(e.getKey(), e.getValue()));
        });
        
        // O(m) - collect results in reverse order (descending frequency)
        // then sort within buckets by number
        List<Frequency> result = new ArrayList<>();
        for (int i = maxFreq; i >= 1; i--) {
            buckets.get(i).stream()
                .sorted(Comparator.comparingInt(Frequency::n))
                .forEach(result::add);
        }
        
        return result;
    }    

    // stream grouping - only creates buckets for frequencies we have. Slightly better
    // than Stream's Timsort.
    public List<Frequency> toFrequencyDistributionSortedByF3(List<Integer> data) {
        var fd = toFrequencyDistribution(data);

        return fd.entrySet().stream()
            .map(e -> new Frequency(e.getKey(), e.getValue()))
            .collect(Collectors.groupingBy(Frequency::f))  // Group by frequency
            .entrySet().stream()
            .sorted((l, r) -> Integer.compare(r.getKey(), l.getKey()))  // Sort frequencies descending
            .flatMap(e -> e.getValue().stream()
                .sorted(Comparator.comparingInt(Frequency::n)))  // Sort by n within each frequency
            .toList();
    }
}
