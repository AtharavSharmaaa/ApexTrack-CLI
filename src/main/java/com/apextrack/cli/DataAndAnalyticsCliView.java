package com.apextrack.cli;

import com.apextrack.analytics.ChampionshipAnalyticsService;
import com.apextrack.analytics.ReportFormatter;
import com.apextrack.exception.ChampionshipException;
import com.apextrack.io.CsvImportExportService;
import com.apextrack.model.ConstructorTeam;
import com.apextrack.model.Driver;
import com.apextrack.service.ChampionshipService;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

public class DataAndAnalyticsCliView {

    private final ChampionshipService championshipService;
    private final ChampionshipAnalyticsService analyticsService;
    private final ReportFormatter reportFormatter;
    private final CsvImportExportService csvService;

    public DataAndAnalyticsCliView(ChampionshipService championshipService) {
        this.championshipService = championshipService;
        this.analyticsService = new ChampionshipAnalyticsService();
        this.reportFormatter = new ReportFormatter();
        this.csvService = new CsvImportExportService();
    }

    public void showMenu(Scanner scanner) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- DATA & ANALYTICS MENU ---");
            System.out.println("1. View Driver Standings");
            System.out.println("2. View Constructor Standings");
            System.out.println("3. View Analytics Summary");
            System.out.println("4. Export Driver Standings to CSV");
            System.out.println("5. Import Drivers from CSV");
            System.out.println("0. Back");
            System.out.print("Select option: ");
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> {
                        List<Driver> drivers = championshipService.fetchDriverStandings();
                        System.out.println(reportFormatter.formatDriverStandings(drivers));
                    }
                    case "2" -> {
                        List<ConstructorTeam> teams = championshipService.fetchConstructorStandings();
                        System.out.println(reportFormatter.formatConstructorStandings(teams));
                    }
                    case "3" -> {
                        List<Driver> drivers = championshipService.fetchDriverStandings();
                        List<ConstructorTeam> teams = championshipService.fetchConstructorStandings();

                        Optional<Driver> leader = analyticsService.getChampionshipLeader(drivers);
                        List<Driver> topThree = analyticsService.getTopDrivers(drivers, 3);
                        double avgDriverPts = analyticsService.calculateAverageDriverPoints(drivers);
                        double totalDriverPts = analyticsService.getTotalDriverPoints(drivers);
                        double totalTeamPts = analyticsService.getTotalConstructorPoints(teams);
                        Map<String, Double> byNation = analyticsService.getPointsByNationality(drivers);

                        System.out.println(reportFormatter.formatAnalyticsSummary(
                                leader, topThree, avgDriverPts, totalDriverPts, totalTeamPts, byNation
                        ));
                    }
                    case "4" -> {
                        System.out.print("Enter output CSV path (e.g. exports/drivers.csv): ");
                        String pathStr = scanner.nextLine().trim();
                        List<Driver> drivers = championshipService.fetchDriverStandings();
                        Path out = Path.of(pathStr);
                        csvService.exportDriverStandings(drivers, out);
                        System.out.println("Exported " + drivers.size() + " drivers to " + out.toAbsolutePath());
                    }
                    case "5" -> {
                        System.out.print("Enter input CSV path (e.g. exports/drivers.csv): ");
                        String pathStr = scanner.nextLine().trim();
                        List<Driver> imported = csvService.importDrivers(Path.of(pathStr));
                        int count = 0;
                        for (Driver d : imported) {
                            championshipService.registerDriver(d);
                            count++;
                        }
                        System.out.println("Imported " + count + " drivers into database.");
                    }
                    case "0" -> back = true;
                    default -> System.out.println("Invalid option. Try again.");
                }
            } catch (ChampionshipException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}