package com.apextrack.analytics;

import com.apextrack.model.ConstructorTeam;
import com.apextrack.model.Driver;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ReportFormatter {

    public String formatDriverStandings(List<Driver> drivers) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== DRIVER CHAMPIONSHIP STANDINGS ===\n");
        if (drivers == null || drivers.isEmpty()) {
            sb.append("No drivers registered yet.\n");
            return sb.toString();
        }
        int rank = 1;
        for (Driver d : drivers) {
            sb.append(String.format("%d. %s (#%d) [%s] - %.1f pts | %d wins%n",
                    rank++, d.getName(), d.getCarNumber(), d.getNationality(), d.getPoints(), d.getWins()));
        }
        return sb.toString();
    }

    public String formatConstructorStandings(List<ConstructorTeam> teams) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== CONSTRUCTOR STANDINGS ===\n");
        if (teams == null || teams.isEmpty()) {
            sb.append("No teams registered yet.\n");
            return sb.toString();
        }
        int rank = 1;
        for (ConstructorTeam t : teams) {
            sb.append(String.format("%d. %s (%s) - %.1f pts%n",
                    rank++, t.getTeamName(), t.getEngineSupplier(), t.getPoints()));
        }
        return sb.toString();
    }

    public String formatPointsByNationality(Map<String, Double> nationalityPoints) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== POINTS BY NATIONALITY ===\n");
        if (nationalityPoints == null || nationalityPoints.isEmpty()) {
            sb.append("No nationality point data available.\n");
            return sb.toString();
        }
        nationalityPoints.forEach((nation, pts) ->
                sb.append(String.format("- %s: %.1f pts%n", nation, pts)));
        return sb.toString();
    }

    public String formatAnalyticsSummary(
            Optional<Driver> leader,
            List<Driver> topDrivers,
            double avgDriverPoints,
            double totalDriverPoints,
            double totalConstructorPoints,
            Map<String, Double> pointsByNationality
    ) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== CHAMPIONSHIP ANALYTICS SUMMARY ===\n");
        sb.append(String.format("Average Driver Points: %.2f%n", avgDriverPoints));
        sb.append(String.format("Total Driver Points: %.1f%n", totalDriverPoints));
        sb.append(String.format("Total Constructor Points: %.1f%n", totalConstructorPoints));
        sb.append("Championship Leader: ")
                .append(leader.map(d -> String.format("%s (#%d) - %.1f pts (%d wins)",
                        d.getName(), d.getCarNumber(), d.getPoints(), d.getWins()))
                        .orElse("N/A"))
                .append("\n");

        sb.append("\n--- Top Drivers ---\n");
        if (topDrivers == null || topDrivers.isEmpty()) {
            sb.append("No driver data available.\n");
        } else {
            int pos = 1;
            for (Driver d : topDrivers) {
                sb.append(String.format("%d. %s - %.1f pts%n", pos++, d.getName(), d.getPoints()));
            }
        }

        sb.append("\n").append(formatPointsByNationality(pointsByNationality));
        return sb.toString();
    }
}