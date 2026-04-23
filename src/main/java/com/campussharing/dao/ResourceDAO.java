package com.campussharing.dao;

import com.campussharing.db.DatabaseManager;
import com.campussharing.model.Resource;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Resource operations.
 */
public class ResourceDAO {

    private Connection getConnection() {
        return DatabaseManager.getInstance().getConnection();
    }

    public boolean create(Resource resource) {
        String sql = "INSERT INTO resources (title, description, category, condition, availability, owner_id) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, resource.getTitle());
            pstmt.setString(2, resource.getDescription());
            pstmt.setString(3, resource.getCategory());
            pstmt.setString(4, resource.getCondition());
            pstmt.setInt(5, resource.isAvailable() ? 1 : 0);
            pstmt.setInt(6, resource.getOwnerId());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) return false;

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    resource.setId(generatedKeys.getInt(1));
                    return true;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Resource resource) {
        String sql = "UPDATE resources SET title = ?, description = ?, category = ?, " +
                     "condition = ?, availability = ? WHERE id = ? AND owner_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, resource.getTitle());
            pstmt.setString(2, resource.getDescription());
            pstmt.setString(3, resource.getCategory());
            pstmt.setString(4, resource.getCondition());
            pstmt.setInt(5, resource.isAvailable() ? 1 : 0);
            pstmt.setInt(6, resource.getId());
            pstmt.setInt(7, resource.getOwnerId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int resourceId, int ownerId) {
        String sql = "DELETE FROM resources WHERE id = ? AND owner_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, resourceId);
            pstmt.setInt(2, ownerId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Resource> findAllAvailable() {
        String sql = "SELECT r.*, u.name AS owner_name FROM resources r " +
                     "JOIN users u ON r.owner_id = u.id " +
                     "WHERE r.availability = 1";
        return fetchList(sql);
    }
    
    public List<Resource> findByOwnerId(int ownerId) {
        String sql = "SELECT r.*, u.name AS owner_name FROM resources r " +
                     "JOIN users u ON r.owner_id = u.id " +
                     "WHERE r.owner_id = ?";
        return fetchList(sql, ownerId);
    }
    
    public List<Resource> searchAvailable(String query, String category) {
        StringBuilder sql = new StringBuilder(
            "SELECT r.*, u.name AS owner_name FROM resources r " +
            "JOIN users u ON r.owner_id = u.id " +
            "WHERE r.availability = 1"
        );
        
        List<Object> params = new ArrayList<>();
        
        if (query != null && !query.trim().isEmpty()) {
            sql.append(" AND (r.title LIKE ? OR r.description LIKE ?)");
            params.add("%" + query + "%");
            params.add("%" + query + "%");
        }
        
        if (category != null && !category.trim().isEmpty() && !category.equals("ALL")) {
            sql.append(" AND r.category = ?");
            params.add(category);
        }
        
        return fetchList(sql.toString(), params.toArray());
    }

    public boolean claimResource(int resourceId, boolean availability) {
        String sql = "UPDATE resources SET availability = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, availability ? 1 : 0);
            pstmt.setInt(2, resourceId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private List<Resource> fetchList(String sql, Object... params) {
        List<Resource> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private Resource mapRow(ResultSet rs) throws SQLException {
        return new Resource(
            rs.getInt("id"),
            rs.getString("title"),
            rs.getString("description"),
            rs.getString("category"),
            rs.getString("condition"),
            rs.getInt("availability") == 1,
            rs.getInt("owner_id"),
            rs.getString("owner_name"),
            rs.getString("created_at")
        );
    }
}
