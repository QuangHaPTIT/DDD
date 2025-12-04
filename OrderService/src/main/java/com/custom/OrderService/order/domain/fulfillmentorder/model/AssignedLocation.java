package com.custom.OrderService.order.domain.fulfillmentorder.model;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.Size;

@Builder
@Getter
@Setter
@Embeddable
public class AssignedLocation {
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
    @Size(max = 50)
    private String zip;
    /*
    * Địa chỉ  xuất hàng
    * */
}
