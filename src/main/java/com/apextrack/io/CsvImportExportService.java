package com.apextrack.io;

import com.apextrack.exception.ChampionshipException;
import com.apextrack.model.Driver;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

public class CsvImportExportService {

    private static final String DRIVER_HEADER = "driver_id,driver_name,nationality,car_number,team_id,points,wins";

    public List<Driver> importDrivers(Path inputPath) throws ChampionshipException {
        if (inputPath == null || !Files.exists(inputPath)) {
            throw new ChampionshipException("CSV file does not exist: " + inputPath);
        }
        try (Stream<String> lines = Files.lines(inputPath, StandardCharsets.UTF_8)) {
            return lines
                    .map(String::trim)
                    .filter(line -> !line.isEmpty())
                    .filter(line -> !line.equalsIgnoreCase(DRIVER_HEADER))
                    .map(this::parseDriverLine)
                    .toList();
        } catch (IOException e) {
            throw new ChampionshipException("Failed to read drivers CSV: " + inputPath, e);
        } catch (IllegalArgumentException e) {
            throw new ChampionshipException("Invalid row format in drivers CSV: " + e.getMessage(), e);
        }
    }

    private Driver parseDriverLine(String line) {
        String[] parts = line.split(",", -1);
        if (parts.length != 7) {
            throw new IllegalArgumentException("Expected 7 columns, got " + parts.length + " in row: " + line);
        }
        try {
            int id = Integer.parseInt(parts[0].trim());
            String name = parts[1].trim();
            String nationality = parts[2].trim();
            int carNumber = Integer.parseInt(parts[3].trim());
            int teamId = Integer.parseInt(parts[4].trim());
            double points = Double.parseDouble(parts[5].trim());
            int wins = Integer.parseInt(parts[6].trim());
            return new Driver(id, name, nationality, carNumber, teamId, points, wins);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid numeric value in row: " + line, ex);
        }
    }
}