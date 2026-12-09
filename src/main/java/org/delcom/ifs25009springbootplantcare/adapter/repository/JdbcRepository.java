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
abstract class JdbcRepository<T> implements IRepository<T, Integer> {
    protected final JdbcTemplate jdbc;
    private final String table;
    private final List<String> columns;

    JdbcRepository(JdbcTemplate jdbc, String table, String... columns) {
        this.jdbc = jdbc;
        this.table = table;
        this.columns = List.of(columns);
    }

    protected abstract Integer id(T entity);
    protected abstract Object[] values(T entity);
    protected abstract T map(ResultSet rs) throws SQLException;

    protected List<T> query(String where, Object... args) {
        return jdbc.query("SELECT * FROM " + table + " " + where, (rs, row) -> map(rs), args);
    }

    @Override
    public T save(T entity) {
        Integer id = id(entity);
        if (id == null) {
            String sql = "INSERT INTO " + table + " (" + String.join(",", columns) + ") VALUES ("
                    + String.join(",", Collections.nCopies(columns.size(), "?")) + ")";
            var keys = new GeneratedKeyHolder();
            jdbc.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sql, new String[] {"id"});
                Object[] values = values(entity);
                for (int i = 0; i < values.length; i++) {
                    ps.setObject(i + 1, values[i]);
                }
                return ps;
            }, keys);
            id = keys.getKey().intValue();
        } else {
            List<Object> args = new ArrayList<>(Arrays.asList(values(entity)));
            args.add(id);
            jdbc.update("UPDATE " + table + " SET " + String.join("=?,", columns) + "=? WHERE id=?", args.toArray());
        }
        return findById(id).orElseThrow(() -> new EntityNotFoundException("Data tidak ditemukan"));
    }

    @Override public Optional<T> findById(Integer id) { return query("WHERE id=?", id).stream().findFirst(); }
    @Override public List<T> findAll() { return query("ORDER BY id DESC"); }
    @Override public void deleteById(Integer id) { jdbc.update("DELETE FROM " + table + " WHERE id=?", id); }
}
