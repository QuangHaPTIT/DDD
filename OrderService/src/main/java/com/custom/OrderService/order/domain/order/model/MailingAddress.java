package com.custom.OrderService.order.domain.order.model;

import com.custom.OrderService.order.application.utils.AddressHelper;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Size;

@Getter
@Embeddable
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MailingAddress {
    @Size(max = 50)
    protected String firstName;

    @Size(max = 50)
    protected String lastName;

    // TODO: add "name" property
    @Size(max = 110)
    protected String name;

    @Size(max = 250)
    protected String phone;

    @Size(max = 250)
    protected String address1;
    @Size(max = 250)
    protected String address2;
    @Size(max = 255)
    protected String company;
    @Size(max = 50)
    protected String country;
    @Size(max = 50)
    protected String city;
    @Size(max = 50)
    protected String province;
    @Size(max = 50)
    protected String district;
    @Size(max = 50)
    protected String ward;

    @Size(max = 10)
    protected String countryCode;
    @Size(max = 10)
    protected String provinceCode;
    @Size(max = 30)
    protected String districtCode;
    @Size(max = 20)
    protected String wardCode;

    @Size(max = 10)
    protected String zip;
    @Size(max = 50)
    protected String latitude;
    @Size(max = 50)
    protected String longitude;

    @Deprecated
    @Size(max = 50)
    protected String countryName;

    public MailingAddress(
            String firstName,
            String lastName,
            String phone,
            String address1,
            String address2,
            String company,
            AddressHelper.Country country,
            AddressHelper.Province province,
            AddressHelper.District district,
            AddressHelper.Ward ward
    ) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.address1 = address1;
        this.address2 = address2;
        this.company = company;
        if (ward != null) {
            this.ward = ward.getName();
            this.wardCode = ward.getCode();
            if (district != null) {
                this.ward = ward.getCode();
                this.districtCode = district.getCode();
            }
            if (province != null) {
                this.province = province.getName();
                this.provinceCode = province.getCode();
            }
            if (country != null) {
                this.country = country.getCode();
                this.countryCode = country.getCode();
            }

        }
    }
}
