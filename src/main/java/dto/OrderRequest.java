package dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

public class OrderRequest {

    @NotBlank(message = "Customer name is required.")
    @Size(
            min = 2,
            max = 100,
            message = "Customer name must be between 2 and 100 characters."
    )
    private String customerName;


    /*
     * This is NOT used as the account identity.
     *
     * The backend gets account email from Authentication.
     *
     * Kept optional for compatibility with the existing
     * checkout frontend.
     */
    @Email(message = "Please enter a valid email address.")
    @Size(
            max = 150,
            message = "Email cannot exceed 150 characters."
    )
    private String email;


    @NotBlank(message = "Mobile number is required.")
    @Pattern(
            regexp = "^[6-9][0-9]{9}$",
            message = "Please enter a valid 10-digit mobile number."
    )
    private String mobile;


    @NotBlank(message = "Address is required.")
    @Size(
            min = 5,
            max = 300,
            message = "Address must be between 5 and 300 characters."
    )
    private String address;


    @NotBlank(message = "City is required.")
    @Size(
            min = 2,
            max = 100,
            message = "City must be between 2 and 100 characters."
    )
    private String city;


    @NotBlank(message = "State is required.")
    @Size(
            min = 2,
            max = 100,
            message = "State must be between 2 and 100 characters."
    )
    private String state;


    @NotBlank(message = "Pincode is required.")
    @Pattern(
            regexp = "^[1-9][0-9]{5}$",
            message = "Please enter a valid 6-digit pincode."
    )
    private String pincode;


    @Size(
            max = 30,
            message = "Payment method is too long."
    )
    private String paymentMethod;


    @NotEmpty(message = "Order must contain at least one item.")
    @Valid
    private List<OrderItemRequest> items =
            new ArrayList<>();


    public OrderRequest() {
    }


    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }


    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }


    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }


    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }


    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }


    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }


    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }


    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }


    public List<OrderItemRequest> getItems() {
        return items;
    }

    public void setItems(
            List<OrderItemRequest> items) {

        this.items = items;
    }
}