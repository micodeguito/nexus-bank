package banking;
import java.sql.*;
import java.util.*;

public class CustomerDAO {
    private Connection conn() throws SQLException { return DatabaseConnection.getInstance().getConnection(); }

    public String generateId() throws SQLException {
        Statement st = conn().createStatement();
        ResultSet rs = st.executeQuery("SELECT COALESCE(MAX(CAST(SUBSTRING(customer_id,4) AS UNSIGNED)),0)+1 FROM customers");
        rs.next(); return String.format("CUS%07d", rs.getInt(1));
    }

    public boolean insert(Customer c) throws SQLException {
        String sql = "INSERT INTO customers (customer_id,first_name,last_name,email,phone,address,city,state,zip_code,date_of_birth,national_id,kyc_status,customer_type) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
        PreparedStatement ps = conn().prepareStatement(sql);
        ps.setString(1,c.getCustomerId()); ps.setString(2,c.getFirstName()); ps.setString(3,c.getLastName());
        ps.setString(4,c.getEmail()); ps.setString(5,c.getPhone()); ps.setString(6,c.getAddress());
        ps.setString(7,c.getCity()); ps.setString(8,c.getState()); ps.setString(9,c.getZipCode());
        ps.setDate(10,c.getDateOfBirth()); ps.setString(11,c.getNationalId());
        ps.setString(12,c.getKycStatus()); ps.setString(13,c.getCustomerType());
        return ps.executeUpdate() > 0;
    }

    public List<Customer> findAll() throws SQLException {
        List<Customer> list = new ArrayList<Customer>();
        ResultSet rs = conn().createStatement().executeQuery("SELECT * FROM customers WHERE is_active=1 ORDER BY created_at DESC");
        while (rs.next()) list.add(mapRow(rs));
        return list;
    }

    public Customer findById(String id) throws SQLException {
        PreparedStatement ps = conn().prepareStatement("SELECT * FROM customers WHERE customer_id=?");
        ps.setString(1, id);
        ResultSet rs = ps.executeQuery();
        return rs.next() ? mapRow(rs) : null;
    }

    public List<Customer> search(String keyword) throws SQLException {
        List<Customer> list = new ArrayList<Customer>();
        String kw = "%" + keyword + "%";
        PreparedStatement ps = conn().prepareStatement(
            "SELECT * FROM customers WHERE is_active=1 AND (customer_id LIKE ? OR first_name LIKE ? OR last_name LIKE ? OR email LIKE ? OR phone LIKE ?) ORDER BY first_name");
        for (int i = 1; i <= 5; i++) ps.setString(i, kw);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) list.add(mapRow(rs));
        return list;
    }

    public boolean update(Customer c) throws SQLException {
        PreparedStatement ps = conn().prepareStatement(
            "UPDATE customers SET first_name=?,last_name=?,email=?,phone=?,address=?,city=?,state=?,zip_code=?,date_of_birth=?,national_id=?,kyc_status=?,customer_type=? WHERE customer_id=?");
        ps.setString(1,c.getFirstName()); ps.setString(2,c.getLastName()); ps.setString(3,c.getEmail());
        ps.setString(4,c.getPhone()); ps.setString(5,c.getAddress()); ps.setString(6,c.getCity());
        ps.setString(7,c.getState()); ps.setString(8,c.getZipCode()); ps.setDate(9,c.getDateOfBirth());
        ps.setString(10,c.getNationalId()); ps.setString(11,c.getKycStatus()); ps.setString(12,c.getCustomerType());
        ps.setString(13,c.getCustomerId()); return ps.executeUpdate() > 0;
    }

    public boolean delete(String id) throws SQLException {
        PreparedStatement ps = conn().prepareStatement("UPDATE customers SET is_active=0 WHERE customer_id=?");
        ps.setString(1, id); return ps.executeUpdate() > 0;
    }

    public int countAll() throws SQLException {
        ResultSet rs = conn().createStatement().executeQuery("SELECT COUNT(*) FROM customers WHERE is_active=1");
        return rs.next() ? rs.getInt(1) : 0;
    }

    private Customer mapRow(ResultSet rs) throws SQLException {
        Customer c = new Customer();
        c.setCustomerId(rs.getString("customer_id")); c.setFirstName(rs.getString("first_name"));
        c.setLastName(rs.getString("last_name")); c.setEmail(rs.getString("email"));
        c.setPhone(rs.getString("phone")); c.setAddress(rs.getString("address"));
        c.setCity(rs.getString("city")); c.setState(rs.getString("state"));
        c.setZipCode(rs.getString("zip_code")); c.setDateOfBirth(rs.getDate("date_of_birth"));
        c.setNationalId(rs.getString("national_id")); c.setKycStatus(rs.getString("kyc_status"));
        c.setCustomerType(rs.getString("customer_type")); c.setCreatedAt(rs.getTimestamp("created_at"));
        c.setActive(rs.getBoolean("is_active")); return c;
    }
}
