package banking;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;

public class Account {
    private String accountId, customerId, customerName, accountType, status, currency;
    private BigDecimal balance, interestRate, creditLimit;
    private Date openedDate, closedDate;
    private Timestamp createdAt;

    public Account() {}
    public String getAccountId()        { return accountId;    } public void setAccountId(String v)        { accountId    = v; }
    public String getCustomerId()       { return customerId;   } public void setCustomerId(String v)       { customerId   = v; }
    public String getCustomerName()     { return customerName; } public void setCustomerName(String v)     { customerName = v; }
    public String getAccountType()      { return accountType;  } public void setAccountType(String v)      { accountType  = v; }
    public String getStatus()           { return status;       } public void setStatus(String v)           { status       = v; }
    public String getCurrency()         { return currency;     } public void setCurrency(String v)         { currency     = v; }
    public BigDecimal getBalance()      { return balance;      } public void setBalance(BigDecimal v)      { balance      = v; }
    public BigDecimal getInterestRate() { return interestRate; } public void setInterestRate(BigDecimal v) { interestRate = v; }
    public BigDecimal getCreditLimit()  { return creditLimit;  } public void setCreditLimit(BigDecimal v)  { creditLimit  = v; }
    public Date getOpenedDate()         { return openedDate;   } public void setOpenedDate(Date v)         { openedDate   = v; }
    public Date getClosedDate()         { return closedDate;   } public void setClosedDate(Date v)         { closedDate   = v; }
    public Timestamp getCreatedAt()     { return createdAt;    } public void setCreatedAt(Timestamp v)     { createdAt    = v; }
}
