package after.model;

import java.io.Serializable;

// [BLOATER] Data Clumps: groups name/contact/gender that were always passed together as loose Strings
public class Customer implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String name;
    private final String contact;
    private final String gender;

    public Customer(String name, String contact, String gender) {
        this.name    = name;
        this.contact = contact;
        this.gender  = gender;
    }

    public String getName()    { return name; }
    public String getContact() { return contact; }
    public String getGender()  { return gender; }
}
