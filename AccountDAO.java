package banking;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

public class AccountDAO {
    private Connection conn() throws SQLException { return DatabaseConnection.getInstance().getConnection(); }

    public String generateId() throws SQLException {
        ResultSet rs = conn().createStatement().executeQuery("SELECT COALESCE(MAX(CAST(SUBSTRING(account_id,4) AS UNSIGNED)),0)+1 FROM accounts");
        rs.next(); return String.format("ACC%09d", rs.getInt(1));
    }

    public boolean insert(Account a) throws SQLException {
        PreparedStatement ps = conn().prepareStatement(
            "INSERT INTO accounts (account_id,customer_id,account_type,balance,interest_rate,credit_limit,status,currency,opened_date) VALUES (?,?,?,?,?,?,?,?,?)");
        ps.setString(1,a.getAccountId()); ps.setString(2,a.getCustomerId()); ps.setString(3,a.getAccountType());
        ps.setBigDecimal(4, a.getBalance()!=null?a.getBalance():BigDecimal.ZERO);
        ps.setBigDecimal(5, a.getInterestRate()!=null?a.getInterestRate():BigDecimal.ZERO);
        ps.setBigDecimal(6, a.getCreditLimit()!=null?a.getCreditLimit():BigDecimal.ZERO);
        ps.setString(7,a.getStatus()); ps.setString(8,a.getCurrency()); ps.setDate(9,a.getOpenedDate());
        return ps.executeUpdate() > 0;
    }

    public List<Account> findAll() throws SQLException {
        List<Account> list = new ArrayList<Account>();
        ResultSet rs = conn().createStatement().executeQuery(
            "SELECT a.*,CONCAT(c.first_name,' ',c.last_name) AS customer_name FROM accounts a JOIN customers c ON a.customer_id=c.customer_id WHERE a.status!='CLOSED' ORDER BY a.created_at DESC");
        while (rs.next()) list.add(mapRow(rs));
        return list;
    }

    public Account findById(String id) throws SQLException {
        PreparedStatement ps = conn().prepareStatement(
            "SELECT a.*,CONCAT(c.first_name,' ',c.last_name) AS customer_name FROM accounts a JOIN customers c ON a.customer_id=c.customer_id WHERE a.account_id=?");
        ps.setString(1, id);
        ResultSet rs = ps.executeQuery();
        return rs.next() ? mapRow(rs) : null;
    }

    public List<Account> findByCustomer(String customerId) throws SQLException {
        List<Account> list = new ArrayList<Account>();
        PreparedStatement ps = conn().prepareStatement(
            "SELECT a.*,CONCAT(c.first_name,' ',c.last_name) AS customer_name FROM accounts a JOIN customers c ON a.customer_id=c.customer_id WHERE a.customer_id=? AND a.status!='CLOSED'");
        ps.setString(1, customerId);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) list.add(mapRow(rs));
        return list;
    }

    public List<Account> search(String keyword) throws SQLException {
        List<Account> list = new ArrayList<Account>();
        String kw = "%" + keyword + "%";
        PreparedStatement ps = conn().prepareStatement(
            "SELECT a.*,CONCAT(c.first_name,' ',c.last_name) AS customer_name FROM accounts a JOIN customers c ON a.customer_id=c.customer_id WHERE a.account_id LIKE ? OR a.customer_id LIKE ? OR a.account_type LIKE ? OR CONCAT(c.first_name,' ',c.last_name) LIKE ?");
        for (int i=1;i<=4;i++) ps.setString(i,kw);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) list.add(mapRow(rs));
        return list;
    }

    public boolean update(Account a) throws SQLException {
        PreparedStatement ps = conn().prepareStatement(
            "UPDATE accounts SET account_type=?,interest_rate=?,credit_limit=?,status=?,currency=? WHERE account_id=?");
        ps.setString(1,a.getAccountType()); ps.setBigDecimal(2,a.getInterestRate());
        ps.setBigDecimal(3,a.getCreditLimit()); ps.setString(4,a.getStatus());
        ps.setString(5,a.getCurrency()); ps.setString(6,a.getAccountId());
        return ps.executeUpdate() > 0;
    }

    public boolean updateBalance(String accountId, BigDecimal newBalance, Connection c) throws SQLException {
        PreparedStatement ps = c.prepareStatement("UPDATE accounts SET balance=? WHERE account_id=?");
        ps.setBigDecimal(1,newBalance); ps.setString(2,accountId);
        return ps.executeUpdate() > 0;
    }

    public boolean close(String accountId) throws SQLException {
        PreparedStatement ps = conn().prepareStatement("UPDATE accounts SET status='CLOSED',closed_date=CURDATE() WHERE account_id=?");
        ps.setString(1, accountId); return ps.executeUpdate() > 0;
    }

    public int countAll() throws SQLException {
        ResultSet rs = conn().createStatement().executeQuery("SELECT COUNT(*) FROM accounts WHERE status!='CLOSED'");
        return rs.next() ? rs.getInt(1) : 0;
    }

    public BigDecimal totalDeposits() throws SQLException {
        ResultSet rs = conn().createStatement().executeQuery("SELECT COALESCE(SUM(balance),0) FROM accounts WHERE account_type IN ('SAVINGS','CHECKING') AND status='ACTIVE'");
        return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
    }

    private Account mapRow(ResultSet rs) throws SQLException {
        Account a = new Account();
        a.setAccountId(rs.getString("account_id")); a.setCustomerId(rs.getString("customer_id"));
        a.setCustomerName(rs.getString("customer_name")); a.setAccountType(rs.getString("account_type"));
        a.setBalance(rs.getBigDecimal("balance")); a.setInterestRate(rs.getBigDecimal("interest_rate"));
        a.setCreditLimit(rs.getBigDecimal("credit_limit")); a.setStatus(rs.getString("status"));
        a.setCurrency(rs.getString("currency")); a.setOpenedDate(rs.getDate("opened_date"));
        a.setClosedDate(rs.getDate("closed_date")); a.setCreatedAt(rs.getTimestamp("created_at"));
        return a;
    }
}
