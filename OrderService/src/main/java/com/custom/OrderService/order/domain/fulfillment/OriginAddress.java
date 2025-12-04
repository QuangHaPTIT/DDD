package com.custom.OrderService.order.domain.fulfillment;

import jakarta.persistence.Embeddable;
import lombok.Getter;

import javax.validation.constraints.Size;

@Getter
@Embeddable
public class OriginAddress {
    @Size(max = 128)
    private String name;
    @Size(max = 25)
    private String phone;
    @Size(max = 128)
    private String email;
    @Size(max = 255)
    private String address1;
    @Size(max = 255)
    private String address2;
    @Size(max = 50)
    private String ward;
    @Size(max = 10)
    private String wardCode;
    @Size(max = 50)
    private String district;
    @Size(max = 10)
    private String districtCode;
    @Size(max = 50)
    private String province;
    @Size(max = 10)
    private String provinceCode;
    @Size(max = 50)
    private String city;
    @Size(max = 50)
    private String country;
    @Size(max = 10)
    private String countryCode;
    @Size(max = 20)
    private String zipCode;
}
