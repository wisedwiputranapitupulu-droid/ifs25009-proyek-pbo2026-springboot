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
public class JdbcLeafDiagnosisRepository extends JdbcRepository<LeafDiagnosis> implements ILeafDiagnosisRepository {
    public JdbcLeafDiagnosisRepository(JdbcTemplate jdbc) {
        super(jdbc, "leaf_diagnoses", "plant_id", "user_id", "leaf_image_path", "disease_name", "severity",
                "symptoms", "treatment_recommendation", "created_at");
    }
    protected Integer id(LeafDiagnosis d) { return d.id(); }
    protected Object[] values(LeafDiagnosis d) {
        return new Object[] {d.plantId(), d.userId(), d.leafImagePath(), d.diseaseName(), d.severity().name(),
                d.symptoms(), d.treatmentRecommendation(), d.createdAt()};
    }
    protected LeafDiagnosis map(ResultSet r) throws SQLException {
        return new LeafDiagnosis(r.getInt("id"), r.getInt("plant_id"), r.getInt("user_id"),
                r.getString("leaf_image_path"), r.getString("disease_name"),
                AiRecommendationItem.Severity.valueOf(r.getString("severity")), r.getString("symptoms"),
                r.getString("treatment_recommendation"), r.getObject("created_at", LocalDateTime.class));
    }
    public List<LeafDiagnosis> findByPlantId(Integer plantId) { return query("WHERE plant_id=? ORDER BY id DESC", plantId); }
    public void deleteByPlantId(Integer plantId) { jdbc.update("DELETE FROM leaf_diagnoses WHERE plant_id=?", plantId); }
}
