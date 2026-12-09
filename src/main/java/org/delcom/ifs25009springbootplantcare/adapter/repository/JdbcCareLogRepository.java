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
public class JdbcCareLogRepository extends JdbcRepository<CareLog> implements ICareLogRepository {
    public JdbcCareLogRepository(JdbcTemplate jdbc) {
        super(jdbc, "care_logs", "plant_id", "user_id", "activity_type", "note", "proof_path", "created_at");
    }
    protected Integer id(CareLog c) { return c.id(); }
    protected Object[] values(CareLog c) {
        return new Object[] {c.plantId(), c.userId(), c.activityType().name(), c.note(), c.proofPath(), c.createdAt()};
    }
    protected CareLog map(ResultSet r) throws SQLException {
        return new CareLog(r.getInt("id"), r.getInt("plant_id"), r.getInt("user_id"),
                CareLog.Type.valueOf(r.getString("activity_type")), r.getString("note"), r.getString("proof_path"),
                r.getObject("created_at", LocalDateTime.class));
    }
    public List<CareLog> findByPlantId(Integer plantId) { return query("WHERE plant_id=? ORDER BY id DESC", plantId); }
    public void deleteByPlantId(Integer plantId) { jdbc.update("DELETE FROM care_logs WHERE plant_id=?", plantId); }
}
