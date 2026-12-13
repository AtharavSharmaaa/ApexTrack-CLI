package com.apextrack.service;

import com.apextrack.config.DatabaseConfig;
import com.apextrack.dao.DriverDao;
import com.apextrack.dao.RaceResultDao;
import com.apextrack.dao.TeamDao;
import com.apextrack.exception.ChampionshipException;
import com.apextrack.model.ConstructorTeam;
import com.apextrack.model.Driver;
import com.apextrack.model.ScoringRule;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class ChampionshipService {
    private final TeamDao teamDao;
    private final DriverDao driverDao;
    private final RaceResultDao raceResultDao;

    public ChampionshipService() {
        this(new TeamDao(), new DriverDao(), new RaceResultDao());
    }

    public ChampionshipService(TeamDao teamDao, DriverDao driverDao, RaceResultDao raceResultDao) {
        this.teamDao = teamDao;
        this.driverDao = driverDao;
        this.raceResultDao = raceResultDao;
    }

    public void registerTeam(ConstructorTeam team) throws ChampionshipException {
        if (team == null || team.getTeamName() == null || team.getTeamName().isBlank()) {
            throw new ChampionshipException("Team name cannot be blank.");
        }
        if (team.getEngineSupplier() == null || team.getEngineSupplier().isBlank()) {
            throw new ChampionshipException("Engine supplier cannot be blank.");
        }
        try {
            teamDao.addTeam(team);
        } catch (SQLException e) {
            throw new ChampionshipException("Failed to register team: " + team.getTeamName(), e);
        }
    }

    public void registerDriver(Driver driver) throws ChampionshipException {
        if (driver == null || driver.getName() == null || driver.getName().isBlank()) {
            throw new ChampionshipException("Driver name cannot be blank.");
        }
        if (driver.getNationality() == null || driver.getNationality().isBlank()) {
            throw new ChampionshipException("Nationality cannot be blank.");
        }
        if (driver.getCarNumber() <= 0) {
            throw new ChampionshipException("Car number must be positive.");
        }
        try {
            driverDao.addDriver(driver);
        } catch (SQLException e) {
            throw new ChampionshipException("Failed to register driver: " + driver.getName(), e);
        }
    }

    public void recordRaceFinish(String raceName, int driverId, int teamId, int position, boolean fastestLap) throws ChampionshipException {
        if (raceName == null || raceName.isBlank()) {
            throw new ChampionshipException("Race name cannot be blank.");
        }
        if (position < 1 || position > 25) {
            throw new ChampionshipException("Finish position must be between 1 and 25.");
        }

        double pointsEarned = ScoringRule.getPointsForPosition(position, fastestLap);
        boolean isWin = (position == 1);

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                raceResultDao.recordRaceResult(conn, raceName.trim(), driverId, position, pointsEarned);
                boolean driverUpdated = driverDao.updateDriverStats(conn, driverId, pointsEarned, isWin);
                if (!driverUpdated) {
                    throw new ChampionshipException("Driver ID " + driverId + " not found.");
                }
                boolean teamUpdated = teamDao.addTeamPoints(conn, teamId, pointsEarned);
                if (!teamUpdated) {
                    throw new ChampionshipException("Team ID " + teamId + " not found.");
                }
                conn.commit();
            } catch (ChampionshipException | SQLException ex) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    ex.addSuppressed(rollbackEx);
                }
                if (ex instanceof ChampionshipException ce) {
                    throw ce;
                }
                throw new ChampionshipException("Failed to record race result for driver ID " + driverId, ex);
            } finally {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
            }
        } catch (SQLException e) {
            throw new ChampionshipException("Database connection error while recording race result.", e);
        }
    }

    public List<Driver> fetchDriverStandings() throws ChampionshipException {
        try {
            return driverDao.getAllDrivers();
        } catch (SQLException e) {
            throw new ChampionshipException("Failed to fetch driver standings", e);
        }
    }

    public List<ConstructorTeam> fetchConstructorStandings() throws ChampionshipException {
        try {
            return teamDao.getAllTeams();
        } catch (SQLException e) {
            throw new ChampionshipException("Failed to fetch constructor standings", e);
        }
    }
}