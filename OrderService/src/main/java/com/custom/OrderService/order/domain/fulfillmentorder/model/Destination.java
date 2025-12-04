package com.custom.OrderService.order.domain.fulfillmentorder.model;

import jakarta.persistence.Embeddable;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Embeddable
@Builder
public class Destination {
    private String firstName;
    private String lastName;
    private String phone;
    private String email;
    private String address1;
    private String address2;
    private String ward;
    private String wardCode;
    private String district;
    private String districtCode;
    private String province;
    private String provinceCode;
    private String city;
    private String country;
    private String countryCode;
    private String latitude;
    private String longitude;

    /*
    * Địa chỉ nhận hàng
    * */

}
