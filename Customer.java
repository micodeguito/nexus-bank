package banking;
import java.sql.Date;
import java.sql.Timestamp;

public class Customer {
    private String customerId, firstName, lastName, email, phone;
    private String address, city, state, zipCode, nationalId, kycStatus, customerType;
    private Date dateOfBirth;
    private Timestamp createdAt;
    private boolean isActive;

    public Customer() {}
    public String getFullName() { return firstName + " " + lastName; }

    public String getCustomerId()   { return customerId;   } public void setCustomerId(String v)   { customerId   = v; }
    public String getFirstName()    { return firstName;    } public void setFirstName(String v)    { firstName    = v; }
    public String getLastName()     { return lastName;     } public void setLastName(String v)     { lastName     = v; }
    public String getEmail()        { return email;        } public void setEmail(String v)        { email        = v; }
    public String getPhone()        { return phone;        } public void setPhone(String v)        { phone        = v; }
    public String getAddress()      { return address;      } public void setAddress(String v)      { address      = v; }
    public String getCity()         { return city;         } public void setCity(String v)         { city         = v; }
    public String getState()        { return state;        } public void setState(String v)        { state        = v; }
    public String getZipCode()      { return zipCode;      } public void setZipCode(String v)      { zipCode      = v; }
    public String getNationalId()   { return nationalId;   } public void setNationalId(String v)   { nationalId   = v; }
    public String getKycStatus()    { return kycStatus;    } public void setKycStatus(String v)    { kycStatus    = v; }
    public String getCustomerType() { return customerType; } public void setCustomerType(String v) { customerType = v; }
    public Date getDateOfBirth()    { return dateOfBirth;  } public void setDateOfBirth(Date v)    { dateOfBirth  = v; }
    public Timestamp getCreatedAt() { return createdAt;    } public void setCreatedAt(Timestamp v) { createdAt    = v; }
    public boolean isActive()       { return isActive;     } public void setActive(boolean v)      { isActive     = v; }
}
