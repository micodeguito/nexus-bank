package banking;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

public class TransactionDAO {
    private final AccountDAO accountDAO = new AccountDAO();
    private Connection conn() throws SQLException { return DatabaseConnection.getInstance().getConnection(); }

    public String generateId() throws SQLException {
        ResultSet rs = conn().createStatement().executeQuery("SELECT COALESCE(MAX(CAST(SUBSTRING(transaction_id,4) AS UNSIGNED)),0)+1 FROM transactions");
        rs.next(); return String.format("TXN%012d", rs.getInt(1));
    }

    public String generateRef() {
        return "REF" + System.currentTimeMillis();
    }

    public String process(Transaction t) throws SQLException {
        Connection c = conn(); c.setAutoCommit(false);
        try {
            t.setTransactionId(generateId());
            t.setReferenceNo(generateRef());
            String type = t.getTransactionType();
            if      (type.equals("DEPOSIT"))      processDeposit(t, c);
            else if (type.equals("WITHDRAWAL"))   processWithdrawal(t, c);
            else if (type.equals("TRANSFER"))     processTransfer(t, c);
            else if (type.equals("PAYMENT"))      processWithdrawal(t, c);
            else if (type.equals("LOAN_PAYMENT")) processLoanPayment(t, c);
            else throw new SQLException("Unknown type");
            insertRecord(t, c);
            c.commit();
            return t.getTransactionId();
        } catch (Exception e) {
            c.rollback();
            throw new SQLException(e.getMessage());
        } finally {
            c.setAutoCommit(true);
        }
    }

    private void processDeposit(Transaction t, Connection c) throws SQLException {
        Account acc = accountDAO.findById(t.getToAccountId());
        if (acc == null) throw new SQLException("Account not found: " + t.getToAccountId());
        if (!"ACTIVE".equals(acc.getStatus())) throw new SQLException("Account is not active");
        BigDecimal before = acc.getBalance();
        BigDecimal after  = before.add(t.getAmount());
        t.setFromAccountId(null); t.setBalanceBefore(before); t.setBalanceAfter(after); t.setStatus("COMPLETED");
        accountDAO.updateBalance(acc.getAccountId(), after, c);
    }

    private void processWithdrawal(Transaction t, Connection c) throws SQLException {
        Account acc = accountDAO.findById(t.getFromAccountId());
        if (acc == null) throw new SQLException("Account not found");
        if (!"ACTIVE".equals(acc.getStatus())) throw new SQLException("Account is not active");
        if (acc.getBalance().compareTo(t.getAmount()) < 0) throw new SQLException("Insufficient funds");
        BigDecimal before = acc.getBalance();
        BigDecimal after  = before.subtract(t.getAmount());
        t.setToAccountId(null); t.setBalanceBefore(before); t.setBalanceAfter(after); t.setStatus("COMPLETED");
        accountDAO.updateBalance(acc.getAccountId(), after, c);
    }

    private void processTransfer(Transaction t, Connection c) throws SQLException {
        Account from = accountDAO.findById(t.getFromAccountId());
        Account to   = accountDAO.findById(t.getToAccountId());
        if (from == null || to == null) throw new SQLException("One or both accounts not found");
        if (!"ACTIVE".equals(from.getStatus())) throw new SQLException("Source account not active");
        if (!"ACTIVE".equals(to.getStatus()))   throw new SQLException("Destination account not active");
        if (from.getBalance().compareTo(t.getAmount()) < 0) throw new SQLException("Insufficient funds");
        BigDecimal fromAfter = from.getBalance().subtract(t.getAmount());
        BigDecimal toAfter   = to.getBalance().add(t.getAmount());
        t.setBalanceBefore(from.getBalance()); t.setBalanceAfter(fromAfter); t.setStatus("COMPLETED");
        accountDAO.updateBalance(from.getAccountId(), fromAfter, c);
        accountDAO.updateBalance(to.getAccountId(), toAfter, c);
    }

    private void processLoanPayment(Transaction t, Connection c) throws SQLException {
        Account loan = accountDAO.findById(t.getToAccountId());
        if (loan == null) throw new SQLException("Loan account not found");
        BigDecimal before = loan.getBalance();
        BigDecimal after  = before.subtract(t.getAmount());
        if (after.compareTo(BigDecimal.ZERO) < 0) after = BigDecimal.ZERO;
        t.setBalanceBefore(before); t.setBalanceAfter(after); t.setStatus("COMPLETED");
        accountDAO.updateBalance(loan.getAccountId(), after, c);
    }

    private void insertRecord(Transaction t, Connection c) throws SQLException {
        PreparedStatement ps = c.prepareStatement(
            "INSERT INTO transactions (transaction_id,from_account_id,to_account_id,transaction_type,amount,fee,description,reference_no,status,balance_before,balance_after) VALUES (?,?,?,?,?,?,?,?,?,?,?)");
        ps.setString(1,t.getTransactionId()); ps.setString(2,t.getFromAccountId());
        ps.setString(3,t.getToAccountId()); ps.setString(4,t.getTransactionType());
        ps.setBigDecimal(5,t.getAmount()); ps.setBigDecimal(6,t.getFee()!=null?t.getFee():BigDecimal.ZERO);
        ps.setString(7,t.getDescription()); ps.setString(8,t.getReferenceNo());
        ps.setString(9,t.getStatus()); ps.setBigDecimal(10,t.getBalanceBefore()); ps.setBigDecimal(11,t.getBalanceAfter());
        ps.executeUpdate();
    }

    public List<Transaction> findAll(int limit) throws SQLException {
        List<Transaction> list = new ArrayList<Transaction>();
        ResultSet rs = conn().createStatement().executeQuery("SELECT * FROM transactions ORDER BY processed_at DESC LIMIT " + limit);
        while (rs.next()) list.add(mapRow(rs));
        return list;
    }

    public List<Transaction> findByAccount(String accountId) throws SQLException {
        List<Transaction> list = new ArrayList<Transaction>();
        PreparedStatement ps = conn().prepareStatement("SELECT * FROM transactions WHERE from_account_id=? OR to_account_id=? ORDER BY processed_at DESC LIMIT 100");
        ps.setString(1,accountId); ps.setString(2,accountId);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) list.add(mapRow(rs));
        return list;
    }

    public int countToday() throws SQLException {
        ResultSet rs = conn().createStatement().executeQuery("SELECT COUNT(*) FROM transactions WHERE DATE(processed_at)=CURDATE()");
        return rs.next() ? rs.getInt(1) : 0;
    }

    public BigDecimal totalVolumeToday() throws SQLException {
        ResultSet rs = conn().createStatement().executeQuery("SELECT COALESCE(SUM(amount),0) FROM transactions WHERE DATE(processed_at)=CURDATE() AND status='COMPLETED'");
        return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
    }

    private Transaction mapRow(ResultSet rs) throws SQLException {
        Transaction t = new Transaction();
        t.setTransactionId(rs.getString("transaction_id")); t.setFromAccountId(rs.getString("from_account_id"));
        t.setToAccountId(rs.getString("to_account_id")); t.setTransactionType(rs.getString("transaction_type"));
        t.setAmount(rs.getBigDecimal("amount")); t.setFee(rs.getBigDecimal("fee"));
        t.setDescription(rs.getString("description")); t.setReferenceNo(rs.getString("reference_no"));
        t.setStatus(rs.getString("status")); t.setProcessedAt(rs.getTimestamp("processed_at"));
        t.setBalanceBefore(rs.getBigDecimal("balance_before")); t.setBalanceAfter(rs.getBigDecimal("balance_after"));
        return t;
    }
}
