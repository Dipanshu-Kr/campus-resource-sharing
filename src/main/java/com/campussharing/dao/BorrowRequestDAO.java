package com.campussharing.dao;

import com.campussharing.db.DatabaseManager;
import com.campussharing.model.BorrowRequest;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for BorrowRequest operations.
 */
public class BorrowRequestDAO {

    private Connection getConnection() {
        return DatabaseManager.getInstance().getConnection();
    }

    public boolean create(BorrowRequest request) {
        String sql = "INSERT INTO borrow_requests (resource_id, borrower_id, status) VALUES (?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
             
            pstmt.setInt(1, request.getResourceId());
            pstmt.setInt(2, request.getBorrowerId());
            pstmt.setString(3, request.getStatus());
            
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) return false;
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    request.setId(generatedKeys.getInt(1));
                    return true;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean updateStatus(int requestId, String status) {
        String sql = "UPDATE borrow_requests SET status = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, requestId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public List<BorrowRequest> findByBorrowerId(int borrowerId) {
        String sql = "SELECT b.*, r.title AS resource_title, o.name AS owner_name, u.name AS borrower_name, u.email AS borrower_email " +
                     "FROM borrow_requests b " +
                     "JOIN resources r ON b.resource_id = r.id " +
                     "JOIN users o ON r.owner_id = o.id " +
                     "JOIN users u ON b.borrower_id = u.id " +
                     "WHERE b.borrower_id = ?";
        return fetchList(sql, borrowerId);
    }
    
    public List<BorrowRequest> findIncomingRequestsForOwner(int ownerId) {
        String sql = "SELECT b.*, r.title AS resource_title, o.name AS owner_name, u.name AS borrower_name, u.email AS borrower_email " +
                     "FROM borrow_requests b " +
                     "JOIN resources r ON b.resource_id = r.id " +
                     "JOIN users o ON r.owner_id = o.id " +
                     "JOIN users u ON b.borrower_id = u.id " +
                     "WHERE r.owner_id = ? AND b.status = 'PENDING'";
        return fetchList(sql, ownerId);
    }
    
    private List<BorrowRequest> fetchList(String sql, Object... params) {
        List<BorrowRequest> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    BorrowRequest req = new BorrowRequest(
                        rs.getInt("id"),
                        rs.getInt("resource_id"),
                        rs.getInt("borrower_id"),
                        rs.getString("status"),
                        rs.getString("request_date")
                    );
                    req.setResourceTitle(rs.getString("resource_title"));
                    req.setBorrowerName(rs.getString("borrower_name"));
                    req.setBorrowerEmail(rs.getString("borrower_email"));
                    req.setOwnerName(rs.getString("owner_name"));
                    list.add(req);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
