package com.apextrack.analytics;

import com.apextrack.model.ConstructorTeam;
import com.apextrack.model.Driver;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class ChampionshipAnalyticsService {

    public List<Driver> getTopDrivers(List<Driver> drivers, int limit) {
        if (drivers == null || drivers.isEmpty() || limit <= 0) {
            return Collections.emptyList();
        }
        return drivers.stream()
                .sorted(Comparator.comparingDouble(Driver::getPoints).reversed()
                        .thenComparingInt(Driver::getWins).reversed())
                .limit(limit)
                .toList();
    }

    public Optional<Driver> getChampionshipLeader(List<Driver> drivers) {
        if (drivers == null || drivers.isEmpty()) {
            return Optional.empty();
        }
        return drivers.stream()
                .max(Comparator.comparingDouble(Driver::getPoints)
                        .thenComparingInt(Driver::getWins));
    }

    public double calculateAverageDriverPoints(List<Driver> drivers) {
        if (drivers == null || drivers.isEmpty()) {
            return 0.0;
        }
        return drivers.stream()
                .mapToDouble(Driver::getPoints)
                .average()
                .orElse(0.0);
    }

    public double getTotalDriverPoints(List<Driver> drivers) {
        if (drivers == null || drivers.isEmpty()) {
            return 0.0;
        }
        return drivers.stream()
                .mapToDouble(Driver::getPoints)
                .sum();
    }

    public Map<String, Double> getPointsByNationality(List<Driver> drivers) {
        if (drivers == null || drivers.isEmpty()) {
            return Collections.emptyMap();
        }
        return drivers.stream()
                .collect(Collectors.groupingBy(
                        Driver::getNationality,
                        Collectors.summingDouble(Driver::getPoints)
                ));
    }

    public double getTotalConstructorPoints(List<ConstructorTeam> teams) {
        if (teams == null || teams.isEmpty()) {
            return 0.0;
        }
        return teams.stream()
                .mapToDouble(ConstructorTeam::getPoints)
                .sum();
    }
}