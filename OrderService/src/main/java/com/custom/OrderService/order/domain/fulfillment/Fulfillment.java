package com.custom.OrderService.order.domain.fulfillment;

import com.custom.OrderService.ddd.AggregateRoot;
import com.custom.OrderService.order.application.converter.ListNumberAttributeConverter;
import com.custom.OrderService.order.domain.fulfillmentorder.model.FulfillmentOrderId;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.annotations.UpdateTimestamp;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Getter
@Entity
@Table(name = "fulfillments")
public class Fulfillment extends AggregateRoot<Fulfillment> {

    @JsonUnwrapped
    @EmbeddedId
    @AttributeOverrides({
            @AttributeOverride(name = "id", column = @Column(name = "id")),
            @AttributeOverride(name = "storeId", column = @Column(name = "storeId"))
    })
    private FulfillmentId id;

    @Size(max = 255)
    private String name;

    private Integer number;

    private int orderId;

    private Integer locationId;

    @Convert(converter = ListNumberAttributeConverter.class)
    private List<Integer> fulfillmentOrderIds;

    @CreationTimestamp
    private Instant createdOn;

    @UpdateTimestamp
    private Instant modifiedOn;

    private Instant cancelledOn;

    private Instant deliveredOn;

    private boolean notifyCustomer;

    @Enumerated(EnumType.STRING)
    private FulfillmentStatus status;

    @Enumerated(EnumType.STRING)
    private ShippingStatus shippingStatus;

    @OneToMany(mappedBy = "fulfillment", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    private List<@Valid FulfillmentLineItem> lineItems;

    @Valid
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "name", column = @Column(name = "originAddressName")),
            @AttributeOverride(name = "phone", column = @Column(name = "originAddressPhone")),
            @AttributeOverride(name = "email", column = @Column(name = "originAddressEmail")),
            @AttributeOverride(name = "address1", column = @Column(name = "originAddressAddress1")),
            @AttributeOverride(name = "address2", column = @Column(name = "originAddressAddress2")),
            @AttributeOverride(name = "ward", column = @Column(name = "originAddressWard")),
            @AttributeOverride(name = "wardCode", column = @Column(name = "originAddressWardCode")),
            @AttributeOverride(name = "district", column = @Column(name = "originAddressDistrict")),
            @AttributeOverride(name = "districtCode", column = @Column(name = "originAddressDistrictCode")),
            @AttributeOverride(name = "province", column = @Column(name = "originAddressProvince")),
            @AttributeOverride(name = "provinceCode", column = @Column(name = "originAddressProvinceCode")),
            @AttributeOverride(name = "city", column = @Column(name = "originAddressCity")),
            @AttributeOverride(name = "country", column = @Column(name = "originAddressCountry")),
            @AttributeOverride(name = "countryCode", column = @Column(name = "originAddressCountryCode")),
            @AttributeOverride(name = "zipCode", column = @Column(name = "originAddressZipCode"))
    })
    private OriginAddress originAddress; // lưu thông tin kho/ địa điểm xuất hàng tại thời điểm fulfillment

    @Enumerated(EnumType.STRING)
    private DeliveryMethod deliveryMethod;


    private Map<@NotBlank @Size(max = 50) String, @Size(max = 255) String> receipt;

    @Version
    private Integer version;

    public Fulfillment(
            FulfillmentId id,
            int orderId,
            int locationId,
            FulfillmentOrderId fulfillmentOrderId

            ) {

    }

    public enum FulfillmentStatus {
        pending, open, confirmed, success, cancelled, error, failure
    }

    public enum ShippingStatus {
        pending, delivering, delivered, returning, returned, cancelled, failed, retry_delivery, ready_to_pick, picked_up
    }

    public enum DeliveryMethod {
        none, // không vận chuyển
        retail, // bán tại cửa hàng bán lẻ
        pick_up, // đối tác vc tích hợp
        external_service, // đối tác vận chuyển tích hợp
        outside_shipper, // đối tác vc ngoài
        external_shipper, // shipper nước ngoài
        @Deprecated internal_shipper,
        employee, // nhân viên cửa hàng
        ecommerce, //sàn thương mại điện tử
        fulfillment_service,
        @Deprecated shipping
    }
}
