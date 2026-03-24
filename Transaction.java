package banking;
import java.math.BigDecimal;
import java.sql.Timestamp;

public class Transaction {
    private String transactionId, fromAccountId, toAccountId, transactionType;
    private String description, referenceNo, status;
    private BigDecimal amount, fee, balanceBefore, balanceAfter;
    private Timestamp processedAt;

    public Transaction() {}
    public String getTransactionId()     { return transactionId;   } public void setTransactionId(String v)     { transactionId   = v; }
    public String getFromAccountId()     { return fromAccountId;   } public void setFromAccountId(String v)     { fromAccountId   = v; }
    public String getToAccountId()       { return toAccountId;     } public void setToAccountId(String v)       { toAccountId     = v; }
    public String getTransactionType()   { return transactionType; } public void setTransactionType(String v)   { transactionType = v; }
    public String getDescription()       { return description;     } public void setDescription(String v)       { description     = v; }
    public String getReferenceNo()       { return referenceNo;     } public void setReferenceNo(String v)       { referenceNo     = v; }
    public String getStatus()            { return status;          } public void setStatus(String v)            { status          = v; }
    public BigDecimal getAmount()        { return amount;          } public void setAmount(BigDecimal v)        { amount          = v; }
    public BigDecimal getFee()           { return fee;             } public void setFee(BigDecimal v)           { fee             = v; }
    public BigDecimal getBalanceBefore() { return balanceBefore;   } public void setBalanceBefore(BigDecimal v) { balanceBefore   = v; }
    public BigDecimal getBalanceAfter()  { return balanceAfter;    } public void setBalanceAfter(BigDecimal v)  { balanceAfter    = v; }
    public Timestamp getProcessedAt()    { return processedAt;     } public void setProcessedAt(Timestamp v)    { processedAt     = v; }
}
