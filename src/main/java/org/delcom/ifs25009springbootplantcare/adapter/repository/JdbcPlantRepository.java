package org.delcom.ifs25009springbootplantcare.adapter.repository;

import org.delcom.ifs25009springbootplantcare.domain.entity.*;
import org.delcom.ifs25009springbootplantcare.domain.exception.*;
import org.delcom.ifs25009springbootplantcare.domain.port.*;
import org.delcom.ifs25009springbootplantcare.domain.repository.*;
import java.util.*;
import java.sql.*;
import java.time.*;
import org.springframework.jdbc.core.*;
import org.springframework.jdbc.support.GeneratedKeyHolder;
public class JdbcPlantRepository extends JdbcRepository<Plant> implements IPlantRepository {
    public JdbcPlantRepository(JdbcTemplate jdbc) {
        super(jdbc, "plants", "user_id", "name", "species", "placement", "watering_interval_days",
                "last_watered_date", "next_watering_date", "health_status", "image_path", "updated_at");
    }
    protected Integer id(Plant p) { return p.id(); }
    protected Object[] values(Plant p) {
        return new Object[] {p.userId(), p.name(), p.species(), p.placement().name(), p.wateringIntervalDays(),
                p.lastWateredDate(), p.nextWateringDate(), p.healthStatus().name(), p.imagePath(), p.updatedAt()};
    }
    protected Plant map(ResultSet r) throws SQLException {
        return new Plant(r.getInt("id"), r.getInt("user_id"), r.getString("name"), r.getString("species"),
                Plant.Placement.valueOf(r.getString("placement")), r.getInt("watering_interval_days"),
                r.getObject("last_watered_date", LocalDate.class), r.getObject("next_watering_date", LocalDate.class),
                Plant.HealthStatus.valueOf(r.getString("health_status")), r.getString("image_path"),
                r.getObject("updated_at", LocalDateTime.class));
    }
    public List<Plant> findByUserId(Integer userId) { return query("WHERE user_id=? ORDER BY updated_at DESC", userId); }
}
